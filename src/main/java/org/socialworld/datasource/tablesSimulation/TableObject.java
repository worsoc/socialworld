/*
 * Social World
 * Copyright (C) 2015  Mathias Sikos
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
 * @author Mathias Sikos
 *
 */
public class TableObject extends Table {
	
	// class_id, mass, volume and matrix_func_id since the save concept (step 2, 2026-11-29), at the end so the old
	// columns keep their numbers
	public final  String 	ALL_COLUMNS 		= " id, type, position, state2act, locBase9, locBase25, class_id, mass, volume, matrix_func_id ";
	public final  int 		SELECT_ALL_COLUMNS 	= 1;

	public final  String 	COLUMNS_ID_TYPE 		= " id, type ";
	public final  int 		SELECT_COLUMNS_ID_TYPE 	= 2;

	int id[];
	int type[];
	int position[];
	int state2act[];
	int locBase9[];
	
	String locBase25[];

	int classID[];
	float mass[];
	float volume[];
	int matrixFuncID[];

	/** The columns that saving the world writes into an existing row (save concept, step 2, 2026-11-29). */
	static final String WORLD_COLUMNS = "id, type, class_id, position, state2act, mass, volume, matrix_func_id, locBase9, locBase25";

	/**
	 * One object as saving the world writes it; 0 for class, position or matrix means NULL. The matrix is the func_id
	 * of the attribute calculation matrix in swpool_matrix (the matrix itself stays in the pool, concept D14).
	 */
	public static final class WorldRow {
		public final int id;
		public final int type;
		public final int classID;
		public final int position;
		public final int state2act;
		public final float mass;
		public final float volume;
		public final int matrixFuncID;
		public final int locBase9;
		public final String locBase25;

		public WorldRow(int id, int type, int classID, int position, int state2act, float mass, float volume,
				int matrixFuncID, int locBase9, String locBase25) {
			this.id = id;
			this.type = type;
			this.classID = classID;
			this.position = position;
			this.state2act = state2act;
			this.mass = mass;
			this.volume = volume;
			this.matrixFuncID = matrixFuncID;
			this.locBase9 = locBase9;
			this.locBase25 = locBase25;
		}
	}

	@Override
	protected String getTableName() {
		return "sw_object";
	}

	@Override
	protected String getSelectList(int selectList) {
		switch (selectList) {
		case SELECT_ALL_COLUMNS:
			return  ALL_COLUMNS;
		case SELECT_COLUMNS_ID_TYPE:
			return  COLUMNS_ID_TYPE;
		default:
			return ALL_COLUMNS;
		}
	}

	@Override
	public void select(String statement) {
		ResultSet rs;
		int row = 0;
		
		rs = connection.executeQuery(statement);
		
		
		switch (selectList) {
		
		case SELECT_ALL_COLUMNS:
			selectAllColumns(rs);
			break;

		case SELECT_COLUMNS_ID_TYPE:
			id = new int[rowCount];
			type = new int[rowCount];

			try {
				while (rs.next()) {
					
					id[row] = rs.getInt(1);
					type[row] = rs.getInt(2);
					row++;
				}
			}
			catch (SQLException e) {
				e.printStackTrace();
				return;
			}

			break;


		default:
			selectAllColumns(rs);
		}

		setPK1(id);
	}

	private void selectAllColumns(ResultSet rs) {
		int row = 0;
		id = new int[rowCount];
		type = new int[rowCount];
		position = new int[rowCount];
		state2act = new int[rowCount];
		locBase9 = new int[rowCount];
		locBase25 = new String[rowCount];
		classID = new int[rowCount];
		mass = new float[rowCount];
		volume = new float[rowCount];
		matrixFuncID = new int[rowCount];

		try {
			while (rs.next()) {
				id[row] = rs.getInt(1);
				type[row] = rs.getInt(2);
				position[row] = rs.getInt(3);
				state2act[row] = rs.getInt(4);
				locBase9[row] = rs.getInt(5);
				locBase25[row] = rs.getString(6);
				classID[row] = rs.getInt(7);
				mass[row] = rs.getFloat(8);
				volume[row] = rs.getFloat(9);
				matrixFuncID[row] = rs.getInt(10);
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @return one value list per object; 0 for class, position or matrix becomes NULL (foreign keys), IDs not above 0
	 *         left out
	 */
	static List<String> worldRows(List<WorldRow> objects) {
		List<String> rows = new ArrayList<String>();
		for (WorldRow o : objects) {
			if (o.id <= 0) continue;
			rows.add(SqlRows.row(o.id, o.type, o.classID > 0 ? o.classID : null, o.position > 0 ? o.position : null,
					o.state2act, o.mass, o.volume, o.matrixFuncID > 0 ? o.matrixFuncID : null, o.locBase9, o.locBase25));
		}
		return rows;
	}

	/**
	 * Saving the world (save concept, step 2, 2026-11-29): writes the objects in blocks; a row that is there already
	 * (the dummies of FillObject) is overwritten, a missing one is added.
	 */
	public void saveWorld(List<WorldRow> objects) {
		insertRows(WORLD_COLUMNS, worldRows(objects),
				SqlRows.onDuplicateKeyUpdate("type", "class_id", "position", "state2act", "mass", "volume", "matrix_func_id",
						"locBase9", "locBase25"));
	}

	/**
	 * Empties the columns that saving writes, in all rows; the rows themselves stay, the other tables refer to them.
	 * Afterwards no row points to a position any more, so the positions of the objects can be deleted.
	 */
	public void clearWorldColumns() {
		update("UPDATE sw_object SET class_id = NULL, position = NULL, state2act = NULL, mass = NULL, volume = NULL, "
				+ "matrix_func_id = NULL, locBase9 = NULL, locBase25 = NULL");
	}

	/** @return the pos_id of every object that has a position; read before clearWorldColumns, to delete them after */
	public List<Integer> selectPositionIDs() {
		List<Integer> ids = new ArrayList<Integer>();
		ResultSet rs = connection.executeQuery("SELECT position FROM sw_object WHERE position IS NOT NULL");
		try {
			while (rs.next()) ids.add(rs.getInt(1));
			rs.close();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return ids;
	}

	public void insert(int id, int type, int position, int state2act, int locBase9, String locBase25) {
		String statement;
			
		if (id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";
			
			statement 	= "INSERT INTO sw_object (id, type, position, state2act, locBase9, locBase25) VALUES (" + 
					id + ", " + type + ", " + position + ", " + state2act + ", " + locBase9 + ", '" + locBase25 + "')";
			
			insert(statement);
		}
	}

	/**
	 * Inserts the object only if there is no row with this id yet (INSERT IGNORE): for filling up the ID bands
	 * without deleting what is there (PropertySetCreationTool, FillObject, 2026-11-23).
	 */
	public void insertIfMissing(int id, int type) {
		if ((id > 0) & (type > 0)) {
			insert("INSERT IGNORE INTO sw_object (id, type) VALUES (" + id + ", " + type + ")");
		}
	}

	public void insert(int id, int type) {
		String statement;
			
		if ((id > 0) & (type > 0)) {
			
			statement 	= "INSERT INTO sw_object (id, type) VALUES (" + id + ", " + type + ")";
			
			insert(statement);
		}
	}

	public void update(int id, int type, int position, int state2act, int locBase9, String locBase25) {
		String statement;
			
		if (id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";

			statement 	= "UPDATE sw_object SET " +
					"type = " + type  + ", " +
					"position = " + position  + ", " +
					"state2act = " + state2act  + ", " +
					"locBase9 = " + locBase9 + ", " +
					"locBase25 = '" + locBase25 + "' " +
					"WHERE id = " + id  ;
			
			update(statement);
		}
	}

	public void update(int id,  int position, int locBase9, String locBase25) {
		String statement;
			
		if (id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";

			statement 	= "UPDATE sw_object SET " +
					"position = " + position  + ", " +
					"locBase9 = " + locBase9 + ", " +
					"locBase25 = '" + locBase25 + "' " +
					"WHERE id = " + id  ;
			
			update(statement);
		}
	}

	public void delete(int id) {
		String statement;
			
		if (id > 0) {
	
			statement 	= "DELETE FROM sw_object WHERE id = " + id  ;
			
			delete(statement);
		}
	}

	/**
	 * Loading the world (save concept, step 7a, 2026-11-30): the objects of the saved world, i.e. the rows with a
	 * class; the dummies of FillObject (no class) are left out. NULL reads as 0.
	 */
	public List<WorldRow> selectWorldRows() {
		select(SELECT_ALL_COLUMNS, " WHERE class_id IS NOT NULL", " ORDER BY id");
		List<WorldRow> rows = new ArrayList<WorldRow>();
		for (int i = 0; i < rowCount && i < id.length; i++) {
			rows.add(new WorldRow(id[i], type[i], classID[i], position[i], state2act[i], mass[i], volume[i],
					matrixFuncID[i], locBase9[i], locBase25[i]));
		}
		return rows;
	}

	public int getType(int index) {
		return type[index];
	}
	
	public int getPosition(int index) {
		return position[index];
	}

	public int getState2Act(int index) {
		return state2act[index];
	}
	
	public int _getLocBase9(int index) {
		return locBase9[index];
	}

	public String _getLocBase25(int index) {
		return locBase25[index];
	}

	/** @return the class_id, 0 for NULL */
	public int getClassID(int index) {
		return classID[index];
	}

	/** @return the mass in g, 0 for NULL */
	public float getMass(int index) {
		return mass[index];
	}

	/** @return the volume in cm3, 0 for NULL */
	public float getVolume(int index) {
		return volume[index];
	}

	/** @return the func_id of the matrix in swpool_matrix, 0 for NULL */
	public int getMatrixFuncID(int index) {
		return matrixFuncID[index];
	}

}
