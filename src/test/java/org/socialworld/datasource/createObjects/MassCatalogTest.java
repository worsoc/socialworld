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
import org.socialworld.attributes.BodyBuild;
import org.socialworld.objects.Item;
import org.socialworld.objects.concrete.ConcreteItemClasses;

/**
 * The catalog of the typical mass (mass concept D4, D6, step 3, 2026-11-27): mass.csv has a line for every concrete
 * item class and every body build, the same keys as composition.csv, and lines with a mistake are named.
 */
class MassCatalogTest {

	@Test
	void theCatalog_isReadWithoutProblems() {
		assertThat(MassCatalog.fromFile().getProblems()).isEmpty();
	}

	@Test
	void everyConcreteItemClass_andEveryBodyBuild_hasItsMass_andTheCatalogNoOther() throws Exception {
		MassCatalog catalog = MassCatalog.fromFile();
		List<String> expected = new ArrayList<>();
		for (Class<? extends Item> type : ConcreteItemClasses.find()) expected.add(type.getSimpleName());
		for (BodyBuild build : BodyBuild.values()) expected.add(CompositionCatalog.humanKey(build));
		expected.addAll(CompositionCatalogTest.START_ANIMALS);	// animal plan B1 (2026-12-21)

		assertThat(catalog.classNames()).containsExactlyInAnyOrderElementsOf(expected);
		// the same keys as the composition, so every instance that gets a composition gets a mass too
		assertThat(catalog.classNames()).containsExactlyInAnyOrderElementsOf(CompositionCatalog.fromFile().classNames());
	}

	@Test
	void theOldMasses_areTakenOver() {
		MassCatalog catalog = MassCatalog.fromFile();
		assertThat(catalog.get("Hammer").grams).isEqualTo(800);
		assertThat(catalog.get("Axe").grams).isEqualTo(1800);
		assertThat(catalog.get("Knife").grams).isEqualTo(150);
		assertThat(catalog.get("Stone").grams).isEqualTo(500);
		assertThat(catalog.get("Shield").grams).isEqualTo(4000);
		// too light for a whole piece in the old code (20 g and 15 g)
		assertThat(catalog.get("Apple").grams).isEqualTo(150);
		assertThat(catalog.get("Banana").grams).isEqualTo(150);
	}

	@Test
	void massAndSpread_areRead() {
		MassCatalog catalog = MassCatalog.parse(Arrays.asList(
				"# a comment", "",
				"Hammer; 800 ;10",
				"Human.wiry;65000;0"));
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.get("Hammer").grams).isEqualTo(800);
		assertThat(catalog.get("Hammer").spreadPercent).isEqualTo(10);
		assertThat(catalog.get("Human.wiry").spreadPercent).isZero();
		assertThat(catalog.get("Unknown")).isNull();
	}

	@Test
	void linesWithAMistake_areLeftOut_andNamed() {
		MassCatalog catalog = MassCatalog.parse(Arrays.asList(
				"Dragon;100;10",
				"Bowl;300",
				"Jug;1,2;10",
				"Rope;0;10",
				"Staff;1500;51",
				"Oar;2500;10",
				"Oar;2500;10",
				"Human.giant;200000;10",
				"Human.wiry;65000;10"));
		assertThat(catalog.getProblems()).hasSize(7);
		assertThat(catalog.classNames()).containsExactly("Oar", "Human.wiry");
		assertThat(String.join("\n", catalog.getProblems()))
				.contains("unknown class Dragon", "expected <class>;<mass>;<spread>", "whole numbers",
						"at least 1 g", "must be 0 .. 50", "Oar twice", "unknown body build giant");
	}
}
