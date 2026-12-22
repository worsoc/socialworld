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
package org.socialworld.tools;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.Animal;
import org.socialworld.objects.grouping.GroupingClasses;
import org.socialworld.objects.Item;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.objects.grouping.SognBird;
import org.socialworld.objects.grouping.SognFish;
import org.socialworld.objects.grouping.SognFood;
import org.socialworld.objects.grouping.SognHumanCrafted;
import org.socialworld.objects.grouping.SognLiquid;
import org.socialworld.objects.grouping.SognMammal;

/**
 * Which class stands for a grouping number in the meta information of the PCT (animal plan C1, 2026-12-21): a number
 * with a class of its own gives it, a union of kinds gives one class per kind, every other number goes up level by
 * level. Until then a switch by hand knew 16 of the 52 numbers. Without the database.
 */
class GroupingNumberClassesTest {

	private final SimulationMetaInformation meta = SimulationMetaInformation.getInstance();

	/** All constants GROUPING_NUMBER_ALL_... of the classes of objects.grouping (since C3, 2026-12-21). */
	static List<Integer> allGroupingNumberConstants() throws IllegalAccessException {
		List<Integer> numbers = new ArrayList<Integer>();
		for (Class<?> groupingClass : GroupingClasses.CLASSES) {
			for (Field field : groupingClass.getDeclaredFields()) {
				if (field.getName().startsWith("GROUPING_NUMBER_ALL_") && Modifier.isStatic(field.getModifiers())
						&& field.getType() == int.class) {
					numbers.add(field.getInt(null));
				}
			}
		}
		return numbers;
	}

	// animal plan C3 (2026-12-21): the lists ALL_GROUPING_NUMBERS of the classes hold every constant "all ...",
	// so the path search, which goes through them, misses none
	@Test
	void theListsOfTheGroupingClasses_holdEveryConstantAll() throws Exception {
		assertThat(GroupingClasses.allGroupingNumbers()).doesNotHaveDuplicates();
		assertThat(GroupingClasses.allGroupingNumbers()).containsExactlyInAnyOrderElementsOf(allGroupingNumberConstants());
	}

	/** the constants "all ..." since animal plan G3 (2026-12-21): top level, all groups and orders of the animals, the items */
	static final int ALL_SINCE_G3 = 328; // 327 until H1 (2026-12-22): the humanoids became a mammal group of their own

	// animal plan G5 (2026-12-21): the perception offers the 55 numbers of before and the number of each new animal
	// class, in the order of all numbers
	@Test
	void thePerception_offersOnlyTheMarkedNumbers() {
		List<Integer> perceived = GroupingClasses.perceivedGroupingNumbers();
		assertThat(perceived).hasSize(60).doesNotHaveDuplicates();
		List<Integer> inOrder = new ArrayList<Integer>(GroupingClasses.allGroupingNumbers());
		inOrder.retainAll(perceived);
		assertThat(perceived).containsExactlyElementsOf(inOrder);
		assertThat(perceived).contains(SognMammal.GROUPING_NUMBER_ALL_HUMANS, SognMammal.GROUPING_NUMBER_ALL_DOGS,
				SognFish.GROUPING_NUMBER_ALL_FISHS, org.socialworld.objects.grouping.SognInsect.GROUPING_NUMBER_ALL_INSECTS,
				org.socialworld.objects.grouping.SognMythicalCreature.GROUPING_NUMBER_ALL_MYTHICAL_CREATURES);
	}

	private static String sogn(int groupingNumber) {
		return GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER + groupingNumber;
	}

	@Test
	void aNumberWithItsOwnClass_givesIt() {
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_HUMANS)).containsExactly("Human");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_PRIMATES)).containsExactly("Primate");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_HUMANOIDS)).containsExactly("Humanoid");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognFood.GROUPING_NUMBER_ALL_FRUITS)).containsExactly("Fruit");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(GroupingPraefix.GROUPING_NUMBER_ALL_OBJECTS)).containsExactly("SimulationObject");
	}

	@Test
	void theOtherNumbers_goUpToTheNextLevelWithAClass() {
		// cats: predators have no class, mammals have
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_CATS)).containsExactly("Mammal");
		// the group of the stork: birds have no class, animals have
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognBird.GROUPING_NUMBER_ALL_AEQUORLITHORNIHES)).containsExactly("Animal");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognFish.GROUPING_NUMBER_ALL_FISHS)).containsExactly("Animal");
		// caps: clothes and things made by humans have no class, items have
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognHumanCrafted.GROUPING_NUMBER_ALL_CAPS)).containsExactly("Item");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognLiquid.GROUPING_NUMBER_ALL_LIQUIDS)).containsExactly("Item");
		// vegetables and meat: food has a class
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognFood.GROUPING_NUMBER_ALL_VEGGIES)).containsExactly("Food");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(SognFood.GROUPING_NUMBER_ALL_MEATS)).containsExactly("Food");
		// plants: no class on any level of their own, so all objects
		assertThat(SimulationMetaInformation.classesForGroupingNumber(GroupingPraefix.GROUPING_NUMBER_ALL_PLANTS)).containsExactly("SimulationObject");
	}

	@Test
	void oneLevelHigher_isTheLowestFieldThatIsNotAllYet() {
		// animal plan C6 (2026-12-21): all humans are the species, one level higher the peoples, then the humanoids
		// (since H1, 2026-12-22, a group of the mammals of their own, not among the primates)
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_HUMANS))
				.isEqualTo(SognMammal.GROUPING_NUMBER_ALL_PEOPLES);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_PEOPLES))
				.isEqualTo(SognMammal.GROUPING_NUMBER_ALL_HUMANOIDS);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_HUMANOIDS))
				.isEqualTo(SognMammal.GROUPING_NUMBER_ALL_MAMMALS);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_PRIMATES))
				.isEqualTo(SognMammal.GROUPING_NUMBER_ALL_MAMMALS);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognMammal.GROUPING_NUMBER_ALL_MAMMALS))
				.isEqualTo(GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognHumanCrafted.GROUPING_NUMBER_ALL_CAPS))
				.isEqualTo(SognHumanCrafted.GROUPING_NUMBER_ALL_CLOTHES);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognHumanCrafted.GROUPING_NUMBER_ALL_CLOTHES))
				.isEqualTo(SognHumanCrafted.GROUPING_NUMBER_ALL_HUMANCRAFTEDS);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(SognHumanCrafted.GROUPING_NUMBER_ALL_HUMANCRAFTEDS))
				.isEqualTo(GroupingPraefix.GROUPING_NUMBER_ALL_ITEMS);
		assertThat(SimulationMetaInformation.nextHigherGroupingNumber(GroupingPraefix.GROUPING_NUMBER_ALL_ITEMS))
				.isEqualTo(GroupingPraefix.GROUPING_NUMBER_ALL_OBJECTS);
	}

	// "animals and items" means the objects that are animals or items (a union); a path must work for each of them,
	// so the grouping offers only what both classes have
	@Test
	void aUnionOfKinds_givesOneClassPerKind_andOnlyTheCommonProperties() {
		assertThat(SimulationMetaInformation.classesForGroupingNumber(GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS))
				.containsExactly("Animal", "Item");
		assertThat(SimulationMetaInformation.classesForGroupingNumber(GroupingPraefix.GROUPING_NUMBER_ALL_PLANTS_AND_ITEMS))
				.containsExactly("SimulationObject", "Item");

		List<String> union = rights(meta.getPropertiesMetaInfosForClass(sogn(GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS)));
		List<String> animal = rights(Animal.getPropertiesMetaInfos());
		List<String> item = rights(Item.getPropertiesMetaInfos());
		assertThat(union).isNotEmpty();
		assertThat(animal).containsAll(union);
		assertThat(item).containsAll(union);
		for (String property : animal) {
			if (item.contains(property)) assertThat(union).contains(property);
		}
		assertThat(animal).contains("stateSeer");
		assertThat(union).doesNotContain("stateSeer");
	}

	@Test
	void everyGroupingNumber_hasProperties_andCriteriaLikeItsClass() throws Exception {
		List<Integer> numbers = allGroupingNumberConstants();
		// 55 until animal plan G3 (2026-12-21); since then every group and order of all 8 animal classes has its number
		assertThat(numbers).hasSize(ALL_SINCE_G3);
		for (int number : numbers) {
			assertThat(meta.getPropertiesMetaInfosForClass(sogn(number))).as("properties of " + number).isNotEmpty();
		}
		// all humans now has paths, which it had none of before; it gives the criteria of an animal
		for (KnowledgeFact_Criterion criterion : Animal.getResultingKFCs()) {
			assertThat(meta.checkClassForReturnableKFCs(sogn(SognMammal.GROUPING_NUMBER_ALL_HUMANS), criterion))
					.as(criterion.toString()).isTrue();
		}
	}

	private static List<String> rights(List<StringTupel> tuples) {
		List<String> names = new ArrayList<String>();
		for (StringTupel tuple : tuples) names.add(tuple.getRight());
		return names;
	}
}
