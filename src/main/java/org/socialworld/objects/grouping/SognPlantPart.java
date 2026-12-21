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
 * The grouping numbers of the parts of plants (higher value 44): the lower values of the groups, orders and species, the
 * grouping numbers "all ..." of the family and its levels (animal plan C3, 2026-12-21). Only numbers, no words:
 * the words are in objects.statics. Until then part of GroupingOfSimulationObjects; the names stayed.
 */
public final class SognPlantPart {

	private SognPlantPart() {
	}

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.emptyList();


	// orders 1 wood, 2 herbs, 3 flowers
	public static final int LEXEMID_LOWERVALUE_PLANTPART_WOOD	= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BRANCH			= 0b0001_0001_00000001; // 	4353  1/1/1 species
	public static final int LEXEMID_LOWERVALUE_PLANTPART_HERB	= 0b0001_0010_00000000; // 	4608  1/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_HERB				= 0b0001_0010_00000001; // 	4609  1/2/1 species
	public static final int LEXEMID_LOWERVALUE_PLANTPART_FLOWER	= 0b0001_0011_00000000; // 	4864  1/3/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_FLOWER			= 0b0001_0011_00000001; // 	4865  1/3/1 species
}
