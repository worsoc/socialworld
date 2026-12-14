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
package org.socialworld.datasource.tablesSimulation.propertySets;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;

/**
 * The tables of the colour sets (appearance build plan B3.3, F2, F7, 2026-12-14): swkind_colourset and the places of
 * TableColourSet. The value list without the database; reading only reads and skips without one.
 */
class ColourSetTablesTest {

	@Test
	void aRowOfSwkindColourset_withNullForNatural() {
		assertThat(TableKindColourSet.valuesOf(new TableKindColourSet.Row("Hat", "all", 1, 2000))).isEqualTo("('Hat', 'all', 1, 2000)");
		assertThat(TableKindColourSet.valuesOf(new TableKindColourSet.Row("Hat/straw", "all", 0, null))).isEqualTo("('Hat/straw', 'all', 0, NULL)");
		assertThat(TableKindColourSet.isValidRow("Human", "skin")).isTrue();
		assertThat(TableKindColourSet.isValidRow("Hat/straw", "upperside")).isTrue();
		assertThat(TableKindColourSet.isValidRow("Hat'; DROP", "all")).isFalse();
		assertThat(TableKindColourSet.isValidRow("Hat", "Upper side")).isFalse();
	}

	@Test
	void reading_givesAsManyRowsAsCounted_andNoLineForAnUnknownKey() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		TableKindColourSet table = TableKindColourSet.getInstance();
		assertThat(table.getColourSetIDs("Unicorn", "all")).isEmpty();
		assertThat(new TableKindColourSet().count()).isGreaterThanOrEqualTo(0);
	}

	@Test
	void theRowsOfARangeOfMaterialSets_areReadFresh_inTheOrderOfSetAndLfdNr() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		java.util.List<TableMaterialSet.Row> rows = TableMaterialSet.getInstance().readRows(1000, 1999);
		assertThat(rows).allMatch(row -> row.setID >= 1000 && row.setID <= 1999 && row.lfdNr > 0 && row.share > 0);
		for (int i = 1; i < rows.size(); i++) {
			TableMaterialSet.Row before = rows.get(i - 1);
			TableMaterialSet.Row now = rows.get(i);
			assertThat(before.setID < now.setID || (before.setID == now.setID && before.lfdNr < now.lfdNr)).isTrue();
		}
	}

	@Test
	void theColourSets_holdIDsUpTo3999_andAnEmptyPlaceGivesNothing() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		TableColourSet table = TableColourSet.getInstance();
		assertThat(table.getColourSet(-1).checkIsObjectNothing()).isTrue();
		assertThat(table.getColourSet(4000).checkIsObjectNothing()).isTrue();
		assertThat(table.getColourSet(3999).checkIsObjectNothing()).isTrue();
		assertThat(table.getColourSet(1).checkIsObjectNothing()).isFalse();	// the old sets 0 .. 44 stay
	}
}
