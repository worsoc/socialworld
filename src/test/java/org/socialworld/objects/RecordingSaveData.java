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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.objects.connections.ConnectionType;
import org.socialworld.objects.enums.EnumSide;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;

/** A save target for tests: every call as one line, the arrays kept as they came. */
class RecordingSaveData implements ISaveData {

	final List<String> lines = new ArrayList<String>();
	final Map<TypesKind, int[]> types = new EnumMap<TypesKind, int[]>(TypesKind.class);
	int[] attributes;

	@Override
	public void object(int objectID, SimulationObject_Type type, String className) {
		lines.add("object " + objectID + " " + type + " " + className);
	}

	@Override
	public void position(float x, float y, float z) {
		lines.add("position " + x + " " + y + " " + z);
	}

	@Override
	public void massAndVolume(float mass, float volume) {
		lines.add("mass " + mass + " " + volume);
	}

	@Override
	public void state2ActionType(int type) {
		lines.add("state2act " + type);
	}

	@Override
	public void types(TypesKind kind, int[] typesByEventType) {
		types.put(kind, typesByEventType);
		lines.add("types " + kind);
	}

	@Override
	public void direction(DirectionKind kind, float x, float y, float z, float power) {
		lines.add("direction " + kind + " " + x + " " + y + " " + z + " " + power);
	}

	@Override
	public void attributes(int[] values) {
		attributes = values;
		lines.add("attributes " + values.length);
	}

	@Override
	public void attributeMatrix(int funcID) {
		lines.add("matrix " + funcID);
	}

	@Override
	public void inventoryPlace(InventoryPlace place, int itemID) {
		lines.add("inventory " + place + " " + itemID);
	}

	@Override
	public void heldBy(int holderID, ConnectionType type, float offsetX, float offsetY, float offsetZ) {
		lines.add("heldBy " + holderID + " " + type + " " + offsetX + " " + offsetY + " " + offsetZ);
	}

	@Override
	public void side(EnumSide side) {
		lines.add("side " + side);
	}

	@Override
	public void materialImage(Material material, KnowledgeFact_Criterion criterion, int value, double count) {
		lines.add("materialImage " + material + " " + criterion + " " + value + " " + count);
	}
}
