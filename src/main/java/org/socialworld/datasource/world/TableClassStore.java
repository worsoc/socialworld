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

import org.socialworld.datasource.tablesSimulation.TableClass;

/** The classes in sw_class (save concept 4.1, step 3, 2026-11-29). */
public class TableClassStore implements ClassStore {

	private final TableClass table = new TableClass();

	@Override
	public SortedMap<Integer, String> readAll() {
		table.selectAll();
		SortedMap<Integer, String> entries = new TreeMap<Integer, String>();
		for (int row = 0; row < table.rowCount(); row++) {
			entries.put(table.getClassID(row), table.getClassName(row));
		}
		return entries;
	}

	@Override
	public void insert(int classID, String className) {
		table.insert(classID, className);
		if (!table.executionWasSuccessful()) {
			throw new IllegalStateException("sw_class: class_id " + classID + " (" + className + ") could not be inserted");
		}
	}

	@Override
	public void updateName(int classID, String className) {
		table.updateName(classID, className);
		if (!table.executionWasSuccessful()) {
			throw new IllegalStateException("sw_class: class_id " + classID + " could not be renamed to " + className);
		}
	}

	@Override
	public String getDescription() {
		return "sw_class";
	}
}
