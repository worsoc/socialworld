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
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * sw_inventory: the inventory seen from the human, one column per InventoryPlace except noWhere, named like the
 * place, NULL = empty (save concept L6, D3, D13, step 2, 2026-11-29; until then only leftHand and rightHand).
 * The column list is built from InventoryPlace, so a new place only needs its column in the database.
 */
public class TableInventory extends Table {

	/** The places with a column, in the order of InventoryPlace. */
	public static final List<InventoryPlace> PLACES = places();

	public final  String 	ALL_COLUMNS 		=	" id, " + placeColumns() + " ";
	public final  int 		SELECT_ALL_COLUMNS 	= 1;

	public final  String 	COLUMNS_LEFTHAND 		=	" id, leftHand ";
	public final  int 		SELECT_COLUMNS_LEFTHAND 	= 2;

	public final  String 	COLUMNS_RIGHTHAND 		=	" id, rightHand ";
	public final  int 		SELECT_COLUMNS_RIGHTHAND 	= 3;

	int id[];
	int leftHand[];
	int rightHand[];
	int itemOnPlace[][];

	private static List<InventoryPlace> places() {
		List<InventoryPlace> places = new ArrayList<InventoryPlace>();
		for (InventoryPlace place : InventoryPlace.values()) {
			if (place != InventoryPlace.noWhere) places.add(place);
		}
		return Collections.unmodifiableList(places);
	}

	/** @return the place columns, "leftHand, rightHand, mouth, ..." */
	static String placeColumns() {
		StringBuilder columns = new StringBuilder();
		for (InventoryPlace place : PLACES) {
			if (columns.length() > 0) columns.append(", ");
			columns.append(place.name());
		}
		return columns.toString();
	}

	@Override
	protected String getTableName() {
		return "sw_inventory";
	}

	@Override
	protected String getSelectList(int selectList) {
		switch (selectList) {
		case SELECT_ALL_COLUMNS:
			return  ALL_COLUMNS;
		case SELECT_COLUMNS_LEFTHAND:
			return  COLUMNS_LEFTHAND;
		case SELECT_COLUMNS_RIGHTHAND:
			return  COLUMNS_RIGHTHAND;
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
		case SELECT_COLUMNS_LEFTHAND:
			selectLeftHand(rs);
			break;
		case SELECT_COLUMNS_RIGHTHAND:
			selectRightHand(rs);
			break;
		default:
			selectAllColumns(rs);
		}

		setPK1(id);
	}

	/**
	 * @param itemsByHuman per human the item ID on each place; missing places and IDs not above 0 are empty
	 * @return one value list per human (id, then one value per place of PLACES), humans not above 0 left out
	 */
	static List<String> rows(Map<Integer, Map<InventoryPlace, Integer>> itemsByHuman) {
		List<String> rows = new ArrayList<String>();
		for (Map.Entry<Integer, Map<InventoryPlace, Integer>> human : itemsByHuman.entrySet()) {
			if (human.getKey() <= 0) continue;
			Object[] values = new Object[PLACES.size() + 1];
			values[0] = human.getKey();
			for (int i = 0; i < PLACES.size(); i++) {
				Integer item = human.getValue().get(PLACES.get(i));
				values[i + 1] = (item != null && item > 0) ? item : null;
			}
			rows.add(SqlRows.row(values));
		}
		return rows;
	}

	/** Writes the inventory of many humans in blocks (save concept, step 2, 2026-11-29). */
	public void insert(Map<Integer, Map<InventoryPlace, Integer>> itemsByHuman) {
		insertRows(ALL_COLUMNS, rows(itemsByHuman), "");
	}

	public void insert(int id) {
		String statement;

		if (id > 0) {

			statement 	= "INSERT INTO sw_inventory (id) VALUES (" + id + ")";

			insert(statement);
		}
	}

	public void updateHands(int id, int leftHand, int rightHand) {
		String statement;

		if (id > 0) {

			statement 	= "UPDATE sw_inventory SET " +
					"leftHand = " + leftHand  + ", " +
					"rightHand = " + rightHand  + " " +
				"WHERE id = " + id  ;

			update(statement);
		}
	}

	public void updateLeft(int id, int leftHand) {
		String statement;

		if (id > 0) {

			statement 	= "UPDATE sw_inventory SET " +
					"leftHand = " + leftHand  + " " +
					"WHERE id = " + id  ;

			update(statement);
		}
	}

	public void updateRight(int id, int rightHand) {
		String statement;

		if (id > 0) {

			statement 	= "UPDATE sw_inventory SET " +
					"rightHand = " + rightHand  + " " +
					"WHERE id = " + id  ;

			update(statement);
		}
	}

	public void delete(int id) {
		String statement;

		if (id > 0) {

			statement 	= "DELETE FROM sw_inventory WHERE id = " + id  ;

			delete(statement);
		}
	}

	private void selectAllColumns(ResultSet rs) {
		int row = 0;
		id = new int[rowCount];
		leftHand = new int[rowCount];
		rightHand = new int[rowCount];
		itemOnPlace = new int[rowCount][PLACES.size()];

		try {
			while (rs.next()) {
				id[row] = rs.getInt(1);
				for (int i = 0; i < PLACES.size(); i++) itemOnPlace[row][i] = rs.getInt(i + 2);
				leftHand[row] = itemOnPlace[row][PLACES.indexOf(InventoryPlace.leftHand)];
				rightHand[row] = itemOnPlace[row][PLACES.indexOf(InventoryPlace.rightHand)];
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}

	}

	private void selectLeftHand(ResultSet rs) {
		int row = 0;
		id = new int[rowCount];
		leftHand = new int[rowCount];

		try {
			while (rs.next()) {

				id[row] = rs.getInt(1);
				leftHand[row] = rs.getInt(2);

				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}

	}

	private void selectRightHand(ResultSet rs) {
		int row = 0;
		id = new int[rowCount];
		rightHand = new int[rowCount];

		try {
			while (rs.next()) {

				id[row] = rs.getInt(1);
				rightHand[row] = rs.getInt(2);

				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}

	}

	/** Loading the world (step 7a, 2026-11-30): per human the item ID on each place that is not empty. */
	public Map<Integer, Map<InventoryPlace, Integer>> selectAllPlaces() {
		select(SELECT_ALL_COLUMNS, "", " ORDER BY id");
		Map<Integer, Map<InventoryPlace, Integer>> byHuman = new LinkedHashMap<Integer, Map<InventoryPlace, Integer>>();
		for (int i = 0; i < rowCount && i < id.length; i++) {
			Map<InventoryPlace, Integer> places = new EnumMap<InventoryPlace, Integer>(InventoryPlace.class);
			for (InventoryPlace place : PLACES) {
				int item = getItemOnPlace(i, place);
				if (item > 0) places.put(place, item);
			}
			byHuman.put(id[i], places);
		}
		return byHuman;
	}

	public int getLeftHand(int index) {
		return leftHand[index];
	}

	public int getRightHand(int index) {
		return rightHand[index];
	}

	/** @return the item ID on the place in the row index (after SELECT_ALL_COLUMNS), 0 if it is empty or noWhere */
	public int getItemOnPlace(int index, InventoryPlace place) {
		int column = PLACES.indexOf(place);
		return (column < 0) ? 0 : itemOnPlace[index][column];
	}

}
