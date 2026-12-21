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
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.objects.grouping.GroupingPraefix;

public class Mapping_Base2LexemIDHigherPart {

	private static Mapping_Base2LexemIDHigherPart instance;
	
	public static Mapping_Base2LexemIDHigherPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Base2LexemIDHigherPart();
		}
		return instance;
	}

	private  EnumMap<EnumBaseSimObj,Short> mapping = new EnumMap<>(EnumBaseSimObj.class);
	
	public short get(EnumBaseSimObj key) {
		if (key == EnumBaseSimObj.ignore) return GroupingPraefix.LEXEMID_HIGHERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (short) (int) value;
	}
	
	private Mapping_Base2LexemIDHigherPart() {
	

		mapping.put(EnumBaseSimObj.NoSimulationObject, GroupingPraefix.LEXEMID_HIGHERVALUE_IGNORE);
		mapping.put(EnumBaseSimObj.Animal, GroupingPraefix.LEXEMID_HIGHERVALUE_ANIMAL);
		mapping.put(EnumBaseSimObj.God, GroupingPraefix.LEXEMID_HIGHERVALUE_GOD);
		mapping.put(EnumBaseSimObj.Item, GroupingPraefix.LEXEMID_HIGHERVALUE_ITEM);
		mapping.put(EnumBaseSimObj.Magic, GroupingPraefix.LEXEMID_HIGHERVALUE_MAGIC);
		mapping.put(EnumBaseSimObj.Liquid, GroupingPraefix.LEXEMID_HIGHERVALUE_LIQUID);
		mapping.put(EnumBaseSimObj.Food, GroupingPraefix.LEXEMID_HIGHERVALUE_FOOD);
		mapping.put(EnumBaseSimObj.HumanCrafted, GroupingPraefix.LEXEMID_HIGHERVALUE_HUMANCRAFTED);
		mapping.put(EnumBaseSimObj.Solid, GroupingPraefix.LEXEMID_HIGHERVALUE_SOLID);
		mapping.put(EnumBaseSimObj.AnimalPart, GroupingPraefix.LEXEMID_HIGHERVALUE_ANIMALPART);
		mapping.put(EnumBaseSimObj.PlantPart, GroupingPraefix.LEXEMID_HIGHERVALUE_PLANTPART);
		mapping.put(EnumBaseSimObj.Bird, GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD);
		mapping.put(EnumBaseSimObj.Mammal, GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL);
		mapping.put(EnumBaseSimObj.Fish, GroupingPraefix.LEXEMID_HIGHERVALUE_FISH);
		mapping.put(EnumBaseSimObj.Reptile, GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE);
		mapping.put(EnumBaseSimObj.Amphibian, GroupingPraefix.LEXEMID_HIGHERVALUE_AMPHIBIAN);
		mapping.put(EnumBaseSimObj.Insect, GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT);
		mapping.put(EnumBaseSimObj.Invertebrate, GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE);
		mapping.put(EnumBaseSimObj.MythicalCreature, GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE);
		mapping.put(EnumBaseSimObj.Sea, GroupingPraefix.LEXEMID_HIGHERVALUE_SEA);
		mapping.put(EnumBaseSimObj.Weather, GroupingPraefix.LEXEMID_HIGHERVALUE_WEATHER);
		mapping.put(EnumBaseSimObj.Lightning, GroupingPraefix.LEXEMID_HIGHERVALUE_LIGHTNING);
		
	}
}
