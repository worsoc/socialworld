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
 * The grouping numbers of the mythical creatures (praefix 640, lexem id higher value 28): the grouping numbers "all ..." of the
 * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,
 * no words: the words are in objects.statics.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public final class SognMythicalCreature {

	private SognMythicalCreature() {
	}

	public static final int GROUPING_NUMBER_ALL_MYTHICAL_CREATURES = 0b00000010_10000000_1111_1111_11111111;	// 42008575  family
	public static final int GROUPING_NUMBER_ALL_DRAGONKIN          = 0b00000010_10000000_0001_1111_11111111;	// 41951231  group 1/0/0
	public static final int GROUPING_NUMBER_ALL_HYBRID_BEAST       = 0b00000010_10000000_0010_1111_11111111;	// 41955327  group 2/0/0
	public static final int GROUPING_NUMBER_ALL_WONDER_HORSE       = 0b00000010_10000000_0011_1111_11111111;	// 41959423  group 3/0/0
	public static final int GROUPING_NUMBER_ALL_FIREBIRD           = 0b00000010_10000000_0100_1111_11111111;	// 41963519  group 4/0/0
	public static final int GROUPING_NUMBER_ALL_SEA_MONSTER        = 0b00000010_10000000_0101_1111_11111111;	// 41967615  group 5/0/0
	public static final int GROUPING_NUMBER_ALL_SERPENT_BEAST      = 0b00000010_10000000_0110_1111_11111111;	// 41971711  group 6/0/0
	public static final int GROUPING_NUMBER_ALL_GIANT_BEAST        = 0b00000010_10000000_0111_1111_11111111;	// 41975807  group 7/0/0
	public static final int GROUPING_NUMBER_ALL_BRUTE              = 0b00000010_10000000_1000_1111_11111111;	// 41979903  group 8/0/0
	public static final int GROUPING_NUMBER_ALL_SPRITE             = 0b00000010_10000000_1001_1111_11111111;	// 41983999  group 9/0/0
	public static final int GROUPING_NUMBER_ALL_SHAPESHIFTER       = 0b00000010_10000000_1010_1111_11111111;	// 41988095  group 10/0/0
	public static final int GROUPING_NUMBER_ALL_UNDEAD             = 0b00000010_10000000_1011_1111_11111111;	// 41992191  group 11/0/0
	public static final int GROUPING_NUMBER_ALL_DRAGON_ORDER       = 0b00000010_10000000_0001_0001_11111111;	// 41947647  order 1/1/0
	public static final int GROUPING_NUMBER_ALL_LINDWORM_ORDER     = 0b00000010_10000000_0001_0010_11111111;	// 41947903  order 1/2/0
	public static final int GROUPING_NUMBER_ALL_WYVERN_ORDER       = 0b00000010_10000000_0001_0011_11111111;	// 41948159  order 1/3/0
	public static final int GROUPING_NUMBER_ALL_GRIFFIN_ORDER      = 0b00000010_10000000_0010_0001_11111111;	// 41951743  order 2/1/0
	public static final int GROUPING_NUMBER_ALL_CHIMERA_ORDER      = 0b00000010_10000000_0010_0010_11111111;	// 41951999  order 2/2/0
	public static final int GROUPING_NUMBER_ALL_CENTAUR_ORDER      = 0b00000010_10000000_0010_0011_11111111;	// 41952255  order 2/3/0
	public static final int GROUPING_NUMBER_ALL_SPHINX_ORDER       = 0b00000010_10000000_0010_0100_11111111;	// 41952511  order 2/4/0
	public static final int GROUPING_NUMBER_ALL_HARPY_ORDER        = 0b00000010_10000000_0010_0101_11111111;	// 41952767  order 2/5/0
	public static final int GROUPING_NUMBER_ALL_WOLPERTINGER_ORDER = 0b00000010_10000000_0010_0110_11111111;	// 41953023  order 2/6/0
	public static final int GROUPING_NUMBER_ALL_UNICORN_ORDER      = 0b00000010_10000000_0011_0001_11111111;	// 41955839  order 3/1/0
	public static final int GROUPING_NUMBER_ALL_PEGASUS_ORDER      = 0b00000010_10000000_0011_0010_11111111;	// 41956095  order 3/2/0
	public static final int GROUPING_NUMBER_ALL_KELPIE_ORDER       = 0b00000010_10000000_0011_0011_11111111;	// 41956351  order 3/3/0
	public static final int GROUPING_NUMBER_ALL_PHOENIX_ORDER      = 0b00000010_10000000_0100_0001_11111111;	// 41959935  order 4/1/0
	public static final int GROUPING_NUMBER_ALL_THUNDERBIRD_ORDER  = 0b00000010_10000000_0100_0010_11111111;	// 41960191  order 4/2/0
	public static final int GROUPING_NUMBER_ALL_SEA_SERPENT_ORDER  = 0b00000010_10000000_0101_0001_11111111;	// 41964031  order 5/1/0
	public static final int GROUPING_NUMBER_ALL_KRAKEN_ORDER       = 0b00000010_10000000_0101_0010_11111111;	// 41964287  order 5/2/0
	public static final int GROUPING_NUMBER_ALL_LEVIATHAN_ORDER    = 0b00000010_10000000_0101_0011_11111111;	// 41964543  order 5/3/0
	public static final int GROUPING_NUMBER_ALL_MERMAID_ORDER      = 0b00000010_10000000_0101_0100_11111111;	// 41964799  order 5/4/0
	public static final int GROUPING_NUMBER_ALL_BASILISK_ORDER     = 0b00000010_10000000_0110_0001_11111111;	// 41968127  order 6/1/0
	public static final int GROUPING_NUMBER_ALL_HYDRA_ORDER        = 0b00000010_10000000_0110_0010_11111111;	// 41968383  order 6/2/0
	public static final int GROUPING_NUMBER_ALL_AMPHISBAENA_ORDER  = 0b00000010_10000000_0110_0011_11111111;	// 41968639  order 6/3/0
	public static final int GROUPING_NUMBER_ALL_GIANT_SPIDER_ORDER = 0b00000010_10000000_0111_0001_11111111;	// 41972223  order 7/1/0
	public static final int GROUPING_NUMBER_ALL_GIANT_WOLF_ORDER   = 0b00000010_10000000_0111_0010_11111111;	// 41972479  order 7/2/0
	public static final int GROUPING_NUMBER_ALL_GIANT_BOAR_ORDER   = 0b00000010_10000000_0111_0011_11111111;	// 41972735  order 7/3/0
	public static final int GROUPING_NUMBER_ALL_ROC_ORDER          = 0b00000010_10000000_0111_0100_11111111;	// 41972991  order 7/4/0
	public static final int GROUPING_NUMBER_ALL_GIANT_RAT_ORDER    = 0b00000010_10000000_0111_0101_11111111;	// 41973247  order 7/5/0
	public static final int GROUPING_NUMBER_ALL_GOLEM_ORDER        = 0b00000010_10000000_1000_0001_11111111;	// 41976319  order 8/1/0
	public static final int GROUPING_NUMBER_ALL_YETI_ORDER         = 0b00000010_10000000_1000_0010_11111111;	// 41976575  order 8/2/0
	public static final int GROUPING_NUMBER_ALL_WOODWOSE_ORDER     = 0b00000010_10000000_1000_0011_11111111;	// 41976831  order 8/3/0
	public static final int GROUPING_NUMBER_ALL_MINOTAUR_ORDER     = 0b00000010_10000000_1000_0100_11111111;	// 41977087  order 8/4/0
	public static final int GROUPING_NUMBER_ALL_WILL_OWISP_ORDER   = 0b00000010_10000000_1001_0001_11111111;	// 41980415  order 9/1/0
	public static final int GROUPING_NUMBER_ALL_SELKIE_ORDER       = 0b00000010_10000000_1010_0001_11111111;	// 41984511  order 10/1/0
	public static final int GROUPING_NUMBER_ALL_KITSUNE_ORDER      = 0b00000010_10000000_1010_0010_11111111;	// 41984767  order 10/2/0
	public static final int GROUPING_NUMBER_ALL_REVENANT_ORDER     = 0b00000010_10000000_1011_0001_11111111;	// 41988607  order 11/1/0
	public static final int GROUPING_NUMBER_ALL_GHOUL_ORDER        = 0b00000010_10000000_1011_0010_11111111;	// 41988863  order 11/2/0

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_MYTHICAL_CREATURES,
			GROUPING_NUMBER_ALL_DRAGONKIN,
			GROUPING_NUMBER_ALL_HYBRID_BEAST,
			GROUPING_NUMBER_ALL_WONDER_HORSE,
			GROUPING_NUMBER_ALL_FIREBIRD,
			GROUPING_NUMBER_ALL_SEA_MONSTER,
			GROUPING_NUMBER_ALL_SERPENT_BEAST,
			GROUPING_NUMBER_ALL_GIANT_BEAST,
			GROUPING_NUMBER_ALL_BRUTE,
			GROUPING_NUMBER_ALL_SPRITE,
			GROUPING_NUMBER_ALL_SHAPESHIFTER,
			GROUPING_NUMBER_ALL_UNDEAD,
			GROUPING_NUMBER_ALL_DRAGON_ORDER,
			GROUPING_NUMBER_ALL_LINDWORM_ORDER,
			GROUPING_NUMBER_ALL_WYVERN_ORDER,
			GROUPING_NUMBER_ALL_GRIFFIN_ORDER,
			GROUPING_NUMBER_ALL_CHIMERA_ORDER,
			GROUPING_NUMBER_ALL_CENTAUR_ORDER,
			GROUPING_NUMBER_ALL_SPHINX_ORDER,
			GROUPING_NUMBER_ALL_HARPY_ORDER,
			GROUPING_NUMBER_ALL_WOLPERTINGER_ORDER,
			GROUPING_NUMBER_ALL_UNICORN_ORDER,
			GROUPING_NUMBER_ALL_PEGASUS_ORDER,
			GROUPING_NUMBER_ALL_KELPIE_ORDER,
			GROUPING_NUMBER_ALL_PHOENIX_ORDER,
			GROUPING_NUMBER_ALL_THUNDERBIRD_ORDER,
			GROUPING_NUMBER_ALL_SEA_SERPENT_ORDER,
			GROUPING_NUMBER_ALL_KRAKEN_ORDER,
			GROUPING_NUMBER_ALL_LEVIATHAN_ORDER,
			GROUPING_NUMBER_ALL_MERMAID_ORDER,
			GROUPING_NUMBER_ALL_BASILISK_ORDER,
			GROUPING_NUMBER_ALL_HYDRA_ORDER,
			GROUPING_NUMBER_ALL_AMPHISBAENA_ORDER,
			GROUPING_NUMBER_ALL_GIANT_SPIDER_ORDER,
			GROUPING_NUMBER_ALL_GIANT_WOLF_ORDER,
			GROUPING_NUMBER_ALL_GIANT_BOAR_ORDER,
			GROUPING_NUMBER_ALL_ROC_ORDER,
			GROUPING_NUMBER_ALL_GIANT_RAT_ORDER,
			GROUPING_NUMBER_ALL_GOLEM_ORDER,
			GROUPING_NUMBER_ALL_YETI_ORDER,
			GROUPING_NUMBER_ALL_WOODWOSE_ORDER,
			GROUPING_NUMBER_ALL_MINOTAUR_ORDER,
			GROUPING_NUMBER_ALL_WILL_OWISP_ORDER,
			GROUPING_NUMBER_ALL_SELKIE_ORDER,
			GROUPING_NUMBER_ALL_KITSUNE_ORDER,
			GROUPING_NUMBER_ALL_REVENANT_ORDER,
			GROUPING_NUMBER_ALL_GHOUL_ORDER));

	/** The grouping numbers "all ..." the perception (PCT) offers: the family and the levels marked for it. */
	public static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_MYTHICAL_CREATURES));

	// group 1
	public static final int LEXEMID_LOWERVALUE_DRAGONKIN      = 0b0001_0000_00000000;	// 4096  group 1/0/0
	public static final int LEXEMID_LOWERVALUE_DRAGON_ORDER   = 0b0001_0001_00000000;	// 4352  order 1/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_DRAGON         = 0b0001_0001_00000001;	// 4353  species 1/1/1
	public static final int LEXEMID_LOWERVALUE_LINDWORM_ORDER = 0b0001_0010_00000000;	// 4608  order 1/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_LINDWORM       = 0b0001_0010_00000001;	// 4609  species 1/2/1
	public static final int LEXEMID_LOWERVALUE_TATZELWURM     = 0b0001_0010_00000010;	// 4610  species 1/2/2
	public static final int LEXEMID_LOWERVALUE_WYVERN_ORDER   = 0b0001_0011_00000000;	// 4864  order 1/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_WYVERN         = 0b0001_0011_00000001;	// 4865  species 1/3/1

	// group 2
	public static final int LEXEMID_LOWERVALUE_HYBRID_BEAST       = 0b0010_0000_00000000;	// 8192  group 2/0/0
	public static final int LEXEMID_LOWERVALUE_GRIFFIN_ORDER      = 0b0010_0001_00000000;	// 8448  order 2/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GRIFFIN            = 0b0010_0001_00000001;	// 8449  species 2/1/1
	public static final int LEXEMID_LOWERVALUE_HIPPOGRYPH         = 0b0010_0001_00000010;	// 8450  species 2/1/2
	public static final int LEXEMID_LOWERVALUE_CHIMERA_ORDER      = 0b0010_0010_00000000;	// 8704  order 2/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_CHIMERA            = 0b0010_0010_00000001;	// 8705  species 2/2/1
	public static final int LEXEMID_LOWERVALUE_MANTICORE          = 0b0010_0010_00000010;	// 8706  species 2/2/2
	public static final int LEXEMID_LOWERVALUE_CENTAUR_ORDER      = 0b0010_0011_00000000;	// 8960  order 2/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_CENTAUR            = 0b0010_0011_00000001;	// 8961  species 2/3/1
	public static final int LEXEMID_LOWERVALUE_SPHINX_ORDER       = 0b0010_0100_00000000;	// 9216  order 2/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_SPHINX             = 0b0010_0100_00000001;	// 9217  species 2/4/1
	public static final int LEXEMID_LOWERVALUE_HARPY_ORDER        = 0b0010_0101_00000000;	// 9472  order 2/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_HARPY              = 0b0010_0101_00000001;	// 9473  species 2/5/1
	public static final int LEXEMID_LOWERVALUE_WOLPERTINGER_ORDER = 0b0010_0110_00000000;	// 9728  order 2/6/0, without a class
	public static final int LEXEMID_LOWERVALUE_WOLPERTINGER       = 0b0010_0110_00000001;	// 9729  species 2/6/1

	// group 3
	public static final int LEXEMID_LOWERVALUE_WONDER_HORSE  = 0b0011_0000_00000000;	// 12288  group 3/0/0
	public static final int LEXEMID_LOWERVALUE_UNICORN_ORDER = 0b0011_0001_00000000;	// 12544  order 3/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_UNICORN       = 0b0011_0001_00000001;	// 12545  species 3/1/1
	public static final int LEXEMID_LOWERVALUE_PEGASUS_ORDER = 0b0011_0010_00000000;	// 12800  order 3/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_PEGASUS       = 0b0011_0010_00000001;	// 12801  species 3/2/1
	public static final int LEXEMID_LOWERVALUE_KELPIE_ORDER  = 0b0011_0011_00000000;	// 13056  order 3/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_KELPIE        = 0b0011_0011_00000001;	// 13057  species 3/3/1

	// group 4
	public static final int LEXEMID_LOWERVALUE_FIREBIRD          = 0b0100_0000_00000000;	// 16384  group 4/0/0
	public static final int LEXEMID_LOWERVALUE_PHOENIX_ORDER     = 0b0100_0001_00000000;	// 16640  order 4/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_PHOENIX           = 0b0100_0001_00000001;	// 16641  species 4/1/1
	public static final int LEXEMID_LOWERVALUE_THUNDERBIRD_ORDER = 0b0100_0010_00000000;	// 16896  order 4/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_THUNDERBIRD       = 0b0100_0010_00000001;	// 16897  species 4/2/1

	// group 5
	public static final int LEXEMID_LOWERVALUE_SEA_MONSTER       = 0b0101_0000_00000000;	// 20480  group 5/0/0
	public static final int LEXEMID_LOWERVALUE_SEA_SERPENT_ORDER = 0b0101_0001_00000000;	// 20736  order 5/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_SEA_SERPENT       = 0b0101_0001_00000001;	// 20737  species 5/1/1
	public static final int LEXEMID_LOWERVALUE_KRAKEN_ORDER      = 0b0101_0010_00000000;	// 20992  order 5/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_KRAKEN            = 0b0101_0010_00000001;	// 20993  species 5/2/1
	public static final int LEXEMID_LOWERVALUE_LEVIATHAN_ORDER   = 0b0101_0011_00000000;	// 21248  order 5/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_LEVIATHAN         = 0b0101_0011_00000001;	// 21249  species 5/3/1
	public static final int LEXEMID_LOWERVALUE_MERMAID_ORDER     = 0b0101_0100_00000000;	// 21504  order 5/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_MERMAID           = 0b0101_0100_00000001;	// 21505  species 5/4/1
	public static final int LEXEMID_LOWERVALUE_HIPPOCAMPUS       = 0b0101_0100_00000010;	// 21506  species 5/4/2

	// group 6
	public static final int LEXEMID_LOWERVALUE_SERPENT_BEAST     = 0b0110_0000_00000000;	// 24576  group 6/0/0
	public static final int LEXEMID_LOWERVALUE_BASILISK_ORDER    = 0b0110_0001_00000000;	// 24832  order 6/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_BASILISK          = 0b0110_0001_00000001;	// 24833  species 6/1/1
	public static final int LEXEMID_LOWERVALUE_COCKATRICE        = 0b0110_0001_00000010;	// 24834  species 6/1/2
	public static final int LEXEMID_LOWERVALUE_HYDRA_ORDER       = 0b0110_0010_00000000;	// 25088  order 6/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_HYDRA             = 0b0110_0010_00000001;	// 25089  species 6/2/1
	public static final int LEXEMID_LOWERVALUE_AMPHISBAENA_ORDER = 0b0110_0011_00000000;	// 25344  order 6/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_AMPHISBAENA       = 0b0110_0011_00000001;	// 25345  species 6/3/1

	// group 7
	public static final int LEXEMID_LOWERVALUE_GIANT_BEAST        = 0b0111_0000_00000000;	// 28672  group 7/0/0
	public static final int LEXEMID_LOWERVALUE_GIANT_SPIDER_ORDER = 0b0111_0001_00000000;	// 28928  order 7/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GIANT_SPIDER       = 0b0111_0001_00000001;	// 28929  species 7/1/1
	public static final int LEXEMID_LOWERVALUE_GIANT_WOLF_ORDER   = 0b0111_0010_00000000;	// 29184  order 7/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_GIANT_WOLF         = 0b0111_0010_00000001;	// 29185  species 7/2/1
	public static final int LEXEMID_LOWERVALUE_GIANT_BOAR_ORDER   = 0b0111_0011_00000000;	// 29440  order 7/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_GIANT_BOAR         = 0b0111_0011_00000001;	// 29441  species 7/3/1
	public static final int LEXEMID_LOWERVALUE_ROC_ORDER          = 0b0111_0100_00000000;	// 29696  order 7/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_ROC                = 0b0111_0100_00000001;	// 29697  species 7/4/1
	public static final int LEXEMID_LOWERVALUE_GIANT_RAT_ORDER    = 0b0111_0101_00000000;	// 29952  order 7/5/0, without a class
	public static final int LEXEMID_LOWERVALUE_GIANT_RAT          = 0b0111_0101_00000001;	// 29953  species 7/5/1

	// group 8
	public static final int LEXEMID_LOWERVALUE_BRUTE          = 0b1000_0000_00000000;	// 32768  group 8/0/0
	public static final int LEXEMID_LOWERVALUE_GOLEM_ORDER    = 0b1000_0001_00000000;	// 33024  order 8/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_GOLEM          = 0b1000_0001_00000001;	// 33025  species 8/1/1
	public static final int LEXEMID_LOWERVALUE_YETI_ORDER     = 0b1000_0010_00000000;	// 33280  order 8/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_YETI           = 0b1000_0010_00000001;	// 33281  species 8/2/1
	public static final int LEXEMID_LOWERVALUE_WOODWOSE_ORDER = 0b1000_0011_00000000;	// 33536  order 8/3/0, without a class
	public static final int LEXEMID_LOWERVALUE_WOODWOSE       = 0b1000_0011_00000001;	// 33537  species 8/3/1
	public static final int LEXEMID_LOWERVALUE_MINOTAUR_ORDER = 0b1000_0100_00000000;	// 33792  order 8/4/0, without a class
	public static final int LEXEMID_LOWERVALUE_MINOTAUR       = 0b1000_0100_00000001;	// 33793  species 8/4/1

	// group 9
	public static final int LEXEMID_LOWERVALUE_SPRITE           = 0b1001_0000_00000000;	// 36864  group 9/0/0
	public static final int LEXEMID_LOWERVALUE_WILL_OWISP_ORDER = 0b1001_0001_00000000;	// 37120  order 9/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_WILL_OWISP       = 0b1001_0001_00000001;	// 37121  species 9/1/1

	// group 10
	public static final int LEXEMID_LOWERVALUE_SHAPESHIFTER  = 0b1010_0000_00000000;	// 40960  group 10/0/0
	public static final int LEXEMID_LOWERVALUE_SELKIE_ORDER  = 0b1010_0001_00000000;	// 41216  order 10/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_SELKIE        = 0b1010_0001_00000001;	// 41217  species 10/1/1
	public static final int LEXEMID_LOWERVALUE_KITSUNE_ORDER = 0b1010_0010_00000000;	// 41472  order 10/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_KITSUNE       = 0b1010_0010_00000001;	// 41473  species 10/2/1

	// group 11
	public static final int LEXEMID_LOWERVALUE_UNDEAD         = 0b1011_0000_00000000;	// 45056  group 11/0/0
	public static final int LEXEMID_LOWERVALUE_REVENANT_ORDER = 0b1011_0001_00000000;	// 45312  order 11/1/0, without a class
	public static final int LEXEMID_LOWERVALUE_REVENANT       = 0b1011_0001_00000001;	// 45313  species 11/1/1
	public static final int LEXEMID_LOWERVALUE_MUMMY          = 0b1011_0001_00000010;	// 45314  species 11/1/2
	public static final int LEXEMID_LOWERVALUE_SKELETON       = 0b1011_0001_00000011;	// 45315  species 11/1/3
	public static final int LEXEMID_LOWERVALUE_GHOUL_ORDER    = 0b1011_0010_00000000;	// 45568  order 11/2/0, without a class
	public static final int LEXEMID_LOWERVALUE_GHOUL          = 0b1011_0010_00000001;	// 45569  species 11/2/1
}
