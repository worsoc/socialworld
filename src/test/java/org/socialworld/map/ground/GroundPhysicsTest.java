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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.GroundMaterial;

public class GroundPhysicsTest {

	private static final int GRASS = GroundMaterial.grass.getGteId();
	private static final int SAND = GroundMaterial.sand.getGteId();
	private static final int ICE = GroundMaterial.ice.getGteId();
	private static final int WATER = GroundMaterial.water.getGteId();
	private static final int SALTWATER = GroundMaterial.saltwater.getGteId();
	private static final int UNKNOWN = 77;

	@Test
	void everyMaterial_hasASpeedFactorAndAFriction() {
		for (GroundMaterial material : GroundMaterial.values()) {
			double m = GroundPhysics.speedFactor(material.getGteId());
			double mu = GroundPhysics.friction(material.getGteId());
			assertTrue(m > 0 && m <= 1.0, material + ": m " + m);
			assertTrue(mu > 0 && mu < 1.0, material + ": μ " + mu);
		}
	}

	@Test
	void speedFactor_grassIsNormal_sandAndMudAreSlower() {
		assertEquals(1.0, GroundPhysics.speedFactor(GRASS));
		assertEquals(0.7, GroundPhysics.speedFactor(SAND));
		assertEquals(0.5, GroundPhysics.speedFactor(GroundMaterial.mud.getGteId()));
		assertEquals(GroundPhysics.WADING_SPEED_FACTOR, GroundPhysics.speedFactor(WATER));
	}

	@Test
	void withoutGround_speedFactorOne_frictionNaN() {
		assertEquals(1.0, GroundPhysics.speedFactor(GroundCell.NO_MATERIAL));
		assertEquals(1.0, GroundPhysics.speedFactor(UNKNOWN));
		assertTrue(Double.isNaN(GroundPhysics.friction(GroundCell.NO_MATERIAL)));
		assertTrue(Double.isNaN(GroundPhysics.friction(UNKNOWN)));
	}

	@Test
	void unknownId_isNoGround_notWater() {
		// GroundMaterial.fromGteId falls back to water; the physics must not
		assertNull(GroundPhysics.materialOf(UNKNOWN));
		assertFalse(GroundPhysics.isWater(UNKNOWN));
		assertFalse(GroundPhysics.isWater(GroundCell.NO_MATERIAL));
		assertTrue(GroundPhysics.isWater(WATER));
		assertTrue(GroundPhysics.isWater(SALTWATER));
	}

	@Test
	void friction_iceSlidesFirst_grassHolds() {
		// sliding from atan μ: ice about 6°, grass about 31°
		assertEquals(5.7, Math.toDegrees(Math.atan(GroundPhysics.friction(ICE))), 0.1);
		assertEquals(31.0, Math.toDegrees(Math.atan(GroundPhysics.friction(GRASS))), 0.1);
	}

	@Test
	void slopeFactor_followsTobler_flatIsOne() {
		assertEquals(1.0, GroundPhysics.slopeFactor(0), 1e-9);
		assertEquals(1.19, GroundPhysics.slopeFactor(-0.05), 0.005);
		assertEquals(0.70, GroundPhysics.slopeFactor(0.1), 0.005);
		assertEquals(0.35, GroundPhysics.slopeFactor(0.3), 0.005);
		assertEquals(0.25, GroundPhysics.slopeFactor(-0.5), 0.005);
		assertEquals(1.0, GroundPhysics.slopeFactor(Double.NaN), "no slope known counts as flat");
	}

	@Test
	void slopeFactor_fastestSlightlyDownhill() {
		double best = GroundPhysics.slopeFactor(-0.05);
		assertTrue(best > GroundPhysics.slopeFactor(0));
		assertTrue(best > GroundPhysics.slopeFactor(-0.1));
		assertTrue(GroundPhysics.slopeFactor(0.2) < GroundPhysics.slopeFactor(0.1));
	}

	@Test
	void riseAlong_takesTheRiseInTheWalkingDirection() {
		double[] gradient = {0.2, -0.1}; // rises to the east, falls to the north
		assertEquals(0.2, GroundPhysics.riseAlong(gradient, 1, 0), 1e-9);
		assertEquals(-0.2, GroundPhysics.riseAlong(gradient, -1400, 0), 1e-9, "length of the direction does not count");
		assertEquals(-0.1, GroundPhysics.riseAlong(gradient, 0, 500), 1e-9);
		assertEquals(0.0, GroundPhysics.riseAlong(new double[] {0.2, 0}, 0, 1), 1e-9, "across the slope it is flat");
		assertEquals(0.1 / Math.sqrt(2), GroundPhysics.riseAlong(gradient, 1, 1), 1e-9);
	}

	@Test
	void riseAlong_zeroWithoutGradientOrDirection() {
		assertEquals(0.0, GroundPhysics.riseAlong(null, 1, 0));
		assertEquals(0.0, GroundPhysics.riseAlong(new double[] {0.2, 0.2}, 0, 0));
	}

	@Test
	void isPassable_notSteeperThan45Degrees() {
		assertTrue(GroundPhysics.isPassable(GRASS, GRASS, 1.0));
		assertTrue(GroundPhysics.isPassable(GRASS, GRASS, -1.0));
		assertFalse(GroundPhysics.isPassable(GRASS, GRASS, 1.01));
		assertFalse(GroundPhysics.isPassable(GRASS, GRASS, -1.01));
	}

	@Test
	void isPassable_notFromLandIntoWater_butOutOfIt() {
		assertFalse(GroundPhysics.isPassable(GRASS, WATER, 0));
		assertFalse(GroundPhysics.isPassable(SAND, SALTWATER, 0));
		assertTrue(GroundPhysics.isPassable(WATER, GRASS, 0), "out of the water");
		assertTrue(GroundPhysics.isPassable(WATER, WATER, 0), "on through the water towards the shore");
		assertTrue(GroundPhysics.isPassable(GroundCell.NO_MATERIAL, GroundCell.NO_MATERIAL, 0), "no ground");
		assertTrue(GroundPhysics.isPassable(GRASS, GroundCell.NO_MATERIAL, 0), "leaving the cell");
	}

	@Test
	void isPassable_aSwimmerMayGoFromLandIntoWater() {
		assertTrue(GroundPhysics.isPassable(GRASS, WATER, 0, true));
		assertTrue(GroundPhysics.isPassable(SAND, SALTWATER, 0, true));
		assertTrue(GroundPhysics.isPassable(WATER, WATER, 0, true));
		assertTrue(GroundPhysics.isPassable(WATER, GRASS, 0, true), "out of the water");
		assertFalse(GroundPhysics.isPassable(GRASS, WATER, 0, false), "without swimming as before");
	}

	@Test
	void isPassable_aSwimmerToo_notSteeperThan45Degrees() {
		assertFalse(GroundPhysics.isPassable(GRASS, WATER, 1.01, true));
		assertFalse(GroundPhysics.isPassable(WATER, WATER, -1.01, true));
	}
}
