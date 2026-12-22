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
import java.util.ListIterator;

import java.lang.Math;

import org.socialworld.objects.SimulationObject;
import org.socialworld.SocialWorld;
import org.socialworld.GlobalSwitches;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.actions.ActionNothing;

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

	/**
	 * the running action that is to be ended from outside at the next calculation, null if none.
	 * It is set by another thread, so it is volatile.
	 */
	private volatile AbstractAction actionToStop;
	
	protected boolean removeFromActionMasterContinueIterator = false;

	
	public ActionHandler(final SimulationObject simulationObject) {
		this.actualAction = null;
		this.actionList = new ArrayList<AbstractAction>();
		this.object = simulationObject;
		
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
		
		if (this.actionList.size() > 0)	{	
			action = this.actionList.get(0);
			if (action == null) return ACTIONHANDLER_RETURN_NOACTION;
		}
		else
			return ACTIONHANDLER_RETURN_NOACTION;

		// if there has been executed an action in the actual time step
		// then determine, whether there are linked action
		// if there are no linked actions return without execution of a further action
		if (actualSecond == this.secondOfTheActualMinute) {
			
			if (this.lastExecutedAction == null) {
				return ACTIONHANDLER_RETURN_NOACTION;
			}
			
			if (action == this.lastExecutedAction.getLinkedAction() )
				;
			else
				return ACTIONHANDLER_RETURN_ACTIONYETEXECUTED;
			
		}
		else 
			if ((action != this.actualAction) && (this.actualAction != null)) {
				if (canBeInterrupted(this.actualAction)) {
					interrupt = true;
				}
				else
					reset();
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
					System.out.println("ActionHandler.doActualAction(): interrupt " + this.actualAction.getActor().toString() + " " + action.toString());
					this.actualAction.setLinkedAction(action);
					if (this.actualAction.isInterruptable()) {
						this.actualAction.interrupt();
					}
					else {
						this.actionList.remove(this.actualAction);
					}
					return ACTIONHANDLER_RETURN_ACTIONINTERRUPTED;
				}
				else {
					this.actionList.remove(this.actualAction);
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

	public boolean requestStop() {
		AbstractAction action = this.actualAction;
		if (action == null || action.isDone()) return false;
		this.actionToStop = action;
		return true;
	}

	/**
	 * The method adds an action element to the action list of a simulation
	 * object.
	 *  Therefore it compares the new action element to the priority and time of the list's actions
	 *  and inserts the new action elements according to the action list's order
	 * 
	 * @param newAction
	 */
	public void insertAction(final AbstractAction newAction) {
		
		long minTimeInMilliseconds;
		long maxTimeInMilliseconds;
		int priority;
		long duration;
		boolean added = false;
		
		AbstractAction listedAction;
		
		ListIterator<AbstractAction> iterator;
		int currentIndex = 0;
		
		if (newAction == null ) return;
		if (newAction.isToBeIgnored() ) return;
		
		
		minTimeInMilliseconds = newAction.getMinStartMillis();
		maxTimeInMilliseconds = newAction.getMaxStartMillis();

		priority = newAction.getPriority();
		duration = newAction.getDuration();
		
		if (this.actionList.size() > 0) {
			iterator = this.actionList.listIterator();
			while (iterator.hasNext() && added == false) {
				currentIndex = iterator.nextIndex() ;
				listedAction = iterator.next();
				
				// a higher priority value means more important
				
				if ( listedAction.getPriority() < priority ) 
					if ( listedAction.getExpectedMaxEndMillis() <
							minTimeInMilliseconds )
						continue;
					else
						;
				else if ( listedAction.getPriority() == priority ) 
					if ( listedAction.getExpectedMaxEndMillis() <
							maxTimeInMilliseconds )
						continue;
					else
						if (currentIndex == 0) 
							if ((this.actualAction != null) && (this.actionList.indexOf(this.actualAction) == 0) && (this.actualAction.isInterruptable()))
								continue;
				else // if ( listedAction.getPriority() > priority )
					if ( listedAction.getMinStartMillis()  <=
							( maxTimeInMilliseconds + duration ) )
						continue;
					else
						if (currentIndex == 0) 
							if ((this.actualAction != null) && (this.actionList.indexOf(this.actualAction) == 0) && (this.actualAction.isInterruptable()))
								continue;
	
				// insert the new action element at the determined position (index)
				this.actionList.add(currentIndex, newAction);
				added = true;

			}  // end while
			
		}  // end (if size > 0)

		// the action element is appended to the end of the list
		if (added == false) {
			currentIndex++;
			this.actionList.add(newAction);
			added = true;
		}

		// if the new action element is inserted at start (that means rated as best (execute as first))
		// the action handler reports itself to the action master
		if (currentIndex == 0) {
			latestExecutionTime = maxTimeInMilliseconds;
			ActionMaster.getInstance().reportBetterAction(this, latestExecutionTime, priority);
		}
		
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
