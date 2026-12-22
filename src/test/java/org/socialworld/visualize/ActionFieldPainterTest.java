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

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;

/**
 * The painter of a field (animal plan B4c). That the human grid looked the same before and after the painter
 * was taken out of ActionGridPanel was checked once pixel by pixel (2026-12-22, 0 differing pixels).
 */
public class ActionFieldPainterTest {

	private static final int WIDTH = 1000;
	private static final int HEIGHT = 700;
	// the field of object 1 in a grid of WIDTH x HEIGHT, without the gap
	private static final int FIELD_WIDTH = WIDTH / ActionGridPanel.COLUMNS - 2;
	private static final int FIELD_HEIGHT = HEIGHT / (VisualModel.OBJECT_COUNT / ActionGridPanel.COLUMNS) - 2;

	private final VisualModel model = new VisualModel();

	private BufferedImage paintField(VisualModel.ObjectState state, boolean selected, long nowMillis) {
		BufferedImage image = new BufferedImage(FIELD_WIDTH, FIELD_HEIGHT, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		ActionFieldPainter.paint(g, "1", state, selected, nowMillis, 0, 0, FIELD_WIDTH, FIELD_HEIGHT);
		g.dispose();
		return image;
	}

	@Test
	void theFieldOfTheHumanGrid_isPaintedByThePainter() {
		model.startAction(1, new Object(), ActionType.move, ActionMode.walk, 62f, 10000, 4000, 120, 0);
		model.stopAction(1, false, 1000);

		ActionGridPanel grid = new ActionGridPanel();
		grid.setSize(WIDTH, HEIGHT);
		grid.setState(model.snapshot(), 2000);
		grid.setSelectedObject(1);
		BufferedImage whole = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = whole.createGraphics();
		grid.paint(g);
		g.dispose();

		BufferedImage field = paintField(model.snapshot().get(1), true, 2000);
		for (int y = 0; y < FIELD_HEIGHT; y++) {
			for (int x = 0; x < FIELD_WIDTH; x++) {
				assertThat(whole.getRGB(x, y)).as("pixel %d,%d", x, y).isEqualTo(field.getRGB(x, y));
			}
		}
	}

	@Test
	void anInterruptedField_hasARedBorder_aFinishedOneNot() {
		model.startAction(1, new Object(), ActionType.move, ActionMode.walk, 62f, 10000, 4000, 120, 0);
		model.stopAction(1, false, 1000);
		model.startAction(2, new Object(), ActionType.move, ActionMode.walk, 62f, 10000, 4000, 120, 0);
		model.stopAction(2, true, 1000);

		assertThat(paintField(model.snapshot().get(1), false, 1000).getRGB(2, FIELD_HEIGHT / 2))
				.isEqualTo(SimColorConstants.COLOR_RED.getRGB());
		assertThat(paintField(model.snapshot().get(2), false, 1000).getRGB(2, FIELD_HEIGHT / 2))
				.isEqualTo(ActionFamily.MOVEMENT.getColor().getRGB());
	}

	@Test
	void aSelectedField_hasABlackAndWhiteBorder_anIdleOneIsGray() {
		VisualModel.ObjectState idle = model.snapshot().get(1);

		BufferedImage selected = paintField(idle, true, 0);
		assertThat(selected.getRGB(1, FIELD_HEIGHT / 2)).isEqualTo(Color.BLACK.getRGB());
		assertThat(selected.getRGB(2, FIELD_HEIGHT / 2)).isEqualTo(Color.WHITE.getRGB());

		BufferedImage notSelected = paintField(idle, false, 0);
		assertThat(notSelected.getRGB(1, FIELD_HEIGHT / 2)).isEqualTo(ActionGridPanel.COLOR_IDLE.getRGB());
	}
}
