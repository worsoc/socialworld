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

import org.socialworld.core.TechnicalEvent;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.actions.handle.InventoryPlace;
import java.util.List;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.move.Path;
import org.socialworld.actions.move.PathFinder;
import org.socialworld.attributes.Attribute;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.functions.FunctionByMatrix;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.ActionHandler;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.IEventParam;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.concrete.animals.ISeer;
import org.socialworld.objects.concrete.StateAppearance;
import org.socialworld.objects.concrete.StateComposition;
import org.socialworld.objects.concrete.StatePerceptible;
import org.socialworld.objects.concrete.animals.StateBody;
import org.socialworld.objects.concrete.animals.StateInventory;
import org.socialworld.objects.concrete.animals.StateSeer;
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.tools.StringTupel;


/**
 * An animal is a simulation object with extensions to express the living kind.
 * There are methods for action handling and event effects.
 * @author Mathias Sikos (MatWorsoc)
 * 
 */
public abstract class Animal extends SimulationObject implements ISeer {

	private StateAnimal state;

	// add on states
	private StateSeer stateSeer = StateSeer.getObjectNothing();
	private StateBody stateBody = StateBody.getObjectNothing();
	private StateInventory stateInventory = StateInventory.getObjectNothing();
	
	private PathFinder pathFinder;

	

///////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////	meta information    ////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
		new StringTupel("StateSeer", PropertyName.stateSeer.name()),
		new StringTupel("StateBody", PropertyName.stateBody.name()),
		new StringTupel("StateInventory", PropertyName.stateInventory.name())
		} ;

	public static List<StringTupel> getPropertiesMetaInfos() {
		List<StringTupel> listOfPropertyMetaInfo = SimulationObject.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
		return listOfPropertyMetaInfo;
	}

	private static KnowledgeFact_Criterion[] resultingKFCs = new KnowledgeFact_Criterion[] {
			KnowledgeFact_Criterion.colour,
			// the eight features of the appearance (build plan B4.3, 2026-12-14), so that the PCT finds paths to them
			KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.wetness,
			KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature,
			KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell
		};

	public static List<KnowledgeFact_Criterion> getResultingKFCs() {
		List<KnowledgeFact_Criterion> listOfResultingKFCs = SimulationObject.getResultingKFCs();
		for (int indexAdd = 0; indexAdd < resultingKFCs.length; indexAdd++) {
		listOfResultingKFCs.add(resultingKFCs[indexAdd]);
		}
		return listOfResultingKFCs;
	}

	private static PropertyName[] usedStateAppearanceColourPropertyNames = new PropertyName[] {
			PropertyName.stateAppearance_colourFrontside,
			PropertyName.stateAppearance_colourBackside,
			PropertyName.stateAppearance_colourLeftside,
			PropertyName.stateAppearance_colourRightside,
			PropertyName.stateAppearance_colourUpperside,
			PropertyName.stateAppearance_colourLowerside
	};
	
	private static byte[] stateAppearanceMainColourCalculationColourSetsShares = new byte[] {
			17,
			17,
			17,
			17,
			16,
			16
	};

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public Animal() {
		super();
		setBaseSimObjEnum(EnumBaseSimObj.Animal);
	}
	
	@Override
	public final boolean isSimulationObject() {return true;}

	protected SimulationObject_Type getSimObjectType() {
		return SimulationObject_Type.animal;
	}

	protected void initialize() {
		if (!isInitialized()) {
			pathFinder = new PathFinder(this, this.state.getKnownPathsPool());
		}
	}


	protected void assignState(StateSimulationObject state) {
		if (checkIsMyState(state) ) this.state = (StateAnimal) state;
	}
	
	protected List<State> createAddOnStates() {
		
		List<State> result = super.createAddOnStates();
		
		this.stateSeer = (StateSeer) getInitState(StateSeer.class.getName());
		result.add(this.stateSeer);
		
		this.stateBody = (StateBody) getInitState(StateBody.class.getName());
		result.add(this.stateBody);
		
		this.stateInventory = (StateInventory) getInitState(StateInventory.class.getName());
		result.add(this.stateInventory);
		
		return result;
		
	};

	/**
	 * The add-on states of every animal and every human (animal plan B0, 2026-12-21): perceptible, appearance,
	 * composition, seer, body and inventory. Before, each class had its own list, and most animals had none: the
	 * dogs only perceptible and seer, the birds nothing at all. Abilities with a state of their own (IFlying,
	 * IRunning ...) will add theirs here or in their class.
	 */
	protected State getInitState(String stateClassName) {
		if (stateClassName.equals(StatePerceptible.class.getName())) {
			return new StatePerceptible(this);
		}
		else if (stateClassName.equals(StateAppearance.class.getName())) {
			return new StateAppearance(this);
		}
		else if (stateClassName.equals(StateComposition.class.getName())) {
			return new StateComposition(this);
		}
		else if (stateClassName.equals(StateSeer.class.getName())) {
			return new StateSeer(this);
		}
		else if (stateClassName.equals(StateBody.class.getName())) {
			return new StateBody(this);
		}
		else if (stateClassName.equals(StateInventory.class.getName())) {
			return new StateInventory(this);
		}
		// a being that speaks (ISpeaking, animal plan H2, 2026-12-22); attached by the speaking class
		else if (stateClassName.equals(StateTalk.class.getName())) {
			return new StateTalk(this);
		}
		// a being that knows others personally (ISocial, animal plan H3, 2026-12-22); attached by the social class
		else if (stateClassName.equals(StateAcquaintance.class.getName())) {
			return new StateAcquaintance(this);
		}

		return State.getObjectNothing();
	}


	public ValueProperty getProperty(IAccessToken token, PropertyName prop, String name) {
		switch (prop) {
		case simobj_attributeArray:
		case simobj_knowledge:
		case simobj_materialImages:
		case simobj_directionChest:
		case simobj_directionActiveMove:
			return this.state.getProperty(token, prop, name);
		default:
			return super.getProperty(token, prop, name);
		}
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    STATE      ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public PropertyName[] getUsedStateAppearanceColourPropertyNames() {
		return usedStateAppearanceColourPropertyNames;
	}

	public byte[] getStateAppearanceMainColourCalculationColourSetsShares() {
		return stateAppearanceMainColourCalculationColourSetsShares;
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    checking for interface  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	protected boolean isInterface(String nameInterface) {
		
		boolean result;
		
		switch (nameInterface) {
			case ISeer.NAME:
				result = (this instanceof ISeer);
				break;
			default:
				result = super.isInterface(nameInterface);

		}
		
		
		return result;
		
	}


///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////    implementing ISeer     //////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public StateSeer getSavedStateSeer(IAccessToken token) {
		// make a copy as ValueProperty
		ValueProperty vp = this.stateSeer.getAsValue(token);
		// the copy is permitted for cluster only
		return getObjectRequester().requestStateSeer(token, vp, this);
	}
	
	public ValueProperty getStateSeerAsProperty(IAccessToken token, String name) {
		return this.stateSeer.getAsValue(token, name);
	}


///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    ATTRIBUTES  //////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	/**
	 * A meal is over (the eat action is done): what is in the mouth is eaten up and leaves the simulation
	 * (inventory concept V6, D3: whole, not in bites). Only the own action handler may call it (P2, 2026-11-24,
	 * as doAction); any other caller changes nothing.
	 */
	final public void eatUp(ActionHandler myActionHandler) {
		if (!isMyActionHandler(myActionHandler)) return;
		this.state.calculateTechnicalInventoryEvent(TechnicalEvent.EAT_UP);
	}

	/**
	 * The object on a place of the inventory. Only the Action Creation Tool (inventory concept V4), the display
	 * (cluster visualize, inventory window 2026-11-24) and the cluster inventory itself (routines S2.6, 2026-12-27) may ask, for any other caller the answer is NoSimulationObject.
	 */
	final public SimulationObject getInventoryItem(IAccessToken token, InventoryPlace place) {
		if (token != null && token.isValid()
				&& (token.getSimulationCluster() == SimulationCluster.act || token.getSimulationCluster() == SimulationCluster.visualize
						|| token.getSimulationCluster() == SimulationCluster.inventory)) {
			return this.state.getInventoryItem(place);
		}
		return NoSimulationObject.getObjectNothing();
	}

	final public FunctionByMatrix getMatrix() {
		return this.state.getMatrix();
	}

	final public int getAttribute(Attribute attributeName) {
		return this.state.getAttribute(attributeName);
	}
	

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    KNOWLEDGE  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	final public Path findPath(Position end) {
		// TODO NULL WEG
		if (pathFinder != null)
			return this.pathFinder.findPath(end);
		else
			return Path.getObjectNothing();
	}
	

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    ACTION     ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	

	/**
	 * The method holds the implementation of bodilyFunctions.
	 * 
	 * @param action
	 */
	protected void bodilyFunction(final AbstractAction action) {
		final ActionMode mode = action.getMode();

		switch (mode) {
		case sleep:
			break;
		case drink:
			break;
		case eat:
			break;
		case piss:
			break;
		case shit:
			break;
		default:
		}
	}

	

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    INVENTORY  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	// TODO interface for more complex access to inventory
	// QUESTION Do we need access to inventory in class Animal?
/*	
	final public SimulationObject getLeftHandItem() {
	// no copy because it is a simulation object and that isn't allowed to be duplicated
	return this.state.getLeftHandItem();
	}
	
	final public SimulationObject getRightHandItem() {
	// no copy because it is a simulation object and that isn't allowed to be duplicated
	return this.state.getRightHandItem();
	}
	
	final public SimulationObject getMouthItem() {
	// no copy because it is a simulation object and that isn't allowed to be duplicated
	return this.state.getMouthItem();
	}
*/	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IAccessToken token, IEventParam paramObject) {
	
		super.requestPropertyList(token, paramObject);
		
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getProperty(token, PropertyName.simobj_attributeArray));
		propertiesAsValueList.add(getProperty(token, PropertyName.simobj_directionChest));
		propertiesAsValueList.add(getProperty(token, PropertyName.stateSeer_directionView));
		propertiesAsValueList.add(getProperty(token, PropertyName.simobj_directionActiveMove));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}

}
