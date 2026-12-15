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
package org.socialworld.datasource.createObjects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.attributes.properties.Sense;
import org.socialworld.core.EventType;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatEventSenses;

/**
 * The senses with which an event is perceived (concept appearance and features 7b.5, build plan M11 N3, 2026-12-15),
 * read from event_senses.csv by the DCT and the tests, from swcat_eventsenses by the simulation:
 * <ul>
 * <li>{@code <event type>;<senses>} one line per event type (its name in EventType), the senses as a comma list of
 * SENSES</li>
 * <li>an event without a line is perceived with no sense</li>
 * </ul>
 * A line with a mistake is left out and named in the problems.
 */
public final class EventSensesCatalog {

	public static final String RESOURCE = "/org/socialworld/tools/dct/event_senses.csv";

	public static final String SIGHT = "sight";
	public static final String TOUCH = "touch";
	public static final String HEARING = "hearing";
	public static final String SMELL = "smell";
	/** the senses in the order of the columns of swcat_eventsenses */
	public static final List<String> SENSES = Collections.unmodifiableList(Arrays.asList(SIGHT, TOUCH, HEARING, SMELL));

	private static EventSensesCatalog instance;

	private final Map<EventType, List<String>> senses = new LinkedHashMap<>();
	private final List<String> problems = new ArrayList<>();

	/**
	 * The catalog of the simulation: built from swcat_eventsenses once. Without a database, or with an empty table, the
	 * catalog is empty and says so in its problems.
	 */
	public static synchronized EventSensesCatalog getInstance() {
		if (instance == null) instance = fromDatabase();
		return instance;
	}

	private static EventSensesCatalog fromDatabase() {
		try {
			return fromRows(new TableCatEventSenses().readAll());
		} catch (RuntimeException e) {
			EventSensesCatalog empty = new EventSensesCatalog();
			empty.problems.add(TableCatEventSenses.TABLE_NAME + " not readable: " + e);
			return empty;
		}
	}

	/** Reads the file: only the DCT and the tests read a catalog file; the simulation reads swcat_eventsenses. */
	public static EventSensesCatalog fromFile() {
		EventSensesCatalog catalog = new EventSensesCatalog();
		List<String> lines = CatalogLines.read(RESOURCE, catalog.problems);
		return lines == null ? catalog : parse(lines);
	}

	static EventSensesCatalog parse(List<String> lines) {
		EventSensesCatalog catalog = new EventSensesCatalog();
		int number = 0;
		for (String raw : lines) {
			number++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) continue;
			String where = "line " + number + " (" + line + ")";

			String[] fields = line.split(";", -1);
			if (fields.length != 2) {
				catalog.problems.add(where + ": expected <event type>;<senses>");
				continue;
			}
			EventType type = eventType(fields[0].trim());
			if (type == null) {
				catalog.problems.add(where + ": unknown event type " + fields[0].trim());
				continue;
			}
			if (catalog.senses.containsKey(type)) {
				catalog.problems.add(where + ": " + type + " twice");
				continue;
			}
			List<String> found = new ArrayList<>();
			String wrong = null;
			for (String sense : fields[1].split(",", -1)) {
				String name = sense.trim();
				if (!SENSES.contains(name) || found.contains(name)) {
					wrong = name;
					break;
				}
				found.add(name);
			}
			if (wrong != null) {
				catalog.problems.add(where + ": sense '" + wrong + "' unknown or twice");
				continue;
			}
			catalog.senses.put(type, Collections.unmodifiableList(found));
		}
		return catalog;
	}

	private static EventType eventType(String name) {
		try {
			EventType type = EventType.valueOf(name);
			return type == EventType.nothing ? null : type;
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/** @return the rows of swcat_eventsenses, one per event type in the order of the file */
	public List<TableCatEventSenses.Row> toRows() {
		List<TableCatEventSenses.Row> rows = new ArrayList<>();
		for (Map.Entry<EventType, List<String>> entry : senses.entrySet()) {
			List<String> s = entry.getValue();
			rows.add(new TableCatEventSenses.Row(entry.getKey().getIndex(), s.contains(SIGHT), s.contains(TOUCH),
					s.contains(HEARING), s.contains(SMELL)));
		}
		return rows;
	}

	/** The catalog from the rows of swcat_eventsenses; an unknown event type or a row without a sense is left out and named. */
	static EventSensesCatalog fromRows(List<TableCatEventSenses.Row> rows) {
		EventSensesCatalog catalog = new EventSensesCatalog();
		if (rows.isEmpty()) catalog.problems.add(TableCatEventSenses.TABLE_NAME + " is empty");
		for (TableCatEventSenses.Row row : rows) {
			EventType type = EventType.getName(row.eventType);
			List<String> found = new ArrayList<>();
			if (row.sight) found.add(SIGHT);
			if (row.touch) found.add(TOUCH);
			if (row.hearing) found.add(HEARING);
			if (row.smell) found.add(SMELL);
			if (type == EventType.nothing || found.isEmpty()) {
				catalog.problems.add(TableCatEventSenses.TABLE_NAME + ": event type " + row.eventType + " unknown or without a sense");
				continue;
			}
			catalog.senses.put(type, Collections.unmodifiableList(found));
		}
		return catalog;
	}

	/** @return the senses of the event type (names of SENSES), empty if it has no line */
	public List<String> get(EventType type) {
		List<String> found = senses.get(type);
		return found == null ? Collections.<String>emptyList() : found;
	}

	/** @return the senses with which the event type is perceived (build plan M11 N4), empty if it has no line */
	public EnumSet<Sense> senses(EventType type) {
		EnumSet<Sense> found = EnumSet.noneOf(Sense.class);
		for (String name : get(type)) found.add(Sense.fromName(name));
		return found;
	}

	/** @return the features of the appearance the senses of the event type show (M11 N4), empty if it has no line */
	public EnumSet<KnowledgeFact_Criterion> features(EventType type) {
		return Sense.featuresOf(senses(type));
	}

	/** @return the event types with a line, in the order of the file */
	public List<EventType> eventTypes() {
		return Collections.unmodifiableList(new ArrayList<>(senses.keySet()));
	}

	/** @return what could not be read; empty if all is well */
	public List<String> getProblems() {
		return Collections.unmodifiableList(problems);
	}
}
