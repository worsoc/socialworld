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
package org.socialworld.datasource.world;

/**
 * Load or create (save concept L13, step 6, 2026-11-30): the start asks for the mark in sw_world. A mark of the
 * current format means loading, no mark means creating and saving afterwards. A mark of another format is not
 * loaded: the world is created anew and saved over it.
 * <p>
 * Since step 7e (2026-11-30) a saved world is loaded (Simulation.startSimulation: WorldReading, WorldCheck,
 * StartLoading); before, it was reported and created anew. The DCT button "Welt verwerfen" deletes the mark, so the
 * next start creates anew (F8).
 */
public final class WorldStart {

	public enum Way { create, load }

	public static final class Decision {
		public final Way way;
		/** The saved world, null if there is none. */
		public final WorldMark mark;
		/** For the console. */
		public final String reason;

		Decision(Way way, WorldMark mark, String reason) {
			this.way = way;
			this.mark = mark;
			this.reason = reason;
		}

		public boolean creates() {
			return way == Way.create;
		}
	}

	private WorldStart() {
	}

	/** Asks sw_world. */
	public static Decision decide() {
		return decide(new TableWorldStore());
	}

	static Decision decide(WorldStore store) {
		return decide(store.readMark());
	}

	static Decision decide(WorldMark mark) {
		if (mark == null) {
			return new Decision(Way.create, null, "World: no saved world, it is created and saved");
		}
		if (mark.formatVersion != WorldSaving.FORMAT_VERSION) {
			return new Decision(Way.create, mark, "World: the saved world (" + mark + ") has another format than "
					+ WorldSaving.FORMAT_VERSION + "; it is created anew and saved over it");
		}
		return new Decision(Way.load, mark, "World: the saved world is loaded (" + mark + ")");
	}
}
