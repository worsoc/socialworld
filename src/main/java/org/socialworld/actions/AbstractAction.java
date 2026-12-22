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
package org.socialworld.actions;


import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.Time;
import org.socialworld.calculation.IObjectReceiver;
import org.socialworld.calculation.IObjectSender;
import org.socialworld.calculation.NoObject;
import org.socialworld.calculation.ObjectRequester;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.Event;
import org.socialworld.core.EventToPercipient;
import org.socialworld.core.EventType;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.IEventParam;
import org.socialworld.core.Simulation;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.access.HiddenSimulationObject;

/**
 * @author Mathias Sikos (MatWorsoc)
 *
 * It's the base class for all simulation actions (actions done by simulation
 * objects). It collects all base action attributes. That are action type,
 * action mode, priority, earliest execution time, latest execution time,
 * duration, remained duration, intensity.
 *
 * The action objects of derived classes are managed in the ActionMaster
 *  and carried out by the ActionHandler.
 *
 * Carrying out an action consists of 2 steps:
 * a) initiating the execution
 * b) the action taking effect
 *
 * a) Initiating the execution:
 * The ActionMaster holds the ActionHandlers of all simulation objects
 *  and tells each ActionHandler to start executing an action or to continue an action.
 * The ActionHandler makes sure
 *  that the method perform() is called for the action object to be executed (a subclass of AbstractAction).
 * The method perform() is abstract and must be implemented in all subclasses.
 * The method perform() checks the action's data in advance,
 *  creates the corresponding performer object (see step b),
 *  creates the events to be triggered,
 *  adds the performer object to the events as an event property,
 *  and registers the events with the event management (EventMaster) (see step b).
 *
 * b) The action taking effect:
 * The principle is that all actions take effect through the processing of their events.
 * In step a), events for the actions were registered with the event management.
 * The event management processes the events according to its rules.
 * For each event, the evaluate method of the performer assigned to the event (a subclass of ActionPerformer) is called.
 * This in turn calls the method perform in the performer object.
 * That method determines the values needed for processing the event
 * 	from the action object, the executing object (i.e. the actor) and, if applicable, the target object.
 * These values are stored in a list in a standardised way
 *  and can be read by the event through standard methods.
 * Finally, the events' effects on the simulation objects and any reactions are determined.
 *
 * The class AbstractAction is the base class for the action objects of step a),
 *  i.e. it holds the data for initiating the execution (creating the performer and the event).
 *
 */
public abstract class AbstractAction implements IObjectSender, IObjectReceiver {
	public static final int MAX_ACTION_PRIORITY = 256;
	
	
	protected SimulationObject actor;
	private HiddenSimulationObject hiddenWriteAccesToActor;
	
	protected ActionType type;
	protected ActionMode mode;
	protected long minStartMillis;
	protected long maxStartMillis;
	protected int priority;   // higher value --> higher priority (better chance for perform the action)
	protected float intensity;
	protected int duration;
	protected int remainedDuration;

	protected boolean interruptable = false;
	protected boolean interrupted = false;
	protected boolean done = false;
	protected boolean aborted = false;
	
	private Simulation simulation = Simulation.getInstance();

	protected AbstractAction linkedAction;

	static private String[] standardPropertyNames = ActionType.getStandardPropertyNames();
	protected final String[] furtherPropertyNames;

	

	protected AbstractAction() {
		
		this.type = ActionType.ignore;
		this.furtherPropertyNames = this.type.getFurtherPropertyNames();
	}
	
	
	public AbstractAction(AbstractAction original) {
		
		setBaseProperties(original);
		this.furtherPropertyNames = this.type.getFurtherPropertyNames();
		setFurtherProperties(original);
	}
	
	protected AbstractAction(ValueArrayList actionProperties) {
		
		setBaseProperties(actionProperties);
		this.furtherPropertyNames = this.type.getFurtherPropertyNames();
		setFurtherProperties(actionProperties);
	}

	public void setActor(SimulationObject actor, HiddenSimulationObject hiddenWriteAccess) {
		this.hiddenWriteAccesToActor = hiddenWriteAccess;
		this.actor = actor;
	}

	public final void removeWriteAccess() {
		this.hiddenWriteAccesToActor = null;
	}

	protected  final HiddenSimulationObject getHiddenWriteAccessToActor(AbstractAction concreteAction) {
		if (this == concreteAction )
			return hiddenWriteAccesToActor;
		else
			// dummy
			return new HiddenSimulationObject();
	}

	public boolean isToBeIgnored() {
		return (type == ActionType.ignore);
	}
	

	
	private void setBaseProperties(ValueArrayList actionProperties) {
		
		ActionType type;
		ActionMode mode;
		float intensity;
		long minStartMillis;
		long maxStartMillis;
		int priority;
		int duration;
		
		Value v;
		Object o;
		
		v = actionProperties.getValue( standardPropertyNames[0]);
		o = v.getObject(Type.actionType);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("AbstractAction.setBaseProperties > type: o (getObject(Type.actionType)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			return;
		}
		else {
			type = (ActionType) o;
		}

		v = actionProperties.getValue( standardPropertyNames[1]);
		o = v.getObject(Type.actionMode);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("AbstractAction.setBaseProperties > mode: o (getObject(Type.actionMode)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			return;
		}
		else {
			mode = (ActionMode) o;
		}
	
		v = actionProperties.getValue( standardPropertyNames[2]);
		o = v.getObject(Type.floatingpoint);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("AbstractAction.setBaseProperties > intensity: o (getObject(Type.floatingpoint)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			intensity = 0;
		}
		else {
			intensity = (float) o;
		}
	
		Time time;
		
		v = actionProperties.getValue( standardPropertyNames[3]);
		o = v.getObject(Type.longinteger);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("AbstractAction.setBaseProperties > minStartMillis: o (getObject(Type.longinteger)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			time = new Time();
			minStartMillis = time.getTotalMilliseconds();
		}
		else {
			minStartMillis = (long) o;
		}
	
		v = actionProperties.getValue( standardPropertyNames[4]);
		o = v.getObject(Type.longinteger);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("AbstractAction.setBaseProperties > maxStartMillis: o (getObject(Type.longinteger)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			time = new Time();
			maxStartMillis = time.getTotalMilliseconds();
		}
		else {
			maxStartMillis = (long) o;
		}
		
		v = actionProperties.getValue( standardPropertyNames[5]);
		o = v.getObject(Type.integer);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("AbstractAction.setBaseProperties > priority: o (getObject(Type.integer)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			priority = 0;
		}
		else {
			priority = (int) o;
		}
		
		v = actionProperties.getValue( standardPropertyNames[6]);
		o = v.getObject(Type.integer);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("AbstractAction.setBaseProperties > duration: o (getObject(Type.integer)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			duration = 0;
		}
		else {
			duration = (int) o;
		}

		
		this.setType(type);
		this.setMode(mode);
		this.setIntensity(intensity);
		this.setMinStartMillis(minStartMillis);
		this.setMaxStartMillis(maxStartMillis);
		this.setPriority(priority);
		this.setDuration(duration);
		this.setRemainedDuration(duration);

		this.linkedAction = null;
		
		if (duration > 0) interruptable = true;
		
	}

	protected abstract void setFurtherProperties(ValueArrayList actionProperties);


	protected void setBaseProperties(AbstractAction original) {
		
		this.type = original.type;
		this.mode = original.mode;
		this.intensity = original.intensity;
		this.minStartMillis = original.minStartMillis;
		this.maxStartMillis = original.maxStartMillis;
		this.priority = original.priority;
		this.duration = original.duration;
		
	}

	protected abstract void setFurtherProperties(AbstractAction original);
	
	public abstract void perform();
	
	
	protected void addEvent(Event event) {
		simulation.getEventMaster().addEvent(event);
	}

	/**
	 * Lets the bystanders see the action (animal plan E2.1, 2026-12-22): the percipient event of the mode, if the
	 * mode has one (EventType.percipientOf), like ActionMove does it since EID 7.2.
	 *
	 * @param position
	 *            the position of the actor, read with the token of the action
	 * @param performer
	 *            the performer of the action, it gives the event parameters
	 */
	protected final void addPercipientEvent(Position position, ActionPerformer performer) {
		EventType eventType = EventType.percipientOf(mode.getEventTypeGeneral());
		if (eventType == EventType.nothing) return;
		addEvent(new EventToPercipient(eventType.getIndex(), actor /* as causer */, ActualTime.asTime(), position, performer));
	}
	
	/**
	 * The method sets the linked action.
	 * 
	 * @param linked action
	 */
	public void setLinkedAction (AbstractAction linkedAction) {
		this.linkedAction = linkedAction;
	}
	
	/**
	 * The method returns the linked action.
	 * It is null if there is no linked action.
	 * 
	 * @return linked action
	 */
	public AbstractAction getLinkedAction() {
		return linkedAction;
	}

	public SimulationObject getActor() {
		return actor;
	}
	
	public void setDone() {
		done = true;
	}
	
	public boolean isDone() {
		return done;
	}

	/**
	 * Aborts the action for a technical reason: it cannot be carried out (e.g. eating with nothing eatable in the
	 * mouth). It is done at once and has no consequence of a finished action (no eatUp). Not to be confused with an
	 * interruption, which comes from the simulation and lets the action go on later (2026-12-16).
	 */
	protected void abort() {
		this.aborted = true;
		this.done = true;
	}

	/** @return true if the action was aborted for a technical reason (see abort()) */
	public boolean isAborted() {
		return aborted;
	}
	
	public boolean isInterruptable() {
		return interruptable;
	}
	
	public boolean isInterrupted() {
		return interrupted;
	}
	
	public void interrupt() {
		
		this.setDuration(remainedDuration);
		this.setRemainedDuration(0);
		this.interrupted = true;
		
		
	}
	
	public void continueAfterInterrupt() {
		this.setRemainedDuration(duration);
		this.interrupted = false;
	}
	
	
	public void requestPropertyList(IEventParam paramObject) {
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(new Value(Type.floatingpoint, Value.VALUE_BY_NAME_ACTION_INTENSITY, this.intensity));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	}

	
	/**
	 * The methods returns the action type.
	 * 
	 * @return type
	 */
	public ActionType getType() {
		return this.type;
	}

	/**
	 * @param type
	 *            the type to set
	 */
	public void setType(final ActionType type) {
		this.type = type;
	}

	public long getExpectedMinEndMillis() {
	    return this.minStartMillis + this.remainedDuration;
	}

	public long getExpectedMaxEndMillis() {
	    return this.maxStartMillis + this.remainedDuration;
	}
	
	/**
	 * @return the minStartMillis
	 */
	public long getMinStartMillis() {
		return this.minStartMillis;
	}

	/**
	 * @param minStartMillis
	 *            the minStartMillis to set
	 */
	public void setMinStartMillis(final long minStartMillis) {
		this.minStartMillis = minStartMillis;
	}

	/**
	 * @return the maxStartMillis
	 */
	public long getMaxStartMillis() {
		return this.maxStartMillis;
	}

	/**
	 * @param long
	 *            the maxStartMillis to set
	 */
	public void setMaxStartMillis(final long maxStartMillis) {
		this.maxStartMillis = maxStartMillis;
	}

	/**
	 * The methods returns the action's priority.
	 * 
	 * @return priority
	 */
	public int getPriority() {
		return this.priority;
	}

	/**
	 * @param priority
	 *            the priority to set
	 */
	public void setPriority(final int priority) {
		this.priority = priority;
	}



	/**
	 * @return the mode
	 */
	public ActionMode getMode() {
		return this.mode;
	}

	/**
	 * @param mode
	 *            the mode to set
	 */
	public void setMode(final ActionMode mode) {
		this.mode = mode;
	}

	/**
	 * @return the intensity
	 */
	public float getIntensity() {
		return this.intensity;
	}

	/**
	 * @param intensity
	 *            the intensity to set
	 */
	public void setIntensity(final float intensity) {
		this.intensity = intensity;
	}

	/**
	 * @return the duration
	 */
	public long getDuration() {
		return this.duration;
	}

	/**
	 * @param duration
	 *            the duration to set
	 */
	public void setDuration(final int duration) {
		this.duration = duration;
	}

	/**
	 * The methods returns the action's remained duration.
	 * 
	 * @return remainedDuration
	 */
	public long getRemainedDuration() {
		return this.remainedDuration;
	}

	/**
	 * @param remainedDuration
	 *            the remainedDuration to set
	 */
	public void setRemainedDuration(final int remainedDuration) {
		this.remainedDuration = remainedDuration;
	}

	/**
	 * The method decrements the attribute remainedDuration. That means, an
	 * action needs less time to complete.
	 * 
	 * @param decrement
	 */
	public void lowerRemainedDuration(final int decrement) {
		this.remainedDuration -= decrement;
		
//		System.out.println("AbstractAction.lowerRemainedDuration(): " + toString() + "  " + actor.toString() + " noch offen: " + this.remainedDuration);
		if (this.remainedDuration <= 0) done = true;
	}

	/**
	 * The method increments the attribute remainedDuration. That means, an
	 * action needs more time to complete.
	 * 
	 * @param increment
	 */
	public void raiseRemainedDuration(final long increment) {
		this.remainedDuration += increment;
	}

	
	@Override
	public String toString() {
		return  "(" + this.type.toString() + ")"; //$NON-NLS-1$
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////implementing IObjectSender ///////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public int sendYourselfTo(IObjectReceiver receiver, int requestID) {
		return receiver.receiveObject(requestID, this);
	}
	public int sendYourselfTo(IAccessToken token, IObjectReceiver receiver, int requestID) {
		return receiver.receiveObject(requestID, this);
	}
	
	public IObjectSender copy() {
		return this;
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////implementing IObjectReceiver ///////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	protected final ObjectRequester getObjectRequester() {
	    return ObjectRequester.getInstance();
	}

	@Override
	public int receiveObject(int requestID, Object object) {
		getObjectRequester().receive(requestID, object);
		return 0;
	}


}