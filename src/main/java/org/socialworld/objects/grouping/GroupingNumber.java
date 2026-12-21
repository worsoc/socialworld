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

/**
 * The rules of the grouping numbers (SOGN), without data and without the database (animal plan C3, 2026-12-21):
 * the layout of the lower value, building and reading its fields, membership of a group, the praefix of a higher
 * lexem value. Until then part of GroupingOfSimulationObjects.
 */
public final class GroupingNumber {

	private GroupingNumber() {
	}

	public static final String PRAEFIX_SIMOBJECT_GROUPING_NUMBER = "SOGN_";
	public static final int GROUPING_NUMBER_SUFFIX_TEST = 0;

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
		if (objectPraefix == GroupingPraefix.GROUPING_NUMBER_PRAEFIX_NOSIMOBJ) return false;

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
	 * @return the praefix, or GroupingPraefix.GROUPING_NUMBER_PRAEFIX_NOSIMOBJ for no simulation object
	 */
	public static int getPraefixForLexemIdHigherValue(int lexemIdHigherValue) {
		int kind = lexemIdHigherValue / 10;
		int classIndex = lexemIdHigherValue % 10;
		if (kind < 1 || kind > 8 || classIndex > 8) return GroupingPraefix.GROUPING_NUMBER_PRAEFIX_NOSIMOBJ;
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

	public static int getLowerPart(int number) {
		return ( int) (number % 0b10000000000000000);
	}
	
	public static int getHigherPart(int number) {
		return ( int) (number >> 16);
	}

	public static int translateGNP2lexemIdHigherPart(int groupNumberPraefix) {
		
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
}
