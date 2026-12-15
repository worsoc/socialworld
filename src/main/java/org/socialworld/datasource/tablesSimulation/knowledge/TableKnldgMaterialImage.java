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
package org.socialworld.datasource.tablesSimulation.knowledge;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;
import org.socialworld.knowledge.MaterialImages;

/**
 * swknldg_materialimage, the images of the materials of the beings (concept appearance and features 7b.6, build plan
 * M11 N6, 2026-12-15): one row per being, material, criterion and value with its count. The encounters with a material
 * stand under the criterion material with the index of the material as value. Material and criterion are the indexes
 * of Material and KnowledgeFact_Criterion. Knowledge of a single being (prefix swknldg_, with object_id); the start of
 * a new world empties it and writes it whole.
 */
public class TableKnldgMaterialImage extends Table {

	public static final String TABLE_NAME = "swknldg_materialimage";
	static final String COLUMNS = "object_id, material, criterion, value, count";

	/** One row of the table. */
	public static final class Row {
		public final int objectID;
		public final int material;
		public final int criterion;
		public final int value;
		public final double count;

		public Row(int objectID, int material, int criterion, int value, double count) {
			this.objectID = objectID;
			this.material = material;
			this.criterion = criterion;
			this.value = value;
			this.count = count;
		}
	}

	private int[] objectID;
	private int[] material;
	private int[] criterion;
	private int[] value;
	private double[] count;

	public TableKnldgMaterialImage() {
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
		int rows = Math.max(0, rowCount);
		objectID = new int[rows];
		material = new int[rows];
		criterion = new int[rows];
		value = new int[rows];
		count = new double[rows];
		if (rs == null) return;
		try {
			while (rs.next()) {
				objectID[row] = rs.getInt(1);
				material[row] = rs.getInt(2);
				criterion[row] = rs.getInt(3);
				value[row] = rs.getInt(4);
				count[row] = rs.getDouble(5);
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/** @return all rows, ordered by object_id, material, criterion and value */
	public List<Row> readAll() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY object_id, material, criterion, value");
		List<Row> rows = new ArrayList<Row>();
		for (int row = 0; row < Math.max(0, rowCount); row++) {
			rows.add(new Row(objectID[row], material[row], criterion[row], value[row], count[row]));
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

	/** @return the rows of the images of one being */
	public static List<Row> rowsOf(int objectID, MaterialImages images) {
		List<Row> rows = new ArrayList<Row>();
		for (MaterialImages.Entry entry : images.entries()) {
			rows.add(new Row(objectID, entry.material.getIndex(), entry.criterion.getIndex(), entry.value, entry.count));
		}
		return rows;
	}

	/** @return the value list of one row, e.g. "(1, 2, 0, 412, 1.0)" */
	static String valuesOf(Row row) {
		return SqlRows.row(row.objectID, row.material, row.criterion, row.value, row.count);
	}
}
