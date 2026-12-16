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
package org.socialworld.conversation;

import java.util.ArrayList;
import java.util.List;

import org.socialworld.collections.ReadOnlyIterator;
import org.socialworld.core.AllWords;
import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The class Lexem stands for a lexeme, i.e. the meaning of a word independent of its forms.
 * Words (Word) of the same meaning, for example singular and plural or different tenses, share one lexem.
 *
 * A lexem has
 *  - an ID; ranges and offsets of the IDs mark the kind of lexem
 *    (OFFSET_LEXEMID_NOUN_SIMOBJ for simulation objects, OFFSET_LEXEMID_COLOUR, _MATERIAL, _NUTRIENT, _TASTE
 *    for properties, OFFSET_LEXEMID_RELATION for relations),
 *  - a word type (Word_Type),
 *  - the flag whether it may be the subject of knowledge (a knowledge element is stored per subject lexem),
 *  - the knowledge fact criteria (KnowledgeFact_Criterion) that can be known about it.
 *
 * Every simulation object has a lexem (SimulationObject.getLexem()).
 * The lexems are managed in AllWords.
 *
 * Note: getWord() and its variants are not implemented yet and return null.
 */
public class Lexem {

	private static Lexem testLexem;

	public static final int LEXEMID_RANGE_PROPERTIES_1 = 1000;
	public static final int LEXEMID_RANGE_RELATION = 2000;

	public static final int OFFSET_LEXEMID_NOUN_SIMOBJ = 1000000000;

	public static final int OFFSET_LEXEMID_RELATION = 100000;

	public static final int OFFSET_LEXEMID_COLOUR = 10000;
	public static final int OFFSET_LEXEMID_MATERIAL = 11000;
	public static final int OFFSET_LEXEMID_NUTRIENT = 12000;
	public static final int OFFSET_LEXEMID_TASTE = 13000;
	// the features of the appearance (appearance and features concept A6, build plan B1.3, 2026-12-08)
	public static final int OFFSET_LEXEMID_GLOSS = 14000;
	public static final int OFFSET_LEXEMID_BRIGHTNESS = 15000;
	public static final int OFFSET_LEXEMID_WETNESS = 16000;
	public static final int OFFSET_LEXEMID_SMOOTHNESS = 17000;
	public static final int OFFSET_LEXEMID_HARDNESS = 18000;
	public static final int OFFSET_LEXEMID_TEMPERATURE = 19000;
	public static final int OFFSET_LEXEMID_SOUND = 20000;
	public static final int OFFSET_LEXEMID_SMELL = 21000;
	
	public static int newLexemID = 0;
	
	private int lexemID;
	private boolean allowedAsKnowledgeSubject = false;
	private Word_Type wordType;

	List<KnowledgeFact_Criterion> criterions;

	public  static Lexem getTestLexem() {
		if (testLexem == null) {
			testLexem = new Lexem();
		}
		return testLexem;
	}
	
	private Lexem() {
		
	}
	
	public Lexem(int lexemID,  Word_Type type , boolean allowedAsKnowledgeSubject) {
		this.lexemID = lexemID;
		this.wordType = type;
		this.allowedAsKnowledgeSubject = allowedAsKnowledgeSubject;
		
		if (allowedAsKnowledgeSubject)		criterions = new ArrayList<KnowledgeFact_Criterion>() ;
		
	}

	
	public int getLexemID() {
		return lexemID;
	}
	
	public Word getWord() {
		return null;
	}

	public Word getWord(Tense tense) {
		return null;
	}

	public Word getWord(Numerus numerus) {
		return null;
	}

	public Word_Type getType() {
		return wordType;
	}

	public boolean isAllowedAsKnowledgeSubject() {
		return this.allowedAsKnowledgeSubject;
	}
	
	public ReadOnlyIterator<KnowledgeFact_Criterion> getKnowledgeFact_Criterions() {
		return new ReadOnlyIterator<KnowledgeFact_Criterion>(criterions.iterator());
	}

	public String toString() {
		String output;
		Word lexemsWord  = AllWords.getWord(lexemID);
		String word = lexemsWord.getWord();
		output = "" + (word.equals("") ? lexemID : word);
		return output;
	}
	
}
