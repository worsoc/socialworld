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
package org.socialworld.knowledge;

import java.util.ArrayList;
import java.util.List;

import org.socialworld.calculation.geometry.Vector;

/**
 * Where an animal once found food itself (concept food for the animals 3.3a, T-7, 2026-12-28): at most three places, held
 * by StateAnimal beside the images of the materials. It works like an instinct, not like sure knowledge: every place is
 * wrong by up to 15 m, it fades, and an animal that comes back and searches there in vain trusts it only half as much.
 * Who never found anything remembers nothing. It gives a search its direction and is no place for a journey (PathFinder).
 * The object never changes; what changes the memory gives a new one.
 */
public final class FoodPlaces {

	public static final FoodPlaces NONE = new FoodPlaces(List.of());

	static final int MOST = 3;
	/** in mm: so far a place is remembered wrongly at most, and so near an animal counts as being there */
	static final double VAGUE = 15000;
	/** after this time a memory is half as strong */
	static final long HALF_LIFE_MS = 24L * 60 * 60 * 1000;
	/** weaker than this it is forgotten */
	static final double FORGOTTEN = 0.1;
	/** a memory of full strength draws so many of all searches */
	static final double FOLLOWED = 0.5;
	/** the direction is wrong by up to this angle to both sides */
	static final double BLUR = Math.toRadians(45);

	/** @param left whether the animal has searched somewhere else since it was here */
	private record Place(double x, double y, double strength, long since, boolean left) {

		double strengthAt(long now) {
			return this.strength * Math.pow(0.5, Math.max(0, now - this.since) / (double) HALF_LIFE_MS);
		}

		boolean isNear(double hereX, double hereY) {
			return Math.hypot(this.x - hereX, this.y - hereY) <= VAGUE;
		}
	}

	private final List<Place> places;

	private FoodPlaces(List<Place> places) {
		this.places = places;
	}

	/**
	 * Food was found here. A place near it is refreshed, else it is a new one; the weakest of more than three is forgotten.
	 *
	 * @param x, y          where, in mm
	 * @param chanceAngle   0 (inclusive) to 1 (exclusive), with chanceDistance it gives the error of a new place
	 */
	public FoodPlaces foundAt(double x, double y, long now, double chanceAngle, double chanceDistance) {
		List<Place> after = new ArrayList<>();
		Place known = null;
		for (Place place : this.places) {
			if (known == null && place.isNear(x, y)) known = place;
			else after.add(place);
		}
		if (known != null) after.add(new Place(known.x, known.y, 1, now, false));
		else {
			double angle = 2 * Math.PI * chanceAngle;
			double error = VAGUE * chanceDistance;
			after.add(new Place(x + error * Math.cos(angle), y + error * Math.sin(angle), 1, now, false));
		}
		if (after.size() > MOST) after.remove(weakest(after, now));
		return new FoodPlaces(List.copyOf(after));
	}

	/**
	 * A search begins here, so there is no food in sight. The memory of a place near here is only half as strong, but once
	 * per visit: who still searches where it has just eaten, or goes on searching there, loses nothing more (run of
	 * 2026-12-28: halved at every search, a place was forgotten before the animal had left it, and nobody ever came back).
	 */
	public FoodPlaces searchedAt(double x, double y, long now) {
		if (this.places.isEmpty()) return this;
		List<Place> after = new ArrayList<>();
		for (Place place : this.places) {
			boolean near = place.isNear(x, y);
			double strength = place.strengthAt(now) * (near && place.left ? 0.5 : 1);
			if (strength >= FORGOTTEN) after.add(new Place(place.x, place.y, strength, now, !near));
		}
		return new FoodPlaces(List.copyOf(after));
	}

	/**
	 * Where a search from here is drawn to: to the strongest place that is not here, the more often the stronger it is.
	 *
	 * @param chance      0 (inclusive) to 1 (exclusive), whether the memory is followed
	 * @param chanceBlur  0 (inclusive) to 1 (exclusive), gives the error of the direction
	 * @return the horizontal direction with the length 1, null if no memory draws the animal
	 */
	public Vector directionFrom(double x, double y, long now, double chance, double chanceBlur) {
		Place strongest = null;
		for (Place place : this.places) {
			if (place.isNear(x, y)) continue;
			if (strongest == null || place.strengthAt(now) > strongest.strengthAt(now)) strongest = place;
		}
		if (strongest == null) return null;
		double strength = strongest.strengthAt(now);
		if (strength < FORGOTTEN || chance >= FOLLOWED * strength) return null;
		double angle = Math.atan2(strongest.y - y, strongest.x - x) + (2 * chanceBlur - 1) * BLUR;
		return new Vector((float) Math.cos(angle), (float) Math.sin(angle), 0);
	}

	public int size() {
		return this.places.size();
	}

	private static Place weakest(List<Place> places, long now) {
		Place weakest = places.get(0);
		for (Place place : places) {
			if (place.strengthAt(now) < weakest.strengthAt(now)) weakest = place;
		}
		return weakest;
	}
}
