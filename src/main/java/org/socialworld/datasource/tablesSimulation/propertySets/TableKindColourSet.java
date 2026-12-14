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
package org.socialworld.datasource.tablesSimulation.propertySets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * The coupling of the lines of palette.csv to the colour sets (appearance and features concept A5a, build plan B3.3,
 * F7, 2026-12-14): swkind_colourset (class_name, surface, variant, colour_set_id). class_name is the key without its
 * surface (Shirt, Hat/straw, Human), surface the name of a colour surface or "all" for the whole class, variant the
 * number of the alternative. colour_set_id is null for natural: the instance takes the natural colour set of its
 * surface set (same ID, F1). Written by the PropertySetCreationTool ("Farbpaletten aus Katalog"), read when an
 * instance gets its colours.
 */
public class TableKindColourSet extends Table {

	public static final String TABLE_NAME = "swkind_colourset";
	public static final String COLUMNS = "class_name, surface, variant, colour_set_id";

	/** One row of the table; colourSetID null for natural. */
	public static final class Row {
		public final String classKey;
		public final String surface;
		public final int variant;
		public final Integer colourSetID;

		public Row(String classKey, String surface, int variant, Integer colourSetID) {
			this.classKey = classKey;
			this.surface = surface;
			this.variant = variant;
			this.colourSetID = colourSetID;
		}
	}

	private static TableKindColourSet instance;

	String class_name[];
	String surface[];
	int variant[];
	Integer colour_set_id[];

	// class key + "." + surface -> the set IDs of its variants (null for natural), in the order of the variants
	private final Map<String, Integer[]> setIDsByLine = new HashMap<>();

	/** The table with all couplings loaded, for reading while the simulation runs. */
	public static synchronized TableKindColourSet getInstance() {
		if (instance == null) {
			instance = new TableKindColourSet();
			instance.load();
		}
		return instance;
	}

	/** A table without loading, for writing (PropertySetCreationTool). */
	public TableKindColourSet() {
		super();
	}

	@Override
	protected String getTableName() {
		return TABLE_NAME;
	}

	@Override
	protected String getSelectList(int selectList) {
		return " " + COLUMNS + " ";
	}

	@Override
	public void select(String statement) {
		ResultSet rs = connection.executeQuery(statement);
		int row = 0;
		int size = Math.max(0, rowCount);
		class_name = new String[size];
		surface = new String[size];
		variant = new int[size];
		colour_set_id = new Integer[size];
		if (rs == null) return;
		try {
			while (rs.next()) {
				class_name[row] = rs.getString(1);
				surface[row] = rs.getString(2);
				variant[row] = rs.getInt(3);
				int id = rs.getInt(4);
				colour_set_id[row] = rs.wasNull() ? null : id;
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void load() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY class_name, surface, variant");
		Map<String, List<Integer>> collected = new HashMap<>();
		for (int row = 0; row < class_name.length; row++) {
			collected.computeIfAbsent(lineOf(class_name[row], surface[row]), name -> new ArrayList<>()).add(colour_set_id[row]);
		}
		for (Map.Entry<String, List<Integer>> entry : collected.entrySet()) {
			setIDsByLine.put(entry.getKey(), entry.getValue().toArray(new Integer[0]));
		}
		unlock(lockingID);
	}

	private static String lineOf(String classKey, String surface) {
		return classKey + "." + surface;
	}

	/**
	 * @param classKey the class or class/material (Hat, Hat/straw, Human)
	 * @param surface the name of a colour surface or "all"
	 * @return the set IDs of the variants of the line, null for natural; an empty array if there is no such line
	 */
	public Integer[] getColourSetIDs(String classKey, String surface) {
		Integer[] ids = setIDsByLine.get(lineOf(classKey, surface));
		return (ids == null) ? new Integer[0] : ids.clone();
	}

	/** The class keys come from palette.csv: letters, digits, _ and /; the surfaces are lower-case words. */
	public static boolean isValidRow(String classKey, String surface) {
		return classKey != null && classKey.matches("[A-Za-z0-9_/]+") && surface != null && surface.matches("[a-z]+");
	}

	/** @return the value list of one row, e.g. "('Hat', 'all', 1, 2000)"; natural as NULL */
	static String valuesOf(Row row) {
		return SqlRows.row(row.classKey, row.surface, row.variant, row.colourSetID);
	}

	/**
	 * Writes the rows in blocks (the table should have been emptied with clear() before). A row with a key that is not
	 * valid is left out.
	 *
	 * @return the rows written, -1 if a statement failed
	 */
	public int write(List<Row> rows) {
		List<String> values = new ArrayList<>();
		for (Row row : rows) {
			if (isValidRow(row.classKey, row.surface)) values.add(valuesOf(row));
		}
		return insertRows(COLUMNS, values, "");
	}

	/** @return the number of rows in the table */
	public int count() {
		return selectScalarInt("SELECT COUNT(*) FROM " + TABLE_NAME);
	}
}
