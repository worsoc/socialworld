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
package org.socialworld.core;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.createObjects.DietCatalog;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.IFeeding;
import org.socialworld.objects.properties.IEatable;
import org.socialworld.datasource.createObjects.CompositionCatalog;
import org.socialworld.datasource.createObjects.MassCatalog;
import org.socialworld.datasource.createObjects.PaletteCatalog;
import org.socialworld.datasource.createObjects.SurfaceCatalog;
import org.socialworld.objects.Animal;

/**
 * The animals of a new world (animal plan B3, 2026-12-21): five of each of the four kinds; every kind is an animal
 * class and has its lines in the four catalogs, so it gets composition, surface, colours and mass at the start.
 */
public class StartAnimalsTest {

	@Test
	void fiveOfEachOfTheFiveKinds() {
		// the chicken since animal plan E2.5 (2026-12-22)
		assertThat(StartCreation.START_ANIMALS).hasSize(5);
		assertThat(StartCreation.ANIMALS_PER_KIND).isEqualTo(5);
	}

	@Test
	void everyKind_isAnAnimalClass() throws Exception {
		for (String className : StartCreation.START_ANIMALS) {
			assertThat(Animal.class.isAssignableFrom(Class.forName(className))).as(className).isTrue();
		}
	}

	@Test
	void everyKind_hasItsLinesInTheFourCatalogs() {
		CompositionCatalog composition = CompositionCatalog.fromFile();
		MassCatalog mass = MassCatalog.fromFile();
		SurfaceCatalog surface = SurfaceCatalog.fromFile();
		PaletteCatalog palette = PaletteCatalog.fromFile();
		assertThat(composition.getProblems()).isEmpty();
		assertThat(mass.getProblems()).isEmpty();
		assertThat(surface.getProblems()).isEmpty();
		assertThat(palette.getProblems()).isEmpty();
		for (String className : StartCreation.START_ANIMALS) {
			String simple = className.substring(className.lastIndexOf('.') + 1);
			assertThat(composition.get(simple)).as("composition " + simple).isNotEmpty();
			assertThat(mass.get(simple)).as("mass " + simple).isNotNull();
			assertThat(surface.get(simple)).as("surface " + simple).isNotEmpty();
			assertThat(palette.get(simple)).as("palette " + simple).isNotEmpty();
		}
	}

	// animal plan E5 (2026-12-21): each kind has its food in the mouth; the dogs and the stork eat theirs, the ostrich
	// does not eat sausage, so a run shows the diets; the chicken (E2.5) eats its bread
	@Test
	void everyKind_hasStartFood_thatShowsItsDiet() throws Exception {
		assertThat(StartCreation.START_FOOD).hasSameSizeAs(StartCreation.START_ANIMALS);
		DietCatalog diets = DietCatalog.fromFile();
		boolean[] eaten = { true, true, true, false, true };
		for (int kind = 0; kind < StartCreation.START_ANIMALS.length; kind++) {
			Object food = Class.forName(StartCreation.START_FOOD[kind]).getDeclaredConstructor().newInstance();
			assertThat(food).isInstanceOf(IEatable.class);
			Class<?> animal = Class.forName(StartCreation.START_ANIMALS[kind]);
			assertThat(IFeeding.eats(diets.dietOf(animal), (SimulationObject) food)).as(animal.getSimpleName()).isEqualTo(eaten[kind]);
		}
	}
}
