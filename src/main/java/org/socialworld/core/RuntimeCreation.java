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

import java.util.Random;

import org.socialworld.attributes.Position;
import org.socialworld.attributes.properties.Material;
import org.socialworld.collections.ObjectByPositionSearch;
import org.socialworld.datasource.createObjects.CompositionAssignment;
import org.socialworld.datasource.pool.GaussPoolPosition;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.tablesSimulation.states.TableStateAppearance;
import org.socialworld.datasource.tablesSimulation.states.TableStateComposition;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.SimulationObject_Type;

/**
 * Creates things while the simulation runs (animal plan E3.3a, 2026-12-23; part "RuntimeCreation" of
 * routinen_aktionsketten_konzept.md): food that grows (E3.3c), later what work makes. A thing gets what a thing of
 * the start gets (ObjectDerivation: composition, surface, colours, mass), a start position drawn as at the start
 * (swgauss_position), and its place in the search by position. Its rows of swstate_composition and
 * swstate_appearance are written at once; sw_object and the rest come with the next saving of the world, which
 * also writes the rows of the types of objects that have none yet (E3.3d).
 * <p>
 * Removing in the run (eating up) changes the lists of the ObjectMaster from the thread of the InventoryCalculator in
 * the same way; creating is called from the thread of the Simulation, one at a time (synchronized). The IDs are
 * counted up and not given again: with the band of 10,000 items creating stops when the band is full.
 */
public final class RuntimeCreation {

	private static RuntimeCreation instance;

	private final ObjectMaster objectMaster;
	private final ObjectByPositionSearch searchByPosition;
	private final ObjectDerivation derivation = new ObjectDerivation();
	private final Random random = new Random();
	private boolean bandFullReported = false;

	RuntimeCreation(ObjectMaster objectMaster, ObjectByPositionSearch searchByPosition) {
		this.objectMaster = objectMaster;
		this.searchByPosition = searchByPosition;
	}

	public static synchronized RuntimeCreation getInstance() {
		if (instance == null) {
			instance = new RuntimeCreation(ObjectMaster.getInstance(), Simulation.getInstance().getObjectSearch());
		}
		return instance;
	}

	/**
	 * Creates an item of the class at a start position. Unlike at the start the place is not reserved: a place is drawn
	 * again and again, so things may grow in a world that runs for long (2026-12-28; before, every place was given
	 * once per run, and after 799 things there was none left).
	 *
	 * @return the new item, NoSimulationObject if the class does not make one or the band of the items is full
	 */
	public synchronized SimulationObject createItem(String fullClassName) {
		return createItem(fullClassName, GaussPoolPosition.getInstance().getPosition(drawPlaceIndex(random)));
	}

	/** @return the index of a start position, -(capacity - 1) .. capacity - 1, as at the start */
	static int drawPlaceIndex(Random random) {
		int index = random.nextInt(GaussPoolPosition.CAPACITY_GPPos_ARRAY);
		return random.nextBoolean() ? index : -index;
	}

	/**
	 * Creates an item of the class at the given position (2026-12-26, the development aid DEV_FOOD_NEAR_ANIMALS), or at
	 * a drawn start position if it is null.
	 *
	 * @return the new item, NoSimulationObject if the class does not make one or the band of the items is full
	 */
	public synchronized SimulationObject createItem(String fullClassName, Position at) {
		SimulationObject_Type type = SimulationObject_Type.item;
		if (!objectMaster.hasFreeID(type)) {
			if (!bandFullReported) System.err.println("RuntimeCreation: the band of the items is full, nothing more is created");
			bandFullReported = true;
			return NoSimulationObject.getObjectNothing();
		}
		int index = at == null ? objectMaster.createSimulationObject(type, fullClassName)
				: objectMaster.createSimulationObject(type, fullClassName, at);
		if (index < 0) return NoSimulationObject.getObjectNothing();
		int objectID = objectMaster.getObjectIDForIncompleteObjectIndex(index);
		if (objectID <= 0) return NoSimulationObject.getObjectNothing();
		IncompleteSimulationObject incomplete = objectMaster.getIncompleteObject(index, objectID);
		SimulationObject created = incomplete.getObject();
		if (!created.isSimulationObject()) return NoSimulationObject.getObjectNothing();

		derivation.derive(incomplete, type, fullClassName, Material.nothing, CompositionAssignment.NO_SET);
		writeRows(objectID, type);
		searchByPosition.addObject(created);
		// the start positions lie at height 0, the start sets everything on the ground afterwards (placeAllOnGround); without
		// this a grown thing hung 6 m above the ground, out of sight for everybody (run of 2026-12-28). It comes after
		// the search by position, because setting on the ground moves the thing there.
		created.placeOnGround();
		return created;
	}

	/**
	 * The rows of the new thing: one of swstate_composition (if it got a set), one of swstate_appearance. A row of the
	 * same ID may be there already: a thing that grew in an earlier run after the last saving (2026-12-25, seen in a
	 * run); the IDs of the loaded world count on from the saved ones, so that row belongs to no thing and goes first.
	 * Both tables refer to sw_object, so its row is made first if it is missing (2026-12-28): the rows laid out by
	 * "FillObject" end at ID 32000. Such a row without a class is no saved object; the next saving fills it.
	 */
	private void writeRows(int objectID, SimulationObject_Type type) {
		new TableObject().insertIfMissing(objectID, type.getIndex());
		TableStateComposition composition = new TableStateComposition();
		TableStateAppearance appearance = TableStateAppearance.getInstance();
		for (int[] row : derivation.compositionRows()) {
			composition.delete(row[0]);
			composition.insert(row[0], row[1]);
		}
		for (TableStateAppearance.Row row : derivation.appearanceRows()) appearance.delete(row.id);
		if (!derivation.appearanceRows().isEmpty()) appearance.write(derivation.appearanceRows());
		derivation.clearRows();
	}
}
