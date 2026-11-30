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
package org.socialworld.datasource.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * The classes of the saved objects (save concept 4.1, step 3, 2026-11-29).
 * <ul>
 * <li><b>Giving out:</b> a class not yet in the store gets the highest class_id + 1; IDs that are there never
 * change.</li>
 * <li><b>Check:</b> every entry has to be a class a saved object may have ({@link SimulationObjectClasses}).</li>
 * <li><b>Proposal:</b> for an entry that fails, the usable classes with the same simple name are searched. With
 * exactly one, whose name is not taken by another class_id, it is proposed; otherwise the user decides. The simple
 * name is only a trace, never a key.</li>
 * </ul>
 * The logic works on maps and lists; only {@link #ensure} and {@link #applyProposals} write, through a ClassStore.
 */
public final class ClassRegistry {

	/** An entry of the store that a saved object could not be created from. */
	public static final class Problem {
		public final int classID;
		public final String className;
		public final String reason;
		/** the usable classes with the same simple name */
		public final List<String> candidates;
		/** the one candidate to take, null if there is none, several, or the one is taken by another class_id */
		public final String proposal;
		/** without a proposal: why the user has to decide */
		public final String hint;

		Problem(int classID, String className, String reason, List<String> candidates, String proposal, String hint) {
			this.classID = classID;
			this.className = className;
			this.reason = reason;
			this.candidates = Collections.unmodifiableList(candidates);
			this.proposal = proposal;
			this.hint = hint;
		}

		@Override
		public String toString() {
			return "class_id " + classID + " " + className + ": " + reason
					+ (proposal != null ? " -> Vorschlag " + proposal : ", " + hint);
		}
	}

	private ClassRegistry() {
	}

	/** @return "Shirt" for "org.socialworld.objects.concrete.clothes.Shirt" */
	public static String simpleName(String className) {
		return className.substring(className.lastIndexOf('.') + 1);
	}

	/**
	 * @param existing the entries there are, class_id to name
	 * @param classNames the classes that are needed, in any order, also twice
	 * @return the new entries for the classes not yet there, in the order of first appearance, from the highest
	 *         class_id + 1 on (1 for none)
	 */
	public static SortedMap<Integer, String> newEntries(Map<Integer, String> existing, Collection<String> classNames) {
		int next = 1;
		for (int classID : existing.keySet()) next = Math.max(next, classID + 1);
		Collection<String> taken = existing.values();
		SortedMap<Integer, String> entries = new TreeMap<Integer, String>();
		for (String className : classNames) {
			if (taken.contains(className) || entries.containsValue(className)) continue;
			entries.put(next++, className);
		}
		return entries;
	}

	/**
	 * Gives out the missing class_ids and writes them into the store.
	 * @return for every class asked for its class_id
	 */
	public static Map<String, Integer> ensure(ClassStore store, Collection<String> classNames) {
		SortedMap<Integer, String> existing = store.readAll();
		SortedMap<Integer, String> added = newEntries(existing, classNames);
		for (Map.Entry<Integer, String> entry : added.entrySet()) store.insert(entry.getKey(), entry.getValue());
		Map<String, Integer> idByName = new LinkedHashMap<String, Integer>();
		for (Map.Entry<Integer, String> entry : existing.entrySet()) idByName.put(entry.getValue(), entry.getKey());
		for (Map.Entry<Integer, String> entry : added.entrySet()) idByName.put(entry.getValue(), entry.getKey());
		Map<String, Integer> result = new LinkedHashMap<String, Integer>();
		for (String className : classNames) result.put(className, idByName.get(className));
		return result;
	}

	/**
	 * @param entries the entries of the store
	 * @param usableClasses the classes a saved object may have ({@link SimulationObjectClasses#all()})
	 * @return one problem per entry that is not usable, in the order of class_id; empty if all are fine
	 */
	public static List<Problem> check(Map<Integer, String> entries, Collection<String> usableClasses) {
		List<Problem> problems = new ArrayList<Problem>();
		for (Map.Entry<Integer, String> entry : new TreeMap<Integer, String>(entries).entrySet()) {
			String reason = SimulationObjectClasses.whyNotUsable(entry.getValue());
			if (reason == null) continue;
			String simpleName = simpleName(entry.getValue());
			List<String> candidates = new ArrayList<String>();
			for (String usable : usableClasses) {
				if (simpleName(usable).equals(simpleName)) candidates.add(usable);
			}
			String proposal = null;
			String hint = null;
			if (candidates.isEmpty()) {
				hint = "keine Klasse mit dem Namen " + simpleName;
			}
			else if (candidates.size() > 1) {
				hint = "mehrere Klassen mit dem Namen " + simpleName + ": " + String.join(", ", candidates);
			}
			else if (entries.containsValue(candidates.get(0))) {
				hint = candidates.get(0) + " steht schon unter einer anderen class_id";
			}
			else {
				proposal = candidates.get(0);
			}
			problems.add(new Problem(entry.getKey(), entry.getValue(), reason, candidates, proposal, hint));
		}
		// two broken entries with the same proposal: the name may stand only once, so the user decides for both
		List<Problem> result = new ArrayList<Problem>();
		for (Problem problem : problems) {
			int same = 0;
			for (Problem other : problems) {
				if (problem.proposal != null && problem.proposal.equals(other.proposal)) same++;
			}
			result.add(same > 1 ? new Problem(problem.classID, problem.className, problem.reason, problem.candidates, null,
					problem.proposal + " wäre auch der Vorschlag für eine andere class_id") : problem);
		}
		return result;
	}

	/** @return the problems of the store, checked against all usable classes */
	public static List<Problem> check(ClassStore store) {
		return check(store.readAll(), SimulationObjectClasses.all());
	}

	/** @return true if at least one problem has no proposal, so the user has to decide */
	public static boolean needsUser(List<Problem> problems) {
		for (Problem problem : problems) {
			if (problem.proposal == null) return true;
		}
		return false;
	}

	/**
	 * Takes the proposals: the name of the entry becomes the proposal, the class_id stays. Problems without a proposal
	 * are left as they are.
	 * @return how many names were changed
	 */
	public static int applyProposals(ClassStore store, List<Problem> problems) {
		int count = 0;
		for (Problem problem : problems) {
			if (problem.proposal == null) continue;
			store.updateName(problem.classID, problem.proposal);
			count++;
		}
		return count;
	}

	/** @return one line per problem, "" for none */
	public static String report(List<Problem> problems) {
		StringBuilder text = new StringBuilder();
		for (Problem problem : problems) {
			if (text.length() > 0) text.append('\n');
			text.append(problem);
		}
		return text.toString();
	}

	/**
	 * Before loading (concept 4.1, 3): an entry that does not load stops the loading, so the world is never loaded
	 * half.
	 * @throws IllegalStateException with the report if there is a problem
	 */
	public static void checkBeforeLoad(ClassStore store) {
		List<Problem> problems = check(store);
		if (!problems.isEmpty()) {
			throw new IllegalStateException(store.getDescription() + ": " + problems.size()
					+ " Klassen lassen sich nicht laden, die Welt wird nicht geladen (DCT, Knopf „Klassen“):\n"
					+ report(problems));
		}
	}
}
