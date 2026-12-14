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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindSurfaceSet;

/**
 * The plan of the surface sets (appearance and features concept A7, build plan B2.3, 2026-12-09): five variants per
 * key of surface.csv as material sets from ID 1000 on, behind the sets of the composition, and the coupling
 * key + variant -> set.
 */
class SurfaceSetsTest {

	@Test
	void theSetsOfTheSurfaces_followTheSetsOfTheComposition_andFitIntoTheTable() {
		SurfaceSets plan = SurfaceSets.plan(SurfaceCatalog.fromFile());
		assertThat(SurfaceSets.FIRST_SET_ID).isEqualTo(CompositionSets.MAX_SET_ID).isEqualTo(1000);
		assertThat(plan.kinds).isNotEmpty();
		assertThat(plan.kinds.get(0).setID).isEqualTo(SurfaceSets.FIRST_SET_ID);
		assertThat(plan.fits()).isTrue();
		assertThat(plan.lastSetID).isEqualTo(SurfaceSets.FIRST_SET_ID + plan.kinds.size() - 1);
		// the composition stays below: its plan ends before the surfaces begin
		assertThat(CompositionSets.plan(CompositionCatalog.fromFile()).lastSetID).isLessThan(SurfaceSets.FIRST_SET_ID);
	}

	@Test
	void everyKey_getsFiveVariants_withAValidKey_andEverySetAddsUpTo100() {
		SurfaceCatalog catalog = SurfaceCatalog.fromFile();
		SurfaceSets plan = SurfaceSets.plan(catalog);
		Map<String, Integer> variants = new HashMap<>();
		for (CompositionSets.KindRow kind : plan.kinds) {
			variants.merge(kind.className, 1, Integer::sum);
			assertThat(TableKindSurfaceSet.isValidKey(kind.className)).as(kind.className).isTrue();
		}
		for (String key : catalog.keys()) assertThat(variants.get(key)).as(key).isEqualTo(CompositionVariants.VARIANTS);

		Map<Integer, Integer> sums = new HashMap<>();
		for (CompositionSets.SetRow row : plan.sets) sums.merge(row.setID, row.share, Integer::sum);
		assertThat(sums).hasSize(plan.kinds.size());
		for (Map.Entry<Integer, Integer> sum : sums.entrySet()) assertThat(sum.getValue()).as("set " + sum.getKey()).isEqualTo(100);
	}

	@Test
	void theKeys_areNumberedInTheOrderOfTheFile_andTheIDsAreUnique() {
		SurfaceCatalog catalog = SurfaceCatalog.parse(Arrays.asList(
				"Human;skin:85+-5,hair:15+-5",
				"Hat/straw;straw:100"));
		SurfaceSets plan = SurfaceSets.plan(catalog);
		assertThat(plan.kinds).hasSize(10);
		assertThat(plan.kinds.get(0).className).isEqualTo("Human");
		assertThat(plan.kinds.get(4).variant).isEqualTo(4);
		assertThat(plan.kinds.get(5).className).isEqualTo("Hat/straw");
		assertThat(plan.kinds.get(5).setID).isEqualTo(1005);
		assertThat(plan.lastSetID).isEqualTo(1009);
		Set<Integer> ids = new HashSet<>();
		for (CompositionSets.KindRow kind : plan.kinds) assertThat(ids.add(kind.setID)).isTrue();
	}

	@Test
	void onlyLettersDigitsUnderscoreAndSlash_goIntoTheTable() {
		assertThat(TableKindSurfaceSet.isValidKey("Hat/straw")).isTrue();
		assertThat(TableKindSurfaceSet.isValidKey("Human")).isTrue();
		assertThat(TableKindSurfaceSet.isValidKey("Hat'; DROP TABLE x")).isFalse();
		assertThat(TableKindSurfaceSet.isValidKey(null)).isFalse();
	}
}
