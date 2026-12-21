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
package org.socialworld.datasource.createObjects;

import java.util.HashMap;
import java.util.Map;

import org.socialworld.objects.enums.EnumAmphibian;
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.enums.EnumFish;
import org.socialworld.objects.enums.EnumInsect;
import org.socialworld.objects.enums.EnumInvertebrate;
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.objects.enums.EnumMythicalCreature;
import org.socialworld.objects.enums.EnumReptile;

/**
 * Finds an animal class by its simple name (animal plan B1, 2026-12-21), as {@link StartEquipmentCatalog#fullClassName}
 * does for the items. The catalogs of composition, surface, mass and colours take a line for an item class or for an
 * animal class; the start equipment takes items only.
 */
public final class AnimalClasses {

	// the enums of the animal families hold the full class names (animal plan G4, 2026-12-21: with some 600 generated
	// classes in about 90 packages a list of packages by hand no longer works); the base enum holds Mammal, Bird ...
	private static final String ANIMALS = "org.socialworld.objects.concrete.animals.";

	private static final Map<String, String> BY_SIMPLE_NAME = collect();

	private AnimalClasses() {
	}

	private static Map<String, String> collect() {
		Map<String, String> bySimpleName = new HashMap<String, String>();
		for (EnumBaseSimObj value : EnumBaseSimObj.values()) add(bySimpleName, value.getClassName());
		for (EnumMammal value : EnumMammal.values()) add(bySimpleName, value.getClassName());
		for (EnumBird value : EnumBird.values()) add(bySimpleName, value.getClassName());
		for (EnumFish value : EnumFish.values()) add(bySimpleName, value.getClassName());
		for (EnumReptile value : EnumReptile.values()) add(bySimpleName, value.getClassName());
		for (EnumAmphibian value : EnumAmphibian.values()) add(bySimpleName, value.getClassName());
		for (EnumInsect value : EnumInsect.values()) add(bySimpleName, value.getClassName());
		for (EnumInvertebrate value : EnumInvertebrate.values()) add(bySimpleName, value.getClassName());
		for (EnumMythicalCreature value : EnumMythicalCreature.values()) add(bySimpleName, value.getClassName());
		return bySimpleName;
	}

	/** only the classes in the package of the animals: Human (objects) is not one of the catalogs' animals */
	private static void add(Map<String, String> bySimpleName, String className) {
		if (className == null || !className.startsWith(ANIMALS)) return;
		bySimpleName.put(className.substring(className.lastIndexOf('.') + 1), className);
	}

	/**
	 * @param simpleName the simple name of the class, e.g. Husky
	 * @return the full name of the animal class, null if there is none of that name
	 */
	public static String fullClassName(String simpleName) {
		return BY_SIMPLE_NAME.get(simpleName);
	}

	/** @return whether the simple name is the class of an item or of an animal, as the catalogs accept it */
	public static boolean isItemOrAnimalClass(String simpleName) {
		return StartEquipmentCatalog.fullClassName(simpleName) != null || fullClassName(simpleName) != null;
	}
}
