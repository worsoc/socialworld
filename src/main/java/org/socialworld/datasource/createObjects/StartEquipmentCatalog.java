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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatStartEquipment;
import org.socialworld.objects.concrete.clothes.Glove;
import org.socialworld.objects.concrete.clothes.Shoe;
import org.socialworld.objects.concrete.clothes.Sock;

/**
 * The start equipment of the 100 characters (inventory concept V3, 2026-11-23), read from equipment.csv next to
 * characters.csv; since 2026-12-09 the simulation reads its image swcat_startequipment (catalogs in the DB):
 * <ul>
 * <li>{@code kit;<name>;<clothes>} a set of clothes; a shoe, sock or glove stands for a pair</li>
 * <li>{@code <no>;<kit>;<more clothes>;<items>;<flags>} the equipment of character no; {@code Container(Liquid)} is
 * a container with its content; flag {@code barefoot} leaves out shoes and socks</li>
 * </ul>
 * The more clothes come first: they take their place, and a piece of the kit for the same place is left out
 * (a fur cloak instead of the cloak of the kit). Names are the simple names of the item classes.
 * A piece of clothing may name its material in brackets, {@code Apron[leather]} (item class or composition, step 2,
 * 2026-11-25): it gets a variant whose main material that is; composition.csv must have such an alternative.
 */
public final class StartEquipmentCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/equipment.csv";

	private static final String BASE = "org.socialworld.objects.concrete.";
	private static final String[] PACKAGES = {
		"clothes.caps", "clothes.shirts", "clothes.trousers", "clothes.dresses", "clothes.overgarments",
		"clothes.shoes", "clothes.gloves",
		"clothes",	// since 2026-11-25 Cap, Shirt, Shoe, Sock, Glove and Dress are concrete themselves
		"tools", "weapons", "containers", "valuables", "devotional", "writing", "pastime",
		"eatable.fruits", "eatable.veggies", "eatable.meat", "eatable.fish", "eatable.bakery", "eatable.dairy",
		"eatable.sweets", "eatable.forage", "eatable.liquids", "eatable",
		"plantparts", "animalparts", "solids"
	};

	/**
	 * The side of a piece; since 2026-12-09 with a fixed number for swcat_startequipment (catalogs in the DB, E4),
	 * which does not depend on the order of the values.
	 */
	public enum Side {
		none(0), left(1), right(2);

		private final int index;

		Side(int index) {
			this.index = index;
		}

		public int getIndex() {
			return index;
		}

		/** @return the side with this number, null for an unknown number (none is a real side) */
		public static Side getName(int index) {
			for (Side side : values()) if (side.index == index) return side;
			return null;
		}
	}

	/**
	 * Which list of an Entry a row of swcat_startequipment belongs to (catalogs in the DB, E4, 2026-12-09), with a
	 * fixed number; the Entry keeps its three lists, the part is only needed for the rows.
	 */
	public enum Part {
		clothes(1), item(2), content(3);

		private final int index;

		Part(int index) {
			this.index = index;
		}

		public int getIndex() {
			return index;
		}

		/** @return the part with this number, null for an unknown number */
		public static Part getName(int index) {
			for (Part part : values()) if (part.index == index) return part;
			return null;
		}
	}

	/** One piece of clothing with its side (left and right for the pairs) and the material asked for, if any. */
	public static final class Piece {
		public final String className;
		public final Side side;
		/** the main material of the variant, Material.nothing if the piece does not name one */
		public final Material material;
		Piece(String className, Side side, Material material) {
			this.className = className;
			this.side = side;
			this.material = material;
		}
		@Override
		public String toString() {
			return className.substring(className.lastIndexOf('.') + 1)
					+ (material == Material.nothing ? "" : "[" + material.name() + "]")
					+ (side == Side.none ? "" : "(" + side + ")");
		}
	}

	/** The equipment of one character. */
	public static final class Entry {
		public final int number;
		public final List<Piece> clothes;
		public final List<String> items;
		public final List<String> contents;		// the liquids in the containers (they come with V5)
		/** only from the file; it is applied already (no shoes, no socks), so the rows of the DB do not carry it */
		public final boolean barefoot;
		Entry(int number, List<Piece> clothes, List<String> items, List<String> contents, boolean barefoot) {
			this.number = number;
			this.clothes = Collections.unmodifiableList(clothes);
			this.items = Collections.unmodifiableList(items);
			this.contents = Collections.unmodifiableList(contents);
			this.barefoot = barefoot;
		}
	}

	private static StartEquipmentCatalog instance;

	private final Map<Integer, Entry> entries = new HashMap<>();
	private final List<String> problems = new ArrayList<>();

	// the composition the pieces with a material are checked against; only when reading the file
	private CompositionCatalog composition;

	/**
	 * The catalog of the simulation: built from swcat_startequipment once (catalogs in the DB, K7, build plan C3,
	 * 2026-12-09). Without a database, or with an empty table, the catalog is empty and says so in its problems.
	 */
	public static synchronized StartEquipmentCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static StartEquipmentCatalog fromDatabase() {
		try {
			return fromRows(new TableCatStartEquipment().readAll());
		} catch (RuntimeException e) {
			StartEquipmentCatalog empty = new StartEquipmentCatalog();
			empty.problems.add(TableCatStartEquipment.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	/**
	 * Reads the file (catalogs in the DB, K7, build plan C3, 2026-12-09): only the DCT and the tests read a catalog
	 * file; the simulation reads swcat_startequipment. A piece with a material is checked against composition.csv,
	 * which is read along.
	 */
	public static StartEquipmentCatalog fromFile() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = StartEquipmentCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				StartEquipmentCatalog empty = new StartEquipmentCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			StartEquipmentCatalog empty = new StartEquipmentCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static StartEquipmentCatalog parse(List<String> lines) {
		return parse(lines, CompositionCatalog.fromFile());
	}

	static StartEquipmentCatalog parse(List<String> lines, CompositionCatalog composition) {
		StartEquipmentCatalog catalog = new StartEquipmentCatalog();
		catalog.composition = composition;
		Map<String, List<String>> kits = new HashMap<>();
		List<String[]> characters = new ArrayList<>();

		for (String raw : lines) {
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String[] f = line.split(";", -1);
			if (f[0].equals("kit")) {
				if (f.length < 3) { catalog.problems.add("kit line without clothes: " + line); continue; }
				kits.put(f[1].trim(), names(f[2]));
			} else {
				characters.add(f);
			}
		}
		for (String[] f : characters) {
			int number;
			try {
				number = Integer.parseInt(f[0].trim());
			} catch (NumberFormatException e) {
				catalog.problems.add("no character number: " + String.join(";", f));
				continue;
			}
			String kit = f.length > 1 ? f[1].trim() : "";
			List<String> kitClothes = kits.get(kit);
			if (kitClothes == null) {
				catalog.problems.add("character " + number + ": unknown kit '" + kit + "'");
				kitClothes = new ArrayList<>();
			}
			List<String> more = f.length > 2 ? names(f[2]) : new ArrayList<>();
			List<String> itemNames = f.length > 3 ? names(f[3]) : new ArrayList<>();
			boolean barefoot = f.length > 4 && names(f[4]).contains("barefoot");

			List<Piece> clothes = new ArrayList<>();
			for (String name : more) catalog.addPieces(clothes, name, barefoot, number);
			for (String name : kitClothes) catalog.addPieces(clothes, name, barefoot, number);

			List<String> items = new ArrayList<>();
			List<String> contents = new ArrayList<>();
			for (String name : itemNames) {
				String container = name;
				int open = name.indexOf('(');
				if (open > 0 && name.endsWith(")")) {
					container = name.substring(0, open);
					String content = catalog.resolve(name.substring(open + 1, name.length() - 1), number);
					if (content != null) contents.add(content);
				}
				String className = catalog.resolve(container, number);
				if (className != null) items.add(className);
			}
			if (catalog.entries.containsKey(number)) catalog.problems.add("character " + number + " twice");
			catalog.entries.put(number, new Entry(number, clothes, items, contents, barefoot));
		}
		return catalog;
	}

	private void addPieces(List<Piece> clothes, String name, boolean barefoot, int number) {
		Material material = Material.nothing;
		int open = name.indexOf('[');
		if (open > 0 && name.endsWith("]")) {
			String materialName = name.substring(open + 1, name.length() - 1).trim();
			name = name.substring(0, open).trim();
			material = Material.fromName(materialName);
			if (material == Material.nothing) {
				problems.add("character " + number + ": unknown material '" + materialName + "' for " + name);
				return;
			}
			if (!hasAlternativeOf(name, material)) {
				problems.add("character " + number + ": composition.csv has no alternative of " + name + " made of " + materialName);
				return;
			}
		}
		String className = resolve(name, number);
		if (className == null) return;
		Class<?> c = classOf(className);
		boolean pair = Shoe.class.isAssignableFrom(c) || Sock.class.isAssignableFrom(c) || Glove.class.isAssignableFrom(c);
		boolean foot = Shoe.class.isAssignableFrom(c) || Sock.class.isAssignableFrom(c);
		if (barefoot && foot) return;
		if (pair) {
			clothes.add(new Piece(className, Side.left, material));
			clothes.add(new Piece(className, Side.right, material));
		} else {
			clothes.add(new Piece(className, Side.none, material));
		}
	}

	/** @return whether one of the alternatives of the class in composition.csv has this main material */
	private boolean hasAlternativeOf(String simpleName, Material material) {
		for (CompositionCatalog.Recipe recipe : composition.get(simpleName)) {
			if (recipe.parts.get(recipe.indexOfMain()).material == material) return true;
		}
		return false;
	}

	private String resolve(String simpleName, int number) {
		String full = fullClassName(simpleName);
		if (full == null) problems.add("character " + number + ": unknown item class '" + simpleName + "'");
		return full;
	}

	private static List<String> names(String field) {
		List<String> result = new ArrayList<>();
		for (String part : field.split(",")) {
			String name = part.trim();
			if (!name.isEmpty()) result.add(name);
		}
		return result;
	}

	private static Class<?> classOf(String className) {
		try {
			return Class.forName(className);
		} catch (ClassNotFoundException e) {
			return Object.class;
		}
	}

	/**
	 * @return the full class name of an item class given by its simple name, null if there is none
	 */
	public static String fullClassName(String simpleName) {
		for (String pkg : PACKAGES) {
			String candidate = BASE + pkg + "." + simpleName;
			try {
				Class.forName(candidate, false, StartEquipmentCatalog.class.getClassLoader());
				return candidate;
			} catch (ClassNotFoundException e) {
				// next package
			}
		}
		return null;
	}

	/**
	 * @return the rows of swcat_startequipment (catalogs in the DB, K3): per character in the order of the numbers
	 *         first the clothes, then the items, then the contents, each in its order; the class as simple name
	 */
	public List<TableCatStartEquipment.Row> toRows() {
		List<TableCatStartEquipment.Row> rows = new ArrayList<>();
		for (Integer number : new TreeSet<>(entries.keySet())) {
			Entry entry = entries.get(number);
			int lfdNr = 0;
			for (Piece piece : entry.clothes) {
				rows.add(new TableCatStartEquipment.Row(number, ++lfdNr, Part.clothes.getIndex(), simpleName(piece.className),
						piece.side.getIndex(), piece.material.getIndex()));
			}
			for (String className : entry.items) {
				rows.add(new TableCatStartEquipment.Row(number, ++lfdNr, Part.item.getIndex(), simpleName(className),
						Side.none.getIndex(), Material.nothing.getIndex()));
			}
			for (String className : entry.contents) {
				rows.add(new TableCatStartEquipment.Row(number, ++lfdNr, Part.content.getIndex(), simpleName(className),
						Side.none.getIndex(), Material.nothing.getIndex()));
			}
		}
		return rows;
	}

	/**
	 * The catalog from the rows of swcat_startequipment (K3): the simple class names are resolved as for the file
	 * (fullClassName); there is no check against composition.csv, the DCT did it before writing. A row with an
	 * unknown class, part, side or material is left out and named.
	 */
	static StartEquipmentCatalog fromRows(List<TableCatStartEquipment.Row> rows) {
		StartEquipmentCatalog catalog = new StartEquipmentCatalog();
		if (rows.isEmpty()) catalog.problems.add(TableCatStartEquipment.TABLE_NAME + " is empty");
		Map<Integer, List<Piece>> clothes = new TreeMap<>();
		Map<Integer, List<String>> items = new HashMap<>();
		Map<Integer, List<String>> contents = new HashMap<>();
		for (TableCatStartEquipment.Row row : rows) {
			String where = TableCatStartEquipment.TABLE_NAME + " character " + row.characterNo + " row " + row.lfdNr;
			clothes.computeIfAbsent(row.characterNo, n -> new ArrayList<>());
			String className = fullClassName(row.className);
			Part part = Part.getName(row.part);
			Side side = Side.getName(row.side);
			Material material = Material.getName(row.material);
			if (className == null || part == null || side == null
					|| (material == Material.nothing && row.material != Material.nothing.getIndex())) {
				catalog.problems.add(where + ": unknown " + (className == null ? "item class " + row.className
						: part == null ? "part " + row.part : side == null ? "side " + row.side : "material " + row.material));
				continue;
			}
			if (part == Part.clothes) clothes.get(row.characterNo).add(new Piece(className, side, material));
			else if (part == Part.item) items.computeIfAbsent(row.characterNo, n -> new ArrayList<>()).add(className);
			else contents.computeIfAbsent(row.characterNo, n -> new ArrayList<>()).add(className);
		}
		for (Map.Entry<Integer, List<Piece>> entry : clothes.entrySet()) {
			int number = entry.getKey();
			catalog.entries.put(number, new Entry(number, entry.getValue(),
					items.getOrDefault(number, new ArrayList<>()), contents.getOrDefault(number, new ArrayList<>()), false));
		}
		return catalog;
	}

	private static String simpleName(String fullClassName) {
		return fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
	}

	/**
	 * @return the equipment of the character, null if it has none
	 */
	public Entry get(int characterNumber) {
		return entries.get(characterNumber);
	}

	public int size() {
		return entries.size();
	}

	/**
	 * @return what could not be read (unknown kits or classes); empty if all is well
	 */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
