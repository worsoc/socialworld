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
package org.socialworld.objects.concrete;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Hardness;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.attributes.properties.Smell;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatAppearance;

/**
 * The surface of StateAppearance (appearance and features concept A7c, A2, build plan B2.6, 2026-12-09): the
 * private setter the simulation calls through setSomething, the features derived from the surface set, and the read
 * access by the new property names. Without the database: the state is built by its private constructor, as the
 * object nothing is. The features come from swcat_appearance: the test that reads them needs the filled table.
 */
class StateAppearanceSurfaceTest {

	private static final IAccessToken TOKEN = AccessTokenPackageConcrete.getValid();

	private static StateAppearance withoutTable() throws Exception {
		Constructor<StateAppearance> constructor = StateAppearance.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		return constructor.newInstance();
	}

	private static void setSurfaceSet(StateAppearance state, MaterialSet surface) throws Exception {
		Method setter = StateAppearance.class.getDeclaredMethod(StateAppearance.METHODNAME_SET_SURFACE_SET, MaterialSet.class);
		setter.setAccessible(true);
		setter.invoke(state, surface);
	}

	private static Object read(StateAppearance state, PropertyName name) {
		ValueProperty value = state.getProperty(TOKEN, name, name.name());
		assertThat(value.isValid()).as(name.name()).isTrue();
		return value.getObject(TOKEN, value.getType());
	}

	@Test
	void theStateAppearance_hasThePrivateSetter_thatTheSimulationCalls() {
		List<Method> found = new ArrayList<>();
		for (Method method : StateAppearance.class.getDeclaredMethods()) {
			if (method.getName().equals(StateAppearance.METHODNAME_SET_SURFACE_SET)) found.add(method);
		}
		assertThat(found).hasSize(1);
		assertThat(found.get(0).getParameterTypes()).containsExactly(MaterialSet.class);
		assertThat(Modifier.isPrivate(found.get(0).getModifiers())).isTrue();
	}

	@Test
	void theSetter_leavesTheSharedObjectNothingAlone() throws Exception {
		StateAppearance nothing = StateAppearance.getObjectNothing();
		Field field = StateAppearance.class.getDeclaredField("surfaceSet");
		field.setAccessible(true);
		Object before = field.get(nothing);
		MaterialSet iron = new MaterialSet();
		iron.add(Material.iron, 100);
		setSurfaceSet(nothing, iron);
		assertThat(field.get(nothing)).isSameAs(before);
		// without a surface there is no main value: PropPortionSet.getMain gives null for an empty set
		assertThat(read(nothing, PropertyName.stateAppearance_mainHardness)).isNull();
	}

	@Test
	void theFeatures_followTheSurfaceSet_andAreReadByTheirNames() throws Exception {
		// since 2026-12-09 the state reads the table of the appearance from swcat_appearance (catalogs in the DB, C3)
		DatabaseAssumptions.assumeTablesAreFilled(TableCatAppearance::new);
		StateAppearance state = withoutTable();
		MaterialSet linenAndWool = new MaterialSet();
		linenAndWool.add(Material.linen, 60);
		linenAndWool.add(Material.wool, 40);
		setSurfaceSet(state, linenAndWool);

		assertThat(read(state, PropertyName.stateAppearance_surfaceSet)).isInstanceOf(MaterialSet.class);
		assertThat(read(state, PropertyName.stateAppearance_mainGloss)).isInstanceOf(Gloss.class);
		assertThat(read(state, PropertyName.stateAppearance_mainHardness)).isSameAs(Hardness.soft);
		assertThat(read(state, PropertyName.stateAppearance_smellSet)).isNotNull();

		// a new surface set: the features are derived anew
		MaterialSet iron = new MaterialSet();
		iron.add(Material.iron, 100);
		setSurfaceSet(state, iron);
		assertThat(read(state, PropertyName.stateAppearance_mainHardness)).isSameAs(Hardness.hard);
		assertThat(read(state, PropertyName.stateAppearance_mainSmell)).isInstanceOf(Smell.class);
	}

	@Test
	void everyFeatureButTheBrightness_hasASetAndAMainValue() {
		// the brightness comes from the colour and follows with the colours (B3)
		for (String feature : new String[] {"Gloss", "Wetness", "Smoothness", "Hardness", "Temperature", "Sound", "Smell"}) {
			String lower = Character.toLowerCase(feature.charAt(0)) + feature.substring(1);
			assertThat(PropertyName.forString("stateAppearance_" + lower + "Set").parentState()).isSameAs(PropertyName.stateAppearance);
			assertThat(PropertyName.forString("stateAppearance_main" + feature).parentState()).isSameAs(PropertyName.stateAppearance);
		}
		assertThat(PropertyName.forString("stateAppearance_brightnessSet")).isNotSameAs(PropertyName.stateAppearance);
	}
}
