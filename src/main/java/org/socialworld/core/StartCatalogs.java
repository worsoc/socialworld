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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.ToIntFunction;

import org.socialworld.datasource.createObjects.DietCatalog;
import org.socialworld.datasource.createObjects.FoodGrowthCatalog;
import org.socialworld.datasource.createObjects.FoodSmellCatalog;
import org.socialworld.datasource.createObjects.PredationCatalog;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatAppearance;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatBodyBuild;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatDiet;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatPredation;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodGrowth;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodSmell;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatEventSenses;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatInterpretation;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMass;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMaterialKnowledge;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatStartEquipment;

/**
 * Which catalog tables a start needs (catalogs in the DB, K6, build plan C5, 2026-12-09). An empty needed table
 * refuses the start, because the simulation reads no catalog file: creating needs all, loading only those
 * valid always: swcat_appearance (the features of the surfaces are derived when loading; mass, build and equipment are
 * saved) and, since build plan M11 N3 (2026-12-15), swcat_interpretation and swcat_eventsenses; swcat_materialknowledge
 * is a start catalog (the images of the materials are saved).
 */
final class StartCatalogs {

	static final List<String> FOR_CREATION = Collections.unmodifiableList(Arrays.asList(TableCatAppearance.TABLE_NAME,
			TableCatMass.TABLE_NAME, TableCatBodyBuild.TABLE_NAME, TableCatStartEquipment.TABLE_NAME,
			TableCatInterpretation.TABLE_NAME, TableCatEventSenses.TABLE_NAME, TableCatMaterialKnowledge.TABLE_NAME,
			TableCatDiet.TABLE_NAME, TableCatPredation.TABLE_NAME, TableCatFoodGrowth.TABLE_NAME,
			TableCatFoodSmell.TABLE_NAME));
	// swcat_diet (animal plan E2, 2026-12-21), swcat_predation (E2.2, 2026-12-22), swcat_food_growth (E3.3b,
	// 2026-12-23) and swcat_food_smell (food concept T-6b, 2026-12-28) are read while the world runs: needed by both
	static final List<String> FOR_LOADING = Collections.unmodifiableList(Arrays.asList(TableCatAppearance.TABLE_NAME,
			TableCatInterpretation.TABLE_NAME, TableCatEventSenses.TABLE_NAME, TableCatDiet.TABLE_NAME,
			TableCatPredation.TABLE_NAME, TableCatFoodGrowth.TABLE_NAME, TableCatFoodSmell.TABLE_NAME));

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

	/**
	 * Loads the catalogs that the world reads while it runs (diet, predation, food growth; 2026-12-26; food smell 2026-12-28), once, here in
	 * the start thread before the threads of the simulation run. Before, the first being that asked loaded them in its
	 * own thread; when that one reading failed, the empty catalog stayed for the whole run and nobody said so (runs
	 * without any diet). Writes every problem of a catalog as a line "CATALOG ...".
	 *
	 * @return the refusal for the first catalog that is empty, null if the start may go on
	 */
	static String loadRunCatalogs() {
		DietCatalog diet = DietCatalog.getInstance();
		PredationCatalog predation = PredationCatalog.getInstance();
		FoodGrowthCatalog foodGrowth = FoodGrowthCatalog.getInstance();
		FoodSmellCatalog foodSmell = FoodSmellCatalog.getInstance();
		List<String> lines = new ArrayList<>();
		lines.addAll(problemLines(TableCatDiet.TABLE_NAME, diet.getProblems()));
		lines.addAll(problemLines(TableCatPredation.TABLE_NAME, predation.getProblems()));
		lines.addAll(problemLines(TableCatFoodGrowth.TABLE_NAME, foodGrowth.getProblems()));
		lines.addAll(problemLines(TableCatFoodSmell.TABLE_NAME, foodSmell.getProblems()));
		for (String line : lines) System.out.println(line);
		String refusal = refusalOfRunCatalog(TableCatDiet.TABLE_NAME, diet.isEmpty(), diet.getProblems());
		if (refusal == null) refusal = refusalOfRunCatalog(TableCatPredation.TABLE_NAME, predation.isEmpty(), predation.getProblems());
		if (refusal == null) refusal = refusalOfRunCatalog(TableCatFoodGrowth.TABLE_NAME, foodGrowth.lines().isEmpty(), foodGrowth.getProblems());
		if (refusal == null) refusal = refusalOfRunCatalog(TableCatFoodSmell.TABLE_NAME, foodSmell.isEmpty(), foodSmell.getProblems());
		return refusal;
	}

	/** @return one line "CATALOG <table>: <problem>" per problem */
	static List<String> problemLines(String table, List<String> problems) {
		List<String> lines = new ArrayList<>();
		for (String problem : problems) lines.add("CATALOG " + table + ": " + problem);
		return lines;
	}

	/** @return the refusal if the loaded catalog is empty (with its first problem), else null */
	static String refusalOfRunCatalog(String table, boolean empty, List<String> problems) {
		if (!empty) return null;
		String why = problems.isEmpty() ? "no entries" : problems.get(0);
		return "Start refused: " + table + " could not be loaded (" + why + ").";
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
			if (table.equals(TableCatFoodSmell.TABLE_NAME)) return new TableCatFoodSmell().count();
		} catch (RuntimeException e) {
			// the table is missing or the database is not reachable
		}
		return -1;
	}
}
