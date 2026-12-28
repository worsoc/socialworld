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
package org.socialworld.objects.concrete.eatable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.socialworld.objects.grouping.GroupingNumber.*;
import static org.socialworld.objects.grouping.SognFood.*;
import static org.socialworld.objects.grouping.SognLiquid.*;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.objects.Item;
import org.socialworld.objects.concrete.Food;
import org.socialworld.objects.concrete.eatable.bakery.*;
import org.socialworld.objects.concrete.eatable.dairy.*;
import org.socialworld.objects.concrete.eatable.fish.*;
import org.socialworld.objects.concrete.eatable.forage.Carrion;
import org.socialworld.objects.concrete.eatable.forage.Earthworms;
import org.socialworld.objects.concrete.eatable.forage.Grain;
import org.socialworld.objects.concrete.eatable.forage.GrassTuft;
import org.socialworld.objects.concrete.eatable.forage.Grubs;
import org.socialworld.objects.concrete.eatable.fruits.*;
import org.socialworld.objects.concrete.eatable.liquids.*;
import org.socialworld.objects.concrete.eatable.meat.*;
import org.socialworld.objects.concrete.eatable.sweets.*;
import org.socialworld.objects.concrete.eatable.veggies.*;
import org.socialworld.objects.properties.ICountable;
import org.socialworld.objects.properties.IDrinkable;
import org.socialworld.objects.properties.IEatable;
import org.socialworld.objects.properties.IHealing;
import org.socialworld.objects.properties.IPerishable;
import org.socialworld.objects.properties.IThrowable;
import org.socialworld.objects.properties.IValuable;
import org.socialworld.objects.statics.GetLexemIDHigherPartFromMapping;
import org.socialworld.objects.statics.GetLexemIDLowerPartFromMapping;

/**
 * The 11 kinds of food and the 2 new drinks of the item hierarchy (2026-11-23),
 * and 5 kinds of berries (2026-12).
 */
class FoodAndDrinksCatalogTest {

	/** class to the lower lexem value of its group or order (grouping numbers since 2026-12) */
	private static Map<Class<? extends Item>, Integer> catalog() {
		Map<Class<? extends Item>, Integer> c = new LinkedHashMap<>();
		List.of(Berries.class, Strawberry.class, Raspberry.class, Blackberry.class, Bilberry.class, Elderberry.class)
				.forEach(k -> c.put(k, LEXEMID_LOWERVALUE_FRUIT_BERRY));
		List.of(Turnip.class, Onion.class, Root.class).forEach(k -> c.put(k, LEXEMID_LOWERVALUE_VEGGIE));
		List.of(Sausage.class, Ham.class).forEach(k -> c.put(k, LEXEMID_LOWERVALUE_MEAT));
		c.put(DriedFish.class, LEXEMID_LOWERVALUE_FISH_PRESERVED);
		List.of(Bread.class, Cake.class).forEach(k -> c.put(k, LEXEMID_LOWERVALUE_BAKERY));
		c.put(Cheese.class, LEXEMID_LOWERVALUE_DAIRY_CHEESE);
		c.put(Honey.class, LEXEMID_LOWERVALUE_SWEETS_NATURAL);
		List.of(Grubs.class, Earthworms.class, Grain.class, GrassTuft.class, Carrion.class).forEach(k -> c.put(k, LEXEMID_LOWERVALUE_FORAGE));
		List.of(Beer.class, Wine.class).forEach(k -> c.put(k, LEXEMID_LOWERVALUE_LIQUID_FERMENTED));
		return c;
	}

	private static Item create(Class<? extends Item> k) throws Exception {
		return k.getDeclaredConstructor().newInstance();
	}

	@Test
	void all23_areCreatedWithoutDatabase_foodIsEatable_drinksAreDrinkable() throws Exception {
		assertThat(catalog()).hasSize(23);
		for (Class<? extends Item> k : catalog().keySet()) {
			Item item = create(k);
			if (item instanceof Liquid) {
				assertThat(item).as(k.getSimpleName()).isInstanceOf(IDrinkable.class).isNotInstanceOf(Food.class);
			} else {
				assertThat(item).as(k.getSimpleName()).isInstanceOf(Food.class).isInstanceOf(IEatable.class);
			}
		}
	}

	@Test
	void lexemLowerValue_isUniqueAndInItsGroup() {
		Set<Integer> seen = new HashSet<>();
		for (Map.Entry<Class<? extends Item>, Integer> e : catalog().entrySet()) {
			int value = GetLexemIDLowerPartFromMapping.getForClassName(e.getKey().getName());
			assertThat(isLowerValueInGroup(value, e.getValue())).as(e.getKey().getSimpleName() + " in its level " + e.getValue()).isTrue();
			assertThat(getSpeciesField(value)).as(e.getKey().getSimpleName() + " is a species").isBetween(1, LOWERVALUE_SPECIES_ALL - 1);
			// unique together with the higher part: food (45) and liquids (41) count their fields independently
			int higher = GetLexemIDHigherPartFromMapping.getForClassName(e.getKey().getName());
			assertThat(seen.add(higher * 100000 + value)).as(e.getKey().getSimpleName() + " unique").isTrue();
		}
	}

	@Test
	void foodValues_areInRange() throws Exception {
		for (Class<? extends Item> k : catalog().keySet()) {
			Item item = create(k);
			if (!(item instanceof IEatable)) continue;
			IEatable food = (IEatable) item;
			assertThat(food.getConsistence()).as(k.getSimpleName()).isBetween(0f, 100f);
			assertThat(food.getFirmness()).as(k.getSimpleName()).isBetween(0f, 100f);
		}
	}

	@Test
	void perishable_allFoodButHoney() throws Exception {
		for (Class<? extends Item> k : catalog().keySet()) {
			Item item = create(k);
			if (!(item instanceof Food)) continue;
			if (item instanceof Honey) {
				assertThat(item).isNotInstanceOf(IPerishable.class);
			} else {
				assertThat(item).as(k.getSimpleName()).isInstanceOf(IPerishable.class);
				assertThat(((IPerishable) item).getShelfLife()).as(k.getSimpleName()).isPositive();
			}
		}
		assertThat(new Bread().getShelfLife()).isLessThan(new DriedFish().getShelfLife());
	}

	@Test
	void otherAbilities_asInTheCatalogue() {
		assertThat(new Berries()).isInstanceOf(ICountable.class);
		assertThat(new Turnip()).isInstanceOf(IThrowable.class);
		assertThat(new Honey()).isInstanceOf(IHealing.class).isInstanceOf(IValuable.class);
		assertThat(new Wine()).isInstanceOf(IValuable.class);
		assertThat(new Beer()).isInstanceOf(IPerishable.class);
	}
}
