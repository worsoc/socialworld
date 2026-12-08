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
import java.util.function.Function;
import java.util.function.IntFunction;

import org.junit.jupiter.api.Test;
import org.socialworld.conversation.Lexem;
import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The eight enums of the features of the appearance (appearance and features concept A3, build plan B1.3,
 * 2026-12-08): nothing 0, then the values in the order of the concept without gaps, every name and index found
 * again, the words in a range of their own, and each enum names its criterion of the knowledge.
 */
class FeatureEnumsTest {

	/** One enum with its values in the expected order, its functions and its criterion. */
	private static final class Feature {
		final String name;
		final IEnumProperty[] values;
		final List<String> expected;
		final IntFunction<IEnumProperty> byIndex;
		final Function<String, IEnumProperty> byName;
		final int maxIndex;
		final int offset;
		final List<KnowledgeFact_Criterion> kfcs;
		final KnowledgeFact_Criterion criterion;

		Feature(String name, IEnumProperty[] values, List<String> expected, IntFunction<IEnumProperty> byIndex,
				Function<String, IEnumProperty> byName, int maxIndex, int offset, List<KnowledgeFact_Criterion> kfcs,
				KnowledgeFact_Criterion criterion) {
			this.name = name; this.values = values; this.expected = expected; this.byIndex = byIndex;
			this.byName = byName; this.maxIndex = maxIndex; this.offset = offset; this.kfcs = kfcs;
			this.criterion = criterion;
		}
	}

	private static final List<Feature> FEATURES = List.of(
		new Feature("Gloss", Gloss.values(), List.of("nothing", "matte", "satin", "glossy", "mirror"),
			Gloss::getName, Gloss::fromName, Gloss.getMaxIndex(), Lexem.OFFSET_LEXEMID_GLOSS,
			Gloss.getResultingKFCs(), KnowledgeFact_Criterion.gloss),
		new Feature("Brightness", Brightness.values(), List.of("nothing", "dark", "medium", "bright"),
			Brightness::getName, Brightness::fromName, Brightness.getMaxIndex(), Lexem.OFFSET_LEXEMID_BRIGHTNESS,
			Brightness.getResultingKFCs(), KnowledgeFact_Criterion.brightness),
		new Feature("Wetness", Wetness.values(), List.of("nothing", "dry", "damp", "wet"),
			Wetness::getName, Wetness::fromName, Wetness.getMaxIndex(), Lexem.OFFSET_LEXEMID_WETNESS,
			Wetness.getResultingKFCs(), KnowledgeFact_Criterion.wetness),
		new Feature("Smoothness", Smoothness.values(), List.of("nothing", "rough", "grippy", "smooth", "slippery"),
			Smoothness::getName, Smoothness::fromName, Smoothness.getMaxIndex(), Lexem.OFFSET_LEXEMID_SMOOTHNESS,
			Smoothness.getResultingKFCs(), KnowledgeFact_Criterion.smoothness),
		new Feature("Hardness", Hardness.values(), List.of("nothing", "soft", "yielding", "firm", "hard"),
			Hardness::getName, Hardness::fromName, Hardness.getMaxIndex(), Lexem.OFFSET_LEXEMID_HARDNESS,
			Hardness.getResultingKFCs(), KnowledgeFact_Criterion.hardness),
		new Feature("Temperature", Temperature.values(), List.of("nothing", "cold", "cool", "lukewarm", "warm", "hot"),
			Temperature::getName, Temperature::fromName, Temperature.getMaxIndex(), Lexem.OFFSET_LEXEMID_TEMPERATURE,
			Temperature.getResultingKFCs(), KnowledgeFact_Criterion.temperature),
		new Feature("Sound", Sound.values(), List.of("nothing", "silent", "rustling", "crunching", "splashing", "clinking"),
			Sound::getName, Sound::fromName, Sound.getMaxIndex(), Lexem.OFFSET_LEXEMID_SOUND,
			Sound.getResultingKFCs(), KnowledgeFact_Criterion.sound),
		new Feature("Smell", Smell.values(), List.of("nothing", "odourless", "musty", "fresh", "smoky", "foul", "sweetish"),
			Smell::getName, Smell::fromName, Smell.getMaxIndex(), Lexem.OFFSET_LEXEMID_SMELL,
			Smell.getResultingKFCs(), KnowledgeFact_Criterion.smell));

	@Test
	void theValues_followTheConcept_nothingFirst_andTheIndexIsThePlace() {
		for (Feature feature : FEATURES) {
			assertThat(feature.values).as(feature.name).hasSize(feature.expected.size());
			for (int i = 0; i < feature.values.length; i++) {
				assertThat(((Enum<?>) feature.values[i]).name()).as(feature.name).isEqualTo(feature.expected.get(i));
				assertThat(feature.values[i].getIndex()).as(feature.name + " " + feature.expected.get(i)).isEqualTo(i);
			}
			assertThat(feature.maxIndex).as(feature.name).isEqualTo(feature.values.length - 1);
		}
	}

	@Test
	void indexAndName_areFoundAgain_andUnknownOnesGiveNothing() {
		for (Feature feature : FEATURES) {
			IEnumProperty nothing = feature.values[0];
			for (IEnumProperty value : feature.values) {
				assertThat(feature.byIndex.apply(value.getIndex())).as(feature.name).isSameAs(value);
				assertThat(feature.byName.apply(((Enum<?>) value).name())).as(feature.name).isSameAs(value);
			}
			assertThat(feature.byIndex.apply(feature.values.length)).as(feature.name).isSameAs(nothing);
			assertThat(feature.byIndex.apply(-1)).as(feature.name).isSameAs(nothing);
			assertThat(feature.byName.apply("unobtainium")).as(feature.name).isSameAs(nothing);
		}
	}

	@Test
	void theWords_lieInARangeOfTheirOwn_behindTheOldProperties() {
		Set<Integer> lexemIDs = new HashSet<>();
		int lastOffset = Lexem.OFFSET_LEXEMID_TASTE;
		for (Feature feature : FEATURES) {
			assertThat(feature.offset).as(feature.name).isEqualTo(lastOffset + Lexem.LEXEMID_RANGE_PROPERTIES_1);
			lastOffset = feature.offset;
			for (IEnumProperty value : feature.values) {
				assertThat(value.getLexemID()).as(feature.name)
						.isBetween(feature.offset, feature.offset + Lexem.LEXEMID_RANGE_PROPERTIES_1 - 1);
				assertThat(lexemIDs.add(value.getLexemID())).as(feature.name).isTrue();
			}
		}
		assertThat(lastOffset + Lexem.LEXEMID_RANGE_PROPERTIES_1).isLessThanOrEqualTo(Lexem.OFFSET_LEXEMID_RELATION);
	}

	@Test
	void eachEnum_namesItsCriterionOfTheKnowledge() {
		for (Feature feature : FEATURES) {
			assertThat(feature.kfcs).as(feature.name).containsExactly(feature.criterion);
		}
	}
}
