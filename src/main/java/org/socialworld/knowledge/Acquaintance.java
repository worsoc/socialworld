/*
* Social World
* Copyright (C) 2014  Mathias Sikos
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
import org.socialworld.attributes.AttributeArray;
import org.socialworld.objects.concrete.animals.ISocial;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;

/**
 * Whom a social being knows (ISocial, animal plan H3, 2026-12-22): another social being. Until H3 only humanoids, i.e.
 * the human-like beings that speak (human, elf, dwarf ...), NOT the great apes.
 */
public class Acquaintance {
	private SimulationObject partner = NoSimulationObject.getObjectNothing();
	
	AttributeArray attributes = AttributeArray.getObjectNothing();
	
	public Acquaintance(ISocial partner){
		this.partner = (SimulationObject) partner;
		this.attributes = new AttributeArray(Acquaintance_Attribute.NUMBER_OF_ATTRIBUTES);
	}

	public Acquaintance(ISocial partner, AttributeArray attributes){
		this.partner = (SimulationObject) partner;
		this.attributes = attributes;
	}

	// copy constructor
	public Acquaintance (Acquaintance original) {
		this.partner = original.partner;
		this.attributes = new AttributeArray(original.attributes);
	}
	
	protected boolean isValid() {
		return (partner.isSimulationObject());
	}
	
	public boolean isAcquaintanceOf(ISocial partner) {
		return (partner == this.partner);
	}
	
	public boolean isAttributeValueGreaterThan(Acquaintance_Attribute attribute, int value) {
		if (attributes.get(attribute.getIndex()) > value) return true;
		else return false;
	}

	public boolean isAttributeValueLessThan(Acquaintance_Attribute attribute, int value) {
		if (attributes.get(attribute.getIndex()) < value) return true;
		else return false;
	}

	public boolean equals(Acquaintance b) {
		// we don't check the attributes!
		return this.partner == b.partner;
	}
}
