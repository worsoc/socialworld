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
package org.socialworld.actions.say;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.objects.Human;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.mammals.Husky;

/** Only humans speak (animal plan B2, 2026-12-21): for an animal the say action is aborted. */
public class ActionSayHumanOnlyTest {

	@Test
	void aHumanSpeaks_anAnimalNot() {
		assertThat(ActionSay.canSpeak(new Human())).isTrue();
		assertThat(ActionSay.canSpeak(new Husky())).isFalse();
		assertThat(ActionSay.canSpeak(new Stork())).isFalse();
	}
}
