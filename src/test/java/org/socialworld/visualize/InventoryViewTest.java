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
package org.socialworld.visualize;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.calculation.SimulationCluster;
import org.socialworld.core.IAccessToken;
import org.socialworld.datasource.createObjects.MassAssignment;
import org.socialworld.datasource.mariaDB.DatabaseAssumptions;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatAppearance;
import org.socialworld.objects.Human;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.StateHumanoid;
import org.socialworld.objects.StateItem;
import org.socialworld.objects.WriteAccessToHumanoid;
import org.socialworld.objects.WriteAccessToItem;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.ColourSet;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.objects.concrete.StateAppearance;
import org.socialworld.objects.concrete.StateComposition;
import org.socialworld.objects.concrete.clothes.overgarments.ChainMail;
import org.socialworld.objects.concrete.containers.Purse;
import org.socialworld.objects.concrete.eatable.bakery.Bread;
import org.socialworld.objects.concrete.tools.Knife;
import org.socialworld.objects.concrete.valuables.Coins;
import org.socialworld.objects.concrete.valuables.Ring;

/**
 * The data of the inventory window (2026-11-24): what is shown per place, the counts and the contents of the
 * containers. read() goes through the token of the display (cluster visualize), which may read the places and
 * the contents since the inventory window. Since 2026-11-26 the tooltip of a slot shows the properties of the item
 * as well: material shares (read with the same token), value, protection and burning.
 */
class InventoryViewTest {

	private static final IAccessToken INVENTORY = new IAccessToken() {
		public boolean isValid() { return true; }
		public SimulationCluster getSimulationCluster() { return SimulationCluster.inventory; }
	};

	private static <T extends org.socialworld.objects.Item> T withState(T item) {
		new WriteAccessToItem(item, new StateItem());
		return item;
	}

	/** A state and a material set, as StartCreation gives them to a new instance. */
	private static <T extends org.socialworld.objects.Item> T withMaterials(T item, Object... materialsAndShares) {
		WriteAccessToItem wa = new WriteAccessToItem(item, new StateItem());
		MaterialSet set = new MaterialSet();
		for (int i = 0; i < materialsAndShares.length; i += 2)
			set.add((Material) materialsAndShares[i], (Integer) materialsAndShares[i + 1]);
		new HiddenSimulationObject(wa, new GrantedAccessToProperty[] {GrantedAccessToProperty.all})
				.setSomething(StateComposition.class.getName(), StateComposition.METHODNAME_SET_MATERIAL_SET, set);
		return item;
	}

	/** As withMaterials, and the mass in grams and the volume from it, as StartCreation gives them (mass concept step 4). */
	private static <T extends org.socialworld.objects.Item> T withMassAndMaterials(T item, float grams, Object... materialsAndShares) {
		WriteAccessToItem wa = new WriteAccessToItem(item, new StateItem());
		MaterialSet set = new MaterialSet();
		for (int i = 0; i < materialsAndShares.length; i += 2)
			set.add((Material) materialsAndShares[i], (Integer) materialsAndShares[i + 1]);
		HiddenSimulationObject hidden = new HiddenSimulationObject(wa, new GrantedAccessToProperty[] {GrantedAccessToProperty.all});
		hidden.setSomething(StateComposition.class.getName(), StateComposition.METHODNAME_SET_MATERIAL_SET, set);
		hidden.setMass(grams, MassAssignment.volume(grams, MassAssignment.shares(set, null)));
		return item;
	}

	@Test
	void withoutFigure_aMessage_andNothingOccupied() {
		assertThat(InventoryView.none().getMessage()).isEqualTo("keine Figur ausgew\u00E4hlt");
		assertThat(InventoryView.none().title()).isEqualTo("Inventar");
		assertThat(InventoryView.missing(7, InventoryView.FIGURE_HUMAN).summary()).isEqualTo("Mensch 7 gibt es nicht");
		assertThat(InventoryView.missing(7, InventoryView.FIGURE_HUMAN).countOccupied()).isZero();
		assertThat(InventoryView.missing(10017, InventoryView.FIGURE_ANIMAL).summary()).isEqualTo("Tier 10017 gibt es nicht");
		assertThat(InventoryView.missing(10017, InventoryView.FIGURE_ANIMAL).title()).isEqualTo("Inventar Tier 10017");
	}

	@Test
	void aHumanoidIsAHuman_everyOtherAnimalAnAnimal() {
		// animal plan B4e: the inventory window shows animals too
		assertThat(InventoryView.figureOf(new Human())).isEqualTo("Mensch");
		assertThat(InventoryView.figureOf(new Husky())).isEqualTo("Tier");
	}

	@Test
	void aContainer_showsTheNumberOfItsContents_atTheFirstLevel() {
		Map<InventoryPlace, InventoryView.Slot> slots = new EnumMap<>(InventoryPlace.class);
		slots.put(InventoryPlace.belt2, new InventoryView.Slot("30200 Purse", Arrays.asList("30201 Coins", "30202 Sack", "  30203 Bread")));
		slots.put(InventoryPlace.rightHand, new InventoryView.Slot("30300 Hammer", null));
		InventoryView view = InventoryView.of(12, slots);

		assertThat(view.slot(InventoryPlace.belt2).text()).isEqualTo("30200 Purse (2)");
		assertThat(view.slot(InventoryPlace.rightHand).text()).isEqualTo("30300 Hammer");
		assertThat(view.slot(InventoryPlace.head).isEmpty()).isTrue();
		assertThat(view.countOccupied()).isEqualTo(2);
		assertThat(view.countInContainers()).isEqualTo(3);
		assertThat(view.summary()).isEqualTo("2 von 23 Pl\u00E4tzen belegt, 3 Items in Beh\u00E4ltern");
		assertThat(view.title()).isEqualTo("Inventar Mensch 12");
		assertThat(view.contentLines()).containsExactly("G\u00FCrtel 2: 30200 Purse", "    30201 Coins", "    30202 Sack", "      30203 Bread");
	}

	@Test
	void aDress_coversUpperBodyAndLegs_whenTheyAreEmpty() {
		Map<InventoryPlace, InventoryView.Slot> slots = new EnumMap<>(InventoryPlace.class);
		slots.put(InventoryPlace.dress, new InventoryView.Slot("30400 Habit", null));
		InventoryView view = InventoryView.of(1, slots);
		assertThat(view.isCoveredByDress(InventoryPlace.upperBody)).isTrue();
		assertThat(view.isCoveredByDress(InventoryPlace.legs)).isTrue();
		assertThat(view.isCoveredByDress(InventoryPlace.head)).isFalse();
		assertThat(InventoryView.of(1, new EnumMap<>(InventoryPlace.class)).isCoveredByDress(InventoryPlace.legs)).isFalse();
	}

	@Test
	void read_withTheTokenOfTheDisplay_seesThePlacesAndTheContents() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human human = new Human();
		HiddenHumanoid hidden = new WriteAccessToHumanoid(human, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory});
		hidden.setInventory(new Inventory(SimulationObject_Type.humanoid));
		Knife knife = withState(new Knife());
		Purse purse = withState(new Purse());
		Coins coins = withState(new Coins());
		Bread bread = withState(new Bread());
		assertThat(hidden.putToInventory(InventoryPlace.rightHand, knife)).isTrue();
		assertThat(hidden.putToInventory(InventoryPlace.belt1, purse)).isTrue();
		assertThat(hidden.putToInventory(InventoryPlace.mouth, bread)).isTrue();
		assertThat(purse.putInside(INVENTORY, coins)).isTrue();

		InventoryView view = InventoryView.read(5, human, AccessTokenVisualize.getValid());
		assertThat(view.getMessage()).isNull();
		assertThat(view.countOccupied()).isEqualTo(3);
		assertThat(view.slot(InventoryPlace.rightHand).item).endsWith(" Knife");
		assertThat(view.slot(InventoryPlace.mouth).item).endsWith(" Bread");
		assertThat(view.slot(InventoryPlace.belt1).contents).hasSize(1);
		assertThat(view.slot(InventoryPlace.belt1).contents.get(0)).endsWith(" Coins");
	}

	@Test
	void read_withAnotherToken_seesNothing() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human human = new Human();
		HiddenHumanoid hidden = new WriteAccessToHumanoid(human, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory});
		hidden.setInventory(new Inventory(SimulationObject_Type.humanoid));
		hidden.putToInventory(InventoryPlace.rightHand, withState(new Knife()));

		IAccessToken position = new IAccessToken() {
			public boolean isValid() { return true; }
			public SimulationCluster getSimulationCluster() { return SimulationCluster.position; }
		};
		assertThat(InventoryView.read(5, human, position).countOccupied()).isZero();
	}

	@Test
	void theTooltip_showsThePropertiesBetweenTheItemAndTheContents() {
		InventoryView.Slot slot = new InventoryView.Slot("30200 Purse",
				Arrays.asList("Material: leather 95 %, linen 5 %", "Brennt: ja \u00B7 300 \u00B0C, 10 s: 0 %"),
				Arrays.asList("30201 Coins"));
		String tooltip = InventoryFigurePanel.tooltipOf(InventoryPlace.belt1, slot);

		assertThat(tooltip).contains("30200 Purse<br>Material: leather 95 %, linen 5 %<br>Brennt: ja");
		assertThat(tooltip.indexOf("Brennt")).isLessThan(tooltip.indexOf("30201 Coins"));
		// a slot without properties stays as before
		assertThat(InventoryFigurePanel.tooltipOf(InventoryPlace.belt1, new InventoryView.Slot("30300 Hammer", null)))
				.doesNotContain("Material").doesNotContain("Brennt");
	}

	@Test
	void aProbability_isShownInWholePercent() {
		assertThat(InventoryView.percent(0)).isEqualTo("0 %");
		assertThat(InventoryView.percent(0.001)).isEqualTo("<1 %");
		assertThat(InventoryView.percent(0.2997)).isEqualTo("30 %");
		assertThat(InventoryView.percent(1)).isEqualTo("100 %");
	}

	@Test
	void read_givesThePropertiesOfTheItem_withTheTokenOfTheDisplay() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		Human human = new Human();
		HiddenHumanoid hidden = new WriteAccessToHumanoid(human, new StateHumanoid())
				.getMeHidden(new GrantedAccessToProperty[] {GrantedAccessToProperty.inventory});
		hidden.setInventory(new Inventory(SimulationObject_Type.humanoid));
		assertThat(hidden.putToInventory(InventoryPlace.rightHand, withMaterials(new Knife(), Material.steel, 70, Material.wood, 30))).isTrue();

		InventoryView view = InventoryView.read(5, human, AccessTokenVisualize.getValid());
		// the knife is burnable, not valuable and not protective: material and burning, no value, no protection
		// wood at its ignition temperature for 10 s: 1 - 0.5^10, times the share 30
		assertThat(view.slot(InventoryPlace.rightHand).properties)
				.containsExactly("Material: steel 70 %, wood 30 %", "Brennt: ja \u00B7 300 \u00B0C, 10 s: 30 %");
	}

	@Test
	void theProperties_ofAValuableProtectiveItem_andOfMetalThatDoesNotBurn() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		// 10 kg chain mail and 50 g gold coins, the typical masses of mass.csv (mass concept step 5: absolute value)
		ChainMail chainMail = withMassAndMaterials(new ChainMail(), 10000f, Material.iron, 95, Material.leather, 5);
		assertThat(InventoryView.properties(chainMail, AccessTokenVisualize.getValid())).containsExactly(
				"Material: iron 95 %, leather 5 %",
				"Masse: 10000 g \u00B7 Volumen: 1789 cm\u00B3",
				"Wert: 3450",
				"Schutz: Stich 50 \u00B7 Keule 30 \u00B7 Hieb 80 \u00B7 R\u00FCckhand 60",
				"Brennt: ja \u00B7 300 \u00B0C, 10 s: 0 %");
		Coins gold = withMassAndMaterials(new Coins(), 50f, Material.gold, 100);
		assertThat(InventoryView.properties(gold, AccessTokenVisualize.getValid()))
				.containsExactly("Material: gold 100 %", "Masse: 50 g \u00B7 Volumen: 3 cm\u00B3", "Wert: 500");
	}

	/** A composition and a surface set, as StartCreation gives them (appearance build plan B2.7). */
	private static Knife knifeWith(MaterialSet composition, MaterialSet surface) {
		Knife knife = new Knife();
		HiddenSimulationObject hidden = new HiddenSimulationObject(new WriteAccessToItem(knife, new StateItem()),
				new GrantedAccessToProperty[] {GrantedAccessToProperty.all});
		hidden.setSomething(StateComposition.class.getName(), StateComposition.METHODNAME_SET_MATERIAL_SET, composition);
		hidden.setSomething(StateAppearance.class.getName(), StateAppearance.METHODNAME_SET_SURFACE_SET, surface);
		return knife;
	}

	/** A knife with the colour sets of its six surfaces, as StartCreation sets them (B3.7). */
	private static Knife knifeWithColours(ColourSet... surfaces) {
		Knife knife = new Knife();
		new HiddenSimulationObject(new WriteAccessToItem(knife, new StateItem()),
				new GrantedAccessToProperty[] {GrantedAccessToProperty.all})
				.setSomething(StateAppearance.class.getName(), StateAppearance.METHODNAME_SET_COLOUR_SETS, surfaces);
		return knife;
	}

	private static ColourSet colours(Object... coloursAndShares) {
		ColourSet set = new ColourSet();
		for (int i = 0; i < coloursAndShares.length; i += 2)
			set.add((Colour) coloursAndShares[i], (Integer) coloursAndShares[i + 1]);
		return set;
	}

	@Test
	void theColours_standCollectedPerSurface_andTheBrightnessAmongTheFeatures() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();	// a state reads its CacheTableState... from the database
		// appearance build plan B3.8 (F6, 2026-12-14)
		ColourSet navy = colours(Colour.navy, 100);
		Knife allNavy = knifeWithColours(navy, navy, navy, navy, navy, navy);
		assertThat(InventoryView.colourLine(allNavy, AccessTokenVisualize.getValid())).isEqualTo("Farbe: navy 100 %");
		assertThat(InventoryView.featureLine(allNavy, AccessTokenVisualize.getValid())).isEqualTo("Merkmale: Helligkeit dark");

		Knife mixed = knifeWithColours(navy, navy, colours(Colour.black, 30, Colour.white, 70), navy, navy, ColourSet.getObjectNothing());
		assertThat(InventoryView.colourLine(mixed, AccessTokenVisualize.getValid()))
				.isEqualTo("Farbe: vorne, hinten, rechts, oben navy 100 % \u00B7 links white 70 %, black 30 %");

		Knife none = withMaterials(new Knife(), Material.steel, 100);	// a state, but no colours
		assertThat(InventoryView.colourLine(none, AccessTokenVisualize.getValid())).isNull();
		assertThat(InventoryView.featureLine(none, AccessTokenVisualize.getValid())).isNull();
	}

	@Test
	void theSurfaces_haveAShortGermanName() {
		assertThat(InventoryView.surfaceName(PropertyName.stateAppearance_colourFrontside)).isEqualTo("vorne");
		assertThat(InventoryView.surfaceName(PropertyName.stateAppearance_colourSkin)).isEqualTo("Haut");
		assertThat(InventoryView.surfaceName(PropertyName.stateAppearance_colourBeard)).isEqualTo("Bart");
		assertThat(InventoryView.surfaceName(PropertyName.stateAppearance_colourEye)).isEqualTo("Augen");
	}

	private static MaterialSet set(Object... materialsAndShares) {
		MaterialSet set = new MaterialSet();
		for (int i = 0; i < materialsAndShares.length; i += 2)
			set.add((Material) materialsAndShares[i], (Integer) materialsAndShares[i + 1]);
		return set;
	}

	@Test
	void theSurfaceAndTheMainValuesOfTheFeatures_standAfterTheMaterial() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		// the features come from swcat_appearance (catalogs in the DB, C3, 2026-12-09)
		DatabaseAssumptions.assumeTablesAreFilled(TableCatAppearance::new);
		// appearance build plan B2.8 (2026-12-09): the surface is the composition (A7a) or a set of its own
		Knife cloth = knifeWith(set(Material.linen, 60, Material.wool, 40), set(Material.linen, 60, Material.wool, 40));
		assertThat(InventoryView.properties(cloth, AccessTokenVisualize.getValid())).startsWith(
				"Material: linen 60 %, wool 40 %",
				"Oberfl\u00E4che: wie Material",
				"Merkmale: Glanz matte \u00B7 N\u00E4sse dry \u00B7 Gl\u00E4tte grippy \u00B7 H\u00E4rte soft \u00B7 W\u00E4rme cool"
						+ " \u00B7 Klang rustling \u00B7 Geruch odourless");
		Knife wrapped = knifeWith(set(Material.steel, 70, Material.wood, 30), set(Material.leather, 100));
		assertThat(InventoryView.surfaceLine(wrapped, AccessTokenVisualize.getValid())).isEqualTo("Oberfl\u00E4che: leather 100 %");
		assertThat(InventoryView.featureLine(wrapped, AccessTokenVisualize.getValid())).isEqualTo(
				"Merkmale: Glanz satin \u00B7 N\u00E4sse dry \u00B7 Gl\u00E4tte smooth \u00B7 H\u00E4rte yielding \u00B7 W\u00E4rme lukewarm"
						+ " \u00B7 Klang silent \u00B7 Geruch musty");
		// without a surface set: no surface line and no feature line
		Knife plain = withMaterials(new Knife(), Material.steel, 70, Material.wood, 30);
		assertThat(InventoryView.surfaceLine(plain, AccessTokenVisualize.getValid())).isNull();
		assertThat(InventoryView.featureLine(plain, AccessTokenVisualize.getValid())).isNull();
	}

	@Test
	void massAndVolume_standAfterTheMaterial_aSmallVolumeAsBelow1_andNoLineWithoutMass() {
		DatabaseAssumptions.assumeDatabaseIsAvailable();
		// mass concept step 6 (2026-11-29): a gold ring of 5 g has 0.26 cm3
		Ring ring = withMassAndMaterials(new Ring(), 5f, Material.gold, 100);
		assertThat(InventoryView.properties(ring, AccessTokenVisualize.getValid()))
				.containsExactly("Material: gold 100 %", "Masse: 5 g \u00B7 Volumen: <1 cm\u00B3", "Wert: 100");
		// a knife with a composition but without mass: no mass line
		assertThat(InventoryView.massLine(withMaterials(new Knife(), Material.steel, 70, Material.wood, 30),
				AccessTokenVisualize.getValid())).isNull();
	}
}
