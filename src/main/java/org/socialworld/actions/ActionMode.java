/*
 * Social World
 * Copyright (C) 2014  Mathias Sikos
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

import java.util.HashMap;
import java.util.Map;

import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.core.EventTypeGeneral;

/**
 * The enumeration holds all specialization modes of an action type. So there
 * are (for example) modes for the action type move and for the action
 * type handleItem.
 * 
 * @author Mathias Sikos (MatWorsoc)
 */
public enum ActionMode {
	
	ignore(0, ActionType.ignore, EventTypeGeneral.nothing),
	
	// for ActionType bodilyFunction (111..115 since 2026-12-16: index / 10 = index of the type)
	sleep(111, ActionType.bodilyFunction, EventTypeGeneral.sleep), drink(112, ActionType.bodilyFunction, EventTypeGeneral.drink), eat(113, ActionType.bodilyFunction, EventTypeGeneral.eat),
	piss(114, ActionType.bodilyFunction, EventTypeGeneral.piss), shit(115, ActionType.bodilyFunction, EventTypeGeneral.shit), 	
	
	// for ActionType move
	walk(11, ActionType.move, EventTypeGeneral.moveWalk), run(12, ActionType.move, EventTypeGeneral.moveRun), sneak(13, ActionType.move, EventTypeGeneral.moveSneak), 
	jump(14, ActionType.move, EventTypeGeneral.moveJump), swim(15, ActionType.move, EventTypeGeneral.moveSwim), fly(16, ActionType.move, EventTypeGeneral.moveFly), 

	// for ActionType examine
	look(21, ActionType.examine, EventTypeGeneral.examineByLook), smell(22, ActionType.examine, EventTypeGeneral.examineBySmell),
	taste(23, ActionType.examine, EventTypeGeneral.examineByTaste), touch(24, ActionType.examine, EventTypeGeneral.examineByTouch),
	
	// for ActionType touch
	hand(31, ActionType.touch, EventTypeGeneral.touchByHand), foot(32, ActionType.touch, EventTypeGeneral.touchByFoot),
	
	// for ActionType equip
	takeItem(41, ActionType.equip, EventTypeGeneral.inventoryTake), dropItem(42, ActionType.equip, EventTypeGeneral.inventoryDrop), switchItemToOtherHand(43, ActionType.equip, EventTypeGeneral.inventorySwitch),
	setItemToInventory(44, ActionType.equip, EventTypeGeneral.inventorySet), getItemFromInventory(45, ActionType.equip, EventTypeGeneral.inventoryGet),

	// for ActionType handleItem
	useTwoItems(51, ActionType.handleItem, EventTypeGeneral.handleItemUse2),	useItemLeftHand(52, ActionType.handleItem, EventTypeGeneral.handleItemUseLeft), useItemRightHand(53, ActionType.handleItem, EventTypeGeneral.handleItemUseRight),
	combineItems_AddRightToLeft(54, ActionType.handleItem, EventTypeGeneral.handleItemAddRtoL), combineItems_AddLeftToRight(55, ActionType.handleItem, EventTypeGeneral.handleItemAddLtoR),
	pull(56, ActionType.handleItem, EventTypeGeneral.handleItemPull), push(57, ActionType.handleItem, EventTypeGeneral.handleItemPush),

	// for ActionType useWeapon
	weaponLeftStab(61, ActionType.useWeapon, EventTypeGeneral.weaponLeftStab), weaponLeftStroke(62, ActionType.useWeapon, EventTypeGeneral.weaponLeftStroke), weaponLeftBackhand(63, ActionType.useWeapon, EventTypeGeneral.weaponLeftBackhand),
	weaponRightStab(64, ActionType.useWeapon, EventTypeGeneral.weaponRightStab), weaponRightStroke(65, ActionType.useWeapon, EventTypeGeneral.weaponRightStroke), weaponRightBackhand(66, ActionType.useWeapon, EventTypeGeneral.weaponRightBackhand),
	weaponClub(67, ActionType.useWeapon, EventTypeGeneral.weaponClub), 

	// for ActionType punch
	punchLeftFistStraight(71, ActionType.punch, EventTypeGeneral.punchLeftFistStraight),  punchLeftFistSideways(72, ActionType.punch, EventTypeGeneral.punchLeftFistSideways), punchLeftFistUpward(73, ActionType.punch, EventTypeGeneral.punchLeftFistUpward),
	punchRightFistStraight(74, ActionType.punch, EventTypeGeneral.punchRightFistStraight),  punchRightFistSideways(75, ActionType.punch, EventTypeGeneral.punchRightFistSideways), punchRightFistUpward(76, ActionType.punch, EventTypeGeneral.punchRightFistUpward),
		
	// for ActionType hear
	listenToStatement(81, ActionType.hear, EventTypeGeneral.listenToStatement), listenToQuestion(82, ActionType.hear, EventTypeGeneral.listenToQuestion),
	listenToInstruction(83, ActionType.hear, EventTypeGeneral.listenToInstruction), understand(84, ActionType.hear, EventTypeGeneral.understand),

	// for ActionType talk
	answerNormal(91, ActionType.talk, EventTypeGeneral.answerNormal), answerScream(92, ActionType.talk, EventTypeGeneral.answerScream), answerWhisper(93, ActionType.talk, EventTypeGeneral.answerWhisper),
	askNormal(94, ActionType.talk, EventTypeGeneral.askNormal), askScream(95, ActionType.talk, EventTypeGeneral.askScream), askWhisper(96, ActionType.talk, EventTypeGeneral.askWhisper),
	
	// for ActionType say
	sayNormal(101, ActionType.say, EventTypeGeneral.sayNormal), sayScream(102, ActionType.say, EventTypeGeneral.sayScream), sayWhisper(103, ActionType.say, EventTypeGeneral.sayWhisper);	

	private static final Map<String, ActionMode> NAME_CACHE = new HashMap<>();
	private static final Map<Integer, ActionMode> INDEX_CACHE = new HashMap<>();
	private static final Map<EventTypeGeneral, ActionMode> ETG_CACHE = new HashMap<>();

	private static final Map<String, Value> VALUE_NAME_CACHE = new HashMap<>();
	private static final Map<Integer, Value> VALUE_INDEX_CACHE = new HashMap<>();
	private static final Map<EventTypeGeneral, Value> VALUE_ETG_CACHE = new HashMap<>();
	
	private static final Value valueIgnore;

	private static final int MAX_INDEX;

	static {
		valueIgnore = new Value(Type.actionMode, ignore);

		int max = 0;
		for (ActionMode mode : values()) {
			if (mode.index > max) max = mode.index;
		}
		MAX_INDEX = max;

		for (ActionMode mode : values()) {
			NAME_CACHE.put(mode.name(), mode);
			INDEX_CACHE.put(mode.index, mode);
			ETG_CACHE.put(mode.etg, mode);

			Value valueContainer = new Value(Type.actionMode, mode);
			VALUE_NAME_CACHE.put(mode.name(), valueContainer);
			VALUE_INDEX_CACHE.put(mode.index, valueContainer);
			VALUE_ETG_CACHE.put(mode.etg, valueContainer);
		}
	}
	
	
	private int index;
	private ActionType type;
	private EventTypeGeneral etg;

	private ActionMode(int index, ActionType type, EventTypeGeneral etg) {
		this.index = index;
		this.type = type;
		this.etg = etg;
	}

	/**
	 * The action type this mode belongs to. Every mode names its type in its constant, so the relation
	 * does not depend on the index (finding F3 of the action numbering concept, 2026-12-16).
	 *
	 * @return the action type of the mode; ignore for the mode ignore
	 */
	public ActionType getActionType() {
		return type;
	}

	/** The general event type of the mode, the same in all four views (self, target, candidates, percipient). */
	public EventTypeGeneral getEventTypeGeneral() {
		return etg;
	}
	
	public static ActionMode getName(int index) {
		ActionMode mode = INDEX_CACHE.get(index);
		return (mode != null) ? mode : ignore;
	}

	public static ActionMode fromName(String name) {
		ActionMode mode = NAME_CACHE.get(name);
		return (mode != null) ? mode : ignore;
	}

	public static ActionMode fromEventTypeGeneral(EventTypeGeneral etg) {
		ActionMode mode = ETG_CACHE.get(etg);
		return (mode != null) ? mode : ignore;
	}
	
	public static Value getValue(int index) {
		Value cached = VALUE_INDEX_CACHE.get(index);
		return (cached != null) ? cached : valueIgnore;
	}

	public static Value getValue(String name) {
		Value cached = VALUE_NAME_CACHE.get(name);
		return (cached != null) ? cached : valueIgnore;
	}

	public static Value getValue(EventTypeGeneral etg) {
		Value cached = VALUE_ETG_CACHE.get(etg);
		return (cached != null) ? cached : valueIgnore;
	}
	


	/**
	 * The method returns the index of the ActionMode.
	 * 
	 * @return action mode's index
	 */
	public int getIndex() {
		return index;
	}

	/**
	 * The highest index of all modes, computed from the constants (finding F2, 2026-12-16), so a new mode
	 * with a higher index enlarges the arrays sized by it.
	 *
	 * @return the highest action mode index
	 */
	public static int maxIndex() {
		return MAX_INDEX;
	}

	/**
	 * Base speed in mm/s of a move mode at normal tempo (movement concept, numbers V1, 2026-11-20).
	 * Placeholders in the order of magnitude of humans. jump is left out (it belongs to blows and
	 * ground); every other mode has 0. The move action scales it by its intensity (see ActionMove).
	 */
	public float getBaseSpeed() {
		switch (this) {
		case sneak:
			return 500.0f;
		case walk:
			return 1400.0f;
		case run:
			return 4000.0f;
		case swim:
			return 700.0f;
		case fly:
			return 3000.0f;
		default:
			return 0.0f;
		}
	}

	/**
	 * How many seconds lie between two calculations (and so two events) of a running action
	 * of this mode (concept EID, section 7.1). 0 means the action creates its events once, at its start.
	 * See ActionEventTiming.
	 */
	public int getEventIntervalSeconds() {
		switch (this) {
		case sleep:
			return 300;
		case drink:
			return 2;
		case eat:
			return 10;
		case walk:
		case run:
		case sneak:
		case swim:
		case fly:
			// the position calculator moves the object per event, so the interval sets the speed
			return 1;
		case look:
		case smell:
		case taste:
		case touch:
			return 5;
		case useTwoItems:
		case useItemLeftHand:
		case useItemRightHand:
		case combineItems_AddRightToLeft:
		case combineItems_AddLeftToRight:
		case pull:
		case push:
			return 2;
		default:
			// piss, shit, jump, touching by hand or foot, inventory, weapons, punches, listening, talking:
			// once; several blows are several actions
			return 0;
		}
	}
}
