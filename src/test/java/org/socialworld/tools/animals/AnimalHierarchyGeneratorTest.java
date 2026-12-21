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
package org.socialworld.tools.animals;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.tools.animals.AnimalHierarchy.Family;
import org.socialworld.tools.animals.AnimalHierarchy.Level;

/**
 * The generator of the animal hierarchy (animal plan C5, 2026-12-21). Before the files were generated the first
 * time, a probe compared all 145 values (constants, enum values with class names, mapping entries, level words)
 * before and after: no difference.
 */
class AnimalHierarchyGeneratorTest {

	private final AnimalHierarchy hierarchy = AnimalHierarchy.load();

	@Test
	void theData_haveNoProblems() {
		assertThat(hierarchy.getFamilies()).extracting(Family::getName).contains("Mammal", "Bird", "Fish");
		assertThat(hierarchy.check()).isEmpty();
	}

	/** praefix and higher value of each family are those of GroupingPraefix */
	@Test
	void praefixAndHigherValue_matchGroupingPraefix() throws Exception {
		for (Family family : hierarchy.getFamilies()) {
			assertThat(GroupingPraefix.class.getField(family.getPraefixConstant()).getInt(null)).as(family.getName()).isEqualTo(family.getPraefix());
			assertThat(((Number) GroupingPraefix.class.getField(family.getHigherValueConstant()).get(null)).intValue()).as(family.getName())
					.isEqualTo(family.getHigherValue());
			assertThat(GroupingNumber.getPraefixForLexemIdHigherValue(family.getHigherValue())).as(family.getName()).isEqualTo(family.getPraefix());
		}
	}

	/** the files in the tree are what the generator makes of the data: nobody changed them by hand or forgot to generate */
	@Test
	void theFilesInTheTree_areGenerated() throws Exception {
		Path sourceRoot = Paths.get("src/main/java");
		List<String> differ = new ArrayList<String>();
		Map<String, String> files = AnimalHierarchyGenerator.generate(hierarchy);
		for (Map.Entry<String, String> file : files.entrySet()) {
			Path path = sourceRoot.resolve(file.getKey());
			if (!Files.exists(path)) {
				differ.add(file.getKey() + ": missing");
				continue;
			}
			String inTree = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
			if (!inTree.equals(file.getValue())) differ.add(file.getKey() + ": " + firstDifference(inTree, file.getValue()));
		}
		assertThat(files).hasSize(10);
		assertThat(differ).as("press \"Tier-Hierarchie erzeugen\" in the DCT").isEmpty();
	}

	/** every class of the data exists and is a simulation object */
	@Test
	void everyClassOfTheData_exists() throws Exception {
		int count = 0;
		for (Family family : hierarchy.getFamilies()) {
			for (Level level : family.getLevels()) {
				if (!level.hasClass()) continue;
				assertThat(SimulationObject.class.isAssignableFrom(Class.forName(level.getClassName()))).as(level.getClassName()).isTrue();
				count++;
			}
		}
		assertThat(count).isEqualTo(24);
	}

	/** the numbers come from group, order and species */
	@Test
	void theNumbers_areComputed() {
		Family mammals = family("Mammal");
		Level chihuahua = level(mammals, 5, 1, 2);
		assertThat(chihuahua.getLowerValue()).isEqualTo(20738);
		Level dogs = level(mammals, 5, 1, 0);
		assertThat(mammals.getAllNumber(dogs)).isEqualTo(33640959);
		Level primates = level(mammals, 2, 0, 0);
		assertThat(mammals.getAllNumber(primates)).isEqualTo(33632255);
		assertThat(mammals.getAllNumber()).isEqualTo(33685503);
		assertThat(AnimalHierarchyGenerator.binary32(33632255)).isEqualTo("0b00000010_00000001_0010_1111_11111111");
		assertThat(AnimalHierarchyGenerator.binary16(20738)).isEqualTo("0b0101_0001_00000010");
	}

	/** the check finds wrong data */
	@Test
	void theCheck_findsWrongData() {
		String json = "{\"families\": [{\"family\": \"Mammal\", \"allName\": \"MAMMALS\", \"enumFile\": {\"year\": 2026, \"licence\": \"gpl3\"}, \"levels\": ["
				+ "{\"g\": 1, \"o\": 0, \"s\": 0, \"allName\": \"A\"},"
				+ "{\"g\": 1, \"o\": 1, \"s\": 1, \"lexemName\": \"X\", \"word\": \"x\"},"
				+ "{\"g\": 1, \"o\": 0, \"s\": 0, \"allName\": \"B\"},"
				+ "{\"g\": 2, \"o\": 1, \"s\": 0, \"lexemName\": \"Y\"},"
				+ "{\"g\": 3, \"o\": 0, \"s\": 0, \"lexemName\": \"Z\", \"className\": \"a.Z\", \"enumName\": \"Z\", \"word\": \"Zed\"},"
				+ "{\"g\": 15, \"o\": 0, \"s\": 0, \"allName\": \"C\"}]}]}";
		List<String> problems = AnimalHierarchy.read(new StringReader(json)).check();
		assertThat(problems).anyMatch(p -> p.contains("1/1/1: the level above is missing"));
		assertThat(problems).anyMatch(p -> p.contains("1/1/1: species without a class"));
		assertThat(problems).anyMatch(p -> p.contains("1/0/0: twice"));
		assertThat(problems).anyMatch(p -> p.contains("2/1/0: level without class has neither word nor technical"));
		assertThat(problems).anyMatch(p -> p.contains("3/0/0: word Zed"));
		assertThat(problems).anyMatch(p -> p.contains("15/0/0: field out of range"));
	}

	private Family family(String name) {
		for (Family family : hierarchy.getFamilies()) if (family.getName().equals(name)) return family;
		throw new AssertionError(name);
	}

	private static Level level(Family family, int g, int o, int s) {
		for (Level level : family.getLevels())
			if (level.getGroup() == g && level.getOrder() == o && level.getSpecies() == s) return level;
		throw new AssertionError(g + "/" + o + "/" + s);
	}

	private static String firstDifference(String inTree, String generated) {
		String[] a = inTree.split("\n", -1);
		String[] b = generated.split("\n", -1);
		for (int i = 0; i < Math.min(a.length, b.length); i++) {
			if (!a[i].equals(b[i])) return "line " + (i + 1) + ": \"" + a[i] + "\" instead of \"" + b[i] + "\"";
		}
		return "length " + a.length + " instead of " + b.length + " lines";
	}
}
