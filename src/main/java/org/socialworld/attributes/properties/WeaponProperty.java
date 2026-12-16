/*
 * Social World
 * Copyright (C) 2015  Mathias Sikos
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

import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.functions.FunctionMXplusN;
import org.socialworld.collections.ValueArrayList;

/**
 * The class WeaponProperty describes properties of simulation objects
 *   with regard to their use as a weapon.
 *
 * These properties are:
 * - hardness
 * - sharpness
 *
 *   Since 2026-11-27 the mass is that of the object itself (mass concept D9), no longer part of the weapon property.
 *
 *   Based on these properties, the weapon's effect on the target of the attack is determined.
 *
 *   In addition, the class holds a linear function
 *     with which (depending on the intensity of the attack)
 *     it can be determined whether the target object's (armour) protection is overcome.
 *     Only if the threshold of the target's protection is overcome
 *       can the weapon have its effect on the target.
 *
 *   The method getOvercomeThresholdForIntensity(float intensity) returns, based on the intensity, the threshold
 *    that is overcome.
 *   So if the target's protection is less than or equal to the function's result, the armour is considered overcome.
 *
 *   Instead of calculating the threshold here, the function itself can also be requested.
 *   It is returned by the method getFunctionForThresholdOvercomeProtection().
 *
 *   The method getAsValues() provides the properties hardness and sharpness
 *       as a ValueArrayList and thus as arguments for the calculation methods of the calculation classes.
 *
 * @author Mathias Sikos
 *
 */
public class WeaponProperty {
	private float hardness;
	private float sharpness;
	
	private FunctionMXplusN thresholdOvercomeProtectionByIntensity;
	
	public WeaponProperty(float hardness, float sharpness,
			FunctionMXplusN overcomeProtection) {
		
		this.hardness = hardness;
		this.sharpness = sharpness;
		
		this.thresholdOvercomeProtectionByIntensity = overcomeProtection;
	}
	
	public WeaponProperty(FunctionMXplusN overcomeProtection) {
		
		this.thresholdOvercomeProtectionByIntensity = overcomeProtection;
	}
	
	public FunctionMXplusN getFunctionForThresholdOvercomeProtection() {
		return this.thresholdOvercomeProtectionByIntensity;
	}
	
	public float getHardness() { return this.hardness; }
	public float getSharpness() { return this.sharpness; }

	public ValueArrayList getAsValues() {
		ValueArrayList result;
		
		result = new ValueArrayList();
		
		result.add( new Value(Type.floatingpoint, Value.VALUE_BY_NAME_WEAPON_HARDNESS, hardness));
		result.add( new Value(Type.floatingpoint, Value.VALUE_BY_NAME_WEAPON_SHARPNESS, sharpness));
		
		return result;
	}
	
	public float getOvercomeThresholdForIntensity(float intensity) {
		return thresholdOvercomeProtectionByIntensity.calculateFloatingPoint(intensity);
	}
	
	
}
