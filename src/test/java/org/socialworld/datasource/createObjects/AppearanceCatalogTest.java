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
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Hardness;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialAppearance;
import org.socialworld.attributes.properties.Smell;
import org.socialworld.attributes.properties.Smoothness;
import org.socialworld.attributes.properties.Sound;
import org.socialworld.attributes.properties.Temperature;
import org.socialworld.attributes.properties.Wetness;

/**
 * The catalog of the appearance of the materials (appearance and features concept A4, build plan B1.6, 2026-12-08):
 * appearance.csv has exactly one line for every material but nothing, and lines with a mistake are named.
 */
class AppearanceCatalogTest {

	private static List<String> lineProblems(AppearanceCatalog catalog) {
		return catalog.getProblems().stream().filter(p -> p.startsWith("line")).collect(Collectors.toList());
	}

	@Test
	void theCatalog_isReadWithoutProblems_andHasEveryMaterialButNothing() {
		AppearanceCatalog catalog = AppearanceCatalog.fromFile();
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.materials()).hasSize(Material.values().length - 1).doesNotContain(Material.nothing);
	}

	@Test
	void theValuesOfTheFile_areRead() {
		AppearanceCatalog catalog = AppearanceCatalog.fromFile();
		MaterialAppearance iron = catalog.get(Material.iron);
		assertThat(iron.colour).isSameAs(Colour.dimgray);
		assertThat(iron.gloss).isSameAs(Gloss.satin);
		assertThat(iron.hardness).isSameAs(Hardness.hard);
		assertThat(iron.temperature).isSameAs(Temperature.cold);
		assertThat(iron.sound).isSameAs(Sound.clinking);
		// a liquid has no smoothness and no hardness
		MaterialAppearance water = catalog.get(Material.water);
		assertThat(water.wetness).isSameAs(Wetness.wet);
		assertThat(water.smoothness).isSameAs(Smoothness.nothing);
		assertThat(water.hardness).isSameAs(Hardness.nothing);
		// the new stuff of build plan B1.1
		assertThat(catalog.get(Material.ice).smoothness).isSameAs(Smoothness.slippery);
		assertThat(catalog.get(Material.leaves).sound).isSameAs(Sound.rustling);
		assertThat(catalog.get(Material.skin).temperature).isSameAs(Temperature.warm);
		assertThat(catalog.get(Material.nothing)).isNull();
	}

	@Test
	void aLine_isRead_andNothingStandsForAFeatureThatDoesNotApply() {
		AppearanceCatalog catalog = AppearanceCatalog.parse(Arrays.asList(
				"# a comment", "",
				" wood ; tan ;matte;dry;grippy;firm;lukewarm;silent;fresh",
				"water;lightcyan;mirror;wet;nothing;nothing;cool;splashing;odourless"));
		assertThat(lineProblems(catalog)).isEmpty();
		assertThat(catalog.get(Material.wood).colour).isSameAs(Colour.tan);
		assertThat(catalog.get(Material.wood).smell).isSameAs(Smell.fresh);
		assertThat(catalog.get(Material.water).hardness).isSameAs(Hardness.nothing);
		// the other materials have no line
		assertThat(catalog.getProblems()).contains("no line for the material iron");
	}

	@Test
	void linesWithAMistake_areLeftOut_andNamed() {
		AppearanceCatalog catalog = AppearanceCatalog.parse(Arrays.asList(
				"wood;tan;matte;dry;grippy;firm;lukewarm;silent",
				"unobtainium;tan;matte;dry;grippy;firm;lukewarm;silent;fresh",
				"iron;nothing;satin;dry;smooth;hard;cold;clinking;odourless",
				"stone;gray;shiny;dry;rough;hard;cold;silent;smelly",
				"clay;sienna;matte;damp;grippy;yielding;cool;silent;musty",
				"clay;sienna;matte;damp;grippy;yielding;cool;silent;musty"));
		List<String> problems = lineProblems(catalog);
		assertThat(problems).hasSize(5);
		assertThat(problems.get(0)).contains("line 1").contains("expected");
		assertThat(problems.get(1)).contains("unknown material unobtainium");
		assertThat(problems.get(2)).contains("unknown colour nothing");
		assertThat(problems.get(3)).contains("unknown gloss shiny").contains("smell smelly");
		assertThat(problems.get(4)).contains("line 6").contains("clay twice");
		assertThat(catalog.materials()).containsExactly(Material.clay);
	}
}
