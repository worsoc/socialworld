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
 * sw_objectdirection (save concept L3, D11, step 2, 2026-11-29): one row per object and kind of direction.
 * x, y, z the unit vector, power its strength (for velocities in mm/s).
 */
public class TableObjectDirection extends Table {

	public final  String 	ALL_COLUMNS 		=	" id, kind, x, y, z, power ";

	/** StateSimulationObject.directionMove */
	public static final int KIND_MOVE = 1;
	/** StateSimulationObject.velocityActive */
	public static final int KIND_VELOCITY_ACTIVE = 2;
	/** StateSimulationObject.velocityPassive */
	public static final int KIND_VELOCITY_PASSIVE = 3;
	/** StateAnimal.directionChest */
	public static final int KIND_CHEST = 4;
	/** StateAnimal.directionActiveMove */
	public static final int KIND_ACTIVE_MOVE = 5;
	/** StateSeer.directionView (whether the view is kept here or in swstate_seer is decided when loading is built) */
	public static final int KIND_VIEW = 6;

	/** One direction of one object. */
	public static final class Row {
		public final int id;
		public final int kind;
		public final float x;
		public final float y;
		public final float z;
		public final float power;

		public Row(int id, int kind, float x, float y, float z, float power) {
			this.id = id;
			this.kind = kind;
			this.x = x;
			this.y = y;
			this.z = z;
			this.power = power;
		}
	}

	int id[];
	int kind[];
	float x[];
	float y[];
	float z[];
	float power[];

	@Override
	protected String getTableName() {
		return "sw_objectdirection";
	}

	@Override
	protected String getSelectList(int selectList) {
		return ALL_COLUMNS;
	}

	@Override
	public void select(String statement) {
		ResultSet rs = connection.executeQuery(statement);
		id = new int[rowCount];
		kind = new int[rowCount];
		x = new float[rowCount];
		y = new float[rowCount];
		z = new float[rowCount];
		power = new float[rowCount];
		int row = 0;
		try {
			while (rs.next()) {
				id[row] = rs.getInt(1);
				kind[row] = rs.getInt(2);
				x[row] = rs.getFloat(3);
				y[row] = rs.getFloat(4);
				z[row] = rs.getFloat(5);
				power[row] = rs.getFloat(6);
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}
		setPK1(id);
		setPK2(kind);
	}

	/** @return one value list per direction, IDs not above 0 left out */
	static List<String> rows(List<Row> directions) {
		List<String> rows = new ArrayList<String>();
		for (Row d : directions) {
			if (d.id > 0) rows.add(SqlRows.row(d.id, d.kind, d.x, d.y, d.z, d.power));
		}
		return rows;
	}

	/** Writes many directions in blocks. */
	public void insert(List<Row> directions) {
		insertRows(ALL_COLUMNS, rows(directions), "");
	}

	/** Loading the world (step 7a, 2026-11-30): all rows. */
	public List<Row> selectAllRows() {
		select(1, "", " ORDER BY id, kind");
		List<Row> rows = new ArrayList<Row>();
		for (int i = 0; i < rowCount && i < id.length; i++) rows.add(new Row(id[i], kind[i], x[i], y[i], z[i], power[i]));
		return rows;
	}

	public float getX(int index) {
		return x[index];
	}

	public float getY(int index) {
		return y[index];
	}

	public float getZ(int index) {
		return z[index];
	}

	public float getPower(int index) {
		return power[index];
	}
}
