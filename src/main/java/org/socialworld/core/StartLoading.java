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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.attributes.AttributeArray;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.FunctionBase;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.application.InventoryCalculator;
import org.socialworld.calculation.functions.FunctionByMatrix;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ObjectByPositionSearch;
import org.socialworld.datasource.pool.FunctionPool;
import org.socialworld.datasource.world.LoadedWorld;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.WriteAccessToSimulationObject;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.access.HiddenItem;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.objects.connections.ConnectionType;

/**
 * Loading the saved world at the start (save concept, step 7c, 2026-11-30), the counterpart of StartCreation: every
 * object of the LoadedWorld (read by WorldReading, checked by WorldCheck) is built with its saved ID and class
 * (ObjectMaster.loadSimulationObject) and gets its values through its hidden object, the same way the creation
 * sets the drawn ones. The values that lie in the swstate_ tables (composition, appearance, eatable, seer) the states
 * read themselves by their objectID.
 * <p>
 * Then the objects are linked (step 7d) on the same rails as at the creation (InventoryCalculator, token core):
 * first the places of the humans, then the contents of the containers, the outer ones first. The offset comes about
 * as at the creation (Inventory.offsetOf the place, 0 inside a container); the saved one is only compared. Every
 * held object has to be linked so.
 * <p>
 * Nothing is repaired: what cannot be set or linked becomes a problem, and a world with problems is not started
 * (step 7e).
 */
final class StartLoading {

	/**
	 * What loading did; toString gives the line for the console, in the form of the line of saving
	 * (WorldSaving.Result), so the two can be compared.
	 */
	static final class Result {
		int objects;
		int positions;
		int attributeArrays;
		int testMatrices;
		int directions;
		int inventories;	// the rows of sw_inventory: every holder with an inventory
		int onPlaces;		// the items put on a place (one on two places counts twice)
		int inContainers;
		int items;			// the rows of sw_item: every item with its side
		int itemPlaces;		// the rows of sw_item_place: every object linked to a place or a container
		int materialImages;	// the rows of swknldg_materialimage set (build plan M11 N7)
		final List<String> problems = new ArrayList<String>();
		final List<String> notes = new ArrayList<String>();
		// F11 (save concept V2b): active and passive velocity and the active move, read but not set
		int notLoadedMotions;

		boolean succeeded() {
			return problems.isEmpty();
		}

		@Override
		public String toString() {
			StringBuilder text = new StringBuilder("World: " + objects + " objects loaded, " + positions + " positions, "
					+ attributeArrays + " attribute arrays (" + testMatrices + " with a test matrix, no func_id), "
					+ directions + " directions, " + inventories + " inventory rows (" + onPlaces + " items on places), "
					+ itemPlaces + " item places (" + inContainers + " in containers), " + items + " items, " + materialImages
					+ " material image rows, " + problems.size() + " problems");
			for (String problem : problems) text.append("\n  problem: ").append(problem);
			if (notLoadedMotions > 0) text.append("\n  note: ").append(notLoadedMotions).append(" velocities and active "
					+ "moves not loaded (F11): those objects stand still, their actions are not saved (L12)");
			for (String note : notes) text.append("\n  note: ").append(note);
			return text.toString();
		}
	}

	/** how far a saved offset may lie from the one the rails give, in mm (the offsets are whole mm) */
	static final float OFFSET_TOLERANCE = 0.01f;

	private static final AccessTokenCore tokenCore = AccessTokenCore.getValid();

	private final ObjectMaster objectMaster;
	private final ObjectByPositionSearch searchByPosition;

	/** The objects built, by their ID, with their hidden objects (linked in step 7d). */
	private final Map<Integer, IncompleteSimulationObject> built = new LinkedHashMap<Integer, IncompleteSimulationObject>();

	StartLoading(ObjectMaster objectMaster, ObjectByPositionSearch searchByPosition) {
		this.objectMaster = objectMaster;
		this.searchByPosition = searchByPosition;
	}

	/** @return the objects built so far, by their ID */
	Map<Integer, IncompleteSimulationObject> getBuilt() {
		return Collections.unmodifiableMap(built);
	}

	/** Builds every object of the world and links them; links only when every object was built without problem. */
	Result load(LoadedWorld world) {
		Result result = buildObjects(world);
		if (result.succeeded()) linkObjects(world, result);
		return result;
	}

	/** Builds every object of the world and sets its values. */
	Result buildObjects(LoadedWorld world) {
		Result result = new Result();
		for (LoadedWorld.LoadedObject o : world.getObjects()) {
			int index = objectMaster.loadSimulationObject(o.getType(), o.getID(), o.getClassName());
			if (index < 0) {
				result.problems.add("object " + o.getID() + ": " + o.getClassName() + " could not be built as " + o.getType());
				continue;
			}
			IncompleteSimulationObject incomplete = objectMaster.getIncompleteObject(index, o.getID());
			SimulationObject object = incomplete.getObject();
			setValues(o, incomplete.getHiddenObject(), result);
			built.put(o.getID(), incomplete);
			searchByPosition.addObject(object);
			result.objects++;
			if (o.hasPosition()) result.positions++;
		}
		return result;
	}

	/**
	 * Links the built objects (step 7d): the items on the places of their holders, then the contents into their
	 * containers, the outer ones first; then every held object must be linked.
	 */
	void linkObjects(LoadedWorld world, Result result) {
		InventoryCalculator rail = InventoryCalculator.getInstance();
		Set<Integer> linked = new HashSet<Integer>();
		for (LoadedWorld.LoadedObject holder : world.getObjects()) {
			if (holder.getInventory().isEmpty()) continue;
			IncompleteSimulationObject builtHolder = built.get(holder.getID());
			if (builtHolder == null || !(builtHolder.getHiddenObject() instanceof HiddenAnimal)) {
				result.problems.add("object " + holder.getID() + ": an inventory, but it is no animal that was built");
				continue;
			}
			HiddenAnimal hiddenHolder = (HiddenAnimal) builtHolder.getHiddenObject();
			result.inventories++;
			for (Map.Entry<InventoryPlace, Integer> entry : holder.getInventory().entrySet()) {
				InventoryPlace place = entry.getKey();
				int itemID = entry.getValue();
				IncompleteSimulationObject item = built.get(itemID);
				String where = "item " + itemID + " on " + place + " of " + holder.getID();
				if (item == null) {
					result.problems.add(where + ": the item was not built");
					continue;
				}
				if (!rail.startPutToInventory(tokenCore, hiddenHolder, place, item.getObject())) {
					result.problems.add(where + ": it could not be put there");
					continue;
				}
				result.onPlaces++;
				if (linked.add(itemID)) compareOffset(world.get(itemID), Inventory.offsetOf(place), place.toString(), result);
			}
		}
		for (LoadedWorld.LoadedObject content : contentsOuterFirst(world)) {
			int containerID = content.getHeldBy().holderID;
			IncompleteSimulationObject container = built.get(containerID);
			IncompleteSimulationObject item = built.get(content.getID());
			String what = "object " + content.getID() + " inside " + containerID;
			if (container == null || item == null) {
				result.problems.add(what + ": not built");
				continue;
			}
			if (!rail.startPutIntoContainer(tokenCore, container.getObject(), item.getObject())) {
				result.problems.add(what + ": it could not be put inside");
				continue;
			}
			result.inContainers++;
			linked.add(content.getID());
			compareOffset(content, Vector.get0Vector(), "the container", result);
		}
		result.itemPlaces = linked.size();
		for (LoadedWorld.LoadedObject o : world.getObjects()) {
			LoadedWorld.HeldBy heldBy = o.getHeldBy();
			if (heldBy != null && !linked.contains(o.getID())) result.problems.add("object " + o.getID() + ": "
					+ heldBy.type + " by " + heldBy.holderID + ", but neither on a place nor in a container");
		}
	}

	/** The objects inside a container, those in the outer containers first (then by ID). */
	private static List<LoadedWorld.LoadedObject> contentsOuterFirst(LoadedWorld world) {
		List<LoadedWorld.LoadedObject> contents = new ArrayList<LoadedWorld.LoadedObject>();
		for (LoadedWorld.LoadedObject o : world.getObjects()) {
			if (o.getHeldBy() != null && o.getHeldBy().type == ConnectionType.inside) contents.add(o);
		}
		contents.sort(Comparator.comparingInt((LoadedWorld.LoadedObject o) -> depthInside(world, o))
				.thenComparingInt(LoadedWorld.LoadedObject::getID));
		return contents;
	}

	/** @return how many containers lie around the object (1 for one in a container that lies inside nothing) */
	private static int depthInside(LoadedWorld world, LoadedWorld.LoadedObject o) {
		int depth = 0;
		LoadedWorld.LoadedObject at = o;
		// a circle (checked by step 7b) ends at the number of objects
		while (at != null && at.getHeldBy() != null && at.getHeldBy().type == ConnectionType.inside
				&& depth <= world.getObjects().size()) {
			depth++;
			at = world.get(at.getHeldBy().holderID);
		}
		return depth;
	}

	/** The offset the rails gave against the saved one; a difference is a problem (D13: nothing is repaired). */
	private static void compareOffset(LoadedWorld.LoadedObject o, Vector given, String where, Result result) {
		LoadedWorld.HeldBy heldBy = (o != null) ? o.getHeldBy() : null;
		if (heldBy == null) {
			result.problems.add("object " + ((o != null) ? o.getID() : "?") + ": linked to " + where
					+ ", but held by nobody in sw_item_place");
			return;
		}
		if (Math.abs(heldBy.offsetX - given.getX()) > OFFSET_TOLERANCE
				|| Math.abs(heldBy.offsetY - given.getY()) > OFFSET_TOLERANCE
				|| Math.abs(heldBy.offsetZ - given.getZ()) > OFFSET_TOLERANCE) {
			result.problems.add("object " + o.getID() + ": the saved offset (" + heldBy.offsetX + ", " + heldBy.offsetY
					+ ", " + heldBy.offsetZ + ") is not the one of " + where + " (" + given.getX() + ", " + given.getY()
					+ ", " + given.getZ() + ")");
		}
	}

	private static void check(int returnCode, LoadedWorld.LoadedObject o, String what, Result result) {
		if (returnCode != WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS)
			result.problems.add("object " + o.getID() + ": " + what + " could not be set (" + returnCode + ")");
	}

	private void setValues(LoadedWorld.LoadedObject o, HiddenSimulationObject hidden, Result result) {
		if (o.hasPosition()) {
			check(hidden.setPosition(new Position(PropertyName.simobj_position, new Vector(o.getX(), o.getY(), o.getZ()))),
					o, "the position", result);
		}
		check(hidden.setMass(o.getMass(), o.getVolume()), o, "mass and volume", result);
		check(hidden.setState2ActionType(o.getState2ActionType()), o, "state2act", result);
		check(hidden.setInfluenceTypes(o.getTypes(ISaveData.TypesKind.influence)), o, "the influence types", result);
		check(hidden.setReactionTypes(o.getTypes(ISaveData.TypesKind.reaction)), o, "the reaction types", result);
		check(hidden.setPerceptionTypes(o.getTypes(ISaveData.TypesKind.perception)), o, "the perception types", result);

		for (Map.Entry<ISaveData.DirectionKind, LoadedWorld.Direction> entry : o.getDirections().entrySet()) {
			setDirection(o, hidden, entry.getKey(), entry.getValue(), result);
			result.directions++;
		}

		if (hidden instanceof HiddenAnimal) {
			HiddenAnimal animal = (HiddenAnimal) hidden;
			result.attributeArrays++;
			check(animal.setAttributes(new Value(Type.attributeArray, new AttributeArray(o.getAttributes()))), o,
					"the attributes", result);
			FunctionByMatrix matrix = matrixOf(o, result);
			if (matrix != null) check(animal.setMatrix(matrix), o, "the matrix", result);
			check(animal.setInventory(new Inventory(o.getType())), o, "the inventory", result);
			if (!o.getMaterialImages().isEmpty()) {
				check(animal.setMaterialImages(MaterialImages.of(o.getMaterialImages())), o, "the material images", result);
				result.materialImages += o.getMaterialImages().size();
			}
		}
		else if (!o.getMaterialImages().isEmpty()) {
			result.problems.add("object " + o.getID() + ": material images, but it is no animal");
		}
		if (hidden instanceof HiddenItem && o.getSide() != null) {
			result.items++;
			check(((HiddenItem) hidden).setSide(o.getSide()), o, "the side", result);
		}
	}

	private static void setDirection(LoadedWorld.LoadedObject o, HiddenSimulationObject hidden,
			ISaveData.DirectionKind kind, LoadedWorld.Direction d, Result result) {
		Vector vector = new Vector(d.x, d.y, d.z);
		switch (kind) {
		case move:
			check(hidden.setMove(new Direction(PropertyName.simobj_directionMove, vector, d.power)), o, "move", result);
			return;
		case velocityActive:
		case velocityPassive:
		case activeMove:
			// F11 (save concept V2b, 2026-11-30): a velocity is kept up by a running action, which is not saved (L12).
			// Set without it, the object would stand in no list of moving objects, or walk on without end; so it
			// stands still and the State2Action rules choose anew.
			result.notLoadedMotions++;
			return;
		default:
			break;
		}
		// the chest belongs to animals; its setter takes the vector only, the power is 0 in the simulation, so a
		// saved power other than 0 cannot be loaded
		if (!(hidden instanceof HiddenAnimal)) {
			result.problems.add("object " + o.getID() + ": a direction " + kind + ", but it is no animal");
			return;
		}
		if (d.power != 0f) result.notes.add("object " + o.getID() + ": the power " + d.power + " of " + kind + " is not loaded");
		check(((HiddenAnimal) hidden).setDirectionChest(vector), o, "the chest direction", result);
	}

	/**
	 * The matrix of an animal (D14): the one of swpool_matrix with the saved func_id; without one (0) a test matrix
	 * of the FunctionPool, chosen by the objectID, as GaussPoolAttributeCalculatorMatrix fills its gaps.
	 *
	 * @return the matrix, null if the func_id is no matrix in the FunctionPool (a problem)
	 */
	private static FunctionByMatrix matrixOf(LoadedWorld.LoadedObject o, Result result) {
		FunctionPool pool = FunctionPool.getInstance();
		if (o.getMatrixFuncID() > 0) {
			FunctionBase function = pool.getFunction(o.getMatrixFuncID());
			if (function instanceof FunctionByMatrix) return (FunctionByMatrix) function;
			result.problems.add("object " + o.getID() + ": func_id " + o.getMatrixFuncID() + " is no matrix in the FunctionPool");
			return null;
		}
		result.testMatrices++;
		return (FunctionByMatrix) pool.getFunction(100 + o.getID() % FunctionPool.COUNT_FbM_TEST_ENTRIES);
	}
}
