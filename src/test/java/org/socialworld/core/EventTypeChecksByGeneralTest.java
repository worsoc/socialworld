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

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Steps 2 and 3 of the action numbering concept (2026-12-16): the checks of EventType go by the general event
 * type and the view instead of number ranges, and the event types are numbered anew. Every check must answer
 * for every event type exactly as the old range check answered for the old number of that event type. The old
 * numbers and the old range checks are kept here as the reference; and the new numbering follows its rule.
 */
public class EventTypeChecksByGeneralTest {

	// the numbers of the general event types before 2026-12-16
	private static final String OLD_GENERAL_NUMBERS = "sleep=1 drink=2 eat=3 piss=4 shit=5 moveWalk=8 moveRun=9 moveSneak=10 "
			+ "moveJump=11 moveSwim=12 moveFly=13 examineByLook=16 examineBySmell=17 examineByTaste=18 examineByTouch=19 "
			+ "touchByHand=24 touchByFoot=25 inventoryTake=32 inventoryDrop=33 inventorySwitch=34 inventorySet=35 "
			+ "inventoryGet=36 handleItemUse2=40 handleItemUseLeft=41 handleItemUseRight=42 handleItemAddRtoL=43 "
			+ "handleItemAddLtoR=44 handleItemPull=45 handleItemPush=46 weaponLeftStab=48 weaponLeftStroke=49 "
			+ "weaponLeftBackhand=50 weaponRightStab=51 weaponRightStroke=52 weaponRightBackhand=53 weaponClub=54 "
			+ "punchLeftFistStraight=56 punchLeftFistSideways=57 punchLeftFistUpward=58 punchRightFistStraight=59 "
			+ "punchRightFistSideways=60 punchRightFistUpward=61 listenToStatement=64 listenToQuestion=65 "
			+ "listenToInstruction=66 understand=67 askNormal=72 askScream=73 askWhisper=74 answerNormal=75 "
			+ "answerScream=76 answerWhisper=77 sayNormal=80 sayScream=81 sayWhisper=82";

	// the old numbers of the event types without a general type
	private static final String OLD_OTHER_NUMBERS = "nothing=0 percipientExistsDistance100000=506 "
			+ "percipientExistsDistance10000=507 percipientExistsDistance5000=508 percipientExistsDistance2000=509 "
			+ "percipientExistsDistance1000=510 percipientExistsDistance100=511 positionStep=512 activeMoveStop=513 "
			+ "followCarrier=514 eatUp=515 placeOnGround=516";

	private static Map<String, Integer> numbers(String list) {
		Map<String, Integer> map = new HashMap<>();
		for (String pair : list.split(" ")) {
			String[] parts = pair.split("=");
			map.put(parts[0], Integer.parseInt(parts[1]));
		}
		return map;
	}

	private static final Map<String, Integer> OLD_GENERAL = numbers(OLD_GENERAL_NUMBERS);
	private static final Map<String, Integer> OLD_OTHER = numbers(OLD_OTHER_NUMBERS);

	/** @return the event types that had an old number: all but those added later (the smell events, 2026-12-28) */
	private static List<EventType> typesWithOldNumber() {
		return Arrays.stream(EventType.values()).filter(type -> !type.isSmellEvent()).toList();
	}

	/** @return the number the event type had before 2026-12-16 */
	private static int oldIndex(EventType type) {
		Integer other = OLD_OTHER.get(type.name());
		if (other != null) return other;
		int base;
		String name = type.name();
		if (name.startsWith("self")) base = 0;
		else if (name.startsWith("target")) base = 128;
		else if (name.startsWith("candidates")) base = 256;
		else base = 384;
		return base + OLD_GENERAL.get(EventTypeGeneral.getGeneralEventType(type).name());
	}

	// the old range checks, copied from EventType before step 2

	private static boolean oldSelfMove(int i) {
		return i >= 8 && i <= 13;
	}

	private static boolean oldCandidatesMove(int i) {
		return i >= 264 && i <= 269;
	}

	private static boolean oldCandidatesWeapon(int i) {
		return i >= 304 && i <= 310;
	}

	private static boolean oldCandidatesBlow(int i) {
		return oldCandidatesWeapon(i) || (i >= 312 && i <= 317);
	}

	private static boolean oldChangingPosition(int i) {
		if (i == 1) return true;
		if (i >= 8 && i <= 13) return true;
		if (i >= 160 && i <= 164) return true;
		if (i >= 168 && i <= 174) return true;
		if (i >= 264 && i <= 269) return true;
		if (i >= 304 && i <= 310) return true;
		if (i >= 312 && i <= 317) return true;
		return false;
	}

	private static boolean oldEffectiveCheck(int i) {
		if (i == 173 || i == 174) return true;
		if (i == 152 || i == 153) return true;
		if (i >= 200 && i <= 205) return true;
		if (i <= 128) return false;
		if (i >= 385 && i <= 511) return false;
		if (i >= 129 && i <= 256) return false;
		if (i >= 257 && i <= 263) return false;
		if (i >= 272 & i <= 279) return false;
		if (i >= 448 & i <= 455) return false;
		if (i >= 464 & i <= 471) return false;
		return true;
	}

	@Test
	void isSelfMove_asTheOldRange() {
		for (EventType type : typesWithOldNumber()) {
			assertThat(type.isSelfMove()).as(type.name()).isEqualTo(oldSelfMove(oldIndex(type)));
		}
	}

	@Test
	void isCandidatesMove_asTheOldRange() {
		for (EventType type : typesWithOldNumber()) {
			assertThat(type.isCandidatesMove()).as(type.name()).isEqualTo(oldCandidatesMove(oldIndex(type)));
		}
	}

	@Test
	void isCandidatesWeapon_asTheOldRange() {
		for (EventType type : typesWithOldNumber()) {
			assertThat(type.isCandidatesWeapon()).as(type.name()).isEqualTo(oldCandidatesWeapon(oldIndex(type)));
		}
	}

	@Test
	void isCandidatesBlow_asTheOldRange() {
		for (EventType type : typesWithOldNumber()) {
			assertThat(type.isCandidatesBlow()).as(type.name()).isEqualTo(oldCandidatesBlow(oldIndex(type)));
		}
	}

	@Test
	void isRelevantForChangingPosition_asTheOldRanges() {
		for (EventType type : typesWithOldNumber()) {
			assertThat(type.isRelevantForChangingPosition()).as(type.name())
					.isEqualTo(oldChangingPosition(oldIndex(type)));
		}
	}

	@Test
	void isRelevantForEffectiveCheck_asTheOldRanges() {
		for (EventType type : typesWithOldNumber()) {
			assertThat(type.isRelevantForEffectiveCheck()).as(type.name())
					.isEqualTo(oldEffectiveCheck(oldIndex(type)));
		}
	}

	@Test
	void theOldNumbers_areComplete() {
		assertThat(OLD_GENERAL).hasSize(EventTypeGeneral.values().length - 1);
		assertThat(typesWithOldNumber()).extracting(EventTypeChecksByGeneralTest::oldIndex).doesNotHaveDuplicates();
	}

	@Test
	void index_isTheBaseOfTheViewPlusOneNumberPerGeneralType() {
		// index - base of the view is the same in every view of a general type, 1..127, and differs between them
		Map<EventTypeGeneral, Integer> offsetOfGeneral = new HashMap<>();
		Map<Integer, EventTypeGeneral> generalOfOffset = new HashMap<>();
		for (EventType type : EventType.values()) {
			if (type == EventType.nothing || type.isTechnical() || type.isLetMeBePerceivedEvent()) continue;
			int base = type.isEventToCauserItself() ? 0 : type.isEventToTarget() ? 128 : type.isEventToCandidates() ? 256 : 384;
			int offset = type.getIndex() - base;
			EventTypeGeneral general = EventTypeGeneral.getGeneralEventType(type);
			assertThat(offset).as(type.name()).isBetween(1, 127);
			assertThat(offsetOfGeneral.computeIfAbsent(general, g -> offset)).as(type.name()).isEqualTo(offset);
			assertThat(generalOfOffset.computeIfAbsent(offset, o -> general)).as(type.name()).isEqualTo(general);
		}
		assertThat(offsetOfGeneral).hasSize(EventTypeGeneral.values().length - 1);
		// the self views in the order of the new action types: move first, bodily functions after say
		assertThat(EventType.selfMoveWalk.getIndex()).isEqualTo(1);
		assertThat(EventType.selfSayWhisper.getIndex()).isEqualTo(76);
		assertThat(EventType.selfSleep.getIndex()).isEqualTo(79);
		assertThat(EventType.percipientAnswerWhisper.getIndex()).isEqualTo(455);
	}

	@Test
	void existsAndTechnical_haveTheirOwnBlocks() {
		assertThat(EventType.percipientExistsDistance100000.getIndex()).isEqualTo(512);
		assertThat(EventType.percipientExistsDistance100.getIndex()).isEqualTo(517);
		assertThat(EventType.percipientExistsDistance100.isLetMeBePerceivedEvent()).isTrue();
		assertThat(EventType.percipientExistsDistance100.isEventToPercipient()).isTrue();
		assertThat(EventType.percipientExistsDistance100.isTechnical()).isFalse();
		assertThat(EventType.percipientExistsDistance100.isSmellEvent()).isFalse();
		assertThat(EventType.percipientSmellDistance30000.getIndex()).isEqualTo(518);
		assertThat(EventType.percipientSmellDistance250000.getIndex()).isEqualTo(519);
		assertThat(EventType.percipientSmellDistance30000.isSmellEvent()).isTrue();
		assertThat(EventType.percipientSmellDistance250000.isSmellEvent()).isTrue();
		assertThat(EventType.percipientSmellDistance30000.isLetMeBePerceivedEvent()).isTrue();
		assertThat(EventType.MAX_EVENT_TYPE).isEqualTo(528);
		assertThat(EventType.positionStep.getIndex()).isEqualTo(EventType.TECHNICAL_FIRST);
		assertThat(EventType.positionStep.isTechnical()).isTrue();
		assertThat(EventType.positionStep.isLetMeBePerceivedEvent()).isFalse();
		assertThat(EventType.positionStep.isEventToPercipient()).isFalse();
		assertThat(EventType.TECHNICAL_FIRST).isEqualTo(528);
		assertThat(EventType.TECHNICAL_END).isEqualTo(544);
	}

	@Test
	void everyEventTypeOfTheFourViews_hasAGeneralType() {
		// the checks rely on it; the percipientExists… events come from perception, not from an action
		for (EventType type : EventType.values()) {
			if (type == EventType.nothing || type.isTechnical() || type.isLetMeBePerceivedEvent()) continue;
			assertThat(EventTypeGeneral.getGeneralEventType(type)).as(type.name()).isNotEqualTo(EventTypeGeneral.nothing);
		}
	}

	@Test
	void theChecks_findSomethingAtAll() {
		// guards the comparison against an empty answer on both sides
		assertThat(EventType.selfMoveRun.isSelfMove()).isTrue();
		assertThat(EventType.candidatesMoveFly.isCandidatesMove()).isTrue();
		assertThat(EventType.candidatesWeaponClub.isCandidatesWeapon()).isTrue();
		assertThat(EventType.candidatesPunchRightFistUpward.isCandidatesBlow()).isTrue();
		assertThat(EventType.targetInventoryGet.isRelevantForChangingPosition()).isTrue();
		assertThat(EventType.targetAskWhisper.isRelevantForEffectiveCheck()).isTrue();
		assertThat(EventType.candidatesSayNormal.isRelevantForEffectiveCheck()).isTrue();
	}
}
