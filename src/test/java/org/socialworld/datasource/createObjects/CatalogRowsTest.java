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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialAppearance;
import org.socialworld.datasource.createObjects.StartEquipmentCatalog.Entry;
import org.socialworld.datasource.createObjects.StartEquipmentCatalog.Part;
import org.socialworld.datasource.createObjects.StartEquipmentCatalog.Piece;
import org.socialworld.datasource.createObjects.StartEquipmentCatalog.Side;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatAppearance;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatBodyBuild;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMass;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatStartEquipment;

/**
 * The image of the catalogs in the DB (catalogs in the DB, K3, K7, build plan C3, 2026-12-09), without the database:
 * file -> rows -> catalog gives the same catalog as the file, and rows that cannot be read are named.
 */
class CatalogRowsTest {

	@Test
	void appearance_fileRowsCatalog_givesTheSameCatalog() {
		AppearanceCatalog file = AppearanceCatalog.fromFile();
		AppearanceCatalog back = AppearanceCatalog.fromRows(file.toRows());
		assertThat(back.getProblems()).isEmpty();
		assertThat(back.materials()).isEqualTo(file.materials());
		for (Material material : file.materials()) {
			MaterialAppearance a = file.get(material);
			MaterialAppearance b = back.get(material);
			assertThat(Arrays.asList(b.colour, b.gloss, b.wetness, b.smoothness, b.hardness, b.temperature, b.sound, b.smell))
					.as(material.name())
					.containsExactly(a.colour, a.gloss, a.wetness, a.smoothness, a.hardness, a.temperature, a.sound, a.smell);
		}
	}

	@Test
	void mass_fileRowsCatalog_givesTheSameCatalog() {
		MassCatalog file = MassCatalog.fromFile();
		MassCatalog back = MassCatalog.fromRows(file.toRows());
		assertThat(back.getProblems()).isEmpty();
		assertThat(back.classNames()).containsExactlyInAnyOrderElementsOf(file.classNames());
		for (String key : file.classNames()) {
			assertThat(back.get(key).grams).as(key).isEqualTo(file.get(key).grams);
			assertThat(back.get(key).spreadPercent).as(key).isEqualTo(file.get(key).spreadPercent);
		}
	}

	@Test
	void bodyBuild_fileRowsCatalog_givesTheSameCatalog() {
		BodyBuildCatalog file = BodyBuildCatalog.fromFile();
		BodyBuildCatalog back = BodyBuildCatalog.fromRows(file.toRows());
		assertThat(back.getProblems()).isEmpty();
		assertThat(back.size()).isEqualTo(file.size()).isEqualTo(100);
		for (int number = 1; number <= 100; number++) assertThat(back.get(number)).as("character " + number).isSameAs(file.get(number));
	}

	@Test
	void startEquipment_fileRowsCatalog_givesTheSameCatalog_withSimpleNamesInTheRows() {
		StartEquipmentCatalog file = StartEquipmentCatalog.fromFile();
		List<TableCatStartEquipment.Row> rows = file.toRows();
		for (TableCatStartEquipment.Row row : rows) assertThat(row.className).doesNotContain(".");
		StartEquipmentCatalog back = StartEquipmentCatalog.fromRows(rows);
		assertThat(back.getProblems()).isEmpty();
		assertThat(back.size()).isEqualTo(file.size());
		for (int number = 1; number <= 100; number++) {
			Entry a = file.get(number);
			Entry b = back.get(number);
			if (a == null) {
				assertThat(b).as("character " + number).isNull();
				continue;
			}
			assertThat(texts(b.clothes)).as("character " + number).isEqualTo(texts(a.clothes));
			assertThat(b.items).as("character " + number).isEqualTo(a.items);
			assertThat(b.contents).as("character " + number).isEqualTo(a.contents);
		}
	}

	private static List<String> texts(List<Piece> pieces) {
		List<String> texts = new ArrayList<>();
		for (Piece piece : pieces) texts.add(piece.className + " " + piece.side + " " + piece.material);
		return texts;
	}

	@Test
	void theNumbersOfPartAndSide_areFixed() {
		assertThat(Side.none.getIndex()).isZero();
		assertThat(Side.left.getIndex()).isEqualTo(1);
		assertThat(Side.right.getIndex()).isEqualTo(2);
		assertThat(Part.clothes.getIndex()).isEqualTo(1);
		assertThat(Part.item.getIndex()).isEqualTo(2);
		assertThat(Part.content.getIndex()).isEqualTo(3);
		assertThat(Side.getName(2)).isSameAs(Side.right);
		assertThat(Side.getName(7)).isNull();
		assertThat(Part.getName(0)).isNull();
	}

	@Test
	void emptyRows_andRowsThatCannotBeRead_areNamed() {
		assertThat(AppearanceCatalog.fromRows(Collections.emptyList()).getProblems()).containsExactly("swcat_appearance is empty");
		assertThat(MassCatalog.fromRows(Collections.emptyList()).getProblems()).containsExactly("swcat_mass is empty");
		assertThat(BodyBuildCatalog.fromRows(Collections.emptyList()).getProblems()).containsExactly("swcat_bodybuild is empty");
		assertThat(StartEquipmentCatalog.fromRows(Collections.emptyList()).getProblems()).containsExactly("swcat_startequipment is empty");

		AppearanceCatalog appearance = AppearanceCatalog.fromRows(Arrays.asList(new TableCatAppearance.Row(999, 1, 0, 0, 0, 0, 0, 0, 0)));
		assertThat(appearance.getProblems().get(0)).contains("unknown material 999");
		assertThat(MassCatalog.fromRows(Arrays.asList(new TableCatMass.Row("Hat", 0, 10))).getProblems().get(0)).contains("out of range");
		assertThat(BodyBuildCatalog.fromRows(Arrays.asList(new TableCatBodyBuild.Row(1, "giant"))).getProblems().get(0)).contains("character 1");
		StartEquipmentCatalog equipment = StartEquipmentCatalog.fromRows(Arrays.asList(
				new TableCatStartEquipment.Row(1, 1, 1, "Unicorn", 0, 0),
				new TableCatStartEquipment.Row(1, 2, 9, "Hat", 0, 0),
				new TableCatStartEquipment.Row(1, 3, 1, "Boot", 5, 0),
				new TableCatStartEquipment.Row(1, 4, 1, "Hat", 0, 777),
				new TableCatStartEquipment.Row(1, 5, 1, "Hat", 0, 0)));
		assertThat(equipment.getProblems()).hasSize(4);
		assertThat(equipment.getProblems().get(0)).contains("unknown item class Unicorn");
		assertThat(equipment.getProblems().get(1)).contains("unknown part 9");
		assertThat(equipment.getProblems().get(2)).contains("unknown side 5");
		assertThat(equipment.getProblems().get(3)).contains("unknown material 777");
		assertThat(equipment.get(1).clothes).hasSize(1);
	}
}
