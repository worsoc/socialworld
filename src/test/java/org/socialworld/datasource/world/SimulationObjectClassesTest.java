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
package org.socialworld.datasource.world;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

/** The classes a saved object may have, found on the class path (save concept 4.1, step 3, 2026-11-29); no database. */
class SimulationObjectClassesTest {

	@Test
	void theList_holdsTheConcreteClasses_notTheAbstractOnes_norThePlaceholder() {
		List<String> all = SimulationObjectClasses.all();

		assertThat(all).contains("org.socialworld.objects.Human",
				"org.socialworld.objects.concrete.clothes.Shirt",
				"org.socialworld.objects.concrete.eatable.fruits.Apple");
		assertThat(all).doesNotContain("org.socialworld.objects.SimulationObject", "org.socialworld.objects.Item",
				"org.socialworld.objects.concrete.Food", "org.socialworld.objects.NoSimulationObject");
		assertThat(all).allSatisfy(name -> assertThat(SimulationObjectClasses.whyNotUsable(name)).isNull());
		assertThat(all).isSorted();
	}
}
