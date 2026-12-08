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
 * How warm a surface feels to the touch (the felt temperature, not the measured one), from cold to hot.
 * The values form a scale: the index rises with the level, so a neighbour of a value is one step away.
 * <p>
 * The words are in sw_word under lexem {@link Lexem#OFFSET_LEXEMID_TEMPERATURE} + index and have to be made again
 * after a change (DCT button "Fill 4 Props").
 */
public enum Temperature implements IEnumProperty {

	nothing(0),
	cold(1),
	cool(2),
	lukewarm(3),
	warm(4),
	hot(5);

	private static final Map<String, Temperature> NAME_CACHE = new HashMap<>();
	private static final Map<Integer, Temperature> INDEX_CACHE = new HashMap<>();

	static {
		for (Temperature value : values()) {
			NAME_CACHE.put(value.name(), value);
			INDEX_CACHE.put(value.index, value);
		}
	}

	private int index;

	public static int getMaxIndex() {
		return INDEX_CACHE.size() - 1;
	}

	private Temperature(int index) {
		this.index = index;
	}

	/**
	 * @return the index of the temperature
	 */
	public int getIndex() {
		return index;
	}

	public int getLexemID() {
		return this.index + Lexem.OFFSET_LEXEMID_TEMPERATURE;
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
	 * @param index the index of a temperature
	 * @return the temperature with this index, nothing for an unknown index
	 */
	public static Temperature getName(int index) {
		Temperature value = INDEX_CACHE.get(index);
		return (value != null) ? value : nothing;
	}

	/**
	 * @param name the name of a temperature, as in the table of the appearance
	 * @return the temperature with this name, nothing for an unknown name
	 */
	public static Temperature fromName(String name) {
		Temperature value = NAME_CACHE.get(name);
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
		listOfResultingKFCs.add(KnowledgeFact_Criterion.temperature);
		return listOfResultingKFCs;
	}

}
