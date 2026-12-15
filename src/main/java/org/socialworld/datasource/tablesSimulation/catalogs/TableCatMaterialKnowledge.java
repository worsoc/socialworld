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
 * swcat_materialknowledge, the image of material_knowledge.csv (concept appearance and features 7b.6, build plan M11
 * N3, 2026-12-15): the materials a character knows at the start, one row per character and material (index in
 * Material); character 0 stands for everyone ("*" in the file). A start catalog (K9): read only when a world is
 * created. Only the DCT writes it ("Kataloge in DB"). Edit the file, not the table.
 */
public class TableCatMaterialKnowledge extends Table {

	public static final String TABLE_NAME = "swcat_materialknowledge";
	static final String COLUMNS = "character_no, material";

	/** The character number of the row that everyone knows. */
	public static final int EVERYONE = 0;

	/** One row of the table. */
	public static final class Row {
		public final int characterNo;
		public final int material;

		public Row(int characterNo, int material) {
			this.characterNo = characterNo;
			this.material = material;
		}
	}

	private int[] characterNo;
	private int[] material;

	public TableCatMaterialKnowledge() {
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
		characterNo = new int[Math.max(0, rowCount)];
		material = new int[Math.max(0, rowCount)];
		if (rs == null) return;
		try {
			while (rs.next()) {
				characterNo[row] = rs.getInt(1);
				material[row] = rs.getInt(2);
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/** @return all rows, ordered by character_no and material */
	public List<Row> readAll() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY character_no, material");
		List<Row> rows = new ArrayList<Row>();
		for (int row = 0; row < Math.max(0, rowCount); row++) rows.add(new Row(characterNo[row], material[row]));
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

	/** @return the value list of one row, e.g. "(31, 2)" */
	static String valuesOf(Row row) {
		return SqlRows.row(row.characterNo, row.material);
	}
}
