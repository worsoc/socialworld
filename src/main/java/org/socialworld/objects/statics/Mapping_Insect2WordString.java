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

import org.socialworld.objects.enums.EnumInsect;

/**
 * The word of each class of the insects: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Insect2WordString {

	private static Mapping_Insect2WordString instance;

	public static Mapping_Insect2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Insect2WordString();
		}
		return instance;
	}

	private EnumMap<EnumInsect, String> mapping = new EnumMap<>(EnumInsect.class);

	public String get(EnumInsect key) {
		if (key == EnumInsect.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Insect2WordString() {
		mapping.put(EnumInsect.SocialInsect, "colony");
		mapping.put(EnumInsect.HoneyBee, "honeyBee");
		mapping.put(EnumInsect.HoneyBeeColony, "honeyBeeColony");
		mapping.put(EnumInsect.Bumblebee, "bumblebee");
		mapping.put(EnumInsect.MasonBee, "masonBee");
		mapping.put(EnumInsect.Wasp, "wasp");
		mapping.put(EnumInsect.WaspNest, "waspNest");
		mapping.put(EnumInsect.Hornet, "hornet");
		mapping.put(EnumInsect.Ant, "ant");
		mapping.put(EnumInsect.AntHill, "antHill");
		mapping.put(EnumInsect.BlackGardenAnt, "blackGardenAnt");
		mapping.put(EnumInsect.ArmyAnt, "armyAnt");
		mapping.put(EnumInsect.LeafcutterAnt, "leafcutterAnt");
		mapping.put(EnumInsect.Termite, "termite");
		mapping.put(EnumInsect.TermiteMound, "termiteMound");
		mapping.put(EnumInsect.Butterfly, "butterfly");
		mapping.put(EnumInsect.CabbageWhite, "cabbageWhite");
		mapping.put(EnumInsect.PeacockButterfly, "peacockButterfly");
		mapping.put(EnumInsect.Swallowtail, "swallowtail");
		mapping.put(EnumInsect.Brimstone, "brimstone");
		mapping.put(EnumInsect.RedAdmiral, "redAdmiral");
		mapping.put(EnumInsect.MonarchButterfly, "monarchButterfly");
		mapping.put(EnumInsect.ClothesMoth, "clothesMoth");
		mapping.put(EnumInsect.DeathsHeadHawkmoth, "deathsHeadHawkmoth");
		mapping.put(EnumInsect.GypsyMoth, "gypsyMoth");
		mapping.put(EnumInsect.Silkworm, "silkworm");
		mapping.put(EnumInsect.Beetle, "beetle");
		mapping.put(EnumInsect.Cockchafer, "cockchafer");
		mapping.put(EnumInsect.StagBeetle, "stagBeetle");
		mapping.put(EnumInsect.Ladybird, "ladybird");
		mapping.put(EnumInsect.TwoSpotLadybird, "twoSpotLadybird");
		mapping.put(EnumInsect.DungBeetle, "dungBeetle");
		mapping.put(EnumInsect.Glowworm, "glowworm");
		mapping.put(EnumInsect.GroundBeetle, "groundBeetle");
		mapping.put(EnumInsect.BarkBeetle, "barkBeetle");
		mapping.put(EnumInsect.ColoradoBeetle, "coloradoBeetle");
		mapping.put(EnumInsect.SacredScarab, "sacredScarab");
		mapping.put(EnumInsect.LonghornBeetle, "longhornBeetle");
		mapping.put(EnumInsect.DivingBeetle, "divingBeetle");
		mapping.put(EnumInsect.Fly, "fly");
		mapping.put(EnumInsect.Housefly, "housefly");
		mapping.put(EnumInsect.Horsefly, "horsefly");
		mapping.put(EnumInsect.Bluebottle, "bluebottle");
		mapping.put(EnumInsect.Hoverfly, "hoverfly");
		mapping.put(EnumInsect.TsetseFly, "tsetseFly");
		mapping.put(EnumInsect.FruitFly, "fruitFly");
		mapping.put(EnumInsect.Mosquito, "mosquito");
		mapping.put(EnumInsect.MosquitoSwarm, "mosquitoSwarm");
		mapping.put(EnumInsect.Midge, "midge");
		mapping.put(EnumInsect.CraneFly, "craneFly");
		mapping.put(EnumInsect.Locust, "locust");
		mapping.put(EnumInsect.MigratoryLocust, "migratoryLocust");
		mapping.put(EnumInsect.LocustSwarm, "locustSwarm");
		mapping.put(EnumInsect.BushCricket, "bushCricket");
		mapping.put(EnumInsect.FieldCricket, "fieldCricket");
		mapping.put(EnumInsect.MoleCricket, "moleCricket");
		mapping.put(EnumInsect.HouseCricket, "houseCricket");
		mapping.put(EnumInsect.Cicada, "cicada");
		mapping.put(EnumInsect.PrayingMantis, "prayingMantis");
		mapping.put(EnumInsect.StickInsect, "stickInsect");
		mapping.put(EnumInsect.Dragonfly, "dragonfly");
		mapping.put(EnumInsect.EmperorDragonfly, "emperorDragonfly");
		mapping.put(EnumInsect.BroadBodiedChaser, "broadBodiedChaser");
		mapping.put(EnumInsect.Damselfly, "damselfly");
		mapping.put(EnumInsect.BandedDemoiselle, "bandedDemoiselle");
		mapping.put(EnumInsect.StoragePest, "pest");
		mapping.put(EnumInsect.GrainWeevil, "grainWeevil");
		mapping.put(EnumInsect.RiceWeevil, "riceWeevil");
		mapping.put(EnumInsect.FlourMoth, "flourMoth");
		mapping.put(EnumInsect.Cockroach, "cockroach");
		mapping.put(EnumInsect.Woodworm, "woodworm");
		mapping.put(EnumInsect.BodyParasite, "parasite");
		mapping.put(EnumInsect.Flea, "flea");
		mapping.put(EnumInsect.RatFlea, "ratFlea");
		mapping.put(EnumInsect.Louse, "louse");
		mapping.put(EnumInsect.BodyLouse, "bodyLouse");
		mapping.put(EnumInsect.Bedbug, "bedbug");
		mapping.put(EnumInsect.OtherInsect, "bug");
		mapping.put(EnumInsect.Earwig, "earwig");
		mapping.put(EnumInsect.Silverfish, "silverfish");
		mapping.put(EnumInsect.Mayfly, "mayfly");
		mapping.put(EnumInsect.Caddisfly, "caddisfly");
		mapping.put(EnumInsect.PondSkater, "pondSkater");
	}
}
