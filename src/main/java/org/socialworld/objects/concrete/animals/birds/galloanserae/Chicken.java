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
package org.socialworld.objects.concrete.animals.birds.galloanserae;

import org.socialworld.objects.ModifiedByDeveloper;
import org.socialworld.objects.concrete.animals.IPrey;
import org.socialworld.objects.concrete.animals.birds.Galloanserae;
import org.socialworld.objects.enums.EnumBird;

/**
 * The species 3/1/1 of the birds ("chicken").
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen"),
 * since animal plan E2.2 (2026-12-22) changed by hand: it is prey (IPrey, see predation.csv).
 */
@ModifiedByDeveloper
public class Chicken extends Galloanserae implements IPrey {

	public Chicken() {
		super();
		belongsTo = EnumBird.Chicken;
	}
}
