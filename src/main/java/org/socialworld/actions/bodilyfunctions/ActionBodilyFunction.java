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


import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.Event;
import org.socialworld.core.EventToCauser;
import org.socialworld.core.EventToTarget;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.objects.Animal;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.properties.IDrinkable;
import org.socialworld.objects.concrete.animals.IFeeding;
import org.socialworld.objects.properties.IEatable;

/**
 * The class ActionBodilyFunction is derived from the abstract class AbstractAction.
 * All action objects that describe sleeping belong to this class.
 *
 * The execution of the action is handled in the class BodilyFunction,
 *   an object of which is stored as a property of the class ActionBodilyFunction.
 * To describe sleeping, the class has no further properties.
 *
 * The class ActionBodilyFunction is used to manage the action.
 * The corresponding class BodilyFunction is used to let the action take effect,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform() the execution object of the class BodilyFunction is created.
 *  In addition, the event for the action is created, with the execution object as its argument.
 *  The event is registered with the event management (EventMaster).
 *
 *  The name of the event (EventType)
 *   is determined depending on the action mode (ActionMode).
 *
 *  An action of the class ActionBodilyFunction is
 *  a) sleeping
 *  b) drinking
 *  c) eating
 *  d) urinating
 *  e) defecating
 *
 * @author Mathias Sikos
 *
 */
public class ActionBodilyFunction extends AbstractAction {

	BodilyFunction bodilyFunction;
	private SimulationObject item = NoSimulationObject.getObjectNothing();
	
	private static AccessTokenActionBodilyFunctions token = AccessTokenActionBodilyFunctions.getValid();

	public ActionBodilyFunction(ValueArrayList actionProperties) {
		super(actionProperties);
	}

	public ActionBodilyFunction(ActionBodilyFunction original) {
		super(original);
	}

	protected void setFurtherProperties(ValueArrayList actionProperties) {
		

	}

	protected void setFurtherProperties(AbstractAction original) {
	}
	
	/* (non-Javadoc)
	 * @see org.socialworld.actions.AbstractAction#perform()
	 */
	@Override
	public void perform() {
		
		boolean withEventTotarget = false;
		
		ValueProperty vp;

   		switch (mode) {
		case sleep:
			break;
		case drink:
			vp =  ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_mouth, PropertyName.inventory_mouth.toString());
			this.item = getObjectRequester().requestSimulationObject(token, vp, this);
//			this.item = ((Animal) actor).getMouthItem();
			if 	(!(this.item instanceof IDrinkable)) {
				// nothing drinkable in the mouth: the action cannot be carried out (2026-12-16)
				abort();
				return;
			}
			withEventTotarget = true;
			break;
		case eat:
			vp =  ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_mouth, PropertyName.inventory_mouth.toString());
			this.item = getObjectRequester().requestSimulationObject(token, vp, this);
//			this.item = ((Animal) actor).getMouthItem();
			if 	(!(this.item instanceof IEatable) || !IFeeding.eats(actor, this.item)) {
				// nothing eatable in the mouth: the action cannot be carried out, it does not run its duration
				// and nothing is eaten up (2026-12-16); the same if the actor does not eat that kind of food
				// (animal plan E4, 2026-12-21)
				abort();
				return;
			}
			withEventTotarget = true;
			break;
		case piss:
			break;
		case shit:
			break;

		default:
		}
		
		bodilyFunction = new BodilyFunction(this);
		
		Event event;
		EventType eventType;
		
		eventType = getEventToCauserType(mode);
		if (eventType != EventType.nothing) {
			event = new EventToCauser(eventType,    actor /* as causer*/,  ActualTime.asTime(),
						actor.getPosition(token),  bodilyFunction /* as performer */);
			addEvent(event);
		}
		
		if (withEventTotarget) {
			eventType = getEventToTargetType(mode);
			if (eventType != EventType.nothing) {
				event = new EventToTarget(eventType,    actor /* as causer*/,  ActualTime.asTime(),
							actor.getPosition(token),  bodilyFunction /* as performer */);
				addEvent(event);
			}
		}

		// seeing the action (animal plan E2.1b, 2026-12-22): the percipients in reach
		addPercipientEvent(actor.getPosition(token), bodilyFunction);
	}


	private EventType getEventToCauserType( ActionMode mode) {
		switch (mode) {
		case sleep:
			return EventType.selfSleep;
		case drink:
			return EventType.selfDrink;
		case eat:
			return EventType.selfEat;
		case piss:
			return EventType.selfPiss;
		case shit:
			return EventType.selfShit;
		default:
			return EventType.nothing;
		}
	}
	
	private EventType getEventToTargetType( ActionMode mode) {
		switch (mode) {
		case drink:
			return EventType.targetDrink;
		case eat:
			return EventType.targetEat;
		default:
			return EventType.nothing;
		}
	}
	
	public Value getItemAsValue(String valueName) {
		if (!this.item.isSimulationObject()) {
			return Value.getValueNothing();
		}
		else {
			return new Value(Type.simulationObject, valueName, this.item);
		}
	}

	public Value getItemDrinkAsValue(String valueName) { 
		if (!this.item.isSimulationObject()) {
			return Value.getValueNothing();
		}
		else {
			if 	 (this.item instanceof IDrinkable) {
				return new Value(Type.simulationObject, valueName, this.item);
			}
			else {
				return Value.getValueNothing();
			}
		}
	}

	public Value getItemEatAsValue(String valueName) { 
		if (!this.item.isSimulationObject()) {
			return Value.getValueNothing();
		}
		else {
			if 	 (this.item instanceof IEatable) {
				return new Value(Type.simulationObject, valueName, this.item);
			}
			else {
				return Value.getValueNothing();
			}
		}
	}

	public SimulationObject getItem() {
		return this.item;
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IEventParam paramObject) {
	
		super.requestPropertyList(paramObject);
		
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getItemAsValue(Value.VALUE_BY_NAME_ACTION_BF_ITEM));
		propertiesAsValueList.add(getItemDrinkAsValue(Value.VALUE_BY_NAME_ACTION_BF_ITEMDRINK));
		propertiesAsValueList.add(getItemEatAsValue(Value.VALUE_BY_NAME_ACTION_BF_ITEMEAT));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}
	
}
