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
import org.socialworld.objects.enums.EnumInsect;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognInsect;

/**
 * The lower value of the lexem id of each class of the insects.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Insect2LexemIDLowerPart {

	private static Mapping_Insect2LexemIDLowerPart instance;

	public static Mapping_Insect2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Insect2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumInsect, Integer> mapping = new EnumMap<>(EnumInsect.class);

	public int get(EnumInsect key) {
		if (key == EnumInsect.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Insect2LexemIDLowerPart() {
		mapping.put(EnumInsect.SocialInsect, SognInsect.LEXEMID_LOWERVALUE_SOCIAL_INSECT);
		mapping.put(EnumInsect.HoneyBee, SognInsect.LEXEMID_LOWERVALUE_HONEY_BEE);
		mapping.put(EnumInsect.HoneyBeeColony, SognInsect.LEXEMID_LOWERVALUE_HONEY_BEE_COLONY);
		mapping.put(EnumInsect.Bumblebee, SognInsect.LEXEMID_LOWERVALUE_BUMBLEBEE);
		mapping.put(EnumInsect.MasonBee, SognInsect.LEXEMID_LOWERVALUE_MASON_BEE);
		mapping.put(EnumInsect.Wasp, SognInsect.LEXEMID_LOWERVALUE_WASP);
		mapping.put(EnumInsect.WaspNest, SognInsect.LEXEMID_LOWERVALUE_WASP_NEST);
		mapping.put(EnumInsect.Hornet, SognInsect.LEXEMID_LOWERVALUE_HORNET);
		mapping.put(EnumInsect.Ant, SognInsect.LEXEMID_LOWERVALUE_ANT);
		mapping.put(EnumInsect.AntHill, SognInsect.LEXEMID_LOWERVALUE_ANT_HILL);
		mapping.put(EnumInsect.BlackGardenAnt, SognInsect.LEXEMID_LOWERVALUE_BLACK_GARDEN_ANT);
		mapping.put(EnumInsect.ArmyAnt, SognInsect.LEXEMID_LOWERVALUE_ARMY_ANT);
		mapping.put(EnumInsect.LeafcutterAnt, SognInsect.LEXEMID_LOWERVALUE_LEAFCUTTER_ANT);
		mapping.put(EnumInsect.Termite, SognInsect.LEXEMID_LOWERVALUE_TERMITE);
		mapping.put(EnumInsect.TermiteMound, SognInsect.LEXEMID_LOWERVALUE_TERMITE_MOUND);
		mapping.put(EnumInsect.Butterfly, SognInsect.LEXEMID_LOWERVALUE_BUTTERFLY);
		mapping.put(EnumInsect.CabbageWhite, SognInsect.LEXEMID_LOWERVALUE_CABBAGE_WHITE);
		mapping.put(EnumInsect.PeacockButterfly, SognInsect.LEXEMID_LOWERVALUE_PEACOCK_BUTTERFLY);
		mapping.put(EnumInsect.Swallowtail, SognInsect.LEXEMID_LOWERVALUE_SWALLOWTAIL);
		mapping.put(EnumInsect.Brimstone, SognInsect.LEXEMID_LOWERVALUE_BRIMSTONE);
		mapping.put(EnumInsect.RedAdmiral, SognInsect.LEXEMID_LOWERVALUE_RED_ADMIRAL);
		mapping.put(EnumInsect.MonarchButterfly, SognInsect.LEXEMID_LOWERVALUE_MONARCH_BUTTERFLY);
		mapping.put(EnumInsect.ClothesMoth, SognInsect.LEXEMID_LOWERVALUE_CLOTHES_MOTH);
		mapping.put(EnumInsect.DeathsHeadHawkmoth, SognInsect.LEXEMID_LOWERVALUE_DEATHS_HEAD_HAWKMOTH);
		mapping.put(EnumInsect.GypsyMoth, SognInsect.LEXEMID_LOWERVALUE_GYPSY_MOTH);
		mapping.put(EnumInsect.Silkworm, SognInsect.LEXEMID_LOWERVALUE_SILKWORM);
		mapping.put(EnumInsect.Beetle, SognInsect.LEXEMID_LOWERVALUE_BEETLE);
		mapping.put(EnumInsect.Cockchafer, SognInsect.LEXEMID_LOWERVALUE_COCKCHAFER);
		mapping.put(EnumInsect.StagBeetle, SognInsect.LEXEMID_LOWERVALUE_STAG_BEETLE);
		mapping.put(EnumInsect.Ladybird, SognInsect.LEXEMID_LOWERVALUE_LADYBIRD);
		mapping.put(EnumInsect.TwoSpotLadybird, SognInsect.LEXEMID_LOWERVALUE_TWO_SPOT_LADYBIRD);
		mapping.put(EnumInsect.DungBeetle, SognInsect.LEXEMID_LOWERVALUE_DUNG_BEETLE);
		mapping.put(EnumInsect.Glowworm, SognInsect.LEXEMID_LOWERVALUE_GLOWWORM);
		mapping.put(EnumInsect.GroundBeetle, SognInsect.LEXEMID_LOWERVALUE_GROUND_BEETLE);
		mapping.put(EnumInsect.BarkBeetle, SognInsect.LEXEMID_LOWERVALUE_BARK_BEETLE);
		mapping.put(EnumInsect.ColoradoBeetle, SognInsect.LEXEMID_LOWERVALUE_COLORADO_BEETLE);
		mapping.put(EnumInsect.SacredScarab, SognInsect.LEXEMID_LOWERVALUE_SACRED_SCARAB);
		mapping.put(EnumInsect.LonghornBeetle, SognInsect.LEXEMID_LOWERVALUE_LONGHORN_BEETLE);
		mapping.put(EnumInsect.DivingBeetle, SognInsect.LEXEMID_LOWERVALUE_DIVING_BEETLE);
		mapping.put(EnumInsect.Fly, SognInsect.LEXEMID_LOWERVALUE_FLY);
		mapping.put(EnumInsect.Housefly, SognInsect.LEXEMID_LOWERVALUE_HOUSEFLY);
		mapping.put(EnumInsect.Horsefly, SognInsect.LEXEMID_LOWERVALUE_HORSEFLY);
		mapping.put(EnumInsect.Bluebottle, SognInsect.LEXEMID_LOWERVALUE_BLUEBOTTLE);
		mapping.put(EnumInsect.Hoverfly, SognInsect.LEXEMID_LOWERVALUE_HOVERFLY);
		mapping.put(EnumInsect.TsetseFly, SognInsect.LEXEMID_LOWERVALUE_TSETSE_FLY);
		mapping.put(EnumInsect.FruitFly, SognInsect.LEXEMID_LOWERVALUE_FRUIT_FLY);
		mapping.put(EnumInsect.Mosquito, SognInsect.LEXEMID_LOWERVALUE_MOSQUITO);
		mapping.put(EnumInsect.MosquitoSwarm, SognInsect.LEXEMID_LOWERVALUE_MOSQUITO_SWARM);
		mapping.put(EnumInsect.Midge, SognInsect.LEXEMID_LOWERVALUE_MIDGE);
		mapping.put(EnumInsect.CraneFly, SognInsect.LEXEMID_LOWERVALUE_CRANE_FLY);
		mapping.put(EnumInsect.Locust, SognInsect.LEXEMID_LOWERVALUE_LOCUST);
		mapping.put(EnumInsect.MigratoryLocust, SognInsect.LEXEMID_LOWERVALUE_MIGRATORY_LOCUST);
		mapping.put(EnumInsect.LocustSwarm, SognInsect.LEXEMID_LOWERVALUE_LOCUST_SWARM);
		mapping.put(EnumInsect.BushCricket, SognInsect.LEXEMID_LOWERVALUE_BUSH_CRICKET);
		mapping.put(EnumInsect.FieldCricket, SognInsect.LEXEMID_LOWERVALUE_FIELD_CRICKET);
		mapping.put(EnumInsect.MoleCricket, SognInsect.LEXEMID_LOWERVALUE_MOLE_CRICKET);
		mapping.put(EnumInsect.HouseCricket, SognInsect.LEXEMID_LOWERVALUE_HOUSE_CRICKET);
		mapping.put(EnumInsect.Cicada, SognInsect.LEXEMID_LOWERVALUE_CICADA);
		mapping.put(EnumInsect.PrayingMantis, SognInsect.LEXEMID_LOWERVALUE_PRAYING_MANTIS);
		mapping.put(EnumInsect.StickInsect, SognInsect.LEXEMID_LOWERVALUE_STICK_INSECT);
		mapping.put(EnumInsect.Dragonfly, SognInsect.LEXEMID_LOWERVALUE_DRAGONFLY);
		mapping.put(EnumInsect.EmperorDragonfly, SognInsect.LEXEMID_LOWERVALUE_EMPEROR_DRAGONFLY);
		mapping.put(EnumInsect.BroadBodiedChaser, SognInsect.LEXEMID_LOWERVALUE_BROAD_BODIED_CHASER);
		mapping.put(EnumInsect.Damselfly, SognInsect.LEXEMID_LOWERVALUE_DAMSELFLY);
		mapping.put(EnumInsect.BandedDemoiselle, SognInsect.LEXEMID_LOWERVALUE_BANDED_DEMOISELLE);
		mapping.put(EnumInsect.StoragePest, SognInsect.LEXEMID_LOWERVALUE_STORAGE_PEST);
		mapping.put(EnumInsect.GrainWeevil, SognInsect.LEXEMID_LOWERVALUE_GRAIN_WEEVIL);
		mapping.put(EnumInsect.RiceWeevil, SognInsect.LEXEMID_LOWERVALUE_RICE_WEEVIL);
		mapping.put(EnumInsect.FlourMoth, SognInsect.LEXEMID_LOWERVALUE_FLOUR_MOTH);
		mapping.put(EnumInsect.Cockroach, SognInsect.LEXEMID_LOWERVALUE_COCKROACH);
		mapping.put(EnumInsect.Woodworm, SognInsect.LEXEMID_LOWERVALUE_WOODWORM);
		mapping.put(EnumInsect.BodyParasite, SognInsect.LEXEMID_LOWERVALUE_BODY_PARASITE);
		mapping.put(EnumInsect.Flea, SognInsect.LEXEMID_LOWERVALUE_FLEA);
		mapping.put(EnumInsect.RatFlea, SognInsect.LEXEMID_LOWERVALUE_RAT_FLEA);
		mapping.put(EnumInsect.Louse, SognInsect.LEXEMID_LOWERVALUE_LOUSE);
		mapping.put(EnumInsect.BodyLouse, SognInsect.LEXEMID_LOWERVALUE_BODY_LOUSE);
		mapping.put(EnumInsect.Bedbug, SognInsect.LEXEMID_LOWERVALUE_BEDBUG);
		mapping.put(EnumInsect.OtherInsect, SognInsect.LEXEMID_LOWERVALUE_OTHER_INSECT);
		mapping.put(EnumInsect.Earwig, SognInsect.LEXEMID_LOWERVALUE_EARWIG);
		mapping.put(EnumInsect.Silverfish, SognInsect.LEXEMID_LOWERVALUE_SILVERFISH);
		mapping.put(EnumInsect.Mayfly, SognInsect.LEXEMID_LOWERVALUE_MAYFLY);
		mapping.put(EnumInsect.Caddisfly, SognInsect.LEXEMID_LOWERVALUE_CADDISFLY);
		mapping.put(EnumInsect.PondSkater, SognInsect.LEXEMID_LOWERVALUE_POND_SKATER);
	}
}
