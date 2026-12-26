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

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.EventType;
import org.socialworld.datasource.pool.EventReactionFamily;
import org.socialworld.objects.Item;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.IFeeding;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;
import org.socialworld.objects.properties.IEatable;

/**
 * Why a being may react to another one it sees (animal plan E2.4b, 2026-12-22). Every object is seen in turn, so the
 * events of the family creatureInSight get into the reaction queue only if at least one interest of the seer holds
 * for the one seen; the reaction gets the values of all interests as the value list sight.
 * <p>
 * A new interest (since E3.4 food, later a known face ...) is one more constant here: the filter in ActionCreator and the list sight
 * take it without change. An interest that always holds switches the filter off for what it covers.
 */
enum SightInterest {

	/** hunter or prey (E2.3): threat and preyValue from PredationView */
	predation {
		@Override
		boolean holds(SimulationObject seer, SimulationObject seen) {
			return PredationView.of(seer, seen).matters();
		}

		@Override
		void addValues(SimulationObject seer, SimulationObject seen, ValueArrayList sight) {
			PredationView view = PredationView.of(seer, seen);
			sight.add(new Value(Type.integer, PredationView.THREAT, view.threat));
			sight.add(new Value(Type.integer, PredationView.PREY_VALUE, view.preyValue));
		}
	},

	/**
	 * free food (animal plan E3.4, 2026-12-25): a thing that lies free and that the seer eats; foodValue = the share
	 * of its kind of food in the seer's diet × 100, on the scale of preyValue
	 */
	food {
		@Override
		boolean holds(SimulationObject seer, SimulationObject seen) {
			return foodValueOf(seer, seen) > 0;
		}

		@Override
		void addValues(SimulationObject seer, SimulationObject seen, ValueArrayList sight) {
			sight.add(new Value(Type.integer, FOOD_VALUE, foodValueOf(seer, seen)));
		}
	};

	/** the name of the value of free food in the list sight */
	static final String FOOD_VALUE = "foodValue";

	/** the name of the value list in the arguments of a reaction; a condition reads it as {@code sight.threat} */
	static final String SIGHT = Value.VALUE_BY_NAME_SIGHT;

	/** the events of "a being in sight": the event types of the family creatureInSight */
	static final Set<EventType> SIGHT_EVENTS = Collections
			.unmodifiableSet(EnumSet.copyOf(EventReactionFamily.creatureInSight.getEventTypes()));

	/**
	 * @return the share of the kind of food of the one seen in the diet of the seer × 100; 0 if the one seen is no
	 *         eatable thing lying free, if the seer has no diet (no IFeeding, or no swcat_diet as in the tests) or does
	 *         not eat that kind
	 */
	static int foodValueOf(SimulationObject seer, SimulationObject seen) {
		if (seer == null || seen == null || seer == seen) return 0;
		if (!(seen instanceof Item) || !(seen instanceof IEatable) || !(seer instanceof IFeeding)) return 0;
		DietSet diet = ((IFeeding) seer).getDietSet();
		FoodKind kind = ((IEatable) seen).getFoodKind();
		if (diet == null || kind == null) return 0;
		int share = diet.getShare(kind);
		if (share <= 0 || !InventoryCalculator.liesFree(seen)) return 0;
		return share * PredationView.SCALE;
	}

	/** @return whether the interest holds for the pair; seer and seen are neither null nor the same */
	abstract boolean holds(SimulationObject seer, SimulationObject seen);

	/** adds the values of the interest to the list sight, also when the interest does not hold (then 0) */
	abstract void addValues(SimulationObject seer, SimulationObject seen, ValueArrayList sight);

	static boolean isSightEvent(EventType type) {
		return SIGHT_EVENTS.contains(type);
	}

	/**
	 * @return whether the seer may react to the one seen: at least one interest holds; never for itself or for
	 *         nothing
	 */
	static boolean anyHolds(SimulationObject seer, SimulationObject seen) {
		if (seer == null || seen == null || seer == seen) return false;
		for (SightInterest interest : values()) {
			if (interest.holds(seer, seen)) return true;
		}
		return false;
	}

	/**
	 * The diagnosis of the filter (routines stage 1, 2026-12-26): why no interest holds, or which one holds first, for
	 * the line SIGHT. Follows the same checks as holds; only for the counts, never for a decision.
	 *
	 * @return "predation" or "food" if that interest holds; else "being" (a being without hunter or prey),
	 *         "notEatable" (a thing one cannot eat), "eatsNothing" (the seer has no diet), "notInDiet", "notFree"
	 */
	static String reasonOf(SimulationObject seer, SimulationObject seen) {
		if (seer == null || seen == null || seer == seen) return "nothing";
		if (predation.holds(seer, seen)) return "predation";
		if (food.holds(seer, seen)) return "food";
		if (!(seen instanceof Item)) return "being";
		if (!(seen instanceof IEatable)) return "notEatable";
		DietSet diet = seer instanceof IFeeding ? ((IFeeding) seer).getDietSet() : null;
		if (diet == null) return "eatsNothing";
		FoodKind kind = ((IEatable) seen).getFoodKind();
		if (kind == null || diet.getShare(kind) <= 0) return "notInDiet";
		return "notFree";
	}

	/** @return the value list sight with the values of all interests */
	static Value sightOf(SimulationObject seer, SimulationObject seen) {
		ValueArrayList sight = new ValueArrayList();
		for (SightInterest interest : values()) interest.addValues(seer, seen, sight);
		return new Value(Type.valueList, SIGHT, sight);
	}
}
