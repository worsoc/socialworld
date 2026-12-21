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
 * The praefixes of the kinds and classes of objects, the higher values of the lexem ids and the grouping numbers of
 * the top level ("all objects", "all animals" ..., also the unions such as "animals and items", which means the
 * objects that are animals or items) (animal plan C3, 2026-12-21). Until then part of GroupingOfSimulationObjects.
 */
public final class GroupingPraefix {

	private GroupingPraefix() {
	}

	/***************************************************************************************************
	 * 	grouping numbers of the top level
	 ***************************************************************************************************/

	public static final int GROUPING_NUMBER_ALL_OBJECTS = 0b01111110111111111111111111111111;	// 2130706431
	public static final int GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS 	= 0b00001010111111111111111111111111;	// 184549375
	public static final int GROUPING_NUMBER_ALL_PLANTS_AND_ITEMS 	= 0b00001100111111111111111111111111;	// 218103807
	public static final int GROUPING_NUMBER_ALL_ANIMALS 			= 0b00000010111111111111111111111111;	// 50331647
	public static final int GROUPING_NUMBER_ALL_PLANTS 				= 0b00000100111111111111111111111111;	// 83886079
	public static final int GROUPING_NUMBER_ALL_ITEMS 				= 0b00001000111111111111111111111111;	// 150994943
	public static final int GROUPING_NUMBER_ALL_GODS 				= 0b00010000111111111111111111111111;	// 285212671
	public static final int GROUPING_NUMBER_ALL_MAGICS 				= 0b00100000111111111111111111111111;	// 553648127

	/** The grouping numbers of the top level, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_OBJECTS,
			GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS,
			GROUPING_NUMBER_ALL_PLANTS_AND_ITEMS,
			GROUPING_NUMBER_ALL_ANIMALS,
			GROUPING_NUMBER_ALL_PLANTS,
			GROUPING_NUMBER_ALL_ITEMS,
			GROUPING_NUMBER_ALL_GODS,
			GROUPING_NUMBER_ALL_MAGICS));

	/***************************************************************************************************
	 * 	grouping number praefixes
	 ***************************************************************************************************/

	public static final int GROUPING_NUMBER_PRAEFIX_NOSIMOBJ			 = 0b0000000000000000; // 	0
	public static final int GROUPING_NUMBER_PRAEFIX_MAMMAL		 		= 0b0000001000000001; // 	513
	public static final int GROUPING_NUMBER_PRAEFIX_BIRD		 		= 0b0000001000000010; // 	514
	public static final int GROUPING_NUMBER_PRAEFIX_FISH		 		= 0b0000001000000100; // 	516
	public static final int GROUPING_NUMBER_PRAEFIX_REPTILE	 			= 0b0000001000001000; // 	520
	public static final int GROUPING_NUMBER_PRAEFIX_AMPHIBIAN	 		= 0b0000001000010000; // 	528
	// animal plan G2 (2026-12-21): the last three animal classes; the class byte of the animals is full with them
	public static final int GROUPING_NUMBER_PRAEFIX_INSECT	 			= 0b0000001000100000; // 	544
	public static final int GROUPING_NUMBER_PRAEFIX_INVERTEBRATE		= 0b0000001001000000; // 	576
	public static final int GROUPING_NUMBER_PRAEFIX_MYTHICAL_CREATURE	= 0b0000001010000000; // 	640
	public static final int GROUPING_NUMBER_PRAEFIX_TREE		 		= 0b0000010000000001; // 	1025
	public static final int GROUPING_NUMBER_PRAEFIX_FLOWER	 			= 0b0000010000000010; // 	1026
	public static final int GROUPING_NUMBER_PRAEFIX_LIQUID		 		= 0b0000100000000001; // 	2049
	public static final int GROUPING_NUMBER_PRAEFIX_SOLID		 		= 0b0000100000000010; // 	2050
	public static final int GROUPING_NUMBER_PRAEFIX_ANIMALPART	 		= 0b0000100000000100; // 	2052
	public static final int GROUPING_NUMBER_PRAEFIX_PLANTPART		 	= 0b0000100000001000; // 	2056
	public static final int GROUPING_NUMBER_PRAEFIX_EATABLE		 		= 0b0000100000010000; // 	2064
	public static final int GROUPING_NUMBER_PRAEFIX_HUMANCRAFTED	 	= 0b0000100000100000; // 	2080

	/***************************************************************************************************
	 * 	lexem id higher values
	 ***************************************************************************************************/

	public static final int RANGE_FOR_LOWER_VALUE = 100000;
	public static final short LEXEMID_HIGHERVALUE_IGNORE			= 0;
	public static final short LEXEMID_HIGHERVALUE_ANIMAL			= 20;
	public static final short LEXEMID_HIGHERVALUE_MAMMAL			= 21;
	public static final short LEXEMID_HIGHERVALUE_BIRD				= 22;
	public static final short LEXEMID_HIGHERVALUE_FISH				= 23;
	public static final short LEXEMID_HIGHERVALUE_REPTILE			= 24;
	public static final short LEXEMID_HIGHERVALUE_AMPHIBIAN			= 25;
	public static final short LEXEMID_HIGHERVALUE_INSECT			= 26;
	public static final short LEXEMID_HIGHERVALUE_INVERTEBRATE		= 27;
	public static final short LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE	= 28;
	public static final short LEXEMID_HIGHERVALUE_PLANT			 	= 30;
	public static final short LEXEMID_HIGHERVALUE_TREE			 	= 31;
	public static final short LEXEMID_HIGHERVALUE_FLOWER		 	= 32;
	public static final short LEXEMID_HIGHERVALUE_ITEM			 	= 40;
	public static final short LEXEMID_HIGHERVALUE_LIQUID		 	= 41;
	public static final short LEXEMID_HIGHERVALUE_SOLID		 		= 42;
	public static final short LEXEMID_HIGHERVALUE_ANIMALPART		= 43;
	public static final short LEXEMID_HIGHERVALUE_PLANTPART		 	= 44;
	public static final short LEXEMID_HIGHERVALUE_FOOD		 		= 45;
	public static final short LEXEMID_HIGHERVALUE_HUMANCRAFTED	 	= 46;
	public static final short LEXEMID_HIGHERVALUE_GOD			 	= 50;
	public static final short LEXEMID_HIGHERVALUE_SEA				= 51;
	public static final short LEXEMID_HIGHERVALUE_WEATHER			= 52;
	public static final short LEXEMID_HIGHERVALUE_MAGIC			 	= 60;
	public static final short LEXEMID_HIGHERVALUE_LIGHTNING		 	= 61;
}
