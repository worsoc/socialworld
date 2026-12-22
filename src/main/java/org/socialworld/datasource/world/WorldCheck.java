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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.objects.Animal;
import org.socialworld.objects.God;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.Item;
import org.socialworld.objects.Magic;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.properties.IContainer;

/**
 * The check before loading (save concept, step 7b, 2026-11-30): does the saved world fit together? Everything is
 * checked and collected, nothing is repaired (D13). Any problem stops the loading; the notes only say what loading
 * will do differently from the saved world (e.g. a test matrix).
 * <ul>
 * <li>the problems of reading (WorldReading)</li>
 * <li>sw_class: every entry loads (ClassRegistry, concept 4.1); every object's class fits its type</li>
 * <li>as many objects as the mark says</li>
 * <li>every animal and human has its attributes, every item its side</li>
 * <li>inventory and sw_item_place (D13): an item on a place is carried by that human, an item carried by a human
 * lies on one of its places, no item on two places, only animals and humans have an inventory, every holder exists
 * and holds nothing in a circle, a holder with inside is a container</li>
 * </ul>
 */
public final class WorldCheck {

	/** What the check found. */
	public static final class Result {
		private final List<String> problems = new ArrayList<String>();
		private final List<String> notes = new ArrayList<String>();

		/** @return true if nothing stops the loading */
		public boolean isLoadable() {
			return problems.isEmpty();
		}

		public List<String> getProblems() {
			return Collections.unmodifiableList(problems);
		}

		public List<String> getNotes() {
			return Collections.unmodifiableList(notes);
		}

		/** @return the lines for the console: first the problems, then the notes */
		public String report() {
			StringBuilder text = new StringBuilder();
			if (problems.isEmpty()) text.append("World check: the saved world fits together");
			else text.append("World check: ").append(problems.size()).append(" problems, the world is not loaded");
			for (String problem : problems) text.append("\n  problem: ").append(problem);
			for (String note : notes) text.append("\n  note: ").append(note);
			return text.toString();
		}
	}

	private WorldCheck() {
	}

	/** Checks the saved world with the classes in sw_class. */
	public static Result checkSavedWorld(LoadedWorld world) {
		return check(world, new TableClassStore());
	}

	static Result check(LoadedWorld world, ClassStore classes) {
		Result result = new Result();
		result.problems.addAll(world.getProblems());
		checkClassStore(classes, result);
		checkCount(world, result);
		for (LoadedWorld.LoadedObject o : world.getObjects()) checkObject(o, result);
		checkInventoryAndHolders(world, result);
		return result;
	}

	private static void checkClassStore(ClassStore classes, Result result) {
		try {
			ClassRegistry.checkBeforeLoad(classes);
		}
		catch (IllegalStateException e) {
			result.problems.add(e.getMessage());
		}
	}

	private static void checkCount(LoadedWorld world, Result result) {
		if (world.getMark() == null) {
			result.problems.add("there is no mark in sw_world");
			return;
		}
		int count = world.getObjects().size();
		if (count != world.getMark().objectCount)
			result.problems.add("the mark says " + world.getMark().objectCount + " objects, " + count + " were read");
	}

	/** @return the class every object of the type must be (Human for a human, Item for an item ...), null for none */
	static Class<?> baseClassOf(SimulationObject_Type type) {
		switch (type) {
		case humanoid:		return Humanoid.class;
		case animal:	return Animal.class;
		case item:		return Item.class;
		case god:		return God.class;
		case magic:		return Magic.class;
		default:		return null;
		}
	}

	/** @return the class, null if it does not load (that is a problem of sw_class already) */
	private static Class<?> classOf(String className) {
		if (className == null) return null;
		try {
			return Class.forName(className, false, WorldCheck.class.getClassLoader());
		}
		catch (ClassNotFoundException | LinkageError e) {
			return null;
		}
	}

	private static void checkObject(LoadedWorld.LoadedObject o, Result result) {
		Class<?> base = baseClassOf(o.getType());
		Class<?> type = classOf(o.getClassName());
		if (base != null && type != null && !base.isAssignableFrom(type))
			result.problems.add("object " + o.getID() + ": the class " + o.getClassName() + " is no " + base.getSimpleName()
					+ ", but the type is " + o.getType());

		boolean isAnimal = o.getType() == SimulationObject_Type.humanoid || o.getType() == SimulationObject_Type.animal;
		if (isAnimal && o.getAttributes() == null)
			result.problems.add("object " + o.getID() + ": " + withArticle(o.getType()) + " without attributes");
		if (isAnimal && o.getMatrixFuncID() <= 0)
			result.notes.add("object " + o.getID() + ": no matrix from swpool_matrix, it gets a test matrix (D14)");
		if (!isAnimal && !o.getInventory().isEmpty())
			result.problems.add("object " + o.getID() + ": " + withArticle(o.getType()) + " with an inventory");
		if (o.getType() == SimulationObject_Type.item && o.getSide() == null)
			result.problems.add("item " + o.getID() + ": no side in sw_item");
	}

	private static void checkInventoryAndHolders(LoadedWorld world, Result result) {
		// which human holds an item on which place; an item on two places is a problem
		Map<Integer, Integer> humanOfItem = new HashMap<Integer, Integer>();
		Map<Integer, InventoryPlace> placeOfItem = new HashMap<Integer, InventoryPlace>();
		for (LoadedWorld.LoadedObject human : world.getObjects()) {
			for (Map.Entry<InventoryPlace, Integer> place : human.getInventory().entrySet()) {
				int itemID = place.getValue();
				String where = "item " + itemID + " on " + place.getKey() + " of " + human.getID();
				LoadedWorld.LoadedObject item = world.get(itemID);
				if (item == null) {
					result.problems.add(where + ": the item is not in the saved world");
					continue;
				}
				if (humanOfItem.containsKey(itemID)) {
					result.problems.add(where + ": it is on " + placeOfItem.get(itemID) + " of "
							+ humanOfItem.get(itemID) + " too");
					continue;
				}
				humanOfItem.put(itemID, human.getID());
				placeOfItem.put(itemID, place.getKey());
				LoadedWorld.HeldBy heldBy = item.getHeldBy();
				if (heldBy == null || heldBy.type != ConnectionType.carried || heldBy.holderID != human.getID())
					result.problems.add(where + ": in sw_item_place it is " + describe(heldBy) + ", not carried by "
							+ human.getID());
			}
		}

		for (LoadedWorld.LoadedObject item : world.getObjects()) {
			LoadedWorld.HeldBy heldBy = item.getHeldBy();
			if (heldBy == null) continue;
			LoadedWorld.LoadedObject holder = world.get(heldBy.holderID);
			if (holder == null) {
				result.problems.add("object " + item.getID() + ": its holder " + heldBy.holderID + " is not in the saved world");
				continue;
			}
			if (heldBy.type == ConnectionType.carried && holder.getType() == SimulationObject_Type.humanoid
					&& !Integer.valueOf(holder.getID()).equals(humanOfItem.get(item.getID())))
				result.problems.add("object " + item.getID() + ": carried by " + holder.getID()
						+ ", but on none of its places in sw_inventory");
			if (heldBy.type == ConnectionType.inside) {
				Class<?> holderClass = classOf(holder.getClassName());
				if (holderClass != null && !IContainer.class.isAssignableFrom(holderClass))
					result.problems.add("object " + item.getID() + ": inside " + holder.getID() + ", which is no container ("
							+ holder.getClassName() + ")");
			}
		}
		checkCircles(world, result);
	}

	/** An object that holds itself, directly or over others, could never be put anywhere. */
	private static void checkCircles(LoadedWorld world, Result result) {
		for (LoadedWorld.LoadedObject start : world.getObjects()) {
			Set<Integer> seen = new HashSet<Integer>();
			LoadedWorld.LoadedObject current = start;
			while (current != null && current.getHeldBy() != null) {
				if (!seen.add(current.getID())) {
					// only the objects in the circle report it, not those that hang on it
					if (current.getID() == start.getID())
						result.problems.add("object " + start.getID() + ": its holders go round in a circle");
					break;
				}
				current = world.get(current.getHeldBy().holderID);
			}
		}
	}

	private static String withArticle(SimulationObject_Type type) {
		return ("aeiou".indexOf(type.toString().charAt(0)) >= 0 ? "an " : "a ") + type;
	}

	private static String describe(LoadedWorld.HeldBy heldBy) {
		return (heldBy == null) ? "held by nobody" : heldBy.type + " by " + heldBy.holderID;
	}
}
