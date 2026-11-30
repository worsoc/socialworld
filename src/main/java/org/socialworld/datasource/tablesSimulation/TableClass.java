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
package org.socialworld.datasource.tablesSimulation;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * sw_class (save concept D7, step 2, 2026-11-29): to every class_id the full Java class name in dot notation.
 * sw_object refers to it by class_id. IDs are given out as the highest + 1 and never change.
 */
public class TableClass extends Table {

	public final  String 	ALL_COLUMNS 		=	" class_id, class_name ";

	int classID[];
	String className[];

	@Override
	protected String getTableName() {
		return "sw_class";
	}

	@Override
	protected String getSelectList(int selectList) {
		return ALL_COLUMNS;
	}

	@Override
	public void select(String statement) {
		ResultSet rs = connection.executeQuery(statement);
		classID = new int[rowCount];
		className = new String[rowCount];
		int row = 0;
		try {
			while (rs.next()) {
				classID[row] = rs.getInt(1);
				className[row] = rs.getString(2);
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}
		setPK1(classID);
	}

	/** Reads all classes, ordered by class_id. */
	public void selectAll() {
		select(SELECT_ALL_COLUMNS, "", "ORDER BY class_id");
	}

	public void insert(int classID, String className) {
		if (classID > 0 && className != null) {
			insert("INSERT INTO sw_class (class_id, class_name) VALUES (" + classID + ", " + SqlRows.literal(className) + ")");
		}
	}

	/** For a class that changed its package: only the name changes, the class_id stays. */
	public void updateName(int classID, String className) {
		if (classID > 0 && className != null) {
			update("UPDATE sw_class SET class_name = " + SqlRows.literal(className) + " WHERE class_id = " + classID);
		}
	}

	/** @return the class_id a new class gets: the highest + 1, 1 for an empty table */
	public int getNewClassID() {
		return getNewID("class_id");
	}

	public int getClassID(int index) {
		return classID[index];
	}

	public String getClassName(int index) {
		return className[index];
	}

	/** @return the row of the class name, -1 if it is not read */
	public int getIndexForName(String name) {
		if (className == null) return -1;
		for (int i = 0; i < className.length; i++) {
			if (className[i] != null && className[i].equals(name)) return i;
		}
		return -1;
	}
}
