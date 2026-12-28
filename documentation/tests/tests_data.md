# Tests: Data and DCT

Part of the [test overview](TESTS.md): pools and tables, and the Data Creation Tool that fills them.

**60 test classes, 386 tests.**

## Overview

| Area | Test class | Tests | Checks | Skipped when |
|---|---|--:|---|---|
| Data | `Action2PerformerDescriptionPoolTest` | 8 | intensity × power, expression parser, the moves take the intensity of the action, move velocity without double acceleration, a description for every blow, the struck one in every blow | – |
| Data | `FunctionPoolTest` | 6 | building a matrix from flat arrays, table functions under func_id 0..10, func_ids for functions created at runtime, func_id 0 for a matrix not from swpool_matrix | – |
| Data | `GaussPoolAAACMMappingTest` | 4 | mapping of the two drawn indices | – |
| Data | `StartEquipmentCatalogTest` | 8 | equipment.csv: all 100 characters, kits as pieces with pairs, the material in brackets, more clothes first, barefoot, container and content apart, class names, totals | – |
| Data | `CompositionCatalogTest` | 7 | composition.csv: every concrete item class, every body build of the humans and every start animal has its composition, every recipe adds up to 100 with known materials, alternatives and spreads, mistakes named | – |
| Data | `MassAssignmentTest` | 5 | the mass and volume of a new instance: the same per objectID in every run, within the spread and evenly spread, at least 1 g, volume from shares and densities, shares read from the set | – |
| Data | `AppearanceCatalogTest` | 4 | appearance.csv: exactly one line for every material but nothing, values of the file read, nothing for a feature that does not apply, mistakes named | – |
| Data | `SurfaceCatalogTest` | 5 | surface.csv: read without problems, Human with skin and hair, beer and wine are water, every item key has a composition, the three kinds of keys, mistakes named | – |
| Data | `PredationCatalogTest` | 6 | predation.csv, who hunts whom (E2.2): the project file without problems and its kinds marked `IPredator`/`IPrey`, nearest hunter class then nearest prey class, mistakes named, the hunter eats its prey, rows of swcat_predation | – |
| Data | `FoodGrowthCatalogTest` | 3 | food_growth.csv, what grows in the run (E3.3b): the project file (Apple, Berries, Herb and the five things of the forage) without problems, mistakes named, the rows of swcat_food_growth give the same lines | – |
| Data | `DietCatalogTest` | 8 | diet.csv and the kinds of food: every being with `IFeeding` has a diet, every food a kind, `IFeeding.eats` follows the diet, mistakes named, the rows of swcat_diet give the same diets | – |
| Data | `MassCatalogTest` | 5 | mass.csv: every concrete item class, every body build and every start animal has its mass, the same keys as composition.csv, the masses of the old code taken over, mass and spread read, mistakes named | – |
| Data | `CompositionVariantsTest` | 5 | five variants per class: add up to 100, within the spread, alternatives take turns, the same catalog gives the same sets | – |
| Data | `MaterialImageRowsTest` | 3 | the rows of swknldg_materialimage from the images of a being: encounters under the criterion material, one row per count, decimal point (M11 N6) | – |
| Data | `AppearanceRowsTest` | 3 | the rows the start writes into swstate_appearance for a new world: colours per surface, NULL behind them and for none, surface set NULL without | – |
| Data | `ColourAssignmentTest` | 5 | which colour set every surface of a new instance gets: palette variant by objectID for all surfaces, natural = ID of the surface set, none without surface, the most exact line, human phenotypes with following surfaces, the right piece of a pair like the left | – |
| Data | `ColourSetsTest` | 5 | plan of the colour sets: palette sets from 2000 with one swkind_colourset row per alternative (natural without set), natural colour sets with the ID of their surface set, colours of the materials by share, same colours added up, mistakes named | – |
| Data | `ColourSetTablesTest` | 4 | swkind_colourset row with NULL for natural, valid keys; reading; TableMaterialSet.readRows of a range, fresh and ordered; TableColourSet holds IDs up to 3999, an empty place gives nothing | reading and TableColourSet |
| Data | `PaletteCatalogTest` | 7 | palette.csv: the project's file without problems, phenotypes of the same length, own colours of beer and wine, alternatives (colour set with shares or natural), keys by class, material and surface, surface names from PropertyName, mistakes named | – |
| Data | `CatalogFileReadersTest` | 2 | the simulation reads no catalog file: `<Catalog>.fromFile(` and the resource paths of the catalog files occur in the main sources only in tools.dct and the catalogs (since M11 N3 also the three of the interpretation and `CatalogLines`) | – |
| Data | `FoodSmellCatalogTest` | 4 | food_smell.csv, how far food smells (T-6b): a reach for every kind of food, mistakes named, the rows of swcat_food_smell give the same reaches, the smell event for a reach | – |
| Data | `CatalogCheckTest` | 9 | the check before "Kataloge in DB": the project's files may be written, also with the three catalogs of the interpretation, with diet and predation and with food growth; a hunter that does not eat its prey is named; a body build without Human.<build> in mass.csv or composition.csv is named; a character of material_knowledge.csv not in characters.csv is named; problems of a file carry its name | – |
| Data | `InterpretationCatalogTest` | 3 | interpretation.csv: the start values of F1 and tradeEncounters 10; a comma, an unknown name, a value out of range and a missing name are named; file → rows → catalog the same (M11 N3) | – |
| Data | `EventSensesCatalogTest` | 5 | event_senses.csv: the senses of the concept (percipientExistsDistance5000 sight, percipientExistsDistance100 sight/hearing/smell, touch, hearing, eat); an event without a line has no sense; the senses of an event give its features (N4); unknown event, unknown sense and twice are named; file → rows → catalog the same (M11 N3) | – |
| Data | `MaterialKnowledgeCatalogTest` | 4 | material_knowledge.csv: everyone and the village smith; a character without a line knows nothing more; unknown material, twice and a bad key are named; file → rows → catalog the same (M11 N3) | – |
| Data | `CatalogRowsTest` | 6 | file → rows → catalog gives the file's catalog for appearance, mass, body build, start equipment (simple class names in the rows); the numbers of Part and Side; empty and unreadable rows are named | – |
| Data | `TableCatTest` | 3 | the tables of the catalogs (swcat_): value list of a row with escaped text, the columns, reading as many rows as counted | the reading test |
| Data | `SurfaceAssignmentTest` | 4 | which surface set a new instance gets: Human for the humans, class/material before class, objectID % variants, the right piece of a pair like the left one, without a line the composition, without a composition none | – |
| Data | `SurfaceSetsTest` | 4 | what "Oberflächen aus Katalog" writes: five sets per key of surface.csv from ID 1000, behind the composition, each adds up to 100, keys accepted by swkind_surfaceset | – |
| Data | `CompositionSetsTest` | 7 | what "Material-Sets aus Katalog" writes: five sets per class from ID 100 without gaps, each adds up to 100, the coupling class + variant -> set, the humans after all items, the animals after the humans, later things at the end so that the numbers stay, every name accepted by swkind_materialset | – |
| Data | `BodyBuildCatalogTest` | 3 | the body builds of characters.csv for the running simulation: all 100 read, the same as the DCT reads, default and problems | – |
| Data | `CompositionAssignmentTest` | 7 | which set a new instance gets from swkind_materialset: item by class, human by its build, variant objectID % n, with a material only its variants, the right piece of a pair the set of the left, no template no set; the private setter the simulation calls | – |
| Data | `StartEquipmentDistributionTest` | 1 | the whole start equipment distributed as at the start of the simulation: nothing at the feet, every liquid in its container, 24 kit pieces left out | no database |
| Data | `CreateAnimalInfluenceTypeTest` | 4 | the influence type is the character of the attribute array, the same for every event type | – |
| Data | `CreateAnimalState2ActionTypeTest` | 3 | the state-to-action type is the character of the attribute array, equal to the influence type | – |
| Data | `EventReactionFamilyTest` | 4 | 116 reaction types, drawn per event family, other event types keep 1 | – |
| Data | `DatabaseAssumptionsTest` | 1 | a test is skipped without a database | – |
| Data | `SqlRowsTest` | 5 | the SQL for writing many rows at once: literals, value lists, blocks of 500 with a suffix, ON DUPLICATE KEY UPDATE, deleting by IDs in blocks | – |
| Data | `WorldTablesTest` | 10 | the rows the table classes of the save concept write: types only for event types with a place and not 0, read into arrays, attributes in array 1 and read back, 23 inventory columns, NULL for empty places and missing foreign keys, whole millimeters, the other new tables | – |
| Data | `ClassRegistryTest` | 8 | the classes of the saved objects (`sw_class`): new class_ids from the highest + 1, check of every entry, the proposal for a moved class, no proposal without exactly one free candidate, stop before loading | – |
| Data | `SimulationObjectClassesTest` | 1 | the classes a saved object may have, found on the class path: concrete, public, not the placeholder | – |
| Data | `AccessTokenPersistenceTest` | 1 | the one valid token of the cluster persistence (91) | – |
| Data | `WorldSavingTest` | 12 | saving the world into a `WorldStore` in memory: the order of concept 6 with the mark last, own pos_ids, whole millimeters and search levels, class_ids, matrix func_id, the child tables; a failing step or `sw_class` stops saving without the mark; the running save keeps the types and deletes only those of objects no longer saved (V2e), and writes those of objects created in the run (E3.3d) | – |
| Data | `WorldReadingTest` | 7 | reading the saved world into a `LoadedWorld`: everything written comes back per object, missing type rows give 0, unknown class, position, type, kind, connection or side and rows of objects not saved are problems; the images of the materials come back as entries, unknown material or criterion are problems (M11 N7) | – |
| Data | `WorldReadingDatabaseTest` | 2 | the saved world in the database read back: no problems, as many objects as the mark says, class and mass for each; and it fits together (`WorldCheck`) | no database or no saved world |
| Data | `WorldCheckTest` | 8 | the check before loading: problems of reading, `sw_class`, the count of the mark, class against type, attributes, side, inventory against `sw_item_place` (D13), unknown IDs, containers, circles; a test matrix is a note | – |
| Data | `WorldStartTest` | 4 | load or create by the mark in `sw_world`: no mark creates, the current format loads, another format is not loaded, the mark saving writes is the one the start reads and `deleteMark` (also the DCT button „Welt verwerfen“) takes it away | – |
| DCT | `AttributeArrayGeneratorTest` | 32 | attribute arrays from characters and text, need, ideal and body build of the characters | – |
| DCT | `AttributeMatrixGeneratorTest` | 19 | matrices for the characters and the mapping | – |
| DCT | `TextFileTest` | 2 | reading a text file | – |
| DCT | `CreationToolEventInfluenceDescriptionTest` | 3 | typed numbers get a decimal point | – |
| DCT | `EventInfluenceCatalogTest` | 6 | reading event_situations.csv and event_influences.csv | – |
| DCT | `EventInfluenceGeneratorTest` | 11 | generated event influence rules: tiers (hunger and tiredness at the ideal), order, factor, one character per influence type, neutral rule, need of sleep and food per character | – |
| DCT | `State2ActionGeneratorTest` | 13 | state-to-action rules per character: sleep, search for food and eat at the ideal, sleep for sleepHours, own rules from the most pronounced levels, fallback | – |
| DCT | `EventReactionGeneratorTest` | 23 | reaction rules: 7 styles × 16 variants + 4 former types per event type, 1420 rules (free food at the events of existing, E3.4); moves go away from the event (`ActionDir`); a being in sight (E2.4): flee, chase, walk away, warning call, look; the start window: at once (0 ms, at the latest 3 s) for hunter, prey and food in reach, else after 1 s (at the latest 10 s) | – |
| DCT | `AttributeCharacterOverviewTest` | 11 | overview of arrays and matrices per character | partly: no database or empty table |
| DCT | `AttributeMatrixCellTest` | 6 | text of a matrix cell | – |
| DCT | `AttributeMatrixTargetsTest` | 8 | target values of a matrix | partly: no database or empty table |
| DCT | `TablePoolAttributeDataReaderTest` | 5 | reading the real attribute tables | no database or empty table |
| DCT | `AnimalHierarchyGeneratorTest` | 14 | the animal hierarchy (`animal_hierarchy.json`, since G1 the whole of animal_hierarchy.md, partly planned) and the Java files generated from it | – |

---

## Data

### `Action2PerformerDescriptionPoolTest`

`src/test/java/org/socialworld/datasource/pool/Action2PerformerDescriptionPoolTest.java`

| Test | Checks |
|---|---|
| `scaleConstant_isTheAttributeScale` | the constant is `CONST(1 100)` |
| `intensityTimesPower_isDividedByTheScale` | `DIV(MUL(30.0, 5000), 100)` gives 1500.0 as a float |
| `commaInsideTheFirstOperand_isNotTheSeparator` | `SUB(MUL(6,7),2)` gives 40 |
| `commaOnlyInTheSecondOperand_worksAsBefore` | `SUB(50,MUL(6,7))` gives 8 |
| `everyMoveMode_givesTheEventTheIntensityOfTheAction` | walk, run, sneak, jump, swim and fly have 4 functions, the fourth gives `event_intensity` = the action intensity as it is (120 → 120, not multiplied by the power; numbers N4 2026-11-20, replaces the constant 100 of 2026-11-19; the position follows `move_velocity`) |
| `everyBlow_hasADescription_withTheGeneralEventNames` | all 6 punches have 6 functions, all 7 weapon modes 7 (5 and 6 until the target came in, animal plan E2.1a, 2026-12-22); the first gives `event_direction` (the view), the second the actor's intensity (P3, B1, 2026-11-20; before only punchRightFistStraight and weaponClub had one, with punch_/useWeapon_ names). The event intensity needs the power of a real actor and is not evaluated here |
| `everyBlow_givesTheEventTheStruckOne_asTheLastFunction` | animal plan E2.1a (2026-12-22): the last function of a punch and of a weapon blow gives `event_target`, the object in `action_target`, so the bystanders see who is struck |
| `moveVelocity_isTakenAsItIs_theAccelerationIsNotAddedTwice` | the event velocity is the `move_velocity` of the action (100), the acceleration (50) is not added again; the move action already integrated it (movement concept G2) |

### `FunctionPoolTest`

`src/test/java/org/socialworld/datasource/pool/FunctionPoolTest.java`

| Test | Checks |
|---|---|
| `createMatrix_putsEveryCellInItsPlace` | `createMatrix` puts every share, function and offset of a flat array into its own cell, and offsets stay offsets |
| `createMatrix_withFloatingPointShares_doesNotDivideBy100` | with floating-point shares the matrix does not divide by 100 |
| `tableFunctions_haveTheIndexOfTheirTypeAsFuncID` | func_id 0..10 hold the table function of the `FunctionByTable_Type` with that index; they compute the same as a new `FunctionByTable` of the type at 0, 1111, …, 9999 |
| `register_givesEachFunctionObjectOneFuncIDFromTheRuntimeRange` | `register` gives a function a func_id from `FIRST_RUNTIME_FUNCTION_ID` (10000) on, the same object always the same func_id, another object another one; `getFunction` finds them |
| `getFunction_beyondTheRegisteredRuntimeFunctions_isNothing` | an unknown func_id gives `FunctionNothing` |
| `matrixFuncIDFromDB_isZero_forAnythingNotReadFromSwpoolMatrix` | `getMatrixFuncIDFromDB` (save concept D14, step 5) gives 0 for null, a runtime function and a table function; only a matrix read from `swpool_matrix` has its func_id |

- **Assumes:** the three new tests use the singleton `FunctionPool`. Building it tries to read the matrices from the database (only reading); without a database it prints the caught exception and goes on with the test data.
- **Not checked:** reading from `swpool_matrix_rowcol`.

### `GaussPoolAAACMMappingTest`

`src/test/java/org/socialworld/datasource/pool/GaussPoolAAACMMappingTest.java`

Only the empty mapping, nothing is read from the database.

| Test | Checks |
|---|---|
| `withoutEntry_theDrawnIndexStays` | without an entry the drawn index is returned |
| `entry_givesTheMatrixIndex_forExactlyThisPair` | an entry applies only to its own pair |
| `allCornersAreReachable` | −99/−99 and 99/99 work |
| `indexOfExactlyTheCapacity_countsAsTheOutermostPlace` | an index of exactly ±100 counts as ±99 |

### `CreateAnimalInfluenceTypeTest`

`src/test/java/org/socialworld/datasource/createObjects/CreateAnimalInfluenceTypeTest.java`

A human or an animal gets the influence type of the character of its attribute array, the same for every event type (EID concept A7, since 2026-11-18). Before, `CreateSimulationObjects.initState` drew an independent influence type per event type from `GaussPoolInfluenceType`; that stays for all other objects. Without database.

| Test | Checks |
|---|---|
| `gaussIndexZero_isTheFarmer_forEveryEventType` | gauss index 0 gives influence type 0 (farmer) in all `MAX_EVENT_TYPE` places (528 since 2026-12-16) |
| `bothSidesOfTheGaussPool_leadToTheSameCharacter` | +3 and −3 both give 3 (maid), +99 and −99 both give 99 (child prodigy) |
| `sleepAndPunch_getTheSameInfluenceType` | gauss index −68: `selfSleep` and `candidatesPunchLeftFistStraight` both get 68 (wrestler) |
| `gaussIndexOutsideThePool_staysAtTheLastInfluenceType` | ±100 (only for a gauss value of exactly 4.0) gives 99 |

- **Assumes:** the gauss index of an attribute array is ±(character number − 1) (`AttributeArrayGenerator`) and the influence type of the event influence rules is character number − 1 (generator).
- **Not checked:** that `CreateAnimal.initState` really calls it; that needs the whole creation of objects (see "Not Covered").

### `CreateAnimalState2ActionTypeTest`

`src/test/java/org/socialworld/datasource/createObjects/CreateAnimalState2ActionTypeTest.java`

A human or an animal gets the state-to-action type of the character of its attribute array, character number − 1, like the influence type (A7, since 2026-11-18). Before, every object got type 1 from `GaussPoolState2ActionType`; that stays for all other objects. Without database.

| Test | Checks |
|---|---|
| `bothSidesOfTheGaussPool_leadToTheSameCharacter` | 0 → 0, +3 and −3 → 3, −99 → 99 |
| `theTypeIsTheInfluenceType` | for every gauss index −99..99 the same as `influenceTypesOfCharacter` |
| `gaussIndexOutsideThePool_staysAtTheLastType` | ±100 gives 99 |

- **Not checked:** that `CreateAnimal.initState` really calls it (see "Not Covered").

### `EventReactionFamilyTest`

`src/test/java/org/socialworld/datasource/pool/EventReactionFamilyTest.java`

The reaction type does not follow the character: `CreateAnimal.initState` draws one type per event family (`EventReactionFamily`: scream, say, whisper heard, looked at, touched, since animal plan E2.4 2026-12-22 a being in sight with 8 event types), uniformly from 0 to 115 (`erd_regeln_konzept.md` E4, since 2026-11-18). Without database.

| Test | Checks |
|---|---|
| `thereAre116ReactionTypes` | `CAPACITY_GPRT_ARRAY` is 116 (7 × 16 + 4) |
| `everyFamilyGetsADrawnType_theOtherEventTypesKeepType1` | the families get 0..115, `selfSleep` and `candidatesMoveWalk` keep 1 |
| `theFamiliesAreDrawnSeparately_andAllTypesOccur` | 2000 draws: scream and looked-at differ at least once, all 116 types occur |
| `drawingDoesNotChangeTheGaussPool` | the drawn array is a copy |

- **Not checked:** that `CreateAnimal.initState` calls it (see "Not Covered").

### `DatabaseAssumptionsTest`

`src/test/java/org/socialworld/datasource/mariaDB/DatabaseAssumptionsTest.java`

- **Checks:** when the table cannot be reached, the calling test is aborted and counts as skipped.
- **Not checked:** `assumeDatabaseIsAvailable` (2026-11-24), for tests that read no table themselves but create objects that reach the database; without `application.properties` or a running database `ConnectionMariaDB.getInstance()` throws, and the calling test is skipped.

### `SqlRowsTest`

`src/test/java/org/socialworld/datasource/mariaDB/SqlRowsTest.java`

`SqlRows` builds the SQL for writing many rows at once (save concept, step 2, 2026-11-29): one INSERT with many value lists instead of one statement per row; `Table.insertRows` and `Table.deleteRows` run it in blocks of `ROWS_PER_STATEMENT` (500).

| Test | Checks |
|---|---|
| `literals_numbersWithAPoint_nullAndNaNAsNull_stringsQuotedAndEscaped` | 12, 131.5 with a point, null, NaN and infinite as NULL, true as 1, strings in quotes with `'` doubled and `\` escaped |
| `aRow_isAValueList` | `(1, 2.5, NULL, 'a')` |
| `manyRows_goIntoBlocks_withTheSuffixOnEveryStatement` | 1001 rows give 3 statements (500, 500, 1), each with the suffix; no rows, no statement |
| `onDuplicateKeyUpdate_namesEveryColumn` | `ON DUPLICATE KEY UPDATE type = VALUES(type), mass = VALUES(mass)` |
| `deletes_goIntoBlocksOfIDs` | 3 IDs in blocks of 2 give 2 DELETE … IN statements; no IDs, no statement |

- **Needs:** no database.

### `WorldTablesTest`

`src/test/java/org/socialworld/datasource/tablesSimulation/WorldTablesTest.java`

The table classes for saving the world (save concept, step 2, 2026-11-29): new `TableClass`, `TableWorld`, `TableItem`, `TableItemPlace`, `TableObjectDirection`, `TablePerceptionByEvent`; `TableInfluenceByEvent` and `TableReactionByEvent` on the new base `TableTypesByEvent`; `TableObject` (class_id, mass, volume, matrix_func_id as reference into `swpool_matrix`, saving with ON DUPLICATE KEY UPDATE), `TablePosition` (blocks, own pos_id) and `TableInventory` (one column per place) extended. Only the SQL building blocks are tested: a table class opens the database connection in its constructor.

| Test | Checks |
|---|---|
| `typesByEvent_writeOnlyTheEventTypesThatExist_withTheirIndex` | one row per event type with a place in the array (index below `MAX_EVENT_TYPE`), with its index; nothing and the technical events (528 and up) are not written |
| `typesByEvent_areReadIntoArraysOfAllPlaces_inAnyOrder_withoutPlacesOutside` | rows in any order give one array of `MAX_EVENT_TYPE` places per id, in the order of first appearance; event types outside are left out |
| `inventory_hasOneColumnPerPlace_asInTheScript` | the 23 columns in the order of `InventoryPlace`, as in `speichern_1_neue_tabellen.sql`; no `noWhere` |
| `inventory_writesNullForAnEmptyPlace` | id and 23 values; an empty place and item 0 give NULL; a human 0 is left out |
| `anObject_withoutClassPositionOrMatrix_writesNull_forTheForeignKeys` | class, position and matrix 0 give NULL, mass and volume with a point, locBase25 null gives NULL, id 0 is left out; the column list |
| `typesByEvent_leaveOutTheTypes0_readingGives0ForThem` | a type 0 is not written (step 5, 2026-11-30): reading gives 0 for a missing row, so nothing is lost; an array of zeros gives no row |
| `attributes_oneRowPerAttribute_inArray1_countedFrom1` | `sw_attribute`: one row per attribute, array_nr 1 (the one `LoadAnimal` reads), attrib_nr from 1; id 0 and no array are left out |
| `attributes_areReadIntoOneArrayPerObject_asLongAsItsHighestAttribNr` | reading `sw_attribute` back (step 7a): one array per id in the order of attrib_nr, a gap stays 0, attrib_nr 0 is left out |
| `aPosition_isWrittenInWholeMillimeters` | 1234.4 → 1234, 1234.5 → 1235, −0.4 → 0; pos_id 0 is left out |
| `theOtherTables_writeTheirRows` | item side, item place (holder 0 left out), a direction (kind 2 = active velocity), the mark of the world with its date; the fingerprint of the ground as NULL without ground and quoted with ground (ground concept H1c) |

- **Needs:** no database.
- **Not checked:** the statements against MariaDB (the schema of `speichern_1_neue_tabellen.sql`); reading (`select`) of the new classes.

---

### `ClassRegistryTest`

`src/test/java/org/socialworld/datasource/world/ClassRegistryTest.java`

The classes of the saved objects (save concept 4.1, step 3, 2026-11-29): `ClassRegistry` gives out the class_ids, checks the entries of `sw_class` and proposes the new name of a class that changed its package. The store in memory (`InMemoryClassStore`) stands for `sw_class`.

| Test | Checks |
|---|---|
| `newClasses_getTheHighestIDPlusOne_theOldOnesKeepTheirs_eachNameOnce` | empty store: 1, 2 in the order of first appearance, a name asked for twice once; existing 3 and 7 stay, the new class gets 8 |
| `ensure_writesOnlyTheMissingClasses_andGivesTheIDOfEveryClassAskedFor` | only the missing class is written; the ID of every class asked for; a second call writes nothing |
| `usableClasses_passTheCheck` | Shirt, Apple and Human give no problem |
| `aMovedClass_getsTheClassWithTheSameSimpleNameAsProposal_andKeepsItsID` | a Shirt in an old package: "Klasse nicht gefunden", proposal the Shirt that exists, the report line; taking it changes only the name, afterwards no problem |
| `withoutOneFreeCandidate_thereIsNoProposal_andTheUserDecides` | no class with the name, several, the one already under another class_id, two broken entries with the same proposal: no proposal, a hint each; taking proposals changes nothing |
| `classesThatLoadButAreNoSavedObject_areProblemsWithTheirReason` | abstract `Item`, `String` (no SimulationObject), the placeholder `NoSimulationObject` |
| `beforeLoading_aClassThatDoesNotLoad_stopsTheLoading_withTheReport` | all fine: no exception; one broken entry: IllegalStateException with the count and the report line |
| `theStoreInMemory_behavesLikeTheTable_aNameAndAnIDOnlyOnce` | an ID or a name twice, renaming to a name that is taken, renaming a missing ID: exception |

- **Needs:** no database.
- **Not checked:** `TableClassStore` against `sw_class`; the DCT button "Klassen".

---

### `SimulationObjectClassesTest`

`src/test/java/org/socialworld/datasource/world/SimulationObjectClassesTest.java`

The list of classes the proposals are searched in: the public concrete subclasses of `SimulationObject` with a public constructor without arguments, found under `org.socialworld.objects` on the class path.

| Test | Checks |
|---|---|
| `theList_holdsTheConcreteClasses_notTheAbstractOnes_norThePlaceholder` | Human, Shirt and Apple are in it; `SimulationObject`, `Item`, `Food` and `NoSimulationObject` are not; every entry is usable; sorted |

- **Needs:** no database.
- **Not checked:** the classes in a jar file (the tests read the folders of the build).

---

### `AccessTokenPersistenceTest`

`src/test/java/org/socialworld/datasource/world/AccessTokenPersistenceTest.java`

The token of saving the world (save concept D10, step 4, 2026-11-30): with it an object writes its data into an `ISaveData`. Only the package `datasource.world` gets it.

| Test | Checks |
|---|---|
| `thereIsOneValidToken_ofTheClusterPersistence` | always the same token, valid, of the cluster persistence; the cluster has index 91 and is found by its name |

- **Needs:** no database.

---

### `WorldSavingTest`

`src/test/java/org/socialworld/datasource/world/WorldSavingTest.java`

Saving the world (save concept 6, step 5, 2026-11-30): the objects write themselves into a `WorldSaveData` (the `ISaveData` for the tables), and `WorldSaving` writes it into a `WorldStore` in the order of concept 6. The tests fill the `WorldSaveData` by hand (a human with a knife in the right hand, a left shoe on the ground) and write into `InMemoryWorldStore` and `InMemoryClassStore`.

| Test | Checks |
|---|---|
| `theWorld_isWrittenInTheOrderOfTheConcept_andTheMarkComesLast` | delete the mark, empty the data, pos_id, positions, objects, attributes, the three type tables, directions, inventory, item places, items, the images of the materials (M11 N7), last the mark with the number of objects and the fingerprint of the ground (ground concept H1c); the console line |
| `positions_getOwnPosIDs_wholeMillimeters_andTheirSearchLevels_anObjectWithoutHasNone` | pos_ids from the first free one on, rounded to whole mm, locBase9 and locBase25 as `Position` calculates them, also in `sw_object`; the carried knife has no position |
| `theObjects_getTheirClassIDs_typeMassState2ActAndTheFuncIDOfTheMatrix` | the human keeps its class_id, the new classes get the highest + 1; type, mass, volume, state2act and matrix func_id in the row; 0 without matrix |
| `theChildTables_getAttributesTypesDirectionsInventoryItemPlacesAndSides` | attributes and types per object, the directions with their kind, the right hand, the knife held (carried, offset), the sides as numbers (none 0, left 1) |
| `aStepThatFails_stopsSaving_andTheMarkIsMissing` | after a failing step nothing more is written, the mark is missing, the console line says where |
| `sw_classThatFails_stopsSaving_beforeAnyObjectIsWritten` | a class that cannot be inserted stops saving after emptying, before positions and objects |
| `aMatrixFromTheTestData_isCounted_andHasNoFuncID` | func_id 0 (a test matrix) is counted; an object without matrix is not |
| `aValueBeforeTheObject_isRefused` | a value that comes before the object is an error |
| `savingTheRunningWorld_keepsTheTypes_andDeletesOnlyThoseOfObjectsNoLongerSaved` | V2e: after a full save and an eaten apple with types in two tables, the running save empties all but the types, deletes the apple's types after `sw_object` (2 deleted), keeps the human's array as it was, writes no types (the three steps of E3.3d find no new object); the console line ends with "0 material image rows, types kept (2 rows of objects no longer saved deleted, 0 new objects written)"; `sim_time` and the fingerprint of the ground in the mark |
| `savingTheRunningWorld_writesTheTypesOfObjectsCreatedInTheRun_andOnlyThose` | E3.3d: an apple grown in the run with a perception type gets its rows, a thing without any type none; the human keeps its array (not written again); 1 new object, the console line ends with "1 new objects written)" |
| `writingTheTypesOfNewObjects_thatFails_stopsSaving_andTheMarkIsMissing` | the step for sw_reactionbyevent fails: "sw_reactionbyevent of objects created in the run", no mark |
| `deletingTheTypesOfObjectsNoLongerSaved_thatFails_stopsSaving_andTheMarkIsMissing` | V2e: a failing delete stops saving, the mark is missing, the line says where |

- **Needs:** no database.
- **Not checked:** `TableWorldStore` against MariaDB (no test writes to the database), also its `DELETE t FROM … t JOIN sw_object o ON o.id = t.id WHERE o.class_id IS NULL` of V2e, which counts rows, while the store in memory counts objects per table; the objects writing themselves (that is `SaveDataTest`); the run (confirmed 2026-11-30: 1214 objects).

---

### `WorldReadingTest`

`src/test/java/org/socialworld/datasource/world/WorldReadingTest.java`

Reading the saved world (save concept, step 7a, 2026-11-30): `WorldReading` reads each table once and whole through the `WorldStore` into a `LoadedWorld`, the mirror of `WorldSaveData`. The tests write the small world of `WorldSavingTest` into `InMemoryWorldStore` and read it back, or put wrong rows into it.

| Test | Checks |
|---|---|
| `whatWasSaved_comesBack_perObject_inTheWordsOfTheSimulation` | in the order of the IDs: type, class name, position in whole mm, mass, volume, state2act, matrix func_id, attributes, types, directions, inventory; the knife held by the human (carried, offset), without position, side none |
| `anObjectWithoutTypeRows_has0Everywhere_inArraysOfAllPlaces` | the shoe has no type rows: three arrays of `MAX_EVENT_TYPE` zeros |
| `aClassIDWithoutClass_aMissingPosition_andAnUnknownType_areProblems` | the problems in the order of the IDs; an unknown type leaves the object out |
| `theImagesOfTheMaterials_comeBackAsEntries_andUnknownMaterialsCriteriaAndObjects_areProblems` | swknldg_materialimage (M11 N7): encounters and a colour count of linen come back as entries of the object and give the images again; material 999, criterion 99 and a row of an object not saved are problems |
| `rowsOfObjectsThatAreNotSaved_andUnknownKindsConnectionsAndSides_areProblems` | rows of attributes, types, inventory of objects not saved; the kind view (6, never written), connection 77, side 5 |
| `everyKindOfDirection_findsItsNumberInTheTable_andBack` | the numbers of `sw_objectdirection` both ways; view and 0 are not loaded |
| `aTableThatCannotBeRead_isAProblem_notAnException` | an exception while reading becomes a problem |

- **Needs:** no database.

---

### `WorldReadingDatabaseTest`

`src/test/java/org/socialworld/datasource/world/WorldReadingDatabaseTest.java`

The saved world in the database read back (step 7a): only reads.

| Test | Checks |
|---|---|
| `theSavedWorld_isReadWithoutProblems_andHasAsManyObjectsAsTheMarkSays` | no problems, as many objects as `object_count`; every object with class, mass above 0 and three type arrays; every human with attributes and inventory, every item with a side |
| `theSavedWorld_fitsTogether_beforeLoading` | `WorldCheck.checkSavedWorld` finds no problem (step 7b); prints the report |

- **Needs:** the database and a saved world (`sw_world`); otherwise it skips itself.

---

### `WorldCheckTest`

`src/test/java/org/socialworld/datasource/world/WorldCheckTest.java`

The check before loading (save concept, step 7b, 2026-11-30): `WorldCheck` collects everything that does not fit together; nothing is repaired (D13). Any problem stops the loading, a note only says what loading does differently. The worlds are made by hand (a human with knife and sack, a bread inside).

| Test | Checks |
|---|---|
| `aWorldThatFitsTogether_isLoadable_withoutProblemsOrNotes` | no problem, no note, the one line of the report |
| `theProblemsOfReading_andAMarkThatCountsOtherwise_stopTheLoading` | the problems of `WorldReading` come first, then a wrong count, an item without side |
| `anEntryOfSwClassThatDoesNotLoad_stopsTheLoading` | the report of `ClassRegistry` with the hint to the DCT button |
| `aClassThatDoesNotFitTheType_anAnimalWithoutAttributes_andAnItemWithAnInventory_areProblems` | a knife saved as humanoid (since H1, 2026-12-22: "is no Humanoid, but the type is humanoid"; the type was called human before), a humanoid without attributes, an item with an inventory |
| `inventoryAndItemPlaces_mustTellTheSame_D13` | on the place of one human but carried by another, on two places, carried by a human but on none of its places |
| `unknownIDs_aHolderThatIsNoContainer_andACircle_areProblems` | an item or holder not saved, inside a bread, two items inside each other (only those in the circle report it) |
| `aHumanWithoutMatrixFromThePool_isANote_notAProblem` | matrix func_id 0: a note, the world stays loadable |
| `withoutAMark_theWorldIsNotLoaded` | no mark: a problem |

- **Needs:** no database.

---

### `WorldStartTest`

`src/test/java/org/socialworld/datasource/world/WorldStartTest.java`

Load or create (save concept L13, steps 6 and 7e, 2026-11-30): `WorldStart.decide` asks for the mark in `sw_world` (`WorldMark`). Since step 7e a mark of the current format is loaded; the bridge `LOADING_READY` of step 6 is gone.

| Test | Checks |
|---|---|
| `withoutAMark_theWorldIsCreated` | no mark: create, with the line for the console |
| `aMarkOfTheCurrentFormat_isLoaded` | a mark of format 1: load; the line names date and objects |
| `aMarkOfAnotherFormat_isNotLoaded` | another format version: create |
| `theMarkWrittenBySaving_isTheOneTheStartReads` | with `InMemoryWorldStore`: no mark, then the mark of `insertMark` is read back (with the fingerprint of the ground, ground concept H1c), after `deleteMark` (as saving and the DCT button „Welt verwerfen“ do) none again |

- **Needs:** no database.
- **Not checked:** `TableWorldStore.readMark` against MariaDB and the start itself (`Simulation.startSimulation`: load or create, refused for a world that cannot be loaded); that comes with the run, step 8.

---

### `CompositionCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/CompositionCatalogTest.java`

The typical composition of the item classes (composition concept Z2, 2026-11-24), read by `CompositionCatalog` from composition.csv next to equipment.csv: `<class>;<material>:<share>+-<spread>,...|<alternative>`. Since 2026-11-25 (body build concept B2) the humans are in it too, one line `Human.<build>` per body build (enum `BodyBuild`). The shares of a recipe add up to 100; `|` separates alternatives (a bowl of wood or of clay). The item classes are found by `ConcreteItemClasses` (test sources), the same search as in `AllItemsInitStateTest`.

| Test | Checks |
|---|---|
| `theCatalog_isReadWithoutProblems` | composition.csv has no line with a mistake |
| `everyConcreteItemClass_hasItsComposition_andTheCatalogNoOther` | every concrete item class has a line, the catalog names no other item class, exactly as many as there are concrete item classes (the `Human.` lines and the animals left aside; until 2026-11-25 a fixed "at least 107") |
| `theStartAnimals_haveTheirRecipe` | animal plan B1 (2026-12-21): husky, chihuahua, stork and ostrich are animal classes (`AnimalClasses`) and have a recipe; the stork has feathers, the husky fur |
| `everyBodyBuild_hasItsRecipe_andNoOtherHumanIsThere` | exactly the 5 lines `Human.<build>`, one per `BodyBuild`; `humanKey(stout)` is `Human.stout`; the main material of a human is meat |
| `everyRecipe_addsUpTo100_withKnownMaterials` | every material is known, no spread larger than its share, every recipe adds up to 100 |
| `alternatives_andSpreads_areRead` | comments and empty lines are skipped; `Bowl` has two alternatives; `linen:7±3` (also written `+-`) gives share 7 and spread 3; the main part is the largest |
| `linesWithAMistake_areLeftOut_andNamed` | unknown class, unknown material, sum 90, share no number, missing field, a class twice, a material twice, unknown body build `Human.giant`: 8 problems, only the correct lines (`Oar`, `Human.wiry`) stay |

- **Needs:** no database.

### `AppearanceCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/AppearanceCatalogTest.java`

The appearance of the materials (appearance and features concept A4, build plan B1.6, 2026-12-08), read by `AppearanceCatalog` from appearance.csv next to composition.csv and mass.csv: `<material>;<colour>;<gloss>;<wetness>;<smoothness>;<hardness>;<temperature>;<sound>;<smell>`. The colour is the natural colour of the material and never nothing; a feature may be `nothing` when it does not apply (a liquid has no hardness). Brightness is no column, it comes from the colour.

| Test | Checks |
|---|---|
| `theCatalog_isReadWithoutProblems_andHasEveryMaterialButNothing` | appearance.csv has no line with a mistake and a line for each of the 50 materials |
| `theValuesOfTheFile_areRead` | iron dimgray, satin, hard, cold, clinking; water wet without smoothness and hardness; ice slippery, leaves rustling, skin warm; nothing has no entry |
| `aLine_isRead_andNothingStandsForAFeatureThatDoesNotApply` | comments, empty lines and blanks around the fields are skipped; `nothing` is taken for a feature; a material without a line is named |
| `linesWithAMistake_areLeftOut_andNamed` | missing field, unknown material, colour nothing, unknown gloss and smell (both named in one problem), a material twice: 5 problems, only clay stays |

- **Needs:** no database.

### `SurfaceCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/SurfaceCatalogTest.java`

The surfaces of the objects (appearance and features concept A7, A7a, build plan B2.2, 2026-12-09), read by `SurfaceCatalog` from surface.csv: the recipes of composition.csv (`CompositionCatalog.parseRecipe`), but shares of the area. Keys: `Human` for every human (E1), the simple name of an item class, or `<class>/<material>` for the instances with this main material. An item without a line has the surface of its composition (A7a).

| Test | Checks |
|---|---|
| `theCatalog_isReadWithoutProblems_andHasTheHuman` | surface.csv has no line with a mistake; `Human` is skin and hair |
| `beerAndWine_showTheLiquidItself` | `Beer` and `Wine` have one recipe each, water 100 (2026-12-16: before, malt made beer rough and firm) |
| `everyItemKey_belongsToAClassWithAComposition` | the class of every item key has a line in composition.csv, because only an instance with a composition gets a surface |
| `theThreeKindsOfKeys_areRead` | `Human`, `Jug` and `Hat/straw` are read; share and spread, two alternatives; an unknown key gives an empty list; `keyOf(Hat, straw)` |
| `linesWithAMistake_areLeftOut_andNamed` | missing recipe, unknown class (also before `/`), unknown material after `/`, `Human.wiry` (only `Human` stands for the humans), shares not adding up to 100, a key twice: 7 problems, only `Bucket` stays |

- **Needs:** no database.

### `DietCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/DietCatalogTest.java`

Animal plan E1 to E4 (2026-12-21): every eatable thing has a `FoodKind` (`IEatable.getFoodKind()`: the food groups and the herb; processed food by its main part). `DietCatalog` reads diet.csv (`<class>;<kind>:<share>,...`, shares 1 .. 100, together 100); a being takes the line of its class or of the nearest class above it (Husky → Dog). `IFeeding.eats` (mammals and birds, so also humans): eatable and its kind in the diet; without a diet every eatable thing counts. The simulation reads swcat_diet (`Kataloge in DB`).

| Test | Checks |
|---|---|
| `theFile_hasNoProblems_andALineForHumans` | diet.csv reads without problems and has a line `Human` |
| `everyBeingWithIFeeding_hasADiet` | human, husky, chihuahua, stork and ostrich carry `IFeeding` and have a diet; the husky that of `Dog` |
| `everyFood_hasAKind` | every concrete class of `EnumFood` has a kind; apple fruit, turnip roots, sausage meat, dried fish fish, bread bread, grain seeds, cheese milk, honey nectar, herb leaves |
| `theDiets_decideWhatIsEaten` | the dog eats sausage, not apples; the ostrich apples, not sausage; the stork dried fish; humans bread, apples, sausage, cheese, honey, turnip; without a diet everything eatable; a stork is never food |
| `theForage_isForAnimals_notForHumans` | humans eat none of grubs, earthworms, grain, tuft of grass, carrion; the dog carrion, the stork grubs and earthworms, the ostrich grubs, grain and grass, the chicken grubs, earthworms and grain; ostrich and chicken still eat bread |
| `forEveryStartAnimal_somethingItLikes_grows` | for husky, chihuahua, stork, ostrich and chicken at least one line of food_growth.csv has a share of 15 or more in the diet, so that every variant of the rule for food in sight answers |
| `mistakesInTheFile_areNamed_andTheLineIsLeftOut` | shares not adding up to 100, an unknown kind, an unknown class, a share above 100, a class twice, a wrong separator: 6 problems, only the first ostrich stays |
| `theRows_giveTheSameDiets` | the rows of swcat_diet give the same diets back; no rows give "swcat_diet is empty"; an unknown kind index is named |

- **Needs:** no database.
- **Not checked:** the abort of `eat` and `eatUp` with a real diet in a run.

### `PredationCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/PredationCatalogTest.java`

Animal plan E2.2 (2026-12-22): `PredationCatalog` reads predation.csv (`<hunter>;<prey>;<share>`, simple class names of species or groups, share 1 .. 100). One line serves both sides: `IPredator.preyShareOf` and `IPrey.fearShareOf` ask `shareOf(hunter class, prey class)`. The line of the nearest hunter class counts (its own before those above), among its lines that of the nearest prey class. The simulation reads swcat_predation (`Kataloge in DB`).

| Test | Checks |
|---|---|
| `theFile_hasNoProblems_andTheDogHuntsTheChicken` | no problems, no diet problems, Dog → Chicken 60; every hunter of the file is `IPredator`, every prey `IPrey` |
| `aLine_holdsForTheClassesBelow_andOnlyInItsDirection` | `Dog;Galloanserae`: husky → chicken 40, chicken → husky 0, husky → stork 0, null 0 |
| `theNearestHunterClassCounts_andAmongItsLinesTheNearestPrey` | Husky has its own line, so the Dog lines do not count for it; Dog → Chicken takes its own line before Galloanserae |
| `wholeAnimalClasses_humanoids_unknownNames_andBadShares_areNamed` | `Mammal` (a whole animal class), `Elf` (humanoid), unknown class, hunts itself, share 0, share not a number, two fields, a pair twice: 8 problems, one line stays |
| `aHunter_mustEatItsPrey` | ostrich → chicken (no meat) and dog → locust (no insects, no worms) named; stork → eel and husky → eel (fish) fine; a hunter without diet named |
| `theRows_goThereAndBack` | rows give the same shares back; no rows give "swcat_predation is empty"; a share of 101 is named |

- **Needs:** no database.
- **Not checked:** the catalog from the database (`getInstance`); that is the run after "Kataloge in DB".

### `FoodGrowthCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/FoodGrowthCatalogTest.java`

Animal plan E3.3b (2026-12-23): `FoodGrowthCatalog` reads food_growth.csv (`<item>;<per minute>;<at most>`, simple name of an eatable item class). Once a minute that many new pieces grow while fewer than "at most" free pieces lie in the world (E3.3c). The simulation reads swcat_food_growth (`Kataloge in DB`).

| Test | Checks |
|---|---|
| `theFileOfTheProject_hasTheEightThings_withoutProblems` | no problems, the eight lines (since 2026-12-28 with grubs, earthworms, grain, grass tuft, carrion) in their order; Herb found in `plantparts` with 3 per minute and at most 200 |
| `aLineWithAMistake_isLeftOut_andNamed_theOthersAreRead` | unknown class, not eatable (Boot), per minute 0, at most below per minute, a class twice, not a number, two fields: 7 problems, one line stays |
| `theRowsOfTheTable_readBack_giveTheSameLines` | the rows of the file read back as from the table give the same lines, no problems |

- **Needs:** no database.
- **Not checked:** the catalog from the database (`getInstance`); that is the run after "Kataloge in DB".

### `MassCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/MassCatalogTest.java`

The typical mass of the item classes and of the humans by body build (mass concept D4, D6, step 3, 2026-11-27), read by `MassCatalog` from mass.csv next to composition.csv: `<class>;<mass>;<spread>`, mass in whole grams (at least 1), spread in percent of the mass (0 .. 50). The keys are the same as in composition.csv, so every instance that gets a composition gets a mass too.

| Test | Checks |
|---|---|
| `theCatalog_isReadWithoutProblems` | mass.csv has no line with a mistake |
| `everyConcreteItemClass_andEveryBodyBuild_hasItsMass_andTheCatalogNoOther` | exactly the concrete item classes (`ConcreteItemClasses`), one `Human.<build>` per `BodyBuild` and the five start animals (chicken since E2.5); the same keys as `CompositionCatalog` |
| `theOldMasses_areTakenOver` | hammer 800 g, axe 1800, knife 150, stone 500, shield 4000 as in the old code; apple and banana 150 (before 20 and 15 g, too light for a whole piece) |
| `massAndSpread_areRead` | comments and empty lines are skipped, blanks around the fields too; `Hammer; 800 ;10` gives 800 g and 10 %; spread 0 is allowed; an unknown class gives `null` |
| `linesWithAMistake_areLeftOut_andNamed` | unknown class, missing field, no whole number, mass 0, spread 51, a class twice, unknown body build `Human.giant`: 7 problems, only `Oar` and `Human.wiry` stay |

- **Needs:** no database.
- **Not checked:** the volume and the spread per instance, see `MassAssignmentTest`.

### `MassAssignmentTest`

`src/test/java/org/socialworld/datasource/createObjects/MassAssignmentTest.java`

What `StartCreation` gives every new instance after its composition (mass concept 3.2, 3.3, step 4, 2026-11-28), computed by `MassAssignment`: mass = typical mass x (1 + spread x u), u evenly in [-1, 1] from a seed of class name and objectID (mixed by SplitMix64, since `java.util.Random` gives close first numbers for consecutive IDs), whole grams, at least 1; volume = sum of (mass x share / 100) / density over the materials.

| Test | Checks |
|---|---|
| `theSameInstance_getsTheSameMass_inEveryRun` | hammer 800 g +-10 %: the same objectID gives the same mass again (99 IDs) |
| `theMass_staysWithinTheSpread_andTheInstancesDiffer` | 1000 hammers: all within 720 .. 880 g, more than 100 different masses, 400 .. 600 lighter and 400 .. 600 heavier than 800 |
| `withoutSpread_theMassIsTheTypicalOne_andNeverBelow1` | spread 0 gives exactly 65000 g; 1 g with 50 % never below 1; no entry gives 0 |
| `theVolume_isTheSumOfMassShareByDensity_withoutMaterialsWithoutDensity` | 1000 g of iron 80 and wood 20 as the formula; `nothing` (density 0) is left out; no shares give 0 |
| `theShares_areReadFromTheSet_andEmptyWithoutASet` | a set steel 85, leather 8, wood 7 gives exactly these; no set and the nothing set give none |

- **Needs:** no database.
- **Not checked:** the call in `StartCreation` (needs the database and the whole start); it is seen in a run (mass concept step 7).

### `CompositionVariantsTest`

`src/test/java/org/socialworld/datasource/createObjects/CompositionVariantsTest.java`

The five variants of the composition of every class (composition concept Z2, K3), made by `CompositionVariants`: the alternatives take turns; every share except the main one is drawn in its spread, the main material takes the rest to 100 and has to stay in its own spread (otherwise the draw is repeated). The random numbers start from the class name and the number of the variant.

| Test | Checks |
|---|---|
| `everyClass_getsFiveVariants_thatAddUpTo100_withinTheSpread` | for all classes: 5 variants, the materials of the recipe in its order, every share at least 1 and within its spread, sum 100 |
| `theSameCatalog_givesTheSameSets` | two runs give the same variants |
| `alternatives_takeTurns` | the ring: gold, silver, bronze, copper, gold |
| `withASpread_theInstancesDiffer_withoutOne_theyDoNot` | rags give more than one variant, rope always hemp 100 |
| `aClassWithoutRecipe_hasNoVariants` | an unknown class gives none |

- **Needs:** no database.

### `CompositionSetsTest`

`src/test/java/org/socialworld/datasource/createObjects/CompositionSetsTest.java`

What the button "Material-Sets aus Katalog" of the PropertySetCreationTool writes (composition concept Z3, 2026-11-24), planned by `CompositionSets` without the database: the variants of every class of composition.csv as material sets from ID 100 on (swset_material) and the coupling class + variant -> set (swkind_materialset). The sets below 100 stay free (old sets). Since 2026-11-25 the humans (`Human.<build>`) are planned like a class, at the end of the file.

| Test | Checks |
|---|---|
| `theSets_startAt100_withoutGaps_andFitIntoTheTable` | 5 sets per class, IDs from 100 on without gaps, the last below 1000 |
| `everySet_addsUpTo100_withLfdNrFrom1_andKnownMaterials` | lfd_nr counts from 1 per set, every material is known, every set adds up to 100 |
| `everyClass_isCoupledToFiveSetsOfItsOwn` | every class of the catalog has 5 sets, no set belongs to two variants, variants 0 .. 4 |
| `theFirstClassOfTheFile_isTheBeret_withItsFirstVariantInSet100` | the order of the file: Beret variant 0 is set 100, wool first |
| `theHumans_comeAfterAllItems_theAnimalsAfterTheHumans` | the 25 sets of the humans come after all item sets, starting with `Human.gaunt`, and the 25 sets of the five start animals (chicken since E2.5) after them, starting with `Husky` (animal plan B1, 2026-12-21), so the earlier sets keep their IDs; things added later (forage, starting with `Grubs`) follow after the animals |
| `theSetNumbers_ofTheKindsThere_stayAsTheyAre` | bread 510, stone 630, `Human.gaunt` 690, chicken 735: a saved world keeps the set numbers of its objects, so new lines go to the end of composition.csv (2026-12-28) |
| `everyNameOfThePlan_isAcceptedBySwkindMaterialset` | `TableKindMaterialSet.isValidClassName` accepts every name of the plan, also `Human.<build>` with its dot (until 2026-11-25 the humans were left out without a word); a name with a quote and `null` are refused |

- **Not checked:** the writing itself (it needs the database, and tests do not write into it).
- **Needs:** no database.

### `MaterialImageRowsTest`

`src/test/java/org/socialworld/datasource/tablesSimulation/knowledge/MaterialImageRowsTest.java`

The rows of swknldg_materialimage (build plan M11 N6, 2026-12-15), the images of the materials of the beings: object_id, material, criterion, value, count. The start of a new world empties the table and writes it whole.

| Test | Checks |
|---|---|
| `theImagesOfABeing_giveOneRowPerCount_withTheEncountersUnderTheCriterionMaterial` | straw with weight 10 and one colour: first the row of the encounters (criterion material, value the index of straw, count 10), then the colour |
| `aRow_isWrittenWithADecimalPoint` | `(66, 2, 0, 412, 2.4)`; the columns |
| `noImages_giveNoRows` | empty images, no rows |

- **Needs:** no database.

### `AppearanceRowsTest`

`src/test/java/org/socialworld/datasource/tablesSimulation/states/AppearanceRowsTest.java`

The rows the start writes into `swstate_appearance` for a new world (appearance build plan B3.6, F3, 2026-12-14): `TableStateAppearance.Row(id, surface set, colour sets)` and `valuesOf(row)`. The k-th surface goes into `colour_set_id_k`; the columns behind the surfaces, a surface without colour (`NO_COLOUR_SET`) and an object without surface set (`NO_SURFACE_SET`) give NULL.

| Test | Checks |
|---|---|
| `aRow_givesTheColoursOfItsSurfaces_andNullBehindThemAndForNone` | an item with 6 surfaces: the value list with NULL in column 3 and 7 .. 15; `colourSetID` outside the surfaces gives none |
| `aRowWithoutSurface_givesNullForTheSurfaceSet_andTheColumnsMatchTheValues` | no colours, no surface: NULL; as many values as `START_COLUMNS` |
| `theRowCopiesItsColours` | changing the array afterwards does not change the row |

- **Needs:** no database.

### `ColourAssignmentTest`

`src/test/java/org/socialworld/datasource/createObjects/ColourAssignmentTest.java`

Which colour set every colour surface of a new instance gets (appearance build plan B3.5, F1, F4, 2026-12-14): `ColourAssignment.choose(class, isHuman, main material of the surface, surfaces, lines of swkind_colourset, objectID, surface set, partner)`. Per surface the most exact line: class/material.surface, class.surface, the same for the surface it follows (head, breast, back, tail, legs, arms → skin; beard → hair), then class/material.all, class.all. Variant `objectID % number of variants`. Natural or no line → the natural colour set with the ID of the surface set; without surface set none. The right piece of a pair takes the colours of the left one. The lines come from `PaletteSets.plan` of a small palette, as the button writes them.

| Test | Checks |
|---|---|
| `aClassWithAPalette_drawsItsVariantByTheObjectID_forAllSurfaces` | Shirt natural / white / navy for objectIDs 30000, 30001, 30002; the same set on all six surfaces |
| `withoutALine_theNaturalColourSetHasTheIdOfTheSurfaceSet_andWithoutASurfaceThereIsNone` | a knife without line: its surface set 412; without surface set: NO_SET, none |
| `theMostExactLineWins_classMaterialBeforeClass_surfaceBeforeAll` | Hat, Hat/straw (natural), Hat.lowerside, Hat/felt.upperside |
| `aHuman_getsOnePhenotype_andTheOtherSurfacesFollowSkinAndHair` | the k-th alternative of skin, hair and eye; head … arms like the skin, beard like the hair |
| `theRightPieceOfAPair_takesTheColoursOfTheLeftOne` | the right glove gets the choice of the left one |

- **Needs:** no database.

### `ColourSetsTest`

`src/test/java/org/socialworld/datasource/createObjects/ColourSetsTest.java`

The plan of the colour sets that the button "Farbpaletten aus Katalog" writes (appearance build plan B3.3, F1, F2, F7, 2026-12-14). `PaletteSets.plan(PaletteCatalog)`: every alternative that is not `natural` becomes a colour set from ID 2000 on; every alternative a row of swkind_colourset (class key without surface, surface or `all`, variant, set ID or null for natural). `NaturalColourSets.plan(surface rows, natural colour)`: for every surface set (100 .. 1999) the colour set of the natural colours of its materials by share, with the same ID (F1).

| Test | Checks |
|---|---|
| `thePaletteOfTheProject_givesSetsFrom2000_andOneKindRowPerAlternative` | the real palette.csv: one kind row per alternative, sets from 2000, fits below 4000, 18 rows for Human, none natural |
| `natural_hasNoSet_andTheSurfaceComesFromTheKey` | Hat natural / black, Hat/straw natural, Boot.lowerside gray 70 + black 30: rows, set IDs 2000 and 2001, the rows of the set |
| `theNaturalColourSet_hasTheIdOfItsSurfaceSet_andTheColoursOfItsMaterialsByShare` | the example of the concept: leather 90, wood 5, iron 5 → 1003: sienna 90, tan 5, dimgray 5 (appearance.csv) |
| `materialsOfTheSameNaturalColour_areAddedUp` | iron 60 + steel 10 (both dimgray) + wood 30 → dimgray 70, tan 30 |
| `aSetOutsideTheRange_orAMaterialWithoutNaturalColour_isLeftOutAndNamed` | 44 and 2000 outside, a material without natural colour: the set is left out and named, the others stay |

- **Needs:** the catalog files in the resources; no database.

### `ColourSetTablesTest`

`src/test/java/org/socialworld/datasource/tablesSimulation/propertySets/ColourSetTablesTest.java`

The tables of the colour sets (appearance build plan B3.3, 2026-12-14): `TableKindColourSet` (swkind_colourset with a `Row`, `write`, `getColourSetIDs`, `count`) and `TableColourSet`, which since B3.3 holds sets up to 3999 (F2), gives nothing for an empty place and can delete a range of set IDs.

| Test | Checks |
|---|---|
| `aRowOfSwkindColourset_withNullForNatural` | value lists; natural as NULL; class keys and surfaces that may go into the SQL |
| `reading_givesAsManyRowsAsCounted_andNoLineForAnUnknownKey` | reading the table; an unknown key gives no variants |
| `theRowsOfARangeOfMaterialSets_areReadFresh_inTheOrderOfSetAndLfdNr` | `TableMaterialSet.readRows(1000, 1999)` (B3.4: the button reads the surface sets fresh): only IDs of the range, ordered by set and lfd_nr |
| `theColourSets_holdIDsUpTo3999_andAnEmptyPlaceGivesNothing` | -1, 4000 and the empty 3999 give nothing; the old set 1 is there |

- **Needs:** the database for the reading tests (they skip without); they only read.

### `PaletteCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/PaletteCatalogTest.java`

The colour palettes (appearance and features concept A5a, A5b; build plan B3.2, 2026-12-14): `palette.csv`, read by `PaletteCatalog.fromFile()` (only DCT and tests). A line `<key>;<alternative>|…`; an alternative is a colour set `<colour>:<share>,…` (sum 100) or `natural`. Keys: `<class>`, `<class>/<material>`, each optionally `.<surface>`; the surfaces are the endings of the `PropertyName` `stateAppearance_colour…` in lower case. `Human` has no `natural` and no line by material; its lines have the same number of alternatives (phenotypes).

| Test | Checks |
|---|---|
| `theFileOfTheProject_hasNoProblems_andItsPhenotypesFit` | the real file: no problems; Human.skin, .hair, .eye of the same length, without natural; Hat/straw only natural |
| `beerAndWine_haveTheirOwnColours_notTheNaturalOneOfWater` | the real file: `Beer` and `Wine` have 3 alternatives each, none natural; the first are goldenrod and maroon (2026-12-16) |
| `anAlternative_isAColourSetWithShares_orNatural` | Cloak: natural, darkgreen 100, gray 70 + black 30 |
| `keys_byClassMaterialAndSurface` | Hat, Hat/straw, Boot.lowerside, Hat/felt.upperside; the class of a key |
| `theSurfaces_areTheEndingsOfThePropertyNames` | frontside, skin, eye; not the surface set; 20 surfaces |
| `mistakes_areNamed_andTheOtherLinesAreRead` | unknown class, material, surface, colour; shares not 100; a colour twice; no share; Human by material; Human natural; a key twice; the good lines stay |
| `thePhenotypesOfALivingBeing_needLinesOfTheSameLength` | Human.hair shorter than Human.skin is named |

- **Needs:** the file in the resources; no database.

### `CatalogFileReadersTest`

`src/test/java/org/socialworld/datasource/createObjects/CatalogFileReadersTest.java`

Principle 2 of the catalogs in the DB (build plan C6, 2026-12-09): the simulation reads no catalog file. A search in `src/main/java` (the working directory of the tests is the project root).

| Test | Checks |
|---|---|
| `fromFileOfACatalog_isCalledOnlyByTheDctAndTheCatalogs` | a call `<Catalog>.fromFile(` of one of the catalogs (since B3.2 also `PaletteCatalog`, since M11 N3 `InterpretationCatalog`, `EventSensesCatalog`, `MaterialKnowledgeCatalog` and the line reader `CatalogLines`) stands only in `tools.dct` or in a catalog (StartEquipmentCatalog reads composition.csv along); the DCT has at least one; `fromFile` of the MCT (maps) is another method and not searched |
| `theCatalogFiles_areNamedOnlyByTheDctAndTheCatalogs` | the resource path `tools/dct/<name>.csv"` of appearance, mass, characters, equipment, composition, surface, palette, interpretation, event_senses, material_knowledge stands only in `tools.dct` or a catalog; mentions in messages (CatalogCheck) are no path |

- **Not checked:** a reading through another route (a hand-built path, reflection).
- **Needs:** the sources in `src/main/java`; no database.

### `FoodSmellCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/FoodSmellCatalogTest.java`

Concept food for the animals T-6b (2026-12-28): `FoodSmellCatalog` reads food_smell.csv (`<food kind>;<reach in mm>`). The simulation reads swcat_food_smell (`Kataloge in DB`), with the index of `FoodKind`.

| Test | Checks |
|---|---|
| `theFileOfTheProject_hasAReachForEveryKind_carrionTheFarthest` | no problems, a line for every `FoodKind`: carrion 250000, all others 30000 |
| `aLineWithAMistake_isLeftOut_andNamed_theOthersAreRead` | unknown kind, reach 0, reach above 250000, no number, a kind twice, a missing field |
| `theRowsOfTheTable_readBack_giveTheSameReaches` | file → rows → catalog |
| `theSmellEvent_isTheNearestThatCoversTheReach` | `EventType.smellEventFor`: up to 30000 the event of 30 m, up to 250000 that of 250 m, else nothing |

- **Needs:** no database.

### `CatalogCheckTest`

`src/test/java/org/socialworld/datasource/createObjects/CatalogCheckTest.java`

The check before the DCT button "Kataloge in DB" writes the four `swcat_` tables (catalogs in the DB, K5, build plan C4, 2026-12-09): all or nothing. `CatalogCheck.problems` collects the problems of appearance.csv, mass.csv, characters.csv, equipment.csv and composition.csv, each with its file, and checks jointly that every body build of characters.csv has `Human.<build>` in mass.csv and in composition.csv.

| Test | Checks |
|---|---|
| `theFilesOfTheProject_mayBeWritten` | the five files of the project give no problem |
| `aBodyBuildWithoutItsHumanLine_inMassOrComposition_isNamed` | mass without Human.gaunt and an empty composition: gaunt named for both, average for composition only |
| `theFilesOfTheProject_withTheCatalogsOfTheInterpretation_mayBeWritten` | the eight files of the project give no problem (the check with interpretation.csv, event_senses.csv, material_knowledge.csv, M11 N3) |
| `aCharacterOfTheMaterialKnowledge_thatIsNotInCharacters_isNamed` | material_knowledge.csv with character 999: "material_knowledge.csv: no character 999 in characters.csv", nothing else |
| `theFilesOfTheProject_withDietAndPredation_mayBeWritten` | all ten catalogs of the project give no problem (E2.2, 2026-12-22) |
| `theFilesOfTheProject_withFoodGrowth_mayBeWritten_andItsProblemsAreNamed` | the eleven catalogs of the project up to food growth give no problem (E3.3b, 2026-12-23); food growth with `Boot;1;10`: exactly "food_growth.csv: line 1 (Boot;1;10): Boot is not eatable" |
| `theFilesOfTheProject_withFoodSmell_mayBeWritten_andAKindWithoutReachIsNamed` | all twelve catalogs give no problem (T-6b, 2026-12-28); without the line bread: exactly "food_smell.csv: no line bread" |
| `aHunterThatDoesNotEatItsPrey_isNamed` | predation with `Ostrich;Chicken` and `Mammal;Chicken`: exactly the two problems, each with "predation.csv: " |
| `theProblemsOfAFile_areNamedWithTheFile` | an empty appearance: every problem starts with "appearance.csv: " |

- **Not checked:** the button itself (Swing, writes the DB); that is the run after C4.
- **Needs:** the catalog files in the resources; no database.

### `InterpretationCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/InterpretationCatalogTest.java`

The tuned numbers of the interpretation of materials (concept appearance and features 7b.4, 7b.7, build plan M11 N3, F1, 2026-12-15): interpretation.csv, swcat_interpretation. Every name of `NAMES` once, the value with a decimal point.

| Test | Checks |
|---|---|
| `theFileOfTheProject_hasTheStartValuesOfF1_andTheTradeEncounters` | no problems; experienceDamping 2, threshold 0.25, neighbourWeight 0.5, colourDistance 60, imageCap 20; tradeEncounters 10 (N6: the materials of the line of a character count 10 encounters at the start) |
| `aComma_anUnknownName_aValueOutOfRange_andAMissingName_areNamed` | `0,25`, an unknown name, neighbourWeight 1.5, imageCap 2.5 are named by line, the four missing names after them; a missing value is NaN |
| `fileRowsCatalog_givesTheSameValues` | file → rows → catalog: no problems, the same value per name |

- **Needs:** the file in the resources; no database.

### `EventSensesCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/EventSensesCatalogTest.java`

The senses with which an event is perceived (concept appearance and features 7b.5, build plan M11 N3, 2026-12-15): event_senses.csv, swcat_eventsenses (event type as its index, 1 or 0 per sense).

| Test | Checks |
|---|---|
| `theFileOfTheProject_givesTheSensesOfTheConcept` | no problems; percipientExistsDistance5000 sight; percipientExistsDistance100 sight, hearing, smell; the two percipientSmellDistance events smell; examine by touch touch; answer whisper hearing; eat sight, smell |
| `anEventWithoutALine_hasNoSense` | examine by taste and sleep: no sense |
| `theSensesOfAnEvent_giveTheFeaturesItShows` | `senses` and `features` (M11 N4): percipientExistsDistance5000 sight with colour, gloss, brightness; percipientExistsDistance100 with sound and smell, without hardness; examine by touch the four features of touch; examine by taste none |
| `anUnknownEvent_anUnknownSense_andTwice_areNamed` | unknown event type, sense taste, a sense twice, an event twice are named by line; the first line of an event stays |
| `fileRowsCatalog_givesTheSameSenses` | file → rows → catalog: no problems, the same event types and senses |

- **Needs:** the file in the resources; no database.

### `MaterialKnowledgeCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/MaterialKnowledgeCatalogTest.java`

The materials a character knows at the start (concept appearance and features 7b.6, build plan M11 N3, 2026-12-15): material_knowledge.csv, swcat_materialknowledge (character 0 = everyone, material as its index).

| Test | Checks |
|---|---|
| `theFileOfTheProject_hasEveryone_andTheVillageSmith` | no problems; everyone water, soil, stone, wood, plant, skin, hair; character 31 iron, steel, bronze, coal; the numbers without 0 |
| `aCharacterWithoutALine_knowsNothingBeyondEveryone` | character 3 (farmhand): empty |
| `anUnknownMaterial_twice_andABadKey_areNamed` | marble, wood twice, key x, key 0, a number twice are named by line; the first good line stays |
| `fileRowsCatalog_givesTheSameMaterials` | file → rows → catalog: no problems, the same everyone, numbers and materials |

- **Needs:** the file in the resources; no database.

### `CatalogRowsTest`

`src/test/java/org/socialworld/datasource/createObjects/CatalogRowsTest.java`

The image of the catalogs in the DB (catalogs in the DB, K3, K7, build plan C3, 2026-12-09). Every catalog reads its file with `fromFile()` (only DCT and tests); `AppearanceCatalog`, `MassCatalog`, `BodyBuildCatalog` and `StartEquipmentCatalog` build `getInstance()` from their `swcat_` table through `fromRows`, and give their rows with `toRows`. `CompositionCatalog` and `SurfaceCatalog` have no image and no `getInstance()` any more. Equipment rows carry part and side as numbers of `StartEquipmentCatalog.Part` (clothes 1, item 2, content 3) and `Side` (none 0, left 1, right 2).

| Test | Checks |
|---|---|
| `appearance_fileRowsCatalog_givesTheSameCatalog` | every material: colour and the seven features unchanged after the round trip |
| `mass_fileRowsCatalog_givesTheSameCatalog` | every key: grams and spread unchanged |
| `bodyBuild_fileRowsCatalog_givesTheSameCatalog` | the 100 characters keep their build |
| `startEquipment_fileRowsCatalog_givesTheSameCatalog_withSimpleNamesInTheRows` | no row holds a full class name; clothes (class, side, material), items and contents of every character unchanged; no check against composition.csv when reading rows |
| `theNumbersOfPartAndSide_areFixed` | the fixed numbers; an unknown number gives null |
| `emptyRows_andRowsThatCannotBeRead_areNamed` | an empty table is named "… is empty"; unknown material, mass out of range, unknown build, unknown class, part, side, material are left out and named |

- **Needs:** the catalog files in the resources; no database.

### `TableCatTest`

`src/test/java/org/socialworld/datasource/tablesSimulation/catalogs/TableCatTest.java`

The tables of the catalogs (catalogs in the DB, K2, build plan C2, 2026-12-09): `TableCatAppearance`, `TableCatMass`, `TableCatBodyBuild`, `TableCatStartEquipment` for `swcat_appearance`, `swcat_mass`, `swcat_bodybuild`, `swcat_startequipment`, since E2.2 (2026-12-22) also `TableCatPredation` for `swcat_predation`, since E3.3b (2026-12-23) `TableCatFoodGrowth` for `swcat_food_growth`. Each has a `Row`, `write` (in blocks through `insertRows`), `readAll`, `count`; only the DCT writes them.

| Test | Checks |
|---|---|
| `theValueListOfARow_hasTheColumnsInTheirOrder_andEscapesText` | the value list of a row of every table; a quote in a name is doubled (`SqlRows.literal`) |
| `theColumns_areThoseOfTheTables` | the column lists match the SQL of the build plan (E5) |
| `reading_givesAsManyRowsAsTheTableCounts` | `readAll` gives `count()` rows for every table; only reads |

- **Needs:** the database for the reading test (skips without).

### `SurfaceAssignmentTest`

`src/test/java/org/socialworld/datasource/createObjects/SurfaceAssignmentTest.java`

Which surface set a new instance gets (appearance and features concept A7a, A7c, build plan B2.5, 2026-12-09), `SurfaceAssignment.choose`: a human by the key `Human`, an item first by `<class>/<main material of its composition>`, then by its class; variant objectID % number of variants; the right piece of a pair takes the set of the left one (`CompositionAssignment.setID` with partner); without a line the material set of the composition (A7a), without a composition none. The source (catalog, composition, none) is given with the set.

| Test | Checks |
|---|---|
| `aHuman_takesTheKeyHuman_whateverItsComposition` | object 7 gets variant 2 of `Human` |
| `anItem_takesClassAndMaterialBeforeTheClass` | a straw hat takes `Hat/straw`, a felt hat (no `Hat/felt`) takes `Hat` |
| `withoutALine_theSurfaceIsTheComposition_andWithoutACompositionThereIsNone` | an apron without line gets its composition set 180 (source composition); without composition no set (source none) |
| `theRightPieceOfAPair_takesTheSurfaceOfTheLeftOne` | the right boot takes the set of the left one; a partner set that is no variant of the key does not count |

- **Needs:** no database.

### `SurfaceSetsTest`

`src/test/java/org/socialworld/datasource/createObjects/SurfaceSetsTest.java`

The plan of the surface sets (appearance and features concept A7, build plan B2.3, 2026-12-09): `SurfaceSets.plan` makes five variants per key of surface.csv with `CompositionVariants`, as material sets from ID 1000 on (`CompositionSets.MAX_SET_ID`), and the coupling key + variant -> set for swkind_surfaceset (`TableKindSurfaceSet`). `TableMaterialSet` holds sets up to 1999 (E3).

| Test | Checks |
|---|---|
| `theSetsOfTheSurfaces_followTheSetsOfTheComposition_andFitIntoTheTable` | the first surface set is 1000, the last fits below 2000, the plan of the composition ends below 1000 |
| `everyKey_getsFiveVariants_withAValidKey_andEverySetAddsUpTo100` | five variants per key of surface.csv, every key valid for the table, every set adds up to 100 |
| `theKeys_areNumberedInTheOrderOfTheFile_andTheIDsAreUnique` | Human 1000 .. 1004, Hat/straw 1005 .. 1009, no ID twice |
| `onlyLettersDigitsUnderscoreAndSlash_goIntoTheTable` | `Hat/straw` and `Human` are valid, a quote or null not |

- **Needs:** no database.

### `BodyBuildCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/BodyBuildCatalogTest.java`

The body build of the characters for the running simulation (body build concept B3, 2026-11-25). `BodyBuildCatalog` reads only the number and the column `build` (field 19) of characters.csv, because the simulation does not use the `AttributeCharacterCatalog` of the DCT.

| Test | Checks |
|---|---|
| `theCatalog_isReadWithoutProblems_andHasAll100Characters` | no problems, 100 characters |
| `everyCharacter_hasTheBuildThatTheDctReads` | for all 100 the same build as `AttributeCharacterCatalog` |
| `withoutTheColumn_orForAnUnknownNumber_theDefault_andAnUnknownBuildIsNamed` | a line with `stout` gives stout; without the column, for a left-out line and for an unknown number `average`; an unknown build and a line without number are 2 problems |

- **Needs:** no database.

### `CompositionAssignmentTest`

`src/test/java/org/socialworld/datasource/createObjects/CompositionAssignmentTest.java`

Which material set a new instance gets when `swstate_composition` was empty at the start of the simulation (body build concept B3, 2026-11-25). The simulation takes the template from swkind_materialset: an item by its class, a human by `Human.<build>` of its character, the variant objectID % number of variants. It sets the state through `HiddenSimulationObject.setSomething` and saves the row per instance.

| Test | Checks |
|---|---|
| `anItem_takesItsClass_aHuman_theTemplateOfItsBuild` | Beret stays Beret, a sturdy human is `Human.sturdy`; the simple name of a full class name |
| `theVariant_isObjectIDModuloTheNumberOfVariants` | 30000 → first set, 30017 → third, 4 → fifth; with two alternatives 3 → second |
| `withAMaterial_onlyTheVariantsOfThatMainMaterialCount` | of five hats felt, straw, felt, straw, felt: straw for 30017 is the second straw, felt for 4 the second felt, gold none, without material as before |
| `thePieceOfAPair_takesTheSetOfItsPartner_ifTheTemplateHasIt` | the right sock with its own variant 217 takes the left sock's 216; a set of another template and `NO_SET` change nothing (2026-11-25: before, consecutive IDs gave a woollen left and a linen right sock) |
| `withoutTemplate_thereIsNoSet` | an empty or missing list gives `NO_SET` |
| `theStateComposition_hasThePrivateSetter_thatTheSimulationCalls` | `StateComposition` has exactly one method of the name `METHODNAME_SET_MATERIAL_SET`, private, with a `MaterialSet` (`setSomething` would say nothing if it were missing) |
| `theSetter_leavesTheSharedObjectNothingAlone` | the setter does not change the object nothing that all objects without a composition share |

- **Not checked:** the start switch in `Simulation`, the pairs and the writing into `swstate_composition` in `StartCreation` (they need the database, and tests do not write into it).
- **Needs:** no database.

### `StartEquipmentCatalogTest`

`src/test/java/org/socialworld/datasource/createObjects/StartEquipmentCatalogTest.java`

The start equipment of the 100 characters (inventory concept V3, 2026-11-23) is read from `src/main/resources/org/socialworld/tools/dct/equipment.csv`: kit lines (`kit;<name>;<clothes>`) and one line per character (`<no>;<kit>;<more clothes>;<items>;<flags>`). Shoes, socks and gloves stand for a pair; `Container(Liquid)` gives the container and its content apart; the flag `barefoot` leaves out shoes and socks; the more clothes come before the kit. Since 2026-11-25 (item class or composition, step 2) a piece of clothing may name its material in brackets, `Hat[straw]`; composition.csv must have an alternative with that main material.

| Test | Checks |
|---|---|
| `theFile_hasAll100Characters_andNoProblems` | every character 1..100 has an entry, no unknown kit or class |
| `theFarmer_getsKitK1AsPieces_shoesAndSocksAsPairs` | character 1: his clogs left and right first, then `Shirt[linen]`, trousers, shoe left and right, sock left and right, `Hat[straw]`; pitchfork and bread |
| `aPiece_namesItsMaterial_inBrackets_andItIsChecked` | the smith's gloves are `Glove[leather]` on both sides; a piece without brackets has `Material.nothing`; `Hat[gold]` (no such alternative) and `Hat[unobtainium]` (no such material) are problems and left out, `Hat[felt]` and `Cap` stay |
| `moreClothes_comeFirst` | character 48: `Cloak[fur]` before the `Cloak[wool]` of the kit |
| `barefoot_leavesOutShoesAndSocks` | character 33 has no shoes and socks, but `Dress[linen]`, apron and headscarf |
| `aContainerWithContent_isTheContainer_andTheContentApart` | the barmaid's jug and its beer; the shepherd's waterskin with water |
| `classNames_areFoundInTheirPackages_unknownOnesAreProblems` | Helmet and Stone are found in their packages; an unknown class and an unknown kit are listed as problems |
| `totals_asCountedInTheConcept` | 731 pieces of clothing (before replacing; 697 until the 34 new pieces of 2026-11-25), 241 items with the contents (231 until 2 signet rings and 2 quivers came; 235 until the kinds of berries of 2026-12-19, 238 until berries for the more frequent characters 22, 30 and 37 on 2026-12-21) |

- **Needs:** the file on the class path (it is in `src/main/resources`), no database.

### `StartEquipmentDistributionTest`

`src/test/java/org/socialworld/datasource/createObjects/StartEquipmentDistributionTest.java`

Distributes the whole start equipment as `Simulation.equip` does it (`StartEquipment.chooseWornPlace` for the clothes, `choosePlace` with the first food into the mouth for the items, a bread into an empty mouth). As in the simulation the worn place is chosen with a prototype without state and the side of the catalog; the piece put there has a state with that side (protection concept S3, `ItemSides.withSide`).

| Test | Checks |
|---|---|
| `all100_areEquipped_nothingFallsToTheFeet_liquidsAreInTheirContainers` | every piece gets a place or a container (908 + 7 on 2026-11-23, V5: `StartEquipment.decide`), every one of the 10 liquids is in its container, nothing is put down at the feet, exactly 24 kit pieces are left out (the fur cloak, the hood and the helmet take their place; since 2026-11-25 also clogs for 5 shoe pairs, coif 4, doublet 4, wreath 2, crown 1; a quiver may go on the back), every human wears something on the upper body; prints the counts and the breads (69) |

- **Not checked:** the creating of the objects and the carrying in the running simulation (they need the database).

## DCT: Data Creation Tool
- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).


### `AttributeArrayGeneratorTest`

`src/test/java/org/socialworld/tools/dct/AttributeArrayGeneratorTest.java`

| Group | Checks |
|---|---|
| Text die | keeps only letters, folds ä/ö/ü/ß, reads every third letter as a share of the alphabet; with several passes it reads the other letters |
| Levels | bands in 0..9999 (`o`: 3800, 5000, 6200 for shares 0, 0.5, 1; `+++` ends at 9999), found by their code, inside the range of attribute values |
| Catalog | `characters.csv` holds 100 characters in order; a wrong number of levels is rejected; every character has a need of sleep (6 to 10 h) and food (1 to 5 meals), farmer 8 h and 3, ascetic 6 h and 1, wrestler 5 meals; without the two columns the default need (8 h, 3) applies; 7.3 h, 10.5 h, 0 and 6 meals are rejected |
| Ideal | all 100 characters have the ideal columns (maid tiredness 3000 / 8500, miller hunger 2500 / 4000, stable boy tiredness 2500 / 8000 and hunger after a meal 5000), a line without them gets the farmer's 20/70 and 40/60; 18 fields are read, 16 rejected; lower end not below the upper one or above 99 is rejected; only hunger and tiredness have an ideal, asking for mood is refused |
| Body build | every character has a build and every build is used (village smith sturdy, ascetic gaunt, innkeeper stout); a line without the column gets `average`; an unknown build and 20 fields are rejected |
| Generator | 199 arrays, every `gauss_index` once, every value in its band, same text same values, too short a text and impossible `aa_id`s rejected, the counted letters are used up exactly |
| Fine scale | more than half of the values are no multiples of 100 |
| Adjusting by hand | `withValues` keeps character, index and id; `withDisplayValues` keeps unmoved values, moved ones become slider × 100, limited to 0..9999 |
| Tuple | is read back by `AttributeArray` |
| Writer (in memory) | keeps the order of the foreign key, all 1,791 values and 199 gauss indices arrive, existing records are replaced, others stay |
| In-memory store | refuses a gauss index without attributes and deleting attributes still referred to |

### `AttributeMatrixGeneratorTest`

`src/test/java/org/socialworld/tools/dct/AttributeMatrixGeneratorTest.java`

Generated matrices, partly calculated with the real `FunctionByMatrix`. Nothing is written to the database.

| Group | Checks |
|---|---|
| Slots | all 199 places filled, every character has one, common characters more; every `gauss_index` once, own `func_id`s |
| Text | too short is rejected; the same text gives the same matrices; variants of a character differ |
| Targets | lie in the bands of the character |
| At rest | the real matrix keeps a person within 2 of the targets for 60 steps |
| Strain | hunger and tiredness press power and mood down |
| Signature | hunger lifts the mood of the ascetic; wrong lines in the signatures file are rejected |
| Anchor | exactly one constant cell per column, never on the diagonal |
| Hunger, tiredness | rise linearly (diagonal 1.0): 240 and 180 per hour for the median person; in every real matrix hunger rises by 3 to 5 per step, the same at 1000 and at 8000; hunger rises from 0 in the real matrix. Until 2026-11-17 the rise was exponential with reference points (8 h > 5000, 12 h ≥ 9000) |
| Writer (recording store) | order of the foreign keys: delete mapping, gauss rows, cells, matrices; insert matrices, cells, gauss rows, mapping; rows and columns from 1 |
| Mapping | all 199 × 199 combinations once; always a matrix of the character of the array; all variants are reached; both signs of the drawn index give the same variant |

### `TextFileTest`

`src/test/java/org/socialworld/tools/dct/TextFileTest.java`

- **Checks:** a file in UTF-8 is read with its umlauts; a file that is no valid UTF-8 is read as ISO-8859-1.
- **Writes:** only into a temporary JUnit directory (`@TempDir`).

### `CreationToolEventInfluenceDescriptionTest`

`src/test/java/org/socialworld/tools/dct/CreationToolEventInfluenceDescriptionTest.java`

- **Checks:** `withDecimalPoint` turns `1,5` into `1.5`, leaves `1.5` and `-20` as they are, and removes surrounding spaces.

### `EventInfluenceCatalogTest`

`src/test/java/org/socialworld/tools/dct/EventInfluenceCatalogTest.java`

The two sources of the generated event influence rules: `event_situations.csv` (situation, event type, factor) and `event_influences.csv` (character, situation, sentence, attribute, four steps).

| Test | Checks |
|---|---|
| `situations_fromTheResource_coverTheRelevantEventTypesOnce` | 91 event types; e.g. `selfSleep` is situation 1, `candidatesWeaponClub` situation 20 with factor 1.5, `percipientMoveWalk` factor 0; `targetEat` has no situation |
| `situations_rejectAnUnknownEventTypeAndAnEventTypeTwice` | an unknown event type or one listed twice is refused |
| `catalog_fromTheResource_hasTheCharacters1To100WithAll25Situations` | the file has the characters 1 to 100, each with lines in all 25 situations |
| `catalog_lineWithoutAttribute_onlyRecordsTheSentence` | farmer, situation 9: one line with a sentence and no attribute |
| `catalog_readsTheFourSteps` | attribute and the four steps of a line |
| `catalog_rejectsStepsWithBothSignsAndUnknownAttributes` | steps with both signs in one line and an unknown attribute are refused |

- **Assumes:** the resource files as they are in git; the counts change when situations or characters are added.

### `EventInfluenceGeneratorTest`

`src/test/java/org/socialworld/tools/dct/EventInfluenceGeneratorTest.java`

`EventInfluenceGenerator` and `EventInfluenceRuleBuilder` build the rules from the two files and `characters.csv`. The tiers of hunger and tiredness sit at the ideal of the character, those of the other attributes at the band of its level. The built rules are parsed and evaluated like in the simulation (`EventInfluenceDescription`). Writes into `InMemoryEventInfluenceStore`.

| Test | Checks |
|---|---|
| `roundSymmetric_roundsHalfAwayFromZero` | 7.5 → 8, −7.5 → −8, 0.4 → 0, −0.5 → −1 |
| `farmerPunched_eachTierOfTheBandHasItsStep` | farmer, punched: mood 1500 / 3000 / 6000 / 8500 lose 10 / 100 / 200 / 200 (band 2000..8000, middle 5000) |
| `farmerPunched_onlyOneTierApplies_inBothDirections` | falling mood 2050 → 1950 (no second step below the band), rising courage 6195 → 6205 (no second step above the band) |
| `factorOfTheEventType_isAppliedAndRounded` | farmer hit by the club (factor 1.5): mood −45 / −450 / −750 / −750, by a stab: −30 / −300 / −500 / −500 |
| `generate_writesOneRulePerEventTypeAndInfluenceType_oneCharacterEach` | 193 × 100 rules; 100 characters for the 100 influence types, nothing repeated (`isRepeated()` false); influence types 1 (farmer's wife), 10 (baker), 21 (woodcutter), 30 (village smith), 49 (mercenary), 50 (knight), 68 (wrestler), 74 (wounded veteran), 87 (giant) and 99 (child prodigy) differ from the farmer's rule |
| `eventTypeWithoutSituation_andSituationWithoutEffect_getANeutralRuleThatChangesNothing` | `targetEat` (no situation) and `selfExamineByLook` (no effect for the farmer) get an empty rule; evaluated, it gives the attribute array back unchanged |
| `maidSleeps_theTiersOfTirednessSitAtHerIdeal_notAtTheBandOfHerLevel` | maid sleeping (ideal 30/85, band of `+` 5800..7500): tiredness 2500 / 5000 / 7000 / 9000 lose 7 / 51 / 77 / 94; 5000 lies below her band but in the lower half of her ideal |
| `millerEats_theTiersOfHungerSitAtHisIdeal` | miller eating (ideal 25/40, 4 meals): hunger 2000 / 3000 / 3500 / 4100 lose 2 / 12 / 17 / 20; 4100 lies inside his band but above his ideal |
| `needOfSleep_scalesTheSleepSteps` | tiredness while sleeping × 8 / sleepHours: farmer (8 h) −9 / −60 / −85 / −102 unchanged, shopkeeper (7.5 h) −10 / −64 / −91 / −109 |
| `needOfFood_scalesHungerAndTirednessWhileEating` | × 3 / mealsPerDay on hunger and tiredness while eating: shepherd (2 meals) hunger −3 / −24 / −35 / −41, tiredness +5 / +3 / +2; farmhand (4 meals, 8.5 h) hunger −12 / −17 / −20, sleep −64 / −96 / −112 |
| `needFactor_isOneOutsideSleepingAndEating` | ascetic (6 h, 1 meal): 8 / 6 for sleep, 3 for hunger while eating, 1 for mood while eating and for walking |

- **Assumes:** the resource files as they are in git (values of the farmer, maid and miller).
- **Needs:** no database.

### `State2ActionGeneratorTest`

`src/test/java/org/socialworld/tools/dct/State2ActionGeneratorTest.java`

`State2ActionGenerator` writes one rule per state-to-action type from `characters.csv` (DCT button "S2A DB" → `swpool_s2a`, `state2action_konzept.md` section 7). Type t gets character t + 1. The chain: sleep, search for food (only animals, since 2026-12-28), eat, then up to three own rules from the most pronounced levels (hunger and tiredness left out); a character without one gets the former curiosity rule. Writes into `InMemoryState2ActionStore`.

| Test | Checks |
|---|---|
| `generate_writesOneRulePerType_andClearsTheStoreFirst` | 100 rules with 574 entries, 1 fallback, each with its own type; an old entry is gone |
| `typeT_getsCharacterTPlusOne` | type 0 farmer, 77 character 78, 98 night watchman |
| `sleepAndEat_comeFirst_atTheIdealOfTheCharacter` | farmer `tiredness >= 7000`, `hunger >= 6000` (as before); alchemist `tiredness >= 9000`; starving refugee `hunger >= 9500`; modes sleep 111, eat 113 (since 2026-12-16) |
| `searchForFood_comesBeforeEating_atTheSameHunger_inASearchDirection` | second entry: `hunger >= 6000 & 1 own.searchesFood == 1 & 1 own.chance < 50`, walk, priority 35, 10 s, `<SearchDir>5</SearchDir>`; refugee from 9500 |
| `sleepLasts_theSleepHoursOfTheCharacter_eatingStays18Minutes` | farmer 8 h, mad prophet 6 h, paralysed old man 10 h; eating 1080000 for all |
| `farmer_powerHigh_runs_inADrawnDirection` | power `+` → `power >= 6650`, run (move 12, 5 s), direction `<RandomDir>5</RandomDir>` (since 2026-12-28; before `(5.00,0.00,0)`) |
| `maid_fourPronouncedLevels_theFirstThreeInTheOrderOfTheAttributes` | courage `-` → sneak, morals `+` → sayNormal (no direction), materialism `-` → sayWhisper; spirituality `+` is the fourth and left out |
| `nightWatchman_hungerAndTirednessGiveNoOwnRule` | sleep at 9500; mood `-` → sayScream, curiosity `-` → sneak; tiredness `+++` and hunger `+` give no own rule |
| `theMostPronouncedLevel_comesFirst` | alchemist: curiosity `++` before courage `+` and materialism `+` |
| `ropemaker_withoutAPronouncedLevel_getsTheFormerCuriosityRule` | ropemaker (only `o` and `~`): the curiosity rule with `<RandomDir>5</RandomDir>` |
| `middleOfTheBand_roundedUp` | 6650, 8200, 9500, 3350, 1800, 500 |
| `noRule_hasAFixedDirection_whoMovesDrawsIt` | all 100 characters: every direction is `<RandomDir>5</RandomDir>` or `<SearchDir>5</SearchDir>` |
| `everyRule_becomesOneChain_withoutEventParameters` | all 100: no `GetEvParm`, no escaping, no `null`, no `'`; read back as `State2ActionDescription`: 4 to 6 entries, 1 function |

- **Assumes:** `characters.csv` as it is in git (values of the named characters).
- **Needs:** no database.
- **Not checked:** that sneak, sayNormal and sayWhisper run through the pipeline; that needs a run.

### `EventReactionGeneratorTest`

`src/test/java/org/socialworld/tools/dct/EventReactionGeneratorTest.java`

`EventReactionGenerator` writes the reaction rules (DCT button "ERD DB" → `swpool_erd`, `erd_regeln_konzept.md` section 4). Type t < 112: style t / 16 (observer, toucher, fearful, turning away, echo, indifferent, brawler), variant t mod 16 = c + 4 e + 8 k (condition, fallback, length). Types 112..115: look, else hand as before. Since animal plan E2.4 (2026-12-22) the family creatureInSight has rules of its own (`sightEntries`): first the hunter (`sight.threat`, thresholds `THREAT_CONDITIONS[c]`), then the prey (`sight.preyValue` with hunger or courage, `PREY_CONDITIONS[c]`), then with e = 1 a look at the one seen; former types only look. Writes into `InMemoryEventReactionStore`.

| Test | Checks |
|---|---|
| `generate_writes1420Rules_88PairsStayWithoutReaction` | 13 event types × 116 pairs, 1420 rules with 5 × 160 + 8 × 204 + 2 × 116 entries (one food entry per type at the two events of existing, E3.4), 88 without a reaction (indifferent without fallback, except at the events of existing); `countRules` gives the same; the old row is replaced |
| `theTypeGivesStyleAndVariant` | 112 former types from, 116 types; 0 observer, 52 turning away, 111 brawler; 46 is c 2, e 1, k 1 |
| `observer0_looksShortlyInAGoodMood_otherwiseNothing` | `mood >= 5000` → look at the causer, 5 s |
| `observer5_looksInABadMood_touchesInAGoodOne` | `mood < 5000` look, else hand at the causer |
| `fearful46_sneaksLongWhenBrave_otherwiseWalksAwayLong` | `courage >= 5000` sneak 6 s, else walk 15 s, both away from the event (`ActionDir`) |
| `turningAway52_walksAway_otherwiseScreamsBack` | walk 5 s, else sayScream |
| `echo68_screamsBack_otherwisePunches` | sayScream, else punch (7 / 74) at the causer |
| `echo_answersInTheMannerOfTheFamily` | scream 102, say 101, whisper 103, looked at 101, touched 102 |
| `indifferent_withoutFallbackNothing_withFallbackALookUnderTheOppositeCondition` | 80: no rule; 85: `mood >= 5000` → look |
| `brawler_punchesShort_andTakesTheClubForOneBlowWhenLong` | 96 punch 2 s, 104 club (6 / 67) 1 s, not stretched |
| `formerTypes_lookElseHand_withTheLoudnessOnlyForTheScream` | 112 with `say_loudness > 50` / `> 30`, hand now with the causer as target; 115 looked at without loudness |
| `awayFromEvent_isTheTagActionDir_withTheTypeDirectionAsFallback` | `<ActionDir>-5;0;(0,0,0);(5.00,0.00,0)</ActionDir>` for type 0, the formula gives a valid `DirectionToReference` |
| `onlyMoves_haveADirection_andItIsAlwaysAwayFromTheEvent` | in all rules of all families but creatureInSight only move entries (fearful, turning away, also as fallback) have a direction, always `awayFromEvent` of their type |
| `direction_dependsOnTheType_withoutMinusZero` | the fallback direction: 0 `(5.00,0.00,0)`, 29 `(0.00,5.00,0)`, 87 `(0.00,-5.00,0)` |
| `everyRule_namesItsPair_andBecomesOneChain` | all rules of the first event type of each family read back as `EventReactionDescription`: event type and reaction type match, one function, no escaping, no `null`, no `'` |

| `creatureInSight_hasTheEightSightEvents_theSameRules_andFoodAtTheTwoEventsOfExisting` | 8 event types (exists 5000/1000, six moves), each with its name; the moves have the same entries, the two events of existing one more (food). The other sight tests read the rule of `percipientMoveWalk` (without food) |
| `food_seenWithin5m_walkThere_within1m_takeIt_afterTheHunter` | E3.4: toucher 16 at exists 5000: flee, walk towards the food (`foodValue >= 500 & hunger >= 3000`), chase; at exists 1000 the food entry is `equip`/`takeItem` with the causer as item, no direction, 1000 ms |
| `food_theVariantChoosesTheHunger_theIndifferentAndTheFormerTypesFetchFoodToo` | c2: hunger 7000, c3: foodValue 1500 at hunger 3000; indifferent 80 only takes food; former 112: walk to food, then look (hunger 5000); the long variant stretches the walk (15000), not the taking |
| `aHunterOrAPreyInSight_andFoodInReach_mayBeAnsweredAtOnce_everythingElseAfterAMoment` | for all 116 types at both events of existing: flee (80), warning call (75), walking away (70), chase (65) and taking (57) have minTime `<Now+N>0</Now+N>` and maxTime `<Now+N>3000</Now+N>`, every other sight entry 1000 and 10000; the actions of the styles for every family keep 1000 |
| `toucherAndBrawler_fleeFromAHunter_andChaseAPrey` | 16: run away at `1 sight.threat >= 2000`, run towards at `1 sight.preyValue >= 3000 & hunger >= 3000`; 98: courage < 5000 and hunger >= 7000 |
| `theOtherStyles_reactOnlyToAHunter_theIndifferentFreezes` | fearful run, turning away walk (away), echo sayScream, observer looks at hunter and prey (causer as target), indifferent 80 no rule |
| `theFallback_looksAtTheOneSeen_theLongVariantStretches_theFormerTypesOnlyLook` | 36: flee, else look under `SEEN_CONDITION`; 84 look; flee 2 s, long 6 s; 112 look |
| `inSight_movesFleeAway_andChaseTowards` | every move: chasing `towardsEvent`, every other `awayFromEvent`; `towardsEvent` starts with `5;` and is a valid `DirectionToReference` |

- **Needs:** no database.
- **Not checked:** the reactions in a run, ping-pong.

### `AttributeCharacterOverviewTest`

`src/test/java/org/socialworld/tools/dct/AttributeCharacterOverviewTest.java`

| Group | Checks |
|---|---|
| Content | every character gets its arrays, positive index first, and its matrices; matrices sorted by the smallest drawn distance; the variants of the generator from typical to unusual |
| Errors | fails without an array or a matrix for a character, for a matrix of two characters, for a mapping to an unknown Gauss index, for a matrix without cells and for an array of an unknown character |
| Real tables | `read_fitsTheRealTables` reads the database and is skipped without it or with an empty table; errors caused by the data let it fail |

### `AttributeMatrixCellTest`

`src/test/java/org/socialworld/tools/dct/AttributeMatrixCellTest.java`

| Group | Checks |
|---|---|
| Diagonal | shows the return rate; above one it shows the growth |
| Coupling | shows the points per step and the function; a `horizontalMax` outside the diagonal is a constant |
| Edge cases | a share of zero is empty; an unknown function is shown by its number |

### `AttributeMatrixTargetsTest`

`src/test/java/org/socialworld/tools/dct/AttributeMatrixTargetsTest.java`

| Group | Checks |
|---|---|
| Targets | the constant divided by the return rate; no target for hunger and tiredness; a coupling between attributes with targets counts, a coupling of rested hunger does not; finds the targets of the generator |
| Errors | fails without a return rate and for an unknown function |
| Real tables | `compute_staysInTheBandsForTheRealTables` reads the database and is skipped without it or with an empty table; errors caused by the data let it fail |

### `TablePoolAttributeDataReaderTest`

`src/test/java/org/socialworld/tools/dct/TablePoolAttributeDataReaderTest.java`

| Group | Checks |
|---|---|
| Arrays | all arrays with all values in range |
| Matrices | every matrix of the Gauss indices; the diagonal is `identical` for every attribute; the row is the source and the column the target |
| Mapping | all combinations and only known matrices |

- **Needs:** MariaDB with data, only read. Without a database or with an empty table all five tests are skipped, errors caused by the data let them fail.

### `AnimalHierarchyGeneratorTest`

`src/test/java/org/socialworld/tools/animals/AnimalHierarchyGeneratorTest.java`

Animal plan C5 (2026-12-21): `AnimalHierarchyGenerator` (DCT, button "Tier-Hierarchie erzeugen") writes the Java files of the animals from `animal_hierarchy.json`: `SognMammal`, `SognBird`, `SognFish`, `EnumMammal`, `EnumBird`, the mappings to the lower value and to the word, `AnimalLevelWords`. One line of the data per group, order or species; the numbers are computed.

| Test | Checks |
|---|---|
| `theData_haveNoProblems` | `AnimalHierarchy.check()` finds nothing in the real data (mammals, birds, fish) |
| `praefixAndHigherValue_matchGroupingPraefix` | praefix and higher value of each family, the planned ones too (G2: insects 544/26, invertebrates 576/27, mythical creatures 640/28), are those of `GroupingPraefix` and translate into each other both ways |
| `theFilesInTheTree_areGenerated` | the 624 files in `src/main/java` (Sogn, enum and two mappings of all 8 families, `AnimalLevelWords`, the 6 family classes and since G4 the 585 classes not marked `@ModifiedByDeveloper`) are exactly what the generator makes of the data; a change by hand or a forgotten generation fails, with the first different line |
| `theClassesWrittenByHand_areModifiedByDeveloper_theGeneratedOnesNot` | 2026-12-21: the 26 classes of the data written by hand (since H1 with `Humanoid`, since E2.2 with `Chicken`), `Mammal` and `Bird` carry `@ModifiedByDeveloper` (`SimulationObject.isModifiedByDeveloper` true), so the class generator leaves them alone; the generated ones (`Carp`, `Fish`), `Apple` and `null` give false |
| `everyClass_extendsTheClassAboveIt_andOnlySpeciesAreConcrete` | G4 (2026-12-21): every family class extends `Animal`; every other class (since H1 also `Human`, below `Humanoid`) extends the order with a class above it, else the group with a class, else its family; groups and orders are abstract, species concrete |
| `everyClassOfTheData_exists` | the 611 classes of the data (24 until G4, 601 until H1 added `Humanoid`, 602 until H4 added the nine peoples) and the 8 family classes exist and are simulation objects |
| `theNumbers_areComputed` | lower value of the chihuahua, "all dogs", "all primates", "all mammals"; the binary form |
| `theCheck_findsWrongData` | the check finds a level without the level above, a species without a class, a level twice, a level without class with neither word nor technical, a word in the wrong style, a field out of range |
| `theWholeHierarchy_isInTheData` | animal plan G1 (2026-12-21): `checkAll()` finds nothing; the 8 families in their order; 71 groups (70 until H1 made the humanoids a mammal group of their own), 229 orders, 542 species; no German letter in the json (the German names stay in the md) |
| `nothingIsPlanned_sinceG3` | G3 (2026-12-21): every family and every level of the data is in the code (numbers and words; the classes are still `plannedClass`) |
| `aPlannedPart_isLeftOut` | with test data: a planned family and a planned level are left out of what the generator sees, `getAll…` still gives them |
| `aPlannedClass_doesNotExistYet` | a planned class does not exist yet; since H4 (2026-12-22) none is planned any more (9 peoples until then) |
| `theNinePeoples_areGeneratedHumanoids` | H4 (2026-12-22, before `theHumanoids_waitForPhaseH`): the 9 peoples besides the human (species 1/1/2..10) are generated classes in `mammals.humanoid`, directly below `Humanoid`, not marked; no level has `classWith` any more |
| `theCheckOfAll_findsWrongData` | `checkAll()` finds a missing level above, a species without a class, a level in the code in a planned family, a class name twice, a planned level without lexemName, a name twice, a level without a word |

- **Note:** before the first generation a temporary probe compared all 145 values (constants, enum values with class names, mapping entries, level words) before and after: no difference. The probe is not kept.
- **Assumes:** the tests run in the project folder (Gradle), so `src/main/java` is found.
- **Note (G1):** the planned part came once from animal_hierarchy.md by a script outside the project; the md itself is not read by any test.

---

## Not Covered

- Loading from MariaDB (`datasource`): no tests except the reading tests named under the conditions, so that CI runs without a database. In particular the DCT writers against the real tables.
- The lookup of the mapping in `CreateAnimal` and setting the influence types, the state-to-action type and the reaction types there (A7, E4): one line each, they would need the whole creation of objects; only `influenceTypesOfCharacter`, `state2ActionTypeOfCharacter` and `EventReactionFamily.drawReactionTypes` are tested.
- State2Action: loading `swpool_s2a` in `State2ActionDescriptionPool` and the action that a rule gives in a run; only JSON, chain, generator and type are tested.
- Event reactions: loading `swpool_erd` in `EventReactionDescriptionPool` and the reaction in a run; the target events of look (X1) and of attacks without a weapon (X3) need a running simulation.
- Action2Performer: still on lines, only the arithmetic of the intensity is tested.
