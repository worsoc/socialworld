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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;

class MassAssignmentTest {

	@Test
	void theSameInstance_getsTheSameMass_inEveryRun() {
		MassCatalog.Entry hammer = new MassCatalog.Entry(800, 10);
		for (int objectID = 30001; objectID < 30100; objectID++) {
			assertThat(MassAssignment.grams(hammer, "Hammer", objectID))
					.isEqualTo(MassAssignment.grams(hammer, "Hammer", objectID));
		}
	}

	@Test
	void theMass_staysWithinTheSpread_andTheInstancesDiffer() {
		MassCatalog.Entry hammer = new MassCatalog.Entry(800, 10);
		Set<Integer> seen = new HashSet<Integer>();
		int below = 0;
		int above = 0;
		for (int objectID = 30001; objectID <= 31000; objectID++) {
			int grams = MassAssignment.grams(hammer, "Hammer", objectID);
			assertThat(grams).isBetween(720, 880);
			seen.add(grams);
			if (grams < 800) below++;
			if (grams > 800) above++;
		}
		assertThat(seen.size()).isGreaterThan(100);
		// u is even in [-1, 1]: about as many lighter as heavier ones
		assertThat(below).isBetween(400, 600);
		assertThat(above).isBetween(400, 600);
	}

	@Test
	void withoutSpread_theMassIsTheTypicalOne_andNeverBelow1() {
		assertThat(MassAssignment.grams(new MassCatalog.Entry(65000, 0), "Human.wiry", 12345)).isEqualTo(65000);
		for (int objectID = 1; objectID <= 200; objectID++) {
			assertThat(MassAssignment.grams(new MassCatalog.Entry(1, 50), "Needle", objectID)).isGreaterThanOrEqualTo(1);
		}
		assertThat(MassAssignment.grams(null, "Dragon", 1)).isZero();
	}

	@Test
	void theVolume_isTheSumOfMassShareByDensity_withoutMaterialsWithoutDensity() {
		Map<Material, Integer> shares = new EnumMap<Material, Integer>(Material.class);
		shares.put(Material.iron, 80);
		shares.put(Material.wood, 20);
		float expected = 1000f * 80 / 100 / Material.iron.getDensity() + 1000f * 20 / 100 / Material.wood.getDensity();
		assertThat(MassAssignment.volume(1000f, shares)).isCloseTo(expected, within(0.001f));

		shares.put(Material.nothing, 10);	// density 0: left out, not divided by 0
		assertThat(MassAssignment.volume(1000f, shares)).isCloseTo(expected, within(0.001f));

		assertThat(MassAssignment.volume(1000f, new EnumMap<Material, Integer>(Material.class))).isZero();
	}

	@Test
	void theShares_areReadFromTheSet_andEmptyWithoutASet() {
		MaterialSet set = new MaterialSet();
		set.add(Material.steel, 85);
		set.add(Material.leather, 8);
		set.add(Material.wood, 7);

		Map<Material, Integer> shares = MassAssignment.shares(set, null);
		assertThat(shares).containsOnlyKeys(Material.steel, Material.leather, Material.wood);
		assertThat(shares.get(Material.steel)).isEqualTo(85);
		assertThat(MassAssignment.shares(null, null)).isEmpty();
		assertThat(MassAssignment.shares(MaterialSet.getObjectNothing(), null)).isEmpty();
	}
}
