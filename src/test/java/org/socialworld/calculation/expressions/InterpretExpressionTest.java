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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Brightness;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Material;
import org.socialworld.calculation.Expression;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.descriptions.EventPerceptionDescriptionEntry;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.IAccessToken;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.KnowledgeProperty;
import org.socialworld.knowledge.MaterialInterpretation;
import org.socialworld.objects.Human;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.StateItem;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.WriteAccessToItem;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.objects.concrete.tools.Knife;

import com.google.gson.Gson;

/**
 * The interpretation in a rule of perception (concept appearance and features 7b.2, build plan M11 N9): the path to
 * the thing, its perceivable features, the images of myself, the comparison, the pair under the value name. Without
 * the database: the thing names its main values itself (the real ones come from swcat_appearance).
 */
class InterpretExpressionTest {

	private static final MaterialInterpretation.Parameters F1 = new MaterialInterpretation.Parameters(2, 0.25, 0.5, 60);
	private static final Set<KnowledgeFact_Criterion> SIGHT = EnumSet.of(KnowledgeFact_Criterion.colour,
			KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness);
	private static final String NAME = "kv_inventory_cap.material";

	/** A thing that shows palegoldenrod, matte and bright; no other feature. */
	private static Knife aCap() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Map<PropertyName, Object> shown = new EnumMap<>(PropertyName.class);
		shown.put(PropertyName.stateAppearance_mainColour, Colour.palegoldenrod);
		shown.put(PropertyName.stateAppearance_mainGloss, Gloss.matte);
		shown.put(PropertyName.stateAppearance_mainBrightness, Brightness.bright);
		Knife cap = new Knife() {
			@Override
			public ValueProperty getStateProperty(IAccessToken token, PropertyName propState, PropertyName propSub, String name) {
				Object value = shown.get(propSub);
				return (value == null) ? ValueProperty.getInvalid() : new ValueProperty(Type.enumProp, name, value);
			}
		};
		new WriteAccessToItem(cap, new StateItem());
		return cap;
	}

	private static Map<KnowledgeFact_Criterion, Integer> seen(Colour colour) {
		Map<KnowledgeFact_Criterion, Integer> features = new EnumMap<>(KnowledgeFact_Criterion.class);
		features.put(KnowledgeFact_Criterion.colour, colour.getIndex());
		features.put(KnowledgeFact_Criterion.gloss, Gloss.matte.getIndex());
		features.put(KnowledgeFact_Criterion.brightness, Brightness.bright.getIndex());
		return features;
	}

	/** The farmer of the concept: straw hat and linen shirt; or a human without images. */
	private static Human aHuman(boolean withImages) {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human human = new Human();
		HiddenHumanoid hidden = new WriteAccessToHumanoid(human, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.materialImages});
		if (withImages) {
			hidden.learnMaterial(Material.straw, seen(Colour.palegoldenrod), 1, 20);
			hidden.learnMaterial(Material.linen, seen(Colour.linen), 1, 20);
		}
		return human;
	}

	private static ValueArrayList arguments(Human myself, Knife thing) {
		ValueArrayList arguments = new ValueArrayList();
		arguments.add(new Value(Type.simulationObject, Value.VALUE_NAME_KNOWLEDGE_SOURCE_MYSELF, myself));
		arguments.add(new Value(Type.simulationObject, "thing", thing));
		return arguments;
	}

	@Test
	void theFarmer_seesTheCap_andTheExpressionGivesStraw33_underTheNameOfTheExtraction() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		InterpretExpression interpret = new InterpretExpression("GETVal(thing)", NAME, SIGHT, F1);
		assertThat(interpret.isValid()).isTrue();

		Value result = interpret.evaluate(arguments(aHuman(true), aCap()));

		assertThat(result.isValid()).isTrue();
		assertThat(result.getType()).isEqualTo(Type.valueList);
		assertThat(result.getName()).isEqualTo(NAME);
		ValueArrayList pair = (ValueArrayList) result.getObject(Type.valueList);
		assertThat(pair.getValue(KnowledgeProperty.VALUE_NAME_INTERPRETED_VALUE).getObject(Type.enumProp)).isEqualTo(Material.straw);
		assertThat(pair.getValue(KnowledgeProperty.VALUE_NAME_INTERPRETATION_CERTAINTY).getObject(Type.integer)).isEqualTo(33);
	}

	@Test
	void withoutTheSensesOfTheFeatures_withoutImages_orWithoutTheThing_nothingIsConcluded() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Set<KnowledgeFact_Criterion> touch = EnumSet.of(KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.wetness);
		assertThat(new InterpretExpression("GETVal(thing)", NAME, touch, F1).evaluate(arguments(aHuman(true), aCap())).isValid())
				.isFalse();
		assertThat(new InterpretExpression("GETVal(thing)", NAME, Collections.emptySet(), F1)
				.evaluate(arguments(aHuman(true), aCap())).isValid()).isFalse();
		assertThat(new InterpretExpression("GETVal(thing)", NAME, SIGHT, F1).evaluate(arguments(aHuman(false), aCap())).isValid())
				.isFalse();
		assertThat(new InterpretExpression("GETVal(other)", NAME, SIGHT, F1).evaluate(arguments(aHuman(true), aCap())).isValid())
				.isFalse();
	}

	@Test
	void withoutParametersOrPath_theExpressionIsNotValid() {
		assertThat(new InterpretExpression("GETVal(thing)", NAME, SIGHT, null).isValid()).isFalse();
		assertThat(new InterpretExpression("", NAME, SIGHT, F1).isValid()).isFalse();
	}

	@Test
	void anExtractionWithCategoryInterpretation_becomesAnInterpretExpressionInTheElement() {
		String json = "{\"sourceCategory\":1,\"sourcePathSteps\":[\"GETVal(myself)\"],"
				+ "\"subjectPathSteps\":[\"GETVal(event_params)\",\"GETVal(event_causer)\"],\"extractions\":["
				+ "{\"orderNr\":2,\"category\":\"property\",\"criterion\":0,\"customLabel\":\"inventory_cap.mainColour\","
				+ "\"pathSteps\":[\"GETVal(event_params)\",\"GETVal(event_causer)\",\"GETProp(inventory_cap)\",\"GETFctVal(getMainColour)\"]},"
				+ "{\"orderNr\":3,\"category\":\"interpretation\",\"criterion\":1,\"customLabel\":\"inventory_cap.material\","
				+ "\"pathSteps\":[\"GETVal(event_params)\",\"GETVal(event_causer)\",\"GETProp(inventory_cap)\"]}]}";
		EventPerceptionDescriptionEntry entry = new Gson().fromJson(json, EventPerceptionDescriptionEntry.class);

		CreateKnowledgeElementExpression element = new CreateKnowledgeElementExpression(entry, SIGHT, F1);
		assertThat(element.isValid()).isTrue();
		List<InterpretExpression> found = find(element, InterpretExpression.class);
		assertThat(found).hasSize(1);
		assertThat(found.get(0).isValid()).isTrue();
		// built without parameters (the constructor of the old way), the interpretation is not valid and gives no atom
		assertThat(find(new CreateKnowledgeElementExpression(entry), InterpretExpression.class).get(0).isValid()).isFalse();
	}

	/** All expressions of the class in the tree, through every field that holds an expression. */
	private static <T> List<T> find(Object root, Class<T> wanted) {
		List<T> found = new java.util.ArrayList<>();
		walk(root, wanted, found, Collections.newSetFromMap(new IdentityHashMap<>()));
		return found;
	}

	@SuppressWarnings("unchecked")
	private static <T> void walk(Object node, Class<T> wanted, List<T> found, Set<Object> seen) {
		if (node == null || !seen.add(node)) return;
		if (wanted.isInstance(node)) found.add((T) node);
		if (node instanceof List) {
			for (Object element : (List<?>) node) walk(element, wanted, found, seen);
			return;
		}
		if (!(node instanceof Expression)) return;
		for (Class<?> type = node.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
			for (Field field : type.getDeclaredFields()) {
				if (Modifier.isStatic(field.getModifiers())) continue;
				if (!Expression.class.isAssignableFrom(field.getType()) && !List.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					walk(field.get(node), wanted, found, seen);
				} catch (ReflectiveOperationException | RuntimeException e) {
					// a field that cannot be read is no part of the tree
				}
			}
		}
	}
}
