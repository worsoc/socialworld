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

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.actions.routine.ChainRole;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.RoutineOrder;

/**
 * Carries out the chains of one being, one step after the other (routines stage 2, S2.3, 2026-12-27;
 * routinen_aktionsketten_konzept.md). It knows chains only, not what they are about. Every call of run hands over at
 * most one action; jumps, conditions and calls take no time.
 * <p>
 * A step whose action has ended has succeeded if its condition holds. The effect comes with an event from another
 * thread, so the runner waits up to SETTLE_MILLIS for it before it takes the step for failed.
 * <p>
 * A step that is interrupted goes on by itself (action list). The chain goes on at its re-entry if the step got lost
 * (it never came to start) or if a more important order pushed the chain aside. One order runs, one may wait beside it.
 */
final class RoutineRunner {

	/** so long the effect of an action may take after its end */
	static final long SETTLE_MILLIS = 3000;
	/** within this time the action of a step has to start */
	static final long START_WINDOW_MILLIS = 100_000;
	/** so long after a failure no new order of the same chain is taken (F4) */
	static final long PAUSE_AFTER_FAILURE_MILLIS = 60_000;

	/** where the run is in one chain; a called chain gets a level of its own */
	private static final class Level {
		final ActionChain chain;
		final int[] jumps;
		int index = 0;
		int failures = 0;
		int repeated = 0;

		Level(ActionChain chain) {
			this.chain = chain;
			this.jumps = new int[chain.size()];
		}

		void goTo(int index) {
			this.index = index;
			this.failures = 0;
			this.repeated = 0;
		}
	}

	/** an order on its way */
	private static final class Run {
		final RoutineOrder order;
		final Deque<Level> levels = new ArrayDeque<>();
		final Map<String, Object> bound = new HashMap<>();
		int stepsLeft;
		long deadline;		// while it runs
		long timeLeft;		// while it waits
		boolean stepStarted = false;
		long endedAt = -1;
		long blockedSince = -1;

		Run(RoutineOrder order, long now) {
			this.order = order;
			ActionChain chain = order.getChain();
			this.stepsLeft = chain.getMaxSteps();
			this.deadline = now + chain.getMaxDuration();
			this.levels.push(new Level(chain));
			for (ChainRole role : chain.getRoles().values()) {
				Object object = order.getBound(role.name());
				if (object != null) this.bound.put(role.name(), object);
			}
		}

		void stepIsOver() {
			this.stepStarted = false;
			this.endedAt = -1;
			this.blockedSince = -1;
		}

		/** back to the re-entry of the order; the counted jumps stay, so the loops keep their maximum */
		void reenter() {
			while (this.levels.size() > 1) this.levels.pop();
			this.levels.peek().goTo(this.order.getReentry());
			stepIsOver();
		}

		String place() {
			Level level = this.levels.peek();
			if (level == null) return this.order.getChain().getName();
			return level.chain.getName() + "." + level.chain.markAt(Math.min(level.index, level.chain.size() - 1));
		}
	}

	private final RoutineWorld world;
	private Run active;
	private Run aside;
	// read by the ActionCreator thread
	private volatile Set<String> underWay = Set.of();
	/** per chain the time until which no new order of it is taken; read by the ActionCreator thread */
	private final Map<String, Long> pausedUntil = new ConcurrentHashMap<>(4);
	private long lastRun = 0;

	RoutineRunner(RoutineWorld world) {
		this.world = world;
	}

	/** @return whether an order runs or was pushed aside; may be asked from any thread */
	boolean isBusy() {
		return !this.underWay.isEmpty();
	}

	/** @return whether an order of the chain waits, runs or was pushed aside; may be asked from any thread */
	boolean isAt(String chain) {
		return this.underWay.contains(chain);
	}

	/**
	 * Whether an order of the chain would make sense now (S2.5): it is not under way (running or pushed aside) and did
	 * not fail a moment ago. May be asked from any thread.
	 */
	boolean takes(String chain, long now) {
		if (this.underWay.contains(chain)) return false;
		Long until = this.pausedUntil.get(chain);
		return until == null || now >= until;
	}

	/** Looks after the step that runs and hands over the next one if it is time. */
	void run(long now) {
		RoutineOrder waiting = this.world.waitingOrder();
		if (this.active == null && this.aside == null && waiting == null) return;
		this.lastRun = now;
		// before the order is taken, so that it is never seen as gone
		this.underWay = namesOf(this.active, this.aside, waiting);
		chooseOrder(now);
		if (this.active != null && (!this.active.stepStarted || stepIsJudged(now))) goOn(now);
		this.underWay = namesOf(this.active, this.aside, null);
	}

	private static Set<String> namesOf(Run active, Run aside, RoutineOrder waiting) {
		if (active == null && aside == null && waiting == null) return Set.of();
		Set<String> names = new HashSet<>();
		if (active != null) names.add(active.order.getChain().getName());
		if (aside != null) names.add(aside.order.getChain().getName());
		if (waiting != null) names.add(waiting.getChain().getName());
		return names;
	}

	/** gives up all orders, for the case of an error */
	void giveUp() {
		if (this.active != null && this.active.stepStarted) this.world.leaveStep();
		if (this.active != null) {
			pause(this.active.order);
			this.world.ended(this.active.order, RoutineWorld.End.failed, this.active.place());
		}
		if (this.aside != null) this.world.ended(this.aside.order, RoutineWorld.End.dropped, this.aside.place());
		this.active = null;
		this.aside = null;
		this.underWay = Set.of();
	}

	private void pause(RoutineOrder order) {
		this.pausedUntil.put(order.getChain().getName(), this.lastRun + PAUSE_AFTER_FAILURE_MILLIS);
	}

	private void chooseOrder(long now) {
		RoutineOrder waiting = this.world.waitingOrder();
		if (this.active == null) {
			if (this.aside != null && (waiting == null || this.aside.order.getPriority() >= waiting.getPriority())) {
				this.active = this.aside;
				this.aside = null;
				this.active.deadline = now + this.active.timeLeft;
				return;
			}
			begin(now);
		}
		else if (waiting != null && waiting.getPriority() > this.active.order.getPriority()) {
			if (this.active.stepStarted) this.world.leaveStep();
			if (this.aside != null) this.world.ended(this.aside.order, RoutineWorld.End.dropped, this.aside.place());
			this.active.timeLeft = this.active.deadline - now;
			this.active.reenter();
			this.aside = this.active;
			this.world.displaced(this.aside.order);
			this.active = null;
			begin(now);
		}
	}

	private void begin(long now) {
		RoutineOrder order = this.world.takeOrder();
		if (order != null) this.active = new Run(order, now);
	}

	/** @return whether it is known how the step went, so that the chain can go on */
	private boolean stepIsJudged(long now) {
		Run run = this.active;
		switch (this.world.stateOfStep()) {
		case pending:
			return false;
		case lost:
			run.reenter();
			return true;
		case aborted:
			run.stepIsOver();
			failed();
			return true;
		default:
			ChainCondition condition = currentStep().getCondition();
			if (condition != null && !holds(condition)) {
				if (run.endedAt < 0) run.endedAt = now;
				if (now - run.endedAt < SETTLE_MILLIS) return false;
				run.stepIsOver();
				failed();
				return true;
			}
			run.stepIsOver();
			succeeded();
			return true;
		}
	}

	/** goes through the chain until an action is handed over or the order has ended */
	private void goOn(long now) {
		while (this.active != null) {
			Level level = this.active.levels.peek();
			if (level.index >= level.chain.size()) {
				chainIsThrough();
				continue;
			}
			ChainStep step = level.chain.getStep(level.index);
			switch (step.getKind()) {
			case jump:
				jump(level, step);
				break;
			case call:
				call(step.getBlock());
				break;
			default:
				if (startAction(step, now)) return;
			}
		}
	}

	/** the end of a chain: of the order, or of a called one, whose success the calling step may check */
	private void chainIsThrough() {
		this.active.levels.pop();
		if (this.active.levels.isEmpty()) {
			end(RoutineWorld.End.done);
			return;
		}
		ChainCondition condition = currentStep().getCondition();
		if (condition == null || holds(condition)) succeeded();
		else failed();
	}

	private void jump(Level level, ChainStep step) {
		if (step.getCondition() != null && !holds(step.getCondition())) level.goTo(level.index + 1);
		else if (step.getMaxJumps() > 0 && level.jumps[level.index] >= step.getMaxJumps()) failedForGood();
		else {
			level.jumps[level.index]++;
			level.goTo(level.chain.indexOf(step.getJumpTo()));
		}
	}

	private void call(ActionChain block) {
		ActionChain caller = this.active.levels.peek().chain;
		for (String role : block.getRoles().keySet()) {
			// a role of its own starts anew with every call
			if (caller.getRole(role) == null) this.active.bound.remove(role);
		}
		this.active.levels.push(new Level(block));
	}

	/** @return true if there is nothing more to do now */
	private boolean startAction(ChainStep step, long now) {
		Run run = this.active;
		if (run.stepsLeft <= 0 || now > run.deadline || run.order.isOver(now)) {
			end(RoutineWorld.End.over);
			return true;
		}
		Object thing = objectOf(step.getThing(), step);
		Object target = objectOf(step.getTarget(), step);
		if ((step.getThing() != null && thing == null) || (step.getTarget() != null && target == null)) {
			failedForGood();	// what is not there now is not there a moment later either
			return false;
		}
		switch (this.world.start(step, thing, target, run.order, now)) {
		case accepted:
			run.stepsLeft--;
			run.stepStarted = true;
			run.endedAt = -1;
			run.blockedSince = -1;
			return true;
		case blocked:
			if (run.blockedSince < 0) run.blockedSince = now;
			else if (now - run.blockedSince > START_WINDOW_MILLIS) run.reenter();
			return true;
		default:
			failedForGood();
			return false;
		}
	}

	private Object objectOf(String roleName, ChainStep step) {
		if (roleName == null) return null;
		Object object = this.active.bound.get(roleName);
		if (object == null) {
			object = this.world.find(currentRole(roleName), step);
			if (object != null) this.active.bound.put(roleName, object);
		}
		return object;
	}

	private boolean holds(ChainCondition condition) {
		Object object = condition.role() == null ? null : this.active.bound.get(condition.role());
		boolean answer = condition.test() == ChainCondition.Test.isBound ? object != null
				: this.world.holds(condition.test(), condition.role() == null ? null : currentRole(condition.role()), object);
		return answer != condition.negated();
	}

	private ChainStep currentStep() {
		Level level = this.active.levels.peek();
		return level.chain.getStep(level.index);
	}

	private ChainRole currentRole(String name) {
		return this.active.levels.peek().chain.getRole(name);
	}

	private void succeeded() {
		Level level = this.active.levels.peek();
		level.failures = 0;
		level.repeated++;
		if (level.repeated >= currentStep().getRepeat()) level.goTo(level.index + 1);
	}

	/** once more, if the step has attempts left */
	private void failed() {
		Level level = this.active.levels.peek();
		level.failures++;
		if (level.failures >= currentStep().getAttempts()) failedForGood();
	}

	private void failedForGood() {
		Level level = this.active.levels.peek();
		ChainStep step = currentStep();
		switch (step.getOnFailure()) {
		case skip:
			level.goTo(level.index + 1);
			break;
		case jump:
			level.goTo(level.chain.indexOf(step.getFailureMark()));
			break;
		default:
			if (this.active.levels.size() == 1) end(RoutineWorld.End.failed);
			else {
				this.active.levels.pop();
				failed();	// the step that called the chain
			}
		}
	}

	private void end(RoutineWorld.End how) {
		Run ended = this.active;
		this.active = null;
		if (how != RoutineWorld.End.done) pause(ended.order);
		this.world.ended(ended.order, how, ended.place());
	}
}
