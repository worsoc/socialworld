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
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.Human;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.StateItem;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.WriteAccessToItem;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.containers.Purse;
import org.socialworld.objects.concrete.containers.Satchel;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.tools.Hammer;
import org.socialworld.objects.concrete.tools.Knife;
import org.socialworld.objects.properties.ICarryable;
import org.socialworld.objects.properties.IEatable;

/** What a routine asks about the inventory of its being (routines stage 2, S2.6, 2026-12-27). */
public class InventoryQuestionsTest {

	private final Map<InventoryPlace, SimulationObject> places = new EnumMap<>(InventoryPlace.class);
	private final Map<SimulationObject, List<SimulationObject>> contents = new HashMap<>();
	private final InventoryQuestions human = questions(new Human());

	private InventoryQuestions questions(SimulationObject being) {
		return new InventoryQuestions(being, place -> places.getOrDefault(place, NoSimulationObject.getObjectNothing()),
				thing -> contents.getOrDefault(thing, new ArrayList<>()));
	}

	@Test
	void aCertainThing_orAnyOfTheKind() {
		Apple apple = new Apple();
		places.put(InventoryPlace.leftHand, apple);
		assertThat(human.holds(ChainCondition.Test.inHand, IEatable.class, null)).isTrue();
		assertThat(human.holds(ChainCondition.Test.inHand, IEatable.class, apple)).isTrue();
		assertThat(human.holds(ChainCondition.Test.inHand, IEatable.class, new Apple())).isFalse();
		assertThat(human.holds(ChainCondition.Test.inHand, Hammer.class, null)).isFalse();
		assertThat(human.holds(ChainCondition.Test.inMouth, IEatable.class, null)).isFalse();
		assertThat(human.holds(ChainCondition.Test.held, IEatable.class, null)).isTrue();
	}

	@Test
	void aFreeHand_isTheMouthForAnAnimal() {
		places.put(InventoryPlace.rightHand, new Knife());
		assertThat(human.holds(ChainCondition.Test.handFree, null, null)).isTrue();
		places.put(InventoryPlace.leftHand, new Knife());
		assertThat(human.holds(ChainCondition.Test.handFree, null, null)).isFalse();
		assertThat(questions(new Ostrich()).holds(ChainCondition.Test.handFree, null, null)).isTrue();
		places.put(InventoryPlace.mouth, new Apple());
		assertThat(questions(new Ostrich()).holds(ChainCondition.Test.handFree, null, null)).isFalse();
	}

	@Test
	void withoutAThing_nothingLiesFreeOrIsInReach() {
		assertThat(human.holds(ChainCondition.Test.liesFree, IEatable.class, null)).isFalse();
		assertThat(human.holds(ChainCondition.Test.inReach, IEatable.class, null)).isFalse();
		assertThat(human.holds(ChainCondition.Test.liesFree, IEatable.class, new Apple())).isTrue();
	}

	@Test
	void aTool_isFoundAsFoodIs_inHandsPlacesAndContainers() {
		Hammer hammer = new Hammer();
		Satchel bag = new Satchel();
		places.put(InventoryPlace.bag, bag);
		contents.put(bag, List.of(new Apple(), hammer));
		assertThat(human.find(Hammer.class, ActionMode.getItemFromInventory, InventoryPlace.noWhere)).isSameAs(hammer);
		assertThat(human.find(Knife.class, ActionMode.getItemFromInventory, InventoryPlace.noWhere)).isNull();
		assertThat(human.find(Hammer.class, ActionMode.dropItem, InventoryPlace.noWhere)).isNull();	// only what is in a hand
	}

	@Test
	void whatIsInTheHands_isDescribed_withThePlaceItCouldGoTo() {
		places.put(InventoryPlace.rightHand, new Knife());
		assertThat(human.describeGrasping()).matches("rightHand -?\\d+ Knife \\(to belt1\\), leftHand empty");
		for (InventoryPlace belt : List.of(InventoryPlace.belt1, InventoryPlace.belt2, InventoryPlace.belt3)) places.put(belt, new Knife());
		assertThat(human.describeGrasping()).contains("Knife (no place)");
		assertThat(questions(new Ostrich()).describeGrasping()).isEqualTo("mouth empty");
	}

	@Test
	void thePlaceToStore_isBeltOrBack_thenAContainer_thePurseOnlyForValuables() {
		Knife knife = new Knife();
		assertThat(human.placeFor(ActionMode.setItemToInventory, knife)).isEqualTo(InventoryPlace.belt1);
		places.put(InventoryPlace.belt1, new Purse());
		places.put(InventoryPlace.belt2, new Knife());
		places.put(InventoryPlace.belt3, new Knife());
		assertThat(human.placeFor(ActionMode.setItemToInventory, knife)).isEqualTo(InventoryPlace.noWhere);
		places.put(InventoryPlace.bag, new Satchel());
		assertThat(human.placeFor(ActionMode.setItemToInventory, knife)).isEqualTo(InventoryPlace.bag);
	}

	@Test
	void aThingIsDropped_fromTheHandItIsIn() {
		Hammer left = new Hammer();
		places.put(InventoryPlace.rightHand, new Hammer());
		places.put(InventoryPlace.leftHand, left);
		assertThat(human.placeFor(ActionMode.dropItem, left)).isEqualTo(InventoryPlace.leftHand);
		assertThat(human.placeFor(ActionMode.dropItem, new Hammer())).isEqualTo(InventoryPlace.noWhere);
		assertThat(human.find(ICarryable.class, ActionMode.dropItem, InventoryPlace.noWhere)).isSameAs(places.get(InventoryPlace.rightHand));
	}

	private static IAccessToken token(SimulationCluster cluster) {
		return new IAccessToken() {
			public boolean isValid() { return true; }
			public SimulationCluster getSimulationCluster() { return cluster; }
		};
	}

	@Test
	void theRealInventory_answersOnlyTheClusterCore() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human being = new Human();
		HiddenHumanoid hidden = new WriteAccessToHumanoid(being, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory});
		hidden.setInventory(new Inventory(SimulationObject_Type.humanoid));
		Apple apple = new Apple();
		new WriteAccessToItem(apple, new StateItem());
		assertThat(hidden.putToInventory(InventoryPlace.rightHand, apple)).isTrue();

		assertThat(InventoryQuestions.about(token(SimulationCluster.core), being)
				.find(IEatable.class, ActionMode.getItemFromInventory, InventoryPlace.noWhere)).isSameAs(apple);
		assertThat(InventoryQuestions.about(token(SimulationCluster.action), being)
				.find(IEatable.class, ActionMode.getItemFromInventory, InventoryPlace.noWhere)).isNull();
		assertThat(InventoryQuestions.about(token(SimulationCluster.core), being)
				.holds(ChainCondition.Test.liesFree, IEatable.class, apple)).isFalse();
	}
}
