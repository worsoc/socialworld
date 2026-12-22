/*
* Social World
* Copyright (C) 2015  Mathias Sikos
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


import org.socialworld.objects.properties.IWeapon;
import org.socialworld.tools.Generation;
import org.socialworld.tools.StringTupel;

/**
 * The main state of the humanoids (animal plan H1, 2026-12-22, renamed from StateHuman): the human-like beings
 * that speak (human, elf, dwarf ...), NOT the great apes. Its own content moved into add-on states: the talks into
 * StateTalk (animal plan H2, Humanoid is ISpeaking), the acquaintances into StateAcquaintance (H3, Humanoid is
 * ISocial), both 2026-12-22. It stays as the main state of the humanoids.
 *
 * @author Mathias Sikos
 *
 */
public class StateHumanoid extends StateAnimal {

	
	
	
	///////////////////////////////////////////////////////////////////////////////////////////
	////////////////////////////////	meta information    ///////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////
	
	private static StateHumanoid singletonDummyForGenerationTools;
	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
		} ;
	
	public static StateHumanoid getInstance(Generation calledFromGeneration) {
		if (singletonDummyForGenerationTools == null) {
			singletonDummyForGenerationTools = new StateHumanoid(calledFromGeneration);
		}
		return singletonDummyForGenerationTools;
	}
	
	protected StateHumanoid(Generation calledFromGeneration) {
		super(calledFromGeneration);
		listOfPropertyMetaInfo = super.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
	}


///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////    creating instance for simulation    //////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	
	public StateHumanoid() {
		super();
		
		

	}

	
	

///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    INVENTORY  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

/*	
	final public IWeapon getLeftHandWeapon() {
		return _getLeftHandWeapon();
	}
	
	final public IWeapon getRightHandWeapon() {
		return _getRightHandWeapon();
	}
*/

}
