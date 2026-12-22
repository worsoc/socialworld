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
package org.socialworld.objects;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.objects.concrete.animals.Mammal;
import org.socialworld.objects.concrete.animals.Primate;

/**
 * Animal plan H1 (2026-12-22): Humanoid stands between Mammal and Human, not below Primate (the humanoids are not
 * apes), and holds what the human had alone;
 * every humanoid is of the object type humanoid (called human until H1).
 */
class HumanoidTest {

	@Test
	void humanoid_standsBetweenMammalAndHuman_notBelowPrimate_andIsAbstract() {
		assertThat(Humanoid.class.getSuperclass()).isEqualTo(Mammal.class);
		assertThat(Primate.class.isAssignableFrom(Human.class)).isFalse();
		assertThat(Human.class.getSuperclass()).isEqualTo(Humanoid.class);
		assertThat(Modifier.isAbstract(Humanoid.class.getModifiers())).isTrue();
		assertThat(SimulationObject.isModifiedByDeveloper(Humanoid.class)).isTrue();
	}

	@Test
	void talkAndAcquaintance_areThoseOfTheHumanoid_notOfTheHuman() throws Exception {
		assertThat(Humanoid.class.getDeclaredMethod("getSentence", Humanoid.class, Talk_SentenceType.class)).isNotNull();
		assertThat(Humanoid.class.getDeclaredMethod("getAcquaintance", Humanoid.class)).isNotNull();
		assertThat(Human.class.getDeclaredMethods()).noneMatch(m -> m.getName().equals("getSentence"));
		assertThat(StateHumanoid.class.getSuperclass()).isEqualTo(StateAnimal.class);
	}

	@Test
	void aHuman_isOfTheTypeHumanoid() {
		assertThat(new Human().getType()).isEqualTo(SimulationObject_Type.humanoid);
	}
}
