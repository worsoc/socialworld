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

import java.util.Locale;

/**
 * The ground of the simulation (ground concept H1, 2026-12-01): one cell of a GTE map, or none. Without a cell, and
 * outside the cell, there is no ground (Q3, Q6): no material, no height, no slope. Then everything behaves as without
 * a ground. Nothing changes after it is built, so all threads may read it.
 */
public final class WorldGround {

	private static final WorldGround NONE = new WorldGround(null);

	/** null for no ground */
	private final GroundCell cell;

	private WorldGround(GroundCell cell) {
		this.cell = cell;
	}

	/** no ground at all */
	public static WorldGround none() {
		return NONE;
	}

	/** the ground of one cell, no ground if it is null */
	public static WorldGround of(GroundCell cell) {
		return cell == null ? NONE : new WorldGround(cell);
	}

	public boolean hasGround() {
		return cell != null;
	}

	/** @return the cell, null without ground */
	public GroundCell getCell() {
		return cell;
	}

	/** @return the GTE id of the ground material, {@link GroundCell#NO_MATERIAL} where there is no ground */
	public int materialAt(double xInMillimeters, double yInMillimeters) {
		return cell == null ? GroundCell.NO_MATERIAL : cell.materialAt(xInMillimeters, yInMillimeters);
	}

	/** @return the height in meters, NaN where there is no ground or no height */
	public double heightAt(double xInMillimeters, double yInMillimeters) {
		return cell == null ? Double.NaN : cell.heightAt(xInMillimeters, yInMillimeters);
	}

	/** @return the rise in meters per meter to the east [0] and to the north [1], null where there is no height */
	public double[] gradientAt(double xInMillimeters, double yInMillimeters) {
		return cell == null ? null : cell.gradientAt(xInMillimeters, yInMillimeters);
	}

	/** @return the inclination in degrees, NaN where there is no height */
	public double inclinationAt(double xInMillimeters, double yInMillimeters) {
		return cell == null ? Double.NaN : cell.inclinationAt(xInMillimeters, yInMillimeters);
	}

	/**
	 * The height of the ground as the z of a position (ground concept H2, Z1): in millimeters, rounded, as the
	 * positions of the simulation count.
	 *
	 * @return the z in millimeters, NaN where there is no ground or no height
	 */
	public double groundZ(double xInMillimeters, double yInMillimeters) {
		double height = heightAt(xInMillimeters, yInMillimeters);
		return Double.isNaN(height) ? Double.NaN : Math.round(height * 1000);
	}

	/** @return the fingerprint of the cell (64 hex digits) for sw_world, null without ground (ground concept H1c) */
	public String fingerprint() {
		return cell == null ? null : cell.getFingerprint();
	}

	/**
	 * Compares the ground of a saved world with the ground loaded now (ground concept H1d, Q2, E5). Only a notice:
	 * the world is loaded anyway.
	 *
	 * @param savedFingerprint the fingerprint in sw_world, null if the world was saved without ground
	 * @param nowFingerprint the fingerprint of the ground loaded now, null without ground
	 * @return null if both are the same (or both without ground), otherwise one line for the console and the ACT log
	 */
	public static String noticeOnLoad(String savedFingerprint, String nowFingerprint) {
		if (savedFingerprint == null && nowFingerprint == null) return null;
		if (savedFingerprint != null && savedFingerprint.equals(nowFingerprint)) return null;

		String hint = " Die Welt wird trotzdem geladen; mit dem nächsten Speichern gilt der Boden von jetzt,"
				+ " eine neue Welt gibt es mit \"Welt verwerfen\" im DCT.";
		if (savedFingerprint == null) {
			return "Boden: die gespeicherte Welt wurde ohne Boden gespeichert, jetzt ist einer geladen (" + shortOf(nowFingerprint)
					+ ")." + hint;
		}
		if (nowFingerprint == null) {
			return "Boden: die gespeicherte Welt wurde auf einem Boden gespeichert (" + shortOf(savedFingerprint)
					+ "), jetzt ist keiner geladen." + hint;
		}
		return "Boden: anders als beim Speichern (gespeichert " + shortOf(savedFingerprint) + ", jetzt "
				+ shortOf(nowFingerprint) + "): andere Karte, andere Zelle oder die Zelle wurde geändert." + hint;
	}

	/** the first 12 hex digits, enough to tell two grounds apart in a line */
	static String shortOf(String fingerprint) {
		return fingerprint.length() <= 12 ? fingerprint : fingerprint.substring(0, 12) + "…";
	}

	/** one line for the console or a log */
	public String describe() {
		if (cell == null) return "Boden: keiner";
		return String.format(Locale.GERMANY, "Boden: Zelle [%d,%d] von %d × %d, %s; sie reicht von -%.1f m bis +%.1f m",
				cell.getCellX(), cell.getCellY(), cell.getMapWidthInCells(), cell.getMapHeightInCells(),
				cell.hasHeights() ? "mit Höhen" : "ohne Höhen", GroundCell.METERS_PER_CELL / 2.0,
				GroundCell.METERS_PER_CELL / 2.0);
	}
}
