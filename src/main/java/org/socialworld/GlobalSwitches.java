/*
 * Social World
 * Copyright (C) 2024  Mathias Sikos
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
package org.socialworld;

public class GlobalSwitches {

	public static boolean SHOW_ACTION_CREATION_TOOL = true;

	// System.identityHashCode(this)
	
	public static boolean STATE_ANIMAL_CALCULATE_REFRESH_ATTRIBUTES = true;
	public static boolean STATE_ANIMAL_CALCULATE_REFRESH_ACTION = true;
	public static boolean STATE_ANIMAL_CALCULATE_EVENTINFLUENCE_ATTRIBUTES = true;
	public static boolean STATE_ANIMAL_CALCULATE_EVENTINFLUENCE_PERCEPTION = true;


	public static boolean OUTPUT_MEMORY_TELEMETRY = false;
	
	public static boolean OUTPUT_KNOWLEDGE_ADDKNOWLEDGE = false;

	public static boolean OUTPUT_DEBUG_VARIABLE_IS_NULL = false;
	public static boolean OUTPUT_DEBUG_ACTIONCREATOR_VARIABLE_IS_NULL = false;
	public static boolean OUTPUT_DEBUG_ATTRIBUTECALCULATOR_VARIABLE_IS_NULL = true;
	public static boolean OUTPUT_DEBUG_POSITIONCALCULATOR_VARIABLE_IS_NULL = false;
	public static boolean OUTPUT_DEBUG_TALKCALCULATOR_VARIABLE_IS_NULL = false;
	public static boolean OUTPUT_DEBUG_KNOWLEDGECALCULATOR_VARIABLE_IS_NULL = false;

	public static boolean OUTPUT_DEBUG_GETOBJECT = false;
	public static boolean OUTPUT_DEBUG_CHECKTYPE = true;
	public static boolean OUTPUT_DEBUG_GETPROPERTY = false;
	
	public static boolean OUTPUT_EVENTMASTER_DETERMINE_CANDIDATES = false;
	public static boolean OUTPUT_EVENTMASTER_DETERMINE_INFLUENCE_TO_CANDIDATES = false;
	public static boolean OUTPUT_EVENTMASTER_DETERMINE_INFLUENCE_TO_TARGETS = false;
	public static boolean OUTPUT_EVENTMASTER_DETERMINE_INFLUENCE_TO_PERCIPIENTS = false;

	public static boolean OUTPUT_CREATE_OBJECT = false;
	public static boolean OUTPUT_CREATE_OBJECT_HUMANS = false;
	public static boolean OUTPUT_CREATE_OBJECT_DETAILS = false;
	public static boolean OUTPUT_CREATE_OBJECT_CLASS_FOR_NAME = false;

	public static boolean OUTPUT_CALCULATE_ACTION = false;
	public static boolean OUTPUT_CALCULATE_REACTION = false;

	public static boolean OUTPUT_CALCULATE_ATTRIBUTE_BY_EVENT = false;

	public static boolean OUTPUT_CAPACITY_QUEUE_IS_FULL = false;

	public static boolean OUTPUT_TICK_RANDOM = false;

	// diagnosis of the move direction (ERD X2, 2026-11-19): lines "MOVEDIR 1" (reaction created),
	// "MOVEDIR 2" (ActionMove performs), "MOVEDIR 3" (PositionCalculator after a selfMove event)
	public static boolean OUTPUT_DEBUG_MOVE_DIRECTION = false;
	// taking and dropping in the InventoryCalculator (inventory concept V4): what happens and why not
	public static boolean OUTPUT_DEBUG_INVENTORY = true;
	// an action aborted for a technical reason (2026-12-16): line "ABORT <actor> <mode> second <s>"
	public static boolean OUTPUT_DEBUG_ACTION_ABORT = true;
	// single lines of the action list (routines stage 1, F4, 2026-12-25): "reportBetterAction(): waitSeconds",
	// "interrupt", "continue after interrupt"; the minute line ACTIONS replaces them
	public static boolean OUTPUT_DEBUG_ACTION_LIST = false;
	// the minute line of the action lists (routines stage 1, F4, 2026-12-25): "ACTIONS <hh:mm>: inserted, duplicate,
	// expired, interrupts, continued, reported" (ActionListCounts, written by the ActionMaster)
	public static boolean OUTPUT_DEBUG_ACTIONS = true;
	// a being in sight (animal plan E2.5, 2026-12-23): one line per minute "SIGHT <hh:mm>: events, filtered,
	// locked, throttled, queued, actions {type.mode=n}, locked pairs" (SightCounts in ActionCreator)
	public static boolean OUTPUT_DEBUG_SIGHT = true;
	// DEVELOPMENT AID until the routine B10 (meal) fetches food (2026-12-26): FoodGrowth lays one new piece per line and
	// minute 0.3 m beside an animal that eats it and does not move, and lets it be perceived at once
	public static boolean DEV_FOOD_NEAR_ANIMALS = true;
	// the weapon of a useWeapon action (inventory concept V7): line "WEAPON <actor> <mode> with <weapon>"
	public static boolean OUTPUT_DEBUG_WEAPON = true;

}
