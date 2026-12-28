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


import org.socialworld.calculation.geometry.Vector;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionNothing;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Attribute;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.calculation.IObjectReceiver;
import org.socialworld.calculation.IObjectSender;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.calculation.ObjectRequester;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.application.FoodSmell;
import org.socialworld.calculation.application.Scheduler;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.conversation.Lexem;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.ActionHandler;
import org.socialworld.core.AllWords;
import org.socialworld.core.Event;
import org.socialworld.core.TechnicalEvent;
import org.socialworld.core.EventToPercipient;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.core.SearchActionDescription;
import org.socialworld.core.Simulation;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.concrete.*;
import org.socialworld.objects.connections.Connection;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.objects.properties.IEatable;
import org.socialworld.objects.properties.IPerceptible;
import org.socialworld.objects.statics.Mapping_Base2LexemIDHigherPart;
import org.socialworld.tools.StringTupel;
import org.socialworld.objects.grouping.GroupingPraefix;

/**
 * Every simulation object (actor in the simulation) is inherited from the abstract class SimulationObject:
 * animals and humans, items, gods and magic. The concrete classes are listed in EnumBaseSimObj and its sub enumerations.
 *
 * A simulation object consists of two parts:
 *  - the object itself (this class), which other parts of the simulation see and query,
 *  - its state (StateSimulationObject and its subclasses), which holds the changing data
 *    such as position, attributes, inventory and knowledge.
 * Additional states (StatePerceptible, StateAppearance, StateComposition and add-ons)
 * describe how the object can be perceived, how it looks and what it is made of.
 *
 * Write access to the object and its state is guarded by a WriteAccessToSimulationObject.
 * Only the holder of that guard can change the state; everybody else reads properties
 * through getProperty() with an access token (IAccessToken), which decides what may be read.
 *
 * The object takes part in the simulation through
 *  - its ActionHandler, which carries out the object's actions (insertAction(), stopActualAction()),
 *  - the event processing, which decides by influence, reaction and perception types
 *    how the object is affected by an event and how it reacts,
 *  - the perception, by which other objects can see it (checkChanceToBeSeen()).
 *
 * isA(), check() and isElementOf() answer questions about the object for expressions
 * (does it implement an interface, does a method return true, does it belong to a group).
 * Each object has an ID that is unique within its type's band (see ObjectMaster)
 * and a lexem, the word used for it in conversation and knowledge.
 *
 * @author Mathias Sikos (MatWorsoc)
 */
public abstract class SimulationObject implements IObjectSender, IObjectReceiver, IPerceptible {
	
	//private GroupingOfSimulationObjects goso = GroupingOfSimulationObjects.getInstance();
	
	private   EnumBaseSimObj	belongsTo;
	private		int 			objectID;
	
	private boolean 			justCreated;
	private boolean 			initialized = false;
	
	private Lexem				lexem;
	
	
	private StateSimulationObject state;

	// add on states
	private StatePerceptible statePerceptible = StatePerceptible.getObjectNothing();
	private StateAppearance stateAppearance = StateAppearance.getObjectNothing();
	private StateComposition stateComposition = StateComposition.getObjectNothing();
	
	private 	ActionHandler 	actionHandler;

	/** set once, when the object leaves the simulation (eaten up ...); read by all threads */
	private volatile boolean	gone = false;
	
	
	
	private static AccessTokenSimulationObject token = AccessTokenSimulationObject.getValid();

	private int levelObjectSearchBase25;
	private int levelObjectSearchBase9;
	
	private	WriteAccessToSimulationObject guard;
	private GrantedAccessToProperty grantAccessToAllProperties[];
	private GrantedAccessToProperty grantAccessToPropertyAction[];
	
///////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////   meta information    ////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
			new StringTupel("StatePerceptible", PropertyName.statePerceptible.name()),
			new StringTupel("StateAppearance", PropertyName.stateAppearance.name()),
			new StringTupel("StateComposition", PropertyName.stateComposition.name())
			} ;
	private static StringTupel[] propMethodsMetaInfos = new StringTupel[] {} ;

	/**
	 * @return true if a developer has changed the class by hand (annotation ModifiedByDeveloper, set by hand); a
	 *         generator then leaves the class alone. False by default (animal plan G4, 2026-12-21).
	 */
	public static boolean isModifiedByDeveloper(Class<?> simulationObjectClass) {
		return simulationObjectClass != null && simulationObjectClass.isAnnotationPresent(ModifiedByDeveloper.class);
	}

	public static List<StringTupel> getPropertiesMetaInfos() {
		List<StringTupel> listOfPropertyMetaInfo = new ArrayList<StringTupel>();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
		return listOfPropertyMetaInfo;
	}
	
	
	public static List<StringTupel> getPropMethodsMetaInfos() {
		List<StringTupel> listOfPropMethodMetaInfo = new ArrayList<StringTupel>();
		for (int indexAdd = 0; indexAdd < propMethodsMetaInfos.length; indexAdd++) {
			listOfPropMethodMetaInfo.add(propMethodsMetaInfos[indexAdd]);
		}
		return listOfPropMethodMetaInfo;
	}
	
	private static KnowledgeFact_Criterion[] resultingKFCs = new KnowledgeFact_Criterion[] {};
	
	public static List<KnowledgeFact_Criterion> getResultingKFCs() {
		List<KnowledgeFact_Criterion> listOfResultingKFCs = new ArrayList<KnowledgeFact_Criterion>();
		for (int indexAdd = 0; indexAdd < resultingKFCs.length; indexAdd++) {
			listOfResultingKFCs.add(resultingKFCs[indexAdd]);
		}
		return listOfResultingKFCs;
	}
	
	public abstract boolean isSimulationObject();
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	/**
	 * The constructor creates an incomplete simulation object. It's an "empty" object. There is only the object ID.
	 * 
	 */
	public SimulationObject() {
		
		

		this.objectID = 0;
		this.justCreated = true;
		this.guard = null;
		
		
		this.actionHandler = new ActionHandler(this);
		
		grantAccessToAllProperties = new GrantedAccessToProperty[1];
		grantAccessToAllProperties[0] = GrantedAccessToProperty.all;

		grantAccessToPropertyAction = new GrantedAccessToProperty[1];
		grantAccessToPropertyAction[0] = GrantedAccessToProperty.action;

	}

	public void init() {
		
		if (justCreated) {
			this.lexem = AllWords.getLexem(Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ + getLexemIdHighPart() * GroupingPraefix.RANGE_FOR_LOWER_VALUE + getLexemIdLowPart());
			//System.out.println(this.belongsTo.toString() + ". " +  this.lexem.getLexemID());
			
			if (!initialized) {
				initialize();
				initialized = true;
			}
		}
		
	}
	
	protected abstract void initialize();
	
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    SIMULATION OBJECT TYPE     ///////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	
	public final SimulationObject_Type getType() { return getSimObjectType();}
	
	protected abstract SimulationObject_Type getSimObjectType();
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    WRITE ACCESS     /////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	/**
	 * The method sets write access to a guard.
	 * This guard can manipulate the object's state by calling methods.
	 * Only the guard has access to object manipulation methods.
	 * There is only one guard for a simulation object.
	 * So a guard can only be set if no guard has been set yet.
	 * 
	 * @param guard
	 */
	final void setWriteAccess(WriteAccessToSimulationObject guard) {
		if (this.guard == null)  this.guard = guard;
	}
	
	
	protected final boolean checkGuard(WriteAccessToSimulationObject guard) {
		return (this.guard == guard);
	}


	public final boolean isJustCreated() {
		return this.justCreated;
	}

	public final boolean isInitialized() {
		return this.initialized;
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////    OBJECT     ///////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
		
	public final void setObjectID(int objectID) {
		if (this.objectID == 0) {
			this.objectID = objectID;
		}
	}
	
	public final int getObjectID() {
		return objectID;
	}
	
	protected abstract int getLexemIdLowPart() ;  // GroupingNumberSuffix
	// TODO assign Enum to belongsTo ... in getLexemIdLowPart() in sub classes

	protected final void setBaseSimObjEnum(EnumBaseSimObj belongsTo) {
		this.belongsTo = belongsTo;
	}
	
	// GroupingOfSimulationObjects checks the membership in groups with it (NoSimulationObject: 0)
	protected int getLexemIdHighPart() {
		return Mapping_Base2LexemIDHigherPart.getInstance().get(belongsTo);
	}
	
	public final Lexem getLexem() {
		return this.lexem;
	}
	
	public void setLevelObjectSearch(int levelBase9, int levelBase25) {
		this.levelObjectSearchBase25 = levelBase25;
		this.levelObjectSearchBase9 = levelBase9;
	}

	public int getLevelObjectSearchBase25() {
		return this.levelObjectSearchBase25;
	}

	public int getLevelObjectSearchBase9() {
		return this.levelObjectSearchBase9;
	}

	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    STATE      ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	

	
	public final ValueProperty getProperty(IAccessToken token, PropertyName prop) {
		String name;
		name = prop.toString();
		return getProperty(token, prop, name);
	}
	
	public ValueProperty getProperty(IAccessToken token, PropertyName prop, String name) {
		switch (prop) {
		default:
			return this.state.getProperty(token, prop, name);
		}
	}
	
	
	public ValueProperty getStateProperty(IAccessToken token, PropertyName propState, PropertyName propSub, String name) {
		return this.state.getStateProperty(token, propState, propSub, name);
	}
	
	public ValueProperty getStatePropertyFromMethod(IAccessToken token, PropertyName propState, String methodName, String name) {
		return this.state.getStatePropertyFromMethod(token, propState, methodName, name);
	}

	
	
	public final void refreshState() {
		this.state.refresh();
	}
	
	protected final void setState(StateSimulationObject state, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.state = state;
			assignState(state);
		}
	}

	protected abstract void assignState(StateSimulationObject state);

	protected List<State> createAddOnStates() {
		
		List<State> result = new ArrayList<State>();
		
		this.statePerceptible = (StatePerceptible) getInitState(StatePerceptible.class.getName());
		result.add(this.statePerceptible);

		this.stateAppearance = (StateAppearance) getInitState(StateAppearance.class.getName());
		result.add(this.stateAppearance);

		this.stateComposition = (StateComposition) getInitState(StateComposition.class.getName());
		result.add(this.stateComposition);
	
		return result;
		
	};
	
	
	protected abstract State getInitState(String stateClassName);
	
	protected final boolean checkIsMyState(StateSimulationObject state) {
		return (state == this.state);
	}
	
	protected final StateSimulationObject getState(WriteAccessToSimulationObject guard) {
		if (checkGuard(guard))
			return this.state;
		else
			return null;
		
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////    material shares    //////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////
	// For the formulas of the subclasses (value, protection, burning; concept value and protection from the
	// material, step 2, 2026-11-26): only the shares, never the composition state or its material set itself.

	/**
	 * The method returns the materials of this instance with their shares of the mass in percent.
	 * Materials with share 0 are not in it. Without a composition the map is empty.
	 *
	 * @return an unmodifiable map material -> share of the mass in percent (0 .. 100)
	 */
	protected final Map<Material, Integer> getMaterialShares() {
		Map<Material, Integer> shares = new EnumMap<Material, Integer>(Material.class);
		ValueProperty vpSet = this.stateComposition.getProperty(token, PropertyName.stateComposition_materialSet,
				PropertyName.stateComposition_materialSet.name());
		Object set = vpSet.getObject(token, Type.simObjProp);
		if (set instanceof MaterialSet) {
			for (Material material : Material.values()) {
				if (material == Material.nothing) continue;
				ValueProperty vpShare = ((MaterialSet) set).getProperty(token, PropertyName.event_property_numeric_value,
						"portion_Material_" + material.name());
				if (!vpShare.isValid()) continue;
				Object share = vpShare.getObject(token, Type.integer);
				if (share instanceof Integer && (Integer) share > 0) shares.put(material, (Integer) share);
			}
		}
		return Collections.unmodifiableMap(shares);
	}

	/**
	 * @param material the material asked for
	 * @return its share of the mass of this instance in percent (0 .. 100), 0 if it is not in the composition
	 */
	protected final int getMaterialShare(Material material) {
		Integer share = getMaterialShares().get(material);
		return (share != null) ? share : 0;
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	//////////////////////////////    mass and volume    ////////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////
	// For the formulas of the subclasses (mass concept D1, D3, step 2, 2026-11-27); 0 until the creation sets them.

	/** @return the mass of this instance in grams, 0 if it has no state or no mass yet */
	protected final float getMass() {
		return readFloat(PropertyName.simobj_mass);
	}

	/** @return the volume of this instance in cm3, 0 if it has no state or no volume yet */
	protected final float getVolume() {
		return readFloat(PropertyName.simobj_volume);
	}

	private float readFloat(PropertyName prop) {
		if (this.state == null) return 0f;
		Object value = getProperty(token, prop).getObject(token, Type.floatingpoint);
		return (value instanceof Float) ? (Float) value : 0f;
	}

	/**
	 * The method returns the object's position.
	 * 
	 * @return position
	 */
	public final Position getPosition(IAccessToken token) {
		Position position;
		ValueProperty vp = getProperty(token, PropertyName.simobj_position);
		position = getObjectRequester().requestPosition(token, vp, this);
		return position;
	}

	/**
	 * Puts the object at another place of the running simulation and updates the search by position.
	 * Nothing is saved to the database. Only the Action Creation Tool may do this.
	 * 
	 * @param token the token of the caller
	 * @param position the new position
	 */
	public final void relocate(IAccessToken token, Position position) {
		if (token.isValid() && token.getSimulationCluster() == SimulationCluster.act) {
			this.state.setPosition(position, this.guard);
			Simulation.getInstance().changePosition(this);
			letCarriedFollow();
		}
	}

	/**
	 * Tells whether the object performs an action at the moment, sleeping included.
	 * Only the Action Creation Tool may ask, for any other caller the answer is false.
	 *
	 * @param token the token of the caller
	 * @return true while an action has been started and is not done yet
	 */
	public final boolean isActing(IAccessToken token) {
		if (token.isValid() && token.getSimulationCluster() == SimulationCluster.act) {
			return actionHandler.isActionRunning();
		}
		return false;
	}

	/**
	 * Inserts an action from outside into the object's action list, the same way as
	 * {@link #setAction(AbstractAction, WriteAccessToSimulationObject)} does for the simulation.
	 * From there it is handled like any other action. Only the Action Creation Tool may do this.
	 *
	 * @param token the token of the caller
	 * @param newAction the action to insert
	 * @return false if the caller may not insert or the same action is in the list already
	 */
	public final boolean insertAction(IAccessToken token, AbstractAction newAction) {
		if (token.isValid() && token.getSimulationCluster() == SimulationCluster.act) {
			if (actionHandler.findAction(new SearchActionDescription(newAction)) == ActionNothing.getInstance()) {
				actionHandler.insertAction(newAction);
				return true;
			}
			org.socialworld.core.ActionListCounts.duplicate();
		}
		return false;
	}

	/**
	 * Asks the object's action handler to end the running action, e.g. to wake a sleeping human.
	 * The handler does it at its next second, with one last calculation as for an interruption.
	 * Only the Action Creation Tool may do this.
	 *
	 * @param token the token of the caller
	 * @return false if the caller may not stop or no action is running
	 */
	public final boolean stopActualAction(IAccessToken token) {
		if (token.isValid() && token.getSimulationCluster() == SimulationCluster.act) {
			return actionHandler.requestStop();
		}
		return false;
	}

	/**
	 * Tells the mode of the running action, e.g. whether the human sleeps or eats.
	 * Only the workbench (cluster act) may ask, for any other caller the answer is null.
	 *
	 * @param token the token of the caller
	 * @return the mode of the running action, null if none runs or the caller may not ask
	 */
	public final ActionMode getRunningActionMode(IAccessToken token) {
		if (token.isValid() && token.getSimulationCluster() == SimulationCluster.act) {
			return actionHandler.getRunningActionMode();
		}
		return null;
	}

	/**
	 * Tells only whether the being sleeps right now, a public yes/no question (routines stage 1, F3, 2026-12-25):
	 * a sleeper gets no reactions to what it sees. Only the action creator (cluster action) may ask, for any other
	 * caller the answer is false.
	 *
	 * @param token the token of the caller
	 * @return true if the running action is sleep and the caller may ask
	 */
	public final boolean isAsleep(IAccessToken token) {
		if (token != null && token.isValid() && token.getSimulationCluster() == SimulationCluster.action) {
			return actionHandler.isAsleep();
		}
		return false;
	}

	/**
	 * Tells only whether the being moves on its own right now (a move action runs), a yes/no question as isAsleep
	 * (2026-12-26): FoodGrowth lays food only beside a being that stands (development aid until B10). Only the cluster
	 * core may ask, for any other caller the answer is false.
	 *
	 * @param token the token of the caller
	 * @return true if a move action runs and the caller may ask
	 */
	public final boolean isMoving(IAccessToken token) {
		if (token != null && token.isValid() && token.getSimulationCluster() == SimulationCluster.core) {
			return actionHandler.isMoving();
		}
		return false;
	}

	/**
	 * Tells only whether the being has the order of a routine, a yes/no question as isAsleep (routines stage 2, S2.2,
	 * 2026-12-27): while it has one, no new order needs to be made. Only the cluster action may ask, for any other
	 * caller the answer is false.
	 *
	 * @param token the token of the caller
	 * @return true if the being has an order and the caller may ask
	 */
	public final boolean hasRoutine(IAccessToken token) {
		if (token != null && token.isValid() && token.getSimulationCluster() == SimulationCluster.action) {
			return actionHandler.hasRoutine();
		}
		return false;
	}

	/**
	 * Tells only whether the being would take an order of that chain now, a yes/no question as hasRoutine (routines
	 * stage 2, S2.5, 2026-12-27): not while it is at that chain, nor shortly after the chain failed. Only the cluster
	 * action may ask, for any other caller the answer is false.
	 */
	public final boolean acceptsRoutine(IAccessToken token, ActionChain chain) {
		if (token != null && token.isValid() && token.getSimulationCluster() == SimulationCluster.action) {
			return actionHandler.acceptsRoutine(chain);
		}
		return false;
	}

	/**
	 * Tells only whether an order of that chain waits, runs or was pushed aside (2026-12-27); who may ask: as
	 * acceptsRoutine.
	 */
	public final boolean isAtRoutine(IAccessToken token, ActionChain chain) {
		if (token != null && token.isValid() && token.getSimulationCluster() == SimulationCluster.action) {
			return actionHandler.isAtRoutine(chain);
		}
		return false;
	}

	/**
	 * Sets one attribute of an animal or a human from outside, a divine intervention without an event.
	 * Only the workbench (cluster act) may do this; for objects without attributes it does nothing.
	 * The attribute calculator may overwrite it if it is just writing a result for this object.
	 *
	 * @param token the token of the caller
	 * @param attribute the attribute to set
	 * @param value the new value, 0..9999
	 * @return false if the caller may not set it or the object has no attributes
	 */
	public final boolean setAttributeFromOutside(IAccessToken token, Attribute attribute, int value) {
		if (token.isValid() && token.getSimulationCluster() == SimulationCluster.act && this.state instanceof StateAnimal) {
			((StateAnimal) this.state).setAttributeFromOutside(attribute, value);
			return true;
		}
		return false;
	}
	

	
	public final int getReactionType(int eventType) {
	 return this.state.getReactionType(eventType);
	} 

	public final int getInfluenceType(int eventType) {
		 return this.state.getInfluenceType(eventType);
		} 

	public final int getState2ActionType() {
		 return this.state.getState2ActionType();
		} 
	
	public abstract PropertyName[] getUsedStateAppearanceColourPropertyNames();
	public abstract byte[] getStateAppearanceMainColourCalculationColourSetsShares();
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    checking for interface  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public final ValueProperty isA(String nameInterface, String nameValue) {
		
		boolean result = isInterface(nameInterface);
		return new ValueProperty(Type.bool, nameValue, result);
	
	}

	protected boolean isInterface(String nameInterface) {
		
		boolean result;
		
		switch (nameInterface) {
			case IPerceptible.NAME:
				result = (this instanceof IPerceptible);
				break;
			default:
				result = false;
		}
		
		return result;

	}
	
///////////////////////////////////////////////////////////////////////////////////////////
////////////// checking whether simulation object belongs to the set //////////////////////
/////////////	(the set is specified by the set number ///////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	
	public final ValueProperty isElementOf(String setNumber, String nameValue) {
		
		int groupNr = Integer.parseInt(setNumber);
		boolean result = belongsToGroup(groupNr);
		return new ValueProperty(Type.bool, nameValue, result);
	
	}
	
	private boolean belongsToGroup(int groupNr) {
		GroupingOfSimulationObjects goso;
		goso = GroupingOfSimulationObjects.getInstance();
		return goso.checkObjectBelongsToGroup(this, groupNr);
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
////////////// checking for dynamic method name (using reflection)  ///////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public final ValueProperty check(String methodName, String nameValue) {
		
		boolean result = false; 

		Method method = getMethod(methodName);
		
		if (method != null) {
			
			Class<?>  cls= method.getReturnType();
			if (cls.toString().equals("boolean")) {
				
				Object got = null;
				try {
					method.setAccessible(true);
					got = method.invoke(this);
	
				// Handle any exceptions thrown by method to be invoked.
				}
				catch (InvocationTargetException ite) {
				    Throwable cause = ite.getCause();
				    System.out.println( cause.getMessage());
				}
				catch (IllegalAccessException iae) {
					iae.printStackTrace();
				} 
	
				if (got != null) {
					
					if (got instanceof Boolean) {
						result =  (Boolean) got ;
					}
					
				}
			}

		}

		return new ValueProperty(Type.bool, nameValue, result);
	
	}
	
	private final Method getMethod(String methodName) {
		Method[] allMethods = this.getClass().getMethods();
		
		for (Method m : allMethods) {
			String mname = m.getName();
			if (mname.equals(methodName)) return m;
		}
		return null;
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    implementing IPerceptible     ////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public boolean checkIsPossiblePercipient(Animal possiblePercipient) {
		return this.statePerceptible.checkIsPossibleSeer(possiblePercipient);
	}

	
	public boolean checkChanceToBeSeen(Animal possibleSeer) {
		return this.statePerceptible.checkChanceToBeSeen(possibleSeer);
	}
	
	public boolean checkIsPossibleSeer(Animal possibleSeer) {
		return this.statePerceptible.checkIsPossibleSeer(possibleSeer);
	}

	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    ACTION     ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public final void setAction(AbstractAction newAction, WriteAccessToSimulationObject guard) {

		if (this.guard == guard) {
			boolean take = newAction.getType() == org.socialworld.actions.ActionType.equip
					&& newAction.getMode() == ActionMode.takeItem;
			// a more important action of the same type and mode replaces the waiting one (2026-12-26)
			if (actionHandler.insertOrReplace(newAction) != ActionHandler.DUPLICATE) {
				if (take) org.socialworld.core.TakeCounts.queued();
			}
			else {
				org.socialworld.core.ActionListCounts.duplicate();
				if (take) org.socialworld.core.TakeCounts.duplicate();
			}
		}
	}

	/**
	 * Hands the order of a routine to the action handler, beside setAction (routines stage 2, S2.2, 2026-12-27). The
	 * handler decides whether it takes the order.
	 */
	public final void setRoutine(RoutineOrder order, WriteAccessToSimulationObject guard) {
		if (this.guard == guard) actionHandler.offerRoutine(order);
	}
	
	
	/**
	 * The method lets a simulation object do an action.
	 * Only the object's action handler is allowed to let the object do the action
	 * 
	 * @param action
	 */
	public final void doAction(AbstractAction action, int milliSecondsPast, ActionHandler myActionHandler) {
		if (this.actionHandler == myActionHandler) {
			action.setActor(this, guard.getMeHidden(grantAccessToAllProperties));
			action.perform();
			action.lowerRemainedDuration(milliSecondsPast);
			action.removeWriteAccess();
		}
	}

	/**
	 * The whole perception of this object by others, sense by sense (2026-12-28); each sense has its own rhythm.
	 * Tasting is left out, because it does not work at a distance.
	 */
	public final void letBePerceived() {
		letBeSeen();
		letBeHeard();
		letBeSmelled();
	}

	/** nothing sounds by itself yet; what is heard today comes with the events of the actions */
	private void letBeHeard() {
	}

	/** the minute of the last smell (FoodSmell.minuteOf), below 0 before the first turn */
	private long smellMinute = -1;

	/**
	 * Once a minute, today only food that lies free (food concept T-6c, 2026-12-28). The first turn only notes the
	 * minute, so not all things smell in the first second of a start.
	 */
	private void letBeSmelled() {
		if (!(this instanceof IEatable)) return;
		long minute = FoodSmell.minuteOf(this.objectID, ActualTime.inMilliseconds());
		if (minute == this.smellMinute) return;
		boolean first = this.smellMinute < 0;
		this.smellMinute = minute;
		if (first) return;

		EventType smell = EventType.smellEventFor(FoodSmell.reachOf(this));
		if (smell == EventType.nothing) return;
		Simulation.getInstance().getEventMaster().addEvent(new EventToPercipient(smell, this /* as causer*/,
				getSimObjectType().getPercipiencePriority(), this.getPosition(token)));
		FoodSmell.countSent();
	}

	/** every time its turn comes, several times a second */
	private void letBeSeen() {
		
     	Event event;
     	
		event = new EventToPercipient(EventType.percipientExistsDistance5000 ,   this /* as causer*/, 
				getSimObjectType().getPercipiencePriority(), this.getPosition(token));
		//System.out.println("SimulationObject.letBePerceived: " + getObjectID() + "'sending' percipientExists" );
		Simulation.getInstance().getEventMaster().addEvent(event);

		event = new EventToPercipient(EventType.percipientExistsDistance1000 ,   this /* as causer*/, 
				getSimObjectType().getPercipiencePriority(), this.getPosition(token));
		//System.out.println("SimulationObject.letBePerceived: " + getObjectID() + "'sending' percipientExists" );
		Simulation.getInstance().getEventMaster().addEvent(event);

	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    EVENT      ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	
	/**
	 * The method determines the influence of an event. It calculates how the
	 * event changes the attributes of the simulation object.
	 * 
	 * @param simulationEvent -
	 *            the event influencing the simulation object
	 */
	public final void changeByEvent(final Event simulationEvent) {
		this.state.calculateEventInfluence(simulationEvent);
	}

	/**
	 * The time step of the technical position movement (movement concept 2026-11-19): called once
	 * per second by the PositionCalculator for every object with a velocity; the object hands in its
	 * own write access, the step does not go through the EventMaster.
	 */
	public final void stepPosition() {
		this.state.calculateTechnicalPositionEvent(TechnicalEvent.POSITION_STEP);
	}

	/**
	 * Sets the object on the ground (ground concept H2b, Q5, 2026-12-01): z becomes the height of the ground at its
	 * place, what it carries follows. Called by the simulation for every object after creating or loading the world;
	 * the object hands in its own write access as for stepPosition. A carried object, one inside a container, one
	 * that flies or one without ground below keeps its position.
	 */
	public final void placeOnGround() {
		this.state.calculateTechnicalPositionEvent(TechnicalEvent.PLACE_ON_GROUND);
	}

	/**
	 * The own move action has ended or was interrupted: the active velocity becomes 0 (concept G4).
	 * Only the own action handler may call it (P2, G2, 2026-11-24, as doAction); any other caller changes nothing.
	 */
	public final void stopActiveMove(ActionHandler myActionHandler) {
		if (!isMyActionHandler(myActionHandler)) return;
		this.state.calculateTechnicalPositionEvent(TechnicalEvent.ACTIVE_MOVE_STOP);
	}

	/** true if the handler is the own action handler of this object (the check of doAction, P2). */
	final boolean isMyActionHandler(ActionHandler handler) {
		return handler != null && this.actionHandler == handler;
	}

	/**
	 * The method determines the reaction to an event.
	 * It creates an action object and inserts it into the action handler list.
	 * 
	 * @param simulationEvent -
	 *            the event influencing the simulation object
	 */
	public final void reactToEvent(final Event simulationEvent) {
	
		if (simulationEvent.getEventType().isLetMeBePerceivedEvent()) {
//			System.out.println("SimulationObject.reactToEvent: "+ getObjectID() + "reacting to percipientExists" );
		}
		Scheduler.getInstance().createReaction(simulationEvent, state, guard.getMeHidden(grantAccessToPropertyAction));
		
	}

	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    CONNECTED OBJECTS  ///////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	final public void connectEqualTo(SimulationObject object, ConnectionType type) {
		this.state.connectEqualTo(object, type, this.guard);
	}

	final public void connectAsMasterTo(SimulationObject object, ConnectionType type) {
		this.state.connectAsMasterTo(object, type, this.guard);
	}

	final public void connectAsSlaveTo(SimulationObject object, ConnectionType type) {
		this.state.connectAsSlaveTo(object, type, this.guard);
	}

	/**
	 * This object carries the other one with the offset (in mm, relative to this object's position): the carried
	 * object follows at once and then after every own position step or relocation of this object (2026-11-23).
	 * An object is carried by one carrier at a time; if it is carried already, nothing happens.
	 * Package-private since 2026-11-24 (protection concept S2): only the state of the carrier calls it, after it has
	 * checked the guard of the write access (grant inventory).
	 */
	final void carry(SimulationObject carried, Vector offset) {
		if (carried == null || !carried.isSimulationObject() || carried == this || carried.isGone()) return;
		if (carried.isCarried()) return;
		this.state.connectAsMasterTo(carried, ConnectionType.carried, offset, this.guard);
		carried.followCarrier();
	}

	/**
	 * Puts the content into this object (a container), connection inside: it follows the container at its place
	 * (offset 0). Whether it fits (capacity, liquids) is checked by the caller (ContainerContent).
	 * Only the rail inventory may fill a container: a valid token of the cluster inventory (protection concept S2,
	 * 2026-11-24). Where the container lies (carried, on the ground, in reach) is decided by the caller.
	 *
	 * @return false without a valid token of the cluster inventory, if the content is carried or inside something
	 *         already, or is this object
	 */
	final public boolean putInside(IAccessToken token, SimulationObject content) {
		if (!isInventoryToken(token)) return false;
		if (content == null || !content.isSimulationObject() || content == this || content.isGone()) return false;
		if (content.isCarried()) return false;
		this.state.connectAsMasterTo(content, ConnectionType.inside, Vector.get0Vector(), this.guard);
		content.followCarrier();
		return true;
	}

	/** Takes the content out of this object; it stays where it is. Only with a valid token of the cluster inventory. */
	final public boolean takeOut(IAccessToken token, SimulationObject content) {
		if (!isInventoryToken(token)) return false;
		if (content == null || content.getCarrier() != this || !content.isInside()) return false;
		this.state.releaseConnectionTo(content, this.guard);
		return true;
	}

	/**
	 * The object leaves the simulation (O1, 2026-11-24): its carrier or container lets go of it (and frees the
	 * inventory place), and it lets go of everything it carries or holds; those stay where they are. Only with the
	 * right to remove objects, for now a valid token of the cluster inventory (as ObjectMaster.mayRemove; the
	 * ObjectMaster calls it before it takes the object out of its lists).
	 *
	 * @return false without the right to remove
	 */
	public final boolean leaveSimulation(IAccessToken token) {
		if (!isInventoryToken(token)) return false;
		this.gone = true;	// first, so that it never counts as lying free in between
		if (this.state == null) return true;
		SimulationObject carrier = this.state.getCarrier();
		if (carrier.isSimulationObject()) carrier.letGoOf(this);
		this.state.releaseAllConnections(this.guard);
		return true;
	}

	/**
	 * @return whether the object has left the simulation (2026-12-27): others may still know it, from an event on its
	 *         way or an order, but it does not lie free and nobody can take it any more
	 */
	public final boolean isGone() {
		return this.gone;
	}

	/**
	 * This object (carrier or container) lets go of the held one, which leaves the simulation: the inventory places
	 * it lies on become free, then the connection is released. Package-private: only leaveSimulation calls it.
	 */
	final void letGoOf(SimulationObject held) {
		if (held == null || held.getCarrier() != this) return;
		if (this.state instanceof StateAnimal) ((StateAnimal) this.state).freeInventoryPlacesOf(held, this.guard);
		this.state.releaseConnectionTo(held, this.guard);
	}

	/**
	 * @return true if this object lies inside a container; false as well for a token that may not ask (P5:
	 *         only the cluster inventory)
	 */
	public final boolean isInside(IAccessToken token) {
		return mayReadConnections(token) && isInside();
	}

	/** Package-private since 2026-11-24 (P5): from outside only with a token. */
	final boolean isInside() {
		return this.state != null && this.state.isInside();
	}

	/**
	 * @return what lies inside this object (empty for anything that is no container, and for a token that may not
	 *         ask; P5: the clusters inventory and act, since the inventory window 2026-11-24 also visualize)
	 */
	public final List<SimulationObject> getContents(IAccessToken token) {
		return mayReadConnections(token, SimulationCluster.act, SimulationCluster.visualize) ? getContents() : new ArrayList<SimulationObject>();
	}

	/** Package-private since 2026-11-24 (P5): from outside only with a token. */
	final List<SimulationObject> getContents() {
		return (this.state != null) ? this.state.getContents() : new ArrayList<SimulationObject>();
	}

	/**
	 * Who may read what this object carries, holds or is carried by (P5, 2026-11-24): the cluster inventory
	 * always, the displays only where they show something: act (Action Creation Tool) whether an item is free and
	 * what is inside a container, visualize (inventory window) what is inside a container.
	 *
	 * @param alsoAllowed the clusters that may ask besides the cluster inventory
	 */
	private static boolean mayReadConnections(IAccessToken token, SimulationCluster... alsoAllowed) {
		if (token == null || !token.isValid()) return false;
		SimulationCluster cluster = token.getSimulationCluster();
		if (cluster == SimulationCluster.inventory) return true;
		for (SimulationCluster allowed : alsoAllowed) {
			if (cluster == allowed) return true;
		}
		return false;
	}

	// only the rail inventory writes the contents of containers (protection concept S2, 2026-11-24)
	private static boolean isInventoryToken(IAccessToken token) {
		return token != null && token.isValid() && token.getSimulationCluster() == SimulationCluster.inventory;
	}

	/**
	 * This object does not carry the other one any longer; it stays where it is.
	 * Package-private since 2026-11-24 (protection concept S2): only the state of the carrier calls it.
	 */
	final void releaseCarried(SimulationObject carried) {
		if (carried == null || carried.getCarrier() != this) return;
		this.state.releaseConnectionTo(carried, this.guard);
	}

	/**
	 * @return true if this object is carried (or lies inside a container); false as well for a token that may not
	 *         ask (P5: the clusters inventory and act)
	 */
	public final boolean isCarried(IAccessToken token) {
		return mayReadConnections(token, SimulationCluster.act) && isCarried();
	}

	/** Package-private since 2026-11-24 (P5): from outside only with a token. */
	final boolean isCarried() {
		return this.state != null && this.state.getCarrier().isSimulationObject();
	}

	/**
	 * @return the object that carries this one (or the container it lies in), NoSimulationObject if none does and
	 *         for a token that may not ask (P5: only the cluster inventory)
	 */
	public final SimulationObject getCarrier(IAccessToken token) {
		return mayReadConnections(token) ? getCarrier() : NoSimulationObject.getObjectNothing();
	}

	/**
	 * Saving the world (save concept D10, step 4, 2026-11-30): the object writes its data itself into the target, the
	 * state and its subclasses each their own part. Nobody reads them from outside.
	 *
	 * @param token only a valid token of the cluster persistence
	 * @param toTarget where the data go
	 * @return false and nothing written for any other token, without a target or without a state
	 */
	public final boolean save(IAccessToken token, ISaveData toTarget) {
		if (token == null || !token.isValid() || token.getSimulationCluster() != SimulationCluster.persistence) return false;
		if (toTarget == null || this.state == null) return false;
		toTarget.object(getObjectID(), getSimObjectType(), getClass().getName());
		this.state.save(token, toTarget);
		return true;
	}

	/** Package-private since 2026-11-24 (P5): from outside only with a token. */
	final SimulationObject getCarrier() {
		return (this.state != null) ? this.state.getCarrier() : NoSimulationObject.getObjectNothing();
	}

	/**
	 * The carried objects take this object's position plus their offset (technical event, bypass).
	 * Package-private since 2026-11-24 (protection concept S2): from outside only through the write access of this
	 * object with the grant position (HiddenSimulationObject.letCarriedFollow).
	 */
	final void letCarriedFollow() {
		if (this.state == null) return;
		for (SimulationObject carried : this.state.getCarriedObjects()) carried.followCarrier();
	}

	/** This object takes the position of its carrier plus its offset (technical event, bypass). Package-private. */
	final void followCarrier() {
		this.state.calculateTechnicalPositionEvent(TechnicalEvent.FOLLOW_CARRIER);
	}

	final public void addConnection(Connection connection,  SimulationObject connectedObject) {
		this.state.addConnection(connection, connectedObject, this.guard);
	}
	
	final public void releaseConnection(Connection connection,  SimulationObject connectedObject) {
		this.state.releaseConnection(connection, connectedObject, this.guard);
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IAccessToken token, IEventParam paramObject) {
	
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getProperty(token, PropertyName.simobj_position));
		propertiesAsValueList.add(getProperty(token, PropertyName.simobj_directionMove));

		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////   implementing IObjectSender ///////////////////////////////////////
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

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    toString()  //////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public String toString() {
		return "" + objectID;
	}
}
