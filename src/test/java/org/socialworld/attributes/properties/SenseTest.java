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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.createObjects.EventSensesCatalog;
import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The senses and their features (concept appearance and features 7b.5, build plan M11 N4), without the database.
 */
class SenseTest {

	@Test
	void eachSense_showsTheFeaturesOfTheConcept() {
		assertThat(Sense.sight.getFeatures()).containsExactly(KnowledgeFact_Criterion.colour, KnowledgeFact_Criterion.gloss,
				KnowledgeFact_Criterion.brightness);
		assertThat(Sense.touch.getFeatures()).containsExactly(KnowledgeFact_Criterion.wetness,
				KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature);
		assertThat(Sense.hearing.getFeatures()).containsExactly(KnowledgeFact_Criterion.sound);
		assertThat(Sense.smell.getFeatures()).containsExactly(KnowledgeFact_Criterion.smell);
	}

	@Test
	void everyFeatureOfTheAppearance_isShownByExactlyOneSense() {
		List<KnowledgeFact_Criterion> all = new ArrayList<>();
		for (Sense sense : Sense.values()) all.addAll(sense.getFeatures());
		assertThat(all).doesNotHaveDuplicates().containsExactlyInAnyOrder(KnowledgeFact_Criterion.colour,
				KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.wetness,
				KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature,
				KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell);
	}

	@Test
	void theNamesOfTheSenses_areThoseOfTheCatalog() {
		List<String> names = new ArrayList<>();
		for (Sense sense : Sense.values()) names.add(sense.name());
		assertThat(names).isEqualTo(EventSensesCatalog.SENSES);
		for (String name : EventSensesCatalog.SENSES) assertThat(Sense.fromName(name)).isNotNull();
		assertThat(Sense.fromName("taste")).isNull();
	}

	@Test
	void theFeaturesOfSeveralSenses_areJoined_andNoSenseShowsNothing() {
		assertThat(Sense.featuresOf(Arrays.asList(Sense.hearing, Sense.smell)))
				.containsExactly(KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell);
		assertThat(Sense.featuresOf(EnumSet.noneOf(Sense.class))).isEmpty();
	}
}
