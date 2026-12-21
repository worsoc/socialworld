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
 * The grouping numbers of the amphibians (praefix 528, lexem id higher value 25): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognAmphibian {

	private SognAmphibian() {
	}

	public static final int GROUPING_NUMBER_ALL_AMPHIBIANS      = 0b00000010_00010000_1111_1111_11111111;	// 34668543  family
	public static final int GROUPING_NUMBER_ALL_FROG            = 0b00000010_00010000_0001_1111_11111111;	// 34611199  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_NEWT            = 0b00000010_00010000_0010_1111_11111111;	// 34615295  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_CAECILIAN       = 0b00000010_00010000_0011_1111_11111111;	// 34619391  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_FROG_ORDER      = 0b00000010_00010000_0001_0001_11111111;	// 34607615  order 1/1/0
	public static final int GROUPING_NUMBER_ALL_TOAD            = 0b00000010_00010000_0001_0010_11111111;	// 34607871  order 1/2/0
	public static final int GROUPING_NUMBER_ALL_NEWT_ORDER      = 0b00000010_00010000_0010_0001_11111111;	// 34611711  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_SALAMANDER      = 0b00000010_00010000_0010_0010_11111111;	// 34611967  order 2/2/0
	public static final int GROUPING_NUMBER_ALL_CAECILIAN_ORDER = 0b00000010_00010000_0011_0001_11111111;	// 34615807  order 3/1/0

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_AMPHIBIANS,
			GROUPING_NUMBER_ALL_FROG,
			GROUPING_NUMBER_ALL_NEWT,
			GROUPING_NUMBER_ALL_CAECILIAN,
			GROUPING_NUMBER_ALL_FROG_ORDER,
			GROUPING_NUMBER_ALL_TOAD,
			GROUPING_NUMBER_ALL_NEWT_ORDER,
			GROUPING_NUMBER_ALL_SALAMANDER,
			GROUPING_NUMBER_ALL_CAECILIAN_ORDER));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_AMPHIBIANS));

	// group 1
	public static final int LEXEMID_LOWERVALUE_FROG              = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_FROG_ORDER        = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_COMMON_FROG       = 0b0001_0001_00000001;	// 4353  species 1/1/1
	public static final int LEXEMID_LOWERVALUE_TREE_FROG         = 0b0001_0001_00000010;	// 4354  species 1/1/2
	public static final int LEXEMID_LOWERVALUE_EDIBLE_FROG       = 0b0001_0001_00000011;	// 4355  species 1/1/3
	public static final int LEXEMID_LOWERVALUE_MOOR_FROG         = 0b0001_0001_00000100;	// 4356  species 1/1/4
	public static final int LEXEMID_LOWERVALUE_POISON_DART_FROG  = 0b0001_0001_00000101;	// 4357  species 1/1/5
	public static final int LEXEMID_LOWERVALUE_BULLFROG          = 0b0001_0001_00000110;	// 4358  species 1/1/6
	public static final int LEXEMID_LOWERVALUE_TOAD              = 0b0001_0010_00000000;	// 4608  order 1/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_COMMON_TOAD       = 0b0001_0010_00000001;	// 4609  species 1/2/1
	public static final int LEXEMID_LOWERVALUE_NATTERJACK_TOAD   = 0b0001_0010_00000010;	// 4610  species 1/2/2
	public static final int LEXEMID_LOWERVALUE_MIDWIFE_TOAD      = 0b0001_0010_00000011;	// 4611  species 1/2/3
	public static final int LEXEMID_LOWERVALUE_CANE_TOAD         = 0b0001_0010_00000100;	// 4612  species 1/2/4
	public static final int LEXEMID_LOWERVALUE_FIRE_BELLIED_TOAD = 0b0001_0010_00000101;	// 4613  species 1/2/5

	// group 2
	public static final int LEXEMID_LOWERVALUE_NEWT               = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_NEWT_ORDER         = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_SMOOTH_NEWT        = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_GREAT_CRESTED_NEWT = 0b0010_0001_00000010;	// 8450  species 2/1/2
	public static final int LEXEMID_LOWERVALUE_ALPINE_NEWT        = 0b0010_0001_00000011;	// 8451  species 2/1/3
	public static final int LEXEMID_LOWERVALUE_SALAMANDER         = 0b0010_0010_00000000;	// 8704  order 2/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_FIRE_SALAMANDER    = 0b0010_0010_00000001;	// 8705  species 2/2/1
	public static final int LEXEMID_LOWERVALUE_ALPINE_SALAMANDER  = 0b0010_0010_00000010;	// 8706  species 2/2/2
	public static final int LEXEMID_LOWERVALUE_AXOLOTL            = 0b0010_0010_00000011;	// 8707  species 2/2/3
	public static final int LEXEMID_LOWERVALUE_GIANT_SALAMANDER   = 0b0010_0010_00000100;	// 8708  species 2/2/4

	// group 3
	public static final int LEXEMID_LOWERVALUE_CAECILIAN        = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_CAECILIAN_ORDER  = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_RINGED_CAECILIAN = 0b0011_0001_00000001;	// 12545  species 3/1/1
}
