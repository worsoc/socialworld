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
import static org.socialworld.objects.grouping.SognBird.*;
import static org.socialworld.objects.grouping.SognFood.*;
import static org.socialworld.objects.grouping.SognHumanCrafted.*;
import static org.socialworld.objects.grouping.SognMammal.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.Constants;
import org.socialworld.objects.grouping.GroupingClasses;
import org.socialworld.objects.enums.EnumAnimalPart;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.enums.EnumFood;
import org.socialworld.objects.enums.EnumHumanCrafted;
import org.socialworld.objects.enums.EnumLiquid;
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.objects.enums.EnumFish;
import org.socialworld.objects.enums.EnumReptile;
import org.socialworld.objects.enums.EnumAmphibian;
import org.socialworld.objects.enums.EnumInsect;
import org.socialworld.objects.enums.EnumInvertebrate;
import org.socialworld.objects.enums.EnumMythicalCreature;
import org.socialworld.objects.enums.EnumPlantPart;
import org.socialworld.objects.enums.EnumSolid;
import org.socialworld.objects.statics.GetLexemIDHigherPartFromMapping;
import org.socialworld.objects.statics.GetLexemIDLowerPartFromMapping;
import org.socialworld.objects.statics.GroupingLevelWords;

/**
 * Checks the layout of the lower values of the lexem ids (the suffixes of the grouping numbers):
 * group in bits 12-15, order in bits 8-11, species in bits 0-7, all three counted.
 * In every field 0 (any) and all ones (all) are reserved; a concrete class sits on the species level.
 */
class GroupingNumberLayoutTest {

	private static final Class<?>[] FAMILIES = { EnumMammal.class, EnumBird.class, EnumFood.class, EnumHumanCrafted.class,
			EnumLiquid.class, EnumSolid.class, EnumAnimalPart.class, EnumPlantPart.class,
			// animal plan G4 (2026-12-21)
			EnumFish.class, EnumReptile.class, EnumAmphibian.class, EnumInsect.class, EnumInvertebrate.class, EnumMythicalCreature.class };

	@Test
	void lowerValueConstantsUseNoReservedAllValue() throws Exception {
		List<String> violations = new ArrayList<String>();
		for (Field field : groupingFields()) {
			if (!field.getName().startsWith("LEXEMID_LOWERVALUE_")) continue;
			int value = field.getInt(null);
			int group = getGroupField(value), order = getOrderField(value), species = getSpeciesField(value);
			if (group == LOWERVALUE_GROUP_ALL || order == LOWERVALUE_ORDER_ALL || species == LOWERVALUE_SPECIES_ALL
					|| value > 0xFFFF)
				violations.add(field.getName() + " uses a reserved value: " + group + "/" + order + "/" + species);
			if (order > 0 && group == 0 || species > 0 && order == 0)
				violations.add(field.getName() + " has a level without the level above: " + group + "/" + order + "/" + species);
		}
		assertThat(violations).as("lower value constants").isEmpty();
	}

	@Test
	void concreteClassesSitOnTheSpeciesLevel() throws Exception {
		List<String> violations = new ArrayList<String>();
		for (Class<?> family : FAMILIES) {
			Map<Integer, String> used = new HashMap<Integer, String>();
			for (Object key : family.getEnumConstants()) {
				String className = classNameOf(key);
				if (className == null || className.isEmpty()) continue;
				int value = GetLexemIDLowerPartFromMapping.getForClassName(className);
				if (value == Constants.MAPPING_NO_ENTRY_FOR_KEY) continue;
				Class<?> simObjClass;
				try {
					simObjClass = Class.forName(className, false, getClass().getClassLoader());
				} catch (ClassNotFoundException e) {
					continue;
				}
				String other = used.put(value, className);
				if (other != null) violations.add(className + " and " + other + " share the lower value " + value);
				if (Modifier.isAbstract(simObjClass.getModifiers())) continue;
				int group = getGroupField(value), order = getOrderField(value), species = getSpeciesField(value);
				if (group == LOWERVALUE_FIELD_ANY || order == LOWERVALUE_FIELD_ANY || species == LOWERVALUE_FIELD_ANY)
					violations.add(className + " is concrete but not on the species level: " + group + "/" + order + "/" + species);
			}
		}
		assertThat(violations).as("concrete classes").isEmpty();
	}

	@Test
	void groupingNumbersAllSetAllOnesBelowTheirOwnLevel() throws Exception {
		List<String> violations = new ArrayList<String>();
		for (Field field : groupingFields()) {
			if (!field.getName().startsWith("GROUPING_NUMBER_ALL_")) continue;
			int suffix = field.getInt(null) & 0xFFFF;
			if (suffix == 0xFFFF) continue; // whole class or more
			int group = getGroupField(suffix), order = getOrderField(suffix), species = getSpeciesField(suffix);
			boolean ok = group >= 1 && group < LOWERVALUE_GROUP_ALL && species == LOWERVALUE_SPECIES_ALL
					&& (order == LOWERVALUE_ORDER_ALL || order >= 1);
			// animal plan C6 (2026-12-21): a species may have its own number as "all ...": all humans are the species
			if (group >= 1 && group < LOWERVALUE_GROUP_ALL && order >= 1 && order < LOWERVALUE_ORDER_ALL && species >= 1
					&& species < LOWERVALUE_SPECIES_ALL) ok = true;
			if (!ok) violations.add(field.getName() + ": " + group + "/" + order + "/" + species);
		}
		assertThat(violations).as("grouping numbers all ...").isEmpty();
	}

	@Test
	void membershipIsCheckedFieldByField() {
		int allDogs = GROUPING_NUMBER_ALL_DOGS & 0xFFFF;
		int allCats = GROUPING_NUMBER_ALL_CATS & 0xFFFF;
		assertThat(isLowerValueInGroup(LEXEMID_LOWERVALUE_HUSKY, allDogs)).isTrue();
		assertThat(isLowerValueInGroup(LEXEMID_LOWERVALUE_HUSKY, allCats)).isFalse();
		assertThat(isLowerValueInGroup(LEXEMID_LOWERVALUE_HUSKY, LEXEMID_LOWERVALUE_DOG)).isTrue();

		// with the counted order a falcon order does not contain the accipitriformes (bitwise it would)
		int allFalcons = GROUPING_NUMBER_ALL_FALCONIFORMES & 0xFFFF;
		assertThat(isLowerValueInGroup(LEXEMID_LOWERVALUE_ACCIPITRIFORMES, allFalcons)).isFalse();
		assertThat(isLowerValueInGroup(LEXEMID_LOWERVALUE_FALCONIFORMES, GROUPING_NUMBER_ALL_RAPTORS & 0xFFFF)).isTrue();

		// several groups: "or" of two checks
		int allPassers = GROUPING_NUMBER_ALL_PASSERIFORMES & 0xFFFF;
		int allRaptors = GROUPING_NUMBER_ALL_RAPTORS & 0xFFFF;
		assertThat(isLowerValueInGroup(LEXEMID_LOWERVALUE_STRIGIFORMES, allPassers)
				|| isLowerValueInGroup(LEXEMID_LOWERVALUE_STRIGIFORMES, allRaptors)).isTrue();
	}

	@Test
	void groupingNumberAllLeadsToTheLexemOfItsLevel() {
		assertThat(getLexemIdLowerValue(GROUPING_NUMBER_ALL_FRUITS & 0xFFFF)).isEqualTo(LEXEMID_LOWERVALUE_FRUIT);
		assertThat(getLexemIdLowerValue(GROUPING_NUMBER_ALL_CAPS & 0xFFFF)).isEqualTo(LEXEMID_LOWERVALUE_CLOTHES_HEADWEAR);
		assertThat(getLexemIdLowerValue(GROUPING_NUMBER_ALL_MAMMALS & 0xFFFF)).isEqualTo(LEXEMID_LOWERVALUE_IGNORE);
		assertThat(getLexemIdLowerValue(LEXEMID_LOWERVALUE_APPLE)).isEqualTo(LEXEMID_LOWERVALUE_APPLE);
	}

	@Test
	void makeLowerValueBuildsTheFields() {
		assertThat(makeLowerValue(1, 1, 1)).isEqualTo(LEXEMID_LOWERVALUE_APPLE);
		assertThat(makeLowerValue(5, 1, 2)).isEqualTo(LEXEMID_LOWERVALUE_CHIHUAHUA);
		assertThat(makeLowerValue(LOWERVALUE_GROUP_ALL, LOWERVALUE_ORDER_ALL, LOWERVALUE_SPECIES_ALL)).isEqualTo(0xFFFF);
	}

	@Test
	void enumsFindTheirConstantForAClassNameThatIsNotTheSameStringObject() throws Exception {
		// until 2026-12 the enums compared class names with ==, which fails for a name built at runtime
		for (Class<?> family : FAMILIES) {
			for (Object key : family.getEnumConstants()) {
				String className = classNameOf(key);
				if (className == null || className.isEmpty()) continue;
				Object found = family.getMethod("getName", String.class).invoke(null, new String(className));
				assertThat(found).as(className).isEqualTo(key);
			}
		}
	}

	@Test
	void lexemsForLevelsWithoutClassDoNotCollide() throws Exception {
		// Words may repeat (one word, several lexems, as in natural language); lexem ids may not.
		List<String> violations = new ArrayList<String>();
		Map<Integer, String> lexemIDs = new HashMap<Integer, String>();
		for (Class<?> family : FAMILIES) {
			for (Object key : family.getEnumConstants()) {
				String className = classNameOf(key);
				if (className == null || className.isEmpty()) continue;
				int lower = GetLexemIDLowerPartFromMapping.getForClassName(className);
				int higher = GetLexemIDHigherPartFromMapping.getForClassName(className);
				if (lower == Constants.MAPPING_NO_ENTRY_FOR_KEY || higher == Constants.MAPPING_NO_ENTRY_FOR_KEY) continue;
				lexemIDs.put(higher * RANGE_FOR_LOWER_VALUE + lower, className);
			}
		}
		for (GroupingLevelWords.Entry level : GroupingLevelWords.getAll()) {
			int lower = level.getLexemIdLowerValue();
			if (getSpeciesField(lower) != LOWERVALUE_FIELD_ANY || getGroupField(lower) == LOWERVALUE_FIELD_ANY)
				violations.add(level.getWord() + " is not a group or an order: " + lower);
			String other = lexemIDs.put(level.getLexemIdHigherValue() * RANGE_FOR_LOWER_VALUE + lower, level.getWord());
			if (other != null) violations.add(level.getWord() + " has the lexem id of " + other);
			if (level.getWord() == null || !level.getWord().matches("[a-z][A-Za-z]*"))
				violations.add("word of lower value " + lower + " is not in the style of the words: " + level.getWord());
		}
		assertThat(violations).as("words for grouping levels").isEmpty();
	}

	/** The constants of all classes of objects.grouping (since animal plan C3, 2026-12-21). */
	private static List<Field> groupingFields() {
		List<Field> fields = new ArrayList<Field>();
		for (Class<?> groupingClass : GroupingClasses.CLASSES) fields.addAll(Arrays.asList(groupingClass.getFields()));
		return fields;
	}

	private static String classNameOf(Object enumConstant) throws Exception {
		Field field = enumConstant.getClass().getDeclaredField("className");
		field.setAccessible(true);
		return (String) field.get(enumConstant);
	}
}
