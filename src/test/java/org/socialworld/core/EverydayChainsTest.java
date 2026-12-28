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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.actions.routine.ChainRole;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.EverydayChains;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.calculation.application.InventoryQuestions;
import org.socialworld.objects.Human;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.containers.Satchel;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.tools.Hammer;
import org.socialworld.objects.concrete.tools.Knife;

/**
 * The chains Meal and FetchFood (routines stage 2, S2.6, 2026-12-27), run by the real runner with the real questions
 * about the inventory. The inventory itself is a map here, and the actions do what the InventoryCalculator would do.
 */
public class EverydayChainsTest {

	private class Being implements RoutineWorld {
		final SimulationObject self;
		final Map<InventoryPlace, SimulationObject> places = new EnumMap<>(InventoryPlace.class);
		final Map<SimulationObject, List<SimulationObject>> contents = new HashMap<>();
		final Set<SimulationObject> onTheGround = new HashSet<>();
		final Set<SimulationObject> farAway = new HashSet<>();
		final Set<ActionMode> withoutEffect = new HashSet<>();
		final List<String> log = new ArrayList<>();
		final InventoryQuestions questions;
		RoutineOrder waiting;
		SimulationObject slipsAwayOnce;

		Being(SimulationObject self) {
			this.self = self;
			this.questions = new InventoryQuestions(self, this::on, thing -> contents.getOrDefault(thing, new ArrayList<>()));
		}

		SimulationObject on(InventoryPlace place) {
			return places.getOrDefault(place, NoSimulationObject.getObjectNothing());
		}

		public RoutineOrder waitingOrder() { return waiting; }

		public RoutineOrder takeOrder() {
			RoutineOrder taken = waiting;
			waiting = null;
			return taken;
		}

		public boolean holds(ChainCondition.Test test, ChainRole role, Object object) {
			if (test == ChainCondition.Test.liesFree) return onTheGround.contains(object);
			if (test == ChainCondition.Test.inReach) return object != null && !farAway.contains(object);
			return questions.holds(test, role == null ? null : role.kind(), (SimulationObject) object);
		}

		public Object find(ChainRole role, ChainStep step) {
			return questions.find(role.kind(), step.getMode(), step.getPlace());
		}

		public Start start(ChainStep step, Object thing, Object target, RoutineOrder order, long now) {
			InventoryPlace place = step.getPlace();
			if (place == InventoryPlace.noWhere) place = questions.placeFor(step.getMode(), (SimulationObject) thing);
			if (step.getMode() == ActionMode.setItemToInventory && place == InventoryPlace.noWhere) return Start.impossible;
			log.add(step.getMode() + (thing == null ? "" : " " + thing.getClass().getSimpleName())
					+ (place == InventoryPlace.noWhere ? "" : " " + place));
			if (step.getMode() == ActionMode.takeItem && thing == slipsAwayOnce) {
				slipsAwayOnce = null;
				farAway.add((SimulationObject) thing);
				return Start.accepted;
			}
			if (!withoutEffect.contains(step.getMode())) act(step.getMode(), (SimulationObject) thing, target, place);
			return Start.accepted;
		}

		private void act(ActionMode mode, SimulationObject thing, Object target, InventoryPlace place) {
			switch (mode) {
			case walk:
				farAway.remove(target);
				break;
			case eat:
				places.remove(InventoryPlace.mouth);
				break;
			case dropItem:
				places.remove(place);
				onTheGround.add(thing);
				break;
			case setItemToInventory:
				places.values().remove(thing);
				if (places.containsKey(place)) contents.computeIfAbsent(on(place), c -> new ArrayList<>()).add(thing);
				else places.put(place, thing);
				break;
			default:	// takeItem, getItemFromInventory
				onTheGround.remove(thing);
				places.values().remove(thing);
				contents.values().forEach(inside -> inside.remove(thing));
				places.put(self instanceof Ostrich ? InventoryPlace.mouth
						: places.containsKey(InventoryPlace.rightHand) ? InventoryPlace.leftHand : InventoryPlace.rightHand, thing);
			}
		}

		public StepState stateOfStep() { return StepState.done; }

		public void leaveStep() { }

		public void ended(RoutineOrder order, End how, String at) { log.add(how + " " + at); }
	}

	private List<String> run(Being being, ActionChain chain, SimulationObject food) {
		RoutineRunner runner = new RoutineRunner(being);
		RoutineOrder.Builder order = RoutineOrder.of(chain).priority(40).intensity(30).duration(1_080_000).until(600_000);
		if (food != null) order.bind(EverydayChains.FOOD, food);
		being.waiting = order.build();
		for (long now = 1000; now < 100_000; now += 1000) runner.run(now);
		return being.log;
	}

	private final Being human = new Being(new Human());
	private final Being ostrich = new Being(new Ostrich());
	private final Apple apple = new Apple();
	private final Hammer hammer = new Hammer();

	private void inTheBag(SimulationObject thing) {
		Satchel bag = new Satchel();
		human.places.put(InventoryPlace.bag, bag);
		human.contents.put(bag, new ArrayList<>(List.of(thing)));
	}

	// --- Meal ---

	@Test
	void foodFromTheBag_goesByTheHandIntoTheMouth_andIsEaten() {
		inTheBag(apple);
		assertThat(run(human, EverydayChains.MEAL, null)).containsExactly(
				"getItemFromInventory Apple", "setItemToInventory Apple mouth", "eat", "done Meal");
		assertThat(human.places).doesNotContainValue(apple);
	}

	@Test
	void foodInAHand_orInTheMouth_isTakenFromThere() {
		human.places.put(InventoryPlace.leftHand, apple);
		assertThat(run(human, EverydayChains.MEAL, null)).containsExactly("setItemToInventory Apple mouth", "eat", "done Meal");

		Being other = new Being(new Human());
		other.places.put(InventoryPlace.mouth, apple);
		assertThat(run(other, EverydayChains.MEAL, null)).containsExactly("eat", "done Meal");
	}

	@Test
	void fullHands_storeWhatFits() {
		human.places.put(InventoryPlace.rightHand, hammer);
		human.places.put(InventoryPlace.leftHand, new Knife());	// small, goes to the belt; the hammer would not
		human.places.put(InventoryPlace.belt2, apple);
		assertThat(run(human, EverydayChains.MEAL, null)).containsExactly("setItemToInventory Knife belt1",
				"getItemFromInventory Apple", "setItemToInventory Apple mouth", "eat", "done Meal");
		assertThat(human.on(InventoryPlace.rightHand)).isSameAs(hammer);
	}

	@Test
	void whatFitsNowhere_isPutDown_andTakenAgainBeforeEating() {
		human.places.put(InventoryPlace.rightHand, hammer);
		human.places.put(InventoryPlace.leftHand, new Hammer());
		human.places.put(InventoryPlace.belt1, apple);
		assertThat(run(human, EverydayChains.MEAL, null)).containsExactly("dropItem Hammer rightHand",
				"getItemFromInventory Apple", "setItemToInventory Apple mouth", "takeItem Hammer", "eat", "done Meal");
		assertThat(human.on(InventoryPlace.rightHand)).isSameAs(hammer);
	}

	@Test
	void ifTheFoodCannotBeGot_theHammerIsTakenAgain_andTheMealFails() {
		human.places.put(InventoryPlace.rightHand, hammer);
		human.places.put(InventoryPlace.leftHand, new Hammer());
		human.places.put(InventoryPlace.belt1, apple);
		human.places.put(InventoryPlace.mouth, new Knife());	// what is in the mouth is no food and does not go away
		human.withoutEffect.add(ActionMode.getItemFromInventory);
		human.withoutEffect.add(ActionMode.eat);
		run(human, EverydayChains.MEAL, null);
		assertThat(human.log).startsWith("dropItem Hammer rightHand", "getItemFromInventory Apple",
				"getItemFromInventory Apple", "getItemFromInventory Apple", "takeItem Hammer", "eat");
		assertThat(human.on(InventoryPlace.rightHand)).isSameAs(hammer);
	}

	// --- FetchFood ---

	@Test
	void anAnimal_goesThere_andTakesTheFoodWithTheMouth() {
		ostrich.onTheGround.add(apple);
		ostrich.farAway.add(apple);
		assertThat(run(ostrich, EverydayChains.FETCH_FOOD_BY_MOUTH, apple)).containsExactly("walk", "takeItem Apple", "done FetchFood");
		assertThat(ostrich.on(InventoryPlace.mouth)).isSameAs(apple);
	}

	@Test
	void anAnimal_letsFallWhatItDoesNotEat_beforeItFetchesFood() {
		Being picky = new Being(new Ostrich() {
			@Override
			public org.socialworld.objects.properties.DietSet getDietSet() {
				return new org.socialworld.objects.properties.DietSet(
						java.util.Collections.singletonMap(org.socialworld.objects.properties.FoodKind.fruit, 100));
			}
		});
		SimulationObject sausage = new org.socialworld.objects.concrete.eatable.meat.Sausage();
		picky.places.put(InventoryPlace.mouth, sausage);
		picky.onTheGround.add(apple);
		picky.farAway.add(apple);
		assertThat(run(picky, EverydayChains.FETCH_FOOD_BY_MOUTH, apple)).containsExactly(
				"dropItem Sausage mouth", "walk", "takeItem Apple", "done FetchFood");
		assertThat(picky.on(InventoryPlace.mouth)).isSameAs(apple);
		assertThat(picky.onTheGround).contains(sausage);
	}

	@Test
	void foodInReach_needsNoWalk_aHumanTakesItWithTheHand() {
		human.onTheGround.add(apple);
		assertThat(run(human, EverydayChains.FETCH_FOOD_BY_HAND, apple)).containsExactly("takeItem Apple", "done FetchFood");
		assertThat(human.on(InventoryPlace.rightHand)).isSameAs(apple);
	}

	@Test
	void foodThatIsGone_orFoodInTheHandAlready_endsTheChainAtOnce() {
		assertThat(run(human, EverydayChains.FETCH_FOOD_BY_HAND, apple)).hasSize(1).first().asString().startsWith("done");

		ostrich.onTheGround.add(apple);
		ostrich.places.put(InventoryPlace.mouth, new Apple());
		assertThat(run(ostrich, EverydayChains.FETCH_FOOD_BY_MOUTH, apple)).hasSize(1).first().asString().startsWith("done");
	}

	@Test
	void nothingIsPutDownForFoodInSight_onlyStored() {
		human.onTheGround.add(apple);
		human.places.put(InventoryPlace.rightHand, hammer);
		human.places.put(InventoryPlace.leftHand, new Hammer());
		assertThat(run(human, EverydayChains.FETCH_FOOD_BY_HAND, apple)).containsExactly("failed FetchFood.CLEAR_HAND");

		Being other = new Being(new Human());
		other.onTheGround.add(apple);
		other.places.put(InventoryPlace.rightHand, new Knife());
		other.places.put(InventoryPlace.leftHand, hammer);
		assertThat(run(other, EverydayChains.FETCH_FOOD_BY_HAND, apple)).containsExactly(
				"setItemToInventory Knife belt1", "takeItem Apple", "done FetchFood");
	}

	@Test
	void takingWithoutEffect_isTriedThreeTimes() {
		human.onTheGround.add(apple);
		human.withoutEffect.add(ActionMode.takeItem);
		assertThat(run(human, EverydayChains.FETCH_FOOD_BY_HAND, apple)).containsExactly(
				"takeItem Apple", "takeItem Apple", "takeItem Apple", "failed FetchFood.TAKE");
	}

	@Test
	void whoWasLedAwayBeforeTheGrip_goesThereAgain() {
		ostrich.onTheGround.add(apple);
		ostrich.slipsAwayOnce = apple;
		assertThat(run(ostrich, EverydayChains.FETCH_FOOD_BY_MOUTH, apple)).containsExactly(
				"takeItem Apple", "walk", "takeItem Apple", "done FetchFood");
	}
}
