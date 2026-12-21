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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The grouping numbers of the reptiles (praefix 520, lexem id higher value 24): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognReptile {

	private SognReptile() {
	}

	public static final int GROUPING_NUMBER_ALL_REPTILES          = 0b00000010_00001000_1111_1111_11111111;	// 34144255  family
	public static final int GROUPING_NUMBER_ALL_SNAKE             = 0b00000010_00001000_0001_1111_11111111;	// 34086911  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_LIZARD            = 0b00000010_00001000_0010_1111_11111111;	// 34091007  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_TURTLE            = 0b00000010_00001000_0011_1111_11111111;	// 34095103  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_CROCODILE         = 0b00000010_00001000_0100_1111_11111111;	// 34099199  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_GRASS_SNAKE_ORDER = 0b00000010_00001000_0001_0001_11111111;	// 34083327  order 1/1/0
	public static final int GROUPING_NUMBER_ALL_ADDER_ORDER       = 0b00000010_00001000_0001_0010_11111111;	// 34083583  order 1/2/0
	public static final int GROUPING_NUMBER_ALL_PYTHON_ORDER      = 0b00000010_00001000_0001_0011_11111111;	// 34083839  order 1/3/0
	public static final int GROUPING_NUMBER_ALL_COBRA_ORDER       = 0b00000010_00001000_0001_0100_11111111;	// 34084095  order 1/4/0
	public static final int GROUPING_NUMBER_ALL_LIZARD_ORDER      = 0b00000010_00001000_0010_0001_11111111;	// 34087423  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_GECKO_ORDER       = 0b00000010_00001000_0010_0010_11111111;	// 34087679  order 2/2/0
	public static final int GROUPING_NUMBER_ALL_IGUANA_ORDER      = 0b00000010_00001000_0010_0011_11111111;	// 34087935  order 2/3/0
	public static final int GROUPING_NUMBER_ALL_MONITOR           = 0b00000010_00001000_0010_0100_11111111;	// 34088191  order 2/4/0
	public static final int GROUPING_NUMBER_ALL_SLOW_WORM_ORDER   = 0b00000010_00001000_0010_0101_11111111;	// 34088447  order 2/5/0
	public static final int GROUPING_NUMBER_ALL_CHAMELEON_ORDER   = 0b00000010_00001000_0010_0110_11111111;	// 34088703  order 2/6/0
	public static final int GROUPING_NUMBER_ALL_TORTOISE_ORDER    = 0b00000010_00001000_0011_0001_11111111;	// 34091519  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_TERRAPIN          = 0b00000010_00001000_0011_0010_11111111;	// 34091775  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_SEA_TURTLE        = 0b00000010_00001000_0011_0011_11111111;	// 34092031  order 3/3/0
	public static final int GROUPING_NUMBER_ALL_CROCODILE_ORDER   = 0b00000010_00001000_0100_0001_11111111;	// 34095615  order 4/1/0
	public static final int GROUPING_NUMBER_ALL_ALLIGATOR_ORDER   = 0b00000010_00001000_0100_0010_11111111;	// 34095871  order 4/2/0
	public static final int GROUPING_NUMBER_ALL_GHARIAL_ORDER     = 0b00000010_00001000_0100_0011_11111111;	// 34096127  order 4/3/0

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_REPTILES,
			GROUPING_NUMBER_ALL_SNAKE,
			GROUPING_NUMBER_ALL_LIZARD,
			GROUPING_NUMBER_ALL_TURTLE,
			GROUPING_NUMBER_ALL_CROCODILE,
			GROUPING_NUMBER_ALL_GRASS_SNAKE_ORDER,
			GROUPING_NUMBER_ALL_ADDER_ORDER,
			GROUPING_NUMBER_ALL_PYTHON_ORDER,
			GROUPING_NUMBER_ALL_COBRA_ORDER,
			GROUPING_NUMBER_ALL_LIZARD_ORDER,
			GROUPING_NUMBER_ALL_GECKO_ORDER,
			GROUPING_NUMBER_ALL_IGUANA_ORDER,
			GROUPING_NUMBER_ALL_MONITOR,
			GROUPING_NUMBER_ALL_SLOW_WORM_ORDER,
			GROUPING_NUMBER_ALL_CHAMELEON_ORDER,
			GROUPING_NUMBER_ALL_TORTOISE_ORDER,
			GROUPING_NUMBER_ALL_TERRAPIN,
			GROUPING_NUMBER_ALL_SEA_TURTLE,
			GROUPING_NUMBER_ALL_CROCODILE_ORDER,
			GROUPING_NUMBER_ALL_ALLIGATOR_ORDER,
			GROUPING_NUMBER_ALL_GHARIAL_ORDER));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_REPTILES));

	// group 1
	public static final int LEXEMID_LOWERVALUE_SNAKE             = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_GRASS_SNAKE_ORDER = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GRASS_SNAKE       = 0b0001_0001_00000001;	// 4353  species 1/1/1
	public static final int LEXEMID_LOWERVALUE_SMOOTH_SNAKE      = 0b0001_0001_00000010;	// 4354  species 1/1/2
	public static final int LEXEMID_LOWERVALUE_AESCULAPIAN_SNAKE = 0b0001_0001_00000011;	// 4355  species 1/1/3
	public static final int LEXEMID_LOWERVALUE_DICE_SNAKE        = 0b0001_0001_00000100;	// 4356  species 1/1/4
	public static final int LEXEMID_LOWERVALUE_ADDER_ORDER       = 0b0001_0010_00000000;	// 4608  order 1/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_ADDER             = 0b0001_0010_00000001;	// 4609  species 1/2/1
	public static final int LEXEMID_LOWERVALUE_ASP_VIPER         = 0b0001_0010_00000010;	// 4610  species 1/2/2
	public static final int LEXEMID_LOWERVALUE_HORNED_VIPER      = 0b0001_0010_00000011;	// 4611  species 1/2/3
	public static final int LEXEMID_LOWERVALUE_PYTHON_ORDER      = 0b0001_0011_00000000;	// 4864  order 1/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_PYTHON            = 0b0001_0011_00000001;	// 4865  species 1/3/1
	public static final int LEXEMID_LOWERVALUE_BOA_CONSTRICTOR   = 0b0001_0011_00000010;	// 4866  species 1/3/2
	public static final int LEXEMID_LOWERVALUE_ANACONDA          = 0b0001_0011_00000011;	// 4867  species 1/3/3
	public static final int LEXEMID_LOWERVALUE_COBRA_ORDER       = 0b0001_0100_00000000;	// 5120  order 1/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_COBRA             = 0b0001_0100_00000001;	// 5121  species 1/4/1
	public static final int LEXEMID_LOWERVALUE_BLACK_MAMBA       = 0b0001_0100_00000010;	// 5122  species 1/4/2
	public static final int LEXEMID_LOWERVALUE_CORAL_SNAKE       = 0b0001_0100_00000011;	// 5123  species 1/4/3

	// group 2
	public static final int LEXEMID_LOWERVALUE_LIZARD          = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_LIZARD_ORDER    = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_SAND_LIZARD     = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_WALL_LIZARD     = 0b0010_0001_00000010;	// 8450  species 2/1/2
	public static final int LEXEMID_LOWERVALUE_GREEN_LIZARD    = 0b0010_0001_00000011;	// 8451  species 2/1/3
	public static final int LEXEMID_LOWERVALUE_COMMON_LIZARD   = 0b0010_0001_00000100;	// 8452  species 2/1/4
	public static final int LEXEMID_LOWERVALUE_GECKO_ORDER     = 0b0010_0010_00000000;	// 8704  order 2/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_GECKO           = 0b0010_0010_00000001;	// 8705  species 2/2/1
	public static final int LEXEMID_LOWERVALUE_IGUANA_ORDER    = 0b0010_0011_00000000;	// 8960  order 2/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_IGUANA          = 0b0010_0011_00000001;	// 8961  species 2/3/1
	public static final int LEXEMID_LOWERVALUE_MONITOR         = 0b0010_0100_00000000;	// 9216  order 2/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_MONITOR_LIZARD  = 0b0010_0100_00000001;	// 9217  species 2/4/1
	public static final int LEXEMID_LOWERVALUE_KOMODO_DRAGON   = 0b0010_0100_00000010;	// 9218  species 2/4/2
	public static final int LEXEMID_LOWERVALUE_SLOW_WORM_ORDER = 0b0010_0101_00000000;	// 9472  order 2/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_SLOW_WORM       = 0b0010_0101_00000001;	// 9473  species 2/5/1
	public static final int LEXEMID_LOWERVALUE_CHAMELEON_ORDER = 0b0010_0110_00000000;	// 9728  order 2/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_CHAMELEON       = 0b0010_0110_00000001;	// 9729  species 2/6/1

	// group 3
	public static final int LEXEMID_LOWERVALUE_TURTLE             = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_TORTOISE_ORDER     = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_TORTOISE           = 0b0011_0001_00000001;	// 12545  species 3/1/1
	public static final int LEXEMID_LOWERVALUE_GIANT_TORTOISE     = 0b0011_0001_00000010;	// 12546  species 3/1/2
	public static final int LEXEMID_LOWERVALUE_TERRAPIN           = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_POND_TURTLE        = 0b0011_0010_00000001;	// 12801  species 3/2/1
	public static final int LEXEMID_LOWERVALUE_SEA_TURTLE         = 0b0011_0011_00000000;	// 13056  order 3/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_LOGGERHEAD_TURTLE  = 0b0011_0011_00000001;	// 13057  species 3/3/1
	public static final int LEXEMID_LOWERVALUE_GREEN_SEA_TURTLE   = 0b0011_0011_00000010;	// 13058  species 3/3/2
	public static final int LEXEMID_LOWERVALUE_LEATHERBACK_TURTLE = 0b0011_0011_00000011;	// 13059  species 3/3/3

	// group 4
	public static final int LEXEMID_LOWERVALUE_CROCODILE           = 0b0100_0000_00000000;	// 16384  group 4/0/0
	public static final int LEXEMID_LOWERVALUE_CROCODILE_ORDER     = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_NILE_CROCODILE      = 0b0100_0001_00000001;	// 16641  species 4/1/1
	public static final int LEXEMID_LOWERVALUE_SALTWATER_CROCODILE = 0b0100_0001_00000010;	// 16642  species 4/1/2
	public static final int LEXEMID_LOWERVALUE_ALLIGATOR_ORDER     = 0b0100_0010_00000000;	// 16896  order 4/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_ALLIGATOR           = 0b0100_0010_00000001;	// 16897  species 4/2/1
	public static final int LEXEMID_LOWERVALUE_CAIMAN              = 0b0100_0010_00000010;	// 16898  species 4/2/2
	public static final int LEXEMID_LOWERVALUE_GHARIAL_ORDER       = 0b0100_0011_00000000;	// 17152  order 4/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_GHARIAL             = 0b0100_0011_00000001;	// 17153  species 4/3/1
}
