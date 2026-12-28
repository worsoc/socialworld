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
package org.socialworld.calculation.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The actions of a second wait for its position steps (2026-12-28). */
public class StepRoundsTest {

	private final StepRounds rounds = new StepRounds();

	@Test
	void beforeTheFirstRound_nobodyWaits() {
		assertThat(rounds.areDone(0)).isTrue();
	}

	@Test
	void aRound_isDoneWithItsEnd_notWithThatOfAnEarlierOne() {
		long first = rounds.begin(1000);
		assertThat(rounds.areDone(1001)).isFalse();
		long second = rounds.begin(2000);
		rounds.end(first);
		assertThat(rounds.areDone(2001)).isFalse();
		rounds.end(second);
		assertThat(rounds.areDone(2002)).isTrue();
	}

	@Test
	void aRoundThatNeverEnds_doesNotStopTheActions() {
		rounds.begin(1000);
		assertThat(rounds.areDone(1000 + StepRounds.MAX_WAIT_MILLIS - 1)).isFalse();
		assertThat(rounds.areDone(1000 + StepRounds.MAX_WAIT_MILLIS)).isTrue();
	}
}
