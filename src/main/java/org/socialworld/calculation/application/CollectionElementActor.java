/*
 * Social World
 * Copyright (C) 2020  Mathias Sikos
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
package org.socialworld.calculation.application;

import org.socialworld.objects.StateSimulationObject;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.access.HiddenSimulationObject;

public class CollectionElementActor {
	
	private StateSimulationObject state;
	private HiddenSimulationObject hidden;
	/** only an animal has one: a search for food in vain weakens its memory (2026-12-28) */
	private HiddenAnimal hiddenFoodSearch;
	
	CollectionElementActor(StateSimulationObject state, HiddenSimulationObject hidden, HiddenAnimal hiddenFoodSearch) {
		this.state = state;
		this.hidden = hidden;
		this.hiddenFoodSearch = hiddenFoodSearch;
	}
	
	void setState(StateSimulationObject state) {this.state = state;}
	void setHidden(HiddenSimulationObject hidden) {this.hidden = hidden;}
	void setHiddenFoodSearch(HiddenAnimal hidden) {this.hiddenFoodSearch = hidden;}

	StateSimulationObject getState() {
		return this.state;
	}
	
	HiddenSimulationObject getHidden() {
		return this.hidden;
	}
	
	HiddenAnimal getHiddenFoodSearch() {
		return this.hiddenFoodSearch;
	}
	
	public void clearReferences() {
	    this.state = null;
	    this.hidden = null;
	    this.hiddenFoodSearch = null;
	}

}
