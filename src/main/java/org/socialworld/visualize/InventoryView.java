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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.socialworld.actions.handle.InventoryPlace;
import java.util.LinkedHashMap;

import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.ColourSet;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;
import org.socialworld.objects.Animal;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.properties.IBurnable;
import org.socialworld.objects.properties.IProtective;
import org.socialworld.objects.properties.IValuable;

/**
 * What the inventory window shows of one figure, a human or, since animal plan B4e (2026-12-22), an animal
 * (2026-11-24): per place the item as text and, for a container, what
 * lies inside (nested containers indented). Only data, without Swing; it is read with the token of the display
 * (cluster visualize), which may read the places and the contents of containers.
 */
final class InventoryView {

	/** Containers inside containers are listed down to this depth. */
	static final int MAX_DEPTH = 3;
	static final String INDENT = "  ";
	static final String EMPTY = "\u2013";

	/** The reference for the burning line of the tooltip: there is no real temperature in the simulation yet. */
	static final float BURN_TEMPERATURE = 300f;
	static final float BURN_SECONDS = 10f;

	/**
	 * One place: the item as text (null if the place is empty), the lines of its properties for the tooltip
	 * (material, value, protection, burning; 2026-11-26) and the contents of a container.
	 */
	static final class Slot {
		final String item;
		final List<String> properties;
		final List<String> contents;

		Slot(String item, List<String> contents) {
			this(item, null, contents);
		}

		Slot(String item, List<String> properties, List<String> contents) {
			this.item = item;
			this.properties = (properties == null) ? Collections.<String>emptyList() : Collections.unmodifiableList(properties);
			this.contents = (contents == null) ? Collections.<String>emptyList() : Collections.unmodifiableList(contents);
		}

		boolean isEmpty() {
			return item == null;
		}

		/** The text in the slot: the item, for a container with the number of what is in it at the first level. */
		String text() {
			if (isEmpty()) return EMPTY;
			int count = 0;
			for (String line : contents) if (!line.startsWith(INDENT)) count++;
			return (count > 0) ? item + " (" + count + ")" : item;
		}
	}

	private static final Slot EMPTY_SLOT = new Slot(null, null);

	static final String FIGURE_HUMAN = "Mensch";
	static final String FIGURE_ANIMAL = "Tier";

	private final int objectID;
	// Mensch or Tier, for the title and the messages
	private final String figure;
	private final String message;
	private final Map<InventoryPlace, Slot> slots;
	// skin, hair and eyes of the human (appearance build plan B3.8, F6, 2026-12-14), null if not read
	private final String humanLine;

	private InventoryView(int objectID, String figure, String message, Map<InventoryPlace, Slot> slots) {
		this(objectID, figure, message, slots, null);
	}

	private InventoryView(int objectID, String figure, String message, Map<InventoryPlace, Slot> slots, String humanLine) {
		this.objectID = objectID;
		this.figure = figure;
		this.message = message;
		this.slots = slots;
		this.humanLine = humanLine;
	}

	static InventoryView none() {
		return new InventoryView(VisualModel.NO_OBJECT, null, "keine Figur ausgew\u00E4hlt", new EnumMap<InventoryPlace, Slot>(InventoryPlace.class));
	}

	/**
	 * @param figure
	 *            FIGURE_HUMAN or FIGURE_ANIMAL
	 */
	static InventoryView missing(int objectID, String figure) {
		return new InventoryView(objectID, figure, figure + " " + objectID + " gibt es nicht", new EnumMap<InventoryPlace, Slot>(InventoryPlace.class));
	}

	/** The view of a human with the given slots. */
	static InventoryView of(int objectID, Map<InventoryPlace, Slot> slots) {
		Map<InventoryPlace, Slot> copy = new EnumMap<InventoryPlace, Slot>(InventoryPlace.class);
		copy.putAll(slots);
		return new InventoryView(objectID, FIGURE_HUMAN, null, copy);
	}

	/** Mensch for a humanoid, Tier for every other animal. */
	static String figureOf(Animal animal) {
		return (animal instanceof Humanoid) ? FIGURE_HUMAN : FIGURE_ANIMAL;
	}

	/**
	 * Reads every place of the human or animal and the contents of the containers on them. Skin, hair and eyes
	 * are read only for a humanoid.
	 */
	static InventoryView read(int objectID, Animal animal, IAccessToken token) {
		Map<InventoryPlace, Slot> slots = new EnumMap<InventoryPlace, Slot>(InventoryPlace.class);
		for (InventoryPlace place : InventoryPlace.values()) {
			if (place == InventoryPlace.noWhere) continue;
			SimulationObject object = animal.getInventoryItem(token, place);
			if (!object.isSimulationObject()) continue;
			List<String> contents = new ArrayList<String>();
			addContents(object, token, "", 1, contents);
			slots.put(place, new Slot(describe(object), properties(object, token), contents));
		}
		String figure = figureOf(animal);
		String humanLine = FIGURE_HUMAN.equals(figure) ? humanLine(animal, token) : null;
		return new InventoryView(objectID, figure, null, slots, humanLine);
	}

	// the colours of a human shown in the window (F6), with a German name
	private static final PropertyName[] HUMAN_COLOURS = {PropertyName.stateAppearance_colourSkin,
			PropertyName.stateAppearance_colourHair, PropertyName.stateAppearance_colourEye};
	private static final String[] HUMAN_COLOUR_NAMES = {"Haut", "Haare", "Augen"};

	/**
	 * "Haut bisque · Haare black · Augen saddlebrown · Helligkeit bright": the main colour of skin, hair
	 * and eyes and the main brightness of the human (appearance build plan B3.8, F6, 2026-12-14); a colour that is not
	 * there is left out, null if there is nothing.
	 */
	static String humanLine(SimulationObject human, IAccessToken token) {
		StringBuilder line = new StringBuilder();
		for (int i = 0; i < HUMAN_COLOURS.length; i++) {
			Object set = human.getStateProperty(token, PropertyName.stateAppearance, HUMAN_COLOURS[i], HUMAN_COLOURS[i].name())
					.getObject(token, Type.simObjProp);
			Object main = (set instanceof ColourSet) ? ((ColourSet) set).getMain() : null;
			if (!(main instanceof Colour) || main == Colour.nothing) continue;
			if (line.length() > 0) line.append(" \u00B7 ");
			line.append(HUMAN_COLOUR_NAMES[i]).append(' ').append(((Colour) main).name());
		}
		String brightness = mainValue(human, token, PropertyName.stateAppearance_mainBrightness);
		if (brightness != null) {
			if (line.length() > 0) line.append(" \u00B7 ");
			line.append("Helligkeit ").append(brightness);
		}
		return (line.length() == 0) ? null : line.toString();
	}

	private static void addContents(SimulationObject container, IAccessToken token, String indent, int depth, List<String> lines) {
		if (depth > MAX_DEPTH) return;
		for (SimulationObject content : container.getContents(token)) {
			lines.add(indent + describe(content));
			addContents(content, token, indent + INDENT, depth + 1, lines);
		}
	}

	/**
	 * The properties of an item for the tooltip (2026-11-26, concept value and protection from the material): the
	 * material shares, read with the token of the display over the public route of the composition state, and what
	 * the interfaces IValuable, IProtective and IBurnable give. A line is left out if the item has nothing of it.
	 * Since 2026-11-29 (mass concept step 6) mass and volume after the material, read over the public route of the
	 * simulation object.
	 */
	static List<String> properties(SimulationObject object, IAccessToken token) {
		List<String> lines = new ArrayList<String>();
		String materials = materialLine(object, token);
		if (materials != null) lines.add(materials);
		String surface = surfaceLine(object, token);
		if (surface != null) lines.add(surface);
		String colours = colourLine(object, token);
		if (colours != null) lines.add(colours);
		String features = featureLine(object, token);
		if (features != null) lines.add(features);
		String mass = massLine(object, token);
		if (mass != null) lines.add(mass);
		if (object instanceof IValuable)
			lines.add("Wert: " + Math.round(((IValuable) object).getValue()));
		if (object instanceof IProtective) {
			IProtective protective = (IProtective) object;
			lines.add("Schutz: Stich " + Math.round(protective.getProtectionAgainstStab())
					+ " \u00B7 Keule " + Math.round(protective.getProtectionAgainstClub())
					+ " \u00B7 Hieb " + Math.round(protective.getProtectionAgainstStroke())
					+ " \u00B7 R\u00FCckhand " + Math.round(protective.getProtectionAgainstBackhand()));
		}
		if (object instanceof IBurnable) {
			IBurnable burnable = (IBurnable) object;
			lines.add(burnable.canBurn()
					? "Brennt: ja \u00B7 " + Math.round(BURN_TEMPERATURE) + " \u00B0C, " + Math.round(BURN_SECONDS) + " s: "
							+ percent(burnable.getIgnitionProbability(BURN_TEMPERATURE, BURN_SECONDS))
					: "Brennt: nein");
		}
		return lines;
	}

	/** "Material: steel 92 %, wood 5 %, leather 3 %", largest share first; null without a composition. */
	static String materialLine(SimulationObject object, IAccessToken token) {
		String shares = sharesOf(object, token, PropertyName.stateComposition, PropertyName.stateComposition_materialSet);
		return (shares == null) ? null : "Material: " + shares;
	}

	/**
	 * "Oberfl\u00E4che: leather 97 %, iron 3 %", or "Oberfl\u00E4che: wie Material" if it is the composition (A7a);
	 * null without a surface set (appearance build plan B2.8, 2026-12-09).
	 */
	static String surfaceLine(SimulationObject object, IAccessToken token) {
		String surface = sharesOf(object, token, PropertyName.stateAppearance, PropertyName.stateAppearance_surfaceSet);
		if (surface == null) return null;
		String composition = sharesOf(object, token, PropertyName.stateComposition, PropertyName.stateComposition_materialSet);
		return "Oberfl\u00E4che: " + (surface.equals(composition) ? "wie Material" : surface);
	}

	// the features in the order of the concept (7a.2), with a short German name; the brightness since B3.8
	private static final PropertyName[] FEATURES = {PropertyName.stateAppearance_mainGloss,
			PropertyName.stateAppearance_mainBrightness, PropertyName.stateAppearance_mainWetness, PropertyName.stateAppearance_mainSmoothness,
			PropertyName.stateAppearance_mainHardness, PropertyName.stateAppearance_mainTemperature,
			PropertyName.stateAppearance_mainSound, PropertyName.stateAppearance_mainSmell};
	private static final String[] FEATURE_NAMES = {"Glanz", "Helligkeit", "N\u00E4sse", "Gl\u00E4tte", "H\u00E4rte", "W\u00E4rme",
			"Klang", "Geruch"};

	/**
	 * "Merkmale: Glanz satin \u00B7 N\u00E4sse dry \u00B7 \u2026", the main value of every feature of the surface
	 * (E4); a feature without a main value is left out, null if none has one.
	 */
	static String featureLine(SimulationObject object, IAccessToken token) {
		StringBuilder line = new StringBuilder();
		for (int i = 0; i < FEATURES.length; i++) {
			String main = mainValue(object, token, FEATURES[i]);
			if (main == null) continue;
			if (line.length() > 0) line.append(" \u00B7 ");
			line.append(FEATURE_NAMES[i]).append(' ').append(main);
		}
		return (line.length() == 0) ? null : "Merkmale: " + line;
	}

	/** @return the name of a main value of the appearance, null if there is none (nothing counts as none, B3.8) */
	private static String mainValue(SimulationObject object, IAccessToken token, PropertyName feature) {
		Object main = object.getStateProperty(token, PropertyName.stateAppearance, feature, feature.name())
				.getObject(token, Type.enumProp);
		if (!(main instanceof Enum) || ((Enum<?>) main).name().equals("nothing")) return null;
		return ((Enum<?>) main).name();
	}

	/**
	 * "Farbe: navy 100 %" if all colour surfaces have the same colours, else per group of surfaces with the same
	 * colours "Farbe: vorne, hinten navy 100 % \u00B7 oben white 70 %, black 30 %" in the order of the surfaces
	 * (appearance build plan B3.8, F6, 2026-12-14); a surface without colour is left out, null if none has one.
	 */
	static String colourLine(SimulationObject object, IAccessToken token) {
		Map<String, List<String>> surfacesByColours = new LinkedHashMap<String, List<String>>();
		PropertyName[] surfaces = object.getUsedStateAppearanceColourPropertyNames();
		int coloured = 0;
		for (PropertyName surface : surfaces) {
			Object set = object.getStateProperty(token, PropertyName.stateAppearance, surface, surface.name())
					.getObject(token, Type.simObjProp);
			if (!(set instanceof ColourSet)) continue;
			String colours = colourSharesOf((ColourSet) set, token);
			if (colours == null) continue;
			surfacesByColours.computeIfAbsent(colours, k -> new ArrayList<String>()).add(surfaceName(surface));
			coloured++;
		}
		if (surfacesByColours.isEmpty()) return null;
		if (surfacesByColours.size() == 1 && coloured == surfaces.length) return "Farbe: " + surfacesByColours.keySet().iterator().next();
		StringBuilder line = new StringBuilder();
		for (Map.Entry<String, List<String>> group : surfacesByColours.entrySet()) {
			if (line.length() > 0) line.append(" \u00B7 ");
			line.append(String.join(", ", group.getValue())).append(' ').append(group.getKey());
		}
		return "Farbe: " + line;
	}

	/** "white 70 %, black 30 %" of a colour set, largest share first; null without colours. */
	private static String colourSharesOf(ColourSet set, IAccessToken token) {
		List<Object[]> shares = new ArrayList<Object[]>();
		for (Colour colour : Colour.values()) {
			if (colour == Colour.nothing) continue;
			ValueProperty vpShare = set.getProperty(token, PropertyName.event_property_numeric_value, "portion_Colour_" + colour.name());
			if (!vpShare.isValid()) continue;
			Object share = vpShare.getObject(token, Type.integer);
			if (share instanceof Integer && (Integer) share > 0) shares.add(new Object[] {colour, share});
		}
		if (shares.isEmpty()) return null;
		shares.sort(Comparator.comparingInt((Object[] pair) -> (Integer) pair[1]).reversed());
		StringBuilder line = new StringBuilder();
		for (int i = 0; i < shares.size(); i++) {
			if (i > 0) line.append(", ");
			line.append(((Colour) shares.get(i)[0]).name()).append(' ').append(shares.get(i)[1]).append(" %");
		}
		return line.toString();
	}

	/** The German short name of a colour surface, from the ending of its property name. */
	static String surfaceName(PropertyName surface) {
		String ending = surface.name().replace("stateAppearance_colour", "").toLowerCase(Locale.ROOT);
		switch (ending) {
		case "frontside": return "vorne";
		case "backside": return "hinten";
		case "leftside": return "links";
		case "rightside": return "rechts";
		case "upperside": return "oben";
		case "lowerside": return "unten";
		case "inside": return "innen";
		case "head": return "Kopf";
		case "breast": return "Brust";
		case "back": return "R\u00FCcken";
		case "tail": return "Schwanz";
		case "legs": return "Beine";
		case "arms": return "Arme";
		case "skin": return "Haut";
		case "hair": return "Haare";
		case "beard": return "Bart";
		case "eye": return "Augen";
		case "leave": return "Bl\u00E4tter";
		case "fruit": return "Frucht";
		case "blossom": return "Bl\u00FCte";
		default: return ending;
		}
	}

	/** "steel 92 %, wood 5 %, leather 3 %" of a material set of a state, largest share first; null without one. */
	private static String sharesOf(SimulationObject object, IAccessToken token, PropertyName state, PropertyName setName) {
		ValueProperty vpSet = object.getStateProperty(token, state, setName, setName.name());
		Object set = vpSet.getObject(token, Type.simObjProp);
		if (!(set instanceof MaterialSet)) return null;
		List<Object[]> shares = new ArrayList<Object[]>();
		for (Material material : Material.values()) {
			if (material == Material.nothing) continue;
			ValueProperty vpShare = ((MaterialSet) set).getProperty(token, PropertyName.event_property_numeric_value,
					"portion_Material_" + material.name());
			if (!vpShare.isValid()) continue;
			Object share = vpShare.getObject(token, Type.integer);
			if (share instanceof Integer && (Integer) share > 0) shares.add(new Object[] {material, share});
		}
		if (shares.isEmpty()) return null;
		shares.sort(Comparator.comparingInt((Object[] pair) -> (Integer) pair[1]).reversed());
		StringBuilder line = new StringBuilder();
		for (int i = 0; i < shares.size(); i++) {
			if (i > 0) line.append(", ");
			line.append(((Material) shares.get(i)[0]).name()).append(' ').append(shares.get(i)[1]).append(" %");
		}
		return line.toString();
	}

	/** "Masse: 800 g \u00B7 Volumen: 102 cm\u00B3" in whole numbers, "<1 cm\u00B3" for a small volume; null without mass. */
	static String massLine(SimulationObject object, IAccessToken token) {
		float mass = readFloat(object, token, PropertyName.simobj_mass);
		if (mass <= 0f) return null;
		float volume = readFloat(object, token, PropertyName.simobj_volume);
		String cm3 = (volume > 0f && volume < 0.5f) ? "<1" : String.valueOf(Math.round(volume));
		return "Masse: " + Math.round(mass) + " g \u00B7 Volumen: " + cm3 + " cm\u00B3";
	}

	private static float readFloat(SimulationObject object, IAccessToken token, PropertyName prop) {
		Object value = object.getProperty(token, prop, prop.name()).getObject(token, Type.floatingpoint);
		return (value instanceof Float) ? (Float) value : 0f;
	}

	/** A probability as percent: whole numbers, "<1 %" for a small one above 0. */
	static String percent(double probability) {
		if (probability <= 0) return "0 %";
		if (probability < 0.005) return "<1 %";
		return String.format(Locale.ROOT, "%d %%", Math.round(probability * 100));
	}

	/** The item as in the Action Creation Tool: ID and class name. */
	static String describe(SimulationObject object) {
		return object.isSimulationObject() ? object.getObjectID() + " " + object.getClass().getSimpleName() : EMPTY;
	}

	int getObjectID() {
		return objectID;
	}

	/** Not null if there is nothing to show (no figure selected, the figure does not exist). */
	String getMessage() {
		return message;
	}

	Slot slot(InventoryPlace place) {
		Slot slot = slots.get(place);
		return (slot == null) ? EMPTY_SLOT : slot;
	}

	/** An empty upper body or legs place is taken by a dress all the same. */
	boolean isCoveredByDress(InventoryPlace place) {
		return (place == InventoryPlace.upperBody || place == InventoryPlace.legs)
				&& slot(place).isEmpty() && !slot(InventoryPlace.dress).isEmpty();
	}

	int countOccupied() {
		return slots.size();
	}

	/** Everything inside containers, at every depth. */
	int countInContainers() {
		int count = 0;
		for (Slot slot : slots.values()) count += slot.contents.size();
		return count;
	}

	static int countPlaces() {
		return InventoryPlace.values().length - 1;	// without noWhere
	}

	String title() {
		return (objectID == VisualModel.NO_OBJECT) ? "Inventar" : "Inventar " + figure + " " + objectID;
	}

	/** The line with skin, hair, eyes and brightness of the human (F6), a blank if there is none. */
	String humanAppearance() {
		return (humanLine == null) ? " " : humanLine;
	}

	String summary() {
		if (message != null) return message;
		return countOccupied() + " von " + countPlaces() + " Pl\u00E4tzen belegt, " + countInContainers() + " Items in Beh\u00E4ltern";
	}

	/** One line per container with its contents, for the list below the figure. */
	List<String> contentLines() {
		List<String> lines = new ArrayList<String>();
		for (Map.Entry<InventoryPlace, Slot> entry : slots.entrySet()) {
			Slot slot = entry.getValue();
			if (slot.contents.isEmpty()) continue;
			lines.add(InventorySlotLayout.label(entry.getKey()) + ": " + slot.item);
			for (String content : slot.contents) lines.add(INDENT + INDENT + content);
		}
		return lines;
	}
}
