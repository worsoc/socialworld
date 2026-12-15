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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.datasource.tablesSimulation.catalogs.TableCatInterpretation;

/**
 * The tuned numbers of the interpretation of materials (concept appearance and features 7b.4, 7b.7, build plan M11
 * N3, F1, 2026-12-15), read from interpretation.csv by the DCT and the tests, from swcat_interpretation by the
 * simulation:
 * <ul>
 * <li>{@code <name>;<value>} one line per name, the value with a decimal point</li>
 * <li>every name of NAMES must be there once, no other name</li>
 * </ul>
 * A line with a mistake is left out and named in the problems.
 */
public final class InterpretationCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/interpretation.csv";

	/** k in score = mean of the hits * n / (n + k), above 0 */
	public static final String EXPERIENCE_DAMPING = "experienceDamping";
	/** the best score must lie above it, 0 .. 1 */
	public static final String THRESHOLD = "threshold";
	/** weight of a neighbour value and of a similar colour, 0 .. 1 */
	public static final String NEIGHBOUR_WEIGHT = "neighbourWeight";
	/** colours closer than this (red, green, blue 0 .. 255, euclidean) are similar, above 0 */
	public static final String COLOUR_DISTANCE = "colourDistance";
	/** largest sum of the counts per material and feature, a whole number of at least 1 */
	public static final String IMAGE_CAP = "imageCap";
	/** encounters a material of the character's line in material_knowledge.csv counts at the start, a whole number of at least 1 (N6) */
	public static final String TRADE_ENCOUNTERS = "tradeEncounters";

	public static final List<String> NAMES = Collections.unmodifiableList(
			Arrays.asList(EXPERIENCE_DAMPING, THRESHOLD, NEIGHBOUR_WEIGHT, COLOUR_DISTANCE, IMAGE_CAP, TRADE_ENCOUNTERS));

	private static InterpretationCatalog instance;

	private final Map<String, Double> values = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	/**
	 * The catalog of the simulation: built from swcat_interpretation once. Without a database, or with an empty table,
	 * the catalog is empty and says so in its problems.
	 */
	public static synchronized InterpretationCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static InterpretationCatalog fromDatabase() {
		try {
			return fromRows(new TableCatInterpretation().readAll());
		} catch (RuntimeException e) {
			InterpretationCatalog empty = new InterpretationCatalog();
			empty.problems.add(TableCatInterpretation.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	/** Reads the file: only the DCT and the tests read a catalog file; the simulation reads swcat_interpretation. */
	public static InterpretationCatalog fromFile() {
		InterpretationCatalog catalog = new InterpretationCatalog();
		List<String> lines = CatalogLines.read(RESOURCE, catalog.problems);
		return lines == null ? catalog : parse(lines);
	}

	static InterpretationCatalog parse(List<String> lines) {
		InterpretationCatalog catalog = new InterpretationCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 2) {
				catalog.problems.add(where + ": expected <name>;<value>");
				continue;
			}
			String name = fields[0].trim();
			if (!NAMES.contains(name)) {
				catalog.problems.add(where + ": unknown name " + name);
				continue;
			}
			if (catalog.values.containsKey(name)) {
				catalog.problems.add(where + ": " + name + " twice");
				continue;
			}
			String text = fields[1].trim();
			if (text.contains(",")) {
				catalog.problems.add(where + ": a decimal point, not a comma");
				continue;
			}
			double value;
			try {
				value = Double.parseDouble(text);
			} catch (NumberFormatException e) {
				catalog.problems.add(where + ": " + text + " is not a number");
				continue;
			}
			String outOfRange = outOfRange(name, value);
			if (outOfRange != null) {
				catalog.problems.add(where + ": " + outOfRange);
				continue;
			}
			catalog.values.put(name, value);
		}
		catalog.addMissing();
		return catalog;
	}

	/** @return why the value does not fit the name, null if it fits */
	static String outOfRange(String name, double value) {
		switch (name) {
		case THRESHOLD:
		case NEIGHBOUR_WEIGHT:
			return (value < 0 || value > 1) ? name + " " + value + " must be 0 .. 1" : null;
		case IMAGE_CAP:
		case TRADE_ENCOUNTERS:
			return (value < 1 || value != Math.rint(value)) ? name + " " + value + " must be a whole number of at least 1" : null;
		default:
			return (value <= 0) ? name + " " + value + " must be above 0" : null;
		}
	}

	private void addMissing() {
		for (String name : NAMES) {
			if (!values.containsKey(name)) problems.add(name + " is missing");
		}
	}

	/** @return the rows of swcat_interpretation, one per name in the order of the file */
	public List<TableCatInterpretation.Row> toRows() {
		List<TableCatInterpretation.Row> rows = new ArrayList<>();
		for (Map.Entry<String, Double> entry : values.entrySet()) rows.add(new TableCatInterpretation.Row(entry.getKey(), entry.getValue()));
		return rows;
	}

	/** The catalog from the rows of swcat_interpretation; unknown names and values out of range are left out and named. */
	static InterpretationCatalog fromRows(List<TableCatInterpretation.Row> rows) {
		InterpretationCatalog catalog = new InterpretationCatalog();
		if (rows.isEmpty()) catalog.problems.add(TableCatInterpretation.TABLE_NAME + " is empty");
		for (TableCatInterpretation.Row row : rows) {
			String outOfRange = NAMES.contains(row.name) ? outOfRange(row.name, row.value) : "unknown name " + row.name;
			if (outOfRange != null) {
				catalog.problems.add(TableCatInterpretation.TABLE_NAME + ": " + outOfRange);
				continue;
			}
			catalog.values.put(row.name, row.value);
		}
		if (!rows.isEmpty()) catalog.addMissing();
		return catalog;
	}

	/** @return the value of the name; NaN if the catalog does not have it */
	public double get(String name) {
		Double value = values.get(name);
		return value == null ? Double.NaN : value;
	}

	/** @return what could not be read; empty if all is well */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
