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

import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.createObjects.CompositionCatalog.Recipe;

/**
 * The surface of the objects (appearance and features concept A7, A7a, build plan B2.2, 2026-12-09), read from
 * surface.csv next to composition.csv: the same recipes, but shares of the area. The key is
 * <ul>
 * <li>{@code Human} for every human, whatever its body build (E1),</li>
 * <li>the simple name of an item class, or</li>
 * <li>{@code <class>/<material>} for the instances of the class whose composition has this main material.</li>
 * </ul>
 * An item without a line has the surface of its composition. A line with a mistake is left out and named in the
 * problems; the other lines are read all the same.
 */
public final class SurfaceCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/surface.csv";

	/** The key of every human. */
	public static final String HUMAN_KEY = "Human";

	/** Separates the class from the main material in a key (Hat/straw). */
	public static final String MATERIAL_SEPARATOR = "/";

	private final Map<String, List<Recipe>> recipes = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	/** @return the key of the instances of the class with this main material, for example Hat/straw */
	public static String keyOf(String className, Material mainMaterial) {
		return className + MATERIAL_SEPARATOR + mainMaterial.name();
	}

	/**
	 * Reads the file (catalogs in the DB, K7, build plan C3, 2026-12-09): only the DCT and the tests read a catalog
	 * file. This catalog has no image in the DB; the DCT draws its sets from it ("Oberflächen aus Katalog").
	 */
	public static SurfaceCatalog fromFile() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = SurfaceCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				SurfaceCatalog empty = new SurfaceCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			SurfaceCatalog empty = new SurfaceCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static SurfaceCatalog parse(List<String> lines) {
		SurfaceCatalog catalog = new SurfaceCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 2) {
				catalog.problems.add(where + ": expected <key>;<recipes>");
				continue;
			}
			String key = fields[0].trim();
			String problem = checkKey(key);
			if (problem != null) {
				catalog.problems.add(where + ": " + problem);
				continue;
			}
			if (catalog.recipes.containsKey(key)) {
				catalog.problems.add(where + ": " + key + " twice");
				continue;
			}
			List<Recipe> alternatives = new ArrayList<>();
			boolean ok = true;
			for (String text : fields[1].split("\\|", -1)) {
				Recipe recipe = CompositionCatalog.parseRecipe(text, where, catalog.problems);
				if (recipe == null) {
					ok = false;
					break;
				}
				alternatives.add(recipe);
			}
			if (ok) catalog.recipes.put(key, Collections.unmodifiableList(alternatives));
		}
		return catalog;
	}

	/** @return what is wrong with the key, null if it is a valid key */
	private static String checkKey(String key) {
		if (key.equals(HUMAN_KEY)) return null;
		String className = key;
		int at = key.indexOf(MATERIAL_SEPARATOR);
		if (at >= 0) {
			className = key.substring(0, at);
			String materialName = key.substring(at + MATERIAL_SEPARATOR.length());
			if (Material.fromName(materialName) == Material.nothing) return "unknown material " + materialName;
		}
		if (StartEquipmentCatalog.fullClassName(className) == null) return "unknown item class " + className;
		return null;
	}

	/** The alternatives of the key, an empty list if the catalog does not know it. */
	public List<Recipe> get(String key) {
		List<Recipe> found = recipes.get(key);
		return (found == null) ? Collections.<Recipe>emptyList() : found;
	}

	/** The keys, in the order of the file. */
	public Set<String> keys() {
		return Collections.unmodifiableSet(recipes.keySet());
	}

	/** @return what could not be read; empty if all is well */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
