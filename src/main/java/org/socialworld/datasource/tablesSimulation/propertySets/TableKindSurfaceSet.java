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
package org.socialworld.datasource.tablesSimulation.propertySets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.datasource.mariaDB.Table;

/**
 * The coupling of a key of surface.csv and its variants to the surface sets in swset_material (appearance and
 * features concept A7, build plan B2.3, 2026-12-09): swkind_surfaceset (class_name, variant, material_set_id), made
 * like swkind_materialset. The key is Human, an item class or class/main material (SurfaceCatalog). It holds no
 * shares; the sets themselves are in swset_material from ID 1000 on. Written by the PropertySetCreationTool
 * ("Oberflächen aus Katalog"), read when an instance gets its surface.
 */
public class TableKindSurfaceSet extends Table {

	public static final String TABLE_NAME = "swkind_surfaceset";
	public final String ALL_COLUMNS = " class_name, variant, material_set_id ";

	private static TableKindSurfaceSet instance;

	String class_name[];
	int variant[];
	int material_set_id[];

	// key -> the set IDs of its variants, in the order of the variants
	private final Map<String, int[]> setIDsByClass = new HashMap<>();

	/** The table with all couplings loaded, for reading while the simulation runs. */
	public static synchronized TableKindSurfaceSet getInstance() {
		if (instance == null) {
			instance = new TableKindSurfaceSet();
			instance.load();
		}
		return instance;
	}

	/** A table without loading, for writing (PropertySetCreationTool). */
	public TableKindSurfaceSet() {
		super();
	}

	@Override
	protected String getTableName() {
		return TABLE_NAME;
	}

	@Override
	protected String getSelectList(int selectList) {
		return ALL_COLUMNS;
	}

	@Override
	public void select(String statement) {
		ResultSet rs = connection.executeQuery(statement);
		int row = 0;
		class_name = new String[rowCount];
		variant = new int[rowCount];
		material_set_id = new int[rowCount];
		try {
			while (rs.next()) {
				class_name[row] = rs.getString(1);
				variant[row] = rs.getInt(2);
				material_set_id[row] = rs.getInt(3);
				row++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void load() {
		long lockingID = lockWithWait();
		select(SELECT_ALL_COLUMNS, "", " ORDER BY class_name, variant");
		Map<String, List<Integer>> collected = new HashMap<>();
		for (int row = 0; row < class_name.length; row++) {
			collected.computeIfAbsent(class_name[row], name -> new ArrayList<>()).add(material_set_id[row]);
		}
		for (Map.Entry<String, List<Integer>> entry : collected.entrySet()) {
			int[] ids = new int[entry.getValue().size()];
			for (int i = 0; i < ids.length; i++) ids[i] = entry.getValue().get(i);
			setIDsByClass.put(entry.getKey(), ids);
		}
		unlock(lockingID);
	}

	/** The set IDs of the variants of the key, an empty array if it has none. */
	public int[] getSurfaceSetIDs(String key) {
		int[] ids = setIDsByClass.get(key);
		return (ids == null) ? new int[0] : ids.clone();
	}

	/**
	 * The keys come from surface.csv: Human, the simple names of the item classes and class/material. Only letters,
	 * digits, _ and / are let into the SQL statement.
	 */
	public static boolean isValidKey(String key) {
		return key != null && key.matches("[A-Za-z0-9_/]+");
	}

	public void insert(String key, int variant, int materialSetID) {
		if (!isValidKey(key)) return;
		insert("INSERT INTO " + TABLE_NAME + " (class_name, variant, material_set_id) VALUES ('" + key + "', "
				+ variant + ", " + materialSetID + ")");
	}
}
