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
package org.socialworld.actions.handle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.concrete.eatable.fruits.Apple;

/**
 * What a rule or the ACT gives an action stays in it (2026-12-25, seen in a run: no food reached the mouth): the
 * constructor of AbstractAction sets the further properties, and a field initializer of the subclass would run after
 * that and overwrite them. Without the database.
 */
class ActionFurtherPropertiesTest {

	private static ValueArrayList properties(ActionType type, ActionMode mode) {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// making an action reaches the database
		ValueArrayList properties = new ValueArrayList();
		properties.add(new Value(Type.actionType, Value.VALUE_BY_NAME_ACTION_TYPE, type));
		properties.add(new Value(Type.actionMode, Value.VALUE_BY_NAME_ACTION_MODE, mode));
		properties.add(new Value(Type.floatingpoint, Value.VALUE_BY_NAME_ACTION_INTENSITY, 60f));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MINTIME, 1000L));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MAXTIME, 11000L));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_PRIORITY, 57));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_DURATION, 1000));
		return properties;
	}

	@Test
	void takeItem_keepsTheItemAndTheHand_fromItsProperties() {
		Apple apple = new Apple();
		ValueArrayList properties = properties(ActionType.equip, ActionMode.takeItem);
		properties.add(new Value(Type.simulationObject, Value.VALUE_BY_NAME_ACTION_EQUIP_ITEM, apple));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_EQUIP_PLACE, InventoryPlace.rightHand.getIndex()));

		ActionEquip take = new ActionEquip(properties);

		assertThat(take.getItem()).isSameAs(apple);
		assertThat(take.getInventoryPlaceAsValue("place").getObject(Type.integer)).isEqualTo(InventoryPlace.rightHand.getIndex());
	}

	@Test
	void takeItem_withoutItemOrHand_namesNothing_notNull() {
		ActionEquip take = new ActionEquip(properties(ActionType.equip, ActionMode.takeItem));
		assertThat(take.getItem()).isSameAs(NoSimulationObject.getObjectNothing());
		assertThat(take.getInventoryPlaceAsValue("place").getObject(Type.integer)).isEqualTo(InventoryPlace.noWhere.getIndex());
	}

	@Test
	void look_keepsItsTarget_andACopyToo() {
		Apple apple = new Apple();
		ValueArrayList properties = properties(ActionType.examine, ActionMode.look);
		properties.add(new Value(Type.simulationObject, Value.VALUE_BY_NAME_ACTION_TARGET, apple));

		ActionExamine look = new ActionExamine(properties);

		assertThat(look.getTarget()).isSameAs(apple);
		assertThat(new ActionExamine(look).getTarget()).isSameAs(apple);
		assertThat(new ActionExamine(properties(ActionType.examine, ActionMode.look)).getTarget())
				.isSameAs(NoSimulationObject.getObjectNothing());
	}
}
