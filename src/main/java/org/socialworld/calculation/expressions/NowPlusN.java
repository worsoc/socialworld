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
import org.socialworld.calculation.functions.FunctionNowPlusN;
import org.socialworld.datasource.pool.FunctionPool;

/**
 * The tag Now+N of a rule (routines stage 1, 2026-12-25), e.g. "<Now+N>1000</Now+N>" for the earliest start of an
 * action: N milliseconds from the moment the rule is evaluated. Built as MXPlusN, the calculation is in the function
 * (FunctionNowPlusN). If N is no whole number the expression stays invalid, the action then keeps its default (now).
 */
public class NowPlusN extends Expression {

	/** @param milliseconds the text between the tags, N in milliseconds, e.g. "1000" */
	public NowPlusN(String milliseconds) {
		super();

		long n;
		try {
			n = Long.parseLong(milliseconds.trim());
		}
		catch (NumberFormatException | NullPointerException e) {
			return;
		}

		FunctionNowPlusN function = FunctionNowPlusN.getInstance(n);
		setFuncID(FunctionPool.getInstance().register(function));
		setFunction(function);

		setOperation(Expression_Function.function);

		setExpression1(Nothing.getInstance());
		setExpression2(Nothing.getInstance());
		setExpression3(Nothing.getInstance());

		setValid();
	}
}
