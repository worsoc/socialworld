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
import org.socialworld.objects.enums.EnumInvertebrate;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognInvertebrate;

/**
 * The lower value of the lexem id of each class of the invertebrates.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Invertebrate2LexemIDLowerPart {

	private static Mapping_Invertebrate2LexemIDLowerPart instance;

	public static Mapping_Invertebrate2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Invertebrate2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumInvertebrate, Integer> mapping = new EnumMap<>(EnumInvertebrate.class);

	public int get(EnumInvertebrate key) {
		if (key == EnumInvertebrate.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Invertebrate2LexemIDLowerPart() {
		mapping.put(EnumInvertebrate.Spider, SognInvertebrate.LEXEMID_LOWERVALUE_SPIDER);
		mapping.put(EnumInvertebrate.GardenSpider, SognInvertebrate.LEXEMID_LOWERVALUE_GARDEN_SPIDER);
		mapping.put(EnumInvertebrate.HouseSpider, SognInvertebrate.LEXEMID_LOWERVALUE_HOUSE_SPIDER);
		mapping.put(EnumInvertebrate.WolfSpider, SognInvertebrate.LEXEMID_LOWERVALUE_WOLF_SPIDER);
		mapping.put(EnumInvertebrate.JumpingSpider, SognInvertebrate.LEXEMID_LOWERVALUE_JUMPING_SPIDER);
		mapping.put(EnumInvertebrate.WaterSpider, SognInvertebrate.LEXEMID_LOWERVALUE_WATER_SPIDER);
		mapping.put(EnumInvertebrate.CrabSpider, SognInvertebrate.LEXEMID_LOWERVALUE_CRAB_SPIDER);
		mapping.put(EnumInvertebrate.Tarantula, SognInvertebrate.LEXEMID_LOWERVALUE_TARANTULA);
		mapping.put(EnumInvertebrate.Harvestman, SognInvertebrate.LEXEMID_LOWERVALUE_HARVESTMAN);
		mapping.put(EnumInvertebrate.BlackWidow, SognInvertebrate.LEXEMID_LOWERVALUE_BLACK_WIDOW);
		mapping.put(EnumInvertebrate.Scorpion, SognInvertebrate.LEXEMID_LOWERVALUE_SCORPION);
		mapping.put(EnumInvertebrate.YellowScorpion, SognInvertebrate.LEXEMID_LOWERVALUE_YELLOW_SCORPION);
		mapping.put(EnumInvertebrate.EmperorScorpion, SognInvertebrate.LEXEMID_LOWERVALUE_EMPEROR_SCORPION);
		mapping.put(EnumInvertebrate.Deathstalker, SognInvertebrate.LEXEMID_LOWERVALUE_DEATHSTALKER);
		mapping.put(EnumInvertebrate.Tick, SognInvertebrate.LEXEMID_LOWERVALUE_TICK);
		mapping.put(EnumInvertebrate.CastorBeanTick, SognInvertebrate.LEXEMID_LOWERVALUE_CASTOR_BEAN_TICK);
		mapping.put(EnumInvertebrate.Mite, SognInvertebrate.LEXEMID_LOWERVALUE_MITE);
		mapping.put(EnumInvertebrate.HarvestMite, SognInvertebrate.LEXEMID_LOWERVALUE_HARVEST_MITE);
		mapping.put(EnumInvertebrate.DustMite, SognInvertebrate.LEXEMID_LOWERVALUE_DUST_MITE);
		mapping.put(EnumInvertebrate.Crustacean, SognInvertebrate.LEXEMID_LOWERVALUE_CRUSTACEAN);
		mapping.put(EnumInvertebrate.Crayfish, SognInvertebrate.LEXEMID_LOWERVALUE_CRAYFISH);
		mapping.put(EnumInvertebrate.Lobster, SognInvertebrate.LEXEMID_LOWERVALUE_LOBSTER);
		mapping.put(EnumInvertebrate.SpinyLobster, SognInvertebrate.LEXEMID_LOWERVALUE_SPINY_LOBSTER);
		mapping.put(EnumInvertebrate.ShoreCrab, SognInvertebrate.LEXEMID_LOWERVALUE_SHORE_CRAB);
		mapping.put(EnumInvertebrate.HermitCrab, SognInvertebrate.LEXEMID_LOWERVALUE_HERMIT_CRAB);
		mapping.put(EnumInvertebrate.KingCrab, SognInvertebrate.LEXEMID_LOWERVALUE_KING_CRAB);
		mapping.put(EnumInvertebrate.Shrimp, SognInvertebrate.LEXEMID_LOWERVALUE_SHRIMP);
		mapping.put(EnumInvertebrate.Krill, SognInvertebrate.LEXEMID_LOWERVALUE_KRILL);
		mapping.put(EnumInvertebrate.Barnacle, SognInvertebrate.LEXEMID_LOWERVALUE_BARNACLE);
		mapping.put(EnumInvertebrate.WaterFlea, SognInvertebrate.LEXEMID_LOWERVALUE_WATER_FLEA);
		mapping.put(EnumInvertebrate.Woodlouse, SognInvertebrate.LEXEMID_LOWERVALUE_WOODLOUSE);
		mapping.put(EnumInvertebrate.RoughWoodlouse, SognInvertebrate.LEXEMID_LOWERVALUE_ROUGH_WOODLOUSE);
		mapping.put(EnumInvertebrate.Pillbug, SognInvertebrate.LEXEMID_LOWERVALUE_PILLBUG);
		mapping.put(EnumInvertebrate.Millipede, SognInvertebrate.LEXEMID_LOWERVALUE_MILLIPEDE);
		mapping.put(EnumInvertebrate.Centipede, SognInvertebrate.LEXEMID_LOWERVALUE_CENTIPEDE);
		mapping.put(EnumInvertebrate.Snail, SognInvertebrate.LEXEMID_LOWERVALUE_SNAIL);
		mapping.put(EnumInvertebrate.RomanSnail, SognInvertebrate.LEXEMID_LOWERVALUE_ROMAN_SNAIL);
		mapping.put(EnumInvertebrate.Slug, SognInvertebrate.LEXEMID_LOWERVALUE_SLUG);
		mapping.put(EnumInvertebrate.GardenSnail, SognInvertebrate.LEXEMID_LOWERVALUE_GARDEN_SNAIL);
		mapping.put(EnumInvertebrate.LeopardSlug, SognInvertebrate.LEXEMID_LOWERVALUE_LEOPARD_SLUG);
		mapping.put(EnumInvertebrate.Whelk, SognInvertebrate.LEXEMID_LOWERVALUE_WHELK);
		mapping.put(EnumInvertebrate.Periwinkle, SognInvertebrate.LEXEMID_LOWERVALUE_PERIWINKLE);
		mapping.put(EnumInvertebrate.PurpleDyeMurex, SognInvertebrate.LEXEMID_LOWERVALUE_PURPLE_DYE_MUREX);
		mapping.put(EnumInvertebrate.Cowrie, SognInvertebrate.LEXEMID_LOWERVALUE_COWRIE);
		mapping.put(EnumInvertebrate.Bivalve, SognInvertebrate.LEXEMID_LOWERVALUE_BIVALVE);
		mapping.put(EnumInvertebrate.Mussel, SognInvertebrate.LEXEMID_LOWERVALUE_MUSSEL);
		mapping.put(EnumInvertebrate.Oyster, SognInvertebrate.LEXEMID_LOWERVALUE_OYSTER);
		mapping.put(EnumInvertebrate.PearlMussel, SognInvertebrate.LEXEMID_LOWERVALUE_PEARL_MUSSEL);
		mapping.put(EnumInvertebrate.Cockle, SognInvertebrate.LEXEMID_LOWERVALUE_COCKLE);
		mapping.put(EnumInvertebrate.Scallop, SognInvertebrate.LEXEMID_LOWERVALUE_SCALLOP);
		mapping.put(EnumInvertebrate.Clam, SognInvertebrate.LEXEMID_LOWERVALUE_CLAM);
		mapping.put(EnumInvertebrate.Cephalopod, SognInvertebrate.LEXEMID_LOWERVALUE_CEPHALOPOD);
		mapping.put(EnumInvertebrate.Cuttlefish, SognInvertebrate.LEXEMID_LOWERVALUE_CUTTLEFISH);
		mapping.put(EnumInvertebrate.CommonSquid, SognInvertebrate.LEXEMID_LOWERVALUE_COMMON_SQUID);
		mapping.put(EnumInvertebrate.Octopus, SognInvertebrate.LEXEMID_LOWERVALUE_OCTOPUS);
		mapping.put(EnumInvertebrate.BlueRingedOctopus, SognInvertebrate.LEXEMID_LOWERVALUE_BLUE_RINGED_OCTOPUS);
		mapping.put(EnumInvertebrate.Nautilus, SognInvertebrate.LEXEMID_LOWERVALUE_NAUTILUS);
		mapping.put(EnumInvertebrate.Worm, SognInvertebrate.LEXEMID_LOWERVALUE_WORM);
		mapping.put(EnumInvertebrate.Earthworm, SognInvertebrate.LEXEMID_LOWERVALUE_EARTHWORM);
		mapping.put(EnumInvertebrate.Lugworm, SognInvertebrate.LEXEMID_LOWERVALUE_LUGWORM);
		mapping.put(EnumInvertebrate.Leech, SognInvertebrate.LEXEMID_LOWERVALUE_LEECH);
		mapping.put(EnumInvertebrate.HorseLeech, SognInvertebrate.LEXEMID_LOWERVALUE_HORSE_LEECH);
		mapping.put(EnumInvertebrate.Tapeworm, SognInvertebrate.LEXEMID_LOWERVALUE_TAPEWORM);
		mapping.put(EnumInvertebrate.Roundworm, SognInvertebrate.LEXEMID_LOWERVALUE_ROUNDWORM);
		mapping.put(EnumInvertebrate.Trichina, SognInvertebrate.LEXEMID_LOWERVALUE_TRICHINA);
		mapping.put(EnumInvertebrate.LiverFluke, SognInvertebrate.LEXEMID_LOWERVALUE_LIVER_FLUKE);
		mapping.put(EnumInvertebrate.Cnidarian, SognInvertebrate.LEXEMID_LOWERVALUE_CNIDARIAN);
		mapping.put(EnumInvertebrate.MoonJellyfish, SognInvertebrate.LEXEMID_LOWERVALUE_MOON_JELLYFISH);
		mapping.put(EnumInvertebrate.PortugueseManOWar, SognInvertebrate.LEXEMID_LOWERVALUE_PORTUGUESE_MAN_OWAR);
		mapping.put(EnumInvertebrate.BoxJellyfish, SognInvertebrate.LEXEMID_LOWERVALUE_BOX_JELLYFISH);
		mapping.put(EnumInvertebrate.LionsManeJellyfish, SognInvertebrate.LEXEMID_LOWERVALUE_LIONS_MANE_JELLYFISH);
		mapping.put(EnumInvertebrate.RedCoral, SognInvertebrate.LEXEMID_LOWERVALUE_RED_CORAL);
		mapping.put(EnumInvertebrate.BrainCoral, SognInvertebrate.LEXEMID_LOWERVALUE_BRAIN_CORAL);
		mapping.put(EnumInvertebrate.SeaAnemone, SognInvertebrate.LEXEMID_LOWERVALUE_SEA_ANEMONE);
		mapping.put(EnumInvertebrate.FreshwaterPolyp, SognInvertebrate.LEXEMID_LOWERVALUE_FRESHWATER_POLYP);
		mapping.put(EnumInvertebrate.Echinoderm, SognInvertebrate.LEXEMID_LOWERVALUE_ECHINODERM);
		mapping.put(EnumInvertebrate.CommonStarfish, SognInvertebrate.LEXEMID_LOWERVALUE_COMMON_STARFISH);
		mapping.put(EnumInvertebrate.SeaUrchin, SognInvertebrate.LEXEMID_LOWERVALUE_SEA_URCHIN);
		mapping.put(EnumInvertebrate.SeaCucumber, SognInvertebrate.LEXEMID_LOWERVALUE_SEA_CUCUMBER);
		mapping.put(EnumInvertebrate.Sponge, SognInvertebrate.LEXEMID_LOWERVALUE_SPONGE);
		mapping.put(EnumInvertebrate.BathSponge, SognInvertebrate.LEXEMID_LOWERVALUE_BATH_SPONGE);
		mapping.put(EnumInvertebrate.Tardigrade, SognInvertebrate.LEXEMID_LOWERVALUE_TARDIGRADE);
		mapping.put(EnumInvertebrate.CombJelly, SognInvertebrate.LEXEMID_LOWERVALUE_COMB_JELLY);
	}
}
