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
package org.socialworld.objects.statics;

import java.util.EnumMap;

import org.socialworld.Constants;
import org.socialworld.objects.enums.EnumAmphibian;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognAmphibian;

/**
 * The lower value of the lexem id of each class of the amphibians.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Amphibian2LexemIDLowerPart {

	private static Mapping_Amphibian2LexemIDLowerPart instance;

	public static Mapping_Amphibian2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Amphibian2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumAmphibian, Integer> mapping = new EnumMap<>(EnumAmphibian.class);

	public int get(EnumAmphibian key) {
		if (key == EnumAmphibian.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Amphibian2LexemIDLowerPart() {
		mapping.put(EnumAmphibian.Frog, SognAmphibian.LEXEMID_LOWERVALUE_FROG);
		mapping.put(EnumAmphibian.CommonFrog, SognAmphibian.LEXEMID_LOWERVALUE_COMMON_FROG);
		mapping.put(EnumAmphibian.TreeFrog, SognAmphibian.LEXEMID_LOWERVALUE_TREE_FROG);
		mapping.put(EnumAmphibian.EdibleFrog, SognAmphibian.LEXEMID_LOWERVALUE_EDIBLE_FROG);
		mapping.put(EnumAmphibian.MoorFrog, SognAmphibian.LEXEMID_LOWERVALUE_MOOR_FROG);
		mapping.put(EnumAmphibian.PoisonDartFrog, SognAmphibian.LEXEMID_LOWERVALUE_POISON_DART_FROG);
		mapping.put(EnumAmphibian.Bullfrog, SognAmphibian.LEXEMID_LOWERVALUE_BULLFROG);
		mapping.put(EnumAmphibian.CommonToad, SognAmphibian.LEXEMID_LOWERVALUE_COMMON_TOAD);
		mapping.put(EnumAmphibian.NatterjackToad, SognAmphibian.LEXEMID_LOWERVALUE_NATTERJACK_TOAD);
		mapping.put(EnumAmphibian.MidwifeToad, SognAmphibian.LEXEMID_LOWERVALUE_MIDWIFE_TOAD);
		mapping.put(EnumAmphibian.CaneToad, SognAmphibian.LEXEMID_LOWERVALUE_CANE_TOAD);
		mapping.put(EnumAmphibian.FireBelliedToad, SognAmphibian.LEXEMID_LOWERVALUE_FIRE_BELLIED_TOAD);
		mapping.put(EnumAmphibian.Newt, SognAmphibian.LEXEMID_LOWERVALUE_NEWT);
		mapping.put(EnumAmphibian.SmoothNewt, SognAmphibian.LEXEMID_LOWERVALUE_SMOOTH_NEWT);
		mapping.put(EnumAmphibian.GreatCrestedNewt, SognAmphibian.LEXEMID_LOWERVALUE_GREAT_CRESTED_NEWT);
		mapping.put(EnumAmphibian.AlpineNewt, SognAmphibian.LEXEMID_LOWERVALUE_ALPINE_NEWT);
		mapping.put(EnumAmphibian.FireSalamander, SognAmphibian.LEXEMID_LOWERVALUE_FIRE_SALAMANDER);
		mapping.put(EnumAmphibian.AlpineSalamander, SognAmphibian.LEXEMID_LOWERVALUE_ALPINE_SALAMANDER);
		mapping.put(EnumAmphibian.Axolotl, SognAmphibian.LEXEMID_LOWERVALUE_AXOLOTL);
		mapping.put(EnumAmphibian.GiantSalamander, SognAmphibian.LEXEMID_LOWERVALUE_GIANT_SALAMANDER);
		mapping.put(EnumAmphibian.Caecilian, SognAmphibian.LEXEMID_LOWERVALUE_CAECILIAN);
		mapping.put(EnumAmphibian.RingedCaecilian, SognAmphibian.LEXEMID_LOWERVALUE_RINGED_CAECILIAN);
	}
}
