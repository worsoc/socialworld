/*
* Social World
* Copyright (C) 2015  Mathias Sikos
* Written with the assistance of Claude (Anthropic), 2026
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.  
*
* or see http://www.gnu.org/licenses/gpl-2.0.html
*
*/
package org.socialworld.calculation.application;


import org.socialworld.GlobalSwitches;
import org.socialworld.calculation.NoObject;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.CapacityQueue;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.core.Event;
import org.socialworld.core.EventType;
import org.socialworld.core.IEventParam;
import org.socialworld.core.SocialWorldThread;
import org.socialworld.knowledge.Acquaintance;
import org.socialworld.knowledge.IAnswer;
import org.socialworld.knowledge.KnowledgeSource;
import org.socialworld.knowledge.KnowledgeSource_Type;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.StateAnimal;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.concrete.animals.ISpeaking;

/**
 * @author Mathias Sikos
 *
 */
public class TalkCalculator  extends SocialWorldThread {

	private static TalkCalculator instance;

	private CapacityQueue<CollectionElementSimObjInfluenced> influencedTalks;
	
	private static AccessTokenTalkCalculator token = AccessTokenTalkCalculator.getValid();
	
	private static final int TALK_POOL_SIZE = 8192;
	private final CollectionElementSimObjInfluenced[] talkPool = new CollectionElementSimObjInfluenced[TALK_POOL_SIZE];
	private int talkWriteIndex = 0;

	/**
	 * private Constructor. 
	 */
	private TalkCalculator() {

	
		this.influencedTalks = new CapacityQueue<CollectionElementSimObjInfluenced>("influencedTalks", 5000);

		for (int i = 0; i < TALK_POOL_SIZE; i++) {
			this.talkPool[i] = new CollectionElementSimObjInfluenced(null, null, null);
		}
		
	}

	public static TalkCalculator getInstance() {
		if (instance == null) {
			instance = new TalkCalculator();
		}
		return instance;
	}
	
	@Override
	public void run() {
	    while (isRunning()) {
	        waitWhilePaused();	// save concept V2a: the gate of the pause
	        try {
	            // 1. PHASE: REAKTIVER RUHEMODUS
	            // Der Thread schläft energiesparend, bis ein neues Gesprächs-Event eintrifft.
	            CollectionElementSimObjInfluenced talk =
	                    influencedTalks.poll(SocialWorldThread.SLEEPTIME_TALK_CALCULATOR, java.util.concurrent.TimeUnit.MILLISECONDS);
	            
	            if (talk != null) {
	                // Das erste Element direkt verarbeiten
	                calculateTalkInfluencedByEvent(talk);
	                // Optisch sauber, gekapselt und zukunftssicher:
	                talk.clearReferences();

	                // 2. PHASE: MASSEN-KOMMUNIKATIONS-EXPEDITION (Kaskade)
	                // Sobald wir wach sind: Alles wegarbeiten, was sich angestaut hat!
	                CollectionElementSimObjInfluenced nextTalk;
	                while ((nextTalk = influencedTalks.poll()) != null) {
	                    calculateTalkInfluencedByEvent(nextTalk);
	                    nextTalk.clearReferences();
	                }
	            }
	            
	        } catch (InterruptedException e) {
	            Thread.currentThread().interrupt();
	            break;
	        }
	    }
	}
	
	
	
	public final void calculateTalkInfluencedByEvent(Event event, StateAnimal stateSpeaker, HiddenAnimal hiddenWriteAccess) {
		if (event != null && stateSpeaker != null && hiddenWriteAccess != null) {
			// Bitmasken-Recycling statt 'new'
			int targetIdx = talkWriteIndex & (TALK_POOL_SIZE - 1);
			CollectionElementSimObjInfluenced pooledTalk = this.talkPool[targetIdx];
			
			pooledTalk.setEvent(event);
			pooledTalk.setState(stateSpeaker);
			pooledTalk.setHidden(hiddenWriteAccess);
			
			talkWriteIndex++;

			if (!this.influencedTalks.add(pooledTalk)) {
			    pooledTalk.clearReferences(); 
				talkWriteIndex--; // Rollback bei voller Queue
			}
		}
	}

	private final void calculateTalkInfluencedByEvent(CollectionElementSimObjInfluenced influencedTalk) {
		
		if (influencedTalk != null) {

			Event event = influencedTalk.getEvent();
			StateAnimal stateSpeaker  = (StateAnimal) influencedTalk.getState();
			HiddenAnimal hiddenWriteAccess =  (HiddenAnimal) influencedTalk.getHidden();
		
			if (event == null || stateSpeaker == null || hiddenWriteAccess == null) {
				if (GlobalSwitches.OUTPUT_DEBUG_TALKCALCULATOR_VARIABLE_IS_NULL) {
					System.out.println("TalkCalculator.calculateTalkInfluencedByEvent(): Inner elements are null (Already processed or skipped)");
				}
				return; // Blitzschneller, crashfreier Abbruch vor dem NPE-Risiko
			}
			
			EventType eventType;
			eventType = event.getEventType();
		
			switch (eventType) {
			case selfListenToStatement:
			case selfListenToQuestion:
			case selfListenToInstruction:
				calculateListenTo(event, eventType, stateSpeaker, hiddenWriteAccess );
				break;
				
			case selfUnderstand:
				calculateUnderstand(event, eventType, stateSpeaker, hiddenWriteAccess);
				break;
				
			case selfAnswerNormal:
			case selfAnswerScream:
			case selfAnswerWhisper:
				calculateAnswers(event, eventType, stateSpeaker, hiddenWriteAccess);
				break;
				
				
			default:
				return;
			}
		}	
		else {
			System.out.println("TalkCalculator.calculateTalkInfluencedByEvent(): influencedTalk is null");
			return;
		}
			
	}
	
	private final static void calculateListenTo(Event event, EventType eventType, StateAnimal stateSpeaker, HiddenAnimal hiddenWriteAccess) {
		
		IEventParam params;
		Value value;

		String sentence;
		ISpeaking partner;
		
		if (event.hasOptionalParam()) {
		
			params = event.getOptionalParam();
			
			value = params.getParam("partner");
			if (value.isValid()) {
				SimulationObject simObject;
				simObject = getInstance().getObjectRequester().requestSimulationObject(token, value, getInstance());
				if (simObject instanceof ISpeaking) partner = (ISpeaking) simObject;
				else return;
			}
			else
				return;
	
			value = params.getParam("sentence");
			if (value.isValid())
			{	
				Object o = value.getObject(Type.string);
				if (o instanceof NoObject) {
					if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
						System.out.println("TalkCalculator.calculateListenTo > sentence: o (getObject(Type.string)) is NoObject " + ((NoObject)o).getReason().toString() );
					}
					return;
				}
				else {
					sentence = (String) o;
				}
			}
			else
				return;
	
			switch (eventType) {
			case selfListenToStatement:
				hiddenWriteAccess.addSentence(partner, Talk_SentenceType.partnersSentence, sentence);
				break;
			case selfListenToQuestion:	
				hiddenWriteAccess.addSentence(partner, Talk_SentenceType.partnersQuestion, sentence);
				break;
			case selfListenToInstruction:
				hiddenWriteAccess.addSentence(partner, Talk_SentenceType.partnersInstruction, sentence);
				break;
			default:
				return;
			}
		
		}	
		
	}

	private final static void calculateUnderstand(Event event, EventType eventType, StateAnimal stateSpeaker, HiddenAnimal hiddenWriteAccess) {
		IEventParam params;
		Value value;

		String sentence;
		ISpeaking partner;

		KnowledgeSource source;

		if (event.hasOptionalParam()) {

			params = event.getOptionalParam();
			
			value = params.getParam("partner");
			if (value.isValid()) {
				SimulationObject simObject;
				simObject = getInstance().getObjectRequester().requestSimulationObject(token, value, getInstance());
				if (simObject instanceof ISpeaking) partner = (ISpeaking) simObject;
				else return;
			}
			else
				return;
	
			value = params.getParam("sentence");
			if (value.isValid())
			{	
				Object o = value.getObject(Type.string);
				if (o instanceof NoObject) {
					if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
						System.out.println("TalkCalculator.calculateUnderstand > sentence: o (getObject(Type.string)) is NoObject " + ((NoObject)o).getReason().toString() );
					}
					return;
				}
				else {
					sentence = (String) o;
				}
			}
			else
				return;
			
			source = new KnowledgeSource(KnowledgeSource_Type.heardOf, (SimulationObject) partner);
			hiddenWriteAccess.addFactsFromSentence(sentence, source);
		
		}

	}

	private final static void calculateAnswers(Event event, EventType eventType, StateAnimal stateSpeaker, HiddenAnimal hiddenWriteAccess) {
		IEventParam params;
		Value value;

		ValueArrayList answers;
		
		IAnswer answer;
		ISpeaking partner;

		if (event.hasOptionalParam()) {

			params = event.getOptionalParam();
			
			value = params.getParam(Value.VALUE_BY_NAME_ACTION_TARGET);
			if (value.isValid()) {
				SimulationObject simObject;
				simObject = getInstance().getObjectRequester().requestSimulationObject(token, value, getInstance());
				if (simObject instanceof ISpeaking) partner = (ISpeaking) simObject;
				else return;
			}
			else
				return;
	
			value = params.getParam(Value.VALUE_BY_NAME_ACTION_ANSWERS);
			if (value.isValid())
				answers = getInstance().getObjectRequester().requestValueArrayList(token, value, getInstance());
			else
				return;
			
			// There is a parameter direction, too   (Type.vector, "direction").
			// But it is ignored for talk calculation.
			
			Acquaintance acquaintance;
			// the acquaintance is kept by the humanoids only (until H3, StateAcquaintance / ISocial)
			if (stateSpeaker instanceof StateHumanoid && partner instanceof Humanoid)
				acquaintance = ((StateHumanoid) stateSpeaker).getAcquaintance((Humanoid) partner);
			else
				acquaintance = null;

			for (int i = 0; i < answers.size(); i++) {
				answer = getInstance().getObjectRequester().requestAnswer(token, answers.get(i), getInstance());
				manipulateAnswer(answer, acquaintance, stateSpeaker,  partner);
				hiddenWriteAccess.addAnswer(answer,  partner); 
			}

		}
		
	}
	
	
	private static void manipulateAnswer(IAnswer answer, Acquaintance acquaintance, final StateAnimal stateSpeaker,  final ISpeaking partner) {
		
		
		// TODO implement manipulateAnswer()
		// more complex, please
		// here only an example for an easy decision
		
		/*
		if (acquaintance.isAttributeValueLessThan(Acquaintance_Attribute.sympathy, AttributeArray.ATTRIBUTE_VALUE_MIDDLE) ) 
			answer.reduceToFactWithMinAccessCount();
		else if (acquaintance.isAttributeValueGreaterThan(Acquaintance_Attribute.sympathy, AttributeArray.ATTRIBUTE_VALUE_MIDDLE) ) 
			answer.sortBySource();
		else answer.reduceToFactWithMaxAccessCount();
		
		*/
	}

}
