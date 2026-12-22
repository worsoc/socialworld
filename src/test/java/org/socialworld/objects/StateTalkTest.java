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
package org.socialworld.objects;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.conversation.Talk;
import org.socialworld.conversation.Talk_SentenceType;

/**
 * Animal plan H2 (2026-12-22): the talks of a being that speaks are in the add-on state StateTalk. It has no table,
 * keeps one talk per partner and the sentence said last.
 */
class StateTalkTest {

	@Test
	void stateTalk_isAnAddOnState_withItsOwnPropertyName() {
		StateTalk stateTalk = new StateTalk(new Human());
		assertThat(stateTalk.getPropertyName()).isEqualTo(PropertyName.stateTalk);
		assertThat(PropertyName.stateTalk_lastSaidSentence.parentState()).isEqualTo(PropertyName.stateTalk);
		assertThat(StateTalk.getObjectNothing().checkIsObjectNothing()).isTrue();
		assertThat(stateTalk.checkIsObjectNothing()).isFalse();
	}

	@Test
	void lastSaidSentence_isKept_andGivenAsACopy() {
		StateTalk stateTalk = new StateTalk(new Human());
		stateTalk.setLastSaidSentence("Hello.");
		assertThat(stateTalk.getLastSaidSentence()).isEqualTo("Hello.");
		assertThat(stateTalk.getProperty(null, PropertyName.stateTalk_lastSaidSentence, "s").getType()).isEqualTo(Type.string);
	}

	@Test
	void aSentenceOfThePartner_goesIntoTheTalkWithThatPartner() {
		Human partnerA = new Human();
		Human partnerB = new Human();
		ArrayList<Talk> talks = new ArrayList<Talk>();
		talks.add(new Talk(partnerA));
		talks.add(new Talk(partnerB));

		StateTalk stateTalk = new StateTalk(new Human());
		stateTalk.setTalks(talks);
		stateTalk.addSentence(partnerB, Talk_SentenceType.partnersQuestion, "Where is the well?");

		assertThat(talks.get(1).getPartner()).isSameAs(partnerB);
		assertThat(stateTalk.findSentence(partnerB, Talk_SentenceType.partnersQuestion)).isEqualTo("Where is the well?");
	}

	@Test
	void aSentenceOfAnUnknownPartner_startsATalkOfItsOwn() {
		Human partnerA = new Human();
		Human partnerB = new Human();
		ArrayList<Talk> talks = new ArrayList<Talk>();
		talks.add(new Talk(partnerA));

		StateTalk stateTalk = new StateTalk(new Human());
		stateTalk.setTalks(talks);
		stateTalk.addSentence(partnerB, Talk_SentenceType.partnersSentence, "Good morning.");

		assertThat(talks).hasSize(2);
		assertThat(talks.get(1).getPartner()).isSameAs(partnerB);
		assertThat(talks.get(0).getSentence(Talk_SentenceType.partnersSentence)).isNull();
		assertThat(stateTalk.findSentence(partnerB, Talk_SentenceType.partnersSentence)).isEqualTo("Good morning.");
	}

	@Test
	void withoutTalks_orWithoutSentence_thereIsNull_noException() {
		StateTalk stateTalk = new StateTalk(new Human());
		assertThat(stateTalk.getLastSaidSentence()).isNull();
		assertThat(stateTalk.findSentence(null, Talk_SentenceType.partnersSentence)).isNull();
		assertThat(stateTalk.findSentence(new Human(), Talk_SentenceType.partnersQuestion)).isNull();
		// an answer without partner and without talks goes nowhere
		stateTalk.addAnswer(null, null);
	}

	@Test
	void aSentenceOfThePartner_isNoQuestion_andAPlannedSentenceGoesIntoItsListOnly() {
		Talk talk = new Talk(new Human());
		talk.addSentence("It rains.", Talk_SentenceType.partnersSentence);
		talk.addSentence("I will go.", Talk_SentenceType.myPlannedSentence);

		assertThat(talk.getSentence(Talk_SentenceType.partnersQuestion)).isNull();
		assertThat(talk.getSentence(Talk_SentenceType.myPlannedAnswer)).isNull();
		assertThat(talk.getSentence(Talk_SentenceType.myPlannedQuestion)).isNull();
		assertThat(talk.getSentence(Talk_SentenceType.partnersSentence)).isEqualTo("It rains.");
		assertThat(talk.getSentence(Talk_SentenceType.myPlannedSentence)).isEqualTo("I will go.");
	}
}
