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
package org.socialworld.objects.concrete.animals;

import org.socialworld.attributes.PropertyName;
import org.socialworld.objects.Animal;
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.objects.enums.EnumMythicalCreature;
import org.socialworld.objects.statics.Mapping_MythicalCreature2LexemIDLowerPart;

/**
 * The mythical creatures (praefix 640): the class above their groups, orders and species.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 * To give the class code of its own, mark it @ModifiedByDeveloper: the generator leaves it alone then.
 */
public abstract class MythicalCreature extends Animal {

	private static PropertyName[] usedStateAppearanceColourPropertyNames = new PropertyName[] {
			PropertyName.stateAppearance_colourHead,
			PropertyName.stateAppearance_colourBreast,
			PropertyName.stateAppearance_colourBack,
			PropertyName.stateAppearance_colourTail,
			PropertyName.stateAppearance_colourLegs,
			PropertyName.stateAppearance_colourArms
	};

	protected EnumMythicalCreature belongsTo;

	public MythicalCreature() {
		super();
		setBaseSimObjEnum(EnumBaseSimObj.MythicalCreature);
	}

	@Override
	protected final int getLexemIdLowPart() {
		return Mapping_MythicalCreature2LexemIDLowerPart.getInstance().get(belongsTo);
	}

	public PropertyName[] getUsedStateAppearanceColourPropertyNames() {
		return usedStateAppearanceColourPropertyNames;
	}
}
