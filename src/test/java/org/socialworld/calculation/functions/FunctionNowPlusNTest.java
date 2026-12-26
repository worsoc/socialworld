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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.Time;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;

/**
 * Now + N (routines stage 1): the clock is read at every calculation, one function per N.
 */
class FunctionNowPlusNTest {

	@Test
	void theValueIsNowPlusN_asLonginteger() {
		long before = Time.getNowInMillis();
		Value value = FunctionNowPlusN.getInstance(1000).calculate(new ValueArrayList());
		long after = Time.getNowInMillis();

		assertThat(value.getType()).isEqualTo(Type.longinteger);
		assertThat((long) value.getObject(Type.longinteger)).isBetween(before + 1000, after + 1000);
	}

	@Test
	void theClockIsReadAtEveryCalculation() throws InterruptedException {
		FunctionNowPlusN function = FunctionNowPlusN.getInstance(10000);
		long first = (long) function.calculate(new ValueArrayList()).getObject(Type.longinteger);
		Thread.sleep(5);
		long second = (long) function.calculate(new ValueArrayList()).getObject(Type.longinteger);

		assertThat(second).isGreaterThan(first);
	}

	@Test
	void theSameN_givesTheSameFunction() {
		assertThat(FunctionNowPlusN.getInstance(1000)).isSameAs(FunctionNowPlusN.getInstance(1000));
		assertThat(FunctionNowPlusN.getInstance(1000)).isNotSameAs(FunctionNowPlusN.getInstance(10000));
	}
}
