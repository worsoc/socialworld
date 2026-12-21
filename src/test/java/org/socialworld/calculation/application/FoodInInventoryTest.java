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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.calculation.application.FoodInInventory.Where;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.clothes.Cap;
import org.socialworld.objects.concrete.containers.Satchel;
import org.socialworld.objects.concrete.eatable.bakery.Bread;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.eatable.liquids.Beer;

/**
 * Where the next thing to eat is in the own inventory (eating, level 1, step 1, 2026-12-16): hands first, then the
 * places, then the containers on them; only eatable things, one level of containers, not the mouth. Without the
 * database: the places and the contents are given as maps.
 */
class FoodInInventoryTest {

	private final Map<InventoryPlace, SimulationObject> places = new EnumMap<>(InventoryPlace.class);
	private final Map<SimulationObject, List<SimulationObject>> contents = new HashMap<>();

	private FoodInInventory find() {
		return FoodInInventory.find(
				place -> places.getOrDefault(place, NoSimulationObject.getObjectNothing()),
				thing -> contents.getOrDefault(thing, new ArrayList<>()));
	}

	@Test
	void anEmptyInventory_hasNoFood() {
		FoodInInventory found = find();
		assertThat(found.isFound()).isFalse();
		assertThat(found.where).isSameAs(Where.nowhere);
		assertThat(found.place).isSameAs(InventoryPlace.noWhere);
		assertThat(found.food.isSimulationObject()).isFalse();
	}

	@Test
	void foodInAHand_comesFirst_theRightHandBeforeTheLeft() {
		Bread inTheLeft = new Bread();
		Apple inTheRight = new Apple();
		places.put(InventoryPlace.belt1, new Apple());
		places.put(InventoryPlace.leftHand, inTheLeft);
		assertThat(find().food).isSameAs(inTheLeft);
		assertThat(find().where).isSameAs(Where.hand);

		places.put(InventoryPlace.rightHand, inTheRight);
		assertThat(find().food).isSameAs(inTheRight);
		assertThat(find().place).isSameAs(InventoryPlace.rightHand);
	}

	@Test
	void foodOnAPlace_comesBeforeFoodInAContainer() {
		Satchel satchel = new Satchel();
		Bread inTheSatchel = new Bread();
		contents.put(satchel, List.of(inTheSatchel));
		places.put(InventoryPlace.bag, satchel);
		assertThat(find().food).isSameAs(inTheSatchel);
		assertThat(find().where).isSameAs(Where.container);
		assertThat(find().place).isSameAs(InventoryPlace.bag);

		Apple onTheBelt = new Apple();
		places.put(InventoryPlace.belt2, onTheBelt);
		assertThat(find().food).isSameAs(onTheBelt);
		assertThat(find().where).isSameAs(Where.place);
		assertThat(find().place).isSameAs(InventoryPlace.belt2);
	}

	@Test
	void onlyEatableThings_countNotDrinksAndNotOtherThings() {
		Satchel satchel = new Satchel();
		contents.put(satchel, List.of(new Beer(), new Cap()));
		places.put(InventoryPlace.bag, satchel);
		places.put(InventoryPlace.head, new Cap());
		places.put(InventoryPlace.rightHand, new Beer());
		assertThat(find().isFound()).isFalse();
	}

	// animal plan E4 (2026-12-21): food the being does not eat is passed over like a thing that is not eatable
	@Test
	void foodTheBeingDoesNotEat_isPassedOver() {
		Bread inTheHand = new Bread();
		Apple onTheBelt = new Apple();
		places.put(InventoryPlace.rightHand, inTheHand);
		places.put(InventoryPlace.belt1, onTheBelt);
		FoodInInventory found = FoodInInventory.find(
				place -> places.getOrDefault(place, NoSimulationObject.getObjectNothing()),
				thing -> contents.getOrDefault(thing, new ArrayList<>()),
				thing -> thing instanceof Apple);
		assertThat(found.food).isSameAs(onTheBelt);
		FoodInInventory nothing = FoodInInventory.find(
				place -> places.getOrDefault(place, NoSimulationObject.getObjectNothing()),
				thing -> contents.getOrDefault(thing, new ArrayList<>()),
				thing -> false);
		assertThat(nothing.isFound()).isFalse();
	}

	@Test
	void theMouth_isNotSearched() {
		places.put(InventoryPlace.mouth, new Bread());
		assertThat(find().isFound()).isFalse();
	}

	@Test
	void aContainerInAContainer_isNotSearched() {
		Satchel outer = new Satchel();
		Satchel inner = new Satchel();
		contents.put(outer, List.of(inner));
		contents.put(inner, List.of(new Bread()));
		places.put(InventoryPlace.back, outer);
		assertThat(find().isFound()).isFalse();
	}
}
