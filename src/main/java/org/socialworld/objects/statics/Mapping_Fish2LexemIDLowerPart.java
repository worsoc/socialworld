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
import org.socialworld.objects.enums.EnumFish;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognFish;

/**
 * The lower value of the lexem id of each class of the fish.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Fish2LexemIDLowerPart {

	private static Mapping_Fish2LexemIDLowerPart instance;

	public static Mapping_Fish2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Fish2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumFish, Integer> mapping = new EnumMap<>(EnumFish.class);

	public int get(EnumFish key) {
		if (key == EnumFish.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Fish2LexemIDLowerPart() {
		mapping.put(EnumFish.CoarseFish, SognFish.LEXEMID_LOWERVALUE_COARSE_FISH);
		mapping.put(EnumFish.Carp, SognFish.LEXEMID_LOWERVALUE_CARP);
		mapping.put(EnumFish.Tench, SognFish.LEXEMID_LOWERVALUE_TENCH);
		mapping.put(EnumFish.Bream, SognFish.LEXEMID_LOWERVALUE_BREAM);
		mapping.put(EnumFish.Roach, SognFish.LEXEMID_LOWERVALUE_ROACH);
		mapping.put(EnumFish.Barbel, SognFish.LEXEMID_LOWERVALUE_BARBEL);
		mapping.put(EnumFish.Chub, SognFish.LEXEMID_LOWERVALUE_CHUB);
		mapping.put(EnumFish.Gudgeon, SognFish.LEXEMID_LOWERVALUE_GUDGEON);
		mapping.put(EnumFish.Rudd, SognFish.LEXEMID_LOWERVALUE_RUDD);
		mapping.put(EnumFish.Goldfish, SognFish.LEXEMID_LOWERVALUE_GOLDFISH);
		mapping.put(EnumFish.PredatoryFish, SognFish.LEXEMID_LOWERVALUE_PREDATORY_FISH);
		mapping.put(EnumFish.Pike, SognFish.LEXEMID_LOWERVALUE_PIKE);
		mapping.put(EnumFish.Perch, SognFish.LEXEMID_LOWERVALUE_PERCH);
		mapping.put(EnumFish.Zander, SognFish.LEXEMID_LOWERVALUE_ZANDER);
		mapping.put(EnumFish.Ruffe, SognFish.LEXEMID_LOWERVALUE_RUFFE);
		mapping.put(EnumFish.WelsCatfish, SognFish.LEXEMID_LOWERVALUE_WELS_CATFISH);
		mapping.put(EnumFish.Burbot, SognFish.LEXEMID_LOWERVALUE_BURBOT);
		mapping.put(EnumFish.GameFish, SognFish.LEXEMID_LOWERVALUE_GAME_FISH);
		mapping.put(EnumFish.Salmon, SognFish.LEXEMID_LOWERVALUE_SALMON);
		mapping.put(EnumFish.BrownTrout, SognFish.LEXEMID_LOWERVALUE_BROWN_TROUT);
		mapping.put(EnumFish.Grayling, SognFish.LEXEMID_LOWERVALUE_GRAYLING);
		mapping.put(EnumFish.ArcticChar, SognFish.LEXEMID_LOWERVALUE_ARCTIC_CHAR);
		mapping.put(EnumFish.Whitefish, SognFish.LEXEMID_LOWERVALUE_WHITEFISH);
		mapping.put(EnumFish.Sturgeon, SognFish.LEXEMID_LOWERVALUE_STURGEON);
		mapping.put(EnumFish.Sterlet, SognFish.LEXEMID_LOWERVALUE_STERLET);
		mapping.put(EnumFish.Eel, SognFish.LEXEMID_LOWERVALUE_EEL);
		mapping.put(EnumFish.EuropeanEel, SognFish.LEXEMID_LOWERVALUE_EUROPEAN_EEL);
		mapping.put(EnumFish.Lamprey, SognFish.LEXEMID_LOWERVALUE_LAMPREY);
		mapping.put(EnumFish.SeaLamprey, SognFish.LEXEMID_LOWERVALUE_SEA_LAMPREY);
		mapping.put(EnumFish.MorayEel, SognFish.LEXEMID_LOWERVALUE_MORAY_EEL);
		mapping.put(EnumFish.ShoalFish, SognFish.LEXEMID_LOWERVALUE_SHOAL_FISH);
		mapping.put(EnumFish.Herring, SognFish.LEXEMID_LOWERVALUE_HERRING);
		mapping.put(EnumFish.Sardine, SognFish.LEXEMID_LOWERVALUE_SARDINE);
		mapping.put(EnumFish.HerringShoal, SognFish.LEXEMID_LOWERVALUE_HERRING_SHOAL);
		mapping.put(EnumFish.Sprat, SognFish.LEXEMID_LOWERVALUE_SPRAT);
		mapping.put(EnumFish.Anchovy, SognFish.LEXEMID_LOWERVALUE_ANCHOVY);
		mapping.put(EnumFish.Shad, SognFish.LEXEMID_LOWERVALUE_SHAD);
		mapping.put(EnumFish.Mackerel, SognFish.LEXEMID_LOWERVALUE_MACKEREL);
		mapping.put(EnumFish.HorseMackerel, SognFish.LEXEMID_LOWERVALUE_HORSE_MACKEREL);
		mapping.put(EnumFish.Garfish, SognFish.LEXEMID_LOWERVALUE_GARFISH);
		mapping.put(EnumFish.GroundFish, SognFish.LEXEMID_LOWERVALUE_GROUND_FISH);
		mapping.put(EnumFish.Cod, SognFish.LEXEMID_LOWERVALUE_COD);
		mapping.put(EnumFish.Haddock, SognFish.LEXEMID_LOWERVALUE_HADDOCK);
		mapping.put(EnumFish.Pollock, SognFish.LEXEMID_LOWERVALUE_POLLOCK);
		mapping.put(EnumFish.Whiting, SognFish.LEXEMID_LOWERVALUE_WHITING);
		mapping.put(EnumFish.Hake, SognFish.LEXEMID_LOWERVALUE_HAKE);
		mapping.put(EnumFish.Plaice, SognFish.LEXEMID_LOWERVALUE_PLAICE);
		mapping.put(EnumFish.Flounder, SognFish.LEXEMID_LOWERVALUE_FLOUNDER);
		mapping.put(EnumFish.Sole, SognFish.LEXEMID_LOWERVALUE_SOLE);
		mapping.put(EnumFish.Turbot, SognFish.LEXEMID_LOWERVALUE_TURBOT);
		mapping.put(EnumFish.Halibut, SognFish.LEXEMID_LOWERVALUE_HALIBUT);
		mapping.put(EnumFish.Monkfish, SognFish.LEXEMID_LOWERVALUE_MONKFISH);
		mapping.put(EnumFish.BigFish, SognFish.LEXEMID_LOWERVALUE_BIG_FISH);
		mapping.put(EnumFish.Tuna, SognFish.LEXEMID_LOWERVALUE_TUNA);
		mapping.put(EnumFish.Bonito, SognFish.LEXEMID_LOWERVALUE_BONITO);
		mapping.put(EnumFish.Swordfish, SognFish.LEXEMID_LOWERVALUE_SWORDFISH);
		mapping.put(EnumFish.Marlin, SognFish.LEXEMID_LOWERVALUE_MARLIN);
		mapping.put(EnumFish.Sailfish, SognFish.LEXEMID_LOWERVALUE_SAILFISH);
		mapping.put(EnumFish.Shark, SognFish.LEXEMID_LOWERVALUE_SHARK);
		mapping.put(EnumFish.BlueShark, SognFish.LEXEMID_LOWERVALUE_BLUE_SHARK);
		mapping.put(EnumFish.BaskingShark, SognFish.LEXEMID_LOWERVALUE_BASKING_SHARK);
		mapping.put(EnumFish.GreatWhiteShark, SognFish.LEXEMID_LOWERVALUE_GREAT_WHITE_SHARK);
		mapping.put(EnumFish.HammerheadShark, SognFish.LEXEMID_LOWERVALUE_HAMMERHEAD_SHARK);
		mapping.put(EnumFish.SpinyDogfish, SognFish.LEXEMID_LOWERVALUE_SPINY_DOGFISH);
		mapping.put(EnumFish.WhaleShark, SognFish.LEXEMID_LOWERVALUE_WHALE_SHARK);
		mapping.put(EnumFish.ThornbackRay, SognFish.LEXEMID_LOWERVALUE_THORNBACK_RAY);
		mapping.put(EnumFish.ElectricRay, SognFish.LEXEMID_LOWERVALUE_ELECTRIC_RAY);
		mapping.put(EnumFish.MantaRay, SognFish.LEXEMID_LOWERVALUE_MANTA_RAY);
		mapping.put(EnumFish.Stingray, SognFish.LEXEMID_LOWERVALUE_STINGRAY);
		mapping.put(EnumFish.ExoticFish, SognFish.LEXEMID_LOWERVALUE_EXOTIC_FISH);
		mapping.put(EnumFish.Piranha, SognFish.LEXEMID_LOWERVALUE_PIRANHA);
		mapping.put(EnumFish.Pufferfish, SognFish.LEXEMID_LOWERVALUE_PUFFERFISH);
		mapping.put(EnumFish.Clownfish, SognFish.LEXEMID_LOWERVALUE_CLOWNFISH);
		mapping.put(EnumFish.Seahorse, SognFish.LEXEMID_LOWERVALUE_SEAHORSE);
		mapping.put(EnumFish.FlyingFish, SognFish.LEXEMID_LOWERVALUE_FLYING_FISH);
		mapping.put(EnumFish.ElectricEel, SognFish.LEXEMID_LOWERVALUE_ELECTRIC_EEL);
		mapping.put(EnumFish.OceanSunfish, SognFish.LEXEMID_LOWERVALUE_OCEAN_SUNFISH);
	}
}
