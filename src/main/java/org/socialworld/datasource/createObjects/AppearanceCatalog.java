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
import java.util.Set;
import java.util.function.Function;

import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Hardness;
import org.socialworld.attributes.properties.IEnumProperty;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialAppearance;
import org.socialworld.attributes.properties.Smell;
import org.socialworld.attributes.properties.Smoothness;
import org.socialworld.attributes.properties.Sound;
import org.socialworld.attributes.properties.Temperature;
import org.socialworld.attributes.properties.Wetness;

/**
 * The appearance of the materials (appearance and features concept A4, build plan B1.6, 2026-12-08), read from
 * appearance.csv next to composition.csv and mass.csv:
 * <ul>
 * <li>{@code <material>;<colour>;<gloss>;<wetness>;<smoothness>;<hardness>;<temperature>;<sound>;<smell>}, one line
 * per material</li>
 * <li>colour = the natural colour of the material, a name of {@link Colour}, never nothing</li>
 * <li>the other fields = a value name of the enum of the feature, or nothing when the feature does not apply (a
 * liquid has no hardness)</li>
 * </ul>
 * Brightness is no column, it comes from the colour. A line with a mistake is left out and named in the problems,
 * the other lines are read all the same; a material without a line is a problem too. The values of a line are a
 * {@link MaterialAppearance}.
 */
public final class AppearanceCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/appearance.csv";

	private static final int FIELDS = 9;
	private static final String NOTHING = "nothing";

	private static AppearanceCatalog instance;

	private final Map<Material, MaterialAppearance> entries = new EnumMap<>(Material.class);
	private final List<String> problems = new ArrayList<>();

	public static synchronized AppearanceCatalog getInstance() {
		if (instance == null) instance = load();
		return instance;
	}

	static AppearanceCatalog load() {
		List<String> lines = new ArrayList<>();
		try (InputStream in = AppearanceCatalog.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				AppearanceCatalog empty = new AppearanceCatalog();
				empty.problems.add("resource " + RESOURCE + " not found");
				return empty;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			AppearanceCatalog empty = new AppearanceCatalog();
			empty.problems.add("resource " + RESOURCE + " not readable: " + e.getMessage());
			return empty;
		}
		return parse(lines);
	}

	static AppearanceCatalog parse(List<String> lines) {
		AppearanceCatalog catalog = new AppearanceCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != FIELDS) {
				catalog.problems.add(where
						+ ": expected <material>;<colour>;<gloss>;<wetness>;<smoothness>;<hardness>;<temperature>;<sound>;<smell>");
				continue;
			}
			for (int i = 0; i < FIELDS; i++) fields[i] = fields[i].trim();

			Material material = Material.fromName(fields[0]);
			if (material == Material.nothing) {
				catalog.problems.add(where + ": unknown material " + fields[0]);
				continue;
			}
			if (catalog.entries.containsKey(material)) {
				catalog.problems.add(where + ": " + material + " twice");
				continue;
			}
			Colour colour = Colour.fromName(fields[1]);
			if (colour == Colour.nothing) {
				catalog.problems.add(where + ": unknown colour " + fields[1] + " (a material always has a colour)");
				continue;
			}
			List<String> wrong = new ArrayList<>();
			Gloss gloss = value(fields[2], Gloss::fromName, Gloss.nothing, "gloss", wrong);
			Wetness wetness = value(fields[3], Wetness::fromName, Wetness.nothing, "wetness", wrong);
			Smoothness smoothness = value(fields[4], Smoothness::fromName, Smoothness.nothing, "smoothness", wrong);
			Hardness hardness = value(fields[5], Hardness::fromName, Hardness.nothing, "hardness", wrong);
			Temperature temperature = value(fields[6], Temperature::fromName, Temperature.nothing, "temperature", wrong);
			Sound sound = value(fields[7], Sound::fromName, Sound.nothing, "sound", wrong);
			Smell smell = value(fields[8], Smell::fromName, Smell.nothing, "smell", wrong);
			if (!wrong.isEmpty()) {
				catalog.problems.add(where + ": unknown " + String.join(", ", wrong));
				continue;
			}
			catalog.entries.put(material,
					new MaterialAppearance(colour, gloss, wetness, smoothness, hardness, temperature, sound, smell));
		}
		for (Material material : Material.values()) {
			if (material != Material.nothing && !catalog.entries.containsKey(material)) {
				catalog.problems.add("no line for the material " + material);
			}
		}
		return catalog;
	}

	/**
	 * @return the value of the name; nothing stands for itself, an unknown name is added to wrong and gives nothing
	 */
	private static <E extends IEnumProperty> E value(String name, Function<String, E> fromName, E nothing,
			String kind, List<String> wrong) {
		if (name.equals(NOTHING)) return nothing;
		E value = fromName.apply(name);
		if (value == nothing) wrong.add(kind + " " + name);
		return value;
	}

	/** The natural colour and the features of the material, null if the catalog has no line for it. */
	public MaterialAppearance get(Material material) {
		return entries.get(material);
	}

	/** The materials with a line, in the order of the enum. */
	public Set<Material> materials() {
		return Collections.unmodifiableSet(entries.keySet());
	}

	/** @return what could not be read and which materials have no line; empty if all is well */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
