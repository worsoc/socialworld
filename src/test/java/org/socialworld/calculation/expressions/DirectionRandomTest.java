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
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;

/** The rule tag RandomDir (concept food for the animals T-3, 2026-12-28). Without the database. */
class DirectionRandomTest {

	@Test
	void everyEvaluation_drawsAHorizontalDirection_ofTheLength_inAllQuarters() {
		DirectionRandom expression = new DirectionRandom("5");
		assertThat(expression.isValid()).isTrue();
		Set<String> quarters = new HashSet<>();
		for (int i = 0; i < 200; i++) {
			Vector direction = (Vector) expression.evaluate(new ValueArrayList()).getObject(Type.vector);
			assertThat(direction.getZ()).isZero();
			assertThat(direction.length()).isCloseTo(5f, within(0.001f));
			quarters.add((direction.getX() > 0) + "," + (direction.getY() > 0));
		}
		assertThat(quarters).hasSize(4);
	}

	@Test
	void noLengthAboveZero_staysInvalid() {
		for (String length : new String[] {"abc", "", "0", "-5", "NaN", null})
			assertThat(new DirectionRandom(length).isValid()).as(String.valueOf(length)).isFalse();
	}
}
