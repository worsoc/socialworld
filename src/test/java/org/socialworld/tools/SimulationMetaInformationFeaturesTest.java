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
package org.socialworld.tools;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The meta information knows the eight features of the appearance as classes of values, like Colour and Material
 * (appearance build plan B4.4, 2026-12-14): a path of the PCT may end on them, every one gives its own criterion
 * only, and they are knowledge of a property only. Without the database.
 */
class SimulationMetaInformationFeaturesTest {

	private static final String[] FEATURES = {"Gloss", "Brightness", "Wetness", "Smoothness", "Hardness",
			"Temperature", "Sound", "Smell"};
	private static final KnowledgeFact_Criterion[] CRITERIA = {KnowledgeFact_Criterion.gloss,
			KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.wetness, KnowledgeFact_Criterion.smoothness,
			KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature, KnowledgeFact_Criterion.sound,
			KnowledgeFact_Criterion.smell};

	private final SimulationMetaInformation meta = SimulationMetaInformation.getInstance();

	@Test
	void everyFeature_givesItsOwnCriterion_andNoOther() {
		for (int i = 0; i < FEATURES.length; i++) {
			assertThat(meta.checkClassForReturnableKFCs(FEATURES[i], CRITERIA[i])).as(FEATURES[i]).isTrue();
			assertThat(meta.checkClassForReturnableKFCs(FEATURES[i], KnowledgeFact_Criterion.colour)).as(FEATURES[i]).isFalse();
		}
	}

	@Test
	void everyFeature_hasTheMethodThatEndsAPath_andIsAPropertyOnly() {
		for (String feature : FEATURES) {
			assertThat(meta.getPropMethodsMetaInfosForClass(feature)).as(feature).isNotEmpty();
			assertThat(meta.checkIsKFCPropertyOnly(feature)).as(feature).isTrue();
		}
		// as before
		assertThat(meta.checkIsKFCPropertyOnly("Colour")).isTrue();
		assertThat(meta.checkIsKFCPropertyOnly("StateAppearance")).isFalse();
	}
}
