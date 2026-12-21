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

import org.socialworld.objects.enums.EnumFish;

/**
 * The word of each class of the fish: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Fish2WordString {

	private static Mapping_Fish2WordString instance;

	public static Mapping_Fish2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Fish2WordString();
		}
		return instance;
	}

	private EnumMap<EnumFish, String> mapping = new EnumMap<>(EnumFish.class);

	public String get(EnumFish key) {
		if (key == EnumFish.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Fish2WordString() {
		mapping.put(EnumFish.CoarseFish, "coarseFish");
		mapping.put(EnumFish.Carp, "carp");
		mapping.put(EnumFish.Tench, "tench");
		mapping.put(EnumFish.Bream, "bream");
		mapping.put(EnumFish.Roach, "roach");
		mapping.put(EnumFish.Barbel, "barbel");
		mapping.put(EnumFish.Chub, "chub");
		mapping.put(EnumFish.Gudgeon, "gudgeon");
		mapping.put(EnumFish.Rudd, "rudd");
		mapping.put(EnumFish.Goldfish, "goldfish");
		mapping.put(EnumFish.PredatoryFish, "predatoryFish");
		mapping.put(EnumFish.Pike, "pike");
		mapping.put(EnumFish.Perch, "perch");
		mapping.put(EnumFish.Zander, "zander");
		mapping.put(EnumFish.Ruffe, "ruffe");
		mapping.put(EnumFish.WelsCatfish, "welsCatfish");
		mapping.put(EnumFish.Burbot, "burbot");
		mapping.put(EnumFish.GameFish, "gameFish");
		mapping.put(EnumFish.Salmon, "salmon");
		mapping.put(EnumFish.BrownTrout, "brownTrout");
		mapping.put(EnumFish.Grayling, "grayling");
		mapping.put(EnumFish.ArcticChar, "arcticChar");
		mapping.put(EnumFish.Whitefish, "whitefish");
		mapping.put(EnumFish.Sturgeon, "sturgeon");
		mapping.put(EnumFish.Sterlet, "sterlet");
		mapping.put(EnumFish.Eel, "eel");
		mapping.put(EnumFish.EuropeanEel, "europeanEel");
		mapping.put(EnumFish.Lamprey, "lamprey");
		mapping.put(EnumFish.SeaLamprey, "seaLamprey");
		mapping.put(EnumFish.MorayEel, "morayEel");
		mapping.put(EnumFish.ShoalFish, "shoalFish");
		mapping.put(EnumFish.Herring, "herring");
		mapping.put(EnumFish.Sardine, "sardine");
		mapping.put(EnumFish.HerringShoal, "herringShoal");
		mapping.put(EnumFish.Sprat, "sprat");
		mapping.put(EnumFish.Anchovy, "anchovy");
		mapping.put(EnumFish.Shad, "shad");
		mapping.put(EnumFish.Mackerel, "mackerel");
		mapping.put(EnumFish.HorseMackerel, "horseMackerel");
		mapping.put(EnumFish.Garfish, "garfish");
		mapping.put(EnumFish.GroundFish, "groundFish");
		mapping.put(EnumFish.Cod, "cod");
		mapping.put(EnumFish.Haddock, "haddock");
		mapping.put(EnumFish.Pollock, "pollock");
		mapping.put(EnumFish.Whiting, "whiting");
		mapping.put(EnumFish.Hake, "hake");
		mapping.put(EnumFish.Plaice, "plaice");
		mapping.put(EnumFish.Flounder, "flounder");
		mapping.put(EnumFish.Sole, "sole");
		mapping.put(EnumFish.Turbot, "turbot");
		mapping.put(EnumFish.Halibut, "halibut");
		mapping.put(EnumFish.Monkfish, "monkfish");
		mapping.put(EnumFish.BigFish, "bigFish");
		mapping.put(EnumFish.Tuna, "tuna");
		mapping.put(EnumFish.Bonito, "bonito");
		mapping.put(EnumFish.Swordfish, "swordfish");
		mapping.put(EnumFish.Marlin, "marlin");
		mapping.put(EnumFish.Sailfish, "sailfish");
		mapping.put(EnumFish.Shark, "shark");
		mapping.put(EnumFish.BlueShark, "blueShark");
		mapping.put(EnumFish.BaskingShark, "baskingShark");
		mapping.put(EnumFish.GreatWhiteShark, "greatWhiteShark");
		mapping.put(EnumFish.HammerheadShark, "hammerheadShark");
		mapping.put(EnumFish.SpinyDogfish, "spinyDogfish");
		mapping.put(EnumFish.WhaleShark, "whaleShark");
		mapping.put(EnumFish.ThornbackRay, "thornbackRay");
		mapping.put(EnumFish.ElectricRay, "electricRay");
		mapping.put(EnumFish.MantaRay, "mantaRay");
		mapping.put(EnumFish.Stingray, "stingray");
		mapping.put(EnumFish.ExoticFish, "exoticFish");
		mapping.put(EnumFish.Piranha, "piranha");
		mapping.put(EnumFish.Pufferfish, "pufferfish");
		mapping.put(EnumFish.Clownfish, "clownfish");
		mapping.put(EnumFish.Seahorse, "seahorse");
		mapping.put(EnumFish.FlyingFish, "flyingFish");
		mapping.put(EnumFish.ElectricEel, "electricEel");
		mapping.put(EnumFish.OceanSunfish, "oceanSunfish");
	}
}
