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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.ToIntFunction;

import org.socialworld.datasource.tablesSimulation.catalogs.TableCatAppearance;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatBodyBuild;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatDiet;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatPredation;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodGrowth;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatEventSenses;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatInterpretation;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMass;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMaterialKnowledge;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatStartEquipment;

/**
 * Which catalog tables a start needs (catalogs in the DB, K6, build plan C5, 2026-12-09). An empty needed table
 * refuses the start, because the simulation reads no catalog file: creating needs all seven, loading only those
 * valid always: swcat_appearance (the features of the surfaces are derived when loading; mass, build and equipment are
 * saved) and, since build plan M11 N3 (2026-12-15), swcat_interpretation and swcat_eventsenses; swcat_materialknowledge
 * is a start catalog (the images of the materials are saved).
 */
final class StartCatalogs {

	static final List<String> FOR_CREATION = Collections.unmodifiableList(Arrays.asList(TableCatAppearance.TABLE_NAME,
			TableCatMass.TABLE_NAME, TableCatBodyBuild.TABLE_NAME, TableCatStartEquipment.TABLE_NAME,
			TableCatInterpretation.TABLE_NAME, TableCatEventSenses.TABLE_NAME, TableCatMaterialKnowledge.TABLE_NAME,
			TableCatDiet.TABLE_NAME, TableCatPredation.TABLE_NAME, TableCatFoodGrowth.TABLE_NAME));
	// swcat_diet (animal plan E2, 2026-12-21), swcat_predation (E2.2, 2026-12-22) and swcat_food_growth (E3.3b,
	// 2026-12-23) are read while the world runs: needed by both
	static final List<String> FOR_LOADING = Collections.unmodifiableList(Arrays.asList(TableCatAppearance.TABLE_NAME,
			TableCatInterpretation.TABLE_NAME, TableCatEventSenses.TABLE_NAME, TableCatDiet.TABLE_NAME,
			TableCatPredation.TABLE_NAME, TableCatFoodGrowth.TABLE_NAME));

	private StartCatalogs() {
	}

	/** @return the tables the start needs */
	static List<String> needed(boolean creates) {
		return creates ? FOR_CREATION : FOR_LOADING;
	}

	/**
	 * @param rowsOf the number of rows of a table, below 0 if it cannot be read
	 * @return the line that refuses the start for the first needed table without rows, null if all have rows
	 */
	static String refusal(boolean creates, ToIntFunction<String> rowsOf) {
		for (String table : needed(creates)) {
			int rows = rowsOf.applyAsInt(table);
			if (rows < 0) return "Start refused: " + table + " cannot be read. Press \"Kataloge in DB\" in the DCT.";
			if (rows == 0) return "Start refused: " + table + " is empty. Press \"Kataloge in DB\" in the DCT.";
		}
		return null;
	}

	/** @return the refusal for the tables in the database, null if the start may go on */
	static String refusalInDatabase(boolean creates) {
		return refusal(creates, StartCatalogs::rowsInDatabase);
	}

	private static int rowsInDatabase(String table) {
		try {
			if (table.equals(TableCatAppearance.TABLE_NAME)) return new TableCatAppearance().count();
			if (table.equals(TableCatMass.TABLE_NAME)) return new TableCatMass().count();
			if (table.equals(TableCatBodyBuild.TABLE_NAME)) return new TableCatBodyBuild().count();
			if (table.equals(TableCatStartEquipment.TABLE_NAME)) return new TableCatStartEquipment().count();
			if (table.equals(TableCatInterpretation.TABLE_NAME)) return new TableCatInterpretation().count();
			if (table.equals(TableCatEventSenses.TABLE_NAME)) return new TableCatEventSenses().count();
			if (table.equals(TableCatMaterialKnowledge.TABLE_NAME)) return new TableCatMaterialKnowledge().count();
			if (table.equals(TableCatDiet.TABLE_NAME)) return new TableCatDiet().count();
			if (table.equals(TableCatPredation.TABLE_NAME)) return new TableCatPredation().count();
			if (table.equals(TableCatFoodGrowth.TABLE_NAME)) return new TableCatFoodGrowth().count();
		} catch (RuntimeException e) {
			// the table is missing or the database is not reachable
		}
		return -1;
	}
}
