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

	public static final int GROUPING_NUMBER_ALL_MAMMALS           = 0b00000010_00000001_1111_1111_11111111;	// 33685503  family
	public static final int GROUPING_NUMBER_ALL_HUMANOIDS         = 0b00000010_00000001_0001_1111_11111111;	// 33628159  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_PRIMATES          = 0b00000010_00000001_0010_1111_11111111;	// 33632255  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_RODENTS           = 0b00000010_00000001_0011_1111_11111111;	// 33636351  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_BATS              = 0b00000010_00000001_0100_1111_11111111;	// 33640447  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_PREDATORS         = 0b00000010_00000001_0101_1111_11111111;	// 33644543  group 5/0/0
	public static final int GROUPING_NUMBER_ALL_WHALES            = 0b00000010_00000001_0110_1111_11111111;	// 33648639  group 6/0/0
	public static final int GROUPING_NUMBER_ALL_UNGULATES         = 0b00000010_00000001_0111_1111_11111111;	// 33652735  group 7/0/0
	public static final int GROUPING_NUMBER_ALL_ELSEMAMMALS       = 0b00000010_00000001_1000_1111_11111111;	// 33656831  group 8/0/0
	public static final int GROUPING_NUMBER_ALL_HARE              = 0b00000010_00000001_1001_1111_11111111;	// 33660927  group 9/0/0
	public static final int GROUPING_NUMBER_ALL_HEDGEHOG_GROUP    = 0b00000010_00000001_1010_1111_11111111;	// 33665023  group 10/0/0
	public static final int GROUPING_NUMBER_ALL_SEAL              = 0b00000010_00000001_1011_1111_11111111;	// 33669119  group 11/0/0
	public static final int GROUPING_NUMBER_ALL_MARSUPIALS        = 0b00000010_00000001_1100_1111_11111111;	// 33673215  group 12/0/0
	public static final int GROUPING_NUMBER_ALL_PEOPLES           = 0b00000010_00000001_0001_0001_11111111;	// 33624575  order 1/1/0
	public static final int GROUPING_NUMBER_ALL_MONKEY_ORDER      = 0b00000010_00000001_0010_0001_11111111;	// 33628671  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_SQUIRREL          = 0b00000010_00000001_0011_0001_11111111;	// 33632767  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_RAT               = 0b00000010_00000001_0011_0010_11111111;	// 33633023  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_BEAVER_ORDER      = 0b00000010_00000001_0011_0011_11111111;	// 33633279  order 3/3/0
	public static final int GROUPING_NUMBER_ALL_PORCUPINE_ORDER   = 0b00000010_00000001_0011_0100_11111111;	// 33633535  order 3/4/0
	public static final int GROUPING_NUMBER_ALL_DORMOUSE_ORDER    = 0b00000010_00000001_0011_0101_11111111;	// 33633791  order 3/5/0
	public static final int GROUPING_NUMBER_ALL_VOLE              = 0b00000010_00000001_0011_0110_11111111;	// 33634047  order 3/6/0
	public static final int GROUPING_NUMBER_ALL_BAT               = 0b00000010_00000001_0100_0001_11111111;	// 33636863  order 4/1/0
	public static final int GROUPING_NUMBER_ALL_FLYING_FOX_ORDER  = 0b00000010_00000001_0100_0010_11111111;	// 33637119  order 4/2/0
	public static final int GROUPING_NUMBER_ALL_VAMPIRE_BAT_ORDER = 0b00000010_00000001_0100_0011_11111111;	// 33637375  order 4/3/0
	public static final int GROUPING_NUMBER_ALL_DOGS              = 0b00000010_00000001_0101_0001_11111111;	// 33640959  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_CATS              = 0b00000010_00000001_0101_0010_11111111;	// 33641215  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_MARTEN            = 0b00000010_00000001_0101_0011_11111111;	// 33641471  order 5/3/0
	public static final int GROUPING_NUMBER_ALL_BEAR              = 0b00000010_00000001_0101_0100_11111111;	// 33641727  order 5/4/0
	public static final int GROUPING_NUMBER_ALL_RACCOON_ORDER     = 0b00000010_00000001_0101_0101_11111111;	// 33641983  order 5/5/0
	public static final int GROUPING_NUMBER_ALL_HYENA             = 0b00000010_00000001_0101_0110_11111111;	// 33642239  order 5/6/0
	public static final int GROUPING_NUMBER_ALL_DOLPHIN           = 0b00000010_00000001_0110_0001_11111111;	// 33645055  order 6/1/0
	public static final int GROUPING_NUMBER_ALL_WHALE             = 0b00000010_00000001_0110_0010_11111111;	// 33645311  order 6/2/0
	public static final int GROUPING_NUMBER_ALL_CATTLE            = 0b00000010_00000001_0111_0001_11111111;	// 33649151  order 7/1/0
	public static final int GROUPING_NUMBER_ALL_SHEEP_ORDER       = 0b00000010_00000001_0111_0010_11111111;	// 33649407  order 7/2/0
	public static final int GROUPING_NUMBER_ALL_DEER              = 0b00000010_00000001_0111_0011_11111111;	// 33649663  order 7/3/0
	public static final int GROUPING_NUMBER_ALL_PIG               = 0b00000010_00000001_0111_0100_11111111;	// 33649919  order 7/4/0
	public static final int GROUPING_NUMBER_ALL_HORSE_ORDER       = 0b00000010_00000001_0111_0101_11111111;	// 33650175  order 7/5/0
	public static final int GROUPING_NUMBER_ALL_CAMEL             = 0b00000010_00000001_0111_0110_11111111;	// 33650431  order 7/6/0
	public static final int GROUPING_NUMBER_ALL_RHINO             = 0b00000010_00000001_0111_0111_11111111;	// 33650687  order 7/7/0
	public static final int GROUPING_NUMBER_ALL_GIRAFFE_ORDER     = 0b00000010_00000001_0111_1000_11111111;	// 33650943  order 7/8/0
	public static final int GROUPING_NUMBER_ALL_ELEPHANT          = 0b00000010_00000001_1000_0001_11111111;	// 33653247  order 8/1/0
	public static final int GROUPING_NUMBER_ALL_SLOTH_ORDER       = 0b00000010_00000001_1000_0010_11111111;	// 33653503  order 8/2/0
	public static final int GROUPING_NUMBER_ALL_RABBIT_ORDER      = 0b00000010_00000001_1001_0001_11111111;	// 33657343  order 9/1/0
	public static final int GROUPING_NUMBER_ALL_HARE_ORDER        = 0b00000010_00000001_1001_0010_11111111;	// 33657599  order 9/2/0
	public static final int GROUPING_NUMBER_ALL_HEDGEHOG_ORDER    = 0b00000010_00000001_1010_0001_11111111;	// 33661439  order 10/1/0
	public static final int GROUPING_NUMBER_ALL_MOLE_ORDER        = 0b00000010_00000001_1010_0010_11111111;	// 33661695  order 10/2/0
	public static final int GROUPING_NUMBER_ALL_SHREW             = 0b00000010_00000001_1010_0011_11111111;	// 33661951  order 10/3/0
	public static final int GROUPING_NUMBER_ALL_SEAL_ORDER        = 0b00000010_00000001_1011_0001_11111111;	// 33665535  order 11/1/0
	public static final int GROUPING_NUMBER_ALL_SEA_LION_ORDER    = 0b00000010_00000001_1011_0010_11111111;	// 33665791  order 11/2/0
	public static final int GROUPING_NUMBER_ALL_WALRUS_ORDER      = 0b00000010_00000001_1011_0011_11111111;	// 33666047  order 11/3/0
	public static final int GROUPING_NUMBER_ALL_KANGAROO          = 0b00000010_00000001_1100_0001_11111111;	// 33669631  order 12/1/0
	public static final int GROUPING_NUMBER_ALL_KOALA_ORDER       = 0b00000010_00000001_1100_0010_11111111;	// 33669887  order 12/2/0
	public static final int GROUPING_NUMBER_ALL_OPOSSUM_ORDER     = 0b00000010_00000001_1100_0011_11111111;	// 33670143  order 12/3/0
	public static final int GROUPING_NUMBER_ALL_WOMBAT_ORDER      = 0b00000010_00000001_1100_0100_11111111;	// 33670399  order 12/4/0
	public static final int GROUPING_NUMBER_ALL_HUMANS            = 0b00000010_00000001_0001_0001_00000001;	// 33624321  species 1/1/1

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_MAMMALS,
			GROUPING_NUMBER_ALL_HUMANOIDS,
			GROUPING_NUMBER_ALL_PRIMATES,
			GROUPING_NUMBER_ALL_RODENTS,
			GROUPING_NUMBER_ALL_BATS,
			GROUPING_NUMBER_ALL_PREDATORS,
			GROUPING_NUMBER_ALL_WHALES,
			GROUPING_NUMBER_ALL_UNGULATES,
			GROUPING_NUMBER_ALL_ELSEMAMMALS,
			GROUPING_NUMBER_ALL_HARE,
			GROUPING_NUMBER_ALL_HEDGEHOG_GROUP,
			GROUPING_NUMBER_ALL_SEAL,
			GROUPING_NUMBER_ALL_MARSUPIALS,
			GROUPING_NUMBER_ALL_PEOPLES,
			GROUPING_NUMBER_ALL_MONKEY_ORDER,
			GROUPING_NUMBER_ALL_SQUIRREL,
			GROUPING_NUMBER_ALL_RAT,
			GROUPING_NUMBER_ALL_BEAVER_ORDER,
			GROUPING_NUMBER_ALL_PORCUPINE_ORDER,
			GROUPING_NUMBER_ALL_DORMOUSE_ORDER,
			GROUPING_NUMBER_ALL_VOLE,
			GROUPING_NUMBER_ALL_BAT,
			GROUPING_NUMBER_ALL_FLYING_FOX_ORDER,
			GROUPING_NUMBER_ALL_VAMPIRE_BAT_ORDER,
			GROUPING_NUMBER_ALL_DOGS,
			GROUPING_NUMBER_ALL_CATS,
			GROUPING_NUMBER_ALL_MARTEN,
			GROUPING_NUMBER_ALL_BEAR,
			GROUPING_NUMBER_ALL_RACCOON_ORDER,
			GROUPING_NUMBER_ALL_HYENA,
			GROUPING_NUMBER_ALL_DOLPHIN,
			GROUPING_NUMBER_ALL_WHALE,
			GROUPING_NUMBER_ALL_CATTLE,
			GROUPING_NUMBER_ALL_SHEEP_ORDER,
			GROUPING_NUMBER_ALL_DEER,
			GROUPING_NUMBER_ALL_PIG,
			GROUPING_NUMBER_ALL_HORSE_ORDER,
			GROUPING_NUMBER_ALL_CAMEL,
			GROUPING_NUMBER_ALL_RHINO,
			GROUPING_NUMBER_ALL_GIRAFFE_ORDER,
			GROUPING_NUMBER_ALL_ELEPHANT,
			GROUPING_NUMBER_ALL_SLOTH_ORDER,
			GROUPING_NUMBER_ALL_RABBIT_ORDER,
			GROUPING_NUMBER_ALL_HARE_ORDER,
			GROUPING_NUMBER_ALL_HEDGEHOG_ORDER,
			GROUPING_NUMBER_ALL_MOLE_ORDER,
			GROUPING_NUMBER_ALL_SHREW,
			GROUPING_NUMBER_ALL_SEAL_ORDER,
			GROUPING_NUMBER_ALL_SEA_LION_ORDER,
			GROUPING_NUMBER_ALL_WALRUS_ORDER,
			GROUPING_NUMBER_ALL_KANGAROO,
			GROUPING_NUMBER_ALL_KOALA_ORDER,
			GROUPING_NUMBER_ALL_OPOSSUM_ORDER,
			GROUPING_NUMBER_ALL_WOMBAT_ORDER,
			GROUPING_NUMBER_ALL_HUMANS));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_MAMMALS,
			GROUPING_NUMBER_ALL_HUMANOIDS,
			GROUPING_NUMBER_ALL_PRIMATES,
			GROUPING_NUMBER_ALL_RODENTS,
			GROUPING_NUMBER_ALL_BATS,
			GROUPING_NUMBER_ALL_PREDATORS,
			GROUPING_NUMBER_ALL_WHALES,
			GROUPING_NUMBER_ALL_UNGULATES,
			GROUPING_NUMBER_ALL_ELSEMAMMALS,
			GROUPING_NUMBER_ALL_MARSUPIALS,
			GROUPING_NUMBER_ALL_DOGS,
			GROUPING_NUMBER_ALL_CATS,
			GROUPING_NUMBER_ALL_HUMANS));

	// group 1
	public static final int LEXEMID_LOWERVALUE_HUMANOID = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_PEOPLE   = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_HUMAN    = 0b0001_0001_00000001;	// 4353  species 1/1/1
	public static final int LEXEMID_LOWERVALUE_ELF      = 0b0001_0001_00000010;	// 4354  species 1/1/2, without a class
	public static final int LEXEMID_LOWERVALUE_DWARF    = 0b0001_0001_00000011;	// 4355  species 1/1/3, without a class
	public static final int LEXEMID_LOWERVALUE_GNOME    = 0b0001_0001_00000100;	// 4356  species 1/1/4, without a class
	public static final int LEXEMID_LOWERVALUE_TROLL    = 0b0001_0001_00000101;	// 4357  species 1/1/5, without a class
	public static final int LEXEMID_LOWERVALUE_OGRE     = 0b0001_0001_00000110;	// 4358  species 1/1/6, without a class
	public static final int LEXEMID_LOWERVALUE_GIANT    = 0b0001_0001_00000111;	// 4359  species 1/1/7, without a class
	public static final int LEXEMID_LOWERVALUE_KOBOLD   = 0b0001_0001_00001000;	// 4360  species 1/1/8, without a class
	public static final int LEXEMID_LOWERVALUE_PIXIE    = 0b0001_0001_00001001;	// 4361  species 1/1/9, without a class
	public static final int LEXEMID_LOWERVALUE_FAIRY    = 0b0001_0001_00001010;	// 4362  species 1/1/10, without a class

	// group 2
	public static final int LEXEMID_LOWERVALUE_PRIMATE      = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_MONKEY_ORDER = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_MONKEY       = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_CHIMPANZEE   = 0b0010_0001_00000010;	// 8450  species 2/1/2
	public static final int LEXEMID_LOWERVALUE_GORILLA      = 0b0010_0001_00000011;	// 8451  species 2/1/3
	public static final int LEXEMID_LOWERVALUE_ORANGUTAN    = 0b0010_0001_00000100;	// 8452  species 2/1/4
	public static final int LEXEMID_LOWERVALUE_BABOON       = 0b0010_0001_00000101;	// 8453  species 2/1/5
	public static final int LEXEMID_LOWERVALUE_MACAQUE      = 0b0010_0001_00000110;	// 8454  species 2/1/6

	// group 3
	public static final int LEXEMID_LOWERVALUE_RODENTS         = 0b0011_0000_00000000;	// 12288  group 3/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_SQUIRREL        = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_RED_SQUIRREL    = 0b0011_0001_00000001;	// 12545  species 3/1/1
	public static final int LEXEMID_LOWERVALUE_MARMOT          = 0b0011_0001_00000010;	// 12546  species 3/1/2
	public static final int LEXEMID_LOWERVALUE_CHIPMUNK        = 0b0011_0001_00000011;	// 12547  species 3/1/3
	public static final int LEXEMID_LOWERVALUE_RAT             = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_BROWN_RAT       = 0b0011_0010_00000001;	// 12801  species 3/2/1
	public static final int LEXEMID_LOWERVALUE_RAT_SWARM       = 0b0011_0010_00000010;	// 12802  species 3/2/2
	public static final int LEXEMID_LOWERVALUE_HOUSE_MOUSE     = 0b0011_0010_00000011;	// 12803  species 3/2/3
	public static final int LEXEMID_LOWERVALUE_FIELD_MOUSE     = 0b0011_0010_00000100;	// 12804  species 3/2/4
	public static final int LEXEMID_LOWERVALUE_HAMSTER         = 0b0011_0010_00000101;	// 12805  species 3/2/5
	public static final int LEXEMID_LOWERVALUE_BEAVER_ORDER    = 0b0011_0011_00000000;	// 13056  order 3/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_BEAVER          = 0b0011_0011_00000001;	// 13057  species 3/3/1
	public static final int LEXEMID_LOWERVALUE_PORCUPINE_ORDER = 0b0011_0100_00000000;	// 13312  order 3/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_PORCUPINE       = 0b0011_0100_00000001;	// 13313  species 3/4/1
	public static final int LEXEMID_LOWERVALUE_DORMOUSE_ORDER  = 0b0011_0101_00000000;	// 13568  order 3/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_DORMOUSE        = 0b0011_0101_00000001;	// 13569  species 3/5/1
	public static final int LEXEMID_LOWERVALUE_VOLE            = 0b0011_0110_00000000;	// 13824  order 3/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_WATER_VOLE      = 0b0011_0110_00000001;	// 13825  species 3/6/1
	public static final int LEXEMID_LOWERVALUE_FIELD_VOLE      = 0b0011_0110_00000010;	// 13826  species 3/6/2

	// group 4
	public static final int LEXEMID_LOWERVALUE_BATS              = 0b0100_0000_00000000;	// 16384  group 4/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_BAT               = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_PIPISTRELLE       = 0b0100_0001_00000001;	// 16641  species 4/1/1
	public static final int LEXEMID_LOWERVALUE_NOCTULE           = 0b0100_0001_00000010;	// 16642  species 4/1/2
	public static final int LEXEMID_LOWERVALUE_LONG_EARED_BAT    = 0b0100_0001_00000011;	// 16643  species 4/1/3
	public static final int LEXEMID_LOWERVALUE_FLYING_FOX_ORDER  = 0b0100_0010_00000000;	// 16896  order 4/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_FLYING_FOX        = 0b0100_0010_00000001;	// 16897  species 4/2/1
	public static final int LEXEMID_LOWERVALUE_VAMPIRE_BAT_ORDER = 0b0100_0011_00000000;	// 17152  order 4/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_VAMPIRE_BAT       = 0b0100_0011_00000001;	// 17153  species 4/3/1

	// group 5
	public static final int LEXEMID_LOWERVALUE_PREDATORS     = 0b0101_0000_00000000;	// 20480  group 5/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_DOG           = 0b0101_0001_00000000;	// 20736  order 5/1/0
	public static final int LEXEMID_LOWERVALUE_HUSKY         = 0b0101_0001_00000001;	// 20737  species 5/1/1
	public static final int LEXEMID_LOWERVALUE_CHIHUAHUA     = 0b0101_0001_00000010;	// 20738  species 5/1/2
	public static final int LEXEMID_LOWERVALUE_WOLF          = 0b0101_0001_00000011;	// 20739  species 5/1/3
	public static final int LEXEMID_LOWERVALUE_RED_FOX       = 0b0101_0001_00000100;	// 20740  species 5/1/4
	public static final int LEXEMID_LOWERVALUE_JACKAL        = 0b0101_0001_00000101;	// 20741  species 5/1/5
	public static final int LEXEMID_LOWERVALUE_ARCTIC_FOX    = 0b0101_0001_00000110;	// 20742  species 5/1/6
	public static final int LEXEMID_LOWERVALUE_SHEEPDOG      = 0b0101_0001_00000111;	// 20743  species 5/1/7
	public static final int LEXEMID_LOWERVALUE_MASTIFF       = 0b0101_0001_00001000;	// 20744  species 5/1/8
	public static final int LEXEMID_LOWERVALUE_GREYHOUND     = 0b0101_0001_00001001;	// 20745  species 5/1/9
	public static final int LEXEMID_LOWERVALUE_DACHSHUND     = 0b0101_0001_00001010;	// 20746  species 5/1/10
	public static final int LEXEMID_LOWERVALUE_CAT           = 0b0101_0010_00000000;	// 20992  order 5/2/0
	public static final int LEXEMID_LOWERVALUE_HOUSE_CAT     = 0b0101_0010_00000001;	// 20993  species 5/2/1
	public static final int LEXEMID_LOWERVALUE_LYNX          = 0b0101_0010_00000010;	// 20994  species 5/2/2
	public static final int LEXEMID_LOWERVALUE_WILD_CAT      = 0b0101_0010_00000011;	// 20995  species 5/2/3
	public static final int LEXEMID_LOWERVALUE_LION          = 0b0101_0010_00000100;	// 20996  species 5/2/4
	public static final int LEXEMID_LOWERVALUE_TIGER         = 0b0101_0010_00000101;	// 20997  species 5/2/5
	public static final int LEXEMID_LOWERVALUE_LEOPARD       = 0b0101_0010_00000110;	// 20998  species 5/2/6
	public static final int LEXEMID_LOWERVALUE_CHEETAH       = 0b0101_0010_00000111;	// 20999  species 5/2/7
	public static final int LEXEMID_LOWERVALUE_MARTEN        = 0b0101_0011_00000000;	// 21248  order 5/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_OTTER         = 0b0101_0011_00000001;	// 21249  species 5/3/1
	public static final int LEXEMID_LOWERVALUE_PINE_MARTEN   = 0b0101_0011_00000010;	// 21250  species 5/3/2
	public static final int LEXEMID_LOWERVALUE_BADGER        = 0b0101_0011_00000011;	// 21251  species 5/3/3
	public static final int LEXEMID_LOWERVALUE_WEASEL        = 0b0101_0011_00000100;	// 21252  species 5/3/4
	public static final int LEXEMID_LOWERVALUE_STOAT         = 0b0101_0011_00000101;	// 21253  species 5/3/5
	public static final int LEXEMID_LOWERVALUE_POLECAT       = 0b0101_0011_00000110;	// 21254  species 5/3/6
	public static final int LEXEMID_LOWERVALUE_FERRET        = 0b0101_0011_00000111;	// 21255  species 5/3/7
	public static final int LEXEMID_LOWERVALUE_WOLVERINE     = 0b0101_0011_00001000;	// 21256  species 5/3/8
	public static final int LEXEMID_LOWERVALUE_MINK          = 0b0101_0011_00001001;	// 21257  species 5/3/9
	public static final int LEXEMID_LOWERVALUE_BEAR          = 0b0101_0100_00000000;	// 21504  order 5/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_BROWN_BEAR    = 0b0101_0100_00000001;	// 21505  species 5/4/1
	public static final int LEXEMID_LOWERVALUE_POLAR_BEAR    = 0b0101_0100_00000010;	// 21506  species 5/4/2
	public static final int LEXEMID_LOWERVALUE_BLACK_BEAR    = 0b0101_0100_00000011;	// 21507  species 5/4/3
	public static final int LEXEMID_LOWERVALUE_RACCOON_ORDER = 0b0101_0101_00000000;	// 21760  order 5/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_RACCOON       = 0b0101_0101_00000001;	// 21761  species 5/5/1
	public static final int LEXEMID_LOWERVALUE_HYENA         = 0b0101_0110_00000000;	// 22016  order 5/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_SPOTTED_HYENA = 0b0101_0110_00000001;	// 22017  species 5/6/1

	// group 6
	public static final int LEXEMID_LOWERVALUE_WHALES           = 0b0110_0000_00000000;	// 24576  group 6/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_DOLPHIN          = 0b0110_0001_00000000;	// 24832  order 6/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_COMMON_DOLPHIN   = 0b0110_0001_00000001;	// 24833  species 6/1/1
	public static final int LEXEMID_LOWERVALUE_ORCA             = 0b0110_0001_00000010;	// 24834  species 6/1/2
	public static final int LEXEMID_LOWERVALUE_SPERM_WHALE      = 0b0110_0001_00000011;	// 24835  species 6/1/3
	public static final int LEXEMID_LOWERVALUE_HARBOUR_PORPOISE = 0b0110_0001_00000100;	// 24836  species 6/1/4
	public static final int LEXEMID_LOWERVALUE_NARWHAL          = 0b0110_0001_00000101;	// 24837  species 6/1/5
	public static final int LEXEMID_LOWERVALUE_WHALE            = 0b0110_0010_00000000;	// 25088  order 6/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_BLUE_WHALE       = 0b0110_0010_00000001;	// 25089  species 6/2/1
	public static final int LEXEMID_LOWERVALUE_HUMPBACK_WHALE   = 0b0110_0010_00000010;	// 25090  species 6/2/2

	// group 7
	public static final int LEXEMID_LOWERVALUE_UNGULATES      = 0b0111_0000_00000000;	// 28672  group 7/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_CATTLE         = 0b0111_0001_00000000;	// 28928  order 7/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_COW            = 0b0111_0001_00000001;	// 28929  species 7/1/1
	public static final int LEXEMID_LOWERVALUE_AUROCHS        = 0b0111_0001_00000010;	// 28930  species 7/1/2
	public static final int LEXEMID_LOWERVALUE_WATER_BUFFALO  = 0b0111_0001_00000011;	// 28931  species 7/1/3
	public static final int LEXEMID_LOWERVALUE_BISON          = 0b0111_0001_00000100;	// 28932  species 7/1/4
	public static final int LEXEMID_LOWERVALUE_YAK            = 0b0111_0001_00000101;	// 28933  species 7/1/5
	public static final int LEXEMID_LOWERVALUE_SHEEP_ORDER    = 0b0111_0010_00000000;	// 29184  order 7/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_SHEEP          = 0b0111_0010_00000001;	// 29185  species 7/2/1
	public static final int LEXEMID_LOWERVALUE_GOAT           = 0b0111_0010_00000010;	// 29186  species 7/2/2
	public static final int LEXEMID_LOWERVALUE_IBEX           = 0b0111_0010_00000011;	// 29187  species 7/2/3
	public static final int LEXEMID_LOWERVALUE_CHAMOIS        = 0b0111_0010_00000100;	// 29188  species 7/2/4
	public static final int LEXEMID_LOWERVALUE_MOUFLON        = 0b0111_0010_00000101;	// 29189  species 7/2/5
	public static final int LEXEMID_LOWERVALUE_DEER           = 0b0111_0011_00000000;	// 29440  order 7/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_RED_DEER       = 0b0111_0011_00000001;	// 29441  species 7/3/1
	public static final int LEXEMID_LOWERVALUE_ROE_DEER       = 0b0111_0011_00000010;	// 29442  species 7/3/2
	public static final int LEXEMID_LOWERVALUE_FALLOW_DEER    = 0b0111_0011_00000011;	// 29443  species 7/3/3
	public static final int LEXEMID_LOWERVALUE_MOOSE          = 0b0111_0011_00000100;	// 29444  species 7/3/4
	public static final int LEXEMID_LOWERVALUE_REINDEER       = 0b0111_0011_00000101;	// 29445  species 7/3/5
	public static final int LEXEMID_LOWERVALUE_PIG            = 0b0111_0100_00000000;	// 29696  order 7/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_WILD_BOAR      = 0b0111_0100_00000001;	// 29697  species 7/4/1
	public static final int LEXEMID_LOWERVALUE_DOMESTIC_PIG   = 0b0111_0100_00000010;	// 29698  species 7/4/2
	public static final int LEXEMID_LOWERVALUE_HORSE_ORDER    = 0b0111_0101_00000000;	// 29952  order 7/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_HORSE          = 0b0111_0101_00000001;	// 29953  species 7/5/1
	public static final int LEXEMID_LOWERVALUE_PONY           = 0b0111_0101_00000010;	// 29954  species 7/5/2
	public static final int LEXEMID_LOWERVALUE_DONKEY         = 0b0111_0101_00000011;	// 29955  species 7/5/3
	public static final int LEXEMID_LOWERVALUE_MULE           = 0b0111_0101_00000100;	// 29956  species 7/5/4
	public static final int LEXEMID_LOWERVALUE_ZEBRA          = 0b0111_0101_00000101;	// 29957  species 7/5/5
	public static final int LEXEMID_LOWERVALUE_CAMEL          = 0b0111_0110_00000000;	// 30208  order 7/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_DROMEDARY      = 0b0111_0110_00000001;	// 30209  species 7/6/1
	public static final int LEXEMID_LOWERVALUE_BACTRIAN_CAMEL = 0b0111_0110_00000010;	// 30210  species 7/6/2
	public static final int LEXEMID_LOWERVALUE_LLAMA          = 0b0111_0110_00000011;	// 30211  species 7/6/3
	public static final int LEXEMID_LOWERVALUE_RHINO          = 0b0111_0111_00000000;	// 30464  order 7/7/0, without a class
	public static final int LEXEMID_LOWERVALUE_RHINOCEROS     = 0b0111_0111_00000001;	// 30465  species 7/7/1
	public static final int LEXEMID_LOWERVALUE_HIPPOPOTAMUS   = 0b0111_0111_00000010;	// 30466  species 7/7/2
	public static final int LEXEMID_LOWERVALUE_GIRAFFE_ORDER  = 0b0111_1000_00000000;	// 30720  order 7/8/0, without a class
	public static final int LEXEMID_LOWERVALUE_GIRAFFE        = 0b0111_1000_00000001;	// 30721  species 7/8/1

	// group 8
	public static final int LEXEMID_LOWERVALUE_ELSEMAMMALS      = 0b1000_0000_00000000;	// 32768  group 8/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_ELEPHANT         = 0b1000_0001_00000000;	// 33024  order 8/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_AFRICAN_ELEPHANT = 0b1000_0001_00000001;	// 33025  species 8/1/1
	public static final int LEXEMID_LOWERVALUE_ASIAN_ELEPHANT   = 0b1000_0001_00000010;	// 33026  species 8/1/2
	public static final int LEXEMID_LOWERVALUE_SLOTH_ORDER      = 0b1000_0010_00000000;	// 33280  order 8/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_ARMADILLO        = 0b1000_0010_00000001;	// 33281  species 8/2/1
	public static final int LEXEMID_LOWERVALUE_SLOTH            = 0b1000_0010_00000010;	// 33282  species 8/2/2
	public static final int LEXEMID_LOWERVALUE_ANTEATER         = 0b1000_0010_00000011;	// 33283  species 8/2/3

	// group 9
	public static final int LEXEMID_LOWERVALUE_HARE            = 0b1001_0000_00000000;	// 36864  group 9/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_RABBIT_ORDER    = 0b1001_0001_00000000;	// 37120  order 9/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_RABBIT          = 0b1001_0001_00000001;	// 37121  species 9/1/1
	public static final int LEXEMID_LOWERVALUE_DOMESTIC_RABBIT = 0b1001_0001_00000010;	// 37122  species 9/1/2
	public static final int LEXEMID_LOWERVALUE_HARE_ORDER      = 0b1001_0010_00000000;	// 37376  order 9/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_BROWN_HARE      = 0b1001_0010_00000001;	// 37377  species 9/2/1
	public static final int LEXEMID_LOWERVALUE_MOUNTAIN_HARE   = 0b1001_0010_00000010;	// 37378  species 9/2/2

	// group 10
	public static final int LEXEMID_LOWERVALUE_HEDGEHOG_GROUP = 0b1010_0000_00000000;	// 40960  group 10/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_HEDGEHOG_ORDER = 0b1010_0001_00000000;	// 41216  order 10/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_HEDGEHOG       = 0b1010_0001_00000001;	// 41217  species 10/1/1
	public static final int LEXEMID_LOWERVALUE_MOLE_ORDER     = 0b1010_0010_00000000;	// 41472  order 10/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_MOLE           = 0b1010_0010_00000001;	// 41473  species 10/2/1
	public static final int LEXEMID_LOWERVALUE_SHREW          = 0b1010_0011_00000000;	// 41728  order 10/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_COMMON_SHREW   = 0b1010_0011_00000001;	// 41729  species 10/3/1

	// group 11
	public static final int LEXEMID_LOWERVALUE_SEAL           = 0b1011_0000_00000000;	// 45056  group 11/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_SEAL_ORDER     = 0b1011_0001_00000000;	// 45312  order 11/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_HARBOUR_SEAL   = 0b1011_0001_00000001;	// 45313  species 11/1/1
	public static final int LEXEMID_LOWERVALUE_GREY_SEAL      = 0b1011_0001_00000010;	// 45314  species 11/1/2
	public static final int LEXEMID_LOWERVALUE_SEA_LION_ORDER = 0b1011_0010_00000000;	// 45568  order 11/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_SEA_LION       = 0b1011_0010_00000001;	// 45569  species 11/2/1
	public static final int LEXEMID_LOWERVALUE_WALRUS_ORDER   = 0b1011_0011_00000000;	// 45824  order 11/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_WALRUS         = 0b1011_0011_00000001;	// 45825  species 11/3/1

	// group 12
	public static final int LEXEMID_LOWERVALUE_MARSUPIALS    = 0b1100_0000_00000000;	// 49152  group 12/0/0, without a class
	public static final int LEXEMID_LOWERVALUE_KANGAROO      = 0b1100_0001_00000000;	// 49408  order 12/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_RED_KANGAROO  = 0b1100_0001_00000001;	// 49409  species 12/1/1
	public static final int LEXEMID_LOWERVALUE_WALLABY       = 0b1100_0001_00000010;	// 49410  species 12/1/2
	public static final int LEXEMID_LOWERVALUE_KOALA_ORDER   = 0b1100_0010_00000000;	// 49664  order 12/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_KOALA         = 0b1100_0010_00000001;	// 49665  species 12/2/1
	public static final int LEXEMID_LOWERVALUE_OPOSSUM_ORDER = 0b1100_0011_00000000;	// 49920  order 12/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_OPOSSUM       = 0b1100_0011_00000001;	// 49921  species 12/3/1
	public static final int LEXEMID_LOWERVALUE_WOMBAT_ORDER  = 0b1100_0100_00000000;	// 50176  order 12/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_WOMBAT        = 0b1100_0100_00000001;	// 50177  species 12/4/1
}
