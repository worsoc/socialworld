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
package org.socialworld.datasource.createObjects;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.attributes.PropertyName;
import org.socialworld.core.IAccessToken;

/**
 * The mass and the volume of a new instance (mass concept 3.2, 3.3, step 4, 2026-11-28):
 * <ul>
 * <li>mass = typical mass of the class (mass.csv) x (1 + spread x u), u evenly in [-1, 1], drawn with a seed from
 * the class name and the objectID, so the same instance weighs the same in every run; whole grams, at least 1</li>
 * <li>volume = sum over the materials of (mass x share / 100) / density; materials without density are left out;
 * without composition 0</li>
 * </ul>
 */
public final class MassAssignment {

	private MassAssignment() {
	}

	/**
	 * @param entry the typical mass and spread of the class, from {@link MassCatalog}
	 * @param className the key of the class in mass.csv (simple name, or Human.&lt;build&gt;)
	 * @param objectID the ID of the instance
	 * @return the mass of the instance in whole grams, at least 1; 0 without an entry
	 */
	public static int grams(MassCatalog.Entry entry, String className, int objectID) {
		if (entry == null) return 0;
		double u = unit(seed(className, objectID)) * 2.0 - 1.0;
		long grams = Math.round(entry.grams * (1.0 + entry.spreadPercent / 100.0 * u));
		return (int) Math.max(1, grams);
	}

	private static long seed(String className, int objectID) {
		return ((long) className.hashCode() << 32) ^ (objectID & 0xFFFFFFFFL);
	}

	/**
	 * A number evenly in [0, 1) from the seed, mixed by the finalizer of SplitMix64. Not java.util.Random: its first
	 * number after seeds that differ only in a few low bits (consecutive objectIDs) lies close together.
	 */
	private static double unit(long seed) {
		long z = seed + 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z = z ^ (z >>> 31);
		return (z >>> 11) * 0x1.0p-53;
	}

	/**
	 * @param grams the mass of the instance in grams
	 * @param shares the material shares of the instance in percent of the mass
	 * @return the volume in cm3, the stuff itself without air; 0 without shares
	 */
	public static float volume(float grams, Map<Material, Integer> shares) {
		double volume = 0;
		for (Map.Entry<Material, Integer> share : shares.entrySet()) {
			float density = share.getKey().getDensity();
			if (density <= 0f || share.getValue() <= 0) continue;
			volume += grams * share.getValue() / 100.0 / density;
		}
		return (float) volume;
	}

	/**
	 * @param set the material set of the instance, null for none
	 * @param token the token to read the portions with
	 * @return the shares above 0 of the set, read over its public portions; empty for none
	 */
	public static Map<Material, Integer> shares(MaterialSet set, IAccessToken token) {
		Map<Material, Integer> shares = new EnumMap<Material, Integer>(Material.class);
		if (set == null) return Collections.unmodifiableMap(shares);
		for (Material material : Material.values()) {
			if (material == Material.nothing) continue;
			ValueProperty share = set.getProperty(token, PropertyName.event_property_numeric_value,
					"portion_Material_" + material.name());
			if (!share.isValid()) continue;
			Object portion = share.getObject(token, Type.integer);
			if (portion instanceof Integer && (Integer) portion > 0) shares.put(material, (Integer) portion);
		}
		return Collections.unmodifiableMap(shares);
	}
}
