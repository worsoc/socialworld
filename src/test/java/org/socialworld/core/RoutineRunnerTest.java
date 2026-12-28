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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.actions.routine.ChainRole;
import org.socialworld.actions.routine.ChainRole.Binding;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.RoutineOrder;

/**
 * The runner of routines (routines stage 2, S2.3, 2026-12-27) with made up chains, a made up world and given time: no
 * simulation, no database. The objects are strings.
 */
public class RoutineRunnerTest {

	/** a world that writes down what the runner does; a step is over when the test says so */
	private static class TestWorld implements RoutineWorld {
		final List<String> log = new ArrayList<>();
		final Map<String, Object> things = new HashMap<>();
		RoutineOrder waiting;
		StepState state = StepState.pending;
		Start answer = Start.accepted;
		BooleanSupplier handFree = () -> false;

		public RoutineOrder waitingOrder() { return waiting; }

		public RoutineOrder takeOrder() {
			RoutineOrder taken = waiting;
			waiting = null;
			return taken;
		}

		public boolean holds(ChainCondition.Test test, ChainRole role, Object object) { return handFree.getAsBoolean(); }

		public Object find(ChainRole role, ChainStep step) { return things.get(role.name()); }

		public Start start(ChainStep step, Object thing, Object target, RoutineOrder order, long now) {
			if (answer == Start.accepted) {
				log.add(step.getMode() + (thing == null ? "" : " " + thing) + (target == null ? "" : " -> " + target));
				state = StepState.pending;
			}
			return answer;
		}

		public StepState stateOfStep() { return state; }

		public void leaveStep() { log.add("left"); }

		public void ended(RoutineOrder order, End how, String at) { log.add(how + " " + at); }
	}

	private static final ChainCondition HAND_FREE = ChainCondition.of(ChainCondition.Test.handFree);

	private final TestWorld world = new TestWorld();
	private final RoutineRunner runner = new RoutineRunner(world);
	private long now = 1_000_000;

	private static ActionChain.Builder chain(String name) {
		return ActionChain.named(name).budget(50, 600_000);
	}

	private static ChainStep.Builder look() { return ChainStep.action(ActionMode.look); }
	private static ChainStep.Builder smell() { return ChainStep.action(ActionMode.smell); }
	private static ChainStep.Builder walk() { return ChainStep.action(ActionMode.walk); }

	private RoutineOrder.Builder order(ActionChain.Builder chain) {
		return RoutineOrder.of(chain.build()).priority(40).intensity(50).until(now + 1_000_000);
	}

	private void begin(ActionChain.Builder chain) {
		world.waiting = order(chain).build();
		second();
	}

	private void second() {
		now += 1000;
		runner.run(now);
	}

	/** the action of the step ends that way, a second later the runner looks */
	private void stepIs(RoutineWorld.StepState state) {
		world.state = state;
		second();
	}

	private void stepsAreDone(int number) {
		for (int i = 0; i < number; i++) stepIs(RoutineWorld.StepState.done);
	}

	@Test
	void theStepsFollowInOrder_eachAfterTheEndOfTheOneBefore() {
		begin(chain("C").add(look()).add(smell()));
		second();
		assertThat(world.log).containsExactly("look");
		assertThat(runner.isBusy()).isTrue();

		stepsAreDone(1);
		assertThat(world.log).containsExactly("look", "smell");
		stepsAreDone(1);
		assertThat(world.log).containsExactly("look", "smell", "done C");
		assertThat(runner.isBusy()).isFalse();
	}

	@Test
	void withoutAnOrder_nothingHappens() {
		second();
		assertThat(world.log).isEmpty();
		assertThat(runner.isBusy()).isFalse();
	}

	@Test
	void aJump_isTakenIfItsConditionHolds() {
		ActionChain.Builder chain = chain("C").add(ChainStep.jump("B").when(HAND_FREE)).add(look()).mark("B").add(smell());
		begin(chain);
		assertThat(world.log).containsExactly("look");

		world.log.clear();
		stepsAreDone(2);
		world.handFree = () -> true;
		world.log.clear();
		begin(chain);
		assertThat(world.log).containsExactly("smell");
	}

	@Test
	void aLoop_endsAtItsMaximum_andThenTheStepHasFailed() {
		begin(chain("C").mark("A").add(look()).add(ChainStep.jump("A").atMost(2)));
		stepsAreDone(3);
		assertThat(world.log).containsExactly("look", "look", "look", "failed C.A");
	}

	@Test
	void aUsedUpLoop_canGoOnBehindIt() {
		begin(chain("C").mark("A").add(look()).add(ChainStep.jump("A").atMost(1).orSkip()).add(smell()));
		stepsAreDone(3);
		assertThat(world.log).containsExactly("look", "look", "smell", "done C");
	}

	@Test
	void aRepeatedStep_isOneActionEach() {
		begin(chain("C").add(look().repeat(3)).add(smell()));
		stepsAreDone(3);
		assertThat(world.log).containsExactly("look", "look", "look", "smell");
	}

	@Test
	void theEffectOfAStep_mayComeLater_thenItHasSucceeded() {
		begin(chain("C").add(look().succeededIf(HAND_FREE)).add(smell()));
		stepsAreDone(2);
		assertThat(world.log).containsExactly("look");
		world.handFree = () -> true;
		second();
		assertThat(world.log).containsExactly("look", "smell");
	}

	@Test
	void aStepWithoutItsEffect_isTriedAgain_thenTheChainFails() {
		begin(chain("C").mark("M").add(look().succeededIf(HAND_FREE).attempts(2)));
		for (int i = 0; i < 4; i++) stepIs(RoutineWorld.StepState.done);	// 3 s for the effect
		assertThat(world.log).containsExactly("look", "look");
		for (int i = 0; i < 4; i++) stepIs(RoutineWorld.StepState.done);
		assertThat(world.log).containsExactly("look", "look", "failed C.M");
	}

	@Test
	void anAbortedStep_failsAtOnce_andSkipsOrJumpsOnAsItSays() {
		begin(chain("C").add(look().orSkip()).add(smell().orJump("Z")).add(look()).mark("Z").add(walk()));
		stepIs(RoutineWorld.StepState.aborted);
		stepIs(RoutineWorld.StepState.aborted);
		assertThat(world.log).containsExactly("look", "smell", "walk");
	}

	@Test
	void aRoleBoundAtTheStep_isLookedForOnce_andKept() {
		world.things.put("tool", "hammer");
		begin(chain("C").role("tool", Binding.atStep, Object.class).role("work", Binding.atStep, Object.class)
				.add(ChainStep.jump("B").when(ChainCondition.of(ChainCondition.Test.isBound, "tool")))
				.add(look().thing("tool")).mark("B").add(smell().target("tool")));
		world.things.put("tool", "saw");
		stepsAreDone(1);
		assertThat(world.log).containsExactly("look hammer", "smell -> hammer");
	}

	@Test
	void aFixedRole_comesFromTheOrder() {
		world.waiting = order(chain("C").role("place", Binding.fixed, String.class).add(walk().target("place")))
				.bind("place", "smithy").build();
		second();
		assertThat(world.log).containsExactly("walk -> smithy");
	}

	@Test
	void whatIsNotFound_orMakesNoAction_failsWithoutFurtherAttempts() {
		begin(chain("C").role("tool", Binding.atStep, Object.class).add(look().thing("tool").attempts(3)));
		assertThat(world.log).containsExactly("failed C.");

		world.log.clear();
		world.answer = RoutineWorld.Start.impossible;
		begin(chain("D").add(look().attempts(3).orSkip()));
		assertThat(world.log).containsExactly("done D");
	}

	@Test
	void aCalledChain_runsInBetween_andItsFailureIsThatOfTheCall() {
		ActionChain block = chain("Block").mark("B").add(smell()).build();
		begin(chain("C").add(look()).add(ChainStep.call(block).attempts(2)).add(walk()));
		stepsAreDone(2);
		assertThat(world.log).containsExactly("look", "smell", "walk");

		stepsAreDone(1);
		world.log.clear();
		begin(chain("C").mark("M").add(ChainStep.call(block).attempts(2)));
		stepIs(RoutineWorld.StepState.aborted);
		stepIs(RoutineWorld.StepState.aborted);
		assertThat(world.log).containsExactly("smell", "smell", "failed C.M");
	}

	@Test
	void aRoleOfTheCalledChain_startsAnewWithEveryCall() {
		ActionChain block = chain("Block").role("food", Binding.atStep, Object.class).add(look().thing("food")).build();
		world.things.put("food", "apple");
		begin(chain("C").add(ChainStep.call(block).repeat(2)));
		world.things.put("food", "bread");
		stepsAreDone(1);
		assertThat(world.log).containsExactly("look apple", "look bread");
	}

	@Test
	void aLostStep_leadsBackToTheReentry() {
		begin(chain("C").add(look()).mark("R").add(smell()).add(walk()).reentry("R"));
		stepsAreDone(2);
		stepIs(RoutineWorld.StepState.lost);
		assertThat(world.log).containsExactly("look", "smell", "walk", "smell");
	}

	@Test
	void aBlockedStep_waits_andStartsWhenTheWayIsFree() {
		world.answer = RoutineWorld.Start.blocked;
		begin(chain("C").add(look()));
		second();
		assertThat(world.log).isEmpty();
		world.answer = RoutineWorld.Start.accepted;
		second();
		assertThat(world.log).containsExactly("look");
	}

	@Test
	void theBudgetOfSteps_andTheTimeOfTheChain_endIt() {
		begin(ActionChain.named("C").budget(2, 600_000).mark("A").add(look()).add(ChainStep.jump("A").atMost(100)));
		stepsAreDone(2);
		assertThat(world.log).containsExactly("look", "look", "over C.A");

		world.log.clear();
		begin(ActionChain.named("T").budget(100, 1500).add(look()).add(smell()));
		second();
		stepsAreDone(1);
		assertThat(world.log).containsExactly("look", "over T.");
	}

	@Test
	void afterTheWindow_noStepBegins_butTheRunningOneEnds() {
		world.waiting = order(chain("C").add(look()).add(smell())).until(now + 1500).build();
		second();
		second();
		second();
		assertThat(world.log).containsExactly("look");
		stepsAreDone(1);
		assertThat(world.log).containsExactly("look", "over C.");
	}

	@Test
	void aMoreImportantOrder_pushesTheRunningOneAside_whichGoesOnAtItsReentry() {
		begin(chain("Work").add(look()).mark("R").add(smell()).add(walk()).reentry("R"));
		stepsAreDone(2);
		world.waiting = order(chain("Meal").add(look())).priority(60).build();
		second();
		assertThat(world.log).containsExactly("look", "smell", "walk", "left", "look");
		assertThat(runner.isBusy()).isTrue();

		stepsAreDone(1);
		second();
		assertThat(world.log.subList(5, world.log.size())).containsExactly("done Meal", "smell");
	}

	@Test
	void anOrderAsImportant_waitsUntilTheRunningOneHasEnded() {
		begin(chain("A").add(look()));
		world.waiting = order(chain("B").add(smell())).build();
		second();
		assertThat(world.log).containsExactly("look");
		stepsAreDone(1);
		second();
		assertThat(world.log).containsExactly("look", "done A", "smell");
	}

	@Test
	void onlyOneOrderWaitsAside_theLessImportantIsDropped() {
		begin(chain("A").add(look()));
		world.waiting = order(chain("B").add(look())).priority(50).build();
		second();
		world.waiting = order(chain("C").add(look())).priority(60).build();
		second();
		assertThat(world.log).containsExactly("look", "left", "look", "left", "dropped A.", "look");
		stepsAreDone(1);
		second();
		stepsAreDone(1);
		assertThat(world.log.subList(6, world.log.size())).containsExactly("done C", "look", "done B");
	}

	@Test
	void givingUp_endsAllOrders() {
		begin(chain("A").add(look()));
		runner.giveUp();
		assertThat(world.log).containsExactly("look", "left", "failed A.");
		assertThat(runner.isBusy()).isFalse();
	}

	// --- a new order of the same chain (S2.5) ---

	@Test
	void aChainUnderWay_orPushedAside_isNotTakenAgain_anotherIs() {
		begin(chain("A").add(look()));
		assertThat(runner.takes("A", now)).isFalse();
		assertThat(runner.takes("B", now)).isTrue();

		world.waiting = order(chain("B").add(look())).priority(60).build();
		second();
		assertThat(runner.takes("A", now)).isFalse();
		assertThat(runner.takes("B", now)).isFalse();
		assertThat(runner.isAt("A")).isTrue();
		assertThat(runner.isAt("B")).isTrue();

		stepsAreDone(1);
		assertThat(runner.takes("B", now)).isTrue();	// done: at once again
	}

	@Test
	void aFailedChain_isNotTakenForAMinute() {
		begin(chain("A").add(look()));
		stepIs(RoutineWorld.StepState.aborted);
		assertThat(runner.takes("A", now + RoutineRunner.PAUSE_AFTER_FAILURE_MILLIS - 1)).isFalse();
		assertThat(runner.isAt("A")).isFalse();	// it pauses, but is not under way
		assertThat(runner.takes("A", now + RoutineRunner.PAUSE_AFTER_FAILURE_MILLIS)).isTrue();
		assertThat(runner.takes("B", now)).isTrue();
	}
}
