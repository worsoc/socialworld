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

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;

/**
 * The check before loading (save concept, step 7b, 2026-11-30): everything that does not fit together is collected,
 * nothing is repaired (D13). The worlds are made by hand; no database.
 */
class WorldCheckTest {

	private static final String HUMAN = "org.socialworld.objects.Human";
	private static final String KNIFE = "org.socialworld.objects.concrete.tools.Knife";
	private static final String SACK = "org.socialworld.objects.concrete.containers.Sack";
	private static final String BREAD = "org.socialworld.objects.concrete.eatable.bakery.Bread";

	/** A world with the mark for its objects, made by the test. */
	private static final class World {
		final LoadedWorld world;

		World(int objectCount) {
			world = new LoadedWorld(new WorldMark("2026-11-30 11:01:02", 0L, objectCount, WorldSaving.FORMAT_VERSION, null));
		}

		LoadedWorld.LoadedObject human(int id) {
			LoadedWorld.LoadedObject o = new LoadedWorld.LoadedObject(id, SimulationObject_Type.humanoid, HUMAN);
			o.attributes = new int[9];
			o.matrixFuncID = 205;
			world.add(o);
			return o;
		}

		LoadedWorld.LoadedObject item(int id, String className) {
			LoadedWorld.LoadedObject o = new LoadedWorld.LoadedObject(id, SimulationObject_Type.item, className);
			o.side = EnumSide.none;
			world.add(o);
			return o;
		}
	}

	private static InMemoryClassStore classes() {
		InMemoryClassStore classes = new InMemoryClassStore();
		classes.insert(1, HUMAN);
		classes.insert(2, KNIFE);
		classes.insert(3, SACK);
		classes.insert(4, BREAD);
		return classes;
	}

	private static LoadedWorld.HeldBy held(int holderID, ConnectionType type) {
		return new LoadedWorld.HeldBy(holderID, type, 0f, 0f, 0f);
	}

	/** A human with a knife in the right hand and a sack on the back, a bread inside the sack. */
	private static World aFittingWorld() {
		World w = new World(4);
		LoadedWorld.LoadedObject human = w.human(7);
		human.inventory.put(InventoryPlace.rightHand, 30001);
		human.inventory.put(InventoryPlace.back, 30002);
		w.item(30001, KNIFE).heldBy = held(7, ConnectionType.carried);
		w.item(30002, SACK).heldBy = held(7, ConnectionType.carried);
		w.item(30003, BREAD).heldBy = held(30002, ConnectionType.inside);
		return w;
	}

	@Test
	void aWorldThatFitsTogether_isLoadable_withoutProblemsOrNotes() {
		WorldCheck.Result result = WorldCheck.check(aFittingWorld().world, classes());

		assertThat(result.getProblems()).isEmpty();
		assertThat(result.getNotes()).isEmpty();
		assertThat(result.isLoadable()).isTrue();
		assertThat(result.report()).isEqualTo("World check: the saved world fits together");
	}

	@Test
	void theProblemsOfReading_andAMarkThatCountsOtherwise_stopTheLoading() {
		World w = aFittingWorld();
		w.world.problem("object 8: class_id 99 is not in sw_class");
		w.world.add(new LoadedWorld.LoadedObject(30004, SimulationObject_Type.item, BREAD));

		WorldCheck.Result result = WorldCheck.check(w.world, classes());

		assertThat(result.isLoadable()).isFalse();
		assertThat(result.getProblems()).containsExactly(
				"object 8: class_id 99 is not in sw_class",
				"the mark says 4 objects, 5 were read",
				"item 30004: no side in sw_item");
	}

	@Test
	void anEntryOfSwClassThatDoesNotLoad_stopsTheLoading() {
		InMemoryClassStore classes = classes();
		classes.insert(5, "org.socialworld.objects.Gone");

		WorldCheck.Result result = WorldCheck.check(aFittingWorld().world, classes);

		assertThat(result.getProblems()).hasSize(1);
		assertThat(result.getProblems().get(0)).contains("org.socialworld.objects.Gone", "Knopf „Klassen“");
	}

	@Test
	void aClassThatDoesNotFitTheType_anAnimalWithoutAttributes_andAnItemWithAnInventory_areProblems() {
		World w = new World(3);
		w.human(7).attributes = null;
		w.world.add(new LoadedWorld.LoadedObject(8, SimulationObject_Type.humanoid, KNIFE));
		w.world.get(8).attributes = new int[9];
		w.world.get(8).matrixFuncID = 1;
		LoadedWorld.LoadedObject sack = w.item(30002, SACK);
		sack.inventory.put(InventoryPlace.leftHand, 7);

		WorldCheck.Result result = WorldCheck.check(w.world, classes());

		assertThat(result.getProblems()).containsExactly(
				"object 7: a humanoid without attributes",
				"object 8: the class " + KNIFE + " is no Humanoid, but the type is humanoid",
				"object 30002: an item with an inventory",
				"item 7 on leftHand of 30002: in sw_item_place it is held by nobody, not carried by 30002");
	}

	@Test
	void inventoryAndItemPlaces_mustTellTheSame_D13() {
		World w = new World(5);
		LoadedWorld.LoadedObject human = w.human(7);
		LoadedWorld.LoadedObject other = w.human(8);
		human.inventory.put(InventoryPlace.rightHand, 30001);	// carried by 8 instead
		human.inventory.put(InventoryPlace.leftHand, 30002);		// also on a place of 8
		other.inventory.put(InventoryPlace.mouth, 30002);
		w.item(30001, KNIFE).heldBy = held(8, ConnectionType.carried);
		w.item(30002, BREAD).heldBy = held(7, ConnectionType.carried);
		w.item(30003, BREAD).heldBy = held(7, ConnectionType.carried);	// on no place

		WorldCheck.Result result = WorldCheck.check(w.world, classes());

		assertThat(result.getProblems()).containsExactly(
				"item 30001 on rightHand of 7: in sw_item_place it is carried by 8, not carried by 7",
				"item 30002 on mouth of 8: it is on leftHand of 7 too",
				"object 30001: carried by 8, but on none of its places in sw_inventory",
				"object 30003: carried by 7, but on none of its places in sw_inventory");
	}

	@Test
	void unknownIDs_aHolderThatIsNoContainer_andACircle_areProblems() {
		World w = new World(5);
		w.human(7).inventory.put(InventoryPlace.rightHand, 39999);
		w.item(30001, KNIFE).heldBy = held(39998, ConnectionType.inside);
		w.item(30002, BREAD).heldBy = held(30003, ConnectionType.inside);
		w.item(30003, SACK).heldBy = held(30002, ConnectionType.inside);
		w.item(30004, BREAD).heldBy = held(30003, ConnectionType.inside);	// hangs on the circle, is not in it

		WorldCheck.Result result = WorldCheck.check(w.world, classes());

		assertThat(result.getProblems()).containsExactly(
				"item 39999 on rightHand of 7: the item is not in the saved world",
				"object 30001: its holder 39998 is not in the saved world",
				"object 30003: inside 30002, which is no container (" + BREAD + ")",
				"object 30002: its holders go round in a circle",
				"object 30003: its holders go round in a circle");
	}

	@Test
	void aHumanWithoutMatrixFromThePool_isANote_notAProblem() {
		World w = new World(1);
		w.human(7).matrixFuncID = 0;

		WorldCheck.Result result = WorldCheck.check(w.world, classes());

		assertThat(result.isLoadable()).isTrue();
		assertThat(result.getNotes()).containsExactly("object 7: no matrix from swpool_matrix, it gets a test matrix (D14)");
		assertThat(result.report()).isEqualTo("World check: the saved world fits together\n"
				+ "  note: object 7: no matrix from swpool_matrix, it gets a test matrix (D14)");
	}

	@Test
	void withoutAMark_theWorldIsNotLoaded() {
		LoadedWorld world = new LoadedWorld(null);

		WorldCheck.Result result = WorldCheck.check(world, classes());

		assertThat(result.getProblems()).containsExactly("there is no mark in sw_world");
		assertThat(result.report()).startsWith("World check: 1 problems, the world is not loaded\n  problem: there is no mark");
	}
}
