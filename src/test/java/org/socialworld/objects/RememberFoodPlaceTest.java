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
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenAnimal;

/** The memory of food places lies in the state of the animal, written with the grant foodPlaces (T-7, 2026-12-28). */
class RememberFoodPlaceTest {

	private static IAccessToken token(SimulationCluster cluster, boolean valid) {
		return new IAccessToken() {
			public boolean isValid() { return valid; }
			public SimulationCluster getSimulationCluster() { return cluster; }
		};
	}

	@Test
	void onlyWithTheGrant_onlyTheClusterActionReadsIt() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		StateHumanoid state = new StateHumanoid();
		WriteAccessToHumanoid access = new WriteAccessToHumanoid(new Human(), state);
		HiddenAnimal withoutGrant = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.materialImages});
		HiddenAnimal withGrant = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.foodPlaces});
		IAccessToken action = token(SimulationCluster.action, true);

		assertThat(withoutGrant.rememberFoodPlace(0, 0, 1000))
				.isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY);
		assertThat(state.getFoodPlaces(action).size()).isZero();

		assertThat(withGrant.rememberFoodPlace(0, 0, 1000)).isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS);
		assertThat(state.getFoodPlaces(action).size()).isEqualTo(1);
		assertThat(state.getFoodPlaces(token(SimulationCluster.act, true)).size()).isZero();
		assertThat(state.getFoodPlaces(token(SimulationCluster.action, false)).size()).isZero();
		assertThat(state.getFoodPlaces(null).size()).isZero();

		assertThat(withoutGrant.searchFoodFrom(0, 0, 1000))
				.isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY);
		for (int i = 0; i < 4; i++) {
			withGrant.searchFoodFrom(50_000, 0, 1000);
			withGrant.searchFoodFrom(0, 0, 1000);
		}
		assertThat(state.getFoodPlaces(action).size()).as("four visits in vain").isZero();
	}
}
