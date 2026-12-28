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
package org.socialworld.core;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.objects.Animal;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.properties.IPerceptible;

/**
 * The reach of an object that lets itself be perceived (2026-12-23): percipientExistsDistanceN reaches N mm;
 * EventMaster.determinePossiblePercipients compares it with Position.getDistance.
 */
public class EventExistsReachTest {

	@Test
	void theNumberInTheName_isTheReachInMillimeters() {
		assertThat(EventType.percipientExistsDistance5000.getEffectDistance()).isEqualTo(5000.0F);
		assertThat(EventType.percipientExistsDistance1000.getEffectDistance()).isEqualTo(1000.0F);
		assertThat(EventType.percipientExistsDistance100000.getEffectDistance()).isEqualTo(100000.0F);
		assertThat(EventType.percipientSmellDistance30000.getEffectDistance()).isEqualTo(30000.0F);
		assertThat(EventType.percipientSmellDistance250000.getEffectDistance()).isEqualTo(250000.0F);
	}

	@Test
	void aSmell_reachesEveryAnimalButTheOneItComesFrom_withoutSight() {
		Husky husky = new Husky();
		Stork stork = new Stork();
		EventType smell = EventType.percipientSmellDistance250000;
		assertThat(EventMaster.isPossiblePercipient(smell, stork, husky)).isTrue();
		assertThat(EventMaster.isPossiblePercipient(smell, husky, husky)).isFalse();
		// nobody is able to see this one: it is smelled all the same, but the exists events still ask for the sight
		IPerceptible unseen = new Unseen();
		assertThat(EventMaster.isPossiblePercipient(smell, unseen, husky)).isTrue();
		assertThat(EventMaster.isPossiblePercipient(EventType.percipientExistsDistance5000, unseen, husky)).isFalse();
	}

	/** a perceptible thing that no animal sees */
	private static final class Unseen implements IPerceptible {
		@Override
		public boolean checkIsPossiblePercipient(Animal possiblePercipient) {
			return false;
		}

		@Override
		public boolean checkChanceToBeSeen(Animal possibleSeer) {
			return false;
		}

		@Override
		public boolean checkIsPossibleSeer(Animal possibleSeer) {
			return false;
		}
	}
}
