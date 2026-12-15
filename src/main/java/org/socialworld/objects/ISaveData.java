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
package org.socialworld.objects;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;

/**
 * Where an object saves its data to (save concept D10, step 4, 2026-11-30). The direction is turned round: nobody
 * reads the protected data of an object from outside, the object and its states write them themselves into the
 * target ({@link SimulationObject#save}), each class its own part. Only a token of the cluster persistence opens
 * the way.
 * <p>
 * The target gets plain values only (numbers, enums, copies of arrays), never objects of the state, so it cannot
 * write back. The words are those of the simulation, not those of the tables: how the values are stored is the
 * matter of the implementation in datasource.
 */
public interface ISaveData {

	/** The directions a state has (StateSimulationObject: move and the two velocities; StateAnimal: chest, activeMove). */
	enum DirectionKind { move, velocityActive, velocityPassive, chest, activeMove }

	/** The three arrays with one type per event type. */
	enum TypesKind { influence, reaction, perception }

	/** First for every object: who it is. */
	void object(int objectID, SimulationObject_Type type, String className);

	/** The position in mm; left out if the object has none. */
	void position(float x, float y, float z);

	/** Mass in g, volume in cm3. */
	void massAndVolume(float mass, float volume);

	void state2ActionType(int type);

	/**
	 * @param typesByEventType a copy, indexed by the index of the event type; left out if the state has no array
	 */
	void types(TypesKind kind, int[] typesByEventType);

	/** A unit vector and its power (for velocities mm/s); left out for a direction that is not set. */
	void direction(DirectionKind kind, float x, float y, float z, float power);

	/** The values of the attribute array, a copy. */
	void attributes(int[] values);

	/**
	 * The matrix that calculates the attributes of an animal or a human (save concept D14): only its func_id in
	 * swpool_matrix, the matrix itself stays in the pool.
	 *
	 * @param funcID 0 if the matrix is not from swpool_matrix (a test matrix of the FunctionPool)
	 */
	void attributeMatrix(int funcID);

	/** One call per place that holds an item. */
	void inventoryPlace(InventoryPlace place, int itemID);

	/** Only for an object that is carried or lies inside a container: the holder, how, and the offset in mm. */
	void heldBy(int holderID, ConnectionType type, float offsetX, float offsetY, float offsetZ);

	/** Only items. */
	void side(EnumSide side);

	/**
	 * Only animals: one count of the images of the materials (build plan M11 N7), as MaterialImages.entries gives it;
	 * the encounters with a material come under the criterion material, with the index of the material as value.
	 */
	void materialImage(Material material, KnowledgeFact_Criterion criterion, int value, double count);
}
