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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionType;
import org.socialworld.objects.concrete.animals.ISpeaking;

/**
 * What an animal can do at all (animal plan E2.5, way A, 2026-12-23).
 */
public class AnimalAbilityTest {

	private static final Object MUTE = new Object();
	private static final Object SPEAKER = java.lang.reflect.Proxy.newProxyInstance(
			ISpeaking.class.getClassLoader(), new Class<?>[] { ISpeaking.class }, (proxy, method, args) -> null);

	@Test
	void sayingAndTalking_needSpeaking() {
		assertThat(AnimalAbility.canPerform(MUTE, ActionType.say)).isFalse();
		assertThat(AnimalAbility.canPerform(MUTE, ActionType.talk)).isFalse();
		assertThat(AnimalAbility.canPerform(SPEAKER, ActionType.say)).isTrue();
		assertThat(AnimalAbility.canPerform(SPEAKER, ActionType.talk)).isTrue();
	}

	@Test
	void everythingElse_isLeftToTheActionItself() {
		assertThat(AnimalAbility.canPerform(MUTE, ActionType.move)).isTrue();
		assertThat(AnimalAbility.canPerform(MUTE, ActionType.examine)).isTrue();
		assertThat(AnimalAbility.canPerform(MUTE, ActionType.useWeapon)).isTrue();
		assertThat(AnimalAbility.canPerform(MUTE, null)).isTrue();
	}
}
