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
package org.socialworld.objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.concrete.StateAppearance;
import org.socialworld.objects.concrete.StateComposition;
import org.socialworld.objects.concrete.StatePerceptible;
import org.socialworld.objects.concrete.animals.StateBody;
import org.socialworld.objects.concrete.animals.StateInventory;
import org.socialworld.objects.concrete.animals.StateSeer;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.animals.mammals.Chihuahua;
import org.socialworld.objects.concrete.animals.mammals.Husky;

/**
 * Every animal and every human gets the same add-on states from Animal (animal plan B0, 2026-12-21): perceptible,
 * appearance, composition, seer, body and inventory. Before, the dogs had only two of them and the birds none.
 */
public class AnimalAddOnStatesTest {

	private static final Class<?>[][] STATES = {
			{ StatePerceptible.class, StatePerceptible.class },
			{ StateAppearance.class, StateAppearance.class },
			{ StateComposition.class, StateComposition.class },
			{ StateSeer.class, StateSeer.class },
			{ StateBody.class, StateBody.class },
			{ StateInventory.class, StateInventory.class } };

	@Test
	void everyAnimalAndTheHuman_getTheSixAddOnStates() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		for (Animal animal : new Animal[] { new Husky(), new Chihuahua(), new Stork(), new Ostrich(), new Human() }) {
			for (Class<?>[] state : STATES) {
				State created = animal.getInitState(state[0].getName());
				assertThat(created).as(animal.getClass().getSimpleName() + " " + state[0].getSimpleName())
						.isInstanceOf(state[1]);
				assertThat(created.checkIsObjectNothing()).isFalse();
			}
		}
	}

	@Test
	void anUnknownState_isTheStateNothing() {
		assertThat(new Stork().getInitState("org.socialworld.objects.NoSuchState")).isSameAs(State.getObjectNothing());
	}
}
