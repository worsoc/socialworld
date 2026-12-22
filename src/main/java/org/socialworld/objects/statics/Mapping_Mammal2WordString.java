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

import org.socialworld.objects.enums.EnumMammal;

/**
 * The word of each class of the mammals: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_Mammal2WordString {

	private static Mapping_Mammal2WordString instance;

	public static Mapping_Mammal2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Mammal2WordString();
		}
		return instance;
	}

	private EnumMap<EnumMammal, String> mapping = new EnumMap<>(EnumMammal.class);

	public String get(EnumMammal key) {
		if (key == EnumMammal.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_Mammal2WordString() {
		mapping.put(EnumMammal.Humanoid, "humanoid");
		mapping.put(EnumMammal.Human, "human");
		mapping.put(EnumMammal.Elf, "elf");
		mapping.put(EnumMammal.Dwarf, "dwarf");
		mapping.put(EnumMammal.Gnome, "gnome");
		mapping.put(EnumMammal.Troll, "troll");
		mapping.put(EnumMammal.Ogre, "ogre");
		mapping.put(EnumMammal.Giant, "giant");
		mapping.put(EnumMammal.Kobold, "kobold");
		mapping.put(EnumMammal.Pixie, "pixie");
		mapping.put(EnumMammal.Fairy, "fairy");
		mapping.put(EnumMammal.Primate, "primate");
		mapping.put(EnumMammal.Monkey, "monkey");
		mapping.put(EnumMammal.Chimpanzee, "chimpanzee");
		mapping.put(EnumMammal.Gorilla, "gorilla");
		mapping.put(EnumMammal.Orangutan, "orangutan");
		mapping.put(EnumMammal.Baboon, "baboon");
		mapping.put(EnumMammal.Macaque, "macaque");
		mapping.put(EnumMammal.RedSquirrel, "redSquirrel");
		mapping.put(EnumMammal.Marmot, "marmot");
		mapping.put(EnumMammal.Chipmunk, "chipmunk");
		mapping.put(EnumMammal.BrownRat, "brownRat");
		mapping.put(EnumMammal.RatSwarm, "ratSwarm");
		mapping.put(EnumMammal.HouseMouse, "houseMouse");
		mapping.put(EnumMammal.FieldMouse, "fieldMouse");
		mapping.put(EnumMammal.Hamster, "hamster");
		mapping.put(EnumMammal.Beaver, "beaver");
		mapping.put(EnumMammal.Porcupine, "porcupine");
		mapping.put(EnumMammal.Dormouse, "dormouse");
		mapping.put(EnumMammal.WaterVole, "waterVole");
		mapping.put(EnumMammal.FieldVole, "fieldVole");
		mapping.put(EnumMammal.Pipistrelle, "pipistrelle");
		mapping.put(EnumMammal.Noctule, "noctule");
		mapping.put(EnumMammal.LongEaredBat, "longEaredBat");
		mapping.put(EnumMammal.FlyingFox, "flyingFox");
		mapping.put(EnumMammal.VampireBat, "vampireBat");
		mapping.put(EnumMammal.Dog, "dog");
		mapping.put(EnumMammal.Husky, "husky");
		mapping.put(EnumMammal.Chihuahua, "chihuahua");
		mapping.put(EnumMammal.Wolf, "wolf");
		mapping.put(EnumMammal.RedFox, "redFox");
		mapping.put(EnumMammal.Jackal, "jackal");
		mapping.put(EnumMammal.ArcticFox, "arcticFox");
		mapping.put(EnumMammal.Sheepdog, "sheepdog");
		mapping.put(EnumMammal.Mastiff, "mastiff");
		mapping.put(EnumMammal.Greyhound, "greyhound");
		mapping.put(EnumMammal.Dachshund, "dachshund");
		mapping.put(EnumMammal.Cat, "cat");
		mapping.put(EnumMammal.HouseCat, "houseCat");
		mapping.put(EnumMammal.Lynx, "lynx");
		mapping.put(EnumMammal.WildCat, "wildCat");
		mapping.put(EnumMammal.Lion, "lion");
		mapping.put(EnumMammal.Tiger, "tiger");
		mapping.put(EnumMammal.Leopard, "leopard");
		mapping.put(EnumMammal.Cheetah, "cheetah");
		mapping.put(EnumMammal.Otter, "otter");
		mapping.put(EnumMammal.PineMarten, "pineMarten");
		mapping.put(EnumMammal.Badger, "badger");
		mapping.put(EnumMammal.Weasel, "weasel");
		mapping.put(EnumMammal.Stoat, "stoat");
		mapping.put(EnumMammal.Polecat, "polecat");
		mapping.put(EnumMammal.Ferret, "ferret");
		mapping.put(EnumMammal.Wolverine, "wolverine");
		mapping.put(EnumMammal.Mink, "mink");
		mapping.put(EnumMammal.BrownBear, "brownBear");
		mapping.put(EnumMammal.PolarBear, "polarBear");
		mapping.put(EnumMammal.BlackBear, "blackBear");
		mapping.put(EnumMammal.Raccoon, "raccoon");
		mapping.put(EnumMammal.SpottedHyena, "spottedHyena");
		mapping.put(EnumMammal.CommonDolphin, "commonDolphin");
		mapping.put(EnumMammal.Orca, "orca");
		mapping.put(EnumMammal.SpermWhale, "spermWhale");
		mapping.put(EnumMammal.HarbourPorpoise, "harbourPorpoise");
		mapping.put(EnumMammal.Narwhal, "narwhal");
		mapping.put(EnumMammal.BlueWhale, "blueWhale");
		mapping.put(EnumMammal.HumpbackWhale, "humpbackWhale");
		mapping.put(EnumMammal.Cow, "cow");
		mapping.put(EnumMammal.Aurochs, "aurochs");
		mapping.put(EnumMammal.WaterBuffalo, "waterBuffalo");
		mapping.put(EnumMammal.Bison, "bison");
		mapping.put(EnumMammal.Yak, "yak");
		mapping.put(EnumMammal.Sheep, "sheep");
		mapping.put(EnumMammal.Goat, "goat");
		mapping.put(EnumMammal.Ibex, "ibex");
		mapping.put(EnumMammal.Chamois, "chamois");
		mapping.put(EnumMammal.Mouflon, "mouflon");
		mapping.put(EnumMammal.RedDeer, "redDeer");
		mapping.put(EnumMammal.RoeDeer, "roeDeer");
		mapping.put(EnumMammal.FallowDeer, "fallowDeer");
		mapping.put(EnumMammal.Moose, "moose");
		mapping.put(EnumMammal.Reindeer, "reindeer");
		mapping.put(EnumMammal.WildBoar, "wildBoar");
		mapping.put(EnumMammal.DomesticPig, "domesticPig");
		mapping.put(EnumMammal.Horse, "horse");
		mapping.put(EnumMammal.Pony, "pony");
		mapping.put(EnumMammal.Donkey, "donkey");
		mapping.put(EnumMammal.Mule, "mule");
		mapping.put(EnumMammal.Zebra, "zebra");
		mapping.put(EnumMammal.Dromedary, "dromedary");
		mapping.put(EnumMammal.BactrianCamel, "bactrianCamel");
		mapping.put(EnumMammal.Llama, "llama");
		mapping.put(EnumMammal.Rhinoceros, "rhinoceros");
		mapping.put(EnumMammal.Hippopotamus, "hippopotamus");
		mapping.put(EnumMammal.Giraffe, "giraffe");
		mapping.put(EnumMammal.AfricanElephant, "africanElephant");
		mapping.put(EnumMammal.AsianElephant, "asianElephant");
		mapping.put(EnumMammal.Armadillo, "armadillo");
		mapping.put(EnumMammal.Sloth, "sloth");
		mapping.put(EnumMammal.Anteater, "anteater");
		mapping.put(EnumMammal.Rabbit, "rabbit");
		mapping.put(EnumMammal.DomesticRabbit, "domesticRabbit");
		mapping.put(EnumMammal.BrownHare, "brownHare");
		mapping.put(EnumMammal.MountainHare, "mountainHare");
		mapping.put(EnumMammal.Hedgehog, "hedgehog");
		mapping.put(EnumMammal.Mole, "mole");
		mapping.put(EnumMammal.CommonShrew, "commonShrew");
		mapping.put(EnumMammal.HarbourSeal, "harbourSeal");
		mapping.put(EnumMammal.GreySeal, "greySeal");
		mapping.put(EnumMammal.SeaLion, "seaLion");
		mapping.put(EnumMammal.Walrus, "walrus");
		mapping.put(EnumMammal.RedKangaroo, "redKangaroo");
		mapping.put(EnumMammal.Wallaby, "wallaby");
		mapping.put(EnumMammal.Koala, "koala");
		mapping.put(EnumMammal.Opossum, "opossum");
		mapping.put(EnumMammal.Wombat, "wombat");
	}
}
