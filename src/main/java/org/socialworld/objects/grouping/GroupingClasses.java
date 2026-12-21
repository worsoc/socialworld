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
			GroupingPraefix.class, SognMammal.class, SognBird.class, SognFish.class, SognReptile.class, SognAmphibian.class,
			SognInsect.class, SognInvertebrate.class, SognMythicalCreature.class, SognLiquid.class, SognFood.class,
			SognHumanCrafted.class, SognSolid.class, SognAnimalPart.class, SognPlantPart.class));

	private static final List<Integer> ALL = collect(false);
	private static final List<Integer> PERCEIVED = collect(true);

	/**
	 * @param perceived true: of the animals only the numbers the perception offers (animal plan G5, 2026-12-21: since G3
	 *        every group and order has its number, the PCT would make paths for all of them)
	 */
	private static List<Integer> collect(boolean perceived) {
		List<Integer> all = new ArrayList<Integer>();
		all.addAll(GroupingPraefix.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognMammal.PERCEIVED_GROUPING_NUMBERS : SognMammal.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognBird.PERCEIVED_GROUPING_NUMBERS : SognBird.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognFish.PERCEIVED_GROUPING_NUMBERS : SognFish.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognReptile.PERCEIVED_GROUPING_NUMBERS : SognReptile.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognAmphibian.PERCEIVED_GROUPING_NUMBERS : SognAmphibian.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognInsect.PERCEIVED_GROUPING_NUMBERS : SognInsect.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognInvertebrate.PERCEIVED_GROUPING_NUMBERS : SognInvertebrate.ALL_GROUPING_NUMBERS);
		all.addAll(perceived ? SognMythicalCreature.PERCEIVED_GROUPING_NUMBERS : SognMythicalCreature.ALL_GROUPING_NUMBERS);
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

	/** The grouping numbers the perception (PCT) offers, in the same order: all but the animal levels not marked for it. */
	public static List<Integer> perceivedGroupingNumbers() {
		return PERCEIVED;
	}
}
