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
package org.socialworld.calculation.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.eatable.liquids.Beer;

/**
 * The guard of a meal (animal plan E3.1, 2026-12-23): no eat or drink without something fitting in the mouth.
 */
public class MealGuardTest {

	private static final Object EATER = new Object();	// no IFeeding: eats every eatable thing

	@Test
	void eat_needsSomethingEatableInTheMouth() {
		assertThat(MealGuard.canStart(ActionMode.eat, EATER, new Apple())).isTrue();
		assertThat(MealGuard.canStart(ActionMode.eat, EATER, NoSimulationObject.getObjectNothing())).isFalse();
		assertThat(MealGuard.canStart(ActionMode.eat, EATER, null)).isFalse();
		assertThat(MealGuard.canStart(ActionMode.eat, EATER, new Beer())).isFalse();
	}

	@Test
	void drink_needsSomethingDrinkableInTheMouth() {
		assertThat(MealGuard.canStart(ActionMode.drink, EATER, new Beer())).isTrue();
		assertThat(MealGuard.canStart(ActionMode.drink, EATER, new Apple())).isFalse();
		assertThat(MealGuard.canStart(ActionMode.drink, EATER, NoSimulationObject.getObjectNothing())).isFalse();
	}

	@Test
	void otherModes_areNotGuarded() {
		assertThat(MealGuard.canStart(ActionMode.sleep, EATER, null)).isTrue();
		assertThat(MealGuard.canStart(ActionMode.walk, EATER, null)).isTrue();
		assertThat(MealGuard.canStart(null, EATER, null)).isTrue();
	}
}
