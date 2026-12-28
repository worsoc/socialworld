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
package org.socialworld.actions.routine;

/**
 * A part that a thing or a being plays in a chain, instead of the concrete object (routines stage 2, S2.1, 2026-12-27;
 * routinen_aktionsketten_konzept.md): "food", "hammer", "workplace".
 *
 * @param name    the name the steps use
 * @param binding who puts the concrete object in
 * @param kind    the class or interface the object has to be of, e.g. IEatable or Hammer
 */
public record ChainRole(String name, Binding binding, Class<?> kind) {

	public enum Binding {
		/** the order brings the object along (chosen when the order is made), e.g. the food that was seen */
		fixed,
		/** the runner looks for the object when a step names the role for the first time, and keeps it for the chain */
		atStep
	}

	public ChainRole {
		if (name == null || name.isBlank()) throw new IllegalArgumentException("a role needs a name");
		if (binding == null || kind == null) throw new IllegalArgumentException("role " + name + " needs a binding and a kind");
	}
}
