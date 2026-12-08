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
package org.socialworld.attributes.properties;

import java.util.List;

import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.PropertyProtection;
import org.socialworld.attributes.SimProperty;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;
import org.socialworld.tools.StringTupel;

/**
 * The temperature of a surface as a set of {@link Temperature} values with their shares (appearance and features concept A2,
 * build plan B1.4, 2026-12-08). It is derived from the surface and not saved.
 */
public class TemperatureSet extends PropPortionSet {

///////////////////////////////////////////////////////////////////////////////////////////
//////////////////static instance for meta information    ///////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
		new StringTupel(new String[] {"Temperature", PropertyName.temperatureSet_mainTemperature.name(), PropertyName.temperatureSet_mainTemperature.toString()}),
		new StringTupel(new String[] {Type.valueList.getIndexWithSWTPraefix(), PropertyName.temperatureSet_temperatures.name(), PropertyName.temperatureSet_temperatures.toString()})
	};

	public static List<StringTupel> getPropertiesMetaInfos() {
		List<StringTupel> listOfPropertyMetaInfo = SimProperty.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
		return listOfPropertyMetaInfo;
	}

	public static String getSetsPropertyName() {
		return "Temperature";
	}

///////////////////////////////////////////////////////////////////////////////////////////
///////////// object nothing (abstract method from ISimProperty)    ///////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static TemperatureSet objectNothing;

	public static TemperatureSet getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new TemperatureSet();
			objectNothing.setToObjectNothing();
		}
		return objectNothing;
	}

	public boolean checkIsObjectNothing() {
		return (this == objectNothing);
	}

///////////////////////////////////////////////////////////////////////////////////////////
//////////////////creating instance for simulation    ///////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private TemperatureSet(TemperatureSet original, PropertyProtection protectionOriginal, IAccessToken token) {
		super(original, protectionOriginal, token);
	}

	public TemperatureSet() {
		super();
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    ISavedValue  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	@Override
	public SimProperty copyForProperty(IAccessToken token) {
		return new TemperatureSet(this, getPropertyProtection(), token);
	}

	@Override
	public ValueProperty getProperty(IAccessToken token, PropertyName propName, String valueName) {
		switch (propName) {
		case temperatureSet_mainTemperature:
			return new ValueProperty(Type.enumProp, valueName, getMain());
		case temperatureSet_temperatures:
			return new ValueProperty(Type.valueList, valueName, getObjectsAsValueArrayList());
		default:
			return super.getProperty(token, propName, valueName);
		}
	}

}
