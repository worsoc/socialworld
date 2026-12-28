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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.ChainRole.Binding;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.EverydayChains;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.core.EventType;
import org.socialworld.objects.Human;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.eatable.meat.Sausage;
import org.socialworld.objects.concrete.tools.Hammer;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;
import org.socialworld.objects.properties.IEatable;

/** From the proposal of a rule to the order of a routine (routines stage 2, S2.5, 2026-12-27). */
public class RoutineCreatorTest {

	private static final long NOW = 1_000_000;

	/** a chain that needs the food from its order and a duration */
	private static final ActionChain FETCH = ActionChain.named("Fetch").role(EverydayChains.FOOD, Binding.fixed, IEatable.class)
			.budget(9, 60_000).add(ChainStep.action(ActionMode.takeItem).thing(EverydayChains.FOOD)).build();
	private static final ActionChain MEAL = ActionChain.named("Meal").budget(9, 60_000)
			.add(ChainStep.action(ActionMode.eat).lasting(ChainStep.DURATION_OF_ORDER)).build();

	private static ActionChain chains(RoutineOccasion occasion, SimulationObject actor) {
		return occasion == RoutineOccasion.hunger ? MEAL : FETCH;
	}

	private final RoutineCreator creator = new RoutineCreator(RoutineCreatorTest::chains, (being, chain) -> true, (being, chain) -> false);

	private static ActionProposal own(ActionMode mode, SimulationObject actor, SimulationObject inMouth) {
		return new ActionProposal(mode, 40, 30f, 1_080_000, actor, inMouth, true, false, null, null);
	}

	private static ActionProposal seen(ActionMode mode, SimulationObject actor, SimulationObject causer) {
		return new ActionProposal(mode, 55, 23f, 5000, actor, null, false, false, EventType.percipientExistsDistance5000, causer);
	}

	/** an ostrich that eats fruit, no meat */
	private static Ostrich fruitEater() {
		return new Ostrich() {
			@Override
			public DietSet getDietSet() {
				Map<FoodKind, Integer> shares = new EnumMap<>(FoodKind.class);
				shares.put(FoodKind.fruit, 100);
				return new DietSet(shares);
			}
		};
	}

	@Test
	void hungerWithAnEmptyMouth_becomesAnOrder_withTheValuesOfTheRule() {
		RoutineCreator.Answer answer = creator.answer(own(ActionMode.eat, fruitEater(), NoSimulationObject.getObjectNothing()), NOW);

		assertThat(answer.takesOver()).isTrue();
		RoutineOrder order = answer.order();
		assertThat(order.getChain()).isSameAs(MEAL);
		assertThat(order.getPriority()).isEqualTo(40);
		assertThat(order.getIntensity()).isEqualTo(30f);
		assertThat(order.getDuration()).isEqualTo(1_080_000);
		assertThat(order.getEndOfWindow()).isEqualTo(NOW + RoutineOccasion.hunger.getWindow());
	}

	@Test
	void foodInTheMouth_andEveryOtherOwnProposal_stayASingleAction() {
		assertThat(creator.answer(own(ActionMode.eat, fruitEater(), new Apple()), NOW)).isSameAs(RoutineCreator.NOT_MINE);
		assertThat(creator.answer(own(ActionMode.sleep, fruitEater(), null), NOW)).isSameAs(RoutineCreator.NOT_MINE);
		assertThat(creator.answer(own(ActionMode.drink, fruitEater(), null), NOW)).isSameAs(RoutineCreator.NOT_MINE);
	}

	@Test
	void foodInSight_becomesAnOrder_thatBringsTheFoodAlong() {
		Apple apple = new Apple();
		for (ActionMode mode : new ActionMode[] {ActionMode.walk, ActionMode.takeItem}) {
			RoutineCreator.Answer answer = creator.answer(seen(mode, fruitEater(), apple), NOW);
			assertThat(answer.order().getChain()).isSameAs(FETCH);
			assertThat(answer.order().getBound(EverydayChains.FOOD)).isSameAs(apple);
			assertThat(answer.order().getPriority()).isEqualTo(55);
		}
	}

	@Test
	void otherReactionsToASight_stayASingleAction() {
		assertThat(creator.answer(seen(ActionMode.walk, fruitEater(), new Sausage()), NOW)).isSameAs(RoutineCreator.NOT_MINE);
		assertThat(creator.answer(seen(ActionMode.walk, fruitEater(), new Human()), NOW)).isSameAs(RoutineCreator.NOT_MINE);
		assertThat(creator.answer(seen(ActionMode.look, fruitEater(), new Apple()), NOW)).isSameAs(RoutineCreator.NOT_MINE);
		assertThat(creator.answer(seen(ActionMode.walk, fruitEater(), null), NOW)).isSameAs(RoutineCreator.NOT_MINE);
	}

	@Test
	void whoIsAtTheRoutineAlready_getsNoSecondOrder_andNoSingleActionEither() {
		RoutineCreator busy = new RoutineCreator(RoutineCreatorTest::chains, (being, chain) -> false, (being, chain) -> false);
		assertThat(busy.answer(own(ActionMode.eat, fruitEater(), null), NOW)).isSameAs(RoutineCreator.NOT_NOW);
		assertThat(busy.answer(seen(ActionMode.takeItem, fruitEater(), new Apple()), NOW)).isSameAs(RoutineCreator.NOT_NOW);
	}

	@Test
	void whileAMealIsUnderWay_noSingleEatingBesideIt_butAfterIt() {
		ActionProposal foodInTheMouth = own(ActionMode.eat, fruitEater(), new Apple());
		RoutineCreator atTheMeal = new RoutineCreator(RoutineCreatorTest::chains, (being, chain) -> false, (being, chain) -> chain == MEAL);
		assertThat(atTheMeal.answer(foodInTheMouth, NOW)).isSameAs(RoutineCreator.NOT_NOW);
		assertThat(atTheMeal.answer(own(ActionMode.drink, fruitEater(), null), NOW)).isSameAs(RoutineCreator.NOT_MINE);

		// a meal that failed a moment ago takes no order, but is not under way: the food in the mouth is eaten
		RoutineCreator paused = new RoutineCreator(RoutineCreatorTest::chains, (being, chain) -> false, (being, chain) -> false);
		assertThat(paused.answer(foodInTheMouth, NOW)).isSameAs(RoutineCreator.NOT_MINE);
		// who takes with the mouth has no chain for a meal
		RoutineCreator noChain = new RoutineCreator((occasion, being) -> null, (being, chain) -> true, (being, chain) -> true);
		assertThat(noChain.answer(foodInTheMouth, NOW)).isSameAs(RoutineCreator.NOT_MINE);
	}

	@Test
	void anOccasionWithoutAChain_leavesTheProposalAsItIs() {
		List<RoutineOccasion> asked = new ArrayList<>();
		RoutineCreator none = new RoutineCreator((occasion, being) -> { asked.add(occasion); return null; }, (being, chain) -> true, (being, chain) -> false);
		assertThat(none.answer(own(ActionMode.eat, fruitEater(), null), NOW)).isSameAs(RoutineCreator.NOT_MINE);
		assertThat(none.answer(seen(ActionMode.walk, fruitEater(), new Apple()), NOW)).isSameAs(RoutineCreator.NOT_MINE);
		assertThat(asked).containsExactly(RoutineOccasion.hunger, RoutineOccasion.foodSeen);
	}

	@Test
	void noIntensity_becomesTheSmallest_andAChainThatDoesNotFit_leavesTheProposal() {
		ActionProposal weak = new ActionProposal(ActionMode.takeItem, 57, 0f, 1000, fruitEater(), null, false, false,
				EventType.percipientExistsDistance1000, new Apple());
		assertThat(creator.answer(weak, NOW).order().getIntensity()).isEqualTo(1f);

		// hunger brings no food along, the chain wants one
		RoutineCreator wrong = new RoutineCreator((occasion, being) -> FETCH, (being, chain) -> true, (being, chain) -> false);
		assertThat(wrong.answer(own(ActionMode.eat, fruitEater(), null), NOW)).isSameAs(RoutineCreator.NOT_MINE);
	}

	@Test
	void hungerWithoutFood_makesNoRoutine() {
		ActionProposal nothingToEat = new ActionProposal(ActionMode.eat, 40, 30f, 1_080_000, fruitEater(), null, false, false, null, null);
		assertThat(creator.answer(nothingToEat, NOW)).isSameAs(RoutineCreator.NOT_MINE);
	}

	@Test
	void theChains_forHandsAndForTheMouth() {
		assertThat(RoutineChains.chainFor(RoutineOccasion.hunger, new Human())).isSameAs(EverydayChains.MEAL);
		assertThat(RoutineChains.chainFor(RoutineOccasion.hunger, new Ostrich())).isNull();
		assertThat(RoutineChains.chainFor(RoutineOccasion.foodSeen, new Human())).isSameAs(EverydayChains.FETCH_FOOD_BY_HAND);
		assertThat(RoutineChains.chainFor(RoutineOccasion.foodSeen, new Ostrich())).isSameAs(EverydayChains.FETCH_FOOD_BY_MOUTH);
	}

	@Test
	void whoHoldsFood_fetchesNone_andDoesNotWalkThereEither() {
		ActionProposal served = new ActionProposal(ActionMode.walk, 55, 23f, 5000, fruitEater(), null, false, true,
				EventType.percipientExistsDistance5000, new Apple());
		assertThat(creator.answer(served, NOW)).isSameAs(RoutineCreator.NOT_NOW);
	}

	@Test
	void holdingFood_isFoodInMouthOrHand_notWhatTheBeingDoesNotEat() {
		assertThat(holds(new Human(), InventoryPlace.leftHand, new Apple())).isTrue();
		assertThat(holds(new Human(), InventoryPlace.mouth, new Apple())).isTrue();
		assertThat(holds(new Human(), InventoryPlace.belt1, new Apple())).isFalse();
		assertThat(holds(new Human(), InventoryPlace.rightHand, new Hammer())).isFalse();
		assertThat(holds(fruitEater(), InventoryPlace.mouth, new Sausage())).isFalse();	// no food for it: it lets it fall
		assertThat(holds(fruitEater(), InventoryPlace.mouth, new Apple())).isTrue();
		assertThat(holds(fruitEater(), InventoryPlace.back, null)).isFalse();
	}

	private static boolean holds(SimulationObject being, InventoryPlace place, SimulationObject thing) {
		return ActionProposal.holdsFood(being, asked -> asked == place && thing != null ? thing : NoSimulationObject.getObjectNothing());
	}
}
