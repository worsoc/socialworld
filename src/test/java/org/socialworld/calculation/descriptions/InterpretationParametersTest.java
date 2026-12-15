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
package org.socialworld.calculation.descriptions;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.createObjects.InterpretationCatalog;
import org.socialworld.knowledge.MaterialInterpretation;

/**
 * The tuned numbers a rule of perception with an interpretation takes (build plan M11 N9): from
 * swcat_interpretation, here from interpretation.csv. Without the database.
 */
class InterpretationParametersTest {

	@Test
	void theParameters_areTheValuesOfTheCatalog() {
		MaterialInterpretation.Parameters parameters = EventPerceptionDescription.parametersOf(InterpretationCatalog.fromFile());

		assertThat(parameters).isNotNull();
		assertThat(parameters.experienceDamping).isEqualTo(2.0);
		assertThat(parameters.threshold).isEqualTo(0.25);
		assertThat(parameters.neighbourWeight).isEqualTo(0.5);
		assertThat(parameters.colourDistance).isEqualTo(60.0);
	}
}
