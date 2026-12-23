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
package org.socialworld.datasource.world;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.SortedMap;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.TableObjectDirection;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;

/**
 * Saving the world (save concept 6, step 5, 2026-11-30): what the objects wrote into the WorldSaveData goes into a
 * WorldStore in the order of concept 6. Only the version in memory is used, no database.
 */
class WorldSavingTest {

	private static final String HUMAN = "org.socialworld.objects.Human";
	private static final String KNIFE = "org.socialworld.objects.concrete.tools.Knife";
	private static final String SHOE = "org.socialworld.objects.concrete.clothes.Shoe";
	private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 30, 12, 0);
	/** a fingerprint of a ground as GroundCell gives it: 64 hex digits (ground concept H1c) */
	private static final String GROUND = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

	/** A human with a knife in the right hand and a left shoe on the ground, as the objects would write them. */
	static WorldSaveData aSmallWorld() {
		WorldSaveData toTarget = new WorldSaveData();
		toTarget.object(7, SimulationObject_Type.humanoid, HUMAN);
		toTarget.position(1000.4f, 2000.6f, 0f);
		toTarget.massAndVolume(65000f, 63000f);
		toTarget.state2ActionType(12);
		toTarget.types(ISaveData.TypesKind.influence, new int[] {0, 33});
		toTarget.direction(ISaveData.DirectionKind.velocityActive, 0.6f, 0.8f, 0f, 1200f);
		toTarget.attributes(new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9});
		toTarget.attributeMatrix(205);
		toTarget.direction(ISaveData.DirectionKind.chest, 0f, 1f, 0f, 1f);
		toTarget.inventoryPlace(InventoryPlace.rightHand, 30001);

		toTarget.object(30001, SimulationObject_Type.item, KNIFE);
		toTarget.massAndVolume(150f, 20f);
		toTarget.heldBy(7, ConnectionType.carried, -300f, 0f, 0f);
		toTarget.side(EnumSide.none);

		toTarget.object(30002, SimulationObject_Type.item, SHOE);
		toTarget.position(1500f, 2500f, 0f);
		toTarget.side(EnumSide.left);
		return toTarget;
	}

	static InMemoryClassStore classesWithTheHuman() {
		InMemoryClassStore classes = new InMemoryClassStore();
		classes.insert(4, HUMAN);
		return classes;
	}

	@Test
	void theWorld_isWrittenInTheOrderOfTheConcept_andTheMarkComesLast() {
		InMemoryWorldStore store = new InMemoryWorldStore(501);

		WorldSaving.Result result = WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store,
				classesWithTheHuman(), 0L, NOW, GROUND);

		assertThat(result.succeeded()).isTrue();
		assertThat(store.steps).containsExactly("deleteMark", "clearObjectData", "newPosID", "insertPositions",
				"saveObjects", "insertAttributes", "insertTypes influence", "insertTypes reaction",
				"insertTypes perception", "insertDirections", "insertInventories", "insertItemPlaces", "insertItems",
				"insertMaterialImages", "insertMark");
		assertThat(store.hasMark).isTrue();
		assertThat(store.markObjectCount).isEqualTo(3);
		// the fingerprint of the ground goes into the mark (ground concept H1c)
		assertThat(store.markGroundFingerprint).isEqualTo(GROUND);
		assertThat(result.toString()).startsWith("World: 3 objects saved (0 not), 2 positions, 2 new classes");
	}

	/** The running save (V2e): a Result that keeps the tables of the types. */
	private static WorldSaving.Result keepingTypes() {
		WorldSaving.Result result = new WorldSaving.Result();
		result.typesKept = true;
		return result;
	}

	@Test
	void savingTheRunningWorld_keepsTheTypes_andDeletesOnlyThoseOfObjectsNoLongerSaved() {
		InMemoryWorldStore store = new InMemoryWorldStore(501);
		assertThat(WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store, classesWithTheHuman(), 0L, NOW, null)
				.succeeded()).isTrue();
		int[] typesOfTheHuman = store.types.get(ISaveData.TypesKind.influence).get(7);
		// an apple of the start world, eaten in the run: its types are still in two of the tables
		store.types.get(ISaveData.TypesKind.influence).put(30003, new int[] {0, 5});
		store.types.get(ISaveData.TypesKind.reaction).put(30003, new int[] {0, 6});
		store.steps.clear();

		WorldSaving.Result result = WorldSaving.write(aSmallWorld(), keepingTypes(), store, classesWithTheHuman(),
				45070L, NOW, GROUND);

		assertThat(result.succeeded()).isTrue();
		assertThat(store.steps).containsExactly("deleteMark", "clearObjectDataButTypes", "newPosID", "insertPositions",
				"saveObjects", "insertAttributes", "deleteTypesOfObjectsNotSaved",
				"insertTypesOfObjectsWithoutRows influence", "insertTypesOfObjectsWithoutRows reaction",
				"insertTypesOfObjectsWithoutRows perception", "insertDirections",
				"insertInventories", "insertItemPlaces", "insertItems", "insertMaterialImages", "insertMark");
		assertThat(store.types.get(ISaveData.TypesKind.influence)).containsOnlyKeys(7);
		assertThat(store.types.get(ISaveData.TypesKind.influence).get(7)).isSameAs(typesOfTheHuman);
		assertThat(store.types.get(ISaveData.TypesKind.reaction)).doesNotContainKey(30003);
		assertThat(result.typeRowsDeleted).isEqualTo(2);
		assertThat(result.toString()).endsWith("2 items, 0 material image rows, types kept (2 rows of objects no longer saved deleted, 0 new objects written)");
		assertThat(store.markSimTime).isEqualTo(45070L);
		assertThat(store.markGroundFingerprint).isEqualTo(GROUND);
	}

	@Test
	void savingTheRunningWorld_writesTheTypesOfObjectsCreatedInTheRun_andOnlyThose() {
		InMemoryWorldStore store = new InMemoryWorldStore(501);
		assertThat(WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store, classesWithTheHuman(), 0L, NOW, null)
				.succeeded()).isTrue();
		int[] typesOfTheHuman = store.types.get(ISaveData.TypesKind.influence).get(7);
		// an apple that grew in the run (animal plan E3.3d), and a stone without any type
		WorldSaveData running = aSmallWorld();
		running.object(30004, SimulationObject_Type.item, KNIFE);
		running.position(3000f, 3000f, 0f);
		running.types(ISaveData.TypesKind.perception, new int[] {0, 0, 4});
		running.object(30005, SimulationObject_Type.item, SHOE);
		running.position(3100f, 3000f, 0f);
		running.types(ISaveData.TypesKind.perception, new int[] {0, 0, 0});

		WorldSaving.Result result = WorldSaving.write(running, keepingTypes(), store, classesWithTheHuman(), 1000L, NOW, null);

		assertThat(result.succeeded()).isTrue();
		assertThat(store.types.get(ISaveData.TypesKind.perception)).containsOnlyKeys(30004);
		assertThat(store.types.get(ISaveData.TypesKind.perception).get(30004)).containsExactly(0, 0, 4);
		// the human keeps the rows it had (V2e), it is not written again
		assertThat(store.types.get(ISaveData.TypesKind.influence).get(7)).isSameAs(typesOfTheHuman);
		assertThat(result.typesOfNewObjects).isEqualTo(1);
		assertThat(result.toString()).endsWith("1 new objects written)");
	}

	@Test
	void writingTheTypesOfNewObjects_thatFails_stopsSaving_andTheMarkIsMissing() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		store.failAt("insertTypesOfObjectsWithoutRows reaction");

		WorldSaving.Result result = WorldSaving.write(aSmallWorld(), keepingTypes(), store, classesWithTheHuman(), 0L, NOW, null);

		assertThat(result.failedAt).isEqualTo("sw_reactionbyevent of objects created in the run");
		assertThat(store.hasMark).isFalse();
	}

	@Test
	void deletingTheTypesOfObjectsNoLongerSaved_thatFails_stopsSaving_andTheMarkIsMissing() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		store.failAt("deleteTypesOfObjectsNotSaved");

		WorldSaving.Result result = WorldSaving.write(aSmallWorld(), keepingTypes(), store, classesWithTheHuman(), 0L, NOW, null);

		assertThat(result.failedAt).isEqualTo("deleting the types of objects no longer saved");
		assertThat(store.steps).endsWith("insertAttributes", "deleteTypesOfObjectsNotSaved");
		assertThat(store.hasMark).isFalse();
		assertThat(result.toString()).startsWith("World: NOT saved, failed at deleting the types");
	}

	@Test
	void positions_getOwnPosIDs_wholeMillimeters_andTheirSearchLevels_anObjectWithoutHasNone() {
		InMemoryWorldStore store = new InMemoryWorldStore(501);

		WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store, classesWithTheHuman(), 0L, NOW, null);

		assertThat(store.positions).hasSize(2);
		assertThat(store.positions.get(0).posID).isEqualTo(501);
		assertThat(store.positions.get(0).x).isEqualTo(1000);
		assertThat(store.positions.get(0).y).isEqualTo(2001);
		Position at = new Position(PropertyName.simobj_position, new Vector(1000.4f, 2000.6f, 0f));
		assertThat(store.positions.get(0).locBase9).isEqualTo(at.getLocationByBase9());
		assertThat(store.positions.get(0).locBase25).isEqualTo(at.getLocationByBase25());
		assertThat(store.positions.get(1).posID).isEqualTo(502);

		TableObject.WorldRow human = store.objects.get(0);
		TableObject.WorldRow knife = store.objects.get(1);
		TableObject.WorldRow shoe = store.objects.get(2);
		assertThat(human.position).isEqualTo(501);
		assertThat(human.locBase9).isEqualTo(at.getLocationByBase9());
		assertThat(knife.position).isZero();		// carried: it has no position of its own
		assertThat(knife.locBase25).isNull();
		assertThat(shoe.position).isEqualTo(502);
	}

	@Test
	void theObjects_getTheirClassIDs_typeMassState2ActAndTheFuncIDOfTheMatrix() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		InMemoryClassStore classes = classesWithTheHuman();

		WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store, classes, 0L, NOW, null);

		SortedMap<Integer, String> entries = classes.readAll();
		assertThat(entries).containsEntry(4, HUMAN).containsEntry(5, KNIFE).containsEntry(6, SHOE).hasSize(3);
		TableObject.WorldRow human = store.objects.get(0);
		assertThat(human.id).isEqualTo(7);
		assertThat(human.type).isEqualTo(SimulationObject_Type.humanoid.getIndex());
		assertThat(human.classID).isEqualTo(4);
		assertThat(human.mass).isEqualTo(65000f);
		assertThat(human.volume).isEqualTo(63000f);
		assertThat(human.state2act).isEqualTo(12);
		assertThat(human.matrixFuncID).isEqualTo(205);
		assertThat(store.objects.get(1).classID).isEqualTo(5);
		assertThat(store.objects.get(1).matrixFuncID).isZero();
	}

	@Test
	void theChildTables_getAttributesTypesDirectionsInventoryItemPlacesAndSides() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);

		WorldSaving.Result result = WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store,
				classesWithTheHuman(), 0L, NOW, null);

		assertThat(store.attributes.keySet()).containsExactly(7);
		assertThat(store.attributes.get(7)).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9);
		assertThat(store.types.get(ISaveData.TypesKind.influence).get(7)).containsExactly(0, 33);
		assertThat(store.types.get(ISaveData.TypesKind.reaction)).isEmpty();
		assertThat(store.directions).extracting(d -> d.id + " " + d.kind + " " + d.power)
				.containsExactly("7 " + TableObjectDirection.KIND_VELOCITY_ACTIVE + " 1200.0",
						"7 " + TableObjectDirection.KIND_CHEST + " 1.0");
		assertThat(store.inventories.get(7)).containsOnlyKeys(InventoryPlace.rightHand)
				.containsEntry(InventoryPlace.rightHand, 30001);
		assertThat(store.itemPlaces).extracting(p -> p.itemID + " " + p.holderID + " " + p.connection + " " + p.offsetX)
				.containsExactly("30001 7 " + ConnectionType.carried.getIndex() + " -300.0");
		assertThat(store.sides).containsEntry(30001, 0).containsEntry(30002, 1).hasSize(2);
		assertThat(result.inventories).isEqualTo(1);
		assertThat(result.itemPlaces).isEqualTo(1);
		assertThat(result.items).isEqualTo(2);
	}

	@Test
	void aStepThatFails_stopsSaving_andTheMarkIsMissing() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		store.failAt("insertItemPlaces");

		WorldSaving.Result result = WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store,
				classesWithTheHuman(), 0L, NOW, null);

		assertThat(result.succeeded()).isFalse();
		assertThat(result.failedAt).isEqualTo("sw_item_place");
		assertThat(store.steps).endsWith("insertInventories", "insertItemPlaces");
		assertThat(store.hasMark).isFalse();
		assertThat(result.toString()).startsWith("World: NOT saved, failed at sw_item_place");
	}

	@Test
	void sw_classThatFails_stopsSaving_beforeAnyObjectIsWritten() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		InMemoryClassStore classes = new InMemoryClassStore() {
			@Override
			public void insert(int classID, String className) {
				throw new IllegalStateException("sw_class: class_id " + classID + " could not be inserted");
			}
		};

		WorldSaving.Result result = WorldSaving.write(aSmallWorld(), new WorldSaving.Result(), store, classes, 0L, NOW, null);

		assertThat(result.failedAt).startsWith("sw_class (sw_class: class_id 1");
		assertThat(store.steps).containsExactly("deleteMark", "clearObjectData");
		assertThat(store.objects).isEmpty();
		assertThat(store.hasMark).isFalse();
	}

	@Test
	void aMatrixFromTheTestData_isCounted_andHasNoFuncID() {
		WorldSaveData toTarget = new WorldSaveData();
		toTarget.object(8, SimulationObject_Type.humanoid, HUMAN);
		toTarget.attributeMatrix(0);
		toTarget.object(9, SimulationObject_Type.humanoid, HUMAN);
		InMemoryWorldStore store = new InMemoryWorldStore(1);

		WorldSaving.Result result = WorldSaving.write(toTarget, new WorldSaving.Result(), store, classesWithTheHuman(), 0L, NOW, null);

		assertThat(result.withTestMatrix).isEqualTo(1);	// the second one has no matrix at all
		assertThat(store.objects).extracting(o -> o.matrixFuncID).containsExactly(0, 0);
	}

	@Test
	void aValueBeforeTheObject_isRefused() {
		WorldSaveData toTarget = new WorldSaveData();

		assertThatThrownBy(() -> toTarget.position(1f, 2f, 3f)).isInstanceOf(IllegalStateException.class);
	}
}
