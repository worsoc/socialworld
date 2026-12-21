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
 * The grouping numbers of the mammals (praefix 513, lexem id higher value 21): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognMammal {

	private SognMammal() {
	}

	public static final int GROUPING_NUMBER_ALL_MAMMALS     = 0b00000010_00000001_1111_1111_11111111;	// 33685503  family
	public static final int GROUPING_NUMBER_ALL_MARSUPIALS  = 0b00000010_00000001_0001_1111_11111111;	// 33628159  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_PRIMATES    = 0b00000010_00000001_0010_1111_11111111;	// 33632255  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_RODENTS     = 0b00000010_00000001_0011_1111_11111111;	// 33636351  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_BATS        = 0b00000010_00000001_0100_1111_11111111;	// 33640447  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_PREDATORS   = 0b00000010_00000001_0101_1111_11111111;	// 33644543  group 5/0/0
	public static final int GROUPING_NUMBER_ALL_WHALES      = 0b00000010_00000001_0110_1111_11111111;	// 33648639  group 6/0/0
	public static final int GROUPING_NUMBER_ALL_UNGULATES   = 0b00000010_00000001_0111_1111_11111111;	// 33652735  group 7/0/0
	public static final int GROUPING_NUMBER_ALL_ELSEMAMMALS = 0b00000010_00000001_1000_1111_11111111;	// 33656831  group 8/0/0
	public static final int GROUPING_NUMBER_ALL_HOMINIDS    = 0b00000010_00000001_0010_0001_11111111;	// 33628671  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_DOGS        = 0b00000010_00000001_0101_0001_11111111;	// 33640959  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_CATS        = 0b00000010_00000001_0101_0010_11111111;	// 33641215  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_HUMANS      = 0b00000010_00000001_0010_0001_00000001;	// 33628417  species 2/1/1

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_MAMMALS,
			GROUPING_NUMBER_ALL_MARSUPIALS,
			GROUPING_NUMBER_ALL_PRIMATES,
			GROUPING_NUMBER_ALL_RODENTS,
			GROUPING_NUMBER_ALL_BATS,
			GROUPING_NUMBER_ALL_PREDATORS,
			GROUPING_NUMBER_ALL_WHALES,
			GROUPING_NUMBER_ALL_UNGULATES,
			GROUPING_NUMBER_ALL_ELSEMAMMALS,
			GROUPING_NUMBER_ALL_HOMINIDS,
			GROUPING_NUMBER_ALL_DOGS,
			GROUPING_NUMBER_ALL_CATS,
			GROUPING_NUMBER_ALL_HUMANS));

	// group 2
	public static final int LEXEMID_LOWERVALUE_PRIMATE  = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_HOMINIDS = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_HUMAN    = 0b0010_0001_00000001;	// 8449  species 2/1/1

	// group 5
	public static final int LEXEMID_LOWERVALUE_DOG       = 0b0101_0001_00000000;	// 20736  order 5/1/0
	public static final int LEXEMID_LOWERVALUE_HUSKY     = 0b0101_0001_00000001;	// 20737  species 5/1/1
	public static final int LEXEMID_LOWERVALUE_CHIHUAHUA = 0b0101_0001_00000010;	// 20738  species 5/1/2
	public static final int LEXEMID_LOWERVALUE_CAT       = 0b0101_0010_00000000;	// 20992  order 5/2/0, without a class
}
