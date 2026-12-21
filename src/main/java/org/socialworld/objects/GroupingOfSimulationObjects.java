/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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
package org.socialworld.objects;

import org.socialworld.conversation.Lexem;
import org.socialworld.conversation.Word;
import org.socialworld.conversation.Word_Type;
import org.socialworld.core.AllWords;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;

/**
 * The part of the grouping of simulation objects that needs the words of the database: the lexem a grouping number
 * stands for, "something" and "nothing". Since animal plan C3 (2026-12-21) the numbers themselves are in the
 * package objects.grouping: the rules in GroupingNumber, the praefixes and the top level in GroupingPraefix, the
 * families in the classes Sogn... .
 */
public final class GroupingOfSimulationObjects {

	private static GroupingOfSimulationObjects instance;
	public static GroupingOfSimulationObjects getInstance() {
		if (instance == null) {
			instance = new GroupingOfSimulationObjects();
		}
		return instance;
	}

	private GroupingOfSimulationObjects() {
		Word word;
		
		
		word = AllWords.findAndGetWord("something", Word_Type.noun);
		if (word != null) LEXEM_SOMETHING = word.getLexem();

		word = AllWords.findAndGetWord("nothing", Word_Type.noun);
		if (word != null) LEXEM_NOTHING = word.getLexem();

	}

	private static  Lexem LEXEM_SOMETHING;
	private static  Lexem LEXEM_NOTHING;

	/**
	 * Returns the lexem a grouping number stands for.
	 * A grouping number "all ..." stands for the lexem of its own level ("all fruit" for fruit).
	 * Not every level has a lexem: orders and groups can be purely technical, without a word.
	 * Then the lexem of the next level above that has one is returned: species, order, group,
	 * and at last the class itself (for example bird for a technical group of birds).
	 * A grouping number across several classes gives the lexem "something".
	 */
	public  Lexem getLexemForGroupingNumber(int groupNumber) {

		int gnp = GroupingNumber.getHigherPart(groupNumber); // grouping number praefix
		int gns = GroupingNumber.getLexemIdLowerValue(GroupingNumber.getLowerPart(groupNumber));	// grouping number suffix --> lexem ID lower value
		
		int lexemIdHigherValue = GroupingNumber.translateGNP2lexemIdHigherPart(gnp);
		
		if (lexemIdHigherValue > 0) {
			Lexem lexem = findLexemOnThisOrUpperLevel(lexemIdHigherValue, gns);
			if (lexem != null) return lexem;
			return LEXEM_SOMETHING;
		}
		else {
			if (checkIsValidGroupNumber(groupNumber)) {
				return LEXEM_SOMETHING;
			}
			else
				return LEXEM_NOTHING;
		}
		
	}

	private static Lexem findLexemOnThisOrUpperLevel(int lexemIdHigherValue, int lowerValue) {
		int[] levels = {
				lowerValue,														// as given
				lowerValue & (GroupingNumber.LOWERVALUE_MASK_GROUP | GroupingNumber.LOWERVALUE_MASK_ORDER),	// order
				lowerValue & GroupingNumber.LOWERVALUE_MASK_GROUP,								// group
				GroupingNumber.LEXEMID_LOWERVALUE_IGNORE };									// the class itself
		int tried = -1;
		for (int level : levels) {
			if (level == tried) continue;
			tried = level;
			Lexem lexem = AllWords.getLexem(Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ + lexemIdHigherValue * GroupingPraefix.RANGE_FOR_LOWER_VALUE + level);
			if (lexem != null) return lexem;
		}
		return null;
	}
	
	public  boolean checkIsLexemSomething(Lexem lexem) {
		return lexem != null && lexem.equals(LEXEM_SOMETHING);
	}
	
	public  boolean checkIsLexemNothing(Lexem lexem) {
		return lexem != null && lexem.equals(LEXEM_NOTHING);
	}
	
	/**
	 * Checks whether a simulation object belongs to the set of a grouping number
	 * (the property IsElem in expressions). Since 2026-12 one rule for all levels,
	 * from the numbers alone: no class is needed for a group, an order or a species.
	 * See belongsToGroup(int, int, int).
	 */
	boolean checkObjectBelongsToGroup(SimulationObject simObject, int groupNumber) {
		return GroupingNumber.belongsToGroup(simObject.getLexemIdHighPart(), simObject.getLexemIdLowPart(), groupNumber);
	}

	private static boolean checkIsValidGroupNumber(int groupNumber) {
		return true;
	}
}
