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
package org.socialworld.datasource.tablesSimulation.knowledge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.MaterialImages;

/**
 * The rows of swknldg_materialimage from the images of a being (build plan M11 N6). Without the database.
 */
class MaterialImageRowsTest {

	@Test
	void theImagesOfABeing_giveOneRowPerCount_withTheEncountersUnderTheCriterionMaterial() {
		MaterialImages images = new MaterialImages();
		Map<KnowledgeFact_Criterion, Integer> features = new EnumMap<>(KnowledgeFact_Criterion.class);
		features.put(KnowledgeFact_Criterion.colour, Colour.palegoldenrod.getIndex());
		images.learn(Material.straw, features, 10, 20);

		List<TableKnldgMaterialImage.Row> rows = TableKnldgMaterialImage.rowsOf(66, images);

		assertThat(rows).hasSize(2);
		assertThat(rows.get(0).objectID).isEqualTo(66);
		assertThat(rows.get(0).material).isEqualTo(Material.straw.getIndex());
		assertThat(rows.get(0).criterion).isEqualTo(KnowledgeFact_Criterion.material.getIndex());
		assertThat(rows.get(0).value).isEqualTo(Material.straw.getIndex());
		assertThat(rows.get(0).count).isEqualTo(10.0);
		assertThat(rows.get(1).criterion).isEqualTo(KnowledgeFact_Criterion.colour.getIndex());
		assertThat(rows.get(1).value).isEqualTo(Colour.palegoldenrod.getIndex());
	}

	@Test
	void aRow_isWrittenWithADecimalPoint() {
		TableKnldgMaterialImage.Row row = new TableKnldgMaterialImage.Row(66, 2, 0, 412, 2.4);
		assertThat(TableKnldgMaterialImage.valuesOf(row)).isEqualTo("(66, 2, 0, 412, 2.4)");
		assertThat(TableKnldgMaterialImage.COLUMNS).isEqualTo("object_id, material, criterion, value, count");
	}

	@Test
	void noImages_giveNoRows() {
		assertThat(TableKnldgMaterialImage.rowsOf(66, new MaterialImages())).isEmpty();
	}
}
