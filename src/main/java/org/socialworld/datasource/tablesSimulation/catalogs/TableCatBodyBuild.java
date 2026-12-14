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
 * swcat_bodybuild, the image of characters.csv, column build (catalogs in the DB, K2, build plan C2, 2026-12-09). The body build of every character: its number and the name of its BodyBuild (the enum has no index).
 * Only the DCT writes it ("Kataloge in DB"); the simulation reads it. Edit the file, not the table.
 */
public class TableCatBodyBuild extends Table {

	public static final String TABLE_NAME = "swcat_bodybuild";
	static final String COLUMNS = "character_no, build";

	/** One row of the table. */
	public static final class Row {
		public final int characterNo;
		public final String build;

		public Row(int characterNo, String build) {
			this.characterNo = characterNo;
			this.build = build;
		}
	}

	private int[] character_no;
	private String[] build;

	public TableCatBodyBuild() {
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
		character_no = new int[Math.max(0, rowCount)];
		build = new String[Math.max(0, rowCount)];
		if (rs == null) return;
		try {
			while (rs.next()) {
				character_no[row] = rs.getInt(1);
				build[row] = rs.getString(2);
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/** @return all rows, ordered by character_no */
	public List<Row> readAll() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY character_no");
		List<Row> rows = new ArrayList<Row>();
		for (int row = 0; row < Math.max(0, rowCount); row++) rows.add(new Row(character_no[row], build[row]));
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

	/** @return the value list of one row, e.g. "(1, 'a')"; strings are escaped by SqlRows */
	static String valuesOf(Row row) {
		return SqlRows.row(row.characterNo, row.build);
	}
}
