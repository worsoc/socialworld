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
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.socialworld.attributes.ISimProperty;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.PropertyProtection;
import org.socialworld.attributes.SimProperty;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.Sense;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;

/**
 * The images of the materials a being knows (concept appearance and features 7b.1, 7b.6, 7b.7, decisions D0, D2, D6,
 * build plan M11 N5, 2026-12-15): per material and feature a count per value, under which the being met the material.
 * A personal image: whoever knows linen only as a navy shirt counts navy at linen.
 * <ul>
 * <li>features are colour and the eight features of the appearance, named by their criteria of the knowledge (Sense);
 * a value is the index of its enum, 0 (nothing) is not counted</li>
 * <li>learn counts one encounter: every feature given adds 1 at its value</li>
 * <li>cap (D6): if the counts of a feature, or the encounters, add up to more than the cap, they all shrink by their
 * share to the cap; newer experience counts more, the image stays small</li>
 * </ul>
 * Held by StateAnimal next to the knowledge; written through the write access, read as a copy with a token. The
 * methods are synchronized: the KnowledgeCalculator reads while other threads learn.
 */
public class MaterialImages extends SimProperty {

	/** the features an image holds: colour and the eight features of the appearance */
	public static final Set<KnowledgeFact_Criterion> FEATURES;
	static {
		EnumSet<KnowledgeFact_Criterion> features = EnumSet.noneOf(KnowledgeFact_Criterion.class);
		for (Sense sense : Sense.values()) features.addAll(sense.getFeatures());
		FEATURES = Collections.unmodifiableSet(features);
	}

	private static MaterialImages objectNothing;

	// material -> feature -> value index -> count
	private final Map<Material, EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>>> counts = new EnumMap<>(Material.class);
	private final Map<Material, Double> encounters = new EnumMap<>(Material.class);

	public MaterialImages() {
		super();
		setPropertyName(PropertyName.simobj_materialImages);
	}

	private MaterialImages(MaterialImages original, PropertyProtection protectionOriginal, IAccessToken token) {
		super(protectionOriginal, token);
		setPropertyName(PropertyName.simobj_materialImages);
		synchronized (original) {
			for (Map.Entry<Material, EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>>> material : original.counts.entrySet()) {
				EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>> features = new EnumMap<>(KnowledgeFact_Criterion.class);
				for (Map.Entry<KnowledgeFact_Criterion, TreeMap<Integer, Double>> feature : material.getValue().entrySet()) {
					features.put(feature.getKey(), new TreeMap<>(feature.getValue()));
				}
				this.counts.put(material.getKey(), features);
			}
			this.encounters.putAll(original.encounters);
		}
	}

	public ISimProperty getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new MaterialImages();
			objectNothing.setToObjectNothing();
		}
		return objectNothing;
	}

	@Override
	public boolean checkIsObjectNothing() {
		return this == objectNothing;
	}

	@Override
	public SimProperty copyForProperty(IAccessToken token) {
		return new MaterialImages(this, getPropertyProtection(), token);
	}

	@Override
	public ValueProperty getProperty(IAccessToken token, PropertyName prop, String valueName) {
		return ValueProperty.getInvalid();
	}

	/**
	 * One encounter with the material (D2): every feature of FEATURES with a value above 0 adds 1 at its value; then
	 * the cap (D6). Other criteria and nothing are left out.
	 *
	 * @param features the perceived features: criterion -> index of the value in its enum
	 * @param cap      the largest sum of the counts of a feature and of the encounters, at least 1
	 */
	public void learn(Material material, Map<KnowledgeFact_Criterion, Integer> features, int cap) {
		learn(material, features, 1, cap);
	}

	/**
	 * As learn, but the encounter weighs as many encounters as weight (N6: the trade of a character counts more).
	 *
	 * @param weight at least 1
	 */
	public synchronized void learn(Material material, Map<KnowledgeFact_Criterion, Integer> features, int weight, int cap) {
		if (material == null || material == Material.nothing || weight < 1) return;
		EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>> image = counts.computeIfAbsent(material,
				m -> new EnumMap<>(KnowledgeFact_Criterion.class));
		for (Map.Entry<KnowledgeFact_Criterion, Integer> feature : features.entrySet()) {
			if (!FEATURES.contains(feature.getKey()) || feature.getValue() == null || feature.getValue() <= 0) continue;
			TreeMap<Integer, Double> values = image.computeIfAbsent(feature.getKey(), f -> new TreeMap<>());
			values.merge(feature.getValue(), (double) weight, Double::sum);
			shrinkToCap(values, cap);
		}
		double encountered = encounters.getOrDefault(material, 0.0) + weight;
		encounters.put(material, Math.min(encountered, Math.max(1, cap)));
	}

	private static void shrinkToCap(TreeMap<Integer, Double> values, int cap) {
		double sum = 0;
		for (double count : values.values()) sum += count;
		double limit = Math.max(1, cap);
		if (sum <= limit) return;
		double factor = limit / sum;
		for (Map.Entry<Integer, Double> value : values.entrySet()) value.setValue(value.getValue() * factor);
	}

	/** @return the materials with an image */
	public synchronized Set<Material> materials() {
		return Collections.unmodifiableSet(EnumSet.copyOf(encounters.isEmpty() ? EnumSet.noneOf(Material.class) : encounters.keySet()));
	}

	/** @return true if the being has an image of the material */
	public synchronized boolean knows(Material material) {
		return encounters.containsKey(material);
	}

	/** @return n of D3: the encounters with the material (shrunk to the cap), 0 if unknown */
	public synchronized double encounters(Material material) {
		return encounters.getOrDefault(material, 0.0);
	}

	/** @return the count of the value at the feature of the material, 0 if never met */
	public synchronized double count(Material material, KnowledgeFact_Criterion feature, int value) {
		EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>> image = counts.get(material);
		if (image == null || !image.containsKey(feature)) return 0.0;
		return image.get(feature).getOrDefault(value, 0.0);
	}

	/** @return the sum of the counts of the feature of the material, 0 if never met */
	public synchronized double sum(Material material, KnowledgeFact_Criterion feature) {
		EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>> image = counts.get(material);
		if (image == null || !image.containsKey(feature)) return 0.0;
		double sum = 0;
		for (double count : image.get(feature).values()) sum += count;
		return sum;
	}

	/** @return the counts of the feature of the material: value index -> count, ordered by the index; empty if never met */
	public synchronized Map<Integer, Double> counts(Material material, KnowledgeFact_Criterion feature) {
		EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>> image = counts.get(material);
		if (image == null || !image.containsKey(feature)) return Collections.emptyMap();
		return Collections.unmodifiableMap(new TreeMap<>(image.get(feature)));
	}

	/**
	 * One count of the images, for the table swknldg_materialimage (N6): the encounters with a material stand under the
	 * criterion material with the index of the material as value.
	 */
	public static final class Entry {
		public final Material material;
		public final KnowledgeFact_Criterion criterion;
		public final int value;
		public final double count;

		public Entry(Material material, KnowledgeFact_Criterion criterion, int value, double count) {
			this.material = material;
			this.criterion = criterion;
			this.value = value;
			this.count = count;
		}
	}

	/**
	 * The images as they were saved (build plan M11 N7): the entries with the criterion material give the encounters,
	 * the others the counts. Entries of other criteria than material and FEATURES, of the material nothing and with
	 * a count not above 0 are left out.
	 */
	public static MaterialImages of(List<Entry> entries) {
		MaterialImages images = new MaterialImages();
		for (Entry entry : entries) {
			if (entry == null || entry.material == null || entry.material == Material.nothing || !(entry.count > 0)) continue;
			if (entry.criterion == KnowledgeFact_Criterion.material) {
				images.encounters.put(entry.material, entry.count);
			}
			else if (FEATURES.contains(entry.criterion) && entry.value > 0) {
				images.counts.computeIfAbsent(entry.material, m -> new EnumMap<>(KnowledgeFact_Criterion.class))
						.computeIfAbsent(entry.criterion, f -> new TreeMap<>()).put(entry.value, entry.count);
			}
		}
		return images;
	}

	/** @return all counts and the encounters, ordered by material, criterion and value */
	public synchronized List<Entry> entries() {
		List<Entry> entries = new ArrayList<>();
		for (Map.Entry<Material, Double> material : encounters.entrySet()) {
			Material m = material.getKey();
			entries.add(new Entry(m, KnowledgeFact_Criterion.material, m.getIndex(), material.getValue()));
			EnumMap<KnowledgeFact_Criterion, TreeMap<Integer, Double>> image = counts.get(m);
			if (image == null) continue;
			for (Map.Entry<KnowledgeFact_Criterion, TreeMap<Integer, Double>> feature : image.entrySet()) {
				for (Map.Entry<Integer, Double> value : feature.getValue().entrySet()) {
					entries.add(new Entry(m, feature.getKey(), value.getKey(), value.getValue()));
				}
			}
		}
		return entries;
	}

	@Override
	public synchronized String toString() {
		return "MaterialImages " + counts;
	}
}
