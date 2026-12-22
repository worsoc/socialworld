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

import java.util.List;

import org.socialworld.attributes.PropertyName;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.IEventParam;
import org.socialworld.knowledge.Acquaintance;
import org.socialworld.knowledge.IAnswer;
import org.socialworld.objects.concrete.animals.ISocial;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.objects.concrete.animals.Mammal;
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.tools.StringTupel;

/**
 * The humanoids (animal plan H1, 2026-12-22): the human and the other speaking, human-like peoples (elf, dwarf ...).
 * Upright, two hands, they talk, know each other and hold things. Their main state is StateHumanoid; what was the
 * human's alone until H1 (talk, acquaintance, the colours of skin, hair, beard and eyes) is here now. They are of
 * the object type humanoid (SimulationObject_Type.humanoid, called human until H1).
 *
 * Humanoid means the human-like beings that speak, NOT the apes: the humanoids are a group of the mammals of their
 * own (group 1, order 1/1 for all peoples, the human 1/1/1), next to the primates (group 2: monkeys and great apes,
 * chimpanzee, gorilla, orangutan ...). So the class does not extend Primate, and ALL_PRIMATES holds no human.
 *
 * @author Mathias Sikos
 */
@ModifiedByDeveloper
public abstract class Humanoid extends Mammal implements ISpeaking, ISocial {

	private StateHumanoid state;

///////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////meta information    ////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
		} ;

	public static List<StringTupel> getPropertiesMetaInfos() {
		List<StringTupel> listOfPropertyMetaInfo = Mammal.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
		return listOfPropertyMetaInfo;
	}

	private static PropertyName[] usedStateAppearanceColourPropertyNames = new PropertyName[] {
			PropertyName.stateAppearance_colourHead,
			PropertyName.stateAppearance_colourBreast,
			PropertyName.stateAppearance_colourBack,
			PropertyName.stateAppearance_colourTail,
			PropertyName.stateAppearance_colourLegs,
			PropertyName.stateAppearance_colourArms,
			PropertyName.stateAppearance_colourSkin,
			PropertyName.stateAppearance_colourHair,
			PropertyName.stateAppearance_colourBeard,
			PropertyName.stateAppearance_colourEye
	};

	private static byte[] stateAppearanceMainColourCalculationColourSetsShares = new byte[] {
			10,
			15,
			20,
			0,
			35,
			20,
			0,
			0,
			0,
			0
	};

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public Humanoid() {
		super();
		belongsTo = EnumMammal.Humanoid;
	}

	protected SimulationObject_Type getSimObjectType() {
		return SimulationObject_Type.humanoid;
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    STATE       //////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	protected void assignState(StateSimulationObject state) {
		super.assignState(state);
		if (checkIsMyState(state) ) this.state = (StateHumanoid) state;
	}

	public PropertyName[] getUsedStateAppearanceColourPropertyNames() {
		return usedStateAppearanceColourPropertyNames;
	}

	public byte[] getStateAppearanceMainColourCalculationColourSetsShares() {
		return stateAppearanceMainColourCalculationColourSetsShares;
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    TALK       ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	// ISpeaking (animal plan H2, 2026-12-22): the talks are in the add-on state StateTalk, read through StateAnimal

	protected List<State> createAddOnStates() {
		List<State> result = super.createAddOnStates();
		result.add(getInitState(StateTalk.class.getName()));
		// ISocial (animal plan H3, 2026-12-22): the acquaintances are in the add-on state StateAcquaintance
		result.add(getInitState(StateAcquaintance.class.getName()));
		return result;
	}

	final public String getSentence(ISpeaking partner, Talk_SentenceType type) {
		return this.state.findSentence( partner,  type);
	}

	final public String getLastSaidSentence() {
		return this.state.getLastSaidSentence();
	}

	final public List<IAnswer> getAnswersForQuestion(String question) {
		// no copy
		// because a new answer is created in method KnowledgePool.getAnswerForQuestion()
		return this.state.getAnswersForQuestion(question);
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    KNOWLEDGE  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	final public Acquaintance getAcquaintance(ISocial partner) {
		return this.state.getAcquaintance(partner);
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    PROPERTY LIST  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public void requestPropertyList(IAccessToken token, IEventParam paramObject) {

		super.requestPropertyList(token, paramObject);

		ValueArrayList propertiesAsValueList = new ValueArrayList();
		paramObject.answerPropertiesRequest(propertiesAsValueList);

	}
}
