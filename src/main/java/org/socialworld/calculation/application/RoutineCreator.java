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

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.objects.SimulationObject;

/**
 * Makes the order of a routine from the proposal of a rule (routines stage 2, S2.5, 2026-12-27;
 * routinen_aktionsketten_konzept.md): it recognizes the occasion, takes the chain that belongs to it and binds the
 * fixed roles. Priority, intensity and duration are those of the rule. It runs in the thread of the ActionCreator;
 * the steps are the matter of the RoutineRunner.
 */
final class RoutineCreator {

	/**
	 * What becomes of a proposal.
	 *
	 * @param takesOver whether a routine stands for the proposal, so that the single action is not to be done
	 * @param order     the order to hand over, null if the being does not take one now
	 */
	record Answer(boolean takesOver, RoutineOrder order) {
	}

	/** the proposal stays a single action */
	static final Answer NOT_MINE = new Answer(false, null);
	/** the being is at that routine already, it failed a moment ago, or there is nothing to do */
	static final Answer NOT_NOW = new Answer(true, null);

	private final BiFunction<RoutineOccasion, SimulationObject, ActionChain> chains;
	private final BiPredicate<SimulationObject, ActionChain> accepts;
	private final BiPredicate<SimulationObject, ActionChain> isAt;

	/**
	 * @param chains the chain for an occasion and a being, null if there is none
	 * @param accepts whether the being would take an order of that chain now
	 * @param isAt whether the being is at that chain: an order of it waits, runs or was pushed aside
	 */
	RoutineCreator(BiFunction<RoutineOccasion, SimulationObject, ActionChain> chains,
			BiPredicate<SimulationObject, ActionChain> accepts, BiPredicate<SimulationObject, ActionChain> isAt) {
		this.chains = chains;
		this.accepts = accepts;
		this.isAt = isAt;
	}

	private boolean isDoneByARoutine(ActionProposal proposal) {
		for (RoutineOccasion occasion : RoutineOccasion.values()) {
			if (!occasion.isDoneByItsRoutine(proposal)) continue;
			ActionChain chain = chains.apply(occasion, proposal.actor());
			if (chain != null && isAt.test(proposal.actor(), chain)) return true;
		}
		return false;
	}

	Answer answer(ActionProposal proposal, long now) {
		RoutineOccasion occasion = RoutineOccasion.of(proposal);
		if (occasion == null) return isDoneByARoutine(proposal) ? NOT_NOW : NOT_MINE;
		ActionChain chain = chains.apply(occasion, proposal.actor());
		if (chain == null) return NOT_MINE;
		if (!occasion.isNeeded(proposal)) return NOT_NOW;
		if (!accepts.test(proposal.actor(), chain)) return NOT_NOW;

		RoutineOrder.Builder order = RoutineOrder.of(chain)
				.priority(Math.max(0, Math.min(AbstractAction.MAX_ACTION_PRIORITY, proposal.priority())))
				.intensity(proposal.intensity() >= 1 ? proposal.intensity() : 1)	// a rule may give 0
				.duration(Math.max(0, proposal.duration()))
				.until(now + occasion.getWindow());
		for (Map.Entry<String, Object> role : occasion.fixedRoles(proposal).entrySet()) {
			order.bind(role.getKey(), role.getValue());
		}
		try {
			return new Answer(true, order.build());
		}
		catch (IllegalArgumentException e) {
			// the chain does not fit the occasion: the thread serves all beings, the rule goes on as without a chain
			System.err.println("RoutineCreator: no order for " + occasion + ": " + e.getMessage());
			return NOT_MINE;
		}
	}
}
