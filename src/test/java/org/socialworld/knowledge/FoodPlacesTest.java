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
package org.socialworld.knowledge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;
import org.socialworld.calculation.geometry.Vector;

/** Where an animal once found food itself (concept food for the animals 3.3a, T-7, 2026-12-28). Without the database. */
class FoodPlacesTest {

	private static final long NOW = 1_000_000L;
	private static final double EXACT = 0.5;

	private static FoodPlaces found(FoodPlaces before, double x, double y, long now) {
		return before.foundAt(x, y, now, 0, 0);
	}

	/** how often of 1000 searches from there the memory is followed */
	private static int followed(FoodPlaces places, double x, double y, long now) {
		int count = 0;
		for (int i = 0; i < 1000; i++) if (places.directionFrom(x, y, now, i / 1000.0, EXACT) != null) count++;
		return count;
	}

	private static double angle(Vector direction) {
		return Math.toDegrees(Math.atan2(direction.getY(), direction.getX()));
	}

	@Test
	void whoNeverFoundAnything_remembersNothing() {
		assertThat(followed(FoodPlaces.NONE, 0, 0, NOW)).isZero();
		assertThat(FoodPlaces.NONE.searchedAt(0, 0, NOW).size()).isZero();
	}

	@Test
	void aFreshMemory_drawsEverySecondSearch_inABlurredDirectionOfLength1() {
		FoodPlaces places = found(FoodPlaces.NONE, 0, 100_000, NOW);
		assertThat(followed(places, 0, 0, NOW)).isEqualTo(500);
		assertThat(places.directionFrom(0, 0, NOW, 0, EXACT).length()).isCloseTo(1f, within(0.001f));
		assertThat(angle(places.directionFrom(0, 0, NOW, 0, EXACT))).isCloseTo(90, within(0.01));
		assertThat(angle(places.directionFrom(0, 0, NOW, 0, 0))).isCloseTo(45, within(0.01));
	}

	@Test
	void aNewPlace_isWrongByUpTo15m() {
		// remembered 14.9 m east of the food at (0, 0): from (-50 m, 0) still near, seen from above it lies to the right
		FoodPlaces places = FoodPlaces.NONE.foundAt(0, 0, NOW, 0, 0.99);
		assertThat(angle(places.directionFrom(0, 50_000, NOW, 0, EXACT))).isCloseTo(Math.toDegrees(Math.atan2(-50_000, 14_850)), within(0.01));
	}

	@Test
	void itFades_toTheHalfAfterADay_andIsForgottenAfterFour() {
		FoodPlaces places = found(FoodPlaces.NONE, 0, 100_000, NOW);
		assertThat(followed(places, 0, 0, NOW + FoodPlaces.HALF_LIFE_MS)).isEqualTo(250);
		assertThat(followed(places, 0, 0, NOW + 4 * FoodPlaces.HALF_LIFE_MS)).isZero();
	}

	/** goes away, searches there, comes back and searches at (0, 100 m) */
	private static FoodPlaces visitInVain(FoodPlaces places, double y) {
		return places.searchedAt(0, 80_000, NOW).searchedAt(0, y, NOW);
	}

	@Test
	void whoComesBackInVain_trustsTheMemoryHalf_oncePerVisit() {
		FoodPlaces places = found(FoodPlaces.NONE, 0, 100_000, NOW);
		assertThat(followed(places.searchedAt(0, 80_000, NOW), 0, 0, NOW)).as("20 m away").isEqualTo(500);
		FoodPlaces back = visitInVain(places, 86_000);
		assertThat(followed(back, 0, 0, NOW)).as("14 m away").isEqualTo(250);
		assertThat(followed(back.searchedAt(0, 95_000, NOW).searchedAt(0, 100_000, NOW), 0, 0, NOW)).as("the same visit").isEqualTo(250);
	}

	@Test
	void whoStillSearchesWhereItHasJustEaten_forgetsNothing() {
		FoodPlaces places = found(FoodPlaces.NONE, 0, 100_000, NOW);
		for (int i = 0; i < 10; i++) places = places.searchedAt(0, 100_000, NOW);
		assertThat(followed(places, 0, 0, NOW)).isEqualTo(500);
	}

	@Test
	void afterFourVisitsInVain_thePlaceIsForgotten() {
		FoodPlaces places = found(FoodPlaces.NONE, 0, 100_000, NOW);
		for (int i = 0; i < 3; i++) places = visitInVain(places, 100_000);
		assertThat(places.size()).isEqualTo(1);
		assertThat(visitInVain(places, 100_000).size()).as("0.0625").isZero();
	}

	@Test
	void whoIsThere_isNotDrawnThere() {
		assertThat(followed(found(FoodPlaces.NONE, 0, 10_000, NOW), 0, 0, NOW)).isZero();
	}

	@Test
	void foodNearAKnownPlace_refreshesIt() {
		FoodPlaces weak = visitInVain(found(FoodPlaces.NONE, 0, 100_000, NOW), 100_000);
		assertThat(followed(weak, 0, 0, NOW)).isEqualTo(250);
		FoodPlaces again = found(weak, 5_000, 100_000, NOW);
		assertThat(again.size()).isEqualTo(1);
		assertThat(followed(again, 0, 0, NOW)).isEqualTo(500);
		assertThat(angle(again.directionFrom(0, 0, NOW, 0, EXACT))).as("the place stays").isCloseTo(90, within(0.01));
	}

	@Test
	void atMostThreePlaces_theWeakestGoes_theStrongestDraws() {
		FoodPlaces places = found(FoodPlaces.NONE, 100_000, 0, NOW);
		places = found(places, 0, 100_000, NOW + 1000);
		places = found(places, -100_000, 0, NOW + 2000);
		places = places.searchedAt(0, 0, NOW + 2000).searchedAt(0, 100_000, NOW + 2000);	// in vain in the north
		places = found(places, 0, -100_000, NOW + 3000);
		assertThat(places.size()).isEqualTo(3);
		assertThat(angle(places.directionFrom(0, 0, NOW + 3000, 0, EXACT))).as("the latest").isCloseTo(-90, within(0.01));
		assertThat(places.searchedAt(0, 100_000, NOW + 3000)).as("the north is forgotten, nobody loses strength there")
				.satisfies(after -> assertThat(followed(after, 0, 100_000, NOW + 3000)).isBetween(499, 501));
	}
}
