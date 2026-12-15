/*
* Social World
* Copyright (C) 2022  Mathias Sikos
* Written with the assistance of Claude (Anthropic), 2026
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.  
*
* or see http://www.gnu.org/licenses/gpl-2.0.html
*
*/
package org.socialworld.knowledge;

import java.util.ArrayList;
import java.util.List;

import org.socialworld.calculation.Value;
import org.socialworld.conversation.Lexem;

public class KnowledgeFactAtom {

	private KnowledgeFactAtom_Type type;
	
	private Value value = null;
	private Lexem lexem = null;
	
	private List<String> notes;
	
	// interpretation concept M11 D5 (2026-12-15): an interpreted atom is a conclusion of the being, not a perception;
	// its certainty says how well the image of the material fitted. A perceived atom has the certainty 100.
	public static final int CERTAINTY_PERCEIVED = 100;
	private boolean interpreted = false;
	private int certainty = CERTAINTY_PERCEIVED;
	
	private KnowledgeFactAtom(Value value) {
		this.type = KnowledgeFactAtom_Type.value;
		this.value = value;
		this.notes = new ArrayList<String>();
	}
	
	private KnowledgeFactAtom(Value value, String note) {
		this.type = KnowledgeFactAtom_Type.value;
		this.value = value;
		this.notes = new ArrayList<String>();
		this.notes.add(note);
	}
	
	private KnowledgeFactAtom(Value value, List<String> notes) {
		this.type = KnowledgeFactAtom_Type.value;
		this.value = value;
		this.notes = notes;
	}

	
	public KnowledgeFactAtom(Lexem lexem) {
		this.type = KnowledgeFactAtom_Type.lexem;
		this.lexem = lexem;
		this.notes = new ArrayList<String>();
	}
	
	public KnowledgeFactAtom(Lexem lexem, String note) {
		this.type = KnowledgeFactAtom_Type.lexem;
		this.lexem = lexem;
		this.notes = new ArrayList<String>();
		this.notes.add(note);
	}
	
	public KnowledgeFactAtom(Lexem lexem, List<String> notes) {
		this.type = KnowledgeFactAtom_Type.lexem;
		this.lexem = lexem;
		this.notes = notes;
	}

	/**
	 * An interpreted atom (M11 D5): the being concluded the lexem from what it perceived.
	 *
	 * @param certainty 0 .. 100, how well the image fitted; values outside are cut to the range
	 */
	public static KnowledgeFactAtom interpreted(Lexem lexem, int certainty) {
		KnowledgeFactAtom atom = new KnowledgeFactAtom(lexem);
		atom.interpreted = true;
		atom.certainty = Math.max(0, Math.min(CERTAINTY_PERCEIVED, certainty));
		return atom;
	}

	
	public KnowledgeFactAtom_Type getType() {
		return this.type;
	}
	
	public Value getValue() {
		return this.value;
	}

	public Lexem getLexem() {
		return this.lexem;
	}

	/** @return true if the atom is a conclusion of the being (M11 D5), false if it was perceived */
	public boolean isInterpreted() {
		return interpreted;
	}

	/** @return 0 .. 100; a perceived atom has CERTAINTY_PERCEIVED */
	public int getCertainty() {
		return certainty;
	}
	
	public boolean hasNotes() {
		return (notes.size() > 0);
	}
	
	public List<String> removeNotes() {
		List<String> notes = new ArrayList<String>(this.notes);
		this.notes.clear();
		return notes;
	}
	
	boolean equals(KnowledgeFactAtom b) {
		
		// !!! notes are ignored for checking whether two knowledge fact atoms are equal
		// !!! interpreted and certainty are ignored, too (M11 D5): the same value is the same knowledge
		
		boolean isEqual = (this.type == b.type);
		
		if (isEqual) {
			
			switch(this.type) {
			case value: 
				isEqual = this.value.equals(b.value); break;
			case lexem:
				isEqual = this.lexem.equals(b.lexem); break;
			default:
				isEqual = false;
				
			}
		}
		
		return isEqual;
	}

	public String toString() {
		String output = "";
		if (value == null && lexem == null) output = "(---)";
		else {
			output = output + "(" + type.toString() + ": ";
			switch (type) {
			case value:	
				output = output + (value == null ? "" : value.toString());
			case lexem:	
				output = output + (lexem == null ? "" : lexem.toString());
			}
			output = output + ")";
			if (interpreted) output = output + " (interpreted, certainty " + certainty + ")";
		}
		return output;
	}
		
}
