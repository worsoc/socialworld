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
import org.socialworld.objects.enums.EnumPlantPart;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognPlantPart;

public class Mapping_PlantPart2LexemIDLowerPart {

	private static Mapping_PlantPart2LexemIDLowerPart instance;
	
	public static Mapping_PlantPart2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_PlantPart2LexemIDLowerPart();
		}
		return instance;
	}

	private  EnumMap<EnumPlantPart,Integer> mapping  = new EnumMap<>(EnumPlantPart.class);
	
	public int get(EnumPlantPart key) {
		if (key == EnumPlantPart.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}
	
	private Mapping_PlantPart2LexemIDLowerPart() {
		mapping.put(EnumPlantPart.Branch, SognPlantPart.LEXEMID_LOWERVALUE_BRANCH);
		mapping.put(EnumPlantPart.Herb, SognPlantPart.LEXEMID_LOWERVALUE_HERB);
		mapping.put(EnumPlantPart.Flower, SognPlantPart.LEXEMID_LOWERVALUE_FLOWER);
		
	}
}
