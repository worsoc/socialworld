/*
* Social World
* Copyright (C) 2022  Mathias Sikos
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
package org.socialworld.datasource.tablesSimulation.propertySets;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.ColourSet;

public class TableColourSet extends TableSet {

	public final  String 	ALL_COLUMNS 		=	" colour_set_id, lfd_nr, colour, share ";

	// 4000 since 2026-12-14 (appearance build plan B3.3, F2): the old sets 0 .. 44, the natural colour sets 100 .. 1999
	// with the IDs of their surface sets, the palette sets from 2000 on
	private final int COLOUR_SETS_ARRAY_MAX_COUNT = 4000;
	
	private static TableColourSet instance;
	
	private ColourSet[] colourSets;
	
	int colour_set_id[];
	int lfd_nr[];
	int colour[];
	int share[];

	public static TableColourSet getInstance() {
		if (instance == null) {
				instance = new TableColourSet();
		}
		return instance;
	}

	private TableColourSet() {
		colourSets = new ColourSet[COLOUR_SETS_ARRAY_MAX_COUNT];
		load();
	}
	
	@Override
	protected String getTableName() {
		return "swset_colour";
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

		setPK1(colour_set_id);
		setPK2(lfd_nr);

	}
	private void selectAllColumns(ResultSet rs) {
		int row = 0;
		colour_set_id = new int[rowCount];
		lfd_nr = new int[rowCount];
		colour = new int[rowCount];
		share = new int[rowCount];

		try {
			while (rs.next()) {
				
				colour_set_id[row] = rs.getInt(1);
				lfd_nr[row] = rs.getInt(2);
				colour[row] = rs.getInt(3);
				share[row] = rs.getInt(4);
				
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}

	}

	public void insert(int colour_set_id, int lfd_nr, int colour,  int share) {
		String statement;
			
		if (colour_set_id >= 0 && lfd_nr > 0) {
			
			statement 	= "INSERT INTO " + getTableName() + " (" + ALL_COLUMNS + ") VALUES (" 
					+ colour_set_id  + ", " + lfd_nr + ", " + colour + ", " + share + ")";
			
			insert(statement);
		}
	}
	
	public void updateColour( int colour_set_id, int lfd_nr, int colour) {
		String statement;
			
		if (colour_set_id >= 0 && lfd_nr > 0) {
	

			statement 	= "UPDATE " + getTableName() + " SET " +
					"colour = " + colour  + " " +
					"WHERE colour_set_id = " + colour_set_id  + " and lfd_nr = " + lfd_nr ;
			
			update(statement);
		}
	}
	

	public void updateShare( int colour_set_id, int lfd_nr, int share) {
		String statement;
			
		if (colour_set_id >= 0 && lfd_nr > 0) {
	

			statement 	= "UPDATE " + getTableName() + " SET " +
					"share = " + share  + " " +
					"WHERE colour_set_id = " + colour_set_id  + " and lfd_nr = " + lfd_nr ;
			
			update(statement);
		}
	}

	public int getColour(int index) {
		return colour[index];
	}

	public int getShare(int index) {
		return share[index];
	}
	
/*
	public ColourSet getColourSet(int colour_set_id) {
		select(SELECT_ALL_COLUMNS, " WHERE colour_set_id = " + colour_set_id, " ORDER BY lfd_nr"); 
		ColourSet colourSet = new ColourSet();
		for (int row = 0; row < lfd_nr.length; row++) {
				colourSet.add(Colour.getName(colour[row]), share[row]);
		}
		return colourSet;
	}
*/
	public ColourSet getColourSet(int colour_set_id) {
		// < and an empty place gives nothing, like TableMaterialSet (2026-12-14, B3.3): with <= the ID 4000 would have
		// been out of the array, and the places between the ranges are empty
		if (colour_set_id >= 0 && colour_set_id < colourSets.length && colourSets[colour_set_id] != null) {
			return colourSets[colour_set_id];
		}
		return ColourSet.getObjectNothing();
	}

	/**
	 * Deletes the sets from firstSetID up to lastSetID, both included (2026-12-14, B3.4: "Farbpaletten aus Katalog"
	 * writes the natural colour sets and the palette sets anew, the old sets below 100 stay).
	 */
	public void deleteSetIDs(int firstSetID, int lastSetID) {
		delete("DELETE FROM " + getTableName() + " WHERE colour_set_id BETWEEN " + firstSetID + " AND " + lastSetID);
	}

	private void load() {
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT) System.out.println("Erstellen SimObj > TableColourSet.load() Start " + ActualTime.asTime().toString());
		long lockingID = lockWithWait();
		int id = 0;
		int lastID = 0;
		int colour;
		int share;
		ColourSet colourSet = new ColourSet();
		
		select(SELECT_ALL_COLUMNS, "", " ORDER BY colour_set_id, lfd_nr"); 
		
		if (lfd_nr.length > 0) {
			for (int row = 0; row < lfd_nr.length; row++) {
				id  = this.colour_set_id[row];
				// a set behind the array is left out instead of breaking the load (2026-12-14, like TableMaterialSet)
				if (id >= colourSets.length) break;
				if (id > lastID) {
					colourSets[lastID] = colourSet;
					lastID = id;
					colourSet = new ColourSet();
				}
				colour = this.colour[row];
				share = this.share[row];
				colourSet.add(Colour.getName(colour), share);
			}
			// the last set read: lastID is the ID of the set being collected, also after a break
			colourSets[lastID] = colourSet;
		}
		
		unlock(lockingID);
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT) System.out.println("Erstellen SimObj > TableColourSet.load() Ende " + ActualTime.asTime().toString());
	}
}
