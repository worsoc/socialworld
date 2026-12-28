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

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodGrowth;

/**
 * What grows in the run (animal plan E3.3b, 2026-12-23): food_growth.csv, read without the database.
 */
class FoodGrowthCatalogTest {

	@Test
	void theFileOfTheProject_hasTheEightThings_withoutProblems() {
		FoodGrowthCatalog catalog = FoodGrowthCatalog.fromFile();
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.lines()).extracting(line -> line.simpleName).containsExactly("Apple", "Berries", "Herb",
				"Grubs", "Earthworms", "Grain", "GrassTuft", "Carrion");
		FoodGrowthCatalog.Line herb = catalog.lines().get(2);
		assertThat(herb.fullClassName).isEqualTo("org.socialworld.objects.concrete.plantparts.Herb");
		assertThat(herb.perMinute).isEqualTo(3);
		assertThat(herb.maximum).isEqualTo(200);
	}

	@Test
	void aLineWithAMistake_isLeftOut_andNamed_theOthersAreRead() {
		FoodGrowthCatalog catalog = FoodGrowthCatalog.parse(Arrays.asList("# comment", "Apple;2;150", "Unicorn;1;5",
				"Boot;1;5", "Berries;0;5", "Herb;5;4", "Apple;1;1", "Herb;x;5", "Herb;1"));
		assertThat(catalog.lines()).extracting(line -> line.simpleName).containsExactly("Apple");
		assertThat(catalog.getProblems()).containsExactly(
				"line 3 (Unicorn;1;5): unknown item Unicorn",
				"line 4 (Boot;1;5): Boot is not eatable",
				"line 5 (Berries;0;5): per minute must be 1 .. 100",
				"line 6 (Herb;5;4): at most must be per minute .. 10000",
				"line 7 (Apple;1;1): Apple twice",
				"line 8 (Herb;x;5): per minute and at most must be whole numbers",
				"line 9 (Herb;1): expected <item>;<per minute>;<at most>");
	}

	@Test
	void theRowsOfTheTable_readBack_giveTheSameLines() {
		FoodGrowthCatalog file = FoodGrowthCatalog.fromFile();
		FoodGrowthCatalog table = FoodGrowthCatalog.fromRows(file.toRows());
		assertThat(table.getProblems()).isEmpty();
		assertThat(table.toRows()).extracting(FoodGrowthCatalogTest::text)
				.containsExactlyElementsOf(file.toRows().stream().map(FoodGrowthCatalogTest::text).toList());
	}

	private static String text(TableCatFoodGrowth.Row row) {
		return row.className + ";" + row.perMinute + ";" + row.maximum;
	}
}
