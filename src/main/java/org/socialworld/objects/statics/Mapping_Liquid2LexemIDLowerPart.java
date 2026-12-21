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

import org.socialworld.Constants;
import org.socialworld.objects.enums.EnumLiquid;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognLiquid;

public class Mapping_Liquid2LexemIDLowerPart {

	private static Mapping_Liquid2LexemIDLowerPart instance;
	
	public static Mapping_Liquid2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Liquid2LexemIDLowerPart();
		}
		return instance;
	}

	private  EnumMap<EnumLiquid,Integer> mapping  = new EnumMap<>(EnumLiquid.class);
	
	public int get(EnumLiquid key) {
		if (key == EnumLiquid.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}
	
	private Mapping_Liquid2LexemIDLowerPart() {
		
		mapping.put(EnumLiquid.Water, SognLiquid.LEXEMID_LOWERVALUE_WATER);
		mapping.put(EnumLiquid.Beer, SognLiquid.LEXEMID_LOWERVALUE_BEER);
		mapping.put(EnumLiquid.Wine, SognLiquid.LEXEMID_LOWERVALUE_WINE);
	}
}
