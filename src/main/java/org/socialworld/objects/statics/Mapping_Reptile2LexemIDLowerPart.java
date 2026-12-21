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
package org.socialworld.objects.statics;

import java.util.EnumMap;

import org.socialworld.Constants;
import org.socialworld.objects.enums.EnumReptile;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognReptile;

/**
 * The lower value of the lexem id of each class of the reptiles.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Reptile2LexemIDLowerPart {

	private static Mapping_Reptile2LexemIDLowerPart instance;

	public static Mapping_Reptile2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Reptile2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumReptile, Integer> mapping = new EnumMap<>(EnumReptile.class);

	public int get(EnumReptile key) {
		if (key == EnumReptile.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Reptile2LexemIDLowerPart() {
		mapping.put(EnumReptile.Snake, SognReptile.LEXEMID_LOWERVALUE_SNAKE);
		mapping.put(EnumReptile.GrassSnake, SognReptile.LEXEMID_LOWERVALUE_GRASS_SNAKE);
		mapping.put(EnumReptile.SmoothSnake, SognReptile.LEXEMID_LOWERVALUE_SMOOTH_SNAKE);
		mapping.put(EnumReptile.AesculapianSnake, SognReptile.LEXEMID_LOWERVALUE_AESCULAPIAN_SNAKE);
		mapping.put(EnumReptile.DiceSnake, SognReptile.LEXEMID_LOWERVALUE_DICE_SNAKE);
		mapping.put(EnumReptile.Adder, SognReptile.LEXEMID_LOWERVALUE_ADDER);
		mapping.put(EnumReptile.AspViper, SognReptile.LEXEMID_LOWERVALUE_ASP_VIPER);
		mapping.put(EnumReptile.HornedViper, SognReptile.LEXEMID_LOWERVALUE_HORNED_VIPER);
		mapping.put(EnumReptile.Python, SognReptile.LEXEMID_LOWERVALUE_PYTHON);
		mapping.put(EnumReptile.BoaConstrictor, SognReptile.LEXEMID_LOWERVALUE_BOA_CONSTRICTOR);
		mapping.put(EnumReptile.Anaconda, SognReptile.LEXEMID_LOWERVALUE_ANACONDA);
		mapping.put(EnumReptile.Cobra, SognReptile.LEXEMID_LOWERVALUE_COBRA);
		mapping.put(EnumReptile.BlackMamba, SognReptile.LEXEMID_LOWERVALUE_BLACK_MAMBA);
		mapping.put(EnumReptile.CoralSnake, SognReptile.LEXEMID_LOWERVALUE_CORAL_SNAKE);
		mapping.put(EnumReptile.Lizard, SognReptile.LEXEMID_LOWERVALUE_LIZARD);
		mapping.put(EnumReptile.SandLizard, SognReptile.LEXEMID_LOWERVALUE_SAND_LIZARD);
		mapping.put(EnumReptile.WallLizard, SognReptile.LEXEMID_LOWERVALUE_WALL_LIZARD);
		mapping.put(EnumReptile.GreenLizard, SognReptile.LEXEMID_LOWERVALUE_GREEN_LIZARD);
		mapping.put(EnumReptile.CommonLizard, SognReptile.LEXEMID_LOWERVALUE_COMMON_LIZARD);
		mapping.put(EnumReptile.Gecko, SognReptile.LEXEMID_LOWERVALUE_GECKO);
		mapping.put(EnumReptile.Iguana, SognReptile.LEXEMID_LOWERVALUE_IGUANA);
		mapping.put(EnumReptile.MonitorLizard, SognReptile.LEXEMID_LOWERVALUE_MONITOR_LIZARD);
		mapping.put(EnumReptile.KomodoDragon, SognReptile.LEXEMID_LOWERVALUE_KOMODO_DRAGON);
		mapping.put(EnumReptile.SlowWorm, SognReptile.LEXEMID_LOWERVALUE_SLOW_WORM);
		mapping.put(EnumReptile.Chameleon, SognReptile.LEXEMID_LOWERVALUE_CHAMELEON);
		mapping.put(EnumReptile.Turtle, SognReptile.LEXEMID_LOWERVALUE_TURTLE);
		mapping.put(EnumReptile.Tortoise, SognReptile.LEXEMID_LOWERVALUE_TORTOISE);
		mapping.put(EnumReptile.GiantTortoise, SognReptile.LEXEMID_LOWERVALUE_GIANT_TORTOISE);
		mapping.put(EnumReptile.PondTurtle, SognReptile.LEXEMID_LOWERVALUE_POND_TURTLE);
		mapping.put(EnumReptile.LoggerheadTurtle, SognReptile.LEXEMID_LOWERVALUE_LOGGERHEAD_TURTLE);
		mapping.put(EnumReptile.GreenSeaTurtle, SognReptile.LEXEMID_LOWERVALUE_GREEN_SEA_TURTLE);
		mapping.put(EnumReptile.LeatherbackTurtle, SognReptile.LEXEMID_LOWERVALUE_LEATHERBACK_TURTLE);
		mapping.put(EnumReptile.Crocodile, SognReptile.LEXEMID_LOWERVALUE_CROCODILE);
		mapping.put(EnumReptile.NileCrocodile, SognReptile.LEXEMID_LOWERVALUE_NILE_CROCODILE);
		mapping.put(EnumReptile.SaltwaterCrocodile, SognReptile.LEXEMID_LOWERVALUE_SALTWATER_CROCODILE);
		mapping.put(EnumReptile.Alligator, SognReptile.LEXEMID_LOWERVALUE_ALLIGATOR);
		mapping.put(EnumReptile.Caiman, SognReptile.LEXEMID_LOWERVALUE_CAIMAN);
		mapping.put(EnumReptile.Gharial, SognReptile.LEXEMID_LOWERVALUE_GHARIAL);
	}
}
