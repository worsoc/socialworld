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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;

/**
 * An action aborts itself for a technical reason when it cannot be carried out (2026-12-16): it is done at once and
 * has no consequence of a finished action. A meal aborted because nothing eatable was in the mouth eats up nothing.
 * An abort is not an interruption, which comes from the simulation and lets the action go on later.
 */
public class ActionAbortTest {

	/** An action that aborts itself when asked to, as ActionBodilyFunction does with an empty mouth. */
	private static class TestAction extends AbstractAction {
		TestAction(ActionMode mode) {
			super();
			setMode(mode);
		}

		void cannotBeCarriedOut() {
			abort();
		}

		@Override
		protected void setFurtherProperties(ValueArrayList actionProperties) {
		}

		@Override
		protected void setFurtherProperties(AbstractAction original) {
		}

		@Override
		public void perform() {
		}
	}

	/** An action gets the Simulation, whose creation reads the database. */
	@BeforeEach
	void needsDatabase() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
	}

	@Test
	void anAbortedAction_isDone_andAborted_butNotInterrupted() {
		TestAction action = new TestAction(ActionMode.eat);
		action.cannotBeCarriedOut();

		assertThat(action.isDone()).isTrue();
		assertThat(action.isAborted()).isTrue();
		assertThat(action.isInterrupted()).isFalse();
	}

	@Test
	void aFinishedAction_isNotAborted() {
		TestAction action = new TestAction(ActionMode.eat);
		action.setDone();

		assertThat(action.isDone()).isTrue();
		assertThat(action.isAborted()).isFalse();
	}

	@Test
	void aFinishedMeal_eatsUp() {
		TestAction meal = new TestAction(ActionMode.eat);
		meal.setDone();

		assertThat(ActionHandler.eatsUp(meal)).isTrue();
	}

	@Test
	void anAbortedMeal_eatsUpNothing() {
		TestAction meal = new TestAction(ActionMode.eat);
		meal.cannotBeCarriedOut();

		assertThat(ActionHandler.eatsUp(meal)).isFalse();
	}

	// 2026-12-21: an aborted action with time left was taken for running when the next action came, performed once
	// more and marked as interrupted
	@Test
	void anAbortedAction_withTimeLeft_cannotBeInterrupted() {
		TestAction say = new TestAction(ActionMode.sayScream);
		say.setRemainedDuration(3000);
		say.cannotBeCarriedOut();

		assertThat(ActionHandler.canBeInterrupted(say)).isFalse();
	}

	@Test
	void aStoppedAction_withTimeLeft_cannotBeInterrupted() {
		TestAction walk = new TestAction(ActionMode.walk);
		walk.setRemainedDuration(3000);
		walk.setDone();

		assertThat(ActionHandler.canBeInterrupted(walk)).isFalse();
	}

	@Test
	void aRunningAction_withTimeLeft_canBeInterrupted_withoutTimeLeftNot() {
		TestAction walk = new TestAction(ActionMode.walk);
		walk.setRemainedDuration(3000);
		assertThat(ActionHandler.canBeInterrupted(walk)).isTrue();

		walk.setRemainedDuration(0);
		assertThat(ActionHandler.canBeInterrupted(walk)).isFalse();
	}

	@Test
	void aRunningMeal_andOtherActions_eatUpNothing() {
		assertThat(ActionHandler.eatsUp(new TestAction(ActionMode.eat))).isFalse();

		TestAction drink = new TestAction(ActionMode.drink);
		drink.setDone();
		assertThat(ActionHandler.eatsUp(drink)).isFalse();
	}
}
