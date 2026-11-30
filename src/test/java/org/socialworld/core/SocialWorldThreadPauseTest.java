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

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * The gate of the pause (save concept V2a, 2026-11-30): every loop of a SocialWorldThread asks waitWhilePaused();
 * pauseAll() waits until every started thread stands there, resumeAll() lets them go on. No database.
 */
class SocialWorldThreadPauseTest {

	/** A loop as the masters and calculators have it: the gate, one round of work, a short sleep. */
	private static class Counting extends SocialWorldThread {
		final AtomicInteger rounds = new AtomicInteger();

		@Override
		public void run() {
			while (isRunning()) {
				waitWhilePaused();
				rounds.incrementAndGet();
				try {
					sleep(2);
				} catch (InterruptedException e) {
					return;
				}
			}
		}
	}

	/** A loop that never comes to the gate while it waits for the latch. */
	private static class Stuck extends SocialWorldThread {
		final CountDownLatch release = new CountDownLatch(1);

		@Override
		public void run() {
			try {
				release.await(10, TimeUnit.SECONDS);
			} catch (InterruptedException e) {
				return;
			}
			while (isRunning()) {
				waitWhilePaused();
				try {
					sleep(2);
				} catch (InterruptedException e) {
					return;
				}
			}
		}
	}

	private Counting first;
	private Counting second;
	private Stuck stuck;

	@AfterEach
	void stopTheThreads() throws InterruptedException {
		SocialWorldThread.resumeAll();
		for (SocialWorldThread thread : new SocialWorldThread[] {first, second, stuck}) {
			if (thread == null) continue;
			thread.stopThread();
			if (thread == stuck) stuck.release.countDown();
			thread.join(2000);
		}
	}

	private static void waitForRounds(Counting thread, int rounds) throws InterruptedException {
		long end = System.currentTimeMillis() + 2000;
		while (thread.rounds.get() < rounds && System.currentTimeMillis() < end) Thread.sleep(5);
	}

	@Test
	void pauseAll_stopsEveryLoopAtItsGate_andResumeAll_letsThemGoOn() throws InterruptedException {
		first = new Counting();
		second = new Counting();
		first.startThread();
		second.startThread();
		waitForRounds(first, 3);
		waitForRounds(second, 3);

		assertThat(SocialWorldThread.pauseAll(2000)).isTrue();
		int firstAtPause = first.rounds.get();
		int secondAtPause = second.rounds.get();
		Thread.sleep(50);
		assertThat(first.rounds.get()).isEqualTo(firstAtPause);
		assertThat(second.rounds.get()).isEqualTo(secondAtPause);

		SocialWorldThread.resumeAll();
		waitForRounds(first, firstAtPause + 3);
		waitForRounds(second, secondAtPause + 3);
		assertThat(first.rounds.get()).isGreaterThan(firstAtPause);
		assertThat(second.rounds.get()).isGreaterThan(secondAtPause);
	}

	@Test
	void aThreadThatDoesNotComeToTheGate_letsThePauseFail_andTheOthersGoOn() throws InterruptedException {
		first = new Counting();
		stuck = new Stuck();
		first.startThread();
		stuck.startThread();
		waitForRounds(first, 3);

		assertThat(SocialWorldThread.pauseAll(200)).isFalse();

		int afterTheFailedPause = first.rounds.get();
		waitForRounds(first, afterTheFailedPause + 3);
		assertThat(first.rounds.get()).isGreaterThan(afterTheFailedPause);
	}

	@Test
	void aStoppedThread_isNotWaitedFor() throws InterruptedException {
		first = new Counting();
		second = new Counting();
		first.startThread();
		second.startThread();
		second.stopThread();
		second.join(2000);

		assertThat(SocialWorldThread.pauseAll(2000)).isTrue();
	}

	@Test
	void aThreadOfTheSimulation_cannotPauseAll() throws InterruptedException {
		AtomicBoolean answer = new AtomicBoolean(true);
		CountDownLatch asked = new CountDownLatch(1);
		first = new Counting() {
			@Override
			public void run() {
				answer.set(SocialWorldThread.pauseAll(500));
				asked.countDown();
				super.run();
			}
		};
		first.startThread();

		assertThat(asked.await(2, TimeUnit.SECONDS)).isTrue();
		assertThat(answer.get()).isFalse();
	}
}
