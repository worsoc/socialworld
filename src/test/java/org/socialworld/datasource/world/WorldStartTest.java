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

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/** Load or create, asked by the mark in sw_world (save concept L13, step 6, 2026-11-30); no database. */
class WorldStartTest {

	private static WorldMark mark(int formatVersion) {
		return new WorldMark("2026-11-30 11:01:02", 0L, 1214, formatVersion);
	}

	@Test
	void withoutAMark_theWorldIsCreated() {
		WorldStart.Decision decision = WorldStart.decide((WorldMark) null, true);

		assertThat(decision.creates()).isTrue();
		assertThat(decision.mark).isNull();
		assertThat(decision.reason).isEqualTo("World: no saved world, it is created and saved");
	}

	@Test
	void aMarkOfTheCurrentFormat_isLoaded_onceLoadingIsReady() {
		WorldStart.Decision decision = WorldStart.decide(mark(WorldSaving.FORMAT_VERSION), true);

		assertThat(decision.way).isEqualTo(WorldStart.Way.load);
		assertThat(decision.reason).contains("is loaded", "2026-11-30 11:01:02", "1214 objects");
	}

	@Test
	void untilLoadingIsReady_aSavedWorldIsReported_andCreatedAnew() {
		WorldStart.Decision decision = WorldStart.decide(mark(WorldSaving.FORMAT_VERSION), false);

		assertThat(decision.creates()).isTrue();
		assertThat(decision.mark.objectCount).isEqualTo(1214);
		assertThat(decision.reason).contains("there is a saved world", "step 7", "created anew");
		assertThat(WorldStart.LOADING_READY).isFalse();
	}

	@Test
	void aMarkOfAnotherFormat_isNotLoaded() {
		WorldStart.Decision decision = WorldStart.decide(mark(WorldSaving.FORMAT_VERSION + 1), true);

		assertThat(decision.creates()).isTrue();
		assertThat(decision.reason).contains("another format");
	}

	@Test
	void theMarkWrittenBySaving_isTheOneTheStartReads() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		assertThat(WorldStart.decide(store, true).creates()).isTrue();

		store.insertMark(LocalDateTime.of(2026, 11, 30, 11, 1, 2), 0L, 1214, WorldSaving.FORMAT_VERSION);
		WorldStart.Decision decision = WorldStart.decide(store, true);

		assertThat(decision.way).isEqualTo(WorldStart.Way.load);
		assertThat(decision.mark.objectCount).isEqualTo(1214);
		assertThat(decision.mark.formatVersion).isEqualTo(WorldSaving.FORMAT_VERSION);

		store.deleteMark();	// saving starts with this: a world half written is never loaded
		assertThat(WorldStart.decide(store, true).creates()).isTrue();
	}
}
