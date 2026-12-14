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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.socialworld.datasource.createObjects.PaletteCatalog.Alternative;

/**
 * What the button "Farbpaletten aus Katalog" writes for palette.csv (appearance and features concept A5a, build plan
 * B3.3, F1, F7, 2026-12-14): every alternative of a line that is no {@code natural} becomes a colour set from ID 2000
 * on, and every alternative a row of swkind_colourset (class key, surface, variant, set ID; the set ID null for
 * natural). Unlike the composition there is no spread: a line has as many variants as alternatives. Only the plan,
 * without the database; the PropertySetCreationTool writes it.
 */
public final class PaletteSets {

	/** The palette sets start here; 100 .. 1999 are the natural colour sets, with the IDs of their surface sets (F1). */
	public static final int FIRST_SET_ID = 2000;
	/** TableColourSet holds sets up to this ID (exclusive, F2). */
	public static final int MAX_SET_ID = 4000;
	/** The surface of a line for all surfaces of the class. */
	public static final String ALL_SURFACES = "all";

	/** One row of swset_colour. */
	public static final class ColourRow {
		public final int setID;
		public final int lfdNr;
		public final int colour;
		public final int share;

		public ColourRow(int setID, int lfdNr, int colour, int share) {
			this.setID = setID;
			this.lfdNr = lfdNr;
			this.colour = colour;
			this.share = share;
		}
	}

	/** One row of swkind_colourset; setID null for natural. */
	public static final class KindRow {
		public final String classKey;
		public final String surface;
		public final int variant;
		public final Integer setID;

		KindRow(String classKey, String surface, int variant, Integer setID) {
			this.classKey = classKey;
			this.surface = surface;
			this.variant = variant;
			this.setID = setID;
		}
	}

	public final List<ColourRow> sets;
	public final List<KindRow> kinds;
	/** the last set ID used, FIRST_SET_ID - 1 if there is none */
	public final int lastSetID;

	private PaletteSets(List<ColourRow> sets, List<KindRow> kinds, int lastSetID) {
		this.sets = Collections.unmodifiableList(sets);
		this.kinds = Collections.unmodifiableList(kinds);
		this.lastSetID = lastSetID;
	}

	/** The sets and the rows of swkind_colourset of the catalog, in the order of the file. */
	public static PaletteSets plan(PaletteCatalog catalog) {
		List<ColourRow> sets = new ArrayList<>();
		List<KindRow> kinds = new ArrayList<>();
		int setID = FIRST_SET_ID;
		for (String key : catalog.keys()) {
			String classKey = classKeyOf(key);
			String surface = surfaceOf(key);
			List<Alternative> alternatives = catalog.get(key);
			for (int variant = 0; variant < alternatives.size(); variant++) {
				Alternative alternative = alternatives.get(variant);
				if (alternative.natural) {
					kinds.add(new KindRow(classKey, surface, variant, null));
					continue;
				}
				for (int i = 0; i < alternative.colours.size(); i++) {
					sets.add(new ColourRow(setID, i + 1, alternative.colours.get(i).getIndex(), alternative.shares.get(i)));
				}
				kinds.add(new KindRow(classKey, surface, variant, setID));
				setID++;
			}
		}
		return new PaletteSets(sets, kinds, setID - 1);
	}

	/** @return the key without its surface: Hat/felt of Hat/felt.upperside */
	static String classKeyOf(String key) {
		int dot = key.indexOf(PaletteCatalog.SURFACE_SEPARATOR);
		return (dot < 0) ? key : key.substring(0, dot);
	}

	/** @return the surface of the key, ALL_SURFACES if it has none */
	static String surfaceOf(String key) {
		int dot = key.indexOf(PaletteCatalog.SURFACE_SEPARATOR);
		return (dot < 0) ? ALL_SURFACES : key.substring(dot + PaletteCatalog.SURFACE_SEPARATOR.length());
	}

	/** false if the sets would not fit into TableColourSet. */
	public boolean fits() {
		return lastSetID < MAX_SET_ID;
	}
}
