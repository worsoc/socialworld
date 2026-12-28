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
import org.socialworld.core.EventType;
import org.socialworld.objects.properties.FoodKind;

/** How far food smells (concept food for the animals T-6b, 2026-12-28): food_smell.csv, read without the database. */
class FoodSmellCatalogTest {

	@Test
	void theFileOfTheProject_hasAReachForEveryKind_carrionTheFarthest() {
		FoodSmellCatalog catalog = FoodSmellCatalog.fromFile();
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.kindsWithoutReach()).isEmpty();
		for (FoodKind kind : FoodKind.values())
			assertThat(catalog.reachOf(kind)).as(kind.name()).isEqualTo(kind == FoodKind.carrion ? 250000 : 30000);
		assertThat(catalog.reachOf(null)).isZero();
	}

	@Test
	void aLineWithAMistake_isLeftOut_andNamed_theOthersAreRead() {
		FoodSmellCatalog catalog = FoodSmellCatalog.parse(Arrays.asList("# comment", "worms;20000", "stone;1", "fish;0",
				"fish;250001", "fish;far", "worms;5", "fish"));
		assertThat(catalog.reachOf(FoodKind.worms)).isEqualTo(20000);
		assertThat(catalog.reachOf(FoodKind.fish)).isZero();
		assertThat(catalog.kindsWithoutReach()).hasSize(FoodKind.values().length - 1).doesNotContain(FoodKind.worms);
		assertThat(catalog.getProblems()).containsExactly(
				"line 3 (stone;1): unknown food kind stone",
				"line 4 (fish;0): no smell event for the reach 0",
				"line 5 (fish;250001): no smell event for the reach 250001",
				"line 6 (fish;far): the reach must be a whole number",
				"line 7 (worms;5): worms twice",
				"line 8 (fish): expected <food kind>;<reach>");
	}

	@Test
	void theRowsOfTheTable_readBack_giveTheSameReaches() {
		FoodSmellCatalog file = FoodSmellCatalog.fromFile();
		FoodSmellCatalog table = FoodSmellCatalog.fromRows(file.toRows());
		assertThat(table.getProblems()).isEmpty();
		for (FoodKind kind : FoodKind.values()) assertThat(table.reachOf(kind)).as(kind.name()).isEqualTo(file.reachOf(kind));
	}

	@Test
	void theSmellEvent_isTheNearestThatCoversTheReach() {
		assertThat(EventType.smellEventFor(1)).isEqualTo(EventType.percipientSmellDistance30000);
		assertThat(EventType.smellEventFor(30000)).isEqualTo(EventType.percipientSmellDistance30000);
		assertThat(EventType.smellEventFor(30001)).isEqualTo(EventType.percipientSmellDistance250000);
		assertThat(EventType.smellEventFor(250000)).isEqualTo(EventType.percipientSmellDistance250000);
		assertThat(EventType.smellEventFor(0)).isEqualTo(EventType.nothing);
		assertThat(EventType.smellEventFor(250001)).isEqualTo(EventType.nothing);
	}
}
