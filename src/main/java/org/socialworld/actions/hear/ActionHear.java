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
package org.socialworld.actions.hear;


import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.attributes.ActualTime;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.conversation.PunctuationMark;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.core.EventToCauser;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.objects.SimulationObject;

/**
 * @author Mathias Sikos
 *
 * The class ActionHear is derived from the abstract class AbstractAction.
 * All action objects that describe listening and understanding belong to this class.
 * To describe hearing, the class has the additional properties
 * for the sentence heard and the target object.
 * The execution of the action is handled in the class Hear,
 * an object of which is stored as a property of the class ActionHear.
 *
 * The class ActionHear is used to manage the action.
 * The corresponding class Hear is used to execute the action,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform() the sentence spoken by the target object is determined
 *   and stored in the instance variable sentence.
 *  When listening, it is read directly from the target object;
 *   when understanding, from the actor's own structure (Talk).
 *  Then the execution object of the class Hear is created.
 *  Finally the event for the action is created, with the execution object as its argument.
 *  The event is registered with the event management (EventMaster).
 *
 *  The name of the event (EventType)
 *   is determined depending on the action mode (ActionMode) and the sentence.
 *
 *  An action of the class ActionHear is
 *  a) listening (taking in a sentence)
 *  or
 *  b) understanding a sentence (extracting information and storing it as knowledge)
 *
 */
public class ActionHear extends AbstractAction {

	private Hear hear;

	private String sentence;

	private SimulationObject target;

	private static AccessTokenActionHear token = AccessTokenActionHear.getValid();

	public ActionHear(ValueArrayList actionProperties) {
		super(actionProperties);
	}

	
	public ActionHear(ActionHear original) {
		super(original);
	}

	protected void setFurtherProperties(ValueArrayList actionProperties) {

		Value value;
		
		SimulationObject target;

		value =  actionProperties.getValue(furtherPropertyNames[0]);
		if (value.isValid()) {
			target = getObjectRequester().requestSimulationObject(token, value, this);
			this.setTarget(target);
		}

	}

	protected void setFurtherProperties(AbstractAction original) {
		setTarget(((ActionHear) original).getTarget());
	}
	
	public  void perform() {
		
		ISpeaking partner;
		EventToCauser event;
		EventType eventType;
		
		// only a being that speaks hears and understands sentences, and only those of another (animal plan B2, H1; ISpeaking since H2)
		if (!canHearSentences(actor, this.target)) {
			abort();
			return;
		}
		partner = (ISpeaking) this.target;

		switch (mode) {
		case listenToStatement:
		case listenToQuestion:
		case listenToInstruction:
			
			sentence = partner.getLastSaidSentence();
			eventType = getEventType( mode, sentence);
			
			break;
			
		case understand:

			sentence = ((ISpeaking) actor).getSentence(partner, Talk_SentenceType.partnersSentence);
			eventType = getEventType( mode, sentence);

			break;
			
		default:
			return;
		}
		
		// nothing to hear (nothing said yet, no sentence of the partner): cannot be carried out (2026-12-22)
		if (sentence == null) {
			abort();
			return;
		}
		if (eventType == EventType.nothing) return;
		
  		this.hear = new Hear(this);
  		
		event = new EventToCauser(eventType,    actor /* as causer*/,  ActualTime.asTime(),
				actor.getPosition(token),  hear /* as performer */);

		addEvent(event);
	
	}

	/** Whether the listener can hear the sentences of the speaker: both speak (animal plan B2, H1; ISpeaking since H2). */
	static boolean canHearSentences(Object listener, Object speaker) {
		return listener instanceof ISpeaking && speaker instanceof ISpeaking;
	}

	private EventType getEventType(ActionMode mode, String sentence) {
		
		switch (mode) {
		case listenToStatement:
			return EventType.selfListenToStatement;
		case listenToQuestion:
			return EventType.selfListenToQuestion;
		case listenToInstruction:
			return EventType.selfListenToInstruction;

/*		case listenTo:
			switch (PunctuationMark.getPunctuationMark(sentence)) {
			case dot: 
				return EventType.selfListenToStatement;
			case question:
				return EventType.selfListenToQuestion;
			case exclamation:
				return EventType.selfListenToInstruction;
			default:
				return EventType.nothing;
			}
*/
		case understand:
			return EventType.selfUnderstand;
		default:
			return EventType.nothing;
		}
	}
	

	public void setTarget(SimulationObject target) {
		this.target = target;
	}

	private SimulationObject getTarget() {
		return this.target;
	}
	
	public Value getTargetAsValue(String valueName) {
		return new Value(Type.simulationObject, valueName, this.target);
	}
	
	public Value getSentenceAsValue(String valueName) {
		return new Value(Type.string, valueName, this.sentence);
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IEventParam paramObject) {
	
		super.requestPropertyList(paramObject);
		
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getTargetAsValue(Value.VALUE_BY_NAME_ACTION_TARGET));
		propertiesAsValueList.add(getSentenceAsValue(Value.VALUE_BY_NAME_ACTION_SENTENCE));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}
	
}
