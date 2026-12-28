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
package org.socialworld.actions.routine;

/**
 * A question a chain asks before it jumps, or after a step to see whether it succeeded (routines stage 2, S2.1,
 * 2026-12-27). It only names the question; the runner answers it for its actor. The questions are a fixed list of
 * what a being knows about itself and about the thing in front of it.
 *
 * @param test    the question
 * @param role    the role the question is about, null if the question needs none
 * @param negated whether the answer is turned around
 */
public record ChainCondition(Test test, String role, boolean negated) {

	public enum Test {
		/** the thing is in the mouth */
		inMouth(true),
		/** the thing is in one of the hands */
		inHand(true),
		/** the being holds the thing: in the mouth or in one of the hands */
		held(true),
		/** the thing is so near that it can be taken */
		inReach(true),
		/** the thing lies free: nobody carries it, it is in no container */
		liesFree(true),
		/** the role has got its object */
		isBound(true),
		/** at least one hand is empty; for an animal that takes with the mouth: the mouth */
		handFree(false);

		private final boolean needsRole;

		Test(boolean needsRole) {
			this.needsRole = needsRole;
		}

		public boolean needsRole() {
			return needsRole;
		}
	}

	public ChainCondition {
		if (test == null) throw new IllegalArgumentException("a condition needs a test");
		if (test.needsRole() != (role != null)) {
			throw new IllegalArgumentException("condition " + test + (test.needsRole() ? " needs a role" : " takes no role"));
		}
	}

	public static ChainCondition of(Test test, String role) {
		return new ChainCondition(test, role, false);
	}

	public static ChainCondition of(Test test) {
		return new ChainCondition(test, null, false);
	}

	public ChainCondition not() {
		return new ChainCondition(test, role, !negated);
	}

	@Override
	public String toString() {
		return (negated ? "not " : "") + test + (role == null ? "" : "(" + role + ")");
	}
}
