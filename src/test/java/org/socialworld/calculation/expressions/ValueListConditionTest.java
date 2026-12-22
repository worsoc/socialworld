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

import static org.assertj.core.api.Assertions.assertThat;

import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;
import org.socialworld.calculation.Expression;
import org.socialworld.calculation.Expression_ConditionOperator;
import org.socialworld.core.TickRandomCache;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;

/**
 * A condition on a value of a named list (animal plan E2.3, 2026-12-22): "1 sight.threat >= 3000" reads threat from
 * the list sight, "1 name >= 3000" without a point from the event's parameters as before. A comparison on sight is
 * soft like one on an attribute (sigmoid, k = 500); one on the event's parameters stays hard.
 */
public class ValueListConditionTest {

	private static ValueArrayList arguments(int threatInSight, int threatInEventParams) {
		ValueArrayList sight = new ValueArrayList();
		sight.add(new Value(Type.integer, "threat", threatInSight));
		ValueArrayList params = new ValueArrayList();
		params.add(new Value(Type.integer, "threat", threatInEventParams));
		ValueArrayList arguments = new ValueArrayList();
		arguments.add(new Value(Type.valueList, Value.VALUE_BY_NAME_EVENT_PARAMS, params));
		arguments.add(new Value(Type.valueList, "sight", sight));
		return arguments;
	}

	private static boolean holds(String condition, ValueArrayList arguments) {
		Expression expression = Branching.parseWenn(null, null, condition, false);
		assertThat(expression.isValid()).as(condition).isTrue();
		return (boolean) expression.evaluate(arguments).getObject(Type.bool);
	}

	@Test
	void withAPoint_theValueComesFromTheNamedList() {
		assertThat(holds("1 sight.threat >= 3000", arguments(6000, 0))).isTrue();
		assertThat(holds("1 sight.threat >= 3000", arguments(0, 6000))).isFalse();
	}

	@Test
	void withoutAPoint_theValueComesFromTheEventParameters_asBefore() {
		assertThat(holds("1 threat >= 3000", arguments(0, 6000))).isTrue();
		assertThat(holds("1 threat >= 3000", arguments(6000, 0))).isFalse();
	}

	@Test
	void twoListConditions_canBeJoined() {
		assertThat(holds("1 sight.threat >= 3000 & 1 threat < 100", arguments(6000, 0))).isTrue();
		assertThat(holds("1 sight.threat >= 3000 & 1 threat < 100", arguments(6000, 500))).isFalse();
	}

	private static final int OBJECTS = 20000;

	/** @return the share of objects that take the THEN branch of "value >= 5000" */
	private static double shareOfThen(String listName, int value) {
		Expression comparison = new Comparison(Expression_ConditionOperator.greaterEqual,
				new GetValueFromValueList(listName, "threat"), new Constant(new Value(Type.integer, 5000)));
		Expression branching = Branching.createBranchingSmart(comparison, new Constant(new Value(Type.integer, 1)),
				new Constant(new Value(Type.integer, 0)));
		ValueArrayList list = new ValueArrayList();
		list.add(new Value(Type.integer, "threat", value));
		TickRandomCache.getInstance().setTick(5);
		int countThen = 0;
		for (int objectID = 1; objectID <= OBJECTS; objectID++) {
			ValueArrayList arguments = new ValueArrayList();
			arguments.add(new Value(Type.integer, Value.VALUE_BY_NAME_OBJECTID, objectID));
			arguments.add(new Value(Type.valueList, listName, list));
			if ((int) branching.evaluate(arguments).getObject(Type.integer) == 1) countThen++;
		}
		return (double) countThen / OBJECTS;
	}

	@Test
	void aComparisonOnSight_isSoft_likeOneOnAnAttribute() {
		assertThat(Comparison.isSoftComparison(new Comparison(Expression_ConditionOperator.greaterEqual,
				new GetValueFromValueList(Value.VALUE_BY_NAME_SIGHT, "threat"), new Constant(new Value(Type.integer, 1)))))
				.isTrue();
		assertThat(shareOfThen(Value.VALUE_BY_NAME_SIGHT, 4500)).isCloseTo(0.269, within(0.02));
		assertThat(shareOfThen(Value.VALUE_BY_NAME_SIGHT, 5000)).isCloseTo(0.5, within(0.02));
		assertThat(shareOfThen(Value.VALUE_BY_NAME_SIGHT, 5500)).isCloseTo(0.731, within(0.02));
	}

	@Test
	void aComparisonOnTheEventParameters_staysHard() {
		assertThat(Comparison.isSoftComparison(new Comparison(Expression_ConditionOperator.greaterEqual,
				new GetValueFromValueList(Value.VALUE_BY_NAME_EVENT_PARAMS, "threat"), new Constant(new Value(Type.integer, 1)))))
				.isFalse();
		assertThat(shareOfThen(Value.VALUE_BY_NAME_EVENT_PARAMS, 4500)).isZero();
		assertThat(shareOfThen(Value.VALUE_BY_NAME_EVENT_PARAMS, 5500)).isEqualTo(1.0);
	}
}
