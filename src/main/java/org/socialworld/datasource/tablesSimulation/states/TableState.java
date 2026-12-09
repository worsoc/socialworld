/*
 * Social World
 * Copyright (C) 2025  Mathias Sikos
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

import java.util.Arrays;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.ActualTime;
import org.socialworld.core.ObjectMaster;
import org.socialworld.datasource.mariaDB.Table;

public  abstract class TableState extends Table {

	protected int[] mapId2Index;
	private boolean isFilledMapId2Index = false;
	
	// in all state tables there is the id column (referencing an simulation object)
	protected int id[];

	protected void load() {
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT) System.out.println("Erstellen SimObj > " + getTableName() + ".load() Start " + ActualTime.asTime().toString());
		long lockingID = lockWithWait();
		
		select(SELECT_ALL_COLUMNS, "", " ORDER BY id"); 
		
		// since 2026-12-09: an ID without a row of its own gives -1 (no row); before, the array started with 0 and such
		// an ID got row 0, the values of the first object of the table (found with appearance build plan B2.8)
		Arrays.fill(mapId2Index, -1);
		if (this.id.length > 0) {
			isFilledMapId2Index = true;
			for (int index = 0; index < this.id.length; index++) {
				mapId2Index[this.id[index]] = index;
			}	
		}
		else {
			isFilledMapId2Index = false;
		}
		
		unlock(lockingID);
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT) System.out.println("Erstellen SimObj > " + getTableName()+ ".load() Ende " + ActualTime.asTime().toString());
	}

	public int getRowForID(int id) {
		
		if (isFilledMapId2Index && mapId2Index.length >  id) {
			return mapId2Index[id];
		}
		else {
			return -1;
		}
	}

}
