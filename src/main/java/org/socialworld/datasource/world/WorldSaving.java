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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.TablePosition;
import org.socialworld.objects.ISaveData;
import org.socialworld.objects.SimulationObject;

/**
 * Saving the world (save concept 6, step 5, 2026-11-30): every object writes itself into a WorldSaveData (with the
 * token of the cluster persistence, D10), then everything is written in one go, in the order of concept 6:
 * <ol>
 * <li>delete the mark in sw_world,</li>
 * <li>empty the data of the objects (the child tables, the columns of sw_object, the old positions),</li>
 * <li>add the missing classes to sw_class, then write positions, objects and the child tables,</li>
 * <li>last the mark.</li>
 * </ol>
 * If a step fails, the rest is left out: the mark is missing, and the next start creates the world anew instead of
 * loading half of one.
 */
public final class WorldSaving {

	/** The version of the format in sw_world. */
	public static final int FORMAT_VERSION = 1;

	/** What saving did; toString gives the line for the console. */
	public static final class Result {
		/** The step that failed, null if all went well. */
		public String failedAt;
		public int objects;
		public int notSaved;		// a NoSimulationObject, or save refused (e.g. an object without state)
		public int positions;
		public int newClasses;
		public int attributeArrays;
		public int withTestMatrix;	// an animal or a human whose matrix is not from swpool_matrix
		public int directions;
		public int inventories;
		public int itemPlaces;
		public int items;
		public int materialImages;	// rows of swknldg_materialimage (build plan M11 N7)
		// V2e: the running save keeps the tables of the types and only deletes the rows of objects no longer saved
		public boolean typesKept;
		public int typeRowsDeleted;
		// E3.3d: objects created in the run get their types written; each object counted once over the three tables
		public int typesOfNewObjects;

		public boolean succeeded() {
			return failedAt == null;
		}

		@Override
		public String toString() {
			String counts = objects + " objects saved (" + notSaved + " not), " + positions + " positions, "
					+ newClasses + " new classes, " + attributeArrays + " attribute arrays (" + withTestMatrix
					+ " with a test matrix, no func_id), " + directions + " directions, " + inventories
					+ " inventory rows, " + itemPlaces + " item places, " + items + " items, " + materialImages + " material image rows";
			if (typesKept) counts += ", types kept (" + typeRowsDeleted + " rows of objects no longer saved deleted, "
					+ typesOfNewObjects + " new objects written)";
			if (succeeded()) return "World: " + counts;
			return "World: NOT saved, failed at " + failedAt + "; the mark in sw_world is missing (" + counts + ")";
		}
	}

	private WorldSaving() {
	}

	/** The start world into the tables (D9): right after the creation, simulation time 0. */
	public static Result saveStartWorld(Collection<? extends SimulationObject> objects, String groundFingerprint) {
		return save(objects, new TableWorldStore(), new TableClassStore(), 0L, LocalDateTime.now(), groundFingerprint);
	}

	/**
	 * The running world into the tables (save concept V2b, 2026-11-30), while the threads stand at the gate of the
	 * pause. The same tables and rows as the start world; what is lost (actions, knowledge, …) is listed in 8b.
	 *
	 * @param simTime the milliseconds since the first second of the run, only for information (F12)
	 * @param groundFingerprint the fingerprint of the ground (ground concept H1c), null without ground
	 */
	public static Result saveRunningWorld(Collection<? extends SimulationObject> objects, long simTime,
			String groundFingerprint) {
		return saveKeepingTypes(objects, new TableWorldStore(), new TableClassStore(), simTime, LocalDateTime.now(),
				groundFingerprint);
	}

	/**
	 * As save, but the tables of the types (sw_influencebyevent, sw_reactionbyevent, sw_perceptionbyevent) are
	 * neither emptied nor written (save concept V2e, 2026-11-30): the types do not change in the run. Only the rows
	 * of the objects that are no longer saved (e.g. eaten) are deleted, after sw_object. Whether the rows fit the
	 * running world is not checked; matching IDs are enough (E2).
	 */
	public static Result saveKeepingTypes(Collection<? extends SimulationObject> objects, WorldStore store,
			ClassStore classes, long simTime, LocalDateTime now, String groundFingerprint) {
		Result result = new Result();
		result.typesKept = true;
		return write(collect(objects, result), result, store, classes, simTime, now, groundFingerprint);
	}

	/**
	 * With any store, e.g. the one in memory for tests.
	 * @param groundFingerprint goes into the mark (ground concept H1c), null without ground
	 */
	public static Result save(Collection<? extends SimulationObject> objects, WorldStore store, ClassStore classes,
			long simTime, LocalDateTime now, String groundFingerprint) {
		Result result = new Result();
		return write(collect(objects, result), result, store, classes, simTime, now, groundFingerprint);
	}

	/** Writes what the objects wrote into toTarget, in the order of concept 6. */
	static Result write(WorldSaveData toTarget, Result result, WorldStore store, ClassStore classes, long simTime,
			LocalDateTime now, String groundFingerprint) {
		result.objects = toTarget.objects.size();
		result.attributeArrays = toTarget.attributes.size();
		result.directions = toTarget.directions.size();
		result.inventories = toTarget.inventories.size();
		result.itemPlaces = toTarget.itemPlaces.size();
		result.items = toTarget.sides.size();
		result.materialImages = toTarget.materialImages.size();

		if (!store.deleteMark()) return failed(result, "deleting the mark in sw_world");
		if (result.typesKept) {
			if (!store.clearObjectDataButTypes()) return failed(result, "emptying the data of the objects");
		}
		else if (!store.clearObjectData()) return failed(result, "emptying the data of the objects");

		Set<String> classNames = new LinkedHashSet<String>();
		for (WorldSaveData.ObjectData o : toTarget.objects) classNames.add(o.className);
		Map<String, Integer> classIDs;
		try {
			int before = classes.readAll().size();
			classIDs = ClassRegistry.ensure(classes, classNames);
			result.newClasses = classes.readAll().size() - before;
		}
		catch (RuntimeException e) {
			return failed(result, "sw_class (" + e.getMessage() + ")");
		}

		List<TablePosition.Row> positions = new ArrayList<TablePosition.Row>();
		List<TableObject.WorldRow> rows = new ArrayList<TableObject.WorldRow>();
		int posID = store.newPosID();
		for (WorldSaveData.ObjectData o : toTarget.objects) {
			int position = 0;
			int locBase9 = 0;
			String locBase25 = null;
			if (o.hasPosition) {
				Position at = new Position(PropertyName.simobj_position, new Vector(o.x, o.y, o.z));
				locBase9 = at.getLocationByBase9();
				locBase25 = at.getLocationByBase25();
				position = posID++;
				positions.add(new TablePosition.Row(position, TablePosition.toMillimeters(o.x),
						TablePosition.toMillimeters(o.y), TablePosition.toMillimeters(o.z), locBase9, locBase25));
			}
			if (o.hasMatrix && o.matrixFuncID <= 0) result.withTestMatrix++;
			Integer classID = classIDs.get(o.className);
			rows.add(new TableObject.WorldRow(o.id, o.type.getIndex(), classID == null ? 0 : classID, position, o.state2act,
					o.mass, o.volume, o.matrixFuncID, locBase9, locBase25));
		}
		result.positions = positions.size();

		if (!store.insertPositions(positions)) return failed(result, "sw_position");
		if (!store.saveObjects(rows)) return failed(result, "sw_object");
		if (!store.insertAttributes(toTarget.attributes)) return failed(result, "sw_attribute");
		if (result.typesKept) {
			int deleted = store.deleteTypesOfObjectsNotSaved();
			if (deleted < 0) return failed(result, "deleting the types of objects no longer saved");
			result.typeRowsDeleted = deleted;
			// animal plan E3.3d (2026-12-23): objects created in the run have no rows yet
			Set<Integer> newObjects = new HashSet<Integer>();
			for (ISaveData.TypesKind kind : ISaveData.TypesKind.values()) {
				Set<Integer> written = store.insertTypesOfObjectsWithoutRows(kind, withAType(toTarget.types.get(kind)));
				if (written == null) return failed(result, "sw_" + kind + "byevent of objects created in the run");
				newObjects.addAll(written);
			}
			result.typesOfNewObjects = newObjects.size();
		}
		else for (ISaveData.TypesKind kind : ISaveData.TypesKind.values()) {
			if (!store.insertTypes(kind, toTarget.types.get(kind))) return failed(result, "sw_" + kind + "byevent");
		}
		if (!store.insertDirections(toTarget.directions)) return failed(result, "sw_objectdirection");
		if (!store.insertInventories(toTarget.inventories)) return failed(result, "sw_inventory");
		if (!store.insertItemPlaces(toTarget.itemPlaces)) return failed(result, "sw_item_place");
		if (!store.insertItems(toTarget.sides)) return failed(result, "sw_item");
		if (!store.insertMaterialImages(toTarget.materialImages)) return failed(result, "swknldg_materialimage");

		if (!store.insertMark(now, simTime, result.objects, FORMAT_VERSION, groundFingerprint)) return failed(result, "the mark in sw_world");
		return result;
	}

	/** @return the objects that have a type other than 0 (an object with none has no rows and needs none) */
	static Map<Integer, int[]> withAType(Map<Integer, int[]> typesByID) {
		Map<Integer, int[]> with = new LinkedHashMap<Integer, int[]>();
		for (Map.Entry<Integer, int[]> entry : typesByID.entrySet()) {
			int[] types = entry.getValue();
			if (types == null) continue;
			for (int type : types) {
				if (type != 0) {
					with.put(entry.getKey(), types);
					break;
				}
			}
		}
		return with;
	}

	/** Every object writes itself into the target; only this package has the token. */
	static WorldSaveData collect(Collection<? extends SimulationObject> objects, Result result) {
		AccessTokenPersistence token = AccessTokenPersistence.getValid();
		WorldSaveData toTarget = new WorldSaveData();
		for (SimulationObject object : objects) {
			if (object == null || !object.isSimulationObject() || !object.save(token, toTarget)) result.notSaved++;
		}
		return toTarget;
	}

	private static Result failed(Result result, String step) {
		result.failedAt = step;
		return result;
	}
}
