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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.datasource.mariaDB.Table;
import org.socialworld.datasource.tablesSimulation.TableInfluenceByEvent;
import org.socialworld.datasource.tablesSimulation.TableInventory;
import org.socialworld.datasource.tablesSimulation.TableItem;
import org.socialworld.datasource.tablesSimulation.TableItemPlace;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.TableObjectDirection;
import org.socialworld.datasource.tablesSimulation.TablePerceptionByEvent;
import org.socialworld.datasource.tablesSimulation.TablePosition;
import org.socialworld.datasource.tablesSimulation.knowledge.TableKnldgMaterialImage;
import org.socialworld.datasource.tablesSimulation.TableReactionByEvent;
import org.socialworld.datasource.tablesSimulation.TableState;
import org.socialworld.datasource.tablesSimulation.TableTypesByEvent;
import org.socialworld.datasource.tablesSimulation.TableWorld;
import org.socialworld.objects.ISaveData;

/**
 * The world into the sw_ tables (save concept 6, step 5, 2026-11-30) and out of them (step 7a). A table class opens its connection in its
 * constructor, so each method makes the tables it needs.
 */
public class TableWorldStore implements WorldStore {

	@Override
	public WorldMark readMark() {
		try {
			TableWorld table = new TableWorld();
			table.selectWorld();
			if (!table.hasWorld()) return null;
			return new WorldMark(table.getCreatedAt(0), table.getSimTime(0), table.getObjectCount(0),
					table.getFormatVersion(0), table.getGroundFingerprint(0));
		}
		catch (RuntimeException e) {	// e.g. sw_world is missing: then there is no saved world either
			System.err.println("World: sw_world cannot be read (" + e + ")");
			return null;
		}
	}

	@Override
	public boolean deleteMark() {
		return clear(new TableWorld());
	}

	@Override
	public boolean clearObjectData() {
		// the child tables first: each of them refers to sw_object
		Table[] children = { new TableState(), new TableInfluenceByEvent(), new TableReactionByEvent(),
				new TablePerceptionByEvent(), new TableObjectDirection(), new TableInventory(), new TableItemPlace(),
				new TableItem(), new TableKnldgMaterialImage() };
		return clearObjectData(children);
	}

	@Override
	public boolean clearObjectDataButTypes() {
		Table[] children = { new TableState(), new TableObjectDirection(), new TableInventory(), new TableItemPlace(),
				new TableItem(), new TableKnldgMaterialImage() };
		return clearObjectData(children);
	}

	@Override
	public int deleteTypesOfObjectsNotSaved() {
		int deleted = 0;
		for (TableTypesByEvent table : new TableTypesByEvent[] { new TableInfluenceByEvent(), new TableReactionByEvent(),
				new TablePerceptionByEvent() }) {
			int rows = table.deleteRowsOfObjectsNotSaved();
			if (rows < 0) return -1;
			deleted += rows;
		}
		return deleted;
	}

	private static boolean clearObjectData(Table[] children) {
		for (Table child : children) {
			if (!clear(child)) return false;
		}
		// the rows of sw_object stay; once none points to a position, the old positions of the objects can go (4.2)
		TableObject objects = new TableObject();
		List<Integer> posIDs = objects.selectPositionIDs();
		objects.clearWorldColumns();
		if (!objects.executionWasSuccessful()) return false;
		TablePosition positions = new TablePosition();
		positions.delete(posIDs);
		return positions.executionWasSuccessful();
	}

	@Override
	public Set<Integer> insertTypesOfObjectsWithoutRows(ISaveData.TypesKind kind, Map<Integer, int[]> typesByID) {
		TableTypesByEvent table = typesTable(kind);
		Set<Integer> withRows = table.selectIDsWithRows();
		if (withRows == null) return null;
		Map<Integer, int[]> without = new LinkedHashMap<Integer, int[]>();
		for (Map.Entry<Integer, int[]> entry : typesByID.entrySet()) {
			if (!withRows.contains(entry.getKey())) without.put(entry.getKey(), entry.getValue());
		}
		if (without.isEmpty()) return new HashSet<Integer>();
		table.insert(without);
		return table.executionWasSuccessful() ? new HashSet<Integer>(without.keySet()) : null;
	}

	@Override
	public int newPosID() {
		return new TablePosition().getNewPosID();
	}

	@Override
	public boolean insertPositions(List<TablePosition.Row> rows) {
		TablePosition table = new TablePosition();
		table.insert(rows);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean saveObjects(List<TableObject.WorldRow> rows) {
		TableObject table = new TableObject();
		table.saveWorld(rows);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean insertAttributes(Map<Integer, int[]> attributesByID) {
		TableState table = new TableState();
		table.insert(attributesByID);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean insertTypes(ISaveData.TypesKind kind, Map<Integer, int[]> typesByID) {
		TableTypesByEvent table = typesTable(kind);
		table.insert(typesByID);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean insertDirections(List<TableObjectDirection.Row> rows) {
		TableObjectDirection table = new TableObjectDirection();
		table.insert(rows);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean insertInventories(Map<Integer, Map<InventoryPlace, Integer>> itemsByHuman) {
		TableInventory table = new TableInventory();
		table.insert(itemsByHuman);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean insertItemPlaces(List<TableItemPlace.Row> rows) {
		TableItemPlace table = new TableItemPlace();
		table.insert(rows);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean insertItems(Map<Integer, Integer> sideByID) {
		TableItem table = new TableItem();
		table.insert(sideByID);
		return table.executionWasSuccessful();
	}

	@Override
	public boolean insertMark(LocalDateTime createdAt, long simTime, int objectCount, int formatVersion,
			String groundFingerprint) {
		TableWorld table = new TableWorld();
		table.insert(createdAt, simTime, objectCount, formatVersion, groundFingerprint);
		return table.executionWasSuccessful();
	}

	@Override
	public List<TableObject.WorldRow> readObjects() {
		return new TableObject().selectWorldRows();
	}

	@Override
	public List<TablePosition.Row> readPositions() {
		return new TablePosition().selectRowsOfObjects();
	}

	@Override
	public Map<Integer, int[]> readAttributes() {
		return new TableState().selectAttributeArrays();
	}

	@Override
	public Map<Integer, int[]> readTypes(ISaveData.TypesKind kind) {
		return typesTable(kind).selectAllTypes();
	}

	@Override
	public List<TableObjectDirection.Row> readDirections() {
		return new TableObjectDirection().selectAllRows();
	}

	@Override
	public Map<Integer, Map<InventoryPlace, Integer>> readInventories() {
		return new TableInventory().selectAllPlaces();
	}

	@Override
	public List<TableItemPlace.Row> readItemPlaces() {
		return new TableItemPlace().selectAllRows();
	}

	@Override
	public Map<Integer, Integer> readItems() {
		return new TableItem().selectAllSides();
	}

	@Override
	public boolean insertMaterialImages(List<TableKnldgMaterialImage.Row> rows) {
		return new TableKnldgMaterialImage().write(rows) >= 0;
	}

	@Override
	public List<TableKnldgMaterialImage.Row> readMaterialImages() {
		return new TableKnldgMaterialImage().readAll();
	}

	private static TableTypesByEvent typesTable(ISaveData.TypesKind kind) {
		switch (kind) {
		case influence:
			return new TableInfluenceByEvent();
		case reaction:
			return new TableReactionByEvent();
		default:
			return new TablePerceptionByEvent();
		}
	}

	private static boolean clear(Table table) {
		table.clear();
		return table.executionWasSuccessful();
	}
}
