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

import java.util.Collections;
import java.util.Map;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.routine.EverydayChains;

/**
 * Why a being begins a routine instead of a single action (routines stage 2, S2.5, 2026-12-27). The rules stay as they
 * are: how hungry or greedy a being is, is theirs; an occasion only recognizes a proposal that needs several steps.
 * <p>
 * A new occasion (the working hours of a day plan, a talk ...) is one more constant here, as an interest in
 * SightInterest. Which chain belongs to it is said by RoutineChains.
 */
enum RoutineOccasion {

	/** a rule wants to eat, nothing fitting is in the mouth, but the being has food with it */
	hunger(600_000) {
		@Override
		boolean isGivenBy(ActionProposal p) {
			return p.eventType() == null && p.mode() == ActionMode.eat && p.hasFood()
					&& !MealGuard.canStart(p.mode(), p.actor(), p.inMouth());
		}

		/** the food is in the mouth, by the meal that is under way: its own step eats it (run of 2026-12-27) */
		@Override
		boolean isDoneByItsRoutine(ActionProposal p) {
			return p.eventType() == null && p.mode() == ActionMode.eat;
		}
	},

	/** a rule wants to go to or take food that is in sight */
	foodSeen(120_000) {
		@Override
		boolean isGivenBy(ActionProposal p) {
			return p.eventType() != null && SightInterest.isSightEvent(p.eventType())
					&& (p.mode() == ActionMode.walk || p.mode() == ActionMode.takeItem)
					&& p.causer() != null && p.causer() != p.actor() && SightInterest.food.holds(p.actor(), p.causer());
		}

		/** without this the order (55) would push a meal (40) aside, only to end at once (run of 2026-12-27) */
		@Override
		boolean isNeeded(ActionProposal p) {
			return !p.holdsFood();
		}

		@Override
		Map<String, Object> fixedRoles(ActionProposal p) {
			return Collections.singletonMap(EverydayChains.FOOD, p.causer());
		}
	};

	private final long window;

	RoutineOccasion(long window) {
		this.window = window;
	}

	/** @return whether the proposal is this occasion */
	abstract boolean isGivenBy(ActionProposal p);

	/** @return whether there is something to do; else neither the routine nor the single action follows */
	boolean isNeeded(ActionProposal p) {
		return true;
	}

	/** @return whether the routine of this occasion does that itself, so that the single action must not run beside it */
	boolean isDoneByItsRoutine(ActionProposal p) {
		return false;
	}

	/** @return the objects the occasion brings along, by the role in the chain */
	Map<String, Object> fixedRoles(ActionProposal p) {
		return Collections.emptyMap();
	}

	/** @return how long after the occasion a step may begin, in ms; later the occasion has to come again */
	long getWindow() {
		return window;
	}

	/** @return the occasion of the proposal, null if it stays a single action */
	static RoutineOccasion of(ActionProposal p) {
		for (RoutineOccasion occasion : values()) {
			if (occasion.isGivenBy(p)) return occasion;
		}
		return null;
	}
}
