/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;

public class GetValueFromValueList extends Expression {

	private final String valueListName;

	public GetValueFromValueList(String valueListName, String propertyName) {
		
		this.valueListName = valueListName;
		setOperation(Expression_Function.valueFromValueList);
		setExpression1(new Constant(new Value(Type.string, valueListName)));
		setExpression2(new Constant(new Value(Type.string, propertyName)));
		
		setValid();

	}

	/** @return whether the value comes from the list of that name (animal plan E2.3, 2026-12-22) */
	public boolean readsList(String name) {
		return valueListName != null && valueListName.equals(name);
	}
}

