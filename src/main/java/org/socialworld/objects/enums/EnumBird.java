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
 * The classes of the birds, each with its full class name.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public enum EnumBird {

	ignore("ignore"),
	Palaeognathae("org.socialworld.objects.concrete.animals.birds.Palaeognathae"),
	Ostrich("org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich"),
	Strisores("org.socialworld.objects.concrete.animals.birds.Strisores"),
	Galloanserae("org.socialworld.objects.concrete.animals.birds.Galloanserae"),
	Aequorlithornithes("org.socialworld.objects.concrete.animals.birds.Aequorlithornithes"),
	Stork("org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork"),
	Raptor("org.socialworld.objects.concrete.animals.birds.Raptor"),
	Accipitriformes("org.socialworld.objects.concrete.animals.birds.raptors.Accipitriformes"),
	Strigiformes("org.socialworld.objects.concrete.animals.birds.raptors.Strigiformes"),
	Falconiformes("org.socialworld.objects.concrete.animals.birds.raptors.Falconiformes"),
	Coraciimorphae("org.socialworld.objects.concrete.animals.birds.Coraciimorphae"),
	Columbaves("org.socialworld.objects.concrete.animals.birds.Columbaves"),
	Otidimorphae("org.socialworld.objects.concrete.animals.birds.columbaves.Otidimorphae"),
	Columbimorphae("org.socialworld.objects.concrete.animals.birds.columbaves.Columbimorphae"),
	Passeriformes("org.socialworld.objects.concrete.animals.birds.Passeriformes"),
	Suboscines("org.socialworld.objects.concrete.animals.birds.passeriformes.Suboscines"),
	Oscines("org.socialworld.objects.concrete.animals.birds.passeriformes.Oscines"),
	Gruiformes("org.socialworld.objects.concrete.animals.birds.Gruiformes"),
	Psittaciformes("org.socialworld.objects.concrete.animals.birds.Psittaciformes");

	private String className;

	private EnumBird(String className) {
		this.className = className;
	}

	/**
	 * The method returns the enum name which belongs to the parameter className
	 * 
	 * @param className
	 * @return EnumBird name
	 */
	public static EnumBird getName(String className) {
		for (EnumBird value : EnumBird.values())
			if (className != null && className.equals(value.className))
				return value;
		return ignore;
	}
}
