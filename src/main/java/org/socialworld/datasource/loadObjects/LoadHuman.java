/*
 * Social World
 * Copyright (C) 2014  Mathias Sikos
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
package org.socialworld.datasource.loadObjects;

import org.socialworld.core.IncompleteSimulationObject;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;

/**
 * Builds a loaded human (save concept, step 7c, 2026-11-30): object, empty state, hidden write access.
 * The last sentence, knowledge, acquaintances and talks are not loaded in V1 (save concept L11); the old reading
 * (TableHuman, TableKnowledge..., TableAcquaintance, TableSentenceList) had bugs and read empty tables.
 */
public class LoadHuman extends LoadAnimal {

	private static LoadHuman instance;
	private static boolean hasBeenCreatedYet = false;

	private LoadHuman() {
	}

	/**
	 * The method returns the only instance of the LoadHuman class to first caller.
	 * The method returns null to all further callers. 
	 * 
	 */
	public static LoadHuman getExlusiveInstance() {
		if (hasBeenCreatedYet == false) {
			instance = new LoadHuman();
			hasBeenCreatedYet = true;
			return instance;
		}
		else return null;
	}

	@Override
	public IncompleteSimulationObject getObject(int objectID, String fullClassName) {
		Object createdObject = createObjectForName(fullClassName);
		if (!(createdObject instanceof Humanoid)) return new IncompleteSimulationObject();

		Humanoid createdHumanoid = (Humanoid) createdObject;
		createdHumanoid.setObjectID(objectID);
		WriteAccessToHumanoid wa = new WriteAccessToHumanoid(createdHumanoid, new StateHumanoid());
		HiddenHumanoid hiddenHumanoid = wa.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.all});
		return new IncompleteSimulationObject(createdHumanoid, hiddenHumanoid);
	}
}
