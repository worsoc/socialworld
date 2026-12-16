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
package org.socialworld.objects.properties;

import org.socialworld.attributes.properties.WeaponProperty;
import org.socialworld.objects.NoSimulationObject;

/**
 * The interface IWeapon defines the methods for determining the weapon property of simulation objects.
 * Every simulation object (especially an item)
 *  that can be used as a weapon implements this interface.
 * Since the methods return an object of the class WeaponProperty,
 *  objects with a weapon property must have the corresponding values of WeaponProperty.
 *
 * The methods return the description for the following ways of using the weapon:
 *  - stab (a stretching movement of the arm)
 *  - club (striking down with both hands, a movement from above onto the opponent)
 *  - stroke (a swinging movement of the arm from the side)
 *  - backhand stroke (a swinging movement of the arm from the other side)
 *
 * @author Mathias Sikos
 *
 */
public interface IWeapon {
	
	public static final String NAME = "IWeapon";

	public abstract WeaponProperty getStabProperties();
	public abstract WeaponProperty getClubProperties();
	public abstract WeaponProperty getStrokeProperties();
	public abstract WeaponProperty getBackhandProperties();
	
	// F1 (2026-11-23): a real weapon is not nothing; only NoIWeapon is (before, both were the wrong way round)
	public default boolean isObjectNothing() {return false;}
	
	static final IWeapon objectNothing = new NoIWeapon();

	public static IWeapon getObjectNothing() {
		return objectNothing;
	}
	
	static class NoIWeapon extends NoSimulationObject implements IWeapon {
		
		public boolean isObjectNothing() {
			return true;
		}
		public WeaponProperty getStabProperties() {
			return null;
		}
		public WeaponProperty getClubProperties() {
			return null;
		}
		public WeaponProperty getStrokeProperties() {
			return null;
		}
		public WeaponProperty getBackhandProperties() {
			return null;
		}

	}

}
