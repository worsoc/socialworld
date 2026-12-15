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
package org.socialworld.attributes.properties;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.socialworld.knowledge.KnowledgeFact_Criterion;

/**
 * The senses and the features of the appearance each sense shows (concept appearance and features 7b.5, build plan
 * M11 N4, 2026-12-15). Which feature a sense shows lies in the world and is the same for every being; which senses an
 * event addresses comes from swcat_eventsenses (EventSensesCatalog). The features are named by their criteria of the
 * knowledge.
 */
public enum Sense {

	sight(KnowledgeFact_Criterion.colour, KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness),
	touch(KnowledgeFact_Criterion.wetness, KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness,
			KnowledgeFact_Criterion.temperature),
	hearing(KnowledgeFact_Criterion.sound),
	smell(KnowledgeFact_Criterion.smell);

	private final List<KnowledgeFact_Criterion> features;

	Sense(KnowledgeFact_Criterion... features) {
		this.features = Collections.unmodifiableList(Arrays.asList(features));
	}

	/** @return the features this sense shows, as criteria of the knowledge */
	public List<KnowledgeFact_Criterion> getFeatures() {
		return features;
	}

	/** @return the sense of the name (as in event_senses.csv), null if there is none */
	public static Sense fromName(String name) {
		for (Sense sense : values()) {
			if (sense.name().equals(name)) return sense;
		}
		return null;
	}

	/** @return the features all the senses show together, in the order of the senses; empty for no sense */
	public static EnumSet<KnowledgeFact_Criterion> featuresOf(Collection<Sense> senses) {
		EnumSet<KnowledgeFact_Criterion> features = EnumSet.noneOf(KnowledgeFact_Criterion.class);
		for (Sense sense : senses) features.addAll(sense.features);
		return features;
	}
}
