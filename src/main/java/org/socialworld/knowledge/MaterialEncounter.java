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

import java.util.EnumMap;
import java.util.Map;

import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.AppearanceFeatures;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialAppearance;
import org.socialworld.calculation.Type;
import org.socialworld.core.IAccessToken;
import org.socialworld.objects.SimulationObject;
import org.socialworld.attributes.properties.IEnumProperty;

/**
 * The features an encounter with a material counts (build plan M11 N6, 2026-12-15), as criteria of the knowledge with
 * the index of their value, the way MaterialImages.learn takes them:
 * <ul>
 * <li>of a thing: its main colour and the eight main features of its appearance, and its main material</li>
 * <li>of a material of the catalog: its true appearance from swcat_appearance, the brightness from the colour</li>
 * </ul>
 * nothing stays out.
 */
public final class MaterialEncounter {

	private static final PropertyName[][] THING_FEATURES = {
			{PropertyName.stateAppearance_mainColour}, {PropertyName.stateAppearance_mainGloss},
			{PropertyName.stateAppearance_mainBrightness}, {PropertyName.stateAppearance_mainWetness},
			{PropertyName.stateAppearance_mainSmoothness}, {PropertyName.stateAppearance_mainHardness},
			{PropertyName.stateAppearance_mainTemperature}, {PropertyName.stateAppearance_mainSound},
			{PropertyName.stateAppearance_mainSmell}};
	private static final KnowledgeFact_Criterion[] THING_CRITERIA = {
			KnowledgeFact_Criterion.colour, KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness,
			KnowledgeFact_Criterion.wetness, KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness,
			KnowledgeFact_Criterion.temperature, KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell};

	private MaterialEncounter() {
	}

	/** @return the true appearance of the material as features; empty without an appearance */
	public static Map<KnowledgeFact_Criterion, Integer> featuresOf(MaterialAppearance appearance) {
		Map<KnowledgeFact_Criterion, Integer> features = new EnumMap<>(KnowledgeFact_Criterion.class);
		if (appearance == null) return features;
		put(features, KnowledgeFact_Criterion.colour, appearance.colour);
		if (appearance.colour != null && appearance.colour != Colour.nothing) {
			put(features, KnowledgeFact_Criterion.brightness,
					AppearanceFeatures.brightnessOf(AppearanceFeatures.brightnessValueOf(appearance.colour)));
		}
		put(features, KnowledgeFact_Criterion.gloss, appearance.gloss);
		put(features, KnowledgeFact_Criterion.wetness, appearance.wetness);
		put(features, KnowledgeFact_Criterion.smoothness, appearance.smoothness);
		put(features, KnowledgeFact_Criterion.hardness, appearance.hardness);
		put(features, KnowledgeFact_Criterion.temperature, appearance.temperature);
		put(features, KnowledgeFact_Criterion.sound, appearance.sound);
		put(features, KnowledgeFact_Criterion.smell, appearance.smell);
		return features;
	}

	/** @return the main colour and the main features of the appearance of the thing; empty without an appearance */
	public static Map<KnowledgeFact_Criterion, Integer> featuresOf(SimulationObject thing, IAccessToken token) {
		Map<KnowledgeFact_Criterion, Integer> features = new EnumMap<>(KnowledgeFact_Criterion.class);
		for (int i = 0; i < THING_FEATURES.length; i++) {
			PropertyName feature = THING_FEATURES[i][0];
			Object main = thing.getStateProperty(token, PropertyName.stateAppearance, feature, feature.name())
					.getObject(token, Type.enumProp);
			if (main instanceof IEnumProperty) put(features, THING_CRITERIA[i], (IEnumProperty) main);
		}
		return features;
	}

	/** @return the main material of the thing, Material.nothing without a composition */
	public static Material mainMaterialOf(SimulationObject thing, IAccessToken token) {
		Object main = thing.getStateProperty(token, PropertyName.stateComposition, PropertyName.stateComposition_mainMaterial,
				PropertyName.stateComposition_mainMaterial.name()).getObject(token, Type.enumProp);
		return (main instanceof Material) ? (Material) main : Material.nothing;
	}

	private static void put(Map<KnowledgeFact_Criterion, Integer> features, KnowledgeFact_Criterion criterion, IEnumProperty value) {
		if (value == null || value.getIndex() <= 0) return;
		features.put(criterion, value.getIndex());
	}
}
