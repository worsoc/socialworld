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
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.calculation.Value;
import org.socialworld.objects.GroupingOfSimulationObjects;
import org.socialworld.tools.pct.PerceptionPathFilter.Kind;

public class PerceptionPathCatalogTest {

  private static final String CAUSER = Value.VALUE_BY_NAME_EVENT_CAUSER;
  private static final String TARGET = Value.VALUE_BY_NAME_EVENT_TARGET;
  private static final int COLOUR = 0;
  private static final int MATERIAL = 1;

  private static final PerceptionPathCatalog CATALOG = new PerceptionPathCatalog();

  private static List<PerceptionPath> find(PerceptionPathFilter filter) {
    return CATALOG.find(CAUSER, filter);
  }

  @Test
  void noFilter_findsAllPathsOfTheGenerator() {
    PerceptionGeneration generation = new PerceptionGeneration();

    // build plan M11 N11: the paths that read the material are replaced by the interpretations of the things
    List<PerceptionPath> properties = generation.generateAllPropertyPaths(CAUSER);
    long readingMaterial = properties.stream().filter(path -> path.getCriterion() == MATERIAL).count();
    assertThat(find(PerceptionPathFilter.NONE)).hasSize((int) (generation.generateAllValuePaths(CAUSER).size()
        + properties.size() - readingMaterial + PerceptionPathCatalog.interpretationsOf(properties).size()));
  }

  @Test
  void kind_splitsTheCatalog() {
    List<PerceptionPath> values = find(PerceptionPathFilter.NONE.withKind(Kind.VALUE));
    List<PerceptionPath> properties = find(PerceptionPathFilter.NONE.withKind(Kind.PROPERTY));

    assertThat(values).isNotEmpty().noneMatch(PerceptionPath::hasCriterion);
    // the interpretations give knowledge of a criterion too, so they count with the properties
    assertThat(properties).isNotEmpty().allMatch(PerceptionPath::hasCriterion);
    assertThat(values.size() + properties.size()).isEqualTo(find(PerceptionPathFilter.NONE).size());
  }

  @Test
  void criterion_findsOnlyItsPaths() {
    assertThat(find(PerceptionPathFilter.NONE.withCriterion(COLOUR)))
        .isNotEmpty().allMatch(path -> path.getCriterion() == COLOUR);
    assertThat(find(PerceptionPathFilter.NONE.withCriterion(MATERIAL)))
        .isNotEmpty().allMatch(path -> path.getCriterion() == MATERIAL && path.isInterpretation());
  }

  @Test
  void subjectGroup_findsOnlyItsPaths() {
    int animals = GroupingOfSimulationObjects.GROUPING_NUMBER_ALL_ANIMALS;

    assertThat(find(PerceptionPathFilter.NONE.withSubjectGroup(animals)))
        .isNotEmpty().allMatch(path -> path.getSteps().get(1).equals("GETVal(event_causer)#IsElem(" + animals + ")"));
  }

  @Test
  void subjectGroup_looksOnlyAtTheSubject_notAtGroupsFurtherOnThePath() {
    int animalsAndItems = GroupingOfSimulationObjects.GROUPING_NUMBER_ALL_ANIMALS_AND_ITEMS;

    assertThat(find(PerceptionPathFilter.NONE.withSubjectGroup(animalsAndItems)))
        .allMatch(path -> path.getSubjectGroup() == animalsAndItems);
  }

  @Test
  void text_searchesInNameAndSteps_withoutCase() {
    assertThat(find(PerceptionPathFilter.NONE.withText("INVENTORY_CAP"))).isNotEmpty()
        .allMatch(path -> path.toString().contains("inventory_cap"));
    // the material is no longer read (M12b): no path leads to getMainMaterial
    assertThat(find(PerceptionPathFilter.NONE.withText("  getMainMaterial "))).isEmpty();
    assertThat(find(PerceptionPathFilter.NONE.withText(" SOGN_184549375.MATERIAL"))).isNotEmpty()
        .allMatch(PerceptionPath::isInterpretation);
    assertThat(find(PerceptionPathFilter.NONE.withText("noSuchThingAnywhere"))).isEmpty();
  }

  @Test
  void filters_workTogether() {
    int animals = GroupingOfSimulationObjects.GROUPING_NUMBER_ALL_ANIMALS;

    List<PerceptionPath> found = find(PerceptionPathFilter.NONE
        .withKind(Kind.PROPERTY)
        .withCriterion(COLOUR)
        .withSubjectGroup(animals)
        .withText("inventory_cap"));

    assertThat(found).isNotEmpty().allMatch(path -> path.getCriterion() == COLOUR
        && path.getSubjectGroup() == animals && path.getValueName().contains("inventory_cap"));
    assertThat(found).extracting(PerceptionPath::getValueName).contains("inventory_cap.SOGN_184549375.mainColour");
  }

  @Test
  void filter_isNotChangedByItsWithMethods() {
    PerceptionPathFilter property = PerceptionPathFilter.NONE.withKind(Kind.PROPERTY);

    property.withKind(Kind.VALUE);

    assertThat(find(property)).allMatch(PerceptionPath::hasCriterion);
    assertThat(find(PerceptionPathFilter.NONE)).anyMatch(path -> !path.hasCriterion());
  }

  @Test
  void subject_decidesWhichPathsAreFound() {
    assertThat(CATALOG.find(TARGET, PerceptionPathFilter.NONE)).isNotEmpty()
        .allMatch(path -> path.getSteps().get(1).startsWith("GETVal(event_target)#"));
  }

  @Test
  void subjectGroups_areOnlyThoseWithPaths_andHaveNames() {
    List<Integer> groups = CATALOG.getSubjectGroups(CAUSER);

    assertThat(groups).isNotEmpty();
    for (int group : groups) {
      assertThat(find(PerceptionPathFilter.NONE.withSubjectGroup(group))).isNotEmpty();
      assertThat(CATALOG.getGroupName(group)).as("name of " + group).startsWith("ALL_");
    }
  }

  @Test
  void groupName_comesFromTheConstant() {
    assertThat(CATALOG.getGroupName(GroupingOfSimulationObjects.GROUPING_NUMBER_ALL_ANIMALS)).isEqualTo("ALL_ANIMALS");
    assertThat(CATALOG.getGroupName(12345)).isEqualTo("12345");
  }

  @Test
  void theMaterial_isOfferedAsInterpretationOfTheThings_cutBeforeTheAppearance_withoutDoubles() {
    List<PerceptionPath> interpretations = find(PerceptionPathFilter.NONE.withCriterion(MATERIAL));
    PerceptionPath cap = PerceptionPath.interpretation(MATERIAL, "inventory_cap.SOGN_184549375.material", Arrays.asList(
        "GETVal(event_params)",
        "GETVal(event_causer)#IsElem(50331647)",
        "GETProp(stateInventory)",
        "GETProp(stateInventory_inventory)",
        "GETProp(inventory_cap)#IsElem(184549375)"));

    assertThat(interpretations).contains(cap);
    assertThat(interpretations).noneMatch(path -> path.getSteps().contains("GETProp(stateAppearance)")
        || path.getSteps().contains("GETProp(stateComposition)"));
    assertThat(interpretations).extracting(PerceptionPath::getSteps).doesNotHaveDuplicates();
    // the causer itself shows features, so it can be interpreted too (rule 508/40, M12e)
    assertThat(interpretations).anyMatch(path -> path.getSteps().size() == 2);
  }

  @Test
  void theLabelOfAnInterpretation_endsOnMaterial() {
    assertThat(PerceptionPathCatalog.labelOf("inventory_cap.SOGN_184549375.mainGloss")).isEqualTo("inventory_cap.SOGN_184549375.material");
    assertThat(PerceptionPathCatalog.labelOf("mainGloss")).isEqualTo("material");
    assertThat(PerceptionPathCatalog.labelOf("")).isEqualTo("material");
  }

  @Test
  void contains_tellsWhetherAPathIsOffered() {
    PerceptionPath colour = find(PerceptionPathFilter.NONE.withCriterion(COLOUR)).get(0);
    PerceptionPath unknown = new PerceptionPath(COLOUR, "unknown", "", Arrays.asList("GETVal(unknown)"));

    assertThat(CATALOG.contains(CAUSER, colour)).isTrue();
    assertThat(CATALOG.contains(CAUSER, unknown)).isFalse();
  }
}
