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
package org.socialworld.actions.routine;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ChainCondition.Test;
import org.socialworld.actions.routine.ChainRole.Binding;
import org.socialworld.objects.properties.ICarryable;
import org.socialworld.objects.properties.IEatable;

/**
 * The chains of everyday life (routines stage 2, S2.6, 2026-12-27; routinen_stufe2_bauplan.md 3.5): what is the same
 * for all beings. Whether and how eagerly a being does it is said by its rules. The trades come as a catalog (stage 4).
 */
public final class EverydayChains {

	/** the role of what is eaten or fetched */
	public static final String FOOD = "food";
	/** the role of what has to leave the hand */
	public static final String HELD = "held";
	/** the role of any food the being has already */
	public static final String OWN = "own";

	/** how long taking, storing and dropping last, as in the rule for food in sight */
	private static final long GRIP = 1000;
	/** at most; the walk ends when it arrives */
	private static final long WALK = 20_000;

	private EverydayChains() {
	}

	/**
	 * The meal (B10) of a being with hands: food from the own inventory into the mouth, then eating. Hands that are
	 * full are made free: what they hold is stored, else put down and taken again before eating, also if the food
	 * could not be got.
	 */
	public static final ActionChain MEAL = ActionChain.named("Meal")
			.role(FOOD, Binding.atStep, IEatable.class).role(HELD, Binding.atStep, ICarryable.class)
			.budget(20, 600_000)
			.mark("START")
			.add(ChainStep.jump("EAT").when(ChainCondition.of(Test.inMouth, FOOD)))
			.add(ChainStep.jump("TO_MOUTH").when(ChainCondition.of(Test.inHand, FOOD)))
			.add(ChainStep.jump("GET").when(ChainCondition.of(Test.handFree)))
			.mark("CLEAR_HAND")
			.add(store().orSkip())
			.add(ChainStep.jump("GET").when(ChainCondition.of(Test.handFree)))
			.add(ChainStep.action(ActionMode.dropItem).thing(HELD).lasting(GRIP).succeededIf(ChainCondition.of(Test.handFree)))
			.mark("GET")
			.add(ChainStep.action(ActionMode.getItemFromInventory).thing(FOOD).lasting(GRIP)
					.succeededIf(ChainCondition.of(Test.inHand, FOOD)).attempts(3).orJump("TAKE_AGAIN"))
			.mark("TO_MOUTH")
			.add(ChainStep.action(ActionMode.setItemToInventory).thing(FOOD).place(InventoryPlace.mouth).lasting(GRIP)
					.succeededIf(ChainCondition.of(Test.inMouth, FOOD)).attempts(3).orJump("TAKE_AGAIN"))
			.mark("TAKE_AGAIN")
			.add(ChainStep.jump("EAT").when(ChainCondition.of(Test.liesFree, HELD).not()))
			.add(ChainStep.action(ActionMode.takeItem).thing(HELD).lasting(GRIP)
					.succeededIf(ChainCondition.of(Test.inHand, HELD)).orSkip())
			.mark("EAT")
			.add(ChainStep.action(ActionMode.eat).lasting(ChainStep.DURATION_OF_ORDER)
					.succeededIf(ChainCondition.of(Test.inMouth, FOOD).not()))
			.build();

	/** fetching food that was seen, for a being that takes with the hands */
	public static final ActionChain FETCH_FOOD_BY_HAND = fetchFood(true);

	/** fetching food that was seen, for a being that takes with the mouth */
	public static final ActionChain FETCH_FOOD_BY_MOUTH = fetchFood(false);

	/**
	 * To the food and take it. It ends there: when to eat is said by the hunger rule, which also knows how long.
	 * After a failed grip it looks anew and goes there again, twice at most: other actions may have led it away.
	 * Whoever holds food already fetches none. Full hands are only stored, nothing is put down for it.
	 * An animal lets fall what it has in the mouth and does not eat (2026-12-28), it has no other place for it.
	 */
	private static ActionChain fetchFood(boolean byHand) {
		ActionChain.Builder chain = ActionChain.named("FetchFood")
				.role(FOOD, Binding.fixed, IEatable.class).role(OWN, Binding.atStep, IEatable.class)
				.budget(12, 120_000)
				.mark("START")
				.add(ChainStep.jump(ActionChain.END).when(ChainCondition.of(Test.held, OWN)))
				.add(ChainStep.jump(ActionChain.END).when(ChainCondition.of(Test.liesFree, FOOD).not()));
		chain.role(HELD, Binding.atStep, ICarryable.class).add(ChainStep.jump("GO").when(ChainCondition.of(Test.handFree)));
		if (byHand) chain.mark("CLEAR_HAND").add(store());
		else chain.mark("CLEAR_MOUTH").add(ChainStep.action(ActionMode.dropItem).thing(HELD).lasting(GRIP)
				.succeededIf(ChainCondition.of(Test.handFree)));
		return chain.mark("GO")
				.add(ChainStep.jump("TAKE").when(ChainCondition.of(Test.inReach, FOOD)))
				.add(ChainStep.action(ActionMode.walk).target(FOOD).lasting(WALK)
						.succeededIf(ChainCondition.of(Test.inReach, FOOD)).attempts(2))
				.add(ChainStep.jump(ActionChain.END).when(ChainCondition.of(Test.liesFree, FOOD).not()))
				.mark("TAKE")
				.add(ChainStep.action(ActionMode.takeItem).thing(FOOD).lasting(GRIP)
						.succeededIf(ChainCondition.of(Test.held, FOOD)).orSkip())
				.add(ChainStep.jump(ActionChain.END).when(ChainCondition.of(Test.held, FOOD)))
				.add(ChainStep.jump(ActionChain.END).when(ChainCondition.of(Test.liesFree, FOOD).not()))
				.add(ChainStep.jump("GO").atMost(2))
				.build();
	}

	/** what is in a hand goes where it fits: the place is left open */
	private static ChainStep.Builder store() {
		return ChainStep.action(ActionMode.setItemToInventory).thing(HELD).lasting(GRIP)
				.succeededIf(ChainCondition.of(Test.handFree));
	}
}
