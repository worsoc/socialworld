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

/** The minute line ACTIONS (routines stage 1, S1.5, 2026-12-25): what it counts and that it starts again. */
class ActionListCountsTest {

	@Test
	void theLineShowsTheCountsOfTheMinute_andTheNextStartsAtZero() {
		ActionListCounts.lineAndReset(0);  // what other tests counted
		ActionListCounts.inserted();
		ActionListCounts.inserted();
		ActionListCounts.duplicate();
		ActionListCounts.replaced();
		ActionListCounts.expired("equip.takeItem", "say.sayScream");
		ActionListCounts.expired("equip.takeItem", "none", 4000);
		ActionListCounts.interrupt();
		ActionListCounts.continued();
		ActionListCounts.reported();

		long minute = 15 * 60 + 8;  // 15:08 on 1 January 1970
		assertThat(ActionListCounts.lineAndReset(minute))
				.isEqualTo("ACTIONS 15:08: inserted 2, duplicate 1, replaced 1, expired 2 {equip.takeItem=2}, "
						+ "blocked by {none=1, say.sayScream=1}, none gap avg 4000 ms, max 4000 ms, interrupts 1, continued 1, reported 1");
		assertThat(ActionListCounts.lineAndReset(minute + 1))
				.isEqualTo("ACTIONS 15:09: inserted 0, duplicate 0, replaced 0, expired 0 {}, blocked by {}, none gap avg 0 ms, max 0 ms, "
						+ "interrupts 0, continued 0, reported 0");
	}
}
