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
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.socialworld.attributes.GroundMaterial;
import org.socialworld.map.ground.GroundCell;
import org.socialworld.map.ground.GroundPhysics;
import org.socialworld.map.ground.WorldGround;
import org.socialworld.tools.glblTerrainEditor.GTERenderColorPalette;

/**
 * The ground under the map of the ACT: what the map shows of it (shading, colour, name of the material) and the check
 * of the humans on the cell. The ground itself, material and height at a position, is the simulation's
 * {@link WorldGround} with its {@link GroundCell} (ground concept H1a, 2026-12-01: taken out of this class).
 */
final class ActionTerrain {

	static final int METERS_PER_CELL = GroundCell.METERS_PER_CELL;

	/** for a position without ground (outside the cell) */
	static final int NO_MATERIAL = GroundCell.NO_MATERIAL;

	/** the shading makes the slopes this many times steeper than they are, so that gentle ones can be seen too */
	static final double SHADE_EXAGGERATION = 4;

	private final WorldGround ground;

	/** @param ground the simulation's ground, with a cell */
	ActionTerrain(WorldGround ground) {
		this.ground = ground;
	}

	// ---------------------------------------------------------------- ground (from the simulation's ground)

	int materialAt(double xInMillimeters, double yInMillimeters) {
		return ground.materialAt(xInMillimeters, yInMillimeters);
	}

	double heightAt(double xInMillimeters, double yInMillimeters) {
		return ground.heightAt(xInMillimeters, yInMillimeters);
	}

	double inclinationAt(double xInMillimeters, double yInMillimeters) {
		return ground.inclinationAt(xInMillimeters, yInMillimeters);
	}

	/**
	 * Brightness of the ground lit from the north west, 1 for flat ground (and without heights), darker on slopes
	 * facing away from the light, lighter on slopes facing it. The slopes are exaggerated (see
	 * {@link #SHADE_EXAGGERATION}); the inclination itself is not.
	 */
	double shadeAt(double xInMillimeters, double yInMillimeters) {
		double[] gradient = ground.gradientAt(xInMillimeters, yInMillimeters);
		if (gradient == null) return 1;

		// normal of the surface (east, north, up) and the light from the north west, 45° above the horizon
		double nx = -gradient[0] * SHADE_EXAGGERATION;
		double ny = -gradient[1] * SHADE_EXAGGERATION;
		double length = Math.sqrt(nx * nx + ny * ny + 1);
		double lit = (nx * -0.5 + ny * 0.5 + 0.70710678) / length;
		return Math.max(0.45, Math.min(1.35, lit / 0.70710678));
	}

	// ---------------------------------------------------------------- relocation

	/**
	 * Ground concept H2c (Z4, E8, 2026-12-01): a human moved by dragging is set on the ground at its new place,
	 * otherwise it would hover there, because standing still it gets no step that sets its z.
	 *
	 * @param oldZ the z before, in millimeters
	 * @return how much z has to change, in millimeters; 0 where there is no ground (Q6) or no height
	 */
	static int zOffsetToGround(WorldGround ground, Point target, int oldZ) {
		double z = ground.groundZ(target.x, target.y);
		return Double.isNaN(z) ? 0 : (int) z - oldZ;
	}

	// ---------------------------------------------------------------- check

	/** at most this many IDs of humans outside the cell are named */
	static final int NAMED_OUTSIDE = 10;

	/**
	 * Check when the window opens (2026-12-01): do the humans stand on the cell? Gives the area the humans take, in
	 * meters, and how many of them lie outside the cell (from -364.5 m to +364.5 m), naming the first of them.
	 *
	 * @param positions the humans by ID, in millimeters
	 * @return one line for the log
	 */
	String describeHumans(Map<Integer, Point> positions) {
		if (positions.isEmpty()) return "Prüfung Gelände: keine Menschen gefunden";

		int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
		List<Integer> outside = new ArrayList<Integer>();
		for (Map.Entry<Integer, Point> entry : new TreeMap<Integer, Point>(positions).entrySet()) {
			Point p = entry.getValue();
			minX = Math.min(minX, p.x);
			maxX = Math.max(maxX, p.x);
			minY = Math.min(minY, p.y);
			maxY = Math.max(maxY, p.y);
			if (materialAt(p.x, p.y) == NO_MATERIAL) outside.add(entry.getKey());
		}

		StringBuilder line = new StringBuilder(String.format(Locale.GERMANY,
				"Prüfung Gelände: %d Menschen, x von %.1f m bis %.1f m, y von %.1f m bis %.1f m; die Zelle reicht von"
						+ " -%.1f m bis +%.1f m; %d auf der Zelle, %d außerhalb",
				positions.size(), minX / 1000.0, maxX / 1000.0, minY / 1000.0, maxY / 1000.0, METERS_PER_CELL / 2.0,
				METERS_PER_CELL / 2.0, positions.size() - outside.size(), outside.size()));
		if (!outside.isEmpty()) {
			line.append(" (").append(outside.subList(0, Math.min(NAMED_OUTSIDE, outside.size())).toString()
					.replace("[", "").replace("]", ""));
			if (outside.size() > NAMED_OUTSIDE) line.append(", …");
			line.append(")");
		}
		return line.toString();
	}

	// ---------------------------------------------------------------- display

	static Color colorOf(int material) {
		return GTERenderColorPalette.getTerrainColor(material);
	}

	static String nameOf(int material) {
		if (material == NO_MATERIAL) return "kein Gelände";
		GroundMaterial ground = GroundMaterial.fromGteId(material);
		return ground == null ? "Material " + material : ground.toString();
	}

	/**
	 * How the material acts on movement (ground concept H3d, E14): the speed factor m and the friction μ, for water
	 * that it cannot be entered from land on foot, only swimming (animal plan A3b). Empty without ground.
	 */
	static String physicsOf(int material) {
		double mu = GroundPhysics.friction(material);
		if (Double.isNaN(mu)) return "";
		String speed = String.format(Locale.GERMANY, "Tempo ×%.2f, μ %.2f", GroundPhysics.speedFactor(material), mu);
		return GroundPhysics.isWater(material) ? "zu Fuß nicht betretbar, schwimmend ja; hinaus " + speed : speed;
	}

	int getMapWidthInCells() { return ground.getCell().getMapWidthInCells(); }
	int getMapHeightInCells() { return ground.getCell().getMapHeightInCells(); }
	int getCellX() { return ground.getCell().getCellX(); }
	int getCellY() { return ground.getCell().getCellY(); }
	boolean hasHeights() { return ground.getCell().hasHeights(); }
}
