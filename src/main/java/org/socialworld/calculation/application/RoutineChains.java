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

import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.EverydayChains;
import org.socialworld.objects.SimulationObject;

/**
 * Which chain belongs to an occasion (routines stage 2, S2.5, 2026-12-27). The chains are in EverydayChains
 * (S2.6), a catalog in the database comes with stage 4; an occasion without a chain leaves the proposal of the rule as it is.
 */
final class RoutineChains {

	private RoutineChains() {
	}

	/** @return the chain for that being, null if there is none */
	static ActionChain chainFor(RoutineOccasion occasion, SimulationObject actor) {
		boolean byMouth = InventoryCalculator.takesWithTheMouth(actor);
		switch (occasion) {
		case hunger:
			// an animal has its food in the mouth or not at all
			return byMouth ? null : EverydayChains.MEAL;
		case foodSeen:
			return byMouth ? EverydayChains.FETCH_FOOD_BY_MOUTH : EverydayChains.FETCH_FOOD_BY_HAND;
		default:
			return null;
		}
	}
}
