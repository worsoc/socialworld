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
package org.socialworld.calculation;


/**
 * The enumeration Type lists the data types of a value (Value) in the calculation core:
 * simple types (integer, longinteger, floatingpoint, string, bool), vector and time,
 * simulation types (actionType, actionMode, attributeArray, event, action, simulationObject),
 * property types (simPropName, simObjProp, eventProp, actionProp, enumProp),
 * language and knowledge types (lexem, relation, knowledgeElement, knowledgeSource, knowledgeAtom, answer),
 * the list of values (valueList), a general object and nothing.
 *
 * Every value has exactly one type. Value.getObject(Type) uses it to check and convert the object.
 * Expressions and functions use it to check their arguments and results.
 * The index with the prefix (getIndexWithSWTPraefix()) is used in the meta information of properties.
 */
public enum Type {
	nothing(0),
	integer(1), longinteger(2), floatingpoint(3),
	string(11),
	bool(21),
	vector(31), 
	time(41),
	actionType(51), actionMode(52),
	attributeArray(61),
	event(71),
	action(81),
	simulationObject(91),
	simPropName(101), simObjProp(102), eventProp(103), actionProp(104),
	lexem(111), relation(112),
	knowledgeElement(121), knowledgeSource(122), knowledgeAtom(123),
	answer(131),
	enumProp(1001),
	valueList(8888), /* ValueArrayList */
	object(9999);

	private static final java.util.Map<String, Type> NAME_CACHE;

	static {
	    java.util.Map<String, Type> cache = new java.util.HashMap<>();
	    for (Type t : Type.values()) {
	        cache.put(t.name().toLowerCase(), t);
	    }
	    NAME_CACHE = java.util.Collections.unmodifiableMap(cache);
	}

	private int index;

	private Type(int index) {
		this.index = index;
	}
	
	/**
	 * The method returns the index of the type.
	 * 
	 * @return type's index
	 */
	public int getIndex() {
		return index;
	}
	
	/**
	 * The method returns the type name which belongs to the parameter
	 * type index.
	 * 
	 * @param index
	 *            type index
	 * @return type name
	 */
	public static Type getName(int index) {
		for (Type type : Type.values())
			if (type.index == index)
				return type;
		return null;
	}	
	

	public boolean isAllowedAsKnowledgeValue() {
		
		switch (this){
			case integer: return true;
			case longinteger: return true;
			case floatingpoint: return true;
			case string: return true;
			case vector: return true;
			case bool: return true;
			case actionType: return true;
			case actionMode: return true;
			case time: return true;
			case simulationObject: return true;
			
			default:return false;
		}
	}
	
	public String getIndexWithSWTPraefix() {
			return "SWType_" + getIndex();
	
		
	}
	
	public static Type getTypeForSWTPraefixedName(String preafixdName) {
		
		if (preafixdName.startsWith("SWType_")) {
			int index = (int) Integer.parseInt(preafixdName.substring(7)); 
			return getName(index);
		}
		else {
			return Type.nothing;
		}
	}

	public static Type fromName(String name) {
	    if (name == null || name.isEmpty()) return Type.nothing;
	    
	    Type found = NAME_CACHE.get(name.toLowerCase().trim());
	    
	    return (found != null) ? found : Type.nothing; // never return null!
	}
	

}
