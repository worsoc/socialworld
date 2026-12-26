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

/**
 * The lock per pair of seer and seen (animal plan E2.5, 2026-12-23; since E3.4 with the reach) and the diagnosis per
 * minute.
 */
public class SightLockTest {

	@Test
	void afterAReaction_thePairIsLockedFor5Seconds() {
		SightLock lock = new SightLock();
		assertThat(lock.isLocked(10021, 10005, R5, 1000)).isFalse();
		lock.book(10021, 10005, R5, 1000);
		assertThat(lock.isLocked(10021, 10005, R5, 1000)).isTrue();
		assertThat(lock.isLocked(10021, 10005, R5, 5999)).isTrue();
		assertThat(lock.isLocked(10021, 10005, R5, 6000)).isFalse();
	}

	/** the reach of percipientExistsDistance5000 */
	private static final float R5 = 5000f;

	@Test
	void whatWasSeenNear_countsAsSeenFarther_aNearerEventIsNotLocked() {
		// animal plan E3.4 (user 2026-12-25): seen within 5 m locks 5 m and more, not 1 m
		SightLock lock = new SightLock();
		lock.book(10021, 30005, R5, 1000);
		assertThat(lock.isLocked(10021, 30005, R5, 2000)).isTrue();
		assertThat(lock.isLocked(10021, 30005, 20000f, 2000)).isTrue();
		assertThat(lock.isLocked(10021, 30005, 1000f, 2000)).isFalse();
		// the reaction to the nearer event locks the smaller reach
		lock.book(10021, 30005, 1000f, 2000);
		assertThat(lock.isLocked(10021, 30005, 1000f, 3000)).isTrue();
		assertThat(lock.isLocked(10021, 30005, R5, 3000)).isTrue();
		assertThat(lock.isLocked(10021, 30005, 100f, 3000)).isFalse();
		// the lock runs from the last reaction
		assertThat(lock.isLocked(10021, 30005, R5, 6999)).isTrue();
		assertThat(lock.isLocked(10021, 30005, R5, 7000)).isFalse();
	}

	@Test
	void anotherPair_isNotLocked_bothDirectionsAreTwoPairs() {
		SightLock lock = new SightLock();
		lock.book(10021, 10005, R5, 1000);
		// a second dog, another chicken, and the dog seeing the chicken
		assertThat(lock.isLocked(10021, 10006, R5, 2000)).isFalse();
		assertThat(lock.isLocked(10022, 10005, R5, 2000)).isFalse();
		assertThat(lock.isLocked(10005, 10021, R5, 2000)).isFalse();
		assertThat(SightLock.pair(1, 2)).isNotEqualTo(SightLock.pair(2, 1));
	}

	@Test
	void aClockThatGoesBack_doesNotLockForever() {
		SightLock lock = new SightLock();
		lock.book(10021, 10005, R5, 50000);
		// a loaded world starts its clock anew
		assertThat(lock.isLocked(10021, 10005, R5, 100)).isFalse();
	}

	@Test
	void manyPairs_areCleanedOut_whenTheirLockIsOver() {
		SightLock lock = new SightLock();
		for (int seen = 0; seen <= SightLock.CLEAN_ABOVE; seen++) lock.book(1, seen, R5, 0);
		assertThat(lock.size()).isEqualTo(SightLock.CLEAN_ABOVE + 1);
		lock.book(2, 1, R5, 10000);
		assertThat(lock.size()).isEqualTo(1);
	}

	@Test
	void theCounts_giveOneLinePerMinute() {
		SightCounts counts = new SightCounts();
		assertThat(counts.nextMinute(1000, 0)).isNull();
		counts.events.addAndGet(10);
		counts.asleep.addAndGet(1);
		counts.reason("being");
		counts.reason("food");
		counts.filtered.addAndGet(6);
		counts.locked.addAndGet(2);
		counts.queued.addAndGet(2);
		counts.action("move.run");
		counts.action("move.run");
		assertThat(counts.nextMinute(59999, 3)).isNull();
		assertThat(counts.nextMinute(60000, 3)).isEqualTo("SIGHT 00:00: events 10, asleep 1, filtered 6, reasons {being=1, food=1}, locked 2, throttled 0, "
				+ "queued 2, actions {move.run=2}, locked pairs 3");
		assertThat(counts.line(0)).isEqualTo("SIGHT 00:01: events 0, asleep 0, filtered 0, reasons {}, locked 0, throttled 0, "
				+ "queued 0, actions {}, locked pairs 0");
		// the minute of the run before (29966817 since 1970) is 06:57 UTC
		assertThat(SightCounts.clock(29966817)).isEqualTo("06:57");
	}
}
