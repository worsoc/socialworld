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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import org.socialworld.objects.enums.EnumAnimalPart;
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.objects.enums.EnumAmphibian;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.enums.EnumFish;
import org.socialworld.objects.enums.EnumFood;
import org.socialworld.objects.enums.EnumHumanCrafted;
import org.socialworld.objects.enums.EnumInsect;
import org.socialworld.objects.enums.EnumInvertebrate;
import org.socialworld.objects.enums.EnumLiquid;
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.objects.enums.EnumMythicalCreature;
import org.socialworld.objects.enums.EnumPlantPart;
import org.socialworld.objects.enums.EnumReptile;
import org.socialworld.objects.enums.EnumSolid;
import org.socialworld.objects.grouping.GroupingNumber;

/**
 * Finds the family and the enum value of a class of simulation objects by its name (animal plan C4, 2026-12-21).
 * Until then GetEnumSimObjForClassName, GetLexemIDHigherPartFromMapping, GetLexemIDLowerPartFromMapping and
 * GetWordStringFromMapping went through the same chain of nine enums each; now they ask here and then their
 * mapping. A new family is one more value of {@link Family}.
 */
public final class SimObjRegistry {

	/**
	 * A family of classes: its enum, the entry of the base enum that gives its higher lexem value, and its mappings
	 * to the lower lexem value and to the word. The base family stands for the classes of the base enum themselves.
	 */
	public enum Family {
		BASE(EnumBaseSimObj.class, null,
				key -> GroupingNumber.LEXEMID_LOWERVALUE_IGNORE,
				key -> Mapping_Base2WordString.getInstance().get((EnumBaseSimObj) key)),
		BIRD(EnumBird.class, EnumBaseSimObj.Bird,
				key -> Mapping_Bird2LexemIDLowerPart.getInstance().get((EnumBird) key),
				key -> Mapping_Bird2WordString.getInstance().get((EnumBird) key)),
		FOOD(EnumFood.class, EnumBaseSimObj.Food,
				key -> Mapping_Food2LexemIDLowerPart.getInstance().get((EnumFood) key),
				key -> Mapping_Food2WordString.getInstance().get((EnumFood) key)),
		HUMANCRAFTED(EnumHumanCrafted.class, EnumBaseSimObj.HumanCrafted,
				key -> Mapping_HumanCrafted2LexemIDLowerPart.getInstance().get((EnumHumanCrafted) key),
				key -> Mapping_HumanCrafted2WordString.getInstance().get((EnumHumanCrafted) key)),
		LIQUID(EnumLiquid.class, EnumBaseSimObj.Liquid,
				key -> Mapping_Liquid2LexemIDLowerPart.getInstance().get((EnumLiquid) key),
				key -> Mapping_Liquid2WordString.getInstance().get((EnumLiquid) key)),
		MAMMAL(EnumMammal.class, EnumBaseSimObj.Mammal,
				key -> Mapping_Mammal2LexemIDLowerPart.getInstance().get((EnumMammal) key),
				key -> Mapping_Mammal2WordString.getInstance().get((EnumMammal) key)),
		// animal plan G4 (2026-12-21): the other six animal classes
		FISH(EnumFish.class, EnumBaseSimObj.Fish,
				key -> Mapping_Fish2LexemIDLowerPart.getInstance().get((EnumFish) key),
				key -> Mapping_Fish2WordString.getInstance().get((EnumFish) key)),
		REPTILE(EnumReptile.class, EnumBaseSimObj.Reptile,
				key -> Mapping_Reptile2LexemIDLowerPart.getInstance().get((EnumReptile) key),
				key -> Mapping_Reptile2WordString.getInstance().get((EnumReptile) key)),
		AMPHIBIAN(EnumAmphibian.class, EnumBaseSimObj.Amphibian,
				key -> Mapping_Amphibian2LexemIDLowerPart.getInstance().get((EnumAmphibian) key),
				key -> Mapping_Amphibian2WordString.getInstance().get((EnumAmphibian) key)),
		INSECT(EnumInsect.class, EnumBaseSimObj.Insect,
				key -> Mapping_Insect2LexemIDLowerPart.getInstance().get((EnumInsect) key),
				key -> Mapping_Insect2WordString.getInstance().get((EnumInsect) key)),
		INVERTEBRATE(EnumInvertebrate.class, EnumBaseSimObj.Invertebrate,
				key -> Mapping_Invertebrate2LexemIDLowerPart.getInstance().get((EnumInvertebrate) key),
				key -> Mapping_Invertebrate2WordString.getInstance().get((EnumInvertebrate) key)),
		MYTHICALCREATURE(EnumMythicalCreature.class, EnumBaseSimObj.MythicalCreature,
				key -> Mapping_MythicalCreature2LexemIDLowerPart.getInstance().get((EnumMythicalCreature) key),
				key -> Mapping_MythicalCreature2WordString.getInstance().get((EnumMythicalCreature) key)),
		SOLID(EnumSolid.class, EnumBaseSimObj.Solid,
				key -> Mapping_Solid2LexemIDLowerPart.getInstance().get((EnumSolid) key),
				key -> Mapping_Solid2WordString.getInstance().get((EnumSolid) key)),
		ANIMALPART(EnumAnimalPart.class, EnumBaseSimObj.AnimalPart,
				key -> Mapping_AnimalPart2LexemIDLowerPart.getInstance().get((EnumAnimalPart) key),
				key -> Mapping_AnimalPart2WordString.getInstance().get((EnumAnimalPart) key)),
		PLANTPART(EnumPlantPart.class, EnumBaseSimObj.PlantPart,
				key -> Mapping_PlantPart2LexemIDLowerPart.getInstance().get((EnumPlantPart) key),
				key -> Mapping_PlantPart2WordString.getInstance().get((EnumPlantPart) key));

		private final Class<? extends Enum<?>> enumClass;
		private final EnumBaseSimObj higherValueKey;
		private final Function<Object, Integer> lowerPart;
		private final Function<Object, String> word;

		Family(Class<? extends Enum<?>> enumClass, EnumBaseSimObj higherValueKey, Function<Object, Integer> lowerPart,
				Function<Object, String> word) {
			this.enumClass = enumClass;
			this.higherValueKey = higherValueKey;
			this.lowerPart = lowerPart;
			this.word = word;
		}

		/** @return the enum of the family, e.g. EnumBird */
		public Class<? extends Enum<?>> getEnumClass() {
			return enumClass;
		}

		/** @return the enum value of the class name in this family, null if it is not one of the family */
		private Object findByName(String className) {
			Object key;
			switch (this) {
			case BASE:			key = EnumBaseSimObj.getName(className); break;
			case BIRD:			key = EnumBird.getName(className); break;
			case FOOD:			key = EnumFood.getName(className); break;
			case HUMANCRAFTED:	key = EnumHumanCrafted.getName(className); break;
			case LIQUID:		key = EnumLiquid.getName(className); break;
			case MAMMAL:		key = EnumMammal.getName(className); break;
			case FISH:			key = EnumFish.getName(className); break;
			case REPTILE:			key = EnumReptile.getName(className); break;
			case AMPHIBIAN:		key = EnumAmphibian.getName(className); break;
			case INSECT:			key = EnumInsect.getName(className); break;
			case INVERTEBRATE:	key = EnumInvertebrate.getName(className); break;
			case MYTHICALCREATURE:	key = EnumMythicalCreature.getName(className); break;
			case SOLID:			key = EnumSolid.getName(className); break;
			case ANIMALPART:	key = EnumAnimalPart.getName(className); break;
			case PLANTPART:		key = EnumPlantPart.getName(className); break;
			default:			return null;
			}
			return ((Enum<?>) key).name().equals("ignore") ? null : key;
		}
	}

	/** The family and the enum value of a class. */
	public static final class Entry {
		private final Family family;
		private final Object key;

		private Entry(Family family, Object key) {
			this.family = family;
			this.key = key;
		}

		public Family getFamily() {
			return family;
		}

		/** @return the enum value of the class, e.g. EnumBird.Stork */
		public Object getKey() {
			return key;
		}

		/** @return the higher value of the lexem id, Constants.MAPPING_NO_ENTRY_FOR_KEY if the mapping has none */
		public int getLexemIdHigherPart() {
			EnumBaseSimObj baseKey = (family == Family.BASE) ? (EnumBaseSimObj) key : family.higherValueKey;
			return Mapping_Base2LexemIDHigherPart.getInstance().get(baseKey);
		}

		/** @return the lower value of the lexem id (0 for the classes of the base enum) */
		public int getLexemIdLowerPart() {
			return family.lowerPart.apply(key);
		}

		/** @return the word of the class */
		public String getWord() {
			return family.word.apply(key);
		}
	}

	private static final Entry NOT_FOUND = new Entry(null, null);
	private static final Map<String, Entry> FOUND = new ConcurrentHashMap<String, Entry>();

	private SimObjRegistry() {
	}

	/**
	 * @param className the full name of a class of simulation objects
	 * @return its family and enum value, null if no family knows the class
	 */
	public static Entry find(String className) {
		if (className == null) return null;
		Entry entry = FOUND.computeIfAbsent(className, SimObjRegistry::search);
		return (entry == NOT_FOUND) ? null : entry;
	}

	private static Entry search(String className) {
		for (Family family : Family.values()) {
			Object key = family.findByName(className);
			if (key != null) return new Entry(family, key);
		}
		return NOT_FOUND;
	}
}
