/*
 * Social World
 * Copyright (C) 2026  Mathias Sikos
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
 *
 * Written with the assistance of Claude (Anthropic), 2026
 */
package org.socialworld.core;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.actions.ActionNothing;
import org.socialworld.actions.handle.ActionEquip;
import org.socialworld.actions.handle.ActionExamine;
import org.socialworld.attributes.Time;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;

/**
 * Starting an action needs a simulation object and the display, so only the state
 * of a new handler is checked here.
 */
public class ActionHandlerTest {

	@Test
	void newHandler_hasNoRunningAction() {
		assertThat(new ActionHandler(null).isActionRunning()).isFalse();
	}

	@Test
	void newHandler_isNotAsleep() {
		// routines stage 1, F3: only a running sleep counts as asleep
		assertThat(new ActionHandler(null).isAsleep()).isFalse();
	}

	@Test
	void newHandler_withoutAnAction_doesNothing() {
		ActionHandler handler = new ActionHandler(null);

		assertThat(handler.doActualAction((byte) 5)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_NOACTION);
		assertThat(handler.isActionRunning()).isFalse();
	}

	@Test
	void newHandler_hasNothingToStop() {
		ActionHandler handler = new ActionHandler(null);

		assertThat(handler.requestStop()).isFalse();
		assertThat(handler.doActualAction((byte) 5)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_NOACTION);
	}

	// --- the order of the list (routines stage 1, S1.2, 2026-12-25) ---

	private static final long NOW = 1_000_000_020_000L - (1_000_000_020_000L % 60_000L) + 20_000L;  // second 20

	/** an action without object: priority, start window from now and duration; the type does not matter here */
	private static AbstractAction action(int priority, long minFromNow, long maxFromNow, int duration) {
		return action(ActionType.examine, ActionMode.look, priority, minFromNow, maxFromNow, duration);
	}

	private static AbstractAction action(ActionType type, ActionMode mode, int priority, long minFromNow, long maxFromNow,
			int duration) {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// making an action reaches the database
		ValueArrayList properties = new ValueArrayList();
		properties.add(new Value(Type.actionType, Value.VALUE_BY_NAME_ACTION_TYPE, type));
		properties.add(new Value(Type.actionMode, Value.VALUE_BY_NAME_ACTION_MODE, mode));
		properties.add(new Value(Type.floatingpoint, Value.VALUE_BY_NAME_ACTION_INTENSITY, 10f));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MINTIME, NOW + minFromNow));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MAXTIME, NOW + maxFromNow));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_PRIORITY, priority));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_DURATION, duration));
		return type == ActionType.equip ? new ActionEquip(properties) : new ActionExamine(properties);
	}

	@Test
	void moreImportant_goesBefore_unlessTheListedIsOverBeforeItMayStart() {
		AbstractAction take = action(57, 1000, 10000, 1000);
		assertThat(ActionHandler.goesBefore(take, action(55, 1000, 10000, 5000), false)).isTrue();
		assertThat(ActionHandler.goesBefore(take, action(40, 10000, 100000, 28800000), true)).isTrue();   // wakes the sleeper
		assertThat(ActionHandler.goesBefore(take, action(55, -9000, -8000, 2000), false)).isFalse();      // over at -6000
	}

	@Test
	void lessImportant_goesBehind_unlessItFitsBeforeOneThatHasNotStarted() {
		AbstractAction walk = action(55, 1000, 10000, 5000);
		assertThat(ActionHandler.goesBefore(walk, action(80, 1000, 10000, 2000), false)).isFalse();
		assertThat(ActionHandler.goesBefore(walk, action(80, 1000, 10000, 2000), true)).isFalse();
		AbstractAction later = action(80, 60000, 70000, 2000);
		assertThat(ActionHandler.goesBefore(walk, later, false)).isTrue();    // 10000 + 5000 < 60000
		assertThat(ActionHandler.goesBefore(walk, later, true)).isFalse();
	}

	@Test
	void asImportant_goesBefore_onlyANotStartedOne_thatIsNotOverBeforeItsLatestStart() {
		AbstractAction walk = action(55, 1000, 10000, 5000);
		assertThat(ActionHandler.goesBefore(walk, action(55, 1000, 10000, 5000), false)).isTrue();
		assertThat(ActionHandler.goesBefore(walk, action(55, 1000, 10000, 5000), true)).isFalse();
		assertThat(ActionHandler.goesBefore(walk, action(55, -9000, -8000, 2000), false)).isFalse();
	}

	@Test
	void insertAction_putsTheLessImportantBehind_theMoreImportantBefore() {
		ActionHandler handler = new ActionHandler(null);
		AbstractAction flee = action(80, 1000, 10000, 2000);
		AbstractAction walk = action(55, 1000, 10000, 5000);
		AbstractAction take = action(57, 1000, 10000, 1000);
		AbstractAction sleep = action(40, 10000, 100000, 28800000);

		handler.insertAction(sleep);
		handler.insertAction(flee);
		handler.insertAction(walk);
		handler.insertAction(take);

		assertThat(handler.actionsInOrder()).containsExactly(flee, take, walk, sleep);
	}

	@Test
	void anActionIntoAnEmptyList_reportsItself() {
		ActionMaster master = ActionMaster.getInstance();
		master.nextSecond(new Time(true, NOW));
		byte second = 20;
		while (master.pollReported(second) != null) { /* empty what other tests left */ }

		ActionHandler handler = new ActionHandler(null);
		handler.insertAction(action(57, 0, 500, 1000));

		assertThat(master.pollReported(second)).isSameAs(handler);
	}

	// --- which action may start (routines stage 1, S1.3, 2026-12-25) ---

	@Test
	void anActionPlannedForLater_doesNotStartBeforeItsEarliestStart() {
		ActionHandler handler = new ActionHandler(null);
		AbstractAction later = action(57, 1000, 10000, 1000);
		handler.insertAction(later);

		assertThat(handler.chooseAction(NOW)).isNull();
		assertThat(handler.chooseAction(NOW + 1000)).isSameAs(later);
	}

	@Test
	void theFirstActionWhoseStartHasCome_isChosen_evenBehindAMoreImportantOne() {
		ActionHandler handler = new ActionHandler(null);
		AbstractAction take = action(57, 5000, 10000, 1000);
		AbstractAction walk = action(55, 0, 10000, 5000);
		handler.insertAction(take);
		handler.insertAction(walk);

		assertThat(handler.actionsInOrder()).containsExactly(take, walk);
		assertThat(handler.chooseAction(NOW)).isSameAs(walk);
		assertThat(handler.chooseAction(NOW + 5000)).isSameAs(take);
	}

	@Test
	void anActionThatMissedItsStartWindow_expires_anInterruptedOneDoesNot() {
		ActionHandler handler = new ActionHandler(null);
		AbstractAction missed = action(55, -9000, -8000, 2000);
		AbstractAction interrupted = action(40, -9000, -8000, 28800000);
		interrupted.interrupt();
		handler.insertAction(missed);
		handler.insertAction(interrupted);

		assertThat(handler.chooseAction(NOW)).isSameAs(interrupted);
		assertThat(handler.actionsInOrder()).containsExactly(interrupted);
		assertThat(handler.getExpiredCount()).isEqualTo(1);
	}

	// --- a further call in the same second (2026-12-26, replaces linkedAction) ---

	@Test
	void inTheSameSecond_onlyTheInterruptingActionMayStart_andOnlyOnce() {
		AbstractAction chase = action(ActionType.move, ActionMode.run, 65, -2000, 1000, 28800000);
		AbstractAction flight = action(ActionType.move, ActionMode.run, 80, 0, 3000, 2000);
		assertThat(ActionHandler.GO_ON).isNotEqualTo(ActionHandler.ACTIONHANDLER_RETURN_NOACTION)
				.isNotEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONYETEXECUTED);
		// nothing ended yet: no action
		assertThat(ActionHandler.sameSecondGate(null, null, flight)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_NOACTION);
		// the chase was just interrupted by the flight: the flight may start
		assertThat(ActionHandler.sameSecondGate(chase, flight, flight)).isEqualTo(ActionHandler.GO_ON);
		// once started, the start is used up (the handler clears it): already executed, out of the continue list
		assertThat(ActionHandler.sameSecondGate(chase, null, flight)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONYETEXECUTED);
		// another action does not get the start of the flight
		assertThat(ActionHandler.sameSecondGate(chase, flight, chase)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONYETEXECUTED);
	}

	// --- a more important one of the same type and mode (2026-12-26) ---

	@Test
	void aMoreImportantActionOfTheSameTypeAndMode_replacesTheWaitingOne_anEqualOrLessImportantIsADuplicate() {
		ActionHandler handler = new ActionHandler(null);
		AbstractAction chase = action(ActionType.move, ActionMode.run, 65, 0, 3000, 2000);
		AbstractAction flight = action(ActionType.move, ActionMode.run, 80, 0, 3000, 2000);
		assertThat(handler.insertOrReplace(chase)).isEqualTo(ActionHandler.INSERTED);
		assertThat(handler.insertOrReplace(flight)).isEqualTo(ActionHandler.REPLACED);
		assertThat(handler.actionsInOrder()).containsExactly(flight);

		assertThat(handler.insertOrReplace(action(ActionType.move, ActionMode.run, 80, 0, 3000, 2000)))
				.isEqualTo(ActionHandler.DUPLICATE);
		assertThat(handler.insertOrReplace(action(ActionType.move, ActionMode.run, 65, 0, 3000, 2000)))
				.isEqualTo(ActionHandler.DUPLICATE);
		assertThat(handler.actionsInOrder()).containsExactly(flight);
	}

	@Test
	void aStartedLessImportantOne_staysBehindTheMoreImportant() {
		ActionHandler handler = new ActionHandler(null);
		AbstractAction chase = action(ActionType.move, ActionMode.run, 65, -2000, 1000, 28800000);
		chase.interrupt();
		handler.insertAction(chase);
		AbstractAction flight = action(ActionType.move, ActionMode.run, 80, 0, 3000, 2000);

		assertThat(handler.insertOrReplace(flight)).isEqualTo(ActionHandler.REPLACED);
		assertThat(handler.actionsInOrder()).containsExactly(flight, chase);
	}

	// --- the same action (routines stage 1, S1.4, 2026-12-25) ---

	@Test
	void findAction_findsAnActionOfTheSameTypeAndMode_notAnother() {
		ActionHandler handler = new ActionHandler(null);
		AbstractAction look = action(ActionType.examine, ActionMode.look, 60, 1000, 10000, 5000);
		handler.insertAction(look);

		AbstractAction otherLook = action(ActionType.examine, ActionMode.look, 50, 2000, 20000, 1000);
		AbstractAction take = action(ActionType.equip, ActionMode.takeItem, 57, 1000, 10000, 1000);
		assertThat(handler.findAction(new SearchActionDescription(otherLook))).isSameAs(look);
		assertThat(handler.findAction(new SearchActionDescription(take))).isSameAs(ActionNothing.getInstance());
	}
}
