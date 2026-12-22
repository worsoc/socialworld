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
package org.socialworld.objects.concrete.animals;

import org.socialworld.datasource.createObjects.PredationCatalog;

/**
 * A being that hunts (animal plan E2.2, 2026-12-22). Whom it hunts and how much it wants to is not here but in
 * predation.csv (swcat_predation), one table for both sides: the interface only says that the kind takes part.
 */
public interface IPredator {

	/**
	 * @param other the being seen
	 * @return how much this being wants to hunt the other, 1 .. 100, 0 if the other is no prey of it
	 */
	default int preyShareOf(Object other) {
		if (!(other instanceof IPrey)) return 0;
		return PredationCatalog.getInstance().shareOf(getClass(), other.getClass());
	}
}
