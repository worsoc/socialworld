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

import org.socialworld.knowledge.Acquaintance;

/**
 * A being that knows others personally (animal plan H3, 2026-12-22): it carries the add-on state StateAcquaintance
 * with its acquaintances. Today the humanoids (human, elf, dwarf ...); later also other social beings.
 */
public interface ISocial {

	public static final String NAME = "ISocial";

	/** @return a copy of the acquaintance with the other being, null if it does not know it */
	public Acquaintance getAcquaintance(ISocial partner);
}
