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

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;

/** The rule tag SearchDir (concept food for the animals 3.3a, T-6a, 2026-12-28). Without the database. */
class DirectionSearchTest {

	private static Vector evaluate(Vector wanted) {
		ValueArrayList arguments = new ValueArrayList();
		arguments.add(new Value(Type.integer, Value.VALUE_BY_NAME_OBJECTID, 10004));
		if (wanted != null) arguments.add(new Value(Type.vector, Value.VALUE_BY_NAME_SEARCH_DIRECTION, wanted));
		return (Vector) new DirectionSearch("5").evaluate(arguments).getObject(Type.vector);
	}

	@Test
	void whatDrawsTheBeing_givesTheDirection_theTagTheLength() {
		Vector direction = evaluate(new Vector(0.6f, -0.8f, 0));
		assertThat(direction.getX()).isCloseTo(3f, within(0.001f));
		assertThat(direction.getY()).isCloseTo(-4f, within(0.001f));
		assertThat(direction.getZ()).isZero();
	}

	@Test
	void withoutIt_theDirectionIsDrawn_inAllQuarters() {
		Set<String> quarters = new HashSet<>();
		for (int i = 0; i < 200; i++) {
			Vector direction = evaluate(null);
			assertThat(direction.length()).isCloseTo(5f, within(0.001f));
			quarters.add((direction.getX() > 0) + "," + (direction.getY() > 0));
		}
		assertThat(quarters).hasSize(4);
		assertThat(evaluate(new Vector(0, 0, 0)).length()).as("no direction in it").isCloseTo(5f, within(0.001f));
	}

	@Test
	void noLengthAboveZero_staysInvalid() {
		for (String length : new String[] {"abc", "", "0", "-5", "NaN", null})
			assertThat(new DirectionSearch(length).isValid()).as(String.valueOf(length)).isFalse();
	}
}
