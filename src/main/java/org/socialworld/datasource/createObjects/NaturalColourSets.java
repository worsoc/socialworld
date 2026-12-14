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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.createObjects.PaletteSets.ColourRow;

/**
 * The natural colour sets (appearance and features concept A5c to A5f, A7b; build plan B3.3, F1, 2026-12-14): for
 * every surface set the colour set of the natural colours of its materials, by share. Surface leather 90, wood 5,
 * iron 5 gives sienna 90, tan 5, dimgray 5; materials of the same natural colour are added up. The natural colour
 * set has the ID of its surface set (F1), so the start finds it without a coupling table (A5d). Only the plan, without
 * the database: the PropertySetCreationTool reads the surface sets (100 .. 1999 in swset_material) and writes it.
 */
public final class NaturalColourSets {

	/** The surface sets, and so the natural colour sets, are in this range (composition 100 .. 999, surface.csv 1000 .. 1999). */
	public static final int FIRST_SET_ID = CompositionSets.FIRST_SET_ID;
	public static final int MAX_SET_ID = PaletteSets.FIRST_SET_ID;

	/** One row of a surface set in swset_material. */
	public static final class SurfaceRow {
		public final int setID;
		public final Material material;
		public final int share;

		public SurfaceRow(int setID, Material material, int share) {
			this.setID = setID;
			this.material = material;
			this.share = share;
		}
	}

	public final List<ColourRow> sets;
	/** how many natural colour sets */
	public final int count;
	public final List<String> problems;

	private NaturalColourSets(List<ColourRow> sets, int count, List<String> problems) {
		this.sets = Collections.unmodifiableList(sets);
		this.count = count;
		this.problems = Collections.unmodifiableList(problems);
	}

	/**
	 * @param surfaceRows the rows of the surface sets, in the order of set ID and lfd_nr
	 * @param naturalColour the natural colour of a material (appearance.csv), null if it has none
	 * @return the natural colour sets; a set with a material without natural colour, or outside 100 .. 1999, is left
	 *         out and named
	 */
	public static NaturalColourSets plan(List<SurfaceRow> surfaceRows, Function<Material, Colour> naturalColour) {
		Map<Integer, Map<Colour, Integer>> bySet = new LinkedHashMap<>();
		List<String> problems = new ArrayList<>();
		List<Integer> wrong = new ArrayList<>();
		for (SurfaceRow row : surfaceRows) {
			if (row.setID < FIRST_SET_ID || row.setID >= MAX_SET_ID) {
				if (!wrong.contains(row.setID)) problems.add("surface set " + row.setID + " is outside " + FIRST_SET_ID + " .. " + (MAX_SET_ID - 1));
				wrong.add(row.setID);
				continue;
			}
			Colour colour = naturalColour.apply(row.material);
			if (colour == null || colour == Colour.nothing) {
				if (!wrong.contains(row.setID)) problems.add("surface set " + row.setID + ": no natural colour for " + row.material);
				wrong.add(row.setID);
				continue;
			}
			bySet.computeIfAbsent(row.setID, id -> new LinkedHashMap<>()).merge(colour, row.share, Integer::sum);
		}
		List<ColourRow> sets = new ArrayList<>();
		int count = 0;
		for (Map.Entry<Integer, Map<Colour, Integer>> set : bySet.entrySet()) {
			if (wrong.contains(set.getKey())) continue;
			int lfdNr = 0;
			for (Map.Entry<Colour, Integer> colour : set.getValue().entrySet()) {
				sets.add(new ColourRow(set.getKey(), ++lfdNr, colour.getKey().getIndex(), colour.getValue()));
			}
			count++;
		}
		return new NaturalColourSets(sets, count, problems);
	}
}
