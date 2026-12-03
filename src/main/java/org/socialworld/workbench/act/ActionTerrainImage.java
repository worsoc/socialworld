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
package org.socialworld.workbench.act;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Draws the ground of an ActionTerrain for the part of the map that is seen: the material as colour, darker
 * or lighter by the slope (lit from the north west). Each pixel shows the ground at its middle.
 */
final class ActionTerrainImage {

	static final Color COLOR_NO_GROUND = new Color(225, 225, 225);

	private ActionTerrainImage() {
	}

	/** @param visible the part seen, in pixels of the map panel */
	static BufferedImage render(ActionTerrain terrain, ActionMapScale scale, Rectangle visible) {
		BufferedImage image = new BufferedImage(Math.max(1, visible.width), Math.max(1, visible.height),
				BufferedImage.TYPE_INT_RGB);
		double millimetersPerPixel = 1 / scale.getScale();
		// the middle of the first pixel
		double left = scale.toWorldX(visible.x) + millimetersPerPixel / 2;
		double top = scale.toWorldY(visible.y) - millimetersPerPixel / 2;

		for (int py = 0; py < visible.height; py++) {
			double y = top - py * millimetersPerPixel;
			for (int px = 0; px < visible.width; px++) {
				double x = left + px * millimetersPerPixel;
				int material = terrain.materialAt(x, y);
				if (material == ActionTerrain.NO_MATERIAL) {
					image.setRGB(px, py, COLOR_NO_GROUND.getRGB());
					continue;
				}
				Color color = ActionTerrain.colorOf(material);
				double shade = terrain.shadeAt(x, y);
				image.setRGB(px, py, (shaded(color.getRed(), shade) << 16) | (shaded(color.getGreen(), shade) << 8)
						| shaded(color.getBlue(), shade));
			}
		}
		return image;
	}

	private static int shaded(int channel, double shade) {
		return (int) Math.max(0, Math.min(255, Math.round(channel * shade)));
	}
}
