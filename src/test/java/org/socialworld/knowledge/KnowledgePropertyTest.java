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
import org.socialworld.attributes.properties.IEnumProperty;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.conversation.Lexem;
import org.socialworld.conversation.Word_Type;

/**
 * The result of an interpretation becomes an interpreted atom of the knowledge (interpretation concept M11, 7b.2
 * step 5, build step N2): a value list with the concluded enum value and the certainty. Every other value stays a
 * perceived atom. Without the database: a small enum names its own lexems.
 */
class KnowledgePropertyTest {

	private static final Lexem STRAW = new Lexem(11015, Word_Type.noun, false);
	private static final Lexem LINEN = new Lexem(11009, Word_Type.noun, false);

	/** stands for Material, whose lexems come from the words of the database */
	private enum Concluded implements IEnumProperty {
		straw(STRAW), linen(LINEN);

		private final Lexem lexem;

		Concluded(Lexem lexem) {
			this.lexem = lexem;
		}

		@Override
		public int getIndex() {
			return ordinal();
		}

		@Override
		public int getLexemID() {
			return lexem.getLexemID();
		}

		@Override
		public Lexem getLexem() {
			return lexem;
		}
	}

	private static KnowledgeProperty material(Value... values) {
		ValueArrayList list = new ValueArrayList();
		for (Value value : values) list.add(value);
		return new KnowledgeProperty(new Value(Type.integer, "criterion", KnowledgeFact_Criterion.material.getIndex()), list);
	}

	@Test
	void anInterpretationResult_becomesAnInterpretedAtom_withItsCertainty() {
		KnowledgeProperty property = material(KnowledgeProperty.interpretationResult(Concluded.straw, 33));

		assertThat(property.getCriterion()).isSameAs(KnowledgeFact_Criterion.material);
		assertThat(property.getAtoms()).hasSize(1);
		KnowledgeFactAtom atom = property.getAtoms().get(0);
		assertThat(atom.getLexem()).isSameAs(STRAW);
		assertThat(atom.isInterpreted()).isTrue();
		assertThat(atom.getCertainty()).isEqualTo(33);
	}

	@Test
	void anEnumValue_staysAPerceivedAtom_nextToAnInterpretedOne() {
		KnowledgeProperty property = material(new Value(Type.enumProp, "inventory_shirt.mainMaterial", Concluded.linen),
				KnowledgeProperty.interpretationResult(Concluded.straw, 60));

		assertThat(property.getAtoms()).hasSize(2);
		assertThat(property.getAtoms().get(0).getLexem()).isSameAs(LINEN);
		assertThat(property.getAtoms().get(0).isInterpreted()).isFalse();
		assertThat(property.getAtoms().get(0).getCertainty()).isEqualTo(KnowledgeFactAtom.CERTAINTY_PERCEIVED);
		assertThat(property.getAtoms().get(1).isInterpreted()).isTrue();
	}

	@Test
	void aValueListWithoutCertaintyOrValue_givesNoAtom() {
		ValueArrayList withoutCertainty = new ValueArrayList();
		withoutCertainty.add(new Value(Type.enumProp, KnowledgeProperty.VALUE_NAME_INTERPRETED_VALUE, Concluded.straw));
		ValueArrayList withoutValue = new ValueArrayList();
		withoutValue.add(new Value(Type.integer, KnowledgeProperty.VALUE_NAME_INTERPRETATION_CERTAINTY, 50));

		KnowledgeProperty property = material(new Value(Type.valueList, "a", withoutCertainty),
				new Value(Type.valueList, "b", withoutValue));

		assertThat(property.getAtoms()).isEmpty();
	}

	@Test
	void thePool_keepsTheInterpretationsOfTwoBeings_apart() {
		// the certainty is personal (D5): the pool must not hand the atom of one being to another
		KnowledgeFactPool pool = KnowledgeFactPool.getInstance();
		KnowledgeProperty unsure = material(KnowledgeProperty.interpretationResult(Concluded.straw, 33));
		KnowledgeProperty sure = material(KnowledgeProperty.interpretationResult(Concluded.straw, 80));

		KnowledgeProperty first = pool.getPropertyFromPool(unsure);
		KnowledgeProperty second = pool.getPropertyFromPool(sure);

		assertThat(second).isNotSameAs(first);
		assertThat(first.getAtoms().get(0).getCertainty()).isEqualTo(33);
		assertThat(second.getAtoms().get(0).getCertainty()).isEqualTo(80);
	}
}
