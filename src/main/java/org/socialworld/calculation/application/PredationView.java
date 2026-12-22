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
import org.socialworld.objects.Animal;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.IPredator;
import org.socialworld.objects.concrete.animals.IPrey;

/**
 * What a being sees in another one as hunter or prey (animal plan E2.3, 2026-12-22): the one place in Java for
 * threat and preyValue. Today they come from the real kind of the one seen; once kinds are interpreted, they come from
 * the interpreted kind, and the rules notice nothing of it.
 * <ul>
 * <li>threat = how much the seer fears the one seen (IPrey.fearShareOf) × 100</li>
 * <li>preyValue = how much the seer wants to hunt the one seen (IPredator.preyShareOf) × 100</li>
 * </ul>
 * Both on the scale of the attributes (0 .. 10000, decision N2). They do not belong to the event: every percipient
 * shares one event, but each sees something else in its causer. The reaction gets them as the value list sight.
 */
final class PredationView {

	/** the name of the value list in the arguments of a reaction; a condition reads it as {@code sight.threat} */
	static final String SIGHT = Value.VALUE_BY_NAME_SIGHT;
	static final String THREAT = "threat";
	static final String PREY_VALUE = "preyValue";

	/** share 1 .. 100 onto the scale of the attributes */
	static final int SCALE = 100;

	/**
	 * The events of "a being in sight" (family F6 of the plan): seen from far or near, or seen moving. Only for these
	 * the reactors get the list sight, and only if the one seen is hunter or prey for them.
	 */
	static final Set<EventType> SIGHT_EVENTS = Collections.unmodifiableSet(EnumSet.of(
			EventType.percipientExistsDistance5000, EventType.percipientExistsDistance1000,
			EventType.percipientMoveWalk, EventType.percipientMoveRun, EventType.percipientMoveSneak,
			EventType.percipientMoveJump, EventType.percipientMoveSwim, EventType.percipientMoveFly));

	final int threat;
	final int preyValue;

	private PredationView(int threat, int preyValue) {
		this.threat = threat;
		this.preyValue = preyValue;
	}

	/**
	 * @param seer   the being that sees
	 * @param seen   the causer of the event
	 * @return what the seer sees in the one seen; nothing (0, 0) if the one seen is no animal or the seer itself
	 */
	static PredationView of(SimulationObject seer, SimulationObject seen) {
		if (seer == null || seen == null || seer == seen || !(seen instanceof Animal)) return new PredationView(0, 0);
		int threat = seer instanceof IPrey ? ((IPrey) seer).fearShareOf(seen) * SCALE : 0;
		int preyValue = seer instanceof IPredator ? ((IPredator) seer).preyShareOf(seen) * SCALE : 0;
		return new PredationView(threat, preyValue);
	}

	static boolean isSightEvent(EventType type) {
		return SIGHT_EVENTS.contains(type);
	}

	/** @return whether the one seen matters to the seer: it threatens it or is its prey */
	boolean matters() {
		return threat > 0 || preyValue > 0;
	}

	/** @return the value list sight with threat and preyValue (integers) */
	Value asValue() {
		ValueArrayList list = new ValueArrayList();
		list.add(new Value(Type.integer, THREAT, threat));
		list.add(new Value(Type.integer, PREY_VALUE, preyValue));
		return new Value(Type.valueList, SIGHT, list);
	}
}
