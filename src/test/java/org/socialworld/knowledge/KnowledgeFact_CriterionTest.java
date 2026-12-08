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
package org.socialworld.knowledge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.conversation.Tense;

/**
 * The criteria of the knowledge facts. The properties colour, material, nutrient and taste are 0 .. 3; since
 * 2026-12-08 the features of the appearance follow at 4 .. 11 (appearance and features concept A6, build plan B1.2).
 * They are properties, not relations, and every index belongs to one criterion.
 */
class KnowledgeFact_CriterionTest {

	private static final KnowledgeFact_Criterion[] FEATURES = {
		KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.wetness,
		KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature,
		KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell
	};

	@Test
	void theFeatures_followTheOldProperties_from4To11() {
		assertThat(KnowledgeFact_Criterion.taste.getIndex()).isEqualTo(3);
		for (int i = 0; i < FEATURES.length; i++) {
			assertThat(FEATURES[i].getIndex()).as(FEATURES[i].name()).isEqualTo(4 + i);
		}
	}

	@Test
	void theFeatures_arePropertiesWithoutTense() {
		for (KnowledgeFact_Criterion feature : FEATURES) {
			assertThat(feature.isRelation()).as(feature.name()).isFalse();
			assertThat(feature.getTense()).as(feature.name()).isEqualTo(Tense.ignore);
		}
	}

	@Test
	void everyIndex_belongsToOneCriterion_andIsFoundAgain() {
		Set<Integer> indices = new HashSet<>();
		for (KnowledgeFact_Criterion criterion : KnowledgeFact_Criterion.values()) {
			assertThat(indices.add(criterion.getIndex())).as(criterion.name()).isTrue();
			assertThat(KnowledgeFact_Criterion.getName(criterion.getIndex())).isSameAs(criterion);
		}
		assertThat(KnowledgeFact_Criterion.getName(12)).isNull();
	}
}
