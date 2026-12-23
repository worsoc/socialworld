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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodGrowth;
import org.socialworld.objects.properties.IEatable;

/**
 * What grows in the world while it runs (animal plan E3.3b, 2026-12-23), read from food_growth.csv next to diet.csv:
 * {@code <item>;<per minute>;<at most>}, one line per eatable item class given by its simple name. Once a minute
 * FoodGrowth lays out that many new pieces as long as fewer than "at most" free pieces lie in the world. Growing is
 * physics of the world, not knowledge of a being, so it is code with numbers from a table. The simulation reads
 * swcat_food_growth, only the DCT and the tests read the file. A line with a mistake is left out and named in the
 * problems; the other lines are read all the same.
 */
public final class FoodGrowthCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/food_growth.csv";
	static final int MAX_PER_MINUTE = 100;
	static final int MAX_MAXIMUM = 10000;

	/** One line: the simple and the full class name, pieces per minute, at most so many free pieces. */
	public static final class Line {
		public final String simpleName;
		public final String fullClassName;
		public final int perMinute;
		public final int maximum;

		Line(String simpleName, String fullClassName, int perMinute, int maximum) {
			this.simpleName = simpleName;
			this.fullClassName = fullClassName;
			this.perMinute = perMinute;
			this.maximum = maximum;
		}
	}

	private static FoodGrowthCatalog instance;

	private final Map<String, Line> lines = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	private FoodGrowthCatalog() {
	}

	public static synchronized FoodGrowthCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static FoodGrowthCatalog fromDatabase() {
		try {
			return fromRows(new TableCatFoodGrowth().readAll());
		} catch (RuntimeException e) {
			FoodGrowthCatalog empty = new FoodGrowthCatalog();
			empty.problems.add(TableCatFoodGrowth.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	static FoodGrowthCatalog fromRows(List<TableCatFoodGrowth.Row> rows) {
		List<String> asLines = new ArrayList<>();
		for (TableCatFoodGrowth.Row row : rows) asLines.add(row.className + ";" + row.perMinute + ";" + row.maximum);
		return parse(asLines);
	}

	/** Reads the file: only the DCT and the tests read a catalog file; the simulation reads swcat_food_growth. */
	public static FoodGrowthCatalog fromFile() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = FoodGrowthCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				FoodGrowthCatalog empty = new FoodGrowthCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			FoodGrowthCatalog empty = new FoodGrowthCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static FoodGrowthCatalog parse(List<String> lines) {
		FoodGrowthCatalog catalog = new FoodGrowthCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 3) {
				catalog.problems.add(where + ": expected <item>;<per minute>;<at most>");
				continue;
			}
			String simpleName = fields[0].trim();
			String fullClassName = StartEquipmentCatalog.fullClassName(simpleName);
			String mistake = classMistake(simpleName, fullClassName);
			int perMinute = 0;
			int maximum = 0;
			if (mistake == null) {
				try {
					perMinute = Integer.parseInt(fields[1].trim());
					maximum = Integer.parseInt(fields[2].trim());
					if (perMinute < 1 || perMinute > MAX_PER_MINUTE) mistake = "per minute must be 1 .. " + MAX_PER_MINUTE;
					else if (maximum < perMinute || maximum > MAX_MAXIMUM) mistake = "at most must be per minute .. " + MAX_MAXIMUM;
				} catch (NumberFormatException e) {
					mistake = "per minute and at most must be whole numbers";
				}
			}
			if (mistake == null && catalog.lines.containsKey(simpleName)) mistake = simpleName + " twice";
			if (mistake != null) {
				catalog.problems.add(where + ": " + mistake);
				continue;
			}
			catalog.lines.put(simpleName, new Line(simpleName, fullClassName, perMinute, maximum));
		}
		return catalog;
	}

	/** @return what speaks against the class, null if it may grow */
	static String classMistake(String simpleName, String fullClassName) {
		if (fullClassName == null) return "unknown item " + simpleName;
		try {
			Class<?> type = Class.forName(fullClassName, false, FoodGrowthCatalog.class.getClassLoader());
			if (!IEatable.class.isAssignableFrom(type)) return simpleName + " is not eatable";
			if (java.lang.reflect.Modifier.isAbstract(type.getModifiers())) return simpleName + " is abstract";
		} catch (ClassNotFoundException | LinkageError e) {
			return "unknown item " + simpleName;
		}
		return null;
	}

	/** @return the rows of swcat_food_growth, one per line, in the order of the file */
	public List<TableCatFoodGrowth.Row> toRows() {
		List<TableCatFoodGrowth.Row> rows = new ArrayList<>();
		for (Line line : lines()) rows.add(new TableCatFoodGrowth.Row(line.simpleName, line.perMinute, line.maximum));
		return rows;
	}

	/** @return the lines in the order of the file (of the table: by class) */
	public List<Line> lines() {
		return Collections.unmodifiableList(new ArrayList<>(lines.values()));
	}

	/** @return the mistakes found while reading, empty if there were none */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
