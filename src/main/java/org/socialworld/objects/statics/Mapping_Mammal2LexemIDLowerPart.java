/*
* Social World
* Copyright (C) 2023  Mathias Sikos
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
package org.socialworld.objects.statics;

import java.util.EnumMap;

import org.socialworld.Constants;
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognMammal;

/**
 * The lower value of the lexem id of each class of the mammals.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Mammal2LexemIDLowerPart {

	private static Mapping_Mammal2LexemIDLowerPart instance;

	public static Mapping_Mammal2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Mammal2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumMammal, Integer> mapping = new EnumMap<>(EnumMammal.class);

	public int get(EnumMammal key) {
		if (key == EnumMammal.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Mammal2LexemIDLowerPart() {
		mapping.put(EnumMammal.Primate, SognMammal.LEXEMID_LOWERVALUE_PRIMATE);
		mapping.put(EnumMammal.Human, SognMammal.LEXEMID_LOWERVALUE_HUMAN);
		mapping.put(EnumMammal.Dog, SognMammal.LEXEMID_LOWERVALUE_DOG);
		mapping.put(EnumMammal.Husky, SognMammal.LEXEMID_LOWERVALUE_HUSKY);
		mapping.put(EnumMammal.Chihuahua, SognMammal.LEXEMID_LOWERVALUE_CHIHUAHUA);
	}
}
