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
import org.socialworld.objects.enums.EnumFood;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognFood;

public class Mapping_Food2LexemIDLowerPart {

	
	private static Mapping_Food2LexemIDLowerPart instance;
	
	public static Mapping_Food2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Food2LexemIDLowerPart();
		}
		return instance;
	}

	private  EnumMap<EnumFood,Integer> mapping  = new EnumMap<>(EnumFood.class);
	
	public int get(EnumFood key) {
		if (key == EnumFood.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}
	
	private Mapping_Food2LexemIDLowerPart() {
		
		mapping.put(EnumFood.Fruit, SognFood.LEXEMID_LOWERVALUE_FRUIT);
		mapping.put(EnumFood.Veggie, SognFood.LEXEMID_LOWERVALUE_VEGGIE);
		mapping.put(EnumFood.Meat, SognFood.LEXEMID_LOWERVALUE_MEAT);
		mapping.put(EnumFood.Fish, SognFood.LEXEMID_LOWERVALUE_FISH);
		mapping.put(EnumFood.Bakery, SognFood.LEXEMID_LOWERVALUE_BAKERY);
		mapping.put(EnumFood.Dairy, SognFood.LEXEMID_LOWERVALUE_DAIRY);
		mapping.put(EnumFood.Sweets, SognFood.LEXEMID_LOWERVALUE_SWEETS);
		mapping.put(EnumFood.Apple, SognFood.LEXEMID_LOWERVALUE_APPLE);
		mapping.put(EnumFood.Banana, SognFood.LEXEMID_LOWERVALUE_BANANA);
		mapping.put(EnumFood.Berries, SognFood.LEXEMID_LOWERVALUE_BERRIES);
		mapping.put(EnumFood.Turnip, SognFood.LEXEMID_LOWERVALUE_TURNIP);
		mapping.put(EnumFood.Onion, SognFood.LEXEMID_LOWERVALUE_ONION);
		mapping.put(EnumFood.Root, SognFood.LEXEMID_LOWERVALUE_ROOT);
		mapping.put(EnumFood.Sausage, SognFood.LEXEMID_LOWERVALUE_SAUSAGE);
		mapping.put(EnumFood.Ham, SognFood.LEXEMID_LOWERVALUE_HAM);
		mapping.put(EnumFood.DriedFish, SognFood.LEXEMID_LOWERVALUE_DRIED_FISH);
		mapping.put(EnumFood.Bread, SognFood.LEXEMID_LOWERVALUE_BREAD);
		mapping.put(EnumFood.Cake, SognFood.LEXEMID_LOWERVALUE_CAKE);
		mapping.put(EnumFood.Cheese, SognFood.LEXEMID_LOWERVALUE_CHEESE);
		mapping.put(EnumFood.Honey, SognFood.LEXEMID_LOWERVALUE_HONEY);
		mapping.put(EnumFood.Strawberry, SognFood.LEXEMID_LOWERVALUE_STRAWBERRY);
		mapping.put(EnumFood.Raspberry, SognFood.LEXEMID_LOWERVALUE_RASPBERRY);
		mapping.put(EnumFood.Blackberry, SognFood.LEXEMID_LOWERVALUE_BLACKBERRY);
		mapping.put(EnumFood.Bilberry, SognFood.LEXEMID_LOWERVALUE_BILBERRY);
		mapping.put(EnumFood.Elderberry, SognFood.LEXEMID_LOWERVALUE_ELDERBERRY);
		mapping.put(EnumFood.Forage, SognFood.LEXEMID_LOWERVALUE_FORAGE);
		mapping.put(EnumFood.Grubs, SognFood.LEXEMID_LOWERVALUE_GRUBS);
		mapping.put(EnumFood.Earthworms, SognFood.LEXEMID_LOWERVALUE_EARTHWORMS);
		mapping.put(EnumFood.Grain, SognFood.LEXEMID_LOWERVALUE_GRAIN);
		mapping.put(EnumFood.GrassTuft, SognFood.LEXEMID_LOWERVALUE_GRASS_TUFT);
		mapping.put(EnumFood.Carrion, SognFood.LEXEMID_LOWERVALUE_CARRION);
	}
}
