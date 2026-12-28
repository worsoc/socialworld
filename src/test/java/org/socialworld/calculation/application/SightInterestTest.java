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

import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.EventType;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.datasource.pool.EventReactionFamily;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.eatable.meat.Sausage;
import org.socialworld.objects.concrete.plantparts.Herb;
import org.socialworld.objects.concrete.tools.Knife;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;

/**
 * Why a being may react to another one it sees (animal plan E2.4b, 2026-12-22): the filter for the events of the
 * family creatureInSight and the list sight come from the interests. Without the database the predation catalog is
 * empty, so the shares are checked in PredationViewTest only as far as they are alike.
 */
public class SightInterestTest {

	@Test
	void theSightEvents_areThoseOfTheFamily() {
		assertThat(SightInterest.SIGHT_EVENTS).containsExactlyInAnyOrderElementsOf(
				EventReactionFamily.creatureInSight.getEventTypes());
		assertThat(SightInterest.isSightEvent(EventType.percipientMoveRun)).isTrue();
		assertThat(SightInterest.isSightEvent(EventType.percipientExistsDistance100000)).isFalse();
		assertThat(SightInterest.isSightEvent(EventType.percipientEat)).isFalse();
	}

	@Test
	void todayThereAreTwoInterests_predationAndFood() {
		assertThat(SightInterest.values()).containsExactly(SightInterest.predation, SightInterest.food);
	}

	@Test
	void withoutAnInterest_theSeerDoesNotReact_neverToItselfOrToNothing() {
		SimulationObject husky = new Husky();
		assertThat(SightInterest.anyHolds(husky, new Stork())).isFalse();
		assertThat(SightInterest.anyHolds(husky, new Apple())).isFalse();
		assertThat(SightInterest.anyHolds(husky, husky)).isFalse();
		assertThat(SightInterest.anyHolds(null, husky)).isFalse();
		assertThat(SightInterest.anyHolds(husky, null)).isFalse();
		// the filter follows predation: both say the same for hunter and prey
		SimulationObject chicken = new Chicken();
		assertThat(SightInterest.anyHolds(husky, chicken)).isEqualTo(PredationView.of(husky, chicken).matters());
	}

	@Test
	void theListSight_holdsTheValuesOfAllInterests_asIntegers() {
		Value sight = SightInterest.sightOf(new Chicken(), new Stork());
		assertThat(sight.getName()).isEqualTo(Value.VALUE_BY_NAME_SIGHT);
		ValueArrayList list = (ValueArrayList) sight.getObject(Type.valueList);
		assertThat(list.size()).isEqualTo(3);
		assertThat(list.getValue("threat").getType()).isEqualTo(Type.integer);
		assertThat(list.getValue("threat").getObject(Type.integer)).isEqualTo(0);
		assertThat(list.getValue("preyValue").getObject(Type.integer)).isEqualTo(0);
		assertThat(list.getValue("foodValue").getObject(Type.integer)).isEqualTo(0);
	}

	/** an ostrich with the diet of ostrich.csv: grass 30, leaves 20, seeds 30, insects 10, fruit 10 */
	private static Ostrich anOstrich() {
		return new Ostrich() {
			@Override
			public DietSet getDietSet() {
				Map<FoodKind, Integer> shares = new EnumMap<>(FoodKind.class);
				shares.put(FoodKind.grass, 30);
				shares.put(FoodKind.leaves, 20);
				shares.put(FoodKind.seeds, 30);
				shares.put(FoodKind.insects, 10);
				shares.put(FoodKind.fruit, 10);
				return new DietSet(shares);
			}
		};
	}

	@Test
	void food_isTheShareOfItsKindInTheDiet_times100_forAThingLyingFree() {
		Ostrich ostrich = anOstrich();
		assertThat(SightInterest.foodValueOf(ostrich, new Apple())).isEqualTo(1000);
		assertThat(SightInterest.foodValueOf(ostrich, new Herb())).isEqualTo(2000);
		assertThat(SightInterest.anyHolds(ostrich, new Apple())).isTrue();
		Value sight = SightInterest.sightOf(ostrich, new Herb());
		assertThat(((ValueArrayList) sight.getObject(Type.valueList)).getValue("foodValue").getObject(Type.integer))
				.isEqualTo(2000);
	}

	@Test
	void food_notWhatTheSeerDoesNotEat_notWithoutADiet_notWhatIsNoFood() {
		// meat is not in the diet of the ostrich
		assertThat(SightInterest.foodValueOf(anOstrich(), new Sausage())).isZero();
		// without swcat_diet (the tests) the husky has no diet: no interest in food
		assertThat(SightInterest.foodValueOf(new Husky(), new Apple())).isZero();
		// a stork is no thing, a knife is not eatable, nothing and itself are nothing
		assertThat(SightInterest.foodValueOf(anOstrich(), new Stork())).isZero();
		assertThat(SightInterest.foodValueOf(anOstrich(), new Knife())).isZero();
		assertThat(SightInterest.foodValueOf(anOstrich(), null)).isZero();
		assertThat(SightInterest.foodValueOf(null, new Apple())).isZero();
	}

	@Test
	void theReasonOfTheFilter_followsTheChecksOfTheInterests() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// the diet of the husky comes from it
		// the diagnosis of the line SIGHT (routines stage 1, 2026-12-26)
		assertThat(SightInterest.reasonOf(anOstrich(), new Apple())).isEqualTo("food");
		assertThat(SightInterest.reasonOf(new Husky(), new Stork())).isEqualTo("being");
		assertThat(SightInterest.reasonOf(anOstrich(), new Knife())).isEqualTo("notEatable");
		// without swcat_diet (the tests) the diet of the husky is empty, not missing
		assertThat(SightInterest.reasonOf(new Husky(), new Apple())).isEqualTo("notInDiet");
		assertThat(SightInterest.reasonOf(anOstrich(), new Sausage())).isEqualTo("notInDiet");
		assertThat(SightInterest.reasonOf(null, new Apple())).isEqualTo("nothing");
	}
}
