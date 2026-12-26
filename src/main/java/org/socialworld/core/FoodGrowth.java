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
package org.socialworld.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.Position;
import org.socialworld.datasource.createObjects.FoodGrowthCatalog;
import org.socialworld.objects.Animal;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.IFeeding;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;
import org.socialworld.objects.properties.IEatable;

/**
 * Food grows in the world while it runs (animal plan E3.3c, 2026-12-23): once a minute, per line of swcat_food_growth,
 * the free pieces of the class (carried by nobody, in no container) are read from the ObjectMaster, which counts
 * them since E3.4b (2026-12-25) instead of going through all items, and min(per minute, at most - free)
 * new ones are created by RuntimeCreation at start positions drawn as at the start. Growing is the same for all, so
 * it is code with numbers from a table, not a rule. One line per minute in the console:
 * {@code FOOD hh:mm: Apple +2 (77/150), Berries +0 (100/100), Herb +3 (41/200)} (free pieces after growing / at most).
 */
final class FoodGrowth {

	/** how far beside the animal the development aid lays the piece, in mm */
	static final int NEAR_ANIMAL_MM = 300;

	private static final AccessTokenCore token = AccessTokenCore.getValid();

	private long lastMinute = -1;
	private boolean problemsReported = false;
	// the kind of food of a class, learned from the first piece created (for the development aid)
	private final java.util.Map<String, FoodKind> kinds = new java.util.HashMap<>();

	/**
	 * @return how many pieces grow: per minute, but never more than lack to "at most"; none if there are enough
	 */
	static int toCreate(int perMinute, int maximum, int free) {
		return Math.max(0, Math.min(perMinute, maximum - free));
	}

	/**
	 * DEVELOPMENT AID until B10 (2026-12-26): an animal that eats the kind and does not move, drawn at random.
	 *
	 * @return the animal, null if the kind is not known yet or no animal fits
	 */
	private static Animal standingEater(FoodKind kind) {
		if (kind == null) return null;
		List<Animal> candidates = new ArrayList<>();
		ObjectMaster.getInstance().getAnimals().forEach((id, animal) -> {
			if (animal == null || !(animal instanceof IFeeding) || animal.isMoving(token)) return;
			DietSet diet = ((IFeeding) animal).getDietSet();
			if (diet != null && diet.getShare(kind) > 0) candidates.add(animal);
		});
		if (candidates.isEmpty()) return null;
		return candidates.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(candidates.size()));
	}

	/** @return the full class names of swcat_food_growth: the ObjectMaster counts their free things (E3.4b) */
	static List<String> watchedClasses() {
		List<String> classes = new ArrayList<>();
		for (FoodGrowthCatalog.Line line : FoodGrowthCatalog.getInstance().lines()) classes.add(line.fullClassName);
		return classes;
	}

	/** Grows once at the first second of every new minute; the other seconds do nothing. */
	void growOncePerMinute(long nowMillis) {
		long minute = nowMillis / 60000;
		if (minute == lastMinute) return;
		lastMinute = minute;
		grow(minute);
		// diagnosis of taking (E3.4, 2026-12-25): what happened to the takes of the minute before
		String takes = TakeCounts.lineAndReset(minute - 1);
		if (takes != null) System.out.println(takes);
	}

	private void grow(long minute) {
		FoodGrowthCatalog catalog = FoodGrowthCatalog.getInstance();
		if (!problemsReported) {
			for (String problem : catalog.getProblems()) System.err.println("FoodGrowthCatalog: " + problem);
			problemsReported = true;
		}
		List<FoodGrowthCatalog.Line> lines = catalog.lines();
		if (lines.isEmpty()) return;

		ObjectMaster objects = ObjectMaster.getInstance();
		StringBuilder report = new StringBuilder();
		for (FoodGrowthCatalog.Line line : lines) {
			int before = objects.freeCount(line.fullClassName);
			int wanted = toCreate(line.perMinute, line.maximum, before);
			int created = 0;
			Animal near = null;
			for (int i = 0; i < wanted; i++) {
				SimulationObject piece;
				Animal animal = i == 0 && GlobalSwitches.DEV_FOOD_NEAR_ANIMALS ? standingEater(kinds.get(line.fullClassName)) : null;
				if (animal != null) {
					Position at = animal.getPosition(token).getCopy(PropertyName.simobj_position, NEAR_ANIMAL_MM, 0, 0);
					piece = RuntimeCreation.getInstance().createItem(line.fullClassName, at);
					// seen at once, not only when the PercipienceMaster comes round to it
					if (piece.isSimulationObject()) {
						piece.letBePerceived();
						near = animal;
					}
				}
				else piece = RuntimeCreation.getInstance().createItem(line.fullClassName);
				if (!piece.isSimulationObject()) continue;
				created++;
				if (piece instanceof IEatable) kinds.putIfAbsent(line.fullClassName, ((IEatable) piece).getFoodKind());
			}
			if (report.length() > 0) report.append(", ");
			report.append(String.format(Locale.ROOT, "%s +%d (%d/%d)", line.simpleName, created, before + created,
					line.maximum));
			if (near != null) report.append(" (1 near ").append(near.getObjectID()).append(")");
		}
		long ofDay = Math.floorMod(minute, 24 * 60);
		System.out.println(String.format(Locale.ROOT, "FOOD %02d:%02d: %s", ofDay / 60, ofDay % 60, report));
	}
}
