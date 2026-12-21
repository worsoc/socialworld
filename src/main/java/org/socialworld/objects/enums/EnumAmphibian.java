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
package org.socialworld.objects.enums;

/**
 * The classes of the amphibians, each with its full class name.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public enum EnumAmphibian {

	ignore("ignore"),
	Frog("org.socialworld.objects.concrete.animals.amphibians.Frog"),
	CommonFrog("org.socialworld.objects.concrete.animals.amphibians.frog.CommonFrog"),
	TreeFrog("org.socialworld.objects.concrete.animals.amphibians.frog.TreeFrog"),
	EdibleFrog("org.socialworld.objects.concrete.animals.amphibians.frog.EdibleFrog"),
	MoorFrog("org.socialworld.objects.concrete.animals.amphibians.frog.MoorFrog"),
	PoisonDartFrog("org.socialworld.objects.concrete.animals.amphibians.frog.PoisonDartFrog"),
	Bullfrog("org.socialworld.objects.concrete.animals.amphibians.frog.Bullfrog"),
	CommonToad("org.socialworld.objects.concrete.animals.amphibians.frog.CommonToad"),
	NatterjackToad("org.socialworld.objects.concrete.animals.amphibians.frog.NatterjackToad"),
	MidwifeToad("org.socialworld.objects.concrete.animals.amphibians.frog.MidwifeToad"),
	CaneToad("org.socialworld.objects.concrete.animals.amphibians.frog.CaneToad"),
	FireBelliedToad("org.socialworld.objects.concrete.animals.amphibians.frog.FireBelliedToad"),
	Newt("org.socialworld.objects.concrete.animals.amphibians.Newt"),
	SmoothNewt("org.socialworld.objects.concrete.animals.amphibians.newt.SmoothNewt"),
	GreatCrestedNewt("org.socialworld.objects.concrete.animals.amphibians.newt.GreatCrestedNewt"),
	AlpineNewt("org.socialworld.objects.concrete.animals.amphibians.newt.AlpineNewt"),
	FireSalamander("org.socialworld.objects.concrete.animals.amphibians.newt.FireSalamander"),
	AlpineSalamander("org.socialworld.objects.concrete.animals.amphibians.newt.AlpineSalamander"),
	Axolotl("org.socialworld.objects.concrete.animals.amphibians.newt.Axolotl"),
	GiantSalamander("org.socialworld.objects.concrete.animals.amphibians.newt.GiantSalamander"),
	Caecilian("org.socialworld.objects.concrete.animals.amphibians.Caecilian"),
	RingedCaecilian("org.socialworld.objects.concrete.animals.amphibians.caecilian.RingedCaecilian");

	private String className;

	private EnumAmphibian(String className) {
		this.className = className;
	}

	/**
	 * The method returns the enum name which belongs to the parameter className
	 * 
	 * @param className
	 * @return EnumAmphibian name
	 */
	public static EnumAmphibian getName(String className) {
		for (EnumAmphibian value : EnumAmphibian.values())
			if (className != null && className.equals(value.className))
				return value;
		return ignore;
	}

	/** @return the full class name, "ignore" for ignore */
	public String getClassName() {
		return className;
	}
}
