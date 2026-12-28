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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatDiet;
import org.socialworld.objects.Human;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.IFeeding;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.animals.mammals.Chihuahua;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.eatable.bakery.Bread;
import org.socialworld.objects.concrete.eatable.dairy.Cheese;
import org.socialworld.objects.concrete.eatable.fish.DriedFish;
import org.socialworld.objects.concrete.eatable.fruits.Apple;
import org.socialworld.objects.concrete.eatable.forage.Carrion;
import org.socialworld.objects.concrete.eatable.forage.Earthworms;
import org.socialworld.objects.concrete.eatable.forage.Grain;
import org.socialworld.objects.concrete.eatable.forage.GrassTuft;
import org.socialworld.objects.concrete.eatable.forage.Grubs;
import org.socialworld.objects.concrete.eatable.meat.Sausage;
import org.socialworld.objects.concrete.eatable.sweets.Honey;
import org.socialworld.objects.concrete.eatable.veggies.Turnip;
import org.socialworld.objects.concrete.plantparts.Herb;
import org.socialworld.objects.enums.EnumFood;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.objects.properties.FoodKind;
import org.socialworld.objects.properties.IEatable;

/**
 * What a being eats (animal plan E1 to E4, 2026-12-21): the kind of each food, the diets of diet.csv and the rule
 * IFeeding.eats. Without the database: the diets come from the file.
 */
class DietCatalogTest {

	private final DietCatalog catalog = DietCatalog.fromFile();

	@Test
	void theFile_hasNoProblems_andALineForHumans() {
		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.get(DietCatalog.HUMAN)).isNotNull();
	}

	/** every being with IFeeding that the world creates has a diet, its own or that of a class above it */
	@Test
	void everyBeingWithIFeeding_hasADiet() {
		for (Class<?> c : Arrays.<Class<?>>asList(Human.class, Husky.class, Chihuahua.class, Stork.class, Ostrich.class)) {
			assertThat(IFeeding.class.isAssignableFrom(c)).as(c.getSimpleName()).isTrue();
			assertThat(catalog.dietOf(c)).as(c.getSimpleName()).isNotNull();
		}
		assertThat(catalog.dietOf(Husky.class)).isSameAs(catalog.get("Dog"));
	}

	/** every concrete food has a kind; processed food counts by its main part */
	@Test
	void everyFood_hasAKind() throws Exception {
		List<String> without = new ArrayList<String>();
		for (EnumFood value : EnumFood.values()) {
			if (value == EnumFood.ignore) continue;
			java.lang.reflect.Field field = EnumFood.class.getDeclaredField("className");
			field.setAccessible(true);
			Class<?> c = Class.forName((String) field.get(value));
			if (java.lang.reflect.Modifier.isAbstract(c.getModifiers())) continue;
			IEatable food = (IEatable) c.getDeclaredConstructor().newInstance();
			if (food.getFoodKind() == null) without.add(c.getSimpleName());
		}
		assertThat(without).isEmpty();
		assertThat(new Apple().getFoodKind()).isEqualTo(FoodKind.fruit);
		assertThat(new Turnip().getFoodKind()).isEqualTo(FoodKind.roots);
		assertThat(new Sausage().getFoodKind()).isEqualTo(FoodKind.meat);
		assertThat(new DriedFish().getFoodKind()).isEqualTo(FoodKind.fish);
		assertThat(new Bread().getFoodKind()).isEqualTo(FoodKind.bread);
		assertThat(new Grain().getFoodKind()).isEqualTo(FoodKind.seeds);
		assertThat(new Cheese().getFoodKind()).isEqualTo(FoodKind.milk);
		assertThat(new Honey().getFoodKind()).isEqualTo(FoodKind.nectar);
		assertThat(new Herb().getFoodKind()).isEqualTo(FoodKind.leaves);
	}

	@Test
	void theDiets_decideWhatIsEaten() {
		DietSet dog = catalog.dietOf(Husky.class);
		DietSet ostrich = catalog.dietOf(Ostrich.class);
		DietSet human = catalog.dietOf(Human.class);
		assertThat(IFeeding.eats(dog, new Sausage())).isTrue();
		assertThat(IFeeding.eats(dog, new Apple())).isFalse();
		assertThat(IFeeding.eats(ostrich, new Apple())).isTrue();
		assertThat(IFeeding.eats(ostrich, new Sausage())).isFalse();
		assertThat(IFeeding.eats(catalog.dietOf(Stork.class), new DriedFish())).isTrue();
		// what the humans have today (bread, apples, sausage, cheese, honey) they still eat
		for (SimulationObject food : Arrays.<SimulationObject>asList(new Bread(), new Apple(), new Sausage(), new Cheese(), new Honey(), new Turnip()))
			assertThat(IFeeding.eats(human, food)).as(food.getClass().getSimpleName()).isTrue();
		// without a diet every eatable thing counts, a thing that is not eatable never
		assertThat(IFeeding.eats((DietSet) null, new Sausage())).isTrue();
		assertThat(IFeeding.eats(dog, new Stork())).isFalse();
	}

	/** the forage is for the animals (2026-12-28): the humans eat bread, but nothing of it */
	@Test
	void theForage_isForAnimals_notForHumans() {
		SimulationObject[] forage = {new Grubs(), new Earthworms(), new Grain(), new GrassTuft(), new Carrion()};
		for (SimulationObject food : forage)
			assertThat(IFeeding.eats(catalog.dietOf(Human.class), food)).as(food.getClass().getSimpleName()).isFalse();
		assertThat(eatenOf(forage, Husky.class)).containsExactly("Carrion");
		assertThat(eatenOf(forage, Stork.class)).containsExactly("Grubs", "Earthworms");
		assertThat(eatenOf(forage, Ostrich.class)).containsExactly("Grubs", "Grain", "GrassTuft");
		assertThat(eatenOf(forage, Chicken.class)).containsExactly("Grubs", "Earthworms", "Grain");
		// bread is still food for those that eat grain
		assertThat(IFeeding.eats(catalog.dietOf(Ostrich.class), new Bread())).isTrue();
		assertThat(IFeeding.eats(catalog.dietOf(Chicken.class), new Bread())).isTrue();
	}

	/** every start animal finds food outside that all variants of the rule for food in sight answer to (a share of 15) */
	@Test
	void forEveryStartAnimal_somethingItLikes_grows() throws Exception {
		for (Class<?> animal : Arrays.<Class<?>>asList(Husky.class, Chihuahua.class, Stork.class, Ostrich.class, Chicken.class)) {
			List<String> liked = new ArrayList<String>();
			for (FoodGrowthCatalog.Line line : FoodGrowthCatalog.fromFile().lines()) {
				IEatable food = (IEatable) Class.forName(line.fullClassName).getDeclaredConstructor().newInstance();
				if (catalog.dietOf(animal).getShare(food.getFoodKind()) >= 15) liked.add(line.simpleName);
			}
			assertThat(liked).as(animal.getSimpleName()).isNotEmpty();
		}
	}

	private List<String> eatenOf(SimulationObject[] foods, Class<?> eater) {
		List<String> eaten = new ArrayList<String>();
		for (SimulationObject food : foods)
			if (IFeeding.eats(catalog.dietOf(eater), food)) eaten.add(food.getClass().getSimpleName());
		return eaten;
	}

	@Test
	void mistakesInTheFile_areNamed_andTheLineIsLeftOut() {
		DietCatalog wrong = DietCatalog.parse(Arrays.asList(
				"Husky;meat:60,fish:30",
				"Dog;meat:70,stones:30",
				"Snark;grass:100",
				"Stork;fish:120",
				"Ostrich;seeds:100",
				"Ostrich;grass:100",
				"Human;meat:50;fish:50"));
		assertThat(wrong.getProblems()).hasSize(6);
		assertThat(wrong.getProblems()).anyMatch(p -> p.contains("add up to 90"));
		assertThat(wrong.getProblems()).anyMatch(p -> p.contains("unknown kind of food stones"));
		assertThat(wrong.getProblems()).anyMatch(p -> p.contains("unknown class Snark"));
		assertThat(wrong.getProblems()).anyMatch(p -> p.contains("must be 1 .. 100"));
		assertThat(wrong.getProblems()).anyMatch(p -> p.contains("Ostrich twice"));
		assertThat(wrong.classNames()).containsExactly("Ostrich");
	}

	/** the rows of swcat_diet give the same diets back */
	@Test
	void theRows_giveTheSameDiets() {
		List<TableCatDiet.Row> rows = catalog.toRows();
		DietCatalog back = DietCatalog.fromRows(rows);
		assertThat(back.getProblems()).isEmpty();
		for (String className : catalog.classNames())
			assertThat(back.get(className).toString()).as(className).isEqualTo(catalog.get(className).toString());
		assertThat(DietCatalog.fromRows(new ArrayList<TableCatDiet.Row>()).getProblems()).containsExactly("swcat_diet is empty");
		assertThat(DietCatalog.fromRows(Arrays.asList(new TableCatDiet.Row("Dog", 99, 50))).getProblems()).hasSize(1);
	}
}
