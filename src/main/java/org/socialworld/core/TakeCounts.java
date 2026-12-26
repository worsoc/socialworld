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

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import org.socialworld.GlobalSwitches;

/**
 * Diagnosis of taking (animal plan E3.4, run 2026-12-25: of about 190 take reactions only 6 reached the
 * InventoryCalculator). Counts per minute where a take goes: created as reaction, dropped as duplicate or put into the
 * action handler, performed, reached the calculator, taken. FoodGrowth writes the line once a minute after its FOOD
 * line; counted only while GlobalSwitches.OUTPUT_DEBUG_INVENTORY is on.
 */
public final class TakeCounts {

	private static final AtomicInteger reactions = new AtomicInteger();
	private static final AtomicInteger byAnimals = new AtomicInteger();
	private static final AtomicInteger duplicates = new AtomicInteger();
	private static final AtomicInteger queued = new AtomicInteger();
	private static final AtomicInteger performed = new AtomicInteger();
	private static final AtomicInteger reached = new AtomicInteger();
	private static final AtomicInteger taken = new AtomicInteger();
	private static final java.util.concurrent.atomic.AtomicLong ageSum = new java.util.concurrent.atomic.AtomicLong();
	private static final java.util.concurrent.atomic.AtomicLong ageMax = new java.util.concurrent.atomic.AtomicLong();
	private static final java.util.concurrent.atomic.AtomicLong waitSum = new java.util.concurrent.atomic.AtomicLong();
	private static final java.util.concurrent.atomic.AtomicLong waitMax = new java.util.concurrent.atomic.AtomicLong();

	private TakeCounts() {
	}

	/**
	 * a take reaction was created (ActionCreator)
	 *
	 * @param animal the reactor is no human
	 * @param eventAgeMillis how old the event of the sight was when the reaction was created (2026-12-26)
	 */
	public static void reaction(boolean animal, long eventAgeMillis) {
		if (!GlobalSwitches.OUTPUT_DEBUG_INVENTORY) return;
		reactions.incrementAndGet();
		if (animal) byAnimals.incrementAndGet();
		ageSum.addAndGet(eventAgeMillis);
		ageMax.accumulateAndGet(eventAgeMillis, Math::max);
	}

	/** setAction found an equal action in the handler and dropped the new take */
	public static void duplicate() {
		if (GlobalSwitches.OUTPUT_DEBUG_INVENTORY) duplicates.incrementAndGet();
	}

	/** setAction put the take into the action handler */
	public static void queued() {
		if (GlobalSwitches.OUTPUT_DEBUG_INVENTORY) queued.incrementAndGet();
	}

	/**
	 * ActionEquip.perform ran for a take
	 *
	 * @param waitedMillis the time since the earliest start of the take (2026-12-26)
	 */
	public static void performed(long waitedMillis) {
		if (!GlobalSwitches.OUTPUT_DEBUG_INVENTORY) return;
		performed.incrementAndGet();
		waitSum.addAndGet(waitedMillis);
		waitMax.accumulateAndGet(waitedMillis, Math::max);
	}

	/** the InventoryCalculator got the take event */
	public static void reached() {
		if (GlobalSwitches.OUTPUT_DEBUG_INVENTORY) reached.incrementAndGet();
	}

	/** the item is in the hand or mouth */
	public static void taken() {
		if (GlobalSwitches.OUTPUT_DEBUG_INVENTORY) taken.incrementAndGet();
	}

	/** @return the line of the minute before (counted from 1970), null while switched off; the counts start again */
	static String lineAndReset(long minute) {
		if (!GlobalSwitches.OUTPUT_DEBUG_INVENTORY) return null;
		long ofDay = Math.floorMod(minute, 24 * 60);
		int count = reactions.getAndSet(0);
		long sum = ageSum.getAndSet(0);
		int done = performed.getAndSet(0);
		long waited = waitSum.getAndSet(0);
		String line = String.format(Locale.ROOT,
				"TAKE %02d:%02d: reactions %d (animals %d, event age avg %d ms, max %d ms), duplicate %d, queued %d, performed %d (waited avg %d ms, max %d ms), reached %d, taken %d",
				ofDay / 60, ofDay % 60, count, byAnimals.getAndSet(0), count == 0 ? 0 : sum / count, ageMax.getAndSet(0),
				duplicates.getAndSet(0), queued.getAndSet(0), done, done == 0 ? 0 : waited / done, waitMax.getAndSet(0),
				reached.getAndSet(0), taken.getAndSet(0));
		return line;
	}
}
