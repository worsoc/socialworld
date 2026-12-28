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

import org.junit.jupiter.api.Test;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.move.ActionMove;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.EverydayChains;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.StateItem;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.WriteAccessToItem;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.Human;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.eatable.fruits.Apple;

/** The place of the order in the action handler (routines stage 2, S2.2, 2026-12-27). */
public class ActionHandlerRoutineTest {

	private static RoutineOrder order(int priority) {
		return RoutineOrder.of(ActionChain.named("Look").budget(1, 1000).add(ChainStep.action(ActionMode.look)).build())
				.priority(priority).intensity(50).until(5000).build();
	}

	@Test
	void anOrder_waitsUntilItIsTaken_once() {
		ActionHandler handler = new ActionHandler(new Human());
		RoutineOrder order = order(40);

		assertThat(handler.hasRoutine()).isFalse();
		assertThat(handler.offerRoutine(order)).isTrue();
		assertThat(handler.hasRoutine()).isTrue();
		assertThat(handler.takeRoutine()).isSameAs(order);
		assertThat(handler.hasRoutine()).isFalse();
		assertThat(handler.takeRoutine()).isNull();
	}

	@Test
	void aWaitingOrder_givesWayOnlyToAMoreImportantOne() {
		ActionHandler handler = new ActionHandler(new Human());
		RoutineOrder first = order(40);
		RoutineOrder better = order(60);
		handler.offerRoutine(first);

		assertThat(handler.offerRoutine(order(40))).isFalse();
		assertThat(handler.offerRoutine(order(30))).isFalse();
		assertThat(handler.offerRoutine(better)).isTrue();
		assertThat(handler.takeRoutine()).isSameAs(better);
	}

	@Test
	void anOrder_doesNotGoIntoTheActionList() {
		ActionHandler handler = new ActionHandler(new Human());
		handler.offerRoutine(order(40));

		assertThat(handler.actionsInOrder()).isEmpty();
	}

	@Test
	void animalsHaveRoutines_thingsDoNot() {
		assertThat(new ActionHandler(new Husky()).offerRoutine(order(40))).isTrue();
		assertThat(new ActionHandler(new Apple()).offerRoutine(order(40))).isFalse();
		assertThat(new ActionHandler(new Human()).offerRoutine(null)).isFalse();
	}

	// --- the steps as actions of the handler (S2.3); an action gets the Simulation, which reads the database ---

	private static final long NOW = 1_000_000_020_000L;

	private static RoutineOrder twoSteps(int priority) {
		return RoutineOrder.of(ActionChain.named("Two").budget(9, 100_000).add(ChainStep.action(ActionMode.look).lasting(5000))
				.add(ChainStep.action(ActionMode.smell)).build()).priority(priority).intensity(50).until(NOW + 500_000).build();
	}

	@Test
	void aStep_goesIntoTheActionList_onceASecond_withTheValuesOfTheOrder() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		ActionHandler handler = new ActionHandler(new Human());
		handler.offerRoutine(twoSteps(40));

		handler.runRoutine((byte) 1, NOW);
		AbstractAction look = handler.actionsInOrder().get(0);
		assertThat(look.getMode()).isEqualTo(ActionMode.look);
		assertThat(look.getPriority()).isEqualTo(40);
		assertThat(look.getIntensity()).isEqualTo(50f);
		assertThat(look.getDuration()).isEqualTo(5000);
		assertThat(look.getMinStartMillis()).isEqualTo(NOW);
		assertThat(look.getMaxStartMillis()).isEqualTo(NOW + RoutineRunner.START_WINDOW_MILLIS);
		assertThat(handler.hasRoutine()).isTrue();

		look.setDone();
		handler.runRoutine((byte) 1, NOW);
		assertThat(handler.actionsInOrder()).containsExactly(look);
		handler.runRoutine((byte) 2, NOW + 1000);
		assertThat(handler.actionsInOrder()).extracting(AbstractAction::getMode).contains(ActionMode.smell);
	}

	@Test
	void aStepOfAnOrderPushedAside_leavesTheList() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		ActionHandler handler = new ActionHandler(new Human());
		handler.offerRoutine(twoSteps(40));
		handler.runRoutine((byte) 1, NOW);
		AbstractAction look = handler.actionsInOrder().get(0);

		handler.offerRoutine(RoutineOrder.of(ActionChain.named("Walk").budget(1, 1000).add(ChainStep.action(ActionMode.walk)
				.lasting(2000)).build()).priority(60).intensity(50).until(NOW + 500_000).build());
		handler.runRoutine((byte) 2, NOW + 1000);

		assertThat(handler.actionsInOrder()).extracting(AbstractAction::getMode).containsExactly(ActionMode.walk);
		assertThat(look.isDone()).isTrue();
	}

	@Test
	void aMoveWithATarget_goesToItsPlace_withoutAPlaceThereIsNoAction() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		RoutineOrder order = twoSteps(40);
		ChainStep walk = ActionChain.named("Walk").role("place", org.socialworld.actions.routine.ChainRole.Binding.atStep, Object.class)
				.budget(1, 1000).add(ChainStep.action(ActionMode.walk).target("place").lasting(60_000)).build().getStep(0);
		Position place = new Position(PropertyName.simobj_position, new Vector(5000, 700, 20));

		ActionMove move = (ActionMove) RoutineStepAction.create(walk, null, place, order, NOW);
		assertThat(move.getEnd().equals(place)).isTrue();	// a place: a journey
		assertThat(move.getGoal().isObjectNothing()).isTrue();
		assertThat(RoutineStepAction.create(walk, null, "nowhere", order, NOW).isToBeIgnored()).isTrue();
	}

	@Test
	void anOrderOfTheChainUnderWay_isRefused_alsoIfMoreImportant() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		ActionHandler handler = new ActionHandler(new Human());
		handler.offerRoutine(twoSteps(40));
		assertThat(handler.acceptsRoutine(twoSteps(40).getChain())).isTrue();	// it only waits, a more important one may replace it
		handler.runRoutine((byte) 1, NOW);

		assertThat(handler.acceptsRoutine(twoSteps(40).getChain())).isFalse();
		assertThat(handler.offerRoutine(twoSteps(80))).isFalse();
		assertThat(handler.offerRoutine(order(80))).isTrue();
	}

	// --- the real inventory (S2.6) ---

	@Test
	void theMeal_startsWithWhatTheBeingHasInItsHands() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		Human human = new Human();
		HiddenHumanoid hidden = new WriteAccessToHumanoid(human, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory});
		hidden.setInventory(new Inventory(SimulationObject_Type.humanoid));
		Apple apple = new Apple();
		new WriteAccessToItem(apple, new StateItem());
		assertThat(hidden.putToInventory(InventoryPlace.leftHand, apple)).isTrue();

		ActionHandler handler = new ActionHandler(human);
		handler.offerRoutine(RoutineOrder.of(EverydayChains.MEAL).priority(40).intensity(30).duration(1_080_000)
				.until(NOW + 600_000).build());
		assertThat(handler.isAtRoutine(EverydayChains.MEAL)).isTrue();	// it waits
		handler.runRoutine((byte) 1, NOW);
		assertThat(handler.isAtRoutine(EverydayChains.MEAL)).isTrue();	// it runs
		assertThat(handler.isAtRoutine(EverydayChains.FETCH_FOOD_BY_HAND)).isFalse();
		AbstractAction toTheMouth = handler.actionsInOrder().get(0);
		assertThat(toTheMouth.getMode()).isEqualTo(ActionMode.setItemToInventory);

		assertThat(hidden.removeFromInventory(InventoryPlace.leftHand)).isSameAs(apple);
		assertThat(hidden.putToInventory(InventoryPlace.mouth, apple)).isTrue();
		toTheMouth.setDone();
		handler.runRoutine((byte) 2, NOW + 1000);
		assertThat(handler.actionsInOrder()).filteredOn(action -> action.getMode() == ActionMode.eat)
				.extracting(AbstractAction::getDuration).containsExactly(1_080_000L);
	}

	@Test
	void aMoveToAThing_goesStraightThere_andIsNoJourney() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		Apple apple = new Apple();
		Position place = new Position(PropertyName.simobj_position, new Vector(5000, 700, 20));
		new WriteAccessToItem(apple, new StateItem())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.position}).setPosition(place);
		ChainStep walk = ActionChain.named("Walk").role("thing", org.socialworld.actions.routine.ChainRole.Binding.atStep, Apple.class)
				.budget(1, 1000).add(ChainStep.action(ActionMode.walk).target("thing").lasting(60_000)).build().getStep(0);

		ActionMove move = (ActionMove) RoutineStepAction.create(walk, null, apple, twoSteps(40), NOW);
		assertThat(move.getGoal().equals(place)).isTrue();
		assertThat(move.getEnd().isObjectNothing()).isTrue();
	}

	@Test
	void anOrderThatEndsEarly_isReportedWithTheBeingAndTheThing() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		Human human = new Human();
		new WriteAccessToHumanoid(human, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory})
				.setInventory(new Inventory(SimulationObject_Type.humanoid));
		Apple apple = new Apple();
		new WriteAccessToItem(apple, new StateItem());
		ActionHandler handler = new ActionHandler(human);
		handler.offerRoutine(RoutineOrder.of(EverydayChains.FETCH_FOOD_BY_HAND).bind(EverydayChains.FOOD, apple).priority(55)
				.intensity(30).duration(1000).until(NOW - 1).build());	// its window is over

		java.io.PrintStream console = System.out;
		java.io.ByteArrayOutputStream written = new java.io.ByteArrayOutputStream();
		System.setOut(new java.io.PrintStream(written, true));
		try {
			handler.runRoutine((byte) 1, NOW);
		}
		finally {
			System.setOut(console);
		}
		assertThat(written.toString()).contains("ROUTINE_END over FetchFood.", " Human", "food ", " Apple free",
				", rightHand empty, leftHand empty");
		assertThat(handler.hasRoutine()).isFalse();
	}

	@Test
	void aFailedWalk_isReportedWithItsPlaces() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		Human human = new Human();
		HiddenHumanoid hidden = new WriteAccessToHumanoid(human, new StateHumanoid()).getMeHidden(
				new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory, GrantedAccessToProperty.position});
		hidden.setInventory(new Inventory(SimulationObject_Type.humanoid));
		hidden.setPosition(new Position(PropertyName.simobj_position, new Vector(1000, 0, 0)));
		Apple apple = new Apple();
		new WriteAccessToItem(apple, new StateItem()).getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.position})
				.setPosition(new Position(PropertyName.simobj_position, new Vector(4000, 0, 500)));
		ActionHandler handler = new ActionHandler(human);
		// one attempt: the handler, which takes a done action out of the list, does not run here
		ActionChain walk = ActionChain.named("Walk").role("food", org.socialworld.actions.routine.ChainRole.Binding.fixed, Apple.class)
				.budget(1, 60_000).add(ChainStep.action(ActionMode.walk).target("food").lasting(20_000)
						.succeededIf(org.socialworld.actions.routine.ChainCondition.of(
								org.socialworld.actions.routine.ChainCondition.Test.inReach, "food"))).build();
		handler.offerRoutine(RoutineOrder.of(walk).bind("food", apple).priority(55)
				.intensity(30).duration(1000).until(NOW + 600_000).build());

		java.io.PrintStream console = System.out;
		java.io.ByteArrayOutputStream written = new java.io.ByteArrayOutputStream();
		System.setOut(new java.io.PrintStream(written, true));
		try {
			// the walk ends at once and nobody has moved
			for (int second = 1; second <= 20; second++) {
				handler.runRoutine((byte) second, NOW + second * 1000);
				handler.actionsInOrder().forEach(AbstractAction::setDone);
			}
		}
		finally {
			System.setOut(console);
		}
		assertThat(written.toString()).contains("ROUTINE_END failed Walk", "Apple free at 3.00 m, height 0.50 m",
				"being at (1000 0 0), thing at (4000 0 500)", "; from (1000 0 0) to (4000 0 500); done after ");
	}
}
