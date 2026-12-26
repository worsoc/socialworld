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

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The diagnosis of a being in sight (animal plan E2.5, 2026-12-23): instead of one line per sighting (231,577 lines in
 * 34 s) one line per minute of simulation time, "SIGHT <hh:mm>: events <n>, asleep <s>, filtered <f>, reasons {predation=.., food=.., being=.., notEatable=.., ...}, locked <l>, throttled
 * <t>, queued <q>, actions {type.mode=n, ...}, locked pairs <p>". The time is that of the simulation clock in UTC, as
 * the console line "Zeit:" shows it. Written when the first sighting of the next minute comes, so the last minute of a
 * run is not written.
 */
final class SightCounts {

	final AtomicInteger events = new AtomicInteger();
	final AtomicInteger asleep = new AtomicInteger();
	final AtomicInteger filtered = new AtomicInteger();
	final AtomicInteger locked = new AtomicInteger();
	final AtomicInteger throttled = new AtomicInteger();
	final AtomicInteger queued = new AtomicInteger();
	private final Map<String, AtomicInteger> actions = new ConcurrentHashMap<>();
	private final Map<String, AtomicInteger> reasons = new ConcurrentHashMap<>();
	private long minute = -1;

	/** writes the line of the past minute when a new minute has begun, and starts counting again */
	synchronized String nextMinute(long nowMillis, int lockedPairs) {
		long now = nowMillis / 60000;
		if (minute < 0) minute = now;
		if (now == minute) return null;
		String line = line(lockedPairs);
		minute = now;
		events.set(0);
		asleep.set(0);
		filtered.set(0);
		locked.set(0);
		throttled.set(0);
		queued.set(0);
		actions.clear();
		reasons.clear();
		return line;
	}

	/** @return the minute (counted from 1970) as hh:mm in UTC */
	static String clock(long minute) {
		long ofDay = Math.floorMod(minute, 24 * 60);
		return String.format(java.util.Locale.ROOT, "%02d:%02d", ofDay / 60, ofDay % 60);
	}

	/** the reason of the filter for one sighting (SightInterest.reasonOf), routines stage 1, 2026-12-26 */
	void reason(String reason) {
		reasons.computeIfAbsent(reason, key -> new AtomicInteger()).incrementAndGet();
	}

	private static Map<String, Integer> sorted(Map<String, AtomicInteger> counts) {
		Map<String, Integer> sorted = new TreeMap<>();
		for (Map.Entry<String, AtomicInteger> entry : counts.entrySet()) sorted.put(entry.getKey(), entry.getValue().get());
		return sorted;
	}

	void action(String typeAndMode) {
		actions.computeIfAbsent(typeAndMode, key -> new AtomicInteger()).incrementAndGet();
	}

	String line(int lockedPairs) {
		Map<String, Integer> sorted = sorted(actions);
		return "SIGHT " + clock(minute) + ": events " + events.get() + ", asleep " + asleep.get() + ", filtered " + filtered.get()
				+ ", reasons " + sorted(reasons) + ", locked "
				+ locked.get() + ", throttled " + throttled.get() + ", queued " + queued.get() + ", actions " + sorted
				+ ", locked pairs " + lockedPairs;
	}
}
