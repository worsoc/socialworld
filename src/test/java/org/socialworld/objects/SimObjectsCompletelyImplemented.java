/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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
package org.socialworld.objects;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.Constants;
import org.socialworld.collections.IntHashMap;
import org.socialworld.conversation.Lexem;
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.enums.EnumFood;
import org.socialworld.objects.enums.EnumHumanCrafted;
import org.socialworld.objects.enums.EnumLiquid;
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.objects.enums.EnumFish;
import org.socialworld.objects.enums.EnumReptile;
import org.socialworld.objects.enums.EnumAmphibian;
import org.socialworld.objects.enums.EnumInsect;
import org.socialworld.objects.enums.EnumInvertebrate;
import org.socialworld.objects.enums.EnumMythicalCreature;
import org.socialworld.objects.enums.EnumSolid;
import org.socialworld.objects.enums.EnumAnimalPart;
import org.socialworld.objects.enums.EnumPlantPart;
import org.socialworld.objects.statics.GetEnumSimObjForClassName;
import org.socialworld.objects.statics.GetLexemIDHigherPartFromMapping;
import org.socialworld.objects.statics.GetLexemIDLowerPartFromMapping;
import org.socialworld.objects.statics.GetWordStringFromMapping;
import org.socialworld.objects.statics.GroupingLevelWords;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.objects.grouping.SognAnimalPart;
import org.socialworld.objects.grouping.SognBird;
import org.socialworld.objects.grouping.SognFish;
import org.socialworld.objects.grouping.SognReptile;
import org.socialworld.objects.grouping.SognAmphibian;
import org.socialworld.objects.grouping.SognInsect;
import org.socialworld.objects.grouping.SognInvertebrate;
import org.socialworld.objects.grouping.SognMythicalCreature;
import org.socialworld.objects.grouping.SognFood;
import org.socialworld.objects.grouping.SognHumanCrafted;
import org.socialworld.objects.grouping.SognLiquid;
import org.socialworld.objects.grouping.SognMammal;
import org.socialworld.objects.grouping.SognPlantPart;
import org.socialworld.objects.grouping.SognSolid;
import org.socialworld.objects.statics.Mapping_Base2LexemIDHigherPart;
import org.socialworld.objects.statics.Mapping_Bird2LexemIDLowerPart;
import org.socialworld.objects.statics.Mapping_Food2LexemIDLowerPart;
import org.socialworld.objects.statics.Mapping_HumanCrafted2LexemIDLowerPart;
import org.socialworld.objects.statics.Mapping_Liquid2LexemIDLowerPart;
import org.socialworld.objects.statics.Mapping_Mammal2LexemIDLowerPart;
import org.socialworld.objects.statics.Mapping_Solid2LexemIDLowerPart;
import org.socialworld.objects.statics.Mapping_AnimalPart2LexemIDLowerPart;
import org.socialworld.objects.statics.Mapping_PlantPart2LexemIDLowerPart;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;

public class SimObjectsCompletelyImplemented {

	  @Test
	  void existsMappingToLexemIDHigherPart() {
	    assertThat(TestSimObjectsCompletelyImplemented.existsMappingToLexemIDHigherPart()).isTrue();
	  }

	  @Test
	  void existsMappingToLexemIDLowerPart() {
	    assertThat(TestSimObjectsCompletelyImplemented.existsMappingToLexemIDLowerPart()).isTrue();
	  }

	  // switched on again 2026-12-21 (animal plan C2): it makes sure every class stands in the grouping (SOGN)
	  @Test
	  void everySimObjClass_HasEnumElem() {
	    assertThat(TestSimObjectsCompletelyImplemented.check_everySimObjClass_HasEnumElem()).isEmpty();
	  }

	  // since 2026-12-21 (animal plan C2) a class without a mapping is a problem; before it was skipped silently
	  @Test
	  void generatedLexemID_isUnique() {
	    assertThat(TestSimObjectsCompletelyImplemented.check_GeneratedLexemID_isUnique()).isEmpty();
	  }

	  // animal plan C3e (2026-12-21): every group and order without a class has a word (GroupingLevelWords) or is
	  // technical on purpose (GroupingLevelWords.getTechnicalLevels()); the families are explicit since C3
	  @Test
	  void everyLevelWithoutAClass_hasAWordOrIsTechnical() throws Exception {
	    assertThat(TestSimObjectsCompletelyImplemented.check_everyLevelWithoutAClass_hasAWordOrIsTechnical()).isEmpty();
	  }

	  // animal plan C2 (2026-12-21): every class that stands in a family has a word, in the style of the words
	  @Test
	  void everyClassOfAFamily_hasAWord() throws Exception {
	    assertThat(TestSimObjectsCompletelyImplemented.check_everyClassOfAFamily_hasAWord()).isEmpty();
	  }

	  
	

	private static class TestSimObjectsCompletelyImplemented {
		
		private static  String  SIM_OBJ_ROOT_CLASS_NAME = "org.socialworld.objects.SimulationObject";
		private static  String  NO_SIM_OBJ_ROOT_CLASS_NAME = "org.socialworld.objects.NoSimulationObject";
		
	
		private static boolean existsMappingToLexemIDHigherPart() {
			
			boolean resultCheck = true;
			
			int lexemIDhigherPart;
	
			for (EnumBaseSimObj elem : EnumBaseSimObj.values()) {
				lexemIDhigherPart = Mapping_Base2LexemIDHigherPart.getInstance().get(elem);
				
				if (lexemIDhigherPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_Base2LexemIDHigherPart");
				}
			}
								
			return resultCheck;
		}

		private static boolean existsMappingToLexemIDLowerPart() {
			
			boolean resultCheck = true;
			
			int lexemIDlowerPart;
	
			for (EnumMammal elem : EnumMammal.values()) {
				lexemIDlowerPart = Mapping_Mammal2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_Mammal2LexemIDLowerPart");
				}
			}
			
			for (EnumBird elem : EnumBird.values()) {
				lexemIDlowerPart = Mapping_Bird2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_Bird2LexemIDLowerPart");
				}
			}

			for (EnumFood elem : EnumFood.values()) {
				lexemIDlowerPart = Mapping_Food2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_Food2LexemIDLowerPart");
				}
			}

			for (EnumLiquid elem : EnumLiquid.values()) {
				lexemIDlowerPart = Mapping_Liquid2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_Liquid2LexemIDLowerPart");
				}
			}
			
			for (EnumSolid elem : EnumSolid.values()) {
				lexemIDlowerPart = Mapping_Solid2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_Solid2LexemIDLowerPart");
				}
			}
			
			for (EnumAnimalPart elem : EnumAnimalPart.values()) {
				lexemIDlowerPart = Mapping_AnimalPart2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_AnimalPart2LexemIDLowerPart");
				}
			}
			
			for (EnumPlantPart elem : EnumPlantPart.values()) {
				lexemIDlowerPart = Mapping_PlantPart2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_PlantPart2LexemIDLowerPart");
				}
			}
			
			for (EnumHumanCrafted elem : EnumHumanCrafted.values()) {
				lexemIDlowerPart = Mapping_HumanCrafted2LexemIDLowerPart.getInstance().get(elem);
				
				if (lexemIDlowerPart == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
     				resultCheck = false; 
     				System.out.println(elem.toString() + ": no mapping in Mapping_HumanCrafted2LexemIDLowerPart");
				}
			}
					
			return resultCheck;
		}
		
		private static List<String> check_everySimObjClass_HasEnumElem() {
			
			List<String> problems = new ArrayList<String>();
			String className;
			
			
			try (ScanResult result = new ClassGraph().enableClassInfo().enableAnnotationInfo().scan()) {
			    
				ClassInfoList classInfos = result.getSubclasses(SIM_OBJ_ROOT_CLASS_NAME);
		     	classInfos = classInfos.getStandardClasses();
		     	List<Class<?>> list = classInfos.loadClasses();
		     	// an empty scan would let the check pass without checking anything
		     	if (list.size() < 100) problems.add("the scan found only " + list.size() + " subclasses of SimulationObject");
		     	for (Class<?> simObjClass : list) {
		     		
		     		className = simObjClass.getName();
		     		// the null objects (NoSimulationObject and its subclasses such as IWeapon.NoIWeapon) stand for
		     		// "no object", not for a kind of object (2026-12-21)
		     		if (isNullObject(simObjClass)) continue;
		     		
		     		Object simObjEnum;
		     		simObjEnum = GetEnumSimObjForClassName.getForClassName(className);
		     		
		     		if (simObjEnum == null) {
		     			problems.add(className +": no sim obj enum entry (not found in GetEnumSimObjForClassName)");
		     		}
		     	}
			}		
					
			return problems;
		}

		
		
	
	
		
		
		private static List<String> check_GeneratedLexemID_isUnique() {
			
			List<String> problems = new ArrayList<String>();
			String className;
			
			IntHashMap simObjClassNameForLexemID = new IntHashMap();
			
			try (ScanResult result = new ClassGraph().enableClassInfo().enableAnnotationInfo().scan()) {
			    
				ClassInfoList classInfos = result.getSubclasses(SIM_OBJ_ROOT_CLASS_NAME);
		     	classInfos = classInfos.getStandardClasses();
		     	List<Class<?>> list = classInfos.loadClasses();
		     	// an empty scan would let the check pass without checking anything
		     	if (list.size() < 100) problems.add("the scan found only " + list.size() + " subclasses of SimulationObject");
		     	for (Class<?> simObjClass : list) {
		     		
		     		className = simObjClass.getName();
		     		// the null objects (NoSimulationObject and its subclasses such as IWeapon.NoIWeapon) stand for
		     		// "no object", not for a kind of object (2026-12-21)
		     		if (isNullObject(simObjClass)) continue;
		     		
		      		int lexemIdLowerValue  = GetLexemIDLowerPartFromMapping.getForClassName(className);
		     		if (lexemIdLowerValue == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
		     			problems.add(className + ": no mapping to the lower part of the lexem id");
		     			continue;
		     		}
		     		
		      		int lexemIdHigherValue = GetLexemIDHigherPartFromMapping.getForClassName(className);
		     		if (lexemIdHigherValue == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
		     			problems.add(className + ": no mapping to the higher part of the lexem id");
		     			continue;
		     		}
	    	
		     		// ignore if both id parts are 0
		      		if (lexemIdHigherValue  == GroupingNumber.LEXEMID_LOWERVALUE_IGNORE &&
		      				lexemIdLowerValue == GroupingNumber.LEXEMID_LOWERVALUE_IGNORE) continue;
		      		
				    int lexemID = Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ + lexemIdHigherValue * GroupingPraefix.RANGE_FOR_LOWER_VALUE + lexemIdLowerValue;
			    	
				    Object firstSimObjClassWithLexemID =  simObjClassNameForLexemID.get(lexemID);
				    String firstClassName =  (firstSimObjClassWithLexemID == null ? "" : (String) firstSimObjClassWithLexemID);

 			    
				    if (firstClassName.length() > 0) {
				    	problems.add(className + ": LexemID " + lexemID + " is not unique (already used by " + firstClassName +")");
				    }
				    else {
					    simObjClassNameForLexemID.set(lexemID, className);
				    }
		     	}
			}		
					
			return problems;
		}

		private static boolean isNullObject(Class<?> simObjClass) {
			return NoSimulationObject.class.isAssignableFrom(simObjClass);
		}

		/**
		 * Levels with a class but without an everyday word (bird concept 2.3): their word is a placeholder in capitals;
		 * looking up a word for them should give the word of the next level above. Everything else needs a real word.
		 */
		private static final List<String> TECHNICAL_LEVELS = Arrays.asList(
				"org.socialworld.objects.concrete.animals.birds.Columbaves",
				"org.socialworld.objects.concrete.animals.birds.Coraciimorphae",
				"org.socialworld.objects.concrete.animals.birds.Strisores",
				"org.socialworld.objects.concrete.animals.birds.passeriformes.Suboscines");

		private static final Class<?>[] FAMILIES = { EnumBaseSimObj.class, EnumMammal.class, EnumBird.class, EnumFood.class,
				EnumHumanCrafted.class, EnumLiquid.class, EnumSolid.class, EnumAnimalPart.class, EnumPlantPart.class,
				// animal plan G4 (2026-12-21)
				EnumFish.class, EnumReptile.class, EnumAmphibian.class, EnumInsect.class, EnumInvertebrate.class, EnumMythicalCreature.class };

		/** The family classes of objects.grouping with the higher value of their lexem ids. */
		private static final Object[][] SOGN_FAMILIES = {
				{ SognMammal.class, GroupingPraefix.LEXEMID_HIGHERVALUE_MAMMAL },
				{ SognBird.class, GroupingPraefix.LEXEMID_HIGHERVALUE_BIRD },
				{ SognFish.class, GroupingPraefix.LEXEMID_HIGHERVALUE_FISH },
				{ SognReptile.class, GroupingPraefix.LEXEMID_HIGHERVALUE_REPTILE },
				{ SognAmphibian.class, GroupingPraefix.LEXEMID_HIGHERVALUE_AMPHIBIAN },
				{ SognInsect.class, GroupingPraefix.LEXEMID_HIGHERVALUE_INSECT },
				{ SognInvertebrate.class, GroupingPraefix.LEXEMID_HIGHERVALUE_INVERTEBRATE },
				{ SognMythicalCreature.class, GroupingPraefix.LEXEMID_HIGHERVALUE_MYTHICAL_CREATURE },
				{ SognLiquid.class, GroupingPraefix.LEXEMID_HIGHERVALUE_LIQUID },
				{ SognSolid.class, GroupingPraefix.LEXEMID_HIGHERVALUE_SOLID },
				{ SognAnimalPart.class, GroupingPraefix.LEXEMID_HIGHERVALUE_ANIMALPART },
				{ SognPlantPart.class, GroupingPraefix.LEXEMID_HIGHERVALUE_PLANTPART },
				{ SognFood.class, GroupingPraefix.LEXEMID_HIGHERVALUE_FOOD },
				{ SognHumanCrafted.class, GroupingPraefix.LEXEMID_HIGHERVALUE_HUMANCRAFTED } };

		private static List<String> check_everyLevelWithoutAClass_hasAWordOrIsTechnical() throws Exception {
			List<String> problems = new ArrayList<String>();
			// lexem ids of the classes
			java.util.Set<Integer> known = new java.util.HashSet<Integer>();
			for (Class<?> family : FAMILIES) {
				for (Object key : family.getEnumConstants()) {
					Field field = key.getClass().getDeclaredField("className");
					field.setAccessible(true);
					String className = (String) field.get(key);
					if (className == null || className.isEmpty() || className.equals("ignore")) continue;
					int lower = GetLexemIDLowerPartFromMapping.getForClassName(className);
					int higher = GetLexemIDHigherPartFromMapping.getForClassName(className);
					if (lower == Constants.MAPPING_NO_ENTRY_FOR_KEY || higher == Constants.MAPPING_NO_ENTRY_FOR_KEY) continue;
					known.add(higher * GroupingPraefix.RANGE_FOR_LOWER_VALUE + lower);
				}
			}
			for (GroupingLevelWords.Entry level : GroupingLevelWords.getAll()) known.add(level.getLexemID() - Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ);
			for (GroupingLevelWords.Entry level : GroupingLevelWords.getTechnicalLevels()) known.add(level.getLexemID() - Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ);
			int levels = 0;
			for (Object[] family : SOGN_FAMILIES) {
				int higher = (Short) family[1];
				for (Field field : ((Class<?>) family[0]).getFields()) {
					if (!field.getName().startsWith("LEXEMID_LOWERVALUE_")) continue;
					int lower = field.getInt(null);
					// a group (order 0) or an order (species 0); species are classes, checked above
					if (lower == GroupingNumber.LEXEMID_LOWERVALUE_IGNORE || GroupingNumber.getSpeciesField(lower) != GroupingNumber.LOWERVALUE_FIELD_ANY) continue;
					levels++;
					if (!known.contains(higher * GroupingPraefix.RANGE_FOR_LOWER_VALUE + lower))
						problems.add(((Class<?>) family[0]).getSimpleName() + "." + field.getName() + ": neither a class nor a word nor technical");
				}
			}
			if (levels < 50) problems.add("only " + levels + " levels found");
			return problems;
		}

		private static List<String> check_everyClassOfAFamily_hasAWord() throws Exception {
			List<String> problems = new ArrayList<String>();
			for (Class<?> family : FAMILIES) {
				for (Object key : family.getEnumConstants()) {
					Field field = key.getClass().getDeclaredField("className");
					field.setAccessible(true);
					String className = (String) field.get(key);
					if (className == null || className.isEmpty() || className.equals("ignore")) continue;
					if (className.equals(NO_SIM_OBJ_ROOT_CLASS_NAME)) continue;		// no object, no word
					String word = GetWordStringFromMapping.getForClassName(className);
					if (word == null || word.isEmpty()) problems.add(className + ": no word");
					else if (TECHNICAL_LEVELS.contains(className)) {
						if (!word.matches("[A-Z]+")) problems.add(className + ": a technical level, but its word is not the placeholder in capitals: " + word);
					}
					else if (!word.matches("[a-z][A-Za-z]*")) problems.add(className + ": word not in the style of the words: " + word);
				}
			}
			return problems;
		}

		
		
	}
	


}
