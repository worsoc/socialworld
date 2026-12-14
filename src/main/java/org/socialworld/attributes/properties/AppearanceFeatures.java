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
package org.socialworld.attributes.properties;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The formula of the appearance (appearance and features concept A2, A5, build plan B1.7, 2026-12-08): from the
 * materials of a surface with their shares it makes the sets of the features and the natural colour set, and from a
 * colour set the brightness. It is the same for all, objects and ground alike; the values of the materials come from
 * the table of the appearance (appearance.csv), handed in as a function.
 * <p>
 * Every material gives its share to the value it has for a feature; materials with the same value add up. A material
 * with nothing for a feature (water has no hardness) gives nothing to that set, so the shares of a set may add up to
 * less than 100 and its main value comes from what is there (E4). A material without a line in the table gives
 * nothing at all.
 */
public final class AppearanceFeatures {

	/** Below this perceived brightness (0 .. 255) a colour is dark (E2). */
	public static final int DARK_BELOW = 85;
	/** From this perceived brightness on a colour is bright (E2). */
	public static final int BRIGHT_FROM = 170;

	private final ColourSet colours = new ColourSet();
	private final GlossSet glosses = new GlossSet();
	private final WetnessSet wetnesses = new WetnessSet();
	private final SmoothnessSet smoothnesses = new SmoothnessSet();
	private final HardnessSet hardnesses = new HardnessSet();
	private final TemperatureSet temperatures = new TemperatureSet();
	private final SoundSet sounds = new SoundSet();
	private final SmellSet smells = new SmellSet();

	private AppearanceFeatures() {
	}

	/**
	 * @param shares the materials of the surface with their shares in percent
	 * @param table the appearance of a material, null for a material without a line
	 * @return the sets of the features and the natural colour set of this surface
	 */
	public static AppearanceFeatures of(Map<Material, Integer> shares, Function<Material, MaterialAppearance> table) {
		Map<Colour, Integer> colour = new EnumMap<>(Colour.class);
		Map<Gloss, Integer> gloss = new EnumMap<>(Gloss.class);
		Map<Wetness, Integer> wetness = new EnumMap<>(Wetness.class);
		Map<Smoothness, Integer> smoothness = new EnumMap<>(Smoothness.class);
		Map<Hardness, Integer> hardness = new EnumMap<>(Hardness.class);
		Map<Temperature, Integer> temperature = new EnumMap<>(Temperature.class);
		Map<Sound, Integer> sound = new EnumMap<>(Sound.class);
		Map<Smell, Integer> smell = new EnumMap<>(Smell.class);

		for (Map.Entry<Material, Integer> entry : shares.entrySet()) {
			Integer share = entry.getValue();
			if (entry.getKey() == Material.nothing || share == null || share <= 0) continue;
			MaterialAppearance appearance = table.apply(entry.getKey());
			if (appearance == null) continue;
			sum(colour, appearance.colour, Colour.nothing, share);
			sum(gloss, appearance.gloss, Gloss.nothing, share);
			sum(wetness, appearance.wetness, Wetness.nothing, share);
			sum(smoothness, appearance.smoothness, Smoothness.nothing, share);
			sum(hardness, appearance.hardness, Hardness.nothing, share);
			sum(temperature, appearance.temperature, Temperature.nothing, share);
			sum(sound, appearance.sound, Sound.nothing, share);
			sum(smell, appearance.smell, Smell.nothing, share);
		}

		AppearanceFeatures features = new AppearanceFeatures();
		fill(features.colours, colour);
		fill(features.glosses, gloss);
		fill(features.wetnesses, wetness);
		fill(features.smoothnesses, smoothness);
		fill(features.hardnesses, hardness);
		fill(features.temperatures, temperature);
		fill(features.sounds, sound);
		fill(features.smells, smell);
		return features;
	}

	/**
	 * The features of a surface set as StateAppearance holds it (build plan B2.6, 2026-12-09): the materials of the set
	 * with their shares of the area; the object nothing and an empty set give empty sets of features.
	 */
	public static AppearanceFeatures of(MaterialSet surface, Function<Material, MaterialAppearance> table) {
		Map<Material, Integer> shares = new EnumMap<>(Material.class);
		if (surface != null) {
			for (PairMemberPortion pair : surface.getPairs()) {
				if (pair.getProperty() instanceof Material) shares.merge((Material) pair.getProperty(), pair.getPortion(), Integer::sum);
			}
		}
		return of(shares, table);
	}

	private static <E extends Enum<E>> void sum(Map<E, Integer> sums, E value, E nothing, int share) {
		if (value == null || value == nothing) return;
		sums.merge(value, share, Integer::sum);
	}

	// in the order of the enum, so that of two values with the same share the lower one is the main value
	private static <E extends Enum<E> & IEnumProperty> void fill(PropPortionSet set, Map<E, Integer> sums) {
		for (Map.Entry<E, Integer> entry : sums.entrySet()) set.add(entry.getKey(), entry.getValue());
	}

	/** The natural colour set: the natural colours of the materials by their shares (A5f). */
	public ColourSet getNaturalColourSet() { return colours; }
	public GlossSet getGlossSet() { return glosses; }
	public WetnessSet getWetnessSet() { return wetnesses; }
	public SmoothnessSet getSmoothnessSet() { return smoothnesses; }
	public HardnessSet getHardnessSet() { return hardnesses; }
	public TemperatureSet getTemperatureSet() { return temperatures; }
	public SoundSet getSoundSet() { return sounds; }
	public SmellSet getSmellSet() { return smells; }

	///////////////////////////////////////////////////////////////////////////////////////////
	////////////////////////////////    brightness    //////////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * @return the perceived brightness of the colour, 0 .. 255: 0.299 red + 0.587 green + 0.114 blue (E2)
	 */
	public static int brightnessValueOf(Colour colour) {
		return (int) Math.round(0.299 * colour.getRed() + 0.587 * colour.getGreen() + 0.114 * colour.getBlue());
	}

	/** @return the level of a perceived brightness 0 .. 255: below 85 dark, from 170 on bright, else medium (E2) */
	public static Brightness brightnessOf(int value) {
		if (value < DARK_BELOW) return Brightness.dark;
		if (value >= BRIGHT_FROM) return Brightness.bright;
		return Brightness.medium;
	}

	/**
	 * @return the brightness of a colour set: the perceived brightness of its colours weighted by their shares (E2);
	 *         nothing for a set without colours
	 */
	public static Brightness brightnessOf(ColourSet colourSet) {
		long weighted = 0;
		long total = 0;
		for (PairMemberPortion pair : colourSet.getPairs()) {
			if (!(pair.getProperty() instanceof Colour) || pair.getProperty() == Colour.nothing) continue;
			int share = pair.getPortion();
			if (share <= 0) continue;
			weighted += (long) brightnessValueOf((Colour) pair.getProperty()) * share;
			total += share;
		}
		if (total == 0) return Brightness.nothing;
		return brightnessOf((int) Math.round((double) weighted / total));
	}

	/**
	 * The brightness of all colour surfaces of an object (build plan B3.7, F5, 2026-12-14): every colour of every
	 * surface gives its share to the level of its brightness; every surface with colours counts the same, so the
	 * sums are divided by the number of such surfaces and stay in percent (rounded). Surfaces without colours count
	 * nothing; without any colour the set is empty.
	 */
	public static BrightnessSet brightnessSetOf(List<ColourSet> surfaces) {
		Map<Brightness, Integer> sums = new EnumMap<>(Brightness.class);
		int surfacesWithColour = 0;
		for (ColourSet surface : surfaces) {
			if (surface == null) continue;
			boolean hasColour = false;
			for (PairMemberPortion pair : surface.getPairs()) {
				if (!(pair.getProperty() instanceof Colour) || pair.getProperty() == Colour.nothing || pair.getPortion() <= 0) continue;
				sums.merge(brightnessOf(brightnessValueOf((Colour) pair.getProperty())), pair.getPortion(), Integer::sum);
				hasColour = true;
			}
			if (hasColour) surfacesWithColour++;
		}
		BrightnessSet set = new BrightnessSet();
		for (Map.Entry<Brightness, Integer> entry : sums.entrySet()) {
			set.add(entry.getKey(), (int) Math.round((double) entry.getValue() / surfacesWithColour));
		}
		return set;
	}

	/**
	 * @return the brightness of the main colour of a colour set (F5: the main value of the brightness of an object is
	 *         that of its main colour), nothing without colour
	 */
	public static Brightness mainBrightnessOf(ColourSet colourSet) {
		Object main = (colourSet == null) ? null : colourSet.getMain();
		if (!(main instanceof Colour) || main == Colour.nothing) return Brightness.nothing;
		return brightnessOf(brightnessValueOf((Colour) main));
	}
}
