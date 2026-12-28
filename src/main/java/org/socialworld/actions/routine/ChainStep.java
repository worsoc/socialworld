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

/**
 * One step of a chain (routines stage 2, S2.1, 2026-12-27; routinen_aktionsketten_konzept.md). Immutable. A step is
 * one of three kinds:
 * <ul>
 * <li>action: exactly one atomic action, repeated if wanted</li>
 * <li>jump: goes on at a mark, always or if a condition holds; it takes no time</li>
 * <li>call: runs another chain as a building block</li>
 * </ul>
 * An action or a call that does not succeed is tried again up to the number of attempts; after that the reaction to
 * the failure follows. A jump back is a loop and needs a maximum; if that is used up, the step has failed.
 * ActionChain checks whether the steps fit together.
 */
public final class ChainStep {

	public enum Kind { action, jump, call }

	/** what follows if a step has failed for good */
	public enum OnFailure {
		/** the chain ends as failed */
		abort,
		/** the chain goes on with the next step */
		skip,
		/** the chain goes on at a mark further on */
		jump
	}

	/** the duration is that of the order, e.g. how long the rule wants the meal to last */
	public static final long DURATION_OF_ORDER = -1;

	private final Kind kind;
	private final ActionMode mode;
	private final String thing;
	private final String target;
	private final InventoryPlace place;
	private final long duration;
	private final int repeat;
	private final ChainCondition condition;
	private final String jumpTo;
	private final int maxJumps;
	private final ActionChain block;
	private final int attempts;
	private final OnFailure onFailure;
	private final String failureMark;

	private ChainStep(Builder b) {
		this.kind = b.kind;
		this.mode = b.mode;
		this.thing = b.thing;
		this.target = b.target;
		this.place = b.place;
		this.duration = b.duration;
		this.repeat = b.repeat;
		this.condition = b.condition;
		this.jumpTo = b.jumpTo;
		this.maxJumps = b.maxJumps;
		this.block = b.block;
		this.attempts = b.attempts;
		this.onFailure = b.onFailure;
		this.failureMark = b.failureMark;
	}

	/** a step that carries out one atomic action */
	public static Builder action(ActionMode mode) {
		Builder b = new Builder(Kind.action);
		b.mode = mode;
		return b;
	}

	/** a step that goes on at the mark; ActionChain.END ends the chain as done */
	public static Builder jump(String mark) {
		Builder b = new Builder(Kind.jump);
		b.jumpTo = mark;
		return b;
	}

	/** a step that runs another chain; roles of the same name are the same thing in both */
	public static Builder call(ActionChain block) {
		Builder b = new Builder(Kind.call);
		b.block = block;
		return b;
	}

	public Kind getKind() { return kind; }

	/** @return the mode of the action, null for the other kinds */
	public ActionMode getMode() { return mode; }

	/** @return the role of the thing the action is done with, or null */
	public String getThing() { return thing; }

	/** @return the role of what the action is done to, or null */
	public String getTarget() { return target; }

	/** @return the inventory place of the action, noWhere if it is left open */
	public InventoryPlace getPlace() { return place; }

	/** @return how long the action lasts in ms, 0 = once, or DURATION_OF_ORDER */
	public long getDuration() { return duration; }

	/** @return how many times the step is carried out in a row */
	public int getRepeat() { return repeat; }

	/** @return for a jump: when it is taken (null = always); else: how to see that the step succeeded (null = it was carried out) */
	public ChainCondition getCondition() { return condition; }

	/** @return the mark a jump goes to, null for the other kinds */
	public String getJumpTo() { return jumpTo; }

	/** @return how often the jump may be taken in one run of the chain, 0 = no limit given */
	public int getMaxJumps() { return maxJumps; }

	/** @return the called chain, null for the other kinds */
	public ActionChain getBlock() { return block; }

	/** @return how often the step is tried before it has failed for good */
	public int getAttempts() { return attempts; }

	public OnFailure getOnFailure() { return onFailure; }

	/** @return the mark to go on at after a failure, null if there is none */
	public String getFailureMark() { return failureMark; }

	@Override
	public String toString() {
		switch (kind) {
		case action:	return mode + (thing == null ? "" : " " + thing) + (target == null ? "" : " -> " + target);
		case jump:		return "jump " + jumpTo + (condition == null ? "" : " if " + condition);
		default:		return "call " + (block == null ? null : block.getName());
		}
	}

	/** Collects the parts of a step; ActionChain.Builder checks and builds it. */
	public static final class Builder {

		private final Kind kind;
		private ActionMode mode;
		private String thing;
		private String target;
		private InventoryPlace place = InventoryPlace.noWhere;
		private long duration = 0;
		private int repeat = 1;
		private ChainCondition condition;
		private String jumpTo;
		private int maxJumps = 0;
		private ActionChain block;
		private int attempts = 1;
		private OnFailure onFailure = OnFailure.abort;
		private String failureMark;

		private Builder(Kind kind) {
			this.kind = kind;
		}

		public Builder thing(String role) { this.thing = role; return this; }

		public Builder target(String role) { this.target = role; return this; }

		public Builder place(InventoryPlace place) { this.place = place; return this; }

		public Builder lasting(long milliseconds) { this.duration = milliseconds; return this; }

		public Builder repeat(int times) { this.repeat = times; return this; }

		/** for a jump: take it only if the condition holds */
		public Builder when(ChainCondition condition) { this.condition = condition; return this; }

		/** for an action or a call: it succeeded if the condition holds afterwards */
		public Builder succeededIf(ChainCondition condition) { this.condition = condition; return this; }

		/** for a jump: so often at most in one run of the chain */
		public Builder atMost(int times) { this.maxJumps = times; return this; }

		public Builder attempts(int number) { this.attempts = number; return this; }

		public Builder orSkip() { this.onFailure = OnFailure.skip; this.failureMark = null; return this; }

		public Builder orAbort() { this.onFailure = OnFailure.abort; this.failureMark = null; return this; }

		public Builder orJump(String mark) { this.onFailure = OnFailure.jump; this.failureMark = mark; return this; }

		ChainStep build() {
			return new ChainStep(this);
		}
	}
}
