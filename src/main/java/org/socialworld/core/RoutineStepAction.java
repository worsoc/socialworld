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

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionNothing;
import org.socialworld.actions.ActionType;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.routine.ChainStep;
import org.socialworld.actions.routine.RoutineOrder;
import org.socialworld.attributes.Position;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.application.ActionCreator;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.objects.SimulationObject;

/**
 * Makes the atomic action of a step (routines stage 2, S2.3, 2026-12-27), with the properties under the names the
 * action classes expect. A move with a target goes to where the target is when the step starts (S2.4).
 */
final class RoutineStepAction {

	private static final AccessTokenCore token = AccessTokenCore.getValid();

	private RoutineStepAction() {
	}

	/** @return the action with the place of the step, ActionNothing if none can be made of the step */
	static AbstractAction create(ChainStep step, Object thing, Object target, RoutineOrder order, long now) {
		return create(step, thing, target, step.getPlace(), order, now);
	}

	/** @param place the inventory place, chosen by the caller if the step leaves it open; noWhere for none */
	static AbstractAction create(ChainStep step, Object thing, Object target, InventoryPlace place, RoutineOrder order, long now) {
		ValueArrayList properties = propertiesOf(step, thing, target, place, order, now);
		return properties == null ? ActionNothing.getInstance() : ActionCreator.createAction(properties);
	}

	/** @return the properties, null if thing or target do not fit the action */
	static ValueArrayList propertiesOf(ChainStep step, Object thing, Object target, InventoryPlace place, RoutineOrder order, long now) {
		if (thing != null && !(thing instanceof SimulationObject)) return null;
		ActionType type = step.getMode().getActionType();
		Vector end = null;
		if (type == ActionType.move) {
			end = placeOf(target);
			if (target != null && end == null) return null;
		}
		else if (target != null && !(target instanceof SimulationObject)) return null;

		long duration = step.getDuration() == ChainStep.DURATION_OF_ORDER ? order.getDuration() : step.getDuration();
		ValueArrayList properties = new ValueArrayList();
		properties.add(new Value(Type.actionType, Value.VALUE_BY_NAME_ACTION_TYPE, type));
		properties.add(new Value(Type.actionMode, Value.VALUE_BY_NAME_ACTION_MODE, step.getMode()));
		properties.add(new Value(Type.floatingpoint, Value.VALUE_BY_NAME_ACTION_INTENSITY, order.getIntensity()));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MINTIME, now));
		properties.add(new Value(Type.longinteger, Value.VALUE_BY_NAME_ACTION_MAXTIME, now + RoutineRunner.START_WINDOW_MILLIS));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_PRIORITY, order.getPriority()));
		properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_DURATION, (int) Math.min(duration, Integer.MAX_VALUE)));

		if (type == ActionType.equip) {
			if (thing != null) properties.add(new Value(Type.simulationObject, Value.VALUE_BY_NAME_ACTION_EQUIP_ITEM, thing));
			if (place != InventoryPlace.noWhere) {
				properties.add(new Value(Type.integer, Value.VALUE_BY_NAME_ACTION_EQUIP_PLACE, place.getIndex()));
			}
		}
		else if (type == ActionType.move) {
			// to a thing straight ahead, to a place on a journey in stages (2026-12-27)
			if (end != null) properties.add(new Value(Type.vector, target instanceof SimulationObject
					? Value.VALUE_BY_NAME_ACTION_MOVE_GOALPOSITION : Value.VALUE_BY_NAME_ACTION_MOVE_ENDPOSITION, end));
		}
		else if (target != null) {
			properties.add(new Value(Type.simulationObject, Value.VALUE_BY_NAME_ACTION_TARGET, target));
		}
		return properties;
	}

	/** @return where an object is, or a position itself; null if the target has no place */
	private static Vector placeOf(Object target) {
		Position position = null;
		if (target instanceof SimulationObject) position = ((SimulationObject) target).getPosition(token);
		else if (target instanceof Position) position = (Position) target;
		if (position == null || position.isObjectNothing()) return null;
		Vector place = position.getVector(token);
		return place == null || place.checkIsObjectNothing() ? null : place;
	}
}
