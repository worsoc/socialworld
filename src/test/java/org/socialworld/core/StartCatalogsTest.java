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
	void creatingNeedsAllFour_loadingOnlyTheAppearance() {
		assertThat(StartCatalogs.needed(true)).containsExactly("swcat_appearance", "swcat_mass", "swcat_bodybuild",
				"swcat_startequipment");
		assertThat(StartCatalogs.needed(false)).containsExactly("swcat_appearance");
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
		assertThat(StartCatalogs.refusal(true, rows::get))
				.isEqualTo("Start refused: swcat_mass is empty. Press \"Kataloge in DB\" in the DCT.");
		// loading does not need the mass
		assertThat(StartCatalogs.refusal(false, rows::get)).isNull();
	}

	@Test
	void aTableThatCannotBeRead_refusesTheStart_also() {
		assertThat(StartCatalogs.refusal(false, table -> -1))
				.isEqualTo("Start refused: swcat_appearance cannot be read. Press \"Kataloge in DB\" in the DCT.");
	}
}
