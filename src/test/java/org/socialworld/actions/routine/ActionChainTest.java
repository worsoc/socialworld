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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ChainRole.Binding;
import org.socialworld.objects.Item;
import org.socialworld.objects.properties.IEatable;

/**
 * The description of a chain (routines stage 2, S2.1, 2026-12-27): order, marks, roles, and that building refuses a
 * chain that does not fit together or might not end.
 */
public class ActionChainTest {

	private static final String FOOD = "food";

	private static ActionChain.Builder chain() {
		return ActionChain.named("Test").role(FOOD, Binding.atStep, IEatable.class).budget(20, 60000);
	}

	private static ChainStep.Builder eat() {
		return ChainStep.action(ActionMode.eat).lasting(ChainStep.DURATION_OF_ORDER);
	}

	private static ChainCondition inMouth() {
		return ChainCondition.of(ChainCondition.Test.inMouth, FOOD);
	}

	/** the shape of B10: jump over what is done already, fetch, put into the mouth, eat */
	private static ActionChain meal() {
		return chain()
				.mark("START").add(ChainStep.jump("EAT").when(inMouth()))
				.mark("FETCH").add(ChainStep.action(ActionMode.getItemFromInventory).thing(FOOD).attempts(3)
						.succeededIf(ChainCondition.of(ChainCondition.Test.inHand, FOOD)))
				.mark("MOUTH").add(ChainStep.action(ActionMode.setItemToInventory).thing(FOOD).place(InventoryPlace.mouth)
						.attempts(3).succeededIf(inMouth()))
				.mark("EAT").add(eat())
				.reentry("START").build();
	}

	@Test
	void aChain_keepsStepsMarksRolesAndBudget() {
		ActionChain meal = meal();

		assertThat(meal.size()).isEqualTo(4);
		assertThat(meal.indexOf("START")).isZero();
		assertThat(meal.indexOf("EAT")).isEqualTo(3);
		assertThat(meal.indexOf(ActionChain.END)).isEqualTo(4);
		assertThat(meal.indexOf("unknown")).isEqualTo(-1);
		assertThat(meal.markAt(2)).isEqualTo("MOUTH");
		assertThat(meal.getRole(FOOD).kind()).isEqualTo(IEatable.class);
		assertThat(meal.getMaxSteps()).isEqualTo(20);
		assertThat(meal.getMaxDuration()).isEqualTo(60000);

		ChainStep mouth = meal.getStep(2);
		assertThat(mouth.getKind()).isEqualTo(ChainStep.Kind.action);
		assertThat(mouth.getMode()).isEqualTo(ActionMode.setItemToInventory);
		assertThat(mouth.getThing()).isEqualTo(FOOD);
		assertThat(mouth.getPlace()).isEqualTo(InventoryPlace.mouth);
		assertThat(mouth.getAttempts()).isEqualTo(3);
		assertThat(mouth.getCondition()).isEqualTo(inMouth());
		assertThat(mouth.getOnFailure()).isEqualTo(ChainStep.OnFailure.abort);
	}

	@Test
	void aBuiltChain_doesNotChangeWithItsBuilder() {
		ActionChain.Builder builder = chain();
		ChainStep.Builder step = eat();
		ActionChain built = builder.mark("A").add(step).build();

		step.attempts(9);
		builder.mark("B").add(eat());

		assertThat(built.size()).isEqualTo(1);
		assertThat(built.getStep(0).getAttempts()).isEqualTo(1);
		assertThat(built.indexOf("B")).isEqualTo(-1);
		assertThatThrownBy(() -> built.getRoles().clear()).isInstanceOf(UnsupportedOperationException.class);
	}

	@Test
	void theReentry_isTheNamedMark_elseTheStart() {
		assertThat(chain().add(eat()).mark("B").add(eat()).reentry("B").build().getReentry()).isEqualTo(1);
		assertThat(chain().add(eat()).mark("B").add(eat()).build().getReentry()).isZero();
		assertThat(chain().add(eat()).reentry("X").problems()).containsExactly("re-entry at unknown mark X");
	}

	@Test
	void aJumpBack_needsAMaximum() {
		assertThat(chain().mark("A").add(eat()).add(ChainStep.jump("A")).problems())
				.containsExactly("step 2 (jump A): jumps back without a maximum");
		assertThat(chain().add(eat()).mark("A").add(ChainStep.jump("A").when(inMouth())).problems())
				.singleElement().asString().contains("jumps back without a maximum");
		assertThat(chain().mark("A").add(eat()).add(ChainStep.jump("A").atMost(400)).problems()).isEmpty();
	}

	@Test
	void aJumpForward_orToTheEnd_needsNone() {
		assertThat(chain().add(ChainStep.jump("B")).add(eat()).mark("B").add(ChainStep.jump(ActionChain.END)).problems()).isEmpty();
	}

	@Test
	void theWayAfterAFailure_goesForward() {
		assertThat(chain().add(eat().orJump("B")).mark("B").add(eat().orSkip()).problems()).isEmpty();
		assertThat(chain().mark("A").add(eat().orJump("A")).problems()).containsExactly("step 1 (eat): after a failure it goes back to A");
		assertThat(chain().add(eat().orJump("X")).problems()).containsExactly("step 1 (eat): unknown mark X");
	}

	@Test
	void marks_areUniqueAndNameAStep() {
		assertThat(chain().mark("A").add(eat()).mark("A").add(eat()).problems()).containsExactly("mark A is there twice");
		assertThat(chain().add(eat()).mark("A").problems()).containsExactly("no step after mark A");
		assertThat(chain().mark(ActionChain.END).add(eat()).problems()).containsExactly("mark END is reserved");
		assertThat(chain().add(ChainStep.jump("X")).problems()).containsExactly("step 1 (jump X): unknown mark X");
	}

	@Test
	void roles_haveToBeKnown() {
		assertThat(chain().add(ChainStep.action(ActionMode.takeItem).thing("hammer")).problems())
				.containsExactly("step 1 (takeItem hammer): unknown role hammer");
		assertThat(chain().add(ChainStep.action(ActionMode.useItemRightHand).target("anvil")).problems()).hasSize(1);
		assertThat(chain().add(eat().succeededIf(ChainCondition.of(ChainCondition.Test.inHand, "hammer"))).problems()).hasSize(1);
	}

	@Test
	void anAction_needsAModeAndFittingParts() {
		assertThat(chain().add(ChainStep.action(null)).problems()).hasSize(1);
		assertThat(chain().add(ChainStep.action(ActionMode.ignore)).problems()).hasSize(1);
		assertThat(chain().add(eat().place(InventoryPlace.mouth)).problems()).hasSize(1);
		assertThat(chain().add(eat().lasting(-5)).problems()).hasSize(1);
		assertThat(chain().add(eat().attempts(0)).problems()).hasSize(1);
		assertThat(chain().add(eat().repeat(0)).problems()).hasSize(1);
	}

	@Test
	void aCall_givesTheFixedRolesOfTheBlock() {
		ActionChain block = ActionChain.named("Block").role(FOOD, Binding.fixed, IEatable.class)
				.budget(5, 1000).add(eat()).build();

		assertThat(chain().add(ChainStep.call(block)).problems()).isEmpty();
		assertThat(ActionChain.named("Caller").budget(5, 1000).add(ChainStep.call(block)).problems())
				.containsExactly("step 1 (call Block): role food is not given");
		assertThat(ActionChain.named("Caller").role(FOOD, Binding.fixed, Item.class).budget(5, 1000)
				.add(ChainStep.call(block)).problems()).containsExactly("step 1 (call Block): role food is no IEatable");
		assertThat(chain().add(ChainStep.call(null)).problems()).hasSize(1);
	}

	@Test
	void aBlockWithARoleOfItsOwn_canBeCalledWithoutIt() {
		assertThat(ActionChain.named("Caller").budget(5, 1000).add(ChainStep.call(meal())).problems()).isEmpty();
	}

	@Test
	void aChain_needsNameStepsAndBudget() {
		assertThat(ActionChain.named("").problems()).containsExactly("no name", "no steps", "no budget of steps and time");
	}

	@Test
	void building_refusesWithAllProblems() {
		assertThatThrownBy(() -> chain().add(ChainStep.jump("X")).mark("A").build())
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("chain Test").hasMessageContaining("unknown mark X").hasMessageContaining("no step after mark A");
	}

	@Test
	void aCondition_takesARoleOnlyIfItsTestAsksForOne() {
		assertThat(ChainCondition.of(ChainCondition.Test.handFree).not().negated()).isTrue();
		assertThat(inMouth().not()).hasToString("not inMouth(food)");
		assertThatThrownBy(() -> ChainCondition.of(ChainCondition.Test.inMouth)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> ChainCondition.of(ChainCondition.Test.handFree, FOOD)).isInstanceOf(IllegalArgumentException.class);
	}
}
