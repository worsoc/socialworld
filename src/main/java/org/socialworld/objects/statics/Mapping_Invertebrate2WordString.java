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

import org.socialworld.objects.enums.EnumInvertebrate;

/**
 * The word of each class of the invertebrates: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Invertebrate2WordString {

	private static Mapping_Invertebrate2WordString instance;

	public static Mapping_Invertebrate2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Invertebrate2WordString();
		}
		return instance;
	}

	private EnumMap<EnumInvertebrate, String> mapping = new EnumMap<>(EnumInvertebrate.class);

	public String get(EnumInvertebrate key) {
		if (key == EnumInvertebrate.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Invertebrate2WordString() {
		mapping.put(EnumInvertebrate.Spider, "spider");
		mapping.put(EnumInvertebrate.GardenSpider, "gardenSpider");
		mapping.put(EnumInvertebrate.HouseSpider, "houseSpider");
		mapping.put(EnumInvertebrate.WolfSpider, "wolfSpider");
		mapping.put(EnumInvertebrate.JumpingSpider, "jumpingSpider");
		mapping.put(EnumInvertebrate.WaterSpider, "waterSpider");
		mapping.put(EnumInvertebrate.CrabSpider, "crabSpider");
		mapping.put(EnumInvertebrate.Tarantula, "tarantula");
		mapping.put(EnumInvertebrate.Harvestman, "harvestman");
		mapping.put(EnumInvertebrate.BlackWidow, "blackWidow");
		mapping.put(EnumInvertebrate.Scorpion, "scorpion");
		mapping.put(EnumInvertebrate.YellowScorpion, "yellowScorpion");
		mapping.put(EnumInvertebrate.EmperorScorpion, "emperorScorpion");
		mapping.put(EnumInvertebrate.Deathstalker, "deathstalker");
		mapping.put(EnumInvertebrate.Tick, "tick");
		mapping.put(EnumInvertebrate.CastorBeanTick, "castorBeanTick");
		mapping.put(EnumInvertebrate.Mite, "mite");
		mapping.put(EnumInvertebrate.HarvestMite, "harvestMite");
		mapping.put(EnumInvertebrate.DustMite, "dustMite");
		mapping.put(EnumInvertebrate.Crustacean, "crab");
		mapping.put(EnumInvertebrate.Crayfish, "crayfish");
		mapping.put(EnumInvertebrate.Lobster, "lobster");
		mapping.put(EnumInvertebrate.SpinyLobster, "spinyLobster");
		mapping.put(EnumInvertebrate.ShoreCrab, "shoreCrab");
		mapping.put(EnumInvertebrate.HermitCrab, "hermitCrab");
		mapping.put(EnumInvertebrate.KingCrab, "kingCrab");
		mapping.put(EnumInvertebrate.Shrimp, "shrimp");
		mapping.put(EnumInvertebrate.Krill, "krill");
		mapping.put(EnumInvertebrate.Barnacle, "barnacle");
		mapping.put(EnumInvertebrate.WaterFlea, "waterFlea");
		mapping.put(EnumInvertebrate.Woodlouse, "woodlouse");
		mapping.put(EnumInvertebrate.RoughWoodlouse, "roughWoodlouse");
		mapping.put(EnumInvertebrate.Pillbug, "pillbug");
		mapping.put(EnumInvertebrate.Millipede, "millipede");
		mapping.put(EnumInvertebrate.Centipede, "centipede");
		mapping.put(EnumInvertebrate.Snail, "snail");
		mapping.put(EnumInvertebrate.RomanSnail, "romanSnail");
		mapping.put(EnumInvertebrate.Slug, "slug");
		mapping.put(EnumInvertebrate.GardenSnail, "gardenSnail");
		mapping.put(EnumInvertebrate.LeopardSlug, "leopardSlug");
		mapping.put(EnumInvertebrate.Whelk, "whelk");
		mapping.put(EnumInvertebrate.Periwinkle, "periwinkle");
		mapping.put(EnumInvertebrate.PurpleDyeMurex, "purpleDyeMurex");
		mapping.put(EnumInvertebrate.Cowrie, "cowrie");
		mapping.put(EnumInvertebrate.Bivalve, "shell");
		mapping.put(EnumInvertebrate.Mussel, "mussel");
		mapping.put(EnumInvertebrate.Oyster, "oyster");
		mapping.put(EnumInvertebrate.PearlMussel, "pearlMussel");
		mapping.put(EnumInvertebrate.Cockle, "cockle");
		mapping.put(EnumInvertebrate.Scallop, "scallop");
		mapping.put(EnumInvertebrate.Clam, "clam");
		mapping.put(EnumInvertebrate.Cephalopod, "squid");
		mapping.put(EnumInvertebrate.Cuttlefish, "cuttlefish");
		mapping.put(EnumInvertebrate.CommonSquid, "commonSquid");
		mapping.put(EnumInvertebrate.Octopus, "octopus");
		mapping.put(EnumInvertebrate.BlueRingedOctopus, "blueRingedOctopus");
		mapping.put(EnumInvertebrate.Nautilus, "nautilus");
		mapping.put(EnumInvertebrate.Worm, "worm");
		mapping.put(EnumInvertebrate.Earthworm, "earthworm");
		mapping.put(EnumInvertebrate.Lugworm, "lugworm");
		mapping.put(EnumInvertebrate.Leech, "leech");
		mapping.put(EnumInvertebrate.HorseLeech, "horseLeech");
		mapping.put(EnumInvertebrate.Tapeworm, "tapeworm");
		mapping.put(EnumInvertebrate.Roundworm, "roundworm");
		mapping.put(EnumInvertebrate.Trichina, "trichina");
		mapping.put(EnumInvertebrate.LiverFluke, "liverFluke");
		mapping.put(EnumInvertebrate.Cnidarian, "jellyfish");
		mapping.put(EnumInvertebrate.MoonJellyfish, "moonJellyfish");
		mapping.put(EnumInvertebrate.PortugueseManOWar, "portugueseManOWar");
		mapping.put(EnumInvertebrate.BoxJellyfish, "boxJellyfish");
		mapping.put(EnumInvertebrate.LionsManeJellyfish, "lionsManeJellyfish");
		mapping.put(EnumInvertebrate.RedCoral, "redCoral");
		mapping.put(EnumInvertebrate.BrainCoral, "brainCoral");
		mapping.put(EnumInvertebrate.SeaAnemone, "seaAnemone");
		mapping.put(EnumInvertebrate.FreshwaterPolyp, "freshwaterPolyp");
		mapping.put(EnumInvertebrate.Echinoderm, "starfish");
		mapping.put(EnumInvertebrate.CommonStarfish, "commonStarfish");
		mapping.put(EnumInvertebrate.SeaUrchin, "seaUrchin");
		mapping.put(EnumInvertebrate.SeaCucumber, "seaCucumber");
		mapping.put(EnumInvertebrate.Sponge, "sponge");
		mapping.put(EnumInvertebrate.BathSponge, "bathSponge");
		mapping.put(EnumInvertebrate.Tardigrade, "tardigrade");
		mapping.put(EnumInvertebrate.CombJelly, "combJelly");
	}
}
