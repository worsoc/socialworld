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
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.IntConsumer;

import javax.swing.JPanel;

/**
 * The grid of the animal window (animal plan B4d): one row per kind, one field per animal, painted like a field of
 * the human grid (ActionFieldPainter). An animal whose last action was aborted gets a triangle in the lower right
 * corner, in the colour of the text of the field (black or white by contrast, so it is seen on every family
 * colour); it goes with the field when that has faded out. The panel is as large as its rows need, the window scrolls it.
 */
class AnimalGridPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	static final int LABEL_WIDTH = 86;
	static final int FIELD_WIDTH = 64;
	static final int FIELD_HEIGHT = 48;
	static final int GAP = 2;
	static final int ABORT_MARK = 14;

	private static final Font FONT_KIND = new Font(Font.SANS_SERIF, Font.BOLD, 12);

	private AnimalModel.Snapshot snapshot;
	private long nowMillis;
	private int selectedObject = VisualModel.NO_OBJECT;
	private IntConsumer selectionListener = objID -> { };

	AnimalGridPanel() {
		setBackground(Color.WHITE);
		// switches the tool tips on, the text comes from getToolTipText(MouseEvent)
		setToolTipText("");
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent event) {
				if (snapshot == null) return;
				int objID = objIdAt(snapshot, event.getX(), event.getY());
				if (objID != VisualModel.NO_OBJECT) selectionListener.accept(objID);
			}
		});
	}

	void setSelectionListener(IntConsumer selectionListener) {
		this.selectionListener = selectionListener;
	}

	void setSelectedObject(int objID) {
		selectedObject = objID;
		repaint();
	}

	void setState(AnimalModel.Snapshot snapshot, long nowMillis) {
		Dimension before = getPreferredSize();
		this.snapshot = snapshot;
		this.nowMillis = nowMillis;
		// more kinds or animals: the scroll pane has to learn the new size
		if (!before.equals(getPreferredSize())) revalidate();
		repaint();
	}

	@Override
	public Dimension getPreferredSize() {
		return snapshot == null ? new Dimension(0, 0) : sizeFor(snapshot);
	}

	static Dimension sizeFor(AnimalModel.Snapshot snapshot) {
		int columns = 0;
		List<String> kinds = snapshot.kinds();
		for (String kind : kinds) {
			columns = Math.max(columns, snapshot.ofKind(kind).size());
		}
		return new Dimension(LABEL_WIDTH + columns * (FIELD_WIDTH + GAP), kinds.size() * (FIELD_HEIGHT + GAP));
	}

	@Override
	protected void paintComponent(Graphics graphics) {
		super.paintComponent(graphics);
		if (snapshot == null) return;

		Graphics2D g = (Graphics2D) graphics;
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		List<String> kinds = snapshot.kinds();
		for (int row = 0; row < kinds.size(); row++) {
			int y = row * (FIELD_HEIGHT + GAP);
			g.setColor(Color.BLACK);
			g.setFont(FONT_KIND);
			FontMetrics metrics = g.getFontMetrics();
			g.drawString(kinds.get(row), 4, y + (FIELD_HEIGHT + metrics.getAscent()) / 2);

			List<AnimalModel.AnimalState> animals = snapshot.ofKind(kinds.get(row));
			for (int column = 0; column < animals.size(); column++) {
				AnimalModel.AnimalState animal = animals.get(column);
				int x = LABEL_WIDTH + column * (FIELD_WIDTH + GAP);
				ActionFieldPainter.paint(g, Integer.toString(animal.objID), animal.action, animal.objID == selectedObject,
						nowMillis, x, y, FIELD_WIDTH, FIELD_HEIGHT);
				if (showsAbortMark(animal, nowMillis)) paintAbortMark(g, animal, x, y);
			}
		}
	}

	private void paintAbortMark(Graphics2D g, AnimalModel.AnimalState animal, int x, int y) {
		g.setColor(abortMarkColor(animal, nowMillis));
		int right = x + FIELD_WIDTH;
		int bottom = y + FIELD_HEIGHT;
		g.fillPolygon(new int[] { right, right, right - ABORT_MARK }, new int[] { bottom - ABORT_MARK, bottom, bottom }, 3);
	}

	/** The last action ended by an abort and the field still shows it. */
	static boolean showsAbortMark(AnimalModel.AnimalState animal, long nowMillis) {
		return animal.aborted && !animal.action.acting && ActionGridPanel.isVisible(animal.action, nowMillis);
	}

	static Color abortMarkColor(AnimalModel.AnimalState animal, long nowMillis) {
		return ActionGridPanel.readableTextOn(ActionGridPanel.fillColor(animal.action, nowMillis));
	}

	/**
	 * @return the animal under the point, NO_OBJECT on a label, a gap or an empty place
	 */
	static int objIdAt(AnimalModel.Snapshot snapshot, int x, int y) {
		if (x < LABEL_WIDTH || y < 0) return VisualModel.NO_OBJECT;

		int row = y / (FIELD_HEIGHT + GAP);
		int column = (x - LABEL_WIDTH) / (FIELD_WIDTH + GAP);
		boolean inGap = y % (FIELD_HEIGHT + GAP) >= FIELD_HEIGHT || (x - LABEL_WIDTH) % (FIELD_WIDTH + GAP) >= FIELD_WIDTH;
		List<String> kinds = snapshot.kinds();
		if (inGap || row >= kinds.size()) return VisualModel.NO_OBJECT;

		List<AnimalModel.AnimalState> animals = snapshot.ofKind(kinds.get(row));
		return column < animals.size() ? animals.get(column).objID : VisualModel.NO_OBJECT;
	}

	@Override
	public String getToolTipText(MouseEvent event) {
		if (snapshot == null) return null;

		int objID = objIdAt(snapshot, event.getX(), event.getY());
		if (objID == VisualModel.NO_OBJECT) return null;
		return describe(snapshot.get(objID), nowMillis);
	}

	static String describe(AnimalModel.AnimalState animal, long nowMillis) {
		String text = animal.kind + " " + ActionGridPanel.describe(animal.objID, animal.action, nowMillis);
		// an aborted action is done, the human grid calls it ended
		if (animal.aborted && !animal.action.acting && text.endsWith(", beendet")) {
			text = text.substring(0, text.length() - ", beendet".length()) + ", abgebrochen";
		}
		return text;
	}
}
