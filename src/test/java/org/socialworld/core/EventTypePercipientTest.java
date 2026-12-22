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

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;

/**
 * The event for the bystanders of an action (animal plan E2.1, 2026-12-22): EventType.percipientOf, used by every
 * action through AbstractAction.addPercipientEvent.
 */
public class EventTypePercipientTest {

	private static EventType of(ActionMode mode) {
		return EventType.percipientOf(mode.getEventTypeGeneral());
	}

	@Test
	void theModesSeenFromOutside_haveThePercipientEventOfTheirGeneralType() {
		assertThat(of(ActionMode.eat)).isEqualTo(EventType.percipientEat);
		assertThat(of(ActionMode.sleep)).isEqualTo(EventType.percipientSleep);
		assertThat(of(ActionMode.walk)).isEqualTo(EventType.percipientMoveWalk);
		assertThat(of(ActionMode.look)).isEqualTo(EventType.percipientExamineByLook);
		assertThat(of(ActionMode.hand)).isEqualTo(EventType.percipientTouchByHand);
		assertThat(of(ActionMode.useItemLeftHand)).isEqualTo(EventType.percipientHandleItemUseLeft);
		assertThat(of(ActionMode.weaponClub)).isEqualTo(EventType.percipientWeaponClub);
		assertThat(of(ActionMode.askNormal)).isEqualTo(EventType.percipientAskNormal);
		assertThat(of(ActionMode.answerWhisper)).isEqualTo(EventType.percipientAnswerWhisper);
	}

	@Test
	void sayingAndListening_haveNoPercipientView() {
		// saying is heard by the candidates, not seen
		assertThat(of(ActionMode.sayNormal)).isEqualTo(EventType.nothing);
		assertThat(of(ActionMode.sayScream)).isEqualTo(EventType.nothing);
		assertThat(of(ActionMode.listenToStatement)).isEqualTo(EventType.nothing);
		assertThat(of(ActionMode.ignore)).isEqualTo(EventType.nothing);
		assertThat(EventType.percipientOf(null)).isEqualTo(EventType.nothing);
	}

	@Test
	void everyPercipientViewOfAnAction_isReachedByAMode_theExistsBlockIsNot() {
		Set<EventType> reached = new HashSet<>();
		for (ActionMode mode : ActionMode.values()) {
			EventType percipient = of(mode);
			if (percipient == EventType.nothing) continue;
			assertThat(percipient.isEventToPercipient()).as(mode.name()).isTrue();
			assertThat(percipient.getIndex()).as(mode.name()).isLessThan(EventType.EXISTS_FIRST);
			reached.add(percipient);
		}
		for (EventType type : EventType.values()) {
			if (type.isEventToPercipient() && type.getIndex() < EventType.EXISTS_FIRST) {
				assertThat(reached).as(type.name()).contains(type);
			}
		}
	}
}
