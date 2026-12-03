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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.GroundMaterial;
import org.socialworld.tools.glblTerrainEditor.MacroMap;
import org.socialworld.tools.mct.LTileRaster;

public class WorldGroundTest {

	private static GroundCell flatCell() {
		MacroMap map = new MacroMap(1, 1);
		map.getCell(0, 0).setHeightRaster(LTileRaster.fromTokens(Collections.nCopies(LTileRaster.TILE_COUNT, "L_0_2")),
				"test", 3);
		return new GroundCell(map);
	}

	@Test
	void none_hasNoGroundAnywhere() {
		WorldGround ground = WorldGround.none();

		assertFalse(ground.hasGround());
		assertNull(ground.getCell());
		assertEquals(GroundCell.NO_MATERIAL, ground.materialAt(0, 0));
		assertTrue(Double.isNaN(ground.heightAt(0, 0)));
		assertNull(ground.gradientAt(0, 0));
		assertTrue(Double.isNaN(ground.inclinationAt(0, 0)));
		assertEquals("Boden: keiner", ground.describe());
		assertNull(ground.fingerprint(), "without ground sw_world gets NULL");
		assertTrue(Double.isNaN(ground.groundZ(0, 0)));
	}

	@Test
	void ofNull_isNone() {
		assertSame(WorldGround.none(), WorldGround.of(null));
	}

	@Test
	void withACell_answersFromTheCell() {
		GroundCell cell = flatCell();
		WorldGround ground = WorldGround.of(cell);

		assertTrue(ground.hasGround());
		assertSame(cell, ground.getCell());
		assertEquals(GroundMaterial.saltwater.getGteId(), ground.materialAt(1000, -2000));
		assertEquals(5, ground.heightAt(1000, -2000), 1e-9);
		assertEquals(0, ground.gradientAt(1000, -2000)[0], 1e-9);
		assertEquals(0, ground.inclinationAt(1000, -2000), 1e-9);
		assertEquals(cell.getFingerprint(), ground.fingerprint());
		// ground concept H2 (Z1): the height as z in millimeters, 2 + offset 3 = 5 m
		assertEquals(5000, ground.groundZ(1000, -2000), 1e-9);
	}

	@Test
	void withACell_hasNoGroundOutsideIt() {
		WorldGround ground = WorldGround.of(flatCell());

		assertEquals(GroundCell.NO_MATERIAL, ground.materialAt(0, 365000));
		assertTrue(Double.isNaN(ground.heightAt(0, 365000)));
		assertNull(ground.gradientAt(0, 365000));
		assertTrue(Double.isNaN(ground.groundZ(0, 365000)));
	}

	@Test
	void describe_namesCellMapAndHeights() {
		assertEquals("Boden: Zelle [0,0] von 1 × 1, mit Höhen; sie reicht von -364,5 m bis +364,5 m",
				WorldGround.of(flatCell()).describe());
	}

	private static final String A = "aaaaaaaaaaaabbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
	private static final String B = "cccccccccccc0000000000000000000000000000000000000000000000000000";

	@Test
	void noticeOnLoad_silentForTheSameGround_orNoGroundAtAll() {
		assertNull(WorldGround.noticeOnLoad(A, new String(A)));
		assertNull(WorldGround.noticeOnLoad(null, null));
	}

	@Test
	void noticeOnLoad_namesBothGrounds_whenTheyDiffer() {
		String notice = WorldGround.noticeOnLoad(A, B);

		assertTrue(notice.startsWith("Boden: anders als beim Speichern (gespeichert aaaaaaaaaaaa…, jetzt cccccccccccc…)"),
				notice);
		assertTrue(notice.contains("trotzdem geladen"), notice);
	}

	@Test
	void noticeOnLoad_savedWithoutGround_nowWithGround() {
		String notice = WorldGround.noticeOnLoad(null, B);

		assertTrue(notice.startsWith("Boden: die gespeicherte Welt wurde ohne Boden gespeichert, jetzt ist einer geladen"
				+ " (cccccccccccc…)"), notice);
	}

	@Test
	void noticeOnLoad_savedWithGround_nowWithout() {
		String notice = WorldGround.noticeOnLoad(A, null);

		assertTrue(notice.startsWith("Boden: die gespeicherte Welt wurde auf einem Boden gespeichert (aaaaaaaaaaaa…),"
				+ " jetzt ist keiner geladen"), notice);
	}
}
