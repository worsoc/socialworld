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
package org.socialworld.objects.enums;

/**
 * The classes of the mammals, each with its full class name.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public enum EnumMammal {

	ignore("ignore"),
	Humanoid("org.socialworld.objects.Humanoid"),
	Human("org.socialworld.objects.Human"),
	Elf("org.socialworld.objects.concrete.animals.mammals.humanoid.Elf"),
	Dwarf("org.socialworld.objects.concrete.animals.mammals.humanoid.Dwarf"),
	Gnome("org.socialworld.objects.concrete.animals.mammals.humanoid.Gnome"),
	Troll("org.socialworld.objects.concrete.animals.mammals.humanoid.Troll"),
	Ogre("org.socialworld.objects.concrete.animals.mammals.humanoid.Ogre"),
	Giant("org.socialworld.objects.concrete.animals.mammals.humanoid.Giant"),
	Kobold("org.socialworld.objects.concrete.animals.mammals.humanoid.Kobold"),
	Pixie("org.socialworld.objects.concrete.animals.mammals.humanoid.Pixie"),
	Fairy("org.socialworld.objects.concrete.animals.mammals.humanoid.Fairy"),
	Primate("org.socialworld.objects.concrete.animals.Primate"),
	Monkey("org.socialworld.objects.concrete.animals.mammals.primate.Monkey"),
	Chimpanzee("org.socialworld.objects.concrete.animals.mammals.primate.Chimpanzee"),
	Gorilla("org.socialworld.objects.concrete.animals.mammals.primate.Gorilla"),
	Orangutan("org.socialworld.objects.concrete.animals.mammals.primate.Orangutan"),
	Baboon("org.socialworld.objects.concrete.animals.mammals.primate.Baboon"),
	Macaque("org.socialworld.objects.concrete.animals.mammals.primate.Macaque"),
	RedSquirrel("org.socialworld.objects.concrete.animals.mammals.rodent.RedSquirrel"),
	Marmot("org.socialworld.objects.concrete.animals.mammals.rodent.Marmot"),
	Chipmunk("org.socialworld.objects.concrete.animals.mammals.rodent.Chipmunk"),
	BrownRat("org.socialworld.objects.concrete.animals.mammals.rodent.BrownRat"),
	RatSwarm("org.socialworld.objects.concrete.animals.mammals.rodent.RatSwarm"),
	HouseMouse("org.socialworld.objects.concrete.animals.mammals.rodent.HouseMouse"),
	FieldMouse("org.socialworld.objects.concrete.animals.mammals.rodent.FieldMouse"),
	Hamster("org.socialworld.objects.concrete.animals.mammals.rodent.Hamster"),
	Beaver("org.socialworld.objects.concrete.animals.mammals.rodent.Beaver"),
	Porcupine("org.socialworld.objects.concrete.animals.mammals.rodent.Porcupine"),
	Dormouse("org.socialworld.objects.concrete.animals.mammals.rodent.Dormouse"),
	WaterVole("org.socialworld.objects.concrete.animals.mammals.rodent.WaterVole"),
	FieldVole("org.socialworld.objects.concrete.animals.mammals.rodent.FieldVole"),
	Pipistrelle("org.socialworld.objects.concrete.animals.mammals.bat.Pipistrelle"),
	Noctule("org.socialworld.objects.concrete.animals.mammals.bat.Noctule"),
	LongEaredBat("org.socialworld.objects.concrete.animals.mammals.bat.LongEaredBat"),
	FlyingFox("org.socialworld.objects.concrete.animals.mammals.bat.FlyingFox"),
	VampireBat("org.socialworld.objects.concrete.animals.mammals.bat.VampireBat"),
	Dog("org.socialworld.objects.concrete.animals.mammals.Dog"),
	Husky("org.socialworld.objects.concrete.animals.mammals.Husky"),
	Chihuahua("org.socialworld.objects.concrete.animals.mammals.Chihuahua"),
	Wolf("org.socialworld.objects.concrete.animals.mammals.predator.Wolf"),
	RedFox("org.socialworld.objects.concrete.animals.mammals.predator.RedFox"),
	Jackal("org.socialworld.objects.concrete.animals.mammals.predator.Jackal"),
	ArcticFox("org.socialworld.objects.concrete.animals.mammals.predator.ArcticFox"),
	Sheepdog("org.socialworld.objects.concrete.animals.mammals.predator.Sheepdog"),
	Mastiff("org.socialworld.objects.concrete.animals.mammals.predator.Mastiff"),
	Greyhound("org.socialworld.objects.concrete.animals.mammals.predator.Greyhound"),
	Dachshund("org.socialworld.objects.concrete.animals.mammals.predator.Dachshund"),
	Cat("org.socialworld.objects.concrete.animals.mammals.predator.Cat"),
	HouseCat("org.socialworld.objects.concrete.animals.mammals.predator.HouseCat"),
	Lynx("org.socialworld.objects.concrete.animals.mammals.predator.Lynx"),
	WildCat("org.socialworld.objects.concrete.animals.mammals.predator.WildCat"),
	Lion("org.socialworld.objects.concrete.animals.mammals.predator.Lion"),
	Tiger("org.socialworld.objects.concrete.animals.mammals.predator.Tiger"),
	Leopard("org.socialworld.objects.concrete.animals.mammals.predator.Leopard"),
	Cheetah("org.socialworld.objects.concrete.animals.mammals.predator.Cheetah"),
	Otter("org.socialworld.objects.concrete.animals.mammals.predator.Otter"),
	PineMarten("org.socialworld.objects.concrete.animals.mammals.predator.PineMarten"),
	Badger("org.socialworld.objects.concrete.animals.mammals.predator.Badger"),
	Weasel("org.socialworld.objects.concrete.animals.mammals.predator.Weasel"),
	Stoat("org.socialworld.objects.concrete.animals.mammals.predator.Stoat"),
	Polecat("org.socialworld.objects.concrete.animals.mammals.predator.Polecat"),
	Ferret("org.socialworld.objects.concrete.animals.mammals.predator.Ferret"),
	Wolverine("org.socialworld.objects.concrete.animals.mammals.predator.Wolverine"),
	Mink("org.socialworld.objects.concrete.animals.mammals.predator.Mink"),
	BrownBear("org.socialworld.objects.concrete.animals.mammals.predator.BrownBear"),
	PolarBear("org.socialworld.objects.concrete.animals.mammals.predator.PolarBear"),
	BlackBear("org.socialworld.objects.concrete.animals.mammals.predator.BlackBear"),
	Raccoon("org.socialworld.objects.concrete.animals.mammals.predator.Raccoon"),
	SpottedHyena("org.socialworld.objects.concrete.animals.mammals.predator.SpottedHyena"),
	CommonDolphin("org.socialworld.objects.concrete.animals.mammals.whale.CommonDolphin"),
	Orca("org.socialworld.objects.concrete.animals.mammals.whale.Orca"),
	SpermWhale("org.socialworld.objects.concrete.animals.mammals.whale.SpermWhale"),
	HarbourPorpoise("org.socialworld.objects.concrete.animals.mammals.whale.HarbourPorpoise"),
	Narwhal("org.socialworld.objects.concrete.animals.mammals.whale.Narwhal"),
	BlueWhale("org.socialworld.objects.concrete.animals.mammals.whale.BlueWhale"),
	HumpbackWhale("org.socialworld.objects.concrete.animals.mammals.whale.HumpbackWhale"),
	Cow("org.socialworld.objects.concrete.animals.mammals.ungulate.Cow"),
	Aurochs("org.socialworld.objects.concrete.animals.mammals.ungulate.Aurochs"),
	WaterBuffalo("org.socialworld.objects.concrete.animals.mammals.ungulate.WaterBuffalo"),
	Bison("org.socialworld.objects.concrete.animals.mammals.ungulate.Bison"),
	Yak("org.socialworld.objects.concrete.animals.mammals.ungulate.Yak"),
	Sheep("org.socialworld.objects.concrete.animals.mammals.ungulate.Sheep"),
	Goat("org.socialworld.objects.concrete.animals.mammals.ungulate.Goat"),
	Ibex("org.socialworld.objects.concrete.animals.mammals.ungulate.Ibex"),
	Chamois("org.socialworld.objects.concrete.animals.mammals.ungulate.Chamois"),
	Mouflon("org.socialworld.objects.concrete.animals.mammals.ungulate.Mouflon"),
	RedDeer("org.socialworld.objects.concrete.animals.mammals.ungulate.RedDeer"),
	RoeDeer("org.socialworld.objects.concrete.animals.mammals.ungulate.RoeDeer"),
	FallowDeer("org.socialworld.objects.concrete.animals.mammals.ungulate.FallowDeer"),
	Moose("org.socialworld.objects.concrete.animals.mammals.ungulate.Moose"),
	Reindeer("org.socialworld.objects.concrete.animals.mammals.ungulate.Reindeer"),
	WildBoar("org.socialworld.objects.concrete.animals.mammals.ungulate.WildBoar"),
	DomesticPig("org.socialworld.objects.concrete.animals.mammals.ungulate.DomesticPig"),
	Horse("org.socialworld.objects.concrete.animals.mammals.ungulate.Horse"),
	Pony("org.socialworld.objects.concrete.animals.mammals.ungulate.Pony"),
	Donkey("org.socialworld.objects.concrete.animals.mammals.ungulate.Donkey"),
	Mule("org.socialworld.objects.concrete.animals.mammals.ungulate.Mule"),
	Zebra("org.socialworld.objects.concrete.animals.mammals.ungulate.Zebra"),
	Dromedary("org.socialworld.objects.concrete.animals.mammals.ungulate.Dromedary"),
	BactrianCamel("org.socialworld.objects.concrete.animals.mammals.ungulate.BactrianCamel"),
	Llama("org.socialworld.objects.concrete.animals.mammals.ungulate.Llama"),
	Rhinoceros("org.socialworld.objects.concrete.animals.mammals.ungulate.Rhinoceros"),
	Hippopotamus("org.socialworld.objects.concrete.animals.mammals.ungulate.Hippopotamus"),
	Giraffe("org.socialworld.objects.concrete.animals.mammals.ungulate.Giraffe"),
	AfricanElephant("org.socialworld.objects.concrete.animals.mammals.animal.AfricanElephant"),
	AsianElephant("org.socialworld.objects.concrete.animals.mammals.animal.AsianElephant"),
	Armadillo("org.socialworld.objects.concrete.animals.mammals.animal.Armadillo"),
	Sloth("org.socialworld.objects.concrete.animals.mammals.animal.Sloth"),
	Anteater("org.socialworld.objects.concrete.animals.mammals.animal.Anteater"),
	Rabbit("org.socialworld.objects.concrete.animals.mammals.hare.Rabbit"),
	DomesticRabbit("org.socialworld.objects.concrete.animals.mammals.hare.DomesticRabbit"),
	BrownHare("org.socialworld.objects.concrete.animals.mammals.hare.BrownHare"),
	MountainHare("org.socialworld.objects.concrete.animals.mammals.hare.MountainHare"),
	Hedgehog("org.socialworld.objects.concrete.animals.mammals.hedgehog.Hedgehog"),
	Mole("org.socialworld.objects.concrete.animals.mammals.hedgehog.Mole"),
	CommonShrew("org.socialworld.objects.concrete.animals.mammals.hedgehog.CommonShrew"),
	HarbourSeal("org.socialworld.objects.concrete.animals.mammals.seal.HarbourSeal"),
	GreySeal("org.socialworld.objects.concrete.animals.mammals.seal.GreySeal"),
	SeaLion("org.socialworld.objects.concrete.animals.mammals.seal.SeaLion"),
	Walrus("org.socialworld.objects.concrete.animals.mammals.seal.Walrus"),
	RedKangaroo("org.socialworld.objects.concrete.animals.mammals.marsupial.RedKangaroo"),
	Wallaby("org.socialworld.objects.concrete.animals.mammals.marsupial.Wallaby"),
	Koala("org.socialworld.objects.concrete.animals.mammals.marsupial.Koala"),
	Opossum("org.socialworld.objects.concrete.animals.mammals.marsupial.Opossum"),
	Wombat("org.socialworld.objects.concrete.animals.mammals.marsupial.Wombat");

	private String className;

	private EnumMammal(String className) {
		this.className = className;
	}

	/**
	 * The method returns the enum name which belongs to the parameter className
	 * 
	 * @param className
	 * @return EnumMammal name
	 */
	public static EnumMammal getName(String className) {
		for (EnumMammal value : EnumMammal.values())
			if (className != null && className.equals(value.className))
				return value;
		return ignore;
	}

	/** @return the full class name, "ignore" for ignore */
	public String getClassName() {
		return className;
	}
}
