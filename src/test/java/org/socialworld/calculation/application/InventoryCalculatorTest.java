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

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.calculation.PropertyUsingAs;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;
import org.socialworld.objects.concrete.containers.Sack;
import org.socialworld.objects.concrete.tools.Knife;
import org.socialworld.core.EventType;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.calculation.Type;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.objects.Human;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.StateItem;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.WriteAccessToItem;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.objects.concrete.StateComposition;

/**
 * The rules of taking and dropping in the InventoryCalculator (inventory concept V4, 2026-11-23), without the
 * running simulation: which hand, and what is in reach.
 */
class InventoryCalculatorTest {

	@Test
	void take_theRequestedHand_ifItIsFree() {
		assertThat(InventoryCalculator.handForTake(InventoryPlace.leftHand, true, true)).isEqualTo(InventoryPlace.leftHand);
		assertThat(InventoryCalculator.handForTake(InventoryPlace.leftHand, false, true)).isEqualTo(InventoryPlace.noWhere);
		assertThat(InventoryCalculator.handForTake(InventoryPlace.rightHand, true, false)).isEqualTo(InventoryPlace.noWhere);
	}

	@Test
	void take_withoutAHand_theRightOne_elseTheLeftOne() {
		assertThat(InventoryCalculator.handForTake(InventoryPlace.noWhere, true, true)).isEqualTo(InventoryPlace.rightHand);
		assertThat(InventoryCalculator.handForTake(InventoryPlace.noWhere, true, false)).isEqualTo(InventoryPlace.leftHand);
		assertThat(InventoryCalculator.handForTake(InventoryPlace.noWhere, false, false)).isEqualTo(InventoryPlace.noWhere);
		// a place that is no hand counts as no hand given
		assertThat(InventoryCalculator.handForTake(InventoryPlace.belt1, true, true)).isEqualTo(InventoryPlace.rightHand);
	}

	@Test
	void drop_theRequestedHand_ifItHoldsSomething_elseRightThenLeft() {
		assertThat(InventoryCalculator.handForDrop(InventoryPlace.leftHand, true, true)).isEqualTo(InventoryPlace.leftHand);
		assertThat(InventoryCalculator.handForDrop(InventoryPlace.leftHand, false, true)).isEqualTo(InventoryPlace.noWhere);
		assertThat(InventoryCalculator.handForDrop(InventoryPlace.noWhere, true, true)).isEqualTo(InventoryPlace.rightHand);
		assertThat(InventoryCalculator.handForDrop(InventoryPlace.noWhere, true, false)).isEqualTo(InventoryPlace.leftHand);
		assertThat(InventoryCalculator.handForDrop(InventoryPlace.noWhere, false, false)).isEqualTo(InventoryPlace.noWhere);
	}

	@Test
	void reach_isOneMetreOnTheGround() {
		assertThat(InventoryCalculator.REACH).isEqualTo(1000f);
		assertThat(InventoryCalculator.isInReach(0, 0, 600, 800)).isTrue();		// exactly 1 m
		assertThat(InventoryCalculator.isInReach(0, 0, 600, 801)).isFalse();
		assertThat(InventoryCalculator.isInReach(5000, 5000, 5000, 5000)).isTrue();
	}

	@Test
	void theInventoryEvents_areTheSelfInventoryEvents() {
		assertThat(EventType.selfInventoryTake.isSelfInventory()).isTrue();
		assertThat(EventType.selfInventoryDrop.isSelfInventory()).isTrue();
		assertThat(EventType.selfInventoryGet.isSelfInventory()).isTrue();
		assertThat(EventType.targetInventoryTake.isSelfInventory()).isFalse();
		assertThat(EventType.selfMoveWalk.isSelfInventory()).isFalse();
	}

	@Test
	void switch_goesToTheOtherHand() {
		assertThat(InventoryCalculator.otherHand(InventoryPlace.leftHand)).isEqualTo(InventoryPlace.rightHand);
		assertThat(InventoryCalculator.otherHand(InventoryPlace.rightHand)).isEqualTo(InventoryPlace.leftHand);
		assertThat(InventoryCalculator.otherHand(InventoryPlace.belt1)).isEqualTo(InventoryPlace.noWhere);
	}

	// ---- own rail (protection concept S1, 2026-11-24) ----

	@Test
	void theToken_belongsToTheClusterInventory_notToPosition() {
		AccessTokenInventoryCalculator token = AccessTokenInventoryCalculator.getValid();
		assertThat(token.isValid()).isTrue();
		assertThat(token.getSimulationCluster()).isEqualTo(SimulationCluster.inventory);
		assertThat(SimulationCluster.inventory.getIndex()).isEqualTo(81);
	}

	@Test
	void theClusterInventory_readsObjectAndPosition() {
		assertThat(SimulationCluster.inventory.getPossibleUsingAs())
				.containsExactlyInAnyOrder(PropertyUsingAs.object, PropertyUsingAs.pathToPosition, PropertyUsingAs.position);
	}

	// ---- start equipment through the rail (protection concept S2, E7, 2026-11-24) ----

	private static IAccessToken token(boolean valid, SimulationCluster cluster) {
		return new IAccessToken() {
			public boolean isValid() { return valid; }
			public SimulationCluster getSimulationCluster() { return cluster; }
		};
	}

	@Test
	void theStartEquipment_onlyWithAValidTokenOfTheClusterCore() {
		assertThat(InventoryCalculator.isCoreToken(token(true, SimulationCluster.core))).isTrue();
		assertThat(InventoryCalculator.isCoreToken(token(false, SimulationCluster.core))).isFalse();
		assertThat(InventoryCalculator.isCoreToken(token(true, SimulationCluster.inventory))).isFalse();
		assertThat(InventoryCalculator.isCoreToken(token(true, SimulationCluster.attributeArray))).isFalse();
		assertThat(InventoryCalculator.isCoreToken(null)).isFalse();
	}

	@Test
	void theStartEquipment_withAnotherToken_changesNothing() {
		InventoryCalculator rail = InventoryCalculator.getInstance();
		IAccessToken attributes = token(true, SimulationCluster.attributeArray);
		assertThat(rail.startPutToInventory(attributes, null, InventoryPlace.rightHand, new Knife())).isFalse();
		assertThat(rail.startPutIntoContainer(attributes, new Sack(), new Knife())).isFalse();
	}

	/** A knife with a composition, as the start gives it (main material steel). */
	private static Knife aSteelKnife() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		WriteAccessToItem wa = new WriteAccessToItem(new Knife(), new StateItem());
		Knife knife = (Knife) wa.getObject();
		MaterialSet set = new MaterialSet();
		set.add(Material.steel, 70);
		set.add(Material.wood, 30);
		new HiddenSimulationObject(wa, new GrantedAccessToProperty[] {GrantedAccessToProperty.all})
				.setSomething(StateComposition.class.getName(), StateComposition.METHODNAME_SET_MATERIAL_SET, set);
		return knife;
	}

	private static double encounters(Human human, Material material) {
		IAccessToken knowledge = token(true, SimulationCluster.knowledge);
		Object images = human.getProperty(knowledge, PropertyName.simobj_materialImages, "images").getObject(knowledge, Type.simObjProp);
		return ((MaterialImages) images).encounters(material);
	}

	@Test
	void takingGettingAndEating_teachTheMainMaterial_throughTheGrantMaterialImages() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		// build plan M11 N10: the hidden holder of the rail has the grants inventory and materialImages
		Human human = new Human();
		WriteAccessToHumanoid access = new WriteAccessToHumanoid(human, new StateHumanoid());
		HiddenHumanoid rail = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory,
				GrantedAccessToProperty.materialImages});

		assertThat(InventoryCalculator.learnFrom(rail, aSteelKnife(), 20)).isTrue();
		assertThat(InventoryCalculator.learnFrom(rail, aSteelKnife(), 20)).isTrue();
		assertThat(encounters(human, Material.steel)).isEqualTo(2.0);
		assertThat(encounters(human, Material.wood)).isZero();	// only the main material
	}

	@Test
	void withoutGrant_withoutCap_orWithoutComposition_nothingIsLearned() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human human = new Human();
		WriteAccessToHumanoid access = new WriteAccessToHumanoid(human, new StateHumanoid());
		HiddenHumanoid onlyInventory = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory});
		HiddenHumanoid rail = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory,
				GrantedAccessToProperty.materialImages});
		Knife withoutComposition = new Knife();
		new WriteAccessToItem(withoutComposition, new StateItem());

		assertThat(InventoryCalculator.learnFrom(onlyInventory, aSteelKnife(), 20)).isFalse();
		assertThat(InventoryCalculator.learnFrom(rail, aSteelKnife(), 0)).isFalse();
		assertThat(InventoryCalculator.learnFrom(rail, withoutComposition, 20)).isFalse();
		assertThat(InventoryCalculator.learnFrom(rail, null, 20)).isFalse();
		assertThat(encounters(human, Material.steel)).isZero();
	}
	@Test
	void animalsTakeWithTheMouth_humansWithTheHands() {
		// animal plan E3.2 (2026-12-23): an animal that is no humanoid takes with the mouth; by class, as an object
		// would need the database for its state
		assertThat(InventoryCalculator.takesWithTheMouth(org.socialworld.objects.concrete.animals.mammals.Husky.class)).isTrue();
		assertThat(InventoryCalculator.takesWithTheMouth(org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken.class)).isTrue();
		assertThat(InventoryCalculator.takesWithTheMouth(Human.class)).isFalse();
		assertThat(InventoryCalculator.takesWithTheMouth(Knife.class)).isFalse();
		assertThat(InventoryCalculator.takesWithTheMouth((Object) null)).isFalse();
	}

	@Test
	void liesFree_aThingThatNobodyCarries_neverNothing() {
		// animal plan E3.4 (2026-12-25): the open answer of the cluster inventory, for food growth and food in sight
		assertThat(InventoryCalculator.liesFree(new Knife())).isTrue();
		assertThat(InventoryCalculator.liesFree(org.socialworld.objects.NoSimulationObject.getObjectNothing())).isFalse();
		assertThat(InventoryCalculator.liesFree(null)).isFalse();
	}

	@Test
	void dropping_emptiesTheMouth_ofAnAnimal_orIfItIsAskedFor() {
		assertThat(InventoryCalculator.dropsFromTheMouth(InventoryPlace.noWhere, true)).isTrue();
		assertThat(InventoryCalculator.dropsFromTheMouth(InventoryPlace.mouth, false)).isTrue();
		assertThat(InventoryCalculator.dropsFromTheMouth(InventoryPlace.noWhere, false)).isFalse();
		assertThat(InventoryCalculator.dropsFromTheMouth(InventoryPlace.rightHand, false)).isFalse();
	}
}
