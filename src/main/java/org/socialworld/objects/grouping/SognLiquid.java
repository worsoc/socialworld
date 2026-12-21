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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The grouping numbers of the liquids (higher value 41): the lower values of the groups, orders and species, the
 * grouping numbers "all ..." of the family and its levels (animal plan C3, 2026-12-21). Only numbers, no words:
 * the words are in objects.statics. Until then part of GroupingOfSimulationObjects; the names stayed.
 */
public final class SognLiquid {

	private SognLiquid() {
	}

	public static final int GROUPING_NUMBER_ALL_LIQUIDS 			= 0b00001000000000011111111111111111;	// 134348799

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_LIQUIDS));


	// orders 1 water, 2 fermented drinks
	public static final int LEXEMID_LOWERVALUE_LIQUID_WATER		= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_WATER				= 0b0001_0001_00000001; // 	4353  1/1/1 species
	public static final int LEXEMID_LOWERVALUE_LIQUID_FERMENTED	= 0b0001_0010_00000000; // 	4608  1/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BEER				= 0b0001_0010_00000001; // 	4609  1/2/1 species
	public static final int LEXEMID_LOWERVALUE_WINE				= 0b0001_0010_00000010; // 	4610  1/2/2 species
}
