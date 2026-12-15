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
package org.socialworld.tools.pct;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The paths as a table.
 */
final class PerceptionPathTableModel extends AbstractTableModel {

	private static final long serialVersionUID = 1L;

	private static final String[] COLUMNS = {"Kind", "Subject group", "Value name", "Type", "Path"};

	private final transient PerceptionPathCatalog catalog;
	private transient List<PerceptionPath> paths = new ArrayList<PerceptionPath>();

	PerceptionPathTableModel(PerceptionPathCatalog catalog) {
		this.catalog = catalog;
	}

	PerceptionPath getPath(int row) {
		return paths.get(row);
	}

	void setPaths(List<PerceptionPath> paths) {
		this.paths = paths;
		fireTableDataChanged();
	}

	@Override
	public int getRowCount() {
		return paths.size();
	}

	@Override
	public int getColumnCount() {
		return COLUMNS.length;
	}

	@Override
	public String getColumnName(int column) {
		return COLUMNS[column];
	}

	@Override
	public Object getValueAt(int row, int column) {
		PerceptionPath path = paths.get(row);
		switch (column) {
			case 0: return kindOf(path);
			case 1: return catalog.getGroupName(path.getSubjectGroup());
			case 2: return path.getValueName();
			case 3: return path.getResultType();
			default: return String.join(".", path.getSteps());
		}
	}

	/**
	 * The text the button "Pfad kopieren" puts into the clipboard (2026-12-14): one line per path, kind, value name and
	 * path as in the table, separated by tabs, so that a path too long for its column can be read in full.
	 *
	 * @param modelRows the rows of the model, not of the sorted view
	 */
	String copyText(int[] modelRows) {
		StringBuilder text = new StringBuilder();
		for (int row : modelRows) {
			if (row < 0 || row >= paths.size()) continue;
			if (text.length() > 0) text.append('\n');
			text.append(getValueAt(row, 0)).append('\t').append(getValueAt(row, 2)).append('\t').append(getValueAt(row, 4));
		}
		return text.toString();
	}

	static String kindOf(PerceptionPath path) {
		if (path.isInterpretation()) return KnowledgeFact_Criterion.getName(path.getCriterion()).name() + " (interpretation)";
		return path.isProperty() ? KnowledgeFact_Criterion.getName(path.getCriterion()).name() : "value";
	}
}
