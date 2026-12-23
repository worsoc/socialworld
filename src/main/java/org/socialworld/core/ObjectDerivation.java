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
import java.util.List;

import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.ColourSet;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.datasource.createObjects.BodyBuildCatalog;
import org.socialworld.datasource.createObjects.ColourAssignment;
import org.socialworld.datasource.createObjects.CompositionAssignment;
import org.socialworld.datasource.createObjects.MassAssignment;
import org.socialworld.datasource.createObjects.MassCatalog;
import org.socialworld.datasource.createObjects.PaletteCatalog;
import org.socialworld.datasource.createObjects.SurfaceAssignment;
import org.socialworld.datasource.tablesSimulation.propertySets.TableColourSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindColourSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindMaterialSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindSurfaceSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableMaterialSet;
import org.socialworld.datasource.tablesSimulation.states.TableStateAppearance;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.SimulationObject_Type;
import org.socialworld.objects.concrete.StateAppearance;
import org.socialworld.objects.concrete.StateComposition;

/**
 * Derives what a new instance needs besides its class (animal plan E3.3a, 2026-12-23, taken out of StartCreation):
 * the composition, the surface, the colours and the mass, each from its catalog table, the right piece of a pair
 * like the left one. The values go into the state at once; the rows of swstate_composition and swstate_appearance
 * are collected here and written by the one who creates (StartCreation after the start, RuntimeCreation at once).
 * Used by StartCreation and RuntimeCreation, so a thing made in the run gets what one made at the start gets.
 */
final class ObjectDerivation {

	private static final AccessTokenCore tokenCore = AccessTokenCore.getValid();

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

	/**
	 * Composition, surface with colours and mass of a new instance, in this order (the surface and the mass need the
	 * composition).
	 */
	void derive(IncompleteSimulationObject incompleteObject, SimulationObject_Type type, String fullClassName,
			Material material, int partnerSetID) {
		MaterialSet set = deriveComposition(incompleteObject, type, fullClassName, material, partnerSetID);
		deriveSurface(incompleteObject, type, fullClassName, lastDerivedSetID, partnerSetID);
		deriveMass(incompleteObject, type, fullClassName, set);
	}

	/** @return the set the last instance got, CompositionAssignment.NO_SET if none (for the right piece of a pair) */
	int lastDerivedSetID() {
		return lastDerivedSetID;
	}

	/** @return the rows (objectID, setID) of swstate_composition collected since the last clear */
	List<int[]> compositionRows() {
		return compositionRows;
	}

	/** @return the rows of swstate_appearance collected since the last clear */
	List<TableStateAppearance.Row> appearanceRows() {
		return appearanceRows;
	}

	/** Forgets the rows collected (after they were written), not the counts. */
	void clearRows() {
		compositionRows.clear();
		appearanceRows.clear();
	}

	int compositionsWithoutSet() {
		return compositionsWithoutSet;
	}

	int compositionsWithoutMaterial() {
		return compositionsWithoutMaterial;
	}

	int surfacesBy(SurfaceAssignment.Source source) {
		return surfacesBySource[source.ordinal()];
	}

	int coloursBy(ColourAssignment.Source source) {
		return coloursBySource[source.ordinal()];
	}

	int massesSet() {
		return massesSet;
	}

	int massesWithoutEntry() {
		return massesWithoutEntry;
	}

	int volumesZero() {
		return volumesZero;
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
		int setID = CompositionAssignment.setID(variants, objectID, material, ObjectDerivation::mainMaterialOf, partnerSetID);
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
	static Material mainMaterialOf(int setID) {
		MaterialSet set = TableMaterialSet.getInstance().getMaterialSet(setID);
		Object main = set.getMain();
		return (main instanceof Material) ? (Material) main : Material.nothing;
	}
}
