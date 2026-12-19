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
package org.socialworld.actions;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.application.ActionCreator;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;

/**
 * Findings F1 to F3 of the action numbering concept (2026-12-16): the value of ActionType.ignore holds the
 * enum, the highest mode index is computed, every mode knows its type and the creator refuses a mode of
 * another type.
 */
public class ActionModeTypeTest {

	@Test
	void everyModeExceptIgnore_belongsToTheTypeOfItsDecade() {
		for (ActionMode mode : ActionMode.values()) {
			if (mode == ActionMode.ignore) continue;
			assertThat(mode.getActionType().getIndex()).as(mode.name()).isEqualTo(mode.getIndex() / 10);
		}
	}

	@Test
	void ignore_belongsToIgnore() {
		assertThat(ActionMode.ignore.getActionType()).isEqualTo(ActionType.ignore);
	}

	@Test
	void everyTypeExceptIgnore_hasAMode() {
		for (ActionType type : ActionType.values()) {
			if (type == ActionType.ignore) continue;
			assertThat(Arrays.stream(ActionMode.values()).anyMatch(mode -> mode.getActionType() == type))
					.as(type.name()).isTrue();
		}
	}

	@Test
	void maxIndex_isTheHighestIndexOfTheModes() {
		int highest = Arrays.stream(ActionMode.values()).mapToInt(ActionMode::getIndex).max().getAsInt();
		assertThat(ActionMode.maxIndex()).isEqualTo(highest);
	}

	@Test
	void valueOfAnUnknownType_holdsTheEnumIgnore() {
		Object o = ActionType.getValue("noSuchType").getObject(Type.actionType);
		assertThat(o).isSameAs(ActionType.ignore);
		o = ActionType.getValue(9999).getObject(Type.actionType);
		assertThat(o).isSameAs(ActionType.ignore);
	}

	@Test
	void modeOfAnotherType_givesNoAction() {
		// an action gets the Simulation, whose creation reads the database
		DatabaseAssumptions.assumeDatabaseIsAvailable();

		ValueArrayList properties = new ValueArrayList();
		properties.add(new Value(Type.actionType, Value.VALUE_BY_NAME_ACTION_TYPE, ActionType.move));
		properties.add(new Value(Type.actionMode, Value.VALUE_BY_NAME_ACTION_MODE, ActionMode.eat));

		assertThat(ActionCreator.createAction(properties)).isSameAs(ActionNothing.getInstance());
	}
}
