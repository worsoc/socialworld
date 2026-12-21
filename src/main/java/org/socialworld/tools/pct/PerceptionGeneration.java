/*
 * Social World
 * Copyright (C) 2021  Mathias Sikos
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
package org.socialworld.tools.pct;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.socialworld.calculation.Value;
import org.socialworld.calculation.expressions.GetValue;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.tools.Generation;
import org.socialworld.tools.SimulationMetaInformation;
import org.socialworld.tools.StringTupel;
import org.socialworld.objects.grouping.GroupingClasses;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.objects.grouping.SognBird;
import org.socialworld.objects.grouping.SognFood;
import org.socialworld.objects.grouping.SognHumanCrafted;
import org.socialworld.objects.grouping.SognLiquid;
import org.socialworld.objects.grouping.SognMammal;

/**
 * Generates all paths along which a perception can read something from the subject of an event.
 * The paths come from the meta information of the simulation classes.
 */
public class PerceptionGeneration extends Generation{

	public static final String CHAINED_NAME_SEPARATOR = ".";
	
	
	private List<Integer> allGroupingNumbers; 

	/**
	 * The groupings offered behind a property, e.g. for what is on an inventory place (animal plan C1, 2026-12-21).
	 * At the subject of a path every grouping is offered; behind a property all of them multiplied the paths by
	 * about 15 at every step. So only examples are offered there: the general ones the saved rules use and some
	 * concrete ones. Later the place decides what may be there (open point "PCT groupings at inventory places").
	 */
	static final List<Integer> GROUPING_NUMBERS_BEHIND_A_PROPERTY = Collections.unmodifiableList(Arrays.asList(
			GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS,
			GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS,
			GroupingPraefix.GROUPING_NUMBER_ALL_ITEMS,
			SognMammal.GROUPING_NUMBER_ALL_HUMANS,
			SognMammal.GROUPING_NUMBER_ALL_DOGS,
			SognBird.GROUPING_NUMBER_ALL_BIRDS,
			SognHumanCrafted.GROUPING_NUMBER_ALL_CLOTHES,
			SognHumanCrafted.GROUPING_NUMBER_ALL_CAPS,
			SognLiquid.GROUPING_NUMBER_ALL_LIQUIDS,
			SognFood.GROUPING_NUMBER_ALL_FOODS,
			SognFood.GROUPING_NUMBER_ALL_MEATS,
			SognFood.GROUPING_NUMBER_ALL_FRUITS));

	private final List<Integer> groupingNumbersBehindAProperty = GROUPING_NUMBERS_BEHIND_A_PROPERTY;
	
	PerceptionGeneration() {
		initArrayAllGroupingNumbers();
	}

	/** The groupings the search goes through, in their order (for the test that compares them with the constants). */
	List<Integer> getAllGroupingNumbers() {
		return Collections.unmodifiableList(allGroupingNumbers);
	}
	

	/**
	 * @param subjectValueName for example Value.VALUE_BY_NAME_EVENT_CAUSER
	 */
	public List<PerceptionPath> generateAllValuePaths(String subjectValueName) {
		
		Set<PerceptionPath> paths = new LinkedHashSet<PerceptionPath>();
		
		collectPathsForAllGroupings(subjectValueName, PerceptionPath.NO_CRITERION, paths);
		
		return new ArrayList<PerceptionPath>(paths);
	}
	
	
	/**
	 * @param subjectValueName for example Value.VALUE_BY_NAME_EVENT_CAUSER
	 */
	public List<PerceptionPath> generateAllPropertyPaths(String subjectValueName) {
		
		Set<PerceptionPath> paths = new LinkedHashSet<PerceptionPath>();
		
		for (KnowledgeFact_Criterion criterion : KnowledgeFact_Criterion.values()) {
			
			// "nothing" is no criterion, and relations are no properties
			if (criterion == KnowledgeFact_Criterion.nothing || criterion.isRelation()) continue;
			
			collectPathsForAllGroupings(subjectValueName, criterion.getIndex(), paths);
		}
		
		return new ArrayList<PerceptionPath>(paths);
	}
	
	
	private void collectPathsForAllGroupings(String subjectValueName, int nrKFC, Set<PerceptionPath> paths) {
		
		for (int groupingNumber : allGroupingNumbers) {
			
			List<String> startSteps = new ArrayList<String>();
			startSteps.add(GetValue.getValue(Value.VALUE_BY_NAME_EVENT_PARAMS));
			startSteps.add(GetValue.getValue(subjectValueName) + "#" + GetValue.getIsElementOf(groupingNumber));
			
			String className = GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER + groupingNumber;
			
			collectPaths(0, className, nrKFC, startSteps, "", new ArrayList<String>(), paths);
		}
	}
	
	
	private void collectPaths(
			int depth,  String lastClassName, int nrKFC, List<String> steps, String chainedName, List<String> ignoreNDEs, Set<PerceptionPath> paths) {
		
		List<NextDotElement> nextDotElements = getNextDotElements(lastClassName, nrKFC);
		
		if (nextDotElements.isEmpty()) {
			// at depth 0 the path would only check the grouping, but read nothing
			if (depth > 0) {
				// the type of a property is implicit, only a value names its type
				String resultType = (nrKFC == PerceptionPath.NO_CRITERION) ? lastClassName : "";
				paths.add(new PerceptionPath(nrKFC, chainedName, resultType, steps));
			}
			return;
		}
		
		for (NextDotElement nde :  nextDotElements) {
			
			if (ignoreNDEs.contains(nde.nextDotElement)) continue;
			
			List<String> nextSteps = new ArrayList<String>(steps);
			nextSteps.add(nde.nextDotElement);
			
			String nextChainedName = chainedName;
			if (!nde.knowledgeAtomNamePart.isEmpty()) {
				if (chainedName.isEmpty()) {
					nextChainedName = nde.knowledgeAtomNamePart;
				}
				else {
					nextChainedName = chainedName + CHAINED_NAME_SEPARATOR + nde.knowledgeAtomNamePart;
				}
			}
			
			List<String> ignoreNDEsNextDepth = new ArrayList<String>(ignoreNDEs);
			ignoreNDEsNextDepth.add(nde.nextDotElement);
			
			collectPaths(depth + 1, nde.className, nrKFC, nextSteps, nextChainedName, ignoreNDEsNextDepth, paths);
		}
	}
	
	
	private List<NextDotElement> getNextDotElements(String lastClassName, int nrKFC) {
		
		List<NextDotElement> nextDotElements = new ArrayList<NextDotElement>();
		NextDotElement nde;
		
		StringTupel selectedProperty = new StringTupel("", "");
		StringTupel selectedPropertyFromMethod = new StringTupel("", "");
		
		List<StringTupel> returnablePropertyTypes;
		List<StringTupel> returnablePropertyFromMethodTypes;
		
		String propertyClassName;
		String knowledgeAtomNamePart;
		
		returnablePropertyTypes = simulationMetaInformation.getPropertiesMetaInfosForClass(lastClassName);
		returnablePropertyFromMethodTypes = simulationMetaInformation.getPropMethodsMetaInfosForClass(lastClassName);

		KnowledgeFact_Criterion kfc = null;
		if (nrKFC >= 0) {
			kfc = KnowledgeFact_Criterion.getName(nrKFC);
		}
		
		String nextDotElement;
		boolean addToResult;
		
		for (int indexRPT = 0; indexRPT < returnablePropertyTypes.size(); indexRPT++) {
			
			addToResult = true;
			selectedProperty = returnablePropertyTypes.get(indexRPT);
			
			if (selectedProperty.getLeft().equals(SimulationMetaInformation.CLASSNAME_SWT_SIMOBJECT)) {
				
				nextDotElement = GetValue.getProperty(selectedProperty.getRight());
				knowledgeAtomNamePart = selectedProperty.get(2);
				
				for (int indexGN = 0; indexGN < groupingNumbersBehindAProperty.size();  indexGN++ ) {
					
					addToResult = true;
					propertyClassName = GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER + groupingNumbersBehindAProperty.get(indexGN);
					
					if (nrKFC >= 0) {

						if (simulationMetaInformation.checkClassForReturnableKFCs(propertyClassName, kfc) == false ) {
							addToResult = false;
						};
					}
					
					if (addToResult) {
						nde = new NextDotElement();
						nde.className = propertyClassName;
						nde.nextDotElement = nextDotElement + "#" + GetValue.getIsElementOf(groupingNumbersBehindAProperty.get(indexGN));
						nde.knowledgeAtomNamePart = knowledgeAtomNamePart + CHAINED_NAME_SEPARATOR + GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER + Integer.toString(groupingNumbersBehindAProperty.get(indexGN));
						nextDotElements.add(nde);
					}
				}
			}
			else {
				
				propertyClassName = selectedProperty.getLeft();
				
				if (nrKFC >= 0) {
					if (simulationMetaInformation.checkClassForReturnableKFCs(propertyClassName, kfc) == false ) {
						addToResult = false;
					};
				}
				else {
					if (simulationMetaInformation.checkIsKFCPropertyOnly(propertyClassName) == true ) {
						addToResult = false;
					}
				}

				if (addToResult) {
					nde = new NextDotElement();
					nde.className = propertyClassName;
					nde.nextDotElement = GetValue.getProperty(selectedProperty.get(1));
					nde.knowledgeAtomNamePart = selectedProperty.get(2);
					nextDotElements.add(nde);
				}

			}
		}
		
		for (int indexRPFMT = 0; indexRPFMT < returnablePropertyFromMethodTypes.size(); indexRPFMT++) {
			
			addToResult = true;
			selectedPropertyFromMethod = returnablePropertyFromMethodTypes.get(indexRPFMT);
			
			if (selectedPropertyFromMethod.getLeft().equals(SimulationMetaInformation.CLASSNAME_SWT_SIMOBJECT)) {
				
				nextDotElement = GetValue.getFctValue(selectedPropertyFromMethod.getRight());
				
				for (int indexGN = 0; indexGN < groupingNumbersBehindAProperty.size();  indexGN++ ) {
					
					addToResult = true;
					propertyClassName = GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER + groupingNumbersBehindAProperty.get(indexGN);
					
					if (nrKFC >= 0) {

						if (simulationMetaInformation.checkClassForReturnableKFCs(propertyClassName, kfc) == false ) {
							addToResult = false;
						};
						
					}
					
					if (addToResult) {
						nde = new NextDotElement();
						nde.className = GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER + groupingNumbersBehindAProperty.get(indexGN);
						nde.nextDotElement = nextDotElement + "#" + GetValue.getIsElementOf(groupingNumbersBehindAProperty.get(indexGN));
						nde.knowledgeAtomNamePart = GroupingNumber.PRAEFIX_SIMOBJECT_GROUPING_NUMBER + Integer.toString(groupingNumbersBehindAProperty.get(indexGN));
						nextDotElements.add(nde);
					}
					
				}
				
			}
			else {

				propertyClassName = selectedPropertyFromMethod.getLeft();
				
				if ( propertyClassName.equals(SimulationMetaInformation.CLASSNAME_ENUM_INDEX)) {
					// the path ends on the enum: KnowledgeProperty gets its lexem from the enum itself
					addToResult = false;
				}
				else {
					if (nrKFC >= 0) {
						if (simulationMetaInformation.checkClassForReturnableKFCs(propertyClassName, kfc) == false ) {
							addToResult = false;
						}
					}
					else {
						if (simulationMetaInformation.checkIsKFCPropertyOnly(propertyClassName) == true ) {
							addToResult = false;
						}
					}

				}
				
				if (addToResult) {
					nde = new NextDotElement();
					nde.className = propertyClassName;
					nde.nextDotElement = GetValue.getFctValue(selectedPropertyFromMethod.getRight());
					nde.knowledgeAtomNamePart = selectedPropertyFromMethod.get(2);
					nextDotElements.add(nde);
				}
			}
		}

		return nextDotElements;
		
	}
	
	private class NextDotElement {
		String nextDotElement = "";
		String className = "";
		String knowledgeAtomNamePart = "";
	}
	
	private void initArrayAllGroupingNumbers() {
		// since animal plan C3 (2026-12-21) the families give their grouping numbers themselves; until then a list
		// of the 52 numbers by hand stood here
		// since animal plan G5 (2026-12-21) only the numbers marked for the perception: the PCT is kept small on purpose
		allGroupingNumbers = new ArrayList<Integer>(GroupingClasses.perceivedGroupingNumbers());
	}
	
}
