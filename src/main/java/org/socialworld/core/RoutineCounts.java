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

import org.socialworld.GlobalSwitches;

/**
 * The minute line of the routines (routines stage 2, S2.7, 2026-12-27): how many orders were taken, begun and ended,
 * and how, by chain (a failure by chain and mark), which steps were handed over by action mode, and how often an order
 * was displaced by a more important one. A chain that is done without a step had nothing to do. The ActionMaster
 * writes the line beside ACTIONS; counted only while GlobalSwitches.OUTPUT_DEBUG_ROUTINE is on.
 */
final class RoutineCounts {

	private static final Map<String, Integer> ordered = new ConcurrentHashMap<>();
	private static final Map<String, Integer> started = new ConcurrentHashMap<>();
	private static final Map<String, Integer> steps = new ConcurrentHashMap<>();
	private static final Map<String, Integer> done = new ConcurrentHashMap<>();
	private static final Map<String, Integer> failed = new ConcurrentHashMap<>();
	private static final Map<String, Integer> over = new ConcurrentHashMap<>();
	private static final Map<String, Integer> displaced = new ConcurrentHashMap<>();
	private static final Map<String, Integer> dropped = new ConcurrentHashMap<>();

	private RoutineCounts() {
	}

	/** an order of the chain waits at a being */
	static void ordered(String chain) {
		count(ordered, chain);
	}

	static void started(String chain) {
		count(started, chain);
	}

	/** the action of a step went into the action list */
	static void step(String chain, String mode) {
		count(steps, chain + "." + mode);
	}

	/** a more important order pushed one of that chain aside; it goes on later */
	static void displaced(String chain) {
		count(displaced, chain);
	}

	/** @param at the chain and mark where the order ended */
	static void ended(RoutineWorld.End how, String at) {
		switch (how) {
		case done:		count(done, at); break;
		case failed:	count(failed, at); break;
		case over:		count(over, at); break;
		default:		count(dropped, at);
		}
	}

	private static void count(Map<String, Integer> counts, String key) {
		if (GlobalSwitches.OUTPUT_DEBUG_ROUTINE) counts.merge(key, 1, Integer::sum);
	}

	/** @return the line of that minute (counted from 1970, shown as hh:mm in UTC), null while switched off; counts restart */
	static String lineAndReset(long minute) {
		if (!GlobalSwitches.OUTPUT_DEBUG_ROUTINE) return null;
		long ofDay = Math.floorMod(minute, 24 * 60);
		return String.format(Locale.ROOT, "ROUTINE %02d:%02d: ordered %s, started %s, steps %s, done %s, failed %s, over %s, displaced %s, dropped %s",
				ofDay / 60, ofDay % 60, sortedAndReset(ordered), sortedAndReset(started), sortedAndReset(steps), sortedAndReset(done),
				sortedAndReset(failed), sortedAndReset(over), sortedAndReset(displaced), sortedAndReset(dropped));
	}

	private static Map<String, Integer> sortedAndReset(Map<String, Integer> counts) {
		Map<String, Integer> sorted = new TreeMap<>();
		for (String key : counts.keySet()) {
			Integer count = counts.remove(key);
			if (count != null) sorted.put(key, count);
		}
		return sorted;
	}
}
