/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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
package org.socialworld.datasource.tablesSimulation.states;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Dimension;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.ColourSet;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableColourSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableMaterialSet;
import org.socialworld.objects.concrete.StateAppearance;

public class TableStateAppearance extends TableState {
	
	public final  String 	ALL_COLUMNS 		=	" id, width_m, width_mm, height_m, height_mm, depth_m, depth_mm, "
			+ "colour_set_id_1, colour_set_id_2, colour_set_id_3, colour_set_id_4, colour_set_id_5, colour_set_id_6, colour_set_id_7, "
			+ "colour_set_id_8, colour_set_id_9, colour_set_id_10, colour_set_id_11, colour_set_id_12, colour_set_id_13, colour_set_id_14, "
			+ "colour_set_id_15, surface_set_id ";

	private static List<TableStateAppearance> instances = new ArrayList<TableStateAppearance>();

	public static TableStateAppearance getInstance() {
		for ( TableStateAppearance instance : instances) {
			if (!instance.isLocked()) {
				return instance;
			}
		}
		TableStateAppearance newInstance = new TableStateAppearance();
		instances.add(newInstance);
		return newInstance;
	}

	protected TableStateAppearance() {
		
	}
	
	protected short width_m[];
	protected short width_mm[];
	protected short height_m[];
	protected short height_mm[];
	protected short depth_m[];
	protected short depth_mm[];
	protected int colour_set_id_1[];
	protected int colour_set_id_2[];
	protected int colour_set_id_3[];
	protected int colour_set_id_4[];
	protected int colour_set_id_5[];
	protected int colour_set_id_6[];
	protected int colour_set_id_7[];
	protected int colour_set_id_8[];
	protected int colour_set_id_9[];
	protected int colour_set_id_10[];
	protected int colour_set_id_11[];
	protected int colour_set_id_12[];
	protected int colour_set_id_13[];
	protected int colour_set_id_14[];
	protected int colour_set_id_15[];
	// the surface set of the object (appearance build plan B2.6, 2026-12-09), NO_SURFACE_SET for NULL
	protected int surface_set_id[];

	/** surface_set_id is NULL: the object has no surface set (yet). */
	public static final int NO_SURFACE_SET = -1;

	@Override
	protected String getTableName() {
		return "swstate_appearance";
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
	}

	private void selectAllColumns(ResultSet rs) {
		int row = 0;
		id = new int[rowCount];
		width_m = new short[rowCount];
		width_mm = new short[rowCount];
		height_m = new short[rowCount];
		height_mm = new short[rowCount];
		depth_m = new short[rowCount];
		depth_mm = new short[rowCount];
		colour_set_id_1 = new int[rowCount];
		colour_set_id_2 = new int[rowCount];
		colour_set_id_3 = new int[rowCount];
		colour_set_id_4 = new int[rowCount];
		colour_set_id_5 = new int[rowCount];
		colour_set_id_6 = new int[rowCount];
		colour_set_id_7 = new int[rowCount];
		colour_set_id_8 = new int[rowCount];
		colour_set_id_9 = new int[rowCount];
		colour_set_id_10 = new int[rowCount];
		colour_set_id_11 = new int[rowCount];
		colour_set_id_12 = new int[rowCount];
		colour_set_id_13 = new int[rowCount];
		colour_set_id_14 = new int[rowCount];
		colour_set_id_15 = new int[rowCount];
		surface_set_id = new int[rowCount];

		try {
			while (rs.next()) {
				
				id[row] = rs.getInt(1);
				width_m[row] = rs.getShort(2);
				width_mm[row] = rs.getShort(3);
				height_m[row] = rs.getShort(4);
				height_mm[row] = rs.getShort(5);
				depth_m[row] = rs.getShort(6);
				depth_mm[row] = rs.getShort(7);
				colour_set_id_1[row] = rs.getInt(8);
				colour_set_id_2[row] = rs.getInt(9);
				colour_set_id_3[row] = rs.getInt(10);
				colour_set_id_4[row] = rs.getInt(11);
				colour_set_id_5[row] = rs.getInt(12);
				colour_set_id_6[row] = rs.getInt(13);
				colour_set_id_7[row] = rs.getInt(14);
				colour_set_id_8[row] = rs.getInt(15);
				colour_set_id_9[row] = rs.getInt(16);
				colour_set_id_10[row] = rs.getInt(17);
				colour_set_id_11[row] = rs.getInt(18);
				colour_set_id_12[row] = rs.getInt(19);
				colour_set_id_13[row] = rs.getInt(20);
				colour_set_id_14[row] = rs.getInt(21);
				colour_set_id_15[row] = rs.getInt(22);
				surface_set_id[row] = rs.getInt(23);
				if (rs.wasNull()) surface_set_id[row] = NO_SURFACE_SET;
				
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}

	}

	public void insert(int id) {
		String statement;
			
		if (id > 0) {
			
			statement 	= "INSERT INTO " + getTableName() + " (id) VALUES (" + id + ")";
			
			insert(statement);
		}
	}

	public void updateColourSetID(int id, int colourSetColumnNr, int coloursetid) {
		String statement;
			
		if (id > 0 && colourSetColumnNr > 0 && colourSetColumnNr <= StateAppearance.COUNT_COLOUR_SETS) {
	

			statement 	= "UPDATE " + getTableName() + " SET " +
					"colour_set_id_" + colourSetColumnNr + " = " + coloursetid  + " " +
					"WHERE id = " + id  ;
			
			update(statement);
		}
	}
	
	/** Sets the surface set of the object (appearance build plan B2.6, 2026-12-09). */
	public void updateSurfaceSetID(int id, int surfaceSetID) {
		if (id > 0 && surfaceSetID >= 0) {
			update("UPDATE " + getTableName() + " SET surface_set_id = " + surfaceSetID + " WHERE id = " + id);
		}
	}

	/** Sets surface_set_id of every row to NULL: a new creation sets the surfaces anew (B2.7, 2026-12-09). */
	public void clearSurfaceSetIDs() {
		update("UPDATE " + getTableName() + " SET surface_set_id = NULL");
	}

	/** @return the rows that have a surface set */
	public int countSurfaceSetIDs() {
		return selectScalarInt("SELECT COUNT(*) FROM " + getTableName() + " WHERE surface_set_id IS NOT NULL");
	}

	public void updateHeight(int id, short height_m, short height_mm) {
		String statement;
			
		if (id > 0) {
			statement 	= "UPDATE " + getTableName() + " SET " +
					"height_m = " + height_m  + ", height_mm = " + height_mm + " " +
					"WHERE id = " + id  ;
			
			update(statement);
		}
	}

	public void updateWidth(int id, short width_m, short width_mm) {
		String statement;
			
		if (id > 0) {
			statement 	= "UPDATE " + getTableName() + " SET " +
					"width_m = " + width_m  + ", width_mm = " + width_mm + " " +
					"WHERE id = " + id  ;
			
			update(statement);
		}
	}

	public void updateDepth(int id, short depth_m, short depth_mm) {
		String statement;
			
		if (id > 0) {
			statement 	= "UPDATE " + getTableName() + " SET " +
					"depth_m = " + depth_m  + ", depth_mm = " + depth_mm + " " +
					"WHERE id = " + id  ;
			
			update(statement);
		}
	}

	public void delete(int id) {
		String statement;
			
		if (id > 0) {
	
			statement 	= "DELETE FROM " + getTableName() + " WHERE id = " + id  ;
			
			delete(statement);
		}
	}

	private int getColourSetID(int index, int colourSetColumnNumber) {
		if (index < 0  || index >= id.length) return 0;

		switch (colourSetColumnNumber) {
		case 1: return colour_set_id_1[index];
		case 2: return colour_set_id_2[index];
		case 3: return colour_set_id_3[index];
		case 4: return colour_set_id_4[index];
		case 5: return colour_set_id_5[index];
		case 6: return colour_set_id_6[index];
		case 7: return colour_set_id_7[index];
		case 8: return colour_set_id_8[index];
		case 9: return colour_set_id_9[index];
		case 10: return colour_set_id_10[index];
		case 11: return colour_set_id_11[index];
		case 12: return colour_set_id_12[index];
		case 13: return colour_set_id_13[index];
		case 14: return colour_set_id_14[index];
		case 15: return colour_set_id_15[index];
		default:
			return 0;
		}
		
	}
	
	public short getWidthInMeters(int index) {
		if (index >= 0 && index < id.length) {
			return width_m[index];
		}
		else return 0;
	}

	public short getWidthMilliMeters(int index) {
		if (index >= 0 && index < id.length) {
			return width_mm[index];
		}
		else return 0;
	}

	public short getHeightInMeters(int index) {
		if (index >= 0 && index < id.length) {
			return height_m[index];
		}
		else return 0;
	}
	
	public short getHeightInMilliMeters(int index) {
		if (index >= 0 && index < id.length) {
			return height_mm[index];
		}
		else return 0;
	}

	public short getDepthInMeters(int index) {
		if (index >= 0 && index < id.length) {
			return depth_m[index];
		}
		else return 0;
	}
	
	public short getDepthInMilliMeters(int index) {
		if (index >= 0 && index < id.length) {
			return depth_mm[index];
		}
		else return 0;
	}

	public int loadForObjectID(int objectID) {
		
			select(SELECT_ALL_COLUMNS, " WHERE id = " + objectID , "");
	
			int row = getIndexFor1PK(objectID);
			return row;
		
	}

	public ColourSet getColourSetFromRow (int row, int colourSetColumnNumber ) {
		
		int setID;
		ColourSet set = ColourSet.getObjectNothing();
		if (row >= 0 && row < id.length) {
			if (GlobalSwitches.OUTPUT_CREATE_OBJECT_DETAILS) System.out.println("Erstellen SimObj > TableStateAppearance.getColourSetFromRow() Start " + ActualTime.asTime().toString());
			TableColourSet tableSet = TableColourSet.getInstance();
			setID = getColourSetID(row, colourSetColumnNumber);
			if (setID >= 0) set = tableSet.getColourSet(setID);
			if (GlobalSwitches.OUTPUT_CREATE_OBJECT_DETAILS) System.out.println("Erstellen SimObj > TableStateAppearance.getColourSetFromRow() Ende " + ActualTime.asTime().toString());
		}
		return set;
	}
	
	/** The surface set of the row from swset_material, the object nothing for none (B2.6, 2026-12-09). */
	public MaterialSet getSurfaceSetFromRow(int row) {
		if (row >= 0 && row < id.length && surface_set_id[row] != NO_SURFACE_SET) {
			return TableMaterialSet.getInstance().getMaterialSet(surface_set_id[row]);
		}
		return MaterialSet.getObjectNothing();
	}

	public Dimension getDimensionFromRow(int row) {
		Dimension dimension = Dimension.getObjectNothing();
		if (row >= 0 && row < id.length) {
			dimension = new Dimension(PropertyName.stateAppearance_dimension, 
				height_m[row], height_mm[row], width_m[row], width_mm[row], depth_m[row], depth_mm[row]);
		}
		return dimension;
	}
	
	

}
