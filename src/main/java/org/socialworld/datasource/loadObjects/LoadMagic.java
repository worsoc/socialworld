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
import org.socialworld.objects.Magic;
import org.socialworld.objects.StateMagic;
import org.socialworld.objects.WriteAccessToMagic;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenMagic;

/**
 * Builds a loaded magic (save concept, step 7c, 2026-11-30): object, empty state, hidden write access.
 */
public class LoadMagic extends LoadSimulationObjects {

	private static LoadMagic instance;
	private static boolean hasBeenCreatedYet = false;

	protected LoadMagic() {
	}

	/**
	 * The method returns the only instance of the LoadMagic class to first caller.
	 * The method returns null to all further callers. 
	 * 
	 */
	public static LoadMagic getExlusiveInstance() {
		if (hasBeenCreatedYet == false) {
			instance = new LoadMagic();
			hasBeenCreatedYet = true;
			return instance;
		}
		else return null;
	}

	@Override
	public IncompleteSimulationObject getObject(int objectID, String fullClassName) {
		Object createdObject = createObjectForName(fullClassName);
		if (!(createdObject instanceof Magic)) return new IncompleteSimulationObject();

		Magic createdMagic = (Magic) createdObject;
		createdMagic.setObjectID(objectID);
		WriteAccessToMagic wa = new WriteAccessToMagic(createdMagic, new StateMagic());
		HiddenMagic hiddenMagic = wa.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.all});
		return new IncompleteSimulationObject(createdMagic, hiddenMagic);
	}
}
