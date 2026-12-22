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
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Material;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;
import org.socialworld.objects.Human;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.WriteAccessToAnimal;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.WriteAccessToSimulationObject;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;

/**
 * The images of the materials (concept appearance and features 7b.1, 7b.7, build plan M11 N5): counting, the cap,
 * the copy, and the way through the write access and the state of a human. Without the database, except the test with the state of a human, which skips without it.
 */
class MaterialImagesTest {

	/** a token of the cluster that reads the images: the knowledge */
	private static final IAccessToken KNOWLEDGE = new IAccessToken() {
		public boolean isValid() { return true; }
		public SimulationCluster getSimulationCluster() { return SimulationCluster.knowledge; }
	};

	private static Map<KnowledgeFact_Criterion, Integer> features(Colour colour, Gloss gloss) {
		Map<KnowledgeFact_Criterion, Integer> features = new EnumMap<>(KnowledgeFact_Criterion.class);
		features.put(KnowledgeFact_Criterion.colour, colour.getIndex());
		features.put(KnowledgeFact_Criterion.gloss, gloss.getIndex());
		return features;
	}

	@Test
	void anEncounter_countsEveryFeatureAtItsValue() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.linen, features(Colour.linen, Gloss.matte), 20);
		images.learn(Material.linen, features(Colour.navy, Gloss.matte), 20);

		assertThat(images.knows(Material.linen)).isTrue();
		assertThat(images.knows(Material.straw)).isFalse();
		assertThat(images.encounters(Material.linen)).isEqualTo(2.0);
		assertThat(images.count(Material.linen, KnowledgeFact_Criterion.colour, Colour.linen.getIndex())).isEqualTo(1.0);
		assertThat(images.count(Material.linen, KnowledgeFact_Criterion.colour, Colour.navy.getIndex())).isEqualTo(1.0);
		assertThat(images.count(Material.linen, KnowledgeFact_Criterion.gloss, Gloss.matte.getIndex())).isEqualTo(2.0);
		assertThat(images.sum(Material.linen, KnowledgeFact_Criterion.colour)).isEqualTo(2.0);
		assertThat(images.materials()).containsExactly(Material.linen);
	}

	@Test
	void nothing_otherCriteria_andTheMaterialNothing_areNotCounted() {
		MaterialImages images = new MaterialImages();
		Map<KnowledgeFact_Criterion, Integer> features = features(Colour.nothing, Gloss.glossy);
		features.put(KnowledgeFact_Criterion.material, Material.iron.getIndex());
		images.learn(Material.iron, features, 20);
		images.learn(Material.nothing, features(Colour.red, Gloss.matte), 20);

		assertThat(images.counts(Material.iron, KnowledgeFact_Criterion.colour)).isEmpty();
		assertThat(images.counts(Material.iron, KnowledgeFact_Criterion.material)).isEmpty();
		assertThat(images.count(Material.iron, KnowledgeFact_Criterion.gloss, Gloss.glossy.getIndex())).isEqualTo(1.0);
		assertThat(images.materials()).containsExactly(Material.iron);
	}

	@Test
	void aboveTheCap_allCountsShrinkByTheirShare() {
		MaterialImages images = new MaterialImages();
		for (int i = 0; i < 3; i++) images.learn(Material.linen, features(Colour.linen, Gloss.matte), 4);
		images.learn(Material.linen, features(Colour.navy, Gloss.matte), 4);
		images.learn(Material.linen, features(Colour.navy, Gloss.matte), 4);

		// 3 linen and 2 navy = 5 > 4: linen 3 * 4/5 = 2.4 after the fifth, navy (1 * 4/4 = 1) + 1 = 2 -> shrunk
		assertThat(images.sum(Material.linen, KnowledgeFact_Criterion.colour)).isCloseTo(4.0, within(1e-9));
		assertThat(images.count(Material.linen, KnowledgeFact_Criterion.colour, Colour.linen.getIndex())).isCloseTo(2.4, within(1e-9));
		assertThat(images.count(Material.linen, KnowledgeFact_Criterion.colour, Colour.navy.getIndex())).isCloseTo(1.6, within(1e-9));
		assertThat(images.sum(Material.linen, KnowledgeFact_Criterion.gloss)).isCloseTo(4.0, within(1e-9));
		assertThat(images.encounters(Material.linen)).isEqualTo(4.0);
	}

	@Test
	void aWeightedEncounter_countsAsManyEncounters_andTheEntriesHoldEncountersAndCounts() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.iron, features(Colour.gray, Gloss.glossy), 10, 20);
		images.learn(Material.iron, features(Colour.black, Gloss.glossy), 1, 20);
		images.learn(Material.iron, features(Colour.black, Gloss.glossy), 0, 20);	// no encounter

		assertThat(images.encounters(Material.iron)).isEqualTo(11.0);
		assertThat(images.count(Material.iron, KnowledgeFact_Criterion.colour, Colour.gray.getIndex())).isEqualTo(10.0);
		assertThat(images.count(Material.iron, KnowledgeFact_Criterion.gloss, Gloss.glossy.getIndex())).isEqualTo(11.0);
		// encounters under the criterion material first, then colour (black before gray by index) and gloss
		assertThat(images.entries()).extracting(e -> e.criterion + " " + e.value + " " + e.count).containsExactly(
				"material " + Material.iron.getIndex() + " 11.0",
				"colour " + Colour.black.getIndex() + " 1.0",
				"colour " + Colour.gray.getIndex() + " 10.0",
				"gloss " + Gloss.glossy.getIndex() + " 11.0");
	}

	@Test
	void theEntries_giveTheSameImagesBack_andWhatCannotBeAnImageIsLeftOut() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.linen, features(Colour.navy, Gloss.matte), 4, 20);
		images.learn(Material.linen, features(Colour.linen, Gloss.matte), 1, 20);
		List<MaterialImages.Entry> entries = new ArrayList<>(images.entries());
		entries.add(new MaterialImages.Entry(Material.nothing, KnowledgeFact_Criterion.colour, 1, 1.0));
		entries.add(new MaterialImages.Entry(Material.iron, KnowledgeFact_Criterion.nutrient, 1, 1.0));
		entries.add(new MaterialImages.Entry(Material.iron, KnowledgeFact_Criterion.colour, 1, 0.0));

		MaterialImages again = MaterialImages.of(entries);

		assertThat(again.entries()).extracting(e -> e.material + " " + e.criterion + " " + e.value + " " + e.count)
				.containsExactlyElementsOf(images.entries().stream()
						.map(e -> e.material + " " + e.criterion + " " + e.value + " " + e.count).collect(Collectors.toList()));
		assertThat(again.knows(Material.iron)).isFalse();
	}

	@Test
	void theCopyForAProperty_holdsTheImages_andStaysAsItWas() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.straw, features(Colour.palegoldenrod, Gloss.matte), 20);

		MaterialImages copy = (MaterialImages) images.copyForProperty(KNOWLEDGE);
		images.learn(Material.straw, features(Colour.palegoldenrod, Gloss.matte), 20);

		assertThat(copy.encounters(Material.straw)).isEqualTo(1.0);
		assertThat(copy.count(Material.straw, KnowledgeFact_Criterion.colour, Colour.palegoldenrod.getIndex())).isEqualTo(1.0);
		assertThat(images.encounters(Material.straw)).isEqualTo(2.0);
	}

	@Test
	void aHuman_learnsOnlyWithTheGrant_andItsStateGivesACopyOfTheImages() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human human = new Human();
		WriteAccessToHumanoid access = new WriteAccessToHumanoid(human, new StateHumanoid());
		HiddenHumanoid withoutGrant = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory});
		HiddenHumanoid withGrant = access.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.materialImages});

		assertThat(withoutGrant.learnMaterial(Material.straw, features(Colour.palegoldenrod, Gloss.matte), 1, 20))
				.isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY);
		assertThat(withGrant.learnMaterial(Material.straw, features(Colour.palegoldenrod, Gloss.matte), 1, 20))
				.isEqualTo(WriteAccessToSimulationObject.WRITE_ACCESS_RETURNS_SUCCESS);

		ValueProperty value = human.getProperty(KNOWLEDGE, PropertyName.simobj_materialImages, "images");
		assertThat(value.getType()).isEqualTo(Type.simObjProp);
		// the value is protected: without a token it gives no object, with the token a copy
		assertThat(value.getObject(Type.simObjProp)).isNotInstanceOf(MaterialImages.class);
		Object images = value.getObject(KNOWLEDGE, Type.simObjProp);
		assertThat(images).isInstanceOf(MaterialImages.class);
		assertThat(((MaterialImages) images).encounters(Material.straw)).isEqualTo(1.0);
		assertThat(WriteAccessToAnimal.class).isAssignableFrom(WriteAccessToHumanoid.class);
	}
}
