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
package org.socialworld.actions.attack;


import java.util.ArrayList;
import java.util.List;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionPerformer;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.EventTypeGeneral;
import org.socialworld.objects.SimulationObject;
import org.socialworld.tools.ListOperations;

/**
 * The class Attack is derived from the abstract class ActionPerformer.
 *
 * The class Attack is used to let the action take effect,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform(), in the case of an attack with a weapon or a punch,
 *   - the direction of the attack
 *   - the actor's intensity
 *   - the actor's intensity on the global scale
 *   - the weapon (the object used as a weapon)
 *   - the direction (orientation) of the chest
 *   - the direction of view
 *   are provided for standard access from the event.
 *
 *  In the execution method perform(), in the case of an animal attack,
 *   - the direction of the attack
 *   - the actor's intensity
 *   - the actor's intensity on the global scale
 *   are provided for standard access from the event.
 *
 *
 * @author Mathias Sikos
 *
 */
public class Attack extends ActionPerformer {

	
 	public  Attack (ActionAttack action) {
 		super(action);
 	}
 	
 	public static List<String> getEventParamNameList(EventTypeGeneral etg) {
		ActionMode mode = ActionMode.fromEventTypeGeneral(etg);
 		List<String> result = new ArrayList<String>();
		switch (mode) {
		case punchLeftFistStraight:
		case punchRightFistStraight:
		case punchLeftFistSideways:
		case punchRightFistSideways:
		case punchLeftFistUpward:
		case punchRightFistUpward:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
			result.add(PropertyName.simobj_directionChest.toString());
			result.add(PropertyName.stateSeer_directionView.toString());
			// the struck one (animal plan E2.1a)
			result.add(Value.VALUE_BY_NAME_EVENT_TARGET);
			break;
		case weaponLeftStab:
		case weaponRightStab:
		case weaponLeftStroke:
		case weaponRightStroke:
		case weaponLeftBackhand:
		case weaponRightBackhand:
		case weaponClub:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_WEAPON);
			result.add(PropertyName.simobj_directionChest.toString());
			result.add(PropertyName.stateSeer_directionView.toString());
			// the struck one (animal plan E2.1a)
			result.add(Value.VALUE_BY_NAME_EVENT_TARGET);
			break;
		}
		return result;
 	}
 
 	public static List<String> getEventParamNumericValueNameList(EventTypeGeneral etg) {
		ActionMode mode = ActionMode.fromEventTypeGeneral(etg);
 		List<String> result = new ArrayList<String>();
		switch (mode) {
		case punchLeftFistStraight:
		case punchRightFistStraight:
		case punchLeftFistSideways:
		case punchRightFistSideways:
		case punchLeftFistUpward:
		case punchRightFistUpward:
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
			break;
		case weaponLeftStab:
		case weaponRightStab:
		case weaponLeftStroke:
		case weaponRightStroke:
		case weaponLeftBackhand:
		case weaponRightBackhand:
		case weaponClub:
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_WEAPON +  "." ,
	 				MaterialSet.getTotalPortionValueNames(MaterialSet.getSetsPropertyName())));
			break;
		}
		return result;
 	}
 	
    protected final void choosePropertiesFromPropertyList(ValueArrayList properties) {
    	
    	Value property;
    	
    	property = properties.getValue(PropertyName.simobj_attributeArray.toString());
    	if (property.isValid()) {
    		addProperty(property);
    	}
 
       	property = properties.getValue(PropertyName.simobj_directionChest.toString());
    	if (property.isValid()) {
    		addProperty(property);
    	}

       	property = properties.getValue(PropertyName.stateSeer_directionView.toString());
    	if (property.isValid()) {
    		addProperty(property);
    	}

       	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_INTENSITY);
    	if (property.isValid()) {
    		addProperty(property);
    	}

      	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_WEAPON);
    	if (property.isValid()) {
    		addProperty(property);
    	}

    	// the struck one, for event_target (animal plan E2.1a)
      	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_TARGET);
    	if (property.isValid()) {
    		addProperty(property);
    	}
  	
    }
 
    
    protected void perform() {
		
		if (!isEvaluated()) {
	
			if (isHumanFightAttack())
				performFightAttack();
			else
				performAnimalAttack();
			
		}
		
	}



   	private void performFightAttack() {
   		
   		
		setEvaluated();
  		
   	}
   	
   	private void performAnimalAttack() {
   		
		setEvaluated();
  		
   	}
   	
   	private boolean isHumanFightAttack() {
		ActionAttack originalAction;
		originalAction = (ActionAttack) getOriginalActionObject();
		
		switch (originalAction.getType()) {
		case useWeapon:
		case punch:
			return true;
		default:
			return false;
			
		}
   	}
   	
   	
    public List<SimulationObject> getTargets() {

    	List<SimulationObject> targets = new ArrayList<SimulationObject>();
    	SimulationObject target;
    	
    	// the attacked object, not the weapon (C2 of the EID concept, since 2026-11-18)
    	target = ((ActionAttack) this.getOriginalActionObject()).getTarget();
    	if (target != null && target.isSimulationObject()) {
    		targets.add(target);
    	}
    	
    	return targets;
    	
    }
    
}
