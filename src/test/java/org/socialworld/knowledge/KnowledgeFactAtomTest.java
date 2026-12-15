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

import org.junit.jupiter.api.Test;
import org.socialworld.conversation.Lexem;
import org.socialworld.conversation.Word_Type;

/**
 * The marking of an interpreted atom (interpretation concept M11 D5, build step N1): a conclusion of the being has a
 * certainty, a perceived atom has the certainty 100; both count as the same knowledge if the value is the same.
 */
class KnowledgeFactAtomTest {

	/** a lexem that names itself without the words of the database */
	private static Lexem lexem(int id, String word) {
		return new Lexem(id, Word_Type.noun, false) {
			@Override
			public String toString() {
				return word;
			}
		};
	}

	@Test
	void aPerceivedAtom_isNotInterpreted_andHasTheCertaintyOfPerception() {
		KnowledgeFactAtom atom = new KnowledgeFactAtom(lexem(11015, "straw"));

		assertThat(atom.isInterpreted()).isFalse();
		assertThat(atom.getCertainty()).isEqualTo(KnowledgeFactAtom.CERTAINTY_PERCEIVED);
		assertThat(atom.toString()).isEqualTo("(lexem: straw)");
	}

	@Test
	void anInterpretedAtom_carriesItsCertainty_andShowsTheMarking() {
		KnowledgeFactAtom atom = KnowledgeFactAtom.interpreted(lexem(11015, "straw"), 33);

		assertThat(atom.isInterpreted()).isTrue();
		assertThat(atom.getCertainty()).isEqualTo(33);
		assertThat(atom.getLexem().getLexemID()).isEqualTo(11015);
		assertThat(atom.toString()).isEqualTo("(lexem: straw) (interpreted, certainty 33)");
	}

	@Test
	void theCertainty_isCutToTheRangeFrom0To100() {
		assertThat(KnowledgeFactAtom.interpreted(lexem(11015, "straw"), -5).getCertainty()).isEqualTo(0);
		assertThat(KnowledgeFactAtom.interpreted(lexem(11015, "straw"), 140).getCertainty()).isEqualTo(100);
	}

	@Test
	void theSameLexem_isTheSameKnowledge_whetherPerceivedOrInterpreted() {
		Lexem straw = lexem(11015, "straw");

		assertThat(KnowledgeFactAtom.interpreted(straw, 60).equals(new KnowledgeFactAtom(straw))).isTrue();
		assertThat(KnowledgeFactAtom.interpreted(straw, 60).equals(KnowledgeFactAtom.interpreted(straw, 80))).isTrue();
		assertThat(KnowledgeFactAtom.interpreted(straw, 60).equals(KnowledgeFactAtom.interpreted(lexem(11009, "linen"), 60))).isFalse();
	}
}
