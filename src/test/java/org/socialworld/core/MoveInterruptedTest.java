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

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.socialworld.SocialWorld;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.actions.move.ActionMove;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.Human;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.visualize.ISimVisualization;

/**
 * A move that is interrupted or stopped sends no last event that could overtake the stop, and an interrupted one goes on
 * (run of 2026-12-28). The way through doActualAction, with a human, its own handler and a display that shows nothing.
 */
class MoveInterruptedTest {

	/** keeps its events instead of sending them */
	private static class Walk extends ActionMove {
		private List<EventType> events;

		Walk(ValueArrayList properties) {
			super(properties);
		}

		@Override
		protected void addEvent(Event event) {
			if (this.events == null) this.events = new ArrayList<>();
			this.events.add(event.getEventType());
		}

		long moves() {
			return this.events == null ? 0 : this.events.stream().filter(type -> type == EventType.selfMoveWalk).count();
		}
	}

	private static class Look extends AbstractAction {
		Look(ValueArrayList properties) {
			super(properties);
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

	private Object displayBefore;
	private ActionHandler handler;

	private static Field field(Class<?> owner, String name) throws Exception {
		Field field = owner.getDeclaredField(name);
		field.setAccessible(true);
		return field;
	}

	@BeforeEach
	void aHuman() throws Exception {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		Field display = field(SocialWorld.class, "visualizeSimulation");
		this.displayBefore = display.get(null);
		display.set(null, Proxy.newProxyInstance(ISimVisualization.class.getClassLoader(),
				new Class<?>[] {ISimVisualization.class}, (proxy, method, arguments) -> null));

		Human human = new Human();
		new WriteAccessToHumanoid(human, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.position})
				.setPosition(new Position(PropertyName.simobj_position, new Vector(0, 0, 0)));
		this.handler = (ActionHandler) field(SimulationObject.class, "actionHandler").get(human);
	}

	@AfterEach
	void displayAsBefore() throws Exception {
		if (this.handler != null) field(SocialWorld.class, "visualizeSimulation").set(null, this.displayBefore);
	}

	private static ValueArrayList properties(ActionType type, ActionMode mode, int priority, int duration) {
		long now = ActualTime.inMilliseconds();
		ValueArrayList properties = new ValueArrayList();
		properties.add(new Value(Type.actionType, Value.VALUE_BY_NAME_ACTION_TYPE, type));
		properties.add(new Value(Type.actionMode, Value.VALUE_BY_NAME_ACTION_MODE, mode));
		properties.add(new Value(Type.floatingpoint, Value.VALUE_BY_NAME_ACTION_INTENSITY, 100f));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MINTIME, now - 1000));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MAXTIME, now + 60000));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_PRIORITY, priority));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_DURATION, duration));
		if (type == ActionType.move) {
			properties.add(new Value(Type.vector, Value.VALUE_BY_NAME_ACTION_DIRECTION, new Vector(3, 4, 0)));
		}
		return properties;
	}

	private Walk startedWalk(int duration) {
		Walk walk = new Walk(properties(ActionType.move, ActionMode.walk, 50, duration));
		this.handler.insertAction(walk);
		assertThat(second(10)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONISGOINGON);
		assertThat(walk.moves()).isEqualTo(1);
		return walk;
	}

	private int second(int second) {
		return this.handler.doActualAction((byte) second);
	}

	private static String section(ActionMove move) throws Exception {
		return field(ActionMove.class, "directionForSection").get(move).toString();
	}

	@Test
	void anInterruptedWalk_sendsNoLastEvent_andGoesOnInItsDirection_forTheTimeLeft() throws Exception {
		Walk walk = startedWalk(6000);
		String direction = section(walk);
		this.handler.insertAction(new Look(properties(ActionType.examine, ActionMode.look, 80, 2000)));

		assertThat(second(12)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONINTERRUPTED);
		assertThat(walk.moves()).as("no event beside the stop").isEqualTo(1);
		assertThat(walk.isDone()).isFalse();
		assertThat(this.handler.actionsInOrder()).contains(walk);

		assertThat(second(12)).as("the look").isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONISGOINGON);
		assertThat(second(14)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONDONE);
		assertThat(walk.moves()).isEqualTo(1);

		assertThat(second(15)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONISGOINGON);
		assertThat(walk.moves()).as("it goes on at once").isEqualTo(2);
		assertThat(walk.getRemainedDuration()).isEqualTo(4000);
		assertThat(section(walk)).isEqualTo(direction);

		int end = 15;
		while (!walk.isDone() && end < 30) second(++end);
		assertThat(end).as("done when its time is over").isEqualTo(19);
		assertThat(walk.moves()).as("one a second: 15, 16, 17, 18").isEqualTo(5);
		assertThat(this.handler.actionsInOrder()).isEmpty();
	}

	@Test
	void aWalkStoppedFromOutside_sendsNoLastEvent_andDoesNotGoOn() {
		Walk walk = startedWalk(6000);
		assertThat(this.handler.requestStop()).isTrue();

		assertThat(second(11)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONDONE);
		assertThat(second(12)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_NOACTION);
		assertThat(walk.moves()).isEqualTo(1);
	}

	@Test
	void aWalkWhoseTimeRanOut_becauseSecondsWereSkipped_sendsNoLastEvent() {
		Walk walk = startedWalk(3000);

		assertThat(second(15)).isEqualTo(ActionHandler.ACTIONHANDLER_RETURN_ACTIONDONE);
		assertThat(walk.moves()).isEqualTo(1);
	}

	@Test
	void onlyMoves_areLeftOut() {
		Look look = new Look(properties(ActionType.examine, ActionMode.look, 80, 2000));
		assertThat(ActionHandler.isMoveOver(look, 1000, true)).isFalse();
		assertThat(ActionHandler.isMoveOver(look, 5000, false)).isFalse();
	}
}
