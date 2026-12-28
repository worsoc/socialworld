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
import java.util.function.Function;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.core.Event;
import org.socialworld.core.EventType;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateAnimal;
import org.socialworld.objects.properties.IEatable;

/**
 * What a rule proposes for a being, and why (routines stage 2, S2.5, 2026-12-27): the values of the action, and what
 * the occasions of the routines look at.
 *
 * @param mode      the mode of the proposed action
 * @param priority  its priority
 * @param intensity its intensity
 * @param duration  its duration in ms
 * @param actor     the being
 * @param inMouth   what it has in its mouth; null for a reaction
 * @param hasFood   whether it has something to eat with it, in the hands or stored (asked only for eating)
 * @param holdsFood whether it is served already: food in the mouth or a hand, or the mouth is full for one that takes
 *                  with the mouth (asked only for a being or thing in sight)
 * @param eventType the event it reacts to; null for a proposal from its own state
 * @param causer    who or what caused the event; null for a proposal from its own state
 */
record ActionProposal(ActionMode mode, int priority, float intensity, long duration, SimulationObject actor,
		SimulationObject inMouth, boolean hasFood, boolean holdsFood, EventType eventType, SimulationObject causer) {

	/** a rule of State2Action proposes the action */
	static ActionProposal byState(AbstractAction action, SimulationObject actor, SimulationObject inMouth, boolean hasFood) {
		return new ActionProposal(action.getMode(), action.getPriority(), action.getIntensity(), action.getDuration(),
				actor, inMouth, hasFood, false, null, null);
	}

	/** a reaction rule proposes the action */
	static ActionProposal byEvent(AbstractAction reaction, StateAnimal reactor, Event event) {
		boolean holdsFood = SightInterest.isSightEvent(event.getEventType()) && holdsFood(reactor.getObject(), reactor::getInventoryItem);
		return new ActionProposal(reaction.getMode(), reaction.getPriority(), reaction.getIntensity(), reaction.getDuration(),
				reactor.getObject(), null, false, holdsFood, event.getEventType(), event.getCauser());
	}

	/** @param itemOn what is on a place of the inventory */
	static boolean holdsFood(SimulationObject being, Function<InventoryPlace, SimulationObject> itemOn) {
		InventoryQuestions inventory = new InventoryQuestions(being, itemOn, thing -> Collections.emptyList());
		return inventory.holds(ChainCondition.Test.held, IEatable.class, null);
	}
}
