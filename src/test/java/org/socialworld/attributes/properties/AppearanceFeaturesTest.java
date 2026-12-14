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
package org.socialworld.attributes.properties;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.createObjects.AppearanceCatalog;

/**
 * The formula of the appearance (appearance and features concept A2, A5, build plan B1.7, 2026-12-08): the materials
 * of a surface give their shares to the values of the features and to their natural colours; the brightness comes
 * from the colours (E2); nothing gives nothing (E4).
 */
class AppearanceFeaturesTest {

	// a value property gives its value only with a token
	private static final IAccessToken TOKEN = new IAccessToken() {
		public boolean isValid() { return true; }
		public SimulationCluster getSimulationCluster() { return SimulationCluster.attributeArray; }
	};

	private static final Function<Material, MaterialAppearance> TABLE = AppearanceCatalog.fromFile()::get;

	private static Map<Material, Integer> shares(Object... materialAndShare) {
		Map<Material, Integer> shares = new EnumMap<>(Material.class);
		for (int i = 0; i < materialAndShare.length; i += 2) {
			shares.put((Material) materialAndShare[i], (Integer) materialAndShare[i + 1]);
		}
		return shares;
	}

	private static Object portion(PropPortionSet set, String setsPropertyName, String member) {
		ValueProperty value = set.getProperty(TOKEN, PropertyName.event_property_numeric_value,
				"portion_" + setsPropertyName + "_" + member);
		return value.isValid() ? value.getObject(TOKEN, Type.integer) : null;
	}

	@Test
	void mud_isWetToThirtyPercent_andHasTheSmoothnessOfTheSoil() {
		// soil: brown, matte, damp, grippy, yielding, cool, silent, musty; water: lightcyan, mirror, wet, nothing,
		// nothing, cool, splashing, odourless
		AppearanceFeatures mud = AppearanceFeatures.of(shares(Material.soil, 70, Material.water, 30), TABLE);

		assertThat(mud.getWetnessSet().getMain()).isSameAs(Wetness.damp);
		assertThat(portion(mud.getWetnessSet(), "Wetness", "damp")).isEqualTo(70);
		assertThat(portion(mud.getWetnessSet(), "Wetness", "wet")).isEqualTo(30);
		// water has no smoothness and no hardness: the soil alone, the set adds up to 70
		assertThat(mud.getSmoothnessSet().getMain()).isSameAs(Smoothness.grippy);
		assertThat(portion(mud.getSmoothnessSet(), "Smoothness", "grippy")).isEqualTo(70);
		assertThat(mud.getHardnessSet().getMain()).isSameAs(Hardness.yielding);
		// both are cool: the shares add up to one value
		assertThat(portion(mud.getTemperatureSet(), "Temperature", "cool")).isEqualTo(100);
		assertThat(mud.getSoundSet().getMain()).isSameAs(Sound.silent);
		assertThat(mud.getGlossSet().getMain()).isSameAs(Gloss.matte);
		// the natural colours of the materials by their shares (A5f)
		assertThat(portion(mud.getNaturalColourSet(), "Colour", "brown")).isEqualTo(70);
		assertThat(portion(mud.getNaturalColourSet(), "Colour", "lightcyan")).isEqualTo(30);
	}

	@Test
	void aSurfaceSet_givesTheSameFeatures_asItsShares() {
		// the way of StateAppearance (build plan B2.6, 2026-12-09): the shares come from the material set
		MaterialSet surface = new MaterialSet();
		surface.add(Material.soil, 70);
		surface.add(Material.water, 30);
		AppearanceFeatures mud = AppearanceFeatures.of(surface, TABLE);
		assertThat(mud.getWetnessSet().getMain()).isSameAs(Wetness.damp);
		assertThat(portion(mud.getWetnessSet(), "Wetness", "wet")).isEqualTo(30);
		assertThat(portion(mud.getNaturalColourSet(), "Colour", "brown")).isEqualTo(70);

		// the object nothing and null give empty sets
		assertThat(AppearanceFeatures.of(MaterialSet.getObjectNothing(), TABLE).getSmellSet().getMain()).isNull();
		assertThat(AppearanceFeatures.of((MaterialSet) null, TABLE).getGlossSet().getMain()).isNull();
	}

	@Test
	void ofTwoValuesWithTheSameShare_theLowerOneIsTheMainValue() {
		AppearanceFeatures half = AppearanceFeatures.of(shares(Material.iron, 50, Material.wool, 50), TABLE);
		// iron hard, wool soft: soft comes first in the enum
		assertThat(half.getHardnessSet().getMain()).isSameAs(Hardness.soft);
	}

	@Test
	void nothing_aMaterialWithoutALine_andNoShare_giveNothing() {
		Function<Material, MaterialAppearance> onlyWood = m -> (m == Material.wood) ? TABLE.apply(m) : null;
		AppearanceFeatures features = AppearanceFeatures.of(
				shares(Material.wood, 60, Material.iron, 40, Material.nothing, 10, Material.stone, 0), onlyWood);
		assertThat(portion(features.getHardnessSet(), "Hardness", "firm")).isEqualTo(60);
		assertThat(portion(features.getHardnessSet(), "Hardness", "hard")).isNull();
		assertThat(features.getNaturalColourSet().getMain()).isSameAs(Colour.tan);

		AppearanceFeatures empty = AppearanceFeatures.of(shares(), TABLE);
		assertThat(empty.getGlossSet().getMain()).isNull();
		assertThat(AppearanceFeatures.brightnessOf(empty.getNaturalColourSet())).isSameAs(Brightness.nothing);
	}

	@Test
	void theBrightnessOfAColour_comesFromItsRedGreenAndBlue() {
		assertThat(AppearanceFeatures.brightnessValueOf(Colour.white)).isEqualTo(255);
		assertThat(AppearanceFeatures.brightnessValueOf(Colour.black)).isZero();
		assertThat(AppearanceFeatures.brightnessValueOf(Colour.gray)).isEqualTo(128);
		assertThat(AppearanceFeatures.brightnessOf(84)).isSameAs(Brightness.dark);
		assertThat(AppearanceFeatures.brightnessOf(85)).isSameAs(Brightness.medium);
		assertThat(AppearanceFeatures.brightnessOf(169)).isSameAs(Brightness.medium);
		assertThat(AppearanceFeatures.brightnessOf(170)).isSameAs(Brightness.bright);
	}

	@Test
	void theBrightnessOfAColourSet_isWeightedByTheShares() {
		ColourSet blackAndWhite = new ColourSet();
		blackAndWhite.add(Colour.black, 50);
		blackAndWhite.add(Colour.white, 50);
		assertThat(AppearanceFeatures.brightnessOf(blackAndWhite)).isSameAs(Brightness.medium);

		ColourSet mostlyWhite = new ColourSet();
		mostlyWhite.add(Colour.black, 10);
		mostlyWhite.add(Colour.white, 90);
		assertThat(AppearanceFeatures.brightnessOf(mostlyWhite)).isSameAs(Brightness.bright);

		ColourSet ice = AppearanceFeatures.of(shares(Material.ice, 100), TABLE).getNaturalColourSet();
		assertThat(AppearanceFeatures.brightnessOf(ice)).isSameAs(Brightness.bright);
		ColourSet soil = AppearanceFeatures.of(shares(Material.soil, 100), TABLE).getNaturalColourSet();
		assertThat(AppearanceFeatures.brightnessOf(soil)).isSameAs(Brightness.dark);
	}

	private static ColourSet colours(Object... colourAndShare) {
		ColourSet set = new ColourSet();
		for (int i = 0; i < colourAndShare.length; i += 2) set.add((Colour) colourAndShare[i], (Integer) colourAndShare[i + 1]);
		return set;
	}

	private static Map<Brightness, Integer> sharesOf(BrightnessSet set) {
		Map<Brightness, Integer> shares = new EnumMap<>(Brightness.class);
		for (PairMemberPortion pair : set.getPairs()) shares.put((Brightness) pair.getProperty(), pair.getPortion());
		return shares;
	}

	@Test
	void theBrightnessOfAllSurfaces_isTheMeanOfTheSurfacesWithColour_inPercent() {
		// B3.7, F5: white bright, black dark, peru (147) medium; the empty surface counts nothing
		BrightnessSet set = AppearanceFeatures.brightnessSetOf(java.util.Arrays.asList(
				colours(Colour.white, 100), colours(Colour.white, 50, Colour.black, 50), ColourSet.getObjectNothing(),
				colours(Colour.peru, 100)));
		assertThat(sharesOf(set)).containsOnly(Map.entry(Brightness.bright, 50), Map.entry(Brightness.dark, 17),
				Map.entry(Brightness.medium, 33));
		assertThat(sharesOf(AppearanceFeatures.brightnessSetOf(java.util.Arrays.asList(ColourSet.getObjectNothing())))).isEmpty();
	}

	@Test
	void theMainBrightness_isThatOfTheMainColour_notOfTheLargestShareOfAllSurfaces() {
		assertThat(AppearanceFeatures.mainBrightnessOf(colours(Colour.navy, 70, Colour.white, 30))).isSameAs(Brightness.dark);
		assertThat(AppearanceFeatures.mainBrightnessOf(colours(Colour.bisque, 100))).isSameAs(Brightness.bright);
		assertThat(AppearanceFeatures.mainBrightnessOf(ColourSet.getObjectNothing())).isSameAs(Brightness.nothing);
		assertThat(AppearanceFeatures.mainBrightnessOf(null)).isSameAs(Brightness.nothing);
	}

	@Test
	void theColoursWithALeadingZero_haveTheirRightParts() {
		// Java reads 0000255 as octal (173) and 051051000 as well; since 2026-12-08 they are written without leading zeros
		assertThat(Colour.blue.getBlue()).isEqualTo(255);
		assertThat(Colour.blue.getRed()).isZero();
		assertThat(Colour.cyan.getGreen()).isEqualTo(255);
		assertThat(Colour.cyan.getBlue()).isEqualTo(255);
		assertThat(Colour.darkgreen.getGreen()).isEqualTo(100);
		assertThat(Colour.mediumspringgreen.getBlue()).isEqualTo(154);
		assertThat(Colour.dark_yellow4.getRed()).isEqualTo(51);
		for (Colour colour : Colour.values()) {
			assertThat(colour.getRed()).as(colour.name()).isBetween(0, 255);
			assertThat(colour.getGreen()).as(colour.name()).isBetween(0, 255);
			assertThat(colour.getBlue()).as(colour.name()).isBetween(0, 255);
		}
	}

	@Test
	void everyColour_hasTheSameRedGreenAndBlue_asItsColourOfTheDisplay() {
		// two sources of the same colours: the number in Colour and the constant of SimColorConstants
		for (Colour colour : Colour.values()) {
			if (colour == Colour.nothing) continue;
			java.awt.Color display = colour.getAWTColour(colour);
			assertThat(display).as(colour.name()).isNotNull();
			assertThat(colour.getRed()).as(colour.name() + " red").isEqualTo(display.getRed());
			assertThat(colour.getGreen()).as(colour.name() + " green").isEqualTo(display.getGreen());
			assertThat(colour.getBlue()).as(colour.name() + " blue").isEqualTo(display.getBlue());
		}
	}
}
