/*
* Social World
* Copyright (C) 2015  Mathias Sikos
* Written with the assistance of Claude (Anthropic), 2026
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.  
*
* or see http://www.gnu.org/licenses/gpl-2.0.html
*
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
public class TablePosition extends Table {

	public final  String 	ALL_COLUMNS 		= " pos_id, x, y, z, locBase9, locBase25 ";

	public final  String 	COLUMNS_XYZ			= "  x, y, z ";
	public final  int 		SELECT_COLUMNS_XYZ 	= 2;

	public final  String 	COLUMNS_LOCBASE9			= " locBase9 ";
	public final  int 		SELECT_COLUMNS_LOCBASE9 	= 3;

	public final  String 	COLUMNS_LOCBASE25			= " locBase25 ";
	public final  int 		SELECT_COLUMNS_LOCBASE25 	= 4;

	int pos_id[];
	int x[];
	int y[];
	int z[];
	int locBase9[];
	
	String locBase25[];

	/** One position as saving the world writes it (save concept D5, D8, step 2, 2026-11-29): whole mm. */
	public static final class Row {
		public final int posID;
		public final int x;
		public final int y;
		public final int z;
		public final int locBase9;
		public final String locBase25;

		public Row(int posID, int x, int y, int z, int locBase9, String locBase25) {
			this.posID = posID;
			this.x = x;
			this.y = y;
			this.z = z;
			this.locBase9 = locBase9;
			this.locBase25 = locBase25;
		}
	}

	/** @return a coordinate of the simulation (float, mm) in whole millimeters, rounded (save concept D5) */
	public static int toMillimeters(float coordinate) {
		return Math.round(coordinate);
	}

	@Override
	protected  String getTableName() {
		return "sw_position";
	}

	@Override
	protected  String getSelectList(int selectList) {
		switch (selectList) {
		case SELECT_ALL_COLUMNS:
			return  ALL_COLUMNS;
		case SELECT_COLUMNS_XYZ:
			return  COLUMNS_XYZ;
		case SELECT_COLUMNS_LOCBASE9:
			return  COLUMNS_LOCBASE9;
		case SELECT_COLUMNS_LOCBASE25:
			return  COLUMNS_LOCBASE25;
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
			selectAllColumns( rs);
			break;

		case SELECT_COLUMNS_XYZ:
			x = new int[rowCount];
			y = new int[rowCount];
			z = new int[rowCount];

			try {
				while (rs.next()) {
					
					x[row] = rs.getInt(1);
					y[row] = rs.getInt(2);
					z[row] = rs.getInt(3);
						
					row++;
				}
			}
			catch (SQLException e) {
				e.printStackTrace();
				return;
			}

			break;

		case SELECT_COLUMNS_LOCBASE9:
			locBase9 = new int[rowCount];
			
			try {
				while (rs.next()) {
					
					locBase9[row] = rs.getInt(1);
					row++;
				}
			}
			catch (SQLException e) {
				e.printStackTrace();
				return;
			}

			break;

		case SELECT_COLUMNS_LOCBASE25:
			locBase25 = new String[rowCount];
			
			try {
				while (rs.next()) {
					
					locBase25[row] = rs.getString(1);
					row++;
				}
			}
			catch (SQLException e) {
				e.printStackTrace();
				return;
			}

			break;

		default:
			selectAllColumns( rs);
		}
		setPK1(pos_id);
		
	}

	public void insert(int pos_id, int x, int y, int z, int locBase9, String locBase25) {
		String statement;
			
		if (pos_id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";

			statement 	= "INSERT INTO sw_position (pos_id, x, y, z, locBase9, locBase25) VALUES (" + 
					pos_id + ", " + x + ", " + y + ", " + z + ", " + locBase9 + ", '" + locBase25 + "')";
			
			insert(statement);
		}
	}
	
	public void insert(int pos_id, int x, int y, int z) {
		String statement;
			
		if (pos_id > 0) {
			
			statement 	= "INSERT INTO sw_position (pos_id, x, y, z) VALUES (" + 
					pos_id + ", " + x + ", " + y + ", " + z + ")";
			
			insert(statement);
		}
	}

	public void insert(int pos_id, int locBase9, String locBase25) {
		String statement;
			
		if (pos_id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";

			statement 	= "INSERT INTO sw_position (pos_id, locBase9, locBase25) VALUES (" + 
					pos_id + ", " + locBase9 + ", '" + locBase25 + "')";
			
			insert(statement);
		}
	}

	public void update(int pos_id, int x, int y, int z, int locBase9, String locBase25) {
		String statement;
			
		if (pos_id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";

			statement 	= "UPDATE sw_position SET " +
					"x = " + x  + ", " +
					"y = " + y  + ", " +
					"z = " + z  + ", " +
					"locBase9 = " + locBase9 + ", " +
					"locBase25 = '" + locBase25 + "' " +
					"WHERE pos_id = " + pos_id  ;
			
			update(statement);
		}
	}

	public void update(int pos_id, int x, int y, int z) {
		String statement;
			
		if (pos_id > 0) {
	

			statement 	= "UPDATE sw_position SET " +
					"x = " + x  + ", " +
					"y = " + y  + ", " +
					"z = " + z  + " " +
					"WHERE pos_id = " + pos_id  ;
			
			update(statement);
		}
	}
	
	public void update(int pos_id,  int locBase9, String locBase25) {
		String statement;
			
		if (pos_id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";

			statement 	= "UPDATE sw_position SET " +
					"locBase9 = " + locBase9 + ", " +
					"locBase25 = '" + locBase25 + "' " +
					"WHERE pos_id = " + pos_id  ;
			
			update(statement);
		}
	}

	public void update(int pos_id,  int locBase9) {
		String statement;
			
		if (pos_id > 0) {

			statement 	= "UPDATE sw_position SET " +
					"locBase9 = " + locBase9 + " " +
					"WHERE pos_id = " + pos_id  ;
			
			update(statement);
		}
	}

	public void update(int pos_id,   String locBase25) {
		String statement;
			
		if (pos_id > 0) {
	
			if (locBase25 == null) locBase25 = "NULL";

			statement 	= "UPDATE sw_position SET " +
					"locBase25 = '" + locBase25 + "' " +
					"WHERE pos_id = " + pos_id  ;
			
			update(statement);
		}
	}

	public void delete(int pos_id) {
		String statement;
			
		if (pos_id > 0) {
	
			statement 	= "DELETE FROM sw_position WHERE pos_id = " + pos_id  ;
			
			delete(statement);
		}
	}

	/** @return one value list per position, pos_id not above 0 left out */
	static List<String> rows(List<Row> positions) {
		List<String> rows = new ArrayList<String>();
		for (Row p : positions) {
			if (p.posID > 0) rows.add(SqlRows.row(p.posID, p.x, p.y, p.z, p.locBase9, p.locBase25));
		}
		return rows;
	}

	/** Writes many positions in blocks (save concept, step 2, 2026-11-29). */
	public void insert(List<Row> positions) {
		insertRows(ALL_COLUMNS, rows(positions), "");
	}

	/** Deletes the positions with these pos_id in blocks, e.g. those of the objects before saving the world anew. */
	public void delete(List<Integer> posIDs) {
		deleteRows("pos_id", posIDs);
	}

	/** @return the pos_id the next position gets: the highest + 1 (D8: own numbers, not the objectID) */
	public int getNewPosID() {
		return getNewID("pos_id");
	}

	private void selectAllColumns(ResultSet rs) {
		int row = 0;
		
		pos_id = new int[rowCount];
		x = new int[rowCount];
		y = new int[rowCount];
		z = new int[rowCount];
		locBase9 = new int[rowCount];
		
		locBase25 = new String[rowCount];

		try {
			while (rs.next()) {
				
				pos_id[row] = rs.getInt(1);
				x[row] = rs.getInt(2);
				y[row] = rs.getInt(3);
				z[row] = rs.getInt(4);
				locBase9[row] = rs.getInt(5);

				locBase25[row] = rs.getString(6);
				
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}
		
	}
	
	
	/** Loading the world (step 7a, 2026-11-30): the positions sw_object points to, not those of other things. */
	public List<Row> selectRowsOfObjects() {
		select(SELECT_ALL_COLUMNS, " WHERE pos_id IN (SELECT position FROM sw_object WHERE position IS NOT NULL)", " ORDER BY pos_id");
		List<Row> rows = new ArrayList<Row>();
		for (int i = 0; i < rowCount && i < pos_id.length; i++) {
			rows.add(new Row(pos_id[i], x[i], y[i], z[i], locBase9[i], locBase25[i]));
		}
		return rows;
	}

	public int getX(int index) {
		return x[index];
	}
	
	public int getY(int index) {
		return y[index];
	}

	public int getZ(int index) {
		return z[index];
	}
	
	public int getLocBase9(int index) {
		return locBase9[index];
	}

	public String getLocBase25(int index) {
		return locBase25[index];
	}

}
