/*
 * Social World
 * Copyright (C) 2014  Mathias Sikos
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

import org.socialworld.conversation.Tense;

/**
 * The enumeration KnowledgeFact_Criterion names the criteria of a knowledge fact:
 * the properties colour, material, nutrient and taste, and the arity of a relation
 * (relationUnaer, relationBinaer, relationTrinaer for one, two or three participants).
 *
 * A knowledge property (KnowledgeProperty) states the value of an object for one criterion,
 * for example "the shirt is red" for the criterion colour.
 * Lexems and words name the criteria that can be known about them.
 * The knowledge uses the criterion to find the facts that answer a question.
 */
public enum KnowledgeFact_Criterion {
	nothing(-1),
	colour(0), material(1), nutrient(2), taste(3),
	// the features of the appearance (appearance and features concept A6, build plan B1.2, 2026-12-08); since B4.1
	// (2026-12-14) the range of the properties reaches them (MAX_INDEX_PROPERTY)
	gloss(4), brightness(5), wetness(6), smoothness(7), hardness(8), temperature(9), sound(10), smell(11),
	relationUnaer(1000),
	relationBinaer(2000),
	relationTrinaer(3000);

	/**
	 * The constants hold the informations how many knowledge fact criteria exist.
	 * The constants are used for iteration about all criteria 
	 */
	public static final int MIN_INDEX_PROPERTY = 0;
	// 11 since 2026-12-14 (build plan B4.1, A6 (3)): colour, material, nutrient, taste and the eight features of the
	// appearance; before, it was 1, and KnowledgeFactPool put 2 .. 11 into the branch of the relations (index -998)
	public static final int MAX_INDEX_PROPERTY = 11;
	public static final int MIN_INDEX_RELATION_UNAER = 1000;
	public static final int MAX_INDEX_RELATION_UNAER = 1000;
	public static final int MIN_INDEX_RELATION_BINAER = 2000;
	public static final int MAX_INDEX_RELATION_BINAER = 2000;
	public static final int MIN_INDEX_RELATION_TRINAER = 3000;
	public static final int MAX_INDEX_RELATION_TRINAER = 3000;
	
	public static final int NUMBER_OF_KNOWLEDGE_FACT_CRITERION = 12;	// the properties 0 .. 11 (B4.1)

	/**
	 * The constant holds the offset that must be added to criterion's index for getting the word ID (word search tree ID)
	 */
	private final int CRITERION_WORD_ID_OFFSET = 0;

	private int arrayIndex;

	private KnowledgeFact_Criterion(int index) {
		this.arrayIndex = index;
	}
	
	/**
	 * The method returns the index of the knowledge fact criterion.
	 * 
	 * @return criterion's index
	 */
	public int getIndex() {
		return arrayIndex;
	}

	/**
	 * The method returns the word ID of the knowledge fact criterion.
	 * 
	 * @return criterion's word ID
	 */
	public int getWordID() {
		return arrayIndex + CRITERION_WORD_ID_OFFSET;
	}
	
	public boolean isRelation() {
		if ((this.arrayIndex >= MIN_INDEX_RELATION_UNAER) && 
				(this.arrayIndex <= MAX_INDEX_RELATION_TRINAER))
			return true;
		else
			return false;
	}

	/**
	 * The method returns the tense of the knowledge fact criterion (if it is a relation).
	 * 
	 * @return relation's tense
	 */
	public Tense getTense() {
		
		if (this.isRelation()) {
			switch (lastDigit()) {
			case 0:
				return Tense.simple_present_active;
			case 1:
				return Tense.simple_past_active;
			case 2:
				return Tense.will_future_active;
			default:	
				return Tense.simple_present_active;
			}
		}
		else
			return Tense.ignore;
	}
	
	
	/**
	 * The method returns the knowledge fact criterion name which belongs to the parameter
	 * criterion index.
	 * 
	 * @param arrayIndex
	 *            criterion index
	 * @return criterion name
	 */
	public static KnowledgeFact_Criterion getName(int arrayIndex) {
		for (KnowledgeFact_Criterion criterion : KnowledgeFact_Criterion.values())
			if (criterion.arrayIndex == arrayIndex)
				return criterion;
		return null;
	}
	
	public boolean equals(KnowledgeFact_Criterion criterion) {
		return this.arrayIndex == criterion.arrayIndex;
	}

	private int lastDigit() {
		return this.arrayIndex % 10;
	}
}
