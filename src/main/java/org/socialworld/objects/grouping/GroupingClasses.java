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
package org.socialworld.objects.grouping;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The classes of the grouping numbers in one place (animal plan C3, 2026-12-21): the top level and every family.
 * A new family is added here once; the path search of the PCT, its names of the groupings and the tests read
 * all grouping numbers from here.
 */
public final class GroupingClasses {

	private GroupingClasses() {
	}

	/** The top level first, then the families. */
	public static final List<Class<?>> CLASSES = Collections.unmodifiableList(Arrays.<Class<?>>asList(
			GroupingPraefix.class, SognMammal.class, SognBird.class, SognFish.class, SognLiquid.class, SognFood.class,
			SognHumanCrafted.class, SognSolid.class, SognAnimalPart.class, SognPlantPart.class));

	private static final List<Integer> ALL = collect();

	private static List<Integer> collect() {
		List<Integer> all = new ArrayList<Integer>();
		all.addAll(GroupingPraefix.ALL_GROUPING_NUMBERS);
		all.addAll(SognMammal.ALL_GROUPING_NUMBERS);
		all.addAll(SognBird.ALL_GROUPING_NUMBERS);
		all.addAll(SognFish.ALL_GROUPING_NUMBERS);
		all.addAll(SognLiquid.ALL_GROUPING_NUMBERS);
		all.addAll(SognFood.ALL_GROUPING_NUMBERS);
		all.addAll(SognHumanCrafted.ALL_GROUPING_NUMBERS);
		all.addAll(SognSolid.ALL_GROUPING_NUMBERS);
		all.addAll(SognAnimalPart.ALL_GROUPING_NUMBERS);
		all.addAll(SognPlantPart.ALL_GROUPING_NUMBERS);
		return Collections.unmodifiableList(all);
	}

	/** All grouping numbers "all ...": the top level, then family by family, in the order of the classes. */
	public static List<Integer> allGroupingNumbers() {
		return ALL;
	}
}
