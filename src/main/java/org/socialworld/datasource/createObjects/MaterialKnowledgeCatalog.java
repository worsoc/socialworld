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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMaterialKnowledge;

/**
 * The materials a character knows at the start by trade or life (concept appearance and features 7b.6, build plan M11
 * N3, 2026-12-15), read from material_knowledge.csv by the DCT and the tests, from swcat_materialknowledge by the
 * simulation when it creates a world:
 * <ul>
 * <li>{@code *;<materials>} known by everyone; {@code <no>;<materials>} known by the character with the number in
 * characters.csv</li>
 * <li>materials = comma list of names in Material, each once per line</li>
 * </ul>
 * A line with a mistake is left out and named in the problems. Whether the numbers are characters of characters.csv is
 * checked by CatalogCheck.
 */
public final class MaterialKnowledgeCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/material_knowledge.csv";
	public static final String EVERYONE_KEY = "*";

	private static MaterialKnowledgeCatalog instance;

	private final Map<Integer, List<Material>> materials = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	/**
	 * The catalog of the simulation: built from swcat_materialknowledge once. Without a database, or with an empty
	 * table, the catalog is empty and says so in its problems.
	 */
	public static synchronized MaterialKnowledgeCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static MaterialKnowledgeCatalog fromDatabase() {
		try {
			return fromRows(new TableCatMaterialKnowledge().readAll());
		} catch (RuntimeException e) {
			MaterialKnowledgeCatalog empty = new MaterialKnowledgeCatalog();
			empty.problems.add(TableCatMaterialKnowledge.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	/** Reads the file: only the DCT and the tests read a catalog file; the simulation reads swcat_materialknowledge. */
	public static MaterialKnowledgeCatalog fromFile() {
		MaterialKnowledgeCatalog catalog = new MaterialKnowledgeCatalog();
		List<String> lines = CatalogLines.read(RESOURCE, catalog.problems);
		return lines == null ? catalog : parse(lines);
	}

	static MaterialKnowledgeCatalog parse(List<String> lines) {
		MaterialKnowledgeCatalog catalog = new MaterialKnowledgeCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 2) {
				catalog.problems.add(where + ": expected <no>;<materials> or *;<materials>");
				continue;
			}
			String key = fields[0].trim();
			int characterNo;
			if (key.equals(EVERYONE_KEY)) characterNo = TableCatMaterialKnowledge.EVERYONE;
			else {
				try {
					characterNo = Integer.parseInt(key);
				} catch (NumberFormatException e) {
					characterNo = -1;
				}
				if (characterNo < 1) {
					catalog.problems.add(where + ": " + key + " is neither * nor a character number of at least 1");
					continue;
				}
			}
			if (catalog.materials.containsKey(characterNo)) {
				catalog.problems.add(where + ": " + key + " twice");
				continue;
			}
			List<Material> found = new ArrayList<>();
			String wrong = null;
			for (String name : fields[1].split(",", -1)) {
				Material material = Material.fromName(name.trim());
				if (material == Material.nothing || found.contains(material)) {
					wrong = name.trim();
					break;
				}
				found.add(material);
			}
			if (wrong != null) {
				catalog.problems.add(where + ": material '" + wrong + "' unknown or twice");
				continue;
			}
			catalog.materials.put(characterNo, Collections.unmodifiableList(found));
		}
		return catalog;
	}

	/** @return the rows of swcat_materialknowledge, one per character and material in the order of the file */
	public List<TableCatMaterialKnowledge.Row> toRows() {
		List<TableCatMaterialKnowledge.Row> rows = new ArrayList<>();
		for (Map.Entry<Integer, List<Material>> entry : materials.entrySet()) {
			for (Material material : entry.getValue()) rows.add(new TableCatMaterialKnowledge.Row(entry.getKey(), material.getIndex()));
		}
		return rows;
	}

	/** The catalog from the rows of swcat_materialknowledge; an unknown material or a negative number is left out and named. */
	static MaterialKnowledgeCatalog fromRows(List<TableCatMaterialKnowledge.Row> rows) {
		MaterialKnowledgeCatalog catalog = new MaterialKnowledgeCatalog();
		if (rows.isEmpty()) catalog.problems.add(TableCatMaterialKnowledge.TABLE_NAME + " is empty");
		Map<Integer, List<Material>> collected = new LinkedHashMap<>();
		for (TableCatMaterialKnowledge.Row row : rows) {
			Material material = Material.getName(row.material);
			if (row.characterNo < 0 || material == Material.nothing) {
				catalog.problems.add(TableCatMaterialKnowledge.TABLE_NAME + ": character " + row.characterNo + ", material "
						+ row.material + " out of range");
				continue;
			}
			List<Material> list = collected.computeIfAbsent(row.characterNo, no -> new ArrayList<>());
			if (!list.contains(material)) list.add(material);
		}
		for (Map.Entry<Integer, List<Material>> entry : collected.entrySet()) {
			catalog.materials.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
		}
		return catalog;
	}

	/** @return the materials everyone knows */
	public List<Material> everyone() {
		return get(TableCatMaterialKnowledge.EVERYONE);
	}

	/** @return the materials of the character beyond those of everyone, empty if it has no line */
	public List<Material> get(int characterNo) {
		List<Material> found = materials.get(characterNo);
		return found == null ? Collections.<Material>emptyList() : found;
	}

	/** @return the character numbers with a line of their own (without everyone), in the order of the file */
	public Set<Integer> characterNumbers() {
		Set<Integer> numbers = new java.util.LinkedHashSet<>(materials.keySet());
		numbers.remove(TableCatMaterialKnowledge.EVERYONE);
		return Collections.unmodifiableSet(numbers);
	}

	/** @return what could not be read; empty if all is well */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
