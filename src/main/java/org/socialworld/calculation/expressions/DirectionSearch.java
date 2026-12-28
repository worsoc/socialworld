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
import org.socialworld.calculation.Value;
import org.socialworld.calculation.functions.FunctionDirectionSearch;
import org.socialworld.datasource.pool.FunctionPool;

/**
 * The tag SearchDir of a rule (concept food for the animals 3.3a, 2026-12-28), {@code <SearchDir>5</SearchDir>}: a
 * direction of that length, towards what draws the being ({@link Value#VALUE_BY_NAME_SEARCH_DIRECTION} in the
 * arguments), else drawn as by the tag RandomDir. Without a number above 0 the expression stays invalid.
 */
public class DirectionSearch extends Expression {

	/** @param length the text between the tags, e.g. "5" */
	public DirectionSearch(String length) {
		super();

		float l;
		try {
			l = Float.parseFloat(length.trim());
		}
		catch (NumberFormatException | NullPointerException e) {
			return;
		}
		if (!(l > 0) || Float.isInfinite(l)) return;

		FunctionDirectionSearch function = FunctionDirectionSearch.getInstance(l);
		setFuncID(FunctionPool.getInstance().register(function));
		setFunction(function);

		setOperation(Expression_Function.function);

		setExpression1(new GetArgumentByName(Value.VALUE_BY_NAME_SEARCH_DIRECTION));
		setExpression2(Nothing.getInstance());
		setExpression3(Nothing.getInstance());

		setValid();
	}
}
