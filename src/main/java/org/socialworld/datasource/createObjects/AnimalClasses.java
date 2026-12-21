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

/**
 * Finds an animal class by its simple name (animal plan B1, 2026-12-21), as {@link StartEquipmentCatalog#fullClassName}
 * does for the items. The catalogs of composition, surface, mass and colours take a line for an item class or for an
 * animal class; the start equipment takes items only.
 */
public final class AnimalClasses {

	private static final String BASE = "org.socialworld.objects.concrete.animals.";

	// "" is the package animals itself (Mammal, Bird, Primate), "birds" that of the groups of birds (animal plan E2,
	// 2026-12-21: the diets name groups such as Dog); coraciimorphae and galloanserae are empty since phase D
	private static final String[] PACKAGES = {
		"", "mammals", "birds",
		"birds.aequorlithornithes", "birds.columbaves", "birds.palaeognathae", "birds.passeriformes", "birds.raptors"
	};

	private AnimalClasses() {
	}

	/**
	 * @param simpleName the simple name of the class, e.g. Husky
	 * @return the full name of the animal class, null if there is none of that name
	 */
	public static String fullClassName(String simpleName) {
		for (String pkg : PACKAGES) {
			String candidate = pkg.isEmpty() ? BASE + simpleName : BASE + pkg + "." + simpleName;
			try {
				Class.forName(candidate, false, AnimalClasses.class.getClassLoader());
				return candidate;
			} catch (ClassNotFoundException e) {
				// next package
			}
		}
		return null;
	}

	/** @return whether the simple name is the class of an item or of an animal, as the catalogs accept it */
	public static boolean isItemOrAnimalClass(String simpleName) {
		return StartEquipmentCatalog.fullClassName(simpleName) != null || fullClassName(simpleName) != null;
	}
}
