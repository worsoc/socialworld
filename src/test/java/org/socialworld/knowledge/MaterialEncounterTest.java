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
package org.socialworld.knowledge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.attributes.properties.Brightness;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Hardness;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialAppearance;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.attributes.properties.Smell;
import org.socialworld.attributes.properties.Smoothness;
import org.socialworld.attributes.properties.Sound;
import org.socialworld.attributes.properties.Temperature;
import org.socialworld.attributes.properties.Wetness;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;
import org.socialworld.objects.Item;
import org.socialworld.objects.StateItem;
import org.socialworld.objects.WriteAccessToItem;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.objects.concrete.StateComposition;
import org.socialworld.objects.concrete.tools.Knife;

/**
 * The features of an encounter with a material (build plan M11 N6): from the true appearance of the catalog and the
 * main material of a thing. Partly without the database; the tests with a state skip without it.
 */
class MaterialEncounterTest {

	private static final IAccessToken CORE = new IAccessToken() {
		public boolean isValid() { return true; }
		public SimulationCluster getSimulationCluster() { return SimulationCluster.core; }
	};

	private static <T extends Item> T withMaterials(T item, Object... materialsAndShares) {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		WriteAccessToItem wa = new WriteAccessToItem(item, new StateItem());
		MaterialSet set = new MaterialSet();
		for (int i = 0; i < materialsAndShares.length; i += 2)
			set.add((Material) materialsAndShares[i], (Integer) materialsAndShares[i + 1]);
		new HiddenSimulationObject(wa, new GrantedAccessToProperty[] {GrantedAccessToProperty.all})
				.setSomething(StateComposition.class.getName(), StateComposition.METHODNAME_SET_MATERIAL_SET, set);
		return item;
	}

	@Test
	void theTrueAppearance_givesColourBrightnessAndTheFeatures_withoutNothing() {
		MaterialAppearance linen = new MaterialAppearance(Colour.linen, Gloss.matte, Wetness.dry, Smoothness.smooth,
				Hardness.soft, Temperature.nothing, Sound.rustling, Smell.nothing);
		Map<KnowledgeFact_Criterion, Integer> features = MaterialEncounter.featuresOf(linen);

		assertThat(features).containsEntry(KnowledgeFact_Criterion.colour, Colour.linen.getIndex())
				.containsEntry(KnowledgeFact_Criterion.brightness, Brightness.bright.getIndex())
				.containsEntry(KnowledgeFact_Criterion.gloss, Gloss.matte.getIndex())
				.containsEntry(KnowledgeFact_Criterion.wetness, Wetness.dry.getIndex())
				.containsEntry(KnowledgeFact_Criterion.smoothness, Smoothness.smooth.getIndex())
				.containsEntry(KnowledgeFact_Criterion.hardness, Hardness.soft.getIndex())
				.containsEntry(KnowledgeFact_Criterion.sound, Sound.rustling.getIndex())
				.doesNotContainKeys(KnowledgeFact_Criterion.temperature, KnowledgeFact_Criterion.smell);
		assertThat(features).hasSize(7);
	}

	@Test
	void aDarkColour_isDark_andWithoutColourThereIsNoBrightness_andNoAppearanceGivesNothing() {
		MaterialAppearance navy = new MaterialAppearance(Colour.navy, Gloss.nothing, Wetness.nothing, Smoothness.nothing,
				Hardness.nothing, Temperature.nothing, Sound.nothing, Smell.nothing);
		assertThat(MaterialEncounter.featuresOf(navy)).containsOnlyKeys(KnowledgeFact_Criterion.colour, KnowledgeFact_Criterion.brightness)
				.containsEntry(KnowledgeFact_Criterion.brightness, Brightness.dark.getIndex());

		MaterialAppearance colourless = new MaterialAppearance(Colour.nothing, Gloss.glossy, Wetness.nothing, Smoothness.nothing,
				Hardness.nothing, Temperature.nothing, Sound.nothing, Smell.nothing);
		assertThat(MaterialEncounter.featuresOf(colourless)).containsOnlyKeys(KnowledgeFact_Criterion.gloss);
		assertThat(MaterialEncounter.featuresOf((MaterialAppearance) null)).isEmpty();
	}

	@Test
	void theMainMaterialOfAThing_isTheLargestShare_andNothingWithoutComposition() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		assertThat(MaterialEncounter.mainMaterialOf(withMaterials(new Knife(), Material.steel, 70, Material.wood, 30), CORE))
				.isEqualTo(Material.steel);
		Knife withoutComposition = new Knife();
		new WriteAccessToItem(withoutComposition, new StateItem());
		assertThat(MaterialEncounter.mainMaterialOf(withoutComposition, CORE)).isEqualTo(Material.nothing);
	}

	@Test
	void aThingWithoutSurfaceAndColours_givesNoFeatures() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		assertThat(MaterialEncounter.featuresOf(withMaterials(new Knife(), Material.steel, 100), CORE)).isEmpty();
	}
}
