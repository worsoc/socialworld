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
import org.socialworld.attributes.percipience.SmellImpression;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenAnimal;

/** The smell impression lies in the state of the animal, written with the grant smell (2026-12-28). */
class NoticeSmellTest {

	private static final long NOW = 1_000_000L;
	private static final SmellImpression NEAR = SmellImpression.of(5000, 0, 30000, NOW, 0.5);
	private static final SmellImpression FAR = SmellImpression.of(0, 25000, 30000, NOW, 0.5);

	private static IAccessToken token(SimulationCluster cluster, boolean valid) {
		return new IAccessToken() {
			public boolean isValid() { return valid; }
			public SimulationCluster getSimulationCluster() { return cluster; }
		};
	}

	@Test
	void onlyWithTheGrant_theStrongerStays_onlyTheClusterActionReadsIt() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		StateHumanoid state = new StateHumanoid();
		WriteAccessToHumanoid access = new WriteAccessToHumanoid(new Human(), state);
		HiddenAnimal withoutGrant = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.knowledge});
		HiddenAnimal withGrant = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.smell});
		IAccessToken action = token(SimulationCluster.action, true);

		assertThat(withoutGrant.noticeSmell(NEAR, NOW))
				.isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY);
		assertThat(state.getSmellImpression(action)).isNull();

		assertThat(withGrant.noticeSmell(NEAR, NOW)).isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS);
		withGrant.noticeSmell(FAR, NOW);
		assertThat(state.getSmellImpression(action)).isSameAs(NEAR);

		assertThat(state.getSmellImpression(token(SimulationCluster.act, true))).isNull();
		assertThat(state.getSmellImpression(token(SimulationCluster.action, false))).isNull();
		assertThat(state.getSmellImpression(null)).isNull();
	}
}
