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
package org.socialworld.objects;

import org.socialworld.calculation.geometry.Vector;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.IObjectReceiver;
import org.socialworld.calculation.ObjectRequester;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.application.Scheduler;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.Event;
import org.socialworld.core.ObjectMaster;
import org.socialworld.core.TechnicalEvent;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.objects.connections.Connection;
import org.socialworld.objects.connections.ConnectionList;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.propertyChange.ListenedBase;
import org.socialworld.tools.Generation;
import org.socialworld.tools.StringTupel;

/**
 * The abstract class StateSimulationObject holds the state of a simulation object,
 * i.e. everything about it that changes while the simulation runs.
 * Subclasses (StateAnimal, StateHumanoid, StateItem, ...) add their own data.
 *
 * The base state contains
 *  - the position and the move, active and passive velocity,
 *  - the connections to other objects (carried, carrying, inside, ...),
 *  - the influence, reaction and perception types per event type,
 *    which select the descriptions used to calculate the effects of an event,
 *  - the state2action type, which selects how the object creates actions on its own,
 *  - add-on states (List<State>) for further properties.
 *
 * Changes are only possible through package-private methods that require the object's
 * WriteAccessToSimulationObject guard. Calculations in the calculation threads therefore get two views of the state:
 *  - getMeReadableOnly(): the state itself, to read values from,
 *  - getMeWritableButHidden(): a HiddenSimulationObject that may write only the properties
 *    granted to that calculation (for example only the position for the PositionCalculator).
 *
 * Properties are read through getProperty() with an access token, like the simulation object's own properties.
 *
 * @author Mathias Sikos
 */
public abstract class StateSimulationObject extends ListenedBase implements IObjectReceiver {
	
	private SimulationObject object;
	private	WriteAccessToSimulationObject guard;
	
	private List<State> stateAddOns;
	
	private 	Position 		position = Position.getObjectNothing();
	private		Direction	 directionMove;
	// technical position movement (movement concept G1): unit direction and speed in mm/s as power;
	// active = the object's own move, passive = pushes and blows
	private		Direction	 velocityActive;
	private		Direction	 velocityPassive;
	// mass in grams and volume in cm3 (mass concept D1, D3); 0 until the creation sets them
	private		float		 mass = 0;
	private		float		 volume = 0;
	
	private ConnectionList connections;

	private int				state2ActionType;
	private	int				influenceTypeForEventType[];
	private	int				reactionTypeForEventType[];
	private	int				perceptionTypeForEventType[];
	
	private GrantedAccessToProperty grantAccessToPropertyPosition[];
	private GrantedAccessToProperty grantAccessToPropertyAction[];
	
	
	

///////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////meta information    ////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	protected List<StringTupel> listOfPropertyMetaInfo;
	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
		new StringTupel(new String[] {"Position", PropertyName.simobj_position.name(), PropertyName.simobj_position.toString()}),
		new StringTupel(new String[] {"Direction", PropertyName.simobj_directionMove.name(), PropertyName.simobj_directionMove.toString()}),
		new StringTupel(new String[] {"Direction", PropertyName.simobj_velocityActive.name(), PropertyName.simobj_velocityActive.toString()}),
		new StringTupel(new String[] {"Direction", PropertyName.simobj_velocityPassive.name(), PropertyName.simobj_velocityPassive.toString()}),
		new StringTupel(new String[] {"float", PropertyName.simobj_mass.name(), PropertyName.simobj_mass.toString()}),
		new StringTupel(new String[] {"float", PropertyName.simobj_volume.name(), PropertyName.simobj_volume.toString()}),
		} ;
	
	protected StateSimulationObject(Generation calledFromGeneration) {
		listOfPropertyMetaInfo = new ArrayList<StringTupel>();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
	}
	
	public List<StringTupel> getPropertiesMetaInfos() {
		return new ArrayList<StringTupel>(listOfPropertyMetaInfo);
	}
	
	public List<StringTupel> getPropMethodsMetaInfos() {
		return new ArrayList<StringTupel>();
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public StateSimulationObject() {
		
		
		
		// the position calculator writes the position and the two velocities (movement concept G1)
		grantAccessToPropertyPosition = new GrantedAccessToProperty[2];
		grantAccessToPropertyPosition[0] = GrantedAccessToProperty.position;
		grantAccessToPropertyPosition[1] = GrantedAccessToProperty.velocity;

		grantAccessToPropertyAction = new GrantedAccessToProperty[1];
		grantAccessToPropertyAction[0] = GrantedAccessToProperty.action;
		
		this.directionMove = new Direction(PropertyName.simobj_directionMove);
		this.velocityActive = new Direction(PropertyName.simobj_velocityActive);
		this.velocityPassive = new Direction(PropertyName.simobj_velocityPassive);
		//stateAddOns = new ArrayList<State>();
		
	}
		
	final void setObject (SimulationObject object, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.object = object;
			this.connections = new ConnectionList(this.object);
		}
	}
	
	final protected HiddenSimulationObject getMeWritableButHidden(GrantedAccessToProperty properties[]) {
		return guard.getMeHidden(properties);
	}
	
	final protected StateSimulationObject getMeReadableOnly() {
		return this;
	}
	
	final public SimulationObject getObject() {
		return object;
	}
	
	final public int getObjectID() {
		return object.getObjectID();
	}
	
	final void setWriteAccess(WriteAccessToSimulationObject guard) {
		if (this.guard == null)  this.guard = guard;
	}

	final boolean checkGuard(WriteAccessToSimulationObject guard) {
		return (this.guard == guard);
	}

	final void initAddOnStates(List<State> states, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			
			if (this.stateAddOns == null) {
				this.stateAddOns = states;
			}
		}
	}

	final void addState(State state, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			
			if (this.stateAddOns == null) {
				this.stateAddOns = new ArrayList<State>();
			}
			
			String className = state.getClass().getName();
			for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
				if (stateAddOns.get(nrStateAddOn).getClass().getName().equals(className)) return;
			}
			this.stateAddOns.add(state);
			
		}
	}
	

	public final ValueProperty getProperty(IAccessToken token, PropertyName prop) {
		String name;
		name = prop.toString();
		return getProperty(token, prop, name);
	}
	
	public ValueProperty getProperty(IAccessToken token, PropertyName prop, String name) {
		
		ValueProperty result;
		PropertyName parentStatePropName;
				
		switch (prop) {
		case simobj_position:
			result = this.position.getAsValue(token, name); break;
		case simobj_directionMove:
			result = this.directionMove.getAsValue(token, name); break;
		case simobj_velocityActive:
			result = this.velocityActive.getAsValue(token, name); break;
		case simobj_velocityPassive:
			result = this.velocityPassive.getAsValue(token, name); break;
		case simobj_mass:
			result = new ValueProperty(Type.floatingpoint, name, this.mass); break;
		case simobj_volume:
			result = new ValueProperty(Type.floatingpoint, name, this.volume); break;
		default:
			
			parentStatePropName = getParentStatePropertyName ( token, prop,  name);
			if (parentStatePropName != PropertyName.unknown) {
				result = getStateProperty( token, parentStatePropName, prop,  name);
			}
			else {
				result = getStateAsProperty( token,  prop,  name);
			}
			
		}
		
		return result;
	}


	final void setPosition(Position position, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.position = position;
			setStateProperty(PropertyName.statePerceptible, PropertyName.statePerceptible_position, new ValueProperty(Type.simObjProp, PropertyName.statePerceptible_position.name(), position),  guard);
		}
	}
	
	
	
	
	final public Value _getPositionVectorAsValue(String valueName) {
		return Value.getValueNothing();
				//Type.vector, valueName, new Vector(this.position.getProperty(PropertyName.position_vector, "").getVector()) );
		
	}
	
	
	final void setMove(Direction direction, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.directionMove =  direction;
		}
		
	}
	
	final void setVelocityActive(Direction velocity, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.velocityActive = velocity;
		}
	}
	
	final void setVelocityPassive(Direction velocity, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.velocityPassive = velocity;
		}
	}
	
	/** Mass in grams and volume in cm3 are set together, the volume follows from the mass (mass concept D5). */
	final void setMass(float mass, float volume, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.mass = mass;
			this.volume = volume;
		}
	}
	
	final void setInfluenceTypes (int types[], WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.influenceTypeForEventType = types;
		}
	}

	final public int getInfluenceType(int eventType) {
		 return this.influenceTypeForEventType[eventType];
	} 

	final void setReactionTypes (int types[], WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.reactionTypeForEventType = types;
		}
	}

	final public int getReactionType(int eventType) {
		 return this.reactionTypeForEventType[eventType];
	} 

	final void setPerceptionTypes (int types[], WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.perceptionTypeForEventType = types;
		}
	}

	final public int getPerceptionType(int eventType) {
		 return this.perceptionTypeForEventType[eventType];
	} 

	final void setState2ActionType (int type, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.state2ActionType = type;
		}
	}

	final public int getState2ActionType() {
		 return this.state2ActionType;
	} 

	void refresh() {
		
		
	}
	
	/** Technical events (positionStep, activeMoveStop) go only to the PositionCalculator (bypass). */
	final void calculateTechnicalPositionEvent(TechnicalEvent event) {
		Scheduler.getInstance().calculateTechnicalPositionEvent(event, getMeReadableOnly(), getMeWritableButHidden(grantAccessToPropertyPosition));
	}

	void calculateEventInfluence(Event event) {
		
		Scheduler.getInstance().calculatePositionChangedByEvent(event, getMeReadableOnly(), getMeWritableButHidden(grantAccessToPropertyPosition));
		
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    CONNECTED OBJECTS  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	final void connectEqualTo(SimulationObject object, ConnectionType type, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.connections.connectEqualTo(object, type);
		}
	}

	final void connectAsMasterTo(SimulationObject object, ConnectionType type, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.connections.connectAsMasterTo(object, type);
			ObjectMaster.connectionChanged(object);
		}
	}

	final void connectAsSlaveTo(SimulationObject object, ConnectionType type, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.connections.connectAsSlaveTo(object, type);
			ObjectMaster.connectionChanged(getObject());
		}
	}

	final void connectAsMasterTo(SimulationObject object, ConnectionType type, Vector offset, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.connections.connectAsMasterTo(object, type, offset);
			ObjectMaster.connectionChanged(object);
		}
	}

	/**
	 * Releases every connection of the object on both sides (O1: the object leaves the simulation); what it carried
	 * or held inside lies free now (E3.4b: the ObjectMaster is told).
	 */
	final void releaseAllConnections(WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			List<SimulationObject> held = this.connections.getSlaves(ConnectionType.carried);
			held.addAll(this.connections.getSlaves(ConnectionType.inside));
			this.connections.releaseAll();
			for (SimulationObject object : held) ObjectMaster.connectionChanged(object);
			ObjectMaster.connectionChanged(getObject());
		}
	}

	/** Releases the connection to the object on both sides; both are told to the ObjectMaster (E3.4b). */
	final void releaseConnectionTo(SimulationObject object, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.connections.releaseConnection(object);
			ObjectMaster.connectionChanged(object);
			ObjectMaster.connectionChanged(getObject());
		}
	}

	/**
	 * @return the object that carries this one (connection carried), NoSimulationObject if none does
	 */
	public final SimulationObject getCarrier() {
		Connection con = connectionToCarrier();
		return (con != null) ? con.getObject1() : NoSimulationObject.getObjectNothing();
	}

	// the connection to what this object follows: its carrier (carried) or its container (inside, inventory V5)
	private Connection connectionToCarrier() {
		if (this.connections == null) return null;
		Connection con = this.connections.getConnectionToMaster(ConnectionType.carried);
		if (con == null) con = this.connections.getConnectionToMaster(ConnectionType.inside);
		return con;
	}

	/**
	 * @return true if this object lies inside a container (connection inside)
	 */
	final boolean isInside() {
		return this.connections != null && this.connections.getConnectionToMaster(ConnectionType.inside) != null;
	}

	/**
	 * @return what lies inside this object (connection inside), e.g. the coins in a purse
	 */
	final List<SimulationObject> getContents() {
		if (this.connections == null) return new ArrayList<SimulationObject>();
		return this.connections.getSlaves(ConnectionType.inside);
	}

	/**
	 * @return the offset of this object to its carrier, the 0 vector if it is not carried
	 */
	public final Vector getCarriedOffset() {
		Connection con = connectionToCarrier();
		return (con != null) ? con.getOffset() : Vector.get0Vector();
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    SAVE      ////////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * Writes the part of this class into the target (save concept D10, step 4, 2026-11-30); a subclass writes its
	 * part after super.save. Called only by SimulationObject.save, after it checked the token.
	 */
	void save(IAccessToken token, ISaveData toTarget) {
		if (this.position != null && !this.position.isObjectNothing()) {
			Vector vector = this.position.getVector(token);
			toTarget.position(vector.getX(), vector.getY(), vector.getZ());
		}
		toTarget.massAndVolume(this.mass, this.volume);
		toTarget.state2ActionType(this.state2ActionType);
		saveTypes(toTarget, ISaveData.TypesKind.influence, this.influenceTypeForEventType);
		saveTypes(toTarget, ISaveData.TypesKind.reaction, this.reactionTypeForEventType);
		saveTypes(toTarget, ISaveData.TypesKind.perception, this.perceptionTypeForEventType);
		saveDirection(token, toTarget, ISaveData.DirectionKind.move, this.directionMove);
		saveDirection(token, toTarget, ISaveData.DirectionKind.velocityActive, this.velocityActive);
		saveDirection(token, toTarget, ISaveData.DirectionKind.velocityPassive, this.velocityPassive);
		Connection con = connectionToCarrier();
		if (con != null && con.getObject1() != null && con.getObject1().isSimulationObject()) {
			Vector offset = (con.getOffset() != null) ? con.getOffset() : Vector.get0Vector();
			toTarget.heldBy(con.getObject1().getObjectID(), con.type, offset.getX(), offset.getY(), offset.getZ());
		}
	}

	private static void saveTypes(ISaveData toTarget, ISaveData.TypesKind kind, int types[]) {
		if (types != null) toTarget.types(kind, types.clone());
	}

	/**
	 * A direction that is not set is left out: null, the nothing object, or the 0 vector with power 0 (what a new
	 * state has; loading gives the same).
	 */
	static void saveDirection(IAccessToken token, ISaveData toTarget, ISaveData.DirectionKind kind, Direction direction) {
		if (direction == null || direction.isObjectNothing()) return;
		Vector vector = direction.getVector(token);
		if (vector == null) return;
		if (direction.getPower() == 0f && vector.getX() == 0f && vector.getY() == 0f && vector.getZ() == 0f) return;
		toTarget.direction(kind, vector.getX(), vector.getY(), vector.getZ(), direction.getPower());
	}

	/**
	 * @return the objects this one carries (connection carried)
	 */
	final List<SimulationObject> getCarriedObjects() {
		if (this.connections == null) return new ArrayList<SimulationObject>();
		List<SimulationObject> result = this.connections.getSlaves(ConnectionType.carried);
		result.addAll(this.connections.getSlaves(ConnectionType.inside));
		return result;
	}

	final void addConnection(Connection connection, SimulationObject connectedObject, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.connections.add(connection, connectedObject);
		}
	}
	
	final void releaseConnection(Connection connection, SimulationObject connectedObject, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			this.connections.release(connection, connectedObject);
		}
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
///////////////////////////    State Add Ons  /////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	ValueProperty getStateProperty(IAccessToken token, PropertyName propState, PropertyName propSub, String name) {
		
		State stateAddOn;
		ValueProperty result = ValueProperty.getInvalid();
		
		for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
			
			stateAddOn = stateAddOns.get(nrStateAddOn);
		
			if (stateAddOn == null) {
				if (GlobalSwitches.OUTPUT_DEBUG_VARIABLE_IS_NULL) {
					System.out.println("StateSimulationObject.getStateProperty(): stateAddon ist null !!!!!!!!!!! PropertyName: " + propSub.toString());
				}
			}
			else {
				if (stateAddOn.getPropertyName() == propState) {
					result = stateAddOn.getProperty(token, propSub, name);
					break;
				}
				
			}
			
		}
		return result;

	}

	ValueProperty getStateProperty(IAccessToken token, PropertyName propSubToTry, String name) {
		
		State stateAddOn;
		ValueProperty result = ValueProperty.getInvalid();
		
		for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
			
			stateAddOn = stateAddOns.get(nrStateAddOn);
		
			result = stateAddOn.getProperty(token, propSubToTry, name);
			
			if (result.isValid()) {
				break;
			}
			
		}
		
		return result;

	}
	
	ValueProperty getStatePropertyFromMethod(IAccessToken token, PropertyName propState, String methodName, String name) {
		
		State stateAddOn;
		ValueProperty result = ValueProperty.getInvalid();
		
		for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
			
			stateAddOn = stateAddOns.get(nrStateAddOn);
		
			if (stateAddOn.getPropertyName() == propState) {
				result = stateAddOn.getPropertyFromMethod(token, methodName, name);
				break;
			}
			
		}
		return result;
		
	}

	
	final void setStateProperty(PropertyName propState, PropertyName propSub, ValueProperty something, WriteAccessToSimulationObject guard) {
		
		if (checkGuard(guard)) {
			
			State stateAddOn;
			for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
				
				stateAddOn = stateAddOns.get(nrStateAddOn);
				if (stateAddOn == null){
					System.out.println("stateAddOn ist null");
					continue;
				}
				if (stateAddOn.getPropertyName() == propState) {
					stateAddOn.setProperty(propSub, something );
					break;
				}
				
			}
		}
	}

	final void setStateProperty(State stateAddOn, PropertyName propSub, ValueProperty something, WriteAccessToSimulationObject guard) {
		
		if (checkGuard(guard)) {
			
			if (stateAddOn == null){
				System.out.println("stateAddOn ist null");
			}
			else {
				stateAddOn.setProperty(propSub, something );
			}
				
		}
	}

	
	/**
	 * The add-on state with the property name (animal plan H2, 2026-12-22), for the main states of this package that
	 * pass writing on to an add-on after they have checked their guard (StateAnimal to StateTalk).
	 *
	 * @return the add-on, null if the object has none of that name
	 */
	final State getStateAddOn(PropertyName propState) {
		if (stateAddOns == null) return null;
		for (State stateAddOn : stateAddOns) {
			if (stateAddOn != null && stateAddOn.getPropertyName() == propState) return stateAddOn;
		}
		return null;
	}

	private ValueProperty getStateAsProperty(IAccessToken token, PropertyName prop, String name) {
		State stateAddOn;
		ValueProperty result = ValueProperty.getInvalid();
		
		
		for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
			
			stateAddOn = stateAddOns.get(nrStateAddOn);
		
			if ( stateAddOn.getPropertyName() == prop) {
				result = stateAddOn.getAsValue(token, name);
				break;
			}
			
		}
		return result;
	}
	
	private PropertyName getParentStatePropertyName(IAccessToken token, PropertyName prop, String name) {
		State stateAddOn;
		
		
		for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
			
			stateAddOn = stateAddOns.get(nrStateAddOn);
		
			if (  stateAddOn.getPropertyName() == prop.parentState() ) {
				return stateAddOn.getPropertyName();
			}
			
		}
		return PropertyName.unknown;
	}
	
	
	
	private void callMethod(String stateClassName, String methodName) {
		State stateAddOn;
		for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
			
			stateAddOn = stateAddOns.get(nrStateAddOn);
			
			if (stateAddOn.getClass().getName().equals(stateClassName)) {
				Method method = stateAddOn.getMethod(methodName);
				if (method != null) {
					try {
						method.setAccessible(true);
					    method.invoke(stateAddOn);
		
					// Handle any exceptions thrown by method to be invoked.
					}
					catch (InvocationTargetException ite) {
					    Throwable cause = ite.getCause();
					    System.out.println( cause.getMessage());
					}
					catch (IllegalAccessException iae) {
						iae.printStackTrace();
					} 
					
					// assumption: there is only one method in all state add ons
					break;
				}
			}
		}
	
	}
	
	protected final void setSomething(String stateClassName, String methodName, Object something, WriteAccessToSimulationObject guard) {
		if (checkGuard(guard)) {
			
			State stateAddOn;
			String classNameStateAddOn;
			
			for (int nrStateAddOn = 0; nrStateAddOn < stateAddOns.size(); nrStateAddOn++) {
				
				stateAddOn = stateAddOns.get(nrStateAddOn);
				if (stateAddOn == null){
					System.out.println("stateAddOn ist null");
					continue;
				}
				classNameStateAddOn = stateAddOn.getClass().getName();
				if (classNameStateAddOn.equals(stateClassName)) {
					stateAddOn.setSomething(methodName, something, this, guard );
				}
			}
		}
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
