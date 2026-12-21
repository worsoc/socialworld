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
package org.socialworld.objects.concrete.eatable.fruits;

import org.socialworld.objects.concrete.eatable.Fruit;
import org.socialworld.objects.enums.EnumFood;
import org.socialworld.objects.properties.ICountable;
import org.socialworld.objects.properties.IPerishable;

/**
 * A handful of bilberries from the heath; they stain mouth and fingers.
 * A species of the order berry (FRUIT_BERRY, since 2026-12).
 */
public class Bilberry extends Fruit implements IPerishable, ICountable {

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public Bilberry() {
		super();
		belongsTo = EnumFood.Bilberry;
		setLevelObjectSearch(9 /* base 9: 0.2 meters */ , 6 /* base 25: 0.26 meters */);
	}

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    abilities (constant values for now)   ///////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	// as food: temperature in degrees Celsius, consistence and firmness 0 .. 100
	public float getTemperature() {return 18; }
	public float getConsistence() {return 20; }
	public float getFirmness() {return 15; }

	public float getShelfLife() {return 4; }
	public int getCount() {return 60; }

}
