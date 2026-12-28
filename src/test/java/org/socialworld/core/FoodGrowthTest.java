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

import org.junit.jupiter.api.Test;

/**
 * How much food grows in a minute (animal plan E3.3c, 2026-12-23), without the database.
 */
class FoodGrowthTest {

	@Test
	void perMinute_asLongAsEnoughLackToTheMaximum() {
		assertThat(FoodGrowth.toCreate(2, 150, 0)).isEqualTo(2);
		assertThat(FoodGrowth.toCreate(3, 200, 197)).isEqualTo(3);
	}

	@Test
	void onlyWhatLacks_closeToTheMaximum() {
		assertThat(FoodGrowth.toCreate(3, 200, 199)).isEqualTo(1);
	}

	@Test
	void nothing_atOrAboveTheMaximum() {
		assertThat(FoodGrowth.toCreate(2, 150, 150)).isZero();
		// more free pieces than at most (the catalog was lowered): nothing, never a negative number
		assertThat(FoodGrowth.toCreate(2, 150, 170)).isZero();
	}

	@Test
	void growthNumber_changesOnceAMinute_orMoreOftenInTestRuns() {
		// 1 a minute: the number is the minute
		assertThat(FoodGrowth.growthNumber(119_999, 1)).isEqualTo(1);
		assertThat(FoodGrowth.growthNumber(120_000, 1)).isEqualTo(2);
		// 10 a minute: every 6 seconds
		assertThat(FoodGrowth.growthNumber(5_999, 10)).isZero();
		assertThat(FoodGrowth.growthNumber(6_000, 10)).isEqualTo(1);
		assertThat(FoodGrowth.growthNumber(60_000, 10)).isEqualTo(10);
		// values that make no sense: at least once a minute, at most once a second
		assertThat(FoodGrowth.growthNumber(60_000, 0)).isEqualTo(1);
		assertThat(FoodGrowth.growthNumber(60_000, 100_000)).isEqualTo(60);
	}

	@Test
	void theDevelopmentAid_knowsAnExistingFoodForEveryStartAnimal() throws ClassNotFoundException {
		for (String animal : StartCreation.START_ANIMALS) {
			String food = FoodGrowth.aidFoodFor(Class.forName(animal));
			assertThat(food).as(animal).isNotNull();
			assertThat(org.socialworld.objects.properties.IEatable.class).isAssignableFrom(Class.forName(food));
		}
		assertThat(FoodGrowth.aidFoodFor(org.socialworld.objects.Human.class)).isNull();
	}
}
