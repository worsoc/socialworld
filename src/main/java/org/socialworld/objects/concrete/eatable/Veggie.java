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
import org.socialworld.objects.properties.FoodKind;

/**
 * Vegetables and roots: a turnip, an onion.
 */
public abstract class Veggie extends Food {

	public Veggie() {
		super();
		belongsTo = EnumFood.Veggie;
	}

	/** animal plan E1 (2026-12-21) */
	@Override
	public FoodKind getFoodKind() {
		return FoodKind.roots;
	}
}
