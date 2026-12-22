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

import org.socialworld.objects.enums.EnumMythicalCreature;

/**
 * The word of each class of the mythical creatures: English everyday words, lower case,
 * compound words in camel case; names in capitals are technical (no everyday word). Only lexems are unique,
 * a word may stand for several of them.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_MythicalCreature2WordString {

	private static Mapping_MythicalCreature2WordString instance;

	public static Mapping_MythicalCreature2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_MythicalCreature2WordString();
		}
		return instance;
	}

	private EnumMap<EnumMythicalCreature, String> mapping = new EnumMap<>(EnumMythicalCreature.class);

	public String get(EnumMythicalCreature key) {
		if (key == EnumMythicalCreature.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}

	private Mapping_MythicalCreature2WordString() {
		mapping.put(EnumMythicalCreature.Dragonkin, "dragon");
		mapping.put(EnumMythicalCreature.Dragon, "dragon");
		mapping.put(EnumMythicalCreature.Lindworm, "lindworm");
		mapping.put(EnumMythicalCreature.Tatzelwurm, "tatzelwurm");
		mapping.put(EnumMythicalCreature.Wyvern, "wyvern");
		mapping.put(EnumMythicalCreature.HybridBeast, "beast");
		mapping.put(EnumMythicalCreature.Griffin, "griffin");
		mapping.put(EnumMythicalCreature.Hippogryph, "hippogryph");
		mapping.put(EnumMythicalCreature.Chimera, "chimera");
		mapping.put(EnumMythicalCreature.Manticore, "manticore");
		mapping.put(EnumMythicalCreature.Centaur, "centaur");
		mapping.put(EnumMythicalCreature.Sphinx, "sphinx");
		mapping.put(EnumMythicalCreature.Harpy, "harpy");
		mapping.put(EnumMythicalCreature.Wolpertinger, "wolpertinger");
		mapping.put(EnumMythicalCreature.WonderHorse, "unicorn");
		mapping.put(EnumMythicalCreature.Unicorn, "unicorn");
		mapping.put(EnumMythicalCreature.Pegasus, "pegasus");
		mapping.put(EnumMythicalCreature.Kelpie, "kelpie");
		mapping.put(EnumMythicalCreature.Firebird, "phoenix");
		mapping.put(EnumMythicalCreature.Phoenix, "phoenix");
		mapping.put(EnumMythicalCreature.Thunderbird, "thunderbird");
		mapping.put(EnumMythicalCreature.SeaMonster, "seaSerpent");
		mapping.put(EnumMythicalCreature.SeaSerpent, "seaSerpent");
		mapping.put(EnumMythicalCreature.Kraken, "kraken");
		mapping.put(EnumMythicalCreature.Leviathan, "leviathan");
		mapping.put(EnumMythicalCreature.Mermaid, "mermaid");
		mapping.put(EnumMythicalCreature.Hippocampus, "hippocampus");
		mapping.put(EnumMythicalCreature.SerpentBeast, "basilisk");
		mapping.put(EnumMythicalCreature.Basilisk, "basilisk");
		mapping.put(EnumMythicalCreature.Cockatrice, "cockatrice");
		mapping.put(EnumMythicalCreature.Hydra, "hydra");
		mapping.put(EnumMythicalCreature.Amphisbaena, "amphisbaena");
		mapping.put(EnumMythicalCreature.GiantBeast, "giantBeast");
		mapping.put(EnumMythicalCreature.GiantSpider, "giantSpider");
		mapping.put(EnumMythicalCreature.GiantWolf, "giantWolf");
		mapping.put(EnumMythicalCreature.GiantBoar, "giantBoar");
		mapping.put(EnumMythicalCreature.Roc, "roc");
		mapping.put(EnumMythicalCreature.GiantRat, "giantRat");
		mapping.put(EnumMythicalCreature.Brute, "brute");
		mapping.put(EnumMythicalCreature.Golem, "golem");
		mapping.put(EnumMythicalCreature.Yeti, "yeti");
		mapping.put(EnumMythicalCreature.Woodwose, "woodwose");
		mapping.put(EnumMythicalCreature.Minotaur, "minotaur");
		mapping.put(EnumMythicalCreature.Sprite, "sprite");
		mapping.put(EnumMythicalCreature.WillOWisp, "willOWisp");
		mapping.put(EnumMythicalCreature.Shapeshifter, "shapeshifter");
		mapping.put(EnumMythicalCreature.Selkie, "selkie");
		mapping.put(EnumMythicalCreature.Kitsune, "kitsune");
		mapping.put(EnumMythicalCreature.Undead, "undead");
		mapping.put(EnumMythicalCreature.Revenant, "revenant");
		mapping.put(EnumMythicalCreature.Mummy, "mummy");
		mapping.put(EnumMythicalCreature.Skeleton, "skeleton");
		mapping.put(EnumMythicalCreature.Ghoul, "ghoul");
	}
}
