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

/**
 * Where the classes of the saved objects are kept (save concept 4.1, step 3, 2026-11-29): class_id to the full Java
 * class name. The table version writes sw_class, the version in memory is for tests.
 */
public interface ClassStore {

	/** @return all entries, class_id to class name, ordered by class_id */
	SortedMap<Integer, String> readAll();

	void insert(int classID, String className);

	/** For a class that changed its package: only the name changes, the class_id stays. */
	void updateName(int classID, String className);

	/** @return where the store writes, for messages */
	String getDescription();
}
