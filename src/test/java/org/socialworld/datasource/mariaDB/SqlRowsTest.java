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
package org.socialworld.datasource.mariaDB;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/** The SQL for writing many rows at once (save concept, step 2, 2026-11-29); no database needed. */
class SqlRowsTest {

	@Test
	void literals_numbersWithAPoint_nullAndNaNAsNull_stringsQuotedAndEscaped() {
		assertThat(SqlRows.literal(null)).isEqualTo("NULL");
		assertThat(SqlRows.literal(12)).isEqualTo("12");
		assertThat(SqlRows.literal(12L)).isEqualTo("12");
		assertThat(SqlRows.literal(131.5f)).isEqualTo("131.5");
		assertThat(SqlRows.literal(Float.NaN)).isEqualTo("NULL");
		assertThat(SqlRows.literal(Float.POSITIVE_INFINITY)).isEqualTo("NULL");
		assertThat(SqlRows.literal(true)).isEqualTo("1");
		assertThat(SqlRows.literal("org.socialworld.objects.Human")).isEqualTo("'org.socialworld.objects.Human'");
		assertThat(SqlRows.literal("it's a \\ test")).isEqualTo("'it''s a \\\\ test'");
	}

	@Test
	void aRow_isAValueList() {
		assertThat(SqlRows.row(1, 2.5f, null, "a")).isEqualTo("(1, 2.5, NULL, 'a')");
	}

	@Test
	void manyRows_goIntoBlocks_withTheSuffixOnEveryStatement() {
		List<String> rows = new ArrayList<String>();
		for (int i = 1; i <= 1001; i++) rows.add(SqlRows.row(i, i * 2));
		List<String> statements = SqlRows.insertStatements("sw_item", "id, side", rows, 500,
				SqlRows.onDuplicateKeyUpdate("side"));

		assertThat(statements).hasSize(3);
		assertThat(statements.get(0)).startsWith("INSERT INTO sw_item (id, side) VALUES (1, 2), (2, 4), ")
				.endsWith("(500, 1000) ON DUPLICATE KEY UPDATE side = VALUES(side)");
		assertThat(statements.get(2)).isEqualTo("INSERT INTO sw_item (id, side) VALUES (1001, 2002) ON DUPLICATE KEY UPDATE side = VALUES(side)");
		assertThat(SqlRows.insertStatements("sw_item", "id, side", new ArrayList<String>(), 500, "")).isEmpty();
	}

	@Test
	void onDuplicateKeyUpdate_namesEveryColumn() {
		assertThat(SqlRows.onDuplicateKeyUpdate("type", "mass"))
				.isEqualTo("ON DUPLICATE KEY UPDATE type = VALUES(type), mass = VALUES(mass)");
	}

	@Test
	void deletes_goIntoBlocksOfIDs() {
		List<String> statements = SqlRows.deleteStatements("sw_position", "pos_id", Arrays.asList(4, 7, 9), 2);
		assertThat(statements).containsExactly("DELETE FROM sw_position WHERE pos_id IN (4, 7)",
				"DELETE FROM sw_position WHERE pos_id IN (9)");
		assertThat(SqlRows.deleteStatements("sw_position", "pos_id", new ArrayList<Integer>(), 2)).isEmpty();
	}
}
