/*
 * Social World
 * Copyright (C) 2024  Mathias Sikos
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

import java.util.List;

import org.socialworld.calculation.PropertyUsingAs;
import org.socialworld.calculation.SimulationCluster;

/**
 * The interface IAccessToken is the access concept of the simulation for reading properties.
 *
 * Every part of the simulation that reads properties of simulation objects, states or values
 * holds its own access token (AccessTokenAction, AccessTokenSimulationObject, AccessTokenExpression, ...).
 * A token names the simulation cluster it belongs to (SimulationCluster).
 * The cluster determines the purposes (PropertyUsingAs) for which the token's owner may use a property.
 *
 * Properties (ValueProperty) can be protected (PropertyProtection). A protected property is only handed out
 * if the token is valid and its purposes match those of the property. Otherwise the caller gets an invalid value.
 *
 * By default a token is without restrictions; a token can override isWithoutRestrictions().
 */
public interface IAccessToken {

	public boolean isValid();
	
	//default public SimulationCluster getSimulationCluster() {return SimulationCluster.expressionEvaluate;}
	public SimulationCluster getSimulationCluster();
	
	// DEFAULT_INTERFACE_METHOD
	default  List<PropertyUsingAs> getPossibleUsingAs() {return getSimulationCluster().getPossibleUsingAs();}
	//List<PropertyUsingAs> getPossibleUsingAs();
	
	default boolean isWithoutRestrictions() {return true;}
	//boolean isWithoutRestrictions();
	
}
