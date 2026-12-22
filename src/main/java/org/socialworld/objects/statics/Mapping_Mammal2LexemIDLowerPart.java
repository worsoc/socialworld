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
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognMammal;

/**
 * The lower value of the lexem id of each class of the mammals.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Mammal2LexemIDLowerPart {

	private static Mapping_Mammal2LexemIDLowerPart instance;

	public static Mapping_Mammal2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_Mammal2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumMammal, Integer> mapping = new EnumMap<>(EnumMammal.class);

	public int get(EnumMammal key) {
		if (key == EnumMammal.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_Mammal2LexemIDLowerPart() {
		mapping.put(EnumMammal.Humanoid, SognMammal.LEXEMID_LOWERVALUE_HUMANOID);
		mapping.put(EnumMammal.Human, SognMammal.LEXEMID_LOWERVALUE_HUMAN);
		mapping.put(EnumMammal.Elf, SognMammal.LEXEMID_LOWERVALUE_ELF);
		mapping.put(EnumMammal.Dwarf, SognMammal.LEXEMID_LOWERVALUE_DWARF);
		mapping.put(EnumMammal.Gnome, SognMammal.LEXEMID_LOWERVALUE_GNOME);
		mapping.put(EnumMammal.Troll, SognMammal.LEXEMID_LOWERVALUE_TROLL);
		mapping.put(EnumMammal.Ogre, SognMammal.LEXEMID_LOWERVALUE_OGRE);
		mapping.put(EnumMammal.Giant, SognMammal.LEXEMID_LOWERVALUE_GIANT);
		mapping.put(EnumMammal.Kobold, SognMammal.LEXEMID_LOWERVALUE_KOBOLD);
		mapping.put(EnumMammal.Pixie, SognMammal.LEXEMID_LOWERVALUE_PIXIE);
		mapping.put(EnumMammal.Fairy, SognMammal.LEXEMID_LOWERVALUE_FAIRY);
		mapping.put(EnumMammal.Primate, SognMammal.LEXEMID_LOWERVALUE_PRIMATE);
		mapping.put(EnumMammal.Monkey, SognMammal.LEXEMID_LOWERVALUE_MONKEY);
		mapping.put(EnumMammal.Chimpanzee, SognMammal.LEXEMID_LOWERVALUE_CHIMPANZEE);
		mapping.put(EnumMammal.Gorilla, SognMammal.LEXEMID_LOWERVALUE_GORILLA);
		mapping.put(EnumMammal.Orangutan, SognMammal.LEXEMID_LOWERVALUE_ORANGUTAN);
		mapping.put(EnumMammal.Baboon, SognMammal.LEXEMID_LOWERVALUE_BABOON);
		mapping.put(EnumMammal.Macaque, SognMammal.LEXEMID_LOWERVALUE_MACAQUE);
		mapping.put(EnumMammal.RedSquirrel, SognMammal.LEXEMID_LOWERVALUE_RED_SQUIRREL);
		mapping.put(EnumMammal.Marmot, SognMammal.LEXEMID_LOWERVALUE_MARMOT);
		mapping.put(EnumMammal.Chipmunk, SognMammal.LEXEMID_LOWERVALUE_CHIPMUNK);
		mapping.put(EnumMammal.BrownRat, SognMammal.LEXEMID_LOWERVALUE_BROWN_RAT);
		mapping.put(EnumMammal.RatSwarm, SognMammal.LEXEMID_LOWERVALUE_RAT_SWARM);
		mapping.put(EnumMammal.HouseMouse, SognMammal.LEXEMID_LOWERVALUE_HOUSE_MOUSE);
		mapping.put(EnumMammal.FieldMouse, SognMammal.LEXEMID_LOWERVALUE_FIELD_MOUSE);
		mapping.put(EnumMammal.Hamster, SognMammal.LEXEMID_LOWERVALUE_HAMSTER);
		mapping.put(EnumMammal.Beaver, SognMammal.LEXEMID_LOWERVALUE_BEAVER);
		mapping.put(EnumMammal.Porcupine, SognMammal.LEXEMID_LOWERVALUE_PORCUPINE);
		mapping.put(EnumMammal.Dormouse, SognMammal.LEXEMID_LOWERVALUE_DORMOUSE);
		mapping.put(EnumMammal.WaterVole, SognMammal.LEXEMID_LOWERVALUE_WATER_VOLE);
		mapping.put(EnumMammal.FieldVole, SognMammal.LEXEMID_LOWERVALUE_FIELD_VOLE);
		mapping.put(EnumMammal.Pipistrelle, SognMammal.LEXEMID_LOWERVALUE_PIPISTRELLE);
		mapping.put(EnumMammal.Noctule, SognMammal.LEXEMID_LOWERVALUE_NOCTULE);
		mapping.put(EnumMammal.LongEaredBat, SognMammal.LEXEMID_LOWERVALUE_LONG_EARED_BAT);
		mapping.put(EnumMammal.FlyingFox, SognMammal.LEXEMID_LOWERVALUE_FLYING_FOX);
		mapping.put(EnumMammal.VampireBat, SognMammal.LEXEMID_LOWERVALUE_VAMPIRE_BAT);
		mapping.put(EnumMammal.Dog, SognMammal.LEXEMID_LOWERVALUE_DOG);
		mapping.put(EnumMammal.Husky, SognMammal.LEXEMID_LOWERVALUE_HUSKY);
		mapping.put(EnumMammal.Chihuahua, SognMammal.LEXEMID_LOWERVALUE_CHIHUAHUA);
		mapping.put(EnumMammal.Wolf, SognMammal.LEXEMID_LOWERVALUE_WOLF);
		mapping.put(EnumMammal.RedFox, SognMammal.LEXEMID_LOWERVALUE_RED_FOX);
		mapping.put(EnumMammal.Jackal, SognMammal.LEXEMID_LOWERVALUE_JACKAL);
		mapping.put(EnumMammal.ArcticFox, SognMammal.LEXEMID_LOWERVALUE_ARCTIC_FOX);
		mapping.put(EnumMammal.Sheepdog, SognMammal.LEXEMID_LOWERVALUE_SHEEPDOG);
		mapping.put(EnumMammal.Mastiff, SognMammal.LEXEMID_LOWERVALUE_MASTIFF);
		mapping.put(EnumMammal.Greyhound, SognMammal.LEXEMID_LOWERVALUE_GREYHOUND);
		mapping.put(EnumMammal.Dachshund, SognMammal.LEXEMID_LOWERVALUE_DACHSHUND);
		mapping.put(EnumMammal.Cat, SognMammal.LEXEMID_LOWERVALUE_CAT);
		mapping.put(EnumMammal.HouseCat, SognMammal.LEXEMID_LOWERVALUE_HOUSE_CAT);
		mapping.put(EnumMammal.Lynx, SognMammal.LEXEMID_LOWERVALUE_LYNX);
		mapping.put(EnumMammal.WildCat, SognMammal.LEXEMID_LOWERVALUE_WILD_CAT);
		mapping.put(EnumMammal.Lion, SognMammal.LEXEMID_LOWERVALUE_LION);
		mapping.put(EnumMammal.Tiger, SognMammal.LEXEMID_LOWERVALUE_TIGER);
		mapping.put(EnumMammal.Leopard, SognMammal.LEXEMID_LOWERVALUE_LEOPARD);
		mapping.put(EnumMammal.Cheetah, SognMammal.LEXEMID_LOWERVALUE_CHEETAH);
		mapping.put(EnumMammal.Otter, SognMammal.LEXEMID_LOWERVALUE_OTTER);
		mapping.put(EnumMammal.PineMarten, SognMammal.LEXEMID_LOWERVALUE_PINE_MARTEN);
		mapping.put(EnumMammal.Badger, SognMammal.LEXEMID_LOWERVALUE_BADGER);
		mapping.put(EnumMammal.Weasel, SognMammal.LEXEMID_LOWERVALUE_WEASEL);
		mapping.put(EnumMammal.Stoat, SognMammal.LEXEMID_LOWERVALUE_STOAT);
		mapping.put(EnumMammal.Polecat, SognMammal.LEXEMID_LOWERVALUE_POLECAT);
		mapping.put(EnumMammal.Ferret, SognMammal.LEXEMID_LOWERVALUE_FERRET);
		mapping.put(EnumMammal.Wolverine, SognMammal.LEXEMID_LOWERVALUE_WOLVERINE);
		mapping.put(EnumMammal.Mink, SognMammal.LEXEMID_LOWERVALUE_MINK);
		mapping.put(EnumMammal.BrownBear, SognMammal.LEXEMID_LOWERVALUE_BROWN_BEAR);
		mapping.put(EnumMammal.PolarBear, SognMammal.LEXEMID_LOWERVALUE_POLAR_BEAR);
		mapping.put(EnumMammal.BlackBear, SognMammal.LEXEMID_LOWERVALUE_BLACK_BEAR);
		mapping.put(EnumMammal.Raccoon, SognMammal.LEXEMID_LOWERVALUE_RACCOON);
		mapping.put(EnumMammal.SpottedHyena, SognMammal.LEXEMID_LOWERVALUE_SPOTTED_HYENA);
		mapping.put(EnumMammal.CommonDolphin, SognMammal.LEXEMID_LOWERVALUE_COMMON_DOLPHIN);
		mapping.put(EnumMammal.Orca, SognMammal.LEXEMID_LOWERVALUE_ORCA);
		mapping.put(EnumMammal.SpermWhale, SognMammal.LEXEMID_LOWERVALUE_SPERM_WHALE);
		mapping.put(EnumMammal.HarbourPorpoise, SognMammal.LEXEMID_LOWERVALUE_HARBOUR_PORPOISE);
		mapping.put(EnumMammal.Narwhal, SognMammal.LEXEMID_LOWERVALUE_NARWHAL);
		mapping.put(EnumMammal.BlueWhale, SognMammal.LEXEMID_LOWERVALUE_BLUE_WHALE);
		mapping.put(EnumMammal.HumpbackWhale, SognMammal.LEXEMID_LOWERVALUE_HUMPBACK_WHALE);
		mapping.put(EnumMammal.Cow, SognMammal.LEXEMID_LOWERVALUE_COW);
		mapping.put(EnumMammal.Aurochs, SognMammal.LEXEMID_LOWERVALUE_AUROCHS);
		mapping.put(EnumMammal.WaterBuffalo, SognMammal.LEXEMID_LOWERVALUE_WATER_BUFFALO);
		mapping.put(EnumMammal.Bison, SognMammal.LEXEMID_LOWERVALUE_BISON);
		mapping.put(EnumMammal.Yak, SognMammal.LEXEMID_LOWERVALUE_YAK);
		mapping.put(EnumMammal.Sheep, SognMammal.LEXEMID_LOWERVALUE_SHEEP);
		mapping.put(EnumMammal.Goat, SognMammal.LEXEMID_LOWERVALUE_GOAT);
		mapping.put(EnumMammal.Ibex, SognMammal.LEXEMID_LOWERVALUE_IBEX);
		mapping.put(EnumMammal.Chamois, SognMammal.LEXEMID_LOWERVALUE_CHAMOIS);
		mapping.put(EnumMammal.Mouflon, SognMammal.LEXEMID_LOWERVALUE_MOUFLON);
		mapping.put(EnumMammal.RedDeer, SognMammal.LEXEMID_LOWERVALUE_RED_DEER);
		mapping.put(EnumMammal.RoeDeer, SognMammal.LEXEMID_LOWERVALUE_ROE_DEER);
		mapping.put(EnumMammal.FallowDeer, SognMammal.LEXEMID_LOWERVALUE_FALLOW_DEER);
		mapping.put(EnumMammal.Moose, SognMammal.LEXEMID_LOWERVALUE_MOOSE);
		mapping.put(EnumMammal.Reindeer, SognMammal.LEXEMID_LOWERVALUE_REINDEER);
		mapping.put(EnumMammal.WildBoar, SognMammal.LEXEMID_LOWERVALUE_WILD_BOAR);
		mapping.put(EnumMammal.DomesticPig, SognMammal.LEXEMID_LOWERVALUE_DOMESTIC_PIG);
		mapping.put(EnumMammal.Horse, SognMammal.LEXEMID_LOWERVALUE_HORSE);
		mapping.put(EnumMammal.Pony, SognMammal.LEXEMID_LOWERVALUE_PONY);
		mapping.put(EnumMammal.Donkey, SognMammal.LEXEMID_LOWERVALUE_DONKEY);
		mapping.put(EnumMammal.Mule, SognMammal.LEXEMID_LOWERVALUE_MULE);
		mapping.put(EnumMammal.Zebra, SognMammal.LEXEMID_LOWERVALUE_ZEBRA);
		mapping.put(EnumMammal.Dromedary, SognMammal.LEXEMID_LOWERVALUE_DROMEDARY);
		mapping.put(EnumMammal.BactrianCamel, SognMammal.LEXEMID_LOWERVALUE_BACTRIAN_CAMEL);
		mapping.put(EnumMammal.Llama, SognMammal.LEXEMID_LOWERVALUE_LLAMA);
		mapping.put(EnumMammal.Rhinoceros, SognMammal.LEXEMID_LOWERVALUE_RHINOCEROS);
		mapping.put(EnumMammal.Hippopotamus, SognMammal.LEXEMID_LOWERVALUE_HIPPOPOTAMUS);
		mapping.put(EnumMammal.Giraffe, SognMammal.LEXEMID_LOWERVALUE_GIRAFFE);
		mapping.put(EnumMammal.AfricanElephant, SognMammal.LEXEMID_LOWERVALUE_AFRICAN_ELEPHANT);
		mapping.put(EnumMammal.AsianElephant, SognMammal.LEXEMID_LOWERVALUE_ASIAN_ELEPHANT);
		mapping.put(EnumMammal.Armadillo, SognMammal.LEXEMID_LOWERVALUE_ARMADILLO);
		mapping.put(EnumMammal.Sloth, SognMammal.LEXEMID_LOWERVALUE_SLOTH);
		mapping.put(EnumMammal.Anteater, SognMammal.LEXEMID_LOWERVALUE_ANTEATER);
		mapping.put(EnumMammal.Rabbit, SognMammal.LEXEMID_LOWERVALUE_RABBIT);
		mapping.put(EnumMammal.DomesticRabbit, SognMammal.LEXEMID_LOWERVALUE_DOMESTIC_RABBIT);
		mapping.put(EnumMammal.BrownHare, SognMammal.LEXEMID_LOWERVALUE_BROWN_HARE);
		mapping.put(EnumMammal.MountainHare, SognMammal.LEXEMID_LOWERVALUE_MOUNTAIN_HARE);
		mapping.put(EnumMammal.Hedgehog, SognMammal.LEXEMID_LOWERVALUE_HEDGEHOG);
		mapping.put(EnumMammal.Mole, SognMammal.LEXEMID_LOWERVALUE_MOLE);
		mapping.put(EnumMammal.CommonShrew, SognMammal.LEXEMID_LOWERVALUE_COMMON_SHREW);
		mapping.put(EnumMammal.HarbourSeal, SognMammal.LEXEMID_LOWERVALUE_HARBOUR_SEAL);
		mapping.put(EnumMammal.GreySeal, SognMammal.LEXEMID_LOWERVALUE_GREY_SEAL);
		mapping.put(EnumMammal.SeaLion, SognMammal.LEXEMID_LOWERVALUE_SEA_LION);
		mapping.put(EnumMammal.Walrus, SognMammal.LEXEMID_LOWERVALUE_WALRUS);
		mapping.put(EnumMammal.RedKangaroo, SognMammal.LEXEMID_LOWERVALUE_RED_KANGAROO);
		mapping.put(EnumMammal.Wallaby, SognMammal.LEXEMID_LOWERVALUE_WALLABY);
		mapping.put(EnumMammal.Koala, SognMammal.LEXEMID_LOWERVALUE_KOALA);
		mapping.put(EnumMammal.Opossum, SognMammal.LEXEMID_LOWERVALUE_OPOSSUM);
		mapping.put(EnumMammal.Wombat, SognMammal.LEXEMID_LOWERVALUE_WOMBAT);
	}
}
