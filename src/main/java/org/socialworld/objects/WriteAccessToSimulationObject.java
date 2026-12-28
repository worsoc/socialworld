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
package org.socialworld.objects;
import java.util.List;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.Position;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.objects.concrete.StatePerceptible;

public class WriteAccessToSimulationObject {
	
	public static final int WRITE_ACCESS_RETURNS_INVALID_CALLER = -1;
	public static final int WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY = -2;
	public static final int WRITE_ACCESS_RETURNS_SUCCESS = 0;
	
	private SimulationObject object;
	private StateSimulationObject objectsState;
	
	boolean isDummy;
	
	public WriteAccessToSimulationObject(SimulationObject object, StateSimulationObject state) {
		
		this.object = object;
		this.objectsState = state;
		
		isDummy = false;

		object.setWriteAccess(this);
		object.setState(state, this);
		state.setWriteAccess(this);
		state.setObject(object, this);
		
		List<State> addOnStates;
		addOnStates = object.createAddOnStates();
		state.initAddOnStates(addOnStates, this);
		
		object.init();
		
	}
	
	// Dummy
	public WriteAccessToSimulationObject() {
		isDummy = true;
	}

	
	public HiddenSimulationObject getMeHidden(GrantedAccessToProperty properties[]) {
		return new HiddenSimulationObject(this, properties);
	}
	
	public SimulationObject getObject() {
		return this.object;
	}
	
	public SimulationObject_Type getSimObjectType() {
		return this.object.getSimObjectType();
	}
	
	public boolean checkObjectIsJustCreated() {
		return this.object.isJustCreated();
	}
	
	protected final boolean checkCaller(HiddenSimulationObject caller){
		
		if (!caller.isValid()) return false;
		
		switch (caller.getClass().getName()) {

		case "org.socialworld.objects.access.HiddenAnimal":
			return true;
		case "org.socialworld.objects.access.HiddenHumanoid":
			return true;
		case "org.socialworld.objects.access.HiddenSimulationObject":
			return true;
		case "org.socialworld.objects.access.HiddenItem":
			return true;
		case "org.socialworld.objects.access.HiddenMagic":
			return true;
			
		default:
			return false;
		}
		
	}
	
	protected final boolean checkAccessToPropertyGranted(HiddenSimulationObject caller, GrantedAccessToProperty property) {
		return caller.checkAccessToPropertyGranted(property);
	}
	
	public int addState(State state, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.position)) {
				objectsState.addState(state, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setCuboid(Vector cuboid, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.position)) {
				objectsState.setSomething(StatePerceptible.class.getName(), "setCuboid", cuboid, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}
	
	public int setPosition(Position pos, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.position)) {
				objectsState.setPosition(pos, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	/**
	 * What this object carries takes its position plus the offset (protection concept S2, 2026-11-24): a consequence
	 * of the own write access to the position, so it needs the grant position.
	 */
	public int letCarriedFollow(HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.position)) {
				object.letCarriedFollow();
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setMove(Direction direction, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.directionMove) & 
					checkAccessToPropertyGranted(caller, GrantedAccessToProperty.powerMove)) {
				objectsState.setMove(direction,  this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setVelocityActive(Direction velocity, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.velocity)) {
				objectsState.setVelocityActive(velocity, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setVelocityPassive(Direction velocity, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.velocity)) {
				objectsState.setVelocityPassive(velocity, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setMass(float mass, float volume, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.mass)) {
				objectsState.setMass(mass, volume, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setAction(AbstractAction action, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.action)) {
				object.setAction(action, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	/** The order of a routine (routines stage 2, S2.2); a routine consists of actions, so it needs the grant action. */
	public int setRoutine(RoutineOrder order, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.action)) {
				object.setRoutine(order, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setInfluenceTypes(int types[], HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.influenceTypes)) {
				objectsState.setInfluenceTypes(types, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setReactionTypes(int types[], HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.reactionTypes)) {
				objectsState.setReactionTypes(types, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setPerceptionTypes(int types[], HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.perceptionTypes)) {
				objectsState.setPerceptionTypes(types, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setState2ActionType(int type, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.state2ActionType)) {
				objectsState.setState2ActionType(type, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int callMethodSetSomething(String stateClassName, String method, Object something, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.state2ActionType)) {
				objectsState.setSomething(stateClassName, method, something , this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
			
	}

}
