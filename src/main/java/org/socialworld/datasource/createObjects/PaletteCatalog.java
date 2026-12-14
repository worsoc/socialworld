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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;

/**
 * The colour palettes of the classes (appearance and features concept A5, A5a, A5b; build plan B3.2, 2026-12-14),
 * read from palette.csv next to composition.csv and surface.csv. A line holds the alternatives of a key, each a
 * colour set with shares or {@code natural} (the natural colour of the surface). The key is
 * <ul>
 * <li>the simple name of an item class, or {@code Human},</li>
 * <li>{@code <class>/<material>} for the instances whose surface has this main material,</li>
 * <li>each of them with {@code .<surface>} for one surface only (the endings of the PropertyName
 * stateAppearance_colour..., in lower case: frontside, skin, hair, ...).</li>
 * </ul>
 * Living beings ({@code Human}) have no {@code natural}, and the lines of their surfaces have the same number of
 * alternatives, so the k-th alternative of every line is one phenotype (A5b). A line with a mistake is left out and
 * named in the problems; the other lines are read all the same. Only the DCT and the tests read the file (catalogs in
 * the DB, principle 2); the DCT draws the colour sets and swkind_colourset from it.
 */
public final class PaletteCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/palette.csv";

	/** The class of every human. */
	public static final String HUMAN = "Human";
	/** The alternative that stands for the natural colour of the surface. */
	public static final String NATURAL = "natural";
	/** Separates the class from the main material of the surface in a key (Hat/straw). */
	public static final String MATERIAL_SEPARATOR = "/";
	/** Separates the surface in a key (Human.skin). */
	public static final String SURFACE_SEPARATOR = ".";

	private static final String COLOUR_PREFIX = "stateAppearance_colour";

	/** One alternative of a line: the natural colour, or colours with their shares in percent (sum 100). */
	public static final class Alternative {
		public final boolean natural;
		public final List<Colour> colours;
		public final List<Integer> shares;

		Alternative(boolean natural, List<Colour> colours, List<Integer> shares) {
			this.natural = natural;
			this.colours = Collections.unmodifiableList(colours);
			this.shares = Collections.unmodifiableList(shares);
		}

		@Override
		public String toString() {
			if (natural) return NATURAL;
			StringBuilder text = new StringBuilder();
			for (int i = 0; i < colours.size(); i++) {
				if (i > 0) text.append(',');
				text.append(colours.get(i).name()).append(':').append(shares.get(i));
			}
			return text.toString();
		}
	}

	private final Map<String, List<Alternative>> lines = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	/**
	 * Reads the file: only the DCT and the tests read a catalog file (catalogs in the DB, principle 2). This catalog
	 * has no image in the DB; the DCT draws its sets from it ("Farbpaletten aus Katalog").
	 */
	public static PaletteCatalog fromFile() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = PaletteCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				PaletteCatalog empty = new PaletteCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			PaletteCatalog empty = new PaletteCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static PaletteCatalog parse(List<String> lines) {
		PaletteCatalog catalog = new PaletteCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 2) {
				catalog.problems.add(where + ": expected <key>;<alternatives>");
				continue;
			}
			String key = fields[0].trim();
			String problem = checkKey(key);
			if (problem != null) {
				catalog.problems.add(where + ": " + problem);
				continue;
			}
			if (catalog.lines.containsKey(key)) {
				catalog.problems.add(where + ": " + key + " twice");
				continue;
			}
			List<Alternative> alternatives = new ArrayList<>();
			for (String text : fields[1].split("\\|", -1)) {
				Alternative alternative = parseAlternative(text.trim(), where, catalog.problems);
				if (alternative == null) {
					alternatives = null;
					break;
				}
				if (alternative.natural && classOf(key).equals(HUMAN)) {
					catalog.problems.add(where + ": a living being has no natural colour");
					alternatives = null;
					break;
				}
				alternatives.add(alternative);
			}
			if (alternatives != null) catalog.lines.put(key, Collections.unmodifiableList(alternatives));
		}
		catalog.checkPhenotypes();
		return catalog;
	}

	/** A5b: the lines of a living being have the same number of alternatives. */
	private void checkPhenotypes() {
		Integer count = null;
		for (Map.Entry<String, List<Alternative>> line : lines.entrySet()) {
			if (!classOf(line.getKey()).equals(HUMAN)) continue;
			if (count == null) count = line.getValue().size();
			else if (count != line.getValue().size()) {
				problems.add(line.getKey() + ": " + line.getValue().size() + " alternatives, the other lines of " + HUMAN
						+ " have " + count + " (the k-th alternatives belong together)");
			}
		}
	}

	private static Alternative parseAlternative(String text, String where, List<String> problems) {
		if (text.equals(NATURAL)) return new Alternative(true, new ArrayList<Colour>(), new ArrayList<Integer>());
		List<Colour> colours = new ArrayList<>();
		List<Integer> shares = new ArrayList<>();
		int sum = 0;
		for (String part : text.split(",", -1)) {
			String[] colourAndShare = part.trim().split(":", -1);
			if (colourAndShare.length != 2) {
				problems.add(where + ": expected <colour>:<share> or natural, not " + part.trim());
				return null;
			}
			Colour colour = Colour.fromName(colourAndShare[0].trim());
			if (colour == Colour.nothing) {
				problems.add(where + ": unknown colour " + colourAndShare[0].trim());
				return null;
			}
			if (colours.contains(colour)) {
				problems.add(where + ": " + colour.name() + " twice in one alternative");
				return null;
			}
			int share;
			try {
				share = Integer.parseInt(colourAndShare[1].trim());
			} catch (NumberFormatException e) {
				problems.add(where + ": the share of " + colour.name() + " must be a whole number");
				return null;
			}
			if (share < 1 || share > 100) {
				problems.add(where + ": the share of " + colour.name() + " must be 1 .. 100");
				return null;
			}
			colours.add(colour);
			shares.add(share);
			sum += share;
		}
		if (sum != 100) {
			problems.add(where + ": the shares of " + text + " give " + sum + ", not 100");
			return null;
		}
		return new Alternative(false, colours, shares);
	}

	/** @return what is wrong with the key, null if it is a valid key */
	private static String checkKey(String key) {
		String rest = key;
		int dot = rest.indexOf(SURFACE_SEPARATOR);
		if (dot >= 0) {
			String surface = rest.substring(dot + SURFACE_SEPARATOR.length());
			if (surfaceOf(surface) == null) return "unknown surface " + surface;
			rest = rest.substring(0, dot);
		}
		int at = rest.indexOf(MATERIAL_SEPARATOR);
		String className = (at >= 0) ? rest.substring(0, at) : rest;
		if (at >= 0) {
			if (className.equals(HUMAN)) return "a living being has no line by material";
			String materialName = rest.substring(at + MATERIAL_SEPARATOR.length());
			if (Material.fromName(materialName) == Material.nothing) return "unknown material " + materialName;
		}
		if (className.equals(HUMAN)) return null;
		if (StartEquipmentCatalog.fullClassName(className) == null) return "unknown item class " + className;
		return null;
	}

	/** @return the class of a key: Human of Human.skin, Hat of Hat/straw.upperside */
	static String classOf(String key) {
		int end = key.length();
		int dot = key.indexOf(SURFACE_SEPARATOR);
		if (dot >= 0) end = dot;
		int at = key.indexOf(MATERIAL_SEPARATOR);
		if (at >= 0 && at < end) end = at;
		return key.substring(0, end);
	}

	/** @return the name of a colour surface in a key (frontside, skin, ...), null if it is no colour surface */
	public static String surfaceName(PropertyName colourSurface) {
		String name = colourSurface.name();
		if (!name.startsWith(COLOUR_PREFIX) || name.length() == COLOUR_PREFIX.length()) return null;
		String ending = name.substring(COLOUR_PREFIX.length());
		return Character.toLowerCase(ending.charAt(0)) + ending.substring(1);
	}

	/** @return the colour surface with this name in a key, null if there is none */
	public static PropertyName surfaceOf(String surfaceName) {
		for (PropertyName name : PropertyName.values()) {
			if (surfaceName.equals(surfaceName(name))) return name;
		}
		return null;
	}

	/** @return the names of all colour surfaces, in the order of PropertyName */
	public static Set<String> surfaceNames() {
		Set<String> names = new LinkedHashSet<>();
		for (PropertyName name : PropertyName.values()) {
			String surface = surfaceName(name);
			if (surface != null) names.add(surface);
		}
		return names;
	}

	/** The alternatives of the key, an empty list if the catalog does not know it. */
	public List<Alternative> get(String key) {
		List<Alternative> found = lines.get(key);
		return (found == null) ? Collections.<Alternative>emptyList() : found;
	}

	/** The keys, in the order of the file. */
	public Set<String> keys() {
		return Collections.unmodifiableSet(lines.keySet());
	}

	/** @return what could not be read; empty if all is well */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
