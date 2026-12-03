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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.socialworld.datasource.mariaDB.SqlRows;
import org.socialworld.datasource.mariaDB.Table;

/**
 * sw_world (save concept L13, D9, step 2, 2026-11-29): the mark of a saved world. One row means there is a
 * saved world to load; no row means create and save. Saving empties it first and writes it last.
 */
public class TableWorld extends Table {

	public final  String 	ALL_COLUMNS 		=	" world_id, created_at, sim_time, object_count, format_version, ground_fingerprint ";

	/** There is only one world for now (concept 9: several worlds later). */
	public static final int WORLD_ID = 1;

	private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	int worldID[];
	String createdAt[];
	long simTime[];
	int objectCount[];
	int formatVersion[];
	String groundFingerprint[];

	@Override
	protected String getTableName() {
		return "sw_world";
	}

	@Override
	protected String getSelectList(int selectList) {
		return ALL_COLUMNS;
	}

	@Override
	public void select(String statement) {
		ResultSet rs = connection.executeQuery(statement);
		worldID = new int[rowCount];
		createdAt = new String[rowCount];
		simTime = new long[rowCount];
		objectCount = new int[rowCount];
		formatVersion = new int[rowCount];
		groundFingerprint = new String[rowCount];
		int row = 0;
		try {
			while (rs.next()) {
				worldID[row] = rs.getInt(1);
				createdAt[row] = rs.getString(2);
				simTime[row] = rs.getLong(3);
				objectCount[row] = rs.getInt(4);
				formatVersion[row] = rs.getInt(5);
				groundFingerprint[row] = rs.getString(6);
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}
		setPK1(worldID);
	}

	/** Reads the mark. */
	public void selectWorld() {
		select(SELECT_ALL_COLUMNS, " WHERE world_id = " + WORLD_ID, "");
	}

	/** @return whether the mark was read, i.e. there is a saved world (after selectWorld) */
	public boolean hasWorld() {
		return worldID != null && worldID.length > 0;
	}

	/** @return the row that marks a saved world, for insert */
	static String row(LocalDateTime createdAt, long simTime, int objectCount, int formatVersion, String groundFingerprint) {
		return SqlRows.row(WORLD_ID, createdAt.format(DATE_TIME), simTime, objectCount, formatVersion, groundFingerprint);
	}

	/** Writes the mark; it is the last thing saving does. */
	public void insert(LocalDateTime createdAt, long simTime, int objectCount, int formatVersion, String groundFingerprint) {
		insert("INSERT INTO sw_world (" + ALL_COLUMNS + ") VALUES "
				+ row(createdAt, simTime, objectCount, formatVersion, groundFingerprint));
	}

	public String getCreatedAt(int index) {
		return createdAt[index];
	}

	public long getSimTime(int index) {
		return simTime[index];
	}

	/** @return the fingerprint of the ground the world was saved on, null for none (ground concept H1c) */
	public String getGroundFingerprint(int index) {
		return groundFingerprint[index];
	}

	public int getObjectCount(int index) {
		return objectCount[index];
	}

	public int getFormatVersion(int index) {
		return formatVersion[index];
	}
}
