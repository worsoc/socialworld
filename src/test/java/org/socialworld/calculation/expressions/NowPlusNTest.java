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

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.Time;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.pool.FunctionPool;

/**
 * The tag Now+N of a rule (routines stage 1): evaluated it gives now + N milliseconds, through the function as MX+N.
 */
class NowPlusNTest {

	@Test
	void evaluated_givesNowPlusN() {
		NowPlusN expression = new NowPlusN("1000");
		assertThat(expression.isValid()).isTrue();
		assertThat(expression.getFuncID()).isGreaterThanOrEqualTo(FunctionPool.FIRST_RUNTIME_FUNCTION_ID);

		long before = Time.getNowInMillis();
		Value value = expression.evaluate(new ValueArrayList());
		long after = Time.getNowInMillis();

		assertThat(value.isValid()).isTrue();
		assertThat((long) value.getObject(Type.longinteger)).isBetween(before + 1000, after + 1000);
	}

	@Test
	void noWholeNumber_staysInvalid() {
		assertThat(new NowPlusN("abc").isValid()).isFalse();
		assertThat(new NowPlusN("1.5").isValid()).isFalse();
		assertThat(new NowPlusN("").isValid()).isFalse();
	}
}
