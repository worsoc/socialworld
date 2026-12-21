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
package org.socialworld.tools.pct;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.calculation.Value;
import org.socialworld.objects.grouping.GroupingPraefix;
import org.socialworld.objects.grouping.SognBird;
import org.socialworld.objects.grouping.SognHumanCrafted;
import org.socialworld.objects.grouping.SognMammal;

public class PerceptionGenerationTest {

  private static final String COLOUR_OF_CAP = "inventory_cap.SOGN_184549375.mainColour";

  private final PerceptionGeneration generation = new PerceptionGeneration();

  // animal plan C1 (2026-12-21): the search goes through every grouping number, none twice; since C3 the numbers
  // come from GroupingClasses (GroupingNumberClassesTest checks that its lists hold every constant)
  @Test
  void theSearch_goesThroughEveryGroupingNumber() {
    assertThat(generation.getAllGroupingNumbers()).doesNotHaveDuplicates();
    // since animal plan G5 (2026-12-21) only the numbers marked for the perception
    assertThat(generation.getAllGroupingNumbers()).containsExactlyElementsOf(org.socialworld.objects.grouping.GroupingClasses.perceivedGroupingNumbers());
  }

  // animal plan C1 (2026-12-21): at the subject every grouping, also the concrete ones such as all humans
  @Test
  void atTheSubject_aConcreteGroupingIsOffered() {
    String humans = "GETVal(event_causer)#IsElem(" + org.socialworld.objects.grouping.SognMammal.GROUPING_NUMBER_ALL_HUMANS + ")";
    String storks = "GETVal(event_causer)#IsElem(" + org.socialworld.objects.grouping.SognBird.GROUPING_NUMBER_ALL_AEQUORLITHORNIHES + ")";
    assertThat(propertyPaths()).anyMatch(path -> path.getSteps().get(1).equals(humans));
    assertThat(propertyPaths()).anyMatch(path -> path.getSteps().get(1).equals(storks));
  }

  // behind a property only examples (all of them multiplied the paths by about 15); the place decides later
  @Test
  void behindAProperty_onlyTheExamplesAreOffered_amongThemConcreteOnes() {
    List<Integer> examples = PerceptionGeneration.GROUPING_NUMBERS_BEHIND_A_PROPERTY;
    assertThat(generation.getAllGroupingNumbers()).containsAll(examples);
    // the groupings the saved rules use behind a property and at the subject
    assertThat(examples).contains(org.socialworld.objects.grouping.GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS,
        org.socialworld.objects.grouping.GroupingPraefix.GROUPING_NUMBER_ALL_ANIMALS,
        org.socialworld.objects.grouping.GroupingPraefix.GROUPING_NUMBER_ALL_ITEMS);
    String capIsACap = "GETProp(inventory_cap)#IsElem(" + org.socialworld.objects.grouping.SognHumanCrafted.GROUPING_NUMBER_ALL_CAPS + ")";
    String capIsAShirt = "GETProp(inventory_cap)#IsElem(" + org.socialworld.objects.grouping.SognHumanCrafted.GROUPING_NUMBER_ALL_SHIRTS + ")";
    assertThat(propertyPaths()).anyMatch(path -> path.getSteps().contains(capIsACap));
    assertThat(propertyPaths()).noneMatch(path -> path.getSteps().contains(capIsAShirt));
  }

  @Test
  void valuePaths_haveNoCriterion() {
    for (PerceptionPath path : valuePaths()) {
      assertThat(path.isProperty()).as(path.toString()).isFalse();
    }
  }

  @Test
  void propertyPaths_haveAPropertyCriterion() {
    for (PerceptionPath path : propertyPaths()) {
      assertThat(path.getCriterion()).as(path.toString()).isBetween(0, 999);
    }
  }

  @Test
  void paths_readSomethingBehindTheGroupingCheck() {
    assertThat(valuePaths()).allMatch(path -> path.getSteps().size() > 2);
    assertThat(propertyPaths()).allMatch(path -> path.getSteps().size() > 2);
  }

  @Test
  void paths_endOnTheEnumNotOnItsIndex() {
    assertThat(propertyPaths()).noneMatch(path -> path.getSteps().contains("GETFctVal(getIndex)"));
    assertThat(valuePaths()).noneMatch(path -> path.getSteps().contains("GETFctVal(getIndex)"));
  }

  @Test
  void paths_areUnique() {
    List<PerceptionPath> values = valuePaths();
    List<PerceptionPath> properties = propertyPaths();

    assertThat(new HashSet<PerceptionPath>(values)).hasSameSizeAs(values);
    assertThat(new HashSet<PerceptionPath>(properties)).hasSameSizeAs(properties);
  }

  @Test
  void propertyPaths_containTheColourOfTheCapFromTheExistingData() {
    PerceptionPath expected = new PerceptionPath(0, COLOUR_OF_CAP, "", Arrays.asList(
        "GETVal(event_params)",
        "GETVal(event_causer)#IsElem(50331647)",
        "GETProp(stateInventory)",
        "GETProp(stateInventory_inventory)",
        "GETProp(inventory_cap)#IsElem(184549375)",
        "GETProp(stateAppearance)",
        "GETFctVal(getMainColour)"));

    assertThat(propertyPaths()).contains(expected);
  }

  @Test
  void valuePaths_knowTheirResultType() {
    assertThat(valuePaths()).allMatch(path -> !path.getResultType().isEmpty());
  }

  @Test
  void resultType_ofAValuePathIsTheClassAtItsEnd() {
    assertThat(valuePaths())
        .filteredOn(path -> path.getSteps().get(path.getSteps().size() - 1).equals("GETProp(statePerceptible_cuboid)"))
        .isNotEmpty()
        .allMatch(path -> path.getResultType().equals("SWType_31"));
  }

  @Test
  void propertyPaths_haveNoResultType_becauseTheirTypeIsImplicit() {
    assertThat(propertyPaths()).allMatch(path -> path.getResultType().isEmpty());
  }

  @Test
  void subject_decidesTheStartOfThePath() {
    assertThat(generation.generateAllPropertyPaths(Value.VALUE_BY_NAME_EVENT_TARGET))
        .allMatch(path -> path.getSteps().get(1).startsWith("GETVal(event_target)#"));
  }

  // appearance build plan B4.5 (2026-12-14): the eight features 4 .. 11 and the main value each path ends on
  private static final String[] MAIN_VALUES = {"stateAppearance_mainGloss", "stateAppearance_mainBrightness",
      "stateAppearance_mainWetness", "stateAppearance_mainSmoothness", "stateAppearance_mainHardness",
      "stateAppearance_mainTemperature", "stateAppearance_mainSound", "stateAppearance_mainSmell"};

  @Test
  void everyFeatureOfTheAppearance_hasPropertyPaths() {
    for (int criterion = 4; criterion <= 11; criterion++) {
      final int c = criterion;
      assertThat(propertyPaths()).as("criterion " + c).anyMatch(path -> path.getCriterion() == c);
    }
  }

  @Test
  void aFeaturePath_endsOnTheMainValueOfItsFeature() {
    for (PerceptionPath path : propertyPaths()) {
      int criterion = path.getCriterion();
      if (criterion < 4 || criterion > 11) continue;
      List<String> steps = path.getSteps();
      assertThat(steps.get(steps.size() - 1)).as(path.toString()).isEqualTo("GETProp(" + MAIN_VALUES[criterion - 4] + ")");
    }
  }

  @Test
  void propertyPaths_containTheGlossOfTheCauser_andOfItsCap() {
    List<String> ofTheCauser = Arrays.asList(
        "GETVal(event_params)",
        "GETVal(event_causer)#IsElem(50331647)",
        "GETProp(stateAppearance)",
        "GETProp(stateAppearance_mainGloss)");
    List<String> ofTheCap = Arrays.asList(
        "GETVal(event_params)",
        "GETVal(event_causer)#IsElem(50331647)",
        "GETProp(stateInventory)",
        "GETProp(inventory_cap)#IsElem(184549375)",
        "GETProp(stateAppearance)",
        "GETProp(stateAppearance_mainGloss)");
    assertThat(propertyPaths()).anyMatch(path -> path.getCriterion() == 4 && path.getSteps().equals(ofTheCauser));
    assertThat(propertyPaths()).anyMatch(path -> path.getCriterion() == 4 && path.getSteps().equals(ofTheCap));
  }

  @Test
  void featurePaths_leadAlsoThroughStateInventory_inventory_theWayOfTheSavedRules() {
    // build plan M11 N11 (M12a): Inventory reports the eight features too
    List<String> ofTheCap = Arrays.asList(
        "GETVal(event_params)",
        "GETVal(event_causer)#IsElem(50331647)",
        "GETProp(stateInventory)",
        "GETProp(stateInventory_inventory)",
        "GETProp(inventory_cap)#IsElem(184549375)",
        "GETProp(stateAppearance)",
        "GETProp(stateAppearance_mainGloss)");
    assertThat(propertyPaths()).anyMatch(path -> path.getCriterion() == 4 && path.getSteps().equals(ofTheCap));
  }

  @Test
  void theSearch_stillFindsThePathsToTheMainMaterial() {
    // the metadata say what can be asked (M12a); only the PCT does not offer them for reading
    assertThat(propertyPaths()).anyMatch(path -> path.getCriterion() == 1
        && path.getSteps().get(path.getSteps().size() - 1).equals("GETFctVal(getMainMaterial)"));
  }

  private List<PerceptionPath> valuePaths() {
    return generation.generateAllValuePaths(Value.VALUE_BY_NAME_EVENT_CAUSER);
  }

  private List<PerceptionPath> propertyPaths() {
    return generation.generateAllPropertyPaths(Value.VALUE_BY_NAME_EVENT_CAUSER);
  }
}
