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
package org.socialworld.calculation.expressions;

import org.socialworld.calculation.Expression;
import org.socialworld.calculation.Expression_Function;
import org.socialworld.calculation.functions.FunctionDirectionRandom;
import org.socialworld.datasource.pool.FunctionPool;

/**
 * The tag RandomDir of a rule (concept food for the animals T-3, 2026-12-28), {@code <RandomDir>5</RandomDir>}: a
 * horizontal direction of that length, drawn anew at every evaluation. Without a number above 0 the expression stays
 * invalid.
 */
public class DirectionRandom extends Expression {

	/** @param length the text between the tags, e.g. "5" */
	public DirectionRandom(String length) {
		super();

		float l;
		try {
			l = Float.parseFloat(length.trim());
		}
		catch (NumberFormatException | NullPointerException e) {
			return;
		}
		if (!(l > 0) || Float.isInfinite(l)) return;

		FunctionDirectionRandom function = FunctionDirectionRandom.getInstance(l);
		setFuncID(FunctionPool.getInstance().register(function));
		setFunction(function);

		setOperation(Expression_Function.function);

		setExpression1(Nothing.getInstance());
		setExpression2(Nothing.getInstance());
		setExpression3(Nothing.getInstance());

		setValid();
	}
}
