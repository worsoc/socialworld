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
import java.util.concurrent.ThreadLocalRandom;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import org.socialworld.GlobalSwitches;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.routine.ChainCondition;
import org.socialworld.attributes.Attribute;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.Position;
import org.socialworld.calculation.application.FoodSearch;
import org.socialworld.calculation.application.FoodSmell;
import org.socialworld.calculation.application.InventoryQuestions;
import org.socialworld.datasource.createObjects.FoodGrowthCatalog;
import org.socialworld.objects.Animal;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.animals.mammals.Dog;
import org.socialworld.objects.properties.IEatable;

/**
 * Food grows in the world while it runs (animal plan E3.3c, 2026-12-23): once a minute, per line of swcat_food_growth,
 * the free pieces of the class (carried by nobody, in no container) are read from the ObjectMaster, which counts
 * them since E3.4b (2026-12-25) instead of going through all items, and min(per minute, at most - free)
 * new ones are created by RuntimeCreation at start positions drawn as at the start. Growing is the same for all, so
 * it is code with numbers from a table, not a rule. For test runs GlobalSwitches.DEV_FOOD_GROWTHS_PER_MINUTE lets it
 * grow several times a minute (2026-12-28). One line per growth in the console:
 * {@code FOOD hh:mm: Apple +2 (77/150), Berries +0 (100/100), Herb +3 (41/200)} (free pieces after growing / at most).
 */
final class FoodGrowth {

	/** how far beside the animal the development aid lays the piece, in mm */
	static final int NEAR_ANIMAL_MM = 3000;

	/** from this hunger on an animal without food stands in the line HUNGRY: the lowest one of the rules for food in sight */
	static final int HUNGRY_FROM = 3000;

	private static final AccessTokenCore token = AccessTokenCore.getValid();

	private long lastMinute = -1;
	private long lastGrowth = -1;
	private boolean problemsReported = false;

	/**
	 * @return how many pieces grow: per minute, but never more than lack to "at most"; none if there are enough
	 */
	static int toCreate(int perMinute, int maximum, int free) {
		return Math.max(0, Math.min(perMinute, maximum - free));
	}

	/**
	 * @return the number of the growth the time belongs to: it grows when this number changes; with 1 a minute it is
	 *         the minute, with 10 it changes every 6 s. Less than 1 counts as 1, more than 60 as 60 (once a second).
	 */
	static long growthNumber(long nowMillis, int growthsPerMinute) {
		return nowMillis / (60000 / Math.max(1, Math.min(60, growthsPerMinute)));
	}

	/**
	 * DEVELOPMENT AID (2026-12-27, for the runs of S2.7): the food that fits the diet of a start animal well, so that its
	 * rule for food in sight answers; what grows is nothing for dogs and storks.
	 *
	 * @return the class name, null for an animal of another kind
	 */
	static String aidFoodFor(Class<?> animalClass) {
		if (Dog.class.isAssignableFrom(animalClass)) return "org.socialworld.objects.concrete.eatable.meat.Sausage";
		if (Stork.class.isAssignableFrom(animalClass)) return "org.socialworld.objects.concrete.eatable.fish.DriedFish";
		if (Ostrich.class.isAssignableFrom(animalClass) || Chicken.class.isAssignableFrom(animalClass))
			return "org.socialworld.objects.concrete.eatable.forage.Grain";	// seeds
		return null;
	}

	/** Lays food beside one animal per kind, drawn among those that do not move and have nothing they eat in the mouth. */
	private static void layFoodNearAnimals() {
		Map<Class<?>, List<Animal>> waiting = new HashMap<>();
		ObjectMaster.getInstance().getAnimals().forEach((id, animal) -> {
			if (animal == null || aidFoodFor(animal.getClass()) == null || animal.isMoving(token)) return;
			if (InventoryQuestions.about(token, animal).holds(ChainCondition.Test.held, IEatable.class, null)) return;
			waiting.computeIfAbsent(animal.getClass(), kind -> new ArrayList<>()).add(animal);
		});
		StringBuilder report = new StringBuilder();
		for (List<Animal> candidates : waiting.values()) {
			Animal animal = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
			Position at = animal.getPosition(token).getCopy(PropertyName.simobj_position, NEAR_ANIMAL_MM, 0, 0);
			SimulationObject piece = RuntimeCreation.getInstance().createItem(aidFoodFor(animal.getClass()), at);
			if (!piece.isSimulationObject()) continue;
			piece.letBePerceived();	// at once, not only when the PercipienceMaster comes round to it
			report.append(report.length() == 0 ? "" : ", ").append(piece.getClass().getSimpleName()).append(' ').append(piece.getObjectID())
					.append(" near ").append(animal.getObjectID()).append(' ').append(animal.getClass().getSimpleName());
		}
		System.out.println("FOOD_AID: " + report);
	}

	/** @return the full class names of swcat_food_growth: the ObjectMaster counts their free things (E3.4b) */
	static List<String> watchedClasses() {
		List<String> classes = new ArrayList<>();
		for (FoodGrowthCatalog.Line line : FoodGrowthCatalog.getInstance().lines()) classes.add(line.fullClassName);
		return classes;
	}

	/**
	 * Called every second: grows at the first second of every new minute (more often with
	 * GlobalSwitches.DEV_FOOD_GROWTHS_PER_MINUTE) and writes the minute lines once a minute.
	 */
	void growIfDue(long nowMillis) {
		long minute = nowMillis / 60000;
		long growth = growthNumber(nowMillis, GlobalSwitches.DEV_FOOD_GROWTHS_PER_MINUTE);
		if (growth != lastGrowth) {
			lastGrowth = growth;
			grow(minute);
		}
		if (minute == lastMinute) return;
		lastMinute = minute;
		if (GlobalSwitches.DEV_FOOD_NEAR_ANIMALS) layFoodNearAnimals();
		// diagnosis of taking (E3.4, 2026-12-25): what happened to the takes of the minute before
		String takes = TakeCounts.lineAndReset(minute - 1);
		if (takes != null) System.out.println(takes);
		// how many times a hungry animal set out to look for food in the minute before (T-3, 2026-12-28)
		System.out.println("SEARCH: " + FoodSearch.countAndReset());
		System.out.println(FoodSmell.lineAndReset());
		if (GlobalSwitches.OUTPUT_DEBUG_HUNGRY) printHungry(minute);
	}

	/** Diagnosis (run T-4, 2026-12-28): one line per hungry animal without food in the mouth, see FoodSearch.describeSearcher. */
	private static void printHungry(long minute) {
		List<SimulationObject> things = new ArrayList<>();
		ObjectMaster.getInstance().getItems().forEach((id, item) -> {
			if (item != null) things.add(item);
		});
		long ofDay = Math.floorMod(minute, 24 * 60);
		ObjectMaster.getInstance().getAnimals().forEach((id, animal) -> {
			if (animal == null || !animal.isSimulationObject()) return;
			int hunger = animal.getAttribute(Attribute.hunger);
			if (hunger < HUNGRY_FROM) return;
			SimulationObject inMouth = InventoryQuestions.about(token, animal).find(IEatable.class, ActionMode.dropItem, null);
			String line = FoodSearch.describeSearcher(token, animal, hunger, inMouth, things);
			if (line != null) System.out.println(String.format(Locale.ROOT, "HUNGRY %02d:%02d: %s", ofDay / 60, ofDay % 60, line));
		});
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
			for (int i = 0; i < wanted; i++) {
				if (RuntimeCreation.getInstance().createItem(line.fullClassName).isSimulationObject()) created++;
			}
			if (report.length() > 0) report.append(", ");
			report.append(String.format(Locale.ROOT, "%s +%d (%d/%d)", line.simpleName, created, before + created,
					line.maximum));
		}
		long ofDay = Math.floorMod(minute, 24 * 60);
		System.out.println(String.format(Locale.ROOT, "FOOD %02d:%02d: %s", ofDay / 60, ofDay % 60, report));
	}
}
