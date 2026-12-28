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
package org.socialworld.actions.move;


import org.socialworld.GlobalSwitches;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.Event;
import org.socialworld.core.EventToCandidates;
import org.socialworld.core.EventToCauser;
import org.socialworld.core.EventToPercipient;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.objects.Animal;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.concrete.animals.IFlying;
import org.socialworld.objects.concrete.animals.IRunning;
import org.socialworld.objects.concrete.animals.ISwimming;

/**
 * @author Mathias Sikos
 *
 * The class ActionMove is derived from the abstract class AbstractAction.
 * All action objects that describe movement (i.e. a change of position) belong to this class.
 * To describe the movement, the class has the additional properties
 *   number of time units for continuing the movement,
 *   the flag whether this is the first step,
 *   the path along which the movement is made,
 *   the position at which the movement ends,
 *   the overall direction of the movement and
 *   the direction of a section.
 * The execution of the action is handled in the class Move,
 * an object of which is stored as a property of the class ActionMove.
 *
 * The class ActionMove is used to manage the action.
 * The corresponding class Move is used to let the action take effect,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform() the path, the directions and the other properties
 *    are stored in the instance variables.
 *  If this is the first step, the execution object of the class Move is created;
 *  otherwise it already exists.
 *  Finally the event for the action is created, with the execution object as its argument.
 *  The event is registered with the event management (EventMaster).
 *
 *  When a path is completed, the knowledge about it is stored/updated with the actor.
 *
 *  A move knows where to go in one of three ways (2026-12-27):
 *   the end of a journey: along a path from the PathFinder, in stages over known points; the path is remembered,
 *   the goal, the place of something in sight: straight there, without PathFinder, nothing is remembered,
 *   only a direction.
 *
 *  The name of the event (EventType)
 *   is determined depending on the action mode (ActionMode).
 *
 *  An action of the class ActionMove is
 *  a) the movement towards a target position (direction derived)
 *  or
 *  b) the movement along a given direction
 *
 *
 */
public class ActionMove extends AbstractAction {
	
	private Move move;
	private boolean firstStep = true;
	private boolean firstPerforming = true;
	
	private Path path = Path.getObjectNothing();
	// no initializer (2026-12-25): the constructor of AbstractAction sets it through setFurtherProperties, and an
	// initializer would run after that and overwrite it; the default comes in setDefaults, after super(...)
	private Position end;
	/** the place of something in sight, for going straight there; no journey */
	private Position goal;
	
	private Vector direction;
	
	private Vector directionForSection;
	
	// movement concept G2 (2026-11-19): the move action keeps its velocity itself (mm/s) and gives
	// a new Move with the current velocity to every event; v = v + a × Δt from event to event.
	// Numbers V2/V3 (2026-11-20): the start velocity is the base speed of the mode times a tempo factor
	// intensity / 100, limited to 0.5..1.5 so that the modes stay apart; no acceleration for now.
	static final float NORMAL_INTENSITY = 100.0f;
	static final float MIN_TEMPO_FACTOR = 0.5f;
	static final float MAX_TEMPO_FACTOR = 1.5f;
	private float velocity = 0.0f;
	private float acceleration = 0.0f;
	
	private static AccessTokenActionMove token = AccessTokenActionMove.getValid();
	
	public ActionMove(ValueArrayList actionProperties) {
		super(actionProperties);
		setDefaults();
	}


	public ActionMove(ActionMove original) {
		super(original);
		setDefaults();
	}

	/** the defaults of the fields that setFurtherProperties left empty (see the note at the fields) */
	private void setDefaults() {
		if (this.end == null) this.end = Position.getObjectNothing();
		if (this.goal == null) this.goal = Position.getObjectNothing();
	}


	protected void setFurtherProperties(ValueArrayList actionProperties) {

		Value value;
		
		Position endPosition;
		Vector direction;

		value =  actionProperties.getValue(furtherPropertyNames[0]);
		if (value.isValid()) {
			Vector vectorEndposition = 	getObjectRequester().requestVector(token, value, this);
			endPosition = new Position(PropertyName.action_position, vectorEndposition);
			this.setEnd(endPosition);
		}

		value =  actionProperties.getValue(furtherPropertyNames[1]);
		if (value.isValid()) {
			direction = getObjectRequester().requestVector(token, value, this);
			this.setDirection(direction);
		}
		
		// not in the list of the names for the rules: only the steps of a routine give it (RoutineStepAction)
		value = actionProperties.getValue(Value.VALUE_BY_NAME_ACTION_MOVE_GOALPOSITION);
		if (value.isValid()) {
			this.goal = new Position(PropertyName.action_position, getObjectRequester().requestVector(token, value, this));
		}
	}
	
	protected void setFurtherProperties(AbstractAction original) {
		setEnd(((ActionMove) original).getEnd());
		this.goal = ((ActionMove) original).goal;
		setDirection(((ActionMove) original).getDirection());
	}
	
	public  void perform() {
		
		if (!this.actor.isSimulationObject()) return;

		// an actor without the ability for the mode cannot carry out the move: abort, no events (animal plan A2, 2026-12-21)
		if (firstPerforming && !canMoveInMode(this.actor, this.mode)) {
			abort();
			return;
		}

		firstStep = firstPerforming;
		
		if (hasGoal()) {
			// straight to something in sight: look anew before every event where it lies
			Vector way = actor.getPosition(token).getDirectionTo(this.goal);
			if (Path.isReached(way, isFlight())) {
				this.firstPerforming = false;
				setDone();
				return;
			}
			this.directionForSection = directionOnTheWay(way, isFlight());
		}
		else if (hasEnd()) {
			// a journey to an end (routines S2.4, 2026-12-27): look anew before every event where the next point is
			Position here = actor.getPosition(token);
			if (firstStep) this.path = findWay(this.end);
			if (path.isObjectNothing()) {
				abort();
				return;
			}
			path.completeSection(here, isFlight());
			if (path.isCompleted()) {
				arrive();
				return;
			}
			this.directionForSection = directionOnTheWay(here.getDirectionTo(path.getNextPoint()), isFlight());
		}
		else if (firstStep) this.directionForSection = new Vector(this.direction);
		
		// from the second event on the velocity changes by the acceleration over the event interval
		if (this.firstStep) this.velocity = startVelocity(mode, this.intensity);
		else 				this.velocity = nextVelocity(this.velocity, this.acceleration, mode.getEventIntervalSeconds());
		
		// a new Move for every event: a Move is evaluated only once, so each event needs its own
		this.move = new Move(this);
		
		if (GlobalSwitches.OUTPUT_DEBUG_MOVE_DIRECTION) {
			System.out.println("MOVEDIR 2 perform obj " + actor.getObjectID() + " mode " + mode
					+ " direction " + (direction == null ? "null" : direction.toString())
					+ " section " + (directionForSection == null ? "null" : directionForSection.toString())
					+ " first " + firstStep);
		}
		this.firstPerforming = false;
		
		Event event;
		EventType eventType;
		
		eventType = getEventToCauserType(mode);
		if (eventType != EventType.nothing) {
			event = new EventToCauser( eventType,    actor /* as causer*/,  ActualTime.asTime(),
						actor.getPosition(token),  move /* as performer */);	
			addEvent(event);
		}
		
		eventType = getEventToCandidatesType(mode);
		if (eventType != EventType.nothing) {
			event = new EventToCandidates( eventType,    actor /* as causer*/,  ActualTime.asTime(),
						actor.getPosition(token),  move /* as performer */);	
			addEvent(event);
		}

		// seeing someone move (concept EID 7.2): the percipients in reach who look that way
		eventType = getEventToPercipientType(mode);
		if (eventType != EventType.nothing) {
			event = new EventToPercipient( eventType.getIndex(),    actor /* as causer*/,  ActualTime.asTime(),
						actor.getPosition(token),  move /* as performer */);	
			addEvent(event);
		}

	}

	/**
	 * Whether the object has the ability for the move mode: walk, run, sneak and jump need IRunning (legs),
	 * swim needs ISwimming, fly needs IFlying. Other modes are not moves and are not checked here.
	 */
	static boolean canMoveInMode(Object actor, ActionMode mode) {
		switch (mode) {
		case walk:
		case run:
		case sneak:
		case jump:
			return actor instanceof IRunning;
		case swim:
			return actor instanceof ISwimming;
		case fly:
			return actor instanceof IFlying;
		default:
			return true;
		}
	}

	private EventType getEventToCauserType(ActionMode mode) {
		switch (mode) {
		case walk:
			return EventType.selfMoveWalk;
		case run:
			return EventType.selfMoveRun;
		case sneak:
			return EventType.selfMoveSneak;
		case jump:
			return EventType.selfMoveJump;
		case swim:
			return EventType.selfMoveSwim;
		case fly: 
			return EventType.selfMoveFly;
		default:
			return EventType.nothing;
		}
	}
	
	private EventType getEventToPercipientType(ActionMode mode) {
		switch (mode) {
		case walk:
			return EventType.percipientMoveWalk;
		case run:
			return EventType.percipientMoveRun;
		case sneak:
			return EventType.percipientMoveSneak;
		case jump:
			return EventType.percipientMoveJump;
		case swim:
			return EventType.percipientMoveSwim;
		case fly: 
			return EventType.percipientMoveFly;
		default:
			return EventType.nothing;
		}
	}

	private EventType getEventToCandidatesType(ActionMode mode) {
		switch (mode) {
		case walk:
			return EventType.candidatesMoveWalk;
		case run:
			return EventType.candidatesMoveRun;
		case sneak:
			return EventType.candidatesMoveSneak;
		case jump:
			return EventType.candidatesMoveJump;
		case swim:
			return EventType.candidatesMoveSwim;
		case fly: 
			return EventType.candidatesMoveFly;
		default:
			return EventType.nothing;
		}
	}
	
	
	private boolean hasEnd() {
		return end != null && !end.isObjectNothing();
	}

	private boolean hasGoal() {
		return goal != null && !goal.isObjectNothing();
	}

	private boolean isFlight() {
		return mode == ActionMode.fly;
	}

	/** the end of the journey is reached: the move is done without a further event, the way goes into the knowledge */
	private void arrive() {
		this.firstPerforming = false;
		if (path.hasRefToKnownPaths()) path.incrementUsageCounter(1);
		else ((HiddenAnimal) getHiddenWriteAccessToActor(this)).addPath(path);
		setDone();
	}

	/**
	 * The way to the next point as direction of the move. On the ground without height (finding N4, 2026-12-27): a
	 * velocity with a z part counts as flying (PositionCalculator.onGround), the height comes from the ground.
	 */
	static Vector directionOnTheWay(Vector way, boolean flight) {
		return flight ? new Vector(way) : new Vector(way.getX(), way.getY(), 0);
	}

	/** the velocity for a point that far away: not farther than up to it until the next event */
	static float velocityUpTo(float velocity, float distance, int seconds) {
		return seconds > 0 ? Math.min(velocity, distance / seconds) : velocity;
	}

	/**
	 * Slowing down before the goal (2026-12-28): at most half of the way that is left until the next event. Even a step
	 * that is done twice ends at the goal and not behind it.
	 */
	static float brakedVelocity(float velocity, float distance, int seconds) {
		return velocityUpTo(velocity, distance / 2, seconds);
	}

	/** the path of a journey, over known points if the actor knows some */
	Path findWay(Position end) {
		return ((Animal) actor).findPath(end);
	}
	
	
	/**
	}
	 * @return the direction
	 */
	public Vector getDirection() {
		return this.direction;
	}

	/**
	 * @param direction
	 *            the direction to set
	 */
	public void setDirection(final Vector direction) {
		this.direction = direction;
	}


	/**
	 * @return the end
	 */
	public Position getEnd() {
		return end;
	}

	/**
	 * @param end the end to set
	 */
	public void setEnd(Position end) {
		this.end = end;
	}

	/** @return the place of something in sight the move goes straight to, object nothing if there is none */
	public Position getGoal() {
		return goal;
	}

	public boolean isFirstStep() {
		return this.firstStep;
	}
	
	/** start velocity = base speed of the mode × intensity / 100, the factor limited to 0.5..1.5 (numbers V2) */
	static float startVelocity(ActionMode mode, float intensity) {
		float factor = Float.isNaN(intensity) ? 1.0f : intensity / NORMAL_INTENSITY;
		factor = Math.max(MIN_TEMPO_FACTOR, Math.min(MAX_TEMPO_FACTOR, factor));
		return mode.getBaseSpeed() * factor;
	}

	/** v = v + a × Δt (movement concept G2) */
	static float nextVelocity(float velocity, float acceleration, float seconds) {
		return velocity + acceleration * seconds;
	}

	float getVelocity() {
		if (hasGoal() || (hasEnd() && path.isOnLastSection()))
			return brakedVelocity(this.velocity, getSectionLength(), mode.getEventIntervalSeconds());
		if (hasEnd()) return velocityUpTo(this.velocity, getSectionLength(), mode.getEventIntervalSeconds());
		return this.velocity;
	}

	float getAcceleration() {
		return this.acceleration;
	}

	float getSectionLength() {
		return this.directionForSection.length();
	}

	private Value getSectionDirectionAsValue(String valueName) {
		return new Value(Type.vector, valueName, new Vector(this.directionForSection));
	}
	
	private Value getVelocityAsValue(String valueName) {
		return new Value(Type.floatingpoint, valueName, this.move.getVelocity());
	}

	private Value getAccelerationAsValue(String valueName) {
		return new Value(Type.floatingpoint, valueName, this.move.getAcceleration());
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IEventParam paramObject) {
	
		super.requestPropertyList(paramObject);
		
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getSectionDirectionAsValue(Value.VALUE_BY_NAME_ACTION_DIRECTION));
		propertiesAsValueList.add(getVelocityAsValue(Value.VALUE_BY_NAME_ACTION_MOVE_VELOCITY));
		propertiesAsValueList.add(getAccelerationAsValue(Value.VALUE_BY_NAME_ACTION_MOVE_ACCELERATION));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}
	
	
}
