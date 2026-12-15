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
import org.socialworld.attributes.properties.Material;

/**
 * The materials known at the start (concept appearance and features 7b.6, build plan M11 N3), from
 * material_knowledge.csv and back from the rows of swcat_materialknowledge, without the database.
 */
class MaterialKnowledgeCatalogTest {

	@Test
	void theFileOfTheProject_hasEveryone_andTheVillageSmith() {
		MaterialKnowledgeCatalog catalog = MaterialKnowledgeCatalog.fromFile();

		assertThat(catalog.getProblems()).isEmpty();
		assertThat(catalog.everyone()).containsExactly(Material.water, Material.soil, Material.stone, Material.wood,
				Material.plant, Material.skin, Material.hair);
		assertThat(catalog.get(31)).containsExactly(Material.iron, Material.steel, Material.bronze, Material.coal);
		assertThat(catalog.characterNumbers()).contains(31).doesNotContain(0);
	}

	@Test
	void aCharacterWithoutALine_knowsNothingBeyondEveryone() {
		assertThat(MaterialKnowledgeCatalog.fromFile().get(3)).isEmpty();
	}

	@Test
	void anUnknownMaterial_twice_andABadKey_areNamed() {
		MaterialKnowledgeCatalog catalog = MaterialKnowledgeCatalog.parse(Arrays.asList("5;wood,marble", "5;wood,wood",
				"x;iron", "0;iron", "5;iron", "5;wood"));

		assertThat(catalog.getProblems()).containsExactly(
				"line 1 (5;wood,marble): material 'marble' unknown or twice",
				"line 2 (5;wood,wood): material 'wood' unknown or twice",
				"line 3 (x;iron): x is neither * nor a character number of at least 1",
				"line 4 (0;iron): 0 is neither * nor a character number of at least 1",
				"line 6 (5;wood): 5 twice");
		assertThat(catalog.get(5)).containsExactly(Material.iron);
	}

	@Test
	void fileRowsCatalog_givesTheSameMaterials() {
		MaterialKnowledgeCatalog file = MaterialKnowledgeCatalog.fromFile();
		MaterialKnowledgeCatalog rows = MaterialKnowledgeCatalog.fromRows(file.toRows());

		assertThat(rows.getProblems()).isEmpty();
		assertThat(rows.everyone()).isEqualTo(file.everyone());
		assertThat(rows.characterNumbers()).containsExactlyInAnyOrderElementsOf(file.characterNumbers());
		for (int number : file.characterNumbers()) assertThat(rows.get(number)).as("" + number).isEqualTo(file.get(number));
	}
}
