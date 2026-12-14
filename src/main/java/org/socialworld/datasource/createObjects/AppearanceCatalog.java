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
import java.util.function.IntFunction;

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
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatAppearance;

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
 * <p>
 * A material table, not a start catalog (catalogs in the DB, principle 8, K9, 2026-12-09): the simulation reads its
 * image swcat_appearance when creating, when loading and in the run, because the features of a surface are derived
 * from it and not saved. The start catalogs (mass, body build, start equipment) are read only when creating.
 */
public final class AppearanceCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/appearance.csv";

	private static final int FIELDS = 9;
	private static final String NOTHING = "nothing";

	private static AppearanceCatalog instance;

	private final Map<Material, MaterialAppearance> entries = new EnumMap<>(Material.class);
	private final List<String> problems = new ArrayList<>();

	/**
	 * The catalog of the simulation: built from swcat_appearance once (catalogs in the DB, K7, build plan C3,
	 * 2026-12-09). Without a database, or with an empty table, the catalog is empty and says so in its problems.
	 */
	public static synchronized AppearanceCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static AppearanceCatalog fromDatabase() {
		try {
			return fromRows(new TableCatAppearance().readAll());
		} catch (RuntimeException e) {
			AppearanceCatalog empty = new AppearanceCatalog();
			empty.problems.add(TableCatAppearance.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	/**
	 * Reads the file (catalogs in the DB, K7, build plan C3, 2026-12-09): only the DCT and the tests read a catalog
	 * file; the simulation reads swcat_appearance.
	 */
	public static AppearanceCatalog fromFile() {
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

	/** @return the rows of swcat_appearance, one per material in the order of the enum, the values as numbers */
	public List<TableCatAppearance.Row> toRows() {
		List<TableCatAppearance.Row> rows = new ArrayList<>();
		for (Map.Entry<Material, MaterialAppearance> entry : entries.entrySet()) {
			MaterialAppearance a = entry.getValue();
			rows.add(new TableCatAppearance.Row(entry.getKey().getIndex(), a.colour.getIndex(), a.gloss.getIndex(),
					a.wetness.getIndex(), a.smoothness.getIndex(), a.hardness.getIndex(), a.temperature.getIndex(),
					a.sound.getIndex(), a.smell.getIndex()));
		}
		return rows;
	}

	/**
	 * The catalog from the rows of swcat_appearance. A row with an unknown number is left out and named; a material
	 * without a row is named, as for the file.
	 */
	static AppearanceCatalog fromRows(List<TableCatAppearance.Row> rows) {
		AppearanceCatalog catalog = new AppearanceCatalog();
		if (rows.isEmpty()) catalog.problems.add(TableCatAppearance.TABLE_NAME + " is empty");
		for (TableCatAppearance.Row row : rows) {
			String where = TableCatAppearance.TABLE_NAME + " material " + row.material;
			Material material = Material.getName(row.material);
			Colour colour = Colour.getName(row.colour);
			List<String> wrong = new ArrayList<>();
			if (material == Material.nothing) wrong.add("material " + row.material);
			if (colour == Colour.nothing) wrong.add("colour " + row.colour);
			Gloss gloss = byIndex(row.gloss, Gloss::getName, Gloss.nothing, "gloss", wrong);
			Wetness wetness = byIndex(row.wetness, Wetness::getName, Wetness.nothing, "wetness", wrong);
			Smoothness smoothness = byIndex(row.smoothness, Smoothness::getName, Smoothness.nothing, "smoothness", wrong);
			Hardness hardness = byIndex(row.hardness, Hardness::getName, Hardness.nothing, "hardness", wrong);
			Temperature temperature = byIndex(row.temperature, Temperature::getName, Temperature.nothing, "temperature", wrong);
			Sound sound = byIndex(row.sound, Sound::getName, Sound.nothing, "sound", wrong);
			Smell smell = byIndex(row.smell, Smell::getName, Smell.nothing, "smell", wrong);
			if (!wrong.isEmpty()) {
				catalog.problems.add(where + ": unknown " + String.join(", ", wrong));
				continue;
			}
			catalog.entries.put(material,
					new MaterialAppearance(colour, gloss, wetness, smoothness, hardness, temperature, sound, smell));
		}
		if (!rows.isEmpty()) {
			for (Material material : Material.values()) {
				if (material != Material.nothing && !catalog.entries.containsKey(material)) {
					catalog.problems.add("no row for the material " + material);
				}
			}
		}
		return catalog;
	}

	/** @return the value of the number; a number that is not the one of nothing but gives nothing is added to wrong */
	private static <E extends IEnumProperty> E byIndex(int index, IntFunction<E> getName, E nothing, String kind,
			List<String> wrong) {
		E value = getName.apply(index);
		if (value == nothing && index != nothing.getIndex()) wrong.add(kind + " " + index);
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
