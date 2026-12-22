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

import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.objects.grouping.SognMammal;
import org.socialworld.objects.grouping.SognBird;
import org.socialworld.objects.grouping.SognFish;
import org.socialworld.objects.grouping.SognReptile;
import org.socialworld.objects.grouping.SognAmphibian;
import org.socialworld.objects.grouping.SognInsect;
import org.socialworld.objects.grouping.SognInvertebrate;
import org.socialworld.objects.grouping.SognMythicalCreature;

/**
 * The levels of the animals (groups and orders) without a class of their own: those with a word, and those that
 * are technical on purpose. GroupingLevelWords takes them in.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
final class AnimalLevelWords {

	private AnimalLevelWords() {
	}

	/** higher value, lower value and word of each level with a word */
	static final Object[][] LEVELS = {
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_PEOPLE, "people" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_MONKEY_ORDER, "monkey" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_RODENTS, "rodent" },	// group 3/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_SQUIRREL, "squirrel" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_RAT, "rat" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_BEAVER_ORDER, "beaver" },	// order 3/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_PORCUPINE_ORDER, "porcupine" },	// order 3/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_DORMOUSE_ORDER, "dormouse" },	// order 3/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_VOLE, "vole" },	// order 3/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_BATS, "bat" },	// group 4/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_BAT, "bat" },	// order 4/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_FLYING_FOX_ORDER, "flyingFox" },	// order 4/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_VAMPIRE_BAT_ORDER, "vampireBat" },	// order 4/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_PREDATORS, "predator" },	// group 5/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_MARTEN, "marten" },	// order 5/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_BEAR, "bear" },	// order 5/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_RACCOON_ORDER, "raccoon" },	// order 5/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_HYENA, "hyena" },	// order 5/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_WHALES, "whale" },	// group 6/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_DOLPHIN, "dolphin" },	// order 6/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_WHALE, "whale" },	// order 6/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_UNGULATES, "ungulate" },	// group 7/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_CATTLE, "cattle" },	// order 7/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_SHEEP_ORDER, "sheep" },	// order 7/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_DEER, "deer" },	// order 7/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_PIG, "pig" },	// order 7/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_HORSE_ORDER, "horse" },	// order 7/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_CAMEL, "camel" },	// order 7/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_RHINO, "rhino" },	// order 7/7/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_GIRAFFE_ORDER, "giraffe" },	// order 7/8/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_ELSEMAMMALS, "animal" },	// group 8/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_ELEPHANT, "elephant" },	// order 8/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_SLOTH_ORDER, "sloth" },	// order 8/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_HARE, "hare" },	// group 9/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_RABBIT_ORDER, "rabbit" },	// order 9/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_HARE_ORDER, "hare" },	// order 9/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_HEDGEHOG_GROUP, "hedgehog" },	// group 10/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_HEDGEHOG_ORDER, "hedgehog" },	// order 10/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_MOLE_ORDER, "mole" },	// order 10/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_SHREW, "shrew" },	// order 10/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_SEAL, "seal" },	// group 11/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_SEAL_ORDER, "seal" },	// order 11/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_SEA_LION_ORDER, "seaLion" },	// order 11/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_WALRUS_ORDER, "walrus" },	// order 11/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_MARSUPIALS, "marsupial" },	// group 12/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_KANGAROO, "kangaroo" },	// order 12/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_KOALA_ORDER, "koala" },	// order 12/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_OPOSSUM_ORDER, "opossum" },	// order 12/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL, SognMammal.LEXEMID_LOWERVALUE_WOMBAT_ORDER, "wombat" },	// order 12/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_STRUTHIONIFORMES, "ostrich" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_KIWI_ORDER, "kiwi" },	// order 1/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_EMU_ORDER, "emu" },	// order 1/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_RHEA_ORDER, "rhea" },	// order 1/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_SWIFT_ORDER, "swift" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_NIGHTJAR_ORDER, "nightjar" },	// order 2/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_GALLIFORMES, "gamebird" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_ANSERIFORMES, "waterfowl" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_CICONIIFORMES, "stork" },	// order 4/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_HERON, "heron" },	// order 4/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_CORMORANT_ORDER, "cormorant" },	// order 4/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_SHOREBIRD, "shorebird" },	// order 4/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_PENGUIN, "penguin" },	// order 4/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_FLAMINGO_ORDER, "flamingo" },	// order 4/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_LOON_ORDER, "loon" },	// order 4/7/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_GREBE, "grebe" },	// order 4/8/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_WOODPECKER, "woodpecker" },	// order 6/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_KINGFISHER_ORDER, "kingfisher" },	// order 6/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_CRANE_ORDER, "crane" },	// order 9/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_RAIL, "rail" },	// order 9/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD, SognBird.LEXEMID_LOWERVALUE_PARROT, "parrot" },	// order 10/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_CARP_ORDER, "carp" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_PIKE_ORDER, "pike" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_PERCH_ORDER, "perch" },	// order 2/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_CATFISH, "catfish" },	// order 2/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_BURBOT_ORDER, "burbot" },	// order 2/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_SALMON_ORDER, "salmon" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_TROUT, "trout" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_STURGEON_ORDER, "sturgeon" },	// order 3/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_EEL_ORDER, "eel" },	// order 4/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_LAMPREY_ORDER, "lamprey" },	// order 4/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_MORAY, "moray" },	// order 4/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_HERRING_ORDER, "herring" },	// order 5/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_MACKEREL_ORDER, "mackerel" },	// order 5/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_GARFISH_ORDER, "garfish" },	// order 5/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_COD_ORDER, "cod" },	// order 6/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_FLATFISH, "flatfish" },	// order 6/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_MONKFISH_ORDER, "monkfish" },	// order 6/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_TUNA_ORDER, "tuna" },	// order 7/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_SWORDFISH_ORDER, "swordfish" },	// order 7/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_SHARK_ORDER, "shark" },	// order 8/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_RAY, "ray" },	// order 8/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_PIRANHA_ORDER, "piranha" },	// order 9/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_PUFFERFISH_ORDER, "pufferfish" },	// order 9/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_CLOWNFISH_ORDER, "clownfish" },	// order 9/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_SEAHORSE_ORDER, "seahorse" },	// order 9/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_FLYING_FISH_ORDER, "flyingFish" },	// order 9/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_ELECTRIC_EEL_ORDER, "electricEel" },	// order 9/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_FISH, SognFish.LEXEMID_LOWERVALUE_SUNFISH, "sunfish" },	// order 9/7/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_GRASS_SNAKE_ORDER, "grassSnake" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_ADDER_ORDER, "adder" },	// order 1/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_PYTHON_ORDER, "python" },	// order 1/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_COBRA_ORDER, "cobra" },	// order 1/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_LIZARD_ORDER, "lizard" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_GECKO_ORDER, "gecko" },	// order 2/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_IGUANA_ORDER, "iguana" },	// order 2/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_MONITOR, "monitor" },	// order 2/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_SLOW_WORM_ORDER, "slowWorm" },	// order 2/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_CHAMELEON_ORDER, "chameleon" },	// order 2/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_TORTOISE_ORDER, "tortoise" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_TERRAPIN, "terrapin" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_SEA_TURTLE, "seaTurtle" },	// order 3/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_CROCODILE_ORDER, "crocodile" },	// order 4/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_ALLIGATOR_ORDER, "alligator" },	// order 4/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE, SognReptile.LEXEMID_LOWERVALUE_GHARIAL_ORDER, "gharial" },	// order 4/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_AMPHIBIAN, SognAmphibian.LEXEMID_LOWERVALUE_FROG_ORDER, "frog" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_AMPHIBIAN, SognAmphibian.LEXEMID_LOWERVALUE_TOAD, "toad" },	// order 1/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_AMPHIBIAN, SognAmphibian.LEXEMID_LOWERVALUE_NEWT_ORDER, "newt" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_AMPHIBIAN, SognAmphibian.LEXEMID_LOWERVALUE_SALAMANDER, "salamander" },	// order 2/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_AMPHIBIAN, SognAmphibian.LEXEMID_LOWERVALUE_CAECILIAN_ORDER, "caecilian" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_BEE, "bee" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_WASP_ORDER, "wasp" },	// order 1/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_ANT_ORDER, "ant" },	// order 1/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_TERMITE_ORDER, "termite" },	// order 1/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_BUTTERFLY_ORDER, "butterfly" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_MOTH, "moth" },	// order 2/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_SILKWORM_ORDER, "silkworm" },	// order 2/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_COCKCHAFER_ORDER, "cockchafer" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_STAG_BEETLE_ORDER, "stagBeetle" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_LADYBIRD_ORDER, "ladybird" },	// order 3/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_DUNG_BEETLE_ORDER, "dungBeetle" },	// order 3/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_GLOWWORM_ORDER, "glowworm" },	// order 3/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_GROUND_BEETLE_ORDER, "groundBeetle" },	// order 3/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_BARK_BEETLE_ORDER, "barkBeetle" },	// order 3/7/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_LEAF_BEETLE, "leafBeetle" },	// order 3/8/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_SCARAB, "scarab" },	// order 3/9/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_LONGHORN, "longhorn" },	// order 3/10/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_DIVING_BEETLE_ORDER, "divingBeetle" },	// order 3/11/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_FLY_ORDER, "fly" },	// order 4/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_MOSQUITO_ORDER, "mosquito" },	// order 4/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_GRASSHOPPER, "grasshopper" },	// order 5/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_CRICKET, "cricket" },	// order 5/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_CICADA_ORDER, "cicada" },	// order 5/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_MANTIS, "mantis" },	// order 5/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_STICK_INSECT_ORDER, "stickInsect" },	// order 5/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_DRAGONFLY_ORDER, "dragonfly" },	// order 6/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_DAMSELFLY_ORDER, "damselfly" },	// order 6/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_WEEVIL, "weevil" },	// order 7/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_FLOUR_MOTH_ORDER, "flourMoth" },	// order 7/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_COCKROACH_ORDER, "cockroach" },	// order 7/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_WOODWORM_ORDER, "woodworm" },	// order 7/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_FLEA_ORDER, "flea" },	// order 8/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_LOUSE_ORDER, "louse" },	// order 8/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_BUG, "bug" },	// order 8/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_EARWIG_ORDER, "earwig" },	// order 9/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_SILVERFISH_ORDER, "silverfish" },	// order 9/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_MAYFLY_ORDER, "mayfly" },	// order 9/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_CADDISFLY_ORDER, "caddisfly" },	// order 9/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT, SognInsect.LEXEMID_LOWERVALUE_POND_SKATER_ORDER, "pondSkater" },	// order 9/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SPIDER_ORDER, "spider" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_TARANTULA_ORDER, "tarantula" },	// order 1/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_HARVESTMAN_ORDER, "harvestman" },	// order 1/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_WIDOW, "widow" },	// order 1/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SCORPION_ORDER, "scorpion" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_TICK_ORDER, "tick" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_MITE_ORDER, "mite" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_CRAYFISH_ORDER, "crayfish" },	// order 4/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_LOBSTER_ORDER, "lobster" },	// order 4/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_CRAB, "crab" },	// order 4/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SHRIMP_ORDER, "shrimp" },	// order 4/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_BARNACLE_ORDER, "barnacle" },	// order 4/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_WATER_FLEA_ORDER, "waterFlea" },	// order 4/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_WOODLOUSE_ORDER, "woodlouse" },	// order 5/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_MILLIPEDE_ORDER, "millipede" },	// order 5/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_CENTIPEDE_ORDER, "centipede" },	// order 5/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SNAIL_ORDER, "snail" },	// order 6/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_WHELK_ORDER, "whelk" },	// order 6/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_MUSSEL_ORDER, "mussel" },	// order 7/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SQUID, "squid" },	// order 8/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_OCTOPUS_ORDER, "octopus" },	// order 8/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_NAUTILUS_ORDER, "nautilus" },	// order 8/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_EARTHWORM_ORDER, "earthworm" },	// order 9/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_LEECH_ORDER, "leech" },	// order 9/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_TAPEWORM_ORDER, "tapeworm" },	// order 9/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_ROUNDWORM_ORDER, "roundworm" },	// order 9/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_FLUKE, "fluke" },	// order 9/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_JELLYFISH, "jellyfish" },	// order 10/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_CORAL, "coral" },	// order 10/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SEA_ANEMONE_ORDER, "seaAnemone" },	// order 10/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_POLYP, "polyp" },	// order 10/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_STARFISH, "starfish" },	// order 11/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SEA_URCHIN_ORDER, "seaUrchin" },	// order 11/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SEA_CUCUMBER_ORDER, "seaCucumber" },	// order 11/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_SPONGE_ORDER, "sponge" },	// order 12/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_CRITTER, "critter" },	// group 13/0/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_WATER_BEAR, "waterBear" },	// order 13/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE, SognInvertebrate.LEXEMID_LOWERVALUE_COMB_JELLY_ORDER, "combJelly" },	// order 13/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_DRAGON_ORDER, "dragon" },	// order 1/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_LINDWORM_ORDER, "lindworm" },	// order 1/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_WYVERN_ORDER, "wyvern" },	// order 1/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_GRIFFIN_ORDER, "griffin" },	// order 2/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_CHIMERA_ORDER, "chimera" },	// order 2/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_CENTAUR_ORDER, "centaur" },	// order 2/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_SPHINX_ORDER, "sphinx" },	// order 2/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_HARPY_ORDER, "harpy" },	// order 2/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_WOLPERTINGER_ORDER, "wolpertinger" },	// order 2/6/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_UNICORN_ORDER, "unicorn" },	// order 3/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_PEGASUS_ORDER, "pegasus" },	// order 3/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_KELPIE_ORDER, "kelpie" },	// order 3/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_PHOENIX_ORDER, "phoenix" },	// order 4/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_THUNDERBIRD_ORDER, "thunderbird" },	// order 4/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_SEA_SERPENT_ORDER, "seaSerpent" },	// order 5/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_KRAKEN_ORDER, "kraken" },	// order 5/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_LEVIATHAN_ORDER, "leviathan" },	// order 5/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_MERMAID_ORDER, "mermaid" },	// order 5/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_BASILISK_ORDER, "basilisk" },	// order 6/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_HYDRA_ORDER, "hydra" },	// order 6/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_AMPHISBAENA_ORDER, "amphisbaena" },	// order 6/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_SPIDER_ORDER, "giantSpider" },	// order 7/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_WOLF_ORDER, "giantWolf" },	// order 7/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_BOAR_ORDER, "giantBoar" },	// order 7/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_ROC_ORDER, "roc" },	// order 7/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_RAT_ORDER, "giantRat" },	// order 7/5/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_GOLEM_ORDER, "golem" },	// order 8/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_YETI_ORDER, "yeti" },	// order 8/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_WOODWOSE_ORDER, "woodwose" },	// order 8/3/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_MINOTAUR_ORDER, "minotaur" },	// order 8/4/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_WILL_OWISP_ORDER, "willOWisp" },	// order 9/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_SELKIE_ORDER, "selkie" },	// order 10/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_KITSUNE_ORDER, "kitsune" },	// order 10/2/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_REVENANT_ORDER, "revenant" },	// order 11/1/0
			{ GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE, SognMythicalCreature.LEXEMID_LOWERVALUE_GHOUL_ORDER, "ghoul" },	// order 11/2/0
	};

	/** higher value and lower value of each level that is technical on purpose */
	static final Object[][] TECHNICAL_LEVELS = {
	};
}
