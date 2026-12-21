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
package org.socialworld.objects;

import org.socialworld.conversation.Lexem;
import org.socialworld.conversation.Word;
import org.socialworld.conversation.Word_Type;
import org.socialworld.core.AllWords;

public final class GroupingOfSimulationObjects {

	private static GroupingOfSimulationObjects instance;
	public static GroupingOfSimulationObjects getInstance() {
		if (instance == null) {
			instance = new GroupingOfSimulationObjects();
		}
		return instance;
	}

	private GroupingOfSimulationObjects() {
		Word word;
		
		
		word = AllWords.findAndGetWord("something", Word_Type.noun);
		if (word != null) LEXEM_SOMETHING = word.getLexem();

		word = AllWords.findAndGetWord("nothing", Word_Type.noun);
		if (word != null) LEXEM_NOTHING = word.getLexem();

	}
	
	public static final String PRAEFIX_SIMOBJECT_GROUPING_NUMBER = "SOGN_";
	
	public static final int RANGE_FOR_LOWER_VALUE = 100000;
	
	public static final int GROUPING_NUMBER_SUFFIX_TEST = 0;

	/***************************************************************************************************
	*
	 * 	grouping number totals
	 *
	 ***************************************************************************************************/
	
	
	public static final int GROUPING_NUMBER_ALL_OBJECTS = 0b01111110111111111111111111111111;	// 2130706431
	
	public static final int GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS 	= 0b00001010111111111111111111111111;	// 184549375
	public static final int GROUPING_NUMBER_ALL_PLANTS_AND_ITEMS 	= 0b00001100111111111111111111111111;	// 218103807
	public static final int GROUPING_NUMBER_ALL_ANIMALS 			= 0b00000010111111111111111111111111;	// 50331647
	public static final int GROUPING_NUMBER_ALL_PLANTS 				= 0b00000100111111111111111111111111;	// 83886079
	public static final int GROUPING_NUMBER_ALL_ITEMS 				= 0b00001000111111111111111111111111;	// 150994943
	public static final int GROUPING_NUMBER_ALL_GODS 				= 0b00010000111111111111111111111111;	// 285212671
	public static final int GROUPING_NUMBER_ALL_MAGICS 				= 0b00100000111111111111111111111111;	// 553648127

	/**************************************************************************	
	*	animals	
	**************************************************************************/	
	
	public static final int GROUPING_NUMBER_ALL_MAMMALS				= 0b00000010000000011111111111111111;	// 33685503
	public static final int GROUPING_NUMBER_ALL_BIRDS				= 0b00000010000000101111111111111111;	// 33751039
	public static final int GROUPING_NUMBER_ALL_FISHS				= 0b00000010000001001111111111111111;	// 33882111

	
	/**************************************************************************	
	*	mammals	
	**************************************************************************/	
	
	public static final int GROUPING_NUMBER_ALL_MARSUPIALS			= 0b00000010_00000001_0001_1111_11111111;	// 33628159  (group 1)
	public static final int GROUPING_NUMBER_ALL_PRIMATES			= 0b00000010_00000001_0010_1111_11111111;	// 33632255  (group 2)
	public static final int GROUPING_NUMBER_ALL_RODENTS				= 0b00000010_00000001_0011_1111_11111111;	// 33636351  (group 3)
	public static final int GROUPING_NUMBER_ALL_BATS				= 0b00000010_00000001_0100_1111_11111111;	// 33640447  (group 4)
	public static final int GROUPING_NUMBER_ALL_PREDATORS			= 0b00000010_00000001_0101_1111_11111111;	// 33644543  (group 5)
	public static final int GROUPING_NUMBER_ALL_WHALES				= 0b00000010_00000001_0110_1111_11111111;	// 33648639  (group 6)
	public static final int GROUPING_NUMBER_ALL_UNGULATES			= 0b00000010_00000001_0111_1111_11111111;	// 33652735  (group 7)
	public static final int GROUPING_NUMBER_ALL_ELSEMAMMALS			= 0b00000010_00000001_1000_1111_11111111;	// 33656831  (group 8)
	
	/**************************************************************************	
	*	primates	
	**************************************************************************/	

	public static final int GROUPING_NUMBER_ALL_HUMANS				= 0b00000010_00000001_0010_0001_11111111;	// 33628671  (group 2, order 1)

	/**************************************************************************	
	*	predators	
	**************************************************************************/	
	
	public static final int GROUPING_NUMBER_ALL_DOGS 				= 0b00000010_00000001_0101_0001_11111111;	// 33640959  (group 5, order 1)
	public static final int GROUPING_NUMBER_ALL_CATS				= 0b00000010_00000001_0101_0010_11111111;	// 33641215  (group 5, order 2)

	
	
	/**************************************************************************	
	*	birds	
	**************************************************************************/	
	
	public static final int GROUPING_NUMBER_ALL_PALAEOGNATHAE		= 0b00000010_00000010_0001_1111_11111111;	// 33693695  (group 1)
	public static final int GROUPING_NUMBER_ALL_STRISORES			= 0b00000010_00000010_0010_1111_11111111;	// 33697791  (group 2)
	public static final int GROUPING_NUMBER_ALL_GALLOANSERAE		= 0b00000010_00000010_0011_1111_11111111;	// 33701887  (group 3)
	public static final int GROUPING_NUMBER_ALL_AEQUORLITHORNIHES	= 0b00000010_00000010_0100_1111_11111111;	// 33705983  (group 4)
	public static final int GROUPING_NUMBER_ALL_RAPTORS				= 0b00000010_00000010_0101_1111_11111111;	// 33710079  (group 5)
	public static final int GROUPING_NUMBER_ALL_CORACIIMORPHAE		= 0b00000010_00000010_0110_1111_11111111;	// 33714175  (group 6)
	public static final int GROUPING_NUMBER_ALL_COLUMBAVES			= 0b00000010_00000010_0111_1111_11111111;	// 33718271  (group 7)
	public static final int GROUPING_NUMBER_ALL_PASSERIFORMES		= 0b00000010_00000010_1000_1111_11111111;	// 33722367  (group 8)
	

	/**************************************************************************	
	*	galloanserae	
	**************************************************************************/	

	public static final int GROUPING_NUMBER_ALL_GRUIFORMES			= 0b00000010_00000010_0011_0001_11111111;	// 33698303  (group 3, order 1)

	/**************************************************************************	
	*	raptors	
	**************************************************************************/	

	public static final int GROUPING_NUMBER_ALL_ACCIPITRIFORMES		= 0b00000010_00000010_0101_0001_11111111;	// 33706495  (group 5, order 1)
	public static final int GROUPING_NUMBER_ALL_STRIGIFORMES		= 0b00000010_00000010_0101_0010_11111111;	// 33706751  (group 5, order 2)
	public static final int GROUPING_NUMBER_ALL_FALCONIFORMES		= 0b00000010_00000010_0101_0011_11111111;	// 33707007  (group 5, order 3)

	/**************************************************************************	
	*	coraciimorphae	
	**************************************************************************/	

	public static final int GROUPING_NUMBER_ALL_PSITTACIFORMES		= 0b00000010_00000010_0110_0001_11111111;	// 33710591  (group 6, order 1)

	/**************************************************************************	
	*	columbavas	
	**************************************************************************/	
	
	public static final int GROUPING_NUMBER_ALL_OTIDIMORPHAE		= 0b00000010_00000010_0111_0001_11111111;	// 33714687  (group 7, order 1)
	public static final int GROUPING_NUMBER_ALL_COLUMBIMORPHAE		= 0b00000010_00000010_0111_0010_11111111;	// 33714943  (group 7, order 2)

	/**************************************************************************	
	*	passeriformes	
	**************************************************************************/	

	public static final int GROUPING_NUMBER_ALL_SUBOSCINES			= 0b00000010_00000010_1000_0001_11111111;	// 33718783  (group 8, order 1)
	public static final int GROUPING_NUMBER_ALL_OSCINES				= 0b00000010_00000010_1000_0010_11111111;	// 33719039  (group 8, order 2)


	
	public static final int GROUPING_NUMBER_ALL_LIQUIDS 			= 0b00001000000000011111111111111111;	// 134348799
	
	
	public static final int GROUPING_NUMBER_ALL_FOODS 				= 0b00001000000100001111111111111111;	// 135331839
	public static final int GROUPING_NUMBER_ALL_FRUITS 				= 0b00001000_00010000_0001_1111_11111111;	// 135274495  (group 1)
	public static final int GROUPING_NUMBER_ALL_VEGGIES 			= 0b00001000_00010000_0010_1111_11111111;	// 135278591  (group 2)
	public static final int GROUPING_NUMBER_ALL_MEATS 				= 0b00001000_00010000_0011_1111_11111111;	// 135282687  (group 3)
	
	
	public static final int GROUPING_NUMBER_ALL_HUMANCRAFTEDS 		= 0b00001000001000001111111111111111;	// 136380415
	
	public static final int GROUPING_NUMBER_ALL_CLOTHES 			= 0b00001000_00100000_0001_1111_11111111;	// 136323071  (group 1)
	public static final int GROUPING_NUMBER_ALL_CAPS 				= 0b00001000_00100000_0001_0001_11111111;	// 136319487  (group 1, order 1)
	public static final int GROUPING_NUMBER_ALL_SHIRTS 				= 0b00001000_00100000_0001_0010_11111111;	// 136319743  (group 1, order 2)
	public static final int GROUPING_NUMBER_ALL_TROUSERS 			= 0b00001000_00100000_0001_0011_11111111;	// 136319999  (group 1, order 3)
	public static final int GROUPING_NUMBER_ALL_SHOES 				= 0b00001000_00100000_0001_0100_11111111;	// 136320255  (group 1, order 4)
	public static final int GROUPING_NUMBER_ALL_SOCKS 				= 0b00001000_00100000_0001_0101_11111111;	// 136320511  (group 1, order 5)
	public static final int GROUPING_NUMBER_ALL_GLOVES 				= 0b00001000_00100000_0001_0110_11111111;	// 136320767  (group 1, order 6)
	

	/***************************************************************************************************
	*
	 * 	grouping number praefixes
	 *
	 ***************************************************************************************************/
	
	public static final int GROUPING_NUMBER_PRAEFIX_NOSIMOBJ			 = 0b0000000000000000; // 	0

	

	public static final int GROUPING_NUMBER_PRAEFIX_MAMMAL		 		= 0b0000001000000001; // 	513
	public static final int GROUPING_NUMBER_PRAEFIX_BIRD		 		= 0b0000001000000010; // 	514
	public static final int GROUPING_NUMBER_PRAEFIX_FISH		 		= 0b0000001000000100; // 	516
	public static final int GROUPING_NUMBER_PRAEFIX_REPTILE	 			= 0b0000001000001000; // 	520
	public static final int GROUPING_NUMBER_PRAEFIX_AMPHIBIAN	 		= 0b0000001000010000; // 	528

	public static final int GROUPING_NUMBER_PRAEFIX_TREE		 		= 0b0000010000000001; // 	1025
	public static final int GROUPING_NUMBER_PRAEFIX_FLOWER	 			= 0b0000010000000010; // 	1026
	
	public static final int GROUPING_NUMBER_PRAEFIX_LIQUID		 		= 0b0000100000000001; // 	2049
	public static final int GROUPING_NUMBER_PRAEFIX_SOLID		 		= 0b0000100000000010; // 	2050
	public static final int GROUPING_NUMBER_PRAEFIX_ANIMALPART	 		= 0b0000100000000100; // 	2052
	public static final int GROUPING_NUMBER_PRAEFIX_PLANTPART		 	= 0b0000100000001000; // 	2056
	public static final int GROUPING_NUMBER_PRAEFIX_EATABLE		 		= 0b0000100000010000; // 	2064
	public static final int GROUPING_NUMBER_PRAEFIX_HUMANCRAFTED	 	= 0b0000100000100000; // 	2080

	/***************************************************************************************************
	*
	 * 	lexem id higher values
	 *
	 ***************************************************************************************************/

	public static final short LEXEMID_HIGHERVALUE_IGNORE			= 0;

	
	public static final short LEXEMID_HIGHERVALUE_ANIMAL			= 20;
	public static final short LEXEMID_HIGHERVALUE_MAMMAL			= 21;
	public static final short LEXEMID_HIGHERVALUE_BIRD				= 22;
	public static final short LEXEMID_HIGHERVALUE_FISH				= 23;
	public static final short LEXEMID_HIGHERVALUE_REPTILE			= 24;
	public static final short LEXEMID_HIGHERVALUE_AMPHIBIAN			= 25;

	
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

	/***************************************************************************************************
	*
	 * 	lexem id lower values  (group number suffix)
	 *
	 ***************************************************************************************************/

	/*
	 * Layout of the lower value (the suffix of a grouping number, 16 bits):
	 *
	 *    bits 12-15   group     counter 1..14
	 *    bits  8-11   order     counter 1..14
	 *    bits  0- 7   species   counter 1..254
	 *
	 * In every field two values are reserved:
	 *    0          = any / not specified: a group has order 0 and species 0, an order has species 0
	 *    all ones   = all (15, 15, 255): used by the grouping numbers "all ..." for the levels below their own
	 *
	 * A concrete class always sits on the species level: group, order and species are real values.
	 * Abstract classes stand for a group (order 0, species 0) or an order (species 0).
	 *
	 * Until 2026-12 the group was coded with one bit each (bits 8-15, 8 groups at most), the order in bits 4-7
	 * and the species in bits 0-3. Membership of a group is checked field by field (see isLowerValueInGroup()),
	 * so a group bit is not needed; several groups are combined by an "or" of two checks.
	 */

	public static final int LOWERVALUE_SHIFT_GROUP					= 12;
	public static final int LOWERVALUE_SHIFT_ORDER					= 8;
	public static final int LOWERVALUE_MASK_GROUP					= 0b1111_0000_00000000;
	public static final int LOWERVALUE_MASK_ORDER					= 0b0000_1111_00000000;
	public static final int LOWERVALUE_MASK_SPECIES					= 0b0000_0000_11111111;
	public static final int LOWERVALUE_FIELD_ANY					= 0;
	public static final int LOWERVALUE_GROUP_ALL					= 0b1111;		// 15
	public static final int LOWERVALUE_ORDER_ALL					= 0b1111;		// 15
	public static final int LOWERVALUE_SPECIES_ALL					= 0b11111111;	// 255

	public static final int LEXEMID_LOWERVALUE_IGNORE				= 0b0000_0000_00000000; // 	0

	/**************************************************************************
	*	mammals (higher value 21)
	**************************************************************************/

	// groups: 1 marsupials, 2 primates, 3 rodents, 4 bats, 5 predators, 6 whales, 7 ungulates, 8 other mammals
	public static final int LEXEMID_LOWERVALUE_PRIMATE			= 0b0010_0000_00000000; // 	8192  2/0/0 group

	// primates, order 1: hominids
	public static final int LEXEMID_LOWERVALUE_HOMINIDS			= 0b0010_0001_00000000; // 	8448  2/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_HUMAN				= 0b0010_0001_00000001; // 	8449  2/1/1 species

	// predators, order 1: dogs, order 2: cats
	public static final int LEXEMID_LOWERVALUE_DOG				= 0b0101_0001_00000000; // 	20736  5/1/0 order
	public static final int LEXEMID_LOWERVALUE_HUSKY				= 0b0101_0001_00000001; // 	20737  5/1/1 species
	public static final int LEXEMID_LOWERVALUE_CHIHUAHUA			= 0b0101_0001_00000010; // 	20738  5/1/2 species
	public static final int LEXEMID_LOWERVALUE_CAT				= 0b0101_0010_00000000; // 	20992  5/2/0 order

	/**************************************************************************
	*	birds (higher value 22)
	**************************************************************************/

	// groups: 1 palaeognathae, 2 strisores, 3 galloanserae, 4 aequorlithornithes, 5 raptors, 6 coraciimorphae, 7 columbaves, 8 passeriformes
	public static final int LEXEMID_LOWERVALUE_PALAEOGNATHAE		= 0b0001_0000_00000000; // 	4096  1/0/0 group
	public static final int LEXEMID_LOWERVALUE_STRISORES			= 0b0010_0000_00000000; // 	8192  2/0/0 group
	public static final int LEXEMID_LOWERVALUE_GALLOANSERAE		= 0b0011_0000_00000000; // 	12288  3/0/0 group
	public static final int LEXEMID_LOWERVALUE_AEQUORLITHORNIHES	= 0b0100_0000_00000000; // 	16384  4/0/0 group
	public static final int LEXEMID_LOWERVALUE_RAPTOR			= 0b0101_0000_00000000; // 	20480  5/0/0 group
	public static final int LEXEMID_LOWERVALUE_CORACIIMORPHAE	= 0b0110_0000_00000000; // 	24576  6/0/0 group
	public static final int LEXEMID_LOWERVALUE_COLUMBAVES		= 0b0111_0000_00000000; // 	28672  7/0/0 group
	public static final int LEXEMID_LOWERVALUE_PASSERIFORMES		= 0b1000_0000_00000000; // 	32768  8/0/0 group

	// palaeognathae, order 1: struthioniformes
	public static final int LEXEMID_LOWERVALUE_STRUTHIONIFORMES	= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_OSTRICH			= 0b0001_0001_00000001; // 	4353  1/1/1 species

	// galloanserae, order 1: gruiformes
	public static final int LEXEMID_LOWERVALUE_GRUIFORMES		= 0b0011_0001_00000000; // 	12544  3/1/0 order

	// aequorlithornithes, order 1: ciconiiformes
	public static final int LEXEMID_LOWERVALUE_CICONIIFORMES		= 0b0100_0001_00000000; // 	16640  4/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_STORK				= 0b0100_0001_00000001; // 	16641  4/1/1 species

	// raptors, orders 1 accipitriformes, 2 strigiformes, 3 falconiformes
	public static final int LEXEMID_LOWERVALUE_ACCIPITRIFORMES	= 0b0101_0001_00000000; // 	20736  5/1/0 order
	public static final int LEXEMID_LOWERVALUE_STRIGIFORMES		= 0b0101_0010_00000000; // 	20992  5/2/0 order
	public static final int LEXEMID_LOWERVALUE_FALCONIFORMES		= 0b0101_0011_00000000; // 	21248  5/3/0 order

	// coraciimorphae, order 1: psittaciformes
	public static final int LEXEMID_LOWERVALUE_PSITTACIFORMES	= 0b0110_0001_00000000; // 	24832  6/1/0 order

	// columbaves, orders 1 otidimorphae, 2 columbimorphae
	public static final int LEXEMID_LOWERVALUE_OTIDIMORPHAE		= 0b0111_0001_00000000; // 	28928  7/1/0 order
	public static final int LEXEMID_LOWERVALUE_COLUMBIMORPHAE	= 0b0111_0010_00000000; // 	29184  7/2/0 order

	// passeriformes, orders 1 suboscines, 2 oscines
	public static final int LEXEMID_LOWERVALUE_SUBOSCINES		= 0b1000_0001_00000000; // 	33024  8/1/0 order
	public static final int LEXEMID_LOWERVALUE_OSCINES			= 0b1000_0010_00000000; // 	33280  8/2/0 order

	/**************************************************************************
	*	food (higher value 45)
	**************************************************************************/

	// groups: 1 fruit, 2 vegetables, 3 meat, 4 fish, 5 bakery, 6 dairy, 7 sweets
	public static final int LEXEMID_LOWERVALUE_FRUIT				= 0b0001_0000_00000000; // 	4096  1/0/0 group
	public static final int LEXEMID_LOWERVALUE_VEGGIE			= 0b0010_0000_00000000; // 	8192  2/0/0 group
	public static final int LEXEMID_LOWERVALUE_MEAT				= 0b0011_0000_00000000; // 	12288  3/0/0 group
	public static final int LEXEMID_LOWERVALUE_FISH				= 0b0100_0000_00000000; // 	16384  4/0/0 group
	public static final int LEXEMID_LOWERVALUE_BAKERY			= 0b0101_0000_00000000; // 	20480  5/0/0 group
	public static final int LEXEMID_LOWERVALUE_DAIRY				= 0b0110_0000_00000000; // 	24576  6/0/0 group
	public static final int LEXEMID_LOWERVALUE_SWEETS			= 0b0111_0000_00000000; // 	28672  7/0/0 group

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

	/**************************************************************************
	*	human crafted (higher value 46)
	**************************************************************************/

	// groups: 1 clothes, 2 tools, 3 weapons, 4 containers, 5 valuables, 6 devotional, 7 writing, 8 pastime
	public static final int LEXEMID_LOWERVALUE_CLOTHES			= 0b0001_0000_00000000; // 	4096  1/0/0 group
	public static final int LEXEMID_LOWERVALUE_TOOL				= 0b0010_0000_00000000; // 	8192  2/0/0 group
	public static final int LEXEMID_LOWERVALUE_WEAPON			= 0b0011_0000_00000000; // 	12288  3/0/0 group
	public static final int LEXEMID_LOWERVALUE_CONTAINER			= 0b0100_0000_00000000; // 	16384  4/0/0 group
	public static final int LEXEMID_LOWERVALUE_VALUABLE			= 0b0101_0000_00000000; // 	20480  5/0/0 group
	public static final int LEXEMID_LOWERVALUE_DEVOTIONAL		= 0b0110_0000_00000000; // 	24576  6/0/0 group
	public static final int LEXEMID_LOWERVALUE_WRITING			= 0b0111_0000_00000000; // 	28672  7/0/0 group
	public static final int LEXEMID_LOWERVALUE_PASTIME			= 0b1000_0000_00000000; // 	32768  8/0/0 group

	// clothes, order 1 headwear (the class Cap is the plain cap, species 1)
	public static final int LEXEMID_LOWERVALUE_CLOTHES_HEADWEAR	= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_CAP				= 0b0001_0001_00000001; // 	4353  1/1/1 species
	public static final int LEXEMID_LOWERVALUE_HAT				= 0b0001_0001_00000010; // 	4354  1/1/2 species (until 2026-11-25 StrawHat)
	public static final int LEXEMID_LOWERVALUE_COIF				= 0b0001_0001_00000011; // 	4355  1/1/3 species
	public static final int LEXEMID_LOWERVALUE_HEADSCARF			= 0b0001_0001_00000100; // 	4356  1/1/4 species
	public static final int LEXEMID_LOWERVALUE_CROWN				= 0b0001_0001_00000101; // 	4357  1/1/5 species
	public static final int LEXEMID_LOWERVALUE_BERET				= 0b0001_0001_00000110; // 	4358  1/1/6 species
	public static final int LEXEMID_LOWERVALUE_HOOD				= 0b0001_0001_00000111; // 	4359  1/1/7 species
	public static final int LEXEMID_LOWERVALUE_HELMET			= 0b0001_0001_00001000; // 	4360  1/1/8 species
	public static final int LEXEMID_LOWERVALUE_WREATH			= 0b0001_0001_00001001; // 	4361  1/1/9 species

	// clothes, order 2 upper body (the class Shirt is the plain shirt, species 1)
	public static final int LEXEMID_LOWERVALUE_CLOTHES_UPPER_BODY	= 0b0001_0010_00000000; // 	4608  1/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_SHIRT				= 0b0001_0010_00000001; // 	4609  1/2/1 species
	public static final int LEXEMID_LOWERVALUE_DOUBLET			= 0b0001_0010_00000010; // 	4610  1/2/2 species
	public static final int LEXEMID_LOWERVALUE_TUNIC				= 0b0001_0010_00000011; // 	4611  1/2/3 species (until 2026-11-25 WoolTunic)
	public static final int LEXEMID_LOWERVALUE_RAGS				= 0b0001_0010_00000101; // 	4613  1/2/5 species

	// clothes, order 3 legwear (the class Trousers is abstract and stands for the order)
	public static final int LEXEMID_LOWERVALUE_TROUSERS			= 0b0001_0011_00000000; // 	4864  1/3/0 order
	public static final int LEXEMID_LOWERVALUE_WORK_TROUSERS		= 0b0001_0011_00000001; // 	4865  1/3/1 species
	public static final int LEXEMID_LOWERVALUE_HOSE				= 0b0001_0011_00000010; // 	4866  1/3/2 species

	// clothes, order 4 footwear (the class Shoe is the plain shoe, species 1)
	public static final int LEXEMID_LOWERVALUE_CLOTHES_FOOTWEAR	= 0b0001_0100_00000000; // 	5120  1/4/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_SHOE				= 0b0001_0100_00000001; // 	5121  1/4/1 species
	public static final int LEXEMID_LOWERVALUE_CLOGS				= 0b0001_0100_00000010; // 	5122  1/4/2 species
	public static final int LEXEMID_LOWERVALUE_BOOT				= 0b0001_0100_00000011; // 	5123  1/4/3 species
	public static final int LEXEMID_LOWERVALUE_SANDAL			= 0b0001_0100_00000100; // 	5124  1/4/4 species

	// clothes, order 5 hosiery
	public static final int LEXEMID_LOWERVALUE_CLOTHES_HOSIERY	= 0b0001_0101_00000000; // 	5376  1/5/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_SOCK				= 0b0001_0101_00000001; // 	5377  1/5/1 species

	// clothes, order 6 handwear (the class Glove is the plain glove, species 1)
	public static final int LEXEMID_LOWERVALUE_CLOTHES_HANDWEAR	= 0b0001_0110_00000000; // 	5632  1/6/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_GLOVE				= 0b0001_0110_00000001; // 	5633  1/6/1 species
	public static final int LEXEMID_LOWERVALUE_GAUNTLET			= 0b0001_0110_00000010; // 	5634  1/6/2 species

	// clothes, order 7 dresses (the class Dress is the plain dress, species 1)
	public static final int LEXEMID_LOWERVALUE_CLOTHES_DRESSES	= 0b0001_0111_00000000; // 	5888  1/7/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_DRESS				= 0b0001_0111_00000001; // 	5889  1/7/1 species
	public static final int LEXEMID_LOWERVALUE_HABIT				= 0b0001_0111_00000100; // 	5892  1/7/4 species

	// clothes, order 8 overgarments (the class Overgarment is abstract and stands for the order)
	public static final int LEXEMID_LOWERVALUE_OVERGARMENT		= 0b0001_1000_00000000; // 	6144  1/8/0 order
	public static final int LEXEMID_LOWERVALUE_APRON				= 0b0001_1000_00000001; // 	6145  1/8/1 species
	public static final int LEXEMID_LOWERVALUE_GAMBESON			= 0b0001_1000_00000010; // 	6146  1/8/2 species
	public static final int LEXEMID_LOWERVALUE_CLOAK				= 0b0001_1000_00000011; // 	6147  1/8/3 species
	public static final int LEXEMID_LOWERVALUE_TABARD			= 0b0001_1000_00000100; // 	6148  1/8/4 species
	public static final int LEXEMID_LOWERVALUE_CHAIN_MAIL		= 0b0001_1000_00000101; // 	6149  1/8/5 species

	// clothes, order 9 neckwear
	public static final int LEXEMID_LOWERVALUE_CLOTHES_NECKWEAR	= 0b0001_1001_00000000; // 	6400  1/9/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_NECKERCHIEF		= 0b0001_1001_00000001; // 	6401  1/9/1 species

	// tools, orders by purpose: 1 field, 2 craft, 3 textile, 4 herding, 5 household, 6 light, 7 travel
	public static final int LEXEMID_LOWERVALUE_TOOL_FIELD		= 0b0010_0001_00000000; // 	8448  2/1/0 order
	public static final int LEXEMID_LOWERVALUE_PITCHFORK			= 0b0010_0001_00000001; // 	8449  2/1/1 species
	public static final int LEXEMID_LOWERVALUE_FLAIL				= 0b0010_0001_00000010; // 	8450  2/1/2 species
	public static final int LEXEMID_LOWERVALUE_SICKLE			= 0b0010_0001_00000011; // 	8451  2/1/3 species
	public static final int LEXEMID_LOWERVALUE_HOE				= 0b0010_0001_00000100; // 	8452  2/1/4 species
	public static final int LEXEMID_LOWERVALUE_SHOVEL			= 0b0010_0001_00000101; // 	8453  2/1/5 species
	public static final int LEXEMID_LOWERVALUE_PICKAXE			= 0b0010_0001_00000110; // 	8454  2/1/6 species
	public static final int LEXEMID_LOWERVALUE_TOOL_CRAFT		= 0b0010_0010_00000000; // 	8704  2/2/0 order
	public static final int LEXEMID_LOWERVALUE_AXE				= 0b0010_0010_00000001; // 	8705  2/2/1 species
	public static final int LEXEMID_LOWERVALUE_HAMMER			= 0b0010_0010_00000010; // 	8706  2/2/2 species
	public static final int LEXEMID_LOWERVALUE_SAW				= 0b0010_0010_00000011; // 	8707  2/2/3 species
	public static final int LEXEMID_LOWERVALUE_TONGS				= 0b0010_0010_00000100; // 	8708  2/2/4 species
	public static final int LEXEMID_LOWERVALUE_AWL				= 0b0010_0010_00000101; // 	8709  2/2/5 species
	public static final int LEXEMID_LOWERVALUE_KNIFE				= 0b0010_0010_00000110; // 	8710  2/2/6 species
	public static final int LEXEMID_LOWERVALUE_TOOL_TEXTILE		= 0b0010_0011_00000000; // 	8960  2/3/0 order
	public static final int LEXEMID_LOWERVALUE_NEEDLE			= 0b0010_0011_00000001; // 	8961  2/3/1 species
	public static final int LEXEMID_LOWERVALUE_SPINDLE			= 0b0010_0011_00000010; // 	8962  2/3/2 species
	public static final int LEXEMID_LOWERVALUE_SHEARS			= 0b0010_0011_00000011; // 	8963  2/3/3 species
	public static final int LEXEMID_LOWERVALUE_TOOL_HERDING		= 0b0010_0100_00000000; // 	9216  2/4/0 order
	public static final int LEXEMID_LOWERVALUE_CROOK				= 0b0010_0100_00000001; // 	9217  2/4/1 species
	public static final int LEXEMID_LOWERVALUE_FISHING_NET		= 0b0010_0100_00000010; // 	9218  2/4/2 species
	public static final int LEXEMID_LOWERVALUE_OAR				= 0b0010_0100_00000011; // 	9219  2/4/3 species
	public static final int LEXEMID_LOWERVALUE_WHIP				= 0b0010_0100_00000100; // 	9220  2/4/4 species
	public static final int LEXEMID_LOWERVALUE_CURRYCOMB			= 0b0010_0100_00000101; // 	9221  2/4/5 species
	public static final int LEXEMID_LOWERVALUE_TOOL_HOUSEHOLD	= 0b0010_0101_00000000; // 	9472  2/5/0 order
	public static final int LEXEMID_LOWERVALUE_ROPE				= 0b0010_0101_00000001; // 	9473  2/5/1 species
	public static final int LEXEMID_LOWERVALUE_SCALES			= 0b0010_0101_00000010; // 	9474  2/5/2 species
	public static final int LEXEMID_LOWERVALUE_MORTAR			= 0b0010_0101_00000011; // 	9475  2/5/3 species
	public static final int LEXEMID_LOWERVALUE_RAZOR				= 0b0010_0101_00000100; // 	9476  2/5/4 species
	public static final int LEXEMID_LOWERVALUE_KEY				= 0b0010_0101_00000101; // 	9477  2/5/5 species
	public static final int LEXEMID_LOWERVALUE_TOOL_LIGHT		= 0b0010_0110_00000000; // 	9728  2/6/0 order
	public static final int LEXEMID_LOWERVALUE_LANTERN			= 0b0010_0110_00000001; // 	9729  2/6/1 species
	public static final int LEXEMID_LOWERVALUE_CANDLE			= 0b0010_0110_00000010; // 	9730  2/6/2 species
	public static final int LEXEMID_LOWERVALUE_SIGNAL_HORN		= 0b0010_0110_00000011; // 	9731  2/6/3 species
	public static final int LEXEMID_LOWERVALUE_TOOL_TRAVEL		= 0b0010_0111_00000000; // 	9984  2/7/0 order
	public static final int LEXEMID_LOWERVALUE_STAFF				= 0b0010_0111_00000001; // 	9985  2/7/1 species

	// weapons, orders 1 blunt weapons, 2 blades, 3 polearms, 4 ranged weapons, 5 shields
	public static final int LEXEMID_LOWERVALUE_WEAPON_BLUNT		= 0b0011_0001_00000000; // 	12544  3/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_CUDGEL			= 0b0011_0001_00000001; // 	12545  3/1/1 species
	public static final int LEXEMID_LOWERVALUE_WEAPON_BLADE		= 0b0011_0010_00000000; // 	12800  3/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_DAGGER			= 0b0011_0010_00000001; // 	12801  3/2/1 species
	public static final int LEXEMID_LOWERVALUE_SHORT_SWORD		= 0b0011_0010_00000010; // 	12802  3/2/2 species
	public static final int LEXEMID_LOWERVALUE_LONG_SWORD		= 0b0011_0010_00000011; // 	12803  3/2/3 species
	public static final int LEXEMID_LOWERVALUE_WEAPON_POLEARM	= 0b0011_0011_00000000; // 	13056  3/3/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_SPEAR				= 0b0011_0011_00000001; // 	13057  3/3/1 species
	public static final int LEXEMID_LOWERVALUE_WEAPON_RANGED		= 0b0011_0100_00000000; // 	13312  3/4/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BOW				= 0b0011_0100_00000001; // 	13313  3/4/1 species
	public static final int LEXEMID_LOWERVALUE_WEAPON_SHIELD		= 0b0011_0101_00000000; // 	13568  3/5/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_SHIELD			= 0b0011_0101_00000001; // 	13569  3/5/1 species

	// containers, orders 1 bags, 2 vessels for liquids, 3 open containers, 4 cookware
	public static final int LEXEMID_LOWERVALUE_CONTAINER_BAG		= 0b0100_0001_00000000; // 	16640  4/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_SACK				= 0b0100_0001_00000001; // 	16641  4/1/1 species
	public static final int LEXEMID_LOWERVALUE_PURSE				= 0b0100_0001_00000010; // 	16642  4/1/2 species
	public static final int LEXEMID_LOWERVALUE_SATCHEL			= 0b0100_0001_00000011; // 	16643  4/1/3 species
	public static final int LEXEMID_LOWERVALUE_QUIVER			= 0b0100_0001_00000100; // 	16644  4/1/4 species (step 4, 2026-11-25)
	public static final int LEXEMID_LOWERVALUE_CONTAINER_LIQUID	= 0b0100_0010_00000000; // 	16896  4/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_JUG				= 0b0100_0010_00000001; // 	16897  4/2/1 species
	public static final int LEXEMID_LOWERVALUE_WATERSKIN			= 0b0100_0010_00000010; // 	16898  4/2/2 species
	public static final int LEXEMID_LOWERVALUE_BUCKET			= 0b0100_0010_00000011; // 	16899  4/2/3 species
	public static final int LEXEMID_LOWERVALUE_FLASK				= 0b0100_0010_00000100; // 	16900  4/2/4 species
	public static final int LEXEMID_LOWERVALUE_CONTAINER_OPEN	= 0b0100_0011_00000000; // 	17152  4/3/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BASKET			= 0b0100_0011_00000001; // 	17153  4/3/1 species
	public static final int LEXEMID_LOWERVALUE_BOWL				= 0b0100_0011_00000010; // 	17154  4/3/2 species
	public static final int LEXEMID_LOWERVALUE_CONTAINER_COOKWARE	= 0b0100_0100_00000000; // 	17408  4/4/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_POT				= 0b0100_0100_00000001; // 	17409  4/4/1 species

	// valuables, orders 1 money, 2 jewellery
	public static final int LEXEMID_LOWERVALUE_VALUABLE_MONEY	= 0b0101_0001_00000000; // 	20736  5/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_COINS				= 0b0101_0001_00000001; // 	20737  5/1/1 species
	public static final int LEXEMID_LOWERVALUE_VALUABLE_JEWELLERY	= 0b0101_0010_00000000; // 	20992  5/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_RING				= 0b0101_0010_00000001; // 	20993  5/2/1 species
	public static final int LEXEMID_LOWERVALUE_SIGNET_RING		= 0b0101_0010_00000010; // 	20994  5/2/2 species (step 4, 2026-11-25)

	// devotional, orders 1 objects of worship, 2 charms
	public static final int LEXEMID_LOWERVALUE_DEVOTIONAL_WORSHIP	= 0b0110_0001_00000000; // 	24832  6/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_ROSARY			= 0b0110_0001_00000001; // 	24833  6/1/1 species
	public static final int LEXEMID_LOWERVALUE_RELIC				= 0b0110_0001_00000010; // 	24834  6/1/2 species
	public static final int LEXEMID_LOWERVALUE_DEVOTIONAL_CHARM	= 0b0110_0010_00000000; // 	25088  6/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_AMULET			= 0b0110_0010_00000001; // 	25089  6/2/1 species

	// writing, orders 1 written works, 2 writing tools
	public static final int LEXEMID_LOWERVALUE_WRITING_TEXT		= 0b0111_0001_00000000; // 	28928  7/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BOOK				= 0b0111_0001_00000001; // 	28929  7/1/1 species
	public static final int LEXEMID_LOWERVALUE_SCROLL			= 0b0111_0001_00000010; // 	28930  7/1/2 species
	public static final int LEXEMID_LOWERVALUE_WRITING_TOOL		= 0b0111_0010_00000000; // 	29184  7/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_QUILL				= 0b0111_0010_00000001; // 	29185  7/2/1 species

	// pastime, orders 1 musical instruments, 2 games, 3 juggling
	public static final int LEXEMID_LOWERVALUE_PASTIME_MUSIC		= 0b1000_0001_00000000; // 	33024  8/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_LUTE				= 0b1000_0001_00000001; // 	33025  8/1/1 species
	public static final int LEXEMID_LOWERVALUE_FLUTE				= 0b1000_0001_00000010; // 	33026  8/1/2 species
	public static final int LEXEMID_LOWERVALUE_PASTIME_GAME		= 0b1000_0010_00000000; // 	33280  8/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_DICE				= 0b1000_0010_00000001; // 	33281  8/2/1 species
	public static final int LEXEMID_LOWERVALUE_PASTIME_JUGGLING	= 0b1000_0011_00000000; // 	33536  8/3/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_JUGGLING_BALLS	= 0b1000_0011_00000001; // 	33537  8/3/1 species

	/**************************************************************************
	*	liquids (higher value 41), one group without a class of its own
	**************************************************************************/

	// orders 1 water, 2 fermented drinks
	public static final int LEXEMID_LOWERVALUE_LIQUID_WATER		= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_WATER				= 0b0001_0001_00000001; // 	4353  1/1/1 species
	public static final int LEXEMID_LOWERVALUE_LIQUID_FERMENTED	= 0b0001_0010_00000000; // 	4608  1/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BEER				= 0b0001_0010_00000001; // 	4609  1/2/1 species
	public static final int LEXEMID_LOWERVALUE_WINE				= 0b0001_0010_00000010; // 	4610  1/2/2 species

	/**************************************************************************
	*	solids (higher value 42), one group without a class of its own
	**************************************************************************/

	// orders 1 stone, 2 fuel, 3 ore
	public static final int LEXEMID_LOWERVALUE_SOLID_STONE		= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_STONE				= 0b0001_0001_00000001; // 	4353  1/1/1 species
	public static final int LEXEMID_LOWERVALUE_SOLID_FUEL		= 0b0001_0010_00000000; // 	4608  1/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_CHARCOAL			= 0b0001_0010_00000001; // 	4609  1/2/1 species
	public static final int LEXEMID_LOWERVALUE_SOLID_ORE			= 0b0001_0011_00000000; // 	4864  1/3/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_ORE				= 0b0001_0011_00000001; // 	4865  1/3/1 species

	/**************************************************************************
	*	parts of animals (higher value 43), one group without a class of its own
	**************************************************************************/

	// order 1 skins
	public static final int LEXEMID_LOWERVALUE_ANIMALPART_SKIN	= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_HIDE				= 0b0001_0001_00000001; // 	4353  1/1/1 species

	/**************************************************************************
	*	parts of plants (higher value 44), one group without a class of its own
	**************************************************************************/

	// orders 1 wood, 2 herbs, 3 flowers
	public static final int LEXEMID_LOWERVALUE_PLANTPART_WOOD	= 0b0001_0001_00000000; // 	4352  1/1/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_BRANCH			= 0b0001_0001_00000001; // 	4353  1/1/1 species
	public static final int LEXEMID_LOWERVALUE_PLANTPART_HERB	= 0b0001_0010_00000000; // 	4608  1/2/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_HERB				= 0b0001_0010_00000001; // 	4609  1/2/1 species
	public static final int LEXEMID_LOWERVALUE_PLANTPART_FLOWER	= 0b0001_0011_00000000; // 	4864  1/3/0 order, order without a class of its own (new 2026-12)
	public static final int LEXEMID_LOWERVALUE_FLOWER			= 0b0001_0011_00000001; // 	4865  1/3/1 species

	private static  Lexem LEXEM_SOMETHING;
	private static  Lexem LEXEM_NOTHING; 
	
	
	
	public static  int getGroupNumber(String sogn_element) {
		
		if (sogn_element.startsWith(PRAEFIX_SIMOBJECT_GROUPING_NUMBER)) {
			String number = sogn_element.substring(PRAEFIX_SIMOBJECT_GROUPING_NUMBER.length());
			return Integer.parseInt(number);
		}
		else {
			return -1;
		}
		
	}
	
	/**
	 * Returns the lexem a grouping number stands for.
	 * A grouping number "all ..." stands for the lexem of its own level ("all fruit" for fruit).
	 * Not every level has a lexem: orders and groups can be purely technical, without a word.
	 * Then the lexem of the next level above that has one is returned: species, order, group,
	 * and at last the class itself (for example bird for a technical group of birds).
	 * A grouping number across several classes gives the lexem "something".
	 */
	public  Lexem getLexemForGroupingNumber(int groupNumber) {

		int gnp = getHigherPart(groupNumber); // grouping number praefix
		int gns = getLexemIdLowerValue(getLowerPart(groupNumber));	// grouping number suffix --> lexem ID lower value
		
		int lexemIdHigherValue = translateGNP2lexemIdHigherPart(gnp);
		
		if (lexemIdHigherValue > 0) {
			Lexem lexem = findLexemOnThisOrUpperLevel(lexemIdHigherValue, gns);
			if (lexem != null) return lexem;
			return LEXEM_SOMETHING;
		}
		else {
			if (checkIsValidGroupNumber(groupNumber)) {
				return LEXEM_SOMETHING;
			}
			else
				return LEXEM_NOTHING;
		}
		
	}

	private static Lexem findLexemOnThisOrUpperLevel(int lexemIdHigherValue, int lowerValue) {
		int[] levels = {
				lowerValue,														// as given
				lowerValue & (LOWERVALUE_MASK_GROUP | LOWERVALUE_MASK_ORDER),	// order
				lowerValue & LOWERVALUE_MASK_GROUP,								// group
				LEXEMID_LOWERVALUE_IGNORE };									// the class itself
		int tried = -1;
		for (int level : levels) {
			if (level == tried) continue;
			tried = level;
			Lexem lexem = AllWords.getLexem(Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ + lexemIdHigherValue * RANGE_FOR_LOWER_VALUE + level);
			if (lexem != null) return lexem;
		}
		return null;
	}
	
	public  boolean checkIsLexemSomething(Lexem lexem) {
		return lexem != null && lexem.equals(LEXEM_SOMETHING);
	}
	
	public  boolean checkIsLexemNothing(Lexem lexem) {
		return lexem != null && lexem.equals(LEXEM_NOTHING);
	}
	
	/**
	 * Checks whether a simulation object belongs to the set of a grouping number
	 * (the property IsElem in expressions). Since 2026-12 one rule for all levels,
	 * from the numbers alone: no class is needed for a group, an order or a species.
	 * See belongsToGroup(int, int, int).
	 */
	boolean checkObjectBelongsToGroup(SimulationObject simObject, int groupNumber) {
		return belongsToGroup(simObject.getLexemIdHighPart(), simObject.getLexemIdLowPart(), groupNumber);
	}

	/**
	 * Checks whether an object with the given lexem id parts belongs to the set of
	 * a grouping number, in three steps:
	 * <ol>
	 * <li>object kind: the upper byte of the praefix is one-hot; several bits are
	 *     a union (animals and items); the object's kind must be one of them;</li>
	 * <li>class within the kind: the lower byte of the praefix, one-hot too;
	 *     all ones (and 0) stand for all classes, several bits for a union;</li>
	 * <li>group, order and species of the suffix, field by field
	 *     (isLowerValueInGroup: 0 = any, all ones = all).</li>
	 * </ol>
	 * Until 2026-12 the check knew a few cases by instanceof and handed the rest to
	 * methods of the classes, which were not implemented (always false or true).
	 *
	 * @param lexemIdHigherValue the object's higher lexem value (kind * 10 + class)
	 * @param lowerValue the object's lower lexem value (grouping number suffix)
	 * @param groupNumber the grouping number of the set
	 */
	public static boolean belongsToGroup(int lexemIdHigherValue, int lowerValue, int groupNumber) {
		int objectPraefix = getPraefixForLexemIdHigherValue(lexemIdHigherValue);
		if (objectPraefix == GROUPING_NUMBER_PRAEFIX_NOSIMOBJ) return false;

		int groupPraefix = getHigherPart(groupNumber);
		if (((groupPraefix >> 8) & (objectPraefix >> 8)) == 0) return false;

		int groupClasses = groupPraefix & 0xFF;
		if (groupClasses != 0 && groupClasses != 0xFF && (groupClasses & objectPraefix & 0xFF) == 0) return false;

		return isLowerValueInGroup(lowerValue, getLowerPart(groupNumber));
	}

	/**
	 * The grouping number praefix of a higher lexem value: the reverse of
	 * translateGNP2lexemIdHigherPart(). Kind 1..8 becomes bit 8..15, class 1..8
	 * bit 0..7, class 0 (the kind itself, e.g. God) no class bit.
	 *
	 * @return the praefix, or GROUPING_NUMBER_PRAEFIX_NOSIMOBJ for no simulation object
	 */
	public static int getPraefixForLexemIdHigherValue(int lexemIdHigherValue) {
		int kind = lexemIdHigherValue / 10;
		int classIndex = lexemIdHigherValue % 10;
		if (kind < 1 || kind > 8 || classIndex > 8) return GROUPING_NUMBER_PRAEFIX_NOSIMOBJ;
		return ((1 << (kind - 1)) << 8) | (classIndex == 0 ? 0 : 1 << (classIndex - 1));
	}

	/**
	 * Builds a lower value (grouping number suffix) from its three fields.
	 * Each field must lie within its range; the reserved values are allowed,
	 * so the method also builds the suffixes of the grouping numbers "all ...".
	 */
	public static int makeLowerValue(int group, int order, int species) {
		if (group < 0 || group > LOWERVALUE_GROUP_ALL || order < 0 || order > LOWERVALUE_ORDER_ALL
				|| species < 0 || species > LOWERVALUE_SPECIES_ALL) {
			throw new IllegalArgumentException("lower value field out of range: " + group + "/" + order + "/" + species);
		}
		return (group << LOWERVALUE_SHIFT_GROUP) | (order << LOWERVALUE_SHIFT_ORDER) | species;
	}

	public static int getGroupField(int lowerValue) {
		return (lowerValue & LOWERVALUE_MASK_GROUP) >> LOWERVALUE_SHIFT_GROUP;
	}

	public static int getOrderField(int lowerValue) {
		return (lowerValue & LOWERVALUE_MASK_ORDER) >> LOWERVALUE_SHIFT_ORDER;
	}

	public static int getSpeciesField(int lowerValue) {
		return lowerValue & LOWERVALUE_MASK_SPECIES;
	}

	/**
	 * Checks field by field whether an object's lower value belongs to the group described by a lower value.
	 * A field of the group that is 0 (any) or all ones (all) accepts every value of the object;
	 * any other value must be equal.
	 */
	public static boolean isLowerValueInGroup(int objectLowerValue, int groupLowerValue) {
		return fieldMatches(getGroupField(objectLowerValue), getGroupField(groupLowerValue), LOWERVALUE_GROUP_ALL)
				&& fieldMatches(getOrderField(objectLowerValue), getOrderField(groupLowerValue), LOWERVALUE_ORDER_ALL)
				&& fieldMatches(getSpeciesField(objectLowerValue), getSpeciesField(groupLowerValue), LOWERVALUE_SPECIES_ALL);
	}

	private static boolean fieldMatches(int objectField, int groupField, int all) {
		return groupField == LOWERVALUE_FIELD_ANY || groupField == all || groupField == objectField;
	}

	/**
	 * Turns the suffix of a grouping number into the lower value of the lexem it stands for:
	 * every field that says "all" becomes 0, and so do the fields below it.
	 * "all fruit" (fruit, 15, 255) gives the lexem of the group fruit (fruit, 0, 0).
	 */
	public static int getLexemIdLowerValue(int groupNumberSuffix) {
		int group = getGroupField(groupNumberSuffix);
		int order = getOrderField(groupNumberSuffix);
		int species = getSpeciesField(groupNumberSuffix);
		if (group == LOWERVALUE_GROUP_ALL) return LEXEMID_LOWERVALUE_IGNORE;
		if (order == LOWERVALUE_ORDER_ALL) return group << LOWERVALUE_SHIFT_GROUP;
		if (species == LOWERVALUE_SPECIES_ALL) return (group << LOWERVALUE_SHIFT_GROUP) | (order << LOWERVALUE_SHIFT_ORDER);
		return groupNumberSuffix;
	}

	private static int getLowerPart(int number) {
		return ( int) (number % 0b10000000000000000);
	}
	
	private static int getHigherPart(int number) {
		return ( int) (number >> 16);
	}

	private static int translateGNP2lexemIdHigherPart(int groupNumberPraefix) {
		
		short firstByte = (short) (groupNumberPraefix >> 8);
		short secondByte = (short) (groupNumberPraefix % 0b100000000);
		
		int valueSimObjType = 0;
		int valueFirstLevel = 0;
		
		
		switch (firstByte) {
			case 1: valueSimObjType = 10; break;
			case 2: valueSimObjType = 20; break;
			case 4: valueSimObjType = 30; break;
			case 8: valueSimObjType = 40; break;
			case 16: valueSimObjType = 50; break;
			case 32: valueSimObjType = 60; break;
			case 64: valueSimObjType = 70; break;
			case 128: valueSimObjType = 80; break;
			default: return 0;
		}
		
		switch (secondByte) {
			case 1: valueFirstLevel = 1; break;
			case 2: valueFirstLevel = 2; break;
			case 4: valueFirstLevel = 3; break;
			case 8: valueFirstLevel = 4; break;
			case 16: valueFirstLevel = 5; break;
			case 32: valueFirstLevel = 6; break;
			case 64: valueFirstLevel = 7; break;
			case 128: valueFirstLevel = 8; break;
			default: return 0;
		}
		
		return valueSimObjType + valueFirstLevel;
		
	}
	
	private static boolean checkIsValidGroupNumber(int groupNumber) {
		return true;
	}
}
