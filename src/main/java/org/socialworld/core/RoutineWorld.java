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
package org.socialworld.core;

import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.actions.routine.ChainRole;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.RoutineOrder;

/**
 * What the runner of routines needs from its being (routines stage 2, S2.3, 2026-12-27): the action handler gives it
 * in the simulation, a test gives a made up one. All calls come from the thread of the ActionMaster.
 */
interface RoutineWorld {

	/** what became of the wish to start a step */
	enum Start {
		/** the action waits or runs */
		accepted,
		/** not now: an action of the same type and mode is there already */
		blocked,
		/** no action can be made of the step */
		impossible
	}

	/** how the action of the step that was started last is doing */
	enum StepState { pending, done, aborted, lost }

	/** how an order ended */
	enum End {
		done,
		/** a step failed and the chain does not go on */
		failed,
		/** the window of the order or the budget of the chain is used up */
		over,
		/** two more important orders came, there is only one place to wait */
		dropped
	}

	/** @return the order that waits to be begun, null if there is none; it stays there */
	RoutineOrder waitingOrder();

	/** @return the order that waits to be begun, now taken away, null if there is none */
	RoutineOrder takeOrder();

	/**
	 * Answers the question of a condition.
	 *
	 * @param role the role asked about, null if the question needs none
	 * @param object the object of the role, null if it has none yet: then any object of the kind of the role counts
	 */
	boolean holds(ChainCondition.Test test, ChainRole role, Object object);

	/** looks for an object that can play the role in this step, null if there is none */
	Object find(ChainRole role, ChainStep step);

	/** makes an action of the step and hands it over; thing and target are null if the step names none */
	Start start(ChainStep step, Object thing, Object target, RoutineOrder order, long now);

	/** @return the state of the action that was accepted last */
	StepState stateOfStep();

	/** the runner no longer cares about the action accepted last: it must not start or go on later */
	void leaveStep();

	/** a more important order pushed this one aside; it goes on later */
	default void displaced(RoutineOrder order) {
	}

	/** an order has ended; at is the chain and mark where it was */
	void ended(RoutineOrder order, End how, String at);
}
