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

import org.socialworld.attributes.Time;
import org.socialworld.calculation.FunctionBase;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;

/**
 * Now + N (routines stage 1, 2026-12-25): the start window of an action in a rule, "<Now+N>1000</Now+N>", means N
 * milliseconds from the moment the rule is evaluated. The function reads the clock at every calculation; the
 * arguments are not used. One instance per N, as FunctionMXplusN keeps one per parameter set.
 */
public class FunctionNowPlusN extends FunctionBase {

	private static final java.util.Map<Long, FunctionNowPlusN> pool = new java.util.concurrent.ConcurrentHashMap<>();

	private final long n;

	private FunctionNowPlusN(long n) {
		this.n = n;
	}

	/** @return the one function for this N */
	public static FunctionNowPlusN getInstance(long n) {
		return pool.computeIfAbsent(n, FunctionNowPlusN::new);
	}

	/** @return the number of different N so far */
	public static int getPoolSize() {
		return pool.size();
	}

	/** @return now (System.currentTimeMillis, the clock of the action handler) plus N, as longinteger */
	@Override
	public Value calculate(ValueArrayList arguments) {
		return new Value(Type.longinteger, Time.getNowInMillis() + this.n);
	}
}
