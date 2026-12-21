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

import org.socialworld.objects.enums.EnumReptile;

/**
 * The word of each class of the reptiles: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Reptile2WordString {

	private static Mapping_Reptile2WordString instance;

	public static Mapping_Reptile2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Reptile2WordString();
		}
		return instance;
	}

	private EnumMap<EnumReptile, String> mapping = new EnumMap<>(EnumReptile.class);

	public String get(EnumReptile key) {
		if (key == EnumReptile.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Reptile2WordString() {
		mapping.put(EnumReptile.Snake, "snake");
		mapping.put(EnumReptile.GrassSnake, "grassSnake");
		mapping.put(EnumReptile.SmoothSnake, "smoothSnake");
		mapping.put(EnumReptile.AesculapianSnake, "aesculapianSnake");
		mapping.put(EnumReptile.DiceSnake, "diceSnake");
		mapping.put(EnumReptile.Adder, "adder");
		mapping.put(EnumReptile.AspViper, "aspViper");
		mapping.put(EnumReptile.HornedViper, "hornedViper");
		mapping.put(EnumReptile.Python, "python");
		mapping.put(EnumReptile.BoaConstrictor, "boaConstrictor");
		mapping.put(EnumReptile.Anaconda, "anaconda");
		mapping.put(EnumReptile.Cobra, "cobra");
		mapping.put(EnumReptile.BlackMamba, "blackMamba");
		mapping.put(EnumReptile.CoralSnake, "coralSnake");
		mapping.put(EnumReptile.Lizard, "lizard");
		mapping.put(EnumReptile.SandLizard, "sandLizard");
		mapping.put(EnumReptile.WallLizard, "wallLizard");
		mapping.put(EnumReptile.GreenLizard, "greenLizard");
		mapping.put(EnumReptile.CommonLizard, "commonLizard");
		mapping.put(EnumReptile.Gecko, "gecko");
		mapping.put(EnumReptile.Iguana, "iguana");
		mapping.put(EnumReptile.MonitorLizard, "monitorLizard");
		mapping.put(EnumReptile.KomodoDragon, "komodoDragon");
		mapping.put(EnumReptile.SlowWorm, "slowWorm");
		mapping.put(EnumReptile.Chameleon, "chameleon");
		mapping.put(EnumReptile.Turtle, "turtle");
		mapping.put(EnumReptile.Tortoise, "tortoise");
		mapping.put(EnumReptile.GiantTortoise, "giantTortoise");
		mapping.put(EnumReptile.PondTurtle, "pondTurtle");
		mapping.put(EnumReptile.LoggerheadTurtle, "loggerheadTurtle");
		mapping.put(EnumReptile.GreenSeaTurtle, "greenSeaTurtle");
		mapping.put(EnumReptile.LeatherbackTurtle, "leatherbackTurtle");
		mapping.put(EnumReptile.Crocodile, "crocodile");
		mapping.put(EnumReptile.NileCrocodile, "nileCrocodile");
		mapping.put(EnumReptile.SaltwaterCrocodile, "saltwaterCrocodile");
		mapping.put(EnumReptile.Alligator, "alligator");
		mapping.put(EnumReptile.Caiman, "caiman");
		mapping.put(EnumReptile.Gharial, "gharial");
	}
}
