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
package org.socialworld.objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.calculation.functions.FunctionByMatrix;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.core.EventType;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.datasource.pool.FunctionPool;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.objects.access.HiddenItem;
import org.socialworld.objects.concrete.clothes.Shoe;
import org.socialworld.objects.concrete.containers.Sack;
import org.socialworld.objects.concrete.eatable.bakery.Bread;
import org.socialworld.objects.concrete.tools.Knife;
import org.socialworld.objects.enums.EnumSide;

/**
 * Saving the world turned round (save concept D10, step 4, 2026-11-30): an object writes its data itself into an
 * ISaveData, each state class its own part, and only for a valid token of the cluster persistence.
 */
class SaveDataTest {

	private static IAccessToken token(boolean valid, SimulationCluster cluster) {
		return new IAccessToken() {
			public boolean isValid() { return valid; }
			public SimulationCluster getSimulationCluster() { return cluster; }
		};
	}

	private static final IAccessToken PERSISTENCE = token(true, SimulationCluster.persistence);
	private static final IAccessToken INVENTORY = token(true, SimulationCluster.inventory);

	private static final GrantedAccessToProperty[] ALL_FOR_THE_TEST = {
		GrantedAccessToProperty.position, GrantedAccessToProperty.velocity, GrantedAccessToProperty.mass,
		GrantedAccessToProperty.influenceTypes, GrantedAccessToProperty.reactionTypes,
		GrantedAccessToProperty.perceptionTypes, GrantedAccessToProperty.state2ActionType,
		GrantedAccessToProperty.inventory, GrantedAccessToProperty.directionChest, GrantedAccessToProperty.side,
		GrantedAccessToProperty.matrix };

	private static <T extends Item> HiddenItem withState(T item, int objectID) {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		item.setObjectID(objectID);
		return new WriteAccessToItem(item, new StateItem()).getMeHidden(ALL_FOR_THE_TEST);
	}

	private static int[] typesWith(EventType eventType, int type) {
		int types[] = new int[EventType.MAX_EVENT_TYPE];
		types[eventType.getIndex()] = type;
		return types;
	}

	@Test
	void aHuman_writesItsObject_stateAndAnimalPart_andItsInventoryPlaces() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human human = new Human();
		human.setObjectID(7);
		HiddenHumanoid hidden = new WriteAccessToHumanoid(human, new StateHumanoid()).getMeHidden(ALL_FOR_THE_TEST);
		hidden.setInventory(new Inventory(SimulationObject_Type.humanoid));
		hidden.setPosition(new Position(PropertyName.simobj_position, new Vector(1000f, 2000.5f, 0f)));
		hidden.setMass(65000f, 63000f);
		hidden.setState2ActionType(12);
		hidden.setInfluenceTypes(typesWith(EventType.values()[1], 33));
		hidden.setVelocityActive(new Direction(PropertyName.simobj_velocityActive, new Vector(0.6f, 0.8f, 0f), 1200f));
		hidden.setDirectionChest(new Vector(0f, 1f, 0f));
		// the matrix in place 100 of the FunctionPool: a test matrix (func_id 0 to save) unless swpool_matrix has 100 (D14)
		FunctionByMatrix matrix = (FunctionByMatrix) FunctionPool.getInstance().getFunction(100);
		hidden.setMatrix(matrix);
		int funcID = FunctionPool.getInstance().getMatrixFuncIDFromDB(matrix);
		assertThat(funcID).isIn(0, 100);
		Knife knife = new Knife();
		withState(knife, 30001);
		assertThat(hidden.putToInventory(InventoryPlace.rightHand, knife)).isTrue();

		RecordingSaveData toTarget = new RecordingSaveData();
		assertThat(human.save(PERSISTENCE, toTarget)).isTrue();

		assertThat(toTarget.lines.get(0)).isEqualTo("object 7 humanoid org.socialworld.objects.Human");
		assertThat(toTarget.lines).contains("position 1000.0 2000.5 0.0", "mass 65000.0 63000.0", "state2act 12",
				"types influence", "direction velocityActive 0.6 0.8 0.0 1200.0", "inventory rightHand 30001", "matrix " + funcID);
		assertThat(toTarget.lines).anyMatch(line -> line.startsWith("direction chest 0.0 1.0 0.0"));
		assertThat(toTarget.types.get(ISaveData.TypesKind.influence)[EventType.values()[1].getIndex()]).isEqualTo(33);
		assertThat(toTarget.attributes).hasSize(9);
		assertThat(toTarget.lines).noneMatch(line -> line.startsWith("heldBy") || line.startsWith("side"));
		assertThat(toTarget.lines).filteredOn(line -> line.startsWith("inventory")).hasSize(1);

		RecordingSaveData ofTheKnife = new RecordingSaveData();
		assertThat(knife.save(PERSISTENCE, ofTheKnife)).isTrue();
		assertThat(ofTheKnife.lines.get(0)).isEqualTo("object 30001 item org.socialworld.objects.concrete.tools.Knife");
		assertThat(ofTheKnife.lines).contains("heldBy 7 carried -300.0 0.0 0.0", "side none");
		assertThat(ofTheKnife.lines).noneMatch(line -> line.startsWith("attributes") || line.startsWith("inventory")
				|| line.startsWith("direction") || line.startsWith("matrix"));
	}

	@Test
	void anItemInAContainer_isHeldInside_andAPairPieceWritesItsSide() {
		Sack sack = new Sack();
		withState(sack, 30010);
		Bread bread = new Bread();
		withState(bread, 30011);
		assertThat(sack.putInside(INVENTORY, bread)).isTrue();
		Shoe shoe = new Shoe();
		withState(shoe, 30012).setSide(EnumSide.left);

		RecordingSaveData ofTheBread = new RecordingSaveData();
		bread.save(PERSISTENCE, ofTheBread);
		assertThat(ofTheBread.lines).anyMatch(line -> line.startsWith("heldBy 30010 inside "));

		RecordingSaveData ofTheSack = new RecordingSaveData();
		sack.save(PERSISTENCE, ofTheSack);
		assertThat(ofTheSack.lines).noneMatch(line -> line.startsWith("heldBy"));

		RecordingSaveData ofTheShoe = new RecordingSaveData();
		shoe.save(PERSISTENCE, ofTheShoe);
		assertThat(ofTheShoe.lines).contains("side left");
		assertThat(ofTheShoe.lines).noneMatch(line -> line.startsWith("position"));
	}

	@Test
	void anyOtherToken_anInvalidOne_noneOrNoTarget_writeNothing() {
		Bread bread = new Bread();
		withState(bread, 30020);
		RecordingSaveData toTarget = new RecordingSaveData();

		for (IAccessToken other : new IAccessToken[] {INVENTORY, token(true, SimulationCluster.visualize),
				token(true, SimulationCluster.total), token(false, SimulationCluster.persistence), null}) {
			assertThat(bread.save(other, toTarget)).isFalse();
		}
		assertThat(bread.save(PERSISTENCE, null)).isFalse();
		assertThat(toTarget.lines).isEmpty();
	}

	@Test
	void theArrays_areCopies_theTargetCannotWriteIntoTheState() {
		Bread bread = new Bread();
		HiddenItem hidden = withState(bread, 30030);
		hidden.setReactionTypes(typesWith(EventType.values()[1], 5));

		RecordingSaveData first = new RecordingSaveData();
		bread.save(PERSISTENCE, first);
		first.types.get(ISaveData.TypesKind.reaction)[EventType.values()[1].getIndex()] = 99;

		RecordingSaveData second = new RecordingSaveData();
		bread.save(PERSISTENCE, second);
		assertThat(second.types.get(ISaveData.TypesKind.reaction)[EventType.values()[1].getIndex()]).isEqualTo(5);
	}
}
