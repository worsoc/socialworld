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
import java.util.List;

/**
 * Reads the lines of a catalog file from the resources (build plan M11 N3, 2026-12-15), for the catalogs of the
 * interpretation; the older catalogs read their files themselves.
 */
final class CatalogLines {

	private CatalogLines() {
	}

	/**
	 * @param problems gets the reason if the file is missing or not readable
	 * @return the lines, null if the file is missing or not readable
	 */
	static List<String> read(String resource, List<String> problems) {
		List<String> lines = new ArrayList<>();
		try (InputStream in = CatalogLines.class.getResourceAsStream(resource)) {
			if (in == null) {
				problems.add("resource " + resource + " not found");
				return null;
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} catch (IOException e) {
			problems.add("resource " + resource + " not readable: " + e.getMessage());
			return null;
		}
		return lines;
	}
}
