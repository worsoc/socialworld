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
package org.socialworld.objects.properties;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * What a being eats (animal plan E2, 2026-12-21): kinds of food with a share each, the shares add up to 100. The
 * share is the liking; a kind with share 0 is not food for the being. One diet per species or group, from
 * swcat_diet (diet.csv); see IFeeding.
 */
public final class DietSet {

	private final EnumMap<FoodKind, Integer> shares = new EnumMap<FoodKind, Integer>(FoodKind.class);

	public DietSet(Map<FoodKind, Integer> shares) {
		for (Map.Entry<FoodKind, Integer> entry : shares.entrySet()) {
			if (entry.getValue() != null && entry.getValue() > 0) this.shares.put(entry.getKey(), entry.getValue());
		}
	}

	/** @return the share of the kind, 0 if the being does not eat it */
	public int getShare(FoodKind kind) {
		Integer share = shares.get(kind);
		return (share == null) ? 0 : share;
	}

	/** @return whether the being eats food of the kind */
	public boolean contains(FoodKind kind) {
		return getShare(kind) > 0;
	}

	/** @return the kinds with their shares, in the order of FoodKind */
	public Map<FoodKind, Integer> getShares() {
		return Collections.unmodifiableMap(shares);
	}

	/** @return "meat:70,fish:20,eggs:10", as in diet.csv */
	@Override
	public String toString() {
		StringBuilder b = new StringBuilder();
		for (Map.Entry<FoodKind, Integer> entry : shares.entrySet()) {
			if (b.length() > 0) b.append(',');
			b.append(entry.getKey().name()).append(':').append(entry.getValue());
		}
		return b.toString();
	}
}
