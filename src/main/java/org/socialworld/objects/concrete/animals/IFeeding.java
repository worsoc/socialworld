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
package org.socialworld.objects.concrete.animals;

import org.socialworld.datasource.createObjects.DietCatalog;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;
import org.socialworld.objects.properties.IEatable;

/**
 * A being that eats only what its diet names (animal plan E3, 2026-12-21): the kinds of food of its DietSet. The
 * diet is fixed per species or group and comes from swcat_diet, not from rules; what a single being does when it is
 * hungry stays with its rules. A being without IFeeding eats everything eatable, as before.
 */
public interface IFeeding {

	/** @return the diet of the being: of its class or of the nearest class above it; null if swcat_diet has none */
	default DietSet getDietSet() {
		return DietCatalog.getInstance().dietOf(getClass());
	}

	/**
	 * Whether the eater eats the thing: it must be eatable, and for an IFeeding its kind of food must be in the diet.
	 * Without a diet (no swcat_diet, as in the tests without database) every eatable thing counts, as before IFeeding;
	 * a run cannot start with an empty swcat_diet, and a test checks that every class with IFeeding has a line in
	 * diet.csv.
	 *
	 * @param eater the being that would eat
	 * @param food  the thing it would eat
	 */
	static boolean eats(Object eater, SimulationObject food) {
		if (food == null || !food.isSimulationObject() || !(food instanceof IEatable)) return false;
		if (!(eater instanceof IFeeding)) return true;
		return eats(((IFeeding) eater).getDietSet(), food);
	}

	/**
	 * @param diet the diet of the eater, null for none: then every eatable thing counts
	 * @return whether a being with the diet eats the thing
	 */
	static boolean eats(DietSet diet, SimulationObject food) {
		if (food == null || !food.isSimulationObject() || !(food instanceof IEatable)) return false;
		if (diet == null) return true;
		FoodKind kind = ((IEatable) food).getFoodKind();
		return kind != null && diet.contains(kind);
	}
}
