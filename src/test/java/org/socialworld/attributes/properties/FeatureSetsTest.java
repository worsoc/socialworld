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
package org.socialworld.attributes.properties;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;

/**
 * The eight sets of the features of the appearance (appearance and features concept A2, build plan B1.4,
 * 2026-12-08), made like TasteSet: the main value is the one with the largest share, the portion of a member is found
 * by its value name, and every set has its two property names in the block of the appearance.
 */
class FeatureSetsTest {

	// a value property gives its value only with a token
	private static final IAccessToken TOKEN = new IAccessToken() {
		public boolean isValid() { return true; }
		public SimulationCluster getSimulationCluster() { return SimulationCluster.attributeArray; }
	};

	/** One set with a small and a large member, the property names and the name of its enum. */
	private static final class Case {
		final Supplier<PropPortionSet> create;
		final String setsPropertyName;
		final IEnumProperty small;
		final IEnumProperty large;
		final PropertyName main;
		final PropertyName list;

		Case(Supplier<PropPortionSet> create, String setsPropertyName, IEnumProperty small, IEnumProperty large,
				PropertyName main, PropertyName list) {
			this.create = create; this.setsPropertyName = setsPropertyName; this.small = small; this.large = large;
			this.main = main; this.list = list;
		}
	}

	private static final List<Case> CASES = List.of(
		new Case(GlossSet::new, GlossSet.getSetsPropertyName(), Gloss.glossy, Gloss.matte,
			PropertyName.glossSet_mainGloss, PropertyName.glossSet_glosses),
		new Case(BrightnessSet::new, BrightnessSet.getSetsPropertyName(), Brightness.bright, Brightness.dark,
			PropertyName.brightnessSet_mainBrightness, PropertyName.brightnessSet_brightnesses),
		new Case(WetnessSet::new, WetnessSet.getSetsPropertyName(), Wetness.wet, Wetness.damp,
			PropertyName.wetnessSet_mainWetness, PropertyName.wetnessSet_wetnesses),
		new Case(SmoothnessSet::new, SmoothnessSet.getSetsPropertyName(), Smoothness.slippery, Smoothness.grippy,
			PropertyName.smoothnessSet_mainSmoothness, PropertyName.smoothnessSet_smoothnesses),
		new Case(HardnessSet::new, HardnessSet.getSetsPropertyName(), Hardness.hard, Hardness.yielding,
			PropertyName.hardnessSet_mainHardness, PropertyName.hardnessSet_hardnesses),
		new Case(TemperatureSet::new, TemperatureSet.getSetsPropertyName(), Temperature.cold, Temperature.lukewarm,
			PropertyName.temperatureSet_mainTemperature, PropertyName.temperatureSet_temperatures),
		new Case(SoundSet::new, SoundSet.getSetsPropertyName(), Sound.splashing, Sound.silent,
			PropertyName.soundSet_mainSound, PropertyName.soundSet_sounds),
		new Case(SmellSet::new, SmellSet.getSetsPropertyName(), Smell.fresh, Smell.musty,
			PropertyName.smellSet_mainSmell, PropertyName.smellSet_smells));

	private static String nameOf(IEnumProperty value) {
		return ((Enum<?>) value).name();
	}

	@Test
	void theNameOfTheSet_isTheNameOfItsEnum() {
		// the portion is looked up by this name (PropPortionSet), so it has to be the simple name of the enum
		for (Case c : CASES) {
			assertThat(c.setsPropertyName).isEqualTo(c.large.getClass().getSimpleName());
		}
	}

	@Test
	void theMainValue_isTheMemberWithTheLargestShare() {
		for (Case c : CASES) {
			PropPortionSet set = c.create.get();
			set.add(c.small, 30);
			set.add(c.large, 70);
			assertThat(set.getMain()).as(c.setsPropertyName).isSameAs(c.large);
			ValueProperty main = set.getProperty(TOKEN, c.main, "main");
			assertThat(main.isValid()).as(c.setsPropertyName).isTrue();
			assertThat(main.getObject(TOKEN, Type.enumProp)).as(c.setsPropertyName).isSameAs(c.large);
			ValueProperty list = set.getProperty(TOKEN, c.list, "list");
			assertThat(list.isValid()).as(c.setsPropertyName).isTrue();
		}
	}

	@Test
	void thePortionOfAMember_isFoundByItsValueName_andAMissingOneIsNot() {
		for (Case c : CASES) {
			PropPortionSet set = c.create.get();
			set.add(c.small, 30);
			set.add(c.large, 70);
			String prefix = "portion_" + c.setsPropertyName + "_";
			ValueProperty small = set.getProperty(TOKEN, PropertyName.event_property_numeric_value, prefix + nameOf(c.small));
			assertThat(small.isValid()).as(c.setsPropertyName).isTrue();
			assertThat(small.getObject(TOKEN, Type.integer)).as(c.setsPropertyName).isEqualTo(30);
			ValueProperty missing = set.getProperty(TOKEN, PropertyName.event_property_numeric_value, prefix + "nothing");
			assertThat(missing.isValid()).as(c.setsPropertyName).isFalse();
		}
	}

	@Test
	void theObjectNothing_isOneForEachSet() {
		List<PropPortionSet> nothings = List.of(GlossSet.getObjectNothing(), BrightnessSet.getObjectNothing(),
				WetnessSet.getObjectNothing(), SmoothnessSet.getObjectNothing(), HardnessSet.getObjectNothing(),
				TemperatureSet.getObjectNothing(), SoundSet.getObjectNothing(), SmellSet.getObjectNothing());
		for (PropPortionSet nothing : nothings) {
			assertThat(nothing.checkIsObjectNothing()).as(nothing.getClass().getSimpleName()).isTrue();
		}
		assertThat(new GlossSet().checkIsObjectNothing()).isFalse();
	}

	@Test
	void theTwoNamesOfEachSet_haveTheirOwnIndexes_inTheBlockOfTheAppearance() {
		Set<Integer> indexes = new HashSet<>();
		for (Case c : CASES) {
			for (PropertyName name : new PropertyName[] {c.list, c.main}) {
				assertThat(name.getIndex()).as(name.name()).isBetween(1105300, 1105399);
				assertThat(indexes.add(name.getIndex())).as(name.name()).isTrue();
				assertThat(PropertyName.getName(name.getIndex())).isSameAs(name);
			}
		}
		for (PropertyName name : PropertyName.values()) {
			if (name.getIndex() >= 1105300 && name.getIndex() <= 1105399) assertThat(indexes).contains(name.getIndex());
		}
	}
}
