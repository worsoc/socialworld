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
import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.createObjects.CompositionCatalog.Recipe;

/**
 * The catalog of the surfaces (appearance and features concept A7, A7a, build plan B2.2, 2026-12-09): surface.csv
 * has the same recipes as composition.csv, keyed by Human, an item class or class/main material, and lines with a
 * mistake are named.
 */
class SurfaceCatalogTest {

	@Test
	void theCatalog_isReadWithoutProblems_andHasTheHuman() {
		SurfaceCatalog catalog = SurfaceCatalog.fromFile();
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.keys()).contains(SurfaceCatalog.HUMAN_KEY);
		Recipe human = catalog.get(SurfaceCatalog.HUMAN_KEY).get(0);
		assertThat(human.parts.get(0).material).isSameAs(Material.skin);
		assertThat(human.parts.get(1).material).isSameAs(Material.hair);
	}

	@Test
	void beerAndWine_showTheLiquidItself() {
		// 2026-12-16: not the share of malt or fruit, which made beer rough and firm; the colour comes from palette.csv
		SurfaceCatalog catalog = SurfaceCatalog.fromFile();
		for (String liquid : List.of("Beer", "Wine")) {
			assertThat(catalog.get(liquid)).as(liquid).hasSize(1);
			Recipe recipe = catalog.get(liquid).get(0);
			assertThat(recipe.parts).as(liquid).hasSize(1);
			assertThat(recipe.parts.get(0).material).as(liquid).isSameAs(Material.water);
			assertThat(recipe.parts.get(0).share).as(liquid).isEqualTo(100);
		}
	}

	@Test
	void everyItemKey_belongsToAClassWithAComposition() {
		// a surface without a composition would never be drawn: only instances with a composition get one
		CompositionCatalog composition = CompositionCatalog.fromFile();
		for (String key : SurfaceCatalog.fromFile().keys()) {
			if (key.equals(SurfaceCatalog.HUMAN_KEY)) continue;
			String className = key.contains(SurfaceCatalog.MATERIAL_SEPARATOR)
					? key.substring(0, key.indexOf(SurfaceCatalog.MATERIAL_SEPARATOR)) : key;
			assertThat(composition.classNames()).as(key).contains(className);
		}
	}

	@Test
	void theThreeKindsOfKeys_areRead() {
		SurfaceCatalog catalog = SurfaceCatalog.parse(Arrays.asList(
				"# a comment", "",
				"Human;skin:85+-5,hair:15+-5",
				" Jug ;glas:80+-10,clay:20+-10",
				"Hat/straw;straw:100|felt:100"));
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.keys()).containsExactly("Human", "Jug", "Hat/straw");
		assertThat(catalog.get("Jug").get(0).parts.get(0).share).isEqualTo(80);
		assertThat(catalog.get("Jug").get(0).parts.get(0).spread).isEqualTo(10);
		assertThat(catalog.get("Hat/straw")).hasSize(2);
		assertThat(catalog.get("Unknown")).isEmpty();
		assertThat(SurfaceCatalog.keyOf("Hat", Material.straw)).isEqualTo("Hat/straw");
	}

	@Test
	void linesWithAMistake_areLeftOut_andNamed() {
		SurfaceCatalog catalog = SurfaceCatalog.parse(Arrays.asList(
				"Jug",
				"Teapot;clay:100",
				"Hat/unobtainium;straw:100",
				"Unicorn/straw;straw:100",
				"Human.wiry;skin:100",
				"Jug;glas:80,clay:10",
				"Bucket;wood:100",
				"Bucket;wood:100"));
		List<String> problems = catalog.getProblems();
		assertThat(problems).hasSize(7);
		assertThat(problems.get(0)).contains("expected <key>;<recipes>");
		assertThat(problems.get(1)).contains("unknown item class Teapot");
		assertThat(problems.get(2)).contains("unknown material unobtainium");
		assertThat(problems.get(3)).contains("unknown item class Unicorn");
		// only Human stands for the humans: the surface does not depend on the body build (E1)
		assertThat(problems.get(4)).contains("unknown item class Human.wiry");
		assertThat(problems.get(5)).contains("add up to 90");
		assertThat(problems.get(6)).contains("Bucket twice");
		assertThat(catalog.keys()).containsExactly("Bucket");
	}
}
