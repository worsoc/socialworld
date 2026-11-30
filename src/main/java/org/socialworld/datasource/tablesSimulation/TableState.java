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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * @author Mathias Sikos
 *
 */
public class TableState extends Table {

	public final  String 	ALL_COLUMNS 		=	" id, array_nr, attrib_nr, value ";
	public final  int 		SELECT_ALL_COLUMNS 	= 1;
	
	int id[];
	int array_nr[];
	int attrib_nr[];
	int value[];

	@Override
	protected String getTableName() {
		return "sw_attribute";
	}

	@Override
	protected String getSelectList(int selectList) {
		switch (selectList) {
		case SELECT_ALL_COLUMNS:
			return  ALL_COLUMNS;
		default:
			return ALL_COLUMNS;
		}
	}

	@Override
	public void select(String statement) {
		ResultSet rs;
		
		rs = connection.executeQuery(statement);
		
		
		switch (selectList) {
		
		case SELECT_ALL_COLUMNS:
			selectAllColumns(rs);			

			break;
		default:
			selectAllColumns(rs);			
		}

		setPK1(id);
		setPK2(array_nr);
	}

	public void insert(int id, int array_nr, int attribs[]) {
		String statement;
		int i;
		int count;
			
		if (( id > 0) & (array_nr > 0) )  {
	
				
				count = attribs.length;
				
				for (i = 1; i <= count; i++) {
					statement = "INSERT INTO sw_attribute (id, array_nr, attrib_nr, value ) VALUES ("
								+ id + ", " + array_nr + ", " + i + ", " + attribs[i-1] + ")";
					insert(statement);
				}
					
		}
	}

	/** The array of the attributes an animal or a human has (LoadAnimal reads array_nr 1). */
	public static final int ARRAY_NR_ATTRIBUTES = 1;

	/**
	 * @return one value list per attribute (attrib_nr from 1), IDs not above 0 left out
	 */
	static List<String> rows(Map<Integer, int[]> attributesByID) {
		List<String> rows = new ArrayList<String>();
		for (Map.Entry<Integer, int[]> entry : attributesByID.entrySet()) {
			if (entry.getKey() <= 0 || entry.getValue() == null) continue;
			for (int i = 0; i < entry.getValue().length; i++)
				rows.add(SqlRows.row(entry.getKey(), ARRAY_NR_ATTRIBUTES, i + 1, entry.getValue()[i]));
		}
		return rows;
	}

	/** Writes the attributes of many objects in blocks (save concept, step 5, 2026-11-30). */
	public void insert(Map<Integer, int[]> attributesByID) {
		insertRows(ALL_COLUMNS, rows(attributesByID), "");
	}

	/**
	 * @param rows id, attrib_nr (from 1), value
	 * @return per id the array of its values, as long as its highest attrib_nr; a missing attrib_nr stays 0
	 */
	static Map<Integer, int[]> toArrays(List<int[]> rows) {
		Map<Integer, Integer> lengths = new LinkedHashMap<Integer, Integer>();
		for (int[] row : rows) if (row[1] > 0) lengths.merge(row[0], row[1], Math::max);
		Map<Integer, int[]> byID = new LinkedHashMap<Integer, int[]>();
		for (Map.Entry<Integer, Integer> entry : lengths.entrySet()) byID.put(entry.getKey(), new int[entry.getValue()]);
		for (int[] row : rows) if (row[1] > 0) byID.get(row[0])[row[1] - 1] = row[2];
		return byID;
	}

	/** Loading the world (step 7a, 2026-11-30): the attribute arrays (array_nr 1) of all objects. */
	public Map<Integer, int[]> selectAttributeArrays() {
		select(SELECT_ALL_COLUMNS, " WHERE array_nr = " + ARRAY_NR_ATTRIBUTES, " ORDER BY id, attrib_nr");
		List<int[]> rows = new ArrayList<int[]>();
		for (int i = 0; i < rowCount && i < id.length; i++) rows.add(new int[] {id[i], attrib_nr[i], value[i]});
		return toArrays(rows);
	}

	public void update(int id, int array_nr, int attrib_nr, int value) {
		String statement;
		
		if ( (id > 0) & (array_nr > 0) & (attrib_nr > 0) ) {
			
			statement 	= "UPDATE sw_attribute SET " +
					"value = " + value +
					" WHERE id = " + id + " AND array_nr = " + array_nr + " AND attrib_nr = " + attrib_nr;
			
			update(statement);
		}
	}	

	public void delete(int id,  int array_nr) {
		String statement;
			
		if  ((id > 0) & (array_nr > 0)) {
	
			statement 	= "DELETE FROM sw_attribute WHERE id = " + id + " AND array_nr = " + array_nr;
			
			delete(statement);
		}
	}

	private void selectAllColumns(ResultSet rs) {
		int row = 0;
		id = new int[rowCount];
		array_nr = new int[rowCount];
		attrib_nr = new int[rowCount];
		value = new int[rowCount];

		try {
			while (rs.next()) {
				
				id[row] = rs.getInt(1);
				array_nr[row] = rs.getInt(2);
				attrib_nr[row] = rs.getInt(3);
				value[row] = rs.getInt(4);
				
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}

	}

	public int[] getAttributes() {
		return value;
	}
	
}
