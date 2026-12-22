/*
 * Social World
 * Copyright (C) 2020  Mathias Sikos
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
package org.socialworld.attributes;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

import org.socialworld.calculation.PropertyUsingAs;
import org.socialworld.calculation.Type;
import org.socialworld.conversation.Relation;

/**
 * The enumeration PropertyName names all properties that can be queried from simulation objects,
 * their states, events, actions and further properties.
 *
 * The indices 0-4 are not properties but query modes of a property request
 * (GetProperty in the expression trees): method, isA, check and isElem.
 * The other indices are grouped by area, for example 1001xxx for the simulation object,
 * 1101xxx and the following for its states, 2001xxx for events.
 *
 * The name of a property is also its name as a value (Value) when it is read.
 * For each property name the meta information holds the type and the purposes (PropertyUsingAs)
 * it may be used for.
 */
public enum PropertyName {

	
	unknown(0), 
	method(1),
	isA(2),
	check(3),
	isElem(4),
	
	simobj_position(1001001),
	simobj_attributeArray(1001011),
	simobj_directionMove(1001021), simobj_directionChest(1001022), simobj_directionActiveMove(1001023),
	// active and passive velocity of the technical position movement (movement concept G1, 2026-11-19);
	// not the same as simobj_directionActiveMove, the move direction of an animal loaded from the database
	simobj_velocityActive(1001024), simobj_velocityPassive(1001025),
	// mass in grams and volume in cm3 of every simulation object (mass concept D1, D3, 2026-11-27)
	simobj_mass(1001026), simobj_volume(1001027),
	simobj_knowledge(1001041),
	// the images of the materials a being knows (concept appearance and features 7b, build plan M11 N5, 2026-12-15)
	simobj_materialImages(1001042),

	stateSeer(1101000),
	stateSeer_directionView(1101001),
	stateSeer_propsSeer(1101002),
	stateSeer_bestPercipiencePerpendicular(1101003),
	propsSeer_sizeDistanceRelationThreshold(1101101),
	propsSeer_angleViewPerceivingEvents(1101102),
	propsSeer_angleViewPerceivingEventsInRadians(1101103),
	propsSeer_angleViewPerceivingObjects(1101104),
	propsSeer_angleViewPerceivingObjectsInRadians(1101105),

	stateInventory(1102000),
	stateInventory_inventory(1102001),
	inventory_shirt(1102031),
	inventory_trousers(1102032),
	inventory_cap(1102034),
	inventory_leftHand(1102011),
	inventory_rightHand(1102012),
	inventory_leftSock(1102013),
	inventory_rightSock(1102014),
	inventory_leftShoe(1102015),
	inventory_rightShoe(1102016),
	inventory_mouth(1102021),

	stateBody(1103000),
	
	stateComposition(1104000),
	stateComposition_materialSet(1104001),
	stateComposition_mainMaterial(1104002),
	materialSet_materials(1104101),
	materialSet_mainMaterial(1104102),
	
	stateAppearance(1105000),
	stateAppearance_mainColour(1105001),
	stateAppearance_colourFrontside(1105011),
	stateAppearance_colourBackside(1105012),
	stateAppearance_colourLeftside(1105013),
	stateAppearance_colourRightside(1105014),
	stateAppearance_colourUpperside(1105015),
	stateAppearance_colourLowerside(1105016),
	stateAppearance_colourInside(1105017),
	stateAppearance_colourSkin(1105021),
	stateAppearance_colourHair(1105022),
	stateAppearance_colourBeard(1105023),
	stateAppearance_colourEye(1105024),
	stateAppearance_colourHead(1105031),
	stateAppearance_colourBreast(1105032),
	stateAppearance_colourBack(1105033),
	stateAppearance_colourTail(1105034),
	stateAppearance_colourLegs(1105035),
	stateAppearance_colourArms(1105036),
	stateAppearance_colourLeave(1105041),
	stateAppearance_colourFruit(1105042),
	stateAppearance_colourBlossom(1105043),
	// since 2026-12-09 (appearance build plan B2.6): the surface set and per feature its set and main value;
	// the brightness (1105062, 1105072) comes from the colours (build plan B3.7, 2026-12-14)
	stateAppearance_surfaceSet(1105051),
	stateAppearance_glossSet(1105061),
	stateAppearance_brightnessSet(1105062),
	stateAppearance_wetnessSet(1105063),
	stateAppearance_smoothnessSet(1105064),
	stateAppearance_hardnessSet(1105065),
	stateAppearance_temperatureSet(1105066),
	stateAppearance_soundSet(1105067),
	stateAppearance_smellSet(1105068),
	stateAppearance_mainGloss(1105071),
	stateAppearance_mainBrightness(1105072),
	stateAppearance_mainWetness(1105073),
	stateAppearance_mainSmoothness(1105074),
	stateAppearance_mainHardness(1105075),
	stateAppearance_mainTemperature(1105076),
	stateAppearance_mainSound(1105077),
	stateAppearance_mainSmell(1105078),
	colourSet_colours(1105101),
	//colourSet_portions(1105102),
	//colourSet_types(1105103),
	colourSet_mainColour(1105104),
	stateAppearance_dimension(1105200),
	dimension_height_m(1105201),
	dimension_height_mm(1105202),
	dimension_width_m(1105203),
	dimension_width_mm(1105204),
	dimension_depth_m(1105205),
	dimension_depth_mm(1105206),
	// the sets of the features of the appearance (appearance and features concept A2, build plan B1.4, 2026-12-08)
	glossSet_glosses(1105301),
	glossSet_mainGloss(1105302),
	brightnessSet_brightnesses(1105311),
	brightnessSet_mainBrightness(1105312),
	wetnessSet_wetnesses(1105321),
	wetnessSet_mainWetness(1105322),
	smoothnessSet_smoothnesses(1105331),
	smoothnessSet_mainSmoothness(1105332),
	hardnessSet_hardnesses(1105341),
	hardnessSet_mainHardness(1105342),
	temperatureSet_temperatures(1105351),
	temperatureSet_mainTemperature(1105352),
	soundSet_sounds(1105361),
	soundSet_mainSound(1105362),
	smellSet_smells(1105371),
	smellSet_mainSmell(1105372),
	
	statePerceptible(1106000),
	statePerceptible_position(1106001),
	statePerceptible_cuboid(1106002),
	
	stateEatable(1107000),
	stateEatable_nutrientSet(1107001),
	stateEatable_tasteSet(1107002),
	stateEatable_mainNutrient(1107003),
	stateEatable_mainTaste(1107004),
	nutrientSet_nutrients(1107101),
	nutrientSet_mainNutrient(1107102),
	tasteSet_tastes(1107201),
	tasteSet_mainTaste(1107202),
	
	stateRunning(1108000),
	stateRunning_speed(1108001),
	stateRunning_numberLegs(1108002),
	stateRunning_directionRun(1108003),
	
	
	stateFlying(1109000),
	stateFlying_widthWings(1109001),
	stateFlying_numberWings(1109002),
	stateFlying_directionFly(1109003),

	// animal plan H2 (2026-12-22): the talks of a being that speaks (ISpeaking)
	stateTalk(1110000),
	stateTalk_talks(1110001),
	stateTalk_lastSaidSentence(1110002),

	// animal plan H3 (2026-12-22): the acquaintances of a being that knows others (ISocial)
	stateAcquaintance(1111000),
	
	
	event_position(2001001),
	event_direction(2001020),
	event_property_numeric_value(2002001),
	
	action_position(3001001),
	
	position_vector(4001001),
	
	direction(4002000),
	direction_vector(4002001),
	direction_power(4002002),
	
	vector(5001010),
	vector_x(5001011),
	vector_y(5001012),
	vector_z(5001013),
	vector_length(5001014),

	pathFromPathFinder(6001001),
	pathFromPathFinder_result(6001002);
	
	private final static int THREASHOLD_SIMPROPERTY = 2000000;

	private static final Map<String, PropertyName> NAME_CACHE = new HashMap<>();
	private static final Map<Integer, PropertyName> INDEX_CACHE = new HashMap<>();
	private static final Map<PropertyName, PropertyName> PARENT_STATE_CACHE = new HashMap<>();

	static {
		for (PropertyName prop : values()) {
			NAME_CACHE.put(prop.name(), prop);
			INDEX_CACHE.put(prop.index, prop);
		}
		// Parent-States vorab berechnen, um String-Operationen zur Laufzeit zu vermeiden
		for (PropertyName prop : values()) {
			PARENT_STATE_CACHE.put(prop, computeParentState(prop));
		}
	}
	
	private final int index;

	private PropertyName(int index) {
		this.index = index;
	}

	
	public int getIndex() {
		return index;
	}

	public static PropertyName getName(int index) {
		PropertyName prop = INDEX_CACHE.get(index);
		return (prop != null) ? prop : unknown;
	}

	public static PropertyName fromName(String name) {
		PropertyName prop = NAME_CACHE.get(name);
		return (prop != null) ? prop : unknown;
	}
	
	public Type getType() {
		switch (this) {
			case unknown: return Type.nothing; 
			case inventory_shirt:
			case inventory_trousers:
			case inventory_cap:
			case inventory_leftHand:
			case inventory_rightHand:
			case inventory_leftSock:
			case inventory_rightSock:
			case inventory_leftShoe:
			case inventory_rightShoe:
			case inventory_mouth:
				return Type.simulationObject;
			case simobj_attributeArray:
				return Type.attributeArray;
			case simobj_position:
			case simobj_knowledge:
			case simobj_materialImages:
			case simobj_directionMove: 
			case simobj_directionChest: 
			case stateSeer_directionView: 
			case simobj_directionActiveMove: 
			case simobj_velocityActive: 
			case simobj_velocityPassive: 
			case stateAppearance: 
			case stateInventory: 
			case stateSeer: 
				return Type.simObjProp; 
			case simobj_mass:
			case simobj_volume:
				return Type.floatingpoint;
			case event_position:
			case event_direction:
				return Type.eventProp; 
			case action_position:
				return Type.actionProp; 
			case direction: 
			case stateInventory_inventory: 
				return Type.simPropName;
			default: return Type.nothing;
		}
	}	

	
	public PropertyName toType(Type propertyType) {
		if (getType() == propertyType) return this;
		
		switch (propertyType) {
			case simObjProp:
				if (this.name().contains("position")) return simobj_position;
				if (this.name().contains("direction")) return simobj_directionMove;
				if (this.name().contains("dimension")) return stateAppearance_dimension;
				break;
			case eventProp:
				if (this.name().contains("position")) return event_position;
				if (this.name().contains("direction")) return event_direction;
				break;
			case actionProp:
				return action_position;
		}
		return unknown;
	}
	
	public String toString() {
		return this.name();
	}


	public static PropertyName forString(String name) {
		return fromName(name);
	}
	
	
	public PropertyName parentState() {
	
		return PARENT_STATE_CACHE.getOrDefault(this, unknown);
/*
		int index_ = name().indexOf("_");
		int indexState = name().indexOf("state");
		String parentStateName;
		
		if (index_ > 0 && indexState == 0) {
			parentStateName = name().substring(0, index_);
			return forString(parentStateName);
		}
		else {
			return unknown;
		}
*/
	}
	
	public boolean isSimProperty() {
		
		if (this.index < THREASHOLD_SIMPROPERTY) {
			return true;
		}
		
		return false;
		
	}

	public boolean checkIsUsableAsRelationObject(Relation relation) {
		
		switch (relation) {
			case carry: return (this.index >= 1102031 && this.index <= 1102021) ;
			default: return false;
		}
	}
	
	private static List<PropertyUsingAs> emptyPermissions = new ArrayList<PropertyUsingAs>();
//	private static PropertyUsingAs only_pathToKnowledgeValue[] = {PropertyUsingAs.pathToKnowledgeValue };
//	private static PropertyUsingAs only_knowledgeValue[] = {PropertyUsingAs.knowledgeValue };
//	private static PropertyUsingAs only_knowledgeRelationSubjectOrObject[] =  {PropertyUsingAs.knowledgeRelationSubject, PropertyUsingAs.knowledgeRelationObject };

	
	public  List<PropertyUsingAs> getUsingAsPermissions() {
		switch (this) {
		case simobj_position: return emptyPermissions;
//		case simobj_inventory: return only_knowledgeRelationSubjectOrObject;
		case simobj_directionMove: return emptyPermissions;
		case simobj_directionChest: return emptyPermissions;
		case stateSeer_directionView: return emptyPermissions;
		case simobj_directionActiveMove: return emptyPermissions;
		case position_vector: return emptyPermissions;
		default:			return emptyPermissions;
		}
	}
	
	private static PropertyName computeParentState(PropertyName prop) {
		String name = prop.name();
		int index_ = name.indexOf("_");
		if (index_ > 0 && name.startsWith("state")) {
			String parentStateName = name.substring(0, index_);
			return NAME_CACHE.getOrDefault(parentStateName, unknown);
		}
		return unknown;
	}

}
