/*
 * Social World
 * Copyright (C) 2025  Mathias Sikos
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum EventTypeGeneral {


	nothing(0),
	
	sleep(79), drink(80), eat(81), piss(82), shit(83), 	
	
	moveWalk(1), moveRun(2), moveSneak(3), moveJump(4), moveSwim(5), moveFly(6),
	
	examineByLook(11), examineBySmell(12), examineByTaste(13), examineByTouch(14),
	
	touchByHand(17), touchByFoot(18),
	
	inventoryTake(21), inventoryDrop(22), inventorySwitch(23), inventorySet(24), inventoryGet(25),
	
	handleItemUse2(31), handleItemUseLeft(32), handleItemUseRight(33), handleItemAddRtoL(34), handleItemAddLtoR(35), handleItemPull(36), handleItemPush(37),
	
	weaponLeftStab(41), weaponLeftStroke(42), weaponLeftBackhand(43), weaponRightStab(44), weaponRightStroke(45), weaponRightBackhand(46), weaponClub(47),
	
	punchLeftFistStraight(50),  punchLeftFistSideways(51), punchLeftFistUpward(52), punchRightFistStraight(53),  punchRightFistSideways(54), punchRightFistUpward(55),
	
	listenToStatement(60), listenToQuestion(61), listenToInstruction(62), understand(63),
	
	askNormal(66), askScream(67), askWhisper(68), answerNormal(69), answerScream(70), answerWhisper(71),
	
	sayNormal(74), sayScream(75), sayWhisper(76);

	
	private static final Map<String, EventTypeGeneral> NAME_CACHE = new HashMap<>();
	private static final Map<Integer, EventTypeGeneral> INDEX_CACHE = new HashMap<>();
	private static final Map<EventType, EventTypeGeneral> EVENT_TYPE_MAP = new HashMap<>();

	static {
		for (EventTypeGeneral type : values()) {
			NAME_CACHE.put(type.name().toUpperCase(), type);
			INDEX_CACHE.put(type.index, type);
		}
		// Initialize  EventType mappings 
		initializeEventTypeMap();
	}

	private int index;

	private EventTypeGeneral(int index) {
		this.index = index;
	}

	/**
	 * The method returns the general event type name which belongs to the parameter  index.
	 * 
	 * @param index
	 *            general event type index
	 * @return general event type name
	 */
	public static EventTypeGeneral getEventType(int index) {
		EventTypeGeneral type = INDEX_CACHE.get(index);
		return (type != null) ? type : nothing;
	}
	
	public static EventTypeGeneral fromName(String name) {
		if (name == null) return nothing;
		EventTypeGeneral type = NAME_CACHE.get(name.toUpperCase());
		return (type != null) ? type : nothing;
	}

	public static List<String> getNameList() {
		List<String> nameList = new ArrayList<String>();
		for (EventTypeGeneral elem : EventTypeGeneral.values()) {
			if (elem == nothing) continue;
			nameList.add(elem.toString());
		}
		return nameList;
	}
	
	static EventTypeGeneral getGeneralEventType(EventType type) {
		EventTypeGeneral genType = EVENT_TYPE_MAP.get(type);
		return (genType != null) ? genType : nothing;
	}
	
	private static void initializeEventTypeMap() {
		map(sleep, EventType.selfSleep, EventType.candidatesSleep, EventType.percipientSleep);
		map(drink, EventType.selfDrink, EventType.targetDrink, EventType.candidatesDrink, EventType.percipientDrink);
		map(eat, EventType.selfEat, EventType.targetEat, EventType.candidatesEat, EventType.percipientEat);
		map(piss, EventType.selfPiss, EventType.candidatesPiss, EventType.percipientPiss);
		map(shit, EventType.selfShit, EventType.candidatesShit, EventType.percipientShit);
		map(moveWalk, EventType.selfMoveWalk, EventType.candidatesMoveWalk, EventType.percipientMoveWalk);
		map(moveRun, EventType.selfMoveRun, EventType.candidatesMoveRun, EventType.percipientMoveRun);
		map(moveSneak, EventType.selfMoveSneak, EventType.candidatesMoveSneak, EventType.percipientMoveSneak);
		map(moveJump, EventType.selfMoveJump, EventType.candidatesMoveJump, EventType.percipientMoveJump);
		map(moveSwim, EventType.selfMoveSwim, EventType.candidatesMoveSwim, EventType.percipientMoveSwim);
		map(moveFly, EventType.selfMoveFly, EventType.candidatesMoveFly, EventType.percipientMoveFly);
		map(examineByLook, EventType.selfExamineByLook, EventType.targetExamineByLook, EventType.candidatesExamineByLook, EventType.percipientExamineByLook);
		map(examineBySmell, EventType.selfExamineBySmell, EventType.targetExamineBySmell, EventType.candidatesExamineBySmell, EventType.percipientExamineBySmell);
		map(examineByTaste, EventType.selfExamineByTaste, EventType.targetExamineByTaste, EventType.candidatesExamineByTaste, EventType.percipientExamineByTaste);
		map(examineByTouch, EventType.selfExamineByTouch, EventType.targetExamineByTouch, EventType.candidatesExamineByTouch, EventType.percipientExamineByTouch);
		map(touchByHand, EventType.selfTouchByHand, EventType.targetTouchByHand, EventType.candidatesTouchByHand, EventType.percipientTouchByHand);
		map(touchByFoot, EventType.selfTouchByFoot, EventType.targetTouchByFoot, EventType.candidatesTouchByFoot, EventType.percipientTouchByFoot);
		map(inventoryTake, EventType.selfInventoryTake, EventType.targetInventoryTake, EventType.candidatesInventoryTake, EventType.percipientInventoryTake);
		map(inventoryDrop, EventType.selfInventoryDrop, EventType.targetInventoryDrop, EventType.candidatesInventoryDrop, EventType.percipientInventoryDrop);
		map(inventorySwitch, EventType.selfInventorySwitch, EventType.targetInventorySwitch, EventType.candidatesInventorySwitch, EventType.percipientInventorySwitch);
		map(inventorySet, EventType.selfInventorySet, EventType.targetInventorySet, EventType.candidatesInventorySet, EventType.percipientInventorySet);
		map(inventoryGet, EventType.selfInventoryGet, EventType.targetInventoryGet, EventType.candidatesInventoryGet, EventType.percipientInventoryGet);
		map(handleItemUse2, EventType.selfHandleItemUse2, EventType.targetHandleItemUse2, EventType.candidatesHandleItemUse2, EventType.percipientHandleItemUse2);
		map(handleItemUseLeft, EventType.selfHandleItemUseLeft, EventType.targetHandleItemUseLeft, EventType.candidatesHandleItemUseLeft, EventType.percipientHandleItemUseLeft);
		map(handleItemUseRight, EventType.selfHandleItemUseRight, EventType.targetHandleItemUseRight, EventType.candidatesHandleItemUseRight, EventType.percipientHandleItemUseRight);
		map(handleItemAddRtoL, EventType.selfHandleItemAddRtoL, EventType.targetHandleItemAddRtoL, EventType.candidatesHandleItemAddRtoL, EventType.percipientHandleItemAddRtoL);
		map(handleItemAddLtoR, EventType.selfHandleItemAddLtoR, EventType.targetHandleItemAddLtoR, EventType.candidatesHandleItemAddLtoR, EventType.percipientHandleItemAddLtoR);
		map(handleItemPull, EventType.selfHandleItemPull, EventType.targetHandleItemPull, EventType.candidatesHandleItemPull, EventType.percipientHandleItemPull);
		map(handleItemPush, EventType.selfHandleItemPush, EventType.targetHandleItemPush, EventType.candidatesHandleItemPush, EventType.percipientHandleItemPush);
		map(weaponLeftStab, EventType.selfWeaponLeftStab, EventType.targetWeaponLeftStab, EventType.candidatesWeaponLeftStab, EventType.percipientWeaponLeftStab);
		map(weaponLeftStroke, EventType.selfWeaponLeftStroke, EventType.targetWeaponLeftStroke, EventType.candidatesWeaponLeftStroke, EventType.percipientWeaponLeftStroke);
		map(weaponLeftBackhand, EventType.selfWeaponLeftBackhand, EventType.targetWeaponLeftBackhand, EventType.candidatesWeaponLeftBackhand, EventType.percipientWeaponLeftBackhand);
		map(weaponRightStab, EventType.selfWeaponRightStab, EventType.targetWeaponRightStab, EventType.candidatesWeaponRightStab, EventType.percipientWeaponRightStab);
		map(weaponRightStroke, EventType.selfWeaponRightStroke, EventType.targetWeaponRightStroke, EventType.candidatesWeaponRightStroke, EventType.percipientWeaponRightStroke);
		map(weaponRightBackhand, EventType.selfWeaponRightBackhand, EventType.targetWeaponRightBackhand, EventType.candidatesWeaponRightBackhand, EventType.percipientWeaponRightBackhand);
		map(weaponClub, EventType.selfWeaponClub, EventType.targetWeaponClub, EventType.candidatesWeaponClub, EventType.percipientWeaponClub);
		map(punchLeftFistStraight, EventType.selfPunchLeftFistStraight, EventType.targetPunchLeftFistStraight, EventType.candidatesPunchLeftFistStraight, EventType.percipientPunchLeftFistStraight);
		map(punchLeftFistSideways, EventType.selfPunchLeftFistSideways, EventType.targetPunchLeftFistSideways, EventType.candidatesPunchLeftFistSideways, EventType.percipientPunchLeftFistSideways);
		map(punchLeftFistUpward, EventType.selfPunchLeftFistUpward, EventType.targetPunchLeftFistUpward, EventType.candidatesPunchLeftFistUpward, EventType.percipientPunchLeftFistUpward);
		map(punchRightFistStraight, EventType.selfPunchRightFistStraight, EventType.targetPunchRightFistStraight, EventType.candidatesPunchRightFistStraight, EventType.percipientPunchRightFistStraight);
		map(punchRightFistSideways, EventType.selfPunchRightFistSideways, EventType.targetPunchRightFistSideways, EventType.candidatesPunchRightFistSideways, EventType.percipientPunchRightFistSideways);
		map(punchRightFistUpward, EventType.selfPunchRightFistUpward, EventType.targetPunchRightFistUpward, EventType.candidatesPunchRightFistUpward, EventType.percipientPunchRightFistUpward);
		// every view an event type has belongs to its general type (talk and say views added 2026-12-16)
		map(listenToStatement, EventType.selfListenToStatement);
		map(listenToQuestion, EventType.selfListenToQuestion);
		map(listenToInstruction, EventType.selfListenToInstruction);
		map(understand, EventType.selfUnderstand);
		map(askNormal, EventType.selfAskNormal, EventType.targetAskNormal, EventType.percipientAskNormal);
		map(askScream, EventType.selfAskScream, EventType.targetAskScream, EventType.percipientAskScream);
		map(askWhisper, EventType.selfAskWhisper, EventType.targetAskWhisper, EventType.percipientAskWhisper);
		map(answerNormal, EventType.selfAnswerNormal, EventType.targetAnswerNormal, EventType.percipientAnswerNormal);
		map(answerScream, EventType.selfAnswerScream, EventType.targetAnswerScream, EventType.percipientAnswerScream);
		map(answerWhisper, EventType.selfAnswerWhisper, EventType.targetAnswerWhisper, EventType.percipientAnswerWhisper);
		map(sayNormal, EventType.selfSayNormal, EventType.candidatesSayNormal);
		map(sayScream, EventType.selfSayScream, EventType.candidatesSayScream);
		map(sayWhisper, EventType.selfSayWhisper, EventType.candidatesSayWhisper);
	}
	private static void map(EventTypeGeneral target, EventType... sources) {
		for (EventType s : sources) EVENT_TYPE_MAP.put(s, target);
	}

}
