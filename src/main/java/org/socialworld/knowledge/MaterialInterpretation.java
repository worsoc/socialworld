/*
 * Social World
 * Copyright (C) 2026  Mathias Sikos
 * Written with the assistance of Claude (Anthropic), 2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://gnu.org>.
 */
package org.socialworld.knowledge;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;

/**
 * The comparison of perceived features with the images of the materials (concept appearance and features 7b.4,
 * decision D3, build plan M11 N8, 2026-12-15). The same formula for all, so in Java; its tuned numbers come from
 * swcat_interpretation (Parameters).
 * <ol>
 * <li>candidates are the materials the being has an image of</li>
 * <li>hit per feature, 0..1: the share of the perceived value in the counts of the image; ordered features count
 * their neighbour values, colours the similar colours (RGB distance below colourDistance, F2) with neighbourWeight;
 * names (sound, smell) only the same value</li>
 * <li>only perceived features count: a feature that is missing or nothing is left out; without any, no
 * interpretation</li>
 * <li>score = mean of the hits × n / (n + k), n the encounters of the image</li>
 * <li>the highest score from the threshold on wins; a tie is decided by r; the certainty is the score × 100</li>
 * </ol>
 * Which senses, and so which features, an event gives is the matter of the caller (7b.5): it hands over only the
 * features it perceived.
 */
public final class MaterialInterpretation {

	/** features whose values are ordered: the neighbour value counts with the weight */
	static final Set<KnowledgeFact_Criterion> ORDERED = EnumSet.of(KnowledgeFact_Criterion.gloss,
			KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.wetness, KnowledgeFact_Criterion.smoothness,
			KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature);

	/** two scores closer than this are equal */
	static final double TIE = 1e-9;

	/** The tuned numbers of swcat_interpretation (F1). */
	public static final class Parameters {
		public final double experienceDamping;	// k
		public final double threshold;
		public final double neighbourWeight;
		public final double colourDistance;

		public Parameters(double experienceDamping, double threshold, double neighbourWeight, double colourDistance) {
			this.experienceDamping = experienceDamping;
			this.threshold = threshold;
			this.neighbourWeight = neighbourWeight;
			this.colourDistance = colourDistance;
		}
	}

	/** The material concluded and its certainty, or none. */
	public static final class Result {
		private static final Result NONE = new Result(Material.nothing, 0, 0.0);

		public final Material material;
		public final int certainty;
		public final double score;

		private Result(Material material, int certainty, double score) {
			this.material = material;
			this.certainty = certainty;
			this.score = score;
		}

		/** @return true if nothing was concluded */
		public boolean isNone() {
			return material == Material.nothing;
		}

		@Override
		public String toString() {
			return isNone() ? "no interpretation" : material + " (certainty " + certainty + ")";
		}
	}

	private MaterialInterpretation() {
	}

	/**
	 * @param perceived the perceived features: criterion -> index of the value; only colour and the eight features of
	 *                  the appearance count, nothing (0) is left out
	 * @param images    the images of the being
	 * @param r         the r of the being in this tick, [0, 1), decides a tie
	 * @return the material with the highest score from the threshold on, or none
	 */
	public static Result interpret(Map<KnowledgeFact_Criterion, Integer> perceived, MaterialImages images,
			Parameters parameters, double r) {
		List<KnowledgeFact_Criterion> features = new ArrayList<>();
		for (Map.Entry<KnowledgeFact_Criterion, Integer> feature : perceived.entrySet()) {
			if (MaterialImages.FEATURES.contains(feature.getKey()) && feature.getValue() != null && feature.getValue() > 0)
				features.add(feature.getKey());
		}
		if (features.isEmpty() || images == null) return Result.NONE;

		double best = -1.0;
		List<Material> tied = new ArrayList<>();
		for (Material material : images.materials()) {	// in the order of the enum
			double score = score(material, features, perceived, images, parameters);
			if (score < parameters.threshold - TIE) continue;
			if (score > best + TIE) {
				best = score;
				tied.clear();
				tied.add(material);
			}
			else if (score >= best - TIE) tied.add(material);
		}
		if (tied.isEmpty()) return Result.NONE;
		int chosen = Math.min(tied.size() - 1, Math.max(0, (int) Math.floor(r * tied.size())));
		return new Result(tied.get(chosen), (int) Math.round(best * 100), best);
	}

	/** @return the score of one image: mean of the hits × n / (n + k) */
	static double score(Material material, List<KnowledgeFact_Criterion> features,
			Map<KnowledgeFact_Criterion, Integer> perceived, MaterialImages images, Parameters parameters) {
		double hits = 0;
		for (KnowledgeFact_Criterion feature : features) {
			hits += hit(material, feature, perceived.get(feature), images, parameters);
		}
		double n = images.encounters(material);
		return (hits / features.size()) * n / (n + parameters.experienceDamping);
	}

	/** @return the hit of one feature, 0..1 */
	static double hit(Material material, KnowledgeFact_Criterion feature, int value, MaterialImages images,
			Parameters parameters) {
		double sum = images.sum(material, feature);
		if (sum <= 0) return 0.0;
		double matched = images.count(material, feature, value);
		if (ORDERED.contains(feature)) {
			matched += parameters.neighbourWeight
					* (images.count(material, feature, value - 1) + images.count(material, feature, value + 1));
		}
		else if (feature == KnowledgeFact_Criterion.colour) {
			Colour seen = Colour.getName(value);
			for (Map.Entry<Integer, Double> counted : images.counts(material, feature).entrySet()) {
				if (counted.getKey() == value) continue;
				if (similar(seen, Colour.getName(counted.getKey()), parameters.colourDistance))
					matched += parameters.neighbourWeight * counted.getValue();
			}
		}
		return Math.min(1.0, matched / sum);
	}

	/** @return true if the two colours lie closer than the distance in RGB (F2); nothing is similar to nothing */
	static boolean similar(Colour a, Colour b, double distance) {
		if (a == Colour.nothing || b == Colour.nothing) return false;
		int red = a.getRed() - b.getRed();
		int green = a.getGreen() - b.getGreen();
		int blue = a.getBlue() - b.getBlue();
		return Math.sqrt(red * red + green * green + blue * blue) < distance;
	}
}
