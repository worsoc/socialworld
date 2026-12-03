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
package org.socialworld.map.ground;

import java.awt.Point;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Which ground the simulation stands on (ground concept H1b, decision Q1, 2026-12-01): the map and the cell come
 * from application.properties, next to the credentials of the database, because the path holds only on this
 * computer.
 * <pre>
 *   map.file=/path/to/the/map.map    (empty or missing: no ground)
 *   map.cell=16,16                   (empty or missing: the cell in the middle of the map)
 * </pre>
 * Without the file of the properties (as in CI), without map.file, or if the map cannot be read, there is no ground
 * and the simulation runs as without one (Q6). Unlike the connection to the database it never fails.
 */
public final class GroundConfig {

	public static final String PROPERTIES = "application.properties";
	public static final String KEY_FILE = "map.file";
	public static final String KEY_CELL = "map.cell";

	/** The ground and the line for the console that says which one it is, or why there is none. */
	public static final class Loaded {
		public final WorldGround ground;
		public final String line;
		/** whether a ground was asked for (map.file set) but could not be loaded */
		public final boolean failed;

		Loaded(WorldGround ground, String line, boolean failed) {
			this.ground = ground;
			this.line = line;
			this.failed = failed;
		}
	}

	private GroundConfig() {
	}

	/** reads application.properties from the class path and loads the ground it names */
	public static Loaded load() {
		Properties properties = null;
		try (InputStream input = GroundConfig.class.getClassLoader().getResourceAsStream(PROPERTIES)) {
			if (input != null) {
				properties = new Properties();
				properties.load(input);
			}
		}
		catch (IOException e) {
			return new Loaded(WorldGround.none(), "Boden: keiner, " + PROPERTIES + " nicht lesbar: " + e, true);
		}
		return load(properties);
	}

	/** @param properties null if there is no application.properties */
	static Loaded load(Properties properties) {
		if (properties == null) return new Loaded(WorldGround.none(), "Boden: keiner (kein " + PROPERTIES + ")", false);

		String file = properties.getProperty(KEY_FILE, "").trim();
		if (file.isEmpty()) return new Loaded(WorldGround.none(), "Boden: keiner (" + KEY_FILE + " nicht gesetzt)", false);

		String cellText = properties.getProperty(KEY_CELL, "").trim();
		Point cell;
		try {
			cell = parseCell(cellText);
		}
		catch (IllegalArgumentException e) {
			return new Loaded(WorldGround.none(), "Boden: keiner, " + KEY_CELL + " \"" + cellText
					+ "\" ist keine Zelle x,y", true);
		}

		File mapFile = new File(file);
		if (!mapFile.isFile()) {
			return new Loaded(WorldGround.none(), "Boden: keiner, " + KEY_FILE + " " + file + " gibt es nicht", true);
		}
		try {
			WorldGround ground = WorldGround.of(GroundCell.load(mapFile, cell));
			return new Loaded(ground, ground.describe() + ", Karte " + mapFile.getName(), false);
		}
		catch (IOException | RuntimeException e) {
			return new Loaded(WorldGround.none(), "Boden: keiner, " + mapFile.getName() + " nicht geladen: " + e, true);
		}
	}

	/** @return the cell "x,y", null for an empty text (the cell in the middle of the map) */
	static Point parseCell(String text) {
		if (text.isEmpty()) return null;
		String[] parts = text.split(",");
		if (parts.length != 2) throw new IllegalArgumentException(text);
		try {
			return new Point(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
		}
		catch (NumberFormatException e) {
			throw new IllegalArgumentException(text, e);
		}
	}
}
