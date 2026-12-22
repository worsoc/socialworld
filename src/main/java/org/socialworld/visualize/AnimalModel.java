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
package org.socialworld.visualize;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.Attribute;
import org.socialworld.attributes.AttributeArray;

/**
 * The state of the animal window, free of Swing (animal plan B4b). Like VisualModel, but by object ID instead of
 * the field 1..100: only the animals registered by addAnimal are kept, reports for other IDs are ignored.
 * Besides the action and the attributes it counts the aborted actions (abort = technical reason, the action
 * cannot be carried out), per mode and over the last minute.
 * The threads of the simulation write into it, the display reads copies by snapshot().
 */
public class AnimalModel {

	static final long ABORT_WINDOW_MILLIS = 60000;

	static final class AnimalState {
		final int objID;
		final String kind;
		// the part a field of the grid shows, the same as for a human
		final VisualModel.ObjectState action;
		// the last ended action was aborted
		boolean aborted;
		int abortCount;
		final Map<ActionMode, Integer> abortsByMode = new EnumMap<>(ActionMode.class);

		private AnimalState(int objID, String kind, VisualModel.ObjectState action) {
			this.objID = objID;
			this.kind = kind;
			this.action = action;
		}

		private AnimalState copy() {
			AnimalState copy = new AnimalState(objID, kind, copyOf(action));
			copy.aborted = aborted;
			copy.abortCount = abortCount;
			copy.abortsByMode.putAll(abortsByMode);
			return copy;
		}

		int abortsOf(ActionMode mode) {
			return abortsByMode.getOrDefault(mode, 0);
		}
	}

	static final class Snapshot {
		// by object ID
		private final Map<Integer, AnimalState> animals;
		// the kinds in the order of their smallest object ID, each with its animals by object ID
		private final Map<String, List<AnimalState>> byKind;
		final int abortsInLastMinute;

		private Snapshot(Map<Integer, AnimalState> animals, int abortsInLastMinute) {
			this.animals = animals;
			this.abortsInLastMinute = abortsInLastMinute;
			Map<String, List<AnimalState>> grouped = new LinkedHashMap<>();
			for (AnimalState state : animals.values()) {
				grouped.computeIfAbsent(state.kind, kind -> new ArrayList<>()).add(state);
			}
			this.byKind = grouped;
		}

		/** @return the state of the animal, null if it is not an animal of the window */
		AnimalState get(int objID) {
			return animals.get(objID);
		}

		int count() {
			return animals.size();
		}

		int countActing() {
			int count = 0;
			for (AnimalState state : animals.values()) {
				if (state.action.acting) count++;
			}
			return count;
		}

		List<String> kinds() {
			return new ArrayList<>(byKind.keySet());
		}

		List<AnimalState> ofKind(String kind) {
			return Collections.unmodifiableList(byKind.getOrDefault(kind, Collections.emptyList()));
		}
	}

	private final TreeMap<Integer, AnimalState> states = new TreeMap<>();
	private final Map<Integer, Object> lastActions = new HashMap<>();
	// the times of the aborts of all animals, the oldest first; only the last minute is kept
	private final ArrayDeque<Long> abortTimes = new ArrayDeque<>();

	/**
	 * Registers an animal of the window; a second call for the same ID changes nothing.
	 *
	 * @param kind
	 *            the label of the row the animal is shown in
	 */
	public synchronized void addAnimal(int objID, String kind) {
		states.computeIfAbsent(objID, id -> new AnimalState(id, kind, new VisualModel.ObjectState()));
	}

	public synchronized boolean isAnimal(int objID) {
		return states.containsKey(objID);
	}

	/**
	 * @return the action reported last for the animal (running or ended), null if none or not an animal of the window
	 */
	public synchronized Object getLastAction(int objID) {
		return lastActions.get(objID);
	}

	/**
	 * Like VisualModel.startAction: the action handler reports a running action again with each of its
	 * calculations, only a report of another action than the last one counts as a new action.
	 */
	public synchronized void startAction(int objID, Object action, ActionType type, ActionMode mode,
			float intensity, long duration, long remainedDuration, int priority, long nowMillis) {
		AnimalState animal = states.get(objID);
		if (animal == null) return;

		VisualModel.ObjectState state = animal.action;
		if (action != lastActions.get(objID)) {
			lastActions.put(objID, action);
			state.actionCount++;
		}
		state.acting = true;
		state.actionType = type;
		state.actionMode = mode;
		state.intensity = intensity;
		state.duration = duration;
		state.remainedDuration = remainedDuration;
		state.remainedReportedMillis = nowMillis;
		state.priority = priority;
		state.endedEarly = false;
		animal.aborted = false;
	}

	/**
	 * Like VisualModel.stopAction; an aborted action is done at once (AbstractAction.abort), it is counted
	 * per mode and in the last minute.
	 *
	 * @param done
	 *            false for an interrupted action
	 * @param aborted
	 *            the action could not be carried out
	 */
	public synchronized void stopAction(int objID, boolean done, boolean aborted, long nowMillis) {
		AnimalState animal = states.get(objID);
		if (animal == null || !animal.action.acting) return;

		VisualModel.ObjectState state = animal.action;
		state.acting = false;
		state.actionEndedMillis = nowMillis;
		state.endedEarly = !done;
		animal.aborted = aborted;

		if (aborted) {
			animal.abortCount++;
			if (state.actionMode != null) animal.abortsByMode.merge(state.actionMode, 1, Integer::sum);
			abortTimes.addLast(nowMillis);
			forgetOldAborts(nowMillis);
		}
	}

	/**
	 * Like VisualModel.setAttributes: a last change is kept until the next real change.
	 */
	public synchronized void setAttributes(int objID, AttributeArray attributes, boolean withChange, long nowMillis) {
		AnimalState animal = states.get(objID);
		if (animal == null || attributes.checkIsObjectNothing()) return;

		VisualModel.ObjectState state = animal.action;
		for (int i = 0; i < attributeCount(attributes); i++) {
			int value = attributes.get(i);
			if (state.attributesKnown && value != state.attributes[i]) {
				state.lastChange[i] = value - state.attributes[i];
				state.lastChangeMillis[i] = nowMillis;
			}
			state.attributes[i] = value;
		}
		state.attributesKnown = true;
		state.reportCount++;
		if (withChange) state.changeCount++;
	}

	/**
	 * The start values. A value already reported by the simulation is newer, so it stays.
	 */
	public synchronized void setInitialAttributes(int objID, AttributeArray attributes) {
		AnimalState animal = states.get(objID);
		if (animal == null || attributes.checkIsObjectNothing() || animal.action.attributesKnown) return;

		for (int i = 0; i < attributeCount(attributes); i++) {
			animal.action.attributes[i] = attributes.get(i);
		}
		animal.action.attributesKnown = true;
	}

	synchronized Snapshot snapshot(long nowMillis) {
		forgetOldAborts(nowMillis);
		Map<Integer, AnimalState> copies = new LinkedHashMap<>();
		for (AnimalState state : states.values()) {
			copies.put(state.objID, state.copy());
		}
		return new Snapshot(copies, abortTimes.size());
	}

	private void forgetOldAborts(long nowMillis) {
		while (!abortTimes.isEmpty() && abortTimes.peekFirst() <= nowMillis - ABORT_WINDOW_MILLIS) {
			abortTimes.removeFirst();
		}
	}

	private static int attributeCount(AttributeArray attributes) {
		return Math.min(attributes.length(), Attribute.NUMBER_OF_ATTRIBUTES);
	}

	/** The fields an animal uses; the recent actions of a human are not kept for an animal. */
	private static VisualModel.ObjectState copyOf(VisualModel.ObjectState state) {
		VisualModel.ObjectState copy = new VisualModel.ObjectState();
		copy.acting = state.acting;
		copy.actionType = state.actionType;
		copy.actionMode = state.actionMode;
		copy.intensity = state.intensity;
		copy.duration = state.duration;
		copy.remainedDuration = state.remainedDuration;
		copy.remainedReportedMillis = state.remainedReportedMillis;
		copy.priority = state.priority;
		copy.actionEndedMillis = state.actionEndedMillis;
		copy.endedEarly = state.endedEarly;
		copy.actionCount = state.actionCount;
		copy.attributesKnown = state.attributesKnown;
		System.arraycopy(state.attributes, 0, copy.attributes, 0, state.attributes.length);
		System.arraycopy(state.lastChange, 0, copy.lastChange, 0, state.lastChange.length);
		System.arraycopy(state.lastChangeMillis, 0, copy.lastChangeMillis, 0, state.lastChangeMillis.length);
		copy.changeCount = state.changeCount;
		copy.reportCount = state.reportCount;
		return copy;
	}
}
