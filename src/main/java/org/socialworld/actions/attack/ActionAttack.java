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


import org.socialworld.GlobalSwitches;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.Event;
import org.socialworld.core.EventToCandidates;
import org.socialworld.core.EventToCauser;
import org.socialworld.core.EventToPercipient;
import org.socialworld.core.EventToTarget;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.properties.IWeapon;
import org.socialworld.objects.Animal;

/**
 * The class ActionAttack is derived from the abstract class AbstractAction.
 * All action objects that describe attacks belong to this class.
 * To describe an attack, the class has the additional properties
 * for the weapon used, if any, and the target object.
 * The execution of the action is handled in the class Attack,
 * an object of which is stored as a property of the class ActionAttack.
 *
 * The class ActionAttack is used to manage the action.
 * The corresponding class Attack is used to execute the action,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform(), in the case of an attack with a weapon,
 *   the actor's weapon is determined and stored in the instance variable weapon.
 *  Then the execution object of the class Attack is created.
 *  Finally the event for the action is created, with the execution object as its argument.
 *  The event is registered with the event management (EventMaster).
 *
 *  The name of the event (EventType)
 *   is determined depending on the action type (ActionType) and the action mode (ActionMode).
 *
 *  An action of the class ActionAttack is
 *  a) an attack with a weapon in the left or right hand, or both
 *  or
 *  b) a punch (straight, hook or uppercut) with the left or right
 *
 * @author Mathias Sikos
 *
 *
 */
public class ActionAttack extends AbstractAction {
	private Attack attack;
	private IWeapon weapon;
	SimulationObject target = NoSimulationObject.getObjectNothing();
	
	private static AccessTokenActionAttack token = AccessTokenActionAttack.getValid();
	
	public ActionAttack(ValueArrayList actionProperties) {
		super(actionProperties);
	}

	
	public ActionAttack(ActionAttack original) {
		super(original);
	}

	protected void setFurtherProperties(ValueArrayList actionProperties) {

		Value value;
		
		SimulationObject target;

		value =  actionProperties.getValue(furtherPropertyNames[0]);
		// TODO there is no target, why?
		if (value.isValid()) {
			target = getObjectRequester().requestSimulationObject(token, value, this);
			this.setTarget(target);
		}

	}

	protected void setFurtherProperties(AbstractAction original) {
		setTarget(((ActionAttack) original).getTarget());
	}
	
	/* (non-Javadoc)
	 * @see org.socialworld.actions.AbstractAction#perform()
	 */
	@Override
	public void perform() {
		
		SimulationObject itemLeft;
		SimulationObject itemRight;
		IWeapon weapon = null;

		ValueProperty vp;
		
		switch (type) {
		
		case useWeapon:
	   		switch (mode) {
			case weaponLeftStab:
			case weaponLeftStroke:
			case weaponLeftBackhand:
				vp = ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_leftHand, PropertyName.inventory_leftHand.toString());
				itemLeft = getObjectRequester().requestSimulationObject(token, vp, this);
				if (itemLeft instanceof IWeapon) {
					weapon = (IWeapon) itemLeft;
				}
				else {
					weapon = IWeapon.getObjectNothing();
				}
				break;
			case weaponRightStab:
			case weaponRightStroke:
			case weaponRightBackhand:
				vp = ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_rightHand, PropertyName.inventory_rightHand.toString());
				itemRight = getObjectRequester().requestSimulationObject(token, vp, this);
				if (itemRight instanceof IWeapon) {
					weapon = (IWeapon) itemRight;
				}
				else {
					weapon = IWeapon.getObjectNothing();
				}
				break;
			case weaponClub:
				vp = ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_leftHand, PropertyName.inventory_leftHand.toString());
				itemLeft = getObjectRequester().requestSimulationObject(token, vp, this);
				vp = ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_rightHand, PropertyName.inventory_rightHand.toString());
				itemRight = getObjectRequester().requestSimulationObject(token, vp, this);
				// inventory concept V7 (2026-11-23): the weapon of the right hand, else of the left one (before only the
				// left one was looked at, so the cudgel in the right hand was never used)
				weapon = clubWeapon(itemLeft, itemRight);
		  		break;
			default:
				weapon = IWeapon.getObjectNothing();
			}
	   		break;
		case punch:
			switch (mode) {
			case punchLeftFistStraight:
			case punchLeftFistSideways:
			case punchLeftFistUpward:
				vp = ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_leftHand, PropertyName.inventory_leftHand.toString());
				itemLeft = getObjectRequester().requestSimulationObject(token, vp, this);
				if (itemLeft instanceof IWeapon) {
					weapon = (IWeapon) itemLeft;
				}
				else {
					weapon = IWeapon.getObjectNothing();
				}
				break;
			case punchRightFistStraight:
			case punchRightFistSideways:
			case punchRightFistUpward:
				// a weapon in the fist is not necessary (the attack takes place without one)
				vp = ((Animal) actor).getStateProperty(token, PropertyName.stateInventory, PropertyName.inventory_rightHand, PropertyName.inventory_rightHand.toString());
				itemRight = getObjectRequester().requestSimulationObject(token, vp, this);
				if (itemRight instanceof IWeapon) {
					weapon = (IWeapon) itemRight;
				}
				else {
					weapon = IWeapon.getObjectNothing();
				}
				break;
			default:
				weapon = IWeapon.getObjectNothing();
			
			}
			break;
	   	default:
	   		weapon = IWeapon.getObjectNothing();
		}
		
		
   		this.weapon = weapon;
   		if (GlobalSwitches.OUTPUT_DEBUG_WEAPON && type == ActionType.useWeapon) {
   			System.out.println("WEAPON " + actor.getObjectID() + " " + mode + " with "
   					+ (weapon instanceof SimulationObject && ((SimulationObject) weapon).isSimulationObject()
   						? ((SimulationObject) weapon).getObjectID() + " " + weapon.getClass().getSimpleName() : "no weapon"));
   		}
   		
   		// without a weapon the attack takes place as well (since 2026-11-18): a punch is done by the fist,
   		// and useWeapon is seen more relaxed; the weapon stays IWeapon.getObjectNothing()
   		
      	this.attack = new Attack( this);
      				
      	Event event;
		EventType eventType;
     	
		eventType = getEventToCandidatesType(type, mode);
		if (eventType != EventType.nothing) {
			event = new EventToCandidates(eventType ,    actor /* as causer*/,  ActualTime.asTime(),
							actor.getPosition(token),  attack /* as performer */);
			addEvent(event);
		}
		
		eventType = getEventToTargetType(type, mode);
		if (eventType != EventType.nothing) {
			event = new EventToTarget(eventType,    actor /* as causer*/,  ActualTime.asTime(),
							actor.getPosition(token),  attack /* as performer */);
			addEvent(event);
		}
		
		eventType = getEventToCauserType(type, mode);
		if (eventType != EventType.nothing) {
			event = new EventToCauser(eventType,    actor /* as causer*/,  ActualTime.asTime(),
					actor.getPosition(token),  attack /* as performer */);
			addEvent(event);
		}

		// seeing someone strike (animal plan E2.1a, 2026-12-22): the percipients in reach, like ActionMove;
		// the event parameters name the target (event_target), so a bystander knows who is struck
		eventType = getEventToPercipientType(type, mode);
		if (eventType != EventType.nothing) {
			event = new EventToPercipient(eventType.getIndex(),    actor /* as causer*/,  ActualTime.asTime(),
					actor.getPosition(token),  attack /* as performer */);
			addEvent(event);
		}
		
	}

	/** The event for the bystanders of a blow (animal plan E2.1a): every punch and every weapon mode has one. */
	static EventType getEventToPercipientType(ActionType type, ActionMode mode) {
		switch (type) {
		case useWeapon:
			switch (mode) {
			case weaponClub: return EventType.percipientWeaponClub;
			case weaponLeftStab: return EventType.percipientWeaponLeftStab;
			case weaponLeftStroke: return EventType.percipientWeaponLeftStroke;
			case weaponLeftBackhand: return EventType.percipientWeaponLeftBackhand;
			case weaponRightStab: return EventType.percipientWeaponRightStab;
			case weaponRightStroke: return EventType.percipientWeaponRightStroke;
			case weaponRightBackhand: return EventType.percipientWeaponRightBackhand;
			default: return EventType.nothing;
			}
		case punch:
			switch (mode) {
			case punchLeftFistStraight: return EventType.percipientPunchLeftFistStraight;
			case punchLeftFistSideways: return EventType.percipientPunchLeftFistSideways;
			case punchLeftFistUpward: return EventType.percipientPunchLeftFistUpward;
			case punchRightFistStraight: return EventType.percipientPunchRightFistStraight;
			case punchRightFistSideways: return EventType.percipientPunchRightFistSideways;
			case punchRightFistUpward: return EventType.percipientPunchRightFistUpward;
			default: return EventType.nothing;
			}
		default:
			return EventType.nothing;
		}
	}

	
	
	private EventType getEventToCandidatesType(ActionType type, ActionMode mode ) {
		EventType eventType;
		
    		switch (type) {
    		case useWeapon:
    			
    			switch (mode) {
      			case weaponClub:
    				eventType = EventType.candidatesWeaponClub;
    				break;
      			case weaponLeftStab:
    				eventType = EventType.candidatesWeaponLeftStab;
    				break;
    			case weaponLeftStroke:
    				eventType = EventType.candidatesWeaponLeftStroke;
    				break;
      			case weaponLeftBackhand:
    				eventType = EventType.candidatesWeaponLeftBackhand;
    				break;
     			case weaponRightStab:
    				eventType = EventType.candidatesWeaponRightStab;
    				break;
    			case weaponRightStroke:
    				eventType = EventType.candidatesWeaponRightStroke;
    				break;
      			case weaponRightBackhand:
    				eventType = EventType.candidatesWeaponRightBackhand;
    				break;
    			default:
    				eventType = EventType.nothing;
    			}
    			
    			break;
    			
    		case punch:
    			switch (mode) {
    			case punchLeftFistStraight:
      				eventType = EventType.candidatesPunchLeftFistStraight;
    				break;
       			case punchLeftFistSideways:
      				eventType = EventType.candidatesPunchLeftFistSideways;
    				break;
       			case punchLeftFistUpward:
      				eventType = EventType.candidatesPunchLeftFistUpward;
    				break;
       			case punchRightFistStraight:
      				eventType = EventType.candidatesPunchRightFistStraight;
    				break;
       			case punchRightFistSideways:
      				eventType = EventType.candidatesPunchRightFistSideways;
    				break;
       			case punchRightFistUpward:
      				eventType = EventType.candidatesPunchRightFistUpward;
    				break;
   				
 	   			default:
					eventType = EventType.nothing;
    			
    			}
    			
    			break;
    			
    		default:
				eventType = EventType.nothing;
   			
    		}

	
	  	return eventType;
	}

	private EventType getEventToTargetType(ActionType type, ActionMode mode ) {
		EventType eventType;
		
    		switch (type) {
    		case useWeapon:
    			
    			switch (mode) {
      			case weaponClub:
    				eventType = EventType.targetWeaponClub;
    				break;
      			case weaponLeftStab:
    				eventType = EventType.targetWeaponLeftStab;
    				break;
    			case weaponLeftStroke:
    				eventType = EventType.targetWeaponLeftStroke;
    				break;
      			case weaponLeftBackhand:
    				eventType = EventType.targetWeaponLeftBackhand;
    				break;
     			case weaponRightStab:
    				eventType = EventType.targetWeaponRightStab;
    				break;
    			case weaponRightStroke:
    				eventType = EventType.targetWeaponRightStroke;
    				break;
      			case weaponRightBackhand:
    				eventType = EventType.targetWeaponRightBackhand;
    				break;
    			default:
    				eventType = EventType.nothing;
    			}
    			
    			break;
    			
    		case punch:
    			switch (mode) {
    			case punchLeftFistStraight:
      				eventType = EventType.targetPunchLeftFistStraight;
    				break;
       			case punchLeftFistSideways:
      				eventType = EventType.targetPunchLeftFistSideways;
    				break;
       			case punchLeftFistUpward:
      				eventType = EventType.targetPunchLeftFistUpward;
    				break;
       			case punchRightFistStraight:
      				eventType = EventType.targetPunchRightFistStraight;
    				break;
       			case punchRightFistSideways:
      				eventType = EventType.targetPunchRightFistSideways;
    				break;
       			case punchRightFistUpward:
      				eventType = EventType.targetPunchRightFistUpward;
    				break;
   				
 	   			default:
					eventType = EventType.nothing;
    			
    			}
    			
    			break;
    			
    		default:
				eventType = EventType.nothing;
   			
    		}

	
	  	return eventType;
	}
	
	private EventType getEventToCauserType(ActionType type, ActionMode mode ) {
		EventType eventType;
		
    		switch (type) {
    		case useWeapon:
    			
    			switch (mode) {
      			case weaponClub:
    				eventType = EventType.selfWeaponClub;
    				break;
      			case weaponLeftStab:
    				eventType = EventType.selfWeaponLeftStab;
    				break;
    			case weaponLeftStroke:
    				eventType = EventType.selfWeaponLeftStroke;
    				break;
      			case weaponLeftBackhand:
    				eventType = EventType.selfWeaponLeftBackhand;
    				break;
     			case weaponRightStab:
    				eventType = EventType.selfWeaponRightStab;
    				break;
    			case weaponRightStroke:
    				eventType = EventType.selfWeaponRightStroke;
    				break;
      			case weaponRightBackhand:
    				eventType = EventType.selfWeaponRightBackhand;
    				break;
    			default:
    				eventType = EventType.nothing;
    			}
    			
    			break;
    			
    		case punch:
    			switch (mode) {
    			case punchLeftFistStraight:
      				eventType = EventType.selfPunchLeftFistStraight;
    				break;
       			case punchLeftFistSideways:
      				eventType = EventType.selfPunchLeftFistSideways;
    				break;
       			case punchLeftFistUpward:
      				eventType = EventType.selfPunchLeftFistUpward;
    				break;
       			case punchRightFistStraight:
      				eventType = EventType.selfPunchRightFistStraight;
    				break;
       			case punchRightFistSideways:
      				eventType = EventType.selfPunchRightFistSideways;
    				break;
       			case punchRightFistUpward:
      				eventType = EventType.selfPunchRightFistUpward;
    				break;
   				
 	   			default:
					eventType = EventType.nothing;
    			
    			}
    			
    			break;
    			
    		default:
				eventType = EventType.nothing;
   			
    		}

	
	  	return eventType;
	}
	
	/** The weapon of a club blow: the one in the right hand, else the one in the left, else none. */
	static IWeapon clubWeapon(Object itemLeft, Object itemRight) {
		if (itemRight instanceof IWeapon) return (IWeapon) itemRight;
		if (itemLeft instanceof IWeapon) return (IWeapon) itemLeft;
		return IWeapon.getObjectNothing();
	}

	public Value getWeaponAsValue(String valueName) {
		return new Value(Type.simulationObject, valueName, this.weapon);
	}
	
	public IWeapon getWeapon() {
		return this.weapon;
	}
	
	/** The target as a value; without a target the nothing object. */
	public Value getTargetAsValue(String valueName) {
		return new Value(Type.simulationObject, valueName, struckOrNothing(this.target));
	}

	static SimulationObject struckOrNothing(SimulationObject target) {
		return (target == null) ? NoSimulationObject.getObjectNothing() : target;
	}

	public void setTarget(SimulationObject target) {
		this.target = target;
	}
	
	public SimulationObject getTarget() {
		return this.target;
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IEventParam paramObject) {
	
		super.requestPropertyList(paramObject);
		
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getWeaponAsValue(Value.VALUE_BY_NAME_ACTION_WEAPON));
		// the struck one, for event_target (animal plan E2.1a)
		propertiesAsValueList.add(getTargetAsValue(Value.VALUE_BY_NAME_ACTION_TARGET));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}
	
	
}
