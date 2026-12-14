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

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.tools.StringTupel;

/**
 * What StateAppearance tells the perception about itself (appearance build plan B4.2, F1, 2026-12-14): the criteria
 * colour and the eight features, and in its meta information the main value of every feature with the class of its
 * enum, so that a path of the PCT can end on it; since B4.3 animals, items and the inventory report the features
 * too. Without the database.
 */
class StateAppearanceKnowledgeTest {

	private static final String[][] FEATURES = {
		{"Gloss", "stateAppearance_mainGloss"}, {"Brightness", "stateAppearance_mainBrightness"},
		{"Wetness", "stateAppearance_mainWetness"}, {"Smoothness", "stateAppearance_mainSmoothness"},
		{"Hardness", "stateAppearance_mainHardness"}, {"Temperature", "stateAppearance_mainTemperature"},
		{"Sound", "stateAppearance_mainSound"}, {"Smell", "stateAppearance_mainSmell"}};

	@Test
	void theStateReportsTheColourAndTheEightFeatures() {
		assertThat(StateAppearance.getResultingKFCs()).contains(KnowledgeFact_Criterion.colour,
				KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.wetness,
				KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature,
				KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell);
		assertThat(StateAppearance.getResultingKFCs()).doesNotContain(KnowledgeFact_Criterion.material);
	}

	@Test
	void theMetaInformation_namesTheMainValueOfEveryFeature_withTheClassOfItsEnum() {
		List<String> entries = new ArrayList<>();
		for (StringTupel tupel : StateAppearance.getPropertiesMetaInfos()) entries.add(tupel.get(0) + " " + tupel.get(1));
		for (String[] feature : FEATURES) {
			assertThat(entries).contains(feature[0] + " " + feature[1]);
			assertThat(PropertyName.valueOf(feature[1])).isNotNull();
		}
		// the sets are not offered (F1): no entry ends on a set
		assertThat(entries).noneMatch(entry -> entry.endsWith("Set"));
	}

	@Test
	void animalsItemsAndTheInventory_reportTheFeaturesToo_soThatThePathSearchEntersThem() {
		// B4.3 (F2, 2026-12-14): the search of the PCT enters a class only if it reports the criterion
		KnowledgeFact_Criterion[] features = {KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness,
				KnowledgeFact_Criterion.wetness, KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness,
				KnowledgeFact_Criterion.temperature, KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell};
		assertThat(org.socialworld.objects.Animal.getResultingKFCs()).contains(features).contains(KnowledgeFact_Criterion.colour);
		assertThat(org.socialworld.objects.Item.getResultingKFCs()).contains(features).contains(KnowledgeFact_Criterion.material);
		assertThat(org.socialworld.objects.concrete.animals.StateInventory.getResultingKFCs()).contains(features);
	}

	@Test
	void theMainColour_staysAMethodOfTheState() {
		assertThat(StateAppearance.getPropMethodsMetaInfos()).anyMatch(tupel -> tupel.get(0).equals("Colour")
				&& tupel.get(1).equals(StateAppearance.METHODNAME_GET_MAIN_COLOR));
	}
}
