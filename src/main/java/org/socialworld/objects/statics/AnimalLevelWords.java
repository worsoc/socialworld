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

import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.objects.grouping.SognMammal;
import org.socialworld.objects.grouping.SognBird;

/**
 * The levels of the animals (groups and orders) without a class of their own: those with a word, and those that
 * are technical on purpose. GroupingLevelWords takes them in.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
final class AnimalLevelWords {

	private AnimalLevelWords() {
	}

	/** higher value, lower value and word of each level with a word */
	static final Object[][] LEVELS = {
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_HOMINIDS, "hominid" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_CAT, "cat" },	// order 5/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_STRUTHIONIFORMES, "ostrich" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_GALLIFORMES, "gamebird" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_ANSERIFORMES, "waterfowl" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_CICONIIFORMES, "stork" },	// order 4/1/0
	};

	/** higher value and lower value of each level that is technical on purpose */
	static final Object[][] TECHNICAL_LEVELS = {
	};
}
