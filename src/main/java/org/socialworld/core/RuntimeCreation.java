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
import java.util.List;

import org.socialworld.attributes.properties.Material;
import org.socialworld.collections.ObjectByPositionSearch;
import org.socialworld.datasource.createObjects.CompositionAssignment;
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
 * swstate_appearance are written at once; sw_object and the rest come with the next saving of the world, the rows
 * of the types with E3.3d (createdIDs).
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
	private final List<Integer> createdIDs = new ArrayList<Integer>();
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
	 * Creates an item of the class at a start position drawn as at the start.
	 *
	 * @return the new item, NoSimulationObject if the class does not make one or the band of the items is full
	 */
	public synchronized SimulationObject createItem(String fullClassName) {
		SimulationObject_Type type = SimulationObject_Type.item;
		if (!objectMaster.hasFreeID(type)) {
			if (!bandFullReported) System.err.println("RuntimeCreation: the band of the items is full, nothing more is created");
			bandFullReported = true;
			return NoSimulationObject.getObjectNothing();
		}
		int index = objectMaster.createSimulationObject(type, fullClassName);
		if (index < 0) return NoSimulationObject.getObjectNothing();
		int objectID = objectMaster.getObjectIDForIncompleteObjectIndex(index);
		if (objectID <= 0) return NoSimulationObject.getObjectNothing();
		IncompleteSimulationObject incomplete = objectMaster.getIncompleteObject(index, objectID);
		SimulationObject created = incomplete.getObject();
		if (!created.isSimulationObject()) return NoSimulationObject.getObjectNothing();

		derivation.derive(incomplete, type, fullClassName, Material.nothing, CompositionAssignment.NO_SET);
		writeRows();
		searchByPosition.addObject(created);
		createdIDs.add(objectID);
		return created;
	}

	/** @return the IDs of the objects created in the run, in the order of creation (for the saving, E3.3d) */
	public synchronized List<Integer> createdIDs() {
		return new ArrayList<Integer>(createdIDs);
	}

	/** the rows of the new thing: one of swstate_composition (if it got a set), one of swstate_appearance */
	private void writeRows() {
		TableStateComposition composition = new TableStateComposition();
		for (int[] row : derivation.compositionRows()) composition.insert(row[0], row[1]);
		if (!derivation.appearanceRows().isEmpty()) TableStateAppearance.getInstance().write(derivation.appearanceRows());
		derivation.clearRows();
	}
}
