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
 * The grouping numbers of the birds (praefix 514, lexem id higher value 22): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognBird {

	private SognBird() {
	}

	public static final int GROUPING_NUMBER_ALL_BIRDS             = 0b00000010_00000010_1111_1111_11111111;	// 33751039  family
	public static final int GROUPING_NUMBER_ALL_PALAEOGNATHAE     = 0b00000010_00000010_0001_1111_11111111;	// 33693695  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_STRISORES         = 0b00000010_00000010_0010_1111_11111111;	// 33697791  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_GALLOANSERAE      = 0b00000010_00000010_0011_1111_11111111;	// 33701887  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_AEQUORLITHORNIHES = 0b00000010_00000010_0100_1111_11111111;	// 33705983  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_RAPTORS           = 0b00000010_00000010_0101_1111_11111111;	// 33710079  group 5/0/0
	public static final int GROUPING_NUMBER_ALL_CORACIIMORPHAE    = 0b00000010_00000010_0110_1111_11111111;	// 33714175  group 6/0/0
	public static final int GROUPING_NUMBER_ALL_COLUMBAVES        = 0b00000010_00000010_0111_1111_11111111;	// 33718271  group 7/0/0
	public static final int GROUPING_NUMBER_ALL_PASSERIFORMES     = 0b00000010_00000010_1000_1111_11111111;	// 33722367  group 8/0/0
	public static final int GROUPING_NUMBER_ALL_GRUIFORMES        = 0b00000010_00000010_1001_1111_11111111;	// 33726463  group 9/0/0
	public static final int GROUPING_NUMBER_ALL_PSITTACIFORMES    = 0b00000010_00000010_1010_1111_11111111;	// 33730559  group 10/0/0
	public static final int GROUPING_NUMBER_ALL_GALLIFORMES       = 0b00000010_00000010_0011_0001_11111111;	// 33698303  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_ANSERIFORMES      = 0b00000010_00000010_0011_0010_11111111;	// 33698559  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_ACCIPITRIFORMES   = 0b00000010_00000010_0101_0001_11111111;	// 33706495  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_STRIGIFORMES      = 0b00000010_00000010_0101_0010_11111111;	// 33706751  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_FALCONIFORMES     = 0b00000010_00000010_0101_0011_11111111;	// 33707007  order 5/3/0
	public static final int GROUPING_NUMBER_ALL_OTIDIMORPHAE      = 0b00000010_00000010_0111_0001_11111111;	// 33714687  order 7/1/0
	public static final int GROUPING_NUMBER_ALL_COLUMBIMORPHAE    = 0b00000010_00000010_0111_0010_11111111;	// 33714943  order 7/2/0
	public static final int GROUPING_NUMBER_ALL_SUBOSCINES        = 0b00000010_00000010_1000_0001_11111111;	// 33718783  order 8/1/0
	public static final int GROUPING_NUMBER_ALL_OSCINES           = 0b00000010_00000010_1000_0010_11111111;	// 33719039  order 8/2/0

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_BIRDS,
			GROUPING_NUMBER_ALL_PALAEOGNATHAE,
			GROUPING_NUMBER_ALL_STRISORES,
			GROUPING_NUMBER_ALL_GALLOANSERAE,
			GROUPING_NUMBER_ALL_AEQUORLITHORNIHES,
			GROUPING_NUMBER_ALL_RAPTORS,
			GROUPING_NUMBER_ALL_CORACIIMORPHAE,
			GROUPING_NUMBER_ALL_COLUMBAVES,
			GROUPING_NUMBER_ALL_PASSERIFORMES,
			GROUPING_NUMBER_ALL_GRUIFORMES,
			GROUPING_NUMBER_ALL_PSITTACIFORMES,
			GROUPING_NUMBER_ALL_GALLIFORMES,
			GROUPING_NUMBER_ALL_ANSERIFORMES,
			GROUPING_NUMBER_ALL_ACCIPITRIFORMES,
			GROUPING_NUMBER_ALL_STRIGIFORMES,
			GROUPING_NUMBER_ALL_FALCONIFORMES,
			GROUPING_NUMBER_ALL_OTIDIMORPHAE,
			GROUPING_NUMBER_ALL_COLUMBIMORPHAE,
			GROUPING_NUMBER_ALL_SUBOSCINES,
			GROUPING_NUMBER_ALL_OSCINES));

	// group 1
	public static final int LEXEMID_LOWERVALUE_PALAEOGNATHAE    = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_STRUTHIONIFORMES = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_OSTRICH          = 0b0001_0001_00000001;	// 4353  species 1/1/1

	// group 2
	public static final int LEXEMID_LOWERVALUE_STRISORES = 0b0010_0000_00000000;	// 8192  group 2/0/0

	// group 3
	public static final int LEXEMID_LOWERVALUE_GALLOANSERAE = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_GALLIFORMES  = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_ANSERIFORMES = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class

	// group 4
	public static final int LEXEMID_LOWERVALUE_AEQUORLITHORNIHES = 0b0100_0000_00000000;	// 16384  group 4/0/0
	public static final int LEXEMID_LOWERVALUE_CICONIIFORMES     = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_STORK             = 0b0100_0001_00000001;	// 16641  species 4/1/1

	// group 5
	public static final int LEXEMID_LOWERVALUE_RAPTOR          = 0b0101_0000_00000000;	// 20480  group 5/0/0
	public static final int LEXEMID_LOWERVALUE_ACCIPITRIFORMES = 0b0101_0001_00000000;	// 20736  order 5/1/0
	public static final int LEXEMID_LOWERVALUE_STRIGIFORMES    = 0b0101_0010_00000000;	// 20992  order 5/2/0
	public static final int LEXEMID_LOWERVALUE_FALCONIFORMES   = 0b0101_0011_00000000;	// 21248  order 5/3/0

	// group 6
	public static final int LEXEMID_LOWERVALUE_CORACIIMORPHAE = 0b0110_0000_00000000;	// 24576  group 6/0/0

	// group 7
	public static final int LEXEMID_LOWERVALUE_COLUMBAVES     = 0b0111_0000_00000000;	// 28672  group 7/0/0
	public static final int LEXEMID_LOWERVALUE_OTIDIMORPHAE   = 0b0111_0001_00000000;	// 28928  order 7/1/0
	public static final int LEXEMID_LOWERVALUE_COLUMBIMORPHAE = 0b0111_0010_00000000;	// 29184  order 7/2/0

	// group 8
	public static final int LEXEMID_LOWERVALUE_PASSERIFORMES = 0b1000_0000_00000000;	// 32768  group 8/0/0
	public static final int LEXEMID_LOWERVALUE_SUBOSCINES    = 0b1000_0001_00000000;	// 33024  order 8/1/0
	public static final int LEXEMID_LOWERVALUE_OSCINES       = 0b1000_0010_00000000;	// 33280  order 8/2/0

	// group 9
	public static final int LEXEMID_LOWERVALUE_GRUIFORMES = 0b1001_0000_00000000;	// 36864  group 9/0/0

	// group 10
	public static final int LEXEMID_LOWERVALUE_PSITTACIFORMES = 0b1010_0000_00000000;	// 40960  group 10/0/0
}
