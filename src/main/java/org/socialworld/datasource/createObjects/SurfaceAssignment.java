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

import java.util.function.Function;

import org.socialworld.attributes.properties.Material;

/**
 * Which surface set a new instance gets (appearance and features concept A7a, A7c, build plan B2.5, 2026-12-09),
 * from the template swkind_surfaceset (key + variant -> set):
 * <ol>
 * <li>a human by the key Human, whatever its body build (E1);</li>
 * <li>an item first by {@code <class>/<main material of its composition>}, then by its class;</li>
 * <li>the variant is objectID % number of variants, as for the composition; the right piece of a pair takes the
 * surface of the left one;</li>
 * <li>without a line in surface.csv the surface is the material set of the composition (A7a);</li>
 * <li>without a composition there is no surface.</li>
 * </ol>
 * The simulation saves the result per instance in swstate_appearance.surface_set_id.
 */
public final class SurfaceAssignment {

	/** Where the surface of an instance comes from. */
	public enum Source {
		/** a line of surface.csv */
		catalog,
		/** no line: the material set of the composition */
		composition,
		/** neither a line nor a composition: no surface */
		none
	}

	/** The surface set of an instance and where it comes from. */
	public static final class Choice {
		public final int setID;
		public final Source source;

		Choice(int setID, Source source) {
			this.setID = setID;
			this.source = source;
		}

		@Override
		public String toString() {
			return setID + " (" + source + ")";
		}
	}

	private SurfaceAssignment() {
	}

	/**
	 * @param simpleClassName the simple name of the class of the instance
	 * @param isHuman whether the instance is a human; then the key is Human
	 * @param mainMaterial the main material of its composition, Material.nothing if it has none
	 * @param variantsOfKey the set IDs of the variants of a key in swkind_surfaceset, an empty array for none
	 * @param objectID the ID of the instance
	 * @param compositionSetID the material set of its composition, CompositionAssignment.NO_SET for none
	 * @param partnerSurfaceSetID the surface set of the other piece of a pair, CompositionAssignment.NO_SET for none
	 * @return the surface set; its ID is CompositionAssignment.NO_SET when the source is none
	 */
	public static Choice choose(String simpleClassName, boolean isHuman, Material mainMaterial,
			Function<String, int[]> variantsOfKey, int objectID, int compositionSetID, int partnerSurfaceSetID) {
		int[] variants = variantsOf(simpleClassName, isHuman, mainMaterial, variantsOfKey);
		if (variants.length > 0) {
			int setID = CompositionAssignment.setID(variants, objectID, Material.nothing, null, partnerSurfaceSetID);
			if (setID != CompositionAssignment.NO_SET) return new Choice(setID, Source.catalog);
		}
		if (compositionSetID != CompositionAssignment.NO_SET) return new Choice(compositionSetID, Source.composition);
		return new Choice(CompositionAssignment.NO_SET, Source.none);
	}

	/** @return the variants of the most specific key that has some, an empty array if none has */
	private static int[] variantsOf(String simpleClassName, boolean isHuman, Material mainMaterial,
			Function<String, int[]> variantsOfKey) {
		if (isHuman) return orEmpty(variantsOfKey.apply(SurfaceCatalog.HUMAN_KEY));
		if (mainMaterial != null && mainMaterial != Material.nothing) {
			int[] byMaterial = orEmpty(variantsOfKey.apply(SurfaceCatalog.keyOf(simpleClassName, mainMaterial)));
			if (byMaterial.length > 0) return byMaterial;
		}
		return orEmpty(variantsOfKey.apply(simpleClassName));
	}

	private static int[] orEmpty(int[] ids) {
		return (ids == null) ? new int[0] : ids;
	}
}
