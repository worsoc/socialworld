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
import java.util.Set;

import org.socialworld.attributes.BodyBuild;

/**
 * The typical mass of the item classes and of the humans by body build (mass concept D4, D6, step 3, 2026-11-27),
 * read from mass.csv next to composition.csv:
 * <ul>
 * <li>{@code <class>;<mass>;<spread>} one line per item class (its simple name) or per body build
 * ({@code Human.<build>}, the same keys as in composition.csv)</li>
 * <li>mass = the typical mass of one instance in whole grams, at least 1</li>
 * <li>spread = how far an instance may differ, in percent of the mass, 0 .. 50</li>
 * </ul>
 * A line with a mistake is left out and named in the problems; the other lines are read all the same.
 */
public final class MassCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/mass.csv";

	/** The largest spread in percent: an instance never weighs less than half of the typical mass. */
	public static final int MAX_SPREAD = 50;

	/** The typical mass of a class and how far an instance may differ. */
	public static final class Entry {
		public final int grams;
		public final int spreadPercent;

		Entry(int grams, int spreadPercent) {
			this.grams = grams;
			this.spreadPercent = spreadPercent;
		}

		@Override
		public String toString() {
			return grams + " g +-" + spreadPercent + " %";
		}
	}

	private static MassCatalog instance;

	private final Map<String, Entry> entries = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	public static synchronized MassCatalog getInstance() {
		if (instance == null) instance = load();
		return instance;
	}

	static MassCatalog load() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = MassCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				MassCatalog empty = new MassCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			MassCatalog empty = new MassCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static MassCatalog parse(List<String> lines) {
		MassCatalog catalog = new MassCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 3) {
				catalog.problems.add(where + ": expected <class>;<mass>;<spread>");
				continue;
			}
			String className = fields[0].trim();
			if (CompositionCatalog.isHumanKey(className)) {
				String build = className.substring(CompositionCatalog.HUMAN_PREFIX.length());
				try {
					BodyBuild.fromName(build);
				} catch (IllegalArgumentException e) {
					catalog.problems.add(where + ": unknown body build " + build);
					continue;
				}
			}
			else if (StartEquipmentCatalog.fullClassName(className) == null) {
				catalog.problems.add(where + ": unknown item class " + className);
				continue;
			}
			if (catalog.entries.containsKey(className)) {
				catalog.problems.add(where + ": " + className + " twice");
				continue;
			}
			int grams;
			int spread;
			try {
				grams = Integer.parseInt(fields[1].trim());
				spread = Integer.parseInt(fields[2].trim());
			} catch (NumberFormatException e) {
				catalog.problems.add(where + ": mass and spread must be whole numbers");
				continue;
			}
			if (grams < 1) {
				catalog.problems.add(where + ": mass " + grams + " must be at least 1 g");
				continue;
			}
			if (spread < 0 || spread > MAX_SPREAD) {
				catalog.problems.add(where + ": spread " + spread + " must be 0 .. " + MAX_SPREAD + " %");
				continue;
			}
			catalog.entries.put(className, new Entry(grams, spread));
		}
		return catalog;
	}

	/** The entry of the class (simple name) or of the human key, null if the catalog does not know it. */
	public Entry get(String className) {
		return entries.get(className);
	}

	/** The simple names of the classes and the human keys ("Human." + build), in the order of the file. */
	public Set<String> classNames() {
		return Collections.unmodifiableSet(entries.keySet());
	}

	/** @return what could not be read; empty if all is well */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
