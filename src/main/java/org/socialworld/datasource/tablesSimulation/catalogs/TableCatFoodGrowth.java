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
package org.socialworld.datasource.tablesSimulation.catalogs;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * swcat_food_growth, the image of food_growth.csv (animal plan E3.3b, 2026-12-23): what grows in the world while it
 * runs, one row per item class (simple name, pieces per minute, at most so many free pieces). Only the DCT writes it
 * ("Kataloge in DB"); the simulation reads it. Edit the file, not the table.
 */
public class TableCatFoodGrowth extends Table {

	public static final String TABLE_NAME = "swcat_food_growth";
	static final String COLUMNS = "class_name, per_minute, maximum";

	/** One row of the table. */
	public static final class Row {
		public final String className;
		public final int perMinute;
		public final int maximum;

		public Row(String className, int perMinute, int maximum) {
			this.className = className;
			this.perMinute = perMinute;
			this.maximum = maximum;
		}
	}

	private String[] className;
	private int[] perMinute;
	private int[] maximum;

	public TableCatFoodGrowth() {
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
		className = new String[Math.max(0, rowCount)];
		perMinute = new int[Math.max(0, rowCount)];
		maximum = new int[Math.max(0, rowCount)];
		if (rs == null) return;
		try {
			while (rs.next()) {
				className[row] = rs.getString(1);
				perMinute[row] = rs.getInt(2);
				maximum[row] = rs.getInt(3);
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/** @return all rows, ordered by class */
	public List<Row> readAll() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY class_name");
		List<Row> rows = new ArrayList<Row>();
		for (int row = 0; row < Math.max(0, rowCount); row++) rows.add(new Row(className[row], perMinute[row], maximum[row]));
		unlock(lockingID);
		return rows;
	}

	/** @return the number of rows in the table */
	public int count() {
		return selectScalarInt("SELECT COUNT(*) FROM " + TABLE_NAME);
	}

	/**
	 * Writes the rows in blocks (the table should have been emptied with clear() before).
	 *
	 * @return the rows written, -1 if a statement failed
	 */
	public int write(List<Row> rows) {
		List<String> values = new ArrayList<String>();
		for (Row row : rows) values.add(valuesOf(row));
		return insertRows(COLUMNS, values, "");
	}

	/** @return the value list of one row, e.g. "('Apple', 2, 150)"; strings are escaped by SqlRows */
	static String valuesOf(Row row) {
		return SqlRows.row(row.className, row.perMinute, row.maximum);
	}
}
