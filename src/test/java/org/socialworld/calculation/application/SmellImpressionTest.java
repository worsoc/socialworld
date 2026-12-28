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
package org.socialworld.calculation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.percipience.SmellImpression;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.knowledge.FoodPlaces;

/** What an animal has in the nose (concept food for the animals 3.3a, 2026-12-28). Without the database. */
class SmellImpressionTest {

	private static final long NOW = 1_000_000L;
	private static final double EXACT = 0.5;

	private static SmellImpression smelled(double dx, double dy, double reach, long now, double chance) {
		return SmellImpression.of(dx, dy, reach, now, chance);
	}

	private static double angle(SmellImpression impression) {
		Vector direction = impression.getDirection();
		return Math.toDegrees(Math.atan2(direction.getY(), direction.getX()));
	}

	@Test
	void theDirection_isHorizontalWithLength1_blurredByUpTo45Degrees() {
		SmellImpression exact = smelled(0, 100000, 250000, NOW, EXACT);
		assertThat(angle(exact)).isCloseTo(90, within(0.01));
		assertThat(exact.getDirection().length()).isCloseTo(1f, within(0.001f));
		assertThat(exact.getDirection().getZ()).isZero();
		assertThat(angle(smelled(0, 100000, 250000, NOW, 0))).isCloseTo(45, within(0.01));
		assertThat(angle(smelled(0, 100000, 250000, NOW, 0.9999999))).isCloseTo(135, within(0.01));
	}

	@Test
	void theStrongerCounts_untilItIsTooOld() {
		SmellImpression near = smelled(10000, 0, 250000, NOW, EXACT);
		SmellImpression far = smelled(0, 200000, 250000, NOW + 1000, EXACT);
		assertThat(SmellImpression.strongerOf(null, far, NOW)).isSameAs(far);
		assertThat(SmellImpression.strongerOf(near, null, NOW)).isSameAs(near);
		assertThat(SmellImpression.strongerOf(near, far, NOW + 1000)).isSameAs(near);
		assertThat(SmellImpression.strongerOf(far, near, NOW + 1000)).isSameAs(near);
		assertThat(SmellImpression.strongerOf(near, far, NOW + SmellImpression.LASTS_MS + 1)).as("too old").isSameAs(far);
	}

	@Test
	void beyondTheReach_orRightAtTheSource_nothingIsNoticed() {
		assertThat(smelled(30000, 0, 30000, NOW, EXACT)).isNull();
		assertThat(smelled(0, 0, 30000, NOW, EXACT)).isNull();
	}

	@Test
	void sevenOfTenSearches_followIt_asLongAsItIsNotTooOld() {
		SmellImpression impression = smelled(10000, 0, 30000, NOW, EXACT);
		assertThat(followed(impression, NOW + SmellImpression.LASTS_MS)).isEqualTo(7);
		assertThat(followed(impression, NOW + SmellImpression.LASTS_MS + 1)).isZero();
		assertThat(followed(null, NOW)).isZero();
	}

	private static long followed(SmellImpression impression, long now) {
		return IntStream.range(0, 10).filter(chance -> FoodSearch.pullOf(impression, FoodPlaces.NONE, 0, 0, now, chance, 0, 0) != null).count();
	}
}
