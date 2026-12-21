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
 * The classes of the reptiles, each with its full class name.
 *
 * Generated from animal_hierarchy.json by AnimalHierarchyGenerator (DCT, button "Tier-Hierarchie erzeugen").
 * Do not edit: change the data and generate again.
 */
public enum EnumReptile {

	ignore("ignore"),
	Snake("org.socialworld.objects.concrete.animals.reptiles.Snake"),
	GrassSnake("org.socialworld.objects.concrete.animals.reptiles.snake.GrassSnake"),
	SmoothSnake("org.socialworld.objects.concrete.animals.reptiles.snake.SmoothSnake"),
	AesculapianSnake("org.socialworld.objects.concrete.animals.reptiles.snake.AesculapianSnake"),
	DiceSnake("org.socialworld.objects.concrete.animals.reptiles.snake.DiceSnake"),
	Adder("org.socialworld.objects.concrete.animals.reptiles.snake.Adder"),
	AspViper("org.socialworld.objects.concrete.animals.reptiles.snake.AspViper"),
	HornedViper("org.socialworld.objects.concrete.animals.reptiles.snake.HornedViper"),
	Python("org.socialworld.objects.concrete.animals.reptiles.snake.Python"),
	BoaConstrictor("org.socialworld.objects.concrete.animals.reptiles.snake.BoaConstrictor"),
	Anaconda("org.socialworld.objects.concrete.animals.reptiles.snake.Anaconda"),
	Cobra("org.socialworld.objects.concrete.animals.reptiles.snake.Cobra"),
	BlackMamba("org.socialworld.objects.concrete.animals.reptiles.snake.BlackMamba"),
	CoralSnake("org.socialworld.objects.concrete.animals.reptiles.snake.CoralSnake"),
	Lizard("org.socialworld.objects.concrete.animals.reptiles.Lizard"),
	SandLizard("org.socialworld.objects.concrete.animals.reptiles.lizard.SandLizard"),
	WallLizard("org.socialworld.objects.concrete.animals.reptiles.lizard.WallLizard"),
	GreenLizard("org.socialworld.objects.concrete.animals.reptiles.lizard.GreenLizard"),
	CommonLizard("org.socialworld.objects.concrete.animals.reptiles.lizard.CommonLizard"),
	Gecko("org.socialworld.objects.concrete.animals.reptiles.lizard.Gecko"),
	Iguana("org.socialworld.objects.concrete.animals.reptiles.lizard.Iguana"),
	MonitorLizard("org.socialworld.objects.concrete.animals.reptiles.lizard.MonitorLizard"),
	KomodoDragon("org.socialworld.objects.concrete.animals.reptiles.lizard.KomodoDragon"),
	SlowWorm("org.socialworld.objects.concrete.animals.reptiles.lizard.SlowWorm"),
	Chameleon("org.socialworld.objects.concrete.animals.reptiles.lizard.Chameleon"),
	Turtle("org.socialworld.objects.concrete.animals.reptiles.Turtle"),
	Tortoise("org.socialworld.objects.concrete.animals.reptiles.turtle.Tortoise"),
	GiantTortoise("org.socialworld.objects.concrete.animals.reptiles.turtle.GiantTortoise"),
	PondTurtle("org.socialworld.objects.concrete.animals.reptiles.turtle.PondTurtle"),
	LoggerheadTurtle("org.socialworld.objects.concrete.animals.reptiles.turtle.LoggerheadTurtle"),
	GreenSeaTurtle("org.socialworld.objects.concrete.animals.reptiles.turtle.GreenSeaTurtle"),
	LeatherbackTurtle("org.socialworld.objects.concrete.animals.reptiles.turtle.LeatherbackTurtle"),
	Crocodile("org.socialworld.objects.concrete.animals.reptiles.Crocodile"),
	NileCrocodile("org.socialworld.objects.concrete.animals.reptiles.crocodile.NileCrocodile"),
	SaltwaterCrocodile("org.socialworld.objects.concrete.animals.reptiles.crocodile.SaltwaterCrocodile"),
	Alligator("org.socialworld.objects.concrete.animals.reptiles.crocodile.Alligator"),
	Caiman("org.socialworld.objects.concrete.animals.reptiles.crocodile.Caiman"),
	Gharial("org.socialworld.objects.concrete.animals.reptiles.crocodile.Gharial");

	private String className;

	private EnumReptile(String className) {
		this.className = className;
	}

	/**
	 * The method returns the enum name which belongs to the parameter className
	 * 
	 * @param className
	 * @return EnumReptile name
	 */
	public static EnumReptile getName(String className) {
		for (EnumReptile value : EnumReptile.values())
			if (className != null && className.equals(value.className))
				return value;
		return ignore;
	}

	/** @return the full class name, "ignore" for ignore */
	public String getClassName() {
		return className;
	}
}
