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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.actions.handle.InventoryPlace;

/**
 * The description of a chain of actions (routines stage 2, S2.1, 2026-12-27; routinen_aktionsketten_konzept.md):
 * steps in order, with roles instead of concrete objects and with marks to jump to. Immutable, so that all beings and
 * threads share one description; where a being is in the chain is known by its runner only.
 * <p>
 * Building checks that the chain fits together and that it ends: a jump goes forward or has a maximum, the way on
 * after a failure goes forward, a called chain exists before the one that calls it (so no chain calls itself). In
 * addition every chain has a budget of steps and time.
 */
public final class ActionChain {

	/** the mark behind the last step: the chain is done; no step can have it */
	public static final String END = "END";

	private final String name;
	private final List<ChainStep> steps;
	private final Map<String, Integer> marks;
	private final Map<String, ChainRole> roles;
	private final int reentry;
	private final int maxSteps;
	private final long maxDuration;

	private ActionChain(Builder b, List<ChainStep> steps) {
		this.name = b.name;
		this.steps = Collections.unmodifiableList(steps);
		this.marks = Collections.unmodifiableMap(new LinkedHashMap<>(b.marks));
		this.roles = Collections.unmodifiableMap(new LinkedHashMap<>(b.roles));
		this.reentry = b.reentryMark == null ? 0 : b.marks.get(b.reentryMark);
		this.maxSteps = b.maxSteps;
		this.maxDuration = b.maxDuration;
	}

	public static Builder named(String name) {
		return new Builder(name);
	}

	public String getName() { return name; }

	/** @return the number of steps; as an index it means the end */
	public int size() { return steps.size(); }

	public ChainStep getStep(int index) { return steps.get(index); }

	/** @return the index of the first step after the mark, size() for END, -1 for an unknown mark */
	public int indexOf(String mark) {
		if (END.equals(mark)) return steps.size();
		return marks.getOrDefault(mark, -1);
	}

	/** @return the last mark at or before the step, for messages; "" if there is none */
	public String markAt(int index) {
		String found = "";
		int at = -1;
		for (Map.Entry<String, Integer> mark : marks.entrySet()) {
			if (mark.getValue() <= index && mark.getValue() > at) {
				found = mark.getKey();
				at = mark.getValue();
			}
		}
		return found;
	}

	/** @return the role, null if the chain has none of that name */
	public ChainRole getRole(String role) { return roles.get(role); }

	/** @return the roles by name, unmodifiable */
	public Map<String, ChainRole> getRoles() { return roles; }

	/** @return the index of the step the chain goes on at after an interruption, 0 (the start) if none is named */
	public int getReentry() { return reentry; }

	/** @return how many actions one run of the chain may take at most, those of called chains included */
	public int getMaxSteps() { return maxSteps; }

	/** @return how many ms one run of the chain may take at most */
	public long getMaxDuration() { return maxDuration; }

	@Override
	public String toString() {
		return name + " (" + steps.size() + " steps)";
	}

	/** Collects roles, marks and steps in order and checks them. */
	public static final class Builder {

		private final String name;
		private final List<ChainStep.Builder> steps = new ArrayList<>();
		private final Map<String, Integer> marks = new LinkedHashMap<>();
		private final Map<String, ChainRole> roles = new LinkedHashMap<>();
		private final List<String> doubles = new ArrayList<>();
		private String reentryMark;
		private int maxSteps;
		private long maxDuration;

		private Builder(String name) {
			this.name = name;
		}

		public Builder role(String role, ChainRole.Binding binding, Class<?> kind) {
			if (roles.put(role, new ChainRole(role, binding, kind)) != null) doubles.add("role " + role + " is there twice");
			return this;
		}

		/** names the step that is added next */
		public Builder mark(String mark) {
			if (marks.putIfAbsent(mark, steps.size()) != null) doubles.add("mark " + mark + " is there twice");
			return this;
		}

		public Builder add(ChainStep.Builder step) {
			steps.add(step);
			return this;
		}

		/** where the chain goes on after an interruption; without it at the start */
		public Builder reentry(String mark) {
			this.reentryMark = mark;
			return this;
		}

		/** what one run may take at most: number of actions and ms */
		public Builder budget(int maxSteps, long maxDuration) {
			this.maxSteps = maxSteps;
			this.maxDuration = maxDuration;
			return this;
		}

		/** @throws IllegalArgumentException with all problems if the chain does not fit together */
		public ActionChain build() {
			List<ChainStep> built = new ArrayList<>();
			for (ChainStep.Builder step : steps) built.add(step.build());
			List<String> problems = check(built);
			if (!problems.isEmpty()) {
				throw new IllegalArgumentException("chain " + name + ": " + String.join("; ", problems));
			}
			return new ActionChain(this, built);
		}

		/** @return what does not fit, empty if the chain is right; for the check of a catalog */
		public List<String> problems() {
			List<ChainStep> built = new ArrayList<>();
			for (ChainStep.Builder step : steps) built.add(step.build());
			return check(built);
		}

		private List<String> check(List<ChainStep> built) {
			List<String> problems = new ArrayList<>(doubles);
			if (name == null || name.isBlank()) problems.add("no name");
			if (built.isEmpty()) problems.add("no steps");
			if (maxSteps < 1 || maxDuration < 1) problems.add("no budget of steps and time");
			for (Map.Entry<String, Integer> mark : marks.entrySet()) {
				if (mark.getKey() == null || mark.getKey().isBlank()) problems.add("a mark without a name");
				else if (END.equals(mark.getKey())) problems.add("mark END is reserved");
				else if (mark.getValue() >= built.size()) problems.add("no step after mark " + mark.getKey());
			}
			if (reentryMark != null && !marks.containsKey(reentryMark)) problems.add("re-entry at unknown mark " + reentryMark);
			for (int i = 0; i < built.size(); i++) checkStep(i, built.get(i), problems);
			return problems;
		}

		private void checkStep(int index, ChainStep step, List<String> problems) {
			String at = "step " + (index + 1) + " (" + step + "): ";

			if (step.getCondition() != null) checkRole(step.getCondition().role(), at, problems);

			if (step.getKind() == ChainStep.Kind.jump) {
				checkJump(index, step, at, problems);
				if (step.getAttempts() != 1 || step.getRepeat() != 1) problems.add(at + "a jump has no attempts and no repeat");
			}
			else {
				if (step.getAttempts() < 1) problems.add(at + "needs at least one attempt");
				if (step.getRepeat() < 1) problems.add(at + "needs to be carried out at least once");
				if (step.getMaxJumps() != 0) problems.add(at + "only a jump has a maximum of jumps");
			}

			if (step.getOnFailure() == ChainStep.OnFailure.jump) {
				int to = indexOf(step.getFailureMark());
				if (to < 0) problems.add(at + "unknown mark " + step.getFailureMark());
				else if (to <= index) problems.add(at + "after a failure it goes back to " + step.getFailureMark());
			}

			if (step.getKind() == ChainStep.Kind.action) checkAction(step, at, problems);
			else if (step.getThing() != null || step.getTarget() != null || step.getPlace() != InventoryPlace.noWhere
					|| step.getDuration() != 0) {
				problems.add(at + "only an action has thing, target, place and duration");
			}
			if (step.getKind() == ChainStep.Kind.call) checkCall(step, at, problems);
		}

		private void checkJump(int index, ChainStep step, String at, List<String> problems) {
			int to = indexOf(step.getJumpTo());
			if (to < 0) problems.add(at + "unknown mark " + step.getJumpTo());
			else if (to <= index && step.getMaxJumps() < 1) problems.add(at + "jumps back without a maximum");
			if (step.getMaxJumps() < 0) problems.add(at + "negative maximum");
		}

		private void checkAction(ChainStep step, String at, List<String> problems) {
			ActionMode mode = step.getMode();
			if (mode == null || mode == ActionMode.ignore) problems.add(at + "no action mode");
			else if (step.getPlace() != InventoryPlace.noWhere && mode.getActionType() != ActionType.equip) {
				problems.add(at + "only equip actions have an inventory place");
			}
			if (step.getPlace() == null) problems.add(at + "no place is noWhere, not null");
			if (step.getDuration() < 0 && step.getDuration() != ChainStep.DURATION_OF_ORDER) problems.add(at + "negative duration");
			checkRole(step.getThing(), at, problems);
			checkRole(step.getTarget(), at, problems);
		}

		/** the roles of the called chain are those of the caller with the same name */
		private void checkCall(ChainStep step, String at, List<String> problems) {
			if (step.getBlock() == null) {
				problems.add(at + "no chain to call");
				return;
			}
			for (ChainRole inner : step.getBlock().getRoles().values()) {
				ChainRole outer = roles.get(inner.name());
				if (outer == null) {
					if (inner.binding() == ChainRole.Binding.fixed) problems.add(at + "role " + inner.name() + " is not given");
				}
				else if (!inner.kind().isAssignableFrom(outer.kind())) {
					problems.add(at + "role " + inner.name() + " is no " + inner.kind().getSimpleName());
				}
			}
		}

		private void checkRole(String role, String at, List<String> problems) {
			if (role != null && !roles.containsKey(role)) problems.add(at + "unknown role " + role);
		}

		private int indexOf(String mark) {
			if (END.equals(mark)) return steps.size();
			return marks.getOrDefault(mark, -1);
		}
	}
}
