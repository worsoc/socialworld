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
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.datasource.tablesSimulation.TableItemPlace;
import org.socialworld.datasource.tablesSimulation.TableObjectDirection;
import org.socialworld.datasource.tablesSimulation.knowledge.TableKnldgMaterialImage;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;

/**
 * The ISaveData for the tables (save concept 6, step 5, 2026-11-30): the objects write themselves into it, one
 * after the other, and it collects their values per table. The rows of sw_object and sw_position get their class_id
 * and pos_id only when written (WorldSaving); everything else is ready for the table classes here.
 */
final class WorldSaveData implements ISaveData {

	/** What goes into sw_object and sw_position for one object. */
	static final class ObjectData {
		final int id;
		final SimulationObject_Type type;
		final String className;
		boolean hasPosition;
		float x, y, z;
		float mass, volume;
		int state2act;
		int matrixFuncID;		// 0: none, or a test matrix (NULL in sw_object)
		boolean hasMatrix;

		ObjectData(int id, SimulationObject_Type type, String className) {
			this.id = id;
			this.type = type;
			this.className = className;
		}
	}

	final List<ObjectData> objects = new ArrayList<ObjectData>();
	final Map<Integer, int[]> attributes = new LinkedHashMap<Integer, int[]>();
	final Map<TypesKind, Map<Integer, int[]>> types = new EnumMap<TypesKind, Map<Integer, int[]>>(TypesKind.class);
	final List<TableObjectDirection.Row> directions = new ArrayList<TableObjectDirection.Row>();
	final Map<Integer, Map<InventoryPlace, Integer>> inventories = new LinkedHashMap<Integer, Map<InventoryPlace, Integer>>();
	final List<TableItemPlace.Row> itemPlaces = new ArrayList<TableItemPlace.Row>();
	final Map<Integer, Integer> sides = new LinkedHashMap<Integer, Integer>();
	final List<TableKnldgMaterialImage.Row> materialImages = new ArrayList<TableKnldgMaterialImage.Row>();

	private ObjectData current;

	WorldSaveData() {
		for (TypesKind kind : TypesKind.values()) types.put(kind, new LinkedHashMap<Integer, int[]>());
	}

	/** @return the kind of a direction in sw_objectdirection */
	static int kindInTable(DirectionKind kind) {
		switch (kind) {
		case move:				return TableObjectDirection.KIND_MOVE;
		case velocityActive:	return TableObjectDirection.KIND_VELOCITY_ACTIVE;
		case velocityPassive:	return TableObjectDirection.KIND_VELOCITY_PASSIVE;
		case chest:				return TableObjectDirection.KIND_CHEST;
		default:				return TableObjectDirection.KIND_ACTIVE_MOVE;
		}
	}

	private ObjectData current() {
		if (current == null) throw new IllegalStateException("WorldSaveData: a value came before the object");
		return current;
	}

	@Override
	public void object(int objectID, SimulationObject_Type type, String className) {
		current = new ObjectData(objectID, type, className);
		objects.add(current);
	}

	@Override
	public void position(float x, float y, float z) {
		ObjectData o = current();
		o.hasPosition = true;
		o.x = x;
		o.y = y;
		o.z = z;
	}

	@Override
	public void massAndVolume(float mass, float volume) {
		current().mass = mass;
		current().volume = volume;
	}

	@Override
	public void state2ActionType(int type) {
		current().state2act = type;
	}

	@Override
	public void types(TypesKind kind, int[] typesByEventType) {
		types.get(kind).put(current().id, typesByEventType);
	}

	@Override
	public void direction(DirectionKind kind, float x, float y, float z, float power) {
		directions.add(new TableObjectDirection.Row(current().id, kindInTable(kind), x, y, z, power));
	}

	@Override
	public void attributes(int[] values) {
		attributes.put(current().id, values);
	}

	@Override
	public void attributeMatrix(int funcID) {
		current().hasMatrix = true;
		current().matrixFuncID = funcID;
	}

	@Override
	public void inventoryPlace(InventoryPlace place, int itemID) {
		inventories.computeIfAbsent(current().id, k -> new EnumMap<InventoryPlace, Integer>(InventoryPlace.class))
				.put(place, itemID);
	}

	@Override
	public void heldBy(int holderID, ConnectionType type, float offsetX, float offsetY, float offsetZ) {
		itemPlaces.add(new TableItemPlace.Row(current().id, holderID, type.getIndex(), offsetX, offsetY, offsetZ));
	}

	/** The side as its number in EnumSide: none 0, left 1, right 2. */
	@Override
	public void side(EnumSide side) {
		sides.put(current().id, side.ordinal());
	}

	/** Material and criterion as their indexes (build plan M11 N7). */
	@Override
	public void materialImage(Material material, KnowledgeFact_Criterion criterion, int value, double count) {
		materialImages.add(new TableKnldgMaterialImage.Row(current().id, material.getIndex(), criterion.getIndex(), value, count));
	}
}
