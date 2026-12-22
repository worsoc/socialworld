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
package org.socialworld.visualize;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import org.socialworld.actions.ActionMode;
import org.socialworld.attributes.Attribute;

/**
 * The selected animal in the animal window (animal plan B4d): ID and kind, the running or last action and how it
 * ended, the aborts per mode since the start, the attributes as one row like in the matrix of the main window.
 */
class AnimalDetailPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	static final int PREFERRED_HEIGHT = 150;

	private static final int MARGIN = 8;
	private static final int LINE_HEIGHT = 18;
	private static final int CELL_WIDTH = 34;
	private static final int CELL_HEIGHT = 18;
	private static final Font FONT_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 13);
	private static final Font FONT_TEXT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
	private static final Font FONT_CELL = new Font(Font.SANS_SERIF, Font.PLAIN, 10);

	private AnimalModel.Snapshot snapshot;
	private long nowMillis;
	private int selectedObject = VisualModel.NO_OBJECT;

	AnimalDetailPanel() {
		setBackground(Color.WHITE);
	}

	void setState(AnimalModel.Snapshot snapshot, long nowMillis, int selectedObject) {
		this.snapshot = snapshot;
		this.nowMillis = nowMillis;
		this.selectedObject = selectedObject;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics graphics) {
		super.paintComponent(graphics);
		if (snapshot == null) return;

		Graphics2D g = (Graphics2D) graphics;
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setColor(Color.BLACK);

		AnimalModel.AnimalState animal = snapshot.get(selectedObject);
		int y = MARGIN + LINE_HEIGHT;
		if (animal == null) {
			g.setFont(FONT_TEXT);
			g.drawString(snapshot.count() == 0 ? "Keine Tiere" : "Tier anklicken", MARGIN, y);
			return;
		}

		g.setFont(FONT_TITLE);
		g.drawString(titleText(animal), MARGIN, y);
		g.setFont(FONT_TEXT);
		y += LINE_HEIGHT;
		g.drawString(actionText(animal, nowMillis), MARGIN, y);
		y += LINE_HEIGHT;
		g.drawString(abortsText(animal), MARGIN, y);
		y += LINE_HEIGHT / 2;
		paintAttributes(g, animal.action, y);
	}

	private void paintAttributes(Graphics2D g, VisualModel.ObjectState state, int top) {
		g.setFont(FONT_CELL);
		FontMetrics metrics = g.getFontMetrics();
		int y = top + metrics.getAscent();
		for (int column = 0; column < Attribute.NUMBER_OF_ATTRIBUTES; column++) {
			String name = AttributeMatrixPanel.shortAttributeName(column);
			int x = MARGIN + column * CELL_WIDTH;
			g.setColor(Color.BLACK);
			g.drawString(name, x + (CELL_WIDTH - metrics.stringWidth(name)) / 2, y);

			Color fill = state.attributesKnown ? AttributeMatrixPanel.cellColor(state.attributes[column]) : ActionGridPanel.COLOR_IDLE;
			g.setColor(fill);
			g.fillRect(x + 1, y + 3, CELL_WIDTH - 2, CELL_HEIGHT);
			if (state.attributesKnown) {
				String value = Integer.toString(state.attributes[column]);
				g.setColor(ActionGridPanel.readableTextOn(fill));
				g.drawString(value, x + (CELL_WIDTH - metrics.stringWidth(value)) / 2, y + 3 + (CELL_HEIGHT + metrics.getAscent()) / 2 - 1);
			}
		}
	}

	static String titleText(AnimalModel.AnimalState animal) {
		return "Tier " + animal.objID + " \u00B7 " + animal.kind;
	}

	static String actionText(AnimalModel.AnimalState animal, long nowMillis) {
		VisualModel.ObjectState state = animal.action;
		if (state.actionMode == null) return "Aktion: noch keine";

		if (state.acting) {
			return "Aktion: " + state.actionMode + " (l\u00E4uft, Rest " + state.remainedDurationAt(nowMillis) / 1000 + " s)";
		}
		String end = animal.aborted ? "abgebrochen" : state.endedEarly ? "unterbrochen" : "beendet";
		long ago = Math.max(0, nowMillis - state.actionEndedMillis) / 1000;
		return "Aktion: " + state.actionMode + " (" + end + ", vor " + ago + " s)";
	}

	/**
	 * @return the aborts per mode, the most frequent first, modes with the same count in the order of ActionMode
	 */
	static String abortsText(AnimalModel.AnimalState animal) {
		if (animal.abortCount == 0) return "Abbr\u00FCche: keine";

		List<Map.Entry<ActionMode, Integer>> entries = new ArrayList<>(animal.abortsByMode.entrySet());
		// the EnumMap gives the order of ActionMode, the stable sort keeps it for equal counts
		entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
		StringBuilder text = new StringBuilder("Abbr\u00FCche: ");
		for (int i = 0; i < entries.size(); i++) {
			if (i > 0) text.append(" \u00B7 ");
			text.append(entries.get(i).getKey()).append(' ').append(entries.get(i).getValue());
		}
		return text.toString();
	}
}
