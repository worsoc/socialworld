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
		// all families, the planned ones too (animal plan G2, 2026-12-21: the praefixes of all 8 animal classes exist)
		for (Family family : hierarchy.getAllFamilies()) {
			assertThat(GroupingPraefix.class.getField(family.getPraefixConstant()).getInt(null)).as(family.getName()).isEqualTo(family.getPraefix());
			assertThat(((Number) GroupingPraefix.class.getField(family.getHigherValueConstant()).get(null)).intValue()).as(family.getName())
					.isEqualTo(family.getHigherValue());
			assertThat(GroupingNumber.getPraefixForLexemIdHigherValue(family.getHigherValue())).as(family.getName()).isEqualTo(family.getPraefix());
			assertThat(GroupingNumber.translateGNP2lexemIdHigherPart(family.getPraefix())).as(family.getName()).isEqualTo(family.getHigherValue());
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
		// per family Sogn, enum and two mappings (since G3/G4 all 8 families), AnimalLevelWords, and since G4 the classes
		// that are not marked @ModifiedByDeveloper: 6 families, 586 groups, orders and species (577 until H4, 2026-12-22:
		// the nine peoples), 585 since E2.2 (2026-12-22: Chicken is prey, changed by hand)
		assertThat(files).hasSize(8 * 4 + 1 + 6 + 585);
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
		// 24 until animal plan G4 (2026-12-21), 601 until H1 (2026-12-22: the order Humanoid), 602 until H4 (2026-12-22:
		// the nine peoples)
		assertThat(count).isEqualTo(611);
		for (Family family : hierarchy.getFamilies())
			assertThat(SimulationObject.class.isAssignableFrom(Class.forName(family.getClassName()))).as(family.getClassName()).isTrue();
	}

	/**
	 * G4 (2026-12-21): every class extends the class above it in the data (the order with a class, else the group with a
	 * class, else the family); groups and orders are abstract, species concrete
	 */
	@Test
	void everyClass_extendsTheClassAboveIt_andOnlySpeciesAreConcrete() throws Exception {
		for (Family family : hierarchy.getFamilies()) {
			assertThat(Class.forName(family.getClassName()).getSuperclass()).isEqualTo(org.socialworld.objects.Animal.class);
			for (Level level : family.getLevels()) {
				if (!level.hasClass()) continue;
				Class<?> c = Class.forName(level.getClassName());
				assertThat(c.getSuperclass().getName()).as(level.getClassName())
						.isEqualTo(AnimalHierarchyGenerator.parentClassName(family, level));
				assertThat(java.lang.reflect.Modifier.isAbstract(c.getModifiers())).as(level.getClassName()).isEqualTo(!level.isSpecies());
			}
		}
	}

	/**
	 * the classes there were before G4 are marked as changed by hand (annotation ModifiedByDeveloper, 2026-12-21), so the
	 * generator of the classes leaves them alone; the generated ones are not marked
	 */
	@Test
	void theClassesWrittenByHand_areModifiedByDeveloper_theGeneratedOnesNot() throws Exception {
		int marked = 0;
		for (Family family : hierarchy.getFamilies()) {
			for (Level level : family.getLevels()) {
				if (!level.hasClass()) continue;
				if (SimulationObject.isModifiedByDeveloper(Class.forName(level.getClassName()))) marked++;
			}
		}
		// 24 until H1 (2026-12-22), then Humanoid, 26 since E2.2 (2026-12-22): Chicken
		assertThat(marked).isEqualTo(26);
		assertThat(SimulationObject.isModifiedByDeveloper(org.socialworld.objects.concrete.animals.mammals.Husky.class)).isTrue();
		assertThat(SimulationObject.isModifiedByDeveloper(Class.forName("org.socialworld.objects.concrete.animals.fish.coarsefish.Carp"))).isFalse();
		assertThat(SimulationObject.isModifiedByDeveloper(Class.forName("org.socialworld.objects.concrete.animals.Fish"))).isFalse();
		assertThat(SimulationObject.isModifiedByDeveloper(org.socialworld.objects.concrete.animals.Mammal.class)).isTrue();
		assertThat(SimulationObject.isModifiedByDeveloper(org.socialworld.objects.concrete.animals.Bird.class)).isTrue();
		assertThat(SimulationObject.isModifiedByDeveloper(org.socialworld.objects.concrete.eatable.fruits.Apple.class)).isFalse();
		assertThat(SimulationObject.isModifiedByDeveloper(null)).isFalse();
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

	// animal plan G1 (2026-12-21): the whole hierarchy of animal_hierarchy.md is in the data, planned where the code
	// does not have it yet

	/** all of animal_hierarchy.md: 8 families, 70 groups, 229 orders, 542 species, without problems; only English */
	@Test
	void theWholeHierarchy_isInTheData() throws Exception {
		assertThat(hierarchy.checkAll()).isEmpty();
		assertThat(hierarchy.getAllFamilies()).extracting(Family::getName).containsExactly("Mammal", "Bird", "Fish", "Reptile",
				"Amphibian", "Insect", "Invertebrate", "MythicalCreature");
		int groups = 0, orders = 0, species = 0;
		for (Family family : hierarchy.getAllFamilies()) {
			for (Level level : family.getAllLevels()) {
				if (level.isGroup()) groups++;
				else if (level.isOrder()) orders++;
				else species++;
			}
		}
		// 70 until H1 (2026-12-22): the humanoids are a mammal group of their own (order Hominid gone, order of the peoples new)
		assertThat(groups).isEqualTo(71);
		assertThat(orders).isEqualTo(229);
		assertThat(species).isEqualTo(542);
		// the German names stay in the concept; the data and the generated Java are English
		String json = new String(Files.readAllBytes(Paths.get("src/main/resources" + AnimalHierarchy.RESOURCE)), StandardCharsets.UTF_8);
		assertThat(json).doesNotContainPattern("[äöüÄÖÜß]");
	}

	/** since G3 (2026-12-21) nothing is planned any more: every family and every level is in the code */
	@Test
	void nothingIsPlanned_sinceG3() {
		assertThat(hierarchy.getFamilies()).hasSameSizeAs(hierarchy.getAllFamilies());
		for (Family family : hierarchy.getAllFamilies()) assertThat(family.getLevels()).hasSameSizeAs(family.getAllLevels());
	}

	/** a planned family or level is left out of what the generator sees */
	@Test
	void aPlannedPart_isLeftOut() {
		String json = "{\"families\": [{\"family\": \"Mammal\", \"allName\": \"MAMMALS\", \"levels\": ["
				+ "{\"g\": 1, \"o\": 0, \"s\": 0, \"allName\": \"A\"},"
				+ "{\"g\": 2, \"o\": 0, \"s\": 0, \"planned\": true, \"allName\": \"B\"}]},"
				+ "{\"family\": \"Reptile\", \"planned\": true, \"allName\": \"REPTILES\", \"levels\": []}]}";
		AnimalHierarchy planned = AnimalHierarchy.read(new StringReader(json));
		assertThat(planned.getFamilies()).extracting(Family::getName).containsExactly("Mammal");
		assertThat(planned.getAllFamilies()).hasSize(2);
		assertThat(planned.getFamilies().get(0).getLevels()).extracting(Level::getAllName).containsExactly("A");
		assertThat(planned.getFamilies().get(0).getAllLevels()).hasSize(2);
	}

	/** a planned class does not exist yet; since H4 (2026-12-22) no class is planned any more */
	@Test
	void aPlannedClass_doesNotExistYet() {
		int planned = 0;
		for (Family family : hierarchy.getAllFamilies()) {
			for (Level level : family.getAllLevels()) {
				if (level.getPlannedClass() == null) continue;
				planned++;
				assertThat(org.socialworld.datasource.createObjects.AnimalClasses.fullClassName(level.getPlannedClass()))
						.as(level.getPlannedClass()).isNull();
			}
		}
		// more than 500 until G4 (2026-12-21), 10 until H1, 9 until H4 (2026-12-22: the nine peoples got their classes)
		assertThat(planned).isEqualTo(0);
	}

	/**
	 * the nine peoples besides the human (animal plan H4, 2026-12-22): generated classes in mammals.humanoid, directly
	 * below Humanoid (the order of the peoples has no class), not marked; no level waits for a phase any more
	 */
	@Test
	void theNinePeoples_areGeneratedHumanoids() throws Exception {
		Family mammals = family("Mammal");
		int peoples = 0;
		for (Level level : mammals.getAllLevels()) {
			assertThat(level.getClassWith()).as(level.getPath()).isNull();
			if (level.getGroup() != 1 || level.getOrder() != 1 || level.getSpecies() < 2) continue;
			peoples++;
			Class<?> people = Class.forName(level.getClassName());
			assertThat(people.getPackage().getName()).isEqualTo("org.socialworld.objects.concrete.animals.mammals.humanoid");
			assertThat(people.getSuperclass()).isEqualTo(org.socialworld.objects.Humanoid.class);
			assertThat(SimulationObject.isModifiedByDeveloper(people)).as(level.getPath()).isFalse();
			assertThat(AnimalHierarchyGenerator.parentClassName(mammals, level)).isEqualTo("org.socialworld.objects.Humanoid");
		}
		assertThat(peoples).isEqualTo(9);
	}

	/** checkAll finds wrong data in the planned part */
	@Test
	void theCheckOfAll_findsWrongData() {
		String json = "{\"families\": [{\"family\": \"Reptile\", \"planned\": true, \"allName\": \"REPTILES\", \"levels\": ["
				+ "{\"g\": 1, \"o\": 0, \"s\": 0, \"planned\": true, \"lexemName\": \"A\", \"word\": \"a\"},"
				+ "{\"g\": 1, \"o\": 1, \"s\": 1, \"planned\": true, \"lexemName\": \"B\", \"word\": \"b\"},"
				+ "{\"g\": 2, \"o\": 0, \"s\": 0, \"lexemName\": \"C\", \"plannedClass\": \"Snake\", \"word\": \"c\"},"
				+ "{\"g\": 3, \"o\": 0, \"s\": 0, \"planned\": true, \"plannedClass\": \"Snake\", \"word\": \"d\"},"
				+ "{\"g\": 4, \"o\": 0, \"s\": 0, \"planned\": true, \"lexemName\": \"A\"}]}]}";
		List<String> problems = AnimalHierarchy.read(new StringReader(json)).checkAll();
		assertThat(problems).anyMatch(p -> p.contains("1/1/1: the level above is missing"));
		assertThat(problems).anyMatch(p -> p.contains("1/1/1: species without a class"));
		assertThat(problems).anyMatch(p -> p.contains("2/0/0: in the code, but the family is planned"));
		assertThat(problems).anyMatch(p -> p.contains("3/0/0: class twice Snake"));
		assertThat(problems).anyMatch(p -> p.contains("3/0/0: planned without lexemName"));
		assertThat(problems).anyMatch(p -> p.contains("4/0/0: name twice A"));
		assertThat(problems).anyMatch(p -> p.contains("4/0/0: no word"));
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
