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

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.properties.IEatable;

/**
 * Where the next thing to eat is in the own inventory (eating, level 1, step 1, 2026-12-16): before a meal it goes
 * into the mouth with the actions that exist (getItemFromInventory into a hand, setItemToInventory from the hand to
 * the mouth). The search is the same for every being, so it is code, not a rule.
 * <p>
 * Order: first the hands (right, then left), then the other places in the order of InventoryPlace, then the contents
 * of the containers on these places, in the same order. Only one level: a container inside a container is not
 * searched, as getItemFromInventory takes only from a container on a place. Only IEatable: liquids are drinkable,
 * not eatable. The mouth is not searched: what is there is eaten anyway.
 */
public final class FoodInInventory {

	/** where the food is */
	public enum Where {
		/** nothing eatable found */
		nowhere,
		/** in a hand: only setItemToInventory to the mouth */
		hand,
		/** on a place of the inventory: getItemFromInventory, then setItemToInventory */
		place,
		/** in a container on a place: getItemFromInventory, then setItemToInventory */
		container
	}

	private static final FoodInInventory NOTHING = new FoodInInventory(NoSimulationObject.getObjectNothing(),
			Where.nowhere, InventoryPlace.noWhere);

	/** the food, NoSimulationObject if nothing was found */
	public final SimulationObject food;
	public final Where where;
	/** the place of the food, or of the container it is in; noWhere if nothing was found */
	public final InventoryPlace place;

	private FoodInInventory(SimulationObject food, Where where, InventoryPlace place) {
		this.food = food;
		this.where = where;
		this.place = place;
	}

	public boolean isFound() {
		return this.where != Where.nowhere;
	}

	/**
	 * @param itemOn   what is on a place of the being (NoSimulationObject if nothing)
	 * @param contents what is inside a thing (an empty list if nothing or if it is no container)
	 * @return the first eatable thing in the order of the class comment, or one that is not found
	 */
	static FoodInInventory find(Function<InventoryPlace, SimulationObject> itemOn,
			Function<SimulationObject, List<SimulationObject>> contents) {
		return find(itemOn, contents, thing -> true);
	}

	/**
	 * @param eats whether the being eats an eatable thing (IFeeding.eats, animal plan E4, 2026-12-21); a thing it does
	 *             not eat is passed over as if it were not eatable
	 * @return the first eatable thing the being eats, in the order of the class comment, or one that is not found
	 */
	static FoodInInventory find(Function<InventoryPlace, SimulationObject> itemOn,
			Function<SimulationObject, List<SimulationObject>> contents, Predicate<SimulationObject> eats) {
		return findThing(itemOn, contents, thing -> thing instanceof IEatable && eats.test(thing));
	}

	/**
	 * The same search for any thing (routines S2.6, 2026-12-27), e.g. a tool of a chain.
	 *
	 * @param wanted whether a thing is what is looked for
	 */
	static FoodInInventory findThing(Function<InventoryPlace, SimulationObject> itemOn,
			Function<SimulationObject, List<SimulationObject>> contents, Predicate<SimulationObject> wanted) {
		for (InventoryPlace hand : new InventoryPlace[] {InventoryPlace.rightHand, InventoryPlace.leftHand}) {
			if (isWanted(itemOn.apply(hand), wanted)) return new FoodInInventory(itemOn.apply(hand), Where.hand, hand);
		}
		for (InventoryPlace place : InventoryPlace.values()) {
			if (!isSearchedPlace(place)) continue;
			if (isWanted(itemOn.apply(place), wanted)) return new FoodInInventory(itemOn.apply(place), Where.place, place);
		}
		for (InventoryPlace place : InventoryPlace.values()) {
			if (place == InventoryPlace.noWhere || place == InventoryPlace.mouth) continue;
			SimulationObject thing = itemOn.apply(place);
			if (thing == null || !thing.isSimulationObject()) continue;
			for (SimulationObject inside : contents.apply(thing)) {
				if (isWanted(inside, wanted)) return new FoodInInventory(inside, Where.container, place);
			}
		}
		return NOTHING;
	}

	/** the places searched after the hands: all but noWhere, the hands and the mouth */
	private static boolean isSearchedPlace(InventoryPlace place) {
		return place != InventoryPlace.noWhere && place != InventoryPlace.mouth && !place.isHand();
	}

	private static boolean isWanted(SimulationObject thing, Predicate<SimulationObject> wanted) {
		return thing != null && thing.isSimulationObject() && wanted.test(thing);
	}
}
