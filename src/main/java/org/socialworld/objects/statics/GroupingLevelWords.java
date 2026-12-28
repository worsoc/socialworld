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

import static org.socialworld.objects.grouping.GroupingNumber.*;
import static org.socialworld.objects.grouping.GroupingPraefix.*;
import static org.socialworld.objects.grouping.SognAnimalPart.*;
import static org.socialworld.objects.grouping.SognFood.*;
import static org.socialworld.objects.grouping.SognHumanCrafted.*;
import static org.socialworld.objects.grouping.SognLiquid.*;
import static org.socialworld.objects.grouping.SognPlantPart.*;
import static org.socialworld.objects.grouping.SognSolid.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.socialworld.conversation.Lexem;

/**
 * The class GroupingLevelWords holds the words for the levels of the grouping
 * (groups and orders) that have no class of their own, for example the order
 * "pome fruit" between the group fruit and the species apple.
 *
 * Classes get their lexem and word from the mappings (Mapping_..2LexemIDLowerPart,
 * Mapping_..2WordString). A level without a class has neither; with an entry here
 * it gets both: TableLexem and TableWord insert them together with the classes
 * (fillTableForSimObjects()).
 *
 * Levels without an everyday word are left out on purpose. They are purely
 * technical; looking up their lexem falls back to the next level above
 * (see GroupingOfSimulationObjects.getLexemForGroupingNumber()).
 *
 * Words need not be unique, only lexems are. As in natural language one word may
 * stand for several lexems: "root" is the order of root vegetables and the species
 * root, "bread" the order and its only species; "club", "pen", "bulb", "vessel"
 * have further meanings in English. From a lexem we always get one word,
 * from a word possibly several lexems, so simulated speakers can misunderstand
 * each other (see AllWords.findAndGetWords()).
 *
 * Words follow the style of the other words: English, lower case, compound words
 * in camel case. The general term is not appended where the word alone is what
 * people say ("root", not "rootVegetable").
 */
public final class GroupingLevelWords {

	public static final class Entry {
		private final int lexemIdHigherValue;
		private final int lexemIdLowerValue;
		private final String word;

		private Entry(int lexemIdHigherValue, int lexemIdLowerValue, String word) {
			this.lexemIdHigherValue = lexemIdHigherValue;
			this.lexemIdLowerValue = lexemIdLowerValue;
			this.word = word;
		}

		public int getLexemIdHigherValue() {
			return lexemIdHigherValue;
		}

		public int getLexemIdLowerValue() {
			return lexemIdLowerValue;
		}

		public String getWord() {
			return word;
		}

		public int getLexemID() {
			return Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ + lexemIdHigherValue * RANGE_FOR_LOWER_VALUE + lexemIdLowerValue;
		}
	}

	private static final List<Entry> ENTRIES;

	/**
	 * The levels without a class of their own that are technical on purpose: they have no everyday word, so they get
	 * no lexem; looking one up gives the lexem of the next level above (animal plan C3e, 2026-12-21). Their entries
	 * have no word.
	 */
	private static final List<Entry> TECHNICAL_LEVELS;

	static {
		List<Entry> e = new ArrayList<Entry>();

		// animals: generated from the animal hierarchy (animal plan C5, 2026-12-21)
		for (Object[] level : AnimalLevelWords.LEVELS)
			e.add(new Entry(((Number) level[0]).intValue(), ((Number) level[1]).intValue(), (String) level[2]));

		// food
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_FRUIT_POME, "pomeFruit"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_FRUIT_TROPICAL, "tropicalFruit"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_FRUIT_BERRY, "berry"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_VEGGIE_ROOT, "root"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_VEGGIE_BULB, "bulb"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_MEAT_CURED, "curedMeat"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_FISH_PRESERVED, "preservedFish"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_BAKERY_PASTRY, "pastry"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_SWEETS_NATURAL, "sweetener"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_FORAGE_CREATURES, "smallCreatures"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_FORAGE_PLANTS, "fodder"));
		// same word as the only species
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_MEAT_SAUSAGE, "sausage"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_BAKERY_BREAD, "bread"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_DAIRY_CHEESE, "cheese"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_FOOD, LEXEMID_LOWERVALUE_FORAGE_CARRION, "carrion"));

		// clothes
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CLOTHES_HEADWEAR, "headwear"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CLOTHES_UPPER_BODY, "top"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CLOTHES_FOOTWEAR, "footwear"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CLOTHES_HOSIERY, "hosiery"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CLOTHES_HANDWEAR, "handwear"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CLOTHES_NECKWEAR, "neckwear"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CLOTHES_DRESSES, "dress"));

		// tools
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_TOOL_FIELD, "farmTool"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_TOOL_CRAFT, "craftTool"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_TOOL_TEXTILE, "textileTool"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_TOOL_HERDING, "herdingTool"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_TOOL_HOUSEHOLD, "utensil"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_TOOL_LIGHT, "light"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_TOOL_TRAVEL, "gear"));

		// weapons
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_WEAPON_BLUNT, "club"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_WEAPON_BLADE, "blade"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_WEAPON_POLEARM, "polearm"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_WEAPON_RANGED, "rangedWeapon"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_WEAPON_SHIELD, "shield"));

		// containers
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CONTAINER_BAG, "bag"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CONTAINER_LIQUID, "vessel"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CONTAINER_COOKWARE, "cookware"));
		// no everyday word: CONTAINER_OPEN (in the technical levels below)

		// valuables, devotional, writing, pastime
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_VALUABLE_MONEY, "money"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_VALUABLE_JEWELLERY, "jewellery"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_DEVOTIONAL_CHARM, "charm"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_WRITING_TEXT, "document"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_WRITING_TOOL, "pen"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_PASTIME_MUSIC, "instrument"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_PASTIME_GAME, "game"));
		// no everyday word: DEVOTIONAL_WORSHIP, PASTIME_JUGGLING (in the technical levels below)

		// liquids, solids, parts of plants
		e.add(new Entry(LEXEMID_HIGHERVALUE_LIQUID, LEXEMID_LOWERVALUE_LIQUID_FERMENTED, "alcohol"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_SOLID, LEXEMID_LOWERVALUE_SOLID_FUEL, "fuel"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_PLANTPART, LEXEMID_LOWERVALUE_PLANTPART_WOOD, "wood"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_LIQUID, LEXEMID_LOWERVALUE_LIQUID_WATER, "water"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_SOLID, LEXEMID_LOWERVALUE_SOLID_STONE, "stone"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_SOLID, LEXEMID_LOWERVALUE_SOLID_ORE, "ore"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_ANIMALPART, LEXEMID_LOWERVALUE_ANIMALPART_SKIN, "skin"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_PLANTPART, LEXEMID_LOWERVALUE_PLANTPART_HERB, "herb"));
		e.add(new Entry(LEXEMID_HIGHERVALUE_PLANTPART, LEXEMID_LOWERVALUE_PLANTPART_FLOWER, "flower"));

		ENTRIES = Collections.unmodifiableList(e);

		List<Entry> t = new ArrayList<Entry>();
		for (Object[] level : AnimalLevelWords.TECHNICAL_LEVELS)
			t.add(new Entry(((Number) level[0]).intValue(), ((Number) level[1]).intValue(), null));
		t.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_CONTAINER_OPEN, null));
		t.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_DEVOTIONAL_WORSHIP, null));
		t.add(new Entry(LEXEMID_HIGHERVALUE_HUMANCRAFTED, LEXEMID_LOWERVALUE_PASTIME_JUGGLING, null));
		TECHNICAL_LEVELS = Collections.unmodifiableList(t);
	}

	private GroupingLevelWords() {
	}

	/**
	 * Returns all levels without a class of their own that have a word.
	 */
	public static List<Entry> getAll() {
		return ENTRIES;
	}

	/**
	 * Returns the levels without a class of their own that are technical on purpose (no word, see TECHNICAL_LEVELS).
	 */
	public static List<Entry> getTechnicalLevels() {
		return TECHNICAL_LEVELS;
	}
}
