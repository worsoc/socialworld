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
import java.util.EnumSet;
import java.util.Set;

import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.EventType;
import org.socialworld.datasource.pool.EventReactionFamily;
import org.socialworld.objects.SimulationObject;

/**
 * Why a being may react to another one it sees (animal plan E2.4b, 2026-12-22). Every object is seen in turn, so the
 * events of the family creatureInSight get into the reaction queue only if at least one interest of the seer holds
 * for the one seen; the reaction gets the values of all interests as the value list sight.
 * <p>
 * A new interest (food, a known face ...) is one more constant here: the filter in ActionCreator and the list sight
 * take it without change. An interest that always holds switches the filter off for what it covers.
 */
enum SightInterest {

	/** hunter or prey (E2.3): threat and preyValue from PredationView */
	predation {
		@Override
		boolean holds(SimulationObject seer, SimulationObject seen) {
			return PredationView.of(seer, seen).matters();
		}

		@Override
		void addValues(SimulationObject seer, SimulationObject seen, ValueArrayList sight) {
			PredationView view = PredationView.of(seer, seen);
			sight.add(new Value(Type.integer, PredationView.THREAT, view.threat));
			sight.add(new Value(Type.integer, PredationView.PREY_VALUE, view.preyValue));
		}
	};

	/** the name of the value list in the arguments of a reaction; a condition reads it as {@code sight.threat} */
	static final String SIGHT = Value.VALUE_BY_NAME_SIGHT;

	/** the events of "a being in sight": the event types of the family creatureInSight */
	static final Set<EventType> SIGHT_EVENTS = Collections
			.unmodifiableSet(EnumSet.copyOf(EventReactionFamily.creatureInSight.getEventTypes()));

	/** @return whether the interest holds for the pair; seer and seen are neither null nor the same */
	abstract boolean holds(SimulationObject seer, SimulationObject seen);

	/** adds the values of the interest to the list sight, also when the interest does not hold (then 0) */
	abstract void addValues(SimulationObject seer, SimulationObject seen, ValueArrayList sight);

	static boolean isSightEvent(EventType type) {
		return SIGHT_EVENTS.contains(type);
	}

	/**
	 * @return whether the seer may react to the one seen: at least one interest holds; never for itself or for
	 *         nothing
	 */
	static boolean anyHolds(SimulationObject seer, SimulationObject seen) {
		if (seer == null || seen == null || seer == seen) return false;
		for (SightInterest interest : values()) {
			if (interest.holds(seer, seen)) return true;
		}
		return false;
	}

	/** @return the value list sight with the values of all interests */
	static Value sightOf(SimulationObject seer, SimulationObject seen) {
		ValueArrayList sight = new ValueArrayList();
		for (SightInterest interest : values()) interest.addValues(seer, seen, sight);
		return new Value(Type.valueList, SIGHT, sight);
	}
}
