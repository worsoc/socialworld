
/*
* Social World
* Copyright (C) 2022  Mathias Sikos
* Written with the assistance of Claude (Anthropic), 2026
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.  
*
* or see http://www.gnu.org/licenses/gpl-2.0.html
*
*/
package org.socialworld.tools;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.socialworld.actions.handle.Inventory;
import org.socialworld.attributes.AttributeArray;
import org.socialworld.attributes.Direction;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.SVVector;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Brightness;
import org.socialworld.attributes.properties.Wetness;
import org.socialworld.attributes.properties.Smoothness;
import org.socialworld.attributes.properties.Hardness;
import org.socialworld.attributes.properties.Temperature;
import org.socialworld.attributes.properties.Sound;
import org.socialworld.attributes.properties.Smell;
import org.socialworld.calculation.Type;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.Animal;
import org.socialworld.objects.God;
import org.socialworld.objects.Human;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.Item;
import org.socialworld.objects.Magic;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.concrete.Food;
import org.socialworld.objects.concrete.StateAppearance;
import org.socialworld.objects.concrete.StateComposition;
import org.socialworld.objects.concrete.StateEatable;
import org.socialworld.objects.concrete.StatePerceptible;
import org.socialworld.objects.concrete.animals.Mammal;
import org.socialworld.objects.concrete.animals.Primate;
import org.socialworld.objects.concrete.animals.StateBody;
import org.socialworld.objects.concrete.animals.StateInventory;
import org.socialworld.objects.concrete.animals.StateSeer;
import org.socialworld.objects.concrete.animals.mammals.Dog;
import org.socialworld.objects.concrete.eatable.Fruit;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.objects.grouping.SognFood;
import org.socialworld.objects.grouping.SognMammal;

public class SimulationMetaInformation {

	
	public static final String CLASSNAME_ENUM_INDEX = "enumIndex";
	public static final String METHODNAME_ENUM_GETINDEX = "getIndex";

	public static final String CLASSNAME_SWT_SIMOBJECT = Type.simulationObject.getIndexWithSWTPraefix();

	private static SimulationMetaInformation instance;
	
	
	private SimulationMetaInformation() {
		
	}
	
	/**
	 * The classes that stand for a grouping number of their own (animal plan C1, 2026-12-21). Every other grouping
	 * number goes up level by level until it reaches one of them (see {@link #classesForGroupingNumber(int)}).
	 */
	private static final Map<Integer, MetaSource> CLASS_OF_GROUPING_NUMBER = new LinkedHashMap<Integer, MetaSource>();
	static {
		put(GroupingPraefix.GROUPING_NUMBER_ALL_OBJECTS, "SimulationObject", SimulationObject::getPropertiesMetaInfos, SimulationObject::getResultingKFCs);
		put(GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS, "Animal", Animal::getPropertiesMetaInfos, Animal::getResultingKFCs);
		put(GroupingPraefix.GROUPING_NUMBER_ALL_ITEMS, "Item", Item::getPropertiesMetaInfos, Item::getResultingKFCs);
		put(GroupingPraefix.GROUPING_NUMBER_ALL_GODS, "God", God::getPropertiesMetaInfos, God::getResultingKFCs);
		put(GroupingPraefix.GROUPING_NUMBER_ALL_MAGICS, "Magic", Magic::getPropertiesMetaInfos, Magic::getResultingKFCs);
		put(SognMammal.GROUPING_NUMBER_ALL_MAMMALS, "Mammal", Mammal::getPropertiesMetaInfos, Mammal::getResultingKFCs);
		put(SognMammal.GROUPING_NUMBER_ALL_PRIMATES, "Primate", Primate::getPropertiesMetaInfos, Primate::getResultingKFCs);
		put(SognMammal.GROUPING_NUMBER_ALL_HUMANOIDS, "Humanoid", Humanoid::getPropertiesMetaInfos, Humanoid::getResultingKFCs);
		put(SognMammal.GROUPING_NUMBER_ALL_HUMANS, "Human", Human::getPropertiesMetaInfos, Human::getResultingKFCs);
		put(SognMammal.GROUPING_NUMBER_ALL_DOGS, "Dog", Dog::getPropertiesMetaInfos, Dog::getResultingKFCs);
		put(SognFood.GROUPING_NUMBER_ALL_FOODS, "Food", Food::getPropertiesMetaInfos, Food::getResultingKFCs);
		put(SognFood.GROUPING_NUMBER_ALL_FRUITS, "Fruit", Fruit::getPropertiesMetaInfos, Fruit::getResultingKFCs);
	}

	/** A class with its meta information: the properties and the knowledge criteria it can give. */
	private static final class MetaSource {
		final String className;
		final Supplier<List<StringTupel>> properties;
		final Supplier<List<KnowledgeFact_Criterion>> criteria;

		MetaSource(String className, Supplier<List<StringTupel>> properties, Supplier<List<KnowledgeFact_Criterion>> criteria) {
			this.className = className;
			this.properties = properties;
			this.criteria = criteria;
		}
	}

	private static void put(int groupingNumber, String className, Supplier<List<StringTupel>> properties,
			Supplier<List<KnowledgeFact_Criterion>> criteria) {
		CLASS_OF_GROUPING_NUMBER.put(groupingNumber, new MetaSource(className, properties, criteria));
	}

	public static SimulationMetaInformation getInstance() {
		if (instance == null) {
			instance = new SimulationMetaInformation();
		}
		return instance;
	}
	
	public List<StringTupel> getPropertiesMetaInfosForClass(String className) {

		List<StringTupel> result;
		Type classNameToType = Type.getTypeForSWTPraefixedName(className);
		
		if (classNameToType != Type.nothing) {
			switch(classNameToType) {
			case attributeArray: result = AttributeArray.getPropertiesMetaInfos(); break;
			//case integer: result = new ArrayList<String>(); break;
			//case floatingpoint: result = new ArrayList<String>(); break;
				
			default:	
				result = new ArrayList<StringTupel>();
			}
		}
		else {
			if (className.startsWith(GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER)) {
				int groupingNumber = (int) Integer.parseInt(className.substring(5)); 
				result = getPropertiesMetaInfosForGroupingNumber(groupingNumber);
			}
			else {
				switch (className) {
					case "Inventory":	result = Inventory.getPropertiesMetaInfos(); break;
					case "Direction":	result = Direction.getPropertiesMetaInfos(); break;
					case "Position":	result = Position.getPropertiesMetaInfos(); break;
					case "SVVector":	result = SVVector.getPropertiesMetaInfos(); break;
					case "StateBody":	result = StateBody.getPropertiesMetaInfos(); break;
					case "StateInventory":	result = StateInventory.getPropertiesMetaInfos(); break;
					case "StateSeer":	result = StateSeer.getPropertiesMetaInfos(); break;
					case "StateAppearance":	result = StateAppearance.getPropertiesMetaInfos(); break;
					case "StateComposition":	result = StateComposition.getPropertiesMetaInfos(); break;
					case "StateEatable":	result = StateEatable.getPropertiesMetaInfos(); break;
					case "StatePerceptible":	result = StatePerceptible.getPropertiesMetaInfos(); break;
					default:
						result = new ArrayList<StringTupel>();
				}
			}
		}
		
		return result;
	}
	
	public List<StringTupel> getPropMethodsMetaInfosForClass(String className) {
		
		List<StringTupel> result;
		Type classNameToType = Type.getTypeForSWTPraefixedName(className);
		
		if (classNameToType != Type.nothing) {
			switch(classNameToType) {
			case attributeArray: result = AttributeArray.getPropMethodsMetaInfos(); break;
				
			default:	
				result = new ArrayList<StringTupel>();
			}
		}
		else {
			switch (className) {
			case "Colour":	result = Colour.getPropMethodsMetaInfos(); break;
			case "Material":	result = Material.getPropMethodsMetaInfos(); break;
			// the features of the appearance end a path like the colour (build plan B4.4, 2026-12-14)
			case "Gloss":	result = Gloss.getPropMethodsMetaInfos(); break;
			case "Brightness":	result = Brightness.getPropMethodsMetaInfos(); break;
			case "Wetness":	result = Wetness.getPropMethodsMetaInfos(); break;
			case "Smoothness":	result = Smoothness.getPropMethodsMetaInfos(); break;
			case "Hardness":	result = Hardness.getPropMethodsMetaInfos(); break;
			case "Temperature":	result = Temperature.getPropMethodsMetaInfos(); break;
			case "Sound":	result = Sound.getPropMethodsMetaInfos(); break;
			case "Smell":	result = Smell.getPropMethodsMetaInfos(); break;
			case "Inventory":	result = Inventory.getPropMethodsMetaInfos(); break;
			case "StateAppearance":	result = StateAppearance.getPropMethodsMetaInfos(); break;
			case "StateComposition":	result = StateComposition.getPropMethodsMetaInfos(); break;
			case "StateBody":	result = StateBody.getPropMethodsMetaInfos(); break;
			case "StateInventory":	result = StateInventory.getPropMethodsMetaInfos(); break;
			default:
				result = new ArrayList<StringTupel>();
			}
		}
		
		return result;
	}

	public boolean checkClassForReturnableKFCs(String className, KnowledgeFact_Criterion kfc) {

		boolean result = false;
		List<KnowledgeFact_Criterion> returnableKFCs;
		
		Type classNameToType = Type.getTypeForSWTPraefixedName(className);
		
		if (classNameToType != Type.nothing) {
			switch(classNameToType) {
			case attributeArray: returnableKFCs = AttributeArray.getResultingKFCs(); break;
				
			default:	
				returnableKFCs = new ArrayList<KnowledgeFact_Criterion>();
			}
		}
		else {
			if (className.startsWith(GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER)) {
				int groupingNumber = (int) Integer.parseInt(className.substring(5)); 
				returnableKFCs = getResultingKFCsForGroupingNumber(groupingNumber);
			}
			else {
				switch (className) {
					case "Colour":	returnableKFCs = Colour.getResultingKFCs(); break;
					case "Material":	returnableKFCs = Material.getResultingKFCs(); break;
					// the features of the appearance (build plan B4.4, 2026-12-14)
					case "Gloss":	returnableKFCs = Gloss.getResultingKFCs(); break;
					case "Brightness":	returnableKFCs = Brightness.getResultingKFCs(); break;
					case "Wetness":	returnableKFCs = Wetness.getResultingKFCs(); break;
					case "Smoothness":	returnableKFCs = Smoothness.getResultingKFCs(); break;
					case "Hardness":	returnableKFCs = Hardness.getResultingKFCs(); break;
					case "Temperature":	returnableKFCs = Temperature.getResultingKFCs(); break;
					case "Sound":	returnableKFCs = Sound.getResultingKFCs(); break;
					case "Smell":	returnableKFCs = Smell.getResultingKFCs(); break;
					case "Inventory":	returnableKFCs = Inventory.getResultingKFCs(); break;
					case "Direction":	returnableKFCs = Direction.getResultingKFCs(); break;
					case "Position":	returnableKFCs = Position.getResultingKFCs(); break;
					case "SVVector":	returnableKFCs = SVVector.getResultingKFCs(); break;
					case "StateBody":	returnableKFCs = StateBody.getResultingKFCs(); break;
					case "StateInventory":	returnableKFCs = StateInventory.getResultingKFCs(); break;
					case "StateSeer":	returnableKFCs = StateSeer.getResultingKFCs(); break;
					case "StateAppearance":	returnableKFCs = StateAppearance.getResultingKFCs(); break;
					case "StateComposition":	returnableKFCs = StateComposition.getResultingKFCs(); break;
					case "StateEatable":	returnableKFCs = StateEatable.getResultingKFCs(); break;
					case "StatePerceptible":	returnableKFCs = StatePerceptible.getResultingKFCs(); break;
					default:
						returnableKFCs = new ArrayList<KnowledgeFact_Criterion>();
				}
			}
		}
		
		if (returnableKFCs.size() > 0) {
			int index;
			KnowledgeFact_Criterion returnableKFC;
			for (index = 0; index < returnableKFCs.size(); index++) {
				returnableKFC = returnableKFCs.get(index);
				if (returnableKFC.equals(kfc)) {
					result = true;
					break;
				}
			}
		}

		return result;

	}

	public boolean checkIsKFCPropertyOnly(String className) {
		switch (className) {
			case "Colour":	return true;
			case "Material":	return true;
			// the features of the appearance are knowledge of a property only, like the colour (B4.4, 2026-12-14)
			case "Gloss":	return true;
			case "Brightness":	return true;
			case "Wetness":	return true;
			case "Smoothness":	return true;
			case "Hardness":	return true;
			case "Temperature":	return true;
			case "Sound":	return true;
			case "Smell":	return true;
			default:
				return false;
		}

	}
	
	/**
	 * The classes whose meta information stands for the grouping number (animal plan C1, 2026-12-21).
	 * <ul>
	 * <li>A number with a class of its own gives that class.</li>
	 * <li>A number whose prefix names several kinds of objects (e.g. animals and items) is the union of these objects:
	 * one class per kind. A path must work for every member, so the callers take the properties and criteria that all
	 * these classes have in common (their intersection).</li>
	 * <li>Any other number goes up level by level, setting species, order, group and family to "all" in this order,
	 * until it reaches a number with a class; with all four fields "all" and no class the next level is all objects.</li>
	 * </ul>
	 * Until 2026-12-21 a switch by hand gave a class to 16 of the 52 numbers (14 of them a TEMP_SOLUTION); the others
	 * gave no path at all, among them all humans and all bird groups.
	 */
	static List<String> classesForGroupingNumber(int groupingNumber) {
		List<String> names = new ArrayList<String>();
		for (MetaSource source : sourcesForGroupingNumber(groupingNumber)) names.add(source.className);
		return names;
	}

	private static List<MetaSource> sourcesForGroupingNumber(int groupingNumber) {
		List<MetaSource> sources = new ArrayList<MetaSource>();
		MetaSource own = CLASS_OF_GROUPING_NUMBER.get(groupingNumber);
		if (own != null) {
			sources.add(own);
			return sources;
		}
		int kinds = groupingNumber >>> 24;
		if (Integer.bitCount(kinds) > 1) {
			// a union of kinds: one class per kind
			int rest = groupingNumber & 0x00FFFFFF;
			for (int bit = 1; bit < 0x100; bit <<= 1) {
				if ((kinds & bit) != 0) sources.addAll(sourcesForGroupingNumber((bit << 24) | rest));
			}
			return sources;
		}
		return sourcesForGroupingNumber(nextHigherGroupingNumber(groupingNumber));
	}

	/** The grouping number one level higher: the lowest field that is not "all" yet becomes "all". */
	static int nextHigherGroupingNumber(int groupingNumber) {
		if ((groupingNumber & 0xFF) != 0xFF) return groupingNumber | 0xFF;				// species
		if ((groupingNumber & 0xF00) != 0xF00) return groupingNumber | 0xF00;			// order
		if ((groupingNumber & 0xF000) != 0xF000) return groupingNumber | 0xF000;		// group
		if ((groupingNumber & 0xFF0000) != 0xFF0000) return groupingNumber | 0xFF0000;	// family
		return GroupingPraefix.GROUPING_NUMBER_ALL_OBJECTS;
	}

	private List<StringTupel> getPropertiesMetaInfosForGroupingNumber(int groupingNumber) {
		List<StringTupel> result = null;
		for (MetaSource source : sourcesForGroupingNumber(groupingNumber)) {
			List<StringTupel> properties = source.properties.get();
			result = (result == null) ? properties : getPropertiesMetaInfosIntersect(result, properties);
		}
		return (result == null) ? new ArrayList<StringTupel>() : result;
	}

	private List<KnowledgeFact_Criterion> getResultingKFCsForGroupingNumber(int groupingNumber) {
		List<KnowledgeFact_Criterion> result = null;
		for (MetaSource source : sourcesForGroupingNumber(groupingNumber)) {
			List<KnowledgeFact_Criterion> criteria = source.criteria.get();
			result = (result == null) ? criteria : getResultingKFCsIntersect(result, criteria);
		}
		return (result == null) ? new ArrayList<KnowledgeFact_Criterion>() : result;
	}

	private List<StringTupel> getPropertiesMetaInfosIntersect(List<StringTupel> a, List<StringTupel> b) {
		List<StringTupel> result = new ArrayList<StringTupel>();
		int indexA;
		int indexB;
		String a_right;
		String b_right;
		for (indexA = 0; indexA < a.size(); indexA++) {
			a_right = a.get(indexA).getRight();
			for (indexB = 0; indexB < b.size(); indexB++) {
				b_right = b.get(indexB).getRight();
				if (a_right.equals(b_right)) {
					result.add(a.get(indexA));
					break;
				}
			}
		}
		return result;
	}
	
	private List<KnowledgeFact_Criterion> getResultingKFCsIntersect(List<KnowledgeFact_Criterion> aList, List<KnowledgeFact_Criterion> bList) {
		List<KnowledgeFact_Criterion> result = new ArrayList<KnowledgeFact_Criterion>();
		int indexA;
		int indexB;
		KnowledgeFact_Criterion a;
		KnowledgeFact_Criterion b;
		for (indexA = 0; indexA < aList.size(); indexA++) {
			a = aList.get(indexA);
			for (indexB = 0; indexB < bList.size(); indexB++) {
				b = bList.get(indexB);
				if (a.equals(b)) {
					result.add(a);
					break;
				}
			}
		}
		return result;
	}
}
