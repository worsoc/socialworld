/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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

import org.socialworld.objects.enums.EnumBird;

/**
 * The word of each class of the birds: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Bird2WordString {

	private static Mapping_Bird2WordString instance;

	public static Mapping_Bird2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Bird2WordString();
		}
		return instance;
	}

	private EnumMap<EnumBird, String> mapping = new EnumMap<>(EnumBird.class);

	public String get(EnumBird key) {
		if (key == EnumBird.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Bird2WordString() {
		mapping.put(EnumBird.Palaeognathae, "ratite");
		mapping.put(EnumBird.Ostrich, "ostrich");
		mapping.put(EnumBird.Kiwi, "kiwi");
		mapping.put(EnumBird.Emu, "emu");
		mapping.put(EnumBird.Cassowary, "cassowary");
		mapping.put(EnumBird.Rhea, "rhea");
		mapping.put(EnumBird.Strisores, "STRISORES");
		mapping.put(EnumBird.Swift, "swift");
		mapping.put(EnumBird.Hummingbird, "hummingbird");
		mapping.put(EnumBird.AlpineSwift, "alpineSwift");
		mapping.put(EnumBird.Nightjar, "nightjar");
		mapping.put(EnumBird.Galloanserae, "fowl");
		mapping.put(EnumBird.Chicken, "chicken");
		mapping.put(EnumBird.Pheasant, "pheasant");
		mapping.put(EnumBird.Turkey, "turkey");
		mapping.put(EnumBird.Peafowl, "peafowl");
		mapping.put(EnumBird.Quail, "quail");
		mapping.put(EnumBird.Partridge, "partridge");
		mapping.put(EnumBird.BlackGrouse, "blackGrouse");
		mapping.put(EnumBird.Capercaillie, "capercaillie");
		mapping.put(EnumBird.GuineaFowl, "guineaFowl");
		mapping.put(EnumBird.Mallard, "mallard");
		mapping.put(EnumBird.GreylagGoose, "greylagGoose");
		mapping.put(EnumBird.MuteSwan, "muteSwan");
		mapping.put(EnumBird.Teal, "teal");
		mapping.put(EnumBird.Eider, "eider");
		mapping.put(EnumBird.WhooperSwan, "whooperSwan");
		mapping.put(EnumBird.BarnacleGoose, "barnacleGoose");
		mapping.put(EnumBird.Aequorlithornithes, "waterbird");
		mapping.put(EnumBird.Stork, "stork");
		mapping.put(EnumBird.BlackStork, "blackStork");
		mapping.put(EnumBird.GreyHeron, "greyHeron");
		mapping.put(EnumBird.Spoonbill, "spoonbill");
		mapping.put(EnumBird.Bittern, "bittern");
		mapping.put(EnumBird.Pelican, "pelican");
		mapping.put(EnumBird.Cormorant, "cormorant");
		mapping.put(EnumBird.Gannet, "gannet");
		mapping.put(EnumBird.HerringGull, "herringGull");
		mapping.put(EnumBird.Lapwing, "lapwing");
		mapping.put(EnumBird.Oystercatcher, "oystercatcher");
		mapping.put(EnumBird.Curlew, "curlew");
		mapping.put(EnumBird.Snipe, "snipe");
		mapping.put(EnumBird.Woodcock, "woodcock");
		mapping.put(EnumBird.Puffin, "puffin");
		mapping.put(EnumBird.CommonTern, "commonTern");
		mapping.put(EnumBird.BlackHeadedGull, "blackHeadedGull");
		mapping.put(EnumBird.EmperorPenguin, "emperorPenguin");
		mapping.put(EnumBird.Flamingo, "flamingo");
		mapping.put(EnumBird.Loon, "loon");
		mapping.put(EnumBird.GreatCrestedGrebe, "greatCrestedGrebe");
		mapping.put(EnumBird.Raptor, "birdOfPrey");
		mapping.put(EnumBird.Accipitriformes, "hawk");
		mapping.put(EnumBird.GoldenEagle, "goldenEagle");
		mapping.put(EnumBird.Buzzard, "buzzard");
		mapping.put(EnumBird.GriffonVulture, "griffonVulture");
		mapping.put(EnumBird.RedKite, "redKite");
		mapping.put(EnumBird.Goshawk, "goshawk");
		mapping.put(EnumBird.Sparrowhawk, "sparrowhawk");
		mapping.put(EnumBird.MarshHarrier, "marshHarrier");
		mapping.put(EnumBird.Osprey, "osprey");
		mapping.put(EnumBird.WhiteTailedEagle, "whiteTailedEagle");
		mapping.put(EnumBird.BeardedVulture, "beardedVulture");
		mapping.put(EnumBird.Strigiformes, "owl");
		mapping.put(EnumBird.BarnOwl, "barnOwl");
		mapping.put(EnumBird.EagleOwl, "eagleOwl");
		mapping.put(EnumBird.TawnyOwl, "tawnyOwl");
		mapping.put(EnumBird.LittleOwl, "littleOwl");
		mapping.put(EnumBird.LongEaredOwl, "longEaredOwl");
		mapping.put(EnumBird.SnowyOwl, "snowyOwl");
		mapping.put(EnumBird.Falconiformes, "falcon");
		mapping.put(EnumBird.PeregrineFalcon, "peregrineFalcon");
		mapping.put(EnumBird.Kestrel, "kestrel");
		mapping.put(EnumBird.Gyrfalcon, "gyrfalcon");
		mapping.put(EnumBird.Merlin, "merlin");
		mapping.put(EnumBird.Hobby, "hobby");
		mapping.put(EnumBird.Coraciimorphae, "CORACIIMORPHAE");
		mapping.put(EnumBird.GreatSpottedWoodpecker, "greatSpottedWoodpecker");
		mapping.put(EnumBird.GreenWoodpecker, "greenWoodpecker");
		mapping.put(EnumBird.BlackWoodpecker, "blackWoodpecker");
		mapping.put(EnumBird.Toucan, "toucan");
		mapping.put(EnumBird.Kingfisher, "kingfisher");
		mapping.put(EnumBird.Hoopoe, "hoopoe");
		mapping.put(EnumBird.BeeEater, "beeEater");
		mapping.put(EnumBird.Roller, "roller");
		mapping.put(EnumBird.Columbaves, "COLUMBAVES");
		mapping.put(EnumBird.Otidimorphae, "bustard");
		mapping.put(EnumBird.Cuckoo, "cuckoo");
		mapping.put(EnumBird.GreatBustard, "greatBustard");
		mapping.put(EnumBird.Columbimorphae, "pigeon");
		mapping.put(EnumBird.RockDove, "rockDove");
		mapping.put(EnumBird.WoodPigeon, "woodPigeon");
		mapping.put(EnumBird.TurtleDove, "turtleDove");
		mapping.put(EnumBird.StockDove, "stockDove");
		mapping.put(EnumBird.Passeriformes, "perchingBird");
		mapping.put(EnumBird.Suboscines, "SUBOSCINES");
		mapping.put(EnumBird.Manakin, "manakin");
		mapping.put(EnumBird.Oscines, "songbird");
		mapping.put(EnumBird.Blackbird, "blackbird");
		mapping.put(EnumBird.Nightingale, "nightingale");
		mapping.put(EnumBird.HouseSparrow, "houseSparrow");
		mapping.put(EnumBird.BarnSwallow, "barnSwallow");
		mapping.put(EnumBird.Raven, "raven");
		mapping.put(EnumBird.Magpie, "magpie");
		mapping.put(EnumBird.Jay, "jay");
		mapping.put(EnumBird.CarrionCrow, "carrionCrow");
		mapping.put(EnumBird.Jackdaw, "jackdaw");
		mapping.put(EnumBird.Rook, "rook");
		mapping.put(EnumBird.Starling, "starling");
		mapping.put(EnumBird.Robin, "robin");
		mapping.put(EnumBird.Wren, "wren");
		mapping.put(EnumBird.GreatTit, "greatTit");
		mapping.put(EnumBird.BlueTit, "blueTit");
		mapping.put(EnumBird.Chaffinch, "chaffinch");
		mapping.put(EnumBird.Goldfinch, "goldfinch");
		mapping.put(EnumBird.Bullfinch, "bullfinch");
		mapping.put(EnumBird.Skylark, "skylark");
		mapping.put(EnumBird.SongThrush, "songThrush");
		mapping.put(EnumBird.HouseMartin, "houseMartin");
		mapping.put(EnumBird.WhiteWagtail, "whiteWagtail");
		mapping.put(EnumBird.Canary, "canary");
		mapping.put(EnumBird.Gruiformes, "crane");
		mapping.put(EnumBird.Crane, "crane");
		mapping.put(EnumBird.Coot, "coot");
		mapping.put(EnumBird.Moorhen, "moorhen");
		mapping.put(EnumBird.Corncrake, "corncrake");
		mapping.put(EnumBird.Psittaciformes, "parrot");
		mapping.put(EnumBird.GreyParrot, "greyParrot");
		mapping.put(EnumBird.Budgerigar, "budgerigar");
		mapping.put(EnumBird.ScarletMacaw, "scarletMacaw");
		mapping.put(EnumBird.Cockatoo, "cockatoo");
	}
}
