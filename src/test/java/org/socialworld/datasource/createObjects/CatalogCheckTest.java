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
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMass;

/**
 * The check before "Kataloge in DB" (catalogs in the DB, K5, build plan C4, 2026-12-09), without the database.
 */
class CatalogCheckTest {

	@Test
	void theFilesOfTheProject_mayBeWritten() {
		assertThat(CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(), BodyBuildCatalog.fromFile(),
				StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile())).isEmpty();
	}

	@Test
	void aBodyBuildWithoutItsHumanLine_inMassOrComposition_isNamed() {
		List<TableCatMass.Row> withoutGaunt = new ArrayList<>();
		for (TableCatMass.Row row : MassCatalog.fromFile().toRows()) {
			if (!row.className.equals("Human.gaunt")) withoutGaunt.add(row);
		}
		List<String> problems = CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromRows(withoutGaunt),
				BodyBuildCatalog.fromFile(), StartEquipmentCatalog.fromFile(), CompositionCatalog.parse(Collections.emptyList()));
		assertThat(problems).contains("mass.csv: no line Human.gaunt for the body build of characters.csv",
				"composition.csv: no line Human.gaunt for the body build of characters.csv",
				"composition.csv: no line Human.average for the body build of characters.csv");
		assertThat(problems).doesNotContain("mass.csv: no line Human.average for the body build of characters.csv");
	}

	@Test
	void theFilesOfTheProject_withTheCatalogsOfTheInterpretation_mayBeWritten() {
		assertThat(CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(), BodyBuildCatalog.fromFile(),
				StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile(), InterpretationCatalog.fromFile(),
				EventSensesCatalog.fromFile(), MaterialKnowledgeCatalog.fromFile())).isEmpty();
	}

	@Test
	void aCharacterOfTheMaterialKnowledge_thatIsNotInCharacters_isNamed() {
		List<String> problems = CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(),
				BodyBuildCatalog.fromFile(), StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile(),
				InterpretationCatalog.fromFile(), EventSensesCatalog.fromFile(),
				MaterialKnowledgeCatalog.parse(java.util.Arrays.asList("*;water", "31;iron", "999;wood")));
		assertThat(problems).containsExactly("material_knowledge.csv: no character 999 in characters.csv");
	}

	@Test
	void theFilesOfTheProject_withDietAndPredation_mayBeWritten() {
		assertThat(CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(), BodyBuildCatalog.fromFile(),
				StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile(), InterpretationCatalog.fromFile(),
				EventSensesCatalog.fromFile(), MaterialKnowledgeCatalog.fromFile(), DietCatalog.fromFile(),
				PredationCatalog.fromFile())).isEmpty();
	}

	@Test
	void theFilesOfTheProject_withFoodGrowth_mayBeWritten_andItsProblemsAreNamed() {
		assertThat(CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(), BodyBuildCatalog.fromFile(),
				StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile(), InterpretationCatalog.fromFile(),
				EventSensesCatalog.fromFile(), MaterialKnowledgeCatalog.fromFile(), DietCatalog.fromFile(),
				PredationCatalog.fromFile(), FoodGrowthCatalog.fromFile())).isEmpty();
		List<String> problems = CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(),
				BodyBuildCatalog.fromFile(), StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile(),
				InterpretationCatalog.fromFile(), EventSensesCatalog.fromFile(), MaterialKnowledgeCatalog.fromFile(),
				DietCatalog.fromFile(), PredationCatalog.fromFile(), FoodGrowthCatalog.parse(java.util.Arrays.asList("Boot;1;10")));
		assertThat(problems).containsExactly("food_growth.csv: line 1 (Boot;1;10): Boot is not eatable");
	}

	@Test
	void theFilesOfTheProject_withFoodSmell_mayBeWritten_andAKindWithoutReachIsNamed() {
		assertThat(withFoodSmell(FoodSmellCatalog.fromFile())).isEmpty();
		List<String> withoutBread = java.util.Arrays.stream(org.socialworld.objects.properties.FoodKind.values())
				.map(Enum::name).filter(kind -> !kind.equals("bread")).map(kind -> kind + ";30000").toList();
		assertThat(withFoodSmell(FoodSmellCatalog.parse(withoutBread))).containsExactly("food_smell.csv: no line bread");
	}

	private static List<String> withFoodSmell(FoodSmellCatalog foodSmell) {
		return CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(), BodyBuildCatalog.fromFile(),
				StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile(), InterpretationCatalog.fromFile(),
				EventSensesCatalog.fromFile(), MaterialKnowledgeCatalog.fromFile(), DietCatalog.fromFile(),
				PredationCatalog.fromFile(), FoodGrowthCatalog.fromFile(), foodSmell);
	}

	@Test
	void aHunterThatDoesNotEatItsPrey_isNamed() {
		List<String> problems = CatalogCheck.problems(AppearanceCatalog.fromFile(), MassCatalog.fromFile(),
				BodyBuildCatalog.fromFile(), StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile(),
				InterpretationCatalog.fromFile(), EventSensesCatalog.fromFile(), MaterialKnowledgeCatalog.fromFile(),
				DietCatalog.fromFile(), PredationCatalog.parse(java.util.Arrays.asList("Ostrich;Chicken;10", "Mammal;Chicken;5")));
		assertThat(problems).containsExactly("predation.csv: line 2 (Mammal;Chicken;5): hunter Mammal is a whole animal class",
				"predation.csv: Ostrich;Chicken: the diet of Ostrich has none of [meat]");
	}

	@Test
	void theProblemsOfAFile_areNamedWithTheFile() {
		List<String> problems = CatalogCheck.problems(AppearanceCatalog.parse(Collections.emptyList()), MassCatalog.fromFile(),
				BodyBuildCatalog.fromFile(), StartEquipmentCatalog.fromFile(), CompositionCatalog.fromFile());
		assertThat(problems).isNotEmpty().allMatch(problem -> problem.startsWith("appearance.csv: no line for the material "));
	}
}
