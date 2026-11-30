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
 * The mark of a saved world, the row of sw_world (save concept L13, step 6, 2026-11-30): saving writes it last, so
 * it is only there if the whole world was written.
 */
public final class WorldMark {

	public final String createdAt;
	public final long simTime;
	public final int objectCount;
	public final int formatVersion;

	public WorldMark(String createdAt, long simTime, int objectCount, int formatVersion) {
		this.createdAt = createdAt;
		this.simTime = simTime;
		this.objectCount = objectCount;
		this.formatVersion = formatVersion;
	}

	@Override
	public String toString() {
		return "saved " + createdAt + ", " + objectCount + " objects, simulation time " + simTime + " ms, format "
				+ formatVersion;
	}
}
