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
 * @author Mathias Sikos
 *
 */
public enum EventType {

	nothing(0),
	
//////////////////////////////////////////////////////////////////////
//EventToCauser	(event with influence to causer itself)
//////////////////////////////////////////////////////////////////////

	selfSleep(1), selfDrink(2), selfEat(3), selfPiss(4), selfShit(5), 	
	
	selfMoveWalk(8), selfMoveRun(9), selfMoveSneak(10), selfMoveJump(11), selfMoveSwim(12), selfMoveFly(13),
	
	selfExamineByLook(16), selfExamineBySmell(17), selfExamineByTaste(18), selfExamineByTouch(19),
	
	selfTouchByHand(24), selfTouchByFoot(25),
	
	selfInventoryTake(32), selfInventoryDrop(33), selfInventorySwitch(34), selfInventorySet(35), selfInventoryGet(36),
	
	selfHandleItemUse2(40), selfHandleItemUseLeft(41), selfHandleItemUseRight(42), selfHandleItemAddRtoL(43), selfHandleItemAddLtoR(44), selfHandleItemPull(45), selfHandleItemPush(46),
	
	selfWeaponLeftStab(48), selfWeaponLeftStroke(49), selfWeaponLeftBackhand(50), selfWeaponRightStab(51), selfWeaponRightStroke(52), selfWeaponRightBackhand(53), selfWeaponClub(54),

	selfPunchLeftFistStraight(56), selfPunchLeftFistSideways(57), selfPunchLeftFistUpward(58), selfPunchRightFistStraight(59), selfPunchRightFistSideways(60), selfPunchRightFistUpward(61),
	
	selfListenToStatement(64), selfListenToQuestion(65), selfListenToInstruction(66), selfUnderstand(67), 
	
	selfAskNormal(72), selfAskScream(73), selfAskWhisper(74), selfAnswerNormal(75), selfAnswerScream(76), selfAnswerWhisper(77), 
	
	selfSayNormal(80), selfSayScream(81), selfSayWhisper(82),

//////////////////////////////////////////////////////////////////////
//EventToTargets	(event with influence to explicit involved objects (targets, items ...)
//////////////////////////////////////////////////////////////////////
	
	/*targetSleep(129),*/ targetDrink(130), targetEat(131), /*targetPiss(132), targetShit(133), */	
	
	/*targetMoveWalk(136), targetMoveRun(137), targetMoveSneak(138), targetMoveJump(139), targetMoveSwim(140), targetMoveFly(141), */
	
	targetExamineByLook(144), targetExamineBySmell(145), targetExamineByTaste(146), targetExamineByTouch(147),
	
	targetTouchByHand(152), targetTouchByFoot(153),
	
	targetInventoryTake(160), targetInventoryDrop(161), targetInventorySwitch(162), targetInventorySet(163), targetInventoryGet(164),
	
	targetHandleItemUse2(168), targetHandleItemUseLeft(169), targetHandleItemUseRight(170), targetHandleItemAddRtoL(171), targetHandleItemAddLtoR(172), targetHandleItemPull(173),targetHandleItemPush(174),
	
	targetWeaponLeftStab(176), targetWeaponLeftStroke(177), targetWeaponLeftBackhand(178), targetWeaponRightStab(179), targetWeaponRightStroke(180), targetWeaponRightBackhand(181), targetWeaponClub(182),

	targetPunchLeftFistStraight(184),  targetPunchLeftFistSideways(185), targetPunchLeftFistUpward(186), targetPunchRightFistStraight(187),  targetPunchRightFistSideways(188), targetPunchRightFistUpward(189),

	/*targetListenToStatement(192), targetListenToQuestion(193), targetListenToInstruction(194), targetUnderstand(195),*/
	
	targetAskNormal(200), targetAskScream(201), targetAskWhisper(202), targetAnswerNormal(203), targetAnswerScream(204), targetAnswerWhisper(205),
	
	/*targetSayNormal(208), targetSayScream(209), targetSayWhisper(210),*/

//////////////////////////
//EventToCandidates	
//////////////////////////

	candidatesSleep(257), candidatesDrink(258), candidatesEat(259), candidatesPiss(260), candidatesShit(261), 	
	
	candidatesMoveWalk(264), candidatesMoveRun(265), candidatesMoveSneak(266), candidatesMoveJump(267), candidatesMoveSwim(268), candidatesMoveFly(269),
	
	candidatesExamineByLook(272), candidatesExamineBySmell(273), candidatesExamineByTaste(274), candidatesExamineByTouch(275),
	
	candidatesTouchByHand(280), candidatesTouchByFoot(281),
	
	candidatesInventoryTake(288), candidatesInventoryDrop(289), candidatesInventorySwitch(290), candidatesInventorySet(291), candidatesInventoryGet(292),
	
	candidatesHandleItemUse2(296), candidatesHandleItemUseLeft(297), candidatesHandleItemUseRight(298), candidatesHandleItemAddRtoL(299), candidatesHandleItemAddLtoR(300), candidatesHandleItemPull(301),candidatesHandleItemPush(302),
	
	candidatesWeaponLeftStab(304), candidatesWeaponLeftStroke(305), candidatesWeaponLeftBackhand(306), candidatesWeaponRightStab(307), candidatesWeaponRightStroke(308), candidatesWeaponRightBackhand(309), candidatesWeaponClub(310),
	
	candidatesPunchLeftFistStraight(312),  candidatesPunchLeftFistSideways(313), candidatesPunchLeftFistUpward(314), candidatesPunchRightFistStraight(315),  candidatesPunchRightFistSideways(316), candidatesPunchRightFistUpward(317),
	
/*	candidatesListenToStatement(320), candidatesListenToQuestion(321), candidatesListenToInstruction(322), candidatesUnderstand(323),*/

/*	candidatesAskNormal(328), candidatesAskScream(329), candidatesAskWhisper(330), candidatesAnswerNormal(331), candidatesAnswerScream(332), candidatesAnswerWhisper(333),*/
	
	candidatesSayNormal(336), candidatesSayScream(337), candidatesSayWhisper(338),

//////////////////////////
//EventToPercipient	
//////////////////////////

	   percipientSleep(385, EventPriority.AMBIENT), 
	    percipientDrink(386, EventPriority.DYNAMIC), 
	    percipientEat(387, EventPriority.DYNAMIC), 
	    percipientPiss(388, EventPriority.AMBIENT), 
	    percipientShit(389, EventPriority.AMBIENT),     

	    percipientMoveWalk(392, EventPriority.AMBIENT), // Zu AMBIENT verschoben für maximale Entlastung
	    percipientMoveRun(393, EventPriority.DYNAMIC), 
	    percipientMoveSneak(394, EventPriority.DYNAMIC), 
	    percipientMoveJump(395, EventPriority.DYNAMIC), 
	    percipientMoveSwim(396, EventPriority.DYNAMIC), 
	    percipientMoveFly(397, EventPriority.DYNAMIC),

	    percipientExamineByLook(400, EventPriority.DYNAMIC), 
	    percipientExamineBySmell(401, EventPriority.DYNAMIC), 
	    percipientExamineByTaste(402, EventPriority.DYNAMIC), 
	    percipientExamineByTouch(403, EventPriority.DYNAMIC),

	    percipientTouchByHand(408, EventPriority.DYNAMIC), 
	    percipientTouchByFoot(409, EventPriority.DYNAMIC),

	    percipientInventoryTake(416, EventPriority.DYNAMIC), 
	    percipientInventoryDrop(417, EventPriority.DYNAMIC), 
	    percipientInventorySwitch(418, EventPriority.DYNAMIC), 
	    percipientInventorySet(419, EventPriority.DYNAMIC), 
	    percipientInventoryGet(420, EventPriority.DYNAMIC),

	    percipientHandleItemUse2(424, EventPriority.DYNAMIC), 
	    percipientHandleItemUseLeft(425, EventPriority.DYNAMIC), 
	    percipientHandleItemUseRight(426, EventPriority.DYNAMIC), 
	    percipientHandleItemAddRtoL(427, EventPriority.DYNAMIC), 
	    percipientHandleItemAddLtoR(428, EventPriority.DYNAMIC), 
	    percipientHandleItemPull(429, EventPriority.DYNAMIC),
	    percipientHandleItemPush(430, EventPriority.DYNAMIC),

	    percipientWeaponLeftStab(432, EventPriority.CRITICAL), 
	    percipientWeaponLeftStroke(433, EventPriority.CRITICAL), 
	    percipientWeaponLeftBackhand(434, EventPriority.CRITICAL), 
	    percipientWeaponRightStab(435, EventPriority.CRITICAL), 
	    percipientWeaponRightStroke(436, EventPriority.CRITICAL), 
	    percipientWeaponRightBackhand(437, EventPriority.CRITICAL), 
	    percipientWeaponClub(438, EventPriority.CRITICAL),

	    percipientPunchLeftFistStraight(440, EventPriority.CRITICAL),  
	    percipientPunchLeftFistSideways(441, EventPriority.CRITICAL), 
	    percipientPunchLeftFistUpward(442, EventPriority.CRITICAL), 
	    percipientPunchRightFistStraight(443, EventPriority.CRITICAL),  
	    percipientPunchRightFistSideways(444, EventPriority.CRITICAL), 
	    percipientPunchRightFistUpward(445, EventPriority.CRITICAL),

	    percipientAskNormal(456, EventPriority.DYNAMIC), 
	    percipientAskScream(457, EventPriority.CRITICAL), 
	    percipientAskWhisper(458, EventPriority.DYNAMIC), 
	    percipientAnswerNormal(459, EventPriority.DYNAMIC), 
	    percipientAnswerScream(460, EventPriority.CRITICAL), 
	    percipientAnswerWhisper(461, EventPriority.DYNAMIC),
	    
	    percipientExistsDistance100000(506, EventPriority.AMBIENT),
	    percipientExistsDistance10000(507, EventPriority.AMBIENT),
	    percipientExistsDistance5000(508, EventPriority.AMBIENT),
	    percipientExistsDistance2000(509, EventPriority.AMBIENT),
	    percipientExistsDistance1000(510, EventPriority.AMBIENT),
	    percipientExistsDistance100(511, EventPriority.AMBIENT),

//////////////////////////////////////////////////////////////////////
//technical events (movement concept 2026-11-19, own block 512..527 since 2026-11-20): outside all
//categories and outside MAX_EVENT_TYPE (no event influence, reaction or perception, so no entry in the
//pools), never through the EventMaster, only for the PositionCalculator (bypass)
//////////////////////////////////////////////////////////////////////

	positionStep(512),
	activeMoveStop(513),
	// a carried object takes the position of its carrier plus the offset (connection carried, 2026-11-23)
	followCarrier(514),
	// a meal is over: what is in the mouth is eaten up (inventory concept V6, 2026-11-23)
	eatUp(515),
	// the object is set on the ground: z = the height of the ground, at the start (ground concept H2b, 2026-12-01)
	placeOnGround(516);

	
	
	
	/** end of the event types of the simulation (the four categories); the pools have this size */
	public static final int MAX_EVENT_TYPE =  512;
	/** first index of the technical event types (2026-11-20) */
	public static final int TECHNICAL_FIRST = 512;
	/** end (exclusive) of the technical event types: 16 places, 512..527 */
	public static final int TECHNICAL_END = 528;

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
		
		if (this.index > 384  && this.index < MAX_EVENT_TYPE) {
			return true;
		}
		else {
			return false;
		}
	}

	/**
	 * Technical event types (movement concept 2026-11-19) have no meaning in the simulation:
	 * no event influence, no reaction, no perception. They only drive the PositionCalculator.
	 * They have their own block 512..527 (TECHNICAL_FIRST .. TECHNICAL_END), outside MAX_EVENT_TYPE.
	 */
	public boolean isTechnical() {
		return this.index >= TECHNICAL_FIRST && this.index < TECHNICAL_END;
	}

	/** The own move of the causer: selfMoveWalk(8) ... selfMoveFly(13). */
	/** @return true for the events of the own inventory: take, drop, switch, set, get (inventory concept V4) */
	public boolean isSelfInventory() {
		return this == selfInventoryTake || this == selfInventoryDrop || this == selfInventorySwitch
				|| this == selfInventorySet || this == selfInventoryGet;
	}

	public boolean isSelfMove() {
		return this.index >= 8 && this.index <= 13;
	}

	/** A move seen by the candidates nearby: candidatesMoveWalk(264) ... candidatesMoveFly(269). */
	public boolean isCandidatesMove() {
		return this.index >= 264 && this.index <= 269;
	}

	/** A blow that reaches the candidates in its cone: candidatesWeapon…(304-310), candidatesPunch…(312-317). */
	public boolean isCandidatesBlow() {
		return isCandidatesWeapon() || (this.index >= 312 && this.index <= 317);
	}

	/** A weapon blow that reaches the candidates: candidatesWeaponLeftStab(304) ... candidatesWeaponClub(310). */
	public boolean isCandidatesWeapon() {
		return this.index >= 304 && this.index <= 310;
	}

	public boolean isRelevantForChangingPosition() {
		
		// selfSleep(1): sleeping sets both velocities to 0 (movement concept G4)
		if (this.index == 1) return true;
		
		// selfMoveWalk(8), selfMoveRun(9), selfMoveSneak(10), selfMoveJump(11), selfMoveSwim(12), selfMoveFly(13),
		if (this.index >= 8 && this.index <= 13) return true;
		
		// targetInventoryTake(160), targetInventoryDrop(161), targetInventorySwitch(162), targetInventorySet(163), targetInventoryGet(164),
		if (this.index >= 160 && this.index <= 164) return true;
		
		// targetHandleItemUse2(168), targetHandleItemUseLeft(169), targetHandleItemUseRight(170), targetHandleItemAddRtoL(171), targetHandleItemAddLtoR(172), targetHandleItemPull(173),targetHandleItemPush(174),
		if (this.index >= 168 && this.index <= 174) return true;
		
		// targetWeapon…(176-182) and targetPunch…(184-189) do not push since 2026-11-20 (P3, B4): only the
		// candidates event of a blow pushes, else a target in the cone would be pushed twice

		
		
		// candidatesMoveWalk(264), candidatesMoveRun(265), candidatesMoveSneak(266), candidatesMoveJump(267), candidatesMoveSwim(268), candidatesMoveFly(269),
		if (this.index >= 264 && this.index <= 269) return true;

		// candidatesWeaponLeftStab(304), candidatesWeaponLeftStroke(305), candidatesWeaponLeftBackhand(306), candidatesWeaponRightStab(307), candidatesWeaponRightStroke(308), candidatesWeaponRightBackhand(309), candidatesWeaponClub(310),
		if (this.index >= 304 && this.index <= 310) return true;
		
		// candidatesPunchLeftFistStraight(312),  candidatesPunchLeftFistSideways(313), candidatesPunchLeftFistUpward(314), candidatesPunchRightFistStraight(315),  candidatesPunchRightFistSideways(316), candidatesPunchRightFistUpward(317),
		if (this.index >= 312 && this.index <= 317) return true;
		
				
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
			return 4;
			
		default:
			// all other events, among them the critical ones seen (weapon, punch, screams)
			return 0;
		}
	}
	
	public boolean isRelevantForEffectiveCheck() {
		
		// pull and push with effective check
		if (this.index == 173 || this.index == 174) return true;
		// touch with effective check
		if (this.index == 152 || this.index == 153) return true;
		// talk with effective check
		if (this.index >= 200 && this.index <= 205) return true;
		
		// the following with noeffective check
		// all events to causer itself
		if (this.index <= 128) return false;
		// all events to percipients
		if (this.index >= 385 && this.index <= 511) return false;
		// all events to explicit targets (instead defined above)  (there is no check needed, because there IS!!! an effect (it's an event to target !!!) 
		if (this.index >= 129 && this.index <= 256) return false;
		// there are no candidates for body functions
		if (this.index >= 257 && this.index <= 263) return false;
		// there are no candidates for examine actions
		if (this.index >= 272 & this.index <= 279) return false;
		// there are no percipients for hearing
		if (this.index >= 448 & this.index <= 455) return false;
		// there are no percipients for saying (because every percipient is a candidate)
		if (this.index >= 464 & this.index <= 471) return false;

		// the rest with effective check
		// nearly all events to candidates
		return true;
		
	}
	
	public boolean isLetMeBePerceivedEvent() {
		return this.index >= 506;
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

/*	vormals vor Einführugn der EventPriority im Konstruktor
percipientSleep(385), percipientDrink(386), percipientEat(387), percipientPiss(388), percipientShit(389), 	

percipientMoveWalk(392), percipientMoveRun(393), percipientMoveSneak(394), percipientMoveJump(395), percipientMoveSwim(396), percipientMoveFly(397),

percipientExamineByLook(400), percipientExamineBySmell(401), percipientExamineByTaste(402), percipientExamineByTouch(403),

percipientTouchByHand(408), percipientTouchByFoot(409),

percipientInventoryTake(416), percipientInventoryDrop(417), percipientInventorySwitch(418), percipientInventorySet(419), percipientInventoryGet(420),

percipientHandleItemUse2(424), percipientHandleItemUseLeft(425), percipientHandleItemUseRight(426), percipientHandleItemAddRtoL(427), percipientHandleItemAddLtoR(428), percipientHandleItemPull(429),percipientHandleItemPush(430),

percipientWeaponLeftStab(432), percipientWeaponLeftStroke(433), percipientWeaponLeftBackhand(434), percipientWeaponRightStab(435), percipientWeaponRightStroke(436), percipientWeaponRightBackhand(437), percipientWeaponClub(438),

percipientPunchLeftFistStraight(440),  percipientPunchLeftFistSideways(441), percipientPunchLeftFistUpward(442), percipientPunchRightFistStraight(443),  percipientPunchRightFistSideways(444), percipientPunchRightFistUpward(445),

//percipientListenToStatement(448), percipientListenToQuestion(449), percipientListenToInstruction(450), percipientUnderstand(451),

percipientAskNormal(456), percipientAskScream(457), percipientAskWhisper(458), percipientAnswerNormal(459), percipientAnswerScream(460), percipientAnswerWhisper(461),

//percipientSayNormal(464), percipientSayScream(465), percipientSayWhisper(466), 

percipientExistsDistance100000(506),
percipientExistsDistance10000(507),
percipientExistsDistance5000(508),
percipientExistsDistance2000(509),
percipientExistsDistance1000(510),
percipientExistsDistance100(511);
*/	

