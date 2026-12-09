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

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Material;
import org.socialworld.datasource.createObjects.SurfaceAssignment.Choice;
import org.socialworld.datasource.createObjects.SurfaceAssignment.Source;

/**
 * Which surface set a new instance gets (appearance and features concept A7a, A7c, build plan B2.5, 2026-12-09):
 * Human for the humans, class/material before class for the items, objectID % variants, the right piece of a pair
 * like the left one; without a line the composition, without a composition nothing.
 */
class SurfaceAssignmentTest {

	private static final int NO = CompositionAssignment.NO_SET;

	private static Function<String, int[]> template() {
		Map<String, int[]> keys = new HashMap<>();
		keys.put("Human", new int[] {1000, 1001, 1002, 1003, 1004});
		keys.put("Hat/straw", new int[] {1010, 1011});
		keys.put("Hat", new int[] {1020, 1021, 1022});
		keys.put("Boot", new int[] {1030, 1031, 1032, 1033, 1034});
		return keys::get;
	}

	@Test
	void aHuman_takesTheKeyHuman_whateverItsComposition() {
		Choice choice = SurfaceAssignment.choose("Human", true, Material.meat, template(), 7, 140, NO);
		assertThat(choice.source).isSameAs(Source.catalog);
		assertThat(choice.setID).isEqualTo(1002);	// 7 % 5 = 2
	}

	@Test
	void anItem_takesClassAndMaterialBeforeTheClass() {
		Choice straw = SurfaceAssignment.choose("Hat", false, Material.straw, template(), 30001, 105, NO);
		assertThat(straw.setID).isEqualTo(1011);	// 30001 % 2 = 1
		Choice felt = SurfaceAssignment.choose("Hat", false, Material.felt, template(), 30001, 102, NO);
		assertThat(felt.setID).isEqualTo(1021);	// no Hat/felt: Hat, 30001 % 3 = 1
		assertThat(felt.source).isSameAs(Source.catalog);
	}

	@Test
	void withoutALine_theSurfaceIsTheComposition_andWithoutACompositionThereIsNone() {
		Choice apron = SurfaceAssignment.choose("Apron", false, Material.leather, template(), 30005, 180, NO);
		assertThat(apron.setID).isEqualTo(180);
		assertThat(apron.source).isSameAs(Source.composition);
		Choice nothing = SurfaceAssignment.choose("Apron", false, Material.nothing, template(), 30005, NO, NO);
		assertThat(nothing.setID).isEqualTo(NO);
		assertThat(nothing.source).isSameAs(Source.none);
	}

	@Test
	void theRightPieceOfAPair_takesTheSurfaceOfTheLeftOne() {
		Choice left = SurfaceAssignment.choose("Boot", false, Material.leather, template(), 30010, 120, NO);
		assertThat(left.setID).isEqualTo(1030);	// 30010 % 5 = 0
		Choice right = SurfaceAssignment.choose("Boot", false, Material.leather, template(), 30011, 120, left.setID);
		assertThat(right.setID).isEqualTo(1030);
		// a partner set that is no variant of the key does not count
		Choice other = SurfaceAssignment.choose("Boot", false, Material.leather, template(), 30011, 120, 1002);
		assertThat(other.setID).isEqualTo(1031);
	}
}
