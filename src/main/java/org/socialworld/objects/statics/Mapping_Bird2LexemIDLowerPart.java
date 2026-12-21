/*
* Social World
* Copyright (C) 2023  Mathias Sikos
* Written with the assistance of Claude (Anthropic), 2026
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
*
* or see http://www.gnu.org/licenses/gpl-2.0.html
*
*/
package org.socialworld.objects.statics;

import java.util.EnumMap;

import org.socialworld.Constants;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognBird;

/**
 * The lower value of the lexem id of each class of the birds.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Bird2LexemIDLowerPart {

	private static Mapping_Bird2LexemIDLowerPart instance;

	public static Mapping_Bird2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Bird2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumBird, Integer> mapping = new EnumMap<>(EnumBird.class);

	public int get(EnumBird key) {
		if (key == EnumBird.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Bird2LexemIDLowerPart() {
		mapping.put(EnumBird.Palaeognathae, SognBird.LEXEMID_LOWERVALUE_PALAEOGNATHAE);
		mapping.put(EnumBird.Ostrich, SognBird.LEXEMID_LOWERVALUE_OSTRICH);
		mapping.put(EnumBird.Kiwi, SognBird.LEXEMID_LOWERVALUE_KIWI);
		mapping.put(EnumBird.Emu, SognBird.LEXEMID_LOWERVALUE_EMU);
		mapping.put(EnumBird.Cassowary, SognBird.LEXEMID_LOWERVALUE_CASSOWARY);
		mapping.put(EnumBird.Rhea, SognBird.LEXEMID_LOWERVALUE_RHEA);
		mapping.put(EnumBird.Strisores, SognBird.LEXEMID_LOWERVALUE_STRISORES);
		mapping.put(EnumBird.Swift, SognBird.LEXEMID_LOWERVALUE_SWIFT);
		mapping.put(EnumBird.Hummingbird, SognBird.LEXEMID_LOWERVALUE_HUMMINGBIRD);
		mapping.put(EnumBird.AlpineSwift, SognBird.LEXEMID_LOWERVALUE_ALPINE_SWIFT);
		mapping.put(EnumBird.Nightjar, SognBird.LEXEMID_LOWERVALUE_NIGHTJAR);
		mapping.put(EnumBird.Galloanserae, SognBird.LEXEMID_LOWERVALUE_GALLOANSERAE);
		mapping.put(EnumBird.Chicken, SognBird.LEXEMID_LOWERVALUE_CHICKEN);
		mapping.put(EnumBird.Pheasant, SognBird.LEXEMID_LOWERVALUE_PHEASANT);
		mapping.put(EnumBird.Turkey, SognBird.LEXEMID_LOWERVALUE_TURKEY);
		mapping.put(EnumBird.Peafowl, SognBird.LEXEMID_LOWERVALUE_PEAFOWL);
		mapping.put(EnumBird.Quail, SognBird.LEXEMID_LOWERVALUE_QUAIL);
		mapping.put(EnumBird.Partridge, SognBird.LEXEMID_LOWERVALUE_PARTRIDGE);
		mapping.put(EnumBird.BlackGrouse, SognBird.LEXEMID_LOWERVALUE_BLACK_GROUSE);
		mapping.put(EnumBird.Capercaillie, SognBird.LEXEMID_LOWERVALUE_CAPERCAILLIE);
		mapping.put(EnumBird.GuineaFowl, SognBird.LEXEMID_LOWERVALUE_GUINEA_FOWL);
		mapping.put(EnumBird.Mallard, SognBird.LEXEMID_LOWERVALUE_MALLARD);
		mapping.put(EnumBird.GreylagGoose, SognBird.LEXEMID_LOWERVALUE_GREYLAG_GOOSE);
		mapping.put(EnumBird.MuteSwan, SognBird.LEXEMID_LOWERVALUE_MUTE_SWAN);
		mapping.put(EnumBird.Teal, SognBird.LEXEMID_LOWERVALUE_TEAL);
		mapping.put(EnumBird.Eider, SognBird.LEXEMID_LOWERVALUE_EIDER);
		mapping.put(EnumBird.WhooperSwan, SognBird.LEXEMID_LOWERVALUE_WHOOPER_SWAN);
		mapping.put(EnumBird.BarnacleGoose, SognBird.LEXEMID_LOWERVALUE_BARNACLE_GOOSE);
		mapping.put(EnumBird.Aequorlithornithes, SognBird.LEXEMID_LOWERVALUE_AEQUORLITHORNIHES);
		mapping.put(EnumBird.Stork, SognBird.LEXEMID_LOWERVALUE_STORK);
		mapping.put(EnumBird.BlackStork, SognBird.LEXEMID_LOWERVALUE_BLACK_STORK);
		mapping.put(EnumBird.GreyHeron, SognBird.LEXEMID_LOWERVALUE_GREY_HERON);
		mapping.put(EnumBird.Spoonbill, SognBird.LEXEMID_LOWERVALUE_SPOONBILL);
		mapping.put(EnumBird.Bittern, SognBird.LEXEMID_LOWERVALUE_BITTERN);
		mapping.put(EnumBird.Pelican, SognBird.LEXEMID_LOWERVALUE_PELICAN);
		mapping.put(EnumBird.Cormorant, SognBird.LEXEMID_LOWERVALUE_CORMORANT);
		mapping.put(EnumBird.Gannet, SognBird.LEXEMID_LOWERVALUE_GANNET);
		mapping.put(EnumBird.HerringGull, SognBird.LEXEMID_LOWERVALUE_HERRING_GULL);
		mapping.put(EnumBird.Lapwing, SognBird.LEXEMID_LOWERVALUE_LAPWING);
		mapping.put(EnumBird.Oystercatcher, SognBird.LEXEMID_LOWERVALUE_OYSTERCATCHER);
		mapping.put(EnumBird.Curlew, SognBird.LEXEMID_LOWERVALUE_CURLEW);
		mapping.put(EnumBird.Snipe, SognBird.LEXEMID_LOWERVALUE_SNIPE);
		mapping.put(EnumBird.Woodcock, SognBird.LEXEMID_LOWERVALUE_WOODCOCK);
		mapping.put(EnumBird.Puffin, SognBird.LEXEMID_LOWERVALUE_PUFFIN);
		mapping.put(EnumBird.CommonTern, SognBird.LEXEMID_LOWERVALUE_COMMON_TERN);
		mapping.put(EnumBird.BlackHeadedGull, SognBird.LEXEMID_LOWERVALUE_BLACK_HEADED_GULL);
		mapping.put(EnumBird.EmperorPenguin, SognBird.LEXEMID_LOWERVALUE_EMPEROR_PENGUIN);
		mapping.put(EnumBird.Flamingo, SognBird.LEXEMID_LOWERVALUE_FLAMINGO);
		mapping.put(EnumBird.Loon, SognBird.LEXEMID_LOWERVALUE_LOON);
		mapping.put(EnumBird.GreatCrestedGrebe, SognBird.LEXEMID_LOWERVALUE_GREAT_CRESTED_GREBE);
		mapping.put(EnumBird.Raptor, SognBird.LEXEMID_LOWERVALUE_RAPTOR);
		mapping.put(EnumBird.Accipitriformes, SognBird.LEXEMID_LOWERVALUE_ACCIPITRIFORMES);
		mapping.put(EnumBird.GoldenEagle, SognBird.LEXEMID_LOWERVALUE_GOLDEN_EAGLE);
		mapping.put(EnumBird.Buzzard, SognBird.LEXEMID_LOWERVALUE_BUZZARD);
		mapping.put(EnumBird.GriffonVulture, SognBird.LEXEMID_LOWERVALUE_GRIFFON_VULTURE);
		mapping.put(EnumBird.RedKite, SognBird.LEXEMID_LOWERVALUE_RED_KITE);
		mapping.put(EnumBird.Goshawk, SognBird.LEXEMID_LOWERVALUE_GOSHAWK);
		mapping.put(EnumBird.Sparrowhawk, SognBird.LEXEMID_LOWERVALUE_SPARROWHAWK);
		mapping.put(EnumBird.MarshHarrier, SognBird.LEXEMID_LOWERVALUE_MARSH_HARRIER);
		mapping.put(EnumBird.Osprey, SognBird.LEXEMID_LOWERVALUE_OSPREY);
		mapping.put(EnumBird.WhiteTailedEagle, SognBird.LEXEMID_LOWERVALUE_WHITE_TAILED_EAGLE);
		mapping.put(EnumBird.BeardedVulture, SognBird.LEXEMID_LOWERVALUE_BEARDED_VULTURE);
		mapping.put(EnumBird.Strigiformes, SognBird.LEXEMID_LOWERVALUE_STRIGIFORMES);
		mapping.put(EnumBird.BarnOwl, SognBird.LEXEMID_LOWERVALUE_BARN_OWL);
		mapping.put(EnumBird.EagleOwl, SognBird.LEXEMID_LOWERVALUE_EAGLE_OWL);
		mapping.put(EnumBird.TawnyOwl, SognBird.LEXEMID_LOWERVALUE_TAWNY_OWL);
		mapping.put(EnumBird.LittleOwl, SognBird.LEXEMID_LOWERVALUE_LITTLE_OWL);
		mapping.put(EnumBird.LongEaredOwl, SognBird.LEXEMID_LOWERVALUE_LONG_EARED_OWL);
		mapping.put(EnumBird.SnowyOwl, SognBird.LEXEMID_LOWERVALUE_SNOWY_OWL);
		mapping.put(EnumBird.Falconiformes, SognBird.LEXEMID_LOWERVALUE_FALCONIFORMES);
		mapping.put(EnumBird.PeregrineFalcon, SognBird.LEXEMID_LOWERVALUE_PEREGRINE_FALCON);
		mapping.put(EnumBird.Kestrel, SognBird.LEXEMID_LOWERVALUE_KESTREL);
		mapping.put(EnumBird.Gyrfalcon, SognBird.LEXEMID_LOWERVALUE_GYRFALCON);
		mapping.put(EnumBird.Merlin, SognBird.LEXEMID_LOWERVALUE_MERLIN);
		mapping.put(EnumBird.Hobby, SognBird.LEXEMID_LOWERVALUE_HOBBY);
		mapping.put(EnumBird.Coraciimorphae, SognBird.LEXEMID_LOWERVALUE_CORACIIMORPHAE);
		mapping.put(EnumBird.GreatSpottedWoodpecker, SognBird.LEXEMID_LOWERVALUE_GREAT_SPOTTED_WOODPECKER);
		mapping.put(EnumBird.GreenWoodpecker, SognBird.LEXEMID_LOWERVALUE_GREEN_WOODPECKER);
		mapping.put(EnumBird.BlackWoodpecker, SognBird.LEXEMID_LOWERVALUE_BLACK_WOODPECKER);
		mapping.put(EnumBird.Toucan, SognBird.LEXEMID_LOWERVALUE_TOUCAN);
		mapping.put(EnumBird.Kingfisher, SognBird.LEXEMID_LOWERVALUE_KINGFISHER);
		mapping.put(EnumBird.Hoopoe, SognBird.LEXEMID_LOWERVALUE_HOOPOE);
		mapping.put(EnumBird.BeeEater, SognBird.LEXEMID_LOWERVALUE_BEE_EATER);
		mapping.put(EnumBird.Roller, SognBird.LEXEMID_LOWERVALUE_ROLLER);
		mapping.put(EnumBird.Columbaves, SognBird.LEXEMID_LOWERVALUE_COLUMBAVES);
		mapping.put(EnumBird.Otidimorphae, SognBird.LEXEMID_LOWERVALUE_OTIDIMORPHAE);
		mapping.put(EnumBird.Cuckoo, SognBird.LEXEMID_LOWERVALUE_CUCKOO);
		mapping.put(EnumBird.GreatBustard, SognBird.LEXEMID_LOWERVALUE_GREAT_BUSTARD);
		mapping.put(EnumBird.Columbimorphae, SognBird.LEXEMID_LOWERVALUE_COLUMBIMORPHAE);
		mapping.put(EnumBird.RockDove, SognBird.LEXEMID_LOWERVALUE_ROCK_DOVE);
		mapping.put(EnumBird.WoodPigeon, SognBird.LEXEMID_LOWERVALUE_WOOD_PIGEON);
		mapping.put(EnumBird.TurtleDove, SognBird.LEXEMID_LOWERVALUE_TURTLE_DOVE);
		mapping.put(EnumBird.StockDove, SognBird.LEXEMID_LOWERVALUE_STOCK_DOVE);
		mapping.put(EnumBird.Passeriformes, SognBird.LEXEMID_LOWERVALUE_PASSERIFORMES);
		mapping.put(EnumBird.Suboscines, SognBird.LEXEMID_LOWERVALUE_SUBOSCINES);
		mapping.put(EnumBird.Manakin, SognBird.LEXEMID_LOWERVALUE_MANAKIN);
		mapping.put(EnumBird.Oscines, SognBird.LEXEMID_LOWERVALUE_OSCINES);
		mapping.put(EnumBird.Blackbird, SognBird.LEXEMID_LOWERVALUE_BLACKBIRD);
		mapping.put(EnumBird.Nightingale, SognBird.LEXEMID_LOWERVALUE_NIGHTINGALE);
		mapping.put(EnumBird.HouseSparrow, SognBird.LEXEMID_LOWERVALUE_HOUSE_SPARROW);
		mapping.put(EnumBird.BarnSwallow, SognBird.LEXEMID_LOWERVALUE_BARN_SWALLOW);
		mapping.put(EnumBird.Raven, SognBird.LEXEMID_LOWERVALUE_RAVEN);
		mapping.put(EnumBird.Magpie, SognBird.LEXEMID_LOWERVALUE_MAGPIE);
		mapping.put(EnumBird.Jay, SognBird.LEXEMID_LOWERVALUE_JAY);
		mapping.put(EnumBird.CarrionCrow, SognBird.LEXEMID_LOWERVALUE_CARRION_CROW);
		mapping.put(EnumBird.Jackdaw, SognBird.LEXEMID_LOWERVALUE_JACKDAW);
		mapping.put(EnumBird.Rook, SognBird.LEXEMID_LOWERVALUE_ROOK);
		mapping.put(EnumBird.Starling, SognBird.LEXEMID_LOWERVALUE_STARLING);
		mapping.put(EnumBird.Robin, SognBird.LEXEMID_LOWERVALUE_ROBIN);
		mapping.put(EnumBird.Wren, SognBird.LEXEMID_LOWERVALUE_WREN);
		mapping.put(EnumBird.GreatTit, SognBird.LEXEMID_LOWERVALUE_GREAT_TIT);
		mapping.put(EnumBird.BlueTit, SognBird.LEXEMID_LOWERVALUE_BLUE_TIT);
		mapping.put(EnumBird.Chaffinch, SognBird.LEXEMID_LOWERVALUE_CHAFFINCH);
		mapping.put(EnumBird.Goldfinch, SognBird.LEXEMID_LOWERVALUE_GOLDFINCH);
		mapping.put(EnumBird.Bullfinch, SognBird.LEXEMID_LOWERVALUE_BULLFINCH);
		mapping.put(EnumBird.Skylark, SognBird.LEXEMID_LOWERVALUE_SKYLARK);
		mapping.put(EnumBird.SongThrush, SognBird.LEXEMID_LOWERVALUE_SONG_THRUSH);
		mapping.put(EnumBird.HouseMartin, SognBird.LEXEMID_LOWERVALUE_HOUSE_MARTIN);
		mapping.put(EnumBird.WhiteWagtail, SognBird.LEXEMID_LOWERVALUE_WHITE_WAGTAIL);
		mapping.put(EnumBird.Canary, SognBird.LEXEMID_LOWERVALUE_CANARY);
		mapping.put(EnumBird.Gruiformes, SognBird.LEXEMID_LOWERVALUE_GRUIFORMES);
		mapping.put(EnumBird.Crane, SognBird.LEXEMID_LOWERVALUE_CRANE);
		mapping.put(EnumBird.Coot, SognBird.LEXEMID_LOWERVALUE_COOT);
		mapping.put(EnumBird.Moorhen, SognBird.LEXEMID_LOWERVALUE_MOORHEN);
		mapping.put(EnumBird.Corncrake, SognBird.LEXEMID_LOWERVALUE_CORNCRAKE);
		mapping.put(EnumBird.Psittaciformes, SognBird.LEXEMID_LOWERVALUE_PSITTACIFORMES);
		mapping.put(EnumBird.GreyParrot, SognBird.LEXEMID_LOWERVALUE_GREY_PARROT);
		mapping.put(EnumBird.Budgerigar, SognBird.LEXEMID_LOWERVALUE_BUDGERIGAR);
		mapping.put(EnumBird.ScarletMacaw, SognBird.LEXEMID_LOWERVALUE_SCARLET_MACAW);
		mapping.put(EnumBird.Cockatoo, SognBird.LEXEMID_LOWERVALUE_COCKATOO);
	}
}
