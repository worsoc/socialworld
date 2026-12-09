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

import org.socialworld.datasource.createObjects.CompositionSets.KindRow;
import org.socialworld.datasource.createObjects.CompositionSets.SetRow;
import org.socialworld.datasource.createObjects.CompositionVariants.Variant;

/**
 * What the button "Oberflächen aus Katalog" writes (appearance and features concept A7, build plan B2.3, 2026-12-09):
 * the variants of every key of surface.csv as material sets from ID 1000 on, behind the sets of the composition, and
 * the coupling key + variant -> set ID for swkind_surfaceset. The variants are made as for the composition
 * (CompositionVariants: five per key, the alternatives take turns, the spread drawn from the key). Only the plan,
 * without the database; the PropertySetCreationTool writes it.
 */
public final class SurfaceSets {

	/** The sets of the surfaces start here; below are the sets of the composition (CompositionSets, 100 .. 999). */
	public static final int FIRST_SET_ID = CompositionSets.MAX_SET_ID;
	/** TableMaterialSet holds sets up to this ID (exclusive). */
	public static final int MAX_SET_ID = 2000;

	public final List<SetRow> sets;
	public final List<KindRow> kinds;
	public final int lastSetID;

	private SurfaceSets(List<SetRow> sets, List<KindRow> kinds, int lastSetID) {
		this.sets = Collections.unmodifiableList(sets);
		this.kinds = Collections.unmodifiableList(kinds);
		this.lastSetID = lastSetID;
	}

	/** The sets and couplings of the catalog, in the order of the file. */
	public static SurfaceSets plan(SurfaceCatalog catalog) {
		List<SetRow> sets = new ArrayList<>();
		List<KindRow> kinds = new ArrayList<>();
		int setID = FIRST_SET_ID;
		for (String key : catalog.keys()) {
			List<Variant> variants = CompositionVariants.of(key, catalog.get(key));
			for (int number = 0; number < variants.size(); number++) {
				Variant variant = variants.get(number);
				for (int i = 0; i < variant.materials.size(); i++) {
					sets.add(new SetRow(setID, i + 1, variant.materials.get(i).getIndex(), variant.shares.get(i)));
				}
				kinds.add(new KindRow(key, number, setID));
				setID++;
			}
		}
		return new SurfaceSets(sets, kinds, setID - 1);
	}

	/** false if the sets would not fit into TableMaterialSet. */
	public boolean fits() {
		return lastSetID < MAX_SET_ID;
	}
}
