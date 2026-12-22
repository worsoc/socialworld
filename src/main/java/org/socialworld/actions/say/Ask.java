/*
 * Social World
 * Copyright (C) 2020  Mathias Sikos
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
package org.socialworld.actions.say;

import java.util.ArrayList;
import java.util.List;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionPerformer;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.EventTypeGeneral;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.objects.SimulationObject;

/**
 * The class Ask is derived from the abstract class ActionPerformer.
 *
 * The class Ask is used to let the action take effect,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform()
 *   - the (conversation) partner (an object of the class Human)
 *   - the direction (in which is spoken)
 *   - the question (as a sentence, i.e. a String)
 *   are provided for standard access from the event.
 *
 *   For providing the parameters it does not matter whether the question
 *    is spoken normally, whispered or shouted.
 *     This distinction is already part of the event's EventType.
 *
 *
 * @author Mathias Sikos
 *
 */
public class Ask extends ActionPerformer {

	
    public Ask (ActionSay action) {
    	super(action);
    	
    }

	public static List<String> getEventParamNameList(EventTypeGeneral etg) {
		ActionMode mode = ActionMode.fromEventTypeGeneral(etg);
		List<String> result = new ArrayList<String>();
		switch (mode) {
		case askNormal:
		case askScream:
		case askWhisper:
	 		result.add(Value.VALUE_BY_NAME_EVENT_DIRECTION);
			result.add(Value.VALUE_BY_NAME_EVENT_TARGET);
	 		result.add(Value.VALUE_BY_NAME_EVENT_SENTENCE);
	 		result.add(Value.VALUE_BY_NAME_EVENT_SENTENCETYPE);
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

       	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_DIRECTION);
    	if (property.isValid()) {
    		addProperty(property);
    	}

      	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_INTENSITY);
    	if (property.isValid()) {
    		addProperty(property);
    	}

    	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_TARGET);
    	if (property.isValid()) {
    		addProperty(property);
    	}

 
      	property = properties.getValue(Value.VALUE_BY_NAME_ACTION_SENTENCE);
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
			
	 		ActionSay originalAction;
			ISpeaking actor;
			ISpeaking partner;
			ActionMode mode;
			
			String question;
			
			originalAction = (ActionSay) getOriginalActionObject();
			actor = (ISpeaking) originalAction.getActor();
			mode = originalAction.getMode();
			
			switch (mode) {
					
				case askNormal:
				case askScream:
				case askWhisper:
										

					break;
					
				case sayNormal:
				case sayScream:
				case sayWhisper:
										
					
					break;
					
				default:
					
			}
			
			setEvaluated();
		}
	}


   public List<SimulationObject> getTargets() {

    	List<SimulationObject> targets = new ArrayList<SimulationObject>();
    	SimulationObject target;

       	target =  ((ActionSay) this.getOriginalActionObject()).getTarget();
    	if (target.isSimulationObject()) {
    		targets.add(target);
    	}

    	return targets;
    	
    }
	
}
