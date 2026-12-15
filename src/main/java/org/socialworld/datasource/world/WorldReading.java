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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.core.EventType;
import org.socialworld.datasource.tablesSimulation.TableItemPlace;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.TableObjectDirection;
import org.socialworld.datasource.tablesSimulation.TablePosition;
import org.socialworld.datasource.tablesSimulation.knowledge.TableKnldgMaterialImage;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;

/**
 * Reading the saved world (save concept, step 7a, 2026-11-30): every table once and whole, not one query per object,
 * into a LoadedWorld. What cannot be read into it (a class_id without class, a position that is missing, a row of
 * an object that is not saved, an unknown kind, connection or side) becomes a problem; nothing is guessed.
 * <p>
 * Whether the world fits together (inventory against sw_item_place, D13) is checked afterwards (step 7b).
 */
public final class WorldReading {

	private WorldReading() {
	}

	/** Reads the saved world from the tables. */
	public static LoadedWorld readSavedWorld(WorldMark mark) {
		return read(new TableWorldStore(), new TableClassStore(), mark);
	}

	/** From any store, e.g. the one in memory for tests. */
	public static LoadedWorld read(WorldStore store, ClassStore classes, WorldMark mark) {
		LoadedWorld world = new LoadedWorld(mark);
		try {
			readObjects(world, store, classes);
			readAttributes(world, store.readAttributes());
			for (ISaveData.TypesKind kind : ISaveData.TypesKind.values()) readTypes(world, kind, store.readTypes(kind));
			readDirections(world, store.readDirections());
			readInventories(world, store.readInventories());
			readItemPlaces(world, store.readItemPlaces());
			readSides(world, store.readItems());
			readMaterialImages(world, store.readMaterialImages());
		}
		catch (RuntimeException e) {	// e.g. a table is missing
			world.problem("the tables cannot be read: " + e);
		}
		return world;
	}

	private static void readObjects(LoadedWorld world, WorldStore store, ClassStore classes) {
		SortedMap<Integer, String> classNames = classes.readAll();
		Map<Integer, TablePosition.Row> positions = new HashMap<Integer, TablePosition.Row>();
		for (TablePosition.Row p : store.readPositions()) positions.put(p.posID, p);

		List<TableObject.WorldRow> rows = new ArrayList<TableObject.WorldRow>(store.readObjects());
		rows.sort(Comparator.comparingInt(o -> o.id));
		for (TableObject.WorldRow row : rows) {
			SimulationObject_Type type = SimulationObject_Type.getSimulationObjectType(row.type);
			if (type == SimulationObject_Type.noObject) {
				world.problem("object " + row.id + ": unknown type " + row.type);
				continue;
			}
			String className = classNames.get(row.classID);
			if (className == null) world.problem("object " + row.id + ": class_id " + row.classID + " is not in sw_class");
			LoadedWorld.LoadedObject o = new LoadedWorld.LoadedObject(row.id, type, className);
			if (row.position > 0) {
				TablePosition.Row p = positions.get(row.position);
				if (p == null) world.problem("object " + row.id + ": position " + row.position + " is not in sw_position");
				else {
					o.hasPosition = true;
					o.x = p.x;
					o.y = p.y;
					o.z = p.z;
				}
			}
			o.mass = row.mass;
			o.volume = row.volume;
			o.state2act = row.state2act;
			o.matrixFuncID = row.matrixFuncID;
			for (ISaveData.TypesKind kind : ISaveData.TypesKind.values()) o.types.put(kind, new int[EventType.MAX_EVENT_TYPE]);
			world.add(o);
		}
	}

	/** @return the object, or null after noting a row of an object that is not in the saved world */
	private static LoadedWorld.LoadedObject objectOf(LoadedWorld world, int id, String table) {
		LoadedWorld.LoadedObject o = world.get(id);
		if (o == null) world.problem(table + ": a row of object " + id + ", which is not in the saved world");
		return o;
	}

	private static void readAttributes(LoadedWorld world, Map<Integer, int[]> attributesByID) {
		for (Map.Entry<Integer, int[]> entry : sortedByID(attributesByID)) {
			LoadedWorld.LoadedObject o = objectOf(world, entry.getKey(), "sw_attribute");
			if (o != null) o.attributes = entry.getValue();
		}
	}

	private static void readTypes(LoadedWorld world, ISaveData.TypesKind kind, Map<Integer, int[]> typesByID) {
		for (Map.Entry<Integer, int[]> entry : sortedByID(typesByID)) {
			LoadedWorld.LoadedObject o = objectOf(world, entry.getKey(), "sw_" + kind + "byevent");
			if (o == null || entry.getValue() == null) continue;
			int[] types = o.types.get(kind);
			System.arraycopy(entry.getValue(), 0, types, 0, Math.min(types.length, entry.getValue().length));
		}
	}

	/** @return the kind of direction for its number in sw_objectdirection, null for one that is not loaded */
	static ISaveData.DirectionKind directionKind(int kindInTable) {
		for (ISaveData.DirectionKind kind : ISaveData.DirectionKind.values()) {
			if (WorldSaveData.kindInTable(kind) == kindInTable) return kind;
		}
		return null;
	}

	private static void readDirections(LoadedWorld world, List<TableObjectDirection.Row> rows) {
		for (TableObjectDirection.Row row : rows) {
			LoadedWorld.LoadedObject o = objectOf(world, row.id, "sw_objectdirection");
			if (o == null) continue;
			ISaveData.DirectionKind kind = directionKind(row.kind);
			if (kind == null) world.problem("sw_objectdirection: object " + row.id + " has the unknown kind " + row.kind);
			else o.directions.put(kind, new LoadedWorld.Direction(row.x, row.y, row.z, row.power));
		}
	}

	private static void readInventories(LoadedWorld world, Map<Integer, Map<InventoryPlace, Integer>> itemsByHuman) {
		for (Map.Entry<Integer, Map<InventoryPlace, Integer>> entry : sortedByID(itemsByHuman)) {
			LoadedWorld.LoadedObject o = objectOf(world, entry.getKey(), "sw_inventory");
			if (o != null) o.inventory.putAll(entry.getValue());
		}
	}

	private static void readItemPlaces(LoadedWorld world, List<TableItemPlace.Row> rows) {
		for (TableItemPlace.Row row : rows) {
			LoadedWorld.LoadedObject o = objectOf(world, row.itemID, "sw_item_place");
			if (o == null) continue;
			ConnectionType type = ConnectionType.getName(row.connection);
			if (type == ConnectionType.ignore)
				world.problem("sw_item_place: item " + row.itemID + " has the unknown connection " + row.connection);
			else o.heldBy = new LoadedWorld.HeldBy(row.holderID, type, row.offsetX, row.offsetY, row.offsetZ);
		}
	}

	private static void readSides(LoadedWorld world, Map<Integer, Integer> sideByID) {
		for (Map.Entry<Integer, Integer> entry : sortedByID(sideByID)) {
			LoadedWorld.LoadedObject o = objectOf(world, entry.getKey(), "sw_item");
			if (o == null) continue;
			int side = entry.getValue();
			if (side < 0 || side >= EnumSide.values().length)
				world.problem("sw_item: item " + entry.getKey() + " has the unknown side " + side);
			else o.side = EnumSide.values()[side];
		}
	}

	/** The images of the materials (build plan M11 N7): material and criterion from their indexes. */
	private static void readMaterialImages(LoadedWorld world, List<TableKnldgMaterialImage.Row> rows) {
		for (TableKnldgMaterialImage.Row row : rows) {
			LoadedWorld.LoadedObject o = objectOf(world, row.objectID, "swknldg_materialimage");
			if (o == null) continue;
			Material material = Material.getName(row.material);
			KnowledgeFact_Criterion criterion = KnowledgeFact_Criterion.getName(row.criterion);
			if (material == Material.nothing)
				world.problem("swknldg_materialimage: object " + row.objectID + " has the unknown material " + row.material);
			else if (criterion == null)
				world.problem("swknldg_materialimage: object " + row.objectID + " has the unknown criterion " + row.criterion);
			else o.materialImages.add(new MaterialImages.Entry(material, criterion, row.value, row.count));
		}
	}

	/** In the order of the IDs, so the problems come in the same order every time. */
	private static <V> List<Map.Entry<Integer, V>> sortedByID(Map<Integer, V> byID) {
		List<Map.Entry<Integer, V>> entries = new ArrayList<Map.Entry<Integer, V>>(byID.entrySet());
		Collections.sort(entries, Map.Entry.comparingByKey());
		return entries;
	}
}
