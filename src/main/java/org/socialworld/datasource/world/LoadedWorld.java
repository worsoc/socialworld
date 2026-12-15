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
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;

/**
 * The saved world as read from the tables (save concept, step 7a, 2026-11-30), the mirror of WorldSaveData: per
 * object the values in the words of the simulation, ready to be set through the hidden objects. Only WorldReading
 * fills it; everything else reads it.
 * <p>
 * The arrays are handed out as they were read, not copied: they belong to nobody else, and the hidden setters of the
 * loading take them over.
 */
public final class LoadedWorld {

	/** The holder of an item and how it holds it (sw_item_place). */
	public static final class HeldBy {
		public final int holderID;
		public final ConnectionType type;
		public final float offsetX, offsetY, offsetZ;

		HeldBy(int holderID, ConnectionType type, float offsetX, float offsetY, float offsetZ) {
			this.holderID = holderID;
			this.type = type;
			this.offsetX = offsetX;
			this.offsetY = offsetY;
			this.offsetZ = offsetZ;
		}
	}

	/** A direction as saved: unit vector and power. */
	public static final class Direction {
		public final float x, y, z, power;

		Direction(float x, float y, float z, float power) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.power = power;
		}
	}

	/** One saved object. */
	public static final class LoadedObject {
		final int id;
		final SimulationObject_Type type;
		final String className;
		boolean hasPosition;
		int x, y, z;
		float mass, volume;
		int state2act;
		int matrixFuncID;
		int[] attributes;
		final Map<ISaveData.TypesKind, int[]> types = new EnumMap<ISaveData.TypesKind, int[]>(ISaveData.TypesKind.class);
		final Map<ISaveData.DirectionKind, Direction> directions =
				new EnumMap<ISaveData.DirectionKind, Direction>(ISaveData.DirectionKind.class);
		final Map<InventoryPlace, Integer> inventory = new EnumMap<InventoryPlace, Integer>(InventoryPlace.class);
		HeldBy heldBy;
		EnumSide side;
		final List<MaterialImages.Entry> materialImages = new ArrayList<MaterialImages.Entry>();

		LoadedObject(int id, SimulationObject_Type type, String className) {
			this.id = id;
			this.type = type;
			this.className = className;
		}

		public int getID() { return id; }
		public SimulationObject_Type getType() { return type; }
		/** @return the full class name from sw_class, null if the class_id has no entry */
		public String getClassName() { return className; }
		public boolean hasPosition() { return hasPosition; }
		/** In whole mm. */
		public int getX() { return x; }
		public int getY() { return y; }
		public int getZ() { return z; }
		public float getMass() { return mass; }
		public float getVolume() { return volume; }
		public int getState2ActionType() { return state2act; }
		/** @return the func_id in swpool_matrix, 0 for none (a test matrix, or not an animal) */
		public int getMatrixFuncID() { return matrixFuncID; }
		/** @return the attribute array, null if the object has none (not an animal) */
		public int[] getAttributes() { return attributes; }
		/** @return the types per event type; an object without rows has 0 everywhere */
		public int[] getTypes(ISaveData.TypesKind kind) { return types.get(kind); }
		/** @return the directions that were set, unmodifiable */
		public Map<ISaveData.DirectionKind, Direction> getDirections() { return Collections.unmodifiableMap(directions); }
		/** @return the item on each place that holds one, unmodifiable (empty for all but humans) */
		public Map<InventoryPlace, Integer> getInventory() { return Collections.unmodifiableMap(inventory); }
		/** @return the holder, null if nothing holds the object */
		public HeldBy getHeldBy() { return heldBy; }
		/** @return the side of an item, null if the object has no row in sw_item */
		public EnumSide getSide() { return side; }
		/** @return the counts of the images of the materials (swknldg_materialimage), unmodifiable; empty without */
		public List<MaterialImages.Entry> getMaterialImages() { return Collections.unmodifiableList(materialImages); }
	}

	private final WorldMark mark;
	private final Map<Integer, LoadedObject> objects = new LinkedHashMap<Integer, LoadedObject>();
	private final List<String> problems = new ArrayList<String>();

	LoadedWorld(WorldMark mark) {
		this.mark = mark;
	}

	void add(LoadedObject object) {
		objects.put(object.id, object);
	}

	void problem(String problem) {
		problems.add(problem);
	}

	/** @return the mark the world was read with, null if there was none */
	public WorldMark getMark() {
		return mark;
	}

	/** @return the objects in the order of their IDs */
	public List<LoadedObject> getObjects() {
		return Collections.unmodifiableList(new ArrayList<LoadedObject>(objects.values()));
	}

	/** @return the object with the ID, null if it is not in the saved world */
	public LoadedObject get(int objectID) {
		return objects.get(objectID);
	}

	/** @return what could not be read into the world; anything here stops the loading (step 7b) */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
