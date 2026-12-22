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
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.EventType;
import org.socialworld.datasource.pool.EventReactionFamily;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.eatable.fruits.Apple;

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
	void todayThereIsOneInterest_predation() {
		assertThat(SightInterest.values()).containsExactly(SightInterest.predation);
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
		assertThat(list.size()).isEqualTo(2);
		assertThat(list.getValue("threat").getType()).isEqualTo(Type.integer);
		assertThat(list.getValue("threat").getObject(Type.integer)).isEqualTo(0);
		assertThat(list.getValue("preyValue").getObject(Type.integer)).isEqualTo(0);
	}
}
