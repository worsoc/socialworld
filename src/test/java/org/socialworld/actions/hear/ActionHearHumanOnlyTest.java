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
package org.socialworld.actions.hear;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.objects.Human;
import org.socialworld.objects.concrete.animals.mammals.Husky;

/** Sentences are heard by a human from a human (animal plan B2, 2026-12-21): else the hear action is aborted. */
public class ActionHearHumanOnlyTest {

	@Test
	void aHumanHearsAHuman() {
		assertThat(ActionHear.canHearSentences(new Human(), new Human())).isTrue();
	}

	@Test
	void anAnimalHearsNoSentences_andNobodyHearsSentencesOfAnAnimal() {
		assertThat(ActionHear.canHearSentences(new Husky(), new Human())).isFalse();
		assertThat(ActionHear.canHearSentences(new Human(), new Husky())).isFalse();
		assertThat(ActionHear.canHearSentences(new Human(), null)).isFalse();
	}
}
