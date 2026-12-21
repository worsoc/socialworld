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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.objects.SimulationObject;
import org.socialworld.tools.animals.AnimalHierarchy.Family;
import org.socialworld.tools.animals.AnimalHierarchy.FileInfo;
import org.socialworld.tools.animals.AnimalHierarchy.Level;

/**
 * Writes the Java files of the animal hierarchy from its data (animal plan C5, 2026-12-21): per family the class
 * Sogn... with the numbers, and for a family with classes the enum and the mappings to the lower value of the lexem id
 * and to the word; for all families together AnimalLevelWords, the words of the levels without a class. The files
 * are written whole; a change by hand is lost at the next generation, so they say "do not edit". A test compares
 * the files in the tree with what the generator makes of the data.
 */
public final class AnimalHierarchyGenerator {

	/** The line in every generated file. */
	public static final String GENERATED = "Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button \"Tier-Hierarchie erzeugen\").\n"
			+ " * Do not edit: change the data and generate again.";

	private static final String NL = "\n";

	private AnimalHierarchyGenerator() {
	}

	/**
	 * @return the texts of all generated files, by their path below src/main/java
	 */
	public static Map<String, String> generate(AnimalHierarchy hierarchy) {
		Map<String, String> files = new LinkedHashMap<String, String>();
		for (Family family : hierarchy.getFamilies()) {
			files.put("org/socialworld/objects/grouping/Sogn" + family.getName() + ".java", sogn(family));
			if (family.hasClasses()) {
				files.put("org/socialworld/objects/enums/Enum" + family.getName() + ".java", enumFile(family));
				files.put("org/socialworld/objects/statics/Mapping_" + family.getName() + "2LexemIDLowerPart.java", lowerPartMapping(family));
				files.put("org/socialworld/objects/statics/Mapping_" + family.getName() + "2WordString.java", wordMapping(family));
			}
		}
		files.put("org/socialworld/objects/statics/AnimalLevelWords.java", levelWords(hierarchy));
		// animal plan G4 (2026-12-21): the classes, except those a developer has changed by hand
		for (Family family : hierarchy.getFamilies()) {
			if (family.getClassName() != null && !isModifiedByDeveloper(family.getClassName()))
				files.put(path(family.getClassName()), familyClass(family));
			for (Level level : classes(family)) {
				if (!isModifiedByDeveloper(level.getClassName())) files.put(path(level.getClassName()), levelClass(family, level));
			}
		}
		return files;
	}

	/** @return true if the class exists and carries @ModifiedByDeveloper: then the generator leaves it alone */
	static boolean isModifiedByDeveloper(String className) {
		try {
			return SimulationObject.isModifiedByDeveloper(Class.forName(className, false, AnimalHierarchyGenerator.class.getClassLoader()));
		} catch (ClassNotFoundException e) {
			return false;
		}
	}

	private static String path(String className) {
		return className.replace('.', '/') + ".java";
	}

	/**
	 * Writes the files whose text differs into the tree.
	 *
	 * @param sourceRoot the folder src/main/java
	 * @return the paths of the files written, empty if all were up to date
	 */
	public static List<String> writeInto(Path sourceRoot, AnimalHierarchy hierarchy) throws IOException {
		List<String> written = new ArrayList<String>();
		for (Map.Entry<String, String> file : generate(hierarchy).entrySet()) {
			Path path = sourceRoot.resolve(file.getKey());
			if (Files.exists(path) && new String(Files.readAllBytes(path), StandardCharsets.UTF_8).equals(file.getValue())) continue;
			Files.createDirectories(path.getParent());
			Files.write(path, file.getValue().getBytes(StandardCharsets.UTF_8));
			written.add(file.getKey());
		}
		return written;
	}

	// ------------------------------------------------------------------ the files

	private static String sogn(Family family) {
		String cls = "Sogn" + family.getName();
		StringBuilder b = new StringBuilder(header(family.getSognFile()));
		b.append("package org.socialworld.objects.grouping;").append(NL).append(NL);
		b.append("import java.util.Arrays;").append(NL);
		b.append("import java.util.Collections;").append(NL);
		b.append("import java.util.List;").append(NL).append(NL);
		b.append("/**").append(NL);
		b.append(" * The grouping numbers of the ").append(family.getDescription()).append(" (praefix ").append(family.getPraefix())
				.append(", lexem id higher value ").append(family.getHigherValue()).append("): the grouping numbers \"all ...\" of the").append(NL);
		b.append(" * family and its levels, and the lower values of the lexem ids of the groups, orders and species. Only numbers,").append(NL);
		b.append(" * no words: the words are in objects.statics.").append(NL);
		b.append(" *").append(NL);
		b.append(" * ").append(GENERATED).append(NL);
		b.append(" */").append(NL);
		b.append("public final class ").append(cls).append(" {").append(NL).append(NL);
		b.append("\tprivate ").append(cls).append("() {").append(NL).append("\t}").append(NL).append(NL);

		List<String> allNames = new ArrayList<String>();
		List<String[]> allLines = new ArrayList<String[]>();
		allNames.add("GROUPING_NUMBER_ALL_" + family.getAllName());
		allLines.add(new String[] { "GROUPING_NUMBER_ALL_" + family.getAllName(), binary32(family.getAllNumber()),
				family.getAllNumber() + "  family" });
		List<Level> withAll = new ArrayList<Level>();
		for (Level level : family.getLevels()) if (level.getAllName() != null) withAll.add(level);
		// the groups first, then the orders, then the species, each by their numbers
		withAll.sort(Comparator.comparingInt((Level l) -> l.isGroup() ? 0 : (l.isOrder() ? 1 : 2)).thenComparingInt(Level::getGroup)
				.thenComparingInt(Level::getOrder).thenComparingInt(Level::getSpecies));
		List<String> perceivedNames = new ArrayList<String>();
		perceivedNames.add(allNames.get(0));
		for (Level level : withAll) {
			int number = family.getAllNumber(level);
			allNames.add("GROUPING_NUMBER_ALL_" + level.getAllName());
			if (level.isPerceived()) perceivedNames.add("GROUPING_NUMBER_ALL_" + level.getAllName());
			allLines.add(new String[] { "GROUPING_NUMBER_ALL_" + level.getAllName(), binary32(number),
					number + "  " + level.getKind() + " " + level.getPath() });
		}
		appendConstants(b, allLines);
		b.append(NL);
		b.append("\t/** The grouping numbers \"all ...\" of this family, in the order above. */").append(NL);
		b.append("\tpublic static final List<Integer> ALL_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(").append(NL);
		for (int i = 0; i < allNames.size(); i++) {
			b.append("\t\t\t").append(allNames.get(i)).append(i + 1 < allNames.size() ? "," : "));").append(NL);
		}
		b.append(NL);
		b.append("\t/** The grouping numbers \"all ...\" the perception (PCT) offers: the family and the levels marked for it. */").append(NL);
		b.append("\tpublic static final List<Integer> PERCEIVED_GROUPING_NUMBERS = Collections.unmodifiableList(Arrays.asList(").append(NL);
		for (int i = 0; i < perceivedNames.size(); i++) {
			b.append("\t\t\t").append(perceivedNames.get(i)).append(i + 1 < perceivedNames.size() ? "," : "));").append(NL);
		}

		List<Level> withLexem = new ArrayList<Level>();
		for (Level level : family.getLevels()) if (level.getLexemName() != null) withLexem.add(level);
		withLexem.sort(Comparator.comparingInt(Level::getGroup).thenComparingInt(Level::getOrder).thenComparingInt(Level::getSpecies));
		int group = -1;
		List<String[]> lines = new ArrayList<String[]>();
		for (Level level : withLexem) {
			if (level.getGroup() != group) {
				if (!lines.isEmpty()) appendConstants(b, lines);
				lines.clear();
				b.append(NL).append("\t// group ").append(level.getGroup()).append(NL);
				group = level.getGroup();
			}
			lines.add(new String[] { "LEXEMID_LOWERVALUE_" + level.getLexemName(), binary16(level.getLowerValue()),
					level.getLowerValue() + "  " + level.getKind() + " " + level.getPath() + (level.hasClass() ? "" : ", without a class") });
		}
		if (!lines.isEmpty()) appendConstants(b, lines);
		b.append("}").append(NL);
		return b.toString();
	}

	private static String enumFile(Family family) {
		String cls = "Enum" + family.getName();
		StringBuilder b = new StringBuilder(header(family.getEnumFile()));
		b.append("package org.socialworld.objects.enums;").append(NL).append(NL);
		b.append("/**").append(NL);
		b.append(" * The classes of the ").append(family.getDescription()).append(", each with its full class name.").append(NL);
		b.append(" *").append(NL);
		b.append(" * ").append(GENERATED).append(NL);
		b.append(" */").append(NL);
		b.append("public enum ").append(cls).append(" {").append(NL).append(NL);
		b.append("\tignore(\"ignore\")");
		for (Level level : classes(family)) {
			b.append(",").append(NL).append("\t").append(level.getEnumName()).append("(\"").append(level.getClassName()).append("\")");
		}
		b.append(";").append(NL).append(NL);
		b.append("\tprivate String className;").append(NL).append(NL);
		b.append("\tprivate ").append(cls).append("(String className) {").append(NL);
		b.append("\t\tthis.className = className;").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\t/**").append(NL);
		b.append("\t * The method returns the enum name which belongs to the parameter className").append(NL);
		b.append("\t * ").append(NL);
		b.append("\t * @param className").append(NL);
		b.append("\t * @return ").append(cls).append(" name").append(NL);
		b.append("\t */").append(NL);
		b.append("\tpublic static ").append(cls).append(" getName(String className) {").append(NL);
		b.append("\t\tfor (").append(cls).append(" value : ").append(cls).append(".values())").append(NL);
		b.append("\t\t\tif (className != null && className.equals(value.className))").append(NL);
		b.append("\t\t\t\treturn value;").append(NL);
		b.append("\t\treturn ignore;").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\t/** @return the full class name, \"ignore\" for ignore */").append(NL);
		b.append("\tpublic String getClassName() {").append(NL);
		b.append("\t\treturn className;").append(NL);
		b.append("\t}").append(NL);
		b.append("}").append(NL);
		return b.toString();
	}

	private static String lowerPartMapping(Family family) {
		String f = family.getName();
		String cls = "Mapping_" + f + "2LexemIDLowerPart";
		StringBuilder b = new StringBuilder(header(family.getLowerPartFile()));
		b.append("package org.socialworld.objects.statics;").append(NL).append(NL);
		b.append("import java.util.EnumMap;").append(NL).append(NL);
		b.append("import org.socialworld.Constants;").append(NL);
		b.append("import org.socialworld.objects.enums.Enum").append(f).append(";").append(NL);
		b.append("import org.socialworld.objects.grouping.GroupingNumber;").append(NL);
		b.append("import org.socialworld.objects.grouping.Sogn").append(f).append(";").append(NL).append(NL);
		b.append("/**").append(NL);
		b.append(" * The lower value of the lexem id of each class of the ").append(family.getDescription()).append(".").append(NL);
		b.append(" *").append(NL);
		b.append(" * ").append(GENERATED).append(NL);
		b.append(" */").append(NL);
		b.append("public class ").append(cls).append(" {").append(NL).append(NL);
		b.append("\tprivate static ").append(cls).append(" instance;").append(NL).append(NL);
		b.append("\tpublic static ").append(cls).append(" getInstance() {").append(NL);
		b.append("\t\tif (instance == null) {").append(NL);
		b.append("\t\t\tinstance = new ").append(cls).append("();").append(NL);
		b.append("\t\t}").append(NL);
		b.append("\t\treturn instance;").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\tprivate EnumMap<Enum").append(f).append(", Integer> mapping = new EnumMap<>(Enum").append(f).append(".class);").append(NL).append(NL);
		b.append("\tpublic int get(Enum").append(f).append(" key) {").append(NL);
		b.append("\t\tif (key == Enum").append(f).append(".ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;").append(NL);
		b.append("\t\tInteger value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);").append(NL);
		b.append("\t\treturn (int) value;").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\tprivate ").append(cls).append("() {").append(NL);
		for (Level level : classes(family)) {
			b.append("\t\tmapping.put(Enum").append(f).append(".").append(level.getEnumName()).append(", Sogn").append(f)
					.append(".LEXEMID_LOWERVALUE_").append(level.getLexemName()).append(");").append(NL);
		}
		b.append("\t}").append(NL);
		b.append("}").append(NL);
		return b.toString();
	}

	private static String wordMapping(Family family) {
		String f = family.getName();
		String cls = "Mapping_" + f + "2WordString";
		StringBuilder b = new StringBuilder(header(family.getWordFile()));
		b.append("package org.socialworld.objects.statics;").append(NL).append(NL);
		b.append("import java.util.EnumMap;").append(NL).append(NL);
		b.append("import org.socialworld.objects.enums.Enum").append(f).append(";").append(NL).append(NL);
		b.append("/**").append(NL);
		b.append(" * The word of each class of the ").append(family.getDescription()).append(": English everyday words, lower case,").append(NL);
		b.append(" * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,").append(NL);
		b.append(" * a word may stand for several of them.").append(NL);
		b.append(" *").append(NL);
		b.append(" * ").append(GENERATED).append(NL);
		b.append(" */").append(NL);
		b.append("public class ").append(cls).append(" {").append(NL).append(NL);
		b.append("\tprivate static ").append(cls).append(" instance;").append(NL).append(NL);
		b.append("\tpublic static ").append(cls).append(" getInstance() {").append(NL);
		b.append("\t\tif (instance == null) {").append(NL);
		b.append("\t\t\tinstance = new ").append(cls).append("();").append(NL);
		b.append("\t\t}").append(NL);
		b.append("\t\treturn instance;").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\tprivate EnumMap<Enum").append(f).append(", String> mapping = new EnumMap<>(Enum").append(f).append(".class);").append(NL).append(NL);
		b.append("\tpublic String get(Enum").append(f).append(" key) {").append(NL);
		b.append("\t\tif (key == Enum").append(f).append(".ignore) return \"\";").append(NL);
		b.append("\t\tString value = (mapping.containsKey(key) ? mapping.get(key) : \"\");").append(NL);
		b.append("\t\treturn value;").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\tprivate ").append(cls).append("() {").append(NL);
		for (Level level : classes(family)) {
			b.append("\t\tmapping.put(Enum").append(f).append(".").append(level.getEnumName()).append(", \"").append(level.getWord()).append("\");").append(NL);
		}
		b.append("\t}").append(NL);
		b.append("}").append(NL);
		return b.toString();
	}

	private static final String CLASS_NOTE = " * To give the class code of its own, mark it @ModifiedByDeveloper: the generator leaves it alone then.";

	private static String packageOf(String className) {
		return className.substring(0, className.lastIndexOf('.'));
	}

	private static String simpleName(String className) {
		return className.substring(className.lastIndexOf('.') + 1);
	}

	/** the class of a family (Fish, Reptile ...), made like Bird: the base enum, the lower value, the colours */
	private static String familyClass(Family family) {
		String f = family.getName();
		String cls = simpleName(family.getClassName());
		StringBuilder b = new StringBuilder(header(null));
		b.append("package ").append(packageOf(family.getClassName())).append(";").append(NL).append(NL);
		b.append("import org.socialworld.attributes.PropertyName;").append(NL);
		b.append("import org.socialworld.objects.Animal;").append(NL);
		b.append("import org.socialworld.objects.enums.EnumBaseSimObj;").append(NL);
		b.append("import org.socialworld.objects.enums.Enum").append(f).append(";").append(NL);
		b.append("import org.socialworld.objects.statics.Mapping_").append(f).append("2LexemIDLowerPart;").append(NL).append(NL);
		b.append("/**").append(NL);
		b.append(" * The ").append(family.getDescription()).append(" (praefix ").append(family.getPraefix()).append("): the class above their groups, orders and species.").append(NL);
		b.append(" *").append(NL);
		b.append(" * ").append(GENERATED).append(NL);
		b.append(CLASS_NOTE).append(NL);
		b.append(" */").append(NL);
		b.append("public abstract class ").append(cls).append(" extends Animal {").append(NL).append(NL);
		b.append("\tprivate static PropertyName[] usedStateAppearanceColourPropertyNames = new PropertyName[] {").append(NL);
		String[] parts = { "Head", "Breast", "Back", "Tail", "Legs", "Arms" };
		for (int i = 0; i < parts.length; i++) {
			b.append("\t\t\tPropertyName.stateAppearance_colour").append(parts[i]).append(i + 1 < parts.length ? "," : "").append(NL);
		}
		b.append("\t};").append(NL).append(NL);
		b.append("\tprotected Enum").append(f).append(" belongsTo;").append(NL).append(NL);
		b.append("\tpublic ").append(cls).append("() {").append(NL);
		b.append("\t\tsuper();").append(NL);
		b.append("\t\tsetBaseSimObjEnum(EnumBaseSimObj.").append(f).append(");").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\t@Override").append(NL);
		b.append("\tprotected final int getLexemIdLowPart() {").append(NL);
		b.append("\t\treturn Mapping_").append(f).append("2LexemIDLowerPart.getInstance().get(belongsTo);").append(NL);
		b.append("\t}").append(NL).append(NL);
		b.append("\tpublic PropertyName[] getUsedStateAppearanceColourPropertyNames() {").append(NL);
		b.append("\t\treturn usedStateAppearanceColourPropertyNames;").append(NL);
		b.append("\t}").append(NL);
		b.append("}").append(NL);
		return b.toString();
	}

	/** the class of a group, an order or a species: only its enum value; groups and orders are abstract */
	private static String levelClass(Family family, Level level) {
		String f = family.getName();
		String cls = simpleName(level.getClassName());
		String pkg = packageOf(level.getClassName());
		String parent = parentClassName(family, level);
		StringBuilder b = new StringBuilder(header(null));
		b.append("package ").append(pkg).append(";").append(NL).append(NL);
		if (!packageOf(parent).equals(pkg)) b.append("import ").append(parent).append(";").append(NL);
		b.append("import org.socialworld.objects.enums.Enum").append(f).append(";").append(NL).append(NL);
		b.append("/**").append(NL);
		b.append(" * The ").append(level.getKind()).append(" ").append(level.getPath()).append(" of the ").append(family.getDescription())
				.append(" (\"").append(level.getWord()).append("\").").append(NL);
		b.append(" *").append(NL);
		b.append(" * ").append(GENERATED).append(NL);
		b.append(CLASS_NOTE).append(NL);
		b.append(" */").append(NL);
		b.append("public ").append(level.isSpecies() ? "" : "abstract ").append("class ").append(cls).append(" extends ")
				.append(simpleName(parent)).append(" {").append(NL).append(NL);
		b.append("\tpublic ").append(cls).append("() {").append(NL);
		b.append("\t\tsuper();").append(NL);
		b.append("\t\tbelongsTo = Enum").append(f).append(".").append(level.getEnumName()).append(";").append(NL);
		b.append("\t}").append(NL);
		b.append("}").append(NL);
		return b.toString();
	}

	/** the order with a class above a species, else the group with a class, else the class of the family */
	static String parentClassName(Family family, Level level) {
		if (level.isSpecies()) {
			for (Level other : family.getLevels())
				if (other.isOrder() && other.getGroup() == level.getGroup() && other.getOrder() == level.getOrder() && other.hasClass())
					return other.getClassName();
		}
		if (!level.isGroup()) {
			for (Level other : family.getLevels())
				if (other.isGroup() && other.getGroup() == level.getGroup() && other.hasClass()) return other.getClassName();
		}
		return family.getClassName();
	}

	private static String levelWords(AnimalHierarchy hierarchy) {
		List<String> imports = new ArrayList<String>();
		List<String> words = new ArrayList<String>();
		List<String> technical = new ArrayList<String>();
		for (Family family : hierarchy.getFamilies()) {
			for (Level level : sorted(family.getLevels())) {
				// a species gets its word with its class (animal plan G3/G4): until then it is not a level word
				if (level.hasClass() || level.getLexemName() == null || level.isSpecies()) continue;
				String entry = "\t\t\t{ GroupingPraefix." + family.getHigherValueConstant() + ", Sogn" + family.getName()
						+ ".LEXEMID_LOWERVALUE_" + level.getLexemName();
				if (level.getWord() != null && !level.isTechnical()) words.add(entry + ", \"" + level.getWord() + "\" },\t// " + level.getKind() + " " + level.getPath());
				else technical.add(entry + " },\t// " + level.getKind() + " " + level.getPath());
				String imp = "import org.socialworld.objects.grouping.Sogn" + family.getName() + ";";
				if (!imports.contains(imp)) imports.add(imp);
			}
		}
		StringBuilder b = new StringBuilder(header(hierarchy.getLevelWordsFile()));
		b.append("package org.socialworld.objects.statics;").append(NL).append(NL);
		b.append("import org.socialworld.objects.grouping.GroupingPraefix;").append(NL);
		for (String imp : imports) b.append(imp).append(NL);
		b.append(NL);
		b.append("/**").append(NL);
		b.append(" * The levels of the animals (groups and orders) without a class of their own: those with a word, and those that").append(NL);
		b.append(" * are technical on purpose. GroupingLevelWords takes them in.").append(NL);
		b.append(" *").append(NL);
		b.append(" * ").append(GENERATED).append(NL);
		b.append(" */").append(NL);
		b.append("final class AnimalLevelWords {").append(NL).append(NL);
		b.append("\tprivate AnimalLevelWords() {").append(NL).append("\t}").append(NL).append(NL);
		b.append("\t/** higher value, lower value and word of each level with a word */").append(NL);
		b.append("\tstatic final Object[][] LEVELS = {").append(NL);
		for (String w : words) b.append(w).append(NL);
		b.append("\t};").append(NL).append(NL);
		b.append("\t/** higher value and lower value of each level that is technical on purpose */").append(NL);
		b.append("\tstatic final Object[][] TECHNICAL_LEVELS = {").append(NL);
		for (String t : technical) b.append(t).append(NL);
		b.append("\t};").append(NL);
		b.append("}").append(NL);
		return b.toString();
	}

	// ------------------------------------------------------------------ helpers

	/** the levels with a class, in the order of the tree */
	private static List<Level> classes(Family family) {
		List<Level> classes = new ArrayList<Level>();
		for (Level level : sorted(family.getLevels())) if (level.hasClass()) classes.add(level);
		return classes;
	}

	private static List<Level> sorted(List<Level> levels) {
		List<Level> sorted = new ArrayList<Level>(levels);
		sorted.sort(Comparator.comparingInt(Level::getGroup).thenComparingInt(Level::getOrder).thenComparingInt(Level::getSpecies));
		return sorted;
	}

	/** name, binary, comment; the names are padded to one width */
	private static void appendConstants(StringBuilder b, List<String[]> lines) {
		int width = 0;
		for (String[] line : lines) width = Math.max(width, line[0].length());
		for (String[] line : lines) {
			b.append("\tpublic static final int ").append(line[0]);
			for (int i = line[0].length(); i < width; i++) b.append(' ');
			b.append(" = ").append(line[1]).append(";\t// ").append(line[2]).append(NL);
		}
	}

	/** 0b00000010_00000001_0010_1111_11111111: praefix in two bytes, group, order, species */
	static String binary32(int value) {
		String bits = String.format("%32s", Integer.toBinaryString(value)).replace(' ', '0');
		return "0b" + bits.substring(0, 8) + "_" + bits.substring(8, 16) + "_" + bits.substring(16, 20) + "_" + bits.substring(20, 24) + "_" + bits.substring(24);
	}

	/** 0b0010_0001_00000000: group, order, species */
	static String binary16(int value) {
		String bits = String.format("%16s", Integer.toBinaryString(value)).replace(' ', '0');
		return "0b" + bits.substring(0, 4) + "_" + bits.substring(4, 8) + "_" + bits.substring(8);
	}

	private static String header(FileInfo file) {
		int year = (file == null) ? 2026 : file.getYear();
		if (file != null && "gpl2".equals(file.getLicence())) {
			return "/*" + NL
					+ "* Social World" + NL
					+ "* Copyright (C) " + year + "  Mathias Sikos" + NL
					+ "* Written with the assistance of Claude (Anthropic), 2026" + NL
					+ "*" + NL
					+ "* This program is free software; you can redistribute it and/or" + NL
					+ "* modify it under the terms of the GNU General Public License" + NL
					+ "* as published by the Free Software Foundation; either version 2" + NL
					+ "* of the License, or (at your option) any later version." + NL
					+ "*" + NL
					+ "* This program is distributed in the hope that it will be useful," + NL
					+ "* but WITHOUT ANY WARRANTY; without even the implied warranty of" + NL
					+ "* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the" + NL
					+ "* GNU General Public License for more details." + NL
					+ "*" + NL
					+ "* You should have received a copy of the GNU General Public License" + NL
					+ "* along with this program; if not, write to the Free Software" + NL
					+ "* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA." + NL
					+ "*" + NL
					+ "* or see http://www.gnu.org/licenses/gpl-2.0.html" + NL
					+ "*" + NL
					+ "*/" + NL;
		}
		return "/*" + NL
				+ " * Social World" + NL
				+ " * Copyright (C) " + year + "  Mathias Sikos" + NL
				+ " * Written with the assistance of Claude (Anthropic), 2026" + NL
				+ " *" + NL
				+ " * This program is free software: you can redistribute it and/or modify" + NL
				+ " * it under the terms of the GNU General Public License as published by" + NL
				+ " * the Free Software Foundation, either version 3 of the License, or" + NL
				+ " * (at your option) any later version." + NL
				+ " *" + NL
				+ " * This program is distributed in the hope that it will be useful," + NL
				+ " * but WITHOUT ANY WARRANTY; without even the implied warranty of" + NL
				+ " * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the" + NL
				+ " * GNU General Public License for more details." + NL
				+ " *" + NL
				+ " * You should have received a copy of the GNU General Public License" + NL
				+ " * along with this program.  If not, see <https://gnu.org>." + NL
				+ " */" + NL;
	}
}
