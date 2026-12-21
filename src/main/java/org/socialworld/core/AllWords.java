/*
 * Social World
 * Copyright (C) 2015  Mathias Sikos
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
package org.socialworld.core;

import org.socialworld.collections.IntHashMap;
import org.socialworld.conversation.Lexem;
import org.socialworld.conversation.Relation;
import org.socialworld.conversation.Tense;
import org.socialworld.conversation.Word;
import org.socialworld.conversation.Word_Type;
import org.socialworld.datasource.loadFromDB.LoadWords;
import org.socialworld.datasource.tablesSimulation.ViewWordJoinLexem;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Mathias Sikos
 *
 */
public class AllWords {

	private static AllWords instance;

	private static IntHashMap allLexemsbyLexemID;
	private static IntHashMap allWordsbyWordID;
	
	private static boolean isLoading = false;
	
	private  AllWords() {
		allLexemsbyLexemID = LoadWords.getInstance().getAllLexems();
		isLoading = true;
		allWordsbyWordID = LoadWords.getInstance().getAllWords();
		isLoading = false;
	}
	
	public static void init() {
		if ( (instance == null) && (isLoading == false) ) {
			instance = new AllWords();
		}

	}
	
	public static Lexem getLexem(int lexemID) {
		if ( (instance == null) && (isLoading == false) ) {
			instance = new AllWords();
		}
		return (Lexem) allLexemsbyLexemID.get(lexemID);
	}
	
	public static Word getWord(int wordID) {
		if  (instance == null) {
			instance = new AllWords();
		}
		return (Word) allWordsbyWordID.get(wordID);
	}
	
	public static Relation getRelation(int lexemID, int tenseID) {
		int relationID = LoadWords.getInstance().getRelation(lexemID, tenseID);
		return Relation.getName(relationID);
	}
	
	public static Lexem getRelationsLexem(int relationID) {
		int lexemID = LoadWords.getInstance().getRelationsLexemID(relationID);
		if  (instance == null) {
			instance = new AllWords();
		}
		return (Lexem) allLexemsbyLexemID.get(lexemID);
	}

	public static void getRelationsLexemAndTense(int relationID, Lexem lexem, Tense tense) {
		int[] ids = LoadWords.getInstance().getRelationsLexemIDAndTenseID(relationID);
		if  (instance == null) {
			instance = new AllWords();
		}
		lexem =  (Lexem) allLexemsbyLexemID.get(ids[0]);
		tense = Tense.getName(ids[1]);
		return;
	}

	/**
	 * Returns all words with the given spelling and word type, one per lexem,
	 * ordered by word id. A word is not unique: as in natural language one
	 * spelling may stand for several lexems (for example "root" for the order
	 * of root vegetables and for the species root). The caller decides which
	 * meaning is meant, or misunderstands.
	 */
	public static List<Word> findAndGetWords(String word, Word_Type type) {
		ViewWordJoinLexem words;
		List<Word> result = new ArrayList<Word>();
		int index;
		Word element;

		words = new ViewWordJoinLexem();
		words.select(words.SELECT_ALL_COLUMNS, " WHERE word = '" + word + "' AND type = " + type.getIndex(), " ORDER BY word_id");
		for (index = 0; index < words.rowCount(); index++) {
			element = AllWords.getWord(words.getWordID(index));
			if (element != null) result.add(element);
		}
		return result;
	}

	/**
	 * Returns the first of the words with the given spelling and word type
	 * (the one with the lowest word id), or null. With several meanings the
	 * others are dropped; use findAndGetWords() to get all of them.
	 */
	public static Word findAndGetWord(String word, Word_Type type) {
		
		ViewWordJoinLexem words;
		
		int rowCount;
		int index;
		
		
		int word_id;
		Word element;
		
		
		words = new ViewWordJoinLexem();
		words.select(words.SELECT_ALL_COLUMNS, " WHERE word = '" + word + "' AND type = " + type.getIndex(), " ORDER BY word_id");
		rowCount = words.rowCount();
		
		element = null;
		// a word may have several meanings: only the first one is taken here (see findAndGetWords)
		if (rowCount > 0)
			
			for (index = 0; index < 1; index++) {
				word_id = words.getWordID(index);
				element = AllWords.getWord(word_id);
			}
		
		return element;
		
	}	

	
}