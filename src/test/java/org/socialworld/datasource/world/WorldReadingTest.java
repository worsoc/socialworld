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

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.core.EventType;
import org.socialworld.datasource.tablesSimulation.TableItemPlace;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.TableObjectDirection;
import org.socialworld.datasource.tablesSimulation.knowledge.TableKnldgMaterialImage;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;

/**
 * Reading the saved world (save concept, step 7a, 2026-11-30): what WorldSaving wrote comes back as a LoadedWorld;
 * what cannot be read becomes a problem. Only the version in memory is used, no database.
 */
class WorldReadingTest {

	private static final WorldMark MARK = new WorldMark("2026-11-30 11:01:02", 0L, 3, WorldSaving.FORMAT_VERSION, null);

	/** The small world of WorldSavingTest, written into memory. */
	private static InMemoryWorldStore written(InMemoryClassStore classes) {
		InMemoryWorldStore store = new InMemoryWorldStore(501);
		WorldSaving.Result result = WorldSaving.write(WorldSavingTest.aSmallWorld(), new WorldSaving.Result(), store,
				classes, 0L, LocalDateTime.of(2026, 11, 30, 11, 1, 2), null);
		assertThat(result.succeeded()).isTrue();
		return store;
	}

	@Test
	void whatWasSaved_comesBack_perObject_inTheWordsOfTheSimulation() {
		InMemoryClassStore classes = WorldSavingTest.classesWithTheHuman();

		LoadedWorld world = WorldReading.read(written(classes), classes, MARK);

		assertThat(world.getProblems()).isEmpty();
		assertThat(world.getMark()).isSameAs(MARK);
		assertThat(world.getObjects()).extracting(LoadedWorld.LoadedObject::getID).containsExactly(7, 30001, 30002);

		LoadedWorld.LoadedObject human = world.get(7);
		assertThat(human.getType()).isEqualTo(SimulationObject_Type.humanoid);
		assertThat(human.getClassName()).isEqualTo("org.socialworld.objects.Human");
		assertThat(human.hasPosition()).isTrue();
		assertThat(new int[] {human.getX(), human.getY(), human.getZ()}).containsExactly(1000, 2001, 0);	// whole mm
		assertThat(human.getMass()).isEqualTo(65000f);
		assertThat(human.getVolume()).isEqualTo(63000f);
		assertThat(human.getState2ActionType()).isEqualTo(12);
		assertThat(human.getMatrixFuncID()).isEqualTo(205);
		assertThat(human.getAttributes()).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9);
		assertThat(human.getTypes(ISaveData.TypesKind.influence)[1]).isEqualTo(33);
		assertThat(human.getDirections()).containsOnlyKeys(ISaveData.DirectionKind.velocityActive, ISaveData.DirectionKind.chest);
		assertThat(human.getDirections().get(ISaveData.DirectionKind.velocityActive).power).isEqualTo(1200f);
		assertThat(human.getInventory()).containsExactly(Map.entry(InventoryPlace.rightHand, 30001));
		assertThat(human.getHeldBy()).isNull();
		assertThat(human.getSide()).isNull();

		LoadedWorld.LoadedObject knife = world.get(30001);
		assertThat(knife.getClassName()).isEqualTo("org.socialworld.objects.concrete.tools.Knife");
		assertThat(knife.hasPosition()).isFalse();
		assertThat(knife.getHeldBy().holderID).isEqualTo(7);
		assertThat(knife.getHeldBy().type).isEqualTo(ConnectionType.carried);
		assertThat(knife.getHeldBy().offsetX).isEqualTo(-300f);
		assertThat(knife.getSide()).isEqualTo(EnumSide.none);
		assertThat(knife.getAttributes()).isNull();
		assertThat(knife.getMatrixFuncID()).isZero();
		assertThat(world.get(30002).getSide()).isEqualTo(EnumSide.left);
	}

	@Test
	void anObjectWithoutTypeRows_has0Everywhere_inArraysOfAllPlaces() {
		InMemoryClassStore classes = WorldSavingTest.classesWithTheHuman();

		LoadedWorld world = WorldReading.read(written(classes), classes, MARK);

		for (ISaveData.TypesKind kind : ISaveData.TypesKind.values()) {
			assertThat(world.get(30002).getTypes(kind)).hasSize(EventType.MAX_EVENT_TYPE).containsOnly(0);
		}
		assertThat(world.get(7).getTypes(ISaveData.TypesKind.influence)).hasSize(EventType.MAX_EVENT_TYPE);
	}

	@Test
	void aClassIDWithoutClass_aMissingPosition_andAnUnknownType_areProblems() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		store.objects.add(new TableObject.WorldRow(7, SimulationObject_Type.humanoid.getIndex(), 4, 0, 0, 0f, 0f, 0, 0, null));
		store.objects.add(new TableObject.WorldRow(8, SimulationObject_Type.humanoid.getIndex(), 99, 0, 0, 0f, 0f, 0, 0, null));
		store.objects.add(new TableObject.WorldRow(9, SimulationObject_Type.humanoid.getIndex(), 4, 777, 0, 0f, 0f, 0, 0, null));
		store.objects.add(new TableObject.WorldRow(10, 99, 4, 0, 0, 0f, 0f, 0, 0, null));

		LoadedWorld world = WorldReading.read(store, WorldSavingTest.classesWithTheHuman(), MARK);

		assertThat(world.getProblems()).containsExactly(
				"object 8: class_id 99 is not in sw_class",
				"object 9: position 777 is not in sw_position",
				"object 10: unknown type 99");
		assertThat(world.get(8).getClassName()).isNull();
		assertThat(world.get(9).hasPosition()).isFalse();
		assertThat(world.get(10)).isNull();
	}

	@Test
	void theImagesOfTheMaterials_comeBackAsEntries_andUnknownMaterialsCriteriaAndObjects_areProblems() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		store.objects.add(new TableObject.WorldRow(7, SimulationObject_Type.humanoid.getIndex(), 4, 0, 0, 0f, 0f, 0, 0, null));
		store.materialImages.add(new TableKnldgMaterialImage.Row(7, Material.linen.getIndex(),
				KnowledgeFact_Criterion.material.getIndex(), Material.linen.getIndex(), 2.5));
		store.materialImages.add(new TableKnldgMaterialImage.Row(7, Material.linen.getIndex(),
				KnowledgeFact_Criterion.colour.getIndex(), Colour.navy.getIndex(), 1.5));
		store.materialImages.add(new TableKnldgMaterialImage.Row(7, 999, KnowledgeFact_Criterion.colour.getIndex(), 1, 1.0));
		store.materialImages.add(new TableKnldgMaterialImage.Row(7, Material.linen.getIndex(), 99, 1, 1.0));
		store.materialImages.add(new TableKnldgMaterialImage.Row(8, Material.linen.getIndex(),
				KnowledgeFact_Criterion.colour.getIndex(), 1, 1.0));

		LoadedWorld world = WorldReading.read(store, WorldSavingTest.classesWithTheHuman(), MARK);

		assertThat(world.getProblems()).containsExactly(
				"swknldg_materialimage: object 7 has the unknown material 999",
				"swknldg_materialimage: object 7 has the unknown criterion 99",
				"swknldg_materialimage: a row of object 8, which is not in the saved world");
		MaterialImages images = MaterialImages.of(world.get(7).getMaterialImages());
		assertThat(images.encounters(Material.linen)).isEqualTo(2.5);
		assertThat(images.count(Material.linen, KnowledgeFact_Criterion.colour, Colour.navy.getIndex())).isEqualTo(1.5);
	}

	@Test
	void rowsOfObjectsThatAreNotSaved_andUnknownKindsConnectionsAndSides_areProblems() {
		InMemoryWorldStore store = new InMemoryWorldStore(1);
		store.objects.add(new TableObject.WorldRow(7, SimulationObject_Type.humanoid.getIndex(), 4, 0, 0, 0f, 0f, 0, 0, null));
		store.objects.add(new TableObject.WorldRow(30001, SimulationObject_Type.item.getIndex(), 4, 0, 0, 0f, 0f, 0, 0, null));
		store.attributes.put(8, new int[] {1});
		Map<Integer, int[]> reaction = new LinkedHashMap<Integer, int[]>();
		reaction.put(9, new int[] {0, 1});
		store.types.put(ISaveData.TypesKind.reaction, reaction);
		store.directions.add(new TableObjectDirection.Row(7, TableObjectDirection.KIND_VIEW, 0f, 1f, 0f, 1f));
		Map<InventoryPlace, Integer> places = new EnumMap<InventoryPlace, Integer>(InventoryPlace.class);
		places.put(InventoryPlace.leftHand, 30001);
		store.inventories.put(12, places);
		store.itemPlaces.add(new TableItemPlace.Row(30001, 7, 77, 0f, 0f, 0f));
		store.sides.put(30001, 5);

		LoadedWorld world = WorldReading.read(store, WorldSavingTest.classesWithTheHuman(), MARK);

		assertThat(world.getProblems()).containsExactly(
				"sw_attribute: a row of object 8, which is not in the saved world",
				"sw_reactionbyevent: a row of object 9, which is not in the saved world",
				"sw_objectdirection: object 7 has the unknown kind " + TableObjectDirection.KIND_VIEW,
				"sw_inventory: a row of object 12, which is not in the saved world",
				"sw_item_place: item 30001 has the unknown connection 77",
				"sw_item: item 30001 has the unknown side 5");
	}

	@Test
	void everyKindOfDirection_findsItsNumberInTheTable_andBack() {
		for (ISaveData.DirectionKind kind : ISaveData.DirectionKind.values()) {
			assertThat(WorldReading.directionKind(WorldSaveData.kindInTable(kind))).isEqualTo(kind);
		}
		assertThat(WorldReading.directionKind(TableObjectDirection.KIND_VIEW)).isNull();
		assertThat(WorldReading.directionKind(0)).isNull();
	}

	@Test
	void aTableThatCannotBeRead_isAProblem_notAnException() {
		InMemoryWorldStore store = new InMemoryWorldStore(1) {
			@Override
			public Map<Integer, int[]> readAttributes() {
				throw new IllegalStateException("sw_attribute is missing");
			}
		};

		LoadedWorld world = WorldReading.read(store, new InMemoryClassStore(), MARK);

		assertThat(world.getProblems()).containsExactly(
				"the tables cannot be read: java.lang.IllegalStateException: sw_attribute is missing");
	}
}
