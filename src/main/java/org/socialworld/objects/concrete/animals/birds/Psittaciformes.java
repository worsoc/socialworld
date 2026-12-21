/*
 * Social World
 * Copyright (C) 2022  Mathias Sikos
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
package org.socialworld.objects.concrete.animals.birds;

import org.socialworld.objects.concrete.animals.Bird;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.ModifiedByDeveloper;

/**
 * A group of birds of its own (animal plan phase D, 2026-12-21); until then an order below
 * Coraciimorphae (6/1), now group 10, as bird_concept.md proposes.
 */
@ModifiedByDeveloper
public abstract class Psittaciformes extends Bird {

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	public Psittaciformes() {
		super();
		belongsTo = EnumBird.Psittaciformes;
	}

}
