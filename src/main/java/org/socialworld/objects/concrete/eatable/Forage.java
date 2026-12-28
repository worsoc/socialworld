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
package org.socialworld.objects.concrete.eatable;

import org.socialworld.objects.concrete.Food;
import org.socialworld.objects.enums.EnumFood;

/**
 * What animals find outside (concept food for the animals, T-1, 2026-12-28): grubs, earthworms, grain, a tuft of
 * grass, carrion. Things without a life of their own, one piece is a mouthful. The kind of food differs, so every
 * class names its own; the humans have none of these kinds in their diet.
 */
public abstract class Forage extends Food {

	public Forage() {
		super();
		belongsTo = EnumFood.Forage;
	}
}
