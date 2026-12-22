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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Paints one field of an action grid, for a human in the main window and for an animal in the animal window
 * alike (animal plan B4c): colour of the family, label at the top left, intensity at the top right, short name
 * of the mode in the middle, bar of the remaining duration, red border for an interrupted action, black and
 * white border for the selected field. Colours and shares come from ActionGridPanel.
 */
final class ActionFieldPainter {

	private static final int BAR_HEIGHT = 6;
	private static final int INTERRUPTED_BORDER = 3;
	private static final int SELECTION_BORDER = 3;
	private static final Font FONT_SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
	private static final Font FONT_MODE = new Font(Font.SANS_SERIF, Font.BOLD, 14);

	private ActionFieldPainter() {
	}

	/**
	 * @param label
	 *            the text at the top left, the object ID for a human
	 */
	static void paint(Graphics2D g, String label, VisualModel.ObjectState state, boolean selected, long nowMillis,
			int x, int y, int width, int height) {
		Color fill = ActionGridPanel.fillColor(state, nowMillis);
		Color text = ActionGridPanel.readableTextOn(fill);
		boolean visible = ActionGridPanel.isVisible(state, nowMillis);

		g.setColor(fill);
		g.fillRect(x, y, width, height);

		g.setColor(text);
		g.setFont(FONT_SMALL);
		FontMetrics small = g.getFontMetrics();
		g.drawString(label, x + 4, y + small.getAscent() + 2);

		if (visible) {
			String intensity = Integer.toString((int) state.intensity);
			g.drawString(intensity, x + width - small.stringWidth(intensity) - 4, y + small.getAscent() + 2);

			g.setFont(FONT_MODE);
			FontMetrics mode = g.getFontMetrics();
			String name = ActionFamily.shortName(state.actionMode);
			g.drawString(name, x + (width - mode.stringWidth(name)) / 2, y + (height + mode.getAscent()) / 2);
		}

		if (state.acting) {
			int barWidth = (int) (ActionGridPanel.remainingShare(state, nowMillis) * width);
			g.setColor(text);
			g.fillRect(x, y + height - BAR_HEIGHT, barWidth, BAR_HEIGHT);
		}

		if (state.endedEarly && visible) {
			int inset = selected ? SELECTION_BORDER : 0;
			g.setColor(SimColorConstants.COLOR_RED);
			g.setStroke(new BasicStroke(INTERRUPTED_BORDER));
			g.drawRect(x + 1 + inset, y + 1 + inset, width - INTERRUPTED_BORDER - 2 * inset, height - INTERRUPTED_BORDER - 2 * inset);
		}

		if (selected) {
			g.setColor(Color.BLACK);
			g.setStroke(new BasicStroke(2));
			g.drawRect(x + 1, y + 1, width - 2, height - 2);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(1));
			g.drawRect(x + 2, y + 2, width - 5, height - 5);
		}
	}
}
