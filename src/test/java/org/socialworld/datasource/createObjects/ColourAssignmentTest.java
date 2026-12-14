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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.createObjects.ColourAssignment.Choice;
import org.socialworld.datasource.createObjects.ColourAssignment.Source;

/**
 * Which colour set every surface of a new instance gets (appearance and features concept A5a, A5b; build plan B3.5,
 * 2026-12-14), without the database: the lines of swkind_colourset are made by PaletteSets from a small palette, as
 * the button writes them.
 */
class ColourAssignmentTest {

	private static final List<String> ITEM = Arrays.asList("frontside", "backside", "leftside", "rightside", "upperside", "lowerside");
	private static final List<String> HUMAN = Arrays.asList("head", "breast", "back", "tail", "legs", "arms", "skin", "hair", "beard", "eye");

	/** The lines of swkind_colourset for the palette, as getColourSetIDs gives them. */
	private static BiFunction<String, String, Integer[]> lines(String... palette) {
		PaletteSets plan = PaletteSets.plan(PaletteCatalog.parse(Arrays.asList(palette)));
		Map<String, List<Integer>> lines = new HashMap<>();
		for (PaletteSets.KindRow row : plan.kinds) lines.computeIfAbsent(row.classKey + "." + row.surface, k -> new ArrayList<>()).add(row.setID);
		return (classKey, surface) -> {
			List<Integer> ids = lines.get(classKey + "." + surface);
			return (ids == null) ? new Integer[0] : ids.toArray(new Integer[0]);
		};
	}

	@Test
	void aClassWithAPalette_drawsItsVariantByTheObjectID_forAllSurfaces() {
		BiFunction<String, String, Integer[]> lines = lines("Shirt;natural|white:100|navy:100");	// natural, 2000, 2001
		Choice natural = ColourAssignment.choose("Shirt", false, Material.linen, ITEM, lines, 30000, 150, null);
		assertThat(natural.toString()).startsWith("150 (natural), 150 (natural)");
		Choice white = ColourAssignment.choose("Shirt", false, Material.linen, ITEM, lines, 30001, 150, null);
		Choice navy = ColourAssignment.choose("Shirt", false, Material.linen, ITEM, lines, 30002, 150, null);
		for (int i = 0; i < ITEM.size(); i++) {
			assertThat(white.setID(i)).isEqualTo(2000);
			assertThat(white.source(i)).isSameAs(Source.palette);
			assertThat(navy.setID(i)).isEqualTo(2001);
		}
	}

	@Test
	void withoutALine_theNaturalColourSetHasTheIdOfTheSurfaceSet_andWithoutASurfaceThereIsNone() {
		BiFunction<String, String, Integer[]> lines = lines("Shirt;white:100");
		Choice knife = ColourAssignment.choose("Knife", false, Material.steel, ITEM, lines, 30005, 412, null);
		assertThat(knife.setID(0)).isEqualTo(412);
		assertThat(knife.source(5)).isSameAs(Source.natural);
		Choice nothing = ColourAssignment.choose("Knife", false, Material.nothing, ITEM, lines, 30005, ColourAssignment.NO_SET, null);
		assertThat(nothing.setID(0)).isEqualTo(ColourAssignment.NO_SET);
		assertThat(nothing.source(0)).isSameAs(Source.none);
	}

	@Test
	void theMostExactLineWins_classMaterialBeforeClass_surfaceBeforeAll() {
		BiFunction<String, String, Integer[]> lines = lines("Hat;black:100", "Hat/straw;natural",
				"Hat.lowerside;gray:100", "Hat/felt.upperside;maroon:100");	// black 2000, gray 2001, maroon 2002
		Choice straw = ColourAssignment.choose("Hat", false, Material.straw, ITEM, lines, 30010, 160, null);
		assertThat(straw.setID(0)).isEqualTo(160);				// Hat/straw: natural
		assertThat(straw.setID(5)).isEqualTo(2001);				// Hat.lowerside before Hat/straw (all)
		Choice felt = ColourAssignment.choose("Hat", false, Material.felt, ITEM, lines, 30011, 170, null);
		assertThat(felt.setID(4)).isEqualTo(2002);				// Hat/felt.upperside
		assertThat(felt.setID(5)).isEqualTo(2001);				// Hat.lowerside
		assertThat(felt.setID(0)).isEqualTo(2000);				// Hat (all)
	}

	@Test
	void aHuman_getsOnePhenotype_andTheOtherSurfacesFollowSkinAndHair() {
		BiFunction<String, String, Integer[]> lines = lines("Human.skin;bisque:100|peru:100",
				"Human.hair;wheat:100|black:100", "Human.eye;lightblue:100|saddlebrown:100");
		// skin 2000, 2001; hair 2002, 2003; eye 2004, 2005
		Choice second = ColourAssignment.choose("Human", true, Material.skin, HUMAN, lines, 7, 1003, null);
		assertThat(second.toString()).isEqualTo("2001 (palette), 2001 (palette), 2001 (palette), 2001 (palette), 2001 (palette), "
				+ "2001 (palette), 2001 (palette), 2003 (palette), 2003 (palette), 2005 (palette)");
		Choice first = ColourAssignment.choose("Human", true, Material.skin, HUMAN, lines, 8, 1003, null);
		assertThat(first.setID(6)).isEqualTo(2000);
		assertThat(first.setID(7)).isEqualTo(2002);
		assertThat(first.setID(9)).isEqualTo(2004);
	}

	@Test
	void theRightPieceOfAPair_takesTheColoursOfTheLeftOne() {
		BiFunction<String, String, Integer[]> lines = lines("Glove;natural|black:100");
		Choice left = ColourAssignment.choose("Glove", false, Material.leather, ITEM, lines, 30021, 1005, null);
		Choice right = ColourAssignment.choose("Glove", false, Material.leather, ITEM, lines, 30022, 1005, left);
		assertThat(left.setID(0)).isEqualTo(2000);
		assertThat(right).isSameAs(left);
	}
}
