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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.socialworld.core.EventType;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodSmell;
import org.socialworld.objects.properties.FoodKind;

/**
 * How far food smells (concept food for the animals 3.3a, T-6b, 2026-12-28), read from food_smell.csv:
 * {@code <food kind>;<reach in mm>}, one line per FoodKind. The numbers are tuned, so they are a table. The simulation
 * reads swcat_food_smell, only the DCT and the tests read the file. A line with a mistake is left out and named in the
 * problems; the other lines are read all the same. Which event carries a reach is told by EventType.smellEventFor.
 */
public final class FoodSmellCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/food_smell.csv";

	private static FoodSmellCatalog instance;

	private final Map<FoodKind, Integer> reaches = new EnumMap<>(FoodKind.class);
	private final List<String> problems = new ArrayList<>();

	private FoodSmellCatalog() {
	}

	private static FoodSmellCatalog empty(String problem) {
		FoodSmellCatalog empty = new FoodSmellCatalog();
		empty.problems.add(problem);
		return empty;
	}

	public static synchronized FoodSmellCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static FoodSmellCatalog fromDatabase() {
		try {
			return fromRows(new TableCatFoodSmell().readAll());
		} catch (RuntimeException e) {
			return empty(TableCatFoodSmell.TABLE_NAME + " not readable: " + e);
		}
	}

	static FoodSmellCatalog fromRows(List<TableCatFoodSmell.Row> rows) {
		List<String> asLines = new ArrayList<>();
		for (TableCatFoodSmell.Row row : rows) {
			FoodKind kind = FoodKind.getName(row.foodKind);
			asLines.add((kind == null ? String.valueOf(row.foodKind) : kind.name()) + ";" + row.reach);
		}
		return parse(asLines);
	}

	/** Reads the file: only the DCT and the tests read a catalog file; the simulation reads swcat_food_smell. */
	public static FoodSmellCatalog fromFile() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = FoodSmellCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) return empty("resource " + RESOURCE + " not found");
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			return empty("resource " + RESOURCE + " not readable: " + e.getMessage());
		}
		return parse(lines);
	}

	static FoodSmellCatalog parse(List<String> lines) {
		FoodSmellCatalog catalog = new FoodSmellCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String mistake = catalog.add(line);
			if (mistake != null) catalog.problems.add("line " + number + " (" + line + "): " + mistake);
		}
		return catalog;
	}

	/** @return the mistake in the line, null if it was added */
	private String add(String line) {
		String[] fields = line.split(";", -1);
		if (fields.length != 2) return "expected <food kind>;<reach>";
		FoodKind kind = kindOf(fields[0].trim());
		if (kind == null) return "unknown food kind " + fields[0].trim();
		int reach;
		try {
			reach = Integer.parseInt(fields[1].trim());
		} catch (NumberFormatException e) {
			return "the reach must be a whole number";
		}
		if (EventType.smellEventFor(reach) == EventType.nothing) return "no smell event for the reach " + reach;
		if (this.reaches.containsKey(kind)) return kind + " twice";
		this.reaches.put(kind, reach);
		return null;
	}

	private static FoodKind kindOf(String name) {
		for (FoodKind kind : FoodKind.values()) if (kind.name().equals(name)) return kind;
		return null;
	}

	/** @return how far food of that kind smells in mm, 0 if it does not */
	public int reachOf(FoodKind kind) {
		return kind == null ? 0 : this.reaches.getOrDefault(kind, 0);
	}

	/** @return the kinds of food without a line, empty if there is one for each */
	public List<FoodKind> kindsWithoutReach() {
		List<FoodKind> missing = new ArrayList<>();
		for (FoodKind kind : FoodKind.values()) if (!this.reaches.containsKey(kind)) missing.add(kind);
		return missing;
	}

	public boolean isEmpty() {
		return this.reaches.isEmpty();
	}

	/** @return the rows of swcat_food_smell, one per kind of food, in the order of FoodKind */
	public List<TableCatFoodSmell.Row> toRows() {
		List<TableCatFoodSmell.Row> rows = new ArrayList<>();
		this.reaches.forEach((kind, reach) -> rows.add(new TableCatFoodSmell.Row(kind.getIndex(), reach)));
		return rows;
	}

	/** @return the mistakes found while reading, empty if there were none */
	public List<String> getProblems() {
		return Collections.unmodifiableList(this.problems);
	}
}
