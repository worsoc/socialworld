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
package org.socialworld.actions.move;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.Human;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;

/** A move with an end arrives (routines stage 2, S2.4, 2026-12-27; extension E4). */
public class ActionMoveToEndTest {

	private static final int SECOND = ActionMode.walk.getEventIntervalSeconds();

	// --- the calculation, second by second, without a simulation ---

	/** goes straight on, a step a second, and tells after how many it is there; -1 after 100 */
	private static int secondsToArrive(ActionMode mode, float intensity, Vector start, Vector end) {
		float speed = ActionMove.startVelocity(mode, intensity);
		Vector here = new Vector(start);
		for (int second = 0; second < 100; second++) {
			Vector way = new Vector(end.getX() - here.getX(), end.getY() - here.getY(), end.getZ() - here.getZ());
			if (Path.isReached(way, false)) return second;
			Vector direction = ActionMove.directionOnTheWay(way, false);
			float share = ActionMove.brakedVelocity(speed, direction.length(), SECOND) / direction.length();
			here = new Vector(here.getX() + direction.getX() * share, here.getY() + direction.getY() * share, here.getZ());
		}
		return -1;
	}

	@Test
	void everyModeOnTheGround_arrivesFromEveryDistance() {
		for (ActionMode mode : new ActionMode[] {ActionMode.walk, ActionMode.run, ActionMode.sneak}) {
			for (float intensity : new float[] {20, 100, 200}) {
				for (float distance = 0; distance <= 20_000; distance += 130) {
					assertThat(secondsToArrive(mode, intensity, new Vector(0, 0, 0), new Vector(distance * 0.6f, distance * 0.8f, 1500)))
							.as("%s %s %s", mode, intensity, distance).isBetween(0, 81);
				}
			}
		}
	}

	@Test
	void theLastStep_goesNoFartherThanTheEnd() {
		assertThat(ActionMove.velocityUpTo(4000, 1500, 1)).isEqualTo(1500f);
		assertThat(ActionMove.velocityUpTo(4000, 9000, 1)).isEqualTo(4000f);
		assertThat(ActionMove.velocityUpTo(4000, 9000, 0)).isEqualTo(4000f);
	}

	@Test
	void beforeTheGoal_aStepDoneTwice_doesNotGoPastIt() {
		// run of 2026-12-28: 1.2 m before the sausage the step of 1.2 m was done twice, again and again
		for (float speed : new float[] {250, 1400, 4000, 6000}) {
			for (float distance = 1; distance <= 20_000; distance += 130) {
				assertThat(distance - 2 * ActionMove.brakedVelocity(speed, distance, 1)).as("%s %s", speed, distance).isNotNegative();
			}
		}
		assertThat(ActionMove.brakedVelocity(1400, 5000, 1)).isEqualTo(1400f);	// far away at full speed
	}

	@Test
	void onTheGround_theDirectionHasNoHeight_inFlightItHas() {
		assertThat(ActionMove.directionOnTheWay(new Vector(3, 4, 5), false).getZ()).isZero();
		assertThat(ActionMove.directionOnTheWay(new Vector(3, 4, 5), true).getZ()).isEqualTo(5f);
	}

	// --- the action itself, with a human; its state and the Simulation read the database ---

	private static ActionMove move(ActionMode mode, Vector end, Vector direction) {
		return new ActionMove(properties(mode, end, direction));
	}

	private static ValueArrayList properties(ActionMode mode, Vector end, Vector direction) {
		ValueArrayList properties = new ValueArrayList();
		properties.add(new Value(Type.actionType, Value.VALUE_BY_NAME_ACTION_TYPE, ActionType.move));
		properties.add(new Value(Type.actionMode, Value.VALUE_BY_NAME_ACTION_MODE, mode));
		properties.add(new Value(Type.floatingpoint, Value.VALUE_BY_NAME_ACTION_INTENSITY, 100f));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MINTIME, 0L));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MAXTIME, 1000L));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_PRIORITY, 40));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_DURATION, 60000));
		if (end != null) properties.add(new Value(Type.vector, Value.VALUE_BY_NAME_ACTION_MOVE_ENDPOSITION, end));
		if (direction != null) properties.add(new Value(Type.vector, Value.VALUE_BY_NAME_ACTION_DIRECTION, direction));
		return properties;
	}

	private final Human human = new Human();
	private HiddenHumanoid hidden;

	private void humanAt(float x, float y, float z) {
		if (hidden == null) {
			DatabaseAssumptions.assumeDatabaseIsAvailable();
			hidden = new WriteAccessToHumanoid(human, new StateHumanoid())
					.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.all});
		}
		hidden.setPosition(new Position(PropertyName.simobj_position, new Vector(x, y, z)));
	}

	private void perform(ActionMove move) {
		move.setActor(human, hidden);
		move.perform();
	}

	@Test
	void aWalkToAnEnd_goesTowardsIt_turnsAfterAPush_andIsDoneOnArrival() {
		humanAt(0, 0, 0);
		ActionMove walk = move(ActionMode.walk, new Vector(5000, 0, 700), null);

		perform(walk);
		assertThat(walk.isDone()).isFalse();
		assertThat(walk.getSectionLength()).isEqualTo(5000f);
		assertThat(walk.getVelocity()).isEqualTo(1400f);

		humanAt(3000, 1000, 200);	// pushed aside
		perform(walk);
		assertThat(walk.getVelocity()).isBetween(1118f, 1119f);	// half of the way left
		assertThat(walk.isDone()).isFalse();
		assertThat(walk.getSectionLength()).isBetween(2236f, 2237f);

		humanAt(4100, 100, 500);
		perform(walk);
		assertThat(walk.isDone()).isTrue();
		assertThat(walk.isAborted()).isFalse();
	}

	@Test
	void whoIsThereAlready_isDoneAtOnce() {
		humanAt(4500, 0, 0);
		ActionMove walk = move(ActionMode.walk, new Vector(5000, 0, 0), null);
		perform(walk);
		assertThat(walk.isDone()).isTrue();
		assertThat(walk.isAborted()).isFalse();
	}

	@Test
	void aMoveWithADirectionOnly_keepsIt() {
		humanAt(0, 0, 0);
		ActionMove run = move(ActionMode.run, null, new Vector(1, 0, 0));
		perform(run);
		humanAt(4000, 500, 0);
		perform(run);
		assertThat(run.isDone()).isFalse();
		assertThat(run.getSectionLength()).isEqualTo(1f);
		assertThat(run.getVelocity()).isEqualTo(4000f);
	}

	// --- a journey in stages, and going straight to something in sight (2026-12-27) ---

	private static Position at(float x, float y) {
		return new Position(PropertyName.simobj_position, new Vector(x, y, 0));
	}

	@Test
	void aJourney_goesOverTheKnownPoints_oneAfterTheOther() {
		humanAt(0, 0, 0);
		Path known = new Path(PropertyName.pathFromPathFinder, at(0, 0), at(5000, 0));
		known.concat(new Path(PropertyName.pathFromPathFinder, at(5000, 0), at(5000, 9000)));
		known.concat(new Path(PropertyName.pathFromPathFinder, at(5000, 9000), at(20000, 9000)));
		ActionMove journey = new ActionMove(properties(ActionMode.walk, new Vector(20000, 9000, 0), null)) {
			@Override
			Path findWay(Position end) {
				return known;
			}
		};

		perform(journey);
		assertThat(journey.getSectionLength()).isEqualTo(5000f);	// to the first point, not to the end
		humanAt(4500, 0, 0);
		perform(journey);
		assertThat(journey.getSectionLength()).isBetween(9000f, 9020f);	// from there to the second
		humanAt(5000, 7000, 0);
		perform(journey);
		assertThat(journey.getVelocity()).isEqualTo(1400f);	// it does not slow down at a point on the way
		humanAt(5000, 8500, 0);
		perform(journey);
		assertThat(journey.getSectionLength()).isBetween(15000f, 15010f);	// and on to the end
		assertThat(journey.isDone()).isFalse();
		humanAt(19500, 9000, 0);
		perform(journey);
		assertThat(journey.isDone()).isTrue();
		assertThat(known.hasRefToKnownPaths()).isTrue();	// told to the knowledge
	}

	@Test
	void toSomethingInSight_itGoesStraight_withoutAskingForAPath() {
		humanAt(0, 0, 0);
		ValueArrayList properties = properties(ActionMode.walk, null, null);
		properties.add(new Value(Type.vector, Value.VALUE_BY_NAME_ACTION_MOVE_GOALPOSITION, new Vector(3000, 4000, 700)));
		ActionMove walk = new ActionMove(properties) {
			@Override
			Path findWay(Position end) {
				throw new AssertionError("no path is wanted");
			}
		};

		perform(walk);
		assertThat(walk.isDone()).isFalse();
		assertThat(walk.getSectionLength()).isEqualTo(5000f);
		assertThat(walk.getVelocity()).isEqualTo(1400f);
		humanAt(2600, 3500, 0);
		perform(walk);
		assertThat(walk.isDone()).isTrue();
		assertThat(walk.isAborted()).isFalse();
	}
}
