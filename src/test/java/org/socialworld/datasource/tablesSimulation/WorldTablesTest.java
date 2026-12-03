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
package org.socialworld.datasource.tablesSimulation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.core.EventType;

/**
 * The rows the table classes of the save concept write (step 2, 2026-11-29). Only the SQL building blocks are
 * tested: a table class opens the database connection in its constructor, and no test writes to the database.
 */
class WorldTablesTest {

	@Test
	void typesByEvent_writeOnlyTheEventTypesThatExist_withTheirIndex() {
		int[] types = new int[EventType.MAX_EVENT_TYPE];
		for (int i = 0; i < types.length; i++) types[i] = 7;
		types[EventType.nothing.getIndex()] = 99;

		List<String> rows = TableTypesByEvent.rowsFor(1234, types);

		// the technical events (positionStep 512 and up) lie beyond the places of the array and have no type
		int withPlace = 0;
		for (EventType eventType : EventType.values()) {
			if (eventType == EventType.nothing) continue;
			if (eventType.getIndex() < EventType.MAX_EVENT_TYPE) {
				withPlace++;
				assertThat(rows).contains("(1234, " + eventType.getIndex() + ", 7)");
			}
			else {
				assertThat(rows).noneMatch(row -> row.startsWith("(1234, " + eventType.getIndex() + ","));
			}
		}
		assertThat(rows).hasSize(withPlace);
		assertThat(withPlace).isBetween(1, EventType.values().length - 2);
		assertThat(rows).noneMatch(row -> row.endsWith(", 99)"));
		assertThat(TableTypesByEvent.rowsFor(1234, null)).isEmpty();
	}

	@Test
	void typesByEvent_leaveOutTheTypes0_readingGives0ForThem() {
		int[] types = new int[EventType.MAX_EVENT_TYPE];
		types[EventType.values()[1].getIndex()] = 5;

		List<String> rows = TableTypesByEvent.rowsFor(1234, types);

		assertThat(rows).containsExactly("(1234, " + EventType.values()[1].getIndex() + ", 5)");
		assertThat(TableTypesByEvent.rowsFor(1234, new int[EventType.MAX_EVENT_TYPE])).isEmpty();
	}

	@Test
	void attributes_areReadIntoOneArrayPerObject_asLongAsItsHighestAttribNr() {
		List<int[]> rows = Arrays.asList(new int[] {7, 2, 60}, new int[] {7, 1, 50}, new int[] {8, 3, 9}, new int[] {7, 0, 99});

		Map<Integer, int[]> byID = TableState.toArrays(rows);

		assertThat(byID.keySet()).containsExactly(7, 8);
		assertThat(byID.get(7)).containsExactly(50, 60);
		assertThat(byID.get(8)).containsExactly(0, 0, 9);
	}

	@Test
	void attributes_oneRowPerAttribute_inArray1_countedFrom1() {
		Map<Integer, int[]> attributesByID = new LinkedHashMap<Integer, int[]>();
		attributesByID.put(7, new int[] {50, 60, 70});
		attributesByID.put(0, new int[] {1});
		attributesByID.put(8, null);

		assertThat(TableState.rows(attributesByID)).containsExactly("(7, 1, 1, 50)", "(7, 1, 2, 60)", "(7, 1, 3, 70)");
	}

	@Test
	void typesByEvent_areReadIntoArraysOfAllPlaces_inAnyOrder_withoutPlacesOutside() {
		List<int[]> rows = Arrays.asList(
				new int[] {5, 3, 11}, new int[] {7, 1, 21}, new int[] {5, 1, 12},
				new int[] {5, EventType.MAX_EVENT_TYPE, 13}, new int[] {5, -1, 14});

		Map<Integer, int[]> byID = TableTypesByEvent.toArrays(rows);

		assertThat(byID.keySet()).containsExactly(5, 7);
		assertThat(byID.get(5)).hasSize(EventType.MAX_EVENT_TYPE);
		assertThat(byID.get(5)[1]).isEqualTo(12);
		assertThat(byID.get(5)[3]).isEqualTo(11);
		assertThat(byID.get(5)[0]).isZero();
		assertThat(byID.get(7)[1]).isEqualTo(21);
	}

	@Test
	void inventory_hasOneColumnPerPlace_asInTheScript() {
		assertThat(TableInventory.placeColumns()).isEqualTo("leftHand, rightHand, mouth, leftHandGlove, rightHandGlove, "
				+ "leftFootSock, rightFootSock, leftFootShoe, rightFootShoe, head, upperBody, legs, dress, "
				+ "overgarmentFront, overgarmentArmour, overgarmentCloak, neck, finger, belt1, belt2, belt3, back, bag");
		assertThat(TableInventory.PLACES).hasSize(23).doesNotContain(InventoryPlace.noWhere);
	}

	@Test
	void inventory_writesNullForAnEmptyPlace() {
		Map<InventoryPlace, Integer> places = new EnumMap<InventoryPlace, Integer>(InventoryPlace.class);
		places.put(InventoryPlace.rightHand, 30001);
		places.put(InventoryPlace.upperBody, 30002);
		places.put(InventoryPlace.mouth, 0);
		Map<Integer, Map<InventoryPlace, Integer>> humans = new LinkedHashMap<Integer, Map<InventoryPlace, Integer>>();
		humans.put(5, places);
		humans.put(0, places);

		List<String> rows = TableInventory.rows(humans);

		assertThat(rows).hasSize(1);
		String[] values = rows.get(0).substring(1, rows.get(0).length() - 1).split(", ");
		assertThat(values).hasSize(24);
		assertThat(values[0]).isEqualTo("5");
		assertThat(values[1 + TableInventory.PLACES.indexOf(InventoryPlace.rightHand)]).isEqualTo("30001");
		assertThat(values[1 + TableInventory.PLACES.indexOf(InventoryPlace.upperBody)]).isEqualTo("30002");
		assertThat(values[1 + TableInventory.PLACES.indexOf(InventoryPlace.mouth)]).isEqualTo("NULL");
		assertThat(values[1 + TableInventory.PLACES.indexOf(InventoryPlace.leftHand)]).isEqualTo("NULL");
	}

	@Test
	void anObject_withoutClassPositionOrMatrix_writesNull_forTheForeignKeys() {
		List<TableObject.WorldRow> objects = new ArrayList<TableObject.WorldRow>();
		objects.add(new TableObject.WorldRow(30001, 4, 17, 812, 0, 800f, 131.5f, 0, 4711, "abc"));
		objects.add(new TableObject.WorldRow(1, 1, 0, 0, 12, 65000f, 0f, 3, 0, null));
		objects.add(new TableObject.WorldRow(0, 1, 1, 1, 1, 1f, 1f, 1, 1, "x"));

		assertThat(TableObject.worldRows(objects)).containsExactly(
				"(30001, 4, 17, 812, 0, 800.0, 131.5, NULL, 4711, 'abc')",
				"(1, 1, NULL, NULL, 12, 65000.0, 0.0, 3, 0, NULL)");
		assertThat(TableObject.WORLD_COLUMNS).isEqualTo("id, type, class_id, position, state2act, mass, volume, matrix_func_id, locBase9, locBase25");
	}

	@Test
	void aPosition_isWrittenInWholeMillimeters() {
		assertThat(TablePosition.toMillimeters(1234.4f)).isEqualTo(1234);
		assertThat(TablePosition.toMillimeters(1234.5f)).isEqualTo(1235);
		assertThat(TablePosition.toMillimeters(-0.4f)).isZero();
		assertThat(TablePosition.rows(Arrays.asList(new TablePosition.Row(3, 10, -20, 0, 9, "q"),
				new TablePosition.Row(0, 1, 1, 1, 1, null))))
				.containsExactly("(3, 10, -20, 0, 9, 'q')");
	}

	@Test
	void theOtherTables_writeTheirRows() {
		Map<Integer, Integer> sides = new LinkedHashMap<Integer, Integer>();
		sides.put(30005, 1);
		sides.put(-1, 2);
		assertThat(TableItem.rows(sides)).containsExactly("(30005, 1)");

		assertThat(TableItemPlace.rows(Arrays.asList(new TableItemPlace.Row(30005, 5, 4, 0f, 0f, 0f),
				new TableItemPlace.Row(30006, 0, 0, 0f, 0f, 0f))))
				.containsExactly("(30005, 5, 4, 0.0, 0.0, 0.0)");

		assertThat(TableObjectDirection.rows(Arrays.asList(
				new TableObjectDirection.Row(5, TableObjectDirection.KIND_VELOCITY_ACTIVE, 0.6f, 0.8f, 0f, 1200f))))
				.containsExactly("(5, 2, 0.6, 0.8, 0.0, 1200.0)");

		// without ground the fingerprint is NULL, with ground its 64 hex digits (ground concept H1c)
		assertThat(TableWorld.row(LocalDateTime.of(2026, 11, 29, 14, 5, 9), 0L, 1194, 1, null))
				.isEqualTo("(1, '2026-11-29 14:05:09', 0, 1194, 1, NULL)");
		assertThat(TableWorld.row(LocalDateTime.of(2026, 11, 29, 14, 5, 9), 0L, 1194, 1, "00ff"))
				.isEqualTo("(1, '2026-11-29 14:05:09', 0, 1194, 1, '00ff')");
	}
}
