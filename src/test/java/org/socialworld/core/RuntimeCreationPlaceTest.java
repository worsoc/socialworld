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
package org.socialworld.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.pool.GaussPoolPosition;

/**
 * The place of a thing that is created while the world runs (2026-12-28): drawn from the start positions, as often as
 * needed. Without the database.
 */
class RuntimeCreationPlaceTest {

	@Test
	void thePlaces_areDrawnAgainAndAgain_fromAllStartPositions() {
		int last = GaussPoolPosition.CAPACITY_GPPos_ARRAY - 1;
		Random random = new Random(1);
		Set<Integer> drawn = new HashSet<>();
		for (int i = 0; i < 20000; i++) {
			int index = RuntimeCreation.drawPlaceIndex(random);
			assertThat(index).isBetween(-last, last);
			drawn.add(index);
		}
		assertThat(drawn).as("all places, each more than once").hasSize(2 * last + 1);
	}
}
