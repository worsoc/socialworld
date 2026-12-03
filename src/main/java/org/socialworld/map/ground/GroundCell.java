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

import java.awt.Point;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.socialworld.tools.glblTerrainEditor.GlobalTerrainImporter;
import org.socialworld.tools.glblTerrainEditor.MacroMap;
import org.socialworld.tools.glblTerrainEditor.MacroMapCell;
import org.socialworld.tools.mct.LTileRaster;

/**
 * The ground of one macro cell of a GTE map (.map file): material and height at a position of the simulation
 * (ground concept H1a, 2026-12-01; taken out of the ACT's ActionTerrain). Nothing changes after it is built, so all
 * threads may read it.
 *
 * <p><b>Transformation.</b> The positions of the simulation are in millimeters, x to the east, y to the north, with
 * the origin in the middle. The GTE map begins at the upper left (north west) with cell [0,0], x to the east, y to
 * the south, in meters. The origin of the simulation lies in the middle of the chosen cell [cellX, cellY]:
 * <pre>
 *   gteX = (cellX + 0.5) * 729 + x / 1000
 *   gteY = (cellY + 0.5) * 729 - y / 1000
 * </pre>
 * A macro cell has 81 × 81 meso fields of 9 m, i.e. 729 m; the simulation sees it from -364.5 m to +364.5 m.
 * Its height raster (from the MCT) has 9 × 9 tiles of 81 m; one height step is 1 m.</p>
 *
 * <p><b>Memory.</b> A whole 32 × 32 map takes several hundred megabytes in the GTE's own form while it is read.
 * Only the chosen cell is kept (one byte of material per square meter plus its height raster, about 0.5 MB); the rest
 * is given back after loading.</p>
 *
 * <p>Reading the file is the only place where the simulation depends on the tools (GTE importer, MCT raster;
 * decision E1).</p>
 */
public final class GroundCell {

	public static final int METERS_PER_CELL = MacroMapCell.MESO_GRID_SIZE * 9;  // 729
	public static final int METERS_PER_TILE = METERS_PER_CELL / 9;             // 81

	/** for a position without ground (outside the cell, or no ground at all) */
	public static final int NO_MATERIAL = -1;

	private static final byte INHERIT_FROM_MESO = 99;
	/** for the slope: half the distance between the two heights of a difference, in meters */
	private static final double SLOPE_STEP = 0.25;

	private final int mapWidthInCells;
	private final int mapHeightInCells;
	private final int cellX;
	private final int cellY;

	/** the material of every square meter of the cell, [row * 729 + column], GTE ids */
	private final byte[] materials = new byte[METERS_PER_CELL * METERS_PER_CELL];
	private final LTileRaster raster;
	private final int rasterOffset;
	/** SHA-256 of material, raster and offset as 64 hex digits (ground concept H1c, Q2) */
	private final String fingerprint;

	/** loads the map and keeps the given cell, the cell in the middle of the map if it is null */
	public static GroundCell load(File mapFile, Point cell) throws IOException {
		MacroMap map = GlobalTerrainImporter.importMap(mapFile);
		if (map == null) throw new IOException("keine GTE-Karte (DIMENSIONS fehlt): " + mapFile.getName());
		if (cell == null) return new GroundCell(map);
		if (cell.x < 0 || cell.y < 0 || cell.x >= map.getWidth() || cell.y >= map.getHeight()) {
			throw new IOException("Zelle [" + cell.x + "," + cell.y + "] liegt nicht in der Karte (" + map.getWidth()
					+ " × " + map.getHeight() + " Zellen)");
		}
		return new GroundCell(map, cell.x, cell.y);
	}

	/** the cell in the middle of the map, [16,16] for 32 × 32 */
	public GroundCell(MacroMap map) {
		this(map, map.getWidth() / 2, map.getHeight() / 2);
	}

	public GroundCell(MacroMap map, int cellX, int cellY) {
		this.mapWidthInCells = map.getWidth();
		this.mapHeightInCells = map.getHeight();
		this.cellX = cellX;
		this.cellY = cellY;

		MacroMapCell cell = map.getCell(cellX, cellY);
		for (int row = 0; row < METERS_PER_CELL; row++) {
			for (int column = 0; column < METERS_PER_CELL; column++) {
				byte delta = cell.getMikroTerrainDelta(column, row);
				int material = delta == INHERIT_FROM_MESO ? cell.getMesoTerrainId(column / 9, row / 9) : delta;
				materials[row * METERS_PER_CELL + column] = (byte) material;
			}
		}
		this.raster = cell.hasHeightRaster() ? cell.getHeightRaster() : null;
		this.rasterOffset = cell.hasHeightRaster() ? cell.getHeightRasterOffset() : 0;
		this.fingerprint = fingerprintOf(materials, raster, rasterOffset);
	}

	/**
	 * The fingerprint of the ground of a cell (ground concept H1c, Q2, E4): SHA-256 over the material of every square
	 * meter, the tokens of the height raster and its offset. The same cell of the same map gives the same
	 * fingerprint on every computer; another cell, or the cell changed in the GTE, gives another one. Neither the
	 * path of the file nor the number of the cell is part of it.
	 */
	static String fingerprintOf(byte[] materials, LTileRaster raster, int rasterOffset) {
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");
		}
		catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 is part of every Java runtime", e);
		}
		digest.update(materials);
		String heights = raster == null ? "|no raster" : "|raster " + String.join(",", raster.toTokens()) + "|offset " + rasterOffset;
		digest.update(heights.getBytes(StandardCharsets.UTF_8));

		StringBuilder hex = new StringBuilder(64);
		for (byte b : digest.digest()) hex.append(String.format("%02x", b));
		return hex.toString();
	}

	// ---------------------------------------------------------------- transformation

	/** east of the north west corner of the cell, in meters (0 to 729 inside it) */
	double toCellX(double xInMillimeters) {
		return METERS_PER_CELL / 2.0 + xInMillimeters / 1000;
	}

	/** south of the north west corner of the cell, in meters (0 to 729 inside it) */
	double toCellY(double yInMillimeters) {
		return METERS_PER_CELL / 2.0 - yInMillimeters / 1000;
	}

	/** east of the upper left corner of the whole GTE map, in meters */
	double toGteX(double xInMillimeters) {
		return cellX * METERS_PER_CELL + toCellX(xInMillimeters);
	}

	/** south of the upper left corner of the whole GTE map, in meters */
	double toGteY(double yInMillimeters) {
		return cellY * METERS_PER_CELL + toCellY(yInMillimeters);
	}

	private static boolean inside(double inCellX, double inCellY) {
		return inCellX >= 0 && inCellY >= 0 && inCellX < METERS_PER_CELL && inCellY < METERS_PER_CELL;
	}

	// ---------------------------------------------------------------- ground

	/** @return the GTE id of the ground material (see GroundMaterial), {@link #NO_MATERIAL} outside the cell */
	public int materialAt(double xInMillimeters, double yInMillimeters) {
		double inCellX = toCellX(xInMillimeters);
		double inCellY = toCellY(yInMillimeters);
		if (!inside(inCellX, inCellY)) return NO_MATERIAL;
		return materials[(int) inCellY * METERS_PER_CELL + (int) inCellX];
	}

	/** @return the height in meters, NaN outside the cell or if the cell has no height raster */
	public double heightAt(double xInMillimeters, double yInMillimeters) {
		return heightInCell(toCellX(xInMillimeters), toCellY(yInMillimeters));
	}

	private double heightInCell(double inCellX, double inCellY) {
		if (raster == null || !inside(inCellX, inCellY)) return Double.NaN;
		// heightAt expects tile widths from 0 to 9, x to the east, y to the south
		return raster.heightAt(inCellX / METERS_PER_TILE, inCellY / METERS_PER_TILE) + rasterOffset;
	}

	/**
	 * The rise of the ground in meters per meter, to the east [0] and to the north [1].
	 * @return null where there is no height
	 */
	public double[] gradientAt(double xInMillimeters, double yInMillimeters) {
		double inCellX = toCellX(xInMillimeters);
		double inCellY = toCellY(yInMillimeters);
		double west = heightInCell(inCellX - SLOPE_STEP, inCellY);
		double east = heightInCell(inCellX + SLOPE_STEP, inCellY);
		double north = heightInCell(inCellX, inCellY - SLOPE_STEP);
		double south = heightInCell(inCellX, inCellY + SLOPE_STEP);

		// at the edge of the cell there is no height beyond it: then the one-sided difference
		double here = heightInCell(inCellX, inCellY);
		if (Double.isNaN(here)) return null;
		double toEast = difference(west, here, east);
		double toNorth = difference(south, here, north);
		return new double[] {toEast, toNorth};
	}

	private static double difference(double before, double here, double after) {
		if (!Double.isNaN(before) && !Double.isNaN(after)) return (after - before) / (2 * SLOPE_STEP);
		if (!Double.isNaN(after)) return (after - here) / SLOPE_STEP;
		if (!Double.isNaN(before)) return (here - before) / SLOPE_STEP;
		return 0;
	}

	/** @return the inclination in degrees (0 = flat), NaN where there is no height */
	public double inclinationAt(double xInMillimeters, double yInMillimeters) {
		double[] gradient = gradientAt(xInMillimeters, yInMillimeters);
		if (gradient == null) return Double.NaN;
		return Math.toDegrees(Math.atan(Math.hypot(gradient[0], gradient[1])));
	}

	public int getMapWidthInCells() { return mapWidthInCells; }
	public int getMapHeightInCells() { return mapHeightInCells; }
	public int getCellX() { return cellX; }
	public int getCellY() { return cellY; }
	public boolean hasHeights() { return raster != null; }
	/** @return 64 hex digits, see {@link #fingerprintOf} */
	public String getFingerprint() { return fingerprint; }
}
