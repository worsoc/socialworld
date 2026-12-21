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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.datasource.tablesSimulation.catalogs.TableCatDiet;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;

/**
 * What a species or group eats (animal plan E2, 2026-12-21), read from diet.csv next to composition.csv:
 * <ul>
 * <li>{@code <class>;<kind>:<share>,<kind>:<share>,...} one line per class: its simple name (Human, Husky, Dog,
 * Stork ...)</li>
 * <li>kind = a value of FoodKind, share = 1 .. 100, the shares of a line add up to 100</li>
 * </ul>
 * A being takes the diet of its own class or, if there is none, of the nearest class above it (Husky → Dog). The
 * simulation reads swcat_diet, only the DCT and the tests read the file. A line with a mistake is left out and named
 * in the problems; the other lines are read all the same.
 */
public final class DietCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/diet.csv";
	public static final String HUMAN = "Human";

	private static DietCatalog instance;

	private final Map<String, DietSet> entries = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	/**
	 * The catalog of the simulation: built from swcat_diet once. Without a database, or with an empty table, the
	 * catalog is empty and says so in its problems.
	 */
	public static synchronized DietCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static DietCatalog fromDatabase() {
		try {
			return fromRows(new TableCatDiet().readAll());
		} catch (RuntimeException e) {
			DietCatalog empty = new DietCatalog();
			empty.problems.add(TableCatDiet.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	/** Reads the file: only the DCT and the tests read a catalog file; the simulation reads swcat_diet. */
	public static DietCatalog fromFile() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = DietCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				DietCatalog empty = new DietCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			DietCatalog empty = new DietCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static DietCatalog parse(List<String> lines) {
		DietCatalog catalog = new DietCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 2) {
				catalog.problems.add(where + ": expected <class>;<kind>:<share>,...");
				continue;
			}
			String className = fields[0].trim();
			if (!isDietClass(className)) {
				catalog.problems.add(where + ": unknown class " + className);
				continue;
			}
			if (catalog.entries.containsKey(className)) {
				catalog.problems.add(where + ": " + className + " twice");
				continue;
			}
			Map<FoodKind, Integer> shares = new EnumMap<>(FoodKind.class);
			String mistake = null;
			int sum = 0;
			for (String part : fields[1].split(",", -1)) {
				String[] pair = part.trim().split(":", -1);
				if (pair.length != 2) { mistake = "expected <kind>:<share> in " + part.trim(); break; }
				FoodKind kind;
				try {
					kind = FoodKind.valueOf(pair[0].trim());
				} catch (IllegalArgumentException e) {
					mistake = "unknown kind of food " + pair[0].trim();
					break;
				}
				int share;
				try {
					share = Integer.parseInt(pair[1].trim());
				} catch (NumberFormatException e) {
					mistake = "the share of " + kind + " must be a whole number";
					break;
				}
				if (share < 1 || share > 100) { mistake = "the share of " + kind + " must be 1 .. 100"; break; }
				if (shares.containsKey(kind)) { mistake = kind + " twice"; break; }
				shares.put(kind, share);
				sum += share;
			}
			if (mistake == null && sum != 100) mistake = "the shares add up to " + sum + ", not 100";
			if (mistake != null) {
				catalog.problems.add(where + ": " + mistake);
				continue;
			}
			catalog.entries.put(className, new DietSet(shares));
		}
		return catalog;
	}

	/** @return whether the simple name may have a diet: Human or an animal class (a species or a group) */
	static boolean isDietClass(String simpleName) {
		return HUMAN.equals(simpleName) || AnimalClasses.fullClassName(simpleName) != null;
	}

	/** @return the rows of swcat_diet, one per class and kind, in the order of the file */
	public List<TableCatDiet.Row> toRows() {
		List<TableCatDiet.Row> rows = new ArrayList<>();
		for (Map.Entry<String, DietSet> entry : entries.entrySet()) {
			for (Map.Entry<FoodKind, Integer> share : entry.getValue().getShares().entrySet()) {
				rows.add(new TableCatDiet.Row(entry.getKey(), share.getKey().getIndex(), share.getValue()));
			}
		}
		return rows;
	}

	/**
	 * The catalog from the rows of swcat_diet. The DCT checked the rows before writing them; a row with an unknown
	 * kind or a share out of 1 .. 100 is left out and named.
	 */
	static DietCatalog fromRows(List<TableCatDiet.Row> rows) {
		DietCatalog catalog = new DietCatalog();
		if (rows.isEmpty()) catalog.problems.add(TableCatDiet.TABLE_NAME + " is empty");
		Map<String, Map<FoodKind, Integer>> shares = new LinkedHashMap<>();
		for (TableCatDiet.Row row : rows) {
			FoodKind kind = FoodKind.getName(row.foodKind);
			if (kind == null || row.share < 1 || row.share > 100) {
				catalog.problems.add(TableCatDiet.TABLE_NAME + " " + row.className + ": kind " + row.foodKind + ", share "
						+ row.share + " out of range");
				continue;
			}
			shares.computeIfAbsent(row.className, name -> new EnumMap<>(FoodKind.class)).put(kind, row.share);
		}
		for (Map.Entry<String, Map<FoodKind, Integer>> entry : shares.entrySet()) {
			catalog.entries.put(entry.getKey(), new DietSet(entry.getValue()));
		}
		return catalog;
	}

	/** @return the diet of the class (simple name), null if the catalog has no line for it */
	public DietSet get(String simpleName) {
		return entries.get(simpleName);
	}

	/**
	 * @return the diet of the class or, if it has none, of the nearest class above it; null if no class up to
	 *         Object has one
	 */
	public DietSet dietOf(Class<?> type) {
		for (Class<?> c = type; c != null; c = c.getSuperclass()) {
			DietSet diet = entries.get(c.getSimpleName());
			if (diet != null) return diet;
		}
		return null;
	}

	/** @return the classes with a line, in the order of the file */
	public Set<String> classNames() {
		return Collections.unmodifiableSet(entries.keySet());
	}

	public boolean isEmpty() {
		return entries.isEmpty();
	}

	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
