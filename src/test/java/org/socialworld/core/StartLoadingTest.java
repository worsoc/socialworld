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
package org.socialworld.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.tablesSimulation.knowledge.TableKnldgMaterialImage;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.WriteAccessToSimulationObject;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.application.InventoryCalculator;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ObjectByPositionSearch;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.TableItemPlace;
import org.socialworld.datasource.tablesSimulation.TableObjectDirection;
import org.socialworld.datasource.tablesSimulation.TablePosition;
import org.socialworld.datasource.world.InMemoryClassStore;
import org.socialworld.datasource.world.InMemoryWorldStore;
import org.socialworld.datasource.world.LoadedWorld;
import org.socialworld.datasource.world.WorldReading;
import org.socialworld.datasource.world.WorldSaving;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.access.HiddenItem;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.objects.enums.EnumSide;

/**
 * Building and linking the loaded objects (save concept, steps 7c and 7d, 2026-11-30): objects made by the creation
 * (a human with a shoe on the foot and a sack on the back, an apple in the sack) are saved into memory, read back,
 * built anew and linked by StartLoading; saved once more, they give the same rows. Needs the database (the creation
 * and the states read their tables); writes only into memory.
 */
class StartLoadingTest {

	private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 30, 12, 0);

	private static HiddenSimulationObject create(ObjectMaster master, SimulationObject_Type type, String className,
			List<SimulationObject> objects) {
		int index = master.createSimulationObject(type, className);
		assertThat(index).isGreaterThanOrEqualTo(0);
		int objectID = master.getObjectIDForIncompleteObjectIndex(index);
		IncompleteSimulationObject incomplete = master.getIncompleteObject(index, objectID);
		objects.add(incomplete.getObject());
		return incomplete.getHiddenObject();
	}

	private static List<String> rows(InMemoryWorldStore store) {
		List<String> rows = new ArrayList<String>();
		for (TableObject.WorldRow o : store.objects)
			rows.add("object " + o.id + " " + o.type + " " + o.classID + " " + o.position + " " + o.state2act + " " + o.mass
					+ " " + o.volume + " " + o.matrixFuncID);
		for (TablePosition.Row p : store.positions) rows.add("position " + p.posID + " " + p.x + " " + p.y + " " + p.z);
		for (Map.Entry<Integer, int[]> a : store.attributes.entrySet())
			rows.add("attributes " + a.getKey() + " " + Arrays.toString(a.getValue()));
		for (ISaveData.TypesKind kind : ISaveData.TypesKind.values())
			for (Map.Entry<Integer, int[]> t : store.types.get(kind).entrySet())
				rows.add(kind + " " + t.getKey() + " " + Arrays.hashCode(t.getValue()));
		for (TableObjectDirection.Row d : store.directions)
			rows.add("direction " + d.id + " " + d.kind + " " + d.x + " " + d.y + " " + d.z + " " + d.power);
		rows.add("inventories " + store.inventories);
		for (TableItemPlace.Row r : store.itemPlaces)
			rows.add("item place " + r.itemID + " " + r.holderID + " " + r.connection + " " + r.offsetX + " " + r.offsetY
					+ " " + r.offsetZ);
		rows.add("sides " + store.sides);
		for (TableKnldgMaterialImage.Row m : store.materialImages)
			rows.add("material image " + m.objectID + " " + m.material + " " + m.criterion + " " + m.value + " " + m.count);
		return rows;
	}

	/**
	 * A human with a left shoe on the foot and a sack on the back, an apple in the sack, equipped on the rails of the
	 * start (as StartCreation does), saved into the store.
	 */
	private static List<SimulationObject> anEquippedHuman(ObjectMaster master, InMemoryClassStore classes,
			InMemoryWorldStore saved) {
		List<SimulationObject> originals = new ArrayList<SimulationObject>();
		HiddenAnimal human = (HiddenAnimal) create(master, SimulationObject_Type.humanoid, "org.socialworld.objects.Human", originals);
		human.setMass(65000f, 63000f);
		human.setVelocityActive(new Direction(PropertyName.simobj_velocityActive, new Vector(0.6f, 0.8f, 0f), 1200f));
		human.setVelocityPassive(new Direction(PropertyName.simobj_velocityPassive, new Vector(1f, 0f, 0f), 200f));
		human.setDirectionChest(new Vector(0f, 1f, 0f));
		human.setDirectionActiveMove(new Vector(0.6f, 0.8f, 0f));
		human.setInventory(new Inventory(SimulationObject_Type.humanoid));
		// the images of the materials (build plan M11 N7): linen three times, as the start gives a trade
		Map<KnowledgeFact_Criterion, Integer> linen = new EnumMap<KnowledgeFact_Criterion, Integer>(KnowledgeFact_Criterion.class);
		linen.put(KnowledgeFact_Criterion.colour, Colour.linen.getIndex());
		linen.put(KnowledgeFact_Criterion.gloss, Gloss.matte.getIndex());
		assertThat(human.learnMaterial(Material.linen, linen, 3, 20)).isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS);
		HiddenItem shoe = (HiddenItem) create(master, SimulationObject_Type.item,
				"org.socialworld.objects.concrete.clothes.Shoe", originals);
		shoe.setSide(EnumSide.left);
		shoe.setMass(400f, 350f);
		create(master, SimulationObject_Type.item, "org.socialworld.objects.concrete.eatable.fruits.Apple", originals);
		create(master, SimulationObject_Type.item, "org.socialworld.objects.concrete.containers.Sack", originals);

		InventoryCalculator rail = InventoryCalculator.getInstance();
		AccessTokenCore token = AccessTokenCore.getValid();
		assertThat(rail.startPutToInventory(token, human, InventoryPlace.leftFootShoe, originals.get(1))).isTrue();
		assertThat(rail.startPutToInventory(token, human, InventoryPlace.back, originals.get(3))).isTrue();
		assertThat(rail.startPutIntoContainer(token, originals.get(3), originals.get(2))).isTrue();

		assertThat(WorldSaving.save(originals, saved, classes, 0L, NOW, null).succeeded()).isTrue();
		return originals;
	}

	@Test
	void createdObjects_savedReadBuiltAndLinkedAnew_saveTheSameRows() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		ObjectMaster master = ObjectMaster.getInstance();
		InMemoryClassStore classes = new InMemoryClassStore();
		InMemoryWorldStore saved = new InMemoryWorldStore(1);
		List<SimulationObject> originals = anEquippedHuman(master, classes, saved);

		LoadedWorld world = WorldReading.read(saved, classes, saved.readMark());
		assertThat(world.getProblems()).isEmpty();
		StartLoading loading = new StartLoading(master, new ObjectByPositionSearch(1));
		StartLoading.Result result = loading.load(world);

		assertThat(result.problems).isEmpty();
		assertThat(result.objects).isEqualTo(4);
		assertThat(result.positions).isEqualTo(4);
		assertThat(result.inventories).isEqualTo(1);
		assertThat(result.onPlaces).isEqualTo(2);
		assertThat(result.inContainers).isEqualTo(1);
		assertThat(result.itemPlaces).isEqualTo(3);
		assertThat(result.toString()).startsWith("World: 4 objects loaded, 4 positions, 1 attribute arrays (")
				.contains("1 inventory rows (2 items on places), 3 item places (1 in containers), 3 items, 3 material image rows, 0 problems");
		assertThat(result.materialImages).isEqualTo(3);
		List<SimulationObject> loaded = new ArrayList<SimulationObject>();
		for (SimulationObject original : originals) {
			SimulationObject built = master.getSimulationObject(original.getObjectID());
			assertThat(built).isNotSameAs(original);
			assertThat(built.getClass()).isEqualTo(original.getClass());
			loaded.add(built);
		}
		// what saving the running world collects (save concept V2b): every object, in the order of the IDs
		List<SimulationObject> all = master.getAllSimulationObjects();
		assertThat(all).containsAll(loaded).doesNotContainAnyElementsOf(originals);
		assertThat(all).isSortedAccordingTo(Comparator.comparingInt(SimulationObject::getObjectID));
		InMemoryWorldStore savedAgain = new InMemoryWorldStore(1);
		assertThat(WorldSaving.save(loaded, savedAgain, classes, 0L, NOW, null).succeeded()).isTrue();

		// F11 (save concept V2b): the velocities and the active move are not loaded, so they are not saved again
		assertThat(result.notLoadedMotions).isEqualTo(3);
		assertThat(result.toString()).contains("note: 3 velocities and active moves not loaded (F11)");
		List<String> withoutMotions = new ArrayList<String>(rows(saved));
		int humanID = originals.get(0).getObjectID();
		for (int kind : new int[] {TableObjectDirection.KIND_VELOCITY_ACTIVE, TableObjectDirection.KIND_VELOCITY_PASSIVE,
				TableObjectDirection.KIND_ACTIVE_MOVE}) {
			assertThat(withoutMotions.removeIf(row -> row.startsWith("direction " + humanID + " " + kind + " "))).isTrue();
		}
		assertThat(rows(savedAgain)).containsExactlyElementsOf(withoutMotions);
		assertThat(rows(saved)).anyMatch(row -> row.startsWith("direction " + humanID + " "
				+ TableObjectDirection.KIND_CHEST + " "));
		assertThat(rows(saved)).anyMatch(row -> row.startsWith("attributes " + originals.get(0).getObjectID()));
		assertThat(saved.sides).containsValue(EnumSide.left.ordinal());
		assertThat(saved.itemPlaces).hasSize(3);
		assertThat(rows(saved)).contains("material image " + humanID + " " + Material.linen.getIndex() + " "
				+ KnowledgeFact_Criterion.material.getIndex() + " " + Material.linen.getIndex() + " 3.0");
	}

	@Test
	void aSavedOffsetThatIsNotTheOneOfThePlace_isAProblem() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		ObjectMaster master = ObjectMaster.getInstance();
		InMemoryClassStore classes = new InMemoryClassStore();
		InMemoryWorldStore saved = new InMemoryWorldStore(1);
		List<SimulationObject> originals = anEquippedHuman(master, classes, saved);
		int shoeID = originals.get(1).getObjectID();
		// the shoe saved with the offset of the right foot
		for (int i = 0; i < saved.itemPlaces.size(); i++) {
			TableItemPlace.Row r = saved.itemPlaces.get(i);
			if (r.itemID == shoeID) saved.itemPlaces.set(i, new TableItemPlace.Row(r.itemID, r.holderID, r.connection,
					-150f, r.offsetY, r.offsetZ));
		}

		StartLoading.Result result = new StartLoading(master, new ObjectByPositionSearch(1))
				.load(WorldReading.read(saved, classes, saved.readMark()));

		assertThat(result.onPlaces).isEqualTo(2);
		assertThat(result.problems).containsExactly("object " + shoeID
				+ ": the saved offset (-150.0, 0.0, -800.0) is not the one of leftFootShoe (150.0, 0.0, -800.0)");
	}

	@Test
	void aHeldObjectThatIsNeitherOnAPlaceNorInAContainer_isAProblem() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		ObjectMaster master = ObjectMaster.getInstance();
		InMemoryClassStore classes = new InMemoryClassStore();
		InMemoryWorldStore saved = new InMemoryWorldStore(1);
		List<SimulationObject> originals = anEquippedHuman(master, classes, saved);
		int humanID = originals.get(0).getObjectID();
		int shoeID = originals.get(1).getObjectID();
		// the shoe still carried by the human in sw_item_place, but on none of its places (step 7b stops this before)
		saved.inventories.get(humanID).remove(InventoryPlace.leftFootShoe);

		StartLoading.Result result = new StartLoading(master, new ObjectByPositionSearch(1))
				.load(WorldReading.read(saved, classes, saved.readMark()));

		assertThat(result.onPlaces).isEqualTo(1);
		assertThat(result.inContainers).isEqualTo(1);
		assertThat(result.problems).containsExactly(
				"object " + shoeID + ": carried by " + humanID + ", but neither on a place nor in a container");
	}

	@Test
	void aClassThatIsNotOfTheType_isNotBuilt_andIsAProblem() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		ObjectMaster master = ObjectMaster.getInstance();
		List<SimulationObject> originals = new ArrayList<SimulationObject>();
		create(master, SimulationObject_Type.item, "org.socialworld.objects.concrete.eatable.fruits.Apple", originals);
		InMemoryClassStore classes = new InMemoryClassStore();
		InMemoryWorldStore saved = new InMemoryWorldStore(1);
		WorldSaving.save(originals, saved, classes, 0L, NOW, null);
		// the apple's class written as a human's: the checks of step 7b would stop this before
		TableObject.WorldRow apple = saved.objects.remove(0);
		saved.objects.add(new TableObject.WorldRow(apple.id, apple.type, classes.readAll().firstKey(), apple.position,
				apple.state2act, apple.mass, apple.volume, apple.matrixFuncID, apple.locBase9, apple.locBase25));
		classes.updateName(classes.readAll().firstKey(), "org.socialworld.objects.Human");

		StartLoading.Result result = new StartLoading(master, new ObjectByPositionSearch(1))
				.buildObjects(WorldReading.read(saved, classes, saved.readMark()));

		assertThat(result.objects).isZero();
		assertThat(result.problems).containsExactly(
				"object " + apple.id + ": org.socialworld.objects.Human could not be built as item");
	}
}
