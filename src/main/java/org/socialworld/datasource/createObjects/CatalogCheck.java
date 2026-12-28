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

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.socialworld.attributes.BodyBuild;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatBodyBuild;
import org.socialworld.objects.properties.FoodKind;

/**
 * The check before the DCT writes the catalogs into the DB (catalogs in the DB, K5, build plan C4, 2026-12-09): all
 * or nothing. Without a database, so it is tested.
 * <ul>
 * <li>every catalog read from its file has no problems (appearance.csv, mass.csv, characters.csv, equipment.csv, and
 * composition.csv, against which the equipment is checked)</li>
 * <li>joint: every body build in characters.csv has its key Human.&lt;build&gt; in mass.csv and in composition.csv</li>
 * <li>with the catalogs of the interpretation (build plan M11 N3, 2026-12-15): interpretation.csv, event_senses.csv and
 * material_knowledge.csv have no problems, and every number in material_knowledge.csv is a character of
 * characters.csv</li>
 * </ul>
 */
public final class CatalogCheck {

	private CatalogCheck() {
	}

	/** @return what speaks against writing, each with the file it is about; empty if the catalogs may be written */
	public static List<String> problems(AppearanceCatalog appearance, MassCatalog mass, BodyBuildCatalog bodyBuild,
			StartEquipmentCatalog equipment, CompositionCatalog composition) {
		List<String> problems = new ArrayList<>();
		add(problems, "appearance.csv", appearance.getProblems());
		add(problems, "mass.csv", mass.getProblems());
		add(problems, "characters.csv", bodyBuild.getProblems());
		add(problems, "equipment.csv", equipment.getProblems());
		add(problems, "composition.csv", composition.getProblems());

		Set<String> builds = new LinkedHashSet<>();
		for (TableCatBodyBuild.Row row : bodyBuild.toRows()) builds.add(row.build);
		for (String name : builds) {
			String key = CompositionCatalog.humanKey(BodyBuild.fromName(name));
			if (mass.get(key) == null) problems.add("mass.csv: no line " + key + " for the body build of characters.csv");
			if (composition.get(key).isEmpty()) {
				problems.add("composition.csv: no line " + key + " for the body build of characters.csv");
			}
		}
		return problems;
	}

	/**
	 * The check of all catalogs that "Kataloge in DB" writes (build plan M11 N3): the five above and the three of the
	 * interpretation.
	 *
	 * @return what speaks against writing, each with the file it is about; empty if the catalogs may be written
	 */
	public static List<String> problems(AppearanceCatalog appearance, MassCatalog mass, BodyBuildCatalog bodyBuild,
			StartEquipmentCatalog equipment, CompositionCatalog composition, InterpretationCatalog interpretation,
			EventSensesCatalog eventSenses, MaterialKnowledgeCatalog materialKnowledge) {
		List<String> problems = problems(appearance, mass, bodyBuild, equipment, composition);
		add(problems, "interpretation.csv", interpretation.getProblems());
		add(problems, "event_senses.csv", eventSenses.getProblems());
		add(problems, "material_knowledge.csv", materialKnowledge.getProblems());

		Set<Integer> characters = new LinkedHashSet<>();
		for (TableCatBodyBuild.Row row : bodyBuild.toRows()) characters.add(row.characterNo);
		for (int number : materialKnowledge.characterNumbers()) {
			if (!characters.contains(number)) problems.add("material_knowledge.csv: no character " + number + " in characters.csv");
		}
		return problems;
	}

	/**
	 * The check of all catalogs that "Kataloge in DB" writes, with the diets (animal plan E2, 2026-12-21).
	 *
	 * @return what speaks against writing, each with the file it is about; empty if the catalogs may be written
	 */
	public static List<String> problems(AppearanceCatalog appearance, MassCatalog mass, BodyBuildCatalog bodyBuild,
			StartEquipmentCatalog equipment, CompositionCatalog composition, InterpretationCatalog interpretation,
			EventSensesCatalog eventSenses, MaterialKnowledgeCatalog materialKnowledge, DietCatalog diet) {
		List<String> problems = problems(appearance, mass, bodyBuild, equipment, composition, interpretation, eventSenses,
				materialKnowledge);
		add(problems, "diet.csv", diet.getProblems());
		if (diet.get(DietCatalog.HUMAN) == null) problems.add("diet.csv: no line " + DietCatalog.HUMAN);
		return problems;
	}

	/**
	 * The check of all catalogs that "Kataloge in DB" writes, with who hunts whom (animal plan E2.2, 2026-12-22): a
	 * hunter must eat its prey.
	 *
	 * @return what speaks against writing, each with the file it is about; empty if the catalogs may be written
	 */
	public static List<String> problems(AppearanceCatalog appearance, MassCatalog mass, BodyBuildCatalog bodyBuild,
			StartEquipmentCatalog equipment, CompositionCatalog composition, InterpretationCatalog interpretation,
			EventSensesCatalog eventSenses, MaterialKnowledgeCatalog materialKnowledge, DietCatalog diet,
			PredationCatalog predation) {
		List<String> problems = problems(appearance, mass, bodyBuild, equipment, composition, interpretation, eventSenses,
				materialKnowledge, diet);
		add(problems, "predation.csv", predation.getProblems());
		add(problems, "predation.csv", predation.dietProblems(diet));
		return problems;
	}

	/**
	 * The check of all catalogs that "Kataloge in DB" writes, with what grows in the run (animal plan E3.3b,
	 * 2026-12-23).
	 *
	 * @return what speaks against writing, each with the file it is about; empty if the catalogs may be written
	 */
	public static List<String> problems(AppearanceCatalog appearance, MassCatalog mass, BodyBuildCatalog bodyBuild,
			StartEquipmentCatalog equipment, CompositionCatalog composition, InterpretationCatalog interpretation,
			EventSensesCatalog eventSenses, MaterialKnowledgeCatalog materialKnowledge, DietCatalog diet,
			PredationCatalog predation, FoodGrowthCatalog foodGrowth) {
		List<String> problems = problems(appearance, mass, bodyBuild, equipment, composition, interpretation, eventSenses,
				materialKnowledge, diet, predation);
		add(problems, "food_growth.csv", foodGrowth.getProblems());
		return problems;
	}

	/**
	 * The check of all catalogs that "Kataloge in DB" writes, with how far food smells (concept food for the animals
	 * T-6b, 2026-12-28): every kind of food has a reach.
	 *
	 * @return what speaks against writing, each with the file it is about; empty if the catalogs may be written
	 */
	public static List<String> problems(AppearanceCatalog appearance, MassCatalog mass, BodyBuildCatalog bodyBuild,
			StartEquipmentCatalog equipment, CompositionCatalog composition, InterpretationCatalog interpretation,
			EventSensesCatalog eventSenses, MaterialKnowledgeCatalog materialKnowledge, DietCatalog diet,
			PredationCatalog predation, FoodGrowthCatalog foodGrowth, FoodSmellCatalog foodSmell) {
		List<String> problems = problems(appearance, mass, bodyBuild, equipment, composition, interpretation, eventSenses,
				materialKnowledge, diet, predation, foodGrowth);
		add(problems, "food_smell.csv", foodSmell.getProblems());
		for (FoodKind kind : foodSmell.kindsWithoutReach()) problems.add("food_smell.csv: no line " + kind);
		return problems;
	}

	private static void add(List<String> problems, String file, List<String> found) {
		for (String problem : found) problems.add(file + ": " + problem);
	}
}
