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
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.routine.ChainRole.Binding;

/**
 * The order of a routine (routines stage 2, S2.2, 2026-12-27): it fits its chain or it is not made. The chains here
 * are made up, with strings and numbers as objects: an order knows nothing of things in particular.
 */
public class RoutineOrderTest {

	private static ActionChain chain(long duration) {
		return ActionChain.named("Work").role("place", Binding.fixed, String.class).role("tool", Binding.atStep, Integer.class)
				.budget(10, 60000)
				.mark("GO").add(ChainStep.action(ActionMode.walk).target("place"))
				.mark("WORK").add(ChainStep.action(ActionMode.useItemRightHand).thing("tool").lasting(duration))
				.reentry("WORK").build();
	}

	private static RoutineOrder.Builder order(ActionChain chain) {
		return RoutineOrder.of(chain).priority(40).intensity(50).until(5000);
	}

	@Test
	void anOrder_keepsItsParts() {
		ActionChain chain = chain(ChainStep.DURATION_OF_ORDER);
		RoutineOrder order = order(chain).bind("place", "smithy").duration(2000).build();

		assertThat(order.getChain()).isSameAs(chain);
		assertThat(order.getBound("place")).isEqualTo("smithy");
		assertThat(order.getBound("tool")).isNull();
		assertThat(order.getPriority()).isEqualTo(40);
		assertThat(order.getIntensity()).isEqualTo(50f);
		assertThat(order.getDuration()).isEqualTo(2000);
		assertThat(order.isOver(5000)).isFalse();
		assertThat(order.isOver(5001)).isTrue();
	}

	@Test
	void theReentry_isThatOfTheOrder_elseThatOfTheChain() {
		assertThat(order(chain(0)).bind("place", "x").build().getReentry()).isEqualTo(1);
		assertThat(order(chain(0)).bind("place", "x").reentry("GO").build().getReentry()).isZero();
		refuses(order(chain(0)).bind("place", "x").reentry("X"), "re-entry at unknown mark X");
		refuses(order(chain(0)).bind("place", "x").reentry(ActionChain.END), "re-entry at unknown mark END");
	}

	@Test
	void theFixedRoles_andOnlyThey_areBound_withTheRightKind() {
		refuses(order(chain(0)), "role place has no object");
		refuses(order(chain(0)).bind("place", 7), "role place needs a String");
		refuses(order(chain(0)).bind("place", "x").bind("tool", 7), "role tool is bound at the step");
		refuses(order(chain(0)).bind("place", "x").bind("other", 7), "unknown role other");
	}

	@Test
	void aStepThatLastsAsLongAsTheOrder_needsADuration_alsoInACalledChain() {
		ActionChain inner = ActionChain.named("Inner").budget(1, 1000)
				.add(ChainStep.action(ActionMode.eat).lasting(ChainStep.DURATION_OF_ORDER)).build();
		ActionChain outer = ActionChain.named("Outer").budget(1, 1000).add(ChainStep.call(inner)).build();

		refuses(order(chain(ChainStep.DURATION_OF_ORDER)).bind("place", "x"), "a step lasts as long as the order says");
		refuses(order(outer), "a step lasts as long as the order says");
		assertThat(order(outer).duration(1).build().getDuration()).isEqualTo(1);
	}

	@Test
	void priorityIntensityAndWindow_areNeeded() {
		ActionChain chain = ActionChain.named("C").budget(1, 1000).add(ChainStep.action(ActionMode.look)).build();
		refuses(order(chain).priority(-1), "priority -1 is out of range");
		refuses(order(chain).priority(AbstractAction.MAX_ACTION_PRIORITY + 1), "is out of range");
		refuses(order(chain).intensity(0), "no intensity");
		refuses(order(chain).duration(-1), "negative duration");
		refuses(order(chain).until(0), "no end of the window");
		refuses(RoutineOrder.of(null), "no chain");
	}

	private static void refuses(RoutineOrder.Builder order, String problem) {
		assertThatThrownBy(order::build).isInstanceOf(IllegalArgumentException.class).hasMessageContaining(problem);
	}
}
