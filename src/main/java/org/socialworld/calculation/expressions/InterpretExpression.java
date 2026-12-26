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

import java.util.Set;

import org.socialworld.calculation.Expression;
import org.socialworld.calculation.Expression_Function;
import org.socialworld.calculation.PropertyUsingAs;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.functions.FunctionInterpretation;
import org.socialworld.datasource.pool.FunctionPool;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.MaterialInterpretation;

/**
 * The interpretation of the material of a thing in a rule of perception (concept appearance and features 7b.2, D1,
 * build plan M11 N9, 2026-12-15): an extraction with category "interpretation" whose path ends at the thing.
 * <p>
 * Built as MXPlusN (2026-12-26): the expression only sets up its parts, the calculation is in FunctionInterpretation.
 * Expression 1 is the path to the thing, expression 2 the percipient (myself in the arguments); the function gets
 * both and gives the pair material and certainty under the value name of the extraction, or nothing.
 */
public class InterpretExpression extends Expression {

	private static final AccessTokenExpressions4Knowledge token = AccessTokenExpressions4Knowledge.getValid();

	/**
	 * @param pathToThing the path to the thing in dot notation
	 * @param valueName   the name of the result, with the prefix of the knowledge values
	 * @param perceivable the features the senses of the event give; empty: nothing is interpreted
	 * @param parameters  the tuned numbers; null: the expression is not valid
	 */
	public InterpretExpression(String pathToThing, String valueName, Set<KnowledgeFact_Criterion> perceivable,
			MaterialInterpretation.Parameters parameters) {
		super();
		boolean hasPath = pathToThing != null && !pathToThing.isEmpty();
		Expression path = hasPath ? new GetValue(token, PropertyUsingAs.knowledgeProperty, pathToThing, valueName)
				: Nothing.getInstance();
		if (parameters == null || !hasPath || !path.isValid()) return;

		FunctionInterpretation function = new FunctionInterpretation(token, valueName, perceivable, parameters);
		setFuncID(FunctionPool.getInstance().register(function));
		setFunction(function);

		setOperation(Expression_Function.function);

		setExpression1(path);
		setExpression2(new GetArgumentByName(Value.VALUE_NAME_KNOWLEDGE_SOURCE_MYSELF));
		setExpression3(Nothing.getInstance());

		setValid();
	}
}
