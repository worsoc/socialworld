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
package org.socialworld.workbench.act;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Point;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.GroundMaterial;
import org.socialworld.map.ground.GroundCell;
import org.socialworld.map.ground.WorldGround;
import org.socialworld.tools.glblTerrainEditor.MacroMap;
import org.socialworld.tools.glblTerrainEditor.MacroMapCell;
import org.socialworld.tools.mct.LTileRaster;

public class ActionTerrainTest {

	private static final int GRASS = GroundMaterial.grass.getGteId();
	private static final int SALTWATER = GroundMaterial.saltwater.getGteId();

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
	void countsTheHumansOnAndOutsideTheCell() {
		ActionTerrain terrain = new ActionTerrain(WorldGround.of(new GroundCell(twoByTwo())));
		Map<Integer, Point> positions = new HashMap<Integer, Point>();
		positions.put(1, new Point(0, 0));
		positions.put(2, new Point(-364000, 364000));
		positions.put(3, new Point(365000, 0));
		positions.put(4, new Point(-12500, -400000));

		String line = terrain.describeHumans(positions);

		assertTrue(line.contains("4 Menschen"), line);
		assertTrue(line.contains("x von -364,0 m bis 365,0 m"), line);
		assertTrue(line.contains("y von -400,0 m bis 364,0 m"), line);
		assertTrue(line.endsWith("2 auf der Zelle, 2 außerhalb (3, 4)"), line);
	}

	@Test
	void namesOnlyTheFirstHumansOutsideTheCell() {
		ActionTerrain terrain = new ActionTerrain(WorldGround.of(new GroundCell(twoByTwo())));
		Map<Integer, Point> positions = new HashMap<Integer, Point>();
		for (int id = 1; id <= 12; id++) positions.put(id, new Point(500000, 0));

		String line = terrain.describeHumans(positions);

		assertTrue(line.endsWith("0 auf der Zelle, 12 außerhalb (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, …)"), line);
	}

	@Test
	void saysSoWithoutHumans() {
		assertEquals("Prüfung Gelände: keine Menschen gefunden",
				new ActionTerrain(WorldGround.of(new GroundCell(twoByTwo()))).describeHumans(new HashMap<Integer, Point>()));
	}

	@Test
	void takesTheGroundFromTheGroundCell() {
		MacroMap map = twoByTwo();
		map.getCell(1, 1).setHeightRaster(flatRaster(5), "test", 10);
		GroundCell cell = new GroundCell(map);
		ActionTerrain terrain = new ActionTerrain(WorldGround.of(cell));

		assertEquals(cell.materialAt(1000, 2000), terrain.materialAt(1000, 2000));
		assertEquals(15, terrain.heightAt(1000, 2000), 1e-9);
		assertEquals(0, terrain.inclinationAt(1000, 2000), 1e-9);
		assertEquals(ActionTerrain.NO_MATERIAL, terrain.materialAt(400000, 0));
		assertEquals(1, terrain.getCellX());
		assertTrue(terrain.hasHeights());
	}

	@Test
	void shadesFlatGroundAndGroundWithoutHeightsWithOne() {
		MacroMap map = twoByTwo();
		map.getCell(1, 1).setHeightRaster(flatRaster(5), "test", 10);

		assertEquals(1, new ActionTerrain(WorldGround.of(new GroundCell(map))).shadeAt(40000, 40000), 1e-9);
		assertEquals(1, new ActionTerrain(WorldGround.of(new GroundCell(map, 0, 0))).shadeAt(0, 0), 1e-9, "no height raster");
		assertEquals(1, new ActionTerrain(WorldGround.of(new GroundCell(map))).shadeAt(400000, 0), 1e-9, "outside the cell");
	}

	@Test
	void zOffsetToGround_setsTheDraggedHumanOnTheGround() {
		MacroMap map = twoByTwo();
		map.getCell(1, 1).setHeightRaster(flatRaster(5), "test", 10);
		WorldGround ground = WorldGround.of(new GroundCell(map));

		// ground concept H2c: 15 m of ground, the human was at 2 m: z has to rise by 13 m
		assertEquals(13000, ActionTerrain.zOffsetToGround(ground, new Point(20000, -30000), 2000));
		assertEquals(0, ActionTerrain.zOffsetToGround(ground, new Point(20000, -30000), 15000));
		// no ground there, or none at all: z stays
		assertEquals(0, ActionTerrain.zOffsetToGround(ground, new Point(400000, 0), 2000));
		assertEquals(0, ActionTerrain.zOffsetToGround(WorldGround.none(), new Point(0, 0), 2000));
	}

	@Test
	void physicsOf_namesSpeedFactorAndFriction_andWaterAsNotEnterable() {
		// ground concept H3d (E14): the tooltip helps to check H3 in a run
		assertEquals("Tempo ×1,00, μ 0,60", ActionTerrain.physicsOf(GroundMaterial.grass.getGteId()));
		assertEquals("Tempo ×0,60, μ 0,10", ActionTerrain.physicsOf(GroundMaterial.ice.getGteId()));
		assertEquals("zu Fuß nicht betretbar, schwimmend ja; hinaus Tempo ×0,30, μ 0,50", ActionTerrain.physicsOf(GroundMaterial.water.getGteId()));
		assertEquals("", ActionTerrain.physicsOf(GroundCell.NO_MATERIAL));
	}
}
