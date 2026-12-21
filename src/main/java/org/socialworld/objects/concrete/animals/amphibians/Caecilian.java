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
package org.socialworld.objects.concrete.animals.amphibians;

import org.socialworld.objects.concrete.animals.Amphibian;
import org.socialworld.objects.enums.EnumAmphibian;

/**
 * The group 3/0/0 of the amphibians ("caecilian").
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 * To give the class code of its own, mark it @ModifiedByDeveloper: the generator leaves it alone then.
 */
public abstract class Caecilian extends Amphibian {

	public Caecilian() {
		super();
		belongsTo = EnumAmphibian.Caecilian;
	}
}
