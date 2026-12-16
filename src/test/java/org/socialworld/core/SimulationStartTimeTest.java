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

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

/**
 * The run starts at second 0 only when the world is ready (2026-12-14): a second 0 during creating or loading must
 * not start the masters and the ticks on a half built world. When the world is ready, one line says when, how long
 * the start took and at which full minute the run starts (2026-12-16). Without the database.
 */
class SimulationStartTimeTest {

	@Test
	void atSecond0_theRunStartsOnlyWhenTheWorldIsReady() {
		assertThat(Simulation.startsNow((byte) 0, true)).isTrue();
		assertThat(Simulation.startsNow((byte) 0, false)).isFalse();
	}

	@Test
	void atAnyOtherSecond_theRunDoesNotStart() {
		for (byte second = 1; second < 60; second++) {
			assertThat(Simulation.startsNow(second, true)).as("second " + second).isFalse();
			assertThat(Simulation.startsNow(second, false)).as("second " + second).isFalse();
		}
	}

	@Test
	void theReadyLine_namesTheTime_theDuration_andTheNextFullMinute() {
		assertThat(Simulation.readyLine(LocalTime.of(14, 53, 45), LocalTime.of(14, 54, 12, 700_000_000)))
				.isEqualTo("World ready at 14:54:12 (start took 27 s), the run starts at 14:55:00.");
	}

	@Test
	void aWorldReadyAtSecond0_startsInThatMinute() {
		assertThat(Simulation.readyLine(LocalTime.of(9, 59, 30), LocalTime.of(10, 0, 0, 300_000_000)))
				.isEqualTo("World ready at 10:00:00 (start took 30 s), the run starts at 10:00:00.");
	}

	@Test
	void aStartOverMidnight_hasAPositiveDuration() {
		assertThat(Simulation.readyLine(LocalTime.of(23, 59, 50), LocalTime.of(0, 0, 20)))
				.isEqualTo("World ready at 00:00:20 (start took 30 s), the run starts at 00:01:00.");
	}
}
