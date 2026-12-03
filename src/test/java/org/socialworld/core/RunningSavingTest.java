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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.socialworld.datasource.world.InMemoryClassStore;
import org.socialworld.datasource.world.InMemoryWorldStore;
import org.socialworld.datasource.world.WorldSaving;
import org.socialworld.objects.SimulationObject;

/**
 * Saving the running world (save concept V2b, 2026-11-30): stop at the gate, collect, save, go on. With threads of
 * its own, an empty list of objects and the store in memory; no database.
 */
class RunningSavingTest {

	private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 30, 12, 0);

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

	private Counting counting;
	private Stuck stuck;

	@AfterEach
	void stopTheThreads() throws InterruptedException {
		SocialWorldThread.resumeAll();
		if (stuck != null) {
			stuck.stopThread();
			stuck.release.countDown();
			stuck.join(2000);
		}
		if (counting != null) {
			counting.stopThread();
			counting.join(2000);
		}
	}

	private void startCounting() throws InterruptedException {
		counting = new Counting();
		counting.startThread();
		waitForRounds(3);
	}

	private void waitForRounds(int rounds) throws InterruptedException {
		long end = System.currentTimeMillis() + 2000;
		while (counting.rounds.get() < rounds && System.currentTimeMillis() < end) Thread.sleep(5);
	}

	@Test
	void theObjectsAreCollectedAndSaved_whileTheThreadsStand_andThenTheyGoOn() throws InterruptedException {
		startCounting();
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		List<Integer> roundsWhileSaving = new ArrayList<Integer>();

		RunningSaving.Outcome outcome = RunningSaving.save(() -> {
			roundsWhileSaving.add(counting.rounds.get());
			return new ArrayList<SimulationObject>();
		}, objects -> {
			sleepQuietly(50);
			roundsWhileSaving.add(counting.rounds.get());
			return WorldSaving.save(objects, store, new InMemoryClassStore(), 4711L, NOW, null);
		}, 2000);

		assertThat(outcome.saved).isTrue();
		assertThat(outcome.line).startsWith("World: 0 objects saved (0 not)").contains("s to stop", "s to save");
		assertThat(roundsWhileSaving.get(1)).isEqualTo(roundsWhileSaving.get(0));
		assertThat(store.hasMark).isTrue();
		assertThat(store.markSimTime).isEqualTo(4711L);

		int afterSaving = counting.rounds.get();
		waitForRounds(afterSaving + 3);
		assertThat(counting.rounds.get()).isGreaterThan(afterSaving);
	}

	@Test
	void aThreadThatDoesNotStop_meansNothingIsSaved_andTheSavedWorldStays() throws InterruptedException {
		startCounting();
		stuck = new Stuck();
		stuck.startThread();
		AtomicBoolean asked = new AtomicBoolean(false);

		RunningSaving.Outcome outcome = RunningSaving.save(() -> {
			asked.set(true);
			return new ArrayList<SimulationObject>();
		}, objects -> null, 200);

		assertThat(outcome.saved).isFalse();
		assertThat(outcome.line).contains("did not stop within 0.2 s", "the saved world is unchanged");
		assertThat(asked).isFalse();
		int afterTheFailedPause = counting.rounds.get();
		waitForRounds(afterTheFailedPause + 3);
		assertThat(counting.rounds.get()).isGreaterThan(afterTheFailedPause);
	}

	@Test
	void savingThatFailsMidway_saysThereIsNoSavedWorld_andTheThreadsGoOn() throws InterruptedException {
		startCounting();
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		store.failAt("saveObjects");

		RunningSaving.Outcome outcome = RunningSaving.save(ArrayList<SimulationObject>::new,
				objects -> WorldSaving.save(objects, store, new InMemoryClassStore(), 0L, NOW, null), 2000);

		assertThat(outcome.saved).isFalse();
		assertThat(outcome.line).contains("NOT saved, failed at sw_object",
				"There is no saved world any more; the next start creates a new one.");
		int afterSaving = counting.rounds.get();
		waitForRounds(afterSaving + 3);
		assertThat(counting.rounds.get()).isGreaterThan(afterSaving);
	}

	@Test
	void anExceptionWhileSaving_isReported_andTheThreadsGoOn() throws InterruptedException {
		startCounting();

		RunningSaving.Outcome outcome = RunningSaving.save(() -> {
			throw new IllegalStateException("broken");
		}, objects -> null, 2000);

		assertThat(outcome.saved).isFalse();
		assertThat(outcome.line).startsWith("World: NOT saved (java.lang.IllegalStateException: broken)");
		int afterSaving = counting.rounds.get();
		waitForRounds(afterSaving + 3);
		assertThat(counting.rounds.get()).isGreaterThan(afterSaving);
	}

	private static void sleepQuietly(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
