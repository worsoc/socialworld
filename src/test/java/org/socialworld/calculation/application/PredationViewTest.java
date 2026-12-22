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
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.eatable.fruits.Apple;

/**
 * What a being sees in another one as hunter or prey (animal plan E2.3, 2026-12-22). The shares come from
 * swcat_predation; without the database the catalog is empty, so the test checks the shares only where the database
 * has the line of predation.csv, and the rest without.
 */
public class PredationViewTest {

	@Test
	void onlyTheSightEvents_ofTheFamilyF6() {
		assertThat(PredationView.SIGHT_EVENTS).hasSize(8);
		assertThat(PredationView.isSightEvent(EventType.percipientExistsDistance1000)).isTrue();
		assertThat(PredationView.isSightEvent(EventType.percipientMoveRun)).isTrue();
		assertThat(PredationView.isSightEvent(EventType.percipientExistsDistance100000)).isFalse();
		assertThat(PredationView.isSightEvent(EventType.percipientEat)).isFalse();
		assertThat(PredationView.isSightEvent(EventType.candidatesSayScream)).isFalse();
	}

	@Test
	void neitherHunterNorPrey_meansNothing() {
		SimulationObject husky = new Husky();
		SimulationObject stork = new Stork();
		SimulationObject ostrich = new Ostrich();
		// the stork is neither IPredator nor IPrey, the ostrich neither; an apple is no animal; one does not see oneself
		assertThat(PredationView.of(husky, stork).matters()).isFalse();
		assertThat(PredationView.of(stork, husky).matters()).isFalse();
		assertThat(PredationView.of(husky, ostrich).matters()).isFalse();
		assertThat(PredationView.of(husky, new Apple()).matters()).isFalse();
		assertThat(PredationView.of(husky, husky).matters()).isFalse();
		assertThat(PredationView.of(null, husky).matters()).isFalse();
		assertThat(PredationView.of(husky, null).matters()).isFalse();
	}

	@Test
	void theHuntersWish_andThePreysFear_comeFromTheSameLine() {
		SimulationObject husky = new Husky();
		SimulationObject chicken = new Chicken();
		PredationView dogSeesChicken = PredationView.of(husky, chicken);
		PredationView chickenSeesDog = PredationView.of(chicken, husky);
		assertThat(dogSeesChicken.threat).isZero();
		assertThat(chickenSeesDog.preyValue).isZero();
		// Dog;Chicken;60 when the catalog has it, 0 and 0 otherwise: both sides always alike
		assertThat(dogSeesChicken.preyValue).isEqualTo(chickenSeesDog.threat).isIn(0, 6000);
		assertThat(dogSeesChicken.preyValue % PredationView.SCALE).isZero();
	}

	@Test
	void theListSight_holdsThreatAndPreyValue_asIntegers() {
		Value sight = PredationView.of(new Chicken(), new Husky()).asValue();
		assertThat(sight.getName()).isEqualTo("sight");
		ValueArrayList list = (ValueArrayList) sight.getObject(Type.valueList);
		assertThat(list.getValue("threat").getType()).isEqualTo(Type.integer);
		assertThat(list.getValue("preyValue").getObject(Type.integer)).isEqualTo(0);
	}
}
