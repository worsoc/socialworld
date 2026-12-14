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

import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.socialworld.conversation.Lexem;

/**
 * The pool of the knowledge facts holds one list per property criterion 0 .. 11 (appearance build plan B4.1, A6 (3),
 * 2026-12-14): colour, material, nutrient, taste and the eight features of the appearance. Before, only 0 and 1 were
 * properties, and 2 .. 11 fell into the branch of the relations with the index -998. Without the database.
 */
class KnowledgeFactPoolTest {

	@Test
	void theRangeOfTheProperties_reachesTheLastFeature() {
		assertThat(KnowledgeFact_Criterion.MAX_INDEX_PROPERTY).isEqualTo(KnowledgeFact_Criterion.smell.getIndex());
		assertThat(KnowledgeFact_Criterion.NUMBER_OF_KNOWLEDGE_FACT_CRITERION).isEqualTo(12);
	}

	@Test
	void everyPropertyCriterion_findsItsListInThePool_andGetsTheSamePropertyBack() {
		KnowledgeFactPool pool = KnowledgeFactPool.getInstance();
		for (KnowledgeFact_Criterion criterion : KnowledgeFact_Criterion.values()) {
			if (criterion == KnowledgeFact_Criterion.nothing || criterion.isRelation()) continue;
			KnowledgeProperty property = new KnowledgeProperty(criterion, new KnowledgeFact_Atoms(new ArrayList<>()));
			KnowledgeProperty first = pool.getPropertyFromPool(property);
			assertThat(first.getCriterion()).as(criterion.name()).isSameAs(criterion);
			assertThat(pool.getPropertyFromPool(property)).as(criterion.name()).isSameAs(first);
		}
	}

	@Test
	void aFactForWords_isAPropertyOfItsCriterion_forTheFeaturesToo() {
		KnowledgeFactPool pool = KnowledgeFactPool.getInstance();
		for (KnowledgeFact_Criterion criterion : new KnowledgeFact_Criterion[] {KnowledgeFact_Criterion.taste,
				KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.smell}) {
			KnowledgeFact fact = pool.getFactForLexems(criterion, new ArrayList<Lexem>());
			assertThat(fact).as(criterion.name()).isInstanceOf(KnowledgeProperty.class);
			assertThat(((KnowledgeProperty) fact).getCriterion()).as(criterion.name()).isSameAs(criterion);
		}
	}
}
