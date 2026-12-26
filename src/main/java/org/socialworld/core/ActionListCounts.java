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
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.socialworld.GlobalSwitches;

/**
 * The minute line of the action lists (routines stage 1, S1.5, F4, 2026-12-25): how many actions went into the lists,
 * were dropped as the same action, missed their start window, interrupted a running one, went on after an
 * interruption, and how often a handler reported a new first action to the ActionMaster. The ActionMaster writes the
 * line when a new minute begins; counted only while GlobalSwitches.OUTPUT_DEBUG_ACTIONS is on.
 */
public final class ActionListCounts {

	private static final AtomicInteger inserted = new AtomicInteger();
	private static final AtomicInteger duplicates = new AtomicInteger();
	private static final AtomicInteger expired = new AtomicInteger();
	private static final AtomicInteger interrupts = new AtomicInteger();
	private static final AtomicInteger continued = new AtomicInteger();
	private static final AtomicInteger reported = new AtomicInteger();
	private static final AtomicInteger replaced = new AtomicInteger();
	private static final AtomicInteger noneGaps = new AtomicInteger();
	private static final java.util.concurrent.atomic.AtomicLong noneGapSum = new java.util.concurrent.atomic.AtomicLong();
	private static final java.util.concurrent.atomic.AtomicLong noneGapMax = new java.util.concurrent.atomic.AtomicLong();
	private static final Map<String, AtomicInteger> expiredByAction = new ConcurrentHashMap<>();
	private static final Map<String, AtomicInteger> expiredBlockers = new ConcurrentHashMap<>();

	private ActionListCounts() {
	}

	static void inserted() {
		if (GlobalSwitches.OUTPUT_DEBUG_ACTIONS) inserted.incrementAndGet();
	}

	/** setAction (or the ACT) found an action of the same type and mode and dropped the new one */
	public static void duplicate() {
		if (GlobalSwitches.OUTPUT_DEBUG_ACTIONS) duplicates.incrementAndGet();
	}

	/**
	 * A never started action missed its start window (F2).
	 *
	 * @param action the expired action, as type.mode
	 * @param blocker what ran or was chosen instead when it expired, as type.mode; "none" if nothing (the handler was
	 *        not called in time)
	 */
	static void expired(String action, String blocker) {
		expired(action, blocker, -1);
	}

	/**
	 * As expired(action, blocker); for the blocker "none" also the gap (2026-12-26): how long the handler had not been
	 * called before the call that found the action expired. A gap longer than the start window means the action master
	 * did not come round in time.
	 *
	 * @param gapMillis the time since the call before, below 0 if unknown (the first call)
	 */
	static void expired(String action, String blocker, long gapMillis) {
		if (!GlobalSwitches.OUTPUT_DEBUG_ACTIONS) return;
		if ("none".equals(blocker) && gapMillis >= 0) {
			noneGaps.incrementAndGet();
			noneGapSum.addAndGet(gapMillis);
			noneGapMax.accumulateAndGet(gapMillis, Math::max);
		}
		expired.incrementAndGet();
		expiredByAction.computeIfAbsent(action, key -> new AtomicInteger()).incrementAndGet();
		expiredBlockers.computeIfAbsent(blocker, key -> new AtomicInteger()).incrementAndGet();
	}

	/** a more important action of the same type and mode came in beside or instead of the waiting one */
	static void replaced() {
		if (GlobalSwitches.OUTPUT_DEBUG_ACTIONS) replaced.incrementAndGet();
	}

	static void interrupt() {
		if (GlobalSwitches.OUTPUT_DEBUG_ACTIONS) interrupts.incrementAndGet();
	}

	static void continued() {
		if (GlobalSwitches.OUTPUT_DEBUG_ACTIONS) continued.incrementAndGet();
	}

	static void reported() {
		if (GlobalSwitches.OUTPUT_DEBUG_ACTIONS) reported.incrementAndGet();
	}

	/** @return the line of that minute (counted from 1970, shown as hh:mm in UTC), null while switched off; counts restart */
	static String lineAndReset(long minute) {
		if (!GlobalSwitches.OUTPUT_DEBUG_ACTIONS) return null;
		long ofDay = Math.floorMod(minute, 24 * 60);
		return String.format(Locale.ROOT,
				"ACTIONS %02d:%02d: inserted %d, duplicate %d, replaced %d, expired %d %s, blocked by %s, none gap avg %d ms, max %d ms, interrupts %d, continued %d, reported %d",
				ofDay / 60, ofDay % 60, inserted.getAndSet(0), duplicates.getAndSet(0), replaced.getAndSet(0), expired.getAndSet(0),
				sortedAndReset(expiredByAction), sortedAndReset(expiredBlockers), noneGapAverageAndReset(), noneGapMax.getAndSet(0),
				interrupts.getAndSet(0), continued.getAndSet(0), reported.getAndSet(0));
	}

	private static long noneGapAverageAndReset() {
		int count = noneGaps.getAndSet(0);
		long sum = noneGapSum.getAndSet(0);
		return count == 0 ? 0 : sum / count;
	}

	private static Map<String, Integer> sortedAndReset(Map<String, AtomicInteger> counts) {
		Map<String, Integer> sorted = new TreeMap<>();
		for (String key : counts.keySet()) {
			AtomicInteger count = counts.remove(key);
			if (count != null) sorted.put(key, count.get());
		}
		return sorted;
	}
}
