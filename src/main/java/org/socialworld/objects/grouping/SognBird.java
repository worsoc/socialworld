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
	public static final int GROUPING_NUMBER_ALL_KIWI_ORDER        = 0b00000010_00000010_0001_0010_11111111;	// 33690367  order 1/2/0
	public static final int GROUPING_NUMBER_ALL_EMU_ORDER         = 0b00000010_00000010_0001_0011_11111111;	// 33690623  order 1/3/0
	public static final int GROUPING_NUMBER_ALL_RHEA_ORDER        = 0b00000010_00000010_0001_0100_11111111;	// 33690879  order 1/4/0
	public static final int GROUPING_NUMBER_ALL_SWIFT_ORDER       = 0b00000010_00000010_0010_0001_11111111;	// 33694207  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_NIGHTJAR_ORDER    = 0b00000010_00000010_0010_0010_11111111;	// 33694463  order 2/2/0
	public static final int GROUPING_NUMBER_ALL_GALLIFORMES       = 0b00000010_00000010_0011_0001_11111111;	// 33698303  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_ANSERIFORMES      = 0b00000010_00000010_0011_0010_11111111;	// 33698559  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_HERON             = 0b00000010_00000010_0100_0010_11111111;	// 33702655  order 4/2/0
	public static final int GROUPING_NUMBER_ALL_CORMORANT_ORDER   = 0b00000010_00000010_0100_0011_11111111;	// 33702911  order 4/3/0
	public static final int GROUPING_NUMBER_ALL_SHOREBIRD         = 0b00000010_00000010_0100_0100_11111111;	// 33703167  order 4/4/0
	public static final int GROUPING_NUMBER_ALL_PENGUIN           = 0b00000010_00000010_0100_0101_11111111;	// 33703423  order 4/5/0
	public static final int GROUPING_NUMBER_ALL_FLAMINGO_ORDER    = 0b00000010_00000010_0100_0110_11111111;	// 33703679  order 4/6/0
	public static final int GROUPING_NUMBER_ALL_LOON_ORDER        = 0b00000010_00000010_0100_0111_11111111;	// 33703935  order 4/7/0
	public static final int GROUPING_NUMBER_ALL_GREBE             = 0b00000010_00000010_0100_1000_11111111;	// 33704191  order 4/8/0
	public static final int GROUPING_NUMBER_ALL_ACCIPITRIFORMES   = 0b00000010_00000010_0101_0001_11111111;	// 33706495  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_STRIGIFORMES      = 0b00000010_00000010_0101_0010_11111111;	// 33706751  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_FALCONIFORMES     = 0b00000010_00000010_0101_0011_11111111;	// 33707007  order 5/3/0
	public static final int GROUPING_NUMBER_ALL_WOODPECKER        = 0b00000010_00000010_0110_0001_11111111;	// 33710591  order 6/1/0
	public static final int GROUPING_NUMBER_ALL_KINGFISHER_ORDER  = 0b00000010_00000010_0110_0010_11111111;	// 33710847  order 6/2/0
	public static final int GROUPING_NUMBER_ALL_OTIDIMORPHAE      = 0b00000010_00000010_0111_0001_11111111;	// 33714687  order 7/1/0
	public static final int GROUPING_NUMBER_ALL_COLUMBIMORPHAE    = 0b00000010_00000010_0111_0010_11111111;	// 33714943  order 7/2/0
	public static final int GROUPING_NUMBER_ALL_SUBOSCINES        = 0b00000010_00000010_1000_0001_11111111;	// 33718783  order 8/1/0
	public static final int GROUPING_NUMBER_ALL_OSCINES           = 0b00000010_00000010_1000_0010_11111111;	// 33719039  order 8/2/0
	public static final int GROUPING_NUMBER_ALL_CRANE_ORDER       = 0b00000010_00000010_1001_0001_11111111;	// 33722879  order 9/1/0
	public static final int GROUPING_NUMBER_ALL_RAIL              = 0b00000010_00000010_1001_0010_11111111;	// 33723135  order 9/2/0
	public static final int GROUPING_NUMBER_ALL_PARROT            = 0b00000010_00000010_1010_0001_11111111;	// 33726975  order 10/1/0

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
			GROUPING_NUMBER_ALL_KIWI_ORDER,
			GROUPING_NUMBER_ALL_EMU_ORDER,
			GROUPING_NUMBER_ALL_RHEA_ORDER,
			GROUPING_NUMBER_ALL_SWIFT_ORDER,
			GROUPING_NUMBER_ALL_NIGHTJAR_ORDER,
			GROUPING_NUMBER_ALL_GALLIFORMES,
			GROUPING_NUMBER_ALL_ANSERIFORMES,
			GROUPING_NUMBER_ALL_HERON,
			GROUPING_NUMBER_ALL_CORMORANT_ORDER,
			GROUPING_NUMBER_ALL_SHOREBIRD,
			GROUPING_NUMBER_ALL_PENGUIN,
			GROUPING_NUMBER_ALL_FLAMINGO_ORDER,
			GROUPING_NUMBER_ALL_LOON_ORDER,
			GROUPING_NUMBER_ALL_GREBE,
			GROUPING_NUMBER_ALL_ACCIPITRIFORMES,
			GROUPING_NUMBER_ALL_STRIGIFORMES,
			GROUPING_NUMBER_ALL_FALCONIFORMES,
			GROUPING_NUMBER_ALL_WOODPECKER,
			GROUPING_NUMBER_ALL_KINGFISHER_ORDER,
			GROUPING_NUMBER_ALL_OTIDIMORPHAE,
			GROUPING_NUMBER_ALL_COLUMBIMORPHAE,
			GROUPING_NUMBER_ALL_SUBOSCINES,
			GROUPING_NUMBER_ALL_OSCINES,
			GROUPING_NUMBER_ALL_CRANE_ORDER,
			GROUPING_NUMBER_ALL_RAIL,
			GROUPING_NUMBER_ALL_PARROT));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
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
	public static final int LEXEMID_LOWERVALUE_KIWI_ORDER       = 0b0001_0010_00000000;	// 4608  order 1/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_KIWI             = 0b0001_0010_00000001;	// 4609  species 1/2/1
	public static final int LEXEMID_LOWERVALUE_EMU_ORDER        = 0b0001_0011_00000000;	// 4864  order 1/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_EMU              = 0b0001_0011_00000001;	// 4865  species 1/3/1
	public static final int LEXEMID_LOWERVALUE_CASSOWARY        = 0b0001_0011_00000010;	// 4866  species 1/3/2
	public static final int LEXEMID_LOWERVALUE_RHEA_ORDER       = 0b0001_0100_00000000;	// 5120  order 1/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_RHEA             = 0b0001_0100_00000001;	// 5121  species 1/4/1

	// group 2
	public static final int LEXEMID_LOWERVALUE_STRISORES      = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_SWIFT_ORDER    = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_SWIFT          = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_HUMMINGBIRD    = 0b0010_0001_00000010;	// 8450  species 2/1/2
	public static final int LEXEMID_LOWERVALUE_ALPINE_SWIFT   = 0b0010_0001_00000011;	// 8451  species 2/1/3
	public static final int LEXEMID_LOWERVALUE_NIGHTJAR_ORDER = 0b0010_0010_00000000;	// 8704  order 2/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_NIGHTJAR       = 0b0010_0010_00000001;	// 8705  species 2/2/1

	// group 3
	public static final int LEXEMID_LOWERVALUE_GALLOANSERAE   = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_GALLIFORMES    = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_CHICKEN        = 0b0011_0001_00000001;	// 12545  species 3/1/1
	public static final int LEXEMID_LOWERVALUE_PHEASANT       = 0b0011_0001_00000010;	// 12546  species 3/1/2
	public static final int LEXEMID_LOWERVALUE_TURKEY         = 0b0011_0001_00000011;	// 12547  species 3/1/3
	public static final int LEXEMID_LOWERVALUE_PEAFOWL        = 0b0011_0001_00000100;	// 12548  species 3/1/4
	public static final int LEXEMID_LOWERVALUE_QUAIL          = 0b0011_0001_00000101;	// 12549  species 3/1/5
	public static final int LEXEMID_LOWERVALUE_PARTRIDGE      = 0b0011_0001_00000110;	// 12550  species 3/1/6
	public static final int LEXEMID_LOWERVALUE_BLACK_GROUSE   = 0b0011_0001_00000111;	// 12551  species 3/1/7
	public static final int LEXEMID_LOWERVALUE_CAPERCAILLIE   = 0b0011_0001_00001000;	// 12552  species 3/1/8
	public static final int LEXEMID_LOWERVALUE_GUINEA_FOWL    = 0b0011_0001_00001001;	// 12553  species 3/1/9
	public static final int LEXEMID_LOWERVALUE_ANSERIFORMES   = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_MALLARD        = 0b0011_0010_00000001;	// 12801  species 3/2/1
	public static final int LEXEMID_LOWERVALUE_GREYLAG_GOOSE  = 0b0011_0010_00000010;	// 12802  species 3/2/2
	public static final int LEXEMID_LOWERVALUE_MUTE_SWAN      = 0b0011_0010_00000011;	// 12803  species 3/2/3
	public static final int LEXEMID_LOWERVALUE_TEAL           = 0b0011_0010_00000100;	// 12804  species 3/2/4
	public static final int LEXEMID_LOWERVALUE_EIDER          = 0b0011_0010_00000101;	// 12805  species 3/2/5
	public static final int LEXEMID_LOWERVALUE_WHOOPER_SWAN   = 0b0011_0010_00000110;	// 12806  species 3/2/6
	public static final int LEXEMID_LOWERVALUE_BARNACLE_GOOSE = 0b0011_0010_00000111;	// 12807  species 3/2/7

	// group 4
	public static final int LEXEMID_LOWERVALUE_AEQUORLITHORNIHES   = 0b0100_0000_00000000;	// 16384  group 4/0/0
	public static final int LEXEMID_LOWERVALUE_CICONIIFORMES       = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_STORK               = 0b0100_0001_00000001;	// 16641  species 4/1/1
	public static final int LEXEMID_LOWERVALUE_BLACK_STORK         = 0b0100_0001_00000010;	// 16642  species 4/1/2
	public static final int LEXEMID_LOWERVALUE_HERON               = 0b0100_0010_00000000;	// 16896  order 4/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_GREY_HERON          = 0b0100_0010_00000001;	// 16897  species 4/2/1
	public static final int LEXEMID_LOWERVALUE_SPOONBILL           = 0b0100_0010_00000010;	// 16898  species 4/2/2
	public static final int LEXEMID_LOWERVALUE_BITTERN             = 0b0100_0010_00000011;	// 16899  species 4/2/3
	public static final int LEXEMID_LOWERVALUE_PELICAN             = 0b0100_0010_00000100;	// 16900  species 4/2/4
	public static final int LEXEMID_LOWERVALUE_CORMORANT_ORDER     = 0b0100_0011_00000000;	// 17152  order 4/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_CORMORANT           = 0b0100_0011_00000001;	// 17153  species 4/3/1
	public static final int LEXEMID_LOWERVALUE_GANNET              = 0b0100_0011_00000010;	// 17154  species 4/3/2
	public static final int LEXEMID_LOWERVALUE_SHOREBIRD           = 0b0100_0100_00000000;	// 17408  order 4/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_HERRING_GULL        = 0b0100_0100_00000001;	// 17409  species 4/4/1
	public static final int LEXEMID_LOWERVALUE_LAPWING             = 0b0100_0100_00000010;	// 17410  species 4/4/2
	public static final int LEXEMID_LOWERVALUE_OYSTERCATCHER       = 0b0100_0100_00000011;	// 17411  species 4/4/3
	public static final int LEXEMID_LOWERVALUE_CURLEW              = 0b0100_0100_00000100;	// 17412  species 4/4/4
	public static final int LEXEMID_LOWERVALUE_SNIPE               = 0b0100_0100_00000101;	// 17413  species 4/4/5
	public static final int LEXEMID_LOWERVALUE_WOODCOCK            = 0b0100_0100_00000110;	// 17414  species 4/4/6
	public static final int LEXEMID_LOWERVALUE_PUFFIN              = 0b0100_0100_00000111;	// 17415  species 4/4/7
	public static final int LEXEMID_LOWERVALUE_COMMON_TERN         = 0b0100_0100_00001000;	// 17416  species 4/4/8
	public static final int LEXEMID_LOWERVALUE_BLACK_HEADED_GULL   = 0b0100_0100_00001001;	// 17417  species 4/4/9
	public static final int LEXEMID_LOWERVALUE_PENGUIN             = 0b0100_0101_00000000;	// 17664  order 4/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_EMPEROR_PENGUIN     = 0b0100_0101_00000001;	// 17665  species 4/5/1
	public static final int LEXEMID_LOWERVALUE_FLAMINGO_ORDER      = 0b0100_0110_00000000;	// 17920  order 4/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_FLAMINGO            = 0b0100_0110_00000001;	// 17921  species 4/6/1
	public static final int LEXEMID_LOWERVALUE_LOON_ORDER          = 0b0100_0111_00000000;	// 18176  order 4/7/0, without a class
	public static final int LEXEMID_LOWERVALUE_LOON                = 0b0100_0111_00000001;	// 18177  species 4/7/1
	public static final int LEXEMID_LOWERVALUE_GREBE               = 0b0100_1000_00000000;	// 18432  order 4/8/0, without a class
	public static final int LEXEMID_LOWERVALUE_GREAT_CRESTED_GREBE = 0b0100_1000_00000001;	// 18433  species 4/8/1

	// group 5
	public static final int LEXEMID_LOWERVALUE_RAPTOR             = 0b0101_0000_00000000;	// 20480  group 5/0/0
	public static final int LEXEMID_LOWERVALUE_ACCIPITRIFORMES    = 0b0101_0001_00000000;	// 20736  order 5/1/0
	public static final int LEXEMID_LOWERVALUE_GOLDEN_EAGLE       = 0b0101_0001_00000001;	// 20737  species 5/1/1
	public static final int LEXEMID_LOWERVALUE_BUZZARD            = 0b0101_0001_00000010;	// 20738  species 5/1/2
	public static final int LEXEMID_LOWERVALUE_GRIFFON_VULTURE    = 0b0101_0001_00000011;	// 20739  species 5/1/3
	public static final int LEXEMID_LOWERVALUE_RED_KITE           = 0b0101_0001_00000100;	// 20740  species 5/1/4
	public static final int LEXEMID_LOWERVALUE_GOSHAWK            = 0b0101_0001_00000101;	// 20741  species 5/1/5
	public static final int LEXEMID_LOWERVALUE_SPARROWHAWK        = 0b0101_0001_00000110;	// 20742  species 5/1/6
	public static final int LEXEMID_LOWERVALUE_MARSH_HARRIER      = 0b0101_0001_00000111;	// 20743  species 5/1/7
	public static final int LEXEMID_LOWERVALUE_OSPREY             = 0b0101_0001_00001000;	// 20744  species 5/1/8
	public static final int LEXEMID_LOWERVALUE_WHITE_TAILED_EAGLE = 0b0101_0001_00001001;	// 20745  species 5/1/9
	public static final int LEXEMID_LOWERVALUE_BEARDED_VULTURE    = 0b0101_0001_00001010;	// 20746  species 5/1/10
	public static final int LEXEMID_LOWERVALUE_STRIGIFORMES       = 0b0101_0010_00000000;	// 20992  order 5/2/0
	public static final int LEXEMID_LOWERVALUE_BARN_OWL           = 0b0101_0010_00000001;	// 20993  species 5/2/1
	public static final int LEXEMID_LOWERVALUE_EAGLE_OWL          = 0b0101_0010_00000010;	// 20994  species 5/2/2
	public static final int LEXEMID_LOWERVALUE_TAWNY_OWL          = 0b0101_0010_00000011;	// 20995  species 5/2/3
	public static final int LEXEMID_LOWERVALUE_LITTLE_OWL         = 0b0101_0010_00000100;	// 20996  species 5/2/4
	public static final int LEXEMID_LOWERVALUE_LONG_EARED_OWL     = 0b0101_0010_00000101;	// 20997  species 5/2/5
	public static final int LEXEMID_LOWERVALUE_SNOWY_OWL          = 0b0101_0010_00000110;	// 20998  species 5/2/6
	public static final int LEXEMID_LOWERVALUE_FALCONIFORMES      = 0b0101_0011_00000000;	// 21248  order 5/3/0
	public static final int LEXEMID_LOWERVALUE_PEREGRINE_FALCON   = 0b0101_0011_00000001;	// 21249  species 5/3/1
	public static final int LEXEMID_LOWERVALUE_KESTREL            = 0b0101_0011_00000010;	// 21250  species 5/3/2
	public static final int LEXEMID_LOWERVALUE_GYRFALCON          = 0b0101_0011_00000011;	// 21251  species 5/3/3
	public static final int LEXEMID_LOWERVALUE_MERLIN             = 0b0101_0011_00000100;	// 21252  species 5/3/4
	public static final int LEXEMID_LOWERVALUE_HOBBY              = 0b0101_0011_00000101;	// 21253  species 5/3/5

	// group 6
	public static final int LEXEMID_LOWERVALUE_CORACIIMORPHAE           = 0b0110_0000_00000000;	// 24576  group 6/0/0
	public static final int LEXEMID_LOWERVALUE_WOODPECKER               = 0b0110_0001_00000000;	// 24832  order 6/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GREAT_SPOTTED_WOODPECKER = 0b0110_0001_00000001;	// 24833  species 6/1/1
	public static final int LEXEMID_LOWERVALUE_GREEN_WOODPECKER         = 0b0110_0001_00000010;	// 24834  species 6/1/2
	public static final int LEXEMID_LOWERVALUE_BLACK_WOODPECKER         = 0b0110_0001_00000011;	// 24835  species 6/1/3
	public static final int LEXEMID_LOWERVALUE_TOUCAN                   = 0b0110_0001_00000100;	// 24836  species 6/1/4
	public static final int LEXEMID_LOWERVALUE_KINGFISHER_ORDER         = 0b0110_0010_00000000;	// 25088  order 6/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_KINGFISHER               = 0b0110_0010_00000001;	// 25089  species 6/2/1
	public static final int LEXEMID_LOWERVALUE_HOOPOE                   = 0b0110_0010_00000010;	// 25090  species 6/2/2
	public static final int LEXEMID_LOWERVALUE_BEE_EATER                = 0b0110_0010_00000011;	// 25091  species 6/2/3
	public static final int LEXEMID_LOWERVALUE_ROLLER                   = 0b0110_0010_00000100;	// 25092  species 6/2/4

	// group 7
	public static final int LEXEMID_LOWERVALUE_COLUMBAVES     = 0b0111_0000_00000000;	// 28672  group 7/0/0
	public static final int LEXEMID_LOWERVALUE_OTIDIMORPHAE   = 0b0111_0001_00000000;	// 28928  order 7/1/0
	public static final int LEXEMID_LOWERVALUE_CUCKOO         = 0b0111_0001_00000001;	// 28929  species 7/1/1
	public static final int LEXEMID_LOWERVALUE_GREAT_BUSTARD  = 0b0111_0001_00000010;	// 28930  species 7/1/2
	public static final int LEXEMID_LOWERVALUE_COLUMBIMORPHAE = 0b0111_0010_00000000;	// 29184  order 7/2/0
	public static final int LEXEMID_LOWERVALUE_ROCK_DOVE      = 0b0111_0010_00000001;	// 29185  species 7/2/1
	public static final int LEXEMID_LOWERVALUE_WOOD_PIGEON    = 0b0111_0010_00000010;	// 29186  species 7/2/2
	public static final int LEXEMID_LOWERVALUE_TURTLE_DOVE    = 0b0111_0010_00000011;	// 29187  species 7/2/3
	public static final int LEXEMID_LOWERVALUE_STOCK_DOVE     = 0b0111_0010_00000100;	// 29188  species 7/2/4

	// group 8
	public static final int LEXEMID_LOWERVALUE_PASSERIFORMES = 0b1000_0000_00000000;	// 32768  group 8/0/0
	public static final int LEXEMID_LOWERVALUE_SUBOSCINES    = 0b1000_0001_00000000;	// 33024  order 8/1/0
	public static final int LEXEMID_LOWERVALUE_MANAKIN       = 0b1000_0001_00000001;	// 33025  species 8/1/1
	public static final int LEXEMID_LOWERVALUE_OSCINES       = 0b1000_0010_00000000;	// 33280  order 8/2/0
	public static final int LEXEMID_LOWERVALUE_BLACKBIRD     = 0b1000_0010_00000001;	// 33281  species 8/2/1
	public static final int LEXEMID_LOWERVALUE_NIGHTINGALE   = 0b1000_0010_00000010;	// 33282  species 8/2/2
	public static final int LEXEMID_LOWERVALUE_HOUSE_SPARROW = 0b1000_0010_00000011;	// 33283  species 8/2/3
	public static final int LEXEMID_LOWERVALUE_BARN_SWALLOW  = 0b1000_0010_00000100;	// 33284  species 8/2/4
	public static final int LEXEMID_LOWERVALUE_RAVEN         = 0b1000_0010_00000101;	// 33285  species 8/2/5
	public static final int LEXEMID_LOWERVALUE_MAGPIE        = 0b1000_0010_00000110;	// 33286  species 8/2/6
	public static final int LEXEMID_LOWERVALUE_JAY           = 0b1000_0010_00000111;	// 33287  species 8/2/7
	public static final int LEXEMID_LOWERVALUE_CARRION_CROW  = 0b1000_0010_00001000;	// 33288  species 8/2/8
	public static final int LEXEMID_LOWERVALUE_JACKDAW       = 0b1000_0010_00001001;	// 33289  species 8/2/9
	public static final int LEXEMID_LOWERVALUE_ROOK          = 0b1000_0010_00001010;	// 33290  species 8/2/10
	public static final int LEXEMID_LOWERVALUE_STARLING      = 0b1000_0010_00001011;	// 33291  species 8/2/11
	public static final int LEXEMID_LOWERVALUE_ROBIN         = 0b1000_0010_00001100;	// 33292  species 8/2/12
	public static final int LEXEMID_LOWERVALUE_WREN          = 0b1000_0010_00001101;	// 33293  species 8/2/13
	public static final int LEXEMID_LOWERVALUE_GREAT_TIT     = 0b1000_0010_00001110;	// 33294  species 8/2/14
	public static final int LEXEMID_LOWERVALUE_BLUE_TIT      = 0b1000_0010_00001111;	// 33295  species 8/2/15
	public static final int LEXEMID_LOWERVALUE_CHAFFINCH     = 0b1000_0010_00010000;	// 33296  species 8/2/16
	public static final int LEXEMID_LOWERVALUE_GOLDFINCH     = 0b1000_0010_00010001;	// 33297  species 8/2/17
	public static final int LEXEMID_LOWERVALUE_BULLFINCH     = 0b1000_0010_00010010;	// 33298  species 8/2/18
	public static final int LEXEMID_LOWERVALUE_SKYLARK       = 0b1000_0010_00010011;	// 33299  species 8/2/19
	public static final int LEXEMID_LOWERVALUE_SONG_THRUSH   = 0b1000_0010_00010100;	// 33300  species 8/2/20
	public static final int LEXEMID_LOWERVALUE_HOUSE_MARTIN  = 0b1000_0010_00010101;	// 33301  species 8/2/21
	public static final int LEXEMID_LOWERVALUE_WHITE_WAGTAIL = 0b1000_0010_00010110;	// 33302  species 8/2/22
	public static final int LEXEMID_LOWERVALUE_CANARY        = 0b1000_0010_00010111;	// 33303  species 8/2/23

	// group 9
	public static final int LEXEMID_LOWERVALUE_GRUIFORMES  = 0b1001_0000_00000000;	// 36864  group 9/0/0
	public static final int LEXEMID_LOWERVALUE_CRANE_ORDER = 0b1001_0001_00000000;	// 37120  order 9/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_CRANE       = 0b1001_0001_00000001;	// 37121  species 9/1/1
	public static final int LEXEMID_LOWERVALUE_RAIL        = 0b1001_0010_00000000;	// 37376  order 9/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_COOT        = 0b1001_0010_00000001;	// 37377  species 9/2/1
	public static final int LEXEMID_LOWERVALUE_MOORHEN     = 0b1001_0010_00000010;	// 37378  species 9/2/2
	public static final int LEXEMID_LOWERVALUE_CORNCRAKE   = 0b1001_0010_00000011;	// 37379  species 9/2/3

	// group 10
	public static final int LEXEMID_LOWERVALUE_PSITTACIFORMES = 0b1010_0000_00000000;	// 40960  group 10/0/0
	public static final int LEXEMID_LOWERVALUE_PARROT         = 0b1010_0001_00000000;	// 41216  order 10/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GREY_PARROT    = 0b1010_0001_00000001;	// 41217  species 10/1/1
	public static final int LEXEMID_LOWERVALUE_BUDGERIGAR     = 0b1010_0001_00000010;	// 41218  species 10/1/2
	public static final int LEXEMID_LOWERVALUE_SCARLET_MACAW  = 0b1010_0001_00000011;	// 41219  species 10/1/3
	public static final int LEXEMID_LOWERVALUE_COCKATOO       = 0b1010_0001_00000100;	// 41220  species 10/1/4
}
