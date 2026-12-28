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
package org.socialworld.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Which catalog tables a start needs and the line that refuses it (catalogs in the DB, K6, build plan C5,
 * 2026-12-09), without the database.
 */
class StartCatalogsTest {

	@Test
	void creatingNeedsAllEleven_loadingOnlyThoseValidAlways() {
		// swcat_diet since animal plan E2 (2026-12-21) and swcat_predation since E2.2 (2026-12-22), for both: they are
		// read while the world runs; swcat_food_growth since E3.3b (2026-12-23), also read while it runs; swcat_food_smell since T-6b (2026-12-28)
		assertThat(StartCatalogs.needed(true)).containsExactly("swcat_appearance", "swcat_mass", "swcat_bodybuild",
				"swcat_startequipment", "swcat_interpretation", "swcat_eventsenses", "swcat_materialknowledge", "swcat_diet",
				"swcat_predation", "swcat_food_growth", "swcat_food_smell");
		assertThat(StartCatalogs.needed(false)).containsExactly("swcat_appearance", "swcat_interpretation", "swcat_eventsenses",
				"swcat_diet", "swcat_predation", "swcat_food_growth", "swcat_food_smell");
	}

	@Test
	void allFilled_refusesNothing() {
		assertThat(StartCatalogs.refusal(true, table -> 5)).isNull();
		assertThat(StartCatalogs.refusal(false, table -> 5)).isNull();
	}

	@Test
	void anEmptyNeededTable_refusesTheStart_withItsName() {
		Map<String, Integer> rows = new HashMap<>();
		rows.put("swcat_appearance", 50);
		rows.put("swcat_mass", 0);
		rows.put("swcat_bodybuild", 100);
		rows.put("swcat_startequipment", 966);
		rows.put("swcat_interpretation", 5);
		rows.put("swcat_eventsenses", 37);
		rows.put("swcat_materialknowledge", 0);
		rows.put("swcat_diet", 4);
		rows.put("swcat_predation", 1);
		rows.put("swcat_food_growth", 3);
		rows.put("swcat_food_smell", 16);
		assertThat(StartCatalogs.refusal(true, rows::get))
				.isEqualTo("Start refused: swcat_mass is empty. Press \"Kataloge in DB\" in the DCT.");
		// loading needs neither the mass nor the material knowledge (start catalogs)
		assertThat(StartCatalogs.refusal(false, rows::get)).isNull();
	}

	@Test
	void aTableThatCannotBeRead_refusesTheStart_also() {
		assertThat(StartCatalogs.refusal(false, table -> -1))
				.isEqualTo("Start refused: swcat_appearance cannot be read. Press \"Kataloge in DB\" in the DCT.");
	}

	@Test
	void theCatalogsOfTheRun_writeEveryProblem_andAnEmptyOneRefusesTheStart() {
		// 2026-12-26: diet, predation and food growth are loaded at the start; an empty one stops it
		assertThat(StartCatalogs.problemLines("swcat_diet", java.util.List.of("swcat_diet not readable: x", "line 3: y")))
				.containsExactly("CATALOG swcat_diet: swcat_diet not readable: x", "CATALOG swcat_diet: line 3: y");
		assertThat(StartCatalogs.refusalOfRunCatalog("swcat_diet", true, java.util.List.of("swcat_diet not readable: x")))
				.isEqualTo("Start refused: swcat_diet could not be loaded (swcat_diet not readable: x).");
		assertThat(StartCatalogs.refusalOfRunCatalog("swcat_predation", true, java.util.List.of()))
				.isEqualTo("Start refused: swcat_predation could not be loaded (no entries).");
		// a filled catalog with problems in single lines goes on
		assertThat(StartCatalogs.refusalOfRunCatalog("swcat_diet", false, java.util.List.of("line 3: y"))).isNull();
	}
}
