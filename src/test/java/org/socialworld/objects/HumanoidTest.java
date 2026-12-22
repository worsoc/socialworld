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
import org.socialworld.objects.concrete.animals.ISocial;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.objects.concrete.animals.Mammal;
import org.socialworld.objects.concrete.animals.Primate;

/**
 * Animal plan H1 (2026-12-22): Humanoid stands between Mammal and Human, not below Primate (the humanoids are not
 * apes), and holds what the human had alone;
 * every humanoid is of the object type humanoid (called human until H1).
 * Animal plan H2 (2026-12-22): every humanoid speaks (ISpeaking) and carries the add-on state StateTalk; the talks
 * left StateHumanoid.
 * Animal plan H3 (2026-12-22): every humanoid is social (ISocial) and carries the add-on state StateAcquaintance; the
 * acquaintances left StateHumanoid.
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
		// since H2 the partner is any being that speaks
		assertThat(Humanoid.class.getDeclaredMethod("getSentence", ISpeaking.class, Talk_SentenceType.class)).isNotNull();
		// since H3 the partner of an acquaintance is any social being
		assertThat(Humanoid.class.getDeclaredMethod("getAcquaintance", ISocial.class)).isNotNull();
		assertThat(Human.class.getDeclaredMethods()).noneMatch(m -> m.getName().equals("getSentence"));
		assertThat(StateHumanoid.class.getSuperclass()).isEqualTo(StateAnimal.class);
	}

	@Test
	void aHuman_isOfTheTypeHumanoid() {
		assertThat(new Human().getType()).isEqualTo(SimulationObject_Type.humanoid);
	}

	@Test
	void everyHumanoid_speaks_andTheTalksAreNoLongerInStateHumanoid() {
		assertThat(ISpeaking.class.isAssignableFrom(Humanoid.class)).isTrue();
		assertThat(StateHumanoid.class.getDeclaredFields()).noneMatch(f -> f.getName().equals("talks") || f.getName().equals("lastSaidSentence"));
		assertThat(StateHumanoid.class.getDeclaredMethods()).noneMatch(m -> m.getName().equals("findSentence") || m.getName().equals("addSentence"));
	}

	@Test
	void everyHumanoid_isSocial_andTheAcquaintancesAreNoLongerInStateHumanoid() {
		assertThat(ISocial.class.isAssignableFrom(Humanoid.class)).isTrue();
		assertThat(StateHumanoid.class.getDeclaredFields()).noneMatch(f -> f.getName().equals("acquaintance"));
		assertThat(StateHumanoid.class.getDeclaredMethods()).noneMatch(m -> m.getName().equals("getAcquaintance") || m.getName().equals("addAcquaintance"));
		assertThat(new Human().getInitState(StateAcquaintance.class.getName())).isInstanceOf(StateAcquaintance.class);
	}

	@Test
	void aHumanoid_attachesTheAddOnStateTalk() throws Exception {
		// not createAddOnStates() itself: the other add-ons read their tables, and CI has no database
		assertThat(Humanoid.class.getDeclaredMethod("createAddOnStates")).isNotNull();
		assertThat(new Human().getInitState(StateTalk.class.getName())).isInstanceOf(StateTalk.class);
	}
}
