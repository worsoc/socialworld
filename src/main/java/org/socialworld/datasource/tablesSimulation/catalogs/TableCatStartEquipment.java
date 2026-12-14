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
 * swcat_startequipment, the image of equipment.csv (catalogs in the DB, K2, build plan C2, 2026-12-09). The start equipment, one row per piece in the order of StartEquipmentCatalog.Entry: kits resolved, pairs split into left and right, barefoot applied; part and side as numbers of StartEquipmentCatalog.Part and Side, the class as simple name, the material asked for as number (0 for none).
 * Only the DCT writes it ("Kataloge in DB"); the simulation reads it. Edit the file, not the table.
 */
public class TableCatStartEquipment extends Table {

	public static final String TABLE_NAME = "swcat_startequipment";
	static final String COLUMNS = "character_no, lfd_nr, part, class_name, side, material";

	/** One row of the table. */
	public static final class Row {
		public final int characterNo;
		public final int lfdNr;
		public final int part;
		public final String className;
		public final int side;
		public final int material;

		public Row(int characterNo, int lfdNr, int part, String className, int side, int material) {
			this.characterNo = characterNo;
			this.lfdNr = lfdNr;
			this.part = part;
			this.className = className;
			this.side = side;
			this.material = material;
		}
	}

	private int[] character_no;
	private int[] lfd_nr;
	private int[] part;
	private String[] class_name;
	private int[] side;
	private int[] material;

	public TableCatStartEquipment() {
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
		lfd_nr = new int[Math.max(0, rowCount)];
		part = new int[Math.max(0, rowCount)];
		class_name = new String[Math.max(0, rowCount)];
		side = new int[Math.max(0, rowCount)];
		material = new int[Math.max(0, rowCount)];
		if (rs == null) return;
		try {
			while (rs.next()) {
				character_no[row] = rs.getInt(1);
				lfd_nr[row] = rs.getInt(2);
				part[row] = rs.getInt(3);
				class_name[row] = rs.getString(4);
				side[row] = rs.getInt(5);
				material[row] = rs.getInt(6);
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/** @return all rows, ordered by character_no, lfd_nr */
	public List<Row> readAll() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY character_no, lfd_nr");
		List<Row> rows = new ArrayList<Row>();
		for (int row = 0; row < Math.max(0, rowCount); row++) rows.add(new Row(character_no[row], lfd_nr[row], part[row], class_name[row], side[row], material[row]));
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
		return SqlRows.row(row.characterNo, row.lfdNr, row.part, row.className, row.side, row.material);
	}
}
