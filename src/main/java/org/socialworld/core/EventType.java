/*
 * Social World
 * Copyright (C) 2015  Mathias Sikos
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
import java.util.List;

import org.socialworld.actions.attack.Attack;
import org.socialworld.actions.bodilyfunctions.BodilyFunction;
import org.socialworld.actions.handle.Equip;
import org.socialworld.actions.handle.Examine;
import org.socialworld.actions.handle.Handle;
import org.socialworld.actions.hear.Hear;
import org.socialworld.actions.move.Move;
import org.socialworld.actions.say.Answer;
import org.socialworld.actions.say.Ask;
import org.socialworld.actions.say.Say;


/**
 * The enumeration EventType lists all concrete event types.
 *
 * Most names show one of four views of the same occurrence:
 *  - self...       the event for the object that acts (for example selfEat, selfMoveWalk),
 *  - target...     the event for the target of the action,
 *  - candidates... the event for possible participants nearby (for example who could be hit by a blow),
 *  - percipient... the event for those who perceive it (for example percipientExistsDistance5000).
 * A few technical event types do not follow this scheme (positionStep, activeMoveStop, followCarrier, eatUp).
 *
 * The event type selects the descriptions for the effects of the event
 * (influence on attributes, reactions, perception) and, for actions, is derived
 * from the action type and action mode (see the action classes).
 * The general kind of an event without the view is given by EventTypeGeneral.
 *
 * @author Mathias Sikos
 */
public enum EventType {

	nothing(0),
	
//////////////////////////////////////////////////////////////////////
//EventToCauser	(event with influence to causer itself)
//////////////////////////////////////////////////////////////////////

	selfSleep(79), selfDrink(80), selfEat(81), selfPiss(82), selfShit(83), 	
	
	selfMoveWalk(1), selfMoveRun(2), selfMoveSneak(3), selfMoveJump(4), selfMoveSwim(5), selfMoveFly(6),
	
	selfExamineByLook(11), selfExamineBySmell(12), selfExamineByTaste(13), selfExamineByTouch(14),
	
	selfTouchByHand(17), selfTouchByFoot(18),
	
	selfInventoryTake(21), selfInventoryDrop(22), selfInventorySwitch(23), selfInventorySet(24), selfInventoryGet(25),
	
	selfHandleItemUse2(31), selfHandleItemUseLeft(32), selfHandleItemUseRight(33), selfHandleItemAddRtoL(34), selfHandleItemAddLtoR(35), selfHandleItemPull(36), selfHandleItemPush(37),
	
	selfWeaponLeftStab(41), selfWeaponLeftStroke(42), selfWeaponLeftBackhand(43), selfWeaponRightStab(44), selfWeaponRightStroke(45), selfWeaponRightBackhand(46), selfWeaponClub(47),

	selfPunchLeftFistStraight(50), selfPunchLeftFistSideways(51), selfPunchLeftFistUpward(52), selfPunchRightFistStraight(53), selfPunchRightFistSideways(54), selfPunchRightFistUpward(55),
	
	selfListenToStatement(60), selfListenToQuestion(61), selfListenToInstruction(62), selfUnderstand(63), 
	
	selfAskNormal(66), selfAskScream(67), selfAskWhisper(68), selfAnswerNormal(69), selfAnswerScream(70), selfAnswerWhisper(71), 
	
	selfSayNormal(74), selfSayScream(75), selfSayWhisper(76),

//////////////////////////////////////////////////////////////////////
//EventToTargets	(event with influence to explicit involved objects (targets, items ...)
//////////////////////////////////////////////////////////////////////
	
	/*targetSleep(207),*/ targetDrink(208), targetEat(209), /*targetPiss(210), targetShit(211), */	
	
	/*targetMoveWalk(129), targetMoveRun(130), targetMoveSneak(131), targetMoveJump(132), targetMoveSwim(133), targetMoveFly(134), */
	
	targetExamineByLook(139), targetExamineBySmell(140), targetExamineByTaste(141), targetExamineByTouch(142),
	
	targetTouchByHand(145), targetTouchByFoot(146),
	
	targetInventoryTake(149), targetInventoryDrop(150), targetInventorySwitch(151), targetInventorySet(152), targetInventoryGet(153),
	
	targetHandleItemUse2(159), targetHandleItemUseLeft(160), targetHandleItemUseRight(161), targetHandleItemAddRtoL(162), targetHandleItemAddLtoR(163), targetHandleItemPull(164),targetHandleItemPush(165),
	
	targetWeaponLeftStab(169), targetWeaponLeftStroke(170), targetWeaponLeftBackhand(171), targetWeaponRightStab(172), targetWeaponRightStroke(173), targetWeaponRightBackhand(174), targetWeaponClub(175),

	targetPunchLeftFistStraight(178),  targetPunchLeftFistSideways(179), targetPunchLeftFistUpward(180), targetPunchRightFistStraight(181),  targetPunchRightFistSideways(182), targetPunchRightFistUpward(183),

	/*targetListenToStatement(188), targetListenToQuestion(189), targetListenToInstruction(190), targetUnderstand(191),*/
	
	targetAskNormal(194), targetAskScream(195), targetAskWhisper(196), targetAnswerNormal(197), targetAnswerScream(198), targetAnswerWhisper(199),
	
	/*targetSayNormal(202), targetSayScream(203), targetSayWhisper(204),*/

//////////////////////////
//EventToCandidates	
//////////////////////////

	candidatesSleep(335), candidatesDrink(336), candidatesEat(337), candidatesPiss(338), candidatesShit(339), 	
	
	candidatesMoveWalk(257), candidatesMoveRun(258), candidatesMoveSneak(259), candidatesMoveJump(260), candidatesMoveSwim(261), candidatesMoveFly(262),
	
	candidatesExamineByLook(267), candidatesExamineBySmell(268), candidatesExamineByTaste(269), candidatesExamineByTouch(270),
	
	candidatesTouchByHand(273), candidatesTouchByFoot(274),
	
	candidatesInventoryTake(277), candidatesInventoryDrop(278), candidatesInventorySwitch(279), candidatesInventorySet(280), candidatesInventoryGet(281),
	
	candidatesHandleItemUse2(287), candidatesHandleItemUseLeft(288), candidatesHandleItemUseRight(289), candidatesHandleItemAddRtoL(290), candidatesHandleItemAddLtoR(291), candidatesHandleItemPull(292),candidatesHandleItemPush(293),
	
	candidatesWeaponLeftStab(297), candidatesWeaponLeftStroke(298), candidatesWeaponLeftBackhand(299), candidatesWeaponRightStab(300), candidatesWeaponRightStroke(301), candidatesWeaponRightBackhand(302), candidatesWeaponClub(303),
	
	candidatesPunchLeftFistStraight(306),  candidatesPunchLeftFistSideways(307), candidatesPunchLeftFistUpward(308), candidatesPunchRightFistStraight(309),  candidatesPunchRightFistSideways(310), candidatesPunchRightFistUpward(311),
	
/*	candidatesListenToStatement(316), candidatesListenToQuestion(317), candidatesListenToInstruction(318), candidatesUnderstand(319),*/

/*	candidatesAskNormal(322), candidatesAskScream(323), candidatesAskWhisper(324), candidatesAnswerNormal(325), candidatesAnswerScream(326), candidatesAnswerWhisper(327),*/
	
	candidatesSayNormal(330), candidatesSayScream(331), candidatesSayWhisper(332),

//////////////////////////
//EventToPercipient	
//////////////////////////

	   percipientSleep(463, EventPriority.AMBIENT), 
	    percipientDrink(464, EventPriority.DYNAMIC), 
	    percipientEat(465, EventPriority.DYNAMIC), 
	    percipientPiss(466, EventPriority.AMBIENT), 
	    percipientShit(467, EventPriority.AMBIENT),     

	    percipientMoveWalk(385, EventPriority.AMBIENT), // Zu AMBIENT verschoben für maximale Entlastung
	    percipientMoveRun(386, EventPriority.DYNAMIC), 
	    percipientMoveSneak(387, EventPriority.DYNAMIC), 
	    percipientMoveJump(388, EventPriority.DYNAMIC), 
	    percipientMoveSwim(389, EventPriority.DYNAMIC), 
	    percipientMoveFly(390, EventPriority.DYNAMIC),

	    percipientExamineByLook(395, EventPriority.DYNAMIC), 
	    percipientExamineBySmell(396, EventPriority.DYNAMIC), 
	    percipientExamineByTaste(397, EventPriority.DYNAMIC), 
	    percipientExamineByTouch(398, EventPriority.DYNAMIC),

	    percipientTouchByHand(401, EventPriority.DYNAMIC), 
	    percipientTouchByFoot(402, EventPriority.DYNAMIC),

	    percipientInventoryTake(405, EventPriority.DYNAMIC), 
	    percipientInventoryDrop(406, EventPriority.DYNAMIC), 
	    percipientInventorySwitch(407, EventPriority.DYNAMIC), 
	    percipientInventorySet(408, EventPriority.DYNAMIC), 
	    percipientInventoryGet(409, EventPriority.DYNAMIC),

	    percipientHandleItemUse2(415, EventPriority.DYNAMIC), 
	    percipientHandleItemUseLeft(416, EventPriority.DYNAMIC), 
	    percipientHandleItemUseRight(417, EventPriority.DYNAMIC), 
	    percipientHandleItemAddRtoL(418, EventPriority.DYNAMIC), 
	    percipientHandleItemAddLtoR(419, EventPriority.DYNAMIC), 
	    percipientHandleItemPull(420, EventPriority.DYNAMIC),
	    percipientHandleItemPush(421, EventPriority.DYNAMIC),

	    percipientWeaponLeftStab(425, EventPriority.CRITICAL), 
	    percipientWeaponLeftStroke(426, EventPriority.CRITICAL), 
	    percipientWeaponLeftBackhand(427, EventPriority.CRITICAL), 
	    percipientWeaponRightStab(428, EventPriority.CRITICAL), 
	    percipientWeaponRightStroke(429, EventPriority.CRITICAL), 
	    percipientWeaponRightBackhand(430, EventPriority.CRITICAL), 
	    percipientWeaponClub(431, EventPriority.CRITICAL),

	    percipientPunchLeftFistStraight(434, EventPriority.CRITICAL),  
	    percipientPunchLeftFistSideways(435, EventPriority.CRITICAL), 
	    percipientPunchLeftFistUpward(436, EventPriority.CRITICAL), 
	    percipientPunchRightFistStraight(437, EventPriority.CRITICAL),  
	    percipientPunchRightFistSideways(438, EventPriority.CRITICAL), 
	    percipientPunchRightFistUpward(439, EventPriority.CRITICAL),

	    percipientAskNormal(450, EventPriority.DYNAMIC), 
	    percipientAskScream(451, EventPriority.CRITICAL), 
	    percipientAskWhisper(452, EventPriority.DYNAMIC), 
	    percipientAnswerNormal(453, EventPriority.DYNAMIC), 
	    percipientAnswerScream(454, EventPriority.CRITICAL), 
	    percipientAnswerWhisper(455, EventPriority.DYNAMIC),
	    
	// the presence of an object (perception, not an action, so no general event type): own block 512..527
	// above the percipient block (action numbering concept, 2026-12-16)
	    percipientExistsDistance100000(512, EventPriority.AMBIENT),
	    percipientExistsDistance10000(513, EventPriority.AMBIENT),
	    percipientExistsDistance5000(514, EventPriority.AMBIENT),
	    percipientExistsDistance2000(515, EventPriority.AMBIENT),
	    percipientExistsDistance1000(516, EventPriority.AMBIENT),
	    percipientExistsDistance100(517, EventPriority.AMBIENT),
	// a thing lets itself be smelled (food concept 3.3a, 2026-12-28); the exists events above are for seeing
	    percipientSmellDistance30000(518, EventPriority.AMBIENT),
	    percipientSmellDistance250000(519, EventPriority.AMBIENT),

//////////////////////////////////////////////////////////////////////
//technical events (movement concept 2026-11-19, own block since 2026-11-20, 528..543 since 2026-12-16): outside all
//categories and outside MAX_EVENT_TYPE (no event influence, reaction or perception, so no entry in the
//pools), never through the EventMaster, only for the PositionCalculator (bypass)
//////////////////////////////////////////////////////////////////////

	positionStep(528),
	activeMoveStop(529),
	// a carried object takes the position of its carrier plus the offset (connection carried, 2026-11-23)
	followCarrier(530),
	// a meal is over: what is in the mouth is eaten up (inventory concept V6, 2026-11-23)
	eatUp(531),
	// the object is set on the ground: z = the height of the ground, at the start (ground concept H2b, 2026-12-01)
	placeOnGround(532);

	
	
	
	/*
	 * Numbering (action numbering concept, 2026-12-16): index = base of the view + index of the general event type
	 * (EventTypeGeneral 1..127): self 0, target 128, candidates 256, percipient 384. The percipientExists… events
	 * have their own block 512..527, the technical events 528..543.
	 */
	/** first index of the percipientExists… events */
	public static final int EXISTS_FIRST = 512;
	/** end (exclusive) of the percipientExists… events: 16 places, 512..527 */
	public static final int EXISTS_END = 528;
	/** end of the event types of the simulation (the four views and the exists block); the pools have this size */
	public static final int MAX_EVENT_TYPE =  528;
	/** first index of the technical event types (2026-11-20) */
	public static final int TECHNICAL_FIRST = 528;
	/** end (exclusive) of the technical event types: 16 places, 528..543 */
	public static final int TECHNICAL_END = 544;

	private static final java.util.Map<String, EventType> NAME_CACHE;
	private static final java.util.Map<Integer, EventType> INDEX_CACHE;

    static {
        java.util.Map<String, EventType> nameMap = new java.util.HashMap<>();
        java.util.Map<Integer, EventType> indexMap = new java.util.HashMap<>();
        
        for (EventType type : EventType.values()) {
            nameMap.put(type.name().toLowerCase(), type);
            indexMap.put(type.index, type);
        }
        NAME_CACHE = java.util.Collections.unmodifiableMap(nameMap);
        INDEX_CACHE = java.util.Collections.unmodifiableMap(indexMap);
    }

	private final int index;
	private final EventPriority priority;

    // Standard-Konstruktor für self, target, candidates (Immer ungedrosselt = CRITICAL)
    private EventType(int index) {
        this.index = index;
        this.priority = EventPriority.CRITICAL;
    }

    // Spezieller Konstruktor für die differenzierten percipient-Typen
    private EventType(int index, EventPriority priority) {
        this.index = index;
        this.priority = priority;
    }

	/**
	 * The method returns the event type name which belongs to the parameter  index.
	 * 
	 * @param index
	 *            event type index
	 * @return event type name
	 */
	/**
	 * The event for the bystanders of an action of this general type (animal plan E2.1, 2026-12-22), from the map
	 * of EventTypeGeneral; nothing if the general type has no percipient view (say, listen, technical events).
	 */
	public static EventType percipientOf(EventTypeGeneral general) {
		if (general == null) return nothing;
		EventType percipient = PercipientByGeneral.MAP.get(general);
		return (percipient != null) ? percipient : nothing;
	}

	// built on first use, after both enums are initialized
	private static final class PercipientByGeneral {
		static final java.util.Map<EventTypeGeneral, EventType> MAP;
		static {
			java.util.Map<EventTypeGeneral, EventType> map = new java.util.EnumMap<>(EventTypeGeneral.class);
			for (EventType type : EventType.values()) {
				if (!type.isEventToPercipient() || type.index >= EXISTS_FIRST) continue;
				EventTypeGeneral general = EventTypeGeneral.getGeneralEventType(type);
				if (general != EventTypeGeneral.nothing) map.put(general, type);
			}
			MAP = java.util.Collections.unmodifiableMap(map);
		}
	}

	public static EventType getEventType(int index) {
	    EventType type = INDEX_CACHE.get(index);
	    return type != null ? type : nothing;
	}
	
	public static EventType fromName(String name) {
        if (name == null || name.isEmpty()) return nothing;
        return NAME_CACHE.getOrDefault(name.toLowerCase().trim(), nothing);
	}

    public static EventType getName(int index) {
        return INDEX_CACHE.getOrDefault(index, nothing);
    }
    
	public static List<String> getNameList() {
		List<String> nameList = new ArrayList<String>();
		for (EventType elem : EventType.values()) {
			if (elem == nothing) continue;
			nameList.add(elem.toString());
		}
		return nameList;
	}

	/**
	 * The method returns the index of event type.
	 * 
	 * @return event type index
	 */
	public int getIndex() {
		return index;
	}

    public EventPriority getPriority() {
        return this.priority;
    }
    
	public boolean isEventToCauserItself() {
		
		if (this.index > 0  && this.index < 128) {
			return true;
		}
		else {
			return false;
		}
	}
	
	public boolean isEventToTarget() {
		
		if (this.index > 128  && this.index < 256) {
			return true;
		}
		else {
			return false;
		}
	}
	
	public boolean isEventToCandidates() {
		
		if (this.index > 256  && this.index < 384) {
			return true;
		}
		else {
			return false;
		}
	}
	
	public boolean isEventToPercipient() {
		
		// the percipient block 385..511 and the exists block 512..527
		if (this.index > 384  && this.index < EXISTS_END) {
			return true;
		}
		else {
			return false;
		}
	}

	/**
	 * Technical event types (movement concept 2026-11-19) have no meaning in the simulation:
	 * no event influence, no reaction, no perception. They only drive the PositionCalculator.
	 * They have their own block 528..543 (TECHNICAL_FIRST .. TECHNICAL_END), outside MAX_EVENT_TYPE.
	 */
	public boolean isTechnical() {
		return this.index >= TECHNICAL_FIRST && this.index < TECHNICAL_END;
	}

	/** @return true for the events of the own inventory: take, drop, switch, set, get (inventory concept V4) */
	public boolean isSelfInventory() {
		return this == selfInventoryTake || this == selfInventoryDrop || this == selfInventorySwitch
				|| this == selfInventorySet || this == selfInventoryGet;
	}

	/*
	 * The following checks go by the general event type and the view (self, target, candidates, percipient),
	 * not by number ranges, so they do not depend on the numbering of the event types (action numbering
	 * concept, step 2, 2026-12-16).
	 */

	private EventTypeGeneral general() {
		return EventTypeGeneral.getGeneralEventType(this);
	}

	/** @return true for the general event types of moving: walk, run, sneak, jump, swim, fly */
	private static boolean isMove(EventTypeGeneral etg) {
		switch (etg) {
		case moveWalk:
		case moveRun:
		case moveSneak:
		case moveJump:
		case moveSwim:
		case moveFly:
			return true;
		default:
			return false;
		}
	}

	/** @return true for the general event types of a weapon blow */
	private static boolean isWeapon(EventTypeGeneral etg) {
		switch (etg) {
		case weaponLeftStab:
		case weaponLeftStroke:
		case weaponLeftBackhand:
		case weaponRightStab:
		case weaponRightStroke:
		case weaponRightBackhand:
		case weaponClub:
			return true;
		default:
			return false;
		}
	}

	/** @return true for the general event types of a punch */
	private static boolean isPunch(EventTypeGeneral etg) {
		switch (etg) {
		case punchLeftFistStraight:
		case punchLeftFistSideways:
		case punchLeftFistUpward:
		case punchRightFistStraight:
		case punchRightFistSideways:
		case punchRightFistUpward:
			return true;
		default:
			return false;
		}
	}

	/** @return true for the general event types of the inventory: take, drop, switch, set, get */
	private static boolean isInventory(EventTypeGeneral etg) {
		switch (etg) {
		case inventoryTake:
		case inventoryDrop:
		case inventorySwitch:
		case inventorySet:
		case inventoryGet:
			return true;
		default:
			return false;
		}
	}

	/** @return true for the general event types of handling items: use, combine, pull, push */
	private static boolean isHandleItem(EventTypeGeneral etg) {
		switch (etg) {
		case handleItemUse2:
		case handleItemUseLeft:
		case handleItemUseRight:
		case handleItemAddRtoL:
		case handleItemAddLtoR:
		case handleItemPull:
		case handleItemPush:
			return true;
		default:
			return false;
		}
	}

	/** @return true for the general event types of the bodily functions: sleep, drink, eat, piss, shit */
	private static boolean isBodilyFunction(EventTypeGeneral etg) {
		switch (etg) {
		case sleep:
		case drink:
		case eat:
		case piss:
		case shit:
			return true;
		default:
			return false;
		}
	}

	/** @return true for the general event types of examining: by look, smell, taste, touch */
	private static boolean isExamine(EventTypeGeneral etg) {
		switch (etg) {
		case examineByLook:
		case examineBySmell:
		case examineByTaste:
		case examineByTouch:
			return true;
		default:
			return false;
		}
	}

	/** The own move of the causer: selfMoveWalk ... selfMoveFly. */
	public boolean isSelfMove() {
		return isEventToCauserItself() && isMove(general());
	}

	/** A move seen by the candidates nearby: candidatesMoveWalk ... candidatesMoveFly. */
	public boolean isCandidatesMove() {
		return isEventToCandidates() && isMove(general());
	}

	/** A blow that reaches the candidates in its cone: candidatesWeapon… and candidatesPunch…. */
	public boolean isCandidatesBlow() {
		return isCandidatesWeapon() || (isEventToCandidates() && isPunch(general()));
	}

	/** A weapon blow that reaches the candidates: candidatesWeaponLeftStab ... candidatesWeaponClub. */
	public boolean isCandidatesWeapon() {
		return isEventToCandidates() && isWeapon(general());
	}

	public boolean isRelevantForChangingPosition() {
		
		// selfSleep: sleeping sets both velocities to 0 (movement concept G4)
		if (this == selfSleep) return true;
		
		// the own move: selfMoveWalk ... selfMoveFly
		if (isSelfMove()) return true;
		
		// the target of taking, dropping, switching, setting, getting, and of handling items
		if (isEventToTarget()) {
			EventTypeGeneral etg = general();
			if (isInventory(etg) || isHandleItem(etg)) return true;
		}
		
		// targetWeapon… and targetPunch… do not push since 2026-11-20 (P3, B4): only the
		// candidates event of a blow pushes, else a target in the cone would be pushed twice
		
		// candidates of a move and of a blow (weapon or punch)
		if (isCandidatesMove() || isCandidatesBlow()) return true;
				
		return false;
	}
	

	/**
	 * How close (in mm) a candidate must be to the event to be moved by it.
	 * Only candidates events that are relevant for changing the position have a distance,
	 * all other event types return 0. Self and target events are not checked against it.
	 */
	public float getPositionChangeDistance() {
		
		switch (this) {
		case candidatesMoveWalk:
		case candidatesMoveRun:
		case candidatesMoveSneak:
		case candidatesMoveJump:
		case candidatesMoveSwim:
		case candidatesMoveFly:
			return 500.0F;
			
		// who is hit is pushed: the whole effect distance
		case candidatesWeaponLeftStab:
		case candidatesWeaponLeftStroke:
		case candidatesWeaponLeftBackhand:
		case candidatesWeaponRightStab:
		case candidatesWeaponRightStroke:
		case candidatesWeaponRightBackhand:
		case candidatesWeaponClub:
		case candidatesPunchLeftFistStraight:
		case candidatesPunchLeftFistSideways:
		case candidatesPunchLeftFistUpward:
		case candidatesPunchRightFistStraight:
		case candidatesPunchRightFistSideways:
		case candidatesPunchRightFistUpward:
			return getEffectDistance();
			
		default:
			return 0.0F;
		}
	}
	
	/**
	 * How critical the effect of an event of this type on the attributes is (concept EID 7.2 and 7.3).
	 * The stage gives the window of the cooldown in AttributeCalculator (TickObjectCooldown.getAttributesCooldownType()):
	 * 0 no cooldown, 1 high (5 s), 2 medium (10 s), 3 low (30 s), 4 background (60 s), one event per window.
	 * The priority is not used for this any more, it only serves the EventMaster.
	 */
	public int getAttributeCooldownLevel() {
		
		switch (this) {
		// seeing someone run or sneak: something may happen at once
		case percipientMoveRun:
		case percipientMoveSneak:
			return 1;
			
		// jumping, flying, touching, taking, pulling, pushing, a conversation, a presence very close
		case percipientMoveJump:
		case percipientMoveFly:
		case percipientTouchByHand:
		case percipientTouchByFoot:
		case percipientInventoryTake:
		case percipientInventoryGet:
		case percipientHandleItemPull:
		case percipientHandleItemPush:
		case percipientAskNormal:
		case percipientAskWhisper:
		case percipientAnswerNormal:
		case percipientAnswerWhisper:
		case percipientExistsDistance100:
			return 2;
			
		// everyday things seen, a presence nearby
		case percipientDrink:
		case percipientEat:
		case percipientMoveWalk:
		case percipientMoveSwim:
		case percipientExamineByLook:
		case percipientExamineBySmell:
		case percipientExamineByTaste:
		case percipientExamineByTouch:
		case percipientInventoryDrop:
		case percipientInventorySwitch:
		case percipientInventorySet:
		case percipientHandleItemUse2:
		case percipientHandleItemUseLeft:
		case percipientHandleItemUseRight:
		case percipientHandleItemAddRtoL:
		case percipientHandleItemAddLtoR:
		case percipientExistsDistance2000:
		case percipientExistsDistance1000:
		// own moving and handling: their events come every 1 or 2 seconds, even the smallest step would be too much
		case selfMoveWalk:
		case selfMoveRun:
		case selfMoveSneak:
		case selfMoveSwim:
		case selfMoveFly:
		case selfHandleItemUse2:
		case selfHandleItemUseLeft:
		case selfHandleItemUseRight:
		case selfHandleItemAddRtoL:
		case selfHandleItemAddLtoR:
		case selfHandleItemPull:
		case selfHandleItemPush:
			return 3;
			
		// rest, bodily functions and a presence farther away
		case percipientSleep:
		case percipientPiss:
		case percipientShit:
		case percipientExistsDistance100000:
		case percipientExistsDistance10000:
		case percipientExistsDistance5000:
		case percipientSmellDistance30000:
		case percipientSmellDistance250000:
			return 4;
			
		default:
			// all other events, among them the critical ones seen (weapon, punch, screams)
			return 0;
		}
	}
	
	public boolean isRelevantForEffectiveCheck() {
		
		EventTypeGeneral etg = general();
		
		// events to explicit targets: no check needed, there IS an effect (it is an event to the target),
		// except pull and push, touch and talk, which are checked
		if (isEventToTarget()) {
			switch (etg) {
			case handleItemPull:
			case handleItemPush:
			case touchByHand:
			case touchByFoot:
			case askNormal:
			case askScream:
			case askWhisper:
			case answerNormal:
			case answerScream:
			case answerWhisper:
				return true;
			default:
				return false;
			}
		}
		
		// no check: nothing, all events to the causer itself, all events to percipients (with the
		// percipientExists… events)
		if (this == nothing || isEventToCauserItself() || isEventToPercipient()) return false;
		
		// candidates: no candidates for bodily functions and examine actions, all others are checked
		if (isEventToCandidates()) return !(isBodilyFunction(etg) || isExamine(etg));
		
		// the technical events (outside the four views) answer true as before; they never reach the
		// EventMaster, which is the only one asking
		return true;
		
	}
	
	public boolean isLetMeBePerceivedEvent() {
		return this.index >= EXISTS_FIRST && this.index < EXISTS_END;
	}

	/**
	 * @return whether a thing lets itself be smelled with this event (2026-12-28): also a letMeBePerceived event, but
	 *         it needs no sight; how far it influences a being is told by SmellInterest
	 */
	public boolean isSmellEvent() {
		return this == percipientSmellDistance30000 || this == percipientSmellDistance250000;
	}

	/** @return the smell event with the smallest effect distance that covers the reach (mm), nothing if there is none */
	public static EventType smellEventFor(int reach) {
		if (reach <= 0) return nothing;
		if (reach <= percipientSmellDistance30000.getEffectDistance()) return percipientSmellDistance30000;
		if (reach <= percipientSmellDistance250000.getEffectDistance()) return percipientSmellDistance250000;
		return nothing;
	}

	public float getEffectDistance() {
		//return 1000000.0F;
		
		switch (this) {
		// TODO getEffectDistance()
		case candidatesMoveWalk: return 5000.0F;
		case candidatesMoveRun: return 10000.0F;
		case candidatesMoveSneak: return 1000.0F; 
		case candidatesMoveJump: return 3000.0F;
		case candidatesMoveSwim: return 3000.0F;
		case candidatesMoveFly:  return 5000.0F;
			
		case candidatesTouchByHand: return 1000.0F; 
		case candidatesTouchByFoot: return 1000.0F; 
				
		case candidatesInventoryGet:
		case candidatesInventorySet:
		case candidatesInventoryTake:
		case candidatesInventoryDrop:
		case candidatesInventorySwitch:
			return 1000.0F;
			
		case candidatesHandleItemUse2: 
		case candidatesHandleItemUseLeft:
		case candidatesHandleItemUseRight:
		case candidatesHandleItemAddRtoL:
		case candidatesHandleItemAddLtoR:
		case candidatesHandleItemPull:
		case candidatesHandleItemPush:
			return 1000.0F; 
			
		case candidatesWeaponLeftStab:
		case candidatesWeaponLeftStroke:
		case candidatesWeaponLeftBackhand:
		case candidatesWeaponRightStab:
		case candidatesWeaponRightStroke:
		case candidatesWeaponRightBackhand:
		case candidatesWeaponClub:
			return 2000.0F; 
			
		case candidatesPunchLeftFistStraight:
		case candidatesPunchLeftFistSideways:
		case candidatesPunchLeftFistUpward:
		case candidatesPunchRightFistStraight:
		case candidatesPunchRightFistSideways:
		case candidatesPunchRightFistUpward:
			return 1000.0F; 
			
					
		case candidatesSayNormal: return 5000.0F; 
		case candidatesSayScream: return 10000.0F; 
		case candidatesSayWhisper: return 1000.0F; 

		// seeing someone move reaches farther than being really close (candidatesMove…), concept EID 7.2
		case percipientMoveWalk: return 20000.0F;
		case percipientMoveRun: return 30000.0F;
		case percipientMoveSneak: return 10000.0F;
		case percipientMoveJump: return 20000.0F;
		case percipientMoveSwim: return 20000.0F;
		case percipientMoveFly: return 50000.0F;

		case percipientExistsDistance100000: return 100000.0F;
		case percipientExistsDistance10000: return 10000.0F;
		case percipientExistsDistance5000: return 5000.0F;
		case percipientExistsDistance2000: return 2000.0F;
		case percipientExistsDistance1000: return 1000.0F;
		case percipientExistsDistance100: return 100.0F;
		case percipientSmellDistance30000: return 30000.0F;
		case percipientSmellDistance250000: return 250000.0F;
			
		default:
			return 5000.0F;
		}
		
	}

	public float getEffectAngle() {
		switch (this) {
		
		case candidatesMoveWalk:
		case candidatesMoveRun:
		case candidatesMoveSneak:
		case candidatesMoveJump:
		case candidatesMoveSwim:
		case candidatesMoveFly:
			return 45.0F;
			
		case candidatesTouchByHand: 
		case candidatesTouchByFoot:
			return 45.0F;

		case candidatesInventoryGet:
		case candidatesInventorySet:
		case candidatesInventoryTake:
		case candidatesInventoryDrop:
		case candidatesInventorySwitch:
			return 360.0F;
			
		case candidatesHandleItemUse2:
		case candidatesHandleItemUseLeft:
		case candidatesHandleItemUseRight:
		case candidatesHandleItemAddRtoL:
		case candidatesHandleItemAddLtoR:
		case candidatesHandleItemPull:
		case candidatesHandleItemPush:
			return 360.0F;

		case candidatesWeaponLeftStab:
		case candidatesWeaponLeftStroke:
		case candidatesWeaponLeftBackhand:
		case candidatesWeaponRightStab:
		case candidatesWeaponRightStroke:
		case candidatesWeaponRightBackhand:
		case candidatesWeaponClub:
			return 45.0F;

		case candidatesPunchLeftFistStraight:
		case candidatesPunchLeftFistSideways:
		case candidatesPunchLeftFistUpward:
		case candidatesPunchRightFistStraight:
		case candidatesPunchRightFistSideways:
		case candidatesPunchRightFistUpward:
			return 45.0F;
				
		case candidatesSayNormal:
		case candidatesSayScream:
		case candidatesSayWhisper:
			return 360.0F;
		
		case percipientExistsDistance100000: 
		case percipientExistsDistance10000: 
		case percipientExistsDistance5000:
		case percipientExistsDistance2000: 
		case percipientExistsDistance1000: 
		case percipientExistsDistance100: 
			return 0.0F;
			
		default:
			return 0.0F;
		}
	}
	
	public List<String> getEventParamNameList() {
		
		EventTypeGeneral etg = EventTypeGeneral.getGeneralEventType(this);
		// TODO mapping EventTypeGeneral <-> ActionMode
		switch (etg) {
		
			case sleep: 
			case drink: 
			case eat: 
			case piss: 
			case shit: return BodilyFunction.getEventParamNameList(etg);
			case moveWalk: 
			case moveRun: 
			case moveSneak: 
			case moveJump: 
			case moveSwim: 
			case moveFly: return Move.getEventParamNameList(etg);
			case examineByLook: 
			case examineBySmell: 
			case examineByTaste: 
			case examineByTouch: return Examine.getEventParamNameList(etg);
			case inventoryTake: 
			case inventoryDrop:
			case inventorySwitch: 
			case inventorySet: 
			case inventoryGet: return Equip.getEventParamNameList(etg);
			case touchByHand: 
			case touchByFoot: 
			case handleItemUse2: 
			case handleItemUseLeft: 
			case handleItemUseRight: 
			case handleItemAddRtoL: 
			case handleItemAddLtoR: 
			case handleItemPull: 
			case handleItemPush: return Handle.getEventParamNameList(etg);
			case weaponLeftStab: 
			case weaponLeftStroke: 
			case weaponLeftBackhand: 
			case weaponRightStab: 
			case weaponRightStroke: 
			case weaponRightBackhand: 
			case weaponClub: 
			case punchLeftFistStraight: 
			case punchLeftFistSideways: 
			case punchLeftFistUpward: 
			case punchRightFistStraight: 
			case punchRightFistSideways: 
			case punchRightFistUpward: return Attack.getEventParamNameList(etg);
			case listenToStatement: 
			case listenToQuestion: 
			case listenToInstruction: 
			case understand: return Hear.getEventParamNameList(etg);
			case askNormal: 
			case askScream: 
			case askWhisper: return Ask.getEventParamNameList(etg);
			case answerNormal: 
			case answerScream: 
			case answerWhisper: return Answer.getEventParamNameList(etg);
			case sayNormal: 
			case sayScream: 
			case sayWhisper: return Say.getEventParamNameList(etg);
		
		}

		return new ArrayList<String>();
	}
	
	public List<String> getEventNumericParamNameList() {
		
		EventTypeGeneral etg = EventTypeGeneral.getGeneralEventType(this);
		// TODO mapping EventTypeGeneral <-> ActionMode
		switch (etg) {
		
			case sleep: 
			case drink: 
			case eat: 
			case piss: 
			case shit: return BodilyFunction.getEventParamNumericValueNameList(etg);
			case moveWalk: 
			case moveRun: 
			case moveSneak: 
			case moveJump: 
			case moveSwim: 
			case moveFly: return Move.getEventParamNameList(etg);
			case examineByLook: 
			case examineBySmell: 
			case examineByTaste: 
			case examineByTouch: return Examine.getEventParamNumericValueNameList(etg);
			case inventoryTake: 
			case inventoryDrop:
			case inventorySwitch: 
			case inventorySet: 
			case inventoryGet: return Equip.getEventParamNameList(etg);
			case touchByHand: 
			case touchByFoot: 
			case handleItemUse2: 
			case handleItemUseLeft: 
			case handleItemUseRight: 
			case handleItemAddRtoL: 
			case handleItemAddLtoR: 
			case handleItemPull: 
			case handleItemPush: return Handle.getEventParamNumericValueNameList(etg);
			case weaponLeftStab: 
			case weaponLeftStroke: 
			case weaponLeftBackhand: 
			case weaponRightStab: 
			case weaponRightStroke: 
			case weaponRightBackhand: 
			case weaponClub: 
			case punchLeftFistStraight: 
			case punchLeftFistSideways: 
			case punchLeftFistUpward: 
			case punchRightFistStraight: 
			case punchRightFistSideways: 
			case punchRightFistUpward: return Attack.getEventParamNumericValueNameList(etg);
			case listenToStatement: 
			case listenToQuestion: 
			case listenToInstruction: 
			case understand: return Hear.getEventParamNameList(etg);
			case askNormal: 
			case askScream: 
			case askWhisper: return Ask.getEventParamNameList(etg);
			case answerNormal: 
			case answerScream: 
			case answerWhisper: return Answer.getEventParamNameList(etg);
			case sayNormal: 
			case sayScream: 
			case sayWhisper: return Say.getEventParamNameList(etg);
		
		}

		return new ArrayList<String>();
	}

}
