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
 * The grouping numbers of the fish (praefix 516, lexem id higher value 23): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognFish {

	private SognFish() {
	}

	public static final int GROUPING_NUMBER_ALL_FISHS              = 0b00000010_00000100_1111_1111_11111111;	// 33882111  family
	public static final int GROUPING_NUMBER_ALL_COARSE_FISH        = 0b00000010_00000100_0001_1111_11111111;	// 33824767  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_PREDATORY_FISH     = 0b00000010_00000100_0010_1111_11111111;	// 33828863  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_GAME_FISH          = 0b00000010_00000100_0011_1111_11111111;	// 33832959  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_EEL                = 0b00000010_00000100_0100_1111_11111111;	// 33837055  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_SHOAL_FISH         = 0b00000010_00000100_0101_1111_11111111;	// 33841151  group 5/0/0
	public static final int GROUPING_NUMBER_ALL_GROUND_FISH        = 0b00000010_00000100_0110_1111_11111111;	// 33845247  group 6/0/0
	public static final int GROUPING_NUMBER_ALL_BIG_FISH           = 0b00000010_00000100_0111_1111_11111111;	// 33849343  group 7/0/0
	public static final int GROUPING_NUMBER_ALL_SHARK              = 0b00000010_00000100_1000_1111_11111111;	// 33853439  group 8/0/0
	public static final int GROUPING_NUMBER_ALL_EXOTIC_FISH        = 0b00000010_00000100_1001_1111_11111111;	// 33857535  group 9/0/0
	public static final int GROUPING_NUMBER_ALL_CARP_ORDER         = 0b00000010_00000100_0001_0001_11111111;	// 33821183  order 1/1/0
	public static final int GROUPING_NUMBER_ALL_PIKE_ORDER         = 0b00000010_00000100_0010_0001_11111111;	// 33825279  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_PERCH_ORDER        = 0b00000010_00000100_0010_0010_11111111;	// 33825535  order 2/2/0
	public static final int GROUPING_NUMBER_ALL_CATFISH            = 0b00000010_00000100_0010_0011_11111111;	// 33825791  order 2/3/0
	public static final int GROUPING_NUMBER_ALL_BURBOT_ORDER       = 0b00000010_00000100_0010_0100_11111111;	// 33826047  order 2/4/0
	public static final int GROUPING_NUMBER_ALL_SALMON_ORDER       = 0b00000010_00000100_0011_0001_11111111;	// 33829375  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_TROUT              = 0b00000010_00000100_0011_0010_11111111;	// 33829631  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_STURGEON_ORDER     = 0b00000010_00000100_0011_0011_11111111;	// 33829887  order 3/3/0
	public static final int GROUPING_NUMBER_ALL_EEL_ORDER          = 0b00000010_00000100_0100_0001_11111111;	// 33833471  order 4/1/0
	public static final int GROUPING_NUMBER_ALL_LAMPREY_ORDER      = 0b00000010_00000100_0100_0010_11111111;	// 33833727  order 4/2/0
	public static final int GROUPING_NUMBER_ALL_MORAY              = 0b00000010_00000100_0100_0011_11111111;	// 33833983  order 4/3/0
	public static final int GROUPING_NUMBER_ALL_HERRING_ORDER      = 0b00000010_00000100_0101_0001_11111111;	// 33837567  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_MACKEREL_ORDER     = 0b00000010_00000100_0101_0010_11111111;	// 33837823  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_GARFISH_ORDER      = 0b00000010_00000100_0101_0011_11111111;	// 33838079  order 5/3/0
	public static final int GROUPING_NUMBER_ALL_COD_ORDER          = 0b00000010_00000100_0110_0001_11111111;	// 33841663  order 6/1/0
	public static final int GROUPING_NUMBER_ALL_FLATFISH           = 0b00000010_00000100_0110_0010_11111111;	// 33841919  order 6/2/0
	public static final int GROUPING_NUMBER_ALL_MONKFISH_ORDER     = 0b00000010_00000100_0110_0011_11111111;	// 33842175  order 6/3/0
	public static final int GROUPING_NUMBER_ALL_TUNA_ORDER         = 0b00000010_00000100_0111_0001_11111111;	// 33845759  order 7/1/0
	public static final int GROUPING_NUMBER_ALL_SWORDFISH_ORDER    = 0b00000010_00000100_0111_0010_11111111;	// 33846015  order 7/2/0
	public static final int GROUPING_NUMBER_ALL_SHARK_ORDER        = 0b00000010_00000100_1000_0001_11111111;	// 33849855  order 8/1/0
	public static final int GROUPING_NUMBER_ALL_RAY                = 0b00000010_00000100_1000_0010_11111111;	// 33850111  order 8/2/0
	public static final int GROUPING_NUMBER_ALL_PIRANHA_ORDER      = 0b00000010_00000100_1001_0001_11111111;	// 33853951  order 9/1/0
	public static final int GROUPING_NUMBER_ALL_PUFFERFISH_ORDER   = 0b00000010_00000100_1001_0010_11111111;	// 33854207  order 9/2/0
	public static final int GROUPING_NUMBER_ALL_CLOWNFISH_ORDER    = 0b00000010_00000100_1001_0011_11111111;	// 33854463  order 9/3/0
	public static final int GROUPING_NUMBER_ALL_SEAHORSE_ORDER     = 0b00000010_00000100_1001_0100_11111111;	// 33854719  order 9/4/0
	public static final int GROUPING_NUMBER_ALL_FLYING_FISH_ORDER  = 0b00000010_00000100_1001_0101_11111111;	// 33854975  order 9/5/0
	public static final int GROUPING_NUMBER_ALL_ELECTRIC_EEL_ORDER = 0b00000010_00000100_1001_0110_11111111;	// 33855231  order 9/6/0
	public static final int GROUPING_NUMBER_ALL_SUNFISH            = 0b00000010_00000100_1001_0111_11111111;	// 33855487  order 9/7/0

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_FISHS,
			GROUPING_NUMBER_ALL_COARSE_FISH,
			GROUPING_NUMBER_ALL_PREDATORY_FISH,
			GROUPING_NUMBER_ALL_GAME_FISH,
			GROUPING_NUMBER_ALL_EEL,
			GROUPING_NUMBER_ALL_SHOAL_FISH,
			GROUPING_NUMBER_ALL_GROUND_FISH,
			GROUPING_NUMBER_ALL_BIG_FISH,
			GROUPING_NUMBER_ALL_SHARK,
			GROUPING_NUMBER_ALL_EXOTIC_FISH,
			GROUPING_NUMBER_ALL_CARP_ORDER,
			GROUPING_NUMBER_ALL_PIKE_ORDER,
			GROUPING_NUMBER_ALL_PERCH_ORDER,
			GROUPING_NUMBER_ALL_CATFISH,
			GROUPING_NUMBER_ALL_BURBOT_ORDER,
			GROUPING_NUMBER_ALL_SALMON_ORDER,
			GROUPING_NUMBER_ALL_TROUT,
			GROUPING_NUMBER_ALL_STURGEON_ORDER,
			GROUPING_NUMBER_ALL_EEL_ORDER,
			GROUPING_NUMBER_ALL_LAMPREY_ORDER,
			GROUPING_NUMBER_ALL_MORAY,
			GROUPING_NUMBER_ALL_HERRING_ORDER,
			GROUPING_NUMBER_ALL_MACKEREL_ORDER,
			GROUPING_NUMBER_ALL_GARFISH_ORDER,
			GROUPING_NUMBER_ALL_COD_ORDER,
			GROUPING_NUMBER_ALL_FLATFISH,
			GROUPING_NUMBER_ALL_MONKFISH_ORDER,
			GROUPING_NUMBER_ALL_TUNA_ORDER,
			GROUPING_NUMBER_ALL_SWORDFISH_ORDER,
			GROUPING_NUMBER_ALL_SHARK_ORDER,
			GROUPING_NUMBER_ALL_RAY,
			GROUPING_NUMBER_ALL_PIRANHA_ORDER,
			GROUPING_NUMBER_ALL_PUFFERFISH_ORDER,
			GROUPING_NUMBER_ALL_CLOWNFISH_ORDER,
			GROUPING_NUMBER_ALL_SEAHORSE_ORDER,
			GROUPING_NUMBER_ALL_FLYING_FISH_ORDER,
			GROUPING_NUMBER_ALL_ELECTRIC_EEL_ORDER,
			GROUPING_NUMBER_ALL_SUNFISH));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_FISHS));

	// group 1
	public static final int LEXEMID_LOWERVALUE_COARSE_FISH = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_CARP_ORDER  = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_CARP        = 0b0001_0001_00000001;	// 4353  species 1/1/1
	public static final int LEXEMID_LOWERVALUE_TENCH       = 0b0001_0001_00000010;	// 4354  species 1/1/2
	public static final int LEXEMID_LOWERVALUE_BREAM       = 0b0001_0001_00000011;	// 4355  species 1/1/3
	public static final int LEXEMID_LOWERVALUE_ROACH       = 0b0001_0001_00000100;	// 4356  species 1/1/4
	public static final int LEXEMID_LOWERVALUE_BARBEL      = 0b0001_0001_00000101;	// 4357  species 1/1/5
	public static final int LEXEMID_LOWERVALUE_CHUB        = 0b0001_0001_00000110;	// 4358  species 1/1/6
	public static final int LEXEMID_LOWERVALUE_GUDGEON     = 0b0001_0001_00000111;	// 4359  species 1/1/7
	public static final int LEXEMID_LOWERVALUE_RUDD        = 0b0001_0001_00001000;	// 4360  species 1/1/8
	public static final int LEXEMID_LOWERVALUE_GOLDFISH    = 0b0001_0001_00001001;	// 4361  species 1/1/9

	// group 2
	public static final int LEXEMID_LOWERVALUE_PREDATORY_FISH = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_PIKE_ORDER     = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_PIKE           = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_PERCH_ORDER    = 0b0010_0010_00000000;	// 8704  order 2/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_PERCH          = 0b0010_0010_00000001;	// 8705  species 2/2/1
	public static final int LEXEMID_LOWERVALUE_ZANDER         = 0b0010_0010_00000010;	// 8706  species 2/2/2
	public static final int LEXEMID_LOWERVALUE_RUFFE          = 0b0010_0010_00000011;	// 8707  species 2/2/3
	public static final int LEXEMID_LOWERVALUE_CATFISH        = 0b0010_0011_00000000;	// 8960  order 2/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_WELS_CATFISH   = 0b0010_0011_00000001;	// 8961  species 2/3/1
	public static final int LEXEMID_LOWERVALUE_BURBOT_ORDER   = 0b0010_0100_00000000;	// 9216  order 2/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_BURBOT         = 0b0010_0100_00000001;	// 9217  species 2/4/1

	// group 3
	public static final int LEXEMID_LOWERVALUE_GAME_FISH      = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_SALMON_ORDER   = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_SALMON         = 0b0011_0001_00000001;	// 12545  species 3/1/1
	public static final int LEXEMID_LOWERVALUE_TROUT          = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_BROWN_TROUT    = 0b0011_0010_00000001;	// 12801  species 3/2/1
	public static final int LEXEMID_LOWERVALUE_GRAYLING       = 0b0011_0010_00000010;	// 12802  species 3/2/2
	public static final int LEXEMID_LOWERVALUE_ARCTIC_CHAR    = 0b0011_0010_00000011;	// 12803  species 3/2/3
	public static final int LEXEMID_LOWERVALUE_WHITEFISH      = 0b0011_0010_00000100;	// 12804  species 3/2/4
	public static final int LEXEMID_LOWERVALUE_STURGEON_ORDER = 0b0011_0011_00000000;	// 13056  order 3/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_STURGEON       = 0b0011_0011_00000001;	// 13057  species 3/3/1
	public static final int LEXEMID_LOWERVALUE_STERLET        = 0b0011_0011_00000010;	// 13058  species 3/3/2

	// group 4
	public static final int LEXEMID_LOWERVALUE_EEL           = 0b0100_0000_00000000;	// 16384  group 4/0/0
	public static final int LEXEMID_LOWERVALUE_EEL_ORDER     = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_EUROPEAN_EEL  = 0b0100_0001_00000001;	// 16641  species 4/1/1
	public static final int LEXEMID_LOWERVALUE_LAMPREY_ORDER = 0b0100_0010_00000000;	// 16896  order 4/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_LAMPREY       = 0b0100_0010_00000001;	// 16897  species 4/2/1
	public static final int LEXEMID_LOWERVALUE_SEA_LAMPREY   = 0b0100_0010_00000010;	// 16898  species 4/2/2
	public static final int LEXEMID_LOWERVALUE_MORAY         = 0b0100_0011_00000000;	// 17152  order 4/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_MORAY_EEL     = 0b0100_0011_00000001;	// 17153  species 4/3/1

	// group 5
	public static final int LEXEMID_LOWERVALUE_SHOAL_FISH     = 0b0101_0000_00000000;	// 20480  group 5/0/0
	public static final int LEXEMID_LOWERVALUE_HERRING_ORDER  = 0b0101_0001_00000000;	// 20736  order 5/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_HERRING        = 0b0101_0001_00000001;	// 20737  species 5/1/1
	public static final int LEXEMID_LOWERVALUE_SARDINE        = 0b0101_0001_00000010;	// 20738  species 5/1/2
	public static final int LEXEMID_LOWERVALUE_HERRING_SHOAL  = 0b0101_0001_00000011;	// 20739  species 5/1/3
	public static final int LEXEMID_LOWERVALUE_SPRAT          = 0b0101_0001_00000100;	// 20740  species 5/1/4
	public static final int LEXEMID_LOWERVALUE_ANCHOVY        = 0b0101_0001_00000101;	// 20741  species 5/1/5
	public static final int LEXEMID_LOWERVALUE_SHAD           = 0b0101_0001_00000110;	// 20742  species 5/1/6
	public static final int LEXEMID_LOWERVALUE_MACKEREL_ORDER = 0b0101_0010_00000000;	// 20992  order 5/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_MACKEREL       = 0b0101_0010_00000001;	// 20993  species 5/2/1
	public static final int LEXEMID_LOWERVALUE_HORSE_MACKEREL = 0b0101_0010_00000010;	// 20994  species 5/2/2
	public static final int LEXEMID_LOWERVALUE_GARFISH_ORDER  = 0b0101_0011_00000000;	// 21248  order 5/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_GARFISH        = 0b0101_0011_00000001;	// 21249  species 5/3/1

	// group 6
	public static final int LEXEMID_LOWERVALUE_GROUND_FISH    = 0b0110_0000_00000000;	// 24576  group 6/0/0
	public static final int LEXEMID_LOWERVALUE_COD_ORDER      = 0b0110_0001_00000000;	// 24832  order 6/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_COD            = 0b0110_0001_00000001;	// 24833  species 6/1/1
	public static final int LEXEMID_LOWERVALUE_HADDOCK        = 0b0110_0001_00000010;	// 24834  species 6/1/2
	public static final int LEXEMID_LOWERVALUE_POLLOCK        = 0b0110_0001_00000011;	// 24835  species 6/1/3
	public static final int LEXEMID_LOWERVALUE_WHITING        = 0b0110_0001_00000100;	// 24836  species 6/1/4
	public static final int LEXEMID_LOWERVALUE_HAKE           = 0b0110_0001_00000101;	// 24837  species 6/1/5
	public static final int LEXEMID_LOWERVALUE_FLATFISH       = 0b0110_0010_00000000;	// 25088  order 6/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_PLAICE         = 0b0110_0010_00000001;	// 25089  species 6/2/1
	public static final int LEXEMID_LOWERVALUE_FLOUNDER       = 0b0110_0010_00000010;	// 25090  species 6/2/2
	public static final int LEXEMID_LOWERVALUE_SOLE           = 0b0110_0010_00000011;	// 25091  species 6/2/3
	public static final int LEXEMID_LOWERVALUE_TURBOT         = 0b0110_0010_00000100;	// 25092  species 6/2/4
	public static final int LEXEMID_LOWERVALUE_HALIBUT        = 0b0110_0010_00000101;	// 25093  species 6/2/5
	public static final int LEXEMID_LOWERVALUE_MONKFISH_ORDER = 0b0110_0011_00000000;	// 25344  order 6/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_MONKFISH       = 0b0110_0011_00000001;	// 25345  species 6/3/1

	// group 7
	public static final int LEXEMID_LOWERVALUE_BIG_FISH        = 0b0111_0000_00000000;	// 28672  group 7/0/0
	public static final int LEXEMID_LOWERVALUE_TUNA_ORDER      = 0b0111_0001_00000000;	// 28928  order 7/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_TUNA            = 0b0111_0001_00000001;	// 28929  species 7/1/1
	public static final int LEXEMID_LOWERVALUE_BONITO          = 0b0111_0001_00000010;	// 28930  species 7/1/2
	public static final int LEXEMID_LOWERVALUE_SWORDFISH_ORDER = 0b0111_0010_00000000;	// 29184  order 7/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_SWORDFISH       = 0b0111_0010_00000001;	// 29185  species 7/2/1
	public static final int LEXEMID_LOWERVALUE_MARLIN          = 0b0111_0010_00000010;	// 29186  species 7/2/2
	public static final int LEXEMID_LOWERVALUE_SAILFISH        = 0b0111_0010_00000011;	// 29187  species 7/2/3

	// group 8
	public static final int LEXEMID_LOWERVALUE_SHARK             = 0b1000_0000_00000000;	// 32768  group 8/0/0
	public static final int LEXEMID_LOWERVALUE_SHARK_ORDER       = 0b1000_0001_00000000;	// 33024  order 8/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_BLUE_SHARK        = 0b1000_0001_00000001;	// 33025  species 8/1/1
	public static final int LEXEMID_LOWERVALUE_BASKING_SHARK     = 0b1000_0001_00000010;	// 33026  species 8/1/2
	public static final int LEXEMID_LOWERVALUE_GREAT_WHITE_SHARK = 0b1000_0001_00000011;	// 33027  species 8/1/3
	public static final int LEXEMID_LOWERVALUE_HAMMERHEAD_SHARK  = 0b1000_0001_00000100;	// 33028  species 8/1/4
	public static final int LEXEMID_LOWERVALUE_SPINY_DOGFISH     = 0b1000_0001_00000101;	// 33029  species 8/1/5
	public static final int LEXEMID_LOWERVALUE_WHALE_SHARK       = 0b1000_0001_00000110;	// 33030  species 8/1/6
	public static final int LEXEMID_LOWERVALUE_RAY               = 0b1000_0010_00000000;	// 33280  order 8/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_THORNBACK_RAY     = 0b1000_0010_00000001;	// 33281  species 8/2/1
	public static final int LEXEMID_LOWERVALUE_ELECTRIC_RAY      = 0b1000_0010_00000010;	// 33282  species 8/2/2
	public static final int LEXEMID_LOWERVALUE_MANTA_RAY         = 0b1000_0010_00000011;	// 33283  species 8/2/3
	public static final int LEXEMID_LOWERVALUE_STINGRAY          = 0b1000_0010_00000100;	// 33284  species 8/2/4

	// group 9
	public static final int LEXEMID_LOWERVALUE_EXOTIC_FISH        = 0b1001_0000_00000000;	// 36864  group 9/0/0
	public static final int LEXEMID_LOWERVALUE_PIRANHA_ORDER      = 0b1001_0001_00000000;	// 37120  order 9/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_PIRANHA            = 0b1001_0001_00000001;	// 37121  species 9/1/1
	public static final int LEXEMID_LOWERVALUE_PUFFERFISH_ORDER   = 0b1001_0010_00000000;	// 37376  order 9/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_PUFFERFISH         = 0b1001_0010_00000001;	// 37377  species 9/2/1
	public static final int LEXEMID_LOWERVALUE_CLOWNFISH_ORDER    = 0b1001_0011_00000000;	// 37632  order 9/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_CLOWNFISH          = 0b1001_0011_00000001;	// 37633  species 9/3/1
	public static final int LEXEMID_LOWERVALUE_SEAHORSE_ORDER     = 0b1001_0100_00000000;	// 37888  order 9/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_SEAHORSE           = 0b1001_0100_00000001;	// 37889  species 9/4/1
	public static final int LEXEMID_LOWERVALUE_FLYING_FISH_ORDER  = 0b1001_0101_00000000;	// 38144  order 9/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_FLYING_FISH        = 0b1001_0101_00000001;	// 38145  species 9/5/1
	public static final int LEXEMID_LOWERVALUE_ELECTRIC_EEL_ORDER = 0b1001_0110_00000000;	// 38400  order 9/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_ELECTRIC_EEL       = 0b1001_0110_00000001;	// 38401  species 9/6/1
	public static final int LEXEMID_LOWERVALUE_SUNFISH            = 0b1001_0111_00000000;	// 38656  order 9/7/0, without a class
	public static final int LEXEMID_LOWERVALUE_OCEAN_SUNFISH      = 0b1001_0111_00000001;	// 38657  species 9/7/1
}
