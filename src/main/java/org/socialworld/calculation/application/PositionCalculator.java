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
package org.socialworld.calculation.application;


import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.GroundMaterial;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.CapacityQueue;
import org.socialworld.core.Event;
import org.socialworld.core.EventType;
import org.socialworld.core.Simulation;
import org.socialworld.core.SocialWorldThread;
import org.socialworld.map.ground.GroundPhysics;
import org.socialworld.map.ground.WorldGround;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateSimulationObject;
import org.socialworld.objects.WriteAccessToSimulationObject;
import org.socialworld.objects.access.HiddenSimulationObject;

/**
 * The class PositionCalculator is the calculation thread for positions and moves.
 *
 * Positions change
 *  - by events: the own move sets the active velocity of the mover;
 *    a push or a blow adds an impulse to the passive velocity of who is hit,
 *    directed away from the causer and limited to MAX_BLOW_IMPULSE,
 *    and only within the position change distance of the event type,
 *  - by time: at the end of every simulation second, every moving object gets its time step
 *    (sendPositionSteps()); friction slows the passive velocity down until MIN_SPEED,
 *  - by carrying: what an object carries follows it (followCarrier).
 *
 * After a change, the search by position (sector trees) is updated if the object has left its sectors.
 * The results are written through the object's HiddenSimulationObject, i.e. only to position and velocities.
 *
 * The class is a singleton (getInstance()); the Scheduler hands in the work.
 *
 * @author Mathias Sikos
 */
public class PositionCalculator extends SocialWorldThread {

	public static final int POSITION_CALCULATOR_RETURNS_EMPTY_LISTS = 0;
	public static final int POSITION_CALCULATOR_RETURNS_NO_CHANGE = 2;
	public static final int POSITION_CALCULATOR_RETURNS_CHANGE = 3;

	private static PositionCalculator instance;

	private CapacityQueue<CollectionElementSimObjInfluenced> moved;

	private static AccessTokenPositionCalculator token = AccessTokenPositionCalculator.getValid();

	private static final int MOVED_POOL_SIZE = 8192; // Zweierpotenz (2^13)
	private final CollectionElementSimObjInfluenced[] movedPool = new CollectionElementSimObjInfluenced[MOVED_POOL_SIZE];
	private int poolWriteIndex = 0;
	
	private final Vector zeroVector = Vector.get0Vector();
	

	// movement concept (2026-11-19): events change only the velocities, the position changes only in the
	// time step positionStep, once per second for every object whose velocity sum is not zero
	static final float STEP_SECONDS = 1.0f;
	// numbers N1-N3 (2026-11-20): the passive velocity halves per second (since H3b only without ground);
	// a bystander gets 0.2 × the velocity of the mover as impulse; below 50 mm/s the passive velocity
	// counts as rest, so that a push does not creep on for seconds with millimetre steps
	static final float FRICTION_PER_SECOND = 0.5f;
	static final float BYSTANDER_PUSH_SHARE = 0.2f;
	static final float MIN_SPEED = 50.0f;
	// blows P3 (2026-11-20): the impulse is a share of the event intensity (intensity × power / scale),
	// fists 0.1, weapons 0.15, at most 3000 mm/s; it pushes away from the hitter
	static final float BLOW_IMPULSE_SHARE_FIST = 0.1f;
	static final float BLOW_IMPULSE_SHARE_WEAPON = 0.15f;
	static final float MAX_BLOW_IMPULSE = 3000.0f;

	private final Set<SimulationObject> movingObjects = ConcurrentHashMap.newKeySet();
	// who moves by itself in the mode swim (animal plan A3b, 2026-12-21): set by its own move selfMoveSwim, gone with
	// any other own move, a stop, sleep or rest; the step does not know the mode, only the velocities
	private final Set<SimulationObject> swimmingObjects = ConcurrentHashMap.newKeySet();


	/**
	 * private Constructor. 
	 */
	private PositionCalculator() {

		this.moved = new CapacityQueue<CollectionElementSimObjInfluenced>("moved", 5000);
		
		for (int i = 0; i < MOVED_POOL_SIZE; i++) {
			this.movedPool[i] = new CollectionElementSimObjInfluenced(null, null, null);
		}
		
	}

	public static PositionCalculator getInstance() {
		if (instance == null) {
			instance = new PositionCalculator();
		}
		return instance;
	}

	@Override
	public void run() {
	    while (isRunning()) {
	        waitWhilePaused();	// save concept V2a: the gate of the pause
	        try {
	            // Warten auf die nächste Positionsänderung 
	            // Sobald ein Objekt sich bewegt, wacht der Calculator SOFORT auf.
	            CollectionElementSimObjInfluenced moved = 
	            		this.moved.poll( SocialWorldThread.SLEEPTIME_POSITION_CALCULATOR, java.util.concurrent.TimeUnit.MILLISECONDS);
	            
	            if (moved != null) {
	                // Verarbeitet das entnommene Element direkt
	                calculateGuarded(moved);
	                
		            // Optional: Ein kleiner Loop, um bei Massenbewegungen die Queue 
		            // sofort komplett leerzufressen, bevor wir wieder schlafen gehen.
		            CollectionElementSimObjInfluenced nextMoved;
		            while ((nextMoved = this.moved.poll()) != null) {
		                calculateGuarded(nextMoved);
		            }

	            }


	        } catch (InterruptedException e) {
	            Thread.currentThread().interrupt();
	            break;
	        }
	    }
	}
	
	/**
	 * One element of the queue. The thread moves all objects, so an error at one of them must not end it
	 * (2026-12-27): the error is reported and the object takes no more steps until it moves anew.
	 */
	private void calculateGuarded(CollectionElementSimObjInfluenced element) {
		if (element instanceof EndOfRound) {
			stepRounds.end(((EndOfRound) element).round);
			return;
		}
		StateSimulationObject state = element.getState();
		if (!isDoneWithoutError(state == null ? 0 : state.getObjectID(), () -> calculatePositionChangedByEvent(element))
				&& state != null) {
			movingObjects.remove(state.getObject());
		}
		element.clearReferences();
	}

	/** @return false if the work threw; the error is reported with the number of the object */
	static boolean isDoneWithoutError(int objectID, Runnable work) {
		try {
			work.run();
			return true;
		}
		catch (RuntimeException e) {
			System.err.println("PositionCalculator: error at object " + objectID + ", it stays where it is");
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Called at the end of every simulation second: every object that moves gets its time step.
	 * The object hands in its own write access (SimulationObject.stepPosition), the step does not
	 * go through the EventMaster (technical event, bypass).
	 */
	final void sendPositionSteps() {
		long round = stepRounds.begin(System.nanoTime() / 1_000_000);
		for (SimulationObject object : movingObjects) {
			object.stepPosition();
		}
		this.moved.add(new EndOfRound(round));
	}

	/** Whether all steps of the last sendPositionSteps() are calculated; the actions wait for that (2026-12-28). */
	final boolean arePositionStepsDone() {
		return stepRounds.areDone(System.nanoTime() / 1_000_000);
	}

	private final StepRounds stepRounds = new StepRounds();

	/** comes after the last step of a second in the queue */
	private static final class EndOfRound extends CollectionElementSimObjInfluenced {
		private final long round;

		EndOfRound(long round) {
			super(null, null, null);
			this.round = round;
		}
	}

	final int countMovingObjects() {
		return movingObjects.size();
	}

	final synchronized void calculatePositionChangedByEvent(final Event event, final StateSimulationObject state, final HiddenSimulationObject hiddenWriteAccess) {

		if (event != null && state != null && hiddenWriteAccess != null) {
			// Bitmasken-Recycling statt 'new'
			int targetIdx = poolWriteIndex & (MOVED_POOL_SIZE - 1);
			CollectionElementSimObjInfluenced pooledElement = this.movedPool[targetIdx];
			
			pooledElement.setEvent(event);
			pooledElement.setState(state);
			pooledElement.setHidden(hiddenWriteAccess);
			
			poolWriteIndex++;

			if (!this.moved.add(pooledElement)) {
				pooledElement.clearReferences(); 
				poolWriteIndex--; // Rollback bei voller Queue
			}
		}
	}
	
	
	/**
	 * Lets the search by position follow a move. The sector trees hold an object only
	 * down to its search level, so nothing has to be done as long as it stays within
	 * the same sectors. An object without a position has never been added to the search.
	 */
	private void updateObjectSearch(SimulationObject object, Position oldPosition, Position newPosition) {
		if (oldPosition.checkIsObjectNothing()) return;
		if (isInSameSectors(oldPosition, newPosition, object.getLevelObjectSearchBase9(), object.getLevelObjectSearchBase25())) return;

		Simulation.getInstance().changePosition(object);
	}

	static boolean isInSameSectors(Position a, Position b, int levelBase9, int levelBase25) {
		int divisor = 1;
		for (int level = levelBase9; level < b.LOCATIONBYBASEMAXLENGTH; level++) divisor *= Position.LOCATIONBASE9 + 1;

		return a.getLocationByBase9() / divisor == b.getLocationByBase9() / divisor
				&& a.getLocationByBase25().regionMatches(0, b.getLocationByBase25(), 0, levelBase25);
	}

	/**
	 * A candidate is moved by an event only within the event type's position change distance.
	 * 
	 * @return true if the candidate is farther away from the event than that distance
	 *         or if one of the positions is missing
	 */
	private boolean isBeyondPositionChangeDistance(Event event, EventType eventType, Position candidatePosition) {
		float maxDistance = eventType.getPositionChangeDistance();
		if (maxDistance <= 0) return true;
		if (candidatePosition.checkIsObjectNothing()) return true;
		
		Object o = event.getPosition().getObject(Type.eventProp);
		if (!(o instanceof Position)) return true;
		
		return candidatePosition.getDirectionFrom((Position) o).length() > maxDistance;
	}

	/** @return the vector from the event position (the causer) to the candidate, the zero vector if one is missing */
	private Vector directionFromEvent(Event event, Position candidatePosition) {
		if (candidatePosition.checkIsObjectNothing()) return Vector.get0Vector();
		Object o = event.getPosition().getObject(Type.eventProp);
		if (!(o instanceof Position)) return Vector.get0Vector();
		return candidatePosition.getDirectionFrom((Position) o);
	}

	/**
	 * Direction of the push of a blow: away from the hitter. If the candidate stands where the hitter stood,
	 * the direction of the blow is taken.
	 */
	static Vector awayFromCauser(Vector causerToCandidate, Vector blowDirection) {
		if (causerToCandidate == null || causerToCandidate.is000()) return unit(blowDirection);
		return unit(causerToCandidate);
	}

	/** The impulse of a blow: share × event intensity (fist 0.1, weapon 0.15), between 0 and MAX_BLOW_IMPULSE (B3). */
	static float blowImpulse(EventType eventType, float eventIntensity) {
		float share = eventType.isCandidatesWeapon() ? BLOW_IMPULSE_SHARE_WEAPON : BLOW_IMPULSE_SHARE_FIST;
		if (Float.isNaN(eventIntensity)) return 0f;
		return Math.max(0f, Math.min(MAX_BLOW_IMPULSE, share * eventIntensity));
	}
	
	private final int calculatePositionChangedByEvent(CollectionElementSimObjInfluenced moved) {

		if (moved == null) {
			System.out.println("PositionCalculator.calculatePositionChangedByEvent(): moved is null");
			return POSITION_CALCULATOR_RETURNS_EMPTY_LISTS;
		}

		Event event = moved.getEvent();
		StateSimulationObject state = moved.getState();
		HiddenSimulationObject hiddenWriteAccess = moved.getHidden();

		if (event == null || state == null || hiddenWriteAccess == null) {
			if (GlobalSwitches.OUTPUT_DEBUG_POSITIONCALCULATOR_VARIABLE_IS_NULL) {
				System.out.println("PositionCalculator.calculatePositionChangedByEvent(): Inner elements are null (Already processed)");
			}
			return POSITION_CALCULATOR_RETURNS_NO_CHANGE;
		}

		EventType eventType = event.getEventType();

		if (eventType == EventType.followCarrier) {
			return followCarrier(state, hiddenWriteAccess);
		}
		// a carried object does not move by itself: no step, no push, no blow (inventory concept D1)
		if (isIgnoredWhileCarried(eventType, state.getCarrier().isSimulationObject())) {
			return POSITION_CALCULATOR_RETURNS_NO_CHANGE;
		}

		if (eventType == EventType.positionStep) {
			return stepPosition(state, hiddenWriteAccess);
		}
		if (eventType == EventType.placeOnGround) {
			return placeOnGround(state, hiddenWriteAccess);
		}

		Vector active = readVelocity(state, PropertyName.simobj_velocityActive);
		Vector passive = readVelocity(state, PropertyName.simobj_velocityPassive);

		if (eventType == EventType.activeMoveStop) {
			active = Vector.get0Vector();
			swimmingObjects.remove(state.getObject());
		}
		else if (eventType == EventType.selfSleep) {
			// sleeping means rest
			active = Vector.get0Vector();
			passive = Vector.get0Vector();
			swimmingObjects.remove(state.getObject());
		}
		else if (eventType.isSelfMove()) {
			// the own move SETS the active velocity: direction × the current velocity of the move action
			active = scaled(eventDirection(event), event.getMoveVelocity());
			if (eventType == EventType.selfMoveSwim) swimmingObjects.add(state.getObject());
			else swimmingObjects.remove(state.getObject());
		}
		else {
			// the causer is a candidate of its own move or blow as well; for a mover only selfMove changes the
			// velocity (user, 2026-11-19), a hitter does not push itself (P3, B5)
			if (isOwnEventSeenAsCandidate(eventType, event.getCauser() == state.getObject())) return POSITION_CALCULATOR_RETURNS_NO_CHANGE;

			// a push or a blow ADDS an impulse to the passive velocity
			Vector causerToCandidate = Vector.get0Vector();
			if (eventType.isEventToCandidates()) {
				Position candidatePosition = getObjectRequester().requestPosition(token, state.getProperty(token, PropertyName.simobj_position), this);
				if (isBeyondPositionChangeDistance(event, eventType, candidatePosition)) return POSITION_CALCULATOR_RETURNS_NO_CHANGE;
				causerToCandidate = directionFromEvent(event, candidatePosition);
			}

			Vector direction = eventDirection(event);
			float strength;
			if (eventType.isCandidatesMove()) {
				strength = bystanderPush(event.getMoveVelocity());
			}
			else if (eventType.isCandidatesBlow()) {
				// who is hit is pushed away from the hitter (B2), the view only chose the cone
				direction = awayFromCauser(causerToCandidate, direction);
				strength = blowImpulse(eventType, event.getStrength());
			}
			else {
				strength = event.getStrength();
			}
			passive = addImpulse(passive, direction, strength);
		}

		int result = writeVelocities(state, hiddenWriteAccess, active, passive);

		if (GlobalSwitches.OUTPUT_DEBUG_MOVE_DIRECTION) {
			System.out.println("MOVEDIR 3 velocity obj " + state.getObjectID() + " " + eventType
					+ " strength " + event.getStrength() + " velocity " + event.getMoveVelocity()
					+ " active " + active + " passive " + passive);
		}
		return result;
	}

	/**
	 * followCarrier: the carried object takes the position of its carrier plus its offset. The positions stay
	 * absolute (there are no relative positions yet); the offset keeps the place, e.g. z + 800 for a cap.
	 */
	private int followCarrier(StateSimulationObject state, HiddenSimulationObject hiddenWriteAccess) {
		SimulationObject carrier = state.getCarrier();
		if (!carrier.isSimulationObject()) return POSITION_CALCULATOR_RETURNS_NO_CHANGE;

		Position carrierPosition = carrier.getPosition(token);
		if (carrierPosition.checkIsObjectNothing()) return POSITION_CALCULATOR_RETURNS_NO_CHANGE;

		Position positionOriginal = getObjectRequester().requestPosition(token, state.getProperty(token, PropertyName.simobj_position), this);
		Position newPosition = new Position(PropertyName.simobj_position,
				followPosition(carrierPosition.getVector(token), state.getCarriedOffset()));

		int returnSetPosition = hiddenWriteAccess.setPosition(newPosition);
		if (returnSetPosition != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) return returnSetPosition;
		if (positionOriginal.checkIsObjectNothing()) Simulation.getInstance().changePosition(state.getObject());
		else updateObjectSearch(state.getObject(), positionOriginal, newPosition);
		// and what it carries itself (through the own write access, grant position)
		hiddenWriteAccess.letCarriedFollow();
		return returnSetPosition;
	}

	/**
	 * Ground concept H2 (Z2, E6): who is on the ground has the height of the ground as z. Who flies (an active
	 * velocity with a z part) keeps its z, and so does a position without ground or outside the cell (Q3, Q6).
	 *
	 * @return a new vector, the position itself is not changed
	 */
	static Vector onGround(Vector position, Vector activeVelocity, WorldGround ground) {
		Vector result = new Vector(position);
		if (activeVelocity.getZ() != 0) return result;
		double z = ground.groundZ(position.getX(), position.getY());
		if (!Double.isNaN(z)) result.setZ((float) z);
		return result;
	}

	/** The position of a carried object: carrier + offset. */
	static Vector followPosition(Vector carrierPosition, Vector offset) {
		Vector position = new Vector(carrierPosition);
		position.add(offset);
		// at the border of the world the offset could lead outside: then the carried is where the carrier is
		if (!Position.isInWorld(position.getX(), position.getY())) {
			position.setX(carrierPosition.getX());
			position.setY(carrierPosition.getY());
		}
		return position;
	}

	/**
	 * @return true if the event is ignored because the object is carried: everything except followCarrier
	 *         (a carried object has no own step, is not pushed and not hit away)
	 */
	static boolean isIgnoredWhileCarried(EventType eventType, boolean carried) {
		return carried && eventType != EventType.followCarrier;
	}

	/**
	 * The time step (positionStep): position += (active as the ground allows it + passive) × 1 s, then the passive
	 * velocity changes by slope and friction (or is damped). A step into the water or up or down more than 45° is
	 * blocked (ground concept H3c, E10): the position stays, the passive velocity becomes 0, the active one stays.
	 */
	private int stepPosition(StateSimulationObject state, HiddenSimulationObject hiddenWriteAccess) {
		Vector active = readVelocity(state, PropertyName.simobj_velocityActive);
		Vector passive = readVelocity(state, PropertyName.simobj_velocityPassive);
		Vector sum = sumOf(active, passive);
		WorldGround ground = Simulation.getInstance().getGround();

		if (sum.is000()) {
			movingObjects.remove(state.getObject());
			swimmingObjects.remove(state.getObject());
			return POSITION_CALCULATOR_RETURNS_NO_CHANGE;
		}
		boolean swimming = swimmingObjects.contains(state.getObject());

		Position positionOriginal = getObjectRequester().requestPosition(token, state.getProperty(token, PropertyName.simobj_position), this);
		if (positionOriginal.checkIsObjectNothing()) return POSITION_CALCULATOR_RETURNS_NO_CHANGE;

		Vector start = new Vector(positionOriginal.getVector(token));
		// the own velocity as material and slope at the start allow it (H3c, F1: the active velocity itself stays)
		Vector effectiveSum = sumOf(effectiveActive(active, start, ground, swimming), passive);
		Vector position = new Vector(start);
		position.add(scaled(effectiveSum, STEP_SECONDS));
		if (isStepBlocked(start, position, active, ground, swimming)) {
			if (GlobalSwitches.OUTPUT_DEBUG_MOVE_DIRECTION) {
				System.out.println(stepDiagnosis(state.getObjectID(), start, position, active, passive, Vector.get0Vector(), true, ground, swimming));
			}
			int resultBlocked = writeVelocities(state, hiddenWriteAccess, active, Vector.get0Vector());
			if (resultBlocked != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) return resultBlocked;
			return POSITION_CALCULATOR_RETURNS_NO_CHANGE;
		}
		// on the ground (ground concept H2, Z2): z is the height of the ground there, unless it flies
		position = onGround(position, active, ground);
		Position newPosition = new Position(PropertyName.simobj_position, position);

		int returnSetPosition = hiddenWriteAccess.setPosition(newPosition);
		if (returnSetPosition != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) return returnSetPosition;
		updateObjectSearch(state.getObject(), positionOriginal, newPosition);
		// what it carries goes with it (through the own write access, grant position)
		hiddenWriteAccess.letCarriedFollow();

		// the passive velocity for the next second: on the ground slope and friction of the material (H3b), else damped
		Vector nextPassive = passiveAfterStep(passive, active, position, ground);
		int result = writeVelocities(state, hiddenWriteAccess, active, nextPassive);

		if (GlobalSwitches.OUTPUT_DEBUG_MOVE_DIRECTION) {
			System.out.println(stepDiagnosis(state.getObjectID(), start, position, active, passive, nextPassive, false, ground, swimming));
		}
		if (result != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) return result;
		return POSITION_CALCULATOR_RETURNS_CHANGE;
	}

	/**
	 * The diagnosis line MOVEDIR 4 of a step (behind GlobalSwitches.OUTPUT_DEBUG_MOVE_DIRECTION; ground concept H3,
	 * 2026-12-03): the material at the start with its speed factor m, the rise in the walking direction with the Tobler
	 * factor s, the wished and the effective own speed, the passive speed before and after, where it is now and
	 * whether the step was blocked (and why). Speeds in mm/s (horizontal), positions in m.
	 */
	static String stepDiagnosis(int objectID, Vector start, Vector target, Vector active, Vector passive,
			Vector nextPassive, boolean blocked, WorldGround ground, boolean swimming) {
		int material = ground.materialAt(start.getX(), start.getY());
		boolean noGround = Double.isNaN(GroundPhysics.friction(material));
		String materialName = noGround ? "no-ground" : GroundMaterial.fromGteId(material).toString();
		double rise = GroundPhysics.riseAlong(ground.gradientAt(start.getX(), start.getY()), active.getX(), active.getY());
		Vector effective = effectiveActive(active, start, ground, swimming);
		Vector where = blocked ? start : target;

		StringBuilder line = new StringBuilder(String.format(Locale.ROOT,
				"MOVEDIR 4 step obj %d %s m %.2f rise %+.1f%% s %.2f want %.0f eff %.0f passive %.0f -> %.0f at (%.2f, %.2f, %.2f) m",
				objectID, materialName, GroundPhysics.speedFactor(material), rise * 100, GroundPhysics.slopeFactor(rise),
				horizontalSpeed(active), horizontalSpeed(effective), horizontalSpeed(passive), horizontalSpeed(nextPassive),
				where.getX() / 1000.0, where.getY() / 1000.0, where.getZ() / 1000.0));
		if (active.getZ() != 0) line.append(" flying");
		if (swimming) line.append(" swimming");
		if (blocked) {
			int to = ground.materialAt(target.getX(), target.getY());
			boolean intoWater = GroundPhysics.isWater(to) && !GroundPhysics.isWater(material);
			line.append(intoWater ? " BLOCKED water" : " BLOCKED steep");
		}
		return line.toString();
	}

	private static double horizontalSpeed(Vector velocity) {
		return Math.hypot(velocity.getX(), velocity.getY());
	}

	/**
	 * placeOnGround (ground concept H2b, Q5): z becomes the height of the ground, x and y stay; what the object
	 * carries follows. Nothing changes without ground, outside the cell, for one that flies, or if z is right already.
	 */
	private int placeOnGround(StateSimulationObject state, HiddenSimulationObject hiddenWriteAccess) {
		Position positionOriginal = getObjectRequester().requestPosition(token, state.getProperty(token, PropertyName.simobj_position), this);
		if (positionOriginal.checkIsObjectNothing()) return POSITION_CALCULATOR_RETURNS_NO_CHANGE;

		Vector position = new Vector(positionOriginal.getVector(token));
		Vector placed = onGround(position, readVelocity(state, PropertyName.simobj_velocityActive),
				Simulation.getInstance().getGround());
		if (placed.getZ() == position.getZ()) return POSITION_CALCULATOR_RETURNS_NO_CHANGE;

		Position newPosition = new Position(PropertyName.simobj_position, placed);
		int returnSetPosition = hiddenWriteAccess.setPosition(newPosition);
		if (returnSetPosition != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) return returnSetPosition;
		updateObjectSearch(state.getObject(), positionOriginal, newPosition);
		hiddenWriteAccess.letCarriedFollow();
		return POSITION_CALCULATOR_RETURNS_CHANGE;
	}

	/** Writes both velocities and keeps the list of moving objects up to date. */
	private int writeVelocities(StateSimulationObject state, HiddenSimulationObject hiddenWriteAccess, Vector active, Vector passive) {
		int returnActive = hiddenWriteAccess.setVelocityActive(asDirection(PropertyName.simobj_velocityActive, active));
		if (returnActive != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) return returnActive;
		int returnPassive = hiddenWriteAccess.setVelocityPassive(asDirection(PropertyName.simobj_velocityPassive, passive));
		if (returnPassive != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) return returnPassive;

		if (sumOf(active, passive).is000()) {
			movingObjects.remove(state.getObject());
			swimmingObjects.remove(state.getObject());
		}
		else movingObjects.add(state.getObject());

		return WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS;
	}

	/** @return the velocity in mm/s (unit direction × speed), the zero vector if there is none */
	private Vector readVelocity(StateSimulationObject state, PropertyName prop) {
		Direction direction = getObjectRequester().requestDirection(token, state.getProperty(token, prop), this);
		if (direction == null || direction.checkIsObjectNothing()) return Vector.get0Vector();
		Vector unit = direction.getVector(token);
		if (unit == null || unit.checkIsObjectNothing()) return Vector.get0Vector();
		return scaled(unit, direction.getPower());
	}

	/** @return the unit direction of the event, the zero vector if it has none */
	private Vector eventDirection(Event event) {
		Direction direction = getObjectRequester().requestDirection(token, event.getDirection(), this);
		if (direction == null || direction.checkIsObjectNothing()) return Vector.get0Vector();
		Vector vector = direction.getVector(token);
		if (vector == null || vector.checkIsObjectNothing()) return Vector.get0Vector();
		return unit(vector);
	}

	private static Direction asDirection(PropertyName prop, Vector velocity) {
		return new Direction(prop, unit(velocity), length(velocity));
	}

///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////////  vector arithmetic of the movement (testable)  ///////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	/** @return a new vector of length 1 in the same direction, the zero vector for the zero vector */
	static Vector unit(Vector v) {
		Vector work = new Vector(v);
		work.normalize();
		return new Vector(work.getX(), work.getY(), work.getZ());
	}

	static float length(Vector v) {
		return new Vector(v.getX(), v.getY(), v.getZ()).length();
	}

	static Vector scaled(Vector v, float factor) {
		return new Vector(v.getX() * factor, v.getY() * factor, v.getZ() * factor);
	}

	static Vector sumOf(Vector a, Vector b) {
		return new Vector(a.getX() + b.getX(), a.getY() + b.getY(), a.getZ() + b.getZ());
	}

	/**
	 * @return true for a candidatesMove or a candidates blow that reaches its own causer: it is ignored for
	 *         the velocity (the causer's move is already its selfMove, a hitter does not push itself);
	 *         bystanders and those hit are still pushed. Only here, the candidates search stays as it is.
	 */
	static boolean isOwnEventSeenAsCandidate(EventType eventType, boolean causerIsTheObject) {
		return causerIsTheObject && (eventType.isCandidatesMove() || eventType.isCandidatesBlow());
	}

	/** An impulse changes the passive velocity once: passive + unit direction × strength. */
	static Vector addImpulse(Vector passive, Vector direction, float strength) {
		return sumOf(passive, scaled(unit(direction), strength));
	}

	/** The impulse a bystander gets from a mover nearby: BYSTANDER_PUSH_SHARE × the velocity of the mover (N1). */
	static float bystanderPush(float moverVelocity) {
		return BYSTANDER_PUSH_SHARE * moverVelocity;
	}

	/**
	 * The own velocity as the ground allows it (ground concept H3c, F1, F2): active × m(material) × s(rise in the
	 * walking direction after Tobler), read where the step starts. Who flies (E6) keeps it; without ground and
	 * outside the cell both factors are 1.
	 */
	static Vector effectiveActive(Vector active, Vector start, WorldGround ground) {
		return effectiveActive(active, start, ground, false);
	}

	/**
	 * As {@link #effectiveActive(Vector, Vector, WorldGround)}; a swimmer in the water (animal plan A3b) keeps its own
	 * velocity: the swim already has its own base speed, wading and Tobler are for feet on the ground. On land the
	 * swimmer is slowed like everybody.
	 */
	static Vector effectiveActive(Vector active, Vector start, WorldGround ground, boolean swimming) {
		if (active.getZ() != 0) return active;
		int material = ground.materialAt(start.getX(), start.getY());
		if (swimming && GroundPhysics.isWater(material)) return active;
		double rise = GroundPhysics.riseAlong(ground.gradientAt(start.getX(), start.getY()), active.getX(), active.getY());
		return scaled(active, (float) (GroundPhysics.speedFactor(material) * GroundPhysics.slopeFactor(rise)));
	}

	/**
	 * Whether the step from start to target is blocked (H3c, F2, F5, E11): from land into the water, or more than 45°
	 * up or down in the direction of the step (rise read at the start). Who flies is not blocked by that; without
	 * ground nothing is blocked. A step out of the world is always blocked (2026-12-27).
	 */
	static boolean isStepBlocked(Vector start, Vector target, Vector active, WorldGround ground) {
		return isStepBlocked(start, target, active, ground, false);
	}

	/**
	 * As {@link #isStepBlocked(Vector, Vector, Vector, WorldGround)}; a swimmer may step from land into the water
	 * (animal plan A3b, 2026-12-21). More than 45° stays blocked for it as well.
	 */
	static boolean isStepBlocked(Vector start, Vector target, Vector active, WorldGround ground, boolean swimming) {
		if (!Position.isInWorld(target.getX(), target.getY())) return true;
		if (active.getZ() != 0) return false;
		int from = ground.materialAt(start.getX(), start.getY());
		int to = ground.materialAt(target.getX(), target.getY());
		double rise = GroundPhysics.riseAlong(ground.gradientAt(start.getX(), start.getY()),
				target.getX() - start.getX(), target.getY() - start.getY());
		return !GroundPhysics.isPassable(from, to, rise, swimming);
	}

	/**
	 * The passive velocity after a step (ground concept H3b, section 10.7, F3): where the object now stands on the
	 * ground, the slope pulls it downhill and the friction μ of the material slows it ({@link #slidAndRubbed}).
	 * Who flies (an active velocity with a z part, E6), and where there is no ground (no material, Q6), keeps the
	 * old damping ({@link #damped}).
	 *
	 * @param position where the object stands after the step
	 */
	static Vector passiveAfterStep(Vector passive, Vector active, Vector position, WorldGround ground) {
		if (active.getZ() != 0) return damped(passive);
		double mu = GroundPhysics.friction(ground.materialAt(position.getX(), position.getY()));
		if (Double.isNaN(mu)) return damped(passive);
		return slidAndRubbed(passive, ground.gradientAt(position.getX(), position.getY()), mu);
	}

	/**
	 * One second of gravity and friction on the ground (H3, H6 in one rule): the slope adds g × sin θ downhill, then
	 * the friction takes μ × g × cos θ off the speed, at most down to 0. Flatter than atan μ the friction takes all of
	 * the pull, nothing slides; steeper, the rest stays and the object slides downhill. Below MIN_SPEED it is rest.
	 *
	 * @param gradient rise to the east and to the north (m/m), null counts as flat
	 * @param mu       friction of the material
	 */
	static Vector slidAndRubbed(Vector passive, double[] gradient, double mu) {
		double rise = gradient == null ? 0 : Math.hypot(gradient[0], gradient[1]);
		double inclination = Math.atan(rise);

		Vector result = new Vector(passive);
		if (rise > 0) {
			// downhill is against the gradient
			float pull = (float) (GroundPhysics.G_EARTH * Math.sin(inclination) * STEP_SECONDS);
			Vector downhill = new Vector((float) (-gradient[0] / rise), (float) (-gradient[1] / rise), 0);
			result = sumOf(result, scaled(downhill, pull));
		}

		float speed = length(result);
		float rubbedOff = (float) (mu * GroundPhysics.G_EARTH * Math.cos(inclination) * STEP_SECONDS);
		float remaining = speed - rubbedOff;
		if (remaining < MIN_SPEED) return Vector.get0Vector();
		return scaled(result, remaining / speed);
	}

	/** Friction per second without ground: the passive velocity × FRICTION_PER_SECOND, below MIN_SPEED it is rest. */
	static Vector damped(Vector passive) {
		Vector result = scaled(passive, FRICTION_PER_SECOND);
		if (length(result) < MIN_SPEED) return Vector.get0Vector();
		return result;
	}

}
