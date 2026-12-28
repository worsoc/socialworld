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
package org.socialworld.datasource.createObjects;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Sense;
import org.socialworld.core.EventType;
import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The senses of the events (concept appearance and features 7b.5, build plan M11 N3), from event_senses.csv and back
 * from the rows of swcat_eventsenses, without the database.
 */
class EventSensesCatalogTest {

	@Test
	void theFileOfTheProject_givesTheSensesOfTheConcept() {
		EventSensesCatalog catalog = EventSensesCatalog.fromFile();

		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.get(EventType.percipientExistsDistance5000)).containsExactly("sight");
		assertThat(catalog.get(EventType.percipientExistsDistance100)).containsExactly("sight", "hearing", "smell");
		assertThat(catalog.get(EventType.percipientSmellDistance30000)).containsExactly("smell");
		assertThat(catalog.get(EventType.percipientSmellDistance250000)).containsExactly("smell");
		assertThat(catalog.get(EventType.percipientExamineByTouch)).containsExactly("touch");
		assertThat(catalog.get(EventType.percipientAnswerWhisper)).containsExactly("hearing");
		assertThat(catalog.get(EventType.percipientEat)).containsExactly("sight", "smell");
	}

	@Test
	void anEventWithoutALine_hasNoSense() {
		EventSensesCatalog catalog = EventSensesCatalog.fromFile();

		assertThat(catalog.get(EventType.percipientExamineByTaste)).isEmpty();
		assertThat(catalog.get(EventType.percipientSleep)).isEmpty();
	}

	@Test
	void anUnknownEvent_anUnknownSense_andTwice_areNamed() {
		EventSensesCatalog catalog = EventSensesCatalog.parse(Arrays.asList("percipientFly;sight", "percipientEat;taste",
				"percipientDrink;sight,sight", "percipientEat;smell", "percipientEat;sight"));

		assertThat(catalog.getProblems()).containsExactly(
				"line 1 (percipientFly;sight): unknown event type percipientFly",
				"line 2 (percipientEat;taste): sense 'taste' unknown or twice",
				"line 3 (percipientDrink;sight,sight): sense 'sight' unknown or twice",
				"line 5 (percipientEat;sight): percipientEat twice");
		assertThat(catalog.get(EventType.percipientEat)).containsExactly("smell");
	}

	@Test
	void theSensesOfAnEvent_giveTheFeaturesItShows() {
		EventSensesCatalog catalog = EventSensesCatalog.fromFile();

		assertThat(catalog.senses(EventType.percipientExistsDistance5000)).containsExactly(Sense.sight);
		assertThat(catalog.features(EventType.percipientExistsDistance5000)).containsExactly(KnowledgeFact_Criterion.colour,
				KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness);
		assertThat(catalog.features(EventType.percipientExistsDistance100)).contains(KnowledgeFact_Criterion.sound,
				KnowledgeFact_Criterion.smell).doesNotContain(KnowledgeFact_Criterion.hardness);
		assertThat(catalog.features(EventType.percipientExamineByTouch)).containsExactly(KnowledgeFact_Criterion.wetness,
				KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature);
		assertThat(catalog.senses(EventType.percipientExamineByTaste)).isEmpty();
		assertThat(catalog.features(EventType.percipientExamineByTaste)).isEmpty();
	}

	@Test
	void fileRowsCatalog_givesTheSameSenses() {
		EventSensesCatalog file = EventSensesCatalog.fromFile();
		EventSensesCatalog rows = EventSensesCatalog.fromRows(file.toRows());

		assertThat(rows.getProblems()).isEmpty();
		assertThat(rows.eventTypes()).containsExactlyInAnyOrderElementsOf(file.eventTypes());
		for (EventType type : file.eventTypes()) assertThat(rows.get(type)).as(type.name()).isEqualTo(file.get(type));
	}
}
