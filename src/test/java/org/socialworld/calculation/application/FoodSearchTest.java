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

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionNothing;
import org.socialworld.actions.move.ActionMove;
import org.socialworld.attributes.Attribute;
import org.socialworld.attributes.AttributeArray;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.calculation.descriptions.State2ActionDescription;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.createObjects.DietCatalog;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.datasource.parsing.Json;
import org.socialworld.attributes.percipience.SmellImpression;
import org.socialworld.knowledge.FoodPlaces;
import org.socialworld.objects.Human;
import org.socialworld.objects.StateAnimal;
import org.socialworld.objects.WriteAccessToAnimal;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.eatable.forage.Earthworms;
import org.socialworld.objects.concrete.eatable.forage.Grain;
import org.socialworld.objects.concrete.tools.Knife;
import org.socialworld.objects.properties.DietSet;
import org.socialworld.tools.dct.State2ActionGenerator;

/**
 * A hungry animal looks for food (concept food for the animals T-3, 2026-12-28): who searches, and the whole rule of the
 * farmer (hungry from 6000) from the generator to the values of the action. Without the database.
 */
class FoodSearchTest {

	private static State2ActionDescription farmer;

	@BeforeAll
	static void theRuleOfTheFarmer() {
		farmer = new State2ActionDescription(Json.getGsonInstance(), State2ActionGenerator.fromResources().buildRule(0).toString());
		farmer.setFunctions();
	}

	private static Stork aStork() {
		DietSet diet = DietCatalog.fromFile().dietOf(Stork.class);
		return new Stork() {
			@Override
			public DietSet getDietSet() {
				return diet;
			}
		};
	}

	@Test
	void anAnimalSearches_withoutFittingFoodInTheMouth_aHumanNever() {
		assertThat(FoodSearch.searchesFood(aStork(), NoSimulationObject.getObjectNothing())).isTrue();
		assertThat(FoodSearch.searchesFood(aStork(), new Grain())).as("a stork eats no grain").isTrue();
		assertThat(FoodSearch.searchesFood(aStork(), new Earthworms())).isFalse();
		assertThat(FoodSearch.searchesFood(new Human(), NoSimulationObject.getObjectNothing())).isFalse();
		assertThat(FoodSearch.searchesFood(new Knife(), NoSimulationObject.getObjectNothing())).isFalse();
	}

	/** @return the action the rule gives */
	private static AbstractAction actionOf(int hunger, boolean searchesFood, int chance) {
		return actionOf(hunger, searchesFood, chance, null);
	}

	private static AbstractAction actionOf(int hunger, boolean searchesFood, int chance, Vector searchDirection) {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// making an action reaches the database
		int[] values = new int[Attribute.NUMBER_OF_ATTRIBUTES];
		values[Attribute.hunger.getIndex()] = hunger;
		ValueArrayList arguments = new ValueArrayList();
		arguments.add(new Value(Type.integer, Value.VALUE_BY_NAME_OBJECTID, 10001));
		arguments.add(new Value(Type.attributeArray, PropertyName.simobj_attributeArray.toString(), new AttributeArray(values)));
		arguments.add(FoodSearch.ownOf(searchesFood, chance));
		if (searchDirection != null)
			arguments.add(new Value(Type.vector, Value.VALUE_BY_NAME_SEARCH_DIRECTION, searchDirection));
		Object result = farmer.getFunction(0).calculate(arguments).getObject(Type.action);
		return result instanceof AbstractAction ? (AbstractAction) result : ActionNothing.getInstance();
	}

	private static ActionMode modeOf(AbstractAction action) {
		return action.isToBeIgnored() ? null : action.getMode();
	}

	@Test
	void hungryAndWithoutFood_theRuleGoesInADrawnDirection() {
		AbstractAction action = actionOf(9999, true, 49);
		assertThat(modeOf(action)).isEqualTo(ActionMode.walk);
		assertThat(action.getPriority()).isEqualTo(FoodSearch.PRIORITY);
		assertThat(action.getDuration()).isEqualTo(10000);
		assertThat(((ActionMove) action).getDirection().length()).isCloseTo(5f, within(0.001f));
	}

	@Test
	void withASmellInTheNose_theRuleGoesThere() {
		Vector direction = ((ActionMove) actionOf(9999, true, 49, new Vector(0, 1, 0))).getDirection();
		assertThat(direction.getX()).isCloseTo(0f, within(0.001f));
		assertThat(direction.getY()).isCloseTo(5f, within(0.001f));
	}

	@Test
	void withFood_orWithoutTheChance_orAHuman_theRuleEatsAsBefore() {
		assertThat(modeOf(actionOf(9999, false, 0))).isEqualTo(ActionMode.eat);
		assertThat(modeOf(actionOf(9999, true, 50))).isEqualTo(ActionMode.eat);
	}

	@Test
	void belowTheHungerOfTheCharacter_nobodySearches() {
		assertThat(modeOf(actionOf(5999, true, 0))).isNotEqualTo(ActionMode.walk);
		assertThat(modeOf(actionOf(6000, true, 0))).isEqualTo(ActionMode.walk);
	}

	@Test
	void theSmellComesFirst_theMemoryOnlyWithoutASmell() {
		FoodPlaces north = FoodPlaces.NONE.foundAt(0, 100_000, 1000, 0, 0);
		SmellImpression east = SmellImpression.of(10_000, 0, 30_000, 1000, 0.5);
		FoodSearch.Pull smell = FoodSearch.pullOf(east, north, 0, 0, 1000, 0, 0, 0.5);
		assertThat(smell.bySmell()).isTrue();
		assertThat(smell.direction().getX()).isCloseTo(1f, within(0.001f));
		assertThat(FoodSearch.pullOf(east, north, 0, 0, 1000, 7, 0, 0.5)).as("3 of 10 follow nothing").isNull();
		FoodSearch.Pull memory = FoodSearch.pullOf(null, north, 0, 0, 1000, 7, 0, 0.5);
		assertThat(memory.bySmell()).isFalse();
		assertThat(memory.direction().getY()).isCloseTo(1f, within(0.001f));
		assertThat(FoodSearch.pullOf(null, FoodPlaces.NONE, 0, 0, 1000, 0, 0, 0.5)).isNull();
	}

	@Test
	void whoTakesFoodWithTheMouth_remembersThePlace_noThingItDoesNotEat_noHuman() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		Stork stork = aStork();
		HiddenAnimal hidden = new WriteAccessToAnimal(stork, new StateAnimal())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.foodPlaces});
		assertThat(InventoryCalculator.rememberFood(hidden, stork, new Earthworms(), 0, 0)).isTrue();
		assertThat(InventoryCalculator.rememberFood(hidden, stork, new Grain(), 0, 0)).isFalse();
		assertThat(InventoryCalculator.rememberFood(hidden, new Human(), new Earthworms(), 0, 0)).isFalse();
	}

	@Test
	void nearestFood_isTheNearestThatTheAnimalEats() {
		Earthworms far = new Earthworms();
		Earthworms near = new Earthworms();
		Grain besideIt = new Grain();
		Map<SimulationObject, Position> places = new IdentityHashMap<>();
		places.put(far, at(20000));
		places.put(near, at(7400));
		places.put(besideIt, at(1000));

		assertThat(FoodSearch.nearestFood(aStork(), at(0), List.of(far, besideIt, near), places::get)).isSameAs(near);
		assertThat(FoodSearch.nearestFood(aStork(), at(0), List.of(besideIt), places::get)).as("a stork eats no grain").isNull();
	}

	private static Position at(int x) {
		return new Position(PropertyName.simobj_position, new Vector(x, 0, 0));
	}
}
