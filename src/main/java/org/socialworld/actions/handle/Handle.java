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
package org.socialworld.actions.handle;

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
 * The class Handle is derived from the abstract class ActionPerformer.
 *
 * The class Handle is used to let the action take effect,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform()
 *   - the direction of the handling
 *   - the actor's intensity
 *   - the actor's intensity on the global scale
 *   - item 1
 *   - item 2
 *   are provided for standard access from the event.
 *
 *  When an object is moved (pulled or pushed), NO item 2 is given.
 *  When an object is touched, no item is given at all.
 *   The direction of the touch is either given explicitly
 *   or derived from the direction to the target object.
 *  When an object is used, NO item 2 is given.
 *  When two objects are used at the same time, all 5 properties are given.
 *  When two items are combined, all 5 properties are set.
 *
 * @author Mathias Sikos
 *
 */
public class Handle extends ActionPerformer {


    public Handle (ActionHandle action) {
    	super(action);
    }
	
	public static List<String> getEventParamNameList(EventTypeGeneral etg) {
		ActionMode mode = ActionMode.fromEventTypeGeneral(etg);
		List<String> result = new ArrayList<String>();
		switch (mode) {
		case useItemLeftHand:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1);
			break;
		case useItemRightHand:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1);
			break;
		case useTwoItems:
		case combineItems_AddRightToLeft:
		case combineItems_AddLeftToRight:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM2);
			break;

		case pull:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1);
			break;
		case push:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1);
			break;
		}
 		return result;
 	}

	public static List<String> getEventParamNumericValueNameList(EventTypeGeneral etg) {
		ActionMode mode = ActionMode.fromEventTypeGeneral(etg);
		List<String> result = new ArrayList<String>();
		switch (mode) {
		case useItemLeftHand:
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1 +  "." ,
	 				MaterialSet.getTotalPortionValueNames(MaterialSet.getSetsPropertyName())));
			break;
		case useItemRightHand:
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1 +  "." ,
	 				MaterialSet.getTotalPortionValueNames(MaterialSet.getSetsPropertyName())));
			break;
		case useTwoItems:
		case combineItems_AddRightToLeft:
		case combineItems_AddLeftToRight:
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_HANDLE_INTENSITY);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1 +  "." ,
	 				MaterialSet.getTotalPortionValueNames(MaterialSet.getSetsPropertyName())));
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM2 +  "." ,
	 				MaterialSet.getTotalPortionValueNames(MaterialSet.getSetsPropertyName())));
			break;

		case pull:
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1 +  "." ,
	 				MaterialSet.getTotalPortionValueNames(MaterialSet.getSetsPropertyName())));
			break;
		case push:
			result.add(Value.VALUE_BY_NAME_ACTION_INTENSITY);
			result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_HANDLE_ITEM1 +  "." ,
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
 
       	property = properties.getValue(PropertyName.stateSeer_directionView.toString());
    	if (property.isValid()) {
    		addProperty(property);
    	}

       	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_INTENSITY);
    	if (property.isValid()) {
    		addProperty(property);
    	}

       	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_DIRECTION);
    	if (property.isValid()) {
    		addProperty(property);
    	}

       	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_ITEM1);
    	if (property.isValid()) {
    		addProperty(property);
    	}

       	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_ITEM2);
    	if (property.isValid()) {
    		addProperty(property);
    	}

 
    }

	/* (non-Javadoc)
	 * @see org.socialworld.actions.ActionPerformer#perform()
	 */
	@Override
	protected void perform() {

		if (!isEvaluated()) {

			
			setEvaluated();
			
		}
		
	}

	
	public List<SimulationObject> getTargets() {

	    	List<SimulationObject> targets = new ArrayList<SimulationObject>();
	    	SimulationObject target;
	    	
	    	target =  ((ActionHandle) this.getOriginalActionObject()).getItem1();
	    	if (target.isSimulationObject()) {
	    		targets.add(target);
	    	}

	    	target =  ((ActionHandle) this.getOriginalActionObject()).getItem2();
	    	if (target.isSimulationObject()) {
	    		targets.add(target);
	    	}

	    	target =  ((ActionHandle) this.getOriginalActionObject()).getTarget();
	    	if (target.isSimulationObject()) {
	    		targets.add(target);
	    	}
	    	
	    	return targets;
	    	
	}
	
	/*
   	private int getHandleKind() {
 		ActionAttack originalAction;
		originalAction = (ActionAttack) getOriginalActionObject();
		
		ActionType type = originalAction.getType();
		ActionMode mode = originalAction.getMode();
		
		switch (type) {
		case touch:
			if (originalAction.getTarget().isSimulationObject())
				return HANDLEKIND_TOUCH_WITHTARGET;
			else
				return HANDLEKIND_TOUCH_WITHDIRECTION;
		case handleItem:
			switch (mode) {
			case useItemLeftHand:
			case useItemRightHand:
				if (originalAction.getTarget().isSimulationObject())
					return HANDLEKIND_USE_WITHTARGET;
				else
					return HANDLEKIND_USE_WITHDIRECTION;
			case useTwoItems:
				return HANDLEKIND_USE;
			case combineItems_AddRightToLeft:
				return HANDLEKIND_USE;
			case combineItems_AddLeftToRight:
				return HANDLEKIND_USE;
			case pull:
				return HANDLEKIND_MOVEOBJECT;
			case push:
				return HANDLEKIND_MOVEOBJECT;
			default:
				return HANDLEKIND_USE;
			}
		default:
			return OTHER_HANDLEKIND;
			
		}
   	}
   	
   	*/
}
