/*
* Social World
* Copyright (C) 2014  Mathias Sikos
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
package org.socialworld.datasource.loadObjects;

import org.socialworld.core.IncompleteSimulationObject;
import org.socialworld.objects.Item;
import org.socialworld.objects.StateItem;
import org.socialworld.objects.WriteAccessToItem;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenItem;

/**
 * Builds a loaded item (save concept, step 7c, 2026-11-30): object, empty state, hidden write access.
 */
public class LoadItem extends LoadSimulationObjects {

	private static LoadItem instance;
	private static boolean hasBeenCreatedYet = false;

	protected LoadItem() {
	}

	/**
	 * The method returns the only instance of the LoadItem class to first caller.
	 * The method returns null to all further callers. 
	 * 
	 */
	public static LoadItem getExlusiveInstance() {
		if (hasBeenCreatedYet == false) {
			instance = new LoadItem();
			hasBeenCreatedYet = true;
			return instance;
		}
		else return null;
	}

	@Override
	public IncompleteSimulationObject getObject(int objectID, String fullClassName) {
		Object createdObject = createObjectForName(fullClassName);
		if (!(createdObject instanceof Item)) return new IncompleteSimulationObject();

		Item createdItem = (Item) createdObject;
		createdItem.setObjectID(objectID);
		WriteAccessToItem wa = new WriteAccessToItem(createdItem, new StateItem());
		HiddenItem hiddenItem = wa.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.all});
		return new IncompleteSimulationObject(createdItem, hiddenItem);
	}
}
