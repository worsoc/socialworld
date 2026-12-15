/*
* Social World
* Copyright (C) 2020  Mathias Sikos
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

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.properties.IEnumProperty;
import org.socialworld.calculation.NoObject;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.conversation.Lexem;

public class KnowledgeProperty extends KnowledgeFact {

	private KnowledgeFact_Criterion criterion;
	private KnowledgeFact_Atoms atoms;

	// the result of an interpretation (concept M11, 7b.2 step 4e): a value list with the concluded enum value and the
	// certainty; translateToKnowledgeFactAtom makes an interpreted atom of it
	public static final String VALUE_NAME_INTERPRETATION_RESULT = "interpretation";
	public static final String VALUE_NAME_INTERPRETED_VALUE = "interpretedValue";
	public static final String VALUE_NAME_INTERPRETATION_CERTAINTY = "interpretationCertainty";

	/**
	 * The value an interpretation hands to the knowledge (M11 N2): the concluded enum value and its certainty.
	 *
	 * @param certainty 0 .. 100
	 */
	public static Value interpretationResult(IEnumProperty concluded, int certainty) {
		return interpretationResult(VALUE_NAME_INTERPRETATION_RESULT, concluded, certainty);
	}

	/** As interpretationResult, under the name of the value in the rule (build plan M11 N9). */
	public static Value interpretationResult(String name, IEnumProperty concluded, int certainty) {
		ValueArrayList pair = new ValueArrayList();
		pair.add(new Value(Type.enumProp, VALUE_NAME_INTERPRETED_VALUE, concluded));
		pair.add(new Value(Type.integer, VALUE_NAME_INTERPRETATION_CERTAINTY, certainty));
		return new Value(Type.valueList, name, pair);
	}
	
	public KnowledgeProperty(Value criterion, ValueArrayList values ) {
		KnowledgeFactAtom kfa;
		
		Object o = criterion.getObject(Type.integer);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("KnowledgeProperty.KnowledgeProperty > criterion: o (getObject(Type.integer)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
			this.criterion = KnowledgeFact_Criterion.nothing;
		}
		else {
			this.criterion = KnowledgeFact_Criterion.getName((int) o);
		}
		
		List<KnowledgeFactAtom> atoms = new ArrayList<KnowledgeFactAtom>();
		for (int index =  0; index < values.size(); index++) {
			kfa = translateToKnowledgeFactAtom(values.get(index));
			if (kfa == null) continue;
			atoms.add(kfa);
		}
		this.atoms = new KnowledgeFact_Atoms(atoms);
	}

	public KnowledgeProperty(KnowledgeFact_Criterion criterion, KnowledgeFact_Atoms atoms ) {
		this.criterion = criterion;
		this.atoms = atoms;
	}
	
	protected KnowledgeProperty(KnowledgeProperty original) {
		if (original != null) {
			this.criterion  = original.getCriterion();
			this.atoms = new KnowledgeFact_Atoms(original.getAtoms());
		}
	}
	
	@Override
	boolean isValid() {
		return this.atoms.isValid();
	}

	KnowledgeFact getCopy() {
		return new KnowledgeProperty(this);
	}
	
	List<KnowledgeFactAtom> getAtoms() {
		return atoms.getAtoms(); 
	}
	
	KnowledgeItemNotes removeNotes() {
		return atoms.removeNotes();
	}
	
	protected KnowledgeFact_Criterion getCriterion() {
		return criterion;
	}

	protected boolean isEqual(KnowledgeItem item) {
		if (item instanceof KnowledgeProperty) {
			KnowledgeProperty kp = (KnowledgeProperty)item;
			return this.criterion == kp.criterion && this.atoms.equals(kp.atoms);
		}
		return false;
	}
	
	
	protected KnowledgeFactAtom translateToKnowledgeFactAtom(Value value) {
		if (value.getType() == Type.valueList) return translateInterpretation(value);
		KnowledgeFactAtom result = null;
		Lexem lexem = translateToLexem(value);
		if (lexem != null) {
			result = new KnowledgeFactAtom(lexem);
		}
		return result;
	}

	/**
	 * The result of an interpretation (interpretationResult) becomes an interpreted atom (M11 N2).
	 *
	 * @return null if the value list is not such a result or the concluded value has no lexem
	 */
	private KnowledgeFactAtom translateInterpretation(Value value) {
		Object o = value.getObject(Type.valueList);
		if (!(o instanceof ValueArrayList)) return null;
		ValueArrayList pair = (ValueArrayList) o;
		// getValue gives a value nothing for a missing name: then translateToLexem gives null, getObject a NoObject
		Lexem lexem = translateToLexem(pair.getValue(VALUE_NAME_INTERPRETED_VALUE));
		Object c = pair.getValue(VALUE_NAME_INTERPRETATION_CERTAINTY).getObject(Type.integer);
		if (lexem == null || !(c instanceof Integer)) return null;
		return KnowledgeFactAtom.interpreted(lexem, (Integer) c);
	}

	protected Lexem translateToLexem(Value value) {
		Lexem result = null;
		
		Object o = value.getObject(Type.enumProp);
		if (o instanceof NoObject) {
			if (GlobalSwitches.OUTPUT_DEBUG_GETOBJECT) {
				System.out.println("KnowledgeProperty.translateToLexem > result: o (getObject(Type.enumProp)) is NoObject " + ((NoObject)o).getReason().toString() );
			}
		}
		else {
			if (o instanceof IEnumProperty) {
				IEnumProperty enumProp = (IEnumProperty) o;
				result = enumProp.getLexem();
			}
		}

		return result;
	}

	public String toString() {
		String output = "";
		output = output + criterion.toString() + ":" + atoms.toString();
		return output;
	}

}
