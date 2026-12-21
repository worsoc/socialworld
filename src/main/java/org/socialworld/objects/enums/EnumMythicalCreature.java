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
package org.socialworld.objects.enums;

/**
 * The classes of the mythical creatures, each with its full class name.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public enum EnumMythicalCreature {

	ignore("ignore"),
	Dragonkin("org.socialworld.objects.concrete.animals.mythicalcreatures.Dragonkin"),
	Dragon("org.socialworld.objects.concrete.animals.mythicalcreatures.dragonkin.Dragon"),
	Lindworm("org.socialworld.objects.concrete.animals.mythicalcreatures.dragonkin.Lindworm"),
	Tatzelwurm("org.socialworld.objects.concrete.animals.mythicalcreatures.dragonkin.Tatzelwurm"),
	Wyvern("org.socialworld.objects.concrete.animals.mythicalcreatures.dragonkin.Wyvern"),
	HybridBeast("org.socialworld.objects.concrete.animals.mythicalcreatures.HybridBeast"),
	Griffin("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Griffin"),
	Hippogryph("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Hippogryph"),
	Chimera("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Chimera"),
	Manticore("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Manticore"),
	Centaur("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Centaur"),
	Sphinx("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Sphinx"),
	Harpy("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Harpy"),
	Wolpertinger("org.socialworld.objects.concrete.animals.mythicalcreatures.hybridbeast.Wolpertinger"),
	WonderHorse("org.socialworld.objects.concrete.animals.mythicalcreatures.WonderHorse"),
	Unicorn("org.socialworld.objects.concrete.animals.mythicalcreatures.wonderhorse.Unicorn"),
	Pegasus("org.socialworld.objects.concrete.animals.mythicalcreatures.wonderhorse.Pegasus"),
	Kelpie("org.socialworld.objects.concrete.animals.mythicalcreatures.wonderhorse.Kelpie"),
	Firebird("org.socialworld.objects.concrete.animals.mythicalcreatures.Firebird"),
	Phoenix("org.socialworld.objects.concrete.animals.mythicalcreatures.firebird.Phoenix"),
	Thunderbird("org.socialworld.objects.concrete.animals.mythicalcreatures.firebird.Thunderbird"),
	SeaMonster("org.socialworld.objects.concrete.animals.mythicalcreatures.SeaMonster"),
	SeaSerpent("org.socialworld.objects.concrete.animals.mythicalcreatures.seamonster.SeaSerpent"),
	Kraken("org.socialworld.objects.concrete.animals.mythicalcreatures.seamonster.Kraken"),
	Leviathan("org.socialworld.objects.concrete.animals.mythicalcreatures.seamonster.Leviathan"),
	Mermaid("org.socialworld.objects.concrete.animals.mythicalcreatures.seamonster.Mermaid"),
	Hippocampus("org.socialworld.objects.concrete.animals.mythicalcreatures.seamonster.Hippocampus"),
	SerpentBeast("org.socialworld.objects.concrete.animals.mythicalcreatures.SerpentBeast"),
	Basilisk("org.socialworld.objects.concrete.animals.mythicalcreatures.serpentbeast.Basilisk"),
	Cockatrice("org.socialworld.objects.concrete.animals.mythicalcreatures.serpentbeast.Cockatrice"),
	Hydra("org.socialworld.objects.concrete.animals.mythicalcreatures.serpentbeast.Hydra"),
	Amphisbaena("org.socialworld.objects.concrete.animals.mythicalcreatures.serpentbeast.Amphisbaena"),
	GiantBeast("org.socialworld.objects.concrete.animals.mythicalcreatures.GiantBeast"),
	GiantSpider("org.socialworld.objects.concrete.animals.mythicalcreatures.giantbeast.GiantSpider"),
	GiantWolf("org.socialworld.objects.concrete.animals.mythicalcreatures.giantbeast.GiantWolf"),
	GiantBoar("org.socialworld.objects.concrete.animals.mythicalcreatures.giantbeast.GiantBoar"),
	Roc("org.socialworld.objects.concrete.animals.mythicalcreatures.giantbeast.Roc"),
	GiantRat("org.socialworld.objects.concrete.animals.mythicalcreatures.giantbeast.GiantRat"),
	Brute("org.socialworld.objects.concrete.animals.mythicalcreatures.Brute"),
	Golem("org.socialworld.objects.concrete.animals.mythicalcreatures.brute.Golem"),
	Yeti("org.socialworld.objects.concrete.animals.mythicalcreatures.brute.Yeti"),
	Woodwose("org.socialworld.objects.concrete.animals.mythicalcreatures.brute.Woodwose"),
	Minotaur("org.socialworld.objects.concrete.animals.mythicalcreatures.brute.Minotaur"),
	Sprite("org.socialworld.objects.concrete.animals.mythicalcreatures.Sprite"),
	WillOWisp("org.socialworld.objects.concrete.animals.mythicalcreatures.sprite.WillOWisp"),
	Shapeshifter("org.socialworld.objects.concrete.animals.mythicalcreatures.Shapeshifter"),
	Selkie("org.socialworld.objects.concrete.animals.mythicalcreatures.shapeshifter.Selkie"),
	Kitsune("org.socialworld.objects.concrete.animals.mythicalcreatures.shapeshifter.Kitsune"),
	Undead("org.socialworld.objects.concrete.animals.mythicalcreatures.Undead"),
	Revenant("org.socialworld.objects.concrete.animals.mythicalcreatures.undead.Revenant"),
	Mummy("org.socialworld.objects.concrete.animals.mythicalcreatures.undead.Mummy"),
	Skeleton("org.socialworld.objects.concrete.animals.mythicalcreatures.undead.Skeleton"),
	Ghoul("org.socialworld.objects.concrete.animals.mythicalcreatures.undead.Ghoul");

	private String className;

	private EnumMythicalCreature(String className) {
		this.className = className;
	}

	/**
	 * The method returns the enum name which belongs to the parameter className
	 * 
	 * @param className
	 * @return EnumMythicalCreature name
	 */
	public static EnumMythicalCreature getName(String className) {
		for (EnumMythicalCreature value : EnumMythicalCreature.values())
			if (className != null && className.equals(value.className))
				return value;
		return ignore;
	}

	/** @return the full class name, "ignore" for ignore */
	public String getClassName() {
		return className;
	}
}
