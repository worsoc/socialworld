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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Principle 2 of the catalogs in the DB (build plan C6, 2026-12-09): the simulation reads no catalog file. A search
 * in the main sources: a catalog file is read only through fromFile() of one of the catalogs (CatalogLines reads the lines for the catalogs of M11 N3), and that is called
 * only in tools.dct and in the catalogs themselves (StartEquipmentCatalog reads composition.csv along); the names
 * of the catalog files stand only there as well.
 */
class CatalogFileReadersTest {

	private static final Path MAIN = Paths.get("src/main/java");
	private static final String CATALOGS = "(AppearanceCatalog|MassCatalog|BodyBuildCatalog|StartEquipmentCatalog|CompositionCatalog|SurfaceCatalog|PaletteCatalog|InterpretationCatalog|EventSensesCatalog|MaterialKnowledgeCatalog|CatalogLines)";
	private static final Pattern CALL = Pattern.compile(CATALOGS + "\\s*\\.\\s*fromFile\\s*\\(");
	private static final Pattern CATALOG_FILE = Pattern.compile(".*/datasource/createObjects/" + CATALOGS + "\\.java");

	@Test
	void fromFileOfACatalog_isCalledOnlyByTheDctAndTheCatalogs() throws IOException {
		List<String> callers;
		try (Stream<Path> files = Files.walk(MAIN)) {
			callers = files.filter(file -> file.toString().endsWith(".java"))
					.filter(file -> CALL.matcher(read(file)).find())
					.map(file -> file.toString().replace('\\', '/'))
					.collect(Collectors.toList());
		}
		assertThat(callers).as("the DCT calls it").anyMatch(file -> file.contains("/tools/dct/"));
		assertThat(callers).allMatch(file -> file.contains("/tools/dct/") || CATALOG_FILE.matcher(file).matches(),
				"in tools.dct or a catalog");
	}

	@Test
	void theCatalogFiles_areNamedOnlyByTheDctAndTheCatalogs() throws IOException {
		Pattern fileName = Pattern.compile("tools/dct/(appearance|mass|characters|equipment|composition|surface|palette|interpretation|event_senses|material_knowledge)\\.csv\"");
		List<String> namers;
		try (Stream<Path> files = Files.walk(MAIN)) {
			namers = files.filter(file -> file.toString().endsWith(".java"))
					.filter(file -> fileName.matcher(read(file)).find())
					.map(file -> file.toString().replace('\\', '/'))
					.collect(Collectors.toList());
		}
		assertThat(namers).as("the catalogs name their files").isNotEmpty();
		assertThat(namers).allMatch(file -> file.contains("/tools/dct/") || CATALOG_FILE.matcher(file).matches(),
				"in tools.dct or a catalog");
	}

	private static String read(Path file) {
		try {
			return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new IllegalStateException(file.toString(), e);
		}
	}
}
