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

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.socialworld.datasource.createObjects.FoodGrowthCatalog;
import org.socialworld.objects.Item;

/**
 * Food grows in the world while it runs (animal plan E3.3c, 2026-12-23): once a minute, per line of swcat_food_growth,
 * the free pieces of the class are counted (carried by nobody, in no container) and min(per minute, at most - free)
 * new ones are created by RuntimeCreation at start positions drawn as at the start. Growing is the same for all, so
 * it is code with numbers from a table, not a rule. One line per minute in the console:
 * {@code FOOD hh:mm: Apple +2 (77/150), Berries +0 (100/100), Herb +3 (41/200)} (free pieces after growing / at most).
 */
final class FoodGrowth {

	private final AccessTokenCore token = AccessTokenCore.getValid();
	private long lastMinute = -1;
	private boolean problemsReported = false;

	/**
	 * @return how many pieces grow: per minute, but never more than lack to "at most"; none if there are enough
	 */
	static int toCreate(int perMinute, int maximum, int free) {
		return Math.max(0, Math.min(perMinute, maximum - free));
	}

	/** Grows once at the first second of every new minute; the other seconds do nothing. */
	void growOncePerMinute(long nowMillis) {
		long minute = nowMillis / 60000;
		if (minute == lastMinute) return;
		lastMinute = minute;
		grow(minute);
	}

	private void grow(long minute) {
		FoodGrowthCatalog catalog = FoodGrowthCatalog.getInstance();
		if (!problemsReported) {
			for (String problem : catalog.getProblems()) System.err.println("FoodGrowthCatalog: " + problem);
			problemsReported = true;
		}
		List<FoodGrowthCatalog.Line> lines = catalog.lines();
		if (lines.isEmpty()) return;

		Map<String, Integer> free = countFree();
		if (free == null) return;
		StringBuilder report = new StringBuilder();
		for (FoodGrowthCatalog.Line line : lines) {
			int before = free.getOrDefault(line.fullClassName, 0);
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

	/**
	 * The free items per full class name: carried by nobody and in no container. The list of the items may change
	 * meanwhile (eating up in the thread of the InventoryCalculator); if the count fails, nothing grows this minute.
	 *
	 * @return the counts, null if counting failed
	 */
	private Map<String, Integer> countFree() {
		Map<String, Integer> free = new HashMap<>();
		try {
			ObjectMaster.getInstance().getItems().forEach((int id, Item item) -> {
				if (item == null || item.isCarried(token) || item.isInside(token)) return;
				free.merge(item.getClass().getName(), 1, Integer::sum);
			});
		} catch (RuntimeException e) {
			// no error: the list changed while counting, the next minute counts again
			return null;
		}
		return free;
	}
}
