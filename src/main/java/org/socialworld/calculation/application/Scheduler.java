/*
 * Social World
 * Copyright (C) 2019  Mathias Sikos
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

import org.socialworld.core.Event;
import org.socialworld.objects.StateAnimal;
import org.socialworld.objects.StateSimulationObject;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.access.HiddenSimulationObject;

public class Scheduler{

	private static Scheduler instance;
	
	boolean isRunning = false;
	
	private final PositionCalculator threadPositionCalculator;
	private final ActionCreator threadActionCreator;
	private final AttributeCalculator threadAttributeCalculator;
	private final KnowledgeCalculator threadKnowledgeCalculator;
	private final TalkCalculator threadTalkCalculator;
	
	private Scheduler() {

		
		threadPositionCalculator = PositionCalculator.getInstance();
		threadActionCreator = ActionCreator.getInstance();
		threadAttributeCalculator = AttributeCalculator.getInstance();
		threadKnowledgeCalculator = KnowledgeCalculator.getInstance();
		threadTalkCalculator = TalkCalculator.getInstance();
		

	}
	
	public static Scheduler getInstance() {
		if (instance == null) {
			instance = new Scheduler();
		}
		return instance;
	}
	
	public final  void startThreads() {
		if (!isRunning) {
			isRunning = true;
			threadPositionCalculator.startThread();
			threadActionCreator.startThread();
			threadAttributeCalculator.startThread();
			threadKnowledgeCalculator.startThread();
			threadTalkCalculator.startThread();
		}
	}
	
	public void calculatePositionChangedByEvent(final Event event, final StateSimulationObject state, final HiddenSimulationObject hiddenWriteAccess) {

		if (event.getEventType().isRelevantForChangingPosition()) {
			threadPositionCalculator.calculatePositionChangedByEvent(event, state,  hiddenWriteAccess);
		}

	}
	
	/** Technical events of the position movement (movement concept 2026-11-19): no gate, no EventMaster. */
	public void calculateTechnicalPositionEvent(final Event event, final StateSimulationObject state, final HiddenSimulationObject hiddenWriteAccess) {
		threadPositionCalculator.calculatePositionChangedByEvent(event, state,  hiddenWriteAccess);
	}

	/** Called at the end of every simulation second: the time steps of all moving objects. */
	public void sendPositionSteps() {
		threadPositionCalculator.sendPositionSteps();
	}

	/** Whether the position steps of the actual second are calculated (2026-12-28). */
	public boolean arePositionStepsDone() {
		return threadPositionCalculator.arePositionStepsDone();
	}

	public void createReaction(final Event event, final StateSimulationObject state, final HiddenSimulationObject hiddenWriteAccess) {
		
		threadActionCreator.createReaction(event, state, hiddenWriteAccess);
		
	}

	/** @param hiddenFoodSearch an animal that searches for food in vain trusts less in its memory (2026-12-28) */
	public void createAction(final StateAnimal state, final HiddenAnimal hiddenWriteAccess, final HiddenAnimal hiddenFoodSearch) {
		
		threadActionCreator.createAction(state, hiddenWriteAccess, hiddenFoodSearch);
		
	}
	
	public void calculatePerception(final Event event, final StateAnimal stateAnimal, final HiddenAnimal hiddenWriteAccess) {

		if (event.getEventType().isEventToPercipient()) {
			threadKnowledgeCalculator.calculatePerception(event,  stateAnimal,  hiddenWriteAccess);
		}
	}

	public void calculateAttributesChangedByEvent(final Event event, final StateAnimal stateAnimal, final HiddenAnimal hiddenWriteAccess) {

		threadAttributeCalculator.calculateAttributesChangedByEvent(event,  stateAnimal,  hiddenWriteAccess);

	}
	
	public void calculateAttributesChangedByComplexMatrix(final StateAnimal stateAnimal, final HiddenAnimal hiddenWriteAccess) {

		threadAttributeCalculator.calculateAttributesChangedByComplexMatrix( stateAnimal,  hiddenWriteAccess);

	}
	
	public void calculateAttributesChangedBySimpleMatrix(final StateAnimal stateAnimal, final HiddenAnimal hiddenWriteAccess) {

		threadAttributeCalculator.calculateAttributesChangedBySimpleMatrix( stateAnimal,  hiddenWriteAccess);

	}
	
	/** What a smell leaves in the nose (2026-12-28): done at once, in the thread of the event. */
	public void calculateSmellInfluence(final Event event, final StateAnimal stateAnimal, final HiddenAnimal hiddenWriteAccess) {
		FoodSmell.influence(event, stateAnimal, hiddenWriteAccess);
	}

	/**
	 * Taking and dropping (inventory concept V4): done at once, in the thread of the event.
	 *
	 * @param hiddenMemory for what the animal learns by it, apart from the inventory (2026-12-28)
	 */
	public void calculateInventoryChangedByEvent(final Event event, final StateAnimal stateAnimal, final HiddenAnimal hiddenWriteAccess,
			final HiddenAnimal hiddenMemory) {
		InventoryCalculator.getInstance().calculateInventoryChangedByEvent(event, stateAnimal, hiddenWriteAccess, hiddenMemory);
	}

	/** for every being that speaks (StateTalk attached, animal plan H2; before: only StateHumanoid) */
	public void calculateTalkChangedByEvent(final Event event, final StateAnimal stateSpeaker, final HiddenAnimal hiddenWriteAccess) {
		
		threadTalkCalculator.calculateTalkInfluencedByEvent(event,  stateSpeaker,  hiddenWriteAccess);
		
	}

}
