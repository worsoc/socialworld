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
package org.socialworld.actions.bodilyfunctions;

import java.util.ArrayList;
import java.util.List;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionPerformer;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.attributes.properties.NutrientSet;
import org.socialworld.attributes.properties.TasteSet;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.EventTypeGeneral;
import org.socialworld.objects.SimulationObject;
import org.socialworld.tools.ListOperations;

/**
 * The class BodilyFunction is derived from the abstract class ActionPerformer.
 *
 * The class BodilyFunction is used to let the action take effect,
 *  namely as the argument of the event belonging to the action.
 *
 *
 *  In the execution method perform()
 *   - the intensity of sleeping (i.e. how deep the sleep is)
 *   is provided for standard access from the event.
 *
 * @author Mathias Sikos
 *
 */
public class BodilyFunction extends ActionPerformer {

    public BodilyFunction (ActionBodilyFunction action) {
    	super(action);
    }
	
	public static List<String> getEventParamNameList(EventTypeGeneral etg) {
		ActionMode mode = ActionMode.fromEventTypeGeneral(etg);
 		List<String> result = new ArrayList<String>();
		switch (mode) {
		case sleep:
	 		result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
	 		break;
		case drink:
	 		result.add(Value.VALUE_BY_NAME_EVENT_BF_ITEMDRINK);
	 		break;
		case eat:
	 		result.add(Value.VALUE_BY_NAME_EVENT_BF_ITEMEAT);
	 		break;
		case piss:
	 		break;
		case shit:
	 		break;
		}
 		return result;
 	}

	public static List<String> getEventParamNumericValueNameList(EventTypeGeneral etg) {
		ActionMode mode = ActionMode.fromEventTypeGeneral(etg);
 		List<String> result = new ArrayList<String>();
		switch (mode) {
		case sleep:
	 		result.add(Value.VALUE_BY_NAME_EVENT_INTENSITY);
	 		break;
		case drink:
//	 		result.add(Value.VALUE_BY_NAME_EVENT_BF_ITEMDRINK);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_BF_ITEMDRINK +  "." ,
	 				TasteSet.getTotalPortionValueNames(TasteSet.getSetsPropertyName())));
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_BF_ITEMDRINK +  "." ,
	 				NutrientSet.getTotalPortionValueNames(NutrientSet.getSetsPropertyName())));
	 		break;
		case eat:
	 		//result.add(Value.VALUE_BY_NAME_EVENT_BF_ITEMEAT);
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_BF_ITEMEAT +  "." ,
	 				NutrientSet.getTotalPortionValueNames(NutrientSet.getSetsPropertyName())));
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_BF_ITEMEAT +  "." ,
	 				TasteSet.getTotalPortionValueNames(TasteSet.getSetsPropertyName())));
	 		result.addAll(ListOperations.addPrefixToElements(
	 				Value.VALUE_BY_NAME_EVENT_BF_ITEMEAT +  "." ,
	 				MaterialSet.getTotalPortionValueNames(MaterialSet.getSetsPropertyName())));
	 		break;
		case piss:
	 		break;
		case shit:
	 		break;
		}
 		return result;
 	}

    protected final void choosePropertiesFromPropertyList(ValueArrayList properties) {
    	
		for (int i = 0; i < properties.size(); i++) {
			addProperty(properties.get(i));
		}
   	
    }

	/* (non-Javadoc)
	 * @see org.socialworld.actions.ActionPerformer#perform()
	 */
	@Override
	protected void perform() {
		
		if (!isEvaluated()) {
			
			ActionBodilyFunction originalAction;
			float actorsIntensity;
			
			originalAction  = (ActionBodilyFunction) getOriginalActionObject();
			actorsIntensity = originalAction.getIntensity();
	
			addParam( new Value(Type.floatingpoint, "actorsIntensity", actorsIntensity));
			
			setEvaluated();
		}
		
	}

   public List<SimulationObject> getTargets() {

    	List<SimulationObject> targets = new ArrayList<SimulationObject>();
    	SimulationObject target;
    	
    	target =  ((ActionBodilyFunction) this.getOriginalActionObject()).getItem();
    	if (target != null) {
    		targets.add(target);
    	}
    	
    	return targets;
    	
    }
	
}
