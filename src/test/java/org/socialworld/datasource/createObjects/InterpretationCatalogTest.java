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

/**
 * The tuned numbers of the interpretation (concept appearance and features 7b.4, build plan M11 N3, F1), from
 * interpretation.csv and back from the rows of swcat_interpretation, without the database.
 */
class InterpretationCatalogTest {

	@Test
	void theFileOfTheProject_hasTheStartValuesOfF1_andTheTradeEncounters() {
		InterpretationCatalog catalog = InterpretationCatalog.fromFile();

		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.get(InterpretationCatalog.EXPERIENCE_DAMPING)).isEqualTo(2.0);
		assertThat(catalog.get(InterpretationCatalog.THRESHOLD)).isEqualTo(0.25);
		assertThat(catalog.get(InterpretationCatalog.NEIGHBOUR_WEIGHT)).isEqualTo(0.5);
		assertThat(catalog.get(InterpretationCatalog.COLOUR_DISTANCE)).isEqualTo(60.0);
		assertThat(catalog.get(InterpretationCatalog.IMAGE_CAP)).isEqualTo(20.0);
		assertThat(catalog.get(InterpretationCatalog.TRADE_ENCOUNTERS)).isEqualTo(10.0);
	}

	@Test
	void aComma_anUnknownName_aValueOutOfRange_andAMissingName_areNamed() {
		InterpretationCatalog catalog = InterpretationCatalog.parse(Arrays.asList("threshold;0,25", "speed;3",
				"neighbourWeight;1.5", "imageCap;2.5", "experienceDamping;2", "colourDistance;60"));

		assertThat(catalog.getProblems()).containsExactly(
				"line 1 (threshold;0,25): a decimal point, not a comma",
				"line 2 (speed;3): unknown name speed",
				"line 3 (neighbourWeight;1.5): neighbourWeight 1.5 must be 0 .. 1",
				"line 4 (imageCap;2.5): imageCap 2.5 must be a whole number of at least 1",
				"threshold is missing", "neighbourWeight is missing", "imageCap is missing", "tradeEncounters is missing");
		assertThat(catalog.get(InterpretationCatalog.THRESHOLD)).isNaN();
		assertThat(catalog.get(InterpretationCatalog.EXPERIENCE_DAMPING)).isEqualTo(2.0);
	}

	@Test
	void fileRowsCatalog_givesTheSameValues() {
		InterpretationCatalog file = InterpretationCatalog.fromFile();
		InterpretationCatalog rows = InterpretationCatalog.fromRows(file.toRows());

		assertThat(rows.getProblems()).isEmpty();
		for (String name : InterpretationCatalog.NAMES) assertThat(rows.get(name)).as(name).isEqualTo(file.get(name));
	}
}
