/*
* Social World
* Copyright (C) 2019  Mathias Sikos
* Written with the assistance of Claude (Anthropic), 2026
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.  
*
* or see http://www.gnu.org/licenses/gpl-2.0.html
*
*/
package org.socialworld.calculation.expressions;

import org.socialworld.calculation.Expression;
import org.socialworld.calculation.Expression_ConditionOperator;
import org.socialworld.calculation.Expression_Function;
import org.socialworld.calculation.Value;

public class Comparison extends Expression {

	private final Expression leftValue;

	public Comparison(Expression_ConditionOperator operator, Expression leftValue, Expression rightValue) {
		
		super();
		
		this.leftValue = leftValue;
		setOperation(Expression_Function.comparison);
		setOperator(operator);
		setExpression1(leftValue);
		setExpression2(rightValue);
		
		setValid();

	}
	
	public String toString() {
		String result;
	
		result = getOperation().name() + "(" + getOperatorToString() + ", " + getExpressionToString(1) + ", " + getExpressionToString(2) + ")" ;

		return result;
	}

	/**
	 * Whether the comparison is decided softly by the sigmoid: one of an attribute with a constant, and since animal
	 * plan E2.3 (2026-12-22) one of a value of the list sight (threat, preyValue, on the scale of the attributes) with
	 * a constant. The values of the event parameters stay hard.
	 */
	public static boolean isSoftComparison(Expression expr) {
		if (isAttributeComparison(expr)) return true;
		if (!(expr instanceof Comparison)) return false;
		Comparison cmp = (Comparison) expr;
		return cmp.leftValue instanceof GetValueFromValueList
				&& ((GetValueFromValueList) cmp.leftValue).readsList(Value.VALUE_BY_NAME_SIGHT)
				&& cmp.getExpression2Operation() == Expression_Function.value;
	}

	public static boolean isAttributeComparison(Expression expr) {

	    if (!(expr instanceof Comparison)) {
	        return false;
	    }

	    Comparison cmp = (Comparison) expr;

	    Expression_Function left = cmp.getExpression1Operation();
	    Expression_Function right = cmp.getExpression2Operation();

	    return left == Expression_Function.attributeValue
	        && right == Expression_Function.value;
	}
}
