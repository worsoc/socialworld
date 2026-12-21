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

import org.socialworld.objects.enums.EnumBird;

public class Mapping_Bird2WordString {

	private static Mapping_Bird2WordString instance;
	
	public static Mapping_Bird2WordString getInstance() {
		if (instance == null) {
			instance = new Mapping_Bird2WordString();
		}
		return instance;
	}

	private  EnumMap<EnumBird,String> mapping = new EnumMap<>(EnumBird.class);
	
	public String get(EnumBird key) {
		if (key == EnumBird.ignore) return "";
		String value = (mapping.containsKey(key) ? mapping.get(key) : "");
		return value;
	}
	
	private Mapping_Bird2WordString() {
	

		// everyday words where English has one; the names in capitals are technical (no everyday word):
		// STRISORES, CORACIIMORPHAE, COLUMBAVES, SUBOSCINES. A word may also stand for a species
		// or have other meanings ("crane", "hawk"): only lexems are unique, words are not.
		mapping.put(EnumBird.Aequorlithornithes, "waterbird");
		mapping.put(EnumBird.Columbaves, "COLUMBAVES");
		mapping.put(EnumBird.Coraciimorphae, "CORACIIMORPHAE");
		mapping.put(EnumBird.Galloanserae, "fowl");
		mapping.put(EnumBird.Palaeognathae, "ratite");
		mapping.put(EnumBird.Passeriformes, "perchingBird");
		mapping.put(EnumBird.Raptor, "birdOfPrey");
		mapping.put(EnumBird.Strisores, "STRISORES");
		mapping.put(EnumBird.Stork, "stork");
		mapping.put(EnumBird.Columbimorphae, "pigeon");
		mapping.put(EnumBird.Otidimorphae, "bustard");
		mapping.put(EnumBird.Psittaciformes, "parrot");
		mapping.put(EnumBird.Gruiformes, "crane");
		mapping.put(EnumBird.Ostrich, "ostrich");
		mapping.put(EnumBird.Oscines, "songbird");
		mapping.put(EnumBird.Suboscines, "SUBOSCINES");
		mapping.put(EnumBird.Accipitriformes, "hawk");
		mapping.put(EnumBird.Falconiformes, "falcon");
		mapping.put(EnumBird.Strigiformes, "owl");

	}	
}
