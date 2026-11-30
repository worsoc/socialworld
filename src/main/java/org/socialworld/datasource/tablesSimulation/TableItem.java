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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * sw_item (save concept L8, step 2, 2026-11-29): the values only items have; for now the side
 * (ordinal of EnumSide: 0 none, 1 left, 2 right).
 */
public class TableItem extends Table {

	public final  String 	ALL_COLUMNS 		=	" id, side ";

	int id[];
	int side[];

	@Override
	protected String getTableName() {
		return "sw_item";
	}

	@Override
	protected String getSelectList(int selectList) {
		return ALL_COLUMNS;
	}

	@Override
	public void select(String statement) {
		ResultSet rs = connection.executeQuery(statement);
		id = new int[rowCount];
		side = new int[rowCount];
		int row = 0;
		try {
			while (rs.next()) {
				id[row] = rs.getInt(1);
				side[row] = rs.getInt(2);
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}
		setPK1(id);
	}

	/** @return one value list per item, IDs not above 0 left out */
	static List<String> rows(Map<Integer, Integer> sideByID) {
		List<String> rows = new ArrayList<String>();
		for (Map.Entry<Integer, Integer> entry : sideByID.entrySet()) {
			if (entry.getKey() > 0) rows.add(SqlRows.row(entry.getKey(), entry.getValue()));
		}
		return rows;
	}

	/** Writes the side of many items in blocks. */
	public void insert(Map<Integer, Integer> sideByID) {
		insertRows(ALL_COLUMNS, rows(sideByID), "");
	}

	/** Loading the world (step 7a, 2026-11-30): the side of every item, by its ID. */
	public Map<Integer, Integer> selectAllSides() {
		select(1, "", " ORDER BY id");
		Map<Integer, Integer> sides = new LinkedHashMap<Integer, Integer>();
		for (int i = 0; i < rowCount && i < id.length; i++) sides.put(id[i], side[i]);
		return sides;
	}

	public int getSide(int index) {
		return side[index];
	}
}
