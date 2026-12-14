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
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.createObjects.NaturalColourSets.SurfaceRow;
import org.socialworld.datasource.createObjects.PaletteSets.ColourRow;
import org.socialworld.datasource.createObjects.PaletteSets.KindRow;

/**
 * The plan of the colour sets (appearance and features concept A5a, A5c to A5f; build plan B3.3, F1, F2, F7,
 * 2026-12-14): the palette sets from 2000 on with the rows of swkind_colourset, and the natural colour sets with the
 * IDs of their surface sets. Without the database.
 */
class ColourSetsTest {

	@Test
	void thePaletteOfTheProject_givesSetsFrom2000_andOneKindRowPerAlternative() {
		PaletteCatalog catalog = PaletteCatalog.fromFile();
		PaletteSets plan = PaletteSets.plan(catalog);
		int alternatives = 0;
		for (String key : catalog.keys()) alternatives += catalog.get(key).size();
		assertThat(plan.kinds).hasSize(alternatives);
		assertThat(plan.fits()).isTrue();
		assertThat(plan.sets.get(0).setID).isEqualTo(PaletteSets.FIRST_SET_ID).isEqualTo(2000);
		assertThat(plan.sets).allMatch(row -> row.setID >= 2000 && row.setID <= plan.lastSetID);
		long humanRows = plan.kinds.stream().filter(row -> row.classKey.equals("Human")).count();
		assertThat(humanRows).isEqualTo(18);	// skin, hair, eye, 6 phenotypes each
		assertThat(plan.kinds).filteredOn(row -> row.classKey.equals("Human")).allMatch(row -> row.setID != null);
	}

	@Test
	void natural_hasNoSet_andTheSurfaceComesFromTheKey() {
		PaletteSets plan = PaletteSets.plan(PaletteCatalog.parse(Arrays.asList("Hat;natural|black:100",
				"Hat/straw;natural", "Boot.lowerside;gray:70,black:30")));
		List<KindRow> kinds = plan.kinds;
		assertThat(kinds).hasSize(4);
		assertThat(text(kinds.get(0))).isEqualTo("Hat all 0 null");
		assertThat(text(kinds.get(1))).isEqualTo("Hat all 1 2000");
		assertThat(text(kinds.get(2))).isEqualTo("Hat/straw all 0 null");
		assertThat(text(kinds.get(3))).isEqualTo("Boot lowerside 0 2001");
		assertThat(plan.sets).hasSize(3);
		ColourRow gray = plan.sets.get(1);
		assertThat(gray.setID).isEqualTo(2001);
		assertThat(gray.lfdNr).isEqualTo(1);
		assertThat(gray.colour).isEqualTo(Colour.gray.getIndex());
		assertThat(gray.share).isEqualTo(70);
		assertThat(plan.lastSetID).isEqualTo(2001);
	}

	private static String text(KindRow row) {
		return row.classKey + " " + row.surface + " " + row.variant + " " + row.setID;
	}

	@Test
	void theNaturalColourSet_hasTheIdOfItsSurfaceSet_andTheColoursOfItsMaterialsByShare() {
		AppearanceCatalog appearance = AppearanceCatalog.fromFile();
		NaturalColourSets plan = NaturalColourSets.plan(Arrays.asList(
				new SurfaceRow(1003, Material.leather, 90), new SurfaceRow(1003, Material.wood, 5),
				new SurfaceRow(1003, Material.iron, 5)), material -> appearance.get(material).colour);
		assertThat(plan.problems).isEmpty();
		assertThat(plan.count).isEqualTo(1);
		assertThat(texts(plan.sets)).containsExactly("1003/1 sienna 90", "1003/2 tan 5", "1003/3 dimgray 5");
	}

	@Test
	void materialsOfTheSameNaturalColour_areAddedUp() {
		NaturalColourSets plan = NaturalColourSets.plan(Arrays.asList(
				new SurfaceRow(100, Material.iron, 60), new SurfaceRow(100, Material.wood, 30),
				new SurfaceRow(100, Material.steel, 10)), material -> material == Material.wood ? Colour.tan : Colour.dimgray);
		assertThat(texts(plan.sets)).containsExactly("100/1 dimgray 70", "100/2 tan 30");
	}

	@Test
	void aSetOutsideTheRange_orAMaterialWithoutNaturalColour_isLeftOutAndNamed() {
		NaturalColourSets plan = NaturalColourSets.plan(Arrays.asList(
				new SurfaceRow(44, Material.iron, 100),
				new SurfaceRow(2000, Material.iron, 100),
				new SurfaceRow(200, Material.iron, 50), new SurfaceRow(200, Material.wood, 50),
				new SurfaceRow(300, Material.iron, 100)), material -> material == Material.wood ? null : Colour.dimgray);
		assertThat(plan.problems).hasSize(3);
		assertThat(String.join("\n", plan.problems)).contains("44 is outside 100 .. 1999", "2000 is outside",
				"surface set 200: no natural colour for wood");
		assertThat(plan.count).isEqualTo(1);
		assertThat(texts(plan.sets)).containsExactly("300/1 dimgray 100");
	}

	private static List<String> texts(List<ColourRow> rows) {
		List<String> texts = new ArrayList<>();
		for (ColourRow row : rows) texts.add(row.setID + "/" + row.lfdNr + " " + Colour.getName(row.colour).name() + " " + row.share);
		return texts;
	}
}
