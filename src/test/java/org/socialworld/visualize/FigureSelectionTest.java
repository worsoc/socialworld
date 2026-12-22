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
package org.socialworld.visualize;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The figure the inventory window follows (animal plan B4e, Q3). */
public class FigureSelectionTest {

	private final FigureSelection selection = new FigureSelection();

	@Test
	void atTheStart_noFigureIsSelected() {
		assertThat(selection.getObjectID()).isEqualTo(VisualModel.NO_OBJECT);
		assertThat(selection.isAnimal()).isFalse();
	}

	@Test
	void theLastSelection_wins_humanOrAnimal() {
		selection.selectHuman(37);
		assertThat(selection.getObjectID()).isEqualTo(37);
		assertThat(selection.figure()).isEqualTo("Mensch");

		selection.selectAnimal(10017);
		assertThat(selection.getObjectID()).isEqualTo(10017);
		assertThat(selection.isAnimal()).isTrue();
		assertThat(selection.figure()).isEqualTo("Tier");

		selection.selectHuman(5);
		assertThat(selection.getObjectID()).isEqualTo(5);
		assertThat(selection.isAnimal()).isFalse();
	}
}
