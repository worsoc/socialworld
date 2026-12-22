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

import org.socialworld.datasource.tablesSimulation.catalogs.TableCatPredation;
import org.socialworld.objects.Animal;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.concrete.animals.Fish;
import org.socialworld.objects.concrete.animals.Insect;
import org.socialworld.objects.concrete.animals.Invertebrate;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;

/**
 * Who hunts whom (animal plan E2.2, 2026-12-22), read from predation.csv next to diet.csv:
 * <ul>
 * <li>{@code <hunter>;<prey>;<share>} one line per pair, hunter and prey as simple names of animal classes (species or
 * groups); a line holds for all classes below</li>
 * <li>share = 1 .. 100: the wish of the hunter to hunt that prey and the fear of the prey of that hunter, from the
 * same line for both sides</li>
 * </ul>
 * For a pair of classes the line of the nearest hunter class counts, among those the one of the nearest prey class.
 * Neither side may be one of the eight animal classes (Mammal would take the humans too, since phase H they are
 * mammals) or a humanoid. The simulation reads swcat_predation, only the DCT and the tests read the file. A line with
 * a mistake is left out and named in the problems; the other lines are read all the same.
 */
public final class PredationCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/predation.csv";

	/** One pair: hunter and prey as simple class names, the share. */
	public static final class Line {
		public final String hunter;
		public final String prey;
		public final int share;

		Line(String hunter, String prey, int share) {
			this.hunter = hunter;
			this.prey = prey;
			this.share = share;
		}
	}

	private static PredationCatalog instance;

	// hunter -> prey -> share, in the order of the file
	private final Map<String, Map<String, Integer>> shares = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	/**
	 * The catalog of the simulation: built from swcat_predation once. Without a database, or with an empty table, the
	 * catalog is empty and says so in its problems; nobody hunts then.
	 */
	public static synchronized PredationCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static PredationCatalog fromDatabase() {
		try {
			return fromRows(new TableCatPredation().readAll());
		} catch (RuntimeException e) {
			PredationCatalog empty = new PredationCatalog();
			empty.problems.add(TableCatPredation.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	/** Reads the file: only the DCT and the tests read a catalog file; the simulation reads swcat_predation. */
	public static PredationCatalog fromFile() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = PredationCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				PredationCatalog empty = new PredationCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			PredationCatalog empty = new PredationCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static PredationCatalog parse(List<String> lines) {
		PredationCatalog catalog = new PredationCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 3) {
				catalog.problems.add(where + ": expected <hunter>;<prey>;<share>");
				continue;
			}
			String hunter = fields[0].trim();
			String prey = fields[1].trim();
			String mistake = classMistake("hunter", hunter);
			if (mistake == null) mistake = classMistake("prey", prey);
			if (mistake == null && hunter.equals(prey)) mistake = hunter + " hunts itself";
			int share = 0;
			if (mistake == null) {
				try {
					share = Integer.parseInt(fields[2].trim());
					if (share < 1 || share > 100) mistake = "the share must be 1 .. 100";
				} catch (NumberFormatException e) {
					mistake = "the share must be a whole number";
				}
			}
			if (mistake == null && catalog.shares.containsKey(hunter) && catalog.shares.get(hunter).containsKey(prey)) {
				mistake = hunter + ";" + prey + " twice";
			}
			if (mistake != null) {
				catalog.problems.add(where + ": " + mistake);
				continue;
			}
			catalog.put(hunter, prey, share);
		}
		return catalog;
	}

	/** @return what speaks against the class on that side of a line, null if it may stand there */
	static String classMistake(String side, String simpleName) {
		Class<?> type = animalClass(simpleName);
		if (type == null) return "unknown " + side + " " + simpleName;
		if (type.getSuperclass() == Animal.class) return side + " " + simpleName + " is a whole animal class";
		if (Humanoid.class.isAssignableFrom(type)) return side + " " + simpleName + " is a humanoid";
		return null;
	}

	/** @return the animal class of the simple name, null if there is none */
	static Class<?> animalClass(String simpleName) {
		String className = AnimalClasses.fullClassName(simpleName);
		if (className == null) return null;
		try {
			return Class.forName(className);
		} catch (ClassNotFoundException | LinkageError e) {
			return null;
		}
	}

	private void put(String hunter, String prey, int share) {
		shares.computeIfAbsent(hunter, name -> new LinkedHashMap<>()).put(prey, share);
	}

	/** @return the rows of swcat_predation, one per pair, in the order of the file */
	public List<TableCatPredation.Row> toRows() {
		List<TableCatPredation.Row> rows = new ArrayList<>();
		for (Line line : lines()) rows.add(new TableCatPredation.Row(line.hunter, line.prey, line.share));
		return rows;
	}

	/**
	 * The catalog from the rows of swcat_predation. The DCT checked the rows before writing them; a row with a share
	 * out of 1 .. 100 is left out and named.
	 */
	static PredationCatalog fromRows(List<TableCatPredation.Row> rows) {
		PredationCatalog catalog = new PredationCatalog();
		if (rows.isEmpty()) catalog.problems.add(TableCatPredation.TABLE_NAME + " is empty");
		for (TableCatPredation.Row row : rows) {
			if (row.share < 1 || row.share > 100) {
				catalog.problems.add(TableCatPredation.TABLE_NAME + " " + row.hunter + ";" + row.prey + ": share " + row.share
						+ " out of range");
				continue;
			}
			catalog.put(row.hunter, row.prey, row.share);
		}
		return catalog;
	}

	/**
	 * How much a being of the hunter class wants to hunt a being of the prey class, and how much that one fears it:
	 * the line of the nearest class above the hunter (or its own) that has lines, among them the one of the nearest
	 * class above the prey (or its own).
	 *
	 * @return the share 1 .. 100, 0 if no line holds for the pair
	 */
	public int shareOf(Class<?> hunterType, Class<?> preyType) {
		if (hunterType == null || preyType == null) return 0;
		for (Class<?> hunter = hunterType; hunter != null; hunter = hunter.getSuperclass()) {
			Map<String, Integer> preys = shares.get(hunter.getSimpleName());
			if (preys == null) continue;
			for (Class<?> prey = preyType; prey != null; prey = prey.getSuperclass()) {
				Integer share = preys.get(prey.getSimpleName());
				if (share != null) return share;
			}
		}
		return 0;
	}

	/**
	 * The hunter has to eat what it hunts: meat, fish for a fish, insects or worms for an insect or an invertebrate.
	 *
	 * @return the lines whose hunter has no such food in its diet (of its class or the nearest above), with the reason
	 */
	public List<String> dietProblems(DietCatalog diet) {
		List<String> found = new ArrayList<>();
		for (Line line : lines()) {
			Class<?> hunter = animalClass(line.hunter);
			Class<?> prey = animalClass(line.prey);
			if (hunter == null || prey == null) continue;
			DietSet hunterDiet = diet.dietOf(hunter);
			if (hunterDiet == null) {
				found.add(line.hunter + ";" + line.prey + ": " + line.hunter + " has no line in diet.csv");
				continue;
			}
			List<FoodKind> food = foodOf(prey);
			boolean eats = false;
			for (FoodKind kind : food) eats |= hunterDiet.contains(kind);
			if (!eats) found.add(line.hunter + ";" + line.prey + ": the diet of " + line.hunter + " has none of " + food);
		}
		return found;
	}

	/** @return the kinds of food a being of the class is as prey */
	static List<FoodKind> foodOf(Class<?> prey) {
		if (Fish.class.isAssignableFrom(prey)) return Collections.singletonList(FoodKind.fish);
		if (Insect.class.isAssignableFrom(prey) || Invertebrate.class.isAssignableFrom(prey)) {
			List<FoodKind> small = new ArrayList<>();
			small.add(FoodKind.insects);
			small.add(FoodKind.worms);
			return small;
		}
		return Collections.singletonList(FoodKind.meat);
	}

	/** @return all pairs, in the order of the file */
	public List<Line> lines() {
		List<Line> lines = new ArrayList<>();
		for (Map.Entry<String, Map<String, Integer>> hunter : shares.entrySet()) {
			for (Map.Entry<String, Integer> prey : hunter.getValue().entrySet()) {
				lines.add(new Line(hunter.getKey(), prey.getKey(), prey.getValue()));
			}
		}
		return lines;
	}

	public boolean isEmpty() {
		return shares.isEmpty();
	}

	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
