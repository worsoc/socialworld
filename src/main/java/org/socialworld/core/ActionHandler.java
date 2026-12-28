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
package org.socialworld.core;


import org.socialworld.objects.Animal;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import java.lang.Math;

import org.socialworld.objects.SimulationObject;
import org.socialworld.actions.move.ActionMove;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Position;
import org.socialworld.SocialWorld;
import org.socialworld.GlobalSwitches;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.actions.ActionNothing;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.calculation.application.InventoryQuestions;
import org.socialworld.actions.routine.ActionChain;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.actions.routine.ChainRole;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.RoutineOrder;

/**
 * Manages the actions of an {@link SimulationObject}.
 * 
 * @author Mathias Sikos (MatWorsoc)
 */
public class ActionHandler  {

	public static final int ACTIONHANDLER_RETURN_ACTIONDONE = 0;
	public static final int ACTIONHANDLER_RETURN_ACTIONINTERRUPTED = 1;
	public static final int ACTIONHANDLER_RETURN_ACTIONISGOINGON = 2;
	public static final int ACTIONHANDLER_RETURN_ACTIONYETEXECUTED = 3;
	public static final int ACTIONHANDLER_RETURN_NOACTION = -1;

	// must be in byte range
	// because there is used a byte variable for index
	public static final byte MAX_ACTION_WAIT_SECONDS = 60;
	
	/**
	 * the simulation object whose actions are managed
	 */
	private SimulationObject object;

	/**
	 * the list where all object's actions are inserted (ordered by action's
	 * time and priority)
	 */
	private List<AbstractAction> actionList;

	/**
	 * the action that actually is handled (executed).
	 */
	private AbstractAction actualAction;

	/**
	 * the action that has been executed at last.
	 * needed for decision whether 2 (or more) actions belong together (linked actions) 
	 */
	private AbstractAction lastExecutedAction;
	// the action that interrupted the running one: it may still start in that second, once (2026-12-26, replaces
	// AbstractAction.linkedAction, which only served this and let the handler spin in the continue list)
	private AbstractAction startAllowedAfterInterrupt;
	// every change of the action list goes under this lock (2026-12-26): the ActionCreator thread inserts, the
	// ActionMaster thread removes; between finding the place and inserting, a removal made the place invalid
	// (IndexOutOfBoundsException, the ActionCreator thread died). Reading needs no lock, the list reads a snapshot.
	private final Object listLock = new Object();
	// the return code of sameSecondGate that lets doActualAction go on
	static final int GO_ON = Integer.MIN_VALUE;	// none of the ACTIONHANDLER_RETURN_ codes

	/**
	 * the second of the actual minute.
	 *  it is used for decision whether this action handler has yet executed an action within the actual time step
	 */
	private byte secondOfTheActualMinute = MAX_ACTION_WAIT_SECONDS;
	
	private int secondsTillNextCalculation = 0;
	/**
	 * true if the next calculation of the actual action only finishes it, without perform() (see ActionEventTiming)
	 */
	private boolean finishingOnly = false;
	private int secondsSinceLastCalculation = 0;
	
	/**
	 * the latest time (in milliseconds) when the actual action's execution should start (later it would become invalid)
	 * 
	 */
	private long latestExecutionTime;
	// the diagnosis "none gap" (2026-12-26): when doActualAction was called last, and the gap of the running call
	private volatile long lastCalledMillis = -1;
	private long gapOfThisCall = -1;

	/**
	 * the running action that is to be ended from outside at the next calculation, null if none.
	 * It is set by another thread, so it is volatile.
	 */
	private volatile AbstractAction actionToStop;
	
	/**
	 * the order of a routine that waits to be begun, null if none (routines stage 2, S2.2, 2026-12-27): a place of its
	 * own, not in the action list. Written by the ActionCreator thread, taken by the ActionMaster thread.
	 */
	private final AtomicReference<RoutineOrder> waitingRoutine = new AtomicReference<RoutineOrder>();

	/** carries out the routines, null for what is no animal (routines stage 2, S2.3, 2026-12-27) */
	private final RoutineRunner routineRunner;
	private final RoutineSteps routineSteps = new RoutineSteps();
	/** the second in which the runner was called last: once a second is enough */
	private byte secondOfRoutine = -1;

	protected boolean removeFromActionMasterContinueIterator = false;

	
	public ActionHandler(final SimulationObject simulationObject) {
		this.actualAction = null;
		// written by the ActionCreator thread (insertAction), read and changed by the ActionMaster thread; since more
		// than one action can be in the list (routines stage 1, 2026-12-25) a copy-on-write list keeps both safe
		this.actionList = new CopyOnWriteArrayList<AbstractAction>();
		this.object = simulationObject;
		this.routineRunner = simulationObject instanceof Animal ? new RoutineRunner(this.routineSteps) : null;
		
		// the new created action handler is added to the action master
		ActionMaster.getInstance().addActionHandler(this);
	}




	/**
	 * Whether the end of this action eats up what is in the mouth: a meal that is done, not one that is only
	 * interrupted and not one that was aborted because there was nothing eatable in the mouth (2026-12-16).
	 */
	static boolean eatsUp(AbstractAction action) {
		return action.isDone() && !action.isAborted() && action.getMode() == ActionMode.eat;
	}

	/**
	 * Whether a new action interrupts this one: it still has time left and is not done (2026-12-21). An aborted or
	 * stopped action keeps its remaining time; before, it was taken for running, performed once more and marked as
	 * interrupted (seen with the animals: "ABORT", "interrupt", "ABORT" in one second).
	 */
	static boolean canBeInterrupted(AbstractAction action) {
		return action.getRemainedDuration() > 0 && !action.isDone();
	}

	/**
	 * A move that ends or pauses in this calculation is not performed once more (run of 2026-12-28): its event would wait
	 * in the queue of the EventMaster, while the stop goes straight to the PositionCalculator. If the stop came first, the
	 * late event set the velocity again and nobody stopped it any more: an ostrich went straight on for 3.4 km, also while
	 * eating. An interrupted move goes on later as before: when it is continued it has time left and is performed at once.
	 *
	 * @param passed    ms since the last calculation
	 * @param cutShort  whether it is interrupted, or stopped from outside
	 */
	static boolean isMoveOver(AbstractAction action, int passed, boolean cutShort) {
		return action.getType() == ActionType.move && (cutShort || action.getRemainedDuration() <= passed);
	}

	/**
	 * The method gets the first action element from action list and lets the according
	 * object execute the action.
	 * 
	 * @param secondOfTheActualMinute
	 * 
	 * @return int (code for execution state)
	 */
	public int doActualAction(byte actualSecond ) {
		AbstractAction action;
		boolean interrupt = false;
		
		// routines stage 1, S1.3 (2026-12-25): the first action whose start has come, not simply the first of the list
		long nowMillis = ActualTime.inMilliseconds();
		this.gapOfThisCall = this.lastCalledMillis < 0 ? -1 : nowMillis - this.lastCalledMillis;
		this.lastCalledMillis = nowMillis;
		runRoutine(actualSecond, nowMillis);
		action = chooseAction(nowMillis);
		if (action == null) return ACTIONHANDLER_RETURN_NOACTION;

		// one start per second and handler; only the action that has just interrupted the running one may still start
		// in this second, once
		if (actualSecond == this.secondOfTheActualMinute) {
			int gate = sameSecondGate(this.lastExecutedAction, this.startAllowedAfterInterrupt, action);
			if (gate != GO_ON) return gate;
			this.startAllowedAfterInterrupt = null;	// once
		}
		else {
			this.startAllowedAfterInterrupt = null;
			if ((action != this.actualAction) && (this.actualAction != null)) {
				if (canBeInterrupted(this.actualAction)) {
					interrupt = true;
				}
				else
					reset();
			}
		}
			
			
		int secondsPast;
		if (this.secondOfTheActualMinute == MAX_ACTION_WAIT_SECONDS) 
			secondsPast = 0;
		else if (actualSecond < this.secondOfTheActualMinute) {
			// we assume: there never are more than 60 seconds, till we reach a call to doActualAction()
			// that's why a new minute is if actual second is less than this.secondOfTheActualMinute
			secondsPast = MAX_ACTION_WAIT_SECONDS - this.secondOfTheActualMinute + actualSecond;
		}
		else
			secondsPast = actualSecond - this.secondOfTheActualMinute;
		
		if (!interrupt) {
			if (action.isInterrupted()) {
				ActionListCounts.continued();
				if (GlobalSwitches.OUTPUT_DEBUG_ACTION_LIST)
					System.out.println("ActionHandler.doActualAction(): continue after interrupt "  + action.toString());
				action.continueAfterInterrupt();
			}
			this.actualAction = action;
		}
		
		secondsTillNextCalculation = secondsTillNextCalculation - secondsPast;
		secondsSinceLastCalculation = secondsSinceLastCalculation + secondsPast;
		this.secondOfTheActualMinute = actualSecond;

		// a stop request only applies to the action that was running when it was made
		AbstractAction toStop = this.actionToStop;
		boolean stop = (toStop != null && toStop == this.actualAction && !toStop.isDone());
		if (toStop != null && !stop) this.actionToStop = null;

		if (secondsTillNextCalculation <= 0 || interrupt || stop) {
			
			if (finishingOnly && !interrupt && !stop) {
				// A4 of the EID concept (2026-11-16): the last calculation of an action only lets its
				// remaining time pass and does NOT call perform() any more. Before, every action ended
				// with one more perform() and so with one more event (e.g. one more step of a move,
				// one more selfSleep). If something looks odd at the end of actions, look here first.
				this.actualAction.lowerRemainedDuration(1000 * secondsSinceLastCalculation);
			}
			else if (isMoveOver(this.actualAction, 1000 * secondsSinceLastCalculation, interrupt || stop)) {
				this.actualAction.lowerRemainedDuration(1000 * secondsSinceLastCalculation);
			}
			else {
				this.object.doAction(this.actualAction, 1000 * secondsSinceLastCalculation, this);
				// after doAction: it lowers the remaining time, the display gets the new value
				SocialWorld.startAction(object.getObjectID(), this.actualAction);
			}
			
			secondsSinceLastCalculation = 0;
			finishingOnly = false;

			// stopped from outside: the last calculation has been done, now the action ends like a finished one
			if (stop) {
				this.actualAction.setDone();
				this.actionToStop = null;
			}
			
			// if the actual action is executed completely or interrupted
			// then assign it to the last executed action member
			// and remove it from the list
			if (this.actualAction.isDone() || interrupt) {
				SocialWorld.stopAction(object.getObjectID(), this.actualAction.isAborted());
				if (GlobalSwitches.OUTPUT_DEBUG_ACTION_ABORT && this.actualAction.isAborted()) {
					System.out.println("ABORT " + object.getObjectID() + " " + this.actualAction.getMode() + " second " + actualSecond);
				}
				// the own move ends: the active velocity becomes 0 (movement concept G4)
				if (this.actualAction.getType() == ActionType.move) object.stopActiveMove(this);
				// a meal that is over (not one that is only interrupted) eats up what is in the mouth (inventory concept V6)
				if (eatsUp(this.actualAction) && object instanceof Animal) {
					((Animal) object).eatUp(this);
				}
				this.lastExecutedAction = this.actualAction;
				secondsTillNextCalculation = 0;
				if (interrupt && !stop) {
					ActionListCounts.interrupt();
					if (GlobalSwitches.OUTPUT_DEBUG_ACTION_LIST)
						System.out.println("ActionHandler.doActualAction(): interrupt " + this.actualAction.getActor().toString() + " " + action.toString());
					allowOneStartAfterInterrupt(action);
					if (this.actualAction.isInterruptable()) {
						this.actualAction.interrupt();
					}
					else {
						synchronized (this.listLock) {
							this.actionList.remove(this.actualAction);
						}
					}
					return ACTIONHANDLER_RETURN_ACTIONINTERRUPTED;
				}
				else {
					synchronized (this.listLock) {
						this.actionList.remove(this.actualAction);
					}
					return ACTIONHANDLER_RETURN_ACTIONDONE;
				}
			}
			else {
				long remained = this.actualAction.getRemainedDuration();
				secondsTillNextCalculation = ActionEventTiming.secondsTillNextCalculation(this.actualAction.getMode(), remained);
				finishingOnly = ActionEventTiming.isFinishingOnly(this.actualAction.getMode(), remained);
				return ACTIONHANDLER_RETURN_ACTIONISGOINGON;
			}
		}
		else	
			return ACTIONHANDLER_RETURN_ACTIONISGOINGON;

	}

	
	/**
	 * The method resets the state of the action handler.
	 * the property secondOfTheActualMinute is set to MAX_ACTION_WAIT_SECONDS
	 */
	public void reset() {
		// this value for second is never reached because the real maximum is one less
		secondOfTheActualMinute = MAX_ACTION_WAIT_SECONDS;
	}

	/**
	 * Tells whether an action has been started and is not done yet, also an interrupted one
	 * that waits to be continued. Actions in the list that have not been started do not count.
	 *
	 * @return true while the object performs an action
	 */
	public boolean isActionRunning() {
		AbstractAction action = this.actualAction;
		return action != null && !action.isDone();
	}

	/**
	 * Asks to end the running action. The action handler does it in its own thread, at its next
	 * second: one last calculation as for an interruption, then the action is done and leaves the list.
	 * If the action ends on its own before, the request lapses and does not touch the next action.
	 *
	 * @return false if no action is running
	 */
	/**
	 * @return the mode of the running action (started and not done), null if none runs
	 */
	public ActionMode getRunningActionMode() {
		AbstractAction action = this.actualAction;
		if (action == null || action.isDone()) return null;
		return action.getMode();
	}

	/**
	 * @return true if the running action is a move (2026-12-26, for the development aid DEV_FOOD_NEAR_ANIMALS)
	 */
	public boolean isMoving() {
		AbstractAction action = this.actualAction;
		return action != null && !action.isDone() && action.getType() == ActionType.move;
	}

	/**
	 * @return true if the running action is sleep (routines stage 1, F3, 2026-12-25)
	 */
	public boolean isAsleep() {
		return getRunningActionMode() == ActionMode.sleep;
	}

	public boolean requestStop() {
		AbstractAction action = this.actualAction;
		if (action == null || action.isDone()) return false;
		this.actionToStop = action;
		return true;
	}

	/**
	 * The method adds an action element to the action list of a simulation object. It goes through the list from
	 * the front and puts the new action before the first listed one it ranks before (see goesBefore). If it lands
	 * at the front, the handler reports itself to the action master.
	 *
	 * Routines stage 1, step S1.2 (2026-12-25): before, a dangling else let a less important new action go before
	 * a more important listed one (walk 55 before flee 80), and an action put into an empty list counted as index 1
	 * and did not report itself.
	 *
	 * @param newAction
	 */
	public void insertAction(final AbstractAction newAction) {
		if (newAction == null ) return;
		if (newAction.isToBeIgnored() ) return;

		int index;
		synchronized (this.listLock) {
			index = insertAtItsPlace(newAction);
		}
		reportIfFirst(newAction, index);
	}

	/** finds the place and inserts; only under listLock */
	private int insertAtItsPlace(final AbstractAction newAction) {
		int index = 0;
		while (index < this.actionList.size()) {
			AbstractAction listedAction = this.actionList.get(index);
			if (goesBefore(newAction, listedAction, isStarted(listedAction))) break;
			index++;
		}
		this.actionList.add(index, newAction);
		ActionListCounts.inserted();
		return index;
	}

	/** outside the lock: the new action is rated best (to be executed first), the handler reports itself */
	private void reportIfFirst(final AbstractAction newAction, int index) {
		if (index == 0) {
			latestExecutionTime = newAction.getMaxStartMillis();
			ActionListCounts.reported();
			ActionMaster.getInstance().reportBetterAction(this, latestExecutionTime, newAction.getPriority());
		}
	}

	/**
	 * The action to execute now (routines stage 1, S1.3, finding 2, 2026-12-25): the first of the list whose earliest
	 * start has come, or that has been started (the running one, or an interrupted one going on). Before, the first
	 * of the list ran at once, also an action planned for later.
	 * On the way it takes out every action that has never been started and whose latest start has passed (F2): it
	 * missed its start window. An interrupted action never expires.
	 *
	 * @return the action, or null if none may start now
	 */
	/** @return what keeps the expiring action from starting: the action chosen before it, else the running one, else "none" */
	private String blocker(AbstractAction chosenBefore) {
		if (chosenBefore != null) return typeAndMode(chosenBefore);
		AbstractAction running = this.actualAction;
		if (running != null && !running.isDone()) return typeAndMode(running);
		return "none";
	}

	private static String typeAndMode(AbstractAction action) {
		return action.getType() + "." + action.getMode();
	}

	AbstractAction chooseAction(long nowInMilliseconds) {
		AbstractAction chosen = null;
		for (AbstractAction listed : this.actionList) {
			if (listed == null) continue;
			boolean started = isStarted(listed);
			if (!started && listed.getMaxStartMillis() < nowInMilliseconds) {
				synchronized (this.listLock) {
					this.actionList.remove(listed);
				}
				expiredCount++;
				ActionListCounts.expired(typeAndMode(listed), blocker(chosen), this.gapOfThisCall);
				continue;
			}
			if (chosen == null && (started || listed.getMinStartMillis() <= nowInMilliseconds)) chosen = listed;
		}
		return chosen;
	}

	/** how many actions of this handler missed their start window (the minute line ACTIONS counts them for all) */
	private int expiredCount = 0;

	int getExpiredCount() {
		return expiredCount;
	}

	/** @return the actions of the list in their order, as a copy (for tests in the package) */
	List<AbstractAction> actionsInOrder() {
		return new java.util.ArrayList<AbstractAction>(this.actionList);
	}

	/** @return whether the action has been started: the running one, or one that was interrupted and waits to go on */
	private boolean isStarted(AbstractAction action) {
		return action == this.actualAction || action.isInterrupted();
	}

	/**
	 * Whether a new action goes before a listed one (a higher priority value means more important):
	 * <ul>
	 * <li>more important: before, unless the listed one is over before the new one may start</li>
	 * <li>as important: before if the listed one is not over before the new one's latest start; but never before
	 *  a started one (an action of the same priority does not interrupt)</li>
	 * <li>less important: only before one that has not started and whose earliest start comes after the new one's
	 *  latest start plus its duration (it fits in before)</li>
	 * </ul>
	 */
	static boolean goesBefore(AbstractAction newAction, AbstractAction listedAction, boolean listedIsStarted) {
		int newPriority = newAction.getPriority();
		int listedPriority = listedAction.getPriority();
		if (newPriority > listedPriority) {
			return listedAction.getExpectedMaxEndMillis() >= newAction.getMinStartMillis();
		}
		if (newPriority == listedPriority) {
			if (listedIsStarted) return false;
			return listedAction.getExpectedMaxEndMillis() >= newAction.getMaxStartMillis();
		}
		if (listedIsStarted) return false;
		return listedAction.getMinStartMillis() > newAction.getMaxStartMillis() + newAction.getDuration();
	}

	/**
	 * The method searches for an action element that meets the properties of an
	 * action description. The description holds information for what attributes
	 * list is searched. If all given search attributes are found in one action
	 * element the action element will be returned.
	 * 
	 * @param actionDescription
	 *            (search criteria)
	 * @return action element that meets the search criteria
	 */
	/**
	 * The gate of a further call in the same second (2026-12-26); the caller clears the allowed start once used.
	 *
	 * @param lastExecuted the action that ended or was interrupted last, null if none
	 * @param allowed the action that has just interrupted, null if none
	 * @return GO_ON for the allowed action, else NOACTION if no action ended yet and ACTIONYETEXECUTED if one did
	 */
	static int sameSecondGate(AbstractAction lastExecuted, AbstractAction allowed, AbstractAction action) {
		if (lastExecuted == null) return ACTIONHANDLER_RETURN_NOACTION;
		if (action != null && action == allowed) return GO_ON;
		return ACTIONHANDLER_RETURN_ACTIONYETEXECUTED;
	}

	/** the interrupting action may start in the second of the interruption, once */
	private void allowOneStartAfterInterrupt(AbstractAction interrupting) {
		this.startAllowedAfterInterrupt = interrupting;
	}

	/**
	 * Offers the order of a routine (routines stage 2, S2.2, 2026-12-27). Only animals (humans included) have
	 * routines. A waiting order gives way only to a more important one; an order of a chain that is under way or
	 * failed a moment ago is not taken (S2.5).
	 *
	 * @return whether the order waits now to be begun
	 */
	public boolean offerRoutine(RoutineOrder order) {
		if (order == null || !acceptsRoutine(order.getChain())) return false;
		while (true) {
			RoutineOrder waiting = this.waitingRoutine.get();
			if (waiting != null && waiting.getPriority() >= order.getPriority()) return false;
			if (this.waitingRoutine.compareAndSet(waiting, order)) {
				RoutineCounts.ordered(order.getChain().getName());
				return true;
			}
		}
	}

	/** @return whether the order of a routine waits, runs or was pushed aside */
	public boolean hasRoutine() {
		return this.waitingRoutine.get() != null || (this.routineRunner != null && this.routineRunner.isBusy());
	}

	/** @return whether an order of that chain would be taken now, apart from a waiting one that is as important */
	public boolean acceptsRoutine(ActionChain chain) {
		return chain != null && this.routineRunner != null
				&& this.routineRunner.takes(chain.getName(), ActualTime.inMilliseconds());
	}

	/** @return whether an order of that chain waits, runs or was pushed aside */
	public boolean isAtRoutine(ActionChain chain) {
		if (chain == null || this.routineRunner == null) return false;
		RoutineOrder waiting = this.waitingRoutine.get();
		return (waiting != null && waiting.getChain().getName().equals(chain.getName())) || this.routineRunner.isAt(chain.getName());
	}

	/** takes the waiting order away to begin it, null if there is none */
	RoutineOrder takeRoutine() {
		return this.waitingRoutine.getAndSet(null);
	}

	/**
	 * Lets the runner hand over the next step, once a second, before the action to execute is chosen. The thread
	 * serves all objects, so an error in a routine ends the routine and not the thread.
	 */
	void runRoutine(byte actualSecond, long nowMillis) {
		if (this.routineRunner == null || actualSecond == this.secondOfRoutine) return;
		this.secondOfRoutine = actualSecond;
		try {
			this.routineSteps.dropLeftSteps();
			this.routineRunner.run(nowMillis);
		}
		catch (RuntimeException e) {
			System.err.println("ActionHandler.runRoutine(): the routine of " + this.object.getObjectID() + " is given up");
			e.printStackTrace();
			this.routineRunner.giveUp();
		}
	}

	/** The steps of the routines as actions of this handler; only used in the thread of the ActionMaster. */
	private final class RoutineSteps implements RoutineWorld {

		private AbstractAction step;
		/** diagnosis: the moves to a thing of the order that runs, for the line ROUTINE_END (2026-12-27) */
		private final List<String> walks = new ArrayList<String>();
		private SimulationObject walkTo;	// null when the last move is noted completely
		private long walkBegan;
		/** running actions the runner no longer cares about: they go when they are interrupted */
		private final List<AbstractAction> leftSteps = new ArrayList<AbstractAction>();

		@Override
		public RoutineOrder waitingOrder() {
			return waitingRoutine.get();
		}

		@Override
		public RoutineOrder takeOrder() {
			RoutineOrder taken = takeRoutine();
			if (taken != null) RoutineCounts.started(taken.getChain().getName());
			this.walks.clear();
			return taken;
		}

		@Override
		public boolean holds(ChainCondition.Test test, ChainRole role, Object object) {
			if (object != null && !(object instanceof SimulationObject)) return false;
			return inventory().holds(test, role == null ? null : role.kind(), (SimulationObject) object);
		}

		@Override
		public Object find(ChainRole role, ChainStep step) {
			return inventory().find(role.kind(), step.getMode(), step.getPlace());
		}

		/** only an animal has a runner, and so these questions */
		private InventoryQuestions inventory() {
			return InventoryQuestions.about(AccessTokenCore.getValid(), (Animal) object);
		}

		@Override
		public Start start(ChainStep chainStep, Object thing, Object target, RoutineOrder order, long now) {
			InventoryPlace place = chainStep.getPlace();
			if (place == InventoryPlace.noWhere && thing instanceof SimulationObject) {
				place = inventory().placeFor(chainStep.getMode(), (SimulationObject) thing);
				if (place == InventoryPlace.noWhere && chainStep.getMode() == ActionMode.setItemToInventory) return Start.impossible;
			}
			AbstractAction action = RoutineStepAction.create(chainStep, thing, target, place, order, now);
			if (action.isToBeIgnored()) return Start.impossible;
			if (insertOrReplace(action) == DUPLICATE) return Start.blocked;
			this.step = action;
			noteWalkBegin(target, now);
			RoutineCounts.step(order.getChain().getName(), chainStep.getMode().name());
			return Start.accepted;
		}

		private void noteWalkBegin(Object target, long now) {
			this.walkTo = null;
			if (!GlobalSwitches.OUTPUT_DEBUG_ROUTINE || !(this.step instanceof ActionMove) || !(target instanceof SimulationObject)) return;
			this.walkTo = (SimulationObject) target;
			this.walkBegan = now;
			this.walks.add("from " + placeOf(object) + " to " + placeOf(this.walkTo));
		}

		/** where both are when the move is done, before the runner waits for the effect */
		private void noteWalkEnd() {
			if (this.walkTo == null || !this.step.isDone()) return;
			this.walks.add("done after " + (ActualTime.inMilliseconds() - this.walkBegan) / 1000 + " s at " + placeOf(object)
					+ ", thing at " + placeOf(this.walkTo));
			this.walkTo = null;
		}

		/** @return "(x y z)" in mm */
		private String placeOf(SimulationObject thing) {
			Position position = thing.getPosition(AccessTokenCore.getValid());
			if (position.checkIsObjectNothing()) return "(nowhere)";
			AccessTokenCore core = AccessTokenCore.getValid();
			return "(" + position.getX(core) + " " + position.getY(core) + " " + position.getZ(core) + ")";
		}

		@Override
		public StepState stateOfStep() {
			noteWalkEnd();
			if (this.step.isAborted()) return StepState.aborted;
			if (this.step.isDone()) return StepState.done;
			// it missed its start window, or a more important action of the same type and mode took its place
			return actionList.contains(this.step) ? StepState.pending : StepState.lost;
		}

		@Override
		public void leaveStep() {
			if (this.step == actualAction && !this.step.isInterrupted()) this.leftSteps.add(this.step);
			else takeOut(this.step);
		}

		@Override
		public void ended(RoutineOrder order, End how, String at) {
			RoutineCounts.ended(how, at);
			if (GlobalSwitches.OUTPUT_DEBUG_ROUTINE && how != End.done) System.out.println(lineOfEnd(order, how, at));
		}

		/** who gave up, at which step, and where the things of the order are: "ROUTINE_END failed FetchFood.GO: ..." */
		private String lineOfEnd(RoutineOrder order, End how, String at) {
			StringBuilder line = new StringBuilder("ROUTINE_END ").append(how).append(' ').append(at).append(": ")
					.append(object.getObjectID()).append(' ').append(object.getClass().getSimpleName());
			if (this.step != null) line.append(", last step ").append(this.step.getMode()).append(' ').append(stateOfStep());
			for (String role : order.getChain().getRoles().keySet()) {
				if (!(order.getBound(role) instanceof SimulationObject)) continue;
				SimulationObject thing = (SimulationObject) order.getBound(role);
				line.append(", ").append(role).append(' ').append(thing.getObjectID()).append(' ').append(thing.getClass().getSimpleName());
				if (thing.isGone()) line.append(" gone");
				else {
					line.append(inventory().holds(ChainCondition.Test.liesFree, null, thing) ? " free" : " not free");
					Position here = object.getPosition(AccessTokenCore.getValid());
					Position there = thing.getPosition(AccessTokenCore.getValid());
					if (!here.checkIsObjectNothing() && !there.checkIsObjectNothing()) {
						AccessTokenCore core = AccessTokenCore.getValid();
						double dx = there.getX(core) - here.getX(core);
						double dy = there.getY(core) - here.getY(core);
						// the grip reaches over the ground, the height does not count
						line.append(String.format(java.util.Locale.ROOT, " at %.2f m, height %.2f m", Math.sqrt(dx * dx + dy * dy) / 1000,
								(there.getZ(core) - here.getZ(core)) / 1000.0));
						line.append(", being at ").append(placeOf(object)).append(", thing at ").append(placeOf(thing));
					}
				}
			}
			line.append(", ").append(inventory().describeGrasping());
			for (String walk : this.walks) line.append("; ").append(walk);
			return line.toString();
		}

		@Override
		public void displaced(RoutineOrder order) {
			RoutineCounts.displaced(order.getChain().getName());
		}

		private void dropLeftSteps() {
			if (this.leftSteps.isEmpty()) return;
			for (AbstractAction left : this.leftSteps) {
				if (left.isInterrupted()) takeOut(left);
			}
			this.leftSteps.removeIf(left -> left.isDone());
		}

		private void takeOut(AbstractAction action) {
			synchronized (listLock) {
				actionList.remove(action);
			}
			action.setDone();	// else it would count as running
		}
	}

	/** insertOrReplace: the action went into the list */
	public static final int INSERTED = 1;
	/** insertOrReplace: an action of the same type and mode with a lower priority was there; the new one went in */
	public static final int REPLACED = 2;
	/** insertOrReplace: an action of the same type and mode with the same or a higher priority was there */
	public static final int DUPLICATE = 0;

	/**
	 * Puts a new action into the list unless an action of the same type and mode is there (F1), but a more important one
	 * is never a duplicate (2026-12-26): flight and chase are both move.run, and a flight seen while chasing would else
	 * be dropped. The less important one is then taken out if it has not started yet; a started one stays and is
	 * interrupted by the new one, it goes on later.
	 *
	 * @return INSERTED, REPLACED or DUPLICATE
	 */
	public int insertOrReplace(AbstractAction newAction) {
		if (newAction == null || newAction.isToBeIgnored()) return DUPLICATE;
		int result;
		int index;
		synchronized (this.listLock) {
			AbstractAction same = findAction(new SearchActionDescription(newAction));
			if (same == ActionNothing.getInstance()) {
				result = INSERTED;
			}
			else if (newAction.getPriority() <= same.getPriority()) {
				return DUPLICATE;
			}
			else {
				if (!isStarted(same)) this.actionList.remove(same);
				ActionListCounts.replaced();
				result = REPLACED;
			}
			index = insertAtItsPlace(newAction);
		}
		reportIfFirst(newAction, index);
		return result;
	}

	public AbstractAction findAction(final SearchActionDescription actionDescription) {
		AbstractAction action;
		AbstractAction noAction;
		Iterator<AbstractAction> iterator;

		noAction =  ActionNothing.getInstance();
		
		iterator = this.actionList.iterator();
		
		while (iterator.hasNext()) {
			action = iterator.next();
			if (action == null) {
				break;
			}

			if (actionDescription.isSearchByType()) {
				if (action.getType() != actionDescription.getType()) {
					continue;
				}
			}
			if (actionDescription.isSearchByMode()) {
				if (action.getMode() != actionDescription.getMode()) {
					continue;
				}
			}
			if (actionDescription.isSearchByIntensity()) {
				if (action.getIntensity() != actionDescription.getIntensity()) {
					continue;
				}
			}
			if (actionDescription.isSearchByPriority()) {
				if (action.getPriority() != actionDescription.getPriority()) {
					continue;
				}
			}
			if (actionDescription.isSearchByMinTime()) {
				if (action.getMinStartMillis() != actionDescription.getMinStartMillis()) {
					continue;
				}
			}
			if (actionDescription.isSearchByMaxTime()) {
				if (action.getMaxStartMillis() != actionDescription.getMaxStartMillis()) {
					continue;
				}
			}
			if (actionDescription.isSearchByDuration()) {
				if (action.getDuration() != actionDescription.getDuration()) {
					continue;
				}
			}

			return action;
		}

		return noAction;
	}
	
	public void removeFromContinueIterator() {
		removeFromActionMasterContinueIterator = true;
	}

	public void dontRemoveFromContinueIterator() {
		removeFromActionMasterContinueIterator = false;
	}

	public boolean isToBeRemovedFromContinueIterator() {
		return removeFromActionMasterContinueIterator;
	}

}
