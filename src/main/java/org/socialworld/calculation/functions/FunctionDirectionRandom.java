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

import java.util.concurrent.ThreadLocalRandom;

import org.socialworld.calculation.FunctionBase;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;

/**
 * A horizontal direction of a fixed length, its angle drawn at every calculation (tag RandomDir, concept food for the
 * animals T-3, 2026-12-28). The arguments are not used. Not the TickRandomCache: its number is the same for the whole
 * tick of a being. One instance per length, as FunctionNowPlusN keeps one per N.
 */
public class FunctionDirectionRandom extends FunctionBase {

	private static final java.util.Map<Float, FunctionDirectionRandom> pool = new java.util.concurrent.ConcurrentHashMap<>();

	private final float length;

	private FunctionDirectionRandom(float length) {
		this.length = length;
	}

	/** @return the one function for this length */
	public static FunctionDirectionRandom getInstance(float length) {
		return pool.computeIfAbsent(length, FunctionDirectionRandom::new);
	}

	@Override
	public Value calculate(ValueArrayList arguments) {
		double angle = ThreadLocalRandom.current().nextDouble(2 * Math.PI);
		return new Value(Type.vector,
				new Vector((float) (this.length * Math.cos(angle)), (float) (this.length * Math.sin(angle)), 0));
	}
}
