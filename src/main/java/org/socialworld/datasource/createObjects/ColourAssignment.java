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
package org.socialworld.datasource.createObjects;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import org.socialworld.attributes.properties.Material;

/**
 * Which colour set every colour surface of a new instance gets (appearance and features concept A5a, A5b, A5c; build
 * plan B3.5, F1, F4, 2026-12-14), from swkind_colourset (class key + surface + variant -> set, null for natural):
 * <ol>
 * <li>per surface the most exact line: class/material.surface, class.surface, then (for a surface that follows
 * another, F4) the same for the surface it follows, then class/material.all, class.all; the material is the main
 * material of the surface of the instance; a human has the class key Human and no line by material;</li>
 * <li>the variant is objectID % number of variants of the line, so lines of the same length (the phenotypes of a
 * living being) give the k-th alternative on every surface;</li>
 * <li>natural, or no line at all, gives the natural colour set of the surface set of the instance, which has the
 * same ID (F1); without a surface set there is no colour;</li>
 * <li>the right piece of a pair takes the colours of the left one, as for the surface.</li>
 * </ol>
 * Only the choice, without the database; the start saves the result per instance in swstate_appearance.
 */
public final class ColourAssignment {

	/** The colour set of a surface without colour. */
	public static final int NO_SET = CompositionAssignment.NO_SET;

	/** F4, A5b: head, breast, back, tail, legs and arms follow the skin, the beard follows the hair. */
	static final Map<String, String> FOLLOWS;
	static {
		Map<String, String> follows = new HashMap<>();
		for (String surface : new String[] {"head", "breast", "back", "tail", "legs", "arms"}) follows.put(surface, "skin");
		follows.put("beard", "hair");
		FOLLOWS = Collections.unmodifiableMap(follows);
	}

	/** Where the colour of a surface comes from. */
	public enum Source {
		/** an alternative of palette.csv */
		palette,
		/** natural, or no line: the natural colour set of the surface */
		natural,
		/** no surface set, so no natural colour */
		none
	}

	/** The colour sets of the surfaces of an instance, in the order of its surfaces, and where they come from. */
	public static final class Choice {
		private final int[] setIDs;
		private final Source[] sources;

		Choice(int[] setIDs, Source[] sources) {
			this.setIDs = setIDs;
			this.sources = sources;
		}

		public int size() {
			return setIDs.length;
		}

		/** @return the colour set of the i-th surface, NO_SET for none */
		public int setID(int i) {
			return setIDs[i];
		}

		public Source source(int i) {
			return sources[i];
		}

		@Override
		public String toString() {
			StringBuilder text = new StringBuilder();
			for (int i = 0; i < setIDs.length; i++) {
				if (i > 0) text.append(", ");
				text.append(setIDs[i]).append(" (").append(sources[i]).append(')');
			}
			return text.toString();
		}
	}

	private ColourAssignment() {
	}

	/**
	 * @param simpleClassName the simple name of the class of the instance
	 * @param isHuman whether the instance is a human; then the class key is Human
	 * @param mainSurfaceMaterial the main material of its surface set, Material.nothing if it has none
	 * @param surfaces the names of its colour surfaces in the order of its colour property names (PaletteCatalog)
	 * @param variantsOfLine the set IDs of the variants of a line of swkind_colourset (class key, surface), null for
	 *        natural; an empty array or null if there is no such line
	 * @param objectID the ID of the instance
	 * @param surfaceSetID its surface set, NO_SET for none
	 * @param partner the colours of the left piece of the pair for the right piece, null otherwise
	 * @return the colour set of every surface
	 */
	public static Choice choose(String simpleClassName, boolean isHuman, Material mainSurfaceMaterial, List<String> surfaces,
			BiFunction<String, String, Integer[]> variantsOfLine, int objectID, int surfaceSetID, Choice partner) {
		if (partner != null && partner.size() == surfaces.size()) return partner;
		String classKey = isHuman ? PaletteCatalog.HUMAN : simpleClassName;
		String materialKey = (isHuman || mainSurfaceMaterial == null || mainSurfaceMaterial == Material.nothing) ? null
				: classKey + PaletteCatalog.MATERIAL_SEPARATOR + mainSurfaceMaterial.name();
		boolean hasNatural = surfaceSetID >= NaturalColourSets.FIRST_SET_ID && surfaceSetID < NaturalColourSets.MAX_SET_ID;

		int[] setIDs = new int[surfaces.size()];
		Source[] sources = new Source[surfaces.size()];
		for (int i = 0; i < surfaces.size(); i++) {
			Integer[] variants = variantsOf(classKey, materialKey, surfaces.get(i), variantsOfLine);
			Integer setID = (variants.length == 0) ? null : variants[Math.floorMod(objectID, variants.length)];
			if (setID != null) {
				setIDs[i] = setID;
				sources[i] = Source.palette;
			}
			else if (hasNatural) {
				setIDs[i] = surfaceSetID;
				sources[i] = Source.natural;
			}
			else {
				setIDs[i] = NO_SET;
				sources[i] = Source.none;
			}
		}
		return new Choice(setIDs, sources);
	}

	/** @return the variants of the most exact line for the surface, an empty array if there is none */
	private static Integer[] variantsOf(String classKey, String materialKey, String surface,
			BiFunction<String, String, Integer[]> variantsOfLine) {
		String followed = FOLLOWS.get(surface);
		for (String candidate : (followed == null) ? new String[] {surface} : new String[] {surface, followed}) {
			Integer[] found = line(materialKey, candidate, variantsOfLine);
			if (found.length == 0) found = line(classKey, candidate, variantsOfLine);
			if (found.length > 0) return found;
		}
		Integer[] found = line(materialKey, PaletteSets.ALL_SURFACES, variantsOfLine);
		if (found.length == 0) found = line(classKey, PaletteSets.ALL_SURFACES, variantsOfLine);
		return found;
	}

	private static Integer[] line(String key, String surface, BiFunction<String, String, Integer[]> variantsOfLine) {
		if (key == null) return new Integer[0];
		Integer[] found = variantsOfLine.apply(key, surface);
		return (found == null) ? new Integer[0] : found;
	}
}
