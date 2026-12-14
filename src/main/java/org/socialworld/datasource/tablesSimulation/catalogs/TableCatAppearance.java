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
 * swcat_appearance, the image of appearance.csv (catalogs in the DB, K2, build plan C2, 2026-12-09). The table of the appearance, one row per material: its natural colour and the seven features as numbers of their enums (getIndex).
 * Only the DCT writes it ("Kataloge in DB"); the simulation reads it. Edit the file, not the table.
 */
public class TableCatAppearance extends Table {

	public static final String TABLE_NAME = "swcat_appearance";
	static final String COLUMNS = "material, colour, gloss, wetness, smoothness, hardness, temperature, sound, smell";

	/** One row of the table. */
	public static final class Row {
		public final int material;
		public final int colour;
		public final int gloss;
		public final int wetness;
		public final int smoothness;
		public final int hardness;
		public final int temperature;
		public final int sound;
		public final int smell;

		public Row(int material, int colour, int gloss, int wetness, int smoothness, int hardness, int temperature, int sound, int smell) {
			this.material = material;
			this.colour = colour;
			this.gloss = gloss;
			this.wetness = wetness;
			this.smoothness = smoothness;
			this.hardness = hardness;
			this.temperature = temperature;
			this.sound = sound;
			this.smell = smell;
		}
	}

	private int[] material;
	private int[] colour;
	private int[] gloss;
	private int[] wetness;
	private int[] smoothness;
	private int[] hardness;
	private int[] temperature;
	private int[] sound;
	private int[] smell;

	public TableCatAppearance() {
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
		material = new int[Math.max(0, rowCount)];
		colour = new int[Math.max(0, rowCount)];
		gloss = new int[Math.max(0, rowCount)];
		wetness = new int[Math.max(0, rowCount)];
		smoothness = new int[Math.max(0, rowCount)];
		hardness = new int[Math.max(0, rowCount)];
		temperature = new int[Math.max(0, rowCount)];
		sound = new int[Math.max(0, rowCount)];
		smell = new int[Math.max(0, rowCount)];
		if (rs == null) return;
		try {
			while (rs.next()) {
				material[row] = rs.getInt(1);
				colour[row] = rs.getInt(2);
				gloss[row] = rs.getInt(3);
				wetness[row] = rs.getInt(4);
				smoothness[row] = rs.getInt(5);
				hardness[row] = rs.getInt(6);
				temperature[row] = rs.getInt(7);
				sound[row] = rs.getInt(8);
				smell[row] = rs.getInt(9);
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/** @return all rows, ordered by material */
	public List<Row> readAll() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY material");
		List<Row> rows = new ArrayList<Row>();
		for (int row = 0; row < Math.max(0, rowCount); row++) rows.add(new Row(material[row], colour[row], gloss[row], wetness[row], smoothness[row], hardness[row], temperature[row], sound[row], smell[row]));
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
		return SqlRows.row(row.material, row.colour, row.gloss, row.wetness, row.smoothness, row.hardness, row.temperature, row.sound, row.smell);
	}
}
