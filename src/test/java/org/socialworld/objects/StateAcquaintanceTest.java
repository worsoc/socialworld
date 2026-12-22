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

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.knowledge.Acquaintance;
import org.socialworld.knowledge.AcquaintancePool;

/**
 * Animal plan H3 (2026-12-22): the acquaintances of a social being are in the add-on state StateAcquaintance. It has
 * no table; an unknown partner gives null.
 */
class StateAcquaintanceTest {

	@Test
	void stateAcquaintance_isAnAddOnState_withItsOwnPropertyName() {
		StateAcquaintance stateAcquaintance = new StateAcquaintance(new Human());
		assertThat(stateAcquaintance.getPropertyName()).isEqualTo(PropertyName.stateAcquaintance);
		assertThat(StateAcquaintance.getObjectNothing().checkIsObjectNothing()).isTrue();
		assertThat(stateAcquaintance.checkIsObjectNothing()).isFalse();
	}

	@Test
	void anAcquaintance_isFoundForItsPartner_asACopy() {
		Human partnerA = new Human();
		Human partnerB = new Human();
		Acquaintance withB = new Acquaintance(partnerB);

		StateAcquaintance stateAcquaintance = new StateAcquaintance(new Human());
		stateAcquaintance.addAcquaintance(new Acquaintance(partnerA));
		stateAcquaintance.addAcquaintance(withB);

		Acquaintance found = stateAcquaintance.getAcquaintance(partnerB);
		assertThat(found).isNotSameAs(withB);
		assertThat(found.isAcquaintanceOf(partnerB)).isTrue();
		assertThat(found.isAcquaintanceOf(partnerA)).isFalse();
	}

	@Test
	void anUnknownPartner_givesNull_noException() {
		// before 2026-12-22 the pool ran into its empty places and the copy of null threw
		assertThat(new StateAcquaintance(new Human()).getAcquaintance(new Human())).isNull();
		assertThat(new AcquaintancePool().getAcquaintance(new Human())).isNull();
	}
}
