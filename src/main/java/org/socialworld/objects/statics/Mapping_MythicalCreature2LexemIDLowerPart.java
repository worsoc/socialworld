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
import org.socialworld.objects.enums.EnumMythicalCreature;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognMythicalCreature;

/**
 * The lower value of the lexem id of each class of the mythical creatures.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public class Mapping_MythicalCreature2LexemIDLowerPart {

	private static Mapping_MythicalCreature2LexemIDLowerPart instance;

	public static Mapping_MythicalCreature2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_MythicalCreature2LexemIDLowerPart();
		}
		return instance;
	}

	private EnumMap<EnumMythicalCreature, Integer> mapping = new EnumMap<>(EnumMythicalCreature.class);

	public int get(EnumMythicalCreature key) {
		if (key == EnumMythicalCreature.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}

	private Mapping_MythicalCreature2LexemIDLowerPart() {
		mapping.put(EnumMythicalCreature.Dragonkin, SognMythicalCreature.LEXEMID_LOWERVALUE_DRAGONKIN);
		mapping.put(EnumMythicalCreature.Dragon, SognMythicalCreature.LEXEMID_LOWERVALUE_DRAGON);
		mapping.put(EnumMythicalCreature.Lindworm, SognMythicalCreature.LEXEMID_LOWERVALUE_LINDWORM);
		mapping.put(EnumMythicalCreature.Tatzelwurm, SognMythicalCreature.LEXEMID_LOWERVALUE_TATZELWURM);
		mapping.put(EnumMythicalCreature.Wyvern, SognMythicalCreature.LEXEMID_LOWERVALUE_WYVERN);
		mapping.put(EnumMythicalCreature.HybridBeast, SognMythicalCreature.LEXEMID_LOWERVALUE_HYBRID_BEAST);
		mapping.put(EnumMythicalCreature.Griffin, SognMythicalCreature.LEXEMID_LOWERVALUE_GRIFFIN);
		mapping.put(EnumMythicalCreature.Hippogryph, SognMythicalCreature.LEXEMID_LOWERVALUE_HIPPOGRYPH);
		mapping.put(EnumMythicalCreature.Chimera, SognMythicalCreature.LEXEMID_LOWERVALUE_CHIMERA);
		mapping.put(EnumMythicalCreature.Manticore, SognMythicalCreature.LEXEMID_LOWERVALUE_MANTICORE);
		mapping.put(EnumMythicalCreature.Centaur, SognMythicalCreature.LEXEMID_LOWERVALUE_CENTAUR);
		mapping.put(EnumMythicalCreature.Sphinx, SognMythicalCreature.LEXEMID_LOWERVALUE_SPHINX);
		mapping.put(EnumMythicalCreature.Harpy, SognMythicalCreature.LEXEMID_LOWERVALUE_HARPY);
		mapping.put(EnumMythicalCreature.Wolpertinger, SognMythicalCreature.LEXEMID_LOWERVALUE_WOLPERTINGER);
		mapping.put(EnumMythicalCreature.WonderHorse, SognMythicalCreature.LEXEMID_LOWERVALUE_WONDER_HORSE);
		mapping.put(EnumMythicalCreature.Unicorn, SognMythicalCreature.LEXEMID_LOWERVALUE_UNICORN);
		mapping.put(EnumMythicalCreature.Pegasus, SognMythicalCreature.LEXEMID_LOWERVALUE_PEGASUS);
		mapping.put(EnumMythicalCreature.Kelpie, SognMythicalCreature.LEXEMID_LOWERVALUE_KELPIE);
		mapping.put(EnumMythicalCreature.Firebird, SognMythicalCreature.LEXEMID_LOWERVALUE_FIREBIRD);
		mapping.put(EnumMythicalCreature.Phoenix, SognMythicalCreature.LEXEMID_LOWERVALUE_PHOENIX);
		mapping.put(EnumMythicalCreature.Thunderbird, SognMythicalCreature.LEXEMID_LOWERVALUE_THUNDERBIRD);
		mapping.put(EnumMythicalCreature.SeaMonster, SognMythicalCreature.LEXEMID_LOWERVALUE_SEA_MONSTER);
		mapping.put(EnumMythicalCreature.SeaSerpent, SognMythicalCreature.LEXEMID_LOWERVALUE_SEA_SERPENT);
		mapping.put(EnumMythicalCreature.Kraken, SognMythicalCreature.LEXEMID_LOWERVALUE_KRAKEN);
		mapping.put(EnumMythicalCreature.Leviathan, SognMythicalCreature.LEXEMID_LOWERVALUE_LEVIATHAN);
		mapping.put(EnumMythicalCreature.Mermaid, SognMythicalCreature.LEXEMID_LOWERVALUE_MERMAID);
		mapping.put(EnumMythicalCreature.Hippocampus, SognMythicalCreature.LEXEMID_LOWERVALUE_HIPPOCAMPUS);
		mapping.put(EnumMythicalCreature.SerpentBeast, SognMythicalCreature.LEXEMID_LOWERVALUE_SERPENT_BEAST);
		mapping.put(EnumMythicalCreature.Basilisk, SognMythicalCreature.LEXEMID_LOWERVALUE_BASILISK);
		mapping.put(EnumMythicalCreature.Cockatrice, SognMythicalCreature.LEXEMID_LOWERVALUE_COCKATRICE);
		mapping.put(EnumMythicalCreature.Hydra, SognMythicalCreature.LEXEMID_LOWERVALUE_HYDRA);
		mapping.put(EnumMythicalCreature.Amphisbaena, SognMythicalCreature.LEXEMID_LOWERVALUE_AMPHISBAENA);
		mapping.put(EnumMythicalCreature.GiantBeast, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_BEAST);
		mapping.put(EnumMythicalCreature.GiantSpider, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_SPIDER);
		mapping.put(EnumMythicalCreature.GiantWolf, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_WOLF);
		mapping.put(EnumMythicalCreature.GiantBoar, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_BOAR);
		mapping.put(EnumMythicalCreature.Roc, SognMythicalCreature.LEXEMID_LOWERVALUE_ROC);
		mapping.put(EnumMythicalCreature.GiantRat, SognMythicalCreature.LEXEMID_LOWERVALUE_GIANT_RAT);
		mapping.put(EnumMythicalCreature.Brute, SognMythicalCreature.LEXEMID_LOWERVALUE_BRUTE);
		mapping.put(EnumMythicalCreature.Golem, SognMythicalCreature.LEXEMID_LOWERVALUE_GOLEM);
		mapping.put(EnumMythicalCreature.Yeti, SognMythicalCreature.LEXEMID_LOWERVALUE_YETI);
		mapping.put(EnumMythicalCreature.Woodwose, SognMythicalCreature.LEXEMID_LOWERVALUE_WOODWOSE);
		mapping.put(EnumMythicalCreature.Minotaur, SognMythicalCreature.LEXEMID_LOWERVALUE_MINOTAUR);
		mapping.put(EnumMythicalCreature.Sprite, SognMythicalCreature.LEXEMID_LOWERVALUE_SPRITE);
		mapping.put(EnumMythicalCreature.WillOWisp, SognMythicalCreature.LEXEMID_LOWERVALUE_WILL_OWISP);
		mapping.put(EnumMythicalCreature.Shapeshifter, SognMythicalCreature.LEXEMID_LOWERVALUE_SHAPESHIFTER);
		mapping.put(EnumMythicalCreature.Selkie, SognMythicalCreature.LEXEMID_LOWERVALUE_SELKIE);
		mapping.put(EnumMythicalCreature.Kitsune, SognMythicalCreature.LEXEMID_LOWERVALUE_KITSUNE);
		mapping.put(EnumMythicalCreature.Undead, SognMythicalCreature.LEXEMID_LOWERVALUE_UNDEAD);
		mapping.put(EnumMythicalCreature.Revenant, SognMythicalCreature.LEXEMID_LOWERVALUE_REVENANT);
		mapping.put(EnumMythicalCreature.Mummy, SognMythicalCreature.LEXEMID_LOWERVALUE_MUMMY);
		mapping.put(EnumMythicalCreature.Skeleton, SognMythicalCreature.LEXEMID_LOWERVALUE_SKELETON);
		mapping.put(EnumMythicalCreature.Ghoul, SognMythicalCreature.LEXEMID_LOWERVALUE_GHOUL);
	}
}
