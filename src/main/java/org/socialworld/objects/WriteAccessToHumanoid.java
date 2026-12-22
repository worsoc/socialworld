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
package org.socialworld.objects;


import org.socialworld.knowledge.Acquaintance;
import org.socialworld.knowledge.KnowledgeElement;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.objects.access.HiddenSimulationObject;

public class WriteAccessToHumanoid extends WriteAccessToAnimal {

	private  Humanoid humanoid;
	private  StateHumanoid	humanoidState;
	
	public WriteAccessToHumanoid(Humanoid humanoid, StateHumanoid state) {
		super(humanoid, state);
		this.humanoid = humanoid;
		this.humanoidState = state;
	}

	// the talk (setTalks, addSentence, addAnswer, addFactsFromSentence, setLastSaidSentence) is written via
	// WriteAccessToAnimal into StateTalk since animal plan H2 (2026-12-22)

	public HiddenHumanoid getMeHidden(GrantedAccessToProperty properties[]) {
		return new HiddenHumanoid(this, properties);
	}



	

	

	public int addKnowledgeElement(KnowledgeElement knowledgeElement, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.knowledge)) {
				humanoidState.addKnowledgeElement(knowledgeElement, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int addAcquaintance(Acquaintance acquaintance, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.acquaintance)) {
				humanoidState.addAcquaintance(acquaintance, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	

}
