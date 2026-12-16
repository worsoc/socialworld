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

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.datasource.createObjects.PaletteCatalog.Alternative;

/**
 * palette.csv and the PaletteCatalog (appearance and features concept A5a, A5b; build plan B3.2, 2026-12-14), without
 * the database.
 */
class PaletteCatalogTest {

	@Test
	void theFileOfTheProject_hasNoProblems_andItsPhenotypesFit() {
		PaletteCatalog catalog = PaletteCatalog.fromFile();
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.keys()).contains("Human.skin", "Human.hair", "Human.eye", "Shirt", "Hat/straw", "Apple");
		assertThat(catalog.get("Human.skin")).hasSameSizeAs(catalog.get("Human.hair")).hasSameSizeAs(catalog.get("Human.eye"));
		assertThat(catalog.get("Human.skin")).noneMatch(alternative -> alternative.natural);
		assertThat(catalog.get("Hat/straw")).hasSize(1).allMatch(alternative -> alternative.natural);
	}

	@Test
	void beerAndWine_haveTheirOwnColours_notTheNaturalOneOfWater() {
		// 2026-12-16: pale, amber or dark beer; red, dark red or white wine
		PaletteCatalog catalog = PaletteCatalog.fromFile();
		assertThat(catalog.get("Beer")).hasSize(3).noneMatch(alternative -> alternative.natural);
		assertThat(catalog.get("Beer").get(0).colours).containsExactly(Colour.goldenrod);
		assertThat(catalog.get("Wine")).hasSize(3).noneMatch(alternative -> alternative.natural);
		assertThat(catalog.get("Wine").get(0).colours).containsExactly(Colour.maroon);
	}

	@Test
	void anAlternative_isAColourSetWithShares_orNatural() {
		PaletteCatalog catalog = PaletteCatalog.parse(Arrays.asList("Cloak;natural|darkgreen:100|gray:70,black:30"));
		assertThat(catalog.getProblems()).isEmpty();
		List<Alternative> cloak = catalog.get("Cloak");
		assertThat(cloak).hasSize(3);
		assertThat(cloak.get(0).natural).isTrue();
		assertThat(cloak.get(1).colours).containsExactly(Colour.darkgreen);
		assertThat(cloak.get(2).colours).containsExactly(Colour.gray, Colour.black);
		assertThat(cloak.get(2).shares).containsExactly(70, 30);
		assertThat(cloak.get(2)).hasToString("gray:70,black:30");
	}

	@Test
	void keys_byClassMaterialAndSurface() {
		PaletteCatalog catalog = PaletteCatalog.parse(Arrays.asList("Hat;black:100", "Hat/straw;natural",
				"Boot.lowerside;dimgray:100", "Hat/felt.upperside;maroon:100"));
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.keys()).containsExactly("Hat", "Hat/straw", "Boot.lowerside", "Hat/felt.upperside");
		assertThat(PaletteCatalog.classOf("Hat/felt.upperside")).isEqualTo("Hat");
		assertThat(PaletteCatalog.classOf("Human.skin")).isEqualTo("Human");
	}

	@Test
	void theSurfaces_areTheEndingsOfThePropertyNames() {
		assertThat(PaletteCatalog.surfaceName(PropertyName.stateAppearance_colourFrontside)).isEqualTo("frontside");
		assertThat(PaletteCatalog.surfaceName(PropertyName.stateAppearance_colourSkin)).isEqualTo("skin");
		assertThat(PaletteCatalog.surfaceName(PropertyName.stateAppearance_surfaceSet)).isNull();
		assertThat(PaletteCatalog.surfaceOf("eye")).isSameAs(PropertyName.stateAppearance_colourEye);
		assertThat(PaletteCatalog.surfaceOf("elbow")).isNull();
		assertThat(PaletteCatalog.surfaceNames()).contains("frontside", "lowerside", "skin", "hair", "beard", "eye", "head",
				"arms").hasSize(20);
	}

	@Test
	void mistakes_areNamed_andTheOtherLinesAreRead() {
		PaletteCatalog catalog = PaletteCatalog.parse(Arrays.asList(
				"Unicorn;white:100",
				"Hat/plasticine;black:100",
				"Hat.elbow;black:100",
				"Shirt;purpleish:100",
				"Dress;white:60,navy:30",
				"Tunic;white:100,white:0",
				"Cloak;navy",
				"Human/skin.hair;black:100",
				"Human.skin;natural|bisque:100",
				"Hood;gray:100",
				"Hood;navy:100",
				"Apple;red:100"));
		assertThat(catalog.getProblems()).hasSize(10);
		assertThat(String.join("\n", catalog.getProblems())).contains("unknown item class Unicorn", "unknown material plasticine",
				"unknown surface elbow", "unknown colour purpleish", "give 90, not 100", "white twice", "expected <colour>:<share>",
				"no line by material", "no natural colour", "Hood twice");
		assertThat(catalog.keys()).containsExactly("Hood", "Apple");
	}

	@Test
	void thePhenotypesOfALivingBeing_needLinesOfTheSameLength() {
		PaletteCatalog catalog = PaletteCatalog.parse(Arrays.asList("Human.skin;bisque:100|peru:100",
				"Human.hair;black:100"));
		assertThat(catalog.getProblems()).hasSize(1);
		assertThat(catalog.getProblems().get(0)).startsWith("Human.hair: 1 alternatives, the other lines of Human have 2");
	}
}
