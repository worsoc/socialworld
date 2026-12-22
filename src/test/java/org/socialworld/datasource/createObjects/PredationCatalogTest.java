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
package org.socialworld.datasource.createObjects;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatPredation;
import org.socialworld.objects.concrete.animals.IPredator;
import org.socialworld.objects.concrete.animals.IPrey;
import org.socialworld.objects.concrete.animals.birds.Galloanserae;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken;
import org.socialworld.objects.concrete.animals.fish.Eel;
import org.socialworld.objects.concrete.animals.mammals.Dog;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.animals.mammals.humanoid.Elf;
import org.socialworld.objects.properties.FoodKind;

/**
 * Who hunts whom (animal plan E2.2, 2026-12-22): predation.csv, read without the database.
 */
class PredationCatalogTest {

	@Test
	void theFile_hasNoProblems_andTheDogHuntsTheChicken() {
		PredationCatalog catalog = PredationCatalog.fromFile();
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.dietProblems(DietCatalog.fromFile())).isEmpty();
		assertThat(catalog.shareOf(Dog.class, Chicken.class)).isEqualTo(60);
		// a line works only for kinds marked as hunter and prey
		for (PredationCatalog.Line line : catalog.lines()) {
			assertThat(IPredator.class.isAssignableFrom(PredationCatalog.animalClass(line.hunter))).as(line.hunter).isTrue();
			assertThat(IPrey.class.isAssignableFrom(PredationCatalog.animalClass(line.prey))).as(line.prey).isTrue();
		}
	}

	@Test
	void aLine_holdsForTheClassesBelow_andOnlyInItsDirection() {
		PredationCatalog catalog = PredationCatalog.parse(Arrays.asList("Dog;Galloanserae;40"));
		assertThat(catalog.shareOf(Husky.class, Chicken.class)).isEqualTo(40);
		assertThat(catalog.shareOf(Chicken.class, Husky.class)).isZero();
		assertThat(catalog.shareOf(Husky.class, Stork.class)).isZero();
		assertThat(catalog.shareOf(null, Chicken.class)).isZero();
	}

	@Test
	void theNearestHunterClassCounts_andAmongItsLinesTheNearestPrey() {
		PredationCatalog catalog = PredationCatalog
				.parse(Arrays.asList("Dog;Galloanserae;40", "Dog;Chicken;70", "Husky;Galloanserae;20"));
		// Husky has a line of its own: the Dog lines do not count for it, not even the nearer prey Chicken
		assertThat(catalog.shareOf(Husky.class, Chicken.class)).isEqualTo(20);
		assertThat(catalog.shareOf(Dog.class, Chicken.class)).isEqualTo(70);
		assertThat(catalog.shareOf(Dog.class, Galloanserae.class)).isEqualTo(40);
	}

	@Test
	void wholeAnimalClasses_humanoids_unknownNames_andBadShares_areNamed() {
		PredationCatalog catalog = PredationCatalog.parse(Arrays.asList("# comment", "", "Mammal;Chicken;50",
				"Dog;Elf;50", "Wolfdog;Chicken;50", "Dog;Dog;50", "Dog;Chicken;0", "Dog;Chicken;x", "Dog;Chicken",
				"Dog;Stork;30", "Dog;Stork;35"));
		assertThat(catalog.getProblems()).containsExactly(
				"line 3 (Mammal;Chicken;50): hunter Mammal is a whole animal class",
				"line 4 (Dog;Elf;50): prey Elf is a humanoid",
				"line 5 (Wolfdog;Chicken;50): unknown hunter Wolfdog",
				"line 6 (Dog;Dog;50): Dog hunts itself",
				"line 7 (Dog;Chicken;0): the share must be 1 .. 100",
				"line 8 (Dog;Chicken;x): the share must be a whole number",
				"line 9 (Dog;Chicken): expected <hunter>;<prey>;<share>",
				"line 11 (Dog;Stork;35): Dog;Stork twice");
		assertThat(catalog.lines()).hasSize(1);
		assertThat(catalog.shareOf(Elf.class, Chicken.class)).isZero();
	}

	@Test
	void aHunter_mustEatItsPrey() {
		DietCatalog diet = DietCatalog.fromFile();
		// the ostrich eats no meat; the stork eats fish; the dog eats no insects and no worms, but fish
		PredationCatalog catalog = PredationCatalog
				.parse(Arrays.asList("Ostrich;Chicken;10", "Stork;Eel;30", "Dog;Locust;10", "Husky;Eel;5"));
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.dietProblems(diet)).containsExactly(
				"Ostrich;Chicken: the diet of Ostrich has none of [meat]",
				"Dog;Locust: the diet of Dog has none of [insects, worms]");
		assertThat(PredationCatalog.foodOf(Eel.class)).containsExactly(FoodKind.fish);
		assertThat(PredationCatalog.parse(Arrays.asList("Stork;Chicken;10")).dietProblems(DietCatalog.parse(
				Collections.emptyList()))).containsExactly("Stork;Chicken: Stork has no line in diet.csv");
	}

	@Test
	void theRows_goThereAndBack() {
		PredationCatalog catalog = PredationCatalog.parse(Arrays.asList("Dog;Chicken;60", "Dog;Galloanserae;30"));
		List<TableCatPredation.Row> rows = catalog.toRows();
		assertThat(rows).hasSize(2);
		PredationCatalog back = PredationCatalog.fromRows(rows);
		assertThat(back.getProblems()).isEmpty();
		assertThat(back.shareOf(Dog.class, Chicken.class)).isEqualTo(60);
		assertThat(PredationCatalog.fromRows(Collections.emptyList()).getProblems())
				.containsExactly("swcat_predation is empty");
		assertThat(PredationCatalog.fromRows(Arrays.asList(new TableCatPredation.Row("Dog", "Chicken", 101))).getProblems())
				.containsExactly("swcat_predation Dog;Chicken: share 101 out of range");
	}
}
