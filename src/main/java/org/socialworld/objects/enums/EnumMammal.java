/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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
package org.socialworld.objects.enums;

/**
 * The classes of the mammals, each with its full class name.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public enum EnumMammal {

	ignore("ignore"),
	Primate("org.socialworld.objects.concrete.animals.Primate"),
	Human("org.socialworld.objects.Human"),
	Dog("org.socialworld.objects.concrete.animals.mammals.Dog"),
	Husky("org.socialworld.objects.concrete.animals.mammals.Husky"),
	Chihuahua("org.socialworld.objects.concrete.animals.mammals.Chihuahua");

	private String className;

	private EnumMammal(String className) {
		this.className = className;
	}

	/**
	 * The method returns the enum name which belongs to the parameter className
	 * 
	 * @param className
	 * @return EnumMammal name
	 */
	public static EnumMammal getName(String className) {
		for (EnumMammal value : EnumMammal.values())
			if (className != null && className.equals(value.className))
				return value;
		return ignore;
	}
}
