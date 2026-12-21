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
 * The grouping numbers of the things made by humans (higher value 46): the lower values of the groups, orders and species, the
 * grouping numbers "all ..." of the family and its levels (animal plan C3, 2026-12-21). Only numbers, no words:
 * the words are in objects.statics. Until then part of GroupingOfSimulationObjects; the names stayed.
 */
public final class SognHumanCrafted {

	private SognHumanCrafted() {
	}

	public static final int GROUPING_NUMBER_ALL_HUMANCRAFTEDS 		= 0b00001000001000001111111111111111;	// 136380415
	public static final int GROUPING_NUMBER_ALL_CLOTHES 			= 0b00001000_00100000_0001_1111_11111111;	// 136323071  (group 1)
	public static final int GROUPING_NUMBER_ALL_CAPS 				= 0b00001000_00100000_0001_0001_11111111;	// 136319487  (group 1, order 1)
	public static final int GROUPING_NUMBER_ALL_SHIRTS 				= 0b00001000_00100000_0001_0010_11111111;	// 136319743  (group 1, order 2)
	public static final int GROUPING_NUMBER_ALL_TROUSERS 			= 0b00001000_00100000_0001_0011_11111111;	// 136319999  (group 1, order 3)
	public static final int GROUPING_NUMBER_ALL_SHOES 				= 0b00001000_00100000_0001_0100_11111111;	// 136320255  (group 1, order 4)
	public static final int GROUPING_NUMBER_ALL_SOCKS 				= 0b00001000_00100000_0001_0101_11111111;	// 136320511  (group 1, order 5)
	public static final int GROUPING_NUMBER_ALL_GLOVES 				= 0b00001000_00100000_0001_0110_11111111;	// 136320767  (group 1, order 6)

	/** The grouping numbers "all ..." of this family, in the order above. */
	public static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(
			GROUPING_NUMBER_ALL_HUMANCRAFTEDS,
			GROUPING_NUMBER_ALL_CLOTHES,
			GROUPING_NUMBER_ALL_CAPS,
			GROUPING_NUMBER_ALL_SHIRTS,
			GROUPING_NUMBER_ALL_TROUSERS,
			GROUPING_NUMBER_ALL_SHOES,
			GROUPING_NUMBER_ALL_SOCKS,
			GROUPING_NUMBER_ALL_GLOVES));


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
}
