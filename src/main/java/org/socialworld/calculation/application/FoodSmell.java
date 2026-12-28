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
package org.socialworld.calculation.application;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;

import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.percipience.SmellImpression;
import org.socialworld.core.Event;
import org.socialworld.datasource.createObjects.FoodSmellCatalog;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.StateAnimal;
import org.socialworld.objects.WriteAccessToSimulationObject;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.properties.IEatable;

/**
 * The smell of food (concept food for the animals 3.3a, T-6c, 2026-12-28): which thing smells, how far and when, and
 * which animal gets an impression of it. The thing acts by its smell; the animal learns a blurred direction, never where
 * the food lies (SmellImpression, held by its state). That is an influence of the event, no reaction: FoodSearch uses
 * the impression for the next search.
 */
public final class FoodSmell {

	private static final AccessTokenActionCreator token = AccessTokenActionCreator.getValid();

	private static final LongAdder sent = new LongAdder();
	private static final LongAdder noticed = new LongAdder();
	private static final LongAdder followed = new LongAdder();

	private FoodSmell() {
	}

	/**
	 * The minute of this thing: it changes once in 60 seconds, for things with IDs one after the other at one second
	 * after the other, so the events are spread over the minute.
	 */
	public static long minuteOf(int objectID, long nowMillis) {
		return Math.floorDiv(Math.floorDiv(nowMillis, 1000L) + objectID, 60L);
	}

	/** @return how far the thing smells in mm; 0 if it is not eatable, is carried or lies in a container */
	public static int reachOf(SimulationObject thing) {
		if (!(thing instanceof IEatable) || !InventoryCalculator.liesFree(thing)) return 0;
		return FoodSmellCatalog.getInstance().reachOf(((IEatable) thing).getFoodKind());
	}

	public static void countSent() {
		sent.increment();
	}

	static void countFollowed() {
		followed.increment();
	}

	/** A smell event influences the animal: if the food is something for it, its state keeps an impression. */
	static void influence(Event event, StateAnimal state, HiddenAnimal hiddenWriteAccess) {
		SimulationObject being = state.getObject();
		SimulationObject thing = event.getCauser();
		if (!InventoryCalculator.takesWithTheMouth(being) || being.isAsleep(token)) return;
		if (!SmellInterest.food.holds(being, state.getInventoryItem(InventoryPlace.mouth), thing)) return;
		Position nose = being.getPosition(token);
		Position source = thing.getPosition(token);
		long now = ActualTime.inMilliseconds();
		SmellImpression impression = SmellImpression.of((double) source.getX(token) - nose.getX(token),
				(double) source.getY(token) - nose.getY(token), reachOf(thing), now, ThreadLocalRandom.current().nextDouble());
		if (impression != null && hiddenWriteAccess.noticeSmell(impression, now)
				== WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS) noticed.increment();
	}

	/**
	 * @return the diagnosis line of the minute: smell events sent, impressions noticed by animals (a weaker one than the
	 *         one in the nose counts too), searches that followed one
	 */
	public static String lineAndReset() {
		return "SMELL: sent " + sent.sumThenReset() + ", noticed " + noticed.sumThenReset() + ", followed "
				+ followed.sumThenReset();
	}
}
