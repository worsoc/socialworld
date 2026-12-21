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
 * The grouping numbers of the insects (praefix 544, lexem id higher value 26): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognInsect {

	private SognInsect() {
	}

	public static final int GROUPING_NUMBER_ALL_INSECTS             = 0b00000010_00100000_1111_1111_11111111;	// 35717119  family
	public static final int GROUPING_NUMBER_ALL_SOCIAL_INSECT       = 0b00000010_00100000_0001_1111_11111111;	// 35659775  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_BUTTERFLY           = 0b00000010_00100000_0010_1111_11111111;	// 35663871  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_BEETLE              = 0b00000010_00100000_0011_1111_11111111;	// 35667967  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_FLY                 = 0b00000010_00100000_0100_1111_11111111;	// 35672063  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_LOCUST              = 0b00000010_00100000_0101_1111_11111111;	// 35676159  group 5/0/0
	public static final int GROUPING_NUMBER_ALL_DRAGONFLY           = 0b00000010_00100000_0110_1111_11111111;	// 35680255  group 6/0/0
	public static final int GROUPING_NUMBER_ALL_STORAGE_PEST        = 0b00000010_00100000_0111_1111_11111111;	// 35684351  group 7/0/0
	public static final int GROUPING_NUMBER_ALL_BODY_PARASITE       = 0b00000010_00100000_1000_1111_11111111;	// 35688447  group 8/0/0
	public static final int GROUPING_NUMBER_ALL_OTHER_INSECT        = 0b00000010_00100000_1001_1111_11111111;	// 35692543  group 9/0/0
	public static final int GROUPING_NUMBER_ALL_BEE                 = 0b00000010_00100000_0001_0001_11111111;	// 35656191  order 1/1/0
	public static final int GROUPING_NUMBER_ALL_WASP_ORDER          = 0b00000010_00100000_0001_0010_11111111;	// 35656447  order 1/2/0
	public static final int GROUPING_NUMBER_ALL_ANT_ORDER           = 0b00000010_00100000_0001_0011_11111111;	// 35656703  order 1/3/0
	public static final int GROUPING_NUMBER_ALL_TERMITE_ORDER       = 0b00000010_00100000_0001_0100_11111111;	// 35656959  order 1/4/0
	public static final int GROUPING_NUMBER_ALL_BUTTERFLY_ORDER     = 0b00000010_00100000_0010_0001_11111111;	// 35660287  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_MOTH                = 0b00000010_00100000_0010_0010_11111111;	// 35660543  order 2/2/0
	public static final int GROUPING_NUMBER_ALL_SILKWORM_ORDER      = 0b00000010_00100000_0010_0011_11111111;	// 35660799  order 2/3/0
	public static final int GROUPING_NUMBER_ALL_COCKCHAFER_ORDER    = 0b00000010_00100000_0011_0001_11111111;	// 35664383  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_STAG_BEETLE_ORDER   = 0b00000010_00100000_0011_0010_11111111;	// 35664639  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_LADYBIRD_ORDER      = 0b00000010_00100000_0011_0011_11111111;	// 35664895  order 3/3/0
	public static final int GROUPING_NUMBER_ALL_DUNG_BEETLE_ORDER   = 0b00000010_00100000_0011_0100_11111111;	// 35665151  order 3/4/0
	public static final int GROUPING_NUMBER_ALL_GLOWWORM_ORDER      = 0b00000010_00100000_0011_0101_11111111;	// 35665407  order 3/5/0
	public static final int GROUPING_NUMBER_ALL_GROUND_BEETLE_ORDER = 0b00000010_00100000_0011_0110_11111111;	// 35665663  order 3/6/0
	public static final int GROUPING_NUMBER_ALL_BARK_BEETLE_ORDER   = 0b00000010_00100000_0011_0111_11111111;	// 35665919  order 3/7/0
	public static final int GROUPING_NUMBER_ALL_LEAF_BEETLE         = 0b00000010_00100000_0011_1000_11111111;	// 35666175  order 3/8/0
	public static final int GROUPING_NUMBER_ALL_SCARAB              = 0b00000010_00100000_0011_1001_11111111;	// 35666431  order 3/9/0
	public static final int GROUPING_NUMBER_ALL_LONGHORN            = 0b00000010_00100000_0011_1010_11111111;	// 35666687  order 3/10/0
	public static final int GROUPING_NUMBER_ALL_DIVING_BEETLE_ORDER = 0b00000010_00100000_0011_1011_11111111;	// 35666943  order 3/11/0
	public static final int GROUPING_NUMBER_ALL_FLY_ORDER           = 0b00000010_00100000_0100_0001_11111111;	// 35668479  order 4/1/0
	public static final int GROUPING_NUMBER_ALL_MOSQUITO_ORDER      = 0b00000010_00100000_0100_0010_11111111;	// 35668735  order 4/2/0
	public static final int GROUPING_NUMBER_ALL_GRASSHOPPER         = 0b00000010_00100000_0101_0001_11111111;	// 35672575  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_CRICKET             = 0b00000010_00100000_0101_0010_11111111;	// 35672831  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_CICADA_ORDER        = 0b00000010_00100000_0101_0011_11111111;	// 35673087  order 5/3/0
	public static final int GROUPING_NUMBER_ALL_MANTIS              = 0b00000010_00100000_0101_0100_11111111;	// 35673343  order 5/4/0
	public static final int GROUPING_NUMBER_ALL_STICK_INSECT_ORDER  = 0b00000010_00100000_0101_0101_11111111;	// 35673599  order 5/5/0
	public static final int GROUPING_NUMBER_ALL_DRAGONFLY_ORDER     = 0b00000010_00100000_0110_0001_11111111;	// 35676671  order 6/1/0
	public static final int GROUPING_NUMBER_ALL_DAMSELFLY_ORDER     = 0b00000010_00100000_0110_0010_11111111;	// 35676927  order 6/2/0
	public static final int GROUPING_NUMBER_ALL_WEEVIL              = 0b00000010_00100000_0111_0001_11111111;	// 35680767  order 7/1/0
	public static final int GROUPING_NUMBER_ALL_FLOUR_MOTH_ORDER    = 0b00000010_00100000_0111_0010_11111111;	// 35681023  order 7/2/0
	public static final int GROUPING_NUMBER_ALL_COCKROACH_ORDER     = 0b00000010_00100000_0111_0011_11111111;	// 35681279  order 7/3/0
	public static final int GROUPING_NUMBER_ALL_WOODWORM_ORDER      = 0b00000010_00100000_0111_0100_11111111;	// 35681535  order 7/4/0
	public static final int GROUPING_NUMBER_ALL_FLEA_ORDER          = 0b00000010_00100000_1000_0001_11111111;	// 35684863  order 8/1/0
	public static final int GROUPING_NUMBER_ALL_LOUSE_ORDER         = 0b00000010_00100000_1000_0010_11111111;	// 35685119  order 8/2/0
	public static final int GROUPING_NUMBER_ALL_BUG                 = 0b00000010_00100000_1000_0011_11111111;	// 35685375  order 8/3/0
	public static final int GROUPING_NUMBER_ALL_EARWIG_ORDER        = 0b00000010_00100000_1001_0001_11111111;	// 35688959  order 9/1/0
	public static final int GROUPING_NUMBER_ALL_SILVERFISH_ORDER    = 0b00000010_00100000_1001_0010_11111111;	// 35689215  order 9/2/0
	public static final int GROUPING_NUMBER_ALL_MAYFLY_ORDER        = 0b00000010_00100000_1001_0011_11111111;	// 35689471  order 9/3/0
	public static final int GROUPING_NUMBER_ALL_CADDISFLY_ORDER     = 0b00000010_00100000_1001_0100_11111111;	// 35689727  order 9/4/0
	public static final int GROUPING_NUMBER_ALL_POND_SKATER_ORDER   = 0b00000010_00100000_1001_0101_11111111;	// 35689983  order 9/5/0

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_INSECTS,
			GROUPING_NUMBER_ALL_SOCIAL_INSECT,
			GROUPING_NUMBER_ALL_BUTTERFLY,
			GROUPING_NUMBER_ALL_BEETLE,
			GROUPING_NUMBER_ALL_FLY,
			GROUPING_NUMBER_ALL_LOCUST,
			GROUPING_NUMBER_ALL_DRAGONFLY,
			GROUPING_NUMBER_ALL_STORAGE_PEST,
			GROUPING_NUMBER_ALL_BODY_PARASITE,
			GROUPING_NUMBER_ALL_OTHER_INSECT,
			GROUPING_NUMBER_ALL_BEE,
			GROUPING_NUMBER_ALL_WASP_ORDER,
			GROUPING_NUMBER_ALL_ANT_ORDER,
			GROUPING_NUMBER_ALL_TERMITE_ORDER,
			GROUPING_NUMBER_ALL_BUTTERFLY_ORDER,
			GROUPING_NUMBER_ALL_MOTH,
			GROUPING_NUMBER_ALL_SILKWORM_ORDER,
			GROUPING_NUMBER_ALL_COCKCHAFER_ORDER,
			GROUPING_NUMBER_ALL_STAG_BEETLE_ORDER,
			GROUPING_NUMBER_ALL_LADYBIRD_ORDER,
			GROUPING_NUMBER_ALL_DUNG_BEETLE_ORDER,
			GROUPING_NUMBER_ALL_GLOWWORM_ORDER,
			GROUPING_NUMBER_ALL_GROUND_BEETLE_ORDER,
			GROUPING_NUMBER_ALL_BARK_BEETLE_ORDER,
			GROUPING_NUMBER_ALL_LEAF_BEETLE,
			GROUPING_NUMBER_ALL_SCARAB,
			GROUPING_NUMBER_ALL_LONGHORN,
			GROUPING_NUMBER_ALL_DIVING_BEETLE_ORDER,
			GROUPING_NUMBER_ALL_FLY_ORDER,
			GROUPING_NUMBER_ALL_MOSQUITO_ORDER,
			GROUPING_NUMBER_ALL_GRASSHOPPER,
			GROUPING_NUMBER_ALL_CRICKET,
			GROUPING_NUMBER_ALL_CICADA_ORDER,
			GROUPING_NUMBER_ALL_MANTIS,
			GROUPING_NUMBER_ALL_STICK_INSECT_ORDER,
			GROUPING_NUMBER_ALL_DRAGONFLY_ORDER,
			GROUPING_NUMBER_ALL_DAMSELFLY_ORDER,
			GROUPING_NUMBER_ALL_WEEVIL,
			GROUPING_NUMBER_ALL_FLOUR_MOTH_ORDER,
			GROUPING_NUMBER_ALL_COCKROACH_ORDER,
			GROUPING_NUMBER_ALL_WOODWORM_ORDER,
			GROUPING_NUMBER_ALL_FLEA_ORDER,
			GROUPING_NUMBER_ALL_LOUSE_ORDER,
			GROUPING_NUMBER_ALL_BUG,
			GROUPING_NUMBER_ALL_EARWIG_ORDER,
			GROUPING_NUMBER_ALL_SILVERFISH_ORDER,
			GROUPING_NUMBER_ALL_MAYFLY_ORDER,
			GROUPING_NUMBER_ALL_CADDISFLY_ORDER,
			GROUPING_NUMBER_ALL_POND_SKATER_ORDER));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_INSECTS));

	// group 1
	public static final int LEXEMID_LOWERVALUE_SOCIAL_INSECT    = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_BEE              = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_HONEY_BEE        = 0b0001_0001_00000001;	// 4353  species 1/1/1
	public static final int LEXEMID_LOWERVALUE_HONEY_BEE_COLONY = 0b0001_0001_00000010;	// 4354  species 1/1/2
	public static final int LEXEMID_LOWERVALUE_BUMBLEBEE        = 0b0001_0001_00000011;	// 4355  species 1/1/3
	public static final int LEXEMID_LOWERVALUE_MASON_BEE        = 0b0001_0001_00000100;	// 4356  species 1/1/4
	public static final int LEXEMID_LOWERVALUE_WASP_ORDER       = 0b0001_0010_00000000;	// 4608  order 1/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_WASP             = 0b0001_0010_00000001;	// 4609  species 1/2/1
	public static final int LEXEMID_LOWERVALUE_WASP_NEST        = 0b0001_0010_00000010;	// 4610  species 1/2/2
	public static final int LEXEMID_LOWERVALUE_HORNET           = 0b0001_0010_00000011;	// 4611  species 1/2/3
	public static final int LEXEMID_LOWERVALUE_ANT_ORDER        = 0b0001_0011_00000000;	// 4864  order 1/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_ANT              = 0b0001_0011_00000001;	// 4865  species 1/3/1
	public static final int LEXEMID_LOWERVALUE_ANT_HILL         = 0b0001_0011_00000010;	// 4866  species 1/3/2
	public static final int LEXEMID_LOWERVALUE_BLACK_GARDEN_ANT = 0b0001_0011_00000011;	// 4867  species 1/3/3
	public static final int LEXEMID_LOWERVALUE_ARMY_ANT         = 0b0001_0011_00000100;	// 4868  species 1/3/4
	public static final int LEXEMID_LOWERVALUE_LEAFCUTTER_ANT   = 0b0001_0011_00000101;	// 4869  species 1/3/5
	public static final int LEXEMID_LOWERVALUE_TERMITE_ORDER    = 0b0001_0100_00000000;	// 5120  order 1/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_TERMITE          = 0b0001_0100_00000001;	// 5121  species 1/4/1
	public static final int LEXEMID_LOWERVALUE_TERMITE_MOUND    = 0b0001_0100_00000010;	// 5122  species 1/4/2

	// group 2
	public static final int LEXEMID_LOWERVALUE_BUTTERFLY            = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_BUTTERFLY_ORDER      = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_CABBAGE_WHITE        = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_PEACOCK_BUTTERFLY    = 0b0010_0001_00000010;	// 8450  species 2/1/2
	public static final int LEXEMID_LOWERVALUE_SWALLOWTAIL          = 0b0010_0001_00000011;	// 8451  species 2/1/3
	public static final int LEXEMID_LOWERVALUE_BRIMSTONE            = 0b0010_0001_00000100;	// 8452  species 2/1/4
	public static final int LEXEMID_LOWERVALUE_RED_ADMIRAL          = 0b0010_0001_00000101;	// 8453  species 2/1/5
	public static final int LEXEMID_LOWERVALUE_MONARCH_BUTTERFLY    = 0b0010_0001_00000110;	// 8454  species 2/1/6
	public static final int LEXEMID_LOWERVALUE_MOTH                 = 0b0010_0010_00000000;	// 8704  order 2/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_CLOTHES_MOTH         = 0b0010_0010_00000001;	// 8705  species 2/2/1
	public static final int LEXEMID_LOWERVALUE_DEATHS_HEAD_HAWKMOTH = 0b0010_0010_00000010;	// 8706  species 2/2/2
	public static final int LEXEMID_LOWERVALUE_GYPSY_MOTH           = 0b0010_0010_00000011;	// 8707  species 2/2/3
	public static final int LEXEMID_LOWERVALUE_SILKWORM_ORDER       = 0b0010_0011_00000000;	// 8960  order 2/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_SILKWORM             = 0b0010_0011_00000001;	// 8961  species 2/3/1

	// group 3
	public static final int LEXEMID_LOWERVALUE_BEETLE              = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_COCKCHAFER_ORDER    = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_COCKCHAFER          = 0b0011_0001_00000001;	// 12545  species 3/1/1
	public static final int LEXEMID_LOWERVALUE_STAG_BEETLE_ORDER   = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_STAG_BEETLE         = 0b0011_0010_00000001;	// 12801  species 3/2/1
	public static final int LEXEMID_LOWERVALUE_LADYBIRD_ORDER      = 0b0011_0011_00000000;	// 13056  order 3/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_LADYBIRD            = 0b0011_0011_00000001;	// 13057  species 3/3/1
	public static final int LEXEMID_LOWERVALUE_TWO_SPOT_LADYBIRD   = 0b0011_0011_00000010;	// 13058  species 3/3/2
	public static final int LEXEMID_LOWERVALUE_DUNG_BEETLE_ORDER   = 0b0011_0100_00000000;	// 13312  order 3/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_DUNG_BEETLE         = 0b0011_0100_00000001;	// 13313  species 3/4/1
	public static final int LEXEMID_LOWERVALUE_GLOWWORM_ORDER      = 0b0011_0101_00000000;	// 13568  order 3/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_GLOWWORM            = 0b0011_0101_00000001;	// 13569  species 3/5/1
	public static final int LEXEMID_LOWERVALUE_GROUND_BEETLE_ORDER = 0b0011_0110_00000000;	// 13824  order 3/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_GROUND_BEETLE       = 0b0011_0110_00000001;	// 13825  species 3/6/1
	public static final int LEXEMID_LOWERVALUE_BARK_BEETLE_ORDER   = 0b0011_0111_00000000;	// 14080  order 3/7/0, without a class
	public static final int LEXEMID_LOWERVALUE_BARK_BEETLE         = 0b0011_0111_00000001;	// 14081  species 3/7/1
	public static final int LEXEMID_LOWERVALUE_LEAF_BEETLE         = 0b0011_1000_00000000;	// 14336  order 3/8/0, without a class
	public static final int LEXEMID_LOWERVALUE_COLORADO_BEETLE     = 0b0011_1000_00000001;	// 14337  species 3/8/1
	public static final int LEXEMID_LOWERVALUE_SCARAB              = 0b0011_1001_00000000;	// 14592  order 3/9/0, without a class
	public static final int LEXEMID_LOWERVALUE_SACRED_SCARAB       = 0b0011_1001_00000001;	// 14593  species 3/9/1
	public static final int LEXEMID_LOWERVALUE_LONGHORN            = 0b0011_1010_00000000;	// 14848  order 3/10/0, without a class
	public static final int LEXEMID_LOWERVALUE_LONGHORN_BEETLE     = 0b0011_1010_00000001;	// 14849  species 3/10/1
	public static final int LEXEMID_LOWERVALUE_DIVING_BEETLE_ORDER = 0b0011_1011_00000000;	// 15104  order 3/11/0, without a class
	public static final int LEXEMID_LOWERVALUE_DIVING_BEETLE       = 0b0011_1011_00000001;	// 15105  species 3/11/1

	// group 4
	public static final int LEXEMID_LOWERVALUE_FLY            = 0b0100_0000_00000000;	// 16384  group 4/0/0
	public static final int LEXEMID_LOWERVALUE_FLY_ORDER      = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_HOUSEFLY       = 0b0100_0001_00000001;	// 16641  species 4/1/1
	public static final int LEXEMID_LOWERVALUE_HORSEFLY       = 0b0100_0001_00000010;	// 16642  species 4/1/2
	public static final int LEXEMID_LOWERVALUE_BLUEBOTTLE     = 0b0100_0001_00000011;	// 16643  species 4/1/3
	public static final int LEXEMID_LOWERVALUE_HOVERFLY       = 0b0100_0001_00000100;	// 16644  species 4/1/4
	public static final int LEXEMID_LOWERVALUE_TSETSE_FLY     = 0b0100_0001_00000101;	// 16645  species 4/1/5
	public static final int LEXEMID_LOWERVALUE_FRUIT_FLY      = 0b0100_0001_00000110;	// 16646  species 4/1/6
	public static final int LEXEMID_LOWERVALUE_MOSQUITO_ORDER = 0b0100_0010_00000000;	// 16896  order 4/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_MOSQUITO       = 0b0100_0010_00000001;	// 16897  species 4/2/1
	public static final int LEXEMID_LOWERVALUE_MOSQUITO_SWARM = 0b0100_0010_00000010;	// 16898  species 4/2/2
	public static final int LEXEMID_LOWERVALUE_MIDGE          = 0b0100_0010_00000011;	// 16899  species 4/2/3
	public static final int LEXEMID_LOWERVALUE_CRANE_FLY      = 0b0100_0010_00000100;	// 16900  species 4/2/4

	// group 5
	public static final int LEXEMID_LOWERVALUE_LOCUST             = 0b0101_0000_00000000;	// 20480  group 5/0/0
	public static final int LEXEMID_LOWERVALUE_GRASSHOPPER        = 0b0101_0001_00000000;	// 20736  order 5/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_MIGRATORY_LOCUST   = 0b0101_0001_00000001;	// 20737  species 5/1/1
	public static final int LEXEMID_LOWERVALUE_LOCUST_SWARM       = 0b0101_0001_00000010;	// 20738  species 5/1/2
	public static final int LEXEMID_LOWERVALUE_BUSH_CRICKET       = 0b0101_0001_00000011;	// 20739  species 5/1/3
	public static final int LEXEMID_LOWERVALUE_CRICKET            = 0b0101_0010_00000000;	// 20992  order 5/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_FIELD_CRICKET      = 0b0101_0010_00000001;	// 20993  species 5/2/1
	public static final int LEXEMID_LOWERVALUE_MOLE_CRICKET       = 0b0101_0010_00000010;	// 20994  species 5/2/2
	public static final int LEXEMID_LOWERVALUE_HOUSE_CRICKET      = 0b0101_0010_00000011;	// 20995  species 5/2/3
	public static final int LEXEMID_LOWERVALUE_CICADA_ORDER       = 0b0101_0011_00000000;	// 21248  order 5/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_CICADA             = 0b0101_0011_00000001;	// 21249  species 5/3/1
	public static final int LEXEMID_LOWERVALUE_MANTIS             = 0b0101_0100_00000000;	// 21504  order 5/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_PRAYING_MANTIS     = 0b0101_0100_00000001;	// 21505  species 5/4/1
	public static final int LEXEMID_LOWERVALUE_STICK_INSECT_ORDER = 0b0101_0101_00000000;	// 21760  order 5/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_STICK_INSECT       = 0b0101_0101_00000001;	// 21761  species 5/5/1

	// group 6
	public static final int LEXEMID_LOWERVALUE_DRAGONFLY           = 0b0110_0000_00000000;	// 24576  group 6/0/0
	public static final int LEXEMID_LOWERVALUE_DRAGONFLY_ORDER     = 0b0110_0001_00000000;	// 24832  order 6/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_EMPEROR_DRAGONFLY   = 0b0110_0001_00000001;	// 24833  species 6/1/1
	public static final int LEXEMID_LOWERVALUE_BROAD_BODIED_CHASER = 0b0110_0001_00000010;	// 24834  species 6/1/2
	public static final int LEXEMID_LOWERVALUE_DAMSELFLY_ORDER     = 0b0110_0010_00000000;	// 25088  order 6/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_DAMSELFLY           = 0b0110_0010_00000001;	// 25089  species 6/2/1
	public static final int LEXEMID_LOWERVALUE_BANDED_DEMOISELLE   = 0b0110_0010_00000010;	// 25090  species 6/2/2

	// group 7
	public static final int LEXEMID_LOWERVALUE_STORAGE_PEST     = 0b0111_0000_00000000;	// 28672  group 7/0/0
	public static final int LEXEMID_LOWERVALUE_WEEVIL           = 0b0111_0001_00000000;	// 28928  order 7/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GRAIN_WEEVIL     = 0b0111_0001_00000001;	// 28929  species 7/1/1
	public static final int LEXEMID_LOWERVALUE_RICE_WEEVIL      = 0b0111_0001_00000010;	// 28930  species 7/1/2
	public static final int LEXEMID_LOWERVALUE_FLOUR_MOTH_ORDER = 0b0111_0010_00000000;	// 29184  order 7/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_FLOUR_MOTH       = 0b0111_0010_00000001;	// 29185  species 7/2/1
	public static final int LEXEMID_LOWERVALUE_COCKROACH_ORDER  = 0b0111_0011_00000000;	// 29440  order 7/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_COCKROACH        = 0b0111_0011_00000001;	// 29441  species 7/3/1
	public static final int LEXEMID_LOWERVALUE_WOODWORM_ORDER   = 0b0111_0100_00000000;	// 29696  order 7/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_WOODWORM         = 0b0111_0100_00000001;	// 29697  species 7/4/1

	// group 8
	public static final int LEXEMID_LOWERVALUE_BODY_PARASITE = 0b1000_0000_00000000;	// 32768  group 8/0/0
	public static final int LEXEMID_LOWERVALUE_FLEA_ORDER    = 0b1000_0001_00000000;	// 33024  order 8/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_FLEA          = 0b1000_0001_00000001;	// 33025  species 8/1/1
	public static final int LEXEMID_LOWERVALUE_RAT_FLEA      = 0b1000_0001_00000010;	// 33026  species 8/1/2
	public static final int LEXEMID_LOWERVALUE_LOUSE_ORDER   = 0b1000_0010_00000000;	// 33280  order 8/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_LOUSE         = 0b1000_0010_00000001;	// 33281  species 8/2/1
	public static final int LEXEMID_LOWERVALUE_BODY_LOUSE    = 0b1000_0010_00000010;	// 33282  species 8/2/2
	public static final int LEXEMID_LOWERVALUE_BUG           = 0b1000_0011_00000000;	// 33536  order 8/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_BEDBUG        = 0b1000_0011_00000001;	// 33537  species 8/3/1

	// group 9
	public static final int LEXEMID_LOWERVALUE_OTHER_INSECT      = 0b1001_0000_00000000;	// 36864  group 9/0/0
	public static final int LEXEMID_LOWERVALUE_EARWIG_ORDER      = 0b1001_0001_00000000;	// 37120  order 9/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_EARWIG            = 0b1001_0001_00000001;	// 37121  species 9/1/1
	public static final int LEXEMID_LOWERVALUE_SILVERFISH_ORDER  = 0b1001_0010_00000000;	// 37376  order 9/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_SILVERFISH        = 0b1001_0010_00000001;	// 37377  species 9/2/1
	public static final int LEXEMID_LOWERVALUE_MAYFLY_ORDER      = 0b1001_0011_00000000;	// 37632  order 9/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_MAYFLY            = 0b1001_0011_00000001;	// 37633  species 9/3/1
	public static final int LEXEMID_LOWERVALUE_CADDISFLY_ORDER   = 0b1001_0100_00000000;	// 37888  order 9/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_CADDISFLY         = 0b1001_0100_00000001;	// 37889  species 9/4/1
	public static final int LEXEMID_LOWERVALUE_POND_SKATER_ORDER = 0b1001_0101_00000000;	// 38144  order 9/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_POND_SKATER       = 0b1001_0101_00000001;	// 38145  species 9/5/1
}
