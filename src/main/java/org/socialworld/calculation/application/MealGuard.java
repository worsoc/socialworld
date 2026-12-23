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

import org.socialworld.actions.ActionMode;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.IFeeding;
import org.socialworld.objects.properties.IDrinkable;

/**
 * The guard of a meal (animal plan E3.1, 2026-12-23): the State2Action rule fires on hunger alone; with nothing in the
 * mouth that the being eats (or drinks) it becomes no action instead of an eat (drink) that aborts at once. Bringing
 * food into the mouth is the meal of the routines (B10, routinen_aktionsketten_konzept.md), which replaces this guard;
 * until then an animal gets food into its mouth by taking it (E3.2, E3.4). The abort in ActionBodilyFunction stays
 * as a net.
 */
final class MealGuard {

	private MealGuard() {
	}

	/** @return whether an action of that mode can start with that thing in the mouth; true for every other mode */
	static boolean canStart(ActionMode mode, Object actor, SimulationObject inMouth) {
		if (mode == null) return true;
		switch (mode) {
		case eat:
			return IFeeding.eats(actor, inMouth);
		case drink:
			return inMouth != null && inMouth.isSimulationObject() && inMouth instanceof IDrinkable;
		default:
			return true;
		}
	}
}
