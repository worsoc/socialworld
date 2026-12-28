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

import org.socialworld.actions.AbstractAction;

/**
 * The order to carry out a chain (routines stage 2, S2.2, 2026-12-27; routinen_aktionsketten_konzept.md): the chain,
 * the objects of its fixed roles, how important it is and until when it may run. Made in the thread of the
 * ActionCreator, carried out in the thread of the ActionMaster; immutable, so both may read it.
 * <p>
 * An order says nothing about how far it has got; that is known by the runner only.
 */
public final class RoutineOrder {

	private final ActionChain chain;
	private final Map<String, Object> bound;
	private final int priority;
	private final float intensity;
	private final long duration;
	private final long endOfWindow;
	private final int reentry;

	private RoutineOrder(Builder b) {
		this.chain = b.chain;
		this.bound = Collections.unmodifiableMap(new LinkedHashMap<>(b.bound));
		this.priority = b.priority;
		this.intensity = b.intensity;
		this.duration = b.duration;
		this.endOfWindow = b.endOfWindow;
		this.reentry = b.reentryMark == null ? b.chain.getReentry() : b.chain.indexOf(b.reentryMark);
	}

	public static Builder of(ActionChain chain) {
		return new Builder(chain);
	}

	public ActionChain getChain() { return chain; }

	/** @return the object of a fixed role, null if the order does not bind the role */
	public Object getBound(String role) { return bound.get(role); }

	/** @return the priority of the steps, 0..AbstractAction.MAX_ACTION_PRIORITY */
	public int getPriority() { return priority; }

	/** @return the intensity of the steps */
	public float getIntensity() { return intensity; }

	/** @return the ms of a step that lasts DURATION_OF_ORDER, 0 if the chain has none */
	public long getDuration() { return duration; }

	/** @return the time in ms until which the order may run */
	public long getEndOfWindow() { return endOfWindow; }

	public boolean isOver(long nowInMilliseconds) { return nowInMilliseconds > endOfWindow; }

	/** @return the index of the step to go on at after an interruption: the mark of the order, else that of the chain */
	public int getReentry() { return reentry; }

	@Override
	public String toString() {
		return "order " + chain.getName() + " priority " + priority;
	}

	/** Collects the parts of an order and checks that they fit the chain. */
	public static final class Builder {

		private final ActionChain chain;
		private final Map<String, Object> bound = new LinkedHashMap<>();
		private int priority = -1;
		private float intensity = 0;
		private long duration = 0;
		private long endOfWindow = 0;
		private String reentryMark;

		private Builder(ActionChain chain) {
			this.chain = chain;
		}

		/** the object that plays a fixed role */
		public Builder bind(String role, Object object) { bound.put(role, object); return this; }

		public Builder priority(int priority) { this.priority = priority; return this; }

		public Builder intensity(float intensity) { this.intensity = intensity; return this; }

		public Builder duration(long milliseconds) { this.duration = milliseconds; return this; }

		public Builder until(long endOfWindow) { this.endOfWindow = endOfWindow; return this; }

		/** another mark to go on at after an interruption than the chain names */
		public Builder reentry(String mark) { this.reentryMark = mark; return this; }

		/** @throws IllegalArgumentException with all problems if the order does not fit its chain */
		public RoutineOrder build() {
			List<String> problems = problems();
			if (!problems.isEmpty()) {
				throw new IllegalArgumentException("order " + (chain == null ? null : chain.getName()) + ": "
						+ String.join("; ", problems));
			}
			return new RoutineOrder(this);
		}

		private List<String> problems() {
			List<String> problems = new ArrayList<>();
			if (chain == null) {
				problems.add("no chain");
				return problems;
			}
			for (ChainRole role : chain.getRoles().values()) {
				if (role.binding() == ChainRole.Binding.fixed && bound.get(role.name()) == null) {
					problems.add("role " + role.name() + " has no object");
				}
			}
			for (Map.Entry<String, Object> binding : bound.entrySet()) {
				ChainRole role = chain.getRole(binding.getKey());
				if (role == null) problems.add("unknown role " + binding.getKey());
				else if (role.binding() != ChainRole.Binding.fixed) problems.add("role " + role.name() + " is bound at the step");
				else if (binding.getValue() != null && !role.kind().isInstance(binding.getValue())) {
					problems.add("role " + role.name() + " needs a " + role.kind().getSimpleName());
				}
			}
			if (priority < 0 || priority > AbstractAction.MAX_ACTION_PRIORITY) problems.add("priority " + priority + " is out of range");
			if (!(intensity > 0)) problems.add("no intensity");
			if (duration < 0) problems.add("negative duration");
			if (duration == 0 && needsDuration(chain)) problems.add("a step lasts as long as the order says, but it says nothing");
			if (endOfWindow <= 0) problems.add("no end of the window");
			if (reentryMark != null && (chain.indexOf(reentryMark) < 0 || chain.indexOf(reentryMark) >= chain.size())) {
				problems.add("re-entry at unknown mark " + reentryMark);
			}
			return problems;
		}

		private static boolean needsDuration(ActionChain chain) {
			for (int i = 0; i < chain.size(); i++) {
				ChainStep step = chain.getStep(i);
				if (step.getDuration() == ChainStep.DURATION_OF_ORDER) return true;
				if (step.getBlock() != null && needsDuration(step.getBlock())) return true;
			}
			return false;
		}
	}
}
