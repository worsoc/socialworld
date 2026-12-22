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
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject_Type;

/**
 * The saved world in the database read back (save concept, step 7a, 2026-11-30) and checked (step 7b). Only
 * reads; skipped without a database or without a saved world.
 */
class WorldReadingDatabaseTest {

	@Test
	void theSavedWorld_isReadWithoutProblems_andHasAsManyObjectsAsTheMarkSays() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		WorldMark mark = new TableWorldStore().readMark();
		assumeTrue(mark != null, "no saved world in sw_world");

		LoadedWorld world = WorldReading.readSavedWorld(mark);

		assertThat(world.getProblems()).isEmpty();
		assertThat(world.getObjects()).hasSize(mark.objectCount);
		for (LoadedWorld.LoadedObject o : world.getObjects()) {
			assertThat(o.getClassName()).as("class of %d", o.getID()).isNotNull();
			assertThat(o.getMass()).as("mass of %d", o.getID()).isPositive();
			for (ISaveData.TypesKind kind : ISaveData.TypesKind.values()) assertThat(o.getTypes(kind)).isNotNull();
			if (o.getType() == SimulationObject_Type.humanoid) {
				assertThat(o.getAttributes()).as("attributes of %d", o.getID()).isNotNull();
				assertThat(o.getInventory()).as("inventory of %d", o.getID()).isNotEmpty();
			}
			if (o.getType() == SimulationObject_Type.item) {
				assertThat(o.getSide()).as("side of %d", o.getID()).isNotNull();
			}
		}
	}

	@Test
	void theSavedWorld_fitsTogether_beforeLoading() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		WorldMark mark = new TableWorldStore().readMark();
		assumeTrue(mark != null, "no saved world in sw_world");

		WorldCheck.Result result = WorldCheck.checkSavedWorld(WorldReading.readSavedWorld(mark));

		System.out.println(result.report());
		assertThat(result.getProblems()).isEmpty();
	}
}
