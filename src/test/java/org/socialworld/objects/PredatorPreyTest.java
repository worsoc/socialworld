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
import org.socialworld.objects.concrete.animals.IPredator;
import org.socialworld.objects.concrete.animals.IPrey;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken;
import org.socialworld.objects.concrete.animals.mammals.Dog;
import org.socialworld.objects.concrete.animals.mammals.Husky;

/**
 * Hunter and prey (animal plan E2.2, 2026-12-22): the interfaces only say that a kind takes part; whom it hunts is
 * in predation.csv. Without the database.
 */
class PredatorPreyTest {

	@Test
	void theDogHunts_theChickenIsHunted_theStorkNeither() {
		assertThat(IPredator.class.isAssignableFrom(Husky.class)).isTrue();
		assertThat(IPredator.class.isAssignableFrom(Dog.class)).isTrue();
		assertThat(IPrey.class.isAssignableFrom(Chicken.class)).isTrue();
		assertThat(IPredator.class.isAssignableFrom(Stork.class)).isFalse();
		assertThat(IPrey.class.isAssignableFrom(Stork.class)).isFalse();
	}

	@Test
	void onlyAPreyIsWanted_andOnlyAPredatorFeared_withoutLookingIntoTheCatalog() {
		IPredator husky = new Husky();
		IPrey chicken = new Chicken();
		assertThat(husky.preyShareOf(new Stork())).isZero();
		assertThat(husky.preyShareOf(null)).isZero();
		assertThat(chicken.fearShareOf(new Stork())).isZero();
		assertThat(chicken.fearShareOf("a dog")).isZero();
	}
}
