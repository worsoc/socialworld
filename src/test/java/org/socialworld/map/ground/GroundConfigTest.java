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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Point;
import java.io.File;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.socialworld.tools.glblTerrainEditor.GlobalTerrainExporter;
import org.socialworld.tools.glblTerrainEditor.MacroMap;

public class GroundConfigTest {

	private static Properties properties(String file, String cell) {
		Properties properties = new Properties();
		if (file != null) properties.setProperty(GroundConfig.KEY_FILE, file);
		if (cell != null) properties.setProperty(GroundConfig.KEY_CELL, cell);
		return properties;
	}

	/** a 3 × 3 map written to a temporary file */
	private static File mapFile() throws Exception {
		File file = File.createTempFile("ground-config", ".map");
		file.deleteOnExit();
		GlobalTerrainExporter.exportMap(new MacroMap(3, 3), file);
		return file;
	}

	@Test
	void withoutProperties_noGround_notFailed() {
		GroundConfig.Loaded loaded = GroundConfig.load((Properties) null);

		assertFalse(loaded.ground.hasGround());
		assertFalse(loaded.failed);
		assertEquals("Boden: keiner (kein application.properties)", loaded.line);
	}

	@Test
	void withoutMapFile_noGround_notFailed() {
		assertFalse(GroundConfig.load(properties(null, "1,1")).ground.hasGround());
		GroundConfig.Loaded blank = GroundConfig.load(properties("  ", null));
		assertFalse(blank.ground.hasGround());
		assertFalse(blank.failed);
		assertEquals("Boden: keiner (map.file nicht gesetzt)", blank.line);
	}

	@Test
	void missingFile_noGround_failed() {
		GroundConfig.Loaded loaded = GroundConfig.load(properties("/no/such/dir/x.map", ""));

		assertFalse(loaded.ground.hasGround());
		assertTrue(loaded.failed);
		assertTrue(loaded.line.contains("/no/such/dir/x.map gibt es nicht"), loaded.line);
	}

	@Test
	void invalidCell_noGround_failed() throws Exception {
		GroundConfig.Loaded loaded = GroundConfig.load(properties(mapFile().getPath(), "16;16"));

		assertFalse(loaded.ground.hasGround());
		assertTrue(loaded.failed);
		assertEquals("Boden: keiner, map.cell \"16;16\" ist keine Zelle x,y", loaded.line);
	}

	@Test
	void cellOutsideTheMap_noGround_failed() throws Exception {
		GroundConfig.Loaded loaded = GroundConfig.load(properties(mapFile().getPath(), "3,0"));

		assertFalse(loaded.ground.hasGround());
		assertTrue(loaded.failed);
		assertTrue(loaded.line.contains("[3,0]"), loaded.line);
	}

	@Test
	void fileAndCell_loadThatCell() throws Exception {
		File file = mapFile();
		GroundConfig.Loaded loaded = GroundConfig.load(properties(file.getPath(), " 2 , 0 "));

		assertTrue(loaded.ground.hasGround());
		assertFalse(loaded.failed);
		assertEquals(2, loaded.ground.getCell().getCellX());
		assertEquals(0, loaded.ground.getCell().getCellY());
		assertTrue(loaded.line.startsWith("Boden: Zelle [2,0] von 3 × 3"), loaded.line);
		assertTrue(loaded.line.endsWith(", Karte " + file.getName()), loaded.line);
	}

	@Test
	void fileWithoutCell_loadsTheMiddleCell() throws Exception {
		GroundConfig.Loaded loaded = GroundConfig.load(properties(mapFile().getPath(), null));

		assertEquals(1, loaded.ground.getCell().getCellX());
		assertEquals(1, loaded.ground.getCell().getCellY());
	}

	@Test
	void parseCell_readsXY_emptyIsTheMiddle() {
		assertEquals(new Point(16, 4), GroundConfig.parseCell("16,4"));
		assertNull(GroundConfig.parseCell(""));
		assertThrows(IllegalArgumentException.class, () -> GroundConfig.parseCell("16"));
		assertThrows(IllegalArgumentException.class, () -> GroundConfig.parseCell("a,b"));
		assertThrows(IllegalArgumentException.class, () -> GroundConfig.parseCell("1,2,3"));
	}
}
