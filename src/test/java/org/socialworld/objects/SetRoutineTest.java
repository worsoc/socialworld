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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;

/** The protected way of an order into the action handler, beside setAction (routines stage 2, S2.2, 2026-12-27). */
class SetRoutineTest {

	private static final RoutineOrder ORDER = RoutineOrder
			.of(ActionChain.named("Look").budget(1, 1000).add(ChainStep.action(ActionMode.look)).build())
			.priority(40).intensity(50).until(5000).build();

	private Human human;
	private WriteAccessToHumanoid guard;

	@BeforeEach
	void human() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		human = new Human();
		guard = new WriteAccessToHumanoid(human, new StateHumanoid());
	}

	private static IAccessToken token(SimulationCluster cluster, boolean valid) {
		return new IAccessToken() {
			public boolean isValid() { return valid; }
			public SimulationCluster getSimulationCluster() { return cluster; }
		};
	}

	private boolean hasRoutine() {
		return human.hasRoutine(token(SimulationCluster.action, true));
	}

	private HiddenHumanoid hiddenWith(GrantedAccessToProperty grant) {
		return guard.getMeHidden(new GrantedAccessToProperty[] {grant});
	}

	@Test
	void withTheGrantAction_theOrderArrives() {
		assertThat(hasRoutine()).isFalse();
		assertThat(hiddenWith(GrantedAccessToProperty.action).setRoutine(ORDER))
				.isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS);
		assertThat(hasRoutine()).isTrue();
	}

	@Test
	void withoutTheGrant_orWithAForeignGuard_itDoesNot() {
		assertThat(hiddenWith(GrantedAccessToProperty.position).setRoutine(ORDER))
				.isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY);
		human.setRoutine(ORDER, null);
		human.setRoutine(ORDER, new WriteAccessToHumanoid(new Human(), new StateHumanoid()));

		assertThat(hasRoutine()).isFalse();
	}

	@Test
	void onlyTheClusterAction_getsAnAnswer() {
		hiddenWith(GrantedAccessToProperty.action).setRoutine(ORDER);

		assertThat(human.hasRoutine(token(SimulationCluster.act, true))).isFalse();
		assertThat(human.hasRoutine(token(SimulationCluster.action, false))).isFalse();
		assertThat(human.hasRoutine(null)).isFalse();

		assertThat(human.acceptsRoutine(token(SimulationCluster.action, true), ORDER.getChain())).isTrue();
		assertThat(human.acceptsRoutine(token(SimulationCluster.act, true), ORDER.getChain())).isFalse();
		assertThat(human.acceptsRoutine(null, ORDER.getChain())).isFalse();
	}
}
