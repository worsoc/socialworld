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
package org.socialworld.objects.access;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.Position;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.IncompleteObjects;
import org.socialworld.core.IncompleteSimulationObject;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.State;
import org.socialworld.objects.WriteAccessToSimulationObject;

/**
 * The class HiddenSimulationObject gives limited write access to a simulation object's state.
 *
 * Calculations (for example in the AttributeCalculator or the PositionCalculator) must change an object's state,
 * but they must not be able to change everything. They therefore never get the state itself,
 * only a HiddenSimulationObject, created by StateSimulationObject.getMeWritableButHidden().
 * It forwards every change to the object's WriteAccessToSimulationObject
 * and lists the properties for which access is granted (GrantedAccessToProperty);
 * every setter checks this list and returns a result code.
 *
 * A hidden object can be closed (closeAccess()); after that it is no longer valid.
 * While an object is still being created, the hidden object is valid only for that incomplete object.
 *
 * Subclasses (HiddenAnimal, HiddenHumanoid, HiddenItem, ...) add the setters for their state.
 * The constructor without arguments creates an invalid dummy.
 *
 * @author Mathias Sikos
 */
public class HiddenSimulationObject {

	private WriteAccessToSimulationObject wa;
	private boolean isValid;
	private boolean validOnlyForIncompleteObject;
	IncompleteSimulationObject incompleteObject;
	
	private GrantedAccessToProperty propertiesWithGrantedAccess[];
	
	public HiddenSimulationObject(WriteAccessToSimulationObject wa, GrantedAccessToProperty properties[]) {
		this.wa = wa;
		this.isValid = true;
		if (this.wa.checkObjectIsJustCreated()) {
			this.validOnlyForIncompleteObject = true;
		}
		else
		{
			this.validOnlyForIncompleteObject = false;
		}
		this.propertiesWithGrantedAccess = properties;
	}
	
	// dummy constructor
	public HiddenSimulationObject() {
		this.isValid = false;
	}
	
	public final void setIncompleteSimulationObject(IncompleteSimulationObject incompleteObject) {
		
		if (incompleteObject.checkForHiddenObject(this)){
			this.incompleteObject = incompleteObject;
			validOnlyForIncompleteObject = true;
		}
		
	}
	
	public final boolean isValid() {
		
		if (isValid && !this.wa.checkObjectIsJustCreated()) {
			if (validOnlyForIncompleteObject) {
				if (!incompleteObject.isIncomplete()) {
					incompleteObject = IncompleteObjects.nothing;
					isValid = false;
				}
			}
		}
		return isValid;
	}
	
	public SimulationObject_Type getSimObjectType() {
		return this.wa.getSimObjectType();
	}
	
	public final boolean checkAccessToPropertyGranted(  GrantedAccessToProperty property){
		int size;
		int index;
		
		size = propertiesWithGrantedAccess.length;
		
		for (index = 0; index < size; index++) {
			if ( (propertiesWithGrantedAccess[index] == property ) 
					|| (propertiesWithGrantedAccess[index] == GrantedAccessToProperty.all) ) return true;
		}
		return false;
	}
	
	/*protected WriteAccessToSimulationObject myWriteAccess() {
		return wa;
	}
	*/
	public void closeAccess(WriteAccessToSimulationObject wa) {
		if (wa == this.wa) isValid = false;
	}
	
	
	public int setCuboid(Vector cuboid) {
		return wa.setCuboid(cuboid, this);
	}
	
	public int setPosition(Position pos) {
		return wa.setPosition(pos, this);
	}
	
	/** What this object carries follows it (grant position, protection concept S2). */
	public int letCarriedFollow() {
		return wa.letCarriedFollow(this);
	}

	public int setMove(Direction direction) {
		return wa.setMove(direction, this);
	}

	public int setVelocityActive(Direction velocity) {
		return wa.setVelocityActive(velocity, this);
	}

	public int setVelocityPassive(Direction velocity) {
		return wa.setVelocityPassive(velocity, this);
	}

	/** Mass in grams and volume in cm3 (mass concept, grant mass). */
	public int setMass(float mass, float volume) {
		return wa.setMass(mass, volume, this);
	}

	public int setAction(AbstractAction action) {
		return wa.setAction(action, this);
	}

	/** The order of a routine (grant action); success means handed over, the action handler decides whether it takes it. */
	public int setRoutine(RoutineOrder order) {
		return wa.setRoutine(order, this);
	}

	public int setInfluenceTypes(int types[]) {
		return wa.setInfluenceTypes(types, this);
	}

	public int setReactionTypes(int types[]) {
		return wa.setReactionTypes(types, this);
	}

	public int setPerceptionTypes(int types[]) {
		return wa.setPerceptionTypes(types, this);
	}

	public int setState2ActionType(int type) {
		return wa.setState2ActionType(type, this);
	}
	
	final public int setSomething(String stateClassName, String methodName, Object something) {
		return wa.callMethodSetSomething(stateClassName, methodName, something, this);
	}
	
	final public int addState(State state) {
		return wa.addState(state, this);
	}
}
