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

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.core.TechnicalEvent;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.GlobalSwitches;
import org.socialworld.SocialWorld;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.move.Path;
import org.socialworld.attributes.Attribute;
import org.socialworld.attributes.AttributeArray;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.application.Scheduler;
import org.socialworld.calculation.functions.FunctionByMatrix;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.core.Event;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.Simulation;
import org.socialworld.core.TickObjectCooldown;
import org.socialworld.datasource.pool.FunctionPool;
import org.socialworld.knowledge.Knowledge;
import org.socialworld.knowledge.KnowledgeElement;
import org.socialworld.knowledge.KnownPathsPool;
import org.socialworld.knowledge.LastPerceivedObjects;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.knowledge.FoodPlaces;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.attributes.percipience.SmellImpression;
import org.socialworld.calculation.application.SmellInterest;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.concrete.animals.ISocial;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.knowledge.Acquaintance;
import org.socialworld.conversation.Talk;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.knowledge.IAnswer;
import org.socialworld.knowledge.KnowledgeSource;
import org.socialworld.tools.Generation;
import org.socialworld.tools.StringTupel;

/**
 * @author Mathias Sikos
 *
 */
public class StateAnimal extends StateSimulationObject {

	private final AttributeArray attributes;
	private FunctionByMatrix attributeCalculatorMatrix;

	private Direction directionChest = Direction.getObjectNothing();
	private Direction directionActiveMove = Direction.getObjectNothing();

	private LastPerceivedObjects lastPerceivedObjects;
	protected Knowledge knowledge;
	// the images of the materials the being knows (build plan M11 N5)
	private MaterialImages materialImages;
	private KnownPathsPool knownPathsPool;
	// what it has in the nose, null for nothing (2026-12-28); not saved, it lasts two minutes. Written by the thread of
	// the EventMaster, read by the ActionCreator
	private volatile SmellImpression smellImpression = null;
	// where it found food itself (T-7, 2026-12-28); not saved for now (G2). Written by the thread of the EventMaster
	// (taking) and by the ActionCreator (a search in vain)
	private final AtomicReference<FoodPlaces> foodPlaces = new AtomicReference<FoodPlaces>(FoodPlaces.NONE);

	
	private GrantedAccessToProperty grantAccessToPropertyAttributes[];
	private GrantedAccessToProperty grantAccessToPropertyInventory[];
	private GrantedAccessToProperty grantAccessToPropertyMemory[];
	private GrantedAccessToProperty grantAccessToPropertyFoodSearch[];

	// the inventory, also kept in StateInventory; set by setInventory
	private Inventory inventory = null;
	private GrantedAccessToProperty grantAccessToPropertyAction[];
	private GrantedAccessToProperty grantAccessToPropertyKnowledge[];
	private GrantedAccessToProperty grantAccessToPropertyTalk[];
	private GrantedAccessToProperty grantAccessToPropertySmell[];
	
	private static AccessTokenStateSimulationObject token = AccessTokenStateSimulationObject.getValid();
	
///////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////meta information    ////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static StateAnimal singletonDummyForGenerationTools;
	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
			new StringTupel(Type.attributeArray.getIndexWithSWTPraefix(), PropertyName.simobj_attributeArray.name()),
			new StringTupel("Knowledge", PropertyName.simobj_knowledge.name()),
			new StringTupel(new String[] {"Direction", PropertyName.simobj_directionChest.name(), PropertyName.simobj_directionChest.toString()}),
			new StringTupel(new String[] {"Direction", PropertyName.simobj_directionActiveMove.name(), PropertyName.simobj_directionActiveMove.toString()})
		} ;
	
	public static StateAnimal getInstance(Generation calledFromGeneration) {
		if (singletonDummyForGenerationTools == null) {
			singletonDummyForGenerationTools = new StateAnimal(calledFromGeneration);
		}
		return singletonDummyForGenerationTools;
	}

	protected StateAnimal(Generation calledFromGeneration) {
		super(calledFromGeneration);
		attributes = new AttributeArray(Attribute.NUMBER_OF_ATTRIBUTES);
		listOfPropertyMetaInfo = super.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
	}


///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public StateAnimal() {
		super();
		
		knowledge = new Knowledge();
		materialImages = new MaterialImages();
		knownPathsPool = new KnownPathsPool();
		lastPerceivedObjects = new LastPerceivedObjects(10);
		
		grantAccessToPropertyAttributes = new GrantedAccessToProperty[1];
		grantAccessToPropertyAttributes[0] = GrantedAccessToProperty.attributes;
		grantAccessToPropertyInventory = new GrantedAccessToProperty[1];
		grantAccessToPropertyInventory[0] = GrantedAccessToProperty.inventory;
		// taking, getting and eating teach the images of the materials (build plan M11 N10),
		// and the place where food was taken from the ground is remembered (T-7); a write access of its own (2026-12-28)
		grantAccessToPropertyMemory = new GrantedAccessToProperty[2];
		grantAccessToPropertyMemory[0] = GrantedAccessToProperty.materialImages;
		grantAccessToPropertyMemory[1] = GrantedAccessToProperty.foodPlaces;

		grantAccessToPropertyAction = new GrantedAccessToProperty[1];
		grantAccessToPropertyAction[0] = GrantedAccessToProperty.action;

		// a search that begins at a remembered place weakens the memory (T-7)
		grantAccessToPropertyFoodSearch = new GrantedAccessToProperty[1];
		grantAccessToPropertyFoodSearch[0] = GrantedAccessToProperty.foodPlaces;
	
		grantAccessToPropertyKnowledge = new GrantedAccessToProperty[1];
		grantAccessToPropertyKnowledge[0] = GrantedAccessToProperty.knowledge;

		// animal plan H2 (2026-12-22): from StateHuman / StateHumanoid, the same grant as before
		grantAccessToPropertyTalk = new GrantedAccessToProperty[1];
		grantAccessToPropertyTalk[0] = GrantedAccessToProperty.talks;

		grantAccessToPropertySmell = new GrantedAccessToProperty[1];
		grantAccessToPropertySmell[0] = GrantedAccessToProperty.smell;
		
		attributes = new AttributeArray(Attribute.NUMBER_OF_ATTRIBUTES);
		
		this.directionChest = new Direction(PropertyName.simobj_directionChest);
		this.directionActiveMove = new Direction(PropertyName.simobj_directionActiveMove);
		
	}


///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    ATTRIBUTES  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public ValueProperty getProperty(IAccessToken token, PropertyName prop, String name) {

		switch (prop) {
		case simobj_attributeArray:
			return this.attributes.getAsValue(token, name);
		case simobj_knowledge:
			return this.knowledge.getAsValue(token, name);
		case simobj_materialImages:
			return this.materialImages.getAsValue(token, name);
		case simobj_directionChest:
			return this.directionChest.getAsValue(token, name);
		case simobj_directionActiveMove:
			return this.directionActiveMove.getAsValue(token, name);
		default:
			return super.getProperty(token, prop, name);
		}
	}

	
	void refresh() {
		
	    super.refresh();
	    
	    if (GlobalSwitches.STATE_ANIMAL_CALCULATE_REFRESH_ATTRIBUTES == true) {
	        // eigener Takt der Matrix, je Objekt zeitlich versetzt
	        if (Simulation.getInstance().checkAndApplyPeriod(this.getObjectID(), TickObjectCooldown.TYPE_REFRESH_ATTRIBUTES, TickObjectCooldown.ATTRIBUTE_MATRIX_STEP_SECONDS)) {
	            Scheduler.getInstance().calculateAttributesChangedBySimpleMatrix((StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyAttributes));
	        }
	    }
	        
	    if (GlobalSwitches.STATE_ANIMAL_CALCULATE_REFRESH_ACTION == true) {
	        
	        int objectID = this.getObjectID();
	        int refreshActionInterval = 2; // Nur jeden 2. logischen Tick berechnen
	        
	        // Nutzt die performante Matrix-Prüfung vor dem Scheduler-Aufruf
	        if (Simulation.getInstance().checkAndApplyCooldown(objectID, TickObjectCooldown.TYPE_REFRESH_ACTION,  refreshActionInterval)) {
	            Scheduler.getInstance().createAction((StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyAction),
	            		(HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyFoodSearch));
	        }
	    }
	}
	

	void calculateEventInfluence(Event event) {
		
		super.calculateEventInfluence(event);

		// a smell (2026-12-28): the impression in the nose; attributes and knowledge only if it affects the being
		if (event.getEventType().isSmellEvent()) {
			Scheduler.getInstance().calculateSmellInfluence(event, (StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertySmell) );
			if (!SmellInterest.anyAffects(getObject(), getInventoryItem(InventoryPlace.mouth), event.getCauser())) return;
		}

		if (GlobalSwitches.STATE_ANIMAL_CALCULATE_EVENTINFLUENCE_ATTRIBUTES == true)
			Scheduler.getInstance().calculateAttributesChangedByEvent(event, (StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyAttributes) );
		if (GlobalSwitches.STATE_ANIMAL_CALCULATE_EVENTINFLUENCE_PERCEPTION == true)
			Scheduler.getInstance().calculatePerception(event, (StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyKnowledge) );
		// taking and dropping change the own inventory (inventory concept V4)
		if (event.getEventType().isSelfInventory())
			Scheduler.getInstance().calculateInventoryChangedByEvent(event, (StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyInventory),
				(HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyMemory) );
		// a being that speaks (animal plan H2, 2026-12-22; until then StateHuman / StateHumanoid did this)
		if (getStateTalk() != null)
			Scheduler.getInstance().calculateTalkChangedByEvent(event, (StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyTalk) );
		
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    TALK (animal plan H2)  ///////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	/** @return the add-on state of the talks, null if the animal does not speak (no ISpeaking) */
	private StateTalk getStateTalk() {
		State stateAddOn = getStateAddOn(PropertyName.stateTalk);
		return (stateAddOn instanceof StateTalk) ? (StateTalk) stateAddOn : null;
	}

	final void setTalks(ArrayList<Talk> talks, WriteAccessToAnimal guard) {
		StateTalk stateTalk = getStateTalk();
		if (checkGuard(guard) && stateTalk != null) stateTalk.setTalks(talks);
	}

	final void addSentence(ISpeaking partner, Talk_SentenceType type, String sentence, WriteAccessToAnimal guard) {
		StateTalk stateTalk = getStateTalk();
		if (checkGuard(guard) && stateTalk != null) stateTalk.addSentence(partner, type, sentence);
	}

	final void addAnswer(IAnswer answer, ISpeaking partner, WriteAccessToAnimal guard) {
		StateTalk stateTalk = getStateTalk();
		if (checkGuard(guard) && stateTalk != null) stateTalk.addAnswer(answer, partner);
	}

	final void setLastSaidSentence(String sentence, WriteAccessToAnimal guard) {
		StateTalk stateTalk = getStateTalk();
		if (checkGuard(guard) && stateTalk != null) stateTalk.setLastSaidSentence(sentence);
	}

	/** @return the next sentence of the type in the talk with the partner, null if the animal does not speak */
	final String findSentence(ISpeaking partner, Talk_SentenceType type) {
		StateTalk stateTalk = getStateTalk();
		return (stateTalk == null) ? null : stateTalk.findSentence(partner, type);
	}

	/** @return the sentence said last, null if the animal does not speak */
	final String getLastSaidSentence() {
		StateTalk stateTalk = getStateTalk();
		return (stateTalk == null) ? null : stateTalk.getLastSaidSentence();
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    ACQUAINTANCE (animal plan H3)  ///////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	/** @return the add-on state of the acquaintances, null if the animal knows nobody personally (no ISocial) */
	private StateAcquaintance getStateAcquaintance() {
		State stateAddOn = getStateAddOn(PropertyName.stateAcquaintance);
		return (stateAddOn instanceof StateAcquaintance) ? (StateAcquaintance) stateAddOn : null;
	}

	final void addAcquaintance(Acquaintance acquaintance, WriteAccessToAnimal guard) {
		StateAcquaintance stateAcquaintance = getStateAcquaintance();
		if (checkGuard(guard) && stateAcquaintance != null) stateAcquaintance.addAcquaintance(acquaintance);
	}

	/** @return a copy of the acquaintance with the partner; null if unknown or if the animal is not social (from StateHumanoid, H3) */
	final public Acquaintance getAcquaintance(ISocial partner) {
		StateAcquaintance stateAcquaintance = getStateAcquaintance();
		return (stateAcquaintance == null) ? null : stateAcquaintance.getAcquaintance(partner);
	}

	/** the facts of a heard sentence go into the knowledge, which every animal has (from StateHumanoid, H2) */
	final void addFactsFromSentence(String sentence, KnowledgeSource source, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.knowledge.addFactsFromSentence(sentence, source);
		}
	}

	/** the answers of the own knowledge to a question (from StateHumanoid, H2) */
	final public List<IAnswer> getAnswersForQuestion(String question) {
		// no copy
		// because a new answer is created in method KnowledgePool.getAnswerForQuestion()
		return this.knowledge.getAnswersForQuestion(question);
	}

	
	final void setAttributes(Value attributes, WriteAccessToAnimal guard) {

		if (checkGuard(guard)) {

			AttributeArray attributeArray;
			attributeArray = getObjectRequester().requestAttributeArray(token, attributes, this);

			if (checkChangeRelevance_AttributeArray(attributeArray)) {
				this.attributes.set(attributes);
				SocialWorld.showAttributeChanges(getObject().getObjectID(), attributeArray);
			}
			else {
				SocialWorld.showNoAttributeChanges(getObject().getObjectID(), this.attributes);
			}
			
			
		}
	}
	
	/**
	 * Sets one attribute from outside (SimulationObject.setAttributeFromOutside), without an event,
	 * and shows the change like a calculated one.
	 */
	/**
	 * Frees every place on which the item lies (O1, 2026-11-24): the item leaves the simulation. Called by the own
	 * object (SimulationObject.letGoOf) with its guard; the place mirrors the connection carried, which is released
	 * by the caller.
	 */
	final void freeInventoryPlacesOf(SimulationObject item, WriteAccessToSimulationObject guard) {
		if (!checkGuard(guard) || this.inventory == null || item == null || !item.isSimulationObject()) return;
		for (InventoryPlace place : InventoryPlace.values()) {
			if (this.inventory.get(place) == item) this.inventory.remove(place);
		}
	}

	final void setAttributeFromOutside(Attribute attribute, int value) {
		this.attributes.set(attribute, value);
		SocialWorld.showAttributeChanges(getObject().getObjectID(), this.attributes);
	}

	final int getAttribute(Attribute attributeName) {
		return this.attributes.get(attributeName);
	}
	
	protected boolean checkChangeRelevance_AttributeArray(AttributeArray newValue) {
		if (this.attributes.isEqualTo(newValue)) {
			return false;
		}
		else {
			return true;
		}
	}
	
	final void setMatrix(FunctionByMatrix matrix, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.attributeCalculatorMatrix  = matrix;
		}
	}
	
	final public FunctionByMatrix getMatrix() {
		return this.attributeCalculatorMatrix;
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    KNOWLEDGE  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	final public KnownPathsPool getKnownPathsPool() {
		return this.knownPathsPool;
	}
	
	final public void addPath(Path path, WriteAccessToAnimal guard)  {
		if (checkGuard(guard)) {
			this.knownPathsPool.addPath(path);
		}
	}
	
	final public void addKnowledgeElement(KnowledgeElement knowledgeElement, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.knowledge.addKnowledge(knowledgeElement);
		}
	}

	/**
	 * One encounter with a material (build plan M11 N5, D2): its features count in the image of the material.
	 *
	 * @param features criterion -> index of the value in its enum
	 * @param weight   how many encounters it counts (N6: the trade of a character counts more), at least 1
	 * @param cap      the largest sum of the counts (D6, swcat_interpretation)
	 */
	final public void learnMaterial(Material material, Map<KnowledgeFact_Criterion, Integer> features, int weight, int cap, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.materialImages.learn(material, features, weight, cap);
		}
	}

	/** A smell has reached the nose (2026-12-28): the stronger impression stays, an old one gives way. */
	final public void noticeSmell(SmellImpression impression, long now, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.smellImpression = SmellImpression.strongerOf(this.smellImpression, impression, now);
		}
	}

	/** @return what the animal has in the nose, null for nothing; only the cluster action gets an answer */
	final public SmellImpression getSmellImpression(IAccessToken token) {
		if (token == null || !token.isValid() || token.getSimulationCluster() != SimulationCluster.action) return null;
		return this.smellImpression;
	}

	/** Food was found here (T-7, 2026-12-28). */
	final public void rememberFoodPlace(double x, double y, long now, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			double angle = ThreadLocalRandom.current().nextDouble();
			double distance = ThreadLocalRandom.current().nextDouble();
			this.foodPlaces.updateAndGet(places -> places.foundAt(x, y, now, angle, distance));
		}
	}

	/** A search for food begins here (T-7, 2026-12-28): what is remembered near here was in vain. */
	final public void searchFoodFrom(double x, double y, long now, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.foodPlaces.updateAndGet(places -> places.searchedAt(x, y, now));
		}
	}

	/** @return where the animal remembers food, never null; only the cluster action gets an answer */
	final public FoodPlaces getFoodPlaces(IAccessToken token) {
		if (token == null || !token.isValid() || token.getSimulationCluster() != SimulationCluster.action) return FoodPlaces.NONE;
		return this.foodPlaces.get();
	}

	/** The images of the materials as loaded (build plan M11 N7); replaces the images the being has. */
	final public void setMaterialImages(MaterialImages images, WriteAccessToAnimal guard) {
		if (checkGuard(guard) && images != null) {
			this.materialImages = images;
		}
	}

	final public void addLastSeen(SimulationObject element, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.lastPerceivedObjects.addLastSeen(element);
		}
	}
	
	final public void addLastHeard(SimulationObject element, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.lastPerceivedObjects.addLastHeard(element);
		}
	}

	final public void addLastSmelled(SimulationObject element, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.lastPerceivedObjects.addLastSmelled(element);
		}
	}

	final public SimulationObject getLastSeen() {
		return this.lastPerceivedObjects.getLastSeen();
	}

	final public SimulationObject getLastHeard() {
		return this.lastPerceivedObjects.getLastHeard();
	}

	final public SimulationObject getLastSmelled() {
		return this.lastPerceivedObjects.getLastSmelled();
	}

	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    DIRECTIONS  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	final void setDirectionChest(Vector directionChest, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.directionChest = new Direction(PropertyName.simobj_directionChest, directionChest );
		}
	}


	final void setDirectionActiveMove(Vector directionMove, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			this.directionActiveMove = new Direction(PropertyName.simobj_directionActiveMove, directionMove );
		}
	}

	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    INVENTORY  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	final void setInventory(Inventory inventory, WriteAccessToAnimal guard) {
		if (checkGuard(guard)) {
			setStateProperty(PropertyName.stateInventory, PropertyName.stateInventory_inventory, new ValueProperty(Type.simObjProp, PropertyName.stateInventory_inventory.name(), inventory), guard);
			// the same object as in StateInventory, for the changes by the InventoryCalculator (inventory concept V4)
			this.inventory = inventory;
		}
	}

	/** A technical event of the own inventory (eatUp, inventory concept V6): no EventMaster, at once. */
	final void calculateTechnicalInventoryEvent(TechnicalEvent event) {
		Scheduler.getInstance().calculateInventoryChangedByEvent(event, (StateAnimal)getMeReadableOnly(), (HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyInventory),
				(HiddenAnimal)getMeWritableButHidden(grantAccessToPropertyMemory) );
	}

	/**
	 * Puts the item on the place; the holder carries it then (connection carried, with the offset of the place).
	 * Since 2026-11-24 the carrying is done here, under the guard, no longer by the Inventory (protection concept S2).
	 */
	final boolean putToInventory(InventoryPlace place, SimulationObject item, WriteAccessToAnimal guard) {
		if (!checkGuard(guard) || this.inventory == null) return false;
		if (!this.inventory.put(place, item)) return false;
		getObject().carry(item, Inventory.offsetOf(place));
		return true;
	}

	/**
	 * Takes the object off the place; the holder does not carry it any longer, unless it lies on another place.
	 */
	final SimulationObject removeFromInventory(InventoryPlace place, WriteAccessToAnimal guard) {
		if (!checkGuard(guard) || this.inventory == null) return NoSimulationObject.getObjectNothing();
		SimulationObject removed = this.inventory.remove(place);
		if (removed.isSimulationObject() && !this.inventory.holds(removed)) getObject().releaseCarried(removed);
		return removed;
	}

	/**
	 * @return the object on the place of the inventory, NoSimulationObject if it is empty or there is no inventory
	 */
	final public SimulationObject getInventoryItem(InventoryPlace place) {
		if (this.inventory == null) return NoSimulationObject.getObjectNothing();
		return this.inventory.get(place);
	}

	/**
	 * Saving (save concept D10, step 4, 2026-11-30): after the part of StateSimulationObject the attributes, the chest
	 * and the active move direction, and every place of the inventory that holds an item.
	 */
	@Override
	void save(IAccessToken token, ISaveData toTarget) {
		super.save(token, toTarget);
		int values[] = new int[this.attributes.length()];
		for (int i = 0; i < values.length; i++) values[i] = this.attributes.get(i);
		toTarget.attributes(values);
		for (MaterialImages.Entry entry : this.materialImages.entries())
			toTarget.materialImage(entry.material, entry.criterion, entry.value, entry.count);
		if (this.attributeCalculatorMatrix != null)	// D14: only the reference to the matrix in swpool_matrix
			toTarget.attributeMatrix(FunctionPool.getInstance().getMatrixFuncIDFromDB(this.attributeCalculatorMatrix));
		saveDirection(token, toTarget, ISaveData.DirectionKind.chest, this.directionChest);
		saveDirection(token, toTarget, ISaveData.DirectionKind.activeMove, this.directionActiveMove);
		if (this.inventory == null) return;
		for (InventoryPlace place : InventoryPlace.values()) {
			if (place == InventoryPlace.noWhere) continue;
			SimulationObject item = this.inventory.get(place);
			if (item != null && item.isSimulationObject()) toTarget.inventoryPlace(place, item.getObjectID());
		}
	}

	final public boolean canPutToInventory(InventoryPlace place, SimulationObject item) {
		return this.inventory != null && this.inventory.canPut(place, item);
	}

/*	

	final public SimulationObject getLeftHandItem() {
		// no copy because it is a simulation object and that isn't allowed to be duplicated
		return this.inventory.getLeftHand();
	}
	
	final public SimulationObject getRightHandItem() {
		// no copy because it is a simulation object and that isn't allowed to be duplicated
		return this.inventory.getRightHand();
	}
	
	final public SimulationObject getMouthItem() {
		// no copy because it is a simulation object and that isn't allowed to be duplicated
		return this.inventory.getMouth();
	}
	
	final protected IWeapon _getLeftHandWeapon() {
		// no copy because it is a simulation object and that isn't allowed to be duplicated
		if (getObject().getSimObjectType() == SimulationObject_Type.humanoid) {
			return this.inventory.getLeftHandWeapon();
		}
		else {
			return null;
		}
	}
	
	final protected IWeapon _getRightHandWeapon() {
		// no copy because it is a simulation object and that isn't allowed to be duplicated
		if (getObject().getSimObjectType() == SimulationObject_Type.humanoid) {
			return this.inventory.getRightHandWeapon();
		}
		else {
			return null;
		}
	}
*/	
	
}
