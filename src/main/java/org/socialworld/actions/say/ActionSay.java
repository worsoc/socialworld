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
package org.socialworld.actions.say;



import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionPerformer;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.ActualTime;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.conversation.SentenceType;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.core.Event;
import org.socialworld.core.EventToCandidates;
import org.socialworld.core.EventToCauser;
import org.socialworld.core.EventToTarget;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.objects.SimulationObject;

/**
 * The class ActionSay is derived from the abstract class AbstractAction.
 * All action objects that describe speaking belong to this class.
 *
 * To describe speaking, the class has the additional properties
 *   the question that is asked or answered in a conversation (question-and-answer exchange),
 *   the sentence that is spoken when saying/talking,
 *   the conversation partner,
 *   the direction.
 * The execution of the action is handled in the class Say,
 * an object of which is stored as a property of the class ActionSay.
 *
 * The class ActionSay is used to manage the action.
 * The corresponding class Say is used to let the action take effect,
 *  namely as the argument of the event belonging to the action.
 *
 *  In the execution method perform() the question or the sentence is stored in the corresponding instance variables.
 *
 *  Then the execution object of the class Say is created.
 *
 *  Finally the event for the action is created, with the execution object as its argument.
 *  The event is registered with the event management (EventMaster).
 *
 *  The name of the event (EventType)
 *   is determined depending on the action mode (ActionMode).
 *
 *  An action of the class ActionSay is
 *  a) saying a sentence (answer or question) in a conversation
 *  or
 *  b) saying a sentence without a direct link to a conversation (i.e. without expecting a reply),
 *   though possibly to a conversation partner one is talking with at the same time
 *
 *
 * @author Mathias Sikos
 *
 */
public class ActionSay extends AbstractAction {

	private ActionPerformer say;
	
	private String sentence;
	private SentenceType sentenceType = SentenceType.nothing;
	
	private SimulationObject target;
	private Vector direction;
	
	private static AccessTokenActionSay token = AccessTokenActionSay.getValid();
	
	public ActionSay(ValueArrayList actionProperties) {
		super(actionProperties);
	}
	
	public ActionSay(ActionSay original) {
		super(original);
	}

	protected void setFurtherProperties(ValueArrayList actionProperties) {

		Value value;
		
		SimulationObject target;
		Vector direction;

		value =  actionProperties.getValue(furtherPropertyNames[0]);
		if (value.isValid()) {
			target = getObjectRequester().requestSimulationObject(token, value, this);
			this.setTarget(target);
		}

		value =  actionProperties.getValue(furtherPropertyNames[1]);
		if (value.isValid()) {
			direction = getObjectRequester().requestVector(token, value, this);
			this.setDirection(direction);
		}

	}

	protected void setFurtherProperties(AbstractAction original) {
		setTarget(((ActionSay) original).getTarget());
		setDirection(((ActionSay) original).getDirection());
	}

	public  void perform() {
		
		Event event = null;
		EventType eventType;
		
		// only beings that speak (animal plan B2, 2026-12-21; since H2 every ISpeaking); a talk needs a
		// speaking partner too: else abort
		if (!canSpeak(actor)) {
			abort();
			return;
		}
		final ISpeaking partner = (target instanceof ISpeaking) ? (ISpeaking) target : null;
		
		switch (type) {
			case talk:
				
				if (partner == null) {
					abort();
					return;
				}
				
				switch (mode) {
					case answerNormal:
					case answerScream:
					case answerWhisper:
					
						sentence = ((ISpeaking) actor).getSentence(partner, Talk_SentenceType.partnersQuestion);
						if (sentence == null) {
							sentence = ((ISpeaking) actor).getSentence(partner, Talk_SentenceType.myPlannedAnswer);
							if (sentence == null) {
								return;
							}
							else {
								sentenceType = SentenceType.answer;
							}
							
						}
						else {
							sentenceType = SentenceType.question;
						}
	
				 		this.say = new Answer(this);

						break;
						
					case askNormal:
					case askScream:
					case askWhisper:
					
						sentence = ((ISpeaking) actor).getSentence(partner, Talk_SentenceType.myPlannedQuestion);
						if (sentence == null) return;
						
						sentenceType = SentenceType.question;
						
				 		this.say = new Ask(this);

						break;
						
					default:
						
						return;
				}
				
				
		 		eventType = getEventType(type, mode);
				if (eventType != EventType.nothing) {
					event = new EventToTarget(eventType,    actor /* as causer*/,  ActualTime.asTime(),
						actor.getPosition(token ),  say /* as performer */);
				}
				break;
				
			case say:
				// TODO implement action type say
				
				switch (mode) {
					case sayNormal:
						sentence = "i love it.";
						break;
					case sayScream:
						sentence = "Help me.";
						break;
					case sayWhisper:
						sentence = "That sucks.";
						break;
					default:
						return;
				}

				sentenceType = SentenceType.say;
				
		 		this.say = new Say(this);
		 		eventType = getEventType(type, mode);
				if (eventType != EventType.nothing) {
					event = new EventToCandidates(eventType,    actor /* as causer*/,  ActualTime.asTime(),
						actor.getPosition(token),  say /* as performer */);
				}
		 		break;
				
			default:
				return;
		}

		if (eventType != EventType.nothing) {
			addEvent(event);
		}
		
 		eventType = getEventToCauserType(type, mode);
		if (eventType != EventType.nothing) {
			event = new EventToCauser(eventType,    actor /* as causer*/,  ActualTime.asTime(),
				actor.getPosition(token),  say /* as performer */);
			addEvent(event);
		}

		// seeing a question or an answer (animal plan E2.1b, 2026-12-22); saying has no percipient view, it is heard
		addPercipientEvent(actor.getPosition(token), say);

	}



	/** Whether the object can speak: every ISpeaking (animal plan B2, H1; since H2 not bound to the humanoids). */
	static boolean canSpeak(Object actor) {
		return actor instanceof ISpeaking;
	}

	private EventType getEventType(ActionType type, ActionMode mode) {
		switch (type) {
		case talk:
			
			switch (mode) {
				case answerNormal:
					return EventType.targetAnswerNormal;
				case answerScream:
					return EventType.targetAnswerScream;
				case answerWhisper:
					return EventType.targetAnswerWhisper;
				case askNormal:
					return EventType.targetAskNormal;
				case askScream:
					return EventType.targetAskScream;
				case askWhisper:
					return EventType.targetAskWhisper;
					
				default:
					return EventType.nothing;
			}
			
		case say:
			
			switch (mode) {
				case sayNormal:
					return EventType.candidatesSayNormal;
				case sayScream:
					return EventType.candidatesSayScream;
				case sayWhisper:
					return EventType.candidatesSayWhisper;
				default:
					return EventType.nothing;
			}
			
		default:
			return EventType.nothing;
		}
		
	}

	private EventType getEventToCauserType(ActionType type, ActionMode mode) {
		switch (type) {
		case talk:
			
			switch (mode) {
				case answerNormal:
					return EventType.selfAnswerNormal;
				case answerScream:
					return EventType.selfAnswerScream;
				case answerWhisper:
					return EventType.selfAnswerWhisper;
				case askNormal:
					return EventType.selfAskNormal;
				case askScream:
					return EventType.selfAskScream;
				case askWhisper:
					return EventType.selfAskWhisper;
					
				default:
					return EventType.nothing;
			}
			
		case say:
			
			switch (mode) {
				case sayNormal:
					return EventType.selfSayNormal;
				case sayScream:
					return EventType.selfSayScream;
				case sayWhisper:
					return EventType.selfSayWhisper;
				default:
					return EventType.nothing;
			}
			
		default:
			return EventType.nothing;
		}
		
	}
	

	/**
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


	SentenceType getSentenceType() {
		return this.sentenceType;
	}
	
	public Value getSentenceTypeAsValue(String valueName) {
		return new Value(Type.integer, valueName, this.sentenceType.getIndex());
	}

	String getSentence() {
		return this.sentence;
	}
	
	public Value getSentenceAsValue(String valueName) {
		return new Value(Type.string, valueName, this.sentence);
	}
	
	public void setTarget(SimulationObject target) {
		this.target = target;
	}
	
	SimulationObject getTarget() {
		return this.target;
	}

	public Value getTargetAsValue(String valueName) {
		return new Value(Type.simulationObject, valueName, this.target);
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IEventParam paramObject) {
	
		super.requestPropertyList(paramObject);
		
		ValueArrayList propertiesAsValueList = new ValueArrayList();
		
		propertiesAsValueList.add(getTargetAsValue(Value.VALUE_BY_NAME_ACTION_TARGET));
		propertiesAsValueList.add(getSentenceTypeAsValue(Value.VALUE_BY_NAME_ACTION_SENTENCETYPE));
		propertiesAsValueList.add(getSentenceAsValue(Value.VALUE_BY_NAME_ACTION_SENTENCE));
		paramObject.answerPropertiesRequest(propertiesAsValueList);
	
	}
	
}
