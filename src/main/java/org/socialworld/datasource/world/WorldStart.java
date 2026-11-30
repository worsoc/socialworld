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
 * Loading comes with step 7; until then a saved world is reported and created anew all the same.
 */
public final class WorldStart {

	/** Becomes true with step 7, when the loaders read the tables of the save concept. */
	static final boolean LOADING_READY = false;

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
		return decide(new TableWorldStore(), LOADING_READY);
	}

	static Decision decide(WorldStore store, boolean loadingReady) {
		return decide(store.readMark(), loadingReady);
	}

	static Decision decide(WorldMark mark, boolean loadingReady) {
		if (mark == null) {
			return new Decision(Way.create, null, "World: no saved world, it is created and saved");
		}
		if (mark.formatVersion != WorldSaving.FORMAT_VERSION) {
			return new Decision(Way.create, mark, "World: the saved world (" + mark + ") has another format than "
					+ WorldSaving.FORMAT_VERSION + "; it is created anew and saved over it");
		}
		if (!loadingReady) {
			return new Decision(Way.create, mark, "World: there is a saved world (" + mark
					+ "), but loading is not ready yet (save concept step 7); it is created anew and saved over it");
		}
		return new Decision(Way.load, mark, "World: the saved world is loaded (" + mark + ")");
	}
}
