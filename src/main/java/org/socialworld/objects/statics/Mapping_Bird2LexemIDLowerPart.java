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
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognBird;

/**
 * The lower value of the lexem id of each class of the birds.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Bird2LexemIDLowerPart {

	private static Mapping_Bird2LexemIDLowerPart instance;

	public static Mapping_Bird2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Bird2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumBird, Integer> mapping = new EnumMap<>(EnumBird.class);

	public int get(EnumBird key) {
		if (key == EnumBird.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Bird2LexemIDLowerPart() {
		mapping.put(EnumBird.Palaeognathae, SognBird.LEXEMID_LOWERVALUE_PALAEOGNATHAE);
		mapping.put(EnumBird.Ostrich, SognBird.LEXEMID_LOWERVALUE_OSTRICH);
		mapping.put(EnumBird.Strisores, SognBird.LEXEMID_LOWERVALUE_STRISORES);
		mapping.put(EnumBird.Galloanserae, SognBird.LEXEMID_LOWERVALUE_GALLOANSERAE);
		mapping.put(EnumBird.Aequorlithornithes, SognBird.LEXEMID_LOWERVALUE_AEQUORLITHORNIHES);
		mapping.put(EnumBird.Stork, SognBird.LEXEMID_LOWERVALUE_STORK);
		mapping.put(EnumBird.Raptor, SognBird.LEXEMID_LOWERVALUE_RAPTOR);
		mapping.put(EnumBird.Accipitriformes, SognBird.LEXEMID_LOWERVALUE_ACCIPITRIFORMES);
		mapping.put(EnumBird.Strigiformes, SognBird.LEXEMID_LOWERVALUE_STRIGIFORMES);
		mapping.put(EnumBird.Falconiformes, SognBird.LEXEMID_LOWERVALUE_FALCONIFORMES);
		mapping.put(EnumBird.Coraciimorphae, SognBird.LEXEMID_LOWERVALUE_CORACIIMORPHAE);
		mapping.put(EnumBird.Columbaves, SognBird.LEXEMID_LOWERVALUE_COLUMBAVES);
		mapping.put(EnumBird.Otidimorphae, SognBird.LEXEMID_LOWERVALUE_OTIDIMORPHAE);
		mapping.put(EnumBird.Columbimorphae, SognBird.LEXEMID_LOWERVALUE_COLUMBIMORPHAE);
		mapping.put(EnumBird.Passeriformes, SognBird.LEXEMID_LOWERVALUE_PASSERIFORMES);
		mapping.put(EnumBird.Suboscines, SognBird.LEXEMID_LOWERVALUE_SUBOSCINES);
		mapping.put(EnumBird.Oscines, SognBird.LEXEMID_LOWERVALUE_OSCINES);
		mapping.put(EnumBird.Gruiformes, SognBird.LEXEMID_LOWERVALUE_GRUIFORMES);
		mapping.put(EnumBird.Psittaciformes, SognBird.LEXEMID_LOWERVALUE_PSITTACIFORMES);
	}
}
