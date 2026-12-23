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
package org.socialworld.workbench.act;

import org.socialworld.actions.ActionMode;
import org.socialworld.attributes.Attribute;
import org.socialworld.core.Simulation;
import org.socialworld.objects.Animal;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.SimulationObject;
import org.socialworld.propertyChange.ListenedMap;

/**
 * A divine intervention for the dashboard: every human, and since animal plan E2.5 (2026-12-23) every animal, who
 * sleeps or eats stops doing so,
 * and its tiredness and hunger are set low, so that it does not go back to bed or to the table at once.
 * Meant to see actions and reactions instead of sleeping and eating; it overrides tiredness and hunger.
 * The attribute matrix pulls both back to the band of the character later.
 */
public final class NeedsReset {

	public static final int TIREDNESS = 2000;
	public static final int HUNGER = 2000;
	/** Humans have the IDs of the first band of ObjectMaster. */
	static final int MAX_HUMAN_ID = 999;

	/** What was done. */
	public static final class Result {
		private final int countWoken;
		private final int countFromTheTable;
		private final int animalsWoken;
		private final int animalsFromTheTable;

		Result(int countWoken, int countFromTheTable) {
			this(countWoken, countFromTheTable, 0, 0);
		}

		/** the counts of humans and animals together, and those of the animals alone */
		Result(int countWoken, int countFromTheTable, int animalsWoken, int animalsFromTheTable) {
			this.countWoken = countWoken;
			this.countFromTheTable = countFromTheTable;
			this.animalsWoken = animalsWoken;
			this.animalsFromTheTable = animalsFromTheTable;
		}

		public int getCountWoken() {
			return countWoken;
		}

		public int getCountFromTheTable() {
			return countFromTheTable;
		}

		public int getAnimalsWoken() {
			return animalsWoken;
		}

		public int getAnimalsFromTheTable() {
			return animalsFromTheTable;
		}

		@Override
		public String toString() {
			return countWoken + " geweckt, " + countFromTheTable + " vom Essen geholt (davon Tiere: " + animalsWoken
					+ " geweckt, " + animalsFromTheTable + " vom Essen geholt)";
		}
	}

	private NeedsReset() {
	}

	/** @return true for the modes this intervention ends: sleep and eat */
	static boolean isEnded(ActionMode mode) {
		return mode == ActionMode.sleep || mode == ActionMode.eat;
	}

	/**
	 * Ends sleeping and eating of all humans and animals and sets their tiredness and hunger to 2000.
	 * Those who do something else are not touched. Only to be called after the simulation has created its objects.
	 */
	public static Result endSleepingAndEating() {
		AccessTokenAct token = AccessTokenAct.getValid();
		ListenedMap<Humanoid> humanoids = Simulation.getInstance().getObjectMaster().getHumanoids();
		ListenedMap<Animal> animals = Simulation.getInstance().getObjectMaster().getAnimals();

		int[] humans = new int[2];
		for (int id = 1; id <= MAX_HUMAN_ID; id++) {
			Humanoid humanoid = humanoids.get(id);
			if (humanoid != null) count(humans, end(humanoid, token));
		}
		// the animals without the humanoids (ObjectMaster.getAnimals)
		int[] beasts = new int[2];
		animals.forEach((id, animal) -> {
			if (animal != null) count(beasts, end(animal, token));
		});
		return new Result(humans[0] + beasts[0], humans[1] + beasts[1], beasts[0], beasts[1]);
	}

	private static void count(int[] counts, ActionMode ended) {
		if (ended == ActionMode.sleep) counts[0]++;
		else if (ended == ActionMode.eat) counts[1]++;
	}

	/** @return the mode that was ended (sleep or eat), null if nothing was ended */
	private static ActionMode end(SimulationObject being, AccessTokenAct token) {
		ActionMode mode = being.getRunningActionMode(token);
		if (!isEnded(mode)) return null;

		// the action handler ends it at its next second, as with "Aktion beenden" in the ACT window
		if (!being.stopActualAction(token)) return null;
		being.setAttributeFromOutside(token, Attribute.tiredness, TIREDNESS);
		being.setAttributeFromOutside(token, Attribute.hunger, HUNGER);
		return mode;
	}
}
