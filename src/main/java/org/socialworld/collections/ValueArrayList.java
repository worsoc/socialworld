/*
 * Social World
 * Copyright (C) 2020  Mathias Sikos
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
package org.socialworld.collections;

import java.util.ArrayList;
import java.util.List;

import org.socialworld.calculation.IObjectReceiver;
import org.socialworld.calculation.IObjectSender;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.core.IAccessToken;

/**
 * The class ValueArrayList is a list of values (Value).
 * It is the argument list of expressions and functions and the parameter list of events and performers.
 *
 * Values can be found by position, by name (findValue(), getValue(String)), by the beginning of the name
 * or by type and occurrence. If a value is not found, the "nothing" value is returned instead of null.
 *
 * The list can be sent to a receiver as an object (IObjectSender).
 * EMPTY_ARGUMENTS is a shared empty list for calls without arguments; it must not be changed.
 * withPreFilledNothing() creates a list of a given size filled with "nothing" values, for setting values by index.
 */
public class ValueArrayList implements IObjectSender{

	public static final ValueArrayList EMPTY_ARGUMENTS = new ValueArrayList(0);
	private static ValueArrayList objectNothing;
	
	public static ValueArrayList getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new ValueArrayList();
		}
		return objectNothing;
	}

	private List<Value> values;
	private Value nothing;
	
	public ValueArrayList() {
		this.values = new ArrayList<Value>();
		this.nothing = Value.getValueNothing();
	}
	
	public ValueArrayList(List values, Type type) {
		this.values = new ArrayList<Value>();
		for (int i = 0; i < values.size(); i++) {
			add(new Value(type, values.get(i)));
		}
		this.nothing = Value.getValueNothing();
	}
	
	public ValueArrayList(ValueArrayList original) {
	    this.values = new ArrayList<Value>();
	    this.nothing = Value.getValueNothing();
	    if (original != null) {
	        this.addAll(original); // Übernimmt flach dieselben Referenzen pfeilschnell
	    }
	}
	
	private ValueArrayList(int size) {
		
		this.values = new ArrayList<Value>();
		this.nothing = Value.getValueNothing();
		
		for (int i = 0; i < size; i++) {
			values.add(nothing);
		}
	}
	
   public static ValueArrayList withPreFilledNothing(int size) {
        return new ValueArrayList(size);
    }

	public int size() {
		return values.size();
	}
	
	public void add(Value value) {
		if (this == EMPTY_ARGUMENTS || this == objectNothing) {
			throw new UnsupportedOperationException("Modifikation auf EMPTY_ARGUMENTS oder objectNothing ist nicht erlaubt.");
		}
		values.add(value);
	}
	
	/**
	 * Fügt alle Elemente einer anderen ValueArrayList allokationsfrei und 
	 * pfeilschnell über eine indexbasierte Schleife hinzu.
	 * 
	 * @param other Die andere ValueArrayList, deren Werte kopiert werden sollen.
	 */
	public void addAll(ValueArrayList other) {
		if (this == EMPTY_ARGUMENTS || this == objectNothing) {
			throw new UnsupportedOperationException("Modifikation auf EMPTY_ARGUMENTS oder objectNothing ist nicht erlaubt.");
		}
		if (other != null) {
			int otherSize = other.size();
			// Indexbasierte Schleife verhindert die versteckte Instanziierung 
			// von Iteratoren auf dem Heap!
			for (int i = 0; i < otherSize; i++) {
				this.values.add(other.get(i));
			}
		}
	}

	public void set(int index, Value value) {
		if (this == EMPTY_ARGUMENTS || this == objectNothing) {
			throw new UnsupportedOperationException("Modifikation auf EMPTY_ARGUMENTS oder objectNothing ist nicht erlaubt.");
		}
		values.set(index, value);
	}

	public Value get(int index) {
		return values.get(index);
	}

	public int findValue(String name) {
		
		int argumentsCount;
		int index;
		
		argumentsCount = size();
		
		for (index = 0; index < argumentsCount; index++) {
			if (get(index).getName().equals(name)) return index;
		}
		
		return -1;

	}

	public int findValueNameStartingWith(String nameStartingWith) {
		
		int argumentsCount;
		int index;
		
		String name;
		argumentsCount = size();
		
		for (index = 0; index < argumentsCount; index++) {
			name = get(index).getName();
			if (name.indexOf(nameStartingWith) == 0) return index;
		}
		
		return -1;

	}

	public Value getValue(String name) {
		
		int argumentsCount;
		int index;
		Value value;
		
		argumentsCount = size();
		
		for (index = 0; index < argumentsCount; index++) {
			value = get(index);
			if (value.getName().equals(name)) return value;
		}
		
		return nothing;

	}

	public Value getValue(Type type, int wantedOccurence) {
		
		int argumentsCount;
		int occurence;
		Value value;
		
		argumentsCount = size();
		occurence = 0;
		
		for (int index = 0; index < argumentsCount; index++) {
			value = get(index);
			if (value.getType() == type) {
				occurence++;
				if (occurence == wantedOccurence) {
					return value;
				}
			}
		}
		return nothing;
	}
	
	public void clear() {
		int currentSize = this.values.size();
		if (currentSize > 0) {
			this.values.clear(); 
		}
	}

	
///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////implementing IObjectSender ///////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public int sendYourselfTo(IObjectReceiver receiver, int requestID) {
		return receiver.receiveObject(requestID, this);
	}
	public int sendYourselfTo(IAccessToken token, IObjectReceiver receiver, int requestID) {
		return receiver.receiveObject(requestID, this);
	}
	
	public IObjectSender copy() {
		return this;
	}
	
}
