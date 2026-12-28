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
package org.socialworld.calculation.functions;

import org.socialworld.calculation.FunctionBase;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;

/**
 * The direction of a search with a fixed length (tag SearchDir, concept food for the animals 3.3a, 2026-12-28).
 * Argument 0 is the direction the being is drawn to; without one the direction is drawn as by the tag RandomDir.
 * What draws the being is decided by FoodSearch, not here.
 */
public class FunctionDirectionSearch extends FunctionBase {

	private static final java.util.Map<Float, FunctionDirectionSearch> pool = new java.util.concurrent.ConcurrentHashMap<>();

	private final float length;
	private final FunctionDirectionRandom drawn;

	private FunctionDirectionSearch(float length) {
		this.length = length;
		this.drawn = FunctionDirectionRandom.getInstance(length);
	}

	/** @return the one function for this length */
	public static FunctionDirectionSearch getInstance(float length) {
		return pool.computeIfAbsent(length, FunctionDirectionSearch::new);
	}

	@Override
	public Value calculate(ValueArrayList arguments) {
		Value wanted = arguments.size() > 0 ? arguments.get(0) : null;
		if (wanted != null && wanted.isValid() && wanted.getType() == Type.vector
				&& wanted.getObject(Type.vector) instanceof Vector direction && direction.length() > 0) {
			float factor = this.length / direction.length();
			return new Value(Type.vector,
					new Vector(direction.getX() * factor, direction.getY() * factor, direction.getZ() * factor));
		}
		return this.drawn.calculate(arguments);
	}
}
