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
import java.util.List;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * sw_item_place (save concept L7, D3, D13, step 2, 2026-11-29): the connections seen from the items. An item has
 * at most one holder (carrier or container); connection is the index of ConnectionType (0 inside, 4 carried, ...),
 * the offset to the holder in mm. The same facts seen from the human are in sw_inventory; loading compares both.
 */
public class TableItemPlace extends Table {

	public final  String 	ALL_COLUMNS 		=	" item_id, holder_id, connection, offsetX, offsetY, offsetZ ";

	/** One row of sw_item_place. */
	public static final class Row {
		public final int itemID;
		public final int holderID;
		public final int connection;
		public final float offsetX;
		public final float offsetY;
		public final float offsetZ;

		public Row(int itemID, int holderID, int connection, float offsetX, float offsetY, float offsetZ) {
			this.itemID = itemID;
			this.holderID = holderID;
			this.connection = connection;
			this.offsetX = offsetX;
			this.offsetY = offsetY;
			this.offsetZ = offsetZ;
		}
	}

	int itemID[];
	int holderID[];
	int connectionType[];
	float offsetX[];
	float offsetY[];
	float offsetZ[];

	@Override
	protected String getTableName() {
		return "sw_item_place";
	}

	@Override
	protected String getSelectList(int selectList) {
		return ALL_COLUMNS;
	}

	@Override
	public void select(String statement) {
		ResultSet rs = connection.executeQuery(statement);
		itemID = new int[rowCount];
		holderID = new int[rowCount];
		connectionType = new int[rowCount];
		offsetX = new float[rowCount];
		offsetY = new float[rowCount];
		offsetZ = new float[rowCount];
		int row = 0;
		try {
			while (rs.next()) {
				itemID[row] = rs.getInt(1);
				holderID[row] = rs.getInt(2);
				connectionType[row] = rs.getInt(3);
				offsetX[row] = rs.getFloat(4);
				offsetY[row] = rs.getFloat(5);
				offsetZ[row] = rs.getFloat(6);
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}
		setPK1(itemID);
	}

	/** @return one value list per row, rows with an item or holder not above 0 left out */
	static List<String> rows(List<Row> places) {
		List<String> rows = new ArrayList<String>();
		for (Row p : places) {
			if (p.itemID > 0 && p.holderID > 0)
				rows.add(SqlRows.row(p.itemID, p.holderID, p.connection, p.offsetX, p.offsetY, p.offsetZ));
		}
		return rows;
	}

	/** Writes many rows in blocks. */
	public void insert(List<Row> places) {
		insertRows(ALL_COLUMNS, rows(places), "");
	}

	/** Loading the world (step 7a, 2026-11-30): all rows. */
	public List<Row> selectAllRows() {
		select(1, "", " ORDER BY item_id");
		List<Row> rows = new ArrayList<Row>();
		for (int i = 0; i < rowCount && i < itemID.length; i++) {
			rows.add(new Row(itemID[i], holderID[i], connectionType[i], offsetX[i], offsetY[i], offsetZ[i]));
		}
		return rows;
	}

	public int getItemID(int index) {
		return itemID[index];
	}

	public int getHolderID(int index) {
		return holderID[index];
	}

	public int getConnection(int index) {
		return connectionType[index];
	}

	public float getOffsetX(int index) {
		return offsetX[index];
	}

	public float getOffsetY(int index) {
		return offsetY[index];
	}

	public float getOffsetZ(int index) {
		return offsetZ[index];
	}
}
