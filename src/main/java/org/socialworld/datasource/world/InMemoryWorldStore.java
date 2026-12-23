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
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.datasource.tablesSimulation.TableItemPlace;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.TableObjectDirection;
import org.socialworld.datasource.tablesSimulation.TablePosition;
import org.socialworld.datasource.tablesSimulation.knowledge.TableKnldgMaterialImage;
import org.socialworld.objects.ISaveData;

/**
 * The world in memory, for tests (save concept 6, step 5, 2026-11-30): it keeps what it gets and the order of the
 * steps; one step can be told to fail. Reading (step 7a) gives back copies of what was written.
 */
public class InMemoryWorldStore implements WorldStore {

	public final List<String> steps = new ArrayList<String>();
	public final List<TablePosition.Row> positions = new ArrayList<TablePosition.Row>();
	public final List<TableObject.WorldRow> objects = new ArrayList<TableObject.WorldRow>();
	public final Map<Integer, int[]> attributes = new LinkedHashMap<Integer, int[]>();
	public final Map<ISaveData.TypesKind, Map<Integer, int[]>> types =
			new EnumMap<ISaveData.TypesKind, Map<Integer, int[]>>(ISaveData.TypesKind.class);
	public final List<TableObjectDirection.Row> directions = new ArrayList<TableObjectDirection.Row>();
	public final Map<Integer, Map<InventoryPlace, Integer>> inventories = new LinkedHashMap<Integer, Map<InventoryPlace, Integer>>();
	public final List<TableItemPlace.Row> itemPlaces = new ArrayList<TableItemPlace.Row>();
	public final Map<Integer, Integer> sides = new LinkedHashMap<Integer, Integer>();
	public final List<TableKnldgMaterialImage.Row> materialImages = new ArrayList<TableKnldgMaterialImage.Row>();
	public boolean hasMark;
	public int markObjectCount;
	public long markSimTime;
	public int markFormatVersion;
	public String markCreatedAt;
	public String markGroundFingerprint;

	private final int firstPosID;
	private String failAt;

	/** @param firstPosID what newPosID gives, as if the highest pos_id in sw_position were firstPosID - 1 */
	public InMemoryWorldStore(int firstPosID) {
		this.firstPosID = firstPosID;
	}

	/** @param step the name of the step that shall fail, e.g. "insertItemPlaces" */
	public void failAt(String step) {
		this.failAt = step;
	}

	private boolean step(String name) {
		steps.add(name);
		return !name.equals(failAt);
	}

	@Override
	public WorldMark readMark() {
		steps.add("readMark");
		return hasMark ? new WorldMark(markCreatedAt, markSimTime, markObjectCount, markFormatVersion,
				markGroundFingerprint) : null;
	}

	@Override
	public boolean deleteMark() {
		hasMark = false;
		return step("deleteMark");
	}

	@Override
	public boolean clearObjectData() {
		positions.clear();
		objects.clear();
		attributes.clear();
		types.clear();
		directions.clear();
		inventories.clear();
		itemPlaces.clear();
		sides.clear();
		materialImages.clear();
		return step("clearObjectData");
	}

	@Override
	public boolean clearObjectDataButTypes() {
		positions.clear();
		objects.clear();
		attributes.clear();
		directions.clear();
		inventories.clear();
		itemPlaces.clear();
		sides.clear();
		materialImages.clear();
		return step("clearObjectDataButTypes");
	}

	@Override
	public int deleteTypesOfObjectsNotSaved() {
		Set<Integer> saved = new HashSet<Integer>();
		for (TableObject.WorldRow o : objects) saved.add(o.id);
		int deleted = 0;
		for (Map<Integer, int[]> byID : types.values()) {
			int before = byID.size();
			byID.keySet().retainAll(saved);
			deleted += before - byID.size();
		}
		return step("deleteTypesOfObjectsNotSaved") ? deleted : -1;
	}

	@Override
	public Set<Integer> insertTypesOfObjectsWithoutRows(ISaveData.TypesKind kind, Map<Integer, int[]> typesByID) {
		Map<Integer, int[]> byID = types.computeIfAbsent(kind, k -> new LinkedHashMap<Integer, int[]>());
		Set<Integer> written = new HashSet<Integer>();
		for (Map.Entry<Integer, int[]> entry : typesByID.entrySet()) {
			if (byID.containsKey(entry.getKey())) continue;
			byID.put(entry.getKey(), entry.getValue());
			written.add(entry.getKey());
		}
		return step("insertTypesOfObjectsWithoutRows " + kind) ? written : null;
	}

	@Override
	public int newPosID() {
		steps.add("newPosID");
		return firstPosID;
	}

	@Override
	public boolean insertPositions(List<TablePosition.Row> rows) {
		positions.addAll(rows);
		return step("insertPositions");
	}

	@Override
	public boolean saveObjects(List<TableObject.WorldRow> rows) {
		objects.addAll(rows);
		return step("saveObjects");
	}

	@Override
	public boolean insertAttributes(Map<Integer, int[]> attributesByID) {
		attributes.putAll(attributesByID);
		return step("insertAttributes");
	}

	@Override
	public boolean insertTypes(ISaveData.TypesKind kind, Map<Integer, int[]> typesByID) {
		types.put(kind, new LinkedHashMap<Integer, int[]>(typesByID));
		return step("insertTypes " + kind);
	}

	@Override
	public boolean insertDirections(List<TableObjectDirection.Row> rows) {
		directions.addAll(rows);
		return step("insertDirections");
	}

	@Override
	public boolean insertInventories(Map<Integer, Map<InventoryPlace, Integer>> itemsByHuman) {
		inventories.putAll(itemsByHuman);
		return step("insertInventories");
	}

	@Override
	public boolean insertItemPlaces(List<TableItemPlace.Row> rows) {
		itemPlaces.addAll(rows);
		return step("insertItemPlaces");
	}

	@Override
	public boolean insertItems(Map<Integer, Integer> sideByID) {
		sides.putAll(sideByID);
		return step("insertItems");
	}

	@Override
	public boolean insertMaterialImages(List<TableKnldgMaterialImage.Row> rows) {
		materialImages.addAll(rows);
		return step("insertMaterialImages");
	}

	@Override
	public List<TableObject.WorldRow> readObjects() {
		return new ArrayList<TableObject.WorldRow>(objects);
	}

	@Override
	public List<TablePosition.Row> readPositions() {
		return new ArrayList<TablePosition.Row>(positions);
	}

	@Override
	public Map<Integer, int[]> readAttributes() {
		return copy(attributes);
	}

	@Override
	public Map<Integer, int[]> readTypes(ISaveData.TypesKind kind) {
		Map<Integer, int[]> typesByID = types.get(kind);
		return (typesByID == null) ? new LinkedHashMap<Integer, int[]>() : copy(typesByID);
	}

	@Override
	public List<TableObjectDirection.Row> readDirections() {
		return new ArrayList<TableObjectDirection.Row>(directions);
	}

	@Override
	public Map<Integer, Map<InventoryPlace, Integer>> readInventories() {
		Map<Integer, Map<InventoryPlace, Integer>> copy = new LinkedHashMap<Integer, Map<InventoryPlace, Integer>>();
		for (Map.Entry<Integer, Map<InventoryPlace, Integer>> entry : inventories.entrySet()) {
			Map<InventoryPlace, Integer> places = new EnumMap<InventoryPlace, Integer>(InventoryPlace.class);
			places.putAll(entry.getValue());
			copy.put(entry.getKey(), places);
		}
		return copy;
	}

	@Override
	public List<TableItemPlace.Row> readItemPlaces() {
		return new ArrayList<TableItemPlace.Row>(itemPlaces);
	}

	@Override
	public Map<Integer, Integer> readItems() {
		return new LinkedHashMap<Integer, Integer>(sides);
	}

	@Override
	public List<TableKnldgMaterialImage.Row> readMaterialImages() {
		return new ArrayList<TableKnldgMaterialImage.Row>(materialImages);
	}

	private static Map<Integer, int[]> copy(Map<Integer, int[]> arrays) {
		Map<Integer, int[]> copy = new LinkedHashMap<Integer, int[]>();
		for (Map.Entry<Integer, int[]> entry : arrays.entrySet())
			copy.put(entry.getKey(), entry.getValue() == null ? null : entry.getValue().clone());
		return copy;
	}

	@Override
	public boolean insertMark(LocalDateTime createdAt, long simTime, int objectCount, int formatVersion,
			String groundFingerprint) {
		if (!step("insertMark")) return false;
		hasMark = true;
		markObjectCount = objectCount;
		markSimTime = simTime;
		markFormatVersion = formatVersion;
		markCreatedAt = createdAt.toString();
		markGroundFingerprint = groundFingerprint;
		return true;
	}
}
