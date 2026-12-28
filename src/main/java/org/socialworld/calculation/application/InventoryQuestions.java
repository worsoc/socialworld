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
import java.util.List;
import java.util.function.Function;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.ContainerContent;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.attributes.Position;
import org.socialworld.core.IAccessToken;
import org.socialworld.objects.Animal;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.IFeeding;
import org.socialworld.objects.concrete.containers.Purse;
import org.socialworld.objects.concrete.valuables.Valuable;
import org.socialworld.objects.properties.IEatable;

/**
 * What a routine asks about the inventory of its being (routines stage 2, S2.6, F2, 2026-12-27): the conditions of
 * the chains, where a thing of a kind is, and the place for a step that leaves it open. It only reads. Changing the
 * inventory stays with the actions and the InventoryCalculator.
 * <p>
 * The inventory is read in the cluster inventory, as the InventoryCalculator does; only a valid token of the cluster
 * core gets an answer (as startPutToInventory).
 */
public final class InventoryQuestions {

	private static final AccessTokenInventoryCalculator token = AccessTokenInventoryCalculator.getValid();

	/** where a thing from the hand is stored first; after that come the containers */
	private static final InventoryPlace[] STORE = {InventoryPlace.belt1, InventoryPlace.belt2, InventoryPlace.belt3,
			InventoryPlace.back};
	private static final InventoryPlace[] HANDS = {InventoryPlace.rightHand, InventoryPlace.leftHand};
	private static final InventoryPlace[] MOUTH = {InventoryPlace.mouth};

	private final SimulationObject being;
	private final Function<InventoryPlace, SimulationObject> itemOn;
	private final Function<SimulationObject, List<SimulationObject>> contents;

	/**
	 * @param being    whose inventory it is
	 * @param itemOn   what is on a place (NoSimulationObject if nothing)
	 * @param contents what is inside a thing (an empty list if nothing or if it is no container)
	 */
	public InventoryQuestions(SimulationObject being, Function<InventoryPlace, SimulationObject> itemOn,
			Function<SimulationObject, List<SimulationObject>> contents) {
		this.being = being;
		this.itemOn = itemOn;
		this.contents = contents;
	}

	/** The questions about the real inventory; without a valid token of the cluster core it looks empty. */
	public static InventoryQuestions about(IAccessToken callerToken, Animal being) {
		if (!InventoryCalculator.isCoreToken(callerToken)) {
			return new InventoryQuestions(being, place -> NoSimulationObject.getObjectNothing(), thing -> Collections.emptyList());
		}
		return new InventoryQuestions(being, place -> being.getInventoryItem(token, place), thing -> thing.getContents(token));
	}

	/**
	 * @param kind  the kind of the thing, null if the question is about no thing
	 * @param thing the thing; null for any one of the kind (not for liesFree and inReach: these need the thing)
	 */
	public boolean holds(ChainCondition.Test test, Class<?> kind, SimulationObject thing) {
		switch (test) {
		case inMouth:
			return isOn(InventoryPlace.mouth, kind, thing);
		case inHand:
			return isOn(InventoryPlace.rightHand, kind, thing) || isOn(InventoryPlace.leftHand, kind, thing);
		case held:
			return holds(ChainCondition.Test.inMouth, kind, thing) || holds(ChainCondition.Test.inHand, kind, thing);
		case handFree:
			if (InventoryCalculator.takesWithTheMouth(this.being)) return isFree(InventoryPlace.mouth);
			return isFree(InventoryPlace.rightHand) || isFree(InventoryPlace.leftHand);
		case liesFree:
			return InventoryCalculator.liesFree(thing);
		case inReach:
			return isInReach(thing);
		default:
			return false;	// isBound is answered by the runner
		}
	}

	/**
	 * Looks for a thing of the kind: for storing, dropping and changing hands in the hands, else in the hands, on the
	 * places and in the containers there, in the order of FoodInInventory. For storing, a thing that has a place to go
	 * to comes first.
	 *
	 * @return null if there is none
	 */
	public SimulationObject find(Class<?> kind, ActionMode mode, InventoryPlace target) {
		if (!isFromTheHand(mode)) {
			FoodInInventory found = FoodInInventory.findThing(this.itemOn, this.contents, thing -> isOfKind(kind, thing));
			return found.isFound() ? found.food : null;
		}
		SimulationObject first = null;
		for (InventoryPlace hand : graspingPlaces()) {
			SimulationObject thing = this.itemOn.apply(hand);
			if (!isOfKind(kind, thing)) continue;
			if (mode != ActionMode.setItemToInventory || target != InventoryPlace.noWhere
					|| placeToStore(thing) != InventoryPlace.noWhere) {
				return thing;
			}
			if (first == null) first = thing;
		}
		return first;
	}

	/**
	 * The place for a step that leaves it open: where the thing can be stored, or the hand it is dropped from.
	 *
	 * @return noWhere if there is none, or if the action needs none
	 */
	public InventoryPlace placeFor(ActionMode mode, SimulationObject thing) {
		if (mode == ActionMode.setItemToInventory) return placeToStore(thing);
		if (mode == ActionMode.dropItem || mode == ActionMode.switchItemToOtherHand) {
			for (InventoryPlace hand : graspingPlaces()) {
				if (thing != null && this.itemOn.apply(hand) == thing) return hand;
			}
		}
		return InventoryPlace.noWhere;
	}

	/** belt or back, else the place of a container that has room; into the purse only valuables */
	private InventoryPlace placeToStore(SimulationObject thing) {
		for (InventoryPlace place : STORE) {
			if (isFree(place) && Inventory.fits(place, thing)) return place;
		}
		for (InventoryPlace place : InventoryPlace.values()) {
			if (place == InventoryPlace.noWhere || place == InventoryPlace.mouth || place.isHand()) continue;
			SimulationObject container = this.itemOn.apply(place);
			if (container == null || !container.isSimulationObject()) continue;
			if (container instanceof Purse && !(thing instanceof Valuable)) continue;
			if (ContainerContent.canHold(container, this.contents.apply(container), thing)) return place;
		}
		return InventoryPlace.noWhere;
	}

	/**
	 * Diagnosis for the line ROUTINE_END (2026-12-28): what is in the hands (in the mouth of an animal that takes with it),
	 * and whether it could be stored: "rightHand 30449 Sword (no place), leftHand empty".
	 */
	public String describeGrasping() {
		StringBuilder text = new StringBuilder();
		for (InventoryPlace place : graspingPlaces()) {
			if (text.length() > 0) text.append(", ");
			text.append(place).append(' ');
			if (isFree(place)) {
				text.append("empty");
				continue;
			}
			SimulationObject thing = this.itemOn.apply(place);
			text.append(thing.getObjectID()).append(' ').append(thing.getClass().getSimpleName());
			if (place.isHand()) {
				InventoryPlace store = placeToStore(thing);
				text.append(store == InventoryPlace.noWhere ? " (no place)" : " (to " + store + ")");
			}
		}
		return text.toString();
	}

	/** the hands, or the mouth of an animal that takes with it */
	private InventoryPlace[] graspingPlaces() {
		return InventoryCalculator.takesWithTheMouth(this.being) ? MOUTH : HANDS;
	}

	private static boolean isFromTheHand(ActionMode mode) {
		return mode == ActionMode.setItemToInventory || mode == ActionMode.dropItem || mode == ActionMode.switchItemToOtherHand;
	}

	private boolean isFree(InventoryPlace place) {
		SimulationObject there = this.itemOn.apply(place);
		return there == null || !there.isSimulationObject();
	}

	private boolean isOn(InventoryPlace place, Class<?> kind, SimulationObject thing) {
		SimulationObject there = this.itemOn.apply(place);
		return thing != null ? there == thing : isOfKind(kind, there);
	}

	/** something to eat (IEatable) has to be food for the being; a named kind, e.g. Apple, counts as it is */
	private boolean isOfKind(Class<?> kind, SimulationObject thing) {
		if (thing == null || !thing.isSimulationObject() || kind == null || !kind.isInstance(thing)) return false;
		return kind != IEatable.class || IFeeding.eats(this.being, thing);
	}

	private boolean isInReach(SimulationObject thing) {
		if (thing == null || !thing.isSimulationObject()) return false;
		Position here = this.being.getPosition(token);
		Position there = thing.getPosition(token);
		if (here.checkIsObjectNothing() || there.checkIsObjectNothing()) return false;
		return InventoryCalculator.isInReach(here.getX(token), here.getY(token), there.getX(token), there.getY(token));
	}
}
