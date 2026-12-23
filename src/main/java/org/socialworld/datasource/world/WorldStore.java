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
 * Where the world is written to (save concept 6, step 5, 2026-11-30) and read from (step 7a). The table version writes the sw_ tables, the
 * version in memory is for tests: no test writes to the database. WorldSaving calls the methods in the order of
 * concept 6 and stops at the first one that fails, so the mark is missing then.
 * <p>
 * Every writing method returns whether it succeeded.
 */
public interface WorldStore {

	/** @return the mark of the saved world (step 6), null if there is none or it cannot be read */
	WorldMark readMark();

	/** Step 1: deletes the row in sw_world, so a world half written is never taken for a saved one. */
	boolean deleteMark();

	/**
	 * Step 2: empties the tables with the data of the objects, the child tables before sw_object; the rows of
	 * sw_object stay, only their columns are emptied; then the old positions of the objects are deleted.
	 */
	boolean clearObjectData();

	/**
	 * Step 2 when saving the running world (save concept V2e, 2026-11-30): as clearObjectData, but the three tables
	 * of the types stay, because the types do not change in the run.
	 */
	boolean clearObjectDataButTypes();

	/**
	 * After sw_object when saving the running world (V2e): deletes the types of the objects that are no longer saved
	 * (no class_id in sw_object), e.g. eaten ones.
	 *
	 * @return the rows deleted in the three tables, -1 if it failed
	 */
	int deleteTypesOfObjectsNotSaved();

	/**
	 * After deleteTypesOfObjectsNotSaved when saving the running world (animal plan E3.3d, 2026-12-23): writes the
	 * types of the objects that have no rows in the table of the kind yet, i.e. those created in the run; the others
	 * keep theirs (V2e).
	 *
	 * @param typesByID the types of every saved object that has a type other than 0
	 * @return the IDs of the objects whose types were written, null if it failed
	 */
	Set<Integer> insertTypesOfObjectsWithoutRows(ISaveData.TypesKind kind, Map<Integer, int[]> typesByID);

	/** @return the pos_id the first new position gets (D8: the highest + 1) */
	int newPosID();

	boolean insertPositions(List<TablePosition.Row> positions);

	/** Before every table that refers to sw_object; the positions are written before. */
	boolean saveObjects(List<TableObject.WorldRow> objects);

	boolean insertAttributes(Map<Integer, int[]> attributesByID);

	boolean insertTypes(ISaveData.TypesKind kind, Map<Integer, int[]> typesByID);

	boolean insertDirections(List<TableObjectDirection.Row> directions);

	boolean insertInventories(Map<Integer, Map<InventoryPlace, Integer>> itemsByHuman);

	boolean insertItemPlaces(List<TableItemPlace.Row> places);

	boolean insertItems(Map<Integer, Integer> sideByID);

	/** The images of the materials of the animals (build plan M11 N7, swknldg_materialimage). */
	boolean insertMaterialImages(List<TableKnldgMaterialImage.Row> rows);

	/** Step 4, the last: the mark that there is a saved world. */
	boolean insertMark(LocalDateTime createdAt, long simTime, int objectCount, int formatVersion, String groundFingerprint);

	// Loading (step 7a, 2026-11-30): each table read once and whole, in the form it was written in

	/** @return the objects of the saved world (in the table: the rows of sw_object with a class) */
	List<TableObject.WorldRow> readObjects();

	/** @return the positions the objects point to */
	List<TablePosition.Row> readPositions();

	Map<Integer, int[]> readAttributes();

	/** @return the types of every object that has a row; the others have 0 everywhere */
	Map<Integer, int[]> readTypes(ISaveData.TypesKind kind);

	List<TableObjectDirection.Row> readDirections();

	Map<Integer, Map<InventoryPlace, Integer>> readInventories();

	List<TableItemPlace.Row> readItemPlaces();

	Map<Integer, Integer> readItems();

	List<TableKnldgMaterialImage.Row> readMaterialImages();
}
