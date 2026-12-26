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

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The lock per pair of seer and seen (animal plan E2.5, user 2026-12-23): after a reaction to a being in sight, the
 * same seer does not react to the same seen one again for LOCK_MILLIS. Every object is seen several times a second;
 * without the lock a chicken started some 35 flights a second. A second hunter is another pair and is not locked.
 * <p>
 * The lock holds the reach of the event reacted to (animal plan E3.4, user 2026-12-25): what was seen within 5 m
 * counts as seen within 10 m as well. An event of the same or a larger reach is locked; one of a smaller reach (the
 * thing came nearer, e.g. food within 1 m after seeing it within 5 m) is not, and its reaction locks the smaller
 * reach. So every further distance of letBePerceived fits without change.
 */
final class SightLock {

	/** 5 s of simulation time, about as long as a flight (2 s, long 6 s) */
	static final long LOCK_MILLIS = 5000;

	/** above this many pairs the old ones are cleared out */
	static final int CLEAN_ABOVE = 10000;

	/** the last reaction of a pair: when and to which reach */
	private static final class Entry {
		final long millis;
		final float reach;

		Entry(long millis, float reach) {
			this.millis = millis;
			this.reach = reach;
		}

		boolean runs(long nowMillis) {
			return nowMillis - millis < LOCK_MILLIS && nowMillis >= millis;
		}
	}

	// pair (seer << 32 | seen) -> the last reaction
	private final Map<Long, Entry> lastReaction = new ConcurrentHashMap<>();

	static long pair(int seerID, int seenID) {
		return ((long) seerID << 32) | (seenID & 0xFFFFFFFFL);
	}

	/**
	 * @param reach the reach of the event in mm (EventType.getEffectDistance)
	 * @return whether the pair is locked for that reach at that time: a reaction less than LOCK_MILLIS ago to an
	 *         event of the same or a smaller reach
	 */
	boolean isLocked(int seerID, int seenID, float reach, long nowMillis) {
		Entry last = lastReaction.get(pair(seerID, seenID));
		return last != null && last.runs(nowMillis) && reach >= last.reach;
	}

	/** books a reaction of the pair to an event of that reach at that time */
	void book(int seerID, int seenID, float reach, long nowMillis) {
		if (lastReaction.size() > CLEAN_ABOVE) clean(nowMillis);
		lastReaction.put(pair(seerID, seenID), new Entry(nowMillis, reach));
	}

	int size() {
		return lastReaction.size();
	}

	private void clean(long nowMillis) {
		for (Iterator<Map.Entry<Long, Entry>> it = lastReaction.entrySet().iterator(); it.hasNext();) {
			if (!it.next().getValue().runs(nowMillis)) it.remove();
		}
	}
}
