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
package org.socialworld.actions.attack;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Value;
import org.socialworld.core.EventType;
import org.socialworld.core.EventTypeGeneral;
import org.socialworld.objects.Human;
import org.socialworld.objects.NoSimulationObject;

/**
 * The bystanders see a blow (animal plan E2.1a, 2026-12-22): every punch and weapon mode has its percipient event,
 * and the event parameters name the struck one.
 */
class ActionAttackPercipientTest {

	@Test
	void everyBlow_hasThePercipientEventOfItsMode() {
		for (ActionMode mode : ActionMode.values()) {
			ActionType type = mode.getActionType();
			if (type != ActionType.punch && type != ActionType.useWeapon) continue;

			EventType percipient = ActionAttack.getEventToPercipientType(type, mode);
			assertThat(percipient).as(mode.name()).isNotEqualTo(EventType.nothing);
			assertThat(percipient.isEventToPercipient()).as(mode.name()).isTrue();
			// the same general event as the mode, seen as a bystander
			assertThat(percipient.name().toLowerCase()).as(mode.name()).isEqualTo(("percipient" + mode.name()).toLowerCase());
		}
	}

	@Test
	void otherModes_haveNoPercipientEventHere() {
		assertThat(ActionAttack.getEventToPercipientType(ActionType.move, ActionMode.walk)).isEqualTo(EventType.nothing);
		assertThat(ActionAttack.getEventToPercipientType(ActionType.punch, ActionMode.weaponClub)).isEqualTo(EventType.nothing);
	}

	@Test
	void theEventParameters_ofABlow_nameTheStruckOne() {
		for (ActionMode mode : new ActionMode[] { ActionMode.punchRightFistStraight, ActionMode.weaponClub }) {
			EventTypeGeneral general = EventTypeGeneral.valueOf(mode.name());
			assertThat(Attack.getEventParamNameList(general)).as(mode.name()).contains(Value.VALUE_BY_NAME_EVENT_TARGET,
					PropertyName.stateSeer_directionView.toString());
		}
	}

	@Test
	void withoutATarget_theStruckOneIsTheNothingObject() {
		assertThat(ActionAttack.struckOrNothing(null)).isSameAs(NoSimulationObject.getObjectNothing());
		Human human = new Human();
		assertThat(ActionAttack.struckOrNothing(human)).isSameAs(human);
	}
}
