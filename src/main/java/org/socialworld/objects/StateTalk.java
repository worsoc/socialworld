/*
 * Social World
 * Copyright (C) 2026  Mathias Sikos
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

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.PropertyProtection;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.conversation.Talk;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.ReturnCode;
import org.socialworld.knowledge.IAnswer;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.tools.StringTupel;

/**
 * The add-on state of a being that speaks (interface ISpeaking, animal plan H2, 2026-12-22): its talks, one per
 * partner, and the sentence it said last. Until H2 this was part of the main state of the human (StateHuman, then
 * StateHumanoid); now every animal can carry it, e.g. a speaking dragon later.
 *
 * Talks are not saved and have no table: a new state starts without talks. Only the main state (StateAnimal) writes,
 * after it has checked its guard; therefore the writing methods are package-private.
 */
public class StateTalk extends State {

	private ArrayList<Talk> talks = new ArrayList<Talk>();
	private String lastSaidSentence;

	///////////////////////////////////////////////////////////////////////////////////////////
	//////////////////static instance for meta information    ///////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
			new StringTupel(Type.string.getIndexWithSWTPraefix(), PropertyName.stateTalk_lastSaidSentence.name())};

	private static StringTupel[] propMethodsMetaInfos = new StringTupel[] {} ;

	public static List<StringTupel> getPropertiesMetaInfos() {
		List<StringTupel> listOfPropertyMetaInfo = State.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
		return listOfPropertyMetaInfo;
	}

	public static List<StringTupel> getPropMethodsMetaInfos() {
		List<StringTupel> listOfPropMethodMetaInfo = State.getPropMethodsMetaInfos();
		for (int indexAdd = 0; indexAdd < propMethodsMetaInfos.length; indexAdd++) {
			listOfPropMethodMetaInfo.add(propMethodsMetaInfos[indexAdd]);
		}
		return listOfPropMethodMetaInfo;
	}

	private static KnowledgeFact_Criterion[] resultingKFCs = new KnowledgeFact_Criterion[] {
		};

	public static List<KnowledgeFact_Criterion> getResultingKFCs() {
		List<KnowledgeFact_Criterion> listOfResultingKFCs = State.getResultingKFCs();
		for (int indexAdd = 0; indexAdd < resultingKFCs.length; indexAdd++) {
			listOfResultingKFCs.add(resultingKFCs[indexAdd]);
		}
		return listOfResultingKFCs;
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	///////////// object nothing (abstract method from ISimProperty)    ///////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	private static StateTalk objectNothing;

	public static StateTalk getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new StateTalk();
			objectNothing.setToObjectNothing();
		}
		return objectNothing;
	}

	public boolean checkIsObjectNothing() {
		return (this == objectNothing);
	}

	private StateTalk() {
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	////////////////// creating instance for simulation    ///////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	public StateTalk(SimulationObject object) {
		super(object);
	}

	/** no table: talks are not saved, a new state starts without talks */
	protected ReturnCode init() {
		return ReturnCode.success;
	}

	private StateTalk(StateTalk original, PropertyProtection protectionOriginal, IAccessToken token) {
		super(protectionOriginal, token);
		this.lastSaidSentence = original.lastSaidSentence;
	}

	protected void initPropertyName() {
		setPropertyName(PropertyName.stateTalk);
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	/////////////////////////  implementing  ISavedValue  ////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	public State copyForProperty(IAccessToken token) {
		return new StateTalk(this, getPropertyProtection(), token);
	}

	public ValueProperty getProperty(IAccessToken token, PropertyName propName, String valueName) {
		switch (propName) {
		case stateTalk_lastSaidSentence:
			return new ValueProperty(Type.string, valueName, this.lastSaidSentence);
		default:
			return ValueProperty.getInvalid();
		}
	}

	/** nothing is set by property: the talks change only through the main state */
	protected void setProperty(PropertyName propName, ValueProperty property) {
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	/////////////////////////  talks (written by StateAnimal only)  ///////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	final void setTalks(ArrayList<Talk> talks) {
		this.talks = talks;
	}

	final void addSentence(ISpeaking partner, Talk_SentenceType type, String sentence) {
		Talk talk = findOrStartTalk(partner);
		if (talk != null) talk.addSentence(sentence, type);
	}

	final void addAnswer(IAnswer answer, ISpeaking partner) {
		Talk talk = findOrStartTalk(partner);
		if (talk != null) talk.addAnswer(answer);
	}

	final void setLastSaidSentence(String sentence) {
		this.lastSaidSentence = sentence;
	}

	/** @return the sentence said last, null if nothing has been said yet */
	final String getLastSaidSentence() {
		return (lastSaidSentence == null) ? null : new String(lastSaidSentence);
	}

	/**
	 * @return the next sentence of the type in the talk with the partner (partner null: the first talk);
	 *         null if there is no such talk or no such sentence (2026-12-22: before, an exception)
	 */
	final String findSentence(ISpeaking partner, Talk_SentenceType type) {
		ListIterator<Talk> iterator;
		Talk talk;
		String sentence = null;

		iterator = talks.listIterator();

		if (partner == null) {

			if (!talks.isEmpty()) sentence = talks.get(0).getSentence(type);

		}
		else while (iterator.hasNext()) {
			talk = iterator.next();
			if (talk.getPartner() == partner) {
				sentence = talk.getSentence(type);
				if (sentence == null) iterator.remove();
				break;
			}
		}
		return (sentence == null) ? null : new String(sentence);
	}

	/**
	 * @return the talk with the partner; a new one if there is none yet (2026-12-22: before, the first talk, i.e. the
	 *         sentence went to another partner, or an exception without talks); partner null: the first talk, null
	 *         without talks
	 */
	private Talk findOrStartTalk(ISpeaking partner) {
		if (partner == null) {
			return talks.isEmpty() ? null : talks.get(0);
		}
		for (Talk talk : talks) {
			if (talk.getPartner() == partner) {
				return talk;
			}
		}
		Talk talk = new Talk(partner);
		talks.add(talk);
		return talk;
	}
}
