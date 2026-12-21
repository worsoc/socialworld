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

/**
 * The ability of an animal to swim: only an ISwimming may move in the mode swim (see ActionMove).
 * Not to be confused with IFloating of the items (an item that floats on the water).
 * For now the interface only marks the ability; its state (speed, direction, depth) follows with
 * StateSwimming (animal plan, step A3).
 */
public interface ISwimming {

	public static final String NAME = "ISwimming";

}
