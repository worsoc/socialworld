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

import java.util.SortedMap;
import java.util.TreeMap;

/** The classes in memory, for tests; behaves like sw_class (a name only once, a class_id only once). */
public class InMemoryClassStore implements ClassStore {

	private final SortedMap<Integer, String> entries = new TreeMap<Integer, String>();

	@Override
	public SortedMap<Integer, String> readAll() {
		return new TreeMap<Integer, String>(entries);
	}

	@Override
	public void insert(int classID, String className) {
		if (entries.containsKey(classID)) throw new IllegalStateException("class_id " + classID + " exists already");
		if (entries.containsValue(className)) throw new IllegalStateException(className + " exists already");
		entries.put(classID, className);
	}

	@Override
	public void updateName(int classID, String className) {
		if (!entries.containsKey(classID)) throw new IllegalStateException("no class_id " + classID);
		for (java.util.Map.Entry<Integer, String> entry : entries.entrySet()) {
			if (entry.getKey() != classID && entry.getValue().equals(className)) {
				throw new IllegalStateException(className + " exists already as class_id " + entry.getKey());
			}
		}
		entries.put(classID, className);
	}

	@Override
	public String getDescription() {
		return "memory";
	}
}
