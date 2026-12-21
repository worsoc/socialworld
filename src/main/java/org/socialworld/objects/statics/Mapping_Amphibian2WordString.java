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

import org.socialworld.objects.enums.EnumAmphibian;

/**
 * The word of each class of the amphibians: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Amphibian2WordString {

	private static Mapping_Amphibian2WordString instance;

	public static Mapping_Amphibian2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Amphibian2WordString();
		}
		return instance;
	}

	private EnumMap<EnumAmphibian, String> mapping = new EnumMap<>(EnumAmphibian.class);

	public String get(EnumAmphibian key) {
		if (key == EnumAmphibian.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Amphibian2WordString() {
		mapping.put(EnumAmphibian.Frog, "frog");
		mapping.put(EnumAmphibian.CommonFrog, "commonFrog");
		mapping.put(EnumAmphibian.TreeFrog, "treeFrog");
		mapping.put(EnumAmphibian.EdibleFrog, "edibleFrog");
		mapping.put(EnumAmphibian.MoorFrog, "moorFrog");
		mapping.put(EnumAmphibian.PoisonDartFrog, "poisonDartFrog");
		mapping.put(EnumAmphibian.Bullfrog, "bullfrog");
		mapping.put(EnumAmphibian.CommonToad, "commonToad");
		mapping.put(EnumAmphibian.NatterjackToad, "natterjackToad");
		mapping.put(EnumAmphibian.MidwifeToad, "midwifeToad");
		mapping.put(EnumAmphibian.CaneToad, "caneToad");
		mapping.put(EnumAmphibian.FireBelliedToad, "fireBelliedToad");
		mapping.put(EnumAmphibian.Newt, "newt");
		mapping.put(EnumAmphibian.SmoothNewt, "smoothNewt");
		mapping.put(EnumAmphibian.GreatCrestedNewt, "greatCrestedNewt");
		mapping.put(EnumAmphibian.AlpineNewt, "alpineNewt");
		mapping.put(EnumAmphibian.FireSalamander, "fireSalamander");
		mapping.put(EnumAmphibian.AlpineSalamander, "alpineSalamander");
		mapping.put(EnumAmphibian.Axolotl, "axolotl");
		mapping.put(EnumAmphibian.GiantSalamander, "giantSalamander");
		mapping.put(EnumAmphibian.Caecilian, "caecilian");
		mapping.put(EnumAmphibian.RingedCaecilian, "ringedCaecilian");
	}
}
