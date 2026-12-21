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
 * The grouping numbers of the invertebrates (praefix 576, lexem id higher value 27): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognInvertebrate {

	private SognInvertebrate() {
	}

	public static final int GROUPING_NUMBER_ALL_INVERTEBRATES      = 0b00000010_01000000_1111_1111_11111111;	// 37814271  family
	public static final int GROUPING_NUMBER_ALL_SPIDER             = 0b00000010_01000000_0001_1111_11111111;	// 37756927  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_SCORPION           = 0b00000010_01000000_0010_1111_11111111;	// 37761023  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_TICK               = 0b00000010_01000000_0011_1111_11111111;	// 37765119  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_CRUSTACEAN         = 0b00000010_01000000_0100_1111_11111111;	// 37769215  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_WOODLOUSE          = 0b00000010_01000000_0101_1111_11111111;	// 37773311  group 5/0/0
	public static final int GROUPING_NUMBER_ALL_SNAIL              = 0b00000010_01000000_0110_1111_11111111;	// 37777407  group 6/0/0
	public static final int GROUPING_NUMBER_ALL_BIVALVE            = 0b00000010_01000000_0111_1111_11111111;	// 37781503  group 7/0/0
	public static final int GROUPING_NUMBER_ALL_CEPHALOPOD         = 0b00000010_01000000_1000_1111_11111111;	// 37785599  group 8/0/0
	public static final int GROUPING_NUMBER_ALL_WORM               = 0b00000010_01000000_1001_1111_11111111;	// 37789695  group 9/0/0
	public static final int GROUPING_NUMBER_ALL_CNIDARIAN          = 0b00000010_01000000_1010_1111_11111111;	// 37793791  group 10/0/0
	public static final int GROUPING_NUMBER_ALL_ECHINODERM         = 0b00000010_01000000_1011_1111_11111111;	// 37797887  group 11/0/0
	public static final int GROUPING_NUMBER_ALL_SPONGE             = 0b00000010_01000000_1100_1111_11111111;	// 37801983  group 12/0/0
	public static final int GROUPING_NUMBER_ALL_CRITTER            = 0b00000010_01000000_1101_1111_11111111;	// 37806079  group 13/0/0
	public static final int GROUPING_NUMBER_ALL_SPIDER_ORDER       = 0b00000010_01000000_0001_0001_11111111;	// 37753343  order 1/1/0
	public static final int GROUPING_NUMBER_ALL_TARANTULA_ORDER    = 0b00000010_01000000_0001_0010_11111111;	// 37753599  order 1/2/0
	public static final int GROUPING_NUMBER_ALL_HARVESTMAN_ORDER   = 0b00000010_01000000_0001_0011_11111111;	// 37753855  order 1/3/0
	public static final int GROUPING_NUMBER_ALL_WIDOW              = 0b00000010_01000000_0001_0100_11111111;	// 37754111  order 1/4/0
	public static final int GROUPING_NUMBER_ALL_SCORPION_ORDER     = 0b00000010_01000000_0010_0001_11111111;	// 37757439  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_TICK_ORDER         = 0b00000010_01000000_0011_0001_11111111;	// 37761535  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_MITE_ORDER         = 0b00000010_01000000_0011_0010_11111111;	// 37761791  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_CRAYFISH_ORDER     = 0b00000010_01000000_0100_0001_11111111;	// 37765631  order 4/1/0
	public static final int GROUPING_NUMBER_ALL_LOBSTER_ORDER      = 0b00000010_01000000_0100_0010_11111111;	// 37765887  order 4/2/0
	public static final int GROUPING_NUMBER_ALL_CRAB               = 0b00000010_01000000_0100_0011_11111111;	// 37766143  order 4/3/0
	public static final int GROUPING_NUMBER_ALL_SHRIMP_ORDER       = 0b00000010_01000000_0100_0100_11111111;	// 37766399  order 4/4/0
	public static final int GROUPING_NUMBER_ALL_BARNACLE_ORDER     = 0b00000010_01000000_0100_0101_11111111;	// 37766655  order 4/5/0
	public static final int GROUPING_NUMBER_ALL_WATER_FLEA_ORDER   = 0b00000010_01000000_0100_0110_11111111;	// 37766911  order 4/6/0
	public static final int GROUPING_NUMBER_ALL_WOODLOUSE_ORDER    = 0b00000010_01000000_0101_0001_11111111;	// 37769727  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_MILLIPEDE_ORDER    = 0b00000010_01000000_0101_0010_11111111;	// 37769983  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_CENTIPEDE_ORDER    = 0b00000010_01000000_0101_0011_11111111;	// 37770239  order 5/3/0
	public static final int GROUPING_NUMBER_ALL_SNAIL_ORDER        = 0b00000010_01000000_0110_0001_11111111;	// 37773823  order 6/1/0
	public static final int GROUPING_NUMBER_ALL_WHELK_ORDER        = 0b00000010_01000000_0110_0010_11111111;	// 37774079  order 6/2/0
	public static final int GROUPING_NUMBER_ALL_MUSSEL_ORDER       = 0b00000010_01000000_0111_0001_11111111;	// 37777919  order 7/1/0
	public static final int GROUPING_NUMBER_ALL_SQUID              = 0b00000010_01000000_1000_0001_11111111;	// 37782015  order 8/1/0
	public static final int GROUPING_NUMBER_ALL_OCTOPUS_ORDER      = 0b00000010_01000000_1000_0010_11111111;	// 37782271  order 8/2/0
	public static final int GROUPING_NUMBER_ALL_NAUTILUS_ORDER     = 0b00000010_01000000_1000_0011_11111111;	// 37782527  order 8/3/0
	public static final int GROUPING_NUMBER_ALL_EARTHWORM_ORDER    = 0b00000010_01000000_1001_0001_11111111;	// 37786111  order 9/1/0
	public static final int GROUPING_NUMBER_ALL_LEECH_ORDER        = 0b00000010_01000000_1001_0010_11111111;	// 37786367  order 9/2/0
	public static final int GROUPING_NUMBER_ALL_TAPEWORM_ORDER     = 0b00000010_01000000_1001_0011_11111111;	// 37786623  order 9/3/0
	public static final int GROUPING_NUMBER_ALL_ROUNDWORM_ORDER    = 0b00000010_01000000_1001_0100_11111111;	// 37786879  order 9/4/0
	public static final int GROUPING_NUMBER_ALL_FLUKE              = 0b00000010_01000000_1001_0101_11111111;	// 37787135  order 9/5/0
	public static final int GROUPING_NUMBER_ALL_JELLYFISH          = 0b00000010_01000000_1010_0001_11111111;	// 37790207  order 10/1/0
	public static final int GROUPING_NUMBER_ALL_CORAL              = 0b00000010_01000000_1010_0010_11111111;	// 37790463  order 10/2/0
	public static final int GROUPING_NUMBER_ALL_SEA_ANEMONE_ORDER  = 0b00000010_01000000_1010_0011_11111111;	// 37790719  order 10/3/0
	public static final int GROUPING_NUMBER_ALL_POLYP              = 0b00000010_01000000_1010_0100_11111111;	// 37790975  order 10/4/0
	public static final int GROUPING_NUMBER_ALL_STARFISH           = 0b00000010_01000000_1011_0001_11111111;	// 37794303  order 11/1/0
	public static final int GROUPING_NUMBER_ALL_SEA_URCHIN_ORDER   = 0b00000010_01000000_1011_0010_11111111;	// 37794559  order 11/2/0
	public static final int GROUPING_NUMBER_ALL_SEA_CUCUMBER_ORDER = 0b00000010_01000000_1011_0011_11111111;	// 37794815  order 11/3/0
	public static final int GROUPING_NUMBER_ALL_SPONGE_ORDER       = 0b00000010_01000000_1100_0001_11111111;	// 37798399  order 12/1/0
	public static final int GROUPING_NUMBER_ALL_WATER_BEAR         = 0b00000010_01000000_1101_0001_11111111;	// 37802495  order 13/1/0
	public static final int GROUPING_NUMBER_ALL_COMB_JELLY_ORDER   = 0b00000010_01000000_1101_0010_11111111;	// 37802751  order 13/2/0

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_INVERTEBRATES,
			GROUPING_NUMBER_ALL_SPIDER,
			GROUPING_NUMBER_ALL_SCORPION,
			GROUPING_NUMBER_ALL_TICK,
			GROUPING_NUMBER_ALL_CRUSTACEAN,
			GROUPING_NUMBER_ALL_WOODLOUSE,
			GROUPING_NUMBER_ALL_SNAIL,
			GROUPING_NUMBER_ALL_BIVALVE,
			GROUPING_NUMBER_ALL_CEPHALOPOD,
			GROUPING_NUMBER_ALL_WORM,
			GROUPING_NUMBER_ALL_CNIDARIAN,
			GROUPING_NUMBER_ALL_ECHINODERM,
			GROUPING_NUMBER_ALL_SPONGE,
			GROUPING_NUMBER_ALL_CRITTER,
			GROUPING_NUMBER_ALL_SPIDER_ORDER,
			GROUPING_NUMBER_ALL_TARANTULA_ORDER,
			GROUPING_NUMBER_ALL_HARVESTMAN_ORDER,
			GROUPING_NUMBER_ALL_WIDOW,
			GROUPING_NUMBER_ALL_SCORPION_ORDER,
			GROUPING_NUMBER_ALL_TICK_ORDER,
			GROUPING_NUMBER_ALL_MITE_ORDER,
			GROUPING_NUMBER_ALL_CRAYFISH_ORDER,
			GROUPING_NUMBER_ALL_LOBSTER_ORDER,
			GROUPING_NUMBER_ALL_CRAB,
			GROUPING_NUMBER_ALL_SHRIMP_ORDER,
			GROUPING_NUMBER_ALL_BARNACLE_ORDER,
			GROUPING_NUMBER_ALL_WATER_FLEA_ORDER,
			GROUPING_NUMBER_ALL_WOODLOUSE_ORDER,
			GROUPING_NUMBER_ALL_MILLIPEDE_ORDER,
			GROUPING_NUMBER_ALL_CENTIPEDE_ORDER,
			GROUPING_NUMBER_ALL_SNAIL_ORDER,
			GROUPING_NUMBER_ALL_WHELK_ORDER,
			GROUPING_NUMBER_ALL_MUSSEL_ORDER,
			GROUPING_NUMBER_ALL_SQUID,
			GROUPING_NUMBER_ALL_OCTOPUS_ORDER,
			GROUPING_NUMBER_ALL_NAUTILUS_ORDER,
			GROUPING_NUMBER_ALL_EARTHWORM_ORDER,
			GROUPING_NUMBER_ALL_LEECH_ORDER,
			GROUPING_NUMBER_ALL_TAPEWORM_ORDER,
			GROUPING_NUMBER_ALL_ROUNDWORM_ORDER,
			GROUPING_NUMBER_ALL_FLUKE,
			GROUPING_NUMBER_ALL_JELLYFISH,
			GROUPING_NUMBER_ALL_CORAL,
			GROUPING_NUMBER_ALL_SEA_ANEMONE_ORDER,
			GROUPING_NUMBER_ALL_POLYP,
			GROUPING_NUMBER_ALL_STARFISH,
			GROUPING_NUMBER_ALL_SEA_URCHIN_ORDER,
			GROUPING_NUMBER_ALL_SEA_CUCUMBER_ORDER,
			GROUPING_NUMBER_ALL_SPONGE_ORDER,
			GROUPING_NUMBER_ALL_WATER_BEAR,
			GROUPING_NUMBER_ALL_COMB_JELLY_ORDER));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_INVERTEBRATES));

	// group 1
	public static final int LEXEMID_LOWERVALUE_SPIDER           = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_SPIDER_ORDER     = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GARDEN_SPIDER    = 0b0001_0001_00000001;	// 4353  species 1/1/1
	public static final int LEXEMID_LOWERVALUE_HOUSE_SPIDER     = 0b0001_0001_00000010;	// 4354  species 1/1/2
	public static final int LEXEMID_LOWERVALUE_WOLF_SPIDER      = 0b0001_0001_00000011;	// 4355  species 1/1/3
	public static final int LEXEMID_LOWERVALUE_JUMPING_SPIDER   = 0b0001_0001_00000100;	// 4356  species 1/1/4
	public static final int LEXEMID_LOWERVALUE_WATER_SPIDER     = 0b0001_0001_00000101;	// 4357  species 1/1/5
	public static final int LEXEMID_LOWERVALUE_CRAB_SPIDER      = 0b0001_0001_00000110;	// 4358  species 1/1/6
	public static final int LEXEMID_LOWERVALUE_TARANTULA_ORDER  = 0b0001_0010_00000000;	// 4608  order 1/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_TARANTULA        = 0b0001_0010_00000001;	// 4609  species 1/2/1
	public static final int LEXEMID_LOWERVALUE_HARVESTMAN_ORDER = 0b0001_0011_00000000;	// 4864  order 1/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_HARVESTMAN       = 0b0001_0011_00000001;	// 4865  species 1/3/1
	public static final int LEXEMID_LOWERVALUE_WIDOW            = 0b0001_0100_00000000;	// 5120  order 1/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_BLACK_WIDOW      = 0b0001_0100_00000001;	// 5121  species 1/4/1

	// group 2
	public static final int LEXEMID_LOWERVALUE_SCORPION         = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_SCORPION_ORDER   = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_YELLOW_SCORPION  = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_EMPEROR_SCORPION = 0b0010_0001_00000010;	// 8450  species 2/1/2
	public static final int LEXEMID_LOWERVALUE_DEATHSTALKER     = 0b0010_0001_00000011;	// 8451  species 2/1/3

	// group 3
	public static final int LEXEMID_LOWERVALUE_TICK             = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_TICK_ORDER       = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_CASTOR_BEAN_TICK = 0b0011_0001_00000001;	// 12545  species 3/1/1
	public static final int LEXEMID_LOWERVALUE_MITE_ORDER       = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_MITE             = 0b0011_0010_00000001;	// 12801  species 3/2/1
	public static final int LEXEMID_LOWERVALUE_HARVEST_MITE     = 0b0011_0010_00000010;	// 12802  species 3/2/2
	public static final int LEXEMID_LOWERVALUE_DUST_MITE        = 0b0011_0010_00000011;	// 12803  species 3/2/3

	// group 4
	public static final int LEXEMID_LOWERVALUE_CRUSTACEAN       = 0b0100_0000_00000000;	// 16384  group 4/0/0
	public static final int LEXEMID_LOWERVALUE_CRAYFISH_ORDER   = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_CRAYFISH         = 0b0100_0001_00000001;	// 16641  species 4/1/1
	public static final int LEXEMID_LOWERVALUE_LOBSTER_ORDER    = 0b0100_0010_00000000;	// 16896  order 4/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_LOBSTER          = 0b0100_0010_00000001;	// 16897  species 4/2/1
	public static final int LEXEMID_LOWERVALUE_SPINY_LOBSTER    = 0b0100_0010_00000010;	// 16898  species 4/2/2
	public static final int LEXEMID_LOWERVALUE_CRAB             = 0b0100_0011_00000000;	// 17152  order 4/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_SHORE_CRAB       = 0b0100_0011_00000001;	// 17153  species 4/3/1
	public static final int LEXEMID_LOWERVALUE_HERMIT_CRAB      = 0b0100_0011_00000010;	// 17154  species 4/3/2
	public static final int LEXEMID_LOWERVALUE_KING_CRAB        = 0b0100_0011_00000011;	// 17155  species 4/3/3
	public static final int LEXEMID_LOWERVALUE_SHRIMP_ORDER     = 0b0100_0100_00000000;	// 17408  order 4/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_SHRIMP           = 0b0100_0100_00000001;	// 17409  species 4/4/1
	public static final int LEXEMID_LOWERVALUE_KRILL            = 0b0100_0100_00000010;	// 17410  species 4/4/2
	public static final int LEXEMID_LOWERVALUE_BARNACLE_ORDER   = 0b0100_0101_00000000;	// 17664  order 4/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_BARNACLE         = 0b0100_0101_00000001;	// 17665  species 4/5/1
	public static final int LEXEMID_LOWERVALUE_WATER_FLEA_ORDER = 0b0100_0110_00000000;	// 17920  order 4/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_WATER_FLEA       = 0b0100_0110_00000001;	// 17921  species 4/6/1

	// group 5
	public static final int LEXEMID_LOWERVALUE_WOODLOUSE       = 0b0101_0000_00000000;	// 20480  group 5/0/0
	public static final int LEXEMID_LOWERVALUE_WOODLOUSE_ORDER = 0b0101_0001_00000000;	// 20736  order 5/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_ROUGH_WOODLOUSE = 0b0101_0001_00000001;	// 20737  species 5/1/1
	public static final int LEXEMID_LOWERVALUE_PILLBUG         = 0b0101_0001_00000010;	// 20738  species 5/1/2
	public static final int LEXEMID_LOWERVALUE_MILLIPEDE_ORDER = 0b0101_0010_00000000;	// 20992  order 5/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_MILLIPEDE       = 0b0101_0010_00000001;	// 20993  species 5/2/1
	public static final int LEXEMID_LOWERVALUE_CENTIPEDE_ORDER = 0b0101_0011_00000000;	// 21248  order 5/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_CENTIPEDE       = 0b0101_0011_00000001;	// 21249  species 5/3/1

	// group 6
	public static final int LEXEMID_LOWERVALUE_SNAIL            = 0b0110_0000_00000000;	// 24576  group 6/0/0
	public static final int LEXEMID_LOWERVALUE_SNAIL_ORDER      = 0b0110_0001_00000000;	// 24832  order 6/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_ROMAN_SNAIL      = 0b0110_0001_00000001;	// 24833  species 6/1/1
	public static final int LEXEMID_LOWERVALUE_SLUG             = 0b0110_0001_00000010;	// 24834  species 6/1/2
	public static final int LEXEMID_LOWERVALUE_GARDEN_SNAIL     = 0b0110_0001_00000011;	// 24835  species 6/1/3
	public static final int LEXEMID_LOWERVALUE_LEOPARD_SLUG     = 0b0110_0001_00000100;	// 24836  species 6/1/4
	public static final int LEXEMID_LOWERVALUE_WHELK_ORDER      = 0b0110_0010_00000000;	// 25088  order 6/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_WHELK            = 0b0110_0010_00000001;	// 25089  species 6/2/1
	public static final int LEXEMID_LOWERVALUE_PERIWINKLE       = 0b0110_0010_00000010;	// 25090  species 6/2/2
	public static final int LEXEMID_LOWERVALUE_PURPLE_DYE_MUREX = 0b0110_0010_00000011;	// 25091  species 6/2/3
	public static final int LEXEMID_LOWERVALUE_COWRIE           = 0b0110_0010_00000100;	// 25092  species 6/2/4

	// group 7
	public static final int LEXEMID_LOWERVALUE_BIVALVE      = 0b0111_0000_00000000;	// 28672  group 7/0/0
	public static final int LEXEMID_LOWERVALUE_MUSSEL_ORDER = 0b0111_0001_00000000;	// 28928  order 7/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_MUSSEL       = 0b0111_0001_00000001;	// 28929  species 7/1/1
	public static final int LEXEMID_LOWERVALUE_OYSTER       = 0b0111_0001_00000010;	// 28930  species 7/1/2
	public static final int LEXEMID_LOWERVALUE_PEARL_MUSSEL = 0b0111_0001_00000011;	// 28931  species 7/1/3
	public static final int LEXEMID_LOWERVALUE_COCKLE       = 0b0111_0001_00000100;	// 28932  species 7/1/4
	public static final int LEXEMID_LOWERVALUE_SCALLOP      = 0b0111_0001_00000101;	// 28933  species 7/1/5
	public static final int LEXEMID_LOWERVALUE_CLAM         = 0b0111_0001_00000110;	// 28934  species 7/1/6

	// group 8
	public static final int LEXEMID_LOWERVALUE_CEPHALOPOD          = 0b1000_0000_00000000;	// 32768  group 8/0/0
	public static final int LEXEMID_LOWERVALUE_SQUID               = 0b1000_0001_00000000;	// 33024  order 8/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_CUTTLEFISH          = 0b1000_0001_00000001;	// 33025  species 8/1/1
	public static final int LEXEMID_LOWERVALUE_COMMON_SQUID        = 0b1000_0001_00000010;	// 33026  species 8/1/2
	public static final int LEXEMID_LOWERVALUE_OCTOPUS_ORDER       = 0b1000_0010_00000000;	// 33280  order 8/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_OCTOPUS             = 0b1000_0010_00000001;	// 33281  species 8/2/1
	public static final int LEXEMID_LOWERVALUE_BLUE_RINGED_OCTOPUS = 0b1000_0010_00000010;	// 33282  species 8/2/2
	public static final int LEXEMID_LOWERVALUE_NAUTILUS_ORDER      = 0b1000_0011_00000000;	// 33536  order 8/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_NAUTILUS            = 0b1000_0011_00000001;	// 33537  species 8/3/1

	// group 9
	public static final int LEXEMID_LOWERVALUE_WORM            = 0b1001_0000_00000000;	// 36864  group 9/0/0
	public static final int LEXEMID_LOWERVALUE_EARTHWORM_ORDER = 0b1001_0001_00000000;	// 37120  order 9/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_EARTHWORM       = 0b1001_0001_00000001;	// 37121  species 9/1/1
	public static final int LEXEMID_LOWERVALUE_LUGWORM         = 0b1001_0001_00000010;	// 37122  species 9/1/2
	public static final int LEXEMID_LOWERVALUE_LEECH_ORDER     = 0b1001_0010_00000000;	// 37376  order 9/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_LEECH           = 0b1001_0010_00000001;	// 37377  species 9/2/1
	public static final int LEXEMID_LOWERVALUE_HORSE_LEECH     = 0b1001_0010_00000010;	// 37378  species 9/2/2
	public static final int LEXEMID_LOWERVALUE_TAPEWORM_ORDER  = 0b1001_0011_00000000;	// 37632  order 9/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_TAPEWORM        = 0b1001_0011_00000001;	// 37633  species 9/3/1
	public static final int LEXEMID_LOWERVALUE_ROUNDWORM_ORDER = 0b1001_0100_00000000;	// 37888  order 9/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_ROUNDWORM       = 0b1001_0100_00000001;	// 37889  species 9/4/1
	public static final int LEXEMID_LOWERVALUE_TRICHINA        = 0b1001_0100_00000010;	// 37890  species 9/4/2
	public static final int LEXEMID_LOWERVALUE_FLUKE           = 0b1001_0101_00000000;	// 38144  order 9/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_LIVER_FLUKE     = 0b1001_0101_00000001;	// 38145  species 9/5/1

	// group 10
	public static final int LEXEMID_LOWERVALUE_CNIDARIAN            = 0b1010_0000_00000000;	// 40960  group 10/0/0
	public static final int LEXEMID_LOWERVALUE_JELLYFISH            = 0b1010_0001_00000000;	// 41216  order 10/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_MOON_JELLYFISH       = 0b1010_0001_00000001;	// 41217  species 10/1/1
	public static final int LEXEMID_LOWERVALUE_PORTUGUESE_MAN_OWAR  = 0b1010_0001_00000010;	// 41218  species 10/1/2
	public static final int LEXEMID_LOWERVALUE_BOX_JELLYFISH        = 0b1010_0001_00000011;	// 41219  species 10/1/3
	public static final int LEXEMID_LOWERVALUE_LIONS_MANE_JELLYFISH = 0b1010_0001_00000100;	// 41220  species 10/1/4
	public static final int LEXEMID_LOWERVALUE_CORAL                = 0b1010_0010_00000000;	// 41472  order 10/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_RED_CORAL            = 0b1010_0010_00000001;	// 41473  species 10/2/1
	public static final int LEXEMID_LOWERVALUE_BRAIN_CORAL          = 0b1010_0010_00000010;	// 41474  species 10/2/2
	public static final int LEXEMID_LOWERVALUE_SEA_ANEMONE_ORDER    = 0b1010_0011_00000000;	// 41728  order 10/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_SEA_ANEMONE          = 0b1010_0011_00000001;	// 41729  species 10/3/1
	public static final int LEXEMID_LOWERVALUE_POLYP                = 0b1010_0100_00000000;	// 41984  order 10/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_FRESHWATER_POLYP     = 0b1010_0100_00000001;	// 41985  species 10/4/1

	// group 11
	public static final int LEXEMID_LOWERVALUE_ECHINODERM         = 0b1011_0000_00000000;	// 45056  group 11/0/0
	public static final int LEXEMID_LOWERVALUE_STARFISH           = 0b1011_0001_00000000;	// 45312  order 11/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_COMMON_STARFISH    = 0b1011_0001_00000001;	// 45313  species 11/1/1
	public static final int LEXEMID_LOWERVALUE_SEA_URCHIN_ORDER   = 0b1011_0010_00000000;	// 45568  order 11/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_SEA_URCHIN         = 0b1011_0010_00000001;	// 45569  species 11/2/1
	public static final int LEXEMID_LOWERVALUE_SEA_CUCUMBER_ORDER = 0b1011_0011_00000000;	// 45824  order 11/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_SEA_CUCUMBER       = 0b1011_0011_00000001;	// 45825  species 11/3/1

	// group 12
	public static final int LEXEMID_LOWERVALUE_SPONGE       = 0b1100_0000_00000000;	// 49152  group 12/0/0
	public static final int LEXEMID_LOWERVALUE_SPONGE_ORDER = 0b1100_0001_00000000;	// 49408  order 12/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_BATH_SPONGE  = 0b1100_0001_00000001;	// 49409  species 12/1/1

	// group 13
	public static final int LEXEMID_LOWERVALUE_CRITTER          = 0b1101_0000_00000000;	// 53248  group 13/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_WATER_BEAR       = 0b1101_0001_00000000;	// 53504  order 13/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_TARDIGRADE       = 0b1101_0001_00000001;	// 53505  species 13/1/1
	public static final int LEXEMID_LOWERVALUE_COMB_JELLY_ORDER = 0b1101_0010_00000000;	// 53760  order 13/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_COMB_JELLY       = 0b1101_0010_00000001;	// 53761  species 13/2/1
}
