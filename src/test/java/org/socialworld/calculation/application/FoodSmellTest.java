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

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.createObjects.DietCatalog;
import org.socialworld.objects.Human;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.eatable.forage.Earthworms;
import org.socialworld.objects.concrete.eatable.forage.Grain;
import org.socialworld.objects.concrete.tools.Knife;
import org.socialworld.objects.properties.DietSet;

/** The smell of food (concept food for the animals T-6c, 2026-12-28): when a thing smells and for whom. Without the database. */
class FoodSmellTest {

	private static final SimulationObject EMPTY = NoSimulationObject.getObjectNothing();

	private static Stork aStork() {
		DietSet diet = DietCatalog.fromFile().dietOf(Stork.class);
		return new Stork() {
			@Override
			public DietSet getDietSet() {
				return diet;
			}
		};
	}

	@Test
	void aThingSmellsOnceAMinute_theThingsAreSpreadOverIt() {
		Set<Integer> secondsOfTheChange = new HashSet<>();
		for (int id = 31000; id < 31060; id++) {
			int changes = 0;
			for (int second = 1; second <= 60; second++) {
				if (FoodSmell.minuteOf(id, second * 1000L) != FoodSmell.minuteOf(id, (second - 1) * 1000L)) {
					changes++;
					secondsOfTheChange.add(second);
				}
			}
			assertThat(changes).as("thing " + id).isEqualTo(1);
		}
		assertThat(secondsOfTheChange).hasSize(60);
	}

	@Test
	void onlyFoodOfItsDiet_andOnlyWithoutFoodInTheMouth_isSomethingForAnAnimal() {
		assertThat(SmellInterest.food.holds(aStork(), EMPTY, new Earthworms())).isTrue();
		assertThat(SmellInterest.food.holds(aStork(), EMPTY, new Grain())).as("a stork eats no grain").isFalse();
		assertThat(SmellInterest.food.holds(aStork(), new Earthworms(), new Earthworms())).isFalse();
		assertThat(SmellInterest.food.holds(aStork(), new Grain(), new Earthworms())).as("no food for it in the mouth").isTrue();
		assertThat(SmellInterest.food.holds(new Human(), EMPTY, new Earthworms())).as("humans follow no smell").isFalse();
	}

	@Test
	void foodLeavesOnlyAnImpression_itAffectsNobody() {
		// it goes neither to the attributes and the knowledge nor to the reaction, where it would use up the cooldowns
		assertThat(SmellInterest.food.holds(aStork(), EMPTY, new Earthworms())).isTrue();
		assertThat(SmellInterest.anyAffects(aStork(), EMPTY, new Earthworms())).isFalse();
		assertThat(SmellInterest.anyAffects(new Human(), EMPTY, new Earthworms())).isFalse();
	}

	@Test
	void whatIsNotEatable_hasNoReach() {
		assertThat(FoodSmell.reachOf(new Knife())).isZero();
		assertThat(FoodSmell.reachOf(new Stork())).isZero();
		assertThat(FoodSmell.reachOf(null)).isZero();
	}

	@Test
	void theLineOfTheMinute_startsAnew() {
		FoodSmell.lineAndReset();
		FoodSmell.countSent();
		FoodSmell.countSent();
		FoodSmell.countFollowed();
		assertThat(FoodSmell.lineAndReset()).isEqualTo("SMELL: sent 2, noticed 0, followed 1");
		assertThat(FoodSmell.lineAndReset()).isEqualTo("SMELL: sent 0, noticed 0, followed 0");
	}
}
