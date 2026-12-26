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
import org.socialworld.actions.AbstractAction;
import org.socialworld.attributes.Time;

/**
 * The list of reported action handlers per second and priority (routines stage 1, finding 3, 2026-12-25): every
 * priority 0..255 has its column, the highest priority comes first, an empty second is cleared. Without the database.
 */
class ActionMasterTest {

	@Test
	void everyPriorityHasAColumn_theHighestFirst_outsideIsBounded() {
		assertThat(ActionMaster.indexOfPriority(AbstractAction.MAX_ACTION_PRIORITY)).isEqualTo(0);
		assertThat(ActionMaster.indexOfPriority(0)).isEqualTo(AbstractAction.MAX_ACTION_PRIORITY);
		assertThat(ActionMaster.indexOfPriority(57)).isLessThan(ActionMaster.indexOfPriority(40));
		assertThat(ActionMaster.indexOfPriority(-5)).isEqualTo(AbstractAction.MAX_ACTION_PRIORITY);
		assertThat(ActionMaster.indexOfPriority(300)).isEqualTo(0);
	}

	@Test
	void reportedHandlers_comeOutByPriority_priorityZeroToo_thenTheSecondIsEmpty() {
		ActionMaster master = ActionMaster.getInstance();
		long now = 1_000_000_000_000L + 47_000L - (1_000_000_000_000L % 60_000L);  // second 47 of a minute
		master.nextSecond(new Time(true, now));
		byte second = 47;
		while (master.pollReported(second) != null) { /* empty what other tests left */ }

		ActionHandler lowest = new ActionHandler(null);
		ActionHandler middle = new ActionHandler(null);
		ActionHandler highest = new ActionHandler(null);
		master.reportBetterAction(lowest, now, 0);
		master.reportBetterAction(highest, now, AbstractAction.MAX_ACTION_PRIORITY);
		master.reportBetterAction(middle, now + 500, 57);

		assertThat(master.pollReported(second)).isSameAs(highest);
		assertThat(master.pollReported(second)).isSameAs(middle);
		assertThat(master.pollReported(second)).isSameAs(lowest);
		assertThat(master.pollReported(second)).isNull();
		assertThat(master.pollReported(second)).isNull();
	}

	@Test
	void aSecondOutsideTheMinute_hasNoHandler() {
		assertThat(ActionMaster.getInstance().pollReported((byte) 60)).isNull();
		assertThat(ActionMaster.getInstance().pollReported((byte) -1)).isNull();
	}
}
