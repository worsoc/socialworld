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
 * The grouping numbers of the food (higher value 45): the lower values of the groups, orders and species, the
 * grouping numbers "all ..." of the family and its levels (animal plan C3, 2026-12-21). Only numbers, no words:
 * the words are in objects.statics. Until then part of GroupingOfSimulationObjects; the names stayed.
 */
public final class SognFood {

	private SognFood() {
	}

	public static final int GROUPING_NUMBER_ALL_FOODS 				= 0b00001000000100001111111111111111;	// 135331839
	public static final int GROUPING_NUMBER_ALL_FRUITS 				= 0b00001000_00010000_0001_1111_11111111;	// 135274495  (group 1)
	public static final int GROUPING_NUMBER_ALL_VEGGIES 			= 0b00001000_00010000_0010_1111_11111111;	// 135278591  (group 2)
	public static final int GROUPING_NUMBER_ALL_MEATS 				= 0b00001000_00010000_0011_1111_11111111;	// 135282687  (group 3)

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_FOODS,
			GROUPING_NUMBER_ALL_FRUITS,
			GROUPING_NUMBER_ALL_VEGGIES,
			GROUPING_NUMBER_ALL_MEATS));


	// groups: 1 fruit, 2 vegetables, 3 meat, 4 fish, 5 bakery, 6 dairy, 7 sweets, 8 forage
	public static final int LEXEMID_LOWERVALUE_FRUIT				= 0b0001_0000_00000000; // 	4096  1/0/0 group
	public static final int LEXEMID_LOWERVALUE_VEGGIE			= 0b0010_0000_00000000; // 	8192  2/0/0 group
	public static final int LEXEMID_LOWERVALUE_MEAT				= 0b0011_0000_00000000; // 	12288  3/0/0 group
	public static final int LEXEMID_LOWERVALUE_FISH				= 0b0100_0000_00000000; // 	16384  4/0/0 group
	public static final int LEXEMID_LOWERVALUE_BAKERY			= 0b0101_0000_00000000; // 	20480  5/0/0 group
	public static final int LEXEMID_LOWERVALUE_DAIRY				= 0b0110_0000_00000000; // 	24576  6/0/0 group
	public static final int LEXEMID_LOWERVALUE_SWEETS			= 0b0111_0000_00000000; // 	28672  7/0/0 group
	public static final int LEXEMID_LOWERVALUE_FORAGE                  = 0b1000_0000_00000000; // 	32768  8/0/0 group

	// fruit, orders 1 pome fruit, 2 tropical fruit, 3 berries
	public static final int LEXEMID_LOWERVALUE_FRUIT_POME		= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_APPLE				= 0b0001_0001_00000001; // 	4353  1/1/1 species
	public static final int LEXEMID_LOWERVALUE_FRUIT_TROPICAL	= 0b0001_0010_00000000; // 	4608  1/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BANANA			= 0b0001_0010_00000001; // 	4609  1/2/1 species
	public static final int LEXEMID_LOWERVALUE_FRUIT_BERRY		= 0b0001_0011_00000000; // 	4864  1/3/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BERRIES			= 0b0001_0011_00000001; // 	4865  1/3/1 species
	public static final int LEXEMID_LOWERVALUE_STRAWBERRY		= 0b0001_0011_00000010; // 	4866  1/3/2 species (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_RASPBERRY		= 0b0001_0011_00000011; // 	4867  1/3/3 species (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BLACKBERRY		= 0b0001_0011_00000100; // 	4868  1/3/4 species (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BILBERRY			= 0b0001_0011_00000101; // 	4869  1/3/5 species (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_ELDERBERRY		= 0b0001_0011_00000110; // 	4870  1/3/6 species (new 2026-12)

	// vegetables, orders 1 root vegetables, 2 bulb vegetables
	public static final int LEXEMID_LOWERVALUE_VEGGIE_ROOT		= 0b0010_0001_00000000; // 	8448  2/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_TURNIP			= 0b0010_0001_00000001; // 	8449  2/1/1 species
	public static final int LEXEMID_LOWERVALUE_ROOT				= 0b0010_0001_00000010; // 	8450  2/1/2 species
	public static final int LEXEMID_LOWERVALUE_VEGGIE_BULB		= 0b0010_0010_00000000; // 	8704  2/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_ONION				= 0b0010_0010_00000001; // 	8705  2/2/1 species

	// meat, orders 1 sausages, 2 cured meat
	public static final int LEXEMID_LOWERVALUE_MEAT_SAUSAGE		= 0b0011_0001_00000000; // 	12544  3/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_SAUSAGE			= 0b0011_0001_00000001; // 	12545  3/1/1 species
	public static final int LEXEMID_LOWERVALUE_MEAT_CURED		= 0b0011_0010_00000000; // 	12800  3/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_HAM				= 0b0011_0010_00000001; // 	12801  3/2/1 species

	// fish, order 1 preserved fish
	public static final int LEXEMID_LOWERVALUE_FISH_PRESERVED	= 0b0100_0001_00000000; // 	16640  4/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_DRIED_FISH		= 0b0100_0001_00000001; // 	16641  4/1/1 species

	// bakery, orders 1 bread, 2 pastry
	public static final int LEXEMID_LOWERVALUE_BAKERY_BREAD		= 0b0101_0001_00000000; // 	20736  5/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BREAD				= 0b0101_0001_00000001; // 	20737  5/1/1 species
	public static final int LEXEMID_LOWERVALUE_BAKERY_PASTRY		= 0b0101_0010_00000000; // 	20992  5/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_CAKE				= 0b0101_0010_00000001; // 	20993  5/2/1 species

	// dairy, order 1 cheese
	public static final int LEXEMID_LOWERVALUE_DAIRY_CHEESE		= 0b0110_0001_00000000; // 	24832  6/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_CHEESE			= 0b0110_0001_00000001; // 	24833  6/1/1 species

	// sweets, order 1 natural sweeteners
	public static final int LEXEMID_LOWERVALUE_SWEETS_NATURAL	= 0b0111_0001_00000000; // 	28928  7/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_HONEY				= 0b0111_0001_00000001; // 	28929  7/1/1 species

	// forage (2026-12-28), orders 1 small creatures, 2 fodder from plants, 3 carrion
	public static final int LEXEMID_LOWERVALUE_FORAGE_CREATURES        = 0b1000_0001_00000000; // 	33024  8/1/0 order, order without a class of its own
	public static final int LEXEMID_LOWERVALUE_GRUBS                   = 0b1000_0001_00000001; // 	33025  8/1/1 species
	public static final int LEXEMID_LOWERVALUE_EARTHWORMS              = 0b1000_0001_00000010; // 	33026  8/1/2 species
	public static final int LEXEMID_LOWERVALUE_FORAGE_PLANTS           = 0b1000_0010_00000000; // 	33280  8/2/0 order, order without a class of its own
	public static final int LEXEMID_LOWERVALUE_GRAIN                   = 0b1000_0010_00000001; // 	33281  8/2/1 species
	public static final int LEXEMID_LOWERVALUE_GRASS_TUFT              = 0b1000_0010_00000010; // 	33282  8/2/2 species
	public static final int LEXEMID_LOWERVALUE_FORAGE_CARRION          = 0b1000_0011_00000000; // 	33536  8/3/0 order, order without a class of its own
	public static final int LEXEMID_LOWERVALUE_CARRION                 = 0b1000_0011_00000001; // 	33537  8/3/1 species
}
