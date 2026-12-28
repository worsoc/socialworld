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
package org.socialworld.calculation.application;

import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateAnimal;
import org.socialworld.objects.StateSimulationObject;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.GlobalSwitches;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionNothing;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.actions.attack.ActionAttack;
import org.socialworld.actions.bodilyfunctions.ActionBodilyFunction;
import org.socialworld.actions.handle.ActionEquip;
import org.socialworld.actions.handle.ActionExamine;
import org.socialworld.actions.handle.ActionHandle;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.hear.ActionHear;
import org.socialworld.actions.move.ActionMove;
import org.socialworld.actions.say.ActionSay;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.NoObject;
import org.socialworld.calculation.descriptions.EventReactionAssignment;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.calculation.descriptions.EventReactionDescription;
import org.socialworld.calculation.descriptions.State2ActionAssignment;
import org.socialworld.calculation.descriptions.State2ActionDescription;
import org.socialworld.calculation.functions.FunctionByExpression;
import org.socialworld.collections.CapacityQueue;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.attributes.ActualTime;
import org.socialworld.core.Event;
import org.socialworld.core.EventPriority;
import org.socialworld.core.EventType;
import org.socialworld.core.Simulation;
import org.socialworld.core.SocialWorldThread;
import org.socialworld.core.TickObjectCooldown;

/**
 * The class ActionCreator is the calculation thread that creates the actions of simulation objects.
 *
 * Actions are created in two ways, each with its own queue:
 *  - as a reaction to an event: the event reaction description (EventReactionDescription)
 *    for the event type and the object's reaction type creates the reaction,
 *  - from the state: the state2action description (State2ActionDescription) of the object's state2action type
 *    decides at regular intervals what the object does next.
 * Animals and humans use these descriptions; other objects have simple rules of their own.
 *
 * The created action (AbstractAction) is handed to the object through its HiddenSimulationObject
 * and then carried out by its ActionHandler.
 * The static method createAction() builds an action from a list of values;
 * it is called by the expressions that create actions (CreateValue).
 *
 * The class is a singleton (getInstance()); the Scheduler hands in the work.
 */
public class ActionCreator extends SocialWorldThread {

	private final Simulation simulation;

	private static ActionCreator instance;
	
	private CapacityQueue<CollectionElementReactor> reactors;

	private CapacityQueue<CollectionElementActor> actors;
	private static AccessTokenActionCreator token = AccessTokenActionCreator.getValid();
	
	private static String namePropertyActionType = Value.VALUE_BY_NAME_ACTION_TYPE;
	private static String namePropertyActionMode = Value.VALUE_BY_NAME_ACTION_MODE;
	
	
	private static final int REACTOR_POOL_SIZE = 8192;
	private final CollectionElementReactor[] reactorPool = new CollectionElementReactor[REACTOR_POOL_SIZE];
	private int reactorWriteIndex = 0;

	private static final int ACTOR_POOL_SIZE = 8192;
	private final CollectionElementActor[] actorPool = new CollectionElementActor[ACTOR_POOL_SIZE];
	private int actorWriteIndex = 0;

	// Allokationsfreier Sandbox-Puffer für die Thread-Isolierung
	// a being in sight (animal plan E2.5, 2026-12-23): the lock per pair and the diagnosis per minute
	private final SightLock sightLock = new SightLock();
	private final SightCounts sightCounts = new SightCounts();

	// a proposal that needs several steps becomes the order of a routine (routines stage 2, S2.5, 2026-12-27)
	private final RoutineCreator routineCreator = new RoutineCreator(RoutineChains::chainFor,
			(being, chain) -> being.acceptsRoutine(token, chain), (being, chain) -> being.isAtRoutine(token, chain));

	private final ThreadLocal<ValueArrayList> localEvalArgs = 
	    ThreadLocal.withInitial(() -> new ValueArrayList());

	// Wiederverwendbarer, veränderlicher Value für objectID 
	private final Value objectID =  Value.getMutable(
			Type.integer, Value.VALUE_BY_NAME_OBJECTID, -1);

	/**
	 * private Constructor. 
	 */
	private ActionCreator() {
		
	    this.simulation = Simulation.getInstance();
	    
		this.reactors = new CapacityQueue<CollectionElementReactor>("reactors", 5000);
		this.actors = new CapacityQueue<CollectionElementActor>("actors", 5000);
		
		String[] actionPropertyNames;
		actionPropertyNames = ActionType.getStandardPropertyNames();
		namePropertyActionType = actionPropertyNames[0];
		namePropertyActionMode = actionPropertyNames[1];

		
		for (int i = 0; i < REACTOR_POOL_SIZE; i++) {
			this.reactorPool[i] = new CollectionElementReactor(null, null, null);
		}
		for (int i = 0; i < ACTOR_POOL_SIZE; i++) {
			this.actorPool[i] = new CollectionElementActor(null, null, null);
		}

	}

	public static ActionCreator getInstance() {
		if (instance == null) {
			instance = new ActionCreator();
		}
		return instance;
	}
	
	@Override
	public void run() {

	    while (isRunning()) {
	        waitWhilePaused();	// save concept V2a: the gate of the pause
	        try {
	        	
	            boolean workDone = false;

	            // 1. PRIORITÄT: Reaktoren komplett abarbeiten (0 Nanosekunden Wartezeit)
	        	CollectionElementReactor reactor;
	            while ((reactor = this.reactors.poll()) != null) {
	                calculateReaction(reactor);
	                reactor.clearReferences();
	                workDone = true; // Wir haben gearbeitet!
	            }
            
	            // 2. PRIORITÄT: Genau EINEN Akteur abarbeiten (0 Nanosekunden Wartezeit)
	            // Erst wenn die Reaktoren-Schleife oben komplett leer ist, darf ein Akteur ran
	            CollectionElementActor actor = this.actors.poll();
	            if (actor != null) {
	                calculateAction(actor);
	                actor.clearReferences();
	                workDone = true; // Wir haben gearbeitet!
	            }
            
	            // 3. PHASE: RUHEMODUS (Verhindert das Heißlaufen der CPU)
	            // Nur wenn BEIDE Queues in diesem Durchlauf absolut leer waren,
	            // gönnen wir dem CPU-Kern eine Pause.
	            // Statt blind zu schlafen, warten wir weckbar auf den nächsten Reactor!
                // Kommt in der Wartezeit ein Reactor rein, wacht der Thread SOFORT auf.
	            if (!workDone) {
	               CollectionElementReactor urgentReactor = this.reactors.poll(
	                        SocialWorldThread.SLEEPTIME_ACTION_CREATOR, java.util.concurrent.TimeUnit.MILLISECONDS);
	                 if (urgentReactor != null) {
	                    calculateReaction(urgentReactor);
	                    urgentReactor.clearReferences();
	                }
	            }

	        } catch (InterruptedException e) {
	            // Sauberes Beenden des Threads bei Simulations-Stopp
	            Thread.currentThread().interrupt();
	            break;
	        }
	    }
	}

	
	final void createReaction(final Event event, final StateSimulationObject stateSimObj, final HiddenSimulationObject hiddenSimObj) {
		if (event != null && stateSimObj != null && hiddenSimObj != null) {
		
			EventType type = event.getEventType();
			EventPriority priority = type.getPriority();
			int objectID = stateSimObj.getObjectID();

			// a smell (2026-12-28): only one that affects the being, as with the sight; today none does, the impression
			// of food is an influence (StateAnimal.calculateEventInfluence)
			if (type.isSmellEvent() && !(stateSimObj instanceof StateAnimal && SmellInterest.anyAffects(stateSimObj.getObject(),
					((StateAnimal) stateSimObj).getInventoryItem(InventoryPlace.mouth), event.getCauser()))) return;

			// a being in sight (animal plan E2.3, E2.4b, 2026-12-22): only what holds an interest of the reactor (today
			// hunter or prey) gets into the queue; every object is seen in turn, the others would only fill it
			// E2.5 (2026-12-23): and the pair of seer and seen is locked for 5 s after a reaction (SightLock)
			// E3.4 (2026-12-25): for the reach of that event and farther; a nearer event is not locked
			boolean sight = SightInterest.isSightEvent(type);
			int seenID = 0;
			long now = 0;
			if (sight) {
				now = ActualTime.inMilliseconds();
				if (GlobalSwitches.OUTPUT_DEBUG_SIGHT) {
					String line = sightCounts.nextMinute(now, sightLock.size());
					if (line != null) System.out.println(line);
					sightCounts.events.incrementAndGet();
				}
				// routines stage 1, F3 (2026-12-25): a sleeper sees nothing, hearing and touch still reach it
				if (stateSimObj.getObject().isAsleep(token)) {
					if (GlobalSwitches.OUTPUT_DEBUG_SIGHT) sightCounts.asleep.incrementAndGet();
					return;
				}
				SimulationObject seen = event.getCauser();
				if (GlobalSwitches.OUTPUT_DEBUG_SIGHT) sightCounts.reason(SightInterest.reasonOf(stateSimObj.getObject(), seen));
				if (!SightInterest.anyHolds(stateSimObj.getObject(), seen)) {
					if (GlobalSwitches.OUTPUT_DEBUG_SIGHT) sightCounts.filtered.incrementAndGet();
					return;
				}
				seenID = seen.getObjectID();
				if (sightLock.isLocked(objectID, seenID, type.getEffectDistance(), now)) {
					if (GlobalSwitches.OUTPUT_DEBUG_SIGHT) sightCounts.locked.incrementAndGet();
					return;
				}
			}

			// Absolute Überholspur: CRITICAL-Events 
			if (priority.isThrottleable()) {
                
                 
                // 1. Hole die dynamische Relevanz-Schwelle für genau DIESE Kombination
                int eventTypeID = event.getEventTypeAsInt();
        		int eventReactionType = stateSimObj.getReactionType(eventTypeID);
                int relevanceThreshold = getRelevanceThresholdForEventType(eventTypeID, eventReactionType);
                
                // 2. Kombinierter Abgleich & Buchung in EINEM Schritt:
                // Wenn die aktuelle Last kleiner als 'relevanceThreshold' ist, 
                // zählt die Methode intern hoch und gibt true zurück. Ansonsten false.
                if (!this.simulation.checkAndApplyCooldown(objectID, TickObjectCooldown.TYPE_REACTION, 1, relevanceThreshold)) {
                    if (sight && GlobalSwitches.OUTPUT_DEBUG_SIGHT) sightCounts.throttled.incrementAndGet();
                    return; // Abgelehnt! Zu hohe Last für die Relevanz dieses Events.
                }
            }     
           
			if (sight) {
				sightLock.book(objectID, seenID, type.getEffectDistance(), now);
				if (GlobalSwitches.OUTPUT_DEBUG_SIGHT) sightCounts.queued.incrementAndGet();
			}
           
			// Bitmasken-Recycling statt 'new'
			int targetIdx = reactorWriteIndex & (REACTOR_POOL_SIZE - 1);
			CollectionElementReactor pooledReactor = this.reactorPool[targetIdx];
			
			pooledReactor.setEvent(event);
			pooledReactor.setState(stateSimObj);
			pooledReactor.setHidden(hiddenSimObj);
			
			reactorWriteIndex++;

			if (!this.reactors.add(pooledReactor)) {
				pooledReactor.clearReferences();
				reactorWriteIndex--; // Rollback bei voller Queue
			}
		}
	}


	final void createAction(final StateSimulationObject stateSimObj, final HiddenSimulationObject hiddenSimObj, final HiddenAnimal hiddenFoodSearch) {
	    if (stateSimObj != null && hiddenSimObj != null) {
	        
	        int objectID = stateSimObj.getObjectID();
	        
	        // Nutzt das im TickObjectCooldown hinterlegte Standard-Limit MAX_ACTION_ELEMS (1)
	        // und setzt eine Sperre von 1 logischen Sekunde (1 Sekunde Cooldown).
	        if (!this.simulation.checkAndApplyCooldown(objectID, TickObjectCooldown.TYPE_ACTION, 1)) {
	            return; // Abgelehnt! Dieses Objekt hat in diesem Zeitschlitz bereits eine Aktion erzeugt.
	        }
	        
	        // Bitmasken-Recycling statt 'new' (Wird erst betreten, wenn das Go erteilt wurde!)
	        int targetIdx = actorWriteIndex & (ACTOR_POOL_SIZE - 1);
	        CollectionElementActor pooledActor = this.actorPool[targetIdx];
	        
	        pooledActor.setState(stateSimObj);
	        pooledActor.setHidden(hiddenSimObj);
	        pooledActor.setHiddenFoodSearch(hiddenFoodSearch);
	        
	        actorWriteIndex++;

	        if (!this.actors.add(pooledActor)) {
	            pooledActor.clearReferences();
	            actorWriteIndex--; // Rollback bei voller Queue
	        }
	    }
	}
	
	/**
	 * The method creates a new action as a reaction to an event and adds it to the reactor's action handler.
	 * 
	 * 
	 */
	private void calculateReaction(CollectionElementReactor reactor) {

		if (reactor != null) {

			
			Event event = reactor.getEvent();
			StateSimulationObject stateReactor  = reactor.getState();
			HiddenSimulationObject hiddenReactor =  reactor.getHidden();

			if (event == null || stateReactor == null || hiddenReactor == null) {
				if (GlobalSwitches.OUTPUT_DEBUG_ACTIONCREATOR_VARIABLE_IS_NULL) {
					System.out.println("ActionCreator.calculateReaction(): Inner elements are null (Already processed or skipped)");
				}
				return; 
			}
					
			
			int eventType = event.getEventTypeAsInt();
			int eventReactionType = stateReactor.getReactionType(eventType);
			
			EventReactionDescription eventReactionDescription = 
					EventReactionAssignment.getInstance().getEventReactionDescription(
						eventType, eventReactionType	);
				
			
			// TODO try catch
			int count = eventReactionDescription.countFunctions();
			
			
			AbstractAction reaction;
			FunctionByExpression f_CreateReaction;
			
			for (int index = 0; index < count; index++) 
			{
				f_CreateReaction = eventReactionDescription.getFunction(index);
				
				if (stateReactor instanceof StateAnimal) {
					reaction = createAnimalReaction(event, (StateAnimal) stateReactor, f_CreateReaction);
				}
				else
					reaction = createNoAnimalReaction(event, stateReactor);
					
				if (reaction != null) {
					if (!reaction.isToBeIgnored())	{
						if (GlobalSwitches.OUTPUT_CALCULATE_REACTION) {
							System.out.println("ActionCreator.calculateReaction(): Obj " + stateReactor.getObjectID() + ": " + reaction.getType().toString() +  "." + reaction.getMode().toString());
						}
						if (reaction.getType() == ActionType.useWeapon) {
							if (((ActionAttack) reaction).getTarget() == null) {
								if (GlobalSwitches.OUTPUT_CALCULATE_REACTION) {
									System.out.println("UseWeapon from object " + stateReactor.getObjectID() + " to target object null"  );
								}
							}
							else {
								if (GlobalSwitches.OUTPUT_CALCULATE_REACTION) {
									System.out.println("UseWeapon from object " + stateReactor.getObjectID() + " to target object " + ((ActionAttack) reaction).getTarget().getObjectID() );
								}
							}
						}
						// ... Logging
						
						if (stateReactor instanceof StateAnimal && becomesRoutine(
								ActionProposal.byEvent(reaction, (StateAnimal) stateReactor, event), hiddenReactor)) continue;
						hiddenReactor.setAction(reaction);
					}
				}
			}
				
			
		}
		else {
			if (GlobalSwitches.OUTPUT_DEBUG_ACTIONCREATOR_VARIABLE_IS_NULL) {
				System.out.println("ActionCreator.calculateReaction(): reactor is null");
			}
		}
	}
	
	/**
	 * The method creates a new action as a consequence of an simulation object's state and adds it to the reactor's action handler.
	 *
	 */
	private void calculateAction(CollectionElementActor actor) {
		
		if (actor != null) {
			
			HiddenSimulationObject hiddenActor = actor.getHidden();
			StateSimulationObject stateActor = actor.getState(); 
			HiddenAnimal hiddenFoodSearch = actor.getHiddenFoodSearch();

			if (hiddenActor == null || stateActor == null) {
				if (GlobalSwitches.OUTPUT_DEBUG_ACTIONCREATOR_VARIABLE_IS_NULL) {
					System.out.println("ActionCreator.calculateAction(): Inner elements are null (Already processed or skipped)");
				}
				return; 
			}
			
			int state2ActionType = stateActor.getState2ActionType();
			State2ActionDescription state2ActionDescription = 
				State2ActionAssignment.getInstance().getState2ActionDescription(state2ActionType);
			int count = state2ActionDescription.countFunctions();
			
			FunctionByExpression f_CreateAction;
			AbstractAction action;
			
			for (int index = 0; index < count; index++) {
				
				f_CreateAction = state2ActionDescription.getFunction(index);
		
				if (stateActor instanceof StateAnimal) 
					action = createAnimalActionByState((StateAnimal)stateActor, f_CreateAction, hiddenActor, hiddenFoodSearch);
				else
					action = createNoAnimalActionByState(stateActor);
				
				if (!action.isToBeIgnored()) {	
					
					if (GlobalSwitches.OUTPUT_CALCULATE_ACTION) {
						System.out.println("ActionCreator.calculateAction(): Obj " + stateActor.getObjectID() + ": " + action.getType().toString() +  "." + action.getMode().toString());
					}
					hiddenActor.setAction(action);
				}
				
			}
			
		}
		else {
			if (GlobalSwitches.OUTPUT_CALCULATE_ACTION) {
				System.out.println("ActionCreator.calculateAction(): actor is null");
			}
		}

	}
	
	
	/**
	 * The method creates a new action as a reaction to an event.
	 * Therefore an according event reaction description is used to set the (re)action properties.
	 * 
	 * @param: event
	 * @param: stateReactor
	 */
	private AbstractAction createAnimalReaction(Event event, StateAnimal stateReactor, FunctionByExpression f_CreateReaction) {

		int reactorsObjectID;
		
	    // 1. STRATEGISCHER START IN DER THREAD-ISOLIERTEN SANDBOX
	    ValueArrayList localArgs = localEvalArgs.get();
	    localArgs.clear(); // Alten Puffer-Inhalt restlos leeren

	    // 2. DIREKTES BEFÜLLEN DER SANDBOX (ALLOKATIONSFREI)
	    reactorsObjectID = stateReactor.getObjectID();
	    objectID.changeValue(reactorsObjectID);
	    localArgs.add(objectID);

	    localArgs.add(stateReactor.getProperty(token, PropertyName.simobj_attributeArray));
	    
	    localArgs.add(new Value(Type.event, Value.VALUE_BY_NAME_EVENT, event));
	    
	    if (event.hasOptionalParam()) {
	        localArgs.add(event.getOptionalParam().getParamListAsValue());
	    } else {
	        localArgs.add(new Value(Type.valueList, Value.VALUE_BY_NAME_EVENT_PARAMS, event.getProperties()));
	    }
	    
	    localArgs.add(new Value(Type.simulationObject, Value.VALUE_BY_NAME_SIMOBJECT, stateReactor.getObject()));
	    
	    // a being in sight (animal plan E2.3, E2.4b, 2026-12-22): what the reactor sees in the causer, as the list
	    // sight with the values of all interests (threat, preyValue); a condition reads it as "1 sight.threat >= 3000"
	    if (SightInterest.isSightEvent(event.getEventType())) {
	    	localArgs.add(SightInterest.sightOf(stateReactor.getObject(), event.getCauser()));
	    }
	    
	    // positions for the tag ActionDir (concept ERD X2): the reference of a reaction is the event position
	    addPositionAsVector(localArgs, Value.VALUE_BY_NAME_ACTION_REFERENCE_POSITION,
	    		getObjectRequester().requestPosition(token, event.getPosition(), this));
	    addPositionAsVector(localArgs, Value.VALUE_BY_NAME_ACTION_ACTOR_POSITION,
	    		getObjectRequester().requestPosition(token, stateReactor.getProperty(token, PropertyName.simobj_position), this));
	    
	    // 3. BERECHNUNG
	    Value result = f_CreateReaction.calculate(localArgs);
	    
	    String debugPositions = null;
	    if (GlobalSwitches.OUTPUT_DEBUG_MOVE_DIRECTION) {
	    	debugPositions = "ref " + debugVector(localArgs.getValue(Value.VALUE_BY_NAME_ACTION_REFERENCE_POSITION))
	    			+ " actor " + debugVector(localArgs.getValue(Value.VALUE_BY_NAME_ACTION_ACTOR_POSITION));
	    }
	    
	    // 4. SPEICHERHYGIENE
	    // Kappt alle Objekt-Referenzen im Puffer sofort nach der Auswertung gegen Memory Loitering
	    localArgs.clear();

	    AbstractAction reaction = getObjectRequester().requestAction(token, result, this);
	    
	    // E2.5 way A (2026-12-23): what the animal cannot do at all (a chicken saying) becomes no action, not an abort
	    if (reaction != null && !reaction.isToBeIgnored()
	    		&& !AnimalAbility.canPerform(stateReactor.getObject(), reaction.getType())) {
	    	reaction = null;
	    }
	    
	    // diagnosis of taking (E3.4, 2026-12-25): the line TAKE once a minute
	    if (reaction != null && reaction.getType() == ActionType.equip && reaction.getMode() == ActionMode.takeItem) {
	    	long eventAge = event.getTime() == null ? 0 : ActualTime.inMilliseconds() - event.getTime().getTotalMilliseconds();
	    	org.socialworld.core.TakeCounts.reaction(!(stateReactor.getObject() instanceof org.socialworld.objects.Human), eventAge);
	    }
	    
	    if (GlobalSwitches.OUTPUT_DEBUG_SIGHT && SightInterest.isSightEvent(event.getEventType())) {
	    	sightCounts.action(reaction == null || reaction.isToBeIgnored() ? "none" : reaction.getType() + "." + reaction.getMode());
	    }
	    
	    if (GlobalSwitches.OUTPUT_DEBUG_MOVE_DIRECTION && reaction instanceof ActionMove) {
	    	Vector direction = ((ActionMove) reaction).getDirection();
	    	System.out.println("MOVEDIR 1 reaction obj " + reactorsObjectID + " to " + event.getEventType()
	    			+ " mode " + reaction.getMode() + " " + debugPositions
	    			+ " action direction " + (direction == null ? "null" : direction.toString()));
	    }
	    
	    return reaction;
	}

	/** @return whether a routine stands for the proposal; its order, if there is one, is handed over */
	private boolean becomesRoutine(ActionProposal proposal, HiddenSimulationObject hiddenActor) {
		RoutineCreator.Answer answer = routineCreator.answer(proposal, ActualTime.inMilliseconds());
		if (answer.order() != null) hiddenActor.setRoutine(answer.order());
		return answer.takesOver();
	}

	private String debugVector(Value value) {
		if (value == null || !value.isValid()) return "missing";
		return String.valueOf(value.getObject(Type.vector));
	}


	/**
	 * Adds a position as plain vector value with the given name (for the tag ActionDir).
	 * A missing position is not added; then the tag uses its fallback.
	 */
	private void addPositionAsVector(ValueArrayList arguments, String name, Position position) {
		if (position == null || position.checkIsObjectNothing()) return;
		
		Vector vector = position.getVector(token);
		if (vector == null || vector.checkIsObjectNothing()) return;
		
		arguments.add(new Value(Type.vector, name, new Vector(vector.getX(), vector.getY(), vector.getZ())));
	}

	/**
	 * The method creates a new action as a reaction to an event.
	 * 
	 * @param: event
	 * @param: stateReactor
	 */
	private  AbstractAction createNoAnimalReaction(Event event, StateSimulationObject stateReactor) {
		// TODO implement the creation of a reaction to an event  (for simulation objects which aren't animals)
		return null;
	}
	
	
	
	/**
	 * The method creates a new action as a consequence of a simulation object's state.
	 * The action depends on the object's attributes.
	 * 
	 * @param: stateActor
	 */
	private AbstractAction createAnimalActionByState(StateAnimal stateActor, FunctionByExpression f_CreateAction,
			HiddenSimulationObject hiddenActor, HiddenAnimal hiddenFoodSearch) {

	    int actorsObjectID;

	    // --- STRATEGISCHER FREEZE AM KETTENSTART ---
	    ValueArrayList localArgs = localEvalArgs.get();
	    localArgs.clear(); // Alten Puffer-Inhalt restlos leeren

	    // Direktes Befüllen der thread-sicheren Sandbox
	    actorsObjectID = stateActor.getObjectID();
	    objectID.changeValue(actorsObjectID);
	    localArgs.add(objectID);
	    
	    localArgs.add( stateActor.getProperty(token, PropertyName.simobj_attributeArray) );
	    
	    // T-3 (2026-12-28): whether the being searches for food, and a chance; a condition reads "1 own.searchesFood == 1"
	    localArgs.add( FoodSearch.ownOf(stateActor) );
	    // T-6a (2026-12-28): where a search is drawn to; the tag SearchDir reads it, without it the direction is drawn
	    FoodSearch.Pull pull = FoodSearch.pullOf(stateActor, token);
	    if (pull != null) localArgs.add( new Value(Type.vector, Value.VALUE_BY_NAME_SEARCH_DIRECTION, pull.direction()) );
	    
	    // Berechnung direkt mit den Sandbox-Argumenten
	    Value result = f_CreateAction.calculate(localArgs);
	    
	    // Speicherhygiene gegen Memory Loitering: Kappt alle Objekt-Referenzen im Puffer
	    localArgs.clear();

	    AbstractAction action = getObjectRequester().requestAction(token, result, this);
	    // E2.5 way A (2026-12-23): also the own rules of State2Action offer animals saying; what the animal cannot
	    // do at all becomes no action, not an abort
	    if (action != null && !action.isToBeIgnored() && !AnimalAbility.canPerform(stateActor.getObject(), action.getType())) {
	    	return ActionNothing.getInstance();
	    }
	    // S2.5 (2026-12-27): a proposal that needs several steps goes to the action handler as the order of a routine
	    if (action != null && !action.isToBeIgnored() && becomesRoutine(ActionProposal.byState(action,
	    		stateActor.getObject(), stateActor.getInventoryItem(InventoryPlace.mouth),
	    		action.getMode() == ActionMode.eat && InventoryCalculator.getInstance().findFood(stateActor).isFound()), hiddenActor)) {
	    	return ActionNothing.getInstance();
	    }
	    // E3.1 (2026-12-23): no meal without something to eat (drink) in the mouth, until the routine B10 brings it there
	    if (action != null && !action.isToBeIgnored()
	    		&& !MealGuard.canStart(action.getMode(), stateActor.getObject(), stateActor.getInventoryItem(InventoryPlace.mouth))) {
	    	return ActionNothing.getInstance();
	    }
	    if (action != null && !action.isToBeIgnored()) FoodSearch.begin(action, pull, stateActor, hiddenFoodSearch, token);
	    return action;
	}


	/**
	 * The method creates a new action as a consequence of a simulation object's state.
	 * The action depends on the object's attributes.
	 * 
	 * @param: stateActor
	 */
	private  AbstractAction createNoAnimalActionByState(StateSimulationObject stateActor) {
		// TODO  implement the creation of an action  (for simulation objects which aren't animals)
		return null;
	}
	
	
	public static AbstractAction createAction(ValueArrayList actionProperties) {
		
		AbstractAction action;
		ActionType type;
		
		Value v = actionProperties.getValue(namePropertyActionType);
		Object o = v.getObject(Type.actionType);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("ActionCreator.createAction > type: o (getObject(Type.actionType)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			type = ActionType.ignore;
		}
		else {
			type = (ActionType) o;
			if (type == null) type = ActionType.ignore;
		}

		// the mode must belong to the type, else the action class would get a mode it does not know
		// (finding F3, 2026-12-16); a missing mode is left to AbstractAction as before
		ActionMode mode = modeOf(actionProperties);
		if (mode != null && mode.getActionType() != type) {
			System.out.println("ActionCreator.createAction > mode " + mode + " does not belong to type " + type
					+ " (it belongs to " + mode.getActionType() + "), no action");
			return ActionNothing.getInstance();
		}

		switch (type) {
		case bodilyFunction: 
			action = new ActionBodilyFunction(actionProperties); break;
		case move: 
			action = new ActionMove(actionProperties); break;
		case examine: 
			action = new ActionExamine(actionProperties); break;
		case touch: 
			action = new ActionHandle(actionProperties); break;
		case equip: 
			action = new ActionEquip(actionProperties); break;
		case handleItem: 
			action = new ActionHandle(actionProperties); break;
		case useWeapon: 
			action = new ActionAttack(actionProperties); break;
		case punch: 
			action = new ActionAttack(actionProperties); break;
		case hear: 
			action = new ActionHear(actionProperties); break;
		case talk: 
			action = new ActionSay(actionProperties); break;
		case say: 
			action = new ActionSay(actionProperties); break;
		default: 
			action = ActionNothing.getInstance(); break;
		}
		
		return action;
	}

	/**
	 * @return the action mode of the properties, or null when the properties hold none
	 */
	private static ActionMode modeOf(ValueArrayList actionProperties) {
		Value v = actionProperties.getValue(namePropertyActionMode);
		if (v == null) return null;
		Object o = v.getObject(Type.actionMode);
		return (o instanceof ActionMode) ? (ActionMode) o : null;
	}

	private final int getRelevanceThresholdForEventType(int eventTypeID, int eventReactionType) {
	    
	    // 1. Hole die spezifische Beschreibung über das performante Singleton-Register
	    EventReactionDescription eventReactionDescription = 
	            EventReactionAssignment.getInstance().getEventReactionDescription(eventTypeID, eventReactionType);

	    // 2. Defensives Sicherheitsnetz: Wenn für diese Kombination keine Reaktion 
	    // konfiguriert ist, nutzen wir den minimalen Standardwert (verhindert Spam unfertiger Ketten)
	    if (eventReactionDescription == null) {
	        return 1; // Standard-Sicherheitsnetz für unkonfigurierte Test-Reaktionen
	    }

	    // 3. Dynamische Schwelle direkt aus der geladenen Konfiguration zurückgeben
	    return eventReactionDescription.getRelevanceThreshold();
	}

	
}
