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


import org.socialworld.collections.ReadOnlyIterator;
import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The class Word is a single word of the simulation's language.
 *
 * A word has an ID, its text, its lexem (Lexem, the meaning shared by all forms of the word),
 * its number (Numerus, singular or plural) and the pronoun that can replace it.
 * The word type and the knowledge fact criteria are taken from the lexem.
 *
 * The words are managed in AllWords. The speech recognition (SpeechRecognition) looks them up
 * to analyse sentences; the knowledge (Knowledge) stores facts per lexem of the subject.
 *
 * getNoWord() returns the shared "no word".
 */
public class Word {
	private String word;
	private int wordID;
	private Lexem lexem;
	private Numerus numerus;
	
	private static Word noWord;
	
	//private Word_Type wordType;
	//private KnowledgeFact_Criterion kfc;
	//private boolean allowedAsKnowledgeSubject = false;
	
	private Word pronoun;
	

	public static Word getNoWord() {
		if (noWord == null) {
			noWord = new Word();
		}
		return noWord;
	}

	private Word () {
		this.wordID = 0;
	}

	public Word(int wordID, String word, Lexem lexem, Word pronoun) {
		this.wordID = wordID;
		this.lexem = lexem;
		this.word = word;
		this.pronoun = pronoun;
		
	}

	public Word(int wordID, String word, Lexem lexem, Word pronoun, Numerus numerus) {
		this.wordID = wordID;
		this.lexem = lexem;
		this.word = word;
		this.pronoun = pronoun;
		this.numerus = numerus;
	}
	
	
	
	public String getWord() {
		return (word == null ? "" : word);
	}
	
	public int getWordID() {
		return wordID;
	}
	
	public Lexem getLexem() {
		return lexem;
	}
	
	public Numerus getNumerus() {
		return numerus;
	}
	
	public Word_Type getType() {
		return this.lexem.getType();
	}

	
	public Word getPronoun() {
		return pronoun;
	}
	

	
	/*
	protected void setKnowledgeFact_Criterion(KnowledgeFact_Criterion kfc ) {
		this.kfc = kfc;
	}
*/
	protected ReadOnlyIterator<KnowledgeFact_Criterion> getKnowledgeFact_Criterions() {
		return this.lexem.getKnowledgeFact_Criterions();
	}

/*	
	protected void allowAsKnowledgeSubject() {
		this.allowedAsKnowledgeSubject = true;
	}
	*/
	
	public boolean isAllowedAsKnowledgeSubject() {
		return this.lexem.isAllowedAsKnowledgeSubject();
	}
	
	public boolean equals(Word b) {
		return this.wordID == b.wordID;
	}
	
	public boolean isNoWord(Word word) {
		return (wordID == 0);
	}
	
}