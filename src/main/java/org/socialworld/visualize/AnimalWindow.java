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

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.util.function.IntConsumer;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;

/**
 * The animal window (animal plan B4d): a window of the main window (owned, not modal), so it opens with it, is
 * minimized with it and closes with it (user 2026-12-22, Q1). It only shows: header, one grid row per kind,
 * the selected animal. The main window refreshes it with its own timer, on the event dispatch thread.
 */
class AnimalWindow {

	static final int WIDTH = 470;
	static final int HEIGHT = 480;

	private final JDialog dialog;
	private final JLabel labelHeader = new JLabel(" ");
	private final AnimalGridPanel grid = new AnimalGridPanel();
	private final AnimalDetailPanel detail = new AnimalDetailPanel();
	private int selectedObject = VisualModel.NO_OBJECT;
	private IntConsumer selectionListener = objID -> { };

	AnimalWindow(JFrame owner) {
		dialog = new JDialog(owner, "Tiere", Dialog.ModalityType.MODELESS);
		// no button brings it back, so it is only hidden; it goes when the main window goes
		dialog.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
		dialog.setContentPane(createContent());
		dialog.setBounds(boundsBeside(owner.getBounds(), owner.getGraphicsConfiguration().getBounds()));
		grid.setSelectionListener(this::select);
	}

	private JPanel createContent() {
		labelHeader.setFont(labelHeader.getFont().deriveFont(Font.BOLD, 13f));
		labelHeader.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

		JScrollPane scroll = new JScrollPane(grid);
		scroll.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
		scroll.getViewport().setBackground(grid.getBackground());
		detail.setPreferredSize(new Dimension(0, AnimalDetailPanel.PREFERRED_HEIGHT));
		detail.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ActionGridPanel.COLOR_IDLE));

		JPanel content = new JPanel(new BorderLayout());
		content.add(labelHeader, BorderLayout.NORTH);
		content.add(scroll, BorderLayout.CENTER);
		content.add(detail, BorderLayout.SOUTH);
		return content;
	}

	void show() {
		dialog.setVisible(true);
	}

	/** Called by a click on an animal; B4e lets the main window know too. */
	void setSelectionListener(IntConsumer selectionListener) {
		this.selectionListener = selectionListener;
	}

	private void select(int objID) {
		selectedObject = objID;
		grid.setSelectedObject(objID);
		selectionListener.accept(objID);
	}

	void refresh(AnimalModel.Snapshot snapshot, long nowMillis) {
		labelHeader.setText(headerText(snapshot));
		grid.setState(snapshot, nowMillis);
		detail.setState(snapshot, nowMillis, selectedObject);
	}

	static String headerText(AnimalModel.Snapshot snapshot) {
		return snapshot.count() + " Tiere \u00B7 " + snapshot.kinds().size() + " Arten \u00B7 aktiv " + snapshot.countActing()
				+ " \u00B7 Abbr\u00FCche letzte Minute: " + snapshot.abortsInLastMinute;
	}

	/**
	 * Right beside the main window, as high as it allows; if the screen is too narrow, at the right edge of the
	 * screen, over the main window.
	 */
	static Rectangle boundsBeside(Rectangle owner, Rectangle screen) {
		int x = Math.min(owner.x + owner.width, screen.x + screen.width - WIDTH);
		int height = Math.min(HEIGHT, screen.y + screen.height - owner.y);
		return new Rectangle(Math.max(screen.x, x), owner.y, WIDTH, height);
	}
}
