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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Point;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.GroundMaterial;
import org.socialworld.tools.glblTerrainEditor.GlobalTerrainExporter;
import org.socialworld.tools.glblTerrainEditor.MacroMap;
import org.socialworld.tools.glblTerrainEditor.MacroMapCell;
import org.socialworld.tools.mct.LTileRaster;

public class GroundCellTest {

	// the same real raster as in TileGridCubesTest
	private static final String REAL_RASTER = "L_2_0,L_0_0,L_10_-1,L_1_-1,L_17_-1,L_6_-2,L_8_-2,L_0_-2,L_14_-3,L_9_0,L_3_0,L_17_0,L_7_-1,L_11_-1,L_17_-1,L_2_-2,L_14_-3,L_9_-3,L_4_0,L_12_0,L_8_0,L_14_-1,L_12_-1,L_19_-1,L_19_-2,L_19_-3,L_16_-3,L_13_-1,L_14_-1,L_13_-1,L_10_-1,L_14_-2,L_8_-2,L_10_-3,L_11_-4,L_18_-3,L_7_-1,L_10_-1,L_4_-1,L_19_-1,L_19_-2,L_12_-3,L_19_-3,L_12_-4,L_16_-3,L_0_0,L_10_-1,L_14_-2,L_19_-2,L_19_-3,L_13_-4,L_10_-4,L_1_-4,L_6_-4,L_12_-1,L_19_-1,L_19_-2,L_19_-3,L_8_-4,L_5_-4,L_11_-4,L_6_-4,L_9_-4,L_13_-2,L_10_-2,L_10_-3,L_11_-4,L_2_-4,L_4_-4,L_13_-4,L_11_-4,L_18_-3,L_5_-2,L_10_-2,L_11_-3,L_2_-3,L_11_-4,L_3_-4,L_6_-4,L_12_-4,L_16_-3";
	private static final int GRASS = GroundMaterial.grass.getGteId();
	private static final int STONES = GroundMaterial.stones.getGteId();
	private static final int SALTWATER = GroundMaterial.saltwater.getGteId();

	private static LTileRaster realRaster() {
		return LTileRaster.fromTokens(Arrays.asList(REAL_RASTER.split(",")));
	}

	private static LTileRaster flatRaster(int height) {
		return LTileRaster.fromTokens(Collections.nCopies(LTileRaster.TILE_COUNT, "L_0_" + height));
	}

	/** 2 × 2 cells, all salt water but the cell [0,0], which is grass; the cell in the middle is [1,1] */
	private static MacroMap twoByTwo() {
		MacroMap map = new MacroMap(2, 2);
		fill(map.getCell(0, 0), GRASS);
		return map;
	}

	private static void fill(MacroMapCell cell, int material) {
		for (int my = 0; my < MacroMapCell.MESO_GRID_SIZE; my++) {
			for (int mx = 0; mx < MacroMapCell.MESO_GRID_SIZE; mx++) {
				cell.setMesoTerrainId(mx, my, material);
			}
		}
	}

	@Test
	void putsTheOriginIntoTheMiddleOfTheCell() {
		GroundCell terrain = new GroundCell(twoByTwo());

		assertEquals(1, terrain.getCellX());
		assertEquals(1, terrain.getCellY());
		assertEquals(364.5, terrain.toCellX(0), 1e-9);
		assertEquals(364.5, terrain.toCellY(0), 1e-9);
		assertEquals(729 + 364.5, terrain.toGteX(0), 1e-9);
		// x to the east, y to the north: the GTE counts y to the south
		assertEquals(374.5, terrain.toCellX(10000), 1e-9);
		assertEquals(354.5, terrain.toCellY(10000), 1e-9);
	}

	@Test
	void showsOnlyTheChosenCell() {
		MacroMap map = twoByTwo();

		assertEquals(SALTWATER, new GroundCell(map).materialAt(0, 0));
		assertEquals(GRASS, new GroundCell(map, 0, 0).materialAt(0, 0));
	}

	@Test
	void takesTheMeterDeltaBeforeTheMesoField() {
		MacroMap map = twoByTwo();
		fill(map.getCell(1, 1), GRASS);
		// x = +10.2 m, y = +10.2 m: in the cell at 374.7 m east and 354.3 m south, i.e. column 374, row 354
		map.getCell(1, 1).setMikroTerrainDelta(374, 354, (byte) STONES);
		GroundCell terrain = new GroundCell(map);

		assertEquals(STONES, terrain.materialAt(10200, 10200));
		assertEquals(GRASS, terrain.materialAt(11200, 10200));
		assertEquals(GRASS, terrain.materialAt(10200, 11200));
	}

	@Test
	void hasNoGroundOutsideTheCell() {
		GroundCell terrain = new GroundCell(twoByTwo());

		assertEquals(SALTWATER, terrain.materialAt(364000, -364000));
		assertEquals(GroundCell.NO_MATERIAL, terrain.materialAt(365000, 0));
		assertEquals(GroundCell.NO_MATERIAL, terrain.materialAt(0, 365000));
		assertEquals(GroundCell.NO_MATERIAL, terrain.materialAt(-365000, 0));
	}

	@Test
	void readsTheHeightFromTheRasterPlusOffset() {
		MacroMap map = twoByTwo();
		LTileRaster raster = realRaster();
		map.getCell(1, 1).setHeightRaster(raster, "test", 100);
		GroundCell terrain = new GroundCell(map);

		// x = +200 m, y = +300 m: 564.5 m east and 64.5 m south of the north west corner of the cell
		double expected = raster.heightAt(564.5 / 81, 64.5 / 81) + 100;
		assertEquals(expected, terrain.heightAt(200000, 300000), 1e-9);
		assertTrue(Double.isNaN(terrain.heightAt(400000, 0)), "outside the cell there is no height");
		assertTrue(Double.isNaN(new GroundCell(map, 0, 0).heightAt(0, 0)), "a cell without raster has no height");
	}

	@Test
	void isFlatOnAFlatRaster() {
		MacroMap map = twoByTwo();
		map.getCell(1, 1).setHeightRaster(flatRaster(5), "test", 10);
		GroundCell terrain = new GroundCell(map);

		assertEquals(15, terrain.heightAt(40000, 40000), 1e-9);
		assertEquals(0, terrain.inclinationAt(40000, 40000), 1e-9);
		// at the edge the difference is one-sided and the ground still flat
		assertEquals(0, terrain.inclinationAt(364400, 0), 1e-9);
	}

	@Test
	void measuresTheInclinationAlongTheAxesOfTheSimulation() {
		MacroMap map = twoByTwo();
		LTileRaster raster = realRaster();
		map.getCell(1, 1).setHeightRaster(raster, "test", 0);
		GroundCell terrain = new GroundCell(map);

		// many points inside the cell: the rise to the east is +x in the raster, the rise to the north is -y
		for (int x = -350000; x < 350000; x += 37000) {
			for (int y = -350000; y < 350000; y += 41000) {
				double tileX = (364.5 + x / 1000.0) / 81;
				double tileY = (364.5 - y / 1000.0) / 81;
				double d = 0.25 / 81;
				double toEast = (raster.heightAt(tileX + d, tileY) - raster.heightAt(tileX - d, tileY)) / 0.5;
				double toNorth = (raster.heightAt(tileX, tileY - d) - raster.heightAt(tileX, tileY + d)) / 0.5;

				double[] gradient = terrain.gradientAt(x, y);
				assertEquals(toEast, gradient[0], 1e-9);
				assertEquals(toNorth, gradient[1], 1e-9);
				assertEquals(Math.toDegrees(Math.atan(Math.hypot(toEast, toNorth))), terrain.inclinationAt(x, y), 1e-9);
			}
		}
	}

	@Test
	void loadsACellFromAMapFileOfTheGte() throws Exception {
		MacroMap map = twoByTwo();
		fill(map.getCell(1, 1), GRASS);
		map.getCell(1, 1).setMikroTerrainDelta(374, 354, (byte) STONES);
		map.getCell(1, 1).setHeightRaster(realRaster(), "test", 7);
		File file = File.createTempFile("act-terrain", ".map");
		file.deleteOnExit();
		GlobalTerrainExporter.exportMap(map, file);

		GroundCell loaded = GroundCell.load(file, null);
		GroundCell direct = new GroundCell(map);

		assertEquals(STONES, loaded.materialAt(10200, 10200));
		assertEquals(GRASS, loaded.materialAt(11200, 10200));
		assertTrue(loaded.hasHeights(), "the height raster is read with the cell");
		assertEquals(direct.heightAt(200000, 300000), loaded.heightAt(200000, 300000), 1e-9);

		GroundCell other = GroundCell.load(file, new Point(0, 1));
		assertEquals(SALTWATER, other.materialAt(0, 0));
		assertTrue(!other.hasHeights(), "the cell [0,1] has no height raster");
	}

	@Test
	void refusesACellOutsideTheMap() throws Exception {
		File file = File.createTempFile("act-terrain", ".map");
		file.deleteOnExit();
		GlobalTerrainExporter.exportMap(twoByTwo(), file);

		try {
			GroundCell.load(file, new Point(2, 0));
			throw new AssertionError("the cell [2,0] is outside a 2 × 2 map");
		}
		catch (IOException expected) {
			assertTrue(expected.getMessage().contains("[2,0]"), expected.getMessage());
		}
	}

	@Test
	void fingerprint_isTheSameForTheSameCell_alsoReadFromAFile() throws Exception {
		MacroMap map = twoByTwo();
		fill(map.getCell(1, 1), GRASS);
		map.getCell(1, 1).setHeightRaster(realRaster(), "test", 7);
		File file = File.createTempFile("ground-fingerprint", ".map");
		file.deleteOnExit();
		GlobalTerrainExporter.exportMap(map, file);

		String direct = new GroundCell(map).getFingerprint();

		assertTrue(direct.matches("[0-9a-f]{64}"), direct);
		assertEquals(direct, new GroundCell(map, 1, 1).getFingerprint());
		assertEquals(direct, GroundCell.load(file, null).getFingerprint(), "the same cell read from the file");
	}

	@Test
	void fingerprint_differsForAnotherCellOrAChangedCell() {
		MacroMap map = twoByTwo();
		map.getCell(1, 1).setHeightRaster(flatRaster(2), "test", 7);
		String before = new GroundCell(map).getFingerprint();

		assertTrue(!before.equals(new GroundCell(map, 0, 0).getFingerprint()), "another cell");

		map.getCell(1, 1).setMikroTerrainDelta(10, 20, (byte) STONES);
		String material = new GroundCell(map).getFingerprint();
		assertTrue(!before.equals(material), "one square meter of another material");

		map.getCell(1, 1).setHeightRaster(flatRaster(2), "test", 8);
		String offset = new GroundCell(map).getFingerprint();
		assertTrue(!material.equals(offset), "another offset");

		map.getCell(1, 1).setHeightRaster(flatRaster(3), "test", 8);
		assertTrue(!offset.equals(new GroundCell(map).getFingerprint()), "another raster");
	}

	@Test
	void fingerprint_ofACellWithoutRaster_differsFromOneWithRaster() {
		MacroMap map = twoByTwo();
		String without = new GroundCell(map).getFingerprint();
		map.getCell(1, 1).setHeightRaster(flatRaster(0), "test", 0);

		assertTrue(without.matches("[0-9a-f]{64}"), without);
		assertTrue(!without.equals(new GroundCell(map).getFingerprint()));
	}
}
