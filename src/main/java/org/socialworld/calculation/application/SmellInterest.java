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
package org.socialworld.calculation.application;

import org.socialworld.objects.SimulationObject;

/**
 * Why a smell matters to a being (2026-12-28), as SightInterest for the sight. A smell goes the ways of every event,
 * influence and reaction; the interests decide how far. Every free thing smells once a minute, so what matters to nobody
 * must not use up the cooldowns that all events share.
 * <p>
 * Today there is the food, which only leaves an impression. An interest that affects the being (a stench that spoils the
 * mood or drives away) is one more constant with affectsTheBeing = true, with its rules for influence and reaction.
 */
public enum SmellInterest {

	/** food for an animal that searches: it leaves an impression (SmellImpression), the next search uses it */
	food(false) {
		@Override
		boolean holds(SimulationObject being, SimulationObject inMouth, SimulationObject thing) {
			return FoodSearch.searchesFood(being, inMouth) && SightInterest.foodValueOf(being, thing) > 0;
		}
	};

	private final boolean affectsTheBeing;

	SmellInterest(boolean affectsTheBeing) {
		this.affectsTheBeing = affectsTheBeing;
	}

	/** @return whether the interest holds for the being, with that in its mouth, and the thing that smells */
	abstract boolean holds(SimulationObject being, SimulationObject inMouth, SimulationObject thing);

	/** @return whether the smell may change attributes and knowledge and trigger a reaction: an interest that does so holds */
	public static boolean anyAffects(SimulationObject being, SimulationObject inMouth, SimulationObject thing) {
		if (being == null || thing == null || being == thing) return false;
		for (SmellInterest interest : values()) {
			if (interest.affectsTheBeing && interest.holds(being, inMouth, thing)) return true;
		}
		return false;
	}
}
