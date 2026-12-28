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

/**
 * Whether the position steps of the actual second are done (2026-12-28). The steps are calculated by the thread of the
 * PositionCalculator, the actions by that of the ActionMaster: a move that looked at its place before the step was
 * done sent the same step once more and went past its goal (run of 2026-12-28). So the actions of a second wait for
 * the steps. If a round never ends (the queue was full), they go on after MAX_WAIT_MILLIS.
 */
final class StepRounds {

	static final long MAX_WAIT_MILLIS = 250;

	private volatile long begun = 0;
	private volatile long done = 0;
	private volatile long begunAtMillis = 0;

	/** @return the number of the round, to be given back to end() after its last step */
	long begin(long nowMillis) {
		this.begunAtMillis = nowMillis;
		long round = this.begun + 1;	// only the thread of the simulation begins rounds
		this.begun = round;
		return round;
	}

	void end(long round) {
		if (round > this.done) this.done = round;	// only the thread of the PositionCalculator ends them
	}

	boolean areDone(long nowMillis) {
		return this.done >= this.begun || nowMillis - this.begunAtMillis >= MAX_WAIT_MILLIS;
	}
}
