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
package org.socialworld.datasource.tablesSimulation.states;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * The rows the start writes into swstate_appearance for a new world (appearance build plan B3.6, F3, 2026-12-14):
 * the colour sets of the surfaces in colour_set_id_1 .. 15, the surface set, none as NULL. Without the database.
 */
class AppearanceRowsTest {

	@Test
	void aRow_givesTheColoursOfItsSurfaces_andNullBehindThemAndForNone() {
		TableStateAppearance.Row row = new TableStateAppearance.Row(30001, 412,
				new int[] {2000, 2000, TableStateAppearance.NO_COLOUR_SET, 412, 412, 412});
		assertThat(TableStateAppearance.valuesOf(row)).isEqualTo(
				"(30001, 2000, 2000, NULL, 412, 412, 412, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 412)");
		assertThat(row.colourSetID(1)).isEqualTo(2000);
		assertThat(row.colourSetID(7)).isEqualTo(TableStateAppearance.NO_COLOUR_SET);
		assertThat(row.colourSetID(0)).isEqualTo(TableStateAppearance.NO_COLOUR_SET);
	}

	@Test
	void aRowWithoutSurface_givesNullForTheSurfaceSet_andTheColumnsMatchTheValues() {
		TableStateAppearance.Row row = new TableStateAppearance.Row(30002, TableStateAppearance.NO_SURFACE_SET, new int[0]);
		String values = TableStateAppearance.valuesOf(row);
		assertThat(values).startsWith("(30002, NULL").endsWith(", NULL)");
		assertThat(values.split(",")).hasSameSizeAs(TableStateAppearance.START_COLUMNS.split(","));
	}

	@Test
	void theRowCopiesItsColours() {
		int[] colours = {2001};
		TableStateAppearance.Row row = new TableStateAppearance.Row(1, 1003, colours);
		colours[0] = 5;
		assertThat(row.colourSetID(1)).isEqualTo(2001);
	}
}
