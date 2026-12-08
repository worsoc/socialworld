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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.conversation.Lexem;
import org.socialworld.conversation.Word_Type;
import org.socialworld.core.AllWords;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.tools.SimulationMetaInformation;
import org.socialworld.tools.StringTupel;

/**
 * A feature of the appearance (appearance and features concept A3, build plan B1.3, 2026-12-08).
 * What a surface sounds like when touched or stepped on.
 * The values form no scale: the index is only a number, a difference of indices means nothing.
 * <p>
 * The words are in sw_word under lexem {@link Lexem#OFFSET_LEXEMID_SOUND} + index and have to be made again
 * after a change (DCT button "Fill 4 Props").
 */
public enum Sound implements IEnumProperty {

	nothing(0),
	silent(1),
	rustling(2),
	crunching(3),
	splashing(4),
	clinking(5);

	private static final Map<String, Sound> NAME_CACHE = new HashMap<>();
	private static final Map<Integer, Sound> INDEX_CACHE = new HashMap<>();

	static {
		for (Sound value : values()) {
			NAME_CACHE.put(value.name(), value);
			INDEX_CACHE.put(value.index, value);
		}
	}

	private int index;

	public static int getMaxIndex() {
		return INDEX_CACHE.size() - 1;
	}

	private Sound(int index) {
		this.index = index;
	}

	/**
	 * @return the index of the sound
	 */
	public int getIndex() {
		return index;
	}

	public int getLexemID() {
		return this.index + Lexem.OFFSET_LEXEMID_SOUND;
	}

	public Lexem getLexem() {
		int lexemID = getLexemID();
		Lexem lexem = AllWords.getLexem(lexemID);
		if (lexem == null) {
			lexem = new Lexem(lexemID, Word_Type.adjective, false);
		}
		return lexem;
	}

	/**
	 * @param index the index of a sound
	 * @return the sound with this index, nothing for an unknown index
	 */
	public static Sound getName(int index) {
		Sound value = INDEX_CACHE.get(index);
		return (value != null) ? value : nothing;
	}

	/**
	 * @param name the name of a sound, as in the table of the appearance
	 * @return the sound with this name, nothing for an unknown name
	 */
	public static Sound fromName(String name) {
		Sound value = NAME_CACHE.get(name);
		return (value != null) ? value : nothing;
	}

	///////////////////////////////////////////////////////////////////////////////////////////
	////////////////////////////////meta information    ////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	public static List<StringTupel> getPropMethodsMetaInfos() {
		List<StringTupel> listOfPropMethodMetaInfo = new ArrayList<StringTupel>();
		listOfPropMethodMetaInfo.add(new StringTupel(SimulationMetaInformation.CLASSNAME_ENUM_INDEX, SimulationMetaInformation.METHODNAME_ENUM_GETINDEX));
		return listOfPropMethodMetaInfo;
	}

	public static List<KnowledgeFact_Criterion> getResultingKFCs() {
		List<KnowledgeFact_Criterion> listOfResultingKFCs = new ArrayList<KnowledgeFact_Criterion>();
		listOfResultingKFCs.add(KnowledgeFact_Criterion.sound);
		return listOfResultingKFCs;
	}

}
