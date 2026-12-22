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
import org.socialworld.attributes.PropertyProtection;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.ReturnCode;
import org.socialworld.knowledge.Acquaintance;
import org.socialworld.knowledge.AcquaintancePool;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.concrete.animals.ISocial;
import org.socialworld.tools.StringTupel;

/**
 * The add-on state of a being that knows others personally (interface ISocial, animal plan H3, 2026-12-22): its
 * acquaintances. Until H3 they were part of the main state of the human (StateHuman, then StateHumanoid); now every
 * animal can carry them.
 *
 * Acquaintances are not saved and have no table (save concept L11): a new state starts without acquaintances. Only the
 * main state (StateAnimal) writes, after it has checked its guard; therefore the writing method is package-private.
 */
public class StateAcquaintance extends State {

	private AcquaintancePool acquaintances = new AcquaintancePool();

	///////////////////////////////////////////////////////////////////////////////////////////
	//////////////////static instance for meta information    ///////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	private static StringTupel[] propertiesMetaInfos = new StringTupel[] {};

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

	private static StateAcquaintance objectNothing;

	public static StateAcquaintance getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new StateAcquaintance();
			objectNothing.setToObjectNothing();
		}
		return objectNothing;
	}

	public boolean checkIsObjectNothing() {
		return (this == objectNothing);
	}

	private StateAcquaintance() {
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	////////////////// creating instance for simulation    ///////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	public StateAcquaintance(SimulationObject object) {
		super(object);
	}

	/** no table: acquaintances are not saved, a new state starts without acquaintances */
	protected ReturnCode init() {
		return ReturnCode.success;
	}

	private StateAcquaintance(StateAcquaintance original, PropertyProtection protectionOriginal, IAccessToken token) {
		super(protectionOriginal, token);
	}

	protected void initPropertyName() {
		setPropertyName(PropertyName.stateAcquaintance);
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	/////////////////////////  implementing  ISavedValue  ////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	/** the copy carries no acquaintances: they are read only through getAcquaintance() */
	public State copyForProperty(IAccessToken token) {
		return new StateAcquaintance(this, getPropertyProtection(), token);
	}

	public ValueProperty getProperty(IAccessToken token, PropertyName propName, String valueName) {
		return ValueProperty.getInvalid();
	}

	/** nothing is set by property: the acquaintances change only through the main state */
	protected void setProperty(PropertyName propName, ValueProperty property) {
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	/////////////////////  acquaintances (written by StateAnimal only)  ///////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	final void addAcquaintance(Acquaintance acquaintance) {
		if (acquaintance != null) this.acquaintances.addAcquaintance(acquaintance);
	}

	/** @return a copy of the acquaintance with the partner, null if the partner is unknown */
	final Acquaintance getAcquaintance(ISocial partner) {
		Acquaintance acquaintance = this.acquaintances.getAcquaintance(partner);
		return (acquaintance == null) ? null : new Acquaintance(acquaintance);
	}
}
