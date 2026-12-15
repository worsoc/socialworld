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

import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.properties.Brightness;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Hardness;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.Smell;
import org.socialworld.attributes.properties.Sound;

/**
 * The comparison of perceived features with the images (concept appearance and features 7b.4, build plan M11 N8,
 * F1, F2). Without the database.
 */
class MaterialInterpretationTest {

	/** the start values of F1 */
	private static final MaterialInterpretation.Parameters F1 = new MaterialInterpretation.Parameters(2, 0.25, 0.5, 60);

	private static Map<KnowledgeFact_Criterion, Integer> seen(Object... criteriaAndValues) {
		Map<KnowledgeFact_Criterion, Integer> features = new EnumMap<>(KnowledgeFact_Criterion.class);
		for (int i = 0; i < criteriaAndValues.length; i += 2) {
			Object value = criteriaAndValues[i + 1];
			int index = (value instanceof Colour) ? ((Colour) value).getIndex()
					: (value instanceof Gloss) ? ((Gloss) value).getIndex()
					: (value instanceof Brightness) ? ((Brightness) value).getIndex()
					: (value instanceof Hardness) ? ((Hardness) value).getIndex()
					: (value instanceof Sound) ? ((Sound) value).getIndex()
					: (value instanceof Smell) ? ((Smell) value).getIndex() : (Integer) value;
			features.put((KnowledgeFact_Criterion) criteriaAndValues[i], index);
		}
		return features;
	}

	private static final KnowledgeFact_Criterion COLOUR = KnowledgeFact_Criterion.colour;
	private static final KnowledgeFact_Criterion GLOSS = KnowledgeFact_Criterion.gloss;
	private static final KnowledgeFact_Criterion BRIGHTNESS = KnowledgeFact_Criterion.brightness;

	/** the farmer of the concept: his straw hat and his linen shirt, one encounter each */
	private static MaterialImages farmer() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.straw, seen(COLOUR, Colour.palegoldenrod, GLOSS, Gloss.matte, BRIGHTNESS, Brightness.bright), 20);
		images.learn(Material.linen, seen(COLOUR, Colour.linen, GLOSS, Gloss.matte, BRIGHTNESS, Brightness.bright), 20);
		return images;
	}

	private static final Map<KnowledgeFact_Criterion, Integer> CAP =
			seen(COLOUR, Colour.palegoldenrod, GLOSS, Gloss.matte, BRIGHTNESS, Brightness.bright);

	@Test
	void theFarmer_seesACap_andConcludesStraw33() {
		MaterialInterpretation.Result result = MaterialInterpretation.interpret(CAP, farmer(), F1, 0.0);

		assertThat(result.material).isEqualTo(Material.straw);
		assertThat(result.certainty).isEqualTo(33);
		// linen and palegoldenrod lie 61.7 apart in RGB: above 60 the colour is no hit, (0 + 1 + 1) / 3 × 1/3
		assertThat(MaterialInterpretation.similar(Colour.linen, Colour.palegoldenrod, 60)).isFalse();
		assertThat(MaterialInterpretation.score(Material.linen, java.util.Arrays.asList(COLOUR, GLOSS, BRIGHTNESS), CAP,
				farmer(), F1)).isCloseTo(2.0 / 9, within(1e-9));
	}

	@Test
	void aSimilarColour_countsWithTheWeight_asInTheExampleOfTheConcept() {
		MaterialInterpretation.Parameters wider = new MaterialInterpretation.Parameters(2, 0.25, 0.5, 62);
		// (1/2 + 1 + 1) / 3 × 1/3 = 0.28, straw still wins
		assertThat(MaterialInterpretation.score(Material.linen, java.util.Arrays.asList(COLOUR, GLOSS, BRIGHTNESS), CAP,
				farmer(), wider)).isCloseTo(2.5 / 9, within(1e-9));
		assertThat(MaterialInterpretation.interpret(CAP, farmer(), wider, 0.0).material).isEqualTo(Material.straw);
		assertThat(MaterialInterpretation.similar(Colour.nothing, Colour.nothing, 1000)).isFalse();
	}

	@Test
	void belowTheThreshold_thereIsNoInterpretation_andMoreEncountersGiveMoreCertainty() {
		MaterialInterpretation.Parameters strict = new MaterialInterpretation.Parameters(2, 0.34, 0.5, 60);
		assertThat(MaterialInterpretation.interpret(CAP, farmer(), strict, 0.0).isNone()).isTrue();

		MaterialImages experienced = farmer();
		experienced.learn(Material.straw, CAP, 8, 20);	// 9 encounters: 9 / 11
		MaterialInterpretation.Result result = MaterialInterpretation.interpret(CAP, experienced, strict, 0.0);
		assertThat(result.material).isEqualTo(Material.straw);
		assertThat(result.certainty).isEqualTo(82);
	}

	@Test
	void theNeighbourValue_ofAnOrderedFeature_countsWithTheWeight() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.iron, seen(GLOSS, Gloss.glossy, KnowledgeFact_Criterion.hardness, Hardness.hard), 20);
		// satin is the neighbour of glossy: 1/2; firm the neighbour of hard: 1/2; mean 1/2 × 1/3
		Map<KnowledgeFact_Criterion, Integer> seen = seen(GLOSS, Gloss.satin, KnowledgeFact_Criterion.hardness, Hardness.firm);
		assertThat(MaterialInterpretation.hit(Material.iron, GLOSS, Gloss.satin.getIndex(), images, F1)).isEqualTo(0.5);
		assertThat(MaterialInterpretation.hit(Material.iron, GLOSS, Gloss.matte.getIndex(), images, F1)).isEqualTo(0.0);
		assertThat(MaterialInterpretation.score(Material.iron, java.util.Arrays.asList(GLOSS, KnowledgeFact_Criterion.hardness),
				seen, images, F1)).isCloseTo(1.0 / 6, within(1e-9));
	}

	@Test
	void names_haveNoNeighbours_onlyTheSameValueHits() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.iron, seen(KnowledgeFact_Criterion.sound, Sound.clinking, KnowledgeFact_Criterion.smell, Smell.musty), 20);
		assertThat(MaterialInterpretation.hit(Material.iron, KnowledgeFact_Criterion.sound, Sound.splashing.getIndex(), images, F1)).isZero();
		assertThat(MaterialInterpretation.hit(Material.iron, KnowledgeFact_Criterion.smell, Smell.fresh.getIndex(), images, F1)).isZero();
		assertThat(MaterialInterpretation.hit(Material.iron, KnowledgeFact_Criterion.smell, Smell.musty.getIndex(), images, F1)).isEqualTo(1.0);
	}

	@Test
	void aFeatureNotPerceived_isLeftOut_andWithoutAnyThereIsNoInterpretation() {
		// only seen, not touched: the colour and the gloss count, the hardness of the image does not lower the mean
		MaterialImages images = new MaterialImages();
		images.learn(Material.straw, seen(COLOUR, Colour.palegoldenrod, GLOSS, Gloss.matte, KnowledgeFact_Criterion.hardness, Hardness.yielding), 20);
		MaterialInterpretation.Result result = MaterialInterpretation.interpret(
				seen(COLOUR, Colour.palegoldenrod, GLOSS, Gloss.matte, KnowledgeFact_Criterion.hardness, 0), images, F1, 0.0);
		assertThat(result.material).isEqualTo(Material.straw);
		assertThat(result.certainty).isEqualTo(33);

		assertThat(MaterialInterpretation.interpret(seen(COLOUR, Colour.nothing), images, F1, 0.0).isNone()).isTrue();
		assertThat(MaterialInterpretation.interpret(seen(KnowledgeFact_Criterion.material, Material.straw.getIndex()), images, F1, 0.0)
				.isNone()).isTrue();
	}

	@Test
	void aTie_isDecidedByR() {
		MaterialImages images = new MaterialImages();
		images.learn(Material.linen, seen(COLOUR, Colour.white, GLOSS, Gloss.matte), 20);
		images.learn(Material.cotton, seen(COLOUR, Colour.white, GLOSS, Gloss.matte), 20);
		Map<KnowledgeFact_Criterion, Integer> shirt = seen(COLOUR, Colour.white, GLOSS, Gloss.matte);

		// in the order of the enum: linen (9) before cotton (10)
		assertThat(MaterialInterpretation.interpret(shirt, images, F1, 0.0).material).isEqualTo(Material.linen);
		assertThat(MaterialInterpretation.interpret(shirt, images, F1, 0.49).material).isEqualTo(Material.linen);
		assertThat(MaterialInterpretation.interpret(shirt, images, F1, 0.5).material).isEqualTo(Material.cotton);
		assertThat(MaterialInterpretation.interpret(shirt, images, F1, 0.999).material).isEqualTo(Material.cotton);
	}

	@Test
	void aDyedLinenShirt_isNotTakenForLinen_byWhoKnowsOnlyUndyedLinen_butByWhoWearsNavyLinen() {
		Map<KnowledgeFact_Criterion, Integer> navyShirt = seen(COLOUR, Colour.navy, GLOSS, Gloss.matte, BRIGHTNESS, Brightness.dark);
		MaterialImages undyed = new MaterialImages();
		undyed.learn(Material.linen, seen(COLOUR, Colour.linen, GLOSS, Gloss.matte, BRIGHTNESS, Brightness.bright), 20);
		// only the gloss: mean 1/3 × 1/3
		assertThat(MaterialInterpretation.interpret(navyShirt, undyed, F1, 0.0).isNone()).isTrue();

		MaterialImages wearer = new MaterialImages();
		wearer.learn(Material.linen, navyShirt, 20);
		wearer.learn(Material.linen, navyShirt, 20);
		MaterialInterpretation.Result result = MaterialInterpretation.interpret(navyShirt, wearer, F1, 0.0);
		assertThat(result.material).isEqualTo(Material.linen);
		assertThat(result.certainty).isEqualTo(50);
	}
}
