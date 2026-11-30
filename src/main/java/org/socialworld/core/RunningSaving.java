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

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import org.socialworld.datasource.world.WorldSaving;
import org.socialworld.objects.SimulationObject;

/**
 * Saving the running world (save concept V2b, 2026-11-30): the threads stop at the gate of the pause (V2a), the
 * objects are collected and saved, then the threads go on, also when saving failed. If they do not all stop within
 * the time limit, nothing is saved and the saved world stays as it is (F10). If saving fails midway, there is no
 * saved world any more (F13): saving deletes the mark first.
 * <p>
 * The simulation stands while it saves, about 10 s (F14). One saving at a time.
 */
public final class RunningSaving {

	/** how long the threads may take to stop at the gate (F10) */
	static final long PAUSE_TIMEOUT_MS = 5000;

	/** What came out: saved or not, and the line for the console and the message. */
	public static final class Outcome {
		public final boolean saved;
		public final String line;

		Outcome(boolean saved, String line) {
			this.saved = saved;
			this.line = line;
		}

		@Override
		public String toString() {
			return line;
		}
	}

	private RunningSaving() {
	}

	/**
	 * @param objects collects the objects; asked only while every thread stands at the gate
	 * @param saving saves them, e.g. WorldSaving.saveRunningWorld
	 */
	static synchronized Outcome save(Supplier<List<SimulationObject>> objects,
			Function<List<SimulationObject>, WorldSaving.Result> saving, long timeoutMillis) {
		long start = System.currentTimeMillis();
		if (!SocialWorldThread.pauseAll(timeoutMillis)) {
			return new Outcome(false, "World: NOT saved, the threads of the simulation did not stop within "
					+ timeoutMillis / 1000.0 + " s; they go on, the saved world is unchanged.");
		}
		long paused = System.currentTimeMillis();
		try {
			WorldSaving.Result result = saving.apply(objects.get());
			String took = " (" + seconds(paused, start) + " s to stop, " + seconds(System.currentTimeMillis(), paused)
					+ " s to save)";
			if (result.succeeded()) return new Outcome(true, result + took);
			return new Outcome(false, result + took
					+ ". There is no saved world any more; the next start creates a new one.");
		}
		catch (RuntimeException e) {
			return new Outcome(false, "World: NOT saved (" + e + "). If sw_world has no mark any more, there is no saved "
					+ "world and the next start creates a new one.");
		}
		finally {
			SocialWorldThread.resumeAll();
		}
	}

	private static String seconds(long to, long from) {
		return String.valueOf((to - from) / 100 / 10.0);
	}
}
