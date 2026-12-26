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


import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.Event;
import org.socialworld.core.EventToCauser;
import org.socialworld.core.EventToTarget;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;

/**
 * @author Mathias Sikos
 *
 * The class ActionHandle is derived from the abstract class AbstractAction.
 * All action objects that describe handling a simulation object belong to this class.
 * To describe handling, the class has the additional properties
 * for the items used from the inventory, the target object and the direction of the activity.
 * The execution of the action is handled in the class Handle,
 * an object of which is stored as a property of the class ActionHandle.
 *
 * The class ActionHandle is used to manage the action.
 * The corresponding class Handle is used to execute the action,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform(), in the case of handling with items,
 *   the item or items in the actor's hands are determined and stored in the instance variables item1 and item2.
 *  Then the execution object of the class Handle is created.
 *  Finally the event for the action is created, with the execution object as its argument.
 *  The event is registered with the event management (EventMaster).
 *
 *  The name of the event (EventType)
 *   is determined depending on the action mode (ActionMode).
 *
 *  An action of the class ActionHandle is
 *  a) handling the item(s) in the left or right hand, or both
 *  or
 *  b) pulling or pushing an item/living being that is not in the actor's possession
 *  or
 *  c) touching an item/living being that is not in the actor's possession
 *
 */
public class ActionHandle extends AbstractAction {

	private Handle handle;
	
	private Vector direction;
    // no initializer (2026-12-25): the constructor of AbstractAction sets it through setFurtherProperties, and an
    // initializer would run after that and overwrite it; the default comes in setDefaults, after super(...)
    private SimulationObject target;
    
	private SimulationObject item1 = NoSimulationObject.getObjectNothing();
	private SimulationObject item2 = NoSimulationObject.getObjectNothing();

	private static AccessTokenActionHandle token = AccessTokenActionHandle.getValid();

	public ActionHandle(ValueArrayList actionProperties) {
		super(actionProperties);
		setDefaults();
	}

	public ActionHandle(ActionHandle original) {
		super(original);
		setDefaults();
	}

	/** the defaults of the fields that setFurtherProperties left empty (see the note at the fields) */
	private void setDefaults() {
		if (this.target == null) this.target = NoSimulationObject.getObjectNothing();
	}
	
	protected void setFurtherProperties(ValueArrayList actionProperties) {

		Value value;
		
		SimulationObject target;
		Vector direction;

		value =  actionProperties.getValue(furtherPropertyNames[0]);
		if (value.isValid()) {
			target = getObjectRequester().requestSimulationObject(token, value, this);
			this.setTarget(target);
		}

		value =  actionProperties.getValue(furtherPropertyNames[1]);
		if (value.isValid()) {
			direction = getObjectRequester().requestVector(token, value, this);
			this.setDirection(direction);
		}

	}

	protected void setFurtherProperties(AbstractAction original) {
		setTarget(((ActionHandle) original).getTarget());
		setDirection(((ActionHandle) original).getDirection());
	}

	/* (non-Javadoc)
	 * @see org.socialworld.actions.AbstractAction#perform()
	 */
	@Override
	public void perform() {

		// TODO continuation of a handle action that belongs more than one time union
		
		boolean withEventToTarget = true;
		
		ValueProperty vp;

		// items in the hands are a matter of humanoids (animal plan B2, 2026-12-21; H1): for any other actor abort
		if (needsHands(mode) && !(actor instanceof Humanoid)) {
			abort();
			return;
		}

   		switch (mode) {
		case useItemLeftHand:
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_leftHand, PropertyName.inventory_leftHand.toString());
			this.item1 = getObjectRequester().requestSimulationObject(token, vp, this);
// vormals:			item1 = ((Human) actor).getLeftHandItem();
			if (!this.item1.isSimulationObject()) return;
			break;
		case useItemRightHand:
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_rightHand, PropertyName.inventory_rightHand.toString());
			this.item1 = getObjectRequester().requestSimulationObject(token, vp, this);
//vormals:			item1 = ((Human) actor).getRightHandItem();
			if (!this.item1.isSimulationObject()) return;
			break;
		case useTwoItems:
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_rightHand, PropertyName.inventory_rightHand.toString());
			this.item1 = getObjectRequester().requestSimulationObject(token, vp, this);
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_leftHand, PropertyName.inventory_leftHand.toString());
			this.item2 = getObjectRequester().requestSimulationObject(token, vp, this);
//	vormals:		item1 = ((Human) actor).getRightHandItem();
//	vormals:		item2 = ((Human) actor).getLeftHandItem();
			if (!this.item1.isSimulationObject() | !this.item2.isSimulationObject()) return;
			break;
		case combineItems_AddLeftToRight:
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_rightHand, PropertyName.inventory_rightHand.toString());
			this.item1 = getObjectRequester().requestSimulationObject(token, vp, this);
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_leftHand, PropertyName.inventory_leftHand.toString());
			this.item2 = getObjectRequester().requestSimulationObject(token, vp, this);
//			item1 = ((Human) actor).getRightHandItem();
//			item2 = ((Human) actor).getLeftHandItem();
			if (!this.item1.isSimulationObject() | !this.item2.isSimulationObject()) return;
			break;
		case combineItems_AddRightToLeft:
			// F2 (2026-11-23): item1 is the left hand (it was item2, which the next line overwrote, so item1 stayed nothing)
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_leftHand, PropertyName.inventory_leftHand.toString());
			this.item1 = getObjectRequester().requestSimulationObject(token, vp, this);
			vp =  ((Humanoid) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_rightHand, PropertyName.inventory_rightHand.toString());
			this.item2 = getObjectRequester().requestSimulationObject(token, vp, this);
//	vormals:		item1 = ((Human) actor).getLeftHandItem();
//	vormals:		item2 = ((Human) actor).getRightHandItem();
			if (!this.item1.isSimulationObject() | !this.item2.isSimulationObject()) return;
			break;
		case pull:
		case push:
			if (!this.target.isSimulationObject()) return;
			break;
		case hand:
		case foot:
			if (!this.target.isSimulationObject()) {
				withEventToTarget = false;
			}
			break;
		default:
		}

   		this.handle = new Handle(this);
  
   		Event event;
   		EventType eventType;
   		
   		if (withEventToTarget) {
			eventType = getEventToTargetType(type, mode);
			if (eventType != EventType.nothing) {
				event = new EventToTarget( eventType,    actor /* as causer*/,  ActualTime.asTime(),
								actor.getPosition(token),  handle /* as performer */);
				addEvent(event);
			}
   		}
   		
		eventType = getEventToCauserType(type, mode);
		if (eventType != EventType.nothing) {
			event = new EventToCauser( eventType,    actor /* as causer*/,  ActualTime.asTime(),
							actor.getPosition(token),  handle /* as performer */);
			addEvent(event);
		}

		// seeing the action (animal plan E2.1b, 2026-12-22): the percipients in reach
		addPercipientEvent(actor.getPosition(token), handle);
		
		
	}

	/** Whether the mode works with the items in the hands (animal plan B2): then the actor must be a humanoid. */
	static boolean needsHands(ActionMode mode) {
		switch (mode) {
		case useItemLeftHand:
		case useItemRightHand:
		case useTwoItems:
		case combineItems_AddLeftToRight:
		case combineItems_AddRightToLeft:
			return true;
		default:
			return false;
		}
	}

	private EventType getEventToTargetType(ActionType type, ActionMode mode) {

		switch (type) {
			case handleItem:
				switch (mode) {
					case useTwoItems:
						return EventType.targetHandleItemUse2;
					case useItemLeftHand:
						return EventType.targetHandleItemUseLeft;
					case useItemRightHand:
						return EventType.targetHandleItemUseRight;
					case combineItems_AddRightToLeft:
						return EventType.targetHandleItemAddRtoL;
					case combineItems_AddLeftToRight:
						return EventType.targetHandleItemAddLtoR;
					case pull:
						return EventType.targetHandleItemPull;
					case push:
						return EventType.targetHandleItemPush;
					default:
						return EventType.nothing;
				}
			
			case touch:
				switch (mode) {
					case hand:
						return EventType.targetTouchByHand;
					case foot:
						return EventType.targetTouchByFoot;
					default:
						return EventType.nothing;
				}
			default:
				return EventType.nothing;
				
		}
		
	}

	
	private EventType getEventToCauserType(ActionType type, ActionMode mode) {

		switch (type) {
			case handleItem:
				switch (mode) {
					case useTwoItems:
						return EventType.selfHandleItemUse2;
					case useItemLeftHand:
						return EventType.selfHandleItemUseLeft;
					case useItemRightHand:
						return EventType.selfHandleItemUseRight;
					case combineItems_AddRightToLeft:
						return EventType.selfHandleItemAddRtoL;
					case combineItems_AddLeftToRight:
						return EventType.selfHandleItemAddLtoR;
					case pull:
						return EventType.selfHandleItemPull;
					case push:
						return EventType.selfHandleItemPush;
					default:
						return EventType.nothing;
				}
			
			case touch:
				switch (mode) {
					case hand:
						return EventType.selfTouchByHand;
					case foot:
						return EventType.selfTouchByFoot;
					default:
						return EventType.nothing;
				}
			default:
				return EventType.nothing;
				
		}
		
	}

	/**
	 * @return the direction
	 */
	private Vector getDirection() {
		return this.direction;
	}

	/**
	 * @return the direction
	 */
	public Value getDirectionAsValue(String valueName) {
		Vector direction;
		if (!this.target.isSimulationObject()) {
			direction = new Vector(this.direction);
		}
		else {
			direction = actor.getPosition(token).getDirectionTo(this.target.getPosition(token));
		}
		return new Value(Type.vector, valueName, direction);
	}

	/**
	 * @param direction
	 *            the direction to set
	 */
	public void setDirection(final Vector direction) {
		this.direction = direction;
	}

	public Value getItem1AsValue(String valueName) {
		return new Value(Type.simulationObject, valueName, this.item1);
	}

	protected SimulationObject getItem1() {
		return this.item1;
	}

	public Value getItem2AsValue(String valueName) {
		return new Value(Type.simulationObject, valueName, this.item2);
	}

	protected SimulationObject getItem2() {
		return this.item2;
	}
	
	public void setTarget(SimulationObject target) {
		this.target = target;
	}
	
	protected SimulationObject getTarget() {
		return this.target;
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IEventParam paramObject) {
	
		super.requestPropertyList(paramObject);
		
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getItem1AsValue(Value.VALUE_BY_NAME_ACTION_ITEM1));
		propertiesAsValueList.add(getItem2AsValue(Value.VALUE_BY_NAME_ACTION_ITEM2));
		propertiesAsValueList.add(getDirectionAsValue(Value.VALUE_BY_NAME_ACTION_DIRECTION));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}

}
