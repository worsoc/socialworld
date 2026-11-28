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
package org.socialworld.objects;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenItem;
import org.socialworld.objects.concrete.tools.Hammer;

/**
 * Mass in grams and volume in cm3 are properties of every simulation object (mass concept D1, D3, D8, step 1,
 * 2026-11-27). They are written only with the grant mass (or all) and are 0 until the creation sets them. The classes
 * read them through the protected getters of SimulationObject (step 2).
 */
class SimulationObjectMassTest {

	private static float read(SimulationObject object, PropertyName prop) {
		ValueProperty vp = object.getProperty(AccessTokenSimulationObject.getValid(), prop);
		assertThat(vp.isValid()).as(prop.name()).isTrue();
		return (Float) vp.getObject(AccessTokenSimulationObject.getValid(), Type.floatingpoint);
	}

	@Test
	void massAndVolume_arePropertiesOfTheSimulationObject_withTheirOwnIndexes() {
		assertThat(PropertyName.simobj_mass.getType()).isEqualTo(Type.floatingpoint);
		assertThat(PropertyName.simobj_volume.getType()).isEqualTo(Type.floatingpoint);
		assertThat(PropertyName.simobj_mass.getIndex()).isEqualTo(1001026);
		assertThat(PropertyName.simobj_volume.getIndex()).isEqualTo(1001027);

		Set<Integer> indexes = new HashSet<Integer>();
		for (PropertyName name : PropertyName.values()) {
			if (name.getIndex() >= 1001000 && name.getIndex() < 1002000) {
				assertThat(indexes.add(name.getIndex())).as(name.name()).isTrue();
			}
		}
	}

	@Test
	void withTheGrantMass_massAndVolumeAreSet_andBeforeTheyAreZero() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Hammer hammer = new Hammer();
		HiddenItem hidden = new WriteAccessToItem(hammer, new StateItem())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.mass});
		assertThat(read(hammer, PropertyName.simobj_mass)).isEqualTo(0f);
		assertThat(read(hammer, PropertyName.simobj_volume)).isEqualTo(0f);

		assertThat(hidden.setMass(800f, 131.5f)).isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS);

		assertThat(read(hammer, PropertyName.simobj_mass)).isEqualTo(800f);
		assertThat(read(hammer, PropertyName.simobj_volume)).isEqualTo(131.5f);
		// the protected getters for the formulas of the subclasses (step 2)
		assertThat(hammer.getMass()).isEqualTo(800f);
		assertThat(hammer.getVolume()).isEqualTo(131.5f);
	}

	@Test
	void aPrototypeWithoutState_hasNoMassAndNoVolume() {
		Hammer prototype = new Hammer();
		assertThat(prototype.getMass()).isEqualTo(0f);
		assertThat(prototype.getVolume()).isEqualTo(0f);
	}

	@Test
	void withoutTheGrantMass_massAndVolumeStay() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Hammer hammer = new Hammer();
		HiddenItem hidden = new WriteAccessToItem(hammer, new StateItem())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.position, GrantedAccessToProperty.velocity});

		assertThat(hidden.setMass(800f, 131.5f)).isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY);

		assertThat(read(hammer, PropertyName.simobj_mass)).isEqualTo(0f);
		assertThat(read(hammer, PropertyName.simobj_volume)).isEqualTo(0f);
	}
}
