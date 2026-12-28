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

import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Function;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.attributes.Position;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.percipience.SmellImpression;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.IAccessToken;
import org.socialworld.knowledge.FoodPlaces;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateAnimal;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.concrete.animals.IFeeding;

/**
 * What a state-to-action rule can ask about the being itself (concept food for the animals T-3, 2026-12-28): the list
 * own with searchesFood and chance, as the list sight of a reaction. A condition reads it as
 * {@code 1 own.searchesFood == 1}.
 * <p>
 * An animal without fitting food in its mouth searches: it goes a bit until it sees some (then the chain "fetch food"
 * goes on): in most searches towards what it smells (T-6a, 2026-12-28), without a smell sometimes towards where it once found
 * food itself (T-7, FoodPlaces), else in a drawn direction. It roams, it does not travel. From which hunger on it searches
 * is the matter of the rule of its character.
 */
public final class FoodSearch {

	/** 1 if the being takes with the mouth and has nothing in it that it eats, else 0; a human searches never */
	public static final String SEARCHES_FOOD = "searchesFood";
	/** a number 0 .. 999, drawn for every evaluation */
	public static final String CHANCE = "chance";
	/** the priority of the search in the rules: below eating (40) and food in sight (55) */
	public static final int PRIORITY = 35;

	/** so many of 10 searches follow the smell, if there is an impression */
	static final int FOLLOWS_SMELL_OF_10 = 7;

	private static final LongAdder searches = new LongAdder();
	private static final LongAdder remembered = new LongAdder();
	private static final LongAdder noted = new LongAdder();

	private FoodSearch() {
	}

	static Value ownOf(StateAnimal state) {
		return ownOf(searchesFood(state.getObject(), state.getInventoryItem(InventoryPlace.mouth)),
				ThreadLocalRandom.current().nextInt(1000));
	}

	static Value ownOf(boolean searchesFood, int chance) {
		ValueArrayList own = new ValueArrayList();
		own.add(new Value(Type.integer, SEARCHES_FOOD, searchesFood ? 1 : 0));
		own.add(new Value(Type.integer, CHANCE, chance));
		return new Value(Type.valueList, Value.VALUE_BY_NAME_OWN, own);
	}

	/** What draws a search: the direction, and whether it is a smell (else a memory). */
	record Pull(Vector direction, boolean bySmell) {
	}

	/** @return what draws the next search of the animal, null if its direction is to be drawn by chance */
	static Pull pullOf(StateAnimal state, IAccessToken token) {
		long now = ActualTime.inMilliseconds();
		SmellImpression smelled = state.getSmellImpression(token);
		FoodPlaces remembered = state.getFoodPlaces(token);
		if (smelled == null && remembered.size() == 0) return null;
		Position here = state.getObject().getPosition(token);
		ThreadLocalRandom random = ThreadLocalRandom.current();
		return pullOf(smelled, remembered, here.getX(token), here.getY(token), now, random.nextInt(10), random.nextDouble(),
				random.nextDouble());
	}

	/** The smell first; the memory only if there is no smell (concept 3.3a, T-7). @param chanceSmell 0 .. 9 */
	static Pull pullOf(SmellImpression smelled, FoodPlaces remembered, double x, double y, long now, int chanceSmell,
			double chanceMemory, double chanceBlur) {
		if (smelled != null && !smelled.isOver(now))
			return chanceSmell < FOLLOWS_SMELL_OF_10 ? new Pull(smelled.getDirection(), true) : null;
		Vector there = remembered.directionFrom(x, y, now, chanceMemory, chanceBlur);
		return there == null ? null : new Pull(there, false);
	}

	static boolean searchesFood(SimulationObject being, SimulationObject inMouth) {
		return being instanceof IFeeding && InventoryCalculator.takesWithTheMouth(being) && !IFeeding.eats(being, inMouth);
	}

	/**
	 * If the action is a search, it is counted for the lines SEARCH and SMELL, and the animal trusts less in a memory of
	 * the place where it is: it has no food in sight there (T-7, 2026-12-28).
	 */
	static void begin(AbstractAction action, Pull pull, StateAnimal state, HiddenAnimal hidden, IAccessToken token) {
		if (action.getMode() != ActionMode.walk || action.getPriority() != PRIORITY) return;
		searches.increment();
		if (pull != null) {
			if (pull.bySmell()) FoodSmell.countFollowed();
			else remembered.increment();
		}
		if (hidden == null || state.getFoodPlaces(token).size() == 0) return;
		Position here = state.getObject().getPosition(token);
		hidden.searchFoodFrom(here.getX(token), here.getY(token), ActualTime.inMilliseconds());
	}

	/** an animal has remembered where it found food, for the line SEARCH */
	static void countNoted() {
		noted.increment();
	}

	/** @return the free thing nearest to the seer that is in its diet, null if there is none (diagnosis, line HUNGRY) */
	static SimulationObject nearestFood(SimulationObject seer, Position from, Collection<? extends SimulationObject> things,
			Function<SimulationObject, Position> positionOf) {
		SimulationObject nearest = null;
		float best = Float.MAX_VALUE;
		for (SimulationObject thing : things) {
			if (SightInterest.foodValueOf(seer, thing) <= 0) continue;
			float distance = positionOf.apply(thing).getDistance(from);
			if (distance < best) {
				best = distance;
				nearest = thing;
			}
		}
		return nearest;
	}

	/**
	 * Diagnosis (run T-4, 2026-12-28): where a being is that searches, and how far away the next food for it lies, as
	 * {@code 10025 Chicken at (12.0, -3.5), hunger 8120, nearest food Grain 31533 at 7.4 m}. Nothing is decided by it.
	 *
	 * @param inMouth what it has in the mouth
	 * @param things  all things of the world
	 * @return null if it does not search because it has food in the mouth or takes with the hand
	 */
	public static String describeSearcher(IAccessToken token, SimulationObject being, int hunger, SimulationObject inMouth,
			Collection<? extends SimulationObject> things) {
		if (!searchesFood(being, inMouth)) return null;
		Position at = being.getPosition(token);
		SimulationObject food = nearestFood(being, at, things, thing -> thing.getPosition(token));
		return String.format(Locale.ROOT, "%d %s at (%.1f, %.1f), hunger %d, %s", being.getObjectID(),
				being.getClass().getSimpleName(), at.getX(token) / 1000.0, at.getY(token) / 1000.0, hunger,
				food == null ? "no food for it" : String.format(Locale.ROOT, "nearest food %s %d at %.1f m",
						food.getClass().getSimpleName(), food.getObjectID(), food.getPosition(token).getDistance(at) / 1000.0));
	}

	/**
	 * @return the diagnosis line of the last minute: searches the rules gave, how many of them followed a memory, and how
	 *         often an animal remembered a place where it took food
	 */
	public static String lineAndReset() {
		return "SEARCH: " + searches.sumThenReset() + ", remembered " + remembered.sumThenReset() + ", noted " + noted.sumThenReset();
	}
}
