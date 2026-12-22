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
package org.socialworld.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.socialworld.GlobalSwitches;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.handle.StartEquipment;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.ColourSet;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.calculation.application.InventoryCalculator;
import org.socialworld.collections.ObjectByPositionSearch;
import org.socialworld.datasource.createObjects.BodyBuildCatalog;
import org.socialworld.datasource.createObjects.ColourAssignment;
import org.socialworld.datasource.createObjects.CompositionAssignment;
import org.socialworld.datasource.createObjects.MassAssignment;
import org.socialworld.datasource.createObjects.MassCatalog;
import org.socialworld.datasource.createObjects.PaletteCatalog;
import org.socialworld.datasource.createObjects.StartEquipmentCatalog;
import org.socialworld.datasource.createObjects.SurfaceAssignment;
import org.socialworld.datasource.tablesSimulation.propertySets.TableColourSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindColourSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindMaterialSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindSurfaceSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableMaterialSet;
import org.socialworld.datasource.tablesSimulation.states.CacheTableStateAppearance;
import org.socialworld.datasource.tablesSimulation.states.CacheTableStateComposition;
import org.socialworld.datasource.tablesSimulation.states.TableStateAppearance;
import org.socialworld.datasource.tablesSimulation.states.TableStateComposition;
import org.socialworld.datasource.world.WorldSaving;
import org.socialworld.objects.Human;
import org.socialworld.objects.Item;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.access.HiddenHumanoid;
import org.socialworld.objects.access.HiddenItem;
import org.socialworld.objects.access.HiddenSimulationObject;
import org.socialworld.objects.concrete.StateAppearance;
import org.socialworld.objects.concrete.StateComposition;
import org.socialworld.objects.enums.EnumSide;
import org.socialworld.objects.properties.IContainer;
import org.socialworld.datasource.createObjects.AppearanceCatalog;
import org.socialworld.datasource.createObjects.InterpretationCatalog;
import org.socialworld.datasource.createObjects.MaterialKnowledgeCatalog;
import org.socialworld.knowledge.MaterialEncounter;

/**
 * The creation of the simulation objects at the start (2026-11-25, taken out of Simulation, which keeps a reference
 * only until the creation is over): the humans, their start equipment and the apples, and the composition of every
 * new instance, derived from swkind_materialset and saved into swstate_composition (body build concept 9), and
 * its mass and volume from mass.csv and the composition (mass concept step 4). Since 2026-11-30 every object then
 * saves itself into the sw_ tables (save concept, step 5), before the compositions, which refer to sw_object.
 */
final class StartCreation {

	private static final AccessTokenCore tokenCore = AccessTokenCore.getValid();

	/** The animals of a new world (animal plan B3, 2026-12-21): of each kind ANIMALS_PER_KIND, after the apples. */
	static final String[] START_ANIMALS = {
		"org.socialworld.objects.concrete.animals.mammals.Husky",
		"org.socialworld.objects.concrete.animals.mammals.Chihuahua",
		"org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork",
		"org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich",
		// animal plan E2.5 (2026-12-22): the prey of the dogs
		"org.socialworld.objects.concrete.animals.birds.galloanserae.Chicken"
	};
	static final int ANIMALS_PER_KIND = 5;

	/**
	 * The food each start animal has in its mouth (animal plan E5, 2026-12-21), in the order of START_ANIMALS, so that
	 * a run shows the diets: the dogs and the stork eat theirs, the ostrich does not eat sausage (meat is not in its
	 * diet) and aborts. A test aid like the start animals themselves, until animals find food in the world.
	 */
	static final String[] START_FOOD = {
		"org.socialworld.objects.concrete.eatable.meat.Sausage",
		"org.socialworld.objects.concrete.eatable.meat.Ham",
		"org.socialworld.objects.concrete.eatable.fish.DriedFish",
		"org.socialworld.objects.concrete.eatable.meat.Sausage",
		// the chicken eats bread (seeds)
		"org.socialworld.objects.concrete.eatable.bakery.Bread"
	};

	private final ObjectMaster objectMaster;
	private final ObjectByPositionSearch searchByPosition;

	// body build concept B3 (2026-11-25): swstate_composition was empty at the start, so every new instance gets
	// its set derived from swkind_materialset, and the rows (objectID, setID) are saved after the creation
	private final List<int[]> compositionRows = new ArrayList<int[]>();
	private int compositionsWithoutSet = 0;
	private int compositionsWithoutMaterial = 0;	// a piece asked for a material that no variant has (step 2)
	private int lastDerivedSetID = CompositionAssignment.NO_SET;	// for the right piece of a pair

	// appearance build plan B2.7 (2026-12-09) and B3.6 (2026-12-14): the surface set and the colour sets of every new
	// instance; the start emptied swstate_appearance (F3), the rows are written after the creation (saveAppearances)
	private final List<TableStateAppearance.Row> appearanceRows = new ArrayList<TableStateAppearance.Row>();
	private final int[] surfacesBySource = new int[SurfaceAssignment.Source.values().length];
	private int lastSurfaceSetID = CompositionAssignment.NO_SET;	// for the right piece of a pair
	private final int[] coloursBySource = new int[ColourAssignment.Source.values().length];	// counted per surface
	private ColourAssignment.Choice lastColours = null;	// for the right piece of a pair

	// mass concept step 4 (2026-11-28): mass and volume of every new instance, after its composition
	private int massesSet = 0;
	private int massesWithoutEntry = 0;
	private int volumesZero = 0;

	// save concept step 5 (2026-11-30): every object created, to save the start world
	private final List<SimulationObject> createdObjects = new ArrayList<SimulationObject>();

	// the fingerprint of the ground for the mark in sw_world, null without ground (ground concept H1c)
	private final String groundFingerprint;

	StartCreation(ObjectMaster objectMaster, ObjectByPositionSearch searchByPosition, String groundFingerprint) {
		this.groundFingerprint = groundFingerprint;
		this.objectMaster = objectMaster;
		this.searchByPosition = searchByPosition;
	}

	/**
	 * Since 2026-11-26 the start empties swstate_composition itself (before, the start was refused and the table had
	 * to be emptied by hand in the PropertySetCreationTool). Loading the states is not ready yet, so every run
	 * derives the composition anew. The table is emptied directly, before the cache of the states is read.
	 *
	 * @return the rows that were in swstate_composition, 0 if it was empty already
	 */
	int clearCompositionTable() {
		TableStateComposition table = new TableStateComposition();
		table.select(1, "", "");
		int rowsBefore = table.rowCount();
		if (rowsBefore > 0) table.clear();
		return rowsBefore;
	}

	/**
	 * Body build concept 9.1 (2026-11-25): the composition is the first state the simulation saves itself. Filled
	 * means loading, which is not promising yet. Since 2026-11-26 it is asked after clearCompositionTable(): more
	 * than 0 means the cache had been read before the table was emptied.
	 *
	 * @return the rows in the cache of swstate_composition; more than 0 means the start is refused
	 */
	int rowsInCompositionTable() {
		return CacheTableStateComposition.getInstance().rowCount();
	}

	/**
	 * Appearance build plan B3.6 (F3, 2026-12-14): when a new world is created, the start replaces the state of the
	 * old world in swstate_appearance, as WorldSaving does with the sw_ tables and the start with
	 * swstate_composition. Loading and saving in the run leave it as it is. The table is emptied directly, before the
	 * cache of the states is read.
	 *
	 * @return the rows that were in swstate_appearance, 0 if it was empty already
	 */
	int clearAppearanceTable() {
		TableStateAppearance table = TableStateAppearance.getInstance();
		int rowsBefore = table.countRows()[0];
		if (rowsBefore > 0) table.clear();
		return rowsBefore;
	}

	/** @return the rows in the cache of swstate_appearance; more than 0 means it was read before the table was emptied */
	int rowsInAppearanceTable() {
		return CacheTableStateAppearance.getInstance().rowCount();
	}

	/** Creates the humans, their start equipment and the apples, and saves the composition of every instance. */
	void createObjects() {
		IncompleteSimulationObject incompleteObject;

		HiddenHumanoid myHiddenHuman;
		Human myHuman;

		HiddenItem myHiddenItem;
		Item myItem;

		List<HiddenHumanoid> hiddenHumans= new ArrayList<HiddenHumanoid>();
		List<Human> humans= new ArrayList<Human>();
		List<Integer> characterNumbers = new ArrayList<Integer>();	// from the creation, for the start equipment

		System.out.println("Start Erstellen Objekte "+ ActualTime.asTime().toString());

		for (int i = 0; i < 100; i++ ) {
			incompleteObject = createSimulationObject(SimulationObject_Type.humanoid, "org.socialworld.objects.Human");

			myHiddenHuman = (HiddenHumanoid) incompleteObject.getHiddenObject();
			myHuman = (Human) incompleteObject.getObject();

			hiddenHumans.add(myHiddenHuman);
			humans.add(myHuman);
			characterNumbers.add(incompleteObject.getCharacterNumber());

			if (GlobalSwitches.OUTPUT_CREATE_OBJECT_HUMANS) System.out.println("Human(" + myHuman.getObjectID() + "): " + myHuman.getPosition(tokenCore).toString() + " " +  ActualTime.asTime().toString());
		}

		System.out.println("Start Erstellen Objekte Inventar "+ ActualTime.asTime().toString());

		// The start equipment of the characters (inventory concept V3, 2026-11-23): clothes and items from
		// equipment.csv; they are carried by their human (connection carried) and draw no start position.
		StartEquipmentCatalog catalog = StartEquipmentCatalog.getInstance();
		for (String problem : catalog.getProblems()) System.err.println("StartEquipmentCatalog: " + problem);
		int[] counts = new int[4];	// placed, put down at the feet, liquids left for V5, breads (D7)
		List<List<Item>> ownThings = new ArrayList<List<Item>>();	// per human, for the images of the materials (N6)
		for (int i = 0; i < humans.size(); i++ ) {
			Inventory inventory = new Inventory(SimulationObject_Type.humanoid);
			hiddenHumans.get(i).setInventory(inventory);
			List<Item> owned = new ArrayList<Item>();
			equip(humans.get(i), hiddenHumans.get(i), inventory, catalog.get(characterNumbers.get(i)), counts, owned);
			ownThings.add(owned);
		}
		System.out.println("Start equipment: " + counts[0] + " items placed, " + counts[1] + " put down at the feet, "
				+ counts[2] + " liquids without container, " + counts[3] + " breads for those without food");

		System.out.println("Start Erstellen Aepfel "+ ActualTime.asTime().toString());

		for (int i = 0; i < 75; i++ ) {
			incompleteObject = createSimulationObject(SimulationObject_Type.item, "org.socialworld.objects.concrete.eatable.fruits.Apple");
			myHiddenItem = (HiddenItem) incompleteObject.getHiddenObject();
			myItem = (Item) incompleteObject.getObject();
			if (GlobalSwitches.OUTPUT_CREATE_OBJECT) System.out.println("Apple(" + myItem.getObjectID() + "):" + myItem.getPosition(tokenCore).toString());
		}

		System.out.println("Start Erstellen Tiere "+ ActualTime.asTime().toString());

		// the start animals (animal plan B3): composition, surface, colours and mass from the catalogs like the items;
		// CreateAnimal gives them character, attributes, rules, start position and an empty inventory
		int animalsCreated = 0;
		int animalsFed = 0;
		for (int kind = 0; kind < START_ANIMALS.length; kind++) {
			String animalClass = START_ANIMALS[kind];
			for (int i = 0; i < ANIMALS_PER_KIND; i++) {
				incompleteObject = createSimulationObject(SimulationObject_Type.animal, animalClass);
				if (incompleteObject.getObject().isSimulationObject()) {
					animalsCreated++;
					if (feed(incompleteObject, START_FOOD[kind])) animalsFed++;
					if (GlobalSwitches.OUTPUT_CREATE_OBJECT) System.out.println("Animal(" + incompleteObject.getObject().getObjectID() + "): "
							+ animalClass.substring(animalClass.lastIndexOf('.') + 1));
				}
			}
		}
		System.out.println("Start animals: " + animalsCreated + " of " + (START_ANIMALS.length * ANIMALS_PER_KIND) + " created, "
				+ animalsFed + " with food in the mouth");

		System.out.println("Ende Erstellen Objekte "+ ActualTime.asTime().toString());

		// the images before the world is saved: WorldSaving writes them with the humans (N7)
		learnMaterialImages(humans, hiddenHumans, characterNumbers, ownThings);
		saveWorld();
		saveCompositions();
		saveAppearances();
		for (String problem : MassCatalog.getInstance().getProblems()) System.err.println("MassCatalog: " + problem);
		System.out.println("Mass: " + massesSet + " instances with mass from mass.csv (" + volumesZero
				+ " of them with volume 0, no composition), " + massesWithoutEntry + " without an entry");
	}

	/**
	 * Equips one human from its entry of the start equipment: first the clothes (more clothes before the kit, so
	 * they take the place), then the items (the first food into the mouth), then a bread into an empty mouth (D7).
	 * A piece is only created when it has a place, except an item without place, which is put down at the feet.
	 * The pieces are put on their places and into the containers by the rail inventory (InventoryCalculator, with
	 * the token core, protection concept S2, E7); the inventory itself is only read here, for the decisions.
	 * The right piece of a pair takes the set of the left one, which the catalog gives right before it.
	 */
	private void equip(Human human, HiddenHumanoid hiddenHuman, Inventory inventory, StartEquipmentCatalog.Entry entry, int[] counts,
			List<Item> owned) {
		InventoryCalculator rail = InventoryCalculator.getInstance();
		Position at = human.getPosition(tokenCore);
		if (entry != null) {
			int leftSetID = CompositionAssignment.NO_SET;	// the set of the left piece of the pair just made
			for (StartEquipmentCatalog.Piece piece : entry.clothes) {
				SimulationObject prototype = prototype(piece.className);
				InventoryPlace place = StartEquipment.chooseWornPlace(inventory, prototype, sideOf(piece.side));
				if (place == InventoryPlace.noWhere) {	// the place is taken by the more clothes
					leftSetID = CompositionAssignment.NO_SET;
					continue;
				}
				int partner = (piece.side == StartEquipmentCatalog.Side.right) ? leftSetID : CompositionAssignment.NO_SET;
				Item item = createCarried(piece.className, piece.side, at, piece.material, partner);
				if (item != null) owned.add(item);
				leftSetID = (piece.side == StartEquipmentCatalog.Side.left) ? lastDerivedSetID : CompositionAssignment.NO_SET;
				if (item != null && rail.startPutToInventory(tokenCore, hiddenHuman, place, item)) counts[0]++;
			}
			// containers and what they hold so far (inventory concept V5)
			List<SimulationObject> containers = new ArrayList<SimulationObject>();
			Map<SimulationObject, List<SimulationObject>> contents = new HashMap<SimulationObject, List<SimulationObject>>();
			for (String className : entry.items) {
				SimulationObject prototype = prototype(className);
				StartEquipment.Decision decision = StartEquipment.decide(inventory, containers, contents, prototype);
				Item item = createCarried(className, StartEquipmentCatalog.Side.none, at, Material.nothing, CompositionAssignment.NO_SET);
				if (item == null) continue;
				owned.add(item);
				if (decision.isInContainer()) {
					if (rail.startPutIntoContainer(tokenCore, decision.container, item)) {
						contents.get(decision.container).add(item);
						counts[0]++;
					}
					else counts[1]++;
				}
				else if (!decision.isNowhere() && rail.startPutToInventory(tokenCore, hiddenHuman, decision.place, item)) counts[0]++;
				else counts[1]++;	// it stays where it was created: at the feet of the human
				if (item instanceof IContainer) {
					containers.add(item);
					contents.put(item, new ArrayList<SimulationObject>());
				}
			}
			// the liquids into their containers (a jug of beer, a waterskin of water)
			for (String className : entry.contents) {
				SimulationObject prototype = prototype(className);
				StartEquipment.Decision decision = StartEquipment.decide(inventory, containers, contents, prototype);
				if (!decision.isInContainer()) { counts[2]++; continue; }
				Item liquid = createCarried(className, StartEquipmentCatalog.Side.none, at, Material.nothing, CompositionAssignment.NO_SET);
				if (liquid != null) owned.add(liquid);
				if (liquid != null && rail.startPutIntoContainer(tokenCore, decision.container, liquid)) {
					contents.get(decision.container).add(liquid);
					counts[0]++;
				}
				else counts[2]++;
			}
		}
		if (inventory.isFree(InventoryPlace.mouth)) {
			Item bread = createCarried("org.socialworld.objects.concrete.eatable.bakery.Bread", StartEquipmentCatalog.Side.none, at,
					Material.nothing, CompositionAssignment.NO_SET);
			if (bread != null) owned.add(bread);
			if (bread != null && rail.startPutToInventory(tokenCore, hiddenHuman, InventoryPlace.mouth, bread)) counts[3]++;
		}
	}

	/**
	 * Puts the start food into the mouth of a new animal (animal plan E5), by the rail inventory like the start
	 * equipment of the humans.
	 *
	 * @return true if the food is in the mouth
	 */
	private boolean feed(IncompleteSimulationObject animal, String foodClass) {
		if (!(animal.getHiddenObject() instanceof HiddenAnimal)) return false;
		Position at = animal.getObject().getPosition(tokenCore);
		Item food = createCarried(foodClass, StartEquipmentCatalog.Side.none, at, Material.nothing, CompositionAssignment.NO_SET);
		if (food == null) return false;
		return InventoryCalculator.getInstance().startPutToInventory(tokenCore, (HiddenAnimal) animal.getHiddenObject(),
				InventoryPlace.mouth, food);
	}

	/** An object of the class without state (and so without side), only to see where it fits (or nothing). */
	private static SimulationObject prototype(String className) {
		try {
			return (SimulationObject) Class.forName(className).getDeclaredConstructor().newInstance();
		} catch (ReflectiveOperationException | ClassCastException e) {
			return NoSimulationObject.getObjectNothing();
		}
	}

	private static EnumSide sideOf(StartEquipmentCatalog.Side side) {
		if (side == StartEquipmentCatalog.Side.left) return EnumSide.left;
		if (side == StartEquipmentCatalog.Side.right) return EnumSide.right;
		return EnumSide.none;
	}

	/**
	 * Creates an item at the position of its carrier, without drawing a start position. The side goes into the
	 * item's state through its hidden object, once at the creation (protection concept S3).
	 */
	private Item createCarried(String className, StartEquipmentCatalog.Side side, Position at, Material material, int partnerSetID) {
		IncompleteSimulationObject incomplete = createSimulationObject(SimulationObject_Type.item, className, at, material, partnerSetID);
		SimulationObject object = incomplete.getObject();
		if (!(object instanceof Item)) return null;
		EnumSide itemSide = sideOf(side);
		if (itemSide != EnumSide.none) {
			HiddenSimulationObject hidden = incomplete.getHiddenObject();
			if (hidden instanceof HiddenItem) ((HiddenItem) hidden).setSide(itemSide);
		}
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT) System.out.println("Equipment " + object.getClass().getSimpleName() + "(" + object.getObjectID() + ")");
		return (Item) object;
	}

	private IncompleteSimulationObject createSimulationObject(SimulationObject_Type simulationObjectType, String fullClassName) {
		return createSimulationObject(simulationObjectType, fullClassName, null, Material.nothing, CompositionAssignment.NO_SET);
	}

	/**
	 * @param material the main material asked for (start equipment, item class or composition step 2),
	 *                 Material.nothing for none
	 * @param partnerSetID the set of the other piece of the pair, CompositionAssignment.NO_SET for none
	 */
	private IncompleteSimulationObject createSimulationObject(SimulationObject_Type simulationObjectType,
			String fullClassName, Position startPosition, Material material, int partnerSetID) {

		int incompleteObjectIndex;
		int objectID;

		IncompleteSimulationObject incompleteObject = new IncompleteSimulationObject();
		SimulationObject createdObject = NoSimulationObject.getObjectNothing() ;

		if (GlobalSwitches.OUTPUT_CREATE_OBJECT_DETAILS) System.out.println("Erstellen SimObj > this.objectMaster.createSimulationObject: " + ActualTime.asTime().toString());
		incompleteObjectIndex = (startPosition == null)
				? this.objectMaster.createSimulationObject(simulationObjectType, fullClassName)
				: this.objectMaster.createSimulationObject(simulationObjectType, fullClassName, startPosition);
		if (incompleteObjectIndex >= 0) {
			objectID = this.objectMaster.getObjectIDForIncompleteObjectIndex(incompleteObjectIndex);
			if (objectID > 0) {
				incompleteObject = this.objectMaster.getIncompleteObject(incompleteObjectIndex, objectID);
				createdObject = incompleteObject.getObject();
				if (createdObject.isSimulationObject()) {
					MaterialSet set = deriveComposition(incompleteObject, simulationObjectType, fullClassName, material, partnerSetID);
					deriveSurface(incompleteObject, simulationObjectType, fullClassName, lastDerivedSetID, partnerSetID);
					deriveMass(incompleteObject, simulationObjectType, fullClassName, set);
					this.searchByPosition.addObject(createdObject);
					this.createdObjects.add(createdObject);
				}
			}
		}

		return incompleteObject;
	}

	/**
	 * The composition of a new instance (body build concept B3, 2026-11-25): the set of its template in
	 * swkind_materialset, variant objectID % number of variants; a human takes the template of the body build of
	 * its character. The set goes into the state at once, the row is saved after the creation (saveCompositions).
	 * A piece of the start equipment may ask for a material (equipment.csv Apron[leather], item class or composition
	 * step 2): then only the variants with that main material count. The right piece of a pair takes the set of
	 * the left one.
	 *
	 * @return the set given to the instance, null if it got none
	 */
	private MaterialSet deriveComposition(IncompleteSimulationObject incompleteObject, SimulationObject_Type type,
			String fullClassName, Material material, int partnerSetID) {
		int objectID = incompleteObject.getObject().getObjectID();
		boolean isHuman = (type == SimulationObject_Type.humanoid);
		String template = CompositionAssignment.templateName(CompositionAssignment.simpleName(fullClassName), isHuman,
				isHuman ? BodyBuildCatalog.getInstance().get(incompleteObject.getCharacterNumber()) : null);
		int[] variants = TableKindMaterialSet.getInstance().getMaterialSetIDs(template);
		int setID = CompositionAssignment.setID(variants, objectID, material, StartCreation::mainMaterialOf, partnerSetID);
		lastDerivedSetID = setID;
		if (setID == CompositionAssignment.NO_SET) {
			if (variants.length > 0) compositionsWithoutMaterial++;
			else compositionsWithoutSet++;
			return null;
		}
		MaterialSet set = TableMaterialSet.getInstance().getMaterialSet(setID);
		incompleteObject.getHiddenObject().setSomething(StateComposition.class.getName(),
				StateComposition.METHODNAME_SET_MATERIAL_SET, set);
		compositionRows.add(new int[] {objectID, setID});
		return set;
	}

	/**
	 * The surface of a new instance (appearance and features concept A7a, A7c, build plan B2.7, 2026-12-09), chosen by
	 * SurfaceAssignment from swkind_surfaceset: Human for a human, else class/main material of its composition, then
	 * the class; without a line the set of its composition; without a composition none. The set goes into
	 * StateAppearance at once (which derives the features); with its colours (deriveColours) it makes the row of
	 * swstate_appearance, saved after the creation (saveAppearances).
	 * The right piece of a pair takes the surface of the left one: a partner set is only given to the right piece,
	 * and only right after its left piece was made (equip), so the last surface is the one of the left piece.
	 */
	private void deriveSurface(IncompleteSimulationObject incompleteObject, SimulationObject_Type type,
			String fullClassName, int compositionSetID, int partnerCompositionSetID) {
		int objectID = incompleteObject.getObject().getObjectID();
		boolean isHuman = (type == SimulationObject_Type.humanoid);
		Material mainMaterial = (compositionSetID == CompositionAssignment.NO_SET) ? Material.nothing : mainMaterialOf(compositionSetID);
		int partner = (partnerCompositionSetID == CompositionAssignment.NO_SET) ? CompositionAssignment.NO_SET : lastSurfaceSetID;
		SurfaceAssignment.Choice choice = SurfaceAssignment.choose(CompositionAssignment.simpleName(fullClassName), isHuman,
				mainMaterial, TableKindSurfaceSet.getInstance()::getSurfaceSetIDs, objectID, compositionSetID, partner);
		lastSurfaceSetID = choice.setID;
		surfacesBySource[choice.source.ordinal()]++;
		if (choice.source != SurfaceAssignment.Source.none) {
			MaterialSet surface = TableMaterialSet.getInstance().getMaterialSet(choice.setID);
			incompleteObject.getHiddenObject().setSomething(StateAppearance.class.getName(),
					StateAppearance.METHODNAME_SET_SURFACE_SET, surface);
		}
		boolean rightPiece = (partnerCompositionSetID != CompositionAssignment.NO_SET);
		ColourAssignment.Choice colours = deriveColours(incompleteObject, isHuman, fullClassName, choice.setID,
				rightPiece ? lastColours : null);
		lastColours = colours;
		int[] colourSetIDs = new int[colours.size()];
		ColourSet[] colourSets = new ColourSet[colours.size()];
		for (int i = 0; i < colours.size(); i++) {
			colourSetIDs[i] = colours.setID(i);
			colourSets[i] = (colourSetIDs[i] == ColourAssignment.NO_SET) ? ColourSet.getObjectNothing()
					: TableColourSet.getInstance().getColourSet(colourSetIDs[i]);
		}
		// B3.7 (2026-12-14): the colours go into StateAppearance at once (which derives the brightness), as the surface
		incompleteObject.getHiddenObject().setSomething(StateAppearance.class.getName(),
				StateAppearance.METHODNAME_SET_COLOUR_SETS, colourSets);
		int surfaceSetID = (choice.source == SurfaceAssignment.Source.none) ? TableStateAppearance.NO_SURFACE_SET : choice.setID;
		appearanceRows.add(new TableStateAppearance.Row(objectID, surfaceSetID, colourSetIDs));
	}

	/**
	 * The colours of a new instance (appearance and features concept A5a, A5b; build plan B3.5, B3.6, 2026-12-14),
	 * chosen per colour surface by ColourAssignment from swkind_colourset: the palette of its class, else the natural
	 * colour set of its surface set (same ID). The right piece of a pair takes the colours of the left one.
	 */
	private ColourAssignment.Choice deriveColours(IncompleteSimulationObject incompleteObject, boolean isHuman,
			String fullClassName, int surfaceSetID, ColourAssignment.Choice partner) {
		SimulationObject object = incompleteObject.getObject();
		List<String> surfaces = new ArrayList<String>();
		for (PropertyName name : object.getUsedStateAppearanceColourPropertyNames()) {
			if (surfaces.size() < StateAppearance.COUNT_COLOUR_SETS) surfaces.add(PaletteCatalog.surfaceName(name));
		}
		Material mainSurfaceMaterial = (surfaceSetID == CompositionAssignment.NO_SET) ? Material.nothing : mainMaterialOf(surfaceSetID);
		ColourAssignment.Choice choice = ColourAssignment.choose(CompositionAssignment.simpleName(fullClassName), isHuman,
				mainSurfaceMaterial, surfaces, TableKindColourSet.getInstance()::getColourSetIDs, object.getObjectID(),
				surfaceSetID, partner);
		for (int i = 0; i < choice.size(); i++) coloursBySource[choice.source(i).ordinal()]++;
		return choice;
	}

	/**
	 * The mass and the volume of a new instance (mass concept 3.2, 3.3, step 4, 2026-11-28): the typical mass of its
	 * class in mass.csv, spread by its objectID; a human by the body build of its character, the same key as for the
	 * composition. The volume comes from the mass and the densities of the set just given, 0 without a set. Both go
	 * into the state through the hidden object (grant mass); since 2026-11-30 they are saved with the world (D6).
	 */
	private void deriveMass(IncompleteSimulationObject incompleteObject, SimulationObject_Type type,
			String fullClassName, MaterialSet set) {
		int objectID = incompleteObject.getObject().getObjectID();
		boolean isHuman = (type == SimulationObject_Type.humanoid);
		String key = CompositionAssignment.templateName(CompositionAssignment.simpleName(fullClassName), isHuman,
				isHuman ? BodyBuildCatalog.getInstance().get(incompleteObject.getCharacterNumber()) : null);
		MassCatalog.Entry entry = MassCatalog.getInstance().get(key);
		if (entry == null) {
			massesWithoutEntry++;
			return;
		}
		int grams = MassAssignment.grams(entry, key, objectID);
		float volume = MassAssignment.volume(grams, MassAssignment.shares(set, tokenCore));
		incompleteObject.getHiddenObject().setMass(grams, volume);
		massesSet++;
		if (volume == 0f) volumesZero++;
	}

	/** @return the main material (largest share) of a material set, Material.nothing if it has none */
	private static Material mainMaterialOf(int setID) {
		MaterialSet set = TableMaterialSet.getInstance().getMaterialSet(setID);
		Object main = set.getMain();
		return (main instanceof Material) ? (Material) main : Material.nothing;
	}

	/**
	 * Saves the start world (save concept D9, step 5, 2026-11-30): every object writes itself into the sw_ tables.
	 * The rows of sw_object come first, so the compositions written after them find their objects.
	 */
	private void saveWorld() {
		long start = System.currentTimeMillis();
		WorldSaving.Result result = WorldSaving.saveStartWorld(createdObjects, groundFingerprint);
		String line = result + " (" + (System.currentTimeMillis() - start) / 1000 + " s)";
		if (result.succeeded()) System.out.println(line);
		else System.err.println(line);
	}

	/**
	 * Writes the appearance of every instance of the new world into swstate_appearance, which the start emptied
	 * (B3.6, F3): one whole row with the colour sets and the surface set. Says where the surfaces and the colours come
	 * from and how many rows arrived.
	 */
	private void saveAppearances() {
		long start = System.currentTimeMillis();
		TableStateAppearance table = TableStateAppearance.getInstance();
		int written = table.write(appearanceRows);
		int[] counted = table.countRows();
		long seconds = (System.currentTimeMillis() - start) / 1000;
		System.out.println("Surface: " + surfacesBySource[SurfaceAssignment.Source.catalog.ordinal()] + " from surface.csv (swkind_surfaceset), "
				+ surfacesBySource[SurfaceAssignment.Source.composition.ordinal()] + " from the composition, "
				+ surfacesBySource[SurfaceAssignment.Source.none.ordinal()] + " without; " + counted[1] + " of " + appearanceRows.size()
				+ " saved in swstate_appearance (" + seconds + " s)");
		System.out.println("Colour: " + coloursBySource[ColourAssignment.Source.palette.ordinal()] + " surfaces from palette.csv (swkind_colourset), "
				+ coloursBySource[ColourAssignment.Source.natural.ordinal()] + " natural (colour set of the surface set), "
				+ coloursBySource[ColourAssignment.Source.none.ordinal()] + " without; " + counted[0] + " of " + appearanceRows.size()
				+ " rows in swstate_appearance");
		if (written < 0 || counted[0] < appearanceRows.size()) {
			System.out.println("Surface, colour: WARNING, rows are missing in swstate_appearance (" + written + " written)");
		}
	}

	/**
	 * The images of the materials at the start (concept appearance and features 7b.6, build plan M11 N6, F3, 2026-12-15):
	 * per human first every own thing of the start equipment, also in containers, as one encounter with its main
	 * material and its features; then the materials everyone knows ("*") with their true appearance, one encounter
	 * each; then those of the line of the character number in swcat_materialknowledge, tradeEncounters encounters each.
	 * The main material and the appearance are set when the things are created, so the images can be learned before
	 * the world is saved; WorldSaving writes them into swknldg_materialimage with the humans (N7).
	 */
	private void learnMaterialImages(List<Human> humans, List<HiddenHumanoid> hiddenHumans, List<Integer> characterNumbers,
			List<List<Item>> ownThings) {
		long start = System.currentTimeMillis();
		InterpretationCatalog parameters = InterpretationCatalog.getInstance();
		for (String problem : parameters.getProblems()) System.err.println("InterpretationCatalog: " + problem);
		MaterialKnowledgeCatalog knowledge = MaterialKnowledgeCatalog.getInstance();
		for (String problem : knowledge.getProblems()) System.err.println("MaterialKnowledgeCatalog: " + problem);
		AppearanceCatalog appearances = AppearanceCatalog.getInstance();
		int cap = wholeOf(parameters.get(InterpretationCatalog.IMAGE_CAP));
		int trade = wholeOf(parameters.get(InterpretationCatalog.TRADE_ENCOUNTERS));

		int[] encounters = new int[3];	// own things, everyone, trade
		for (int i = 0; i < humans.size(); i++) {
			HiddenHumanoid hidden = hiddenHumans.get(i);
			for (Item thing : ownThings.get(i)) {
				Material material = MaterialEncounter.mainMaterialOf(thing, tokenCore);
				if (material == Material.nothing) continue;
				hidden.learnMaterial(material, MaterialEncounter.featuresOf(thing, tokenCore), 1, cap);
				encounters[0]++;
			}
			for (Material material : knowledge.everyone()) {
				hidden.learnMaterial(material, MaterialEncounter.featuresOf(appearances.get(material)), 1, cap);
				encounters[1]++;
			}
			for (Material material : knowledge.get(characterNumbers.get(i))) {
				hidden.learnMaterial(material, MaterialEncounter.featuresOf(appearances.get(material)), trade, cap);
				encounters[2]++;
			}
		}
		System.out.println("Material images: " + humans.size() + " humans, " + encounters[0] + " own things, " + encounters[1]
				+ " known by everyone, " + encounters[2] + " of the trade (x" + trade + ", cap " + cap + "); saved with the world ("
				+ (System.currentTimeMillis() - start) / 1000 + " s)");
	}

	/** @return the value of the catalog as a whole number, at least 1 (1 if it is missing) */
	private static int wholeOf(double value) {
		return Double.isNaN(value) ? 1 : Math.max(1, (int) Math.round(value));
	}

	/** Writes the derived compositions into swstate_composition, one row per instance, and says how many arrived. */
	private void saveCompositions() {
		long start = System.currentTimeMillis();
		TableStateComposition table = new TableStateComposition();
		for (int[] row : compositionRows) table.insert(row[0], row[1]);
		table.select(1, "", "");
		int saved = table.rowCount();
		System.out.println("Composition: derived from swkind_materialset and saved, " + saved + " of " + compositionRows.size()
				+ " rows in swstate_composition, " + compositionsWithoutSet + " objects without template, "
				+ compositionsWithoutMaterial + " without a variant of the material asked for ("
				+ (System.currentTimeMillis() - start) / 1000 + " s)");
		if (saved < compositionRows.size()) {
			System.out.println("Composition: WARNING, rows are missing (no row in sw_object for the ID? press FillObject)");
		}
	}
}
