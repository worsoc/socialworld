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

import org.junit.jupiter.api.Test;

/** The minute line of the routines (routines stage 2, S2.7, 2026-12-27). */
class RoutineCountsTest {

	@Test
	void theLineShowsTheCountsOfTheMinute_andTheNextStartsAtZero() {
		RoutineCounts.lineAndReset(0);	// what other tests counted
		RoutineCounts.ordered("Meal");
		RoutineCounts.ordered("FetchFood");
		RoutineCounts.ordered("FetchFood");
		RoutineCounts.started("FetchFood");
		RoutineCounts.step("FetchFood", "walk");
		RoutineCounts.displaced("FetchFood");
		RoutineCounts.ended(RoutineWorld.End.done, "Meal");
		RoutineCounts.ended(RoutineWorld.End.failed, "FetchFood.TAKE");
		RoutineCounts.ended(RoutineWorld.End.over, "Meal.EAT");
		RoutineCounts.ended(RoutineWorld.End.dropped, "FetchFood.GO");

		long minute = 15 * 60 + 8;	// 15:08 on 1 January 1970
		assertThat(RoutineCounts.lineAndReset(minute)).isEqualTo("ROUTINE 15:08: ordered {FetchFood=2, Meal=1}, "
				+ "started {FetchFood=1}, steps {FetchFood.walk=1}, done {Meal=1}, failed {FetchFood.TAKE=1}, "
				+ "over {Meal.EAT=1}, displaced {FetchFood=1}, dropped {FetchFood.GO=1}");
		assertThat(RoutineCounts.lineAndReset(minute + 1)).isEqualTo("ROUTINE 15:09: ordered {}, started {}, steps {}, "
				+ "done {}, failed {}, over {}, displaced {}, dropped {}");
	}
}
