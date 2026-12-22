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
package org.socialworld.datasource.createObjects;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.ActualTime;
import org.socialworld.core.IncompleteSimulationObject;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;

/**
 * @author Mathias Sikos
 *
 */
public class CreateHuman extends CreateAnimal {

	private static CreateHuman instance;
	private static boolean hasBeenCreatedYet = false;
	
	
	/**
	 * The method returns the only instance of the CreateHuman class to first caller.
	 * The method returns null to all further callers. 
	 * 
	 */
	public static CreateHuman getExlusiveInstance() {
		if (hasBeenCreatedYet == false) {
			instance = new CreateHuman();
			hasBeenCreatedYet = true;
			return instance;
		}
		else return null;
	}

	@Override
	public IncompleteSimulationObject getObject(int objectID,  String fullClassName) {
		WriteAccessToHumanoid wa;
		GrantedAccessToProperty propertiesToInit[];
		HiddenHumanoid hiddenHumanoid = null;
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT_HUMANS) System.out.println("Start CreateHuman.getObject() " +  ActualTime.asTime().toString());

		Object createdObject = createObjectForName(fullClassName);
		if (createdObject == null) return new IncompleteSimulationObject();
		
		Humanoid createdHumanoid = (Humanoid) createdObject;
		createdHumanoid.setObjectID(objectID);
		StateHumanoid state = new StateHumanoid();
		wa = new WriteAccessToHumanoid(createdHumanoid, state);
		
		propertiesToInit = new GrantedAccessToProperty[1];
		propertiesToInit[0] = GrantedAccessToProperty.all;
		hiddenHumanoid = wa.getMeHidden(propertiesToInit);
		
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT_HUMANS) System.out.println("vor initState CreateHuman.getObject() " +  ActualTime.asTime().toString());
		int characterNumber = initState(hiddenHumanoid);
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT_HUMANS) System.out.println("nach initState CreateHuman.getObject() " +  ActualTime.asTime().toString());
		initObject(hiddenHumanoid);	

		if (GlobalSwitches.OUTPUT_CREATE_OBJECT_HUMANS) System.out.println("Ende CreateHuman.getObject() " +  ActualTime.asTime().toString());

		return new IncompleteSimulationObject(createdHumanoid, hiddenHumanoid, characterNumber);
	}


	
}
