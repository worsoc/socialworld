/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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

import java.util.Collections;
import java.util.List;

/**
 * The grouping numbers of the parts of animals (higher value 43): the lower values of the groups, orders and species, the
 * grouping numbers "all ..." of the family and its levels (animal plan C3, 2026-12-21). Only numbers, no words:
 * the words are in objects.statics. Until then part of GroupingOfSimulationObjects; the names stayed.
 */
public final class SognAnimalPart {

	private SognAnimalPart() {
	}

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.emptyList();


	// order 1 skins
	public static final int LEXEMID_LOWERVALUE_ANIMALPART_SKIN	= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_HIDE				= 0b0001_0001_00000001; // 	4353  1/1/1 species
}
