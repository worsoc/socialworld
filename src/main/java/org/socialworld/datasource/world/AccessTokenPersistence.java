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
package org.socialworld.datasource.world;

import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;

/**
 * The token of saving the world (save concept D10, step 4, 2026-11-30): with it an object writes its data into an
 * ISaveData (SimulationObject.save). Only this package gets it.
 */
public final class AccessTokenPersistence implements IAccessToken {

	private static AccessTokenPersistence valid;

	private AccessTokenPersistence() {
	}

	static AccessTokenPersistence getValid() {
		if (valid == null) {
			valid = new AccessTokenPersistence();
			SimulationCluster.persistence.addToken(valid);
		}
		return valid;
	}

	public boolean isValid() {
		return this == valid;
	}

	public SimulationCluster getSimulationCluster() {
		return SimulationCluster.persistence;
	}
}
