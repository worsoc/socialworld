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
package org.socialworld.actions;

import java.util.List;

import org.socialworld.calculation.IObjectReceiver;
import org.socialworld.calculation.ObjectRequester;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.descriptions.Action2PerformerAssignment;
import org.socialworld.calculation.descriptions.Action2PerformerDescription;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.IEventParam;
import org.socialworld.objects.SimulationObject;

/**
 * @author Mathias Sikos
 *
 * ActionPerformer is the base class (abstract class) for simulation objects' actions taking effect.
 * It implements the interface IEventParam
 *  and thus works as a property of events derived from actions.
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
 *  creates the corresponding performer object of a subclass of ActionPerformer (see step b),
 *  creates the events to be triggered,
 *  adds the performer object to the events as an event property,
 *  and registers the events with the event management (EventMaster) (see step b).
 *
 * b) The action taking effect:
 * The principle is that all actions take effect through the processing of their events.
 * In step a), events for the actions were registered with the event management.
 * The event management processes the events according to its rules.
 * For each event of the class EventToCandidates, i.e. events triggered by actions,
 *  the evaluate method of the performer assigned to the event (a subclass of ActionPerformer) is called.
 * This in turn calls the method perform() (abstract in the class ActionPerformer) in the performer object.
 * That method determines the values needed for processing the event
 * 	from the action object, the executing object (i.e. the actor) and, if applicable, the target object.
 * These values are stored in a list in a standardised way
 *  and can be read by the event through standard methods.
 * Finally, the events' effects on the simulation objects and any reactions are determined.
 *
 * The class ActionPerformer is the base class for the action objects of step b),
 *  i.e. it holds the data for calculating the effects, which is triggered by the event processing.
 *
 * The data is stored in the list eventParams (a ValueArrayList (List<Value>)).
 * Each Value in this list has a name through which the event can access exactly the value it needs.
 * This way the event processing can access the data of the triggering action in a standardised way.
 *
 */
public abstract class ActionPerformer implements IEventParam , IObjectReceiver{


    private ValueArrayList eventParams;
    private boolean evaluated = false;
    
    private boolean actionPropertiesAreRequested = false;
    private ValueArrayList actionAndActorProperties;
    		
    private AbstractAction action;
    
	protected int requestValueID = 0;
	
	
	private static AccessTokenAction token = AccessTokenAction.getValid();

    public ActionPerformer (AbstractAction action) {
    	
    	this.action = action;
    	this.actionAndActorProperties = new ValueArrayList();
    	this.eventParams = new ValueArrayList();
    }
    
    protected abstract void perform();
    
	public int getPriority() {
		return this.action.getPriority();
	}

	public void answerPropertiesRequest(ValueArrayList properties) {
		
		if (actionPropertiesAreRequested) {
			choosePropertiesFromPropertyList(properties);
		}
		
	}
    
    protected abstract void choosePropertiesFromPropertyList(ValueArrayList properties);
    
    protected void addProperty(Value value) {
    	actionAndActorProperties.add(value);
    }
    
	/* (non-Javadoc)
	 * @see org.socialworld.core.IEventParam#evaluate()
	 */
	@Override
   public final void evaluate() {
		
		
		if (!this.isEvaluated()) {
		
			SimulationObject actor =  this.action.getActor();
			ActionMode actionMode = this.action.getMode();
			
			actionPropertiesAreRequested = true;
			actor.requestPropertyList(token, this);
			this.action.requestPropertyList(this);
			actionPropertiesAreRequested = false;
			
			Action2PerformerDescription descriptionForMode =
					Action2PerformerAssignment.getInstance().getAction2PerformerDescription(actionMode);
			
			addParam(new Value(Type.simulationObject, Value.VALUE_BY_NAME_EVENT_CAUSER, actor));
			
			for (int i = 0; i < descriptionForMode.countFunctions(); i++) {
				addParam(descriptionForMode.getFunction(i).calculate(actionAndActorProperties));
			}
			
	    	perform();
	    	
		}
		
    }
    
	/* (non-Javadoc)
	 * @see org.socialworld.core.IEventParam#isValid()
	 */
	@Override
    public boolean isEvaluated() {
		return evaluated;
	}
	
	public Value getParamListAsValue() {
		return new Value(Type.valueList, Value.VALUE_BY_NAME_EVENT_PARAMS, eventParams);
	}
	
	public ValueArrayList getParamList() {
		return this.eventParams;
	}

	public Value getParam(String name) {
		return eventParams.getValue(name);
	}

	/* (non-Javadoc)
	 * @see org.socialworld.core.IEventParam#getParam(int)
	 */
	@Override
	public Value getParam(Type type) {
		// 1 ... always first occurence
		return eventParams.getValue(type, 1);
	}

	protected  void addParam(Value param) {
		this.eventParams.add(param);
	}

	protected void setParam(Value param) {
		int indexParam = findParam(param.getName());
		if (indexParam >= 0)
			setParam(indexParam, param);
		else
			addParam( param);
	}
	
	private int findParam(String name) {
		return this.eventParams.findValue(name);
	}
	
	/* (non-Javadoc)
	 * @see org.socialworld.core.IEventParam#find(org.socialworld.calculation.Type)
	 */
	private void setParam(int index, Value param) {
			this.eventParams.set(index, param);
	}
	
	
	protected void setEvaluated() {
		this.evaluated = true;
	}
	
	protected AbstractAction getOriginalActionObject() {
		return this.action;
	}

	
    public abstract List<SimulationObject> getTargets();

	protected final ObjectRequester getObjectRequester() {
	    return ObjectRequester.getInstance();
	}

	@Override
	public int receiveObject(int requestID, Object object) {
		getObjectRequester().receive(requestID, object);
		return 0;
	}

}
