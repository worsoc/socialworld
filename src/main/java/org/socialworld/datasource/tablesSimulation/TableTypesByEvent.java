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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.core.EventType;
import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * A table with one type per object and event type: sw_influencebyevent, sw_reactionbyevent, sw_perceptionbyevent
 * (save concept, step 2, 2026-11-29). The arrays in the state have EventType.MAX_EVENT_TYPE places, indexed by the
 * index of the event type. Only the event types that exist in EventType (without nothing) are written, and only
 * those with a type other than 0 (step 5, 2026-11-30); when read, every other place is 0, and an object without any
 * row has 0 everywhere. Until 2026-11-29 the tables read exactly 256 rows per object and wrote event type i + 1
 * for place i.
 */
public abstract class TableTypesByEvent extends Table {

	int id[];
	int types[][];

	/** @return the name of the column with the type, e.g. influenceType */
	protected abstract String getTypeColumn();

	protected final String columns() {
		return "id, eventType, " + getTypeColumn();
	}

	@Override
	protected String getSelectList(int selectList) {
		return " " + columns() + " ";
	}

	@Override
	public void select(String statement) {
		List<int[]> rows = new ArrayList<int[]>();
		ResultSet rs = connection.executeQuery(statement);
		try {
			while (rs.next()) rows.add(new int[] {rs.getInt(1), rs.getInt(2), rs.getInt(3)});
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}
		Map<Integer, int[]> byID = toArrays(rows);
		id = new int[byID.size()];
		types = new int[byID.size()][];
		int index = 0;
		for (Map.Entry<Integer, int[]> entry : byID.entrySet()) {
			id[index] = entry.getKey();
			types[index] = entry.getValue();
			index++;
		}
		setPK1(id);
	}

	/**
	 * @param rows (id, eventType, type) in any order
	 * @return per id, in the order of first appearance, an array of EventType.MAX_EVENT_TYPE places; event types
	 *         outside 0 .. MAX_EVENT_TYPE - 1 are left out
	 */
	static Map<Integer, int[]> toArrays(List<int[]> rows) {
		Map<Integer, int[]> byID = new LinkedHashMap<Integer, int[]>();
		for (int[] row : rows) {
			int[] types = byID.computeIfAbsent(row[0], k -> new int[EventType.MAX_EVENT_TYPE]);
			if (row[1] >= 0 && row[1] < types.length) types[row[1]] = row[2];
		}
		return byID;
	}

	/**
	 * @param id the object
	 * @param types the array of the state, indexed by the index of the event type
	 * @return one value list per event type of EventType (without nothing) that has a place in the array and a type
	 *         other than 0 (reading gives 0 for a missing row, so nothing is lost)
	 */
	static List<String> rowsFor(int id, int[] types) {
		List<String> rows = new ArrayList<String>();
		if (types == null) return rows;
		for (EventType eventType : EventType.values()) {
			int index = eventType.getIndex();
			if (eventType == EventType.nothing || index < 0 || index >= types.length) continue;
			if (types[index] == 0) continue;
			rows.add(SqlRows.row(id, index, types[index]));
		}
		return rows;
	}

	/** Writes the types of one object. */
	public void insert(int id, int types[]) {
		if (id > 0) insertRows(columns(), rowsFor(id, types), "");
	}

	/** Writes the types of many objects in blocks. */
	public void insert(Map<Integer, int[]> typesByID) {
		List<String> rows = new ArrayList<String>();
		for (Map.Entry<Integer, int[]> entry : typesByID.entrySet()) {
			if (entry.getKey() > 0) rows.addAll(rowsFor(entry.getKey(), entry.getValue()));
		}
		insertRows(columns(), rows, "");
	}

	public void update(int id, int eventType, int type) {
		if ((id > 0) & (eventType > 0)) {
			update("UPDATE " + getTableName() + " SET " + getTypeColumn() + " = " + type
					+ " WHERE id = " + id + " AND eventType = " + eventType);
		}
	}

	public void delete(int id) {
		if (id > 0) delete("DELETE FROM " + getTableName() + " WHERE id = " + id);
	}

	/**
	 * Saving the running world (save concept V2e, 2026-11-30): the types stay, only the rows of the objects that are
	 * no longer saved go, i.e. whose row in sw_object has no class_id after saving (e.g. eaten).
	 *
	 * @return the rows deleted, -1 if the statement failed
	 */
	public int deleteRowsOfObjectsNotSaved() {
		// a JOIN over the key instead of NOT IN with a subselect: only the few rows of sw_object without class_id are
		// looked up, the rows of the types are found by their id
		delete("DELETE t FROM " + getTableName() + " t JOIN sw_object o ON o.id = t.id WHERE o.class_id IS NULL");
		return rowsAffected;
	}

	/**
	 * Saving the running world (animal plan E3.3d, 2026-12-23): the objects that have rows in the table, so that only
	 * objects without (created in the run) get theirs.
	 *
	 * @return the IDs, null if the statement failed
	 */
	public Set<Integer> selectIDsWithRows() {
		Set<Integer> ids = new HashSet<Integer>();
		ResultSet rs = connection.executeQuery("SELECT DISTINCT id FROM " + getTableName());
		if (rs == null) return null;
		try {
			while (rs.next()) ids.add(rs.getInt(1));
			rs.close();
		}
		catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
		return ids;
	}

	/** Loading the world (step 7a, 2026-11-30): the types of every object that has a row; others have 0 everywhere. */
	public Map<Integer, int[]> selectAllTypes() {
		select(1, "", "");
		Map<Integer, int[]> byID = new LinkedHashMap<Integer, int[]>();
		for (int i = 0; i < id.length; i++) byID.put(id[i], types[i]);
		return byID;
	}

	/** @return the types of the row index, an array of EventType.MAX_EVENT_TYPE places */
	public int[] getTypes(int index) {
		return types[index];
	}
}
