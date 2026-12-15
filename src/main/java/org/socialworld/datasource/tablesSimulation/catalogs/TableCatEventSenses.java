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
 * swcat_eventsenses, the image of event_senses.csv (concept appearance and features 7b.5, build plan M11 N3,
 * 2026-12-15): the senses with which an event is perceived, one row per event type (its index in EventType), 1 or 0 per
 * sense. Valid always (like the material tables, K9). Only the DCT writes it ("Kataloge in DB"); the simulation reads it.
 * Edit the file, not the table.
 */
public class TableCatEventSenses extends Table {

	public static final String TABLE_NAME = "swcat_eventsenses";
	static final String COLUMNS = "event_type, sight, touch, hearing, smell";

	/** One row of the table. */
	public static final class Row {
		public final int eventType;
		public final boolean sight;
		public final boolean touch;
		public final boolean hearing;
		public final boolean smell;

		public Row(int eventType, boolean sight, boolean touch, boolean hearing, boolean smell) {
			this.eventType = eventType;
			this.sight = sight;
			this.touch = touch;
			this.hearing = hearing;
			this.smell = smell;
		}
	}

	private int[] eventType;
	private boolean[][] senses;

	public TableCatEventSenses() {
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
		eventType = new int[Math.max(0, rowCount)];
		senses = new boolean[Math.max(0, rowCount)][4];
		if (rs == null) return;
		try {
			while (rs.next()) {
				eventType[row] = rs.getInt(1);
				for (int sense = 0; sense < 4; sense++) senses[row][sense] = rs.getInt(2 + sense) != 0;
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/** @return all rows, ordered by event_type */
	public List<Row> readAll() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY event_type");
		List<Row> rows = new ArrayList<Row>();
		for (int row = 0; row < Math.max(0, rowCount); row++) {
			rows.add(new Row(eventType[row], senses[row][0], senses[row][1], senses[row][2], senses[row][3]));
		}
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

	/** @return the value list of one row, e.g. "(508, 1, 0, 0, 0)" */
	static String valuesOf(Row row) {
		return SqlRows.row(row.eventType, row.sight ? 1 : 0, row.touch ? 1 : 0, row.hearing ? 1 : 0, row.smell ? 1 : 0);
	}
}
