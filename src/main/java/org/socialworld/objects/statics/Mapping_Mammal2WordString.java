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
package org.socialworld.objects.statics;

import java.util.EnumMap;

import org.socialworld.objects.enums.EnumMammal;

/**
 * The word of each class of the mammals: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Mammal2WordString {

	private static Mapping_Mammal2WordString instance;

	public static Mapping_Mammal2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Mammal2WordString();
		}
		return instance;
	}

	private EnumMap<EnumMammal, String> mapping = new EnumMap<>(EnumMammal.class);

	public String get(EnumMammal key) {
		if (key == EnumMammal.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Mammal2WordString() {
		mapping.put(EnumMammal.Primate, "primate");
		mapping.put(EnumMammal.Human, "human");
		mapping.put(EnumMammal.Dog, "dog");
		mapping.put(EnumMammal.Husky, "husky");
		mapping.put(EnumMammal.Chihuahua, "chihuahua");
	}
}
