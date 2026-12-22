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
package org.socialworld.objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.socialworld.objects.grouping.GroupingNumber.*;
import static org.socialworld.objects.grouping.GroupingPraefix.*;
import static org.socialworld.objects.grouping.SognFood.*;
import static org.socialworld.objects.grouping.SognHumanCrafted.*;
import static org.socialworld.objects.grouping.SognLiquid.*;
import static org.socialworld.objects.grouping.SognMammal.*;

import org.junit.jupiter.api.Test;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.clothes.Cap;
import org.socialworld.objects.concrete.clothes.Shoe;
import org.socialworld.objects.concrete.clothes.caps.Hat;
import org.socialworld.objects.concrete.eatable.Water;
import org.socialworld.objects.concrete.eatable.bakery.Bread;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.eatable.fruits.Banana;
import org.socialworld.objects.concrete.eatable.fruits.Strawberry;
import org.socialworld.objects.concrete.eatable.liquids.Beer;
import org.socialworld.objects.concrete.gods.Weather;
import org.socialworld.objects.concrete.weapons.Dagger;

/**
 * Membership of simulation objects in the sets of grouping numbers (property IsElem), since 2026-12 checked from
 * the numbers alone on every level: object kind, class, group, order, species. No database needed: the objects
 * are created directly, the check does not look up words.
 */
class BelongsToGroupTest {

	private static boolean in(SimulationObject o, int groupNumber) {
		return belongsToGroup(o.getLexemIdHighPart(), o.getLexemIdLowPart(), groupNumber);
	}

	private static void expect(SimulationObject o, int groupNumber, boolean expected, String set) {
		assertThat(in(o, groupNumber)).as(o.getClass().getSimpleName() + " in " + set).isEqualTo(expected);
	}

	@Test
	void theLevelsAboveTheClass_kindAndUnionsOfKinds() {
		Human human = new Human();
		Apple apple = new Apple();
		Weather weather = new Weather();

		for (SimulationObject o : new SimulationObject[] {human, apple, weather, new Husky(), new Water()})
			expect(o, GROUPING_NUMBER_ALL_OBJECTS, true, "all objects");
		expect(human, GROUPING_NUMBER_ALL_ANIMALS, true, "all animals");
		expect(apple, GROUPING_NUMBER_ALL_ANIMALS, false, "all animals");
		expect(apple, GROUPING_NUMBER_ALL_ITEMS, true, "all items");
		expect(human, GROUPING_NUMBER_ALL_ITEMS, false, "all items");
		expect(human, GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS, true, "all animals and items");
		expect(apple, GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS, true, "all animals and items");
		expect(weather, GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS, false, "all animals and items");
		// until 2026-12 false: the number was not one of the known cases
		expect(apple, GROUPING_NUMBER_ALL_PLANTS_AND_ITEMS, true, "all plants and items");
		expect(human, GROUPING_NUMBER_ALL_PLANTS_AND_ITEMS, false, "all plants and items");
		expect(weather, GROUPING_NUMBER_ALL_GODS, true, "all gods");
		expect(apple, GROUPING_NUMBER_ALL_GODS, false, "all gods");
	}

	@Test
	void theClassAndBelow_mammals() {
		Human human = new Human();
		Husky husky = new Husky();

		expect(human, GROUPING_NUMBER_ALL_MAMMALS, true, "all mammals");
		expect(husky, GROUPING_NUMBER_ALL_MAMMALS, true, "all mammals");
		expect(new Apple(), GROUPING_NUMBER_ALL_MAMMALS, false, "all mammals");
		// animal plan H1 (2026-12-22): the humanoids are a group of their own, the human is no primate
		expect(human, GROUPING_NUMBER_ALL_PRIMATES, false, "all primates");
		expect(human, GROUPING_NUMBER_ALL_HUMANOIDS, true, "all humanoids");
		expect(husky, GROUPING_NUMBER_ALL_HUMANOIDS, false, "all humanoids");
		expect(husky, GROUPING_NUMBER_ALL_PRIMATES, false, "all primates");
		expect(human, GROUPING_NUMBER_ALL_HUMANS, true, "all humans");
		expect(husky, GROUPING_NUMBER_ALL_HUMANS, false, "all humans");
		// animal plan C6 (2026-12-21): all humans are the species, the peoples the order around it (since H1)
		expect(human, GROUPING_NUMBER_ALL_PEOPLES, true, "all peoples");
		expect(husky, GROUPING_NUMBER_ALL_PEOPLES, false, "all peoples");
		assertThat(GROUPING_NUMBER_ALL_HUMANS).isNotEqualTo(GROUPING_NUMBER_ALL_PEOPLES);
		expect(husky, GROUPING_NUMBER_ALL_DOGS, true, "all dogs");
		expect(human, GROUPING_NUMBER_ALL_DOGS, false, "all dogs");
		// until 2026-12 true: Human and Dog answered every question below the class with true
		expect(husky, GROUPING_NUMBER_ALL_CATS, false, "all cats");
		expect(human, GROUPING_NUMBER_ALL_BATS, false, "all bats");
	}

	@Test
	void theClassAndBelow_items() {
		// until 2026-12 all false: food, human crafted and liquids answered with false
		expect(new Apple(), GROUPING_NUMBER_ALL_FOODS, true, "all foods");
		expect(new Water(), GROUPING_NUMBER_ALL_FOODS, false, "all foods");
		expect(new Apple(), GROUPING_NUMBER_ALL_FRUITS, true, "all fruits");
		expect(new Strawberry(), GROUPING_NUMBER_ALL_FRUITS, true, "all fruits");
		expect(new Bread(), GROUPING_NUMBER_ALL_FRUITS, false, "all fruits");
		expect(new Water(), GROUPING_NUMBER_ALL_LIQUIDS, true, "all liquids");
		expect(new Beer(), GROUPING_NUMBER_ALL_LIQUIDS, true, "all liquids");
		expect(new Apple(), GROUPING_NUMBER_ALL_LIQUIDS, false, "all liquids");
		expect(new Cap(), GROUPING_NUMBER_ALL_CLOTHES, true, "all clothes");
		expect(new Dagger(), GROUPING_NUMBER_ALL_CLOTHES, false, "all clothes");
		expect(new Cap(), GROUPING_NUMBER_ALL_CAPS, true, "all headwear");
		expect(new Hat(), GROUPING_NUMBER_ALL_CAPS, true, "all headwear");
		expect(new Shoe(), GROUPING_NUMBER_ALL_CAPS, false, "all headwear");
	}

	@Test
	void anOrderAndASpeciesWithoutConstant_areCheckedLikeAnyOtherNumber() {
		int allBerries = (GROUPING_NUMBER_PRAEFIX_EATABLE << 16) | makeLowerValue(1, 3, LOWERVALUE_SPECIES_ALL);
		expect(new Strawberry(), allBerries, true, "all berries");
		expect(new Apple(), allBerries, false, "all berries");

		int apples = (GROUPING_NUMBER_PRAEFIX_EATABLE << 16) | LEXEMID_LOWERVALUE_APPLE;
		expect(new Apple(), apples, true, "apples");
		expect(new Banana(), apples, false, "apples");
	}

	@Test
	void severalClassBits_areAUnion() {
		int praefix = GROUPING_NUMBER_PRAEFIX_EATABLE | GROUPING_NUMBER_PRAEFIX_LIQUID;	// food and liquids
		int foodAndLiquids = (praefix << 16) | 0xFFFF;
		expect(new Apple(), foodAndLiquids, true, "all food and liquids");
		expect(new Water(), foodAndLiquids, true, "all food and liquids");
		expect(new Cap(), foodAndLiquids, false, "all food and liquids");
	}

	@Test
	void thePraefixOfAnObject_isTheReverseOfTheHigherLexemValue() {
		assertThat(getPraefixForLexemIdHigherValue(LEXEMID_HIGHERVALUE_FOOD)).isEqualTo(GROUPING_NUMBER_PRAEFIX_EATABLE);
		assertThat(getPraefixForLexemIdHigherValue(LEXEMID_HIGHERVALUE_MAMMAL)).isEqualTo(GROUPING_NUMBER_PRAEFIX_MAMMAL);
		assertThat(getPraefixForLexemIdHigherValue(LEXEMID_HIGHERVALUE_HUMANCRAFTED)).isEqualTo(GROUPING_NUMBER_PRAEFIX_HUMANCRAFTED);
		assertThat(getPraefixForLexemIdHigherValue(LEXEMID_HIGHERVALUE_IGNORE)).isEqualTo(GROUPING_NUMBER_PRAEFIX_NOSIMOBJ);
		// no simulation object belongs to no set, not even to all objects
		assertThat(belongsToGroup(LEXEMID_HIGHERVALUE_IGNORE, 0, GROUPING_NUMBER_ALL_OBJECTS)).isFalse();
	}
}
