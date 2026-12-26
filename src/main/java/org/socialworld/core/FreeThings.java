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

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import org.socialworld.objects.SimulationObject;

/**
 * The free things of the watched classes (animal plan E3.4b, concept 3.5, 2026-12-25): per class the IDs with free
 * or bound and a count of the free ones, so that FoodGrowth reads a number instead of going through all items. The
 * ObjectMaster enters and removes the objects of watched classes; a change of a connection only says "look again"
 * (recheck), the state is always read here (liesFree), so a wrong message changes nothing. Reading the counts is open.
 */
final class FreeThings {

	private final Predicate<SimulationObject> liesFree;
	private final Set<String> watched = new HashSet<>();
	// objectID -> free; only objects of watched classes
	private final Map<Integer, Boolean> freeByID = new HashMap<>();
	private final Map<Integer, String> classByID = new HashMap<>();
	private final Map<String, Integer> freeCounts = new HashMap<>();

	/** @param liesFree whether a thing lies free (InventoryCalculator.liesFree; in the tests a stand-in) */
	FreeThings(Predicate<SimulationObject> liesFree) {
		this.liesFree = liesFree;
	}

	/**
	 * Watches these classes (full names) from now on, besides those watched already. Objects entered before are not
	 * looked at again: the classes are watched before the world is created or loaded.
	 */
	synchronized void watch(Collection<String> fullClassNames) {
		watched.addAll(fullClassNames);
		for (String className : fullClassNames) freeCounts.putIfAbsent(className, 0);
	}

	/** An object came into the simulation; only one of a watched class is entered. */
	synchronized void add(SimulationObject object) {
		if (object == null || !object.isSimulationObject()) return;
		String className = object.getClass().getName();
		if (!watched.contains(className)) return;
		int id = object.getObjectID();
		if (freeByID.containsKey(id)) remove(id);
		boolean free = liesFree.test(object);
		freeByID.put(id, free);
		classByID.put(id, className);
		if (free) freeCounts.merge(className, 1, Integer::sum);
	}

	/** An object left the simulation. */
	synchronized void remove(SimulationObject object) {
		if (object == null || !object.isSimulationObject()) return;
		remove(object.getObjectID());
	}

	private void remove(int id) {
		Boolean free = freeByID.remove(id);
		String className = classByID.remove(id);
		if (Boolean.TRUE.equals(free)) freeCounts.merge(className, -1, Integer::sum);
	}

	/** A connection of the object changed: whether it lies free is read again; an object not entered is ignored. */
	synchronized void recheck(SimulationObject object) {
		if (object == null || !object.isSimulationObject()) return;
		int id = object.getObjectID();
		Boolean before = freeByID.get(id);
		if (before == null) return;
		boolean now = liesFree.test(object);
		if (now == before) return;
		freeByID.put(id, now);
		freeCounts.merge(classByID.get(id), now ? 1 : -1, Integer::sum);
	}

	/** @return the free things of the class (full name), 0 for a class not watched */
	synchronized int freeCount(String fullClassName) {
		return freeCounts.getOrDefault(fullClassName, 0);
	}
}
