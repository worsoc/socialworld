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
package org.socialworld.datasource.mariaDB;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the SQL for writing many rows at once (save concept, step 2, 2026-11-29): one INSERT with many
 * value lists instead of one statement per row. Only strings are built here, so it is tested without a database.
 */
public final class SqlRows {

	/** How many rows go into one INSERT. */
	public static final int ROWS_PER_STATEMENT = 500;

	private SqlRows() {
	}

	/**
	 * @param value an Integer, Long, Float, Double, Boolean, String or null
	 * @return the value as SQL literal: numbers as they are (with a decimal point), null, NaN and infinite as NULL,
	 *         strings in single quotes with quote and backslash escaped
	 */
	public static String literal(Object value) {
		if (value == null) return "NULL";
		if (value instanceof Float) {
			float f = (Float) value;
			return (Float.isNaN(f) || Float.isInfinite(f)) ? "NULL" : Float.toString(f);
		}
		if (value instanceof Double) {
			double d = (Double) value;
			return (Double.isNaN(d) || Double.isInfinite(d)) ? "NULL" : Double.toString(d);
		}
		if (value instanceof Boolean) return ((Boolean) value) ? "1" : "0";
		if (value instanceof Number) return value.toString();
		String text = value.toString().replace("\\", "\\\\").replace("'", "''");
		return "'" + text + "'";
	}

	/** @return the value list of one row, e.g. "(1, 2.5, NULL, 'a')" */
	public static String row(Object... values) {
		StringBuilder row = new StringBuilder("(");
		for (int i = 0; i < values.length; i++) {
			if (i > 0) row.append(", ");
			row.append(literal(values[i]));
		}
		return row.append(')').toString();
	}

	/**
	 * @param table the table name
	 * @param columns the column list, e.g. "id, eventType, influenceType"
	 * @param rows the value lists, each built with {@link #row(Object...)}
	 * @param rowsPerStatement how many rows go into one statement, at least 1
	 * @param suffix appended to every statement (e.g. an ON DUPLICATE KEY UPDATE part), empty for none
	 * @return the INSERT statements, none for no rows
	 */
	public static List<String> insertStatements(String table, String columns, List<String> rows, int rowsPerStatement,
			String suffix) {
		List<String> statements = new ArrayList<String>();
		int size = Math.max(1, rowsPerStatement);
		for (int start = 0; start < rows.size(); start += size) {
			StringBuilder statement = new StringBuilder("INSERT INTO ").append(table).append(" (").append(columns)
					.append(") VALUES ");
			int end = Math.min(rows.size(), start + size);
			for (int i = start; i < end; i++) {
				if (i > start) statement.append(", ");
				statement.append(rows.get(i));
			}
			if (suffix != null && !suffix.isEmpty()) statement.append(' ').append(suffix);
			statements.add(statement.toString());
		}
		return statements;
	}

	/**
	 * @param columns the columns that a row with an existing key overwrites
	 * @return "ON DUPLICATE KEY UPDATE a = VALUES(a), b = VALUES(b)"
	 */
	public static String onDuplicateKeyUpdate(String... columns) {
		StringBuilder suffix = new StringBuilder("ON DUPLICATE KEY UPDATE ");
		for (int i = 0; i < columns.length; i++) {
			if (i > 0) suffix.append(", ");
			suffix.append(columns[i]).append(" = VALUES(").append(columns[i]).append(')');
		}
		return suffix.toString();
	}

	/**
	 * @param ids the IDs
	 * @param idsPerStatement how many IDs go into one statement, at least 1
	 * @return "DELETE FROM table WHERE column IN (…)" in blocks, none for no IDs
	 */
	public static List<String> deleteStatements(String table, String column, List<Integer> ids, int idsPerStatement) {
		List<String> statements = new ArrayList<String>();
		int size = Math.max(1, idsPerStatement);
		for (int start = 0; start < ids.size(); start += size) {
			StringBuilder statement = new StringBuilder("DELETE FROM ").append(table).append(" WHERE ").append(column)
					.append(" IN (");
			int end = Math.min(ids.size(), start + size);
			for (int i = start; i < end; i++) {
				if (i > start) statement.append(", ");
				statement.append(ids.get(i));
			}
			statements.add(statement.append(')').toString());
		}
		return statements;
	}
}
