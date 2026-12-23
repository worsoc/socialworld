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
package org.socialworld.calculation.application;

import org.socialworld.actions.ActionType;
import org.socialworld.objects.concrete.animals.ISpeaking;

/**
 * What an animal can do at all (animal plan E2.5, user 2026-12-23, way A): the reaction rules of the families F1-F5
 * were made for humans and hold for the animals too, so a chicken may get "answer by saying". The action itself would
 * abort (ActionSay: no ISpeaking), leaving an abort mark in the animal grid for something that is no failure. So
 * ActionCreator drops such an action at once, both as a reaction (createAnimalReaction) and from the own rules of
 * State2Action (createAnimalActionByState): an animal that cannot do it does nothing.
 * Once the rules are made per kind of animal (way B) no such reaction comes here any more; the check stays harmless.
 */
final class AnimalAbility {

	private AnimalAbility() {
	}

	/** @return whether the actor can perform an action of that type; today only saying and talking need ISpeaking */
	static boolean canPerform(Object actor, ActionType type) {
		if (type == null) return true;
		switch (type) {
		case say:
		case talk:
			return actor instanceof ISpeaking;
		default:
			return true;
		}
	}
}
