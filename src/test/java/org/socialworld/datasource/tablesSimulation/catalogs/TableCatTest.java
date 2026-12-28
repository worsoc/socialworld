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
package org.socialworld.datasource.tablesSimulation.catalogs;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;

/**
 * The tables of the catalogs (catalogs in the DB, K2, build plan C2, 2026-12-09): the value list of a row as it goes
 * into the INSERT, without the database; and reading the tables, which only reads and skips without a database.
 */
class TableCatTest {

	@Test
	void theValueListOfARow_hasTheColumnsInTheirOrder_andEscapesText() {
		assertThat(TableCatAppearance.valuesOf(new TableCatAppearance.Row(43, 120, 1, 2, 3, 4, 5, 6, 7)))
				.isEqualTo("(43, 120, 1, 2, 3, 4, 5, 6, 7)");
		assertThat(TableCatMass.valuesOf(new TableCatMass.Row("Human.wiry", 70000, 10)))
				.isEqualTo("('Human.wiry', 70000, 10)");
		assertThat(TableCatBodyBuild.valuesOf(new TableCatBodyBuild.Row(1, "wiry"))).isEqualTo("(1, 'wiry')");
		assertThat(TableCatStartEquipment.valuesOf(new TableCatStartEquipment.Row(1, 3, 1, "Boot", 2, 0)))
				.isEqualTo("(1, 3, 1, 'Boot', 2, 0)");
		assertThat(TableCatPredation.valuesOf(new TableCatPredation.Row("Dog", "Chicken", 60)))
				.isEqualTo("('Dog', 'Chicken', 60)");
		assertThat(TableCatFoodGrowth.valuesOf(new TableCatFoodGrowth.Row("Apple", 2, 150))).isEqualTo("('Apple', 2, 150)");
		assertThat(TableCatFoodSmell.valuesOf(new TableCatFoodSmell.Row(13, 250000))).isEqualTo("(13, 250000)");
		// a quote cannot break out of the statement
		assertThat(TableCatMass.valuesOf(new TableCatMass.Row("Hat'; DROP TABLE x", 1, 0)))
				.isEqualTo("('Hat''; DROP TABLE x', 1, 0)");
	}

	@Test
	void theColumns_areThoseOfTheTables() {
		assertThat(TableCatAppearance.COLUMNS).isEqualTo("material, colour, gloss, wetness, smoothness, hardness, temperature, sound, smell");
		assertThat(TableCatMass.COLUMNS).isEqualTo("class_name, mass, spread");
		assertThat(TableCatBodyBuild.COLUMNS).isEqualTo("character_no, build");
		assertThat(TableCatStartEquipment.COLUMNS).isEqualTo("character_no, lfd_nr, part, class_name, side, material");
		assertThat(TableCatPredation.COLUMNS).isEqualTo("hunter, prey, share");
		assertThat(TableCatFoodGrowth.COLUMNS).isEqualTo("class_name, per_minute, maximum");
		assertThat(TableCatFoodSmell.COLUMNS).isEqualTo("food_kind, reach");
	}

	@Test
	void reading_givesAsManyRowsAsTheTableCounts() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		TableCatAppearance appearance = new TableCatAppearance();
		assertThat(appearance.readAll()).hasSize(appearance.count());
		TableCatMass mass = new TableCatMass();
		assertThat(mass.readAll()).hasSize(mass.count());
		TableCatBodyBuild build = new TableCatBodyBuild();
		assertThat(build.readAll()).hasSize(build.count());
		TableCatStartEquipment equipment = new TableCatStartEquipment();
		assertThat(equipment.readAll()).hasSize(equipment.count());
		TableCatPredation predation = new TableCatPredation();
		assertThat(predation.readAll()).hasSize(predation.count());
		TableCatFoodGrowth foodGrowth = new TableCatFoodGrowth();
		assertThat(foodGrowth.readAll()).hasSize(foodGrowth.count());
	}
}
