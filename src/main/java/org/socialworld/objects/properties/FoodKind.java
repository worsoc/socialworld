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
package org.socialworld.objects.properties;

/**
 * What kind of food a thing is, as an animal sees it (animal plan E1, 2026-12-21): the diet of a being (DietSet,
 * IFeeding) names the kinds it eats. Processed food counts by its main part: sausage and ham are
 * meat, dried fish fish, honey nectar. Bread and cake are a kind of their own since 2026-12-28 (they were seeds): the
 * humans eat bread, but no raw grain. The index is what swcat_diet stores; it never changes.
 */
public enum FoodKind {

	grass(1), leaves(2), fruit(3), seeds(4), roots(5), nectar(6), aquaticPlants(7), insects(8), worms(9), fish(10),
	eggs(11), meat(12), carrion(13), plankton(14), milk(15), bread(16);

	private final int index;

	private FoodKind(int index) {
		this.index = index;
	}

	public int getIndex() {
		return index;
	}

	/** @return the kind with the index, null if there is none */
	public static FoodKind getName(int index) {
		for (FoodKind kind : values()) if (kind.index == index) return kind;
		return null;
	}
}
