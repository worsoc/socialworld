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
package org.socialworld.visualize;

/**
 * The figure selected last, in the main window (a human: click or automatic) or in the animal window (an animal).
 * The inventory window follows it (animal plan B4e, Q3). The selections of the two windows stay as they are, only
 * this one follows the last of them. Only touched on the event dispatch thread.
 */
final class FigureSelection {

	private int objectID = VisualModel.NO_OBJECT;
	private boolean animal;

	void selectHuman(int objectID) {
		this.objectID = objectID;
		this.animal = false;
	}

	void selectAnimal(int objectID) {
		this.objectID = objectID;
		this.animal = true;
	}

	int getObjectID() {
		return objectID;
	}

	boolean isAnimal() {
		return animal;
	}

	/** Mensch or Tier, for the inventory window. */
	String figure() {
		return animal ? InventoryView.FIGURE_ANIMAL : InventoryView.FIGURE_HUMAN;
	}
}
