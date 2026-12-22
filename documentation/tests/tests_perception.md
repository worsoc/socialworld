# Tests: Perception (PCT)

Part of the [test overview](TESTS.md): perception paths and the Perception Creation Tool.

**10 test classes, 118 tests.**

## Overview

| Area | Test class | Tests | Checks | Skipped when |
|---|---|--:|---|---|
| PCT | `PerceptionGenerationTest` | 18 | generated perception paths; since B4.5 the paths to the eight features, since M11 N11 also over `stateInventory_inventory`; since C1 every grouping at the subject, examples behind a property | – |
| PCT | `SimulationMetaInformationFeaturesTest` | 2 | the meta information knows the eight features as classes of values (B4.4) | – |
| PCT | `GroupingNumberClassesTest` | 7 | which class stands for a grouping number: its own, one per kind for a union, else the next level up | – |
| PCT | `PerceptionPathCatalogTest` | 14 | filters of the path catalog; the material offered as interpretation (M11 N11) | – |
| PCT | `PerceptionDescriptionComposerTest` | 12 | paths → JSON, also the category interpretation | partly: no `swpool_epd.sql` |
| PCT | `PerceptionDescriptionReaderTest` | 15 | JSON → paths, round trip, also interpretations | – |
| PCT | `PerceptionEditorTest` | 29 | the logic of the dialog: open, change, save, clear | – |
| PCT | `PerceptionSlotListTest` | 7 | slot input such as `3-18/5` | – |
| PCT | `PerceptionSqlExportTest` | 5 | SQL export, nothing gets overwritten | partly: no `swpool_epd.sql` |
| PCT | `PerceptionCreationToolTest` | 9 | store, table, texts, copying, dialog | dialog: no screen |

---

## PCT: Perception Creation Tool

All PCT tests use the event `percipientExistsDistance5000` (index 514, 508 before 2026-12-16) and the causer as subject, unless they say otherwise.

### `SimulationMetaInformationFeaturesTest`

`src/test/java/org/socialworld/tools/SimulationMetaInformationFeaturesTest.java`

The meta information knows the eight features of the appearance as classes of values, like `Colour` and `Material` (appearance build plan B4.4, 2026-12-14): a path of the PCT may end on them, every one gives its own criterion only, and they are knowledge of a property only.

| Test | Checks |
|---|---|
| `everyFeature_givesItsOwnCriterion_andNoOther` | `checkClassForReturnableKFCs("Gloss", gloss)` … `("Smell", smell)` true, with colour false |
| `everyFeature_hasTheMethodThatEndsAPath_andIsAPropertyOnly` | `getPropMethodsMetaInfosForClass` not empty, `checkIsKFCPropertyOnly` true; Colour as before, StateAppearance not |

- **Needs:** no database.

### `GroupingNumberClassesTest`

`src/test/java/org/socialworld/tools/GroupingNumberClassesTest.java`

Animal plan C1 (2026-12-21): `SimulationMetaInformation` finds the class whose properties and criteria stand for a grouping number. A number with a class of its own gives it (objects, animals, items, gods, magic, mammals, primates, humans, dogs, food, fruits). A number whose prefix names several kinds is the union of their objects ("animals and items" = animals or items): one class per kind, and the properties and criteria are those all of them have (a path must work for every member). Every other number goes up level by level (species, order, group, family to "all"), at the end to all objects. Until then a switch by hand knew 16 of the 52 numbers, 14 of them with a stand-in class; the others gave no path.

| Test | Checks |
|---|---|
| `aNumberWithItsOwnClass_givesIt` | humans → `Human`, primates → `Primate`, fruits → `Fruit`, all objects → `SimulationObject` |
| `theOtherNumbers_goUpToTheNextLevelWithAClass` | cats → `Mammal`; group of the stork, fish → `Animal`; caps, liquids → `Item`; vegetables, meat → `Food`; plants → `SimulationObject` |
| `oneLevelHigher_isTheLowestFieldThatIsNotAllYet` | humans (the species since C6) → peoples → humanoids (since H1 a mammal group of their own, before hominids → primates) → mammals → animals; caps → clothes → made by humans → items → all objects |
| `aUnionOfKinds_givesOneClassPerKind_andOnlyTheCommonProperties` | animals or items → `Animal`, `Item`; plants or items → `SimulationObject`, `Item`; the properties are exactly those of both, `stateSeer` of the animal is not among them |
| `theListsOfTheGroupingClasses_holdEveryConstantAll` | C3 (2026-12-21): the lists `ALL_GROUPING_NUMBERS` of the classes of `objects.grouping` hold every `GROUPING_NUMBER_ALL_…` constant, none twice |
| `thePerception_offersOnlyTheMarkedNumbers` | G5 (2026-12-21): `perceivedGroupingNumbers()` holds 60 numbers (the 55 of before and the number of each new animal class), none twice, in the order of all numbers; among them all humans, all dogs, all fish, all insects, all mythical creatures |
| `everyGroupingNumber_hasProperties_andCriteriaLikeItsClass` | each of the 328 constants (327 until H1 made the humanoids a group of their own; since G3 every group and order of the 8 animal classes; 55 before, 52 until C6 added all hominids, 53 until phase D added groups 9 and 10 of the birds and two orders) has properties; all humans gives the criteria of an animal |

- **Needs:** no database.

### `PerceptionGenerationTest`

`src/test/java/org/socialworld/tools/pct/PerceptionGenerationTest.java`

| Test | Checks |
|---|---|
| `valuePaths_haveNoCriterion` / `propertyPaths_haveAPropertyCriterion` | value paths have no criterion; property paths have one in 0–999 |
| `paths_readSomethingBehindTheGroupingCheck` | every path has more than two steps |
| `paths_endOnTheEnumNotOnItsIndex` | no path contains `GETFctVal(getIndex)` |
| `paths_areUnique` | no duplicates |
| `propertyPaths_containTheColourOfTheCapFromTheExistingData` | the colour of the cap from the existing data is generated |
| `valuePaths_knowTheirResultType` / `resultType_ofAValuePathIsTheClassAtItsEnd` | value paths know their type (`statePerceptible_cuboid` → `SWType_31`) |
| `propertyPaths_haveNoResultType_becauseTheirTypeIsImplicit` | property paths have no type |
| `subject_decidesTheStartOfThePath` | with the target as subject, the paths start at `event_target` |
| `everyFeatureOfTheAppearance_hasPropertyPaths` | B4.5 (2026-12-14): there are paths for every criterion 4 .. 11 |
| `aFeaturePath_endsOnTheMainValueOfItsFeature` | every path of a feature ends on `GETProp(stateAppearance_main…)` of that feature (F1: main value, not set) |
| `propertyPaths_containTheGlossOfTheCauser_andOfItsCap` | the gloss of the causer itself and, over `stateInventory` (F2), of its cap |
| `featurePaths_leadAlsoThroughStateInventory_inventory_theWayOfTheSavedRules` | M11 N11 (M12a): `Inventory` reports the eight features, so the gloss of the cap is found over `stateInventory > stateInventory_inventory` too |
| `theSearch_stillFindsThePathsToTheMainMaterial` | the search still finds paths ending on `getMainMaterial` (the metadata say what can be asked) |
| `theSearch_goesThroughEveryGroupingNumber` | C1 (2026-12-21): the list of the search holds every grouping number once; since C3 it is `GroupingClasses.allGroupingNumbers()` in its order, since G5 `perceivedGroupingNumbers()` (only the numbers marked for the perception) |
| `atTheSubject_aConcreteGroupingIsOffered` | C1: paths start with the causer as human or as a member of the group of the stork |
| `behindAProperty_onlyTheExamplesAreOffered_amongThemConcreteOnes` | C1: behind a property only `GROUPING_NUMBERS_BEHIND_A_PROPERTY` (12 examples, among them the three of the saved rules); the cap may be a cap, but no shirt is offered there |

- **Assumes:** paths end on the enum, because `KnowledgeProperty.translateToLexem` needs the enum.
- **Size (C1, 2026-12-21, causer):** 69 168 value paths and 71 432 property paths (before 26 253 and 17 184; with all 52 groupings behind every property 360 048 and 289 160, too many for the test JVM).

### `PerceptionPathCatalogTest`

`src/test/java/org/socialworld/tools/pct/PerceptionPathCatalogTest.java`

| Test | Checks |
|---|---|
| `noFilter_findsAllPathsOfTheGenerator` | without a filter the catalog holds all generated paths, the paths reading the material replaced by the interpretations |
| `kind_splitsTheCatalog` | value + property = everything; interpretations count with the properties (`hasCriterion`) |
| `criterion_findsOnlyItsPaths` | filter colour (0) and material (1); material gives only interpretations |
| `subjectGroup_findsOnlyItsPaths` / `subjectGroup_looksOnlyAtTheSubject…` | the group filter only looks at the subject, not at groups further along the path |
| `text_searchesInNameAndSteps_withoutCase` | text search ignores case and trims spaces; `getMainMaterial` is no longer found, `SOGN_184549375.material` finds interpretations |
| `filters_workTogether` | all filters combined |
| `filter_isNotChangedByItsWithMethods` | filters cannot be changed after creation |
| `subject_decidesWhichPathsAreFound` | the target gives target paths |
| `subjectGroups_areOnlyThoseWithPaths_andHaveNames` / `groupName_comesFromTheConstant` | group names come from the `ALL_…` constants; unknown groups show their number |
| `theMaterial_isOfferedAsInterpretationOfTheThings_cutBeforeTheAppearance_withoutDoubles` | M11 N11 (M12b): the cap over `stateInventory_inventory` is offered; no interpretation contains `stateAppearance` or `stateComposition`; no doubles; the causer itself can be interpreted (M12e) |
| `theLabelOfAnInterpretation_endsOnMaterial` | `….mainGloss` → `….material`; without a dot or name `material` |
| `contains_tellsWhetherAPathIsOffered` | known and unknown paths |

### `PerceptionDescriptionComposerTest`

`src/test/java/org/socialworld/tools/pct/PerceptionDescriptionComposerTest.java`

| Test | Checks |
|---|---|
| `template0/2/4_isWordForWordTheExistingData` | the composed JSON equals the row in `swpool_epd.sql`, character for character |
| `pathsOfOneCriterion_becomeOneBlock_evenIfTheyWereSelectedApart` | paths of the same criterion end up in one block, i.e. one `orderNr` |
| `everyValue_getsItsOwnBlock_apartFromTheProperties` | every value gets its own block |
| `value_writesItsResultType_andCategory` / `property_writesNoResultType` / `value_withoutName_writesNoLabel` | which fields appear in the JSON |
| `interpretation_writesItsCategoryAndCriterion_inTheBlockOfItsCriterion` | M11 N11: category `interpretation`, criterion 1, label, no result type; the interpretations of one criterion share a block |
| `anInterpretation_neverSharesItsBlockWithReadValuesOfItsCriterion` | a read material and an interpretation get different `orderNr` (concept 7b.2) |
| `composedJson_isLoadedLikeThePoolDoesIt` | `EventPerceptionDescription` loads the result, with event, type and one function |
| `everyGeneratedPath_buildsAValidExpression` | every generated path, and every interpretation of the catalog, gives a valid `CreateKnowledgeElementExpression` |

- **Needs:** `swpool_epd.sql`, for the 3 `template…` tests. Without the file they are skipped.
- **Known:** `value` entries contain `"criterion":0`, which reads like colour. That is harmless, the decision on `nothing` in `KnowledgeFact_Criterion` is still open.

### `PerceptionDescriptionReaderTest`

`src/test/java/org/socialworld/tools/pct/PerceptionDescriptionReaderTest.java`

The counterpart to the composer: JSON → `PerceptionSelection`.

| Group | Checks |
|---|---|
| Round trip | all 40 rows of the tool, and values with a type but without a name, come back word for word after read → compose |
| What is read | event, perception type, threshold, subject, paths with their kind and type; old rows without a type stay without one; an interpretation comes back as interpretation and stays editable (M11 N11) |
| Kept | paths outside the meta information (e.g. material of `ALL_ANIMALS_AND_ITEMS`) survive loading and saving |
| Can only be looked at | broken JSON, unknown event, two entries, a different source, a different form of the subject, different thresholds, relations, a criterion split into two blocks |

- **Assumes:** whatever the composer could not write back unchanged must not be editable, so that saving destroys nothing.

### `PerceptionEditorTest`

`src/test/java/org/socialworld/tools/pct/PerceptionEditorTest.java`

The logic behind the dialog, without Swing, on a fresh `InMemoryPerceptionDescriptionStore` per test.

| Group | Checks |
|---|---|
| Opening | an empty slot starts empty with the given subject; a filled slot opens with its content; all 40 example rows come out word for word |
| Can only be looked at | broken rows, rows of another slot or event; nothing can be added or saved, the store stays unchanged |
| Changing | `add` keeps criteria together (order as in the JSON), leaves out duplicates; nothing new is no change; `remove` changes nothing in the store yet; threshold > 0; the subject can only change while no path is selected |
| Perception events | for all six `percipientExistsDistance…` events only the causer is allowed, even if the target was set before; other events (e.g. `percipientMoveWalk`, `candidatesMoveWalk`) allow the target; a stored row with the target can only be looked at |
| Saving | writes the opened slot; several slots each get their own perception type; saves under `getIndex()` (514), not `ordinal()`; an empty selection cannot be saved; finds other filled slots |
| Clearing | only the opened slot; also rows that can only be looked at; drops unsaved changes; an empty slot is refused; the same slot of other events stays |

### `PerceptionSlotListTest`

`src/test/java/org/socialworld/tools/pct/PerceptionSlotListTest.java`

The input field for several slots, with 100 slots (0–99).

| Test | Checks |
|---|---|
| `singleSlots` | `"3, 8,13 21"` → 3, 8, 13, 21 |
| `range` / `rangeWithStep` | `"5-7"`, `"3-18/5"` |
| `partsTogether_withoutDuplicates` | `"1-3, 2, 90-99/9"` → 1, 2, 3, 90, 99 |
| `empty_meansNoSlots` | only spaces → no slots |
| `slotOutsideOfTheRange_isRefused` | 100 or `90-100` |
| `unreadable_isRefused` | e.g. `a`, `1-`, `7-5`, `1-3/0`, `1-2-3` |

### `PerceptionSqlExportTest`

`src/test/java/org/socialworld/tools/pct/PerceptionSqlExportTest.java`

| Test | Checks |
|---|---|
| `writtenFile_isByteForByteTheExistingData` | the export equals `swpool_epd.sql` byte for byte |
| `everyRow_isLoadedLikeThePoolDoesIt` | all 40 rows load like in the pool (event 514, type, one function) |
| `existingFile_staysAsItIs` | an existing file is not overwritten |
| `withoutArgument_nothingIsWritten` | without a file name nothing is written |
| `templates_reportThePathsOutsideOfTheMetaInformation` | exactly three paths lie outside the meta information |

- **Needs:** `swpool_epd.sql` for the byte comparison. Without the file it is skipped.
- **Writes:** only into a temporary JUnit directory (`@TempDir`).

### `PerceptionCreationToolTest`

`src/test/java/org/socialworld/tools/pct/PerceptionCreationToolTest.java`

| Group | Checks |
|---|---|
| Store | example data has 40 rows; events stay apart; saving overwrites; `loadAll` hands out a copy |
| Table | the columns of a property path and of a value path with its type |
| Texts | `formatPath` with the note `[not in the meta information]`; value with its type |
| Copying | 2026-12-14: the button "Pfad kopieren" copies kind, value name and path (as in the table) separated by tabs, one line per selected row; a missing row is left out |
| Dialog | `PerceptionCreationTool` can be built and says "not the database" in its title; **skipped without a screen** |

---

## Not Covered

- nothing noted
