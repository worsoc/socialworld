/*
 * Social World
 * Copyright (C) 2022  Mathias Sikos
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
package org.socialworld.objects.concrete.animals.birds.palaeognathae;

import org.socialworld.attributes.Direction;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.core.IAccessToken;
import org.socialworld.objects.concrete.animals.IRunning;
import org.socialworld.objects.concrete.animals.StateRunning;
import org.socialworld.objects.concrete.animals.birds.Palaeognathae;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.ModifiedByDeveloper;

@ModifiedByDeveloper
public class Ostrich extends Palaeognathae implements IRunning{
	
	private StateRunning stateRunning = StateRunning.getObjectNothing();
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public Ostrich() {
		super();
		belongsTo = EnumBird.Ostrich;
	}
	

	

	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////// implementing IRunning ///////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public  float getSpeed() {return 70; };
	public  float getNumberLegs() {return 2; };
	public Direction getDirectionRun() {
		return new Direction(PropertyName.stateRunning_directionRun , new Vector(1.6F, 1.7F, 1.8F),30.7F);
	}
	
	
	public StateRunning getSavedStateRunning(IAccessToken token) {
	// make a copy as ValueProperty
	ValueProperty vp = this.stateRunning.getAsValue(token);
	// the copy is permitted for cluster only
	return getObjectRequester().requestStateRunning(token, vp, this);
	}
	
	public ValueProperty getStateRunningAsProperty(IAccessToken token, String name) {
	return this.stateRunning.getAsValue(token, name);
	}


}
