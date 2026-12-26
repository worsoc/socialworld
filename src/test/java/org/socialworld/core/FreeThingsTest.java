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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.plantparts.Herb;
import org.socialworld.objects.concrete.tools.Knife;

/**
 * The free things of the watched classes (animal plan E3.4b, concept 3.5, 2026-12-25), without the database: the
 * answer "lies free" is a stand-in, a set of the bound things.
 */
class FreeThingsTest {

	private static final String APPLE = Apple.class.getName();
	private static final String HERB = Herb.class.getName();

	private final Set<SimulationObject> bound = new HashSet<>();
	private final FreeThings things = new FreeThings(object -> !bound.contains(object));

	private static <T extends SimulationObject> T withID(T object, int id) {
		object.setObjectID(id);
		return object;
	}

	@Test
	void onlyTheWatchedClasses_areCounted_eachFreeOneOnce() {
		things.watch(Arrays.asList(APPLE, HERB));
		things.add(withID(new Apple(), 30001));
		things.add(withID(new Apple(), 30002));
		things.add(withID(new Herb(), 30003));
		things.add(withID(new Knife(), 30004));
		things.add(NoSimulationObject.getObjectNothing());
		things.add(null);
		assertThat(things.freeCount(APPLE)).isEqualTo(2);
		assertThat(things.freeCount(HERB)).isEqualTo(1);
		assertThat(things.freeCount(Knife.class.getName())).isZero();
	}

	@Test
	void bindingAndReleasing_changeTheCount_aRepeatedMessageChangesNothing() {
		things.watch(Arrays.asList(APPLE));
		Apple apple = withID(new Apple(), 30001);
		things.add(apple);
		things.add(withID(new Apple(), 30002));
		// taken into the mouth or put into a sack
		bound.add(apple);
		things.recheck(apple);
		assertThat(things.freeCount(APPLE)).isEqualTo(1);
		things.recheck(apple);
		assertThat(things.freeCount(APPLE)).isEqualTo(1);
		// dropped or taken out
		bound.remove(apple);
		things.recheck(apple);
		assertThat(things.freeCount(APPLE)).isEqualTo(2);
	}

	@Test
	void aBoundThing_thatIsEntered_isNotFree_andAWrongMessageChangesNothing() {
		things.watch(Arrays.asList(APPLE));
		Apple carried = withID(new Apple(), 30001);
		bound.add(carried);
		things.add(carried);
		assertThat(things.freeCount(APPLE)).isZero();
		// a message for a thing that is not entered, or that did not change, is only a needless look
		things.recheck(withID(new Knife(), 30005));
		things.recheck(carried);
		things.recheck(null);
		assertThat(things.freeCount(APPLE)).isZero();
	}

	@Test
	void aThingThatLeaves_isNoLongerCounted_freeOrBound() {
		things.watch(Arrays.asList(APPLE));
		Apple free = withID(new Apple(), 30001);
		Apple carried = withID(new Apple(), 30002);
		bound.add(carried);
		things.add(free);
		things.add(carried);
		things.remove(free);
		things.remove(carried);
		assertThat(things.freeCount(APPLE)).isZero();
		// removed twice, or never entered: nothing goes below 0
		things.remove(free);
		things.remove(withID(new Apple(), 30009));
		assertThat(things.freeCount(APPLE)).isZero();
		things.add(withID(new Apple(), 30003));
		assertThat(things.freeCount(APPLE)).isEqualTo(1);
	}
}
