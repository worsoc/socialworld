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

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.socialworld.objects.grouping.GroupingNumber;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

/**
 * The animal hierarchy as data (animal plan C5, 2026-12-21): the families, and in each family one entry per group,
 * order and species, read from animal_hierarchy.json. The numbers are computed here from group, order and species;
 * the data hold only the names, classes and words. AnimalHierarchyGenerator writes the Java files from it. The
 * simulation does not read the data.
 */
public final class AnimalHierarchy {

	public static final String RESOURCE = "/org/socialworld/tools/dct/animal_hierarchy.json";

	/** The copyright year and licence text of a generated file (the files keep the ones they had). */
	public static final class FileInfo {
		private int year;
		private String licence;

		public int getYear() {
			return year;
		}

		/** @return "gpl3" or "gpl2" */
		public String getLicence() {
			return licence;
		}
	}

	/** A group (g/0/0), an order (g/o/0) or a species (g/o/s) of a family. */
	public static final class Level {
		private int g;
		private int o;
		private int s;
		private String lexemName;
		private String allName;
		private String className;
		private String enumName;
		private String word;
		private boolean technical;
		// animal plan G1 (2026-12-21): the data of animal_hierarchy.md that the code does not have yet
		private boolean planned;
		private String plannedClass;
		private String classWith;
		private boolean perception;
		private List<String> interfaces;

		public int getGroup() {
			return g;
		}

		public int getOrder() {
			return o;
		}

		public int getSpecies() {
			return s;
		}

		/** @return the name after LEXEMID_LOWERVALUE_, null if the level has no lower value constant */
		public String getLexemName() {
			return lexemName;
		}

		/**
		 * @return the name after GROUPING_NUMBER_ALL_, null if the level has no number "all ..."; for a species the
		 *         number is that of the species itself (animal plan C6: all humans are the species, not the humanoids)
		 */
		public String getAllName() {
			return allName;
		}

		/** @return the full class name, null if the level has no class */
		public String getClassName() {
			return className;
		}

		/** @return the name of the enum value of the class */
		public String getEnumName() {
			return enumName;
		}

		/** @return the word of the class or of the level without a class, null if none */
		public String getWord() {
			return word;
		}

		/** @return true if the level has no everyday word on purpose */
		public boolean isTechnical() {
			return technical;
		}

		public boolean hasClass() {
			return className != null && !className.isEmpty();
		}

		/** @return true if the level is not in the code yet; the generator leaves it out */
		public boolean isPlanned() {
			return planned;
		}

		/** @return the simple name of the class the level is to get, null if it gets none or has it already */
		public String getPlannedClass() {
			return plannedClass;
		}

		/**
		 * @return true if the perception (PCT) offers the number "all ..." of the level (animal plan G5: kept small on
		 *         purpose, the number of a family always)
		 */
		public boolean isPerceived() {
			return perception;
		}

		/** @return the phase that builds the class ("H" for the humanoids), null if the generator writes it */
		public String getClassWith() {
			return classWith;
		}

		/** @return the interfaces of animal_hierarchy.md that the level adds; not given to the classes yet */
		public List<String> getInterfaces() {
			return (interfaces == null) ? Collections.<String>emptyList() : Collections.unmodifiableList(interfaces);
		}

		public boolean isGroup() {
			return o == 0 && s == 0;
		}

		public boolean isOrder() {
			return o > 0 && s == 0;
		}

		public boolean isSpecies() {
			return s > 0;
		}

		/** @return the lower value of the lexem id (= the suffix of the grouping number) */
		public int getLowerValue() {
			return GroupingNumber.makeLowerValue(g, o, s);
		}

		/** @return the suffix of the grouping number "all ...": all ones below the own level, a species itself */
		public int getAllSuffix() {
			if (isSpecies()) return getLowerValue();
			if (isGroup()) return GroupingNumber.makeLowerValue(g, GroupingNumber.LOWERVALUE_ORDER_ALL, GroupingNumber.LOWERVALUE_SPECIES_ALL);
			return GroupingNumber.makeLowerValue(g, o, GroupingNumber.LOWERVALUE_SPECIES_ALL);
		}

		/** @return "2/1/0" */
		public String getPath() {
			return g + "/" + o + "/" + s;
		}

		/** @return "group", "order" or "species" */
		public String getKind() {
			return isGroup() ? "group" : (isOrder() ? "order" : "species");
		}
	}

	/** A family: mammals, birds, fish ... */
	public static final class Family {
		private String family;
		private String description;
		private int praefix;
		private int higherValue;
		private String praefixConstant;
		private String higherValueConstant;
		private String allName;
		private FileInfo sognFile;
		private FileInfo enumFile;
		private FileInfo lowerPartFile;
		private FileInfo wordFile;
		private boolean planned;
		private String className;
		private List<Level> levels;

		/** @return "Mammal": SognMammal, EnumMammal, Mapping_Mammal2... */
		public String getName() {
			return family;
		}

		/** @return "mammals", for the comments */
		public String getDescription() {
			return description;
		}

		public int getPraefix() {
			return praefix;
		}

		public int getHigherValue() {
			return higherValue;
		}

		/** @return the name of the praefix in GroupingPraefix, for the check */
		public String getPraefixConstant() {
			return praefixConstant;
		}

		/** @return the name of the higher value in GroupingPraefix */
		public String getHigherValueConstant() {
			return higherValueConstant;
		}

		/** @return the name after GROUPING_NUMBER_ALL_ of the whole family */
		public String getAllName() {
			return allName;
		}

		/** @return the grouping number of the whole family */
		public int getAllNumber() {
			return (praefix << 16) | 0xFFFF;
		}

		/** @return true if the family has classes, so an enum and mappings */
		public boolean hasClasses() {
			return enumFile != null;
		}

		public FileInfo getSognFile() {
			return sognFile;
		}

		public FileInfo getEnumFile() {
			return enumFile;
		}

		public FileInfo getLowerPartFile() {
			return lowerPartFile;
		}

		public FileInfo getWordFile() {
			return wordFile;
		}

		/** @return the levels in the code, without the planned ones */
		public List<Level> getLevels() {
			List<Level> inCode = new ArrayList<Level>();
			for (Level level : getAllLevels()) if (!level.isPlanned()) inCode.add(level);
			return Collections.unmodifiableList(inCode);
		}

		/** @return all levels, the planned ones too */
		public List<Level> getAllLevels() {
			return (levels == null) ? Collections.<Level>emptyList() : Collections.unmodifiableList(levels);
		}

		/** @return the full name of the class of the family (Mammal, Fish ...), null if none (animal plan G4) */
		public String getClassName() {
			return className;
		}

		/** @return true if the family is not in the code yet (no praefix constant, no files) */
		public boolean isPlanned() {
			return planned;
		}

		/** @return the grouping number "all ..." of a level of this family */
		public int getAllNumber(Level level) {
			return (praefix << 16) | level.getAllSuffix();
		}
	}

	private FileInfo levelWordsFile;
	private List<Family> families;

	private AnimalHierarchy() {
	}

	public FileInfo getLevelWordsFile() {
		return levelWordsFile;
	}

	/** @return the families in the code, without the planned ones */
	public List<Family> getFamilies() {
		List<Family> inCode = new ArrayList<Family>();
		for (Family family : getAllFamilies()) if (!family.isPlanned()) inCode.add(family);
		return Collections.unmodifiableList(inCode);
	}

	/** @return all families, the planned ones too */
	public List<Family> getAllFamilies() {
		return (families == null) ? Collections.<Family>emptyList() : Collections.unmodifiableList(families);
	}

	/** Reads the data from the resource. */
	public static AnimalHierarchy load() {
		try (InputStream in = AnimalHierarchy.class.getResourceAsStream(RESOURCE)) {
			if (in == null) throw new IllegalStateException("resource missing: " + RESOURCE);
			return read(new InputStreamReader(in, StandardCharsets.UTF_8));
		} catch (IOException e) {
			throw new IllegalStateException("cannot read " + RESOURCE, e);
		}
	}

	/** Reads the data from a reader (tests). */
	public static AnimalHierarchy read(Reader reader) {
		try {
			AnimalHierarchy hierarchy = new Gson().fromJson(reader, AnimalHierarchy.class);
			if (hierarchy == null) throw new IllegalStateException("no data in " + RESOURCE);
			return hierarchy;
		} catch (JsonParseException e) {
			throw new IllegalStateException("cannot parse " + RESOURCE + ": " + e.getMessage(), e);
		}
	}

	/**
	 * Checks the data: fields in range, levels below an existing level, no lower value and no name twice in a family,
	 * every species with a class, every class with a lower value constant, enum value and word, every level with a
	 * lower value constant but no class with a word or technical, technical words in capitals, other words in lower
	 * camel case. The praefix and higher value are checked against GroupingPraefix by the test.
	 *
	 * @return the problems, empty if the data are fine
	 */
	public List<String> check() {
		List<String> problems = new ArrayList<String>();
		for (Family family : getFamilies()) {
			String f = family.getName();
			if (f == null || !f.matches("[A-Z][A-Za-z]*")) problems.add("family name: " + f);
			if (family.getAllName() == null) problems.add(f + ": no allName");
			List<Integer> lowerValues = new ArrayList<Integer>();
			List<String> names = new ArrayList<String>();
			for (Level level : family.getLevels()) {
				String where = f + " " + level.getPath();
				if (level.getGroup() < 1 || level.getGroup() >= GroupingNumber.LOWERVALUE_GROUP_ALL
						|| level.getOrder() < 0 || level.getOrder() >= GroupingNumber.LOWERVALUE_ORDER_ALL
						|| level.getSpecies() < 0 || level.getSpecies() >= GroupingNumber.LOWERVALUE_SPECIES_ALL
						|| (level.getSpecies() > 0 && level.getOrder() == 0)) {
					problems.add(where + ": field out of range");
					continue;
				}
				if (lowerValues.contains(level.getLowerValue())) problems.add(where + ": twice");
				lowerValues.add(level.getLowerValue());
				if (!level.isGroup() && !containsParent(family, level)) problems.add(where + ": the level above is missing");
				for (String name : new String[] { "L:" + level.getLexemName(), "A:" + level.getAllName(), "E:" + level.getEnumName() }) {
					if (name.endsWith(":null")) continue;
					if (names.contains(name)) problems.add(where + ": name twice " + name.substring(2));
					names.add(name);
				}
				// a species has its class or is to get it (animal plan G3: numbers and words come before the classes)
				if (level.isSpecies() && !level.hasClass() && level.getPlannedClass() == null) problems.add(where + ": species without a class");
				if (level.hasClass()) {
					if (!family.hasClasses()) problems.add(where + ": class in a family without enum");
					if (level.getLexemName() == null) problems.add(where + ": class without lexemName");
					if (level.getEnumName() == null || !level.getEnumName().matches("[A-Z][A-Za-z0-9]*")) problems.add(where + ": enumName " + level.getEnumName());
					if (level.getWord() == null) problems.add(where + ": class without word");
				} else if (level.getLexemName() != null && level.getWord() == null && !level.isTechnical()) {
					problems.add(where + ": level without class has neither word nor technical");
				}
				if (level.getWord() != null) {
					String pattern = level.isTechnical() ? "[A-Z]+" : "[a-z][A-Za-z]*";
					if (!level.getWord().matches(pattern)) problems.add(where + ": word " + level.getWord());
				}
				if (level.getLexemName() == null && level.getAllName() == null && !level.hasClass()) problems.add(where + ": level without anything");
			}
		}
		return problems;
	}

	/**
	 * Checks all levels, the planned ones too (animal plan G1): fields in range, levels below an existing level, no
	 * lower value and no name twice in a family, no class name twice in all families, every species with a class
	 * (existing or planned), every level with a word, words as in check(), a planned level with a lexemName, a planned
	 * level only in a planned family or below a level of the code.
	 *
	 * @return the problems, empty if the data are fine
	 */
	public List<String> checkAll() {
		List<String> problems = new ArrayList<String>();
		List<String> classNames = new ArrayList<String>();
		for (Family family : getAllFamilies()) {
			String f = family.getName();
			if (family.getAllName() == null) problems.add(f + ": no allName");
			List<Integer> lowerValues = new ArrayList<Integer>();
			List<String> names = new ArrayList<String>();
			for (Level level : family.getAllLevels()) {
				String where = f + " " + level.getPath();
				if (level.getGroup() < 1 || level.getGroup() >= GroupingNumber.LOWERVALUE_GROUP_ALL
						|| level.getOrder() < 0 || level.getOrder() >= GroupingNumber.LOWERVALUE_ORDER_ALL
						|| level.getSpecies() < 0 || level.getSpecies() >= GroupingNumber.LOWERVALUE_SPECIES_ALL
						|| (level.getSpecies() > 0 && level.getOrder() == 0)) {
					problems.add(where + ": field out of range");
					continue;
				}
				if (lowerValues.contains(level.getLowerValue())) problems.add(where + ": twice");
				lowerValues.add(level.getLowerValue());
				if (!level.isGroup() && !containsParentAll(family, level)) problems.add(where + ": the level above is missing");
				for (String name : new String[] { "L:" + level.getLexemName(), "A:" + level.getAllName() }) {
					if (name.endsWith(":null")) continue;
					if (names.contains(name)) problems.add(where + ": name twice " + name.substring(2));
					names.add(name);
				}
				String simple = level.hasClass() ? level.getClassName().substring(level.getClassName().lastIndexOf('.') + 1)
						: level.getPlannedClass();
				if (simple != null) {
					if (!simple.matches("[A-Z][A-Za-z0-9]*")) problems.add(where + ": class name " + simple);
					if (classNames.contains(simple)) problems.add(where + ": class twice " + simple);
					classNames.add(simple);
				}
				if (level.hasClass() && level.getPlannedClass() != null) problems.add(where + ": class and planned class");
				if (level.isSpecies() && simple == null) problems.add(where + ": species without a class");
				String word = level.getWord();
				if (word == null) problems.add(where + ": no word");
				else if (!word.matches(level.isTechnical() ? "[A-Z]+" : "[a-z][A-Za-z]*")) problems.add(where + ": word " + word);
				if (level.isPlanned() && level.getLexemName() == null) problems.add(where + ": planned without lexemName");
				if (level.isPerceived() && level.getAllName() == null) problems.add(where + ": perceived without a number all");
				if (family.isPlanned() && !level.isPlanned()) problems.add(where + ": in the code, but the family is planned");
			}
		}
		return problems;
	}

	private static boolean containsParentAll(Family family, Level level) {
		for (Level other : family.getAllLevels()) {
			if (other.getGroup() != level.getGroup()) continue;
			if (level.isOrder() && other.isGroup()) return true;
			if (level.isSpecies() && other.isOrder() && other.getOrder() == level.getOrder()) return true;
		}
		return false;
	}

	private static boolean containsParent(Family family, Level level) {
		for (Level other : family.getLevels()) {
			if (other.getGroup() != level.getGroup()) continue;
			if (level.isOrder() && other.isGroup()) return true;
			if (level.isSpecies() && other.isOrder() && other.getOrder() == level.getOrder()) return true;
		}
		return false;
	}
}
