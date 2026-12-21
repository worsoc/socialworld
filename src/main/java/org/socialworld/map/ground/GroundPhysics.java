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
package org.socialworld.map.ground;

import org.socialworld.attributes.GroundMaterial;

/**
 * How the ground acts on movement (ground concept H3 to H6, section 10.7, 2026-12-03): the speed factor m and the
 * friction μ per material, the slope factor after Tobler and which steps are blocked. Only the numbers and pure
 * functions; the PositionCalculator applies them. GroundMaterial itself stays the meaning of the material (F4).
 * <p>
 * The values per material are placeholders. A material is given as its GTE id, as {@link GroundCell#materialAt}
 * returns it; {@link GroundCell#NO_MATERIAL} and unknown ids are "no ground".
 */
public final class GroundPhysics {

	/** gravity in mm/s² */
	public static final double G_EARTH = 9810.0;

	/** steeper than 45° (rise of more than 1 m per m, up or down) cannot be walked */
	public static final double MAX_PASSABLE_RISE = 1.0;

	/** walking out of the water (E11) */
	public static final double WADING_SPEED_FACTOR = 0.3;

	/** Tobler's hiking function: v = 6 × e^(-3.5 × |rise + 0.05|) km/h */
	static final double TOBLER_STEEPNESS = 3.5;
	static final double TOBLER_BEST_RISE = -0.05;
	private static final double TOBLER_FLAT = Math.exp(-TOBLER_STEEPNESS * Math.abs(TOBLER_BEST_RISE));

	private GroundPhysics() {
	}

	/** @return the material of the GTE id, null for no ground or an unknown id (no water fallback) */
	static GroundMaterial materialOf(int gteId) {
		for (GroundMaterial material : GroundMaterial.values()) {
			if (material.getGteId() == gteId) return material;
		}
		return null;
	}

	/** @return true for water and salt water */
	public static boolean isWater(int material) {
		GroundMaterial ground = materialOf(material);
		return ground == GroundMaterial.water || ground == GroundMaterial.saltwater;
	}

	/**
	 * The share of the own (active) speed the ground allows (H4). Without ground 1.
	 */
	public static double speedFactor(int material) {
		GroundMaterial ground = materialOf(material);
		if (ground == null) return 1.0;
		switch (ground) {
		case grass:
			return 1.0;
		case moss:
		case foliage:
			return 0.95;
		case rock:
			return 0.9;
		case crushedrock:
			return 0.85;
		case ash:
			return 0.8;
		case stones:
			return 0.75;
		case sand:
		case brushwood:
			return 0.7;
		case snow:
		case ice:
			return 0.6;
		case mud:
			return 0.5;
		case water:
		case saltwater:
			return WADING_SPEED_FACTOR;
		default:
			return 1.0;
		}
	}

	/**
	 * The friction μ of the material (H3, H6): it slows the passive velocity by μ × g × cos θ per second and decides
	 * from which inclination (atan μ) something slides.
	 *
	 * @return NaN without ground: then the old damping applies (Q6)
	 */
	public static double friction(int material) {
		GroundMaterial ground = materialOf(material);
		if (ground == null) return Double.NaN;
		switch (ground) {
		case rock:
			return 0.7;
		case grass:
		case crushedrock:
		case stones:
		case sand:
		case brushwood:
			return 0.6;
		case moss:
		case foliage:
		case ash:
		case water:
		case saltwater:
			return 0.5;
		case snow:
		case mud:
			return 0.3;
		case ice:
			return 0.1;
		default:
			return 0.6;
		}
	}

	/**
	 * The share of the own speed at this rise in the walking direction (H5): Tobler's hiking function, scaled so that
	 * flat ground gives 1. Slightly downhill (-5 %) is fastest (1.19), uphill and steep downhill are slower.
	 *
	 * @param rise meters up per meter in the walking direction, negative downhill; NaN counts as flat
	 */
	public static double slopeFactor(double rise) {
		if (Double.isNaN(rise)) return 1.0;
		return Math.exp(-TOBLER_STEEPNESS * Math.abs(rise - TOBLER_BEST_RISE)) / TOBLER_FLAT;
	}

	/**
	 * The rise in a horizontal direction.
	 *
	 * @param gradient rise to the east [0] and to the north [1] as {@link GroundCell#gradientAt} gives it, null for
	 *                 no ground
	 * @param directionX direction to the east (any length)
	 * @param directionY direction to the north (any length)
	 * @return meters up per meter in that direction; 0 without gradient or without direction
	 */
	public static double riseAlong(double[] gradient, double directionX, double directionY) {
		if (gradient == null) return 0;
		double length = Math.hypot(directionX, directionY);
		if (length == 0) return 0;
		return (gradient[0] * directionX + gradient[1] * directionY) / length;
	}

	/**
	 * Whether a step may be taken (F2, F5, E11): not steeper than 45° in the walking direction, and not from land into
	 * the water. Who already stands in the water may walk on (out of it).
	 *
	 * @param fromMaterial material at the start of the step
	 * @param toMaterial   material at the target of the step
	 * @param rise         rise in the walking direction
	 */
	public static boolean isPassable(int fromMaterial, int toMaterial, double rise) {
		return isPassable(fromMaterial, toMaterial, rise, false);
	}

	/**
	 * Whether a step may be taken, also by a swimmer (animal plan A3b, 2026-12-21): who swims may go from land into the
	 * water as well. Not steeper than 45° holds for everybody.
	 *
	 * @param swimming the own move of the object is a swim (mode swim)
	 */
	public static boolean isPassable(int fromMaterial, int toMaterial, double rise, boolean swimming) {
		if (Math.abs(rise) > MAX_PASSABLE_RISE) return false;
		return swimming || !isWater(toMaterial) || isWater(fromMaterial);
	}
}
