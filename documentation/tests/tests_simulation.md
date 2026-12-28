# Tests: Simulation

Part of the [test overview](TESTS.md): the running simulation core: start, attributes, core, actions, objects.

**94 test classes, 483 tests.**

## Overview

| Area | Test class | Tests | Checks | Skipped when |
|---|---|--:|---|---|
| Start | `SocialWorldTest` | 1 | the main program exists as a singleton | – |
| Attributes | `AttributeArrayTest` | 5 | range 0..9999 and the display as 0..99 | – |
| Attributes | `MaterialTest` | 10 | the 51 materials (nothing 0, then sorted by groups, no gaps), their base values (density, value per kg, protection, also per `BlowKind`, ignition temperature), the portion of a material in a set, the bound of the table of sets | no database (the table test) |
| Attributes | `PropertyNameVelocityTest` | 2 | active and passive velocity as properties of the simulation object | – |
| Attributes | `FeatureEnumsTest` | 4 | the 8 enums of the features of the appearance: values as in the concept, nothing 0, index = place, found again by index and name, words 14000 .. 21999 in ranges of their own, each names its criterion | – |
| Attributes | `FeatureSetsTest` | 5 | the 8 sets of the features: main value = largest share, portion found by its value name, one object nothing per set, the property names 1105301 .. 1105372 | – |
| Attributes | `AppearanceFeaturesTest` | 10 | the formula of the appearance: shares of the materials (or a surface set) to the values of the features and the natural colours, nothing gives nothing, the lower value wins a tie, brightness from red, green, blue weighted by the shares; colours with a leading zero; every colour as in `SimColorConstants`; the brightness of all colour surfaces and the main brightness from the main colour (B3.7) | – (reads appearance.csv) |
| Attributes | `SenseTest` | 4 | the senses and the features each shows (sight colour/gloss/brightness, touch wetness/smoothness/hardness/temperature, hearing sound, smell smell), every feature by exactly one sense, the names as in the catalog, features of several senses joined (M11 N4) | – |
| Knowledge | `KnowledgeFact_CriterionTest` | 3 | the criteria of the knowledge facts: the features of the appearance at 4 .. 11, properties without tense, every index once | – |
| Knowledge | `KnowledgeFactPoolTest` | 3 | the pool holds the property criteria 0 .. 11, the features and nutrient/taste too (B4.1) | – |
| Knowledge | `KnowledgeFactAtomTest` | 4 | an interpreted atom carries its certainty (0 .. 100) and its marking, a perceived one has 100; the same value is the same knowledge (M11 N1) | – |
| Knowledge | `MaterialInterpretationTest` | 8 | the comparison of perceived features with the images: the farmer of the concept concludes straw 33, a similar colour and the neighbour of an ordered feature count with the weight, names only the same value, the threshold, a feature not perceived is left out, a tie is decided by r, a dyed linen shirt is not taken for linen by who knows only undyed linen (M11 N8) | – |
| Knowledge | `MaterialEncounterTest` | 4 | the features of an encounter: the true appearance gives colour, brightness from the colour and the features without nothing; the main material of a thing, nothing without composition; a thing without surface gives no features (M11 N6) | no database (the two tests with a thing) |
| Knowledge | `FoodPlacesTest` | 10 | where an animal once found food (food concept T-7): vague places, fading, halved once per visit in vain, at most three; how often and where a memory draws a search | – |
| Knowledge | `MaterialImagesTest` | 7 | the images of the materials: an encounter counts each feature at its value, a weighted encounter counts as many, the entries for the table and the images again from them (N7), nothing and other criteria are not counted, above the cap all counts shrink by their share, the copy for a property holds the images, a human learns only with the grant materialImages and gives a copy with a token (M11 N5) | no database (the test with a human) |
| Knowledge | `KnowledgePropertyTest` | 4 | the result of an interpretation (value list: concluded value, certainty) becomes an interpreted atom, an enum value stays perceived, an incomplete list gives no atom, the pool keeps the interpretations of two beings apart (M11 N2) | – |
| Core | `TickRandomCacheTest` | 10 | random value per object and tick | – |
| Core | `TickObjectCooldownTest` | 10 | own step of the matrix with an offset per object, cooldown of the effect on the attributes by criticality stage | – |
| Core | `EventExistsReachTest` | 2 | an object that lets itself be perceived reaches only N mm (`percipientExistsDistanceN`, `percipientSmellDistanceN`), checked in `EventMaster.determinePossiblePercipients`; a smell needs no sight | – |
| Core | `EventTypePercipientTest` | 3 | the event for the bystanders of an action (E2.1): `EventType.percipientOf` per general type, none for saying and listening, every percipient view of an action reached | – |
| Core | `ActionListCountsTest` | 1 | the minute line ACTIONS shows the counts of the minute (inserted, duplicate, replaced, expired by type.mode, blocked by, none gap, interrupts, continued, reported) and starts again at zero | – |
| Core | `RoutineCountsTest` | 1 | the minute line ROUTINE shows the counts of the minute by chain, failures by chain and mark, steps by mode (routines S2.7) | – |
| Core | `ActionMasterTest` | 3 | the reported action handlers per second come out by priority, priority 0 included; an empty second is cleared | – |
| Core | `ActionHandlerTest` | 16 | a new action handler has no running action, is not asleep and has nothing to stop; the order of the action list by priority and start window (more important before, less important behind, same priority does not interrupt); an action into an empty list reports itself; only an action whose start has come runs, one that missed its window expires; `findAction` with a description from an action compares type and mode; a more important action of the same type and mode replaces the waiting one (`insertOrReplace`), a started one stays behind it; in the same second only the action that has just interrupted may start, once (replaces `linkedAction`) | no database (the tests with actions) |
| Core | `ActionHandlerRoutineTest` | 12 | the place of the order in the action handler (routines S2.2): beside the action list, a more important order replaces a waiting one, animals only; the steps as actions in the list (S2.3) | no database (the six tests with steps) |
| Core | `RoutineRunnerTest` | 24 | carrying out chains (routines S2.3): order, jumps, loops, attempts, calls, roles, re-entry, budget, displacement | – |
| Core | `EverydayChainsTest` | 12 | the chains Meal and FetchFood (routines S2.6) with the real runner and the real questions about the inventory; the inventory is a map | – |
| Core | `MoveInterruptedTest` | 4 | a move that is interrupted, stopped or out of time sends no last event beside the stop; an interrupted one goes on in its direction for the time left | no database |
| Core | `ActionAbortTest` | 8 | an action aborted for a technical reason is done at once, not interrupted; an aborted meal eats up nothing, a finished one does; a done action with time left cannot be interrupted by the next one | no database |
| Core | `EventTypeDistancesTest` | 3 | reach of seeing someone move, who can be moved by an event | – |
| Core | `EventTypeChecksByGeneralTest` | 11 | the checks of `EventType` by general event type and view answer for every event type as the old number ranges did for its old number; the new numbering (base of the view + one number per general type, exists 512..517, technical from 528); every event type of the four views has a general type | – |
| Core | `ActionEventTimingTest` | 9 | fixed intervals between the events of a running action, one event for single actions | – |
| Core | `ObjectMasterRemoveTest` | 3 | only a valid token of the cluster inventory may take objects out of the simulation | – |
| Core | `StartLoadingTest` | 4 | loading builds and links the saved objects anew: created and equipped, saved into memory, read, built, linked and saved again give the same rows, the images of the materials too; a class that is not of the type is not built; a saved offset other than the place's and a held object on no place are problems | no database |
| Core | `SimulationStartTimeTest` | 5 | the run starts at second 0 only when the world is ready; at any other second never; the ready line (time, duration, next full minute) | – |
| Core | `FreeThingsTest` | 4 | the free things of the watched classes (E3.4b): only watched classes counted, binding and releasing change the count, a wrong or repeated message changes nothing, a thing that leaves is no longer counted | – |
| Core | `FoodGrowthTest` | 4 | how much food grows in a minute (E3.3c): per minute while enough lacks to at most, only what lacks close to it, nothing at or above it; how often it grows | – |
| Core | `RuntimeCreationPlaceTest` | 1 | the place of a thing created in the run: drawn from all start positions, again and again | – |
| Core | `StartCatalogsTest` | 5 | the catalog tables a start needs (creating all eleven swcat_, loading swcat_appearance, swcat_interpretation, swcat_eventsenses, swcat_diet, swcat_predation, swcat_food_growth, swcat_food_smell) and the refusal line for an empty or unreadable one; the catalogs of the run (diet, predation, food growth): one CATALOG line per problem, an empty one refuses the start | – |
| Core | `RunningSavingTest` | 4 | saving the running world: the objects are collected and saved while the threads stand at the gate, then they go on; a thread that does not stop means nothing is saved; a failing step and an exception are reported, and the threads go on | – |
| Core | `SocialWorldThreadPauseTest` | 4 | the gate of the pause: `pauseAll` stops every loop at its gate, `resumeAll` lets them go on; a thread that does not come to the gate lets the pause fail and the others go on; a stopped thread is not waited for; a thread of the simulation cannot pause all | – |
| Core | `StartAnimalsTest` | 4 | the animals of a new world: five of each of five kinds (chicken since E2.5), every kind an animal class with its lines in composition, mass, surface and palette; its start food shows its diet | – |
| Core | `ObjectMasterIdRangeTest` | 11 | every type keeps to its band of 10000 IDs; beyond it the simulation stops; the perception jumps from band to band; the highest given ID counts only types with objects | – |
| Actions | `ActionFurtherPropertiesTest` | 3 | what a rule or the ACT gives an action stays in it: no field initializer overwrites item, hand or target after the constructor of AbstractAction | no database |
| Actions | `InventoryMouthTest` | 1 | the inventory gives the item in the mouth as property (eating, drinking) | – |
| Actions | `InventoryPlacesTest` | 13 | the places of the inventory: empty places give NoSimulationObject, what fits where (IWearable, mouth, ICarryable with its size), dress and overgarment places, old setters; `holds` | no database (the test with sides) |
| Actions | `StartEquipmentTest` | 8 | where a piece of the start equipment goes: worn places (the side as parameter for a prototype), more clothes first, first food into the mouth, small to the belt, medium and large to hands and back, liquids, coins and food into their containers | no database (the tests with sides) |
| Actions | `ContainerContentTest` | 4 | what fits into a container: one liquid in an empty container for liquids, space by carry size within the capacity, no things with a liquid | – |
| Actions | `ActionAttackPercipientTest` | 4 | the bystanders see a blow (animal plan E2.1a): every punch and weapon mode has its percipient event, the event parameters name the struck one, no target gives the nothing object | – |
| Actions | `WeaponInHandTest` | 2 | a blow with the weapon in the hand: a club blow takes the right hand, else the left; F1 (a real weapon is not nothing) | – |
| Actions | `ActionModeTypeTest` | 6 | every action mode names its action type (the type of its decade, ignore to ignore), every type has a mode, the highest mode index is computed, an unknown type gives the enum ignore, a mode of another type gives no action | no database (the test with a mode of another type) |
| Actions | `ActionChainTest` | 14 | the description of a chain of actions (routines S2.1): steps, marks, roles, re-entry, budget; building refuses what does not fit together or might not end | – |
| Actions | `RoutineOrderTest` | 5 | the order to carry out a chain (routines S2.2): bound roles, priority, intensity, duration, window, re-entry; refused if it does not fit its chain | – |
| Actions | `ActionMoveVelocityTest` | 8 | velocity of a move action: start velocity per mode and intensity, then from event to event (uniform, accelerated, braking) | – |
| Actions | `ActionMoveAbilityTest` | 6 | which object may move in which mode: legs (`IRunning`) for walk, run, sneak, jump; `ISwimming` for swim; `IFlying` for fly | – |
| Actions | `ActionMoveToEndTest` | 9 | a move with an end (journey in stages) or a goal (straight to something in sight) arrives (routines S2.4): from every distance in every mode on the ground, no step beyond the end, no height in the direction, done at 1 m; a move with a direction only is as before | no database (the five tests with a human) |
| Actions | `PathTest` | 5 | ways and their points (routines S2.4): reached from 1 m on, joining, known paths take new ones | – |
| Actions | `ActionSayHumanOnlyTest` | 1 | only humans speak; for an animal the say action is aborted | – |
| Actions | `ActionHearHumanOnlyTest` | 2 | sentences are heard by a human from a human | – |
| Actions | `ActionHandleHandsTest` | 2 | the modes with items in the hands need a human; touching, pulling, pushing not | – |
| Objects | `SimObjectsCompletelyImplemented` | 6 | every class of a simulation object has an enum entry, both lexeme parts, a unique lexeme ID and a word; every level without a class a word or is technical | – |
| Objects | `GroupingNumberLayoutTest` | 8 | the layout of the grouping numbers: group, order and species counted in 4 + 4 + 8 bits, reserved values, "all ..." numbers, lexemes and words of the levels without a class, enums found by class name | – |
| Objects | `BelongsToGroupTest` | 6 | membership of objects in the sets of grouping numbers (`IsElem`) on every level, from the numbers alone | – |
| Objects | `SimObjRegistryTest` | 4 | the register of the classes: family, enum value, lexeme parts and word of a class name from one search | – |
| Objects | `PredatorPreyTest` | 2 | hunter and prey (E2.2): Dog and Husky `IPredator`, Chicken `IPrey`, Stork neither; a non-prey is not wanted, a non-hunter not feared | – |
| Objects | `AnimalAddOnStatesTest` | 2 | every animal and the human get the same six add-on states from `Animal` | no database (the test that creates the states) |
| Objects | `HumanoidTest` | 6 | H1: `Humanoid` stands between `Mammal` and `Human`, not below `Primate`, abstract and marked; talk and acquaintance are the humanoid's; a human is of the type humanoid; H2: every humanoid speaks and attaches `StateTalk`; H3: every humanoid is social and attaches `StateAcquaintance` | – |
| Objects | `StateAcquaintanceTest` | 3 | H3: the add-on state of the acquaintances: own property name, found for its partner as a copy, an unknown partner gives null | – |
| Objects | `StateTalkTest` | 6 | H2: the add-on state of the talks: own property name, the sentence said last, a sentence goes into the talk with its partner, an unknown partner gets a talk of its own, null instead of exceptions, each sentence type into its own list | – |
| Objects | `ClothesCatalogTest` | 5 | the 30 concrete clothes: created without database, one place each, lexeme value, side from the state, abilities | no database (the tests with states) |
| Objects | `ToolsAndWeaponsCatalogTest` | 5 | the 29 tools and 7 weapons: created without database, lexeme value in its level, weapon properties, abilities | – |
| Objects | `FoodAndDrinksCatalogTest` | 5 | the 21 kinds of food and 2 drinks: created without database, eatable or drinkable, lexeme value, food values, perishable, abilities | – |
| Objects | `ContainerAccessTest` | 2 | only a valid token of the cluster inventory may put into or take out of a container | – |
| Objects | `ReadConnectionsTest` | 5 | isCarried, getCarrier, isInside and getContents only with a token: inventory all four, act two, visualize getContents, others the neutral answer | no database |
| Objects | `SaveDataTest` | 4 | an object writes its data itself into an ISaveData (save concept D10): object, state, animal and item part, inventory places, holder with offset, side; only for the cluster persistence; arrays as copies | no database |
| Objects | `OwnActionHandlerTest` | 2 | only the own action handler may end the meal (eatUp) or stop the active move, as in doAction | no database (eatUp test) |
| Objects | `SetRoutineTest` | 3 | the protected way of an order (routines S2.2): grant action, own guard, hasRoutine only for the cluster action | no database |
| Objects | `RememberFoodPlaceTest` | 1 | the memory of food places lies in the state of the animal: grant foodPlaces, read only by the cluster action | no database |
| Objects | `NoticeSmellTest` | 1 | the smell impression lies in the state of the animal: grant smell, the stronger stays, read only by the cluster action | no database |
| Objects | `LeaveSimulationTest` | 5 | an object leaving the simulation lets go of everything and everything lets go of it: container, content, carrier's place; only with the right to remove | no database |
| Objects | `ItemSideTest` | 4 | the side of an item lies in its state, written only through HiddenItem and WriteAccessToItem with the grant side (or all) | no database (tests with states) |
| Objects | `NatureCatalogTest` | 5 | the 7 things of nature (parts of plants and animals, solids): created without database, lexeme value on the species level of its own base group, abilities | – |
| Objects | `LiquidStatesTest` | 1 | a liquid gets the three states of every item (before NoState, so no liquid could be created) | no database |
| Objects | `AllItemsInitStateTest` | 3 | every concrete item (found in the package) gets its states, food the eatable too, and can be created with its state | no database (the last two) |
| Objects | `CarriedConnectionTest` | 3 | the connection carried: offset (0 by default, a copy), carrier and carried find each other in their lists | – |
| Objects | `ContainersAndGoodsCatalogTest` | 5 | the 11 containers and 13 valuables, devotional, writing and pastime goods: created without database, lexeme value, capacity, jewellery and bag, abilities | – |
| Objects | `StateAppearanceKnowledgeTest` | 4 | the criteria and the meta information of `StateAppearance`: colour and the eight features, the main values with their enum classes (B4.2); animals, items and the inventory report the features too (B4.3) | – |
| Objects | `StateAppearanceSurfaceTest` | 4 | the surface of `StateAppearance`: the private setter the simulation calls, the object nothing stays untouched, the features follow the surface set and are read by their property names, every feature but the brightness has a set and a main value | no database |
| Objects | `SimulationObjectMaterialSharesTest` | 2 | the protected getters for the material shares of an instance: empty without composition, the shares of the set, an unmodifiable copy | no database (the test with a set) |
| Objects | `SimulationObjectMassTest` | 4 | mass and volume as properties of the simulation object (own indexes), written only with the grant `mass`, 0 before and for a prototype without state | no database (the two tests with states) |
| Objects | `ItemMaterialFormulasTest` | 5 | the overridable formulas of `Item`: value = mass x material x craft factor, protection = material x form factor per kind of blow (cut at 100), the S curve of igniting and its weighting over shares and time | no database (the three tests with a set) |
| Objects | `ItemValueFromMaterialTest` | 2 | the 20 valuable items take their value from mass and material: craft factor of the table, 0 without composition or mass, silk and fur above linen and wool, gold ring above gold coins of the same mass, a purse of coins above a ring, long sword above short sword, relic through its silver | no database (the test with sets) |
| Objects | `ItemProtectionFromMaterialTest` | 2 | the 8 protective items take their protection from the material: form factors of the table (gambeson and chain mail per kind of blow), 0 without composition, chain mail profile, wool glove below leather glove below gauntlet, leather apron back | no database (the test with sets) |
| Objects | `ItemBurningFromMaterialTest` | 3 | `IBurnable` from the material: every item class with a burnable material in its recipe implements it, nothing burns without composition, gold crown never, straw hat before felt hat, sword and chain mail only up to their burnable share, bread through its grain | no database (the test with sets) |

---

## Start

### `SocialWorldTest`

`src/test/java/org/socialworld/SocialWorldTest.java`

- **Checks:** `SocialWorld.getCurrent()` does not return `null`.
- **Assumes:** the singleton can be created without a database and without a screen.

---

## Attributes

### `AttributeArrayTest`

`src/test/java/org/socialworld/attributes/AttributeArrayTest.java`

| Test | Checks |
|---|---|
| `range_isZeroTo9999_displayedAsZeroTo99` | maximum 9999, middle 5000, scale 100 |
| `displayValue_isRoundedDown` | 99 → 0, 100 → 1, 9950 → 99, 9999 → 99 |
| `set_limitsToTheInternalRange` | `set()` limits to 0..9999 |
| `displayString_showsDisplayedValues_toStringKeepsInternalOnes` | `toDisplayString()` shows 0..99, `toString()` the internal values |
| `displayValue_keepsMinusOneForAnInvalidIndex` | an invalid index stays −1 |


### `MaterialTest`

`src/test/java/org/socialworld/attributes/properties/MaterialTest.java`

The materials for the composition of the items (composition concept Z1, 2026-11-24): `Material` has 43 values, nothing 0, then sorted by groups (wood and metals 1 .. 8, textiles 9 .. 18, earth and stone 19 .. 21, from animals and writing 22 .. 28, raw materials 29 .. 31, food 32 .. 42, since 2026-12-08 surface of living beings 43 .. 44 and the ground 45 .. 50); the old numbers had no meaning yet, the words in sw_word have to be made again. Two bugs fixed with it: `PropPortionSet.getNumericValueProperty` fell through every case of its switch to Taste (no portion was ever found), `TableMaterialSet.getMaterialSet` checked `<=` instead of `<`. Since 2026-11-26 (concept value and protection from the material, step 1) every material carries base values: density in g/cm³ of the stuff itself, value per kg (relative, iron = 10, open to the top), protection against stab, club, stroke and backhand (0 .. 100) and the ignition temperature in °C; `NEVER_IGNITES` (positive infinity) for what does not burn, asked with `canBurn()`.

| Test | Checks |
|---|---|
| `nothingIsZero_andTheGroupsFollowEachOther` | nothing 0, the first and last of the groups (wood 1, gold 8, linen 9, wax 18, clay 19, bone 22, coal 29, grain 32, fat 42, skin 43, hair 44, sand 45, leaves 50), the order of the enum is the order of the numbers |
| `indices_runFrom0To50_withoutGaps_andGoBackAndForth` | 51 values, every index once, 0 .. 50 without gaps, `getName` and `fromName` give the same material back, unknown ones give nothing |
| `theLexemIDs_stayInTheRangeOfTheMaterials` | every lexem ID lies in 11000 .. 11999 |
| `thePortionOfAMaterial_isFound_andTheMainMaterialIsTheLargest` | a set steel 85, leather 8, wood 7: `portion_Material_steel` gives 85, wood 7, gold nothing; the main material is steel |
| `theTableOfSets_givesNothingBehindItsLastPlace_insteadOfAnException` | `getMaterialSet(2000)` and `(-1)` give the nothing set; since 2026-12-09 the table holds sets up to 1999 (surfaces from 1000), and an empty place (1999) gives nothing instead of null |
| `everyMaterialButNothing_hasADensity_andTheBaseValuesStayInTheirRanges` | every material but nothing: density above 0, value not negative, the four protections in 0 .. 100, an ignition temperature in 100 .. 1000 °C if it burns; nothing has density 0, value 0 and does not burn |
| `theBaseValues_keepTheOrderOfTheStuffs` | value gold > silver > iron > straw, gold to silver 10 .. 15; protection steel > iron > leather > wool; gold heavier than silver, wood lighter than water; straw ignites before wood, wood before wool |
| `theProtectionPerKindOfBlow_isTheSameAsTheFourGetters` | `getProtectionAgainst(BlowKind)` gives for every material what the four getters give; `BlowKind` has stab, club, stroke, backhand in this order |
| `whatDoesNotBurn_neverIgnites_andTheFormulaNeedsNoSpecialCase` | iron, gold, stone, glas, water, salt, ore and clay never ignite, wood, straw, linen, leather, paper and fat can burn; the S curve gives exactly 0 (not NaN) for `NEVER_IGNITES` |
| `theNewStuff_ofSurfaceAndGround_behavesLikeItsKind` | the materials of build plan B1.1 (appearance and features, 2026-12-08): ice lighter than water, snow lighter than ice, leaves lighter than wood; hair and leaves burn, skin, sand, soil, ash, snow and ice do not |

- **Needs:** the database for the last test (the table loads swset_material when it is created); without it the test skips itself.
### `PropertyNameVelocityTest`

`src/test/java/org/socialworld/attributes/PropertyNameVelocityTest.java`

The two velocities of the technical position movement (movement concept G1, step M1).

| Test | Checks |
|---|---|
| `velocities_arePropertiesOfTheSimulationObject` | `simobj_velocityActive` and `simobj_velocityPassive` have the type `simObjProp`; `toType(simObjProp)` keeps them and does not map them to `simobj_directionMove` |
| `velocities_haveTheirOwnIndexes` | indexes 1001024 and 1001025; no index occurs twice in the block 1001xxx |

### `FeatureEnumsTest`

`src/test/java/org/socialworld/attributes/properties/FeatureEnumsTest.java`

The eight enums of the features of the appearance (appearance and features concept A3, build plan B1.3, 2026-12-08): `Gloss`, `Brightness`, `Wetness`, `Smoothness`, `Hardness`, `Temperature`, `Sound`, `Smell`, made like `Taste`. Their words lie under lexem 14000 (gloss) to 21000 (smell) + index; the DCT button "Fill 4 Props" writes them.

| Test | Checks |
|---|---|
| `theValues_followTheConcept_nothingFirst_andTheIndexIsThePlace` | the names in the order of the concept (for the scales from the lowest to the highest level), nothing 0, the index is the place in the enum, `getMaxIndex` is the last |
| `indexAndName_areFoundAgain_andUnknownOnesGiveNothing` | `getName` and `fromName` give every value back; an index behind the last, -1 and an unknown name give nothing |
| `theWords_lieInARangeOfTheirOwn_behindTheOldProperties` | the ranges follow taste (13000) in steps of 1000, every lexem ID lies in its range and occurs once, the last range ends below the relations (100000) |
| `eachEnum_namesItsCriterionOfTheKnowledge` | `getResultingKFCs` gives exactly the criterion of its feature (gloss .. smell) |

### `FeatureSetsTest`

`src/test/java/org/socialworld/attributes/properties/FeatureSetsTest.java`

The eight sets of the features of the appearance (appearance and features concept A2, build plan B1.4, 2026-12-08): `GlossSet` .. `SmellSet`, made like `TasteSet`. `PropPortionSet` finds the portion of their members (`portion_Gloss_matte` …). Their property names lie at 1105301 + 10 × k (list) and + 1 (main value) in the block of the appearance.

| Test | Checks |
|---|---|
| `theNameOfTheSet_isTheNameOfItsEnum` | `getSetsPropertyName` is the simple name of the enum, as the lookup of the portion needs it |
| `theMainValue_isTheMemberWithTheLargestShare` | with 30 and 70 the main value is the member with 70, also as property; the list property is valid |
| `thePortionOfAMember_isFoundByItsValueName_andAMissingOneIsNot` | `portion_<Enum>_<member>` gives 30, `portion_<Enum>_nothing` is invalid |
| `theObjectNothing_isOneForEachSet` | every set has its object nothing, a new set is not it |
| `theTwoNamesOfEachSet_haveTheirOwnIndexes_inTheBlockOfTheAppearance` | the 16 names lie in 1105300 .. 1105399, each index once and found again, no other name in this range |

### `SenseTest`

`src/test/java/org/socialworld/attributes/properties/SenseTest.java`

The senses and the features of the appearance each sense shows (concept appearance and features 7b.5, build plan M11 N4, 2026-12-15). The features are named by their criteria of the knowledge.

| Test | Checks |
|---|---|
| `eachSense_showsTheFeaturesOfTheConcept` | sight: colour, gloss, brightness; touch: wetness, smoothness, hardness, temperature; hearing: sound; smell: smell |
| `everyFeatureOfTheAppearance_isShownByExactlyOneSense` | colour and the eight features, each once |
| `theNamesOfTheSenses_areThoseOfTheCatalog` | the names of the enum = `EventSensesCatalog.SENSES` in their order; `fromName` finds them, taste is no sense |
| `theFeaturesOfSeveralSenses_areJoined_andNoSenseShowsNothing` | hearing and smell: sound and smell; no sense: no feature |

- **Needs:** no database.

### `AppearanceFeaturesTest`

`src/test/java/org/socialworld/attributes/properties/AppearanceFeaturesTest.java`

The formula of the appearance (appearance and features concept A2, A5, build plan B1.7, 2026-12-08): `AppearanceFeatures.of` gives every material of a surface with its share to the value it has for a feature (from appearance.csv through `AppearanceCatalog`, as `MaterialAppearance`); equal values add up; nothing, a material without a line and a share of 0 give nothing (E4). The brightness is 0.299 R + 0.587 G + 0.114 B, weighted by the shares of a colour set; below 85 dark, from 170 bright (E2). For it `Colour` got `getRed`, `getGreen`, `getBlue`; eight colours written with a leading zero (read by Java as octal) were corrected.

| Test | Checks |
|---|---|
| `mud_isWetToThirtyPercent_andHasTheSmoothnessOfTheSoil` | soil 70 + water 30: damp 70, wet 30; grippy 70 and yielding as main values (water has none); cool 100; natural colours brown 70, lightcyan 30 |
| `aSurfaceSet_givesTheSameFeatures_asItsShares` | `of(MaterialSet, …)`, the way of `StateAppearance` (B2.6, 2026-12-09): soil 70 + water 30 as a set gives damp, wet 30, brown 70; the object nothing and null give empty sets |
| `ofTwoValuesWithTheSameShare_theLowerOneIsTheMainValue` | iron 50 + wool 50: soft before hard |
| `nothing_aMaterialWithoutALine_andNoShare_giveNothing` | only wood counts; an empty surface has no main value and brightness nothing |
| `theBrightnessOfAColour_comesFromItsRedGreenAndBlue` | white 255, black 0, gray 128; the borders 84/85 and 169/170 |
| `theBrightnessOfAColourSet_isWeightedByTheShares` | black and white half and half medium, 10 to 90 bright; ice bright, soil dark |
| `theBrightnessOfAllSurfaces_isTheMeanOfTheSurfacesWithColour_inPercent` | B3.7, F5: `brightnessSetOf` over white, white/black, an empty surface and peru: bright 50, medium 33, dark 17; only empty surfaces give an empty set |
| `theMainBrightness_isThatOfTheMainColour_notOfTheLargestShareOfAllSurfaces` | `mainBrightnessOf`: navy 70 / white 30 dark, bisque bright, nothing and null give nothing |
| `theColoursWithALeadingZero_haveTheirRightParts` | blue, cyan, darkgreen, mediumspringgreen, dark_yellow4 have their parts; every colour 0 .. 255 per part |
| `everyColour_hasTheSameRedGreenAndBlue_asItsColourOfTheDisplay` | for every colour but nothing red, green and blue in `Colour` are those of its constant in `SimColorConstants` (`getAWTColour`) |

- **Needs:** appearance.csv in the resources; no database.

### `KnowledgeFact_CriterionTest`

`src/test/java/org/socialworld/knowledge/KnowledgeFact_CriterionTest.java`

The criteria of the knowledge facts. Colour, material, nutrient and taste are 0 .. 3; since 2026-12-08 the features of the appearance follow at 4 .. 11 (appearance and features concept A6, build plan B1.2). The range of the properties in `KnowledgeFactPool` (`MAX_INDEX_PROPERTY`) is not widened yet; that is step B4.

| Test | Checks |
|---|---|
| `theFeatures_followTheOldProperties_from4To11` | taste 3, then gloss 4, brightness 5, wetness 6, smoothness 7, hardness 8, temperature 9, sound 10, smell 11 |
| `theFeatures_arePropertiesWithoutTense` | no feature is a relation, every feature has the tense `ignore` |
| `everyIndex_belongsToOneCriterion_andIsFoundAgain` | no index twice, `getName` gives every criterion back, 12 gives null |

- **Not checked:** writing the velocities (needs a running simulation), comes with M2.

---

## Core


### `EventExistsReachTest`

`src/test/java/org/socialworld/core/EventExistsReachTest.java`

User 2026-12-23: in `percipientExistsDistanceN` the number is the reach in mm. The percipient path of the `EventMaster` did not compare it (only the coarse sector search and the sight `maxSee` 100 m of the seen object), so a chicken saw a dog 10 m away through a 5 m event. For the exists events `EventMaster` now compares `Position.getDistance` with the reach before `checkIsPossiblePercipient`.

| Test | Checks |
|---|---|
| `theNumberInTheName_isTheReachInMillimeters` | 5000, 1000 and 100000 give their number as `getEffectDistance()`, the smell events 30000 and 250000 too |
| `aSmell_reachesEveryAnimalButTheOneItComesFrom_withoutSight` | `EventMaster.isPossiblePercipient` (2026-12-28): a smell event reaches another animal, not the one it comes from, and also from a thing nobody can see; the exists events still ask for the sight |

- **Needs:** no database.
- **Not checked:** the loop in `determinePossiblePercipients` itself; that is the run.

### `EventTypePercipientTest`

`src/test/java/org/socialworld/core/EventTypePercipientTest.java`

Since animal plan E2.1b (2026-12-22) every action lets the bystanders see it through `AbstractAction.addPercipientEvent`: the event type comes from `EventType.percipientOf(general type of the mode)`, built from the view map of `EventTypeGeneral`. Sent by attack, bodily functions, handle, equip, examine and talk (ask, answer); move keeps its own.

| Test | Checks |
|---|---|
| `theModesSeenFromOutside_haveThePercipientEventOfTheirGeneralType` | eat, sleep, walk, look, hand, useItemLeftHand, weaponClub, askNormal, answerWhisper give their `percipient…` event |
| `sayingAndListening_haveNoPercipientView` | sayNormal, sayScream (heard by the candidates), listenToStatement, ignore and null give nothing |
| `everyPercipientViewOfAnAction_isReachedByAMode_theExistsBlockIsNot` | every `percipient…` event below 512 is reached by a mode, none of the exists block |

- **Not checked:** the sending itself (`perform` needs the running simulation).
- **Needs:** no database.

### `KnowledgeFactPoolTest`

`src/test/java/org/socialworld/knowledge/KnowledgeFactPoolTest.java`

The pool of the knowledge facts holds one list per property criterion 0 .. 11 (appearance build plan B4.1, A6 (3), 2026-12-14). Before, `MAX_INDEX_PROPERTY` was 1 and the criteria 2 .. 11 fell into the branch of the relations (index -998).

| Test | Checks |
|---|---|
| `theRangeOfTheProperties_reachesTheLastFeature` | `MAX_INDEX_PROPERTY` = index of `smell` (11), 12 property criteria |
| `everyPropertyCriterion_findsItsListInThePool_andGetsTheSamePropertyBack` | every criterion 0 .. 11: `getPropertyFromPool` gives a property of that criterion, the second call the same |
| `aFactForWords_isAPropertyOfItsCriterion_forTheFeaturesToo` | `getFactForLexems` for taste, gloss, brightness, smell gives a `KnowledgeProperty` of that criterion |

- **Needs:** no database.

### `KnowledgeFactAtomTest`

`src/test/java/org/socialworld/knowledge/KnowledgeFactAtomTest.java`

The marking of an interpreted atom (interpretation concept M11 D5, build step N1, 2026-12-15): a conclusion of the being is marked as interpreted and has a certainty; a perceived atom has the certainty 100. The lexems name themselves without the words of the database.

| Test | Checks |
|---|---|
| `aPerceivedAtom_isNotInterpreted_andHasTheCertaintyOfPerception` | the constructor with a lexem: not interpreted, certainty 100, `toString` as before |
| `anInterpretedAtom_carriesItsCertainty_andShowsTheMarking` | `interpreted(lexem, 33)`: interpreted, certainty 33, `toString` ends with `(interpreted, certainty 33)` |
| `theCertainty_isCutToTheRangeFrom0To100` | -5 gives 0, 140 gives 100 |
| `theSameLexem_isTheSameKnowledge_whetherPerceivedOrInterpreted` | `equals` compares only the value: interpreted and perceived straw are equal, so are certainties 60 and 80; straw and linen are not |

- **Needs:** no database.

### `KnowledgePropertyTest`

`src/test/java/org/socialworld/knowledge/KnowledgePropertyTest.java`

The result of an interpretation becomes an interpreted atom of the knowledge (interpretation concept M11, 7b.2 step 5, build step N2, 2026-12-15). `KnowledgeProperty.interpretationResult` builds the value list (concluded enum value, certainty); every other value stays a perceived atom. A small enum of the test stands for `Material`, whose lexems come from the words of the database.

| Test | Checks |
|---|---|
| `anInterpretationResult_becomesAnInterpretedAtom_withItsCertainty` | criterion material, one atom: lexem straw, interpreted, certainty 33 |
| `anEnumValue_staysAPerceivedAtom_nextToAnInterpretedOne` | an enum value and a result in one property: the first perceived with 100, the second interpreted |
| `aValueListWithoutCertaintyOrValue_givesNoAtom` | a list without certainty and one without value give no atom |
| `thePool_keepsTheInterpretationsOfTwoBeings_apart` | `KnowledgeFactPool.getPropertyFromPool` gives two objects for straw 33 and straw 80, each with its own certainty (the pool finds only the same object; guards D5) |

- **Needs:** no database.
### `MaterialInterpretationTest`

`src/test/java/org/socialworld/knowledge/MaterialInterpretationTest.java`

The comparison of concept appearance and features 7b.4 (D3, build plan M11 N8, F1, F2, 2026-12-15): `MaterialInterpretation.interpret(perceived features, images, parameters, r)` gives the material with the highest score from the threshold on and its certainty (score × 100), or none. Score = mean of the hits × n / (n + k). Parameters of F1: k 2, threshold 0.25, weight 0.5, colour distance 60.

| Test | Checks |
|---|---|
| `theFarmer_seesACap_andConcludesStraw33` | straw hat and linen shirt, one encounter each; the cap palegoldenrod/matte/bright gives straw 33; linen and palegoldenrod lie 61.7 apart, so at 60 linen scores 2/9 |
| `aSimilarColour_countsWithTheWeight_asInTheExampleOfTheConcept` | with a colour distance of 62 linen scores 2.5/9 (0.28) as in the concept; nothing is similar to nothing |
| `belowTheThreshold_thereIsNoInterpretation_andMoreEncountersGiveMoreCertainty` | threshold 0.34: none; 9 encounters of straw: straw 82 |
| `theNeighbourValue_ofAnOrderedFeature_countsWithTheWeight` | glossy/hard in the image, satin/firm seen: 1/2 each; matte 0 |
| `names_haveNoNeighbours_onlyTheSameValueHits` | sound and smell: only the same value |
| `aFeatureNotPerceived_isLeftOut_andWithoutAnyThereIsNoInterpretation` | hardness 0 (not touched) leaves the mean of colour and gloss; only nothing or only the criterion material gives none |
| `aTie_isDecidedByR` | linen and cotton with the same image: r below 0.5 linen, from 0.5 on cotton (order of the enum) |
| `aDyedLinenShirt_isNotTakenForLinen_byWhoKnowsOnlyUndyedLinen_butByWhoWearsNavyLinen` | navy/matte/dark against undyed linen (1 encounter): none; against two navy linen shirts: linen 50 |

- **Needs:** no database.

### `MaterialEncounterTest`

`src/test/java/org/socialworld/knowledge/MaterialEncounterTest.java`

The features an encounter with a material counts (build plan M11 N6, 2026-12-15): `MaterialEncounter.featuresOf(MaterialAppearance)` for the materials of swcat_materialknowledge, `featuresOf(thing, token)` and `mainMaterialOf(thing, token)` for the own things of the start equipment.

| Test | Checks |
|---|---|
| `theTrueAppearance_givesColourBrightnessAndTheFeatures_withoutNothing` | linen: colour, brightness bright, gloss, wetness, smoothness, hardness, sound; temperature and smell nothing are left out (7 features) |
| `aDarkColour_isDark_andWithoutColourThereIsNoBrightness_andNoAppearanceGivesNothing` | navy gives brightness dark; colour nothing gives no brightness; null gives no features |
| `theMainMaterialOfAThing_isTheLargestShare_andNothingWithoutComposition` | knife steel 70, wood 30: steel; a knife without composition: nothing |
| `aThingWithoutSurfaceAndColours_givesNoFeatures` | a knife with only a composition gives no features |

- **Needs:** the database for the two tests with a thing (the knife gets a state, and a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-12-15, after they failed on GitHub CI with a NullPointerException). The two tests of the true appearance need no database.

### `FoodPlacesTest`

`src/test/java/org/socialworld/knowledge/FoodPlacesTest.java`

The memory of an animal (food concept 3.3a, T-7, 2026-12-28): like an instinct, no sure knowledge.

| Test | Checks |
|---|---|
| `whoNeverFoundAnything_remembersNothing` | no place, no direction |
| `aFreshMemory_drawsEverySecondSearch_inABlurredDirectionOfLength1` | 500 of 1000 chances; blurred by up to 45° |
| `aNewPlace_isWrongByUpTo15m` | the place remembered beside the real one |
| `itFades_toTheHalfAfterADay_andIsForgottenAfterFour` | 250 of 1000 after a day, 0 after four |
| `whoComesBackInVain_trustsTheMemoryHalf_oncePerVisit` | back within 14 m: half; more searches of the same visit change nothing; 20 m away neither |
| `whoStillSearchesWhereItHasJustEaten_forgetsNothing` | ten searches at the place without having left it (run of 2026-12-28) |
| `afterFourVisitsInVain_thePlaceIsForgotten` | after three it is still there |
| `whoIsThere_isNotDrawnThere` | a place within 15 m gives no direction |
| `foodNearAKnownPlace_refreshesIt` | full strength again, no second place |
| `atMostThreePlaces_theWeakestGoes_theStrongestDraws` | a fourth place |

- **Needs:** no database.
- **Not checked:** that it helps animals to their second meal; that is the run with the line SEARCH.

### `MaterialImagesTest`

`src/test/java/org/socialworld/knowledge/MaterialImagesTest.java`

The images of the materials a being knows (concept appearance and features 7b.1, 7b.7, build plan M11 N5, 2026-12-15): per material and feature a count per value (index of the enum), the encounters, the cap of D6. Held by `StateAnimal`, written through `WriteAccessToAnimal.learnMaterial` (grant `materialImages`), read as a copy (`simobj_materialImages`).

| Test | Checks |
|---|---|
| `anEncounter_countsEveryFeatureAtItsValue` | linen once as linen/matte, once as navy/matte: 2 encounters, linen 1, navy 1, matte 2, sum of the colour 2; straw unknown |
| `nothing_otherCriteria_andTheMaterialNothing_areNotCounted` | colour nothing and the criterion material give no count; the material nothing gives no image |
| `aboveTheCap_allCountsShrinkByTheirShare` | cap 4: 3 × linen, 2 × navy gives linen 2.4, navy 1.6 (sum 4); gloss 4; encounters 4 |
| `aWeightedEncounter_countsAsManyEncounters_andTheEntriesHoldEncountersAndCounts` | iron with weight 10 (gray) and 1 (black), weight 0 counts nothing: 11 encounters, gray 10, glossy 11; the entries: encounters under the criterion material first, then colour by index, then gloss (N6) |
| `theEntries_giveTheSameImagesBack_andWhatCannotBeAnImageIsLeftOut` | `MaterialImages.of(entries())` gives the same entries; the material nothing, the criterion nutrient and a count 0 are left out (N7, loading) |
| `theCopyForAProperty_holdsTheImages_andStaysAsItWas` | `copyForProperty` holds the counts; a later encounter does not change the copy |
| `aHuman_learnsOnlyWithTheGrant_andItsStateGivesACopyOfTheImages` | without the grant `materialImages` NO_GRANT, with it SUCCESS; `getProperty(simobj_materialImages)` is protected: without a token no object, with a token of the cluster knowledge a copy with the encounter |

- **Needs:** the database for `aHuman_learnsOnlyWithTheGrant_andItsStateGivesACopyOfTheImages` (the human gets a state, and a state reads its `CacheTableState…` when it is created); without it it skips itself (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-12-15, after it failed on GitHub CI with a NullPointerException). The other six need no database.

### `TickRandomCacheTest`

`src/test/java/org/socialworld/core/TickRandomCacheTest.java`

Works on its own instances with 10 objects (package-private constructor), not on the global singleton.

| Test | Checks |
|---|---|
| `getInstance_isAlwaysTheSame` | the singleton is always the same object |
| `sameObjectInTheSameTick_getsTheSameValue` | within a tick, an object gets the same value every time |
| `values_areBetweenZeroAndOne` | 50 ticks × 10 objects, all values in [0, 1) |
| `nextTick_givesTheObjectANewValue` | after `nextTick()` the value changes |
| `objectsInTheSameTick_getDifferentValues` | two objects in the same tick get different values |
| `value_dependsOnlyOnObjectAndTick_notOnEarlierCalls` | the value is deterministic and does not depend on earlier calls |
| `setTick_isLikeReachingTheTickStepByStep` | `setTick(4)` gives the same result as four `nextTick()` calls |
| `beforeTheFirstTick_theValueIsReallyCalculated` | before the first `nextTick()` the value lies in (0, 1) and differs per object |
| `beforeTheFirstTick_isTheSameAsTickZero` | the value before the first tick equals that of `setTick(0)` |
| `objectOutsideOfTheRange_getsZero` | an ID below 0 or ≥ the number of objects gives 0.0 |

- **Assumes:** that a value is the same within a tick is intended behaviour. One consequence: several `probability` expressions of one object in the same tick share the same r.
- **Not checked:** how evenly the values spread. That was checked by hand on 2026-11-06, in the running simulation with `GlobalSwitches.OUTPUT_TICK_RANDOM`.

### `TickObjectCooldownTest`

`src/test/java/org/socialworld/core/TickObjectCooldownTest.java`

| Test | Checks |
|---|---|
| `period_isOneMinute` | one matrix step is 60 seconds |
| `objectGetsOneReleasePerPeriod_atItsOffset` | object 5 is released at 5, 65, 125, 185 |
| `objects_areSpreadOverThePeriod` | the objects are spread by `objectId % 60` |
| `aMissedSecond_isMadeUpInTheSamePeriod` | a missed second is made up, never a second release in a period |
| `objectOutsideOfTheRange_isLetThrough` | an ID outside of the range is let through |
| `otherCooldownTypes_areNotDisturbed` | other cooldown types are independent |
| `attributesCooldown_typesAndWindowsOfTheStages` | stages 1 to 4 have the types `TYPE_ATTRIBUTES_HIGH` … `TYPE_ATTRIBUTES_BACKGROUND` and the windows 5, 10, 30, 60 s; stage 0 has no cooldown |
| `attributesCooldown_letsOneEventThroughPerWindow` | stage 3: the first event passes, a second one in the same second or within 30 s not, the next window again; another object is independent |
| `attributesCooldown_stagesDoNotBlockEachOther` | walking (stage 3) does not block running (stage 1), running passes again after 5 s |
| `attributeCooldownLevels_ofTheEventTypes` | stages of some event types (e.g. `percipientMoveRun` 1, `percipientExistsDistance5000` 4, `selfMoveWalk` 3, `selfSleep` and `candidatesMoveWalk` 0); of the percipient types exactly the `CRITICAL` ones have stage 0 |

### `EventTypeDistancesTest`

`src/test/java/org/socialworld/core/EventTypeDistancesTest.java`

Distances of `EventType`: how far an event reaches (`getEffectDistance`) and how close a candidate must be to be moved by it (`getPositionChangeDistance`, checked in `PositionCalculator`).

| Test | Checks |
|---|---|
| `seeingSomeoneMove_reachesFartherThanBeingReallyClose` | percipientMove… reach 20, 30, 10, 20, 20, 50 m (walk, run, sneak, jump, swim, fly), each farther than its candidatesMove… |
| `positionChangeDistance_onlyForTheCandidatesThatCanBeMoved` | candidatesMove… 500, candidatesWeapon… and candidatesPunch… their effect distance, all others 0; only candidates events relevant for changing the position have one |
| `relevantForChangingPosition_onlyTheListedRanges` | `isRelevantForChangingPosition` holds for moving, weapon and punch events and, since 2026-11-19, for sleep (it sets both velocities to 0); not for eating, talking, presence or seeing someone move (before 2026-11-16 it held for every event) |

- **Not checked:** `ActionMove` creating the percipientMove events and who sees them; that needs a running simulation.

### `EventTypeChecksByGeneralTest`

`src/test/java/org/socialworld/core/EventTypeChecksByGeneralTest.java`

Steps 2 and 3 of the action numbering concept (2026-12-16): the checks of `EventType` go by the general event type (`EventTypeGeneral`) and the view (self, target, candidates, percipient) instead of number ranges, and the event types are numbered anew. The test keeps the old numbers (of the general types and of the event types without one) and the old range checks as the reference: every check must answer for every event type as the old range check did for its old number. Event types added later (the smell events, 2026-12-28) have no old number and are left out of the comparison.

| Test | Checks |
|---|---|
| `isSelfMove_asTheOldRange` | `isSelfMove` as the old 8..13 |
| `isCandidatesMove_asTheOldRange` | `isCandidatesMove` as the old 264..269 |
| `isCandidatesWeapon_asTheOldRange` | `isCandidatesWeapon` as the old 304..310 |
| `isCandidatesBlow_asTheOldRange` | `isCandidatesBlow` as the old 304..310 and 312..317 |
| `isRelevantForChangingPosition_asTheOldRanges` | `isRelevantForChangingPosition` as its seven old ranges (sleep, own move, target of inventory and handling, candidates of move, weapon, punch) |
| `isRelevantForEffectiveCheck_asTheOldRanges` | `isRelevantForEffectiveCheck` as its old ranges and values, the technical events included |
| `theOldNumbers_areComplete` | the old numbers name every general type and give no number twice |
| `index_isTheBaseOfTheViewPlusOneNumberPerGeneralType` | index − base of the view (0, 128, 256, 384) is the same in every view of a general type, 1..127, different between general types; move from 1, say up to 76, sleep 79 |
| `existsAndTechnical_haveTheirOwnBlocks` | percipientExists… 512..517 (to percipients, let me be perceived, not technical, no smell), percipientSmellDistance30000 and 250000 518 and 519 (let me be perceived, smell), `MAX_EVENT_TYPE` 528, technical 528..543 (not to percipients) |
| `everyEventTypeOfTheFourViews_hasAGeneralType` | every event type except nothing, the percipientExists… and the technical ones has a general type (the talk and say views were missing until 2026-12-16) |
| `theChecks_findSomethingAtAll` | one true answer per check, so the comparison does not pass on two empty sides |

- **Not checked:** the callers (`PositionCalculator`, `Scheduler`, `EventMaster`); they keep their behaviour because the answers are the same.
- **Old numbers:** kept only as the reference of this test; nothing else uses them.

### `ActionEventTimingTest`

`src/test/java/org/socialworld/core/ActionEventTimingTest.java`

`ActionEventTiming` decides when a running action is calculated again: `perform()` (and so its events) at t = 0, a, 2a, … with the interval a of its `ActionMode` (`getEventIntervalSeconds()`), once for the interval 0, and at the end of the duration only the remaining time passes without `perform()`. The test runs actions through these calculations the way `ActionHandler` does.

| Test | Checks |
|---|---|
| `drinkingTenSeconds_givesFiveEvents` | drink (2 s), 10 s: 5 events, done after 10 s |
| `drinkingFiveSeconds_givesEventsAt0_2_4` | drink, 5 s: 3 events, done after 5 s |
| `eatingFifteenMinutes_gives90Events` | eat (10 s), 15 min: 90 events |
| `sleepingEightHours_gives96Events` | sleep (300 s), 8 h: 96 events |
| `walkingThirtySeconds_givesOneEventPerSecond` | walk (1 s), 30 s: 30 events |
| `aPunchWithADuration_givesOneEvent_andEndsAfterItsDuration` | a punch with 3 s: 1 event, done after 3 s |
| `anActionWithoutDuration_givesOneEvent` | duration 0: 1 event |
| `aDurationWithMilliseconds_endsAtTheNextFullSecond` | look (5 s), 7.3 s: 2 events, done after 8 s |
| `intervals_ofTheActionModes` | the intervals of a few action modes |

- **Not checked:** `ActionHandler` itself; it needs a simulation object and the display. Interrupting and stopping still call `perform()` as before.

### `ObjectMasterRemoveTest`

`src/test/java/org/socialworld/core/ObjectMasterRemoveTest.java`

Taking an object out of the simulation belongs to the `ObjectMaster` since 2026-11-24 (protection concept S1): `removeSimulationObject(token, object)` takes it out of the search by position (through the package-private `Simulation.removeFromPositionSearch`), out of the list of its type and out of the array of all objects. For now only a valid token of the cluster `inventory` may do it (eating up); before, `Simulation.removeSimulationObject` allowed the cluster `position`. Carried objects are not refused; the caller releases the connections before (open point O1).

| Test | Checks |
|---|---|
| `theClusterInventory_mayRemove` | a valid token of the cluster inventory may remove |
| `otherClusters_mayNotRemove` | position, attributeArray, core and act may not |
| `anInvalidToken_orNone_mayNotRemove` | an invalid token of the cluster inventory and no token may not |

- **Assumes:** only the check `mayRemove` is tested, with tokens made in the test; the removal itself needs `ObjectMaster.getInstance()` and the running simulation.
- **Needs:** no database.

### `ObjectMasterIdRangeTest`

`src/test/java/org/socialworld/core/ObjectMasterIdRangeTest.java`

`ObjectMaster` gives every type of simulation object a band of 10000 IDs (1000 until 2026-11-23): (index − 1) × 10000 to + 9999, the first object gets the start + 1. So humans 1..9999, animals 10001.., gods 20001.., items 30001..39999, magic 40001..49999. Since 2026-11-17 `checkIdInRange` stops creating and loading with an `IllegalStateException` (also on the log and `System.err`) when an ID lies outside the band of its type. Since 2026-11-23 the perception (`perceiveNextObject`) jumps from band to band over the unused IDs (`nextIdForPerceive`); before, it went through every ID up to the highest, and every empty one cost a pass with `Thread.yield()` in the `PercipienceMaster`.

| Test | Checks |
|---|---|
| `bands_areTenThousandWide_andFollowTheTypeIndex` | humans 0..9999, items 30000..39999, magic from 40000; the highest ID stays below `LIVING_SIM_OBJECTS_MAX_NUMBER`, the size of `TickRandomCache` and `TickObjectCooldown` |
| `idsInsideTheBand_areAccepted` | human 1, items 30001 and 39999 |
| `theTenThousandthItem_wouldLandInTheBandOfMagic_andStopsTheSimulation` | item 40000 is refused; the message names the ID, the type, its band 30001..39999 and the band of magic it would land in |
| `theStartOfTheBand_isNeverGivenOut` | human 0 is refused; magic 50000 is refused without naming a band (no type above magic) |
| `perception_goesOnInsideTheBand` | the next ID inside an occupied band (0 → 1, 57 → 58, 30001 → 30002) |
| `perception_jumpsOverEmptyBands_toTheNextBandWithObjects` | after human 100 comes item 30001 when animals and gods have no objects |
| `perception_afterTheLastBandWithObjects_beginsAgain` | after the last item, and from an ID behind all bands, it begins with 1 |
| `perception_oneRound_visitsExactlyTheGivenIds` | one round with 100 humans and 776 items visits 876 IDs (3777 before) |
| `perception_withoutAnyObject_staysAtZero` | without any object the next ID is 0 |
| `perception_onlyMagic_wrapsInsideItsBand` | with only magic it goes 40001 .. 40003 and back to 40001 |
| `maxGivenObjectId_countsOnlyTypesWithObjects` | empty bands do not count with their start (the old `getMaxObjectId` did, and compared magic but took the item value); magic counts when it is highest; no object gives 0 |

- **Assumes:** only the static calculations are tested (`checkIdInRange`, `nextIdForPerceive`, `maxGivenObjectId`), without creating objects; the running simulation creates 776 items (7 clothes for each of the 100 humans, 75 loose apples, one apple shared by all mouths). Items are also limited by their 799 start positions (`swgauss_position`, which point to only 200 places in `swpool_position`, each 4 times); since 2026-11-17 `CreateSimulationObjects.initState` stops with an `IllegalStateException` when they are used up instead of drawing for ever (not tested: the drawing is random and inside the creator).
- **Not checked:** `perceiveNextObject` itself in the running `PercipienceMaster`.
- **Needs:** no database.

### `ActionHandlerTest`

`src/test/java/org/socialworld/core/ActionHandlerTest.java`

| Test | Checks |
|---|---|
| `newHandler_hasNoRunningAction` | `isActionRunning()` is false for a new handler |
| `newHandler_isNotAsleep` | `isAsleep()` is false for a new handler (routines stage 1, F3: only a running sleep counts) |
| `newHandler_withoutAnAction_doesNothing` | without an action `doActualAction` returns `ACTIONHANDLER_RETURN_NOACTION` and nothing runs |
| `newHandler_hasNothingToStop` | `requestStop()` is false without a running action, and the handler still does nothing |
| `moreImportant_goesBefore_unlessTheListedIsOverBeforeItMayStart` | `goesBefore`: take 57 before walk 55 and before a started sleep 40; not before a listed action that is over before the take may start |
| `lessImportant_goesBehind_unlessItFitsBeforeOneThatHasNotStarted` | walk 55 behind flee 80; before a flee whose earliest start comes after the walk's latest start plus duration, but not if that flee has started |
| `asImportant_goesBefore_onlyANotStartedOne_thatIsNotOverBeforeItsLatestStart` | same priority: before a not started one, never before a started one, not before one that is over |
| `insertAction_putsTheLessImportantBehind_theMoreImportantBefore` | sleep 40, flee 80, walk 55, take 57 inserted in this order give flee, take, walk, sleep |
| `anActionIntoAnEmptyList_reportsItself` | the first action of an empty list reports the handler to the ActionMaster (`pollReported` of that second) |
| `anActionPlannedForLater_doesNotStartBeforeItsEarliestStart` | `chooseAction`: nothing before the earliest start, the action from then on |
| `theFirstActionWhoseStartHasCome_isChosen_evenBehindAMoreImportantOne` | a take 57 planned in 5 s stands first, the walk 55 behind it runs now; in 5 s the take |
| `anActionThatMissedItsStartWindow_expires_anInterruptedOneDoesNot` | a never started action past its latest start leaves the list and is counted; an interrupted one past its window stays and is chosen |
| `aMoreImportantActionOfTheSameTypeAndMode_replacesTheWaitingOne_anEqualOrLessImportantIsADuplicate` | chase (move.run 65) INSERTED, flight (move.run 80) REPLACED and alone in the list; another run of 80 or 65 DUPLICATE |
| `aStartedLessImportantOne_staysBehindTheMoreImportant` | an interrupted chase stays; the flight REPLACED goes before it |
| `inTheSameSecond_onlyTheInterruptingActionMayStart_andOnlyOnce` | `sameSecondGate`: GO_ON is none of the return codes; nothing ended yet NOACTION; the flight that has just interrupted the chase GO_ON; with the start used up, or for another action, ACTIONYETEXECUTED |
| `findAction_findsAnActionOfTheSameTypeAndMode_notAnother` | a look with other priority and times finds the listed look; a take finds nothing (before S1.4 it found the look) |

Routines stage 1, step S1.2 (2026-12-25): `insertAction` had a dangling else, so a less important new action went before a more important listed one (finding N1, read in the code), and an action into an empty list counted as index 1 and did not report itself (N2). The ordering is now the static `goesBefore`; the list is a `CopyOnWriteArrayList` (written by the ActionCreator thread, read by the ActionMaster thread). Step S1.3 (finding 2, N3, F2): `doActualAction` takes the action from `chooseAction(now)`: the first one whose earliest start has come or that has been started; never started actions past their latest start expire. Step S1.4 (finding 1, F1): `new SearchActionDescription(action)` searches by type and mode; before, it matched every action, so `setAction` put a new action only into an empty list.

- **Not checked:** a running or finished action and ending one by `requestStop()`, because starting an action needs a simulation object and the display; the old behaviour of N1 was not run as a test, only read.

- **Needs:** MariaDB: the tests that make an action are skipped without a database (2026-12-28).

### `ActionHandlerRoutineTest`

`src/test/java/org/socialworld/core/ActionHandlerRoutineTest.java`

| Test | Checks |
|---|---|
| `anOrder_waitsUntilItIsTaken_once` | `offerRoutine`, `hasRoutine`, `takeRoutine` |
| `aWaitingOrder_givesWayOnlyToAMoreImportantOne` | equal and lower priority are refused, a higher one replaces |
| `anOrder_doesNotGoIntoTheActionList` | the list stays empty |
| `animalsHaveRoutines_thingsDoNot` | a husky takes an order, an apple does not; null is refused |
| `aStep_goesIntoTheActionList_onceASecond_withTheValuesOfTheOrder` | mode, priority, intensity, duration, start window of 100 s; the next step not before the next second (S2.3) |
| `aStepOfAnOrderPushedAside_leavesTheList` | a more important order: the step that has not started goes, the new one is there (S2.3) |
| `aMoveWithATarget_goesToItsPlace_withoutAPlaceThereIsNoAction` | a position as target: the end of a journey; a target without a place gives no action (S2.4) |
| `aMoveToAThing_goesStraightThere_andIsNoJourney` | an object as target: its place is the goal, there is no end |
| `anOrderOfTheChainUnderWay_isRefused_alsoIfMoreImportant` | `acceptsRoutine` and `offerRoutine`; another chain is taken (S2.5) |
| `theMeal_startsWithWhatTheBeingHasInItsHands` | the chain Meal with a real inventory: from the hand into the mouth, then eating as long as the order says (S2.6); `isAtRoutine` while it waits and runs |
| `anOrderThatEndsEarly_isReportedWithTheBeingAndTheThing` | the line `ROUTINE_END` for an order whose window is over, with what is in the hands |
| `aFailedWalk_isReportedWithItsPlaces` | distance over the ground, height, and begin, aim and end of each walk |

- **Needs:** the database for the eight tests with steps (an action gets the `Simulation`); without it they skip themselves.
- **Not checked:** offering and taking at the same time from two threads; a running step that is pushed aside (starting an action needs the display).

### `EverydayChainsTest`

`src/test/java/org/socialworld/core/EverydayChainsTest.java`

Routines stage 2, S2.6 (2026-12-27). The actions change a map as the `InventoryCalculator` would change the inventory.

| Test | Checks |
|---|---|
| `foodFromTheBag_goesByTheHandIntoTheMouth_andIsEaten` | get, set to the mouth, eat |
| `foodInAHand_orInTheMouth_isTakenFromThere` | the steps before are left out |
| `fullHands_storeWhatFits` | the knife goes to the belt, the hammer stays in the hand |
| `whatFitsNowhere_isPutDown_andTakenAgainBeforeEating` | two hammers |
| `ifTheFoodCannotBeGot_theHammerIsTakenAgain_andTheMealFails` | three attempts, then the hammer comes back |
| `anAnimal_goesThere_andTakesTheFoodWithTheMouth` | FetchFood by mouth |
| `anAnimal_letsFallWhatItDoesNotEat_beforeItFetchesFood` | an ostrich with a sausage in the mouth (2026-12-28) |
| `foodInReach_needsNoWalk_aHumanTakesItWithTheHand` | FetchFood by hand |
| `foodThatIsGone_orFoodInTheHandAlready_endsTheChainAtOnce` | no action |
| `nothingIsPutDownForFoodInSight_onlyStored` | full hands: stored or failed |
| `takingWithoutEffect_isTriedThreeTimes` | then it has failed |
| `whoWasLedAwayBeforeTheGrip_goesThereAgain` | after a failed grip the chain looks anew where the food is |

- **Needs:** no database.
- **Not checked:** the events and the `InventoryCalculator` behind the actions; that is the run (S2.7).

### `RoutineRunnerTest`

`src/test/java/org/socialworld/core/RoutineRunnerTest.java`

Routines stage 2, S2.3 (2026-12-27): the runner carries out made up chains in a made up `RoutineWorld`, with given time and strings as objects.

| Test | Checks |
|---|---|
| `theStepsFollowInOrder_eachAfterTheEndOfTheOneBefore` | one action at a time, `done` at the end, `isBusy` meanwhile |
| `withoutAnOrder_nothingHappens` | no order, no action |
| `aJump_isTakenIfItsConditionHolds` | with and without the condition |
| `aLoop_endsAtItsMaximum_andThenTheStepHasFailed`, `aUsedUpLoop_canGoOnBehindIt` | a jump back at most n times, then the reaction to the failure (abort, skip) |
| `aRepeatedStep_isOneActionEach` | repeat 3 gives three actions |
| `theEffectOfAStep_mayComeLater_thenItHasSucceeded` | the condition is asked for up to 3 s after the end of the action |
| `aStepWithoutItsEffect_isTriedAgain_thenTheChainFails` | attempts, then `failed` with chain and mark |
| `anAbortedStep_failsAtOnce_andSkipsOrJumpsOnAsItSays` | no waiting after an abort; skip and jump |
| `aRoleBoundAtTheStep_isLookedForOnce_andKept`, `aFixedRole_comesFromTheOrder` | the two bindings; the condition isBound |
| `whatIsNotFound_orMakesNoAction_failsWithoutFurtherAttempts` | no object, or no action possible |
| `aCalledChain_runsInBetween_andItsFailureIsThatOfTheCall`, `aRoleOfTheCalledChain_startsAnewWithEveryCall` | building blocks |
| `aLostStep_leadsBackToTheReentry`, `aBlockedStep_waits_andStartsWhenTheWayIsFree` | the action never started, or an action of the same type and mode is there |
| `theBudgetOfSteps_andTheTimeOfTheChain_endIt`, `afterTheWindow_noStepBegins_butTheRunningOneEnds` | the ends `over` |
| `aMoreImportantOrder_pushesTheRunningOneAside_whichGoesOnAtItsReentry` | displacement and going on at the re-entry |
| `anOrderAsImportant_waitsUntilTheRunningOneHasEnded`, `onlyOneOrderWaitsAside_theLessImportantIsDropped` | one runs, one waits |
| `givingUp_endsAllOrders` | after an error |
| `aChainUnderWay_orPushedAside_isNotTakenAgain_anotherIs`, `aFailedChain_isNotTakenForAMinute` | `takes`: no second order of the same chain; 60 s after a failure (S2.5) |

- **Needs:** no database.
- **Not checked:** the runner in the running simulation (S2.7); a chain whose budget of time goes on after it was pushed aside.

### `RoutineCountsTest`

`src/test/java/org/socialworld/core/RoutineCountsTest.java`

Routines stage 2, S2.7 (2026-12-27).

| Test | Checks |
|---|---|
| `theLineShowsTheCountsOfTheMinute_andTheNextStartsAtZero` | every count once, the text of the line, the next minute is empty |

- **Needs:** no database.

### `ActionListCountsTest`

`src/test/java/org/socialworld/core/ActionListCountsTest.java`

Routines stage 1, step S1.5 (2026-12-25), F4: the single lines of the action list (`interrupt`, `continue after interrupt`, `reportBetterAction(): waitSeconds`) are behind `GlobalSwitches.OUTPUT_DEBUG_ACTION_LIST` (off); instead the ActionMaster writes one line per minute (`OUTPUT_DEBUG_ACTIONS`, on).

| Test | Checks |
|---|---|
| `theLineShowsTheCountsOfTheMinute_andTheNextStartsAtZero` | after 2 inserted, 2 expired takes (one behind a scream, one with nothing running and a gap of 4000 ms) and one of each other count the line of 15:08 reads them; the line of 15:09 has zeros and empty maps |

- **Not checked:** the places that count (ActionHandler, SimulationObject.setAction, the ACT) and the writing in `ActionMaster.nextSecond`; seen in the run.
- **Needs:** no database; static counters (the test empties them first).

### `ActionMasterTest`

`src/test/java/org/socialworld/core/ActionMasterTest.java`

Routines stage 1, step S1.1 (2026-12-25), finding 3 of the routines concept: priorities went to 256 and the matrix of reported handlers had no column for priority 0 (index 256 at length 256); since then priorities are 0..255 with 256 columns, `executeAction` read only that column, and the mark of a second was never cleared.

| Test | Checks |
|---|---|
| `everyPriorityHasAColumn_theHighestFirst_outsideIsBounded` | `indexOfPriority`: 255 → 0, 0 → 255, 57 before 40, -5 and 300 are bounded |
| `reportedHandlers_comeOutByPriority_priorityZeroToo_thenTheSecondIsEmpty` | three handlers reported with 0, 255 and 57 come out of `pollReported` as 255, 57, 0, then null |
| `aSecondOutsideTheMinute_hasNoHandler` | second 60 and -1 give null |

- **Not checked:** the thread loop of the ActionMaster and `executeHandler` (need actions with simulation objects).
- **Needs:** no database; uses the singleton ActionMaster (empties second 47 first).

### `MoveInterruptedTest`

`src/test/java/org/socialworld/core/MoveInterruptedTest.java`

Run of 2026-12-28: an ostrich went straight on for 3.4 km, because the last event of an interrupted move came after its stop. The test goes through `doActualAction`, with a human, its own handler and a display that shows nothing (set by reflection and put back).

| Test | Checks |
|---|---|
| `anInterruptedWalk_sendsNoLastEvent_andGoesOnInItsDirection_forTheTimeLeft` | a look interrupts after 2 of 6 s: no event, the walk stays in the list; after the look it goes on at once with 4 s left, the same direction, one event a second, then it is done |
| `aWalkStoppedFromOutside_sendsNoLastEvent_andDoesNotGoOn` | `requestStop`: done, no event, nothing left to do |
| `aWalkWhoseTimeRanOut_becauseSecondsWereSkipped_sendsNoLastEvent` | 3 s of duration, next calculation after 5 s |
| `onlyMoves_areLeftOut` | another action is still performed when it is interrupted |

- **Needs:** the database (an action gets the `Simulation`); without it the tests skip themselves.
- **Not checked:** the order of event and stop with the real threads.

### `ActionAbortTest`

`src/test/java/org/socialworld/core/ActionAbortTest.java`

An action aborts itself for a technical reason when it cannot be carried out (`AbstractAction.abort()`, 2026-12-16), e.g. eating or drinking with nothing fitting in the mouth: it is done at once and has no consequence of a finished action. An abort is not an interruption, which comes from the simulation and lets the action go on later. `ActionHandler.eatsUp` decides whether the end of an action eats up what is in the mouth. `ActionHandler.canBeInterrupted` (2026-12-21) decides whether the next action interrupts the running one: only if it has time left and is not done. Before, an aborted or stopped action kept its remaining time, was performed once more and marked as interrupted (seen in the run with the animals).

| Test | Checks |
|---|---|
| `anAbortedAction_isDone_andAborted_butNotInterrupted` | after `abort()` the action is done and aborted, not interrupted |
| `aFinishedAction_isNotAborted` | `setDone()` does not mark the action as aborted |
| `aFinishedMeal_eatsUp` | a done meal eats up |
| `anAbortedMeal_eatsUpNothing` | an aborted meal eats up nothing |
| `aRunningMeal_andOtherActions_eatUpNothing` | a meal still running and a finished drink eat up nothing |
| `anAbortedAction_withTimeLeft_cannotBeInterrupted` | an aborted say with 3 s left cannot be interrupted |
| `aStoppedAction_withTimeLeft_cannotBeInterrupted` | a walk stopped from outside (`setDone`) with 3 s left cannot be interrupted |
| `aRunningAction_withTimeLeft_canBeInterrupted_withoutTimeLeftNot` | a running walk with time left can be interrupted, without time left not |

- **Needs:** the database for all tests (an action gets the `Simulation` when it is created, and its creation reads the database); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-12-19).
- **Not checked:** the path through `doActualAction` itself (it needs a simulation object and the display); `ActionBodilyFunction.perform` aborting with an empty mouth; it needs an animal with its state and the object requester of a running simulation (checked in a run).

### `StartAnimalsTest`

`src/test/java/org/socialworld/core/StartAnimalsTest.java`

Animal plan B3 (2026-12-21): `StartCreation` creates the animals of a new world after the apples, `ANIMALS_PER_KIND` of each class in `START_ANIMALS`. Their composition, surface, colours and mass come from the catalogs like those of the items (B1).

| Test | Checks |
|---|---|
| `fiveOfEachOfTheFiveKinds` | five kinds (since animal plan E2.5, 2026-12-22 the chicken), five of each |
| `everyKind_isAnAnimalClass` | every class name is a subclass of `Animal` |
| `everyKind_hasItsLinesInTheFourCatalogs` | composition.csv, mass.csv, surface.csv and palette.csv read without problems and have a line for every kind |
| `everyKind_hasStartFood_thatShowsItsDiet` | animal plan E5 (2026-12-21): `START_FOOD` has one eatable class per kind; by diet.csv the husky eats sausage, the chihuahua ham, the stork dried fish, the ostrich does not eat sausage, the chicken eats bread (E2.5) |

- **Not checked:** the creation itself (it needs the database and the start of the simulation).
- **Needs:** no database.

### `SimulationStartTimeTest`

`src/test/java/org/socialworld/core/SimulationStartTimeTest.java`

The threads of the simulation start before the world is created and before the rule pools are read; `waitForStartTime` waits for second 0. Since 2026-12-14 it starts the run there only when `worldReady` is set (end of `startSimulation`); a second 0 during creating or loading postpones the start to the next full minute and prints that once. The decision is `Simulation.startsNow(second, worldReady)`. Since 2026-12-16 `startSimulation` prints one line when the world is ready (`Simulation.readyLine`): local time, how long the start took, and the full minute the run starts at.

| Test | Checks |
|---|---|
| `atSecond0_theRunStartsOnlyWhenTheWorldIsReady` | second 0: starts with a ready world, not without |
| `atAnyOtherSecond_theRunDoesNotStart` | seconds 1 .. 59: never, ready or not |
| `theReadyLine_namesTheTime_theDuration_andTheNextFullMinute` | ready 14:54:12.7 after a start at 14:53:45: 27 s, the run at 14:55:00 |
| `aWorldReadyAtSecond0_startsInThatMinute` | ready at 10:00:00.3: the run at 10:00:00 |
| `aStartOverMidnight_hasAPositiveDuration` | start 23:59:50, ready 00:00:20: 30 s, the run at 00:01:00 |

- **Not checked:** the waiting itself and the notice (thread and clock); a run started around second 40 with "Welt verwerfen" shows it (the test aid that waited for second 45 was removed 2026-12-16).
- **Needs:** no database.

### `FreeThingsTest`

`src/test/java/org/socialworld/core/FreeThingsTest.java`

Animal plan E3.4b (concept 3.5, 2026-12-25): the ObjectMaster counts the free things of the classes of swcat_food_growth (`FreeThings`), so `FoodGrowth` reads `freeCount` instead of going through all items. The ObjectMaster enters and removes; a change of a connection in `StateSimulationObject` only says "look again" (`ObjectMaster.connectionChanged`), the state is always read with `liesFree`. In the test that answer is a stand-in (a set of bound things).

| Test | Checks |
|---|---|
| `onlyTheWatchedClasses_areCounted_eachFreeOneOnce` | apple and herb watched: 2 apples, 1 herb; a knife, nothing and null are not counted |
| `bindingAndReleasing_changeTheCount_aRepeatedMessageChangesNothing` | an apple bound: 1 of 2 free, the same message again: still 1; released: 2 |
| `aBoundThing_thatIsEntered_isNotFree_andAWrongMessageChangesNothing` | entered while carried: 0; a message for a thing not entered, an unchanged one, null: still 0 |
| `aThingThatLeaves_isNoLongerCounted_freeOrBound` | a free and a carried apple leave: 0; removed twice or never entered: not below 0; a new one: 1 |

- **Not checked:** the messages from the real connection methods and the count in a run; that is the FOOD line in the run.
- **Needs:** no database.

### `FoodGrowthTest`

`src/test/java/org/socialworld/core/FoodGrowthTest.java`

Animal plan E3.3c (2026-12-23): `FoodGrowth` runs once a minute in the thread of the simulation (more often in test runs, `DEV_FOOD_GROWTHS_PER_MINUTE`). Per line of swcat_food_growth it counts the free pieces of the class (not carried, in no container) and lets `RuntimeCreation` create `toCreate(per minute, at most, free)` new ones; it prints `FOOD hh:mm: Apple +2 (77/150), …`.

| Test | Checks |
|---|---|
| `perMinute_asLongAsEnoughLackToTheMaximum` | 2 of 150 with none free: 2; 3 of 200 with 197 free: 3 |
| `onlyWhatLacks_closeToTheMaximum` | 3 of 200 with 199 free: 1 |
| `nothing_atOrAboveTheMaximum` | at 150 of 150 none; with 170 of 150 (catalog lowered) none, never negative |
| `growthNumber_changesOnceAMinute_orMoreOftenInTestRuns` | `DEV_FOOD_GROWTHS_PER_MINUTE` (2026-12-28): with 1 the number is the minute, with 10 it changes every 6 s; 0 counts as 1, more than 60 as 60 |

- **Not checked:** counting the free items and creating them (ObjectMaster, database); that is the run with the FOOD line.
- **Needs:** no database.

### `RuntimeCreationPlaceTest`

`src/test/java/org/socialworld/core/RuntimeCreationPlaceTest.java`

Since 2026-12-28 a thing that grows draws its place from the start positions without reserving it. Before, every place was given once per run, so after 799 things creating failed.

| Test | Checks |
|---|---|
| `thePlaces_areDrawnAgainAndAgain_fromAllStartPositions` | 20000 draws lie in -399 .. 399 and hit all 799 places |

- **Needs:** no database.
- **Not checked:** creating the thing at the place, its row in sw_object and setting it on the ground (database, ground); that is the run with the lines FOOD and INVENTORY take.

### `StartCatalogsTest`

`src/test/java/org/socialworld/core/StartCatalogsTest.java`

The simulation reads no catalog file (catalogs in the DB, K6, build plan C5, 2026-12-09): right after `WorldStart.decide`, `Simulation.startSimulation` asks `StartCatalogs.refusalInDatabase` and does not start if a needed `swcat_` table is empty or cannot be read. Creating needs `swcat_appearance`, `swcat_mass`, `swcat_bodybuild`, `swcat_startequipment` and, since M11 N3 (2026-12-15), `swcat_interpretation`, `swcat_eventsenses`, `swcat_materialknowledge`; loading only those valid always: `swcat_appearance`, `swcat_interpretation`, `swcat_eventsenses`.

| Test | Checks |
|---|---|
| `creatingNeedsAllEleven_loadingOnlyThoseValidAlways` | the two lists in their order; `swcat_diet` (animal plan E2, 2026-12-21), `swcat_predation` (E2.2, 2026-12-22) `swcat_food_growth` (E3.3b, 2026-12-23) and `swcat_food_smell` (T-6b, 2026-12-28) in both, they are read while the world runs |
| `allFilled_refusesNothing` | no refusal when every table has rows |
| `anEmptyNeededTable_refusesTheStart_withItsName` | empty swcat_mass: "Start refused: swcat_mass is empty. Press \"Kataloge in DB\" in the DCT." when creating, nothing when loading (it needs neither the mass nor the material knowledge) |
| `aTableThatCannotBeRead_refusesTheStart_also` | a count below 0: "… cannot be read …" |
| `theCatalogsOfTheRun_writeEveryProblem_andAnEmptyOneRefusesTheStart` | `problemLines` gives "CATALOG swcat_diet: …" per problem; `refusalOfRunCatalog` for an empty catalog names the first problem or "no entries"; a filled one with problems in single lines gives null |

- **Not checked:** the counting in the database (`refusalInDatabase`) and the refusal in the running start; that is a run with an empty table.
- **Needs:** no database.

### `RunningSavingTest`

`src/test/java/org/socialworld/core/RunningSavingTest.java`

Saving the running world (save concept V2b, 2026-11-30): `RunningSaving.save` stops the threads at the gate of the pause (`pauseAll`), collects the objects, saves them and lets the threads go on (`resumeAll`), also when saving failed. `Simulation.saveRunningWorld` uses it with `ObjectMaster.getAllSimulationObjects` and `WorldSaving.saveRunningWorld`. The test uses a thread of its own with the loop of the masters, an empty list of objects and `InMemoryWorldStore`.

| Test | Checks |
|---|---|
| `theObjectsAreCollectedAndSaved_whileTheThreadsStand_andThenTheyGoOn` | the rounds of the thread do not change between collecting and the end of saving; the line of saving with the seconds to stop and to save; the mark with the given `sim_time`; afterwards the thread counts on |
| `aThreadThatDoesNotStop_meansNothingIsSaved_andTheSavedWorldStays` | a thread that does not come to the gate: the objects are not even collected, the line says the saved world is unchanged, the other thread counts on |
| `savingThatFailsMidway_saysThereIsNoSavedWorld_andTheThreadsGoOn` | `sw_object` fails: not saved, the line says there is no saved world any more and the next start creates a new one (F13); the thread counts on |
| `anExceptionWhileSaving_isReported_andTheThreadsGoOn` | an exception while collecting: not saved, reported in the line, the thread counts on |

- **Needs:** no database.
- **Not checked:** `Simulation.saveRunningWorld` itself (the simulation would need its database and display) and saving the real objects into the tables; that comes with the run, V2d.

### `SocialWorldThreadPauseTest`

`src/test/java/org/socialworld/core/SocialWorldThreadPauseTest.java`

The gate of the pause (save concept V2a, 2026-11-30): every loop of a `SocialWorldThread` (the simulation, the four masters, the five calculators) calls `waitWhilePaused()` at the start of each round. `pauseAll(timeout)` closes the gate and waits until every started, living thread stands there; `resumeAll()` opens it. The test uses small threads of its own with the same kind of loop.

| Test | Checks |
|---|---|
| `pauseAll_stopsEveryLoopAtItsGate_andResumeAll_letsThemGoOn` | two threads: after `pauseAll` their rounds stand still for 50 ms; after `resumeAll` they count on |
| `aThreadThatDoesNotComeToTheGate_letsThePauseFail_andTheOthersGoOn` | a thread that waits elsewhere: `pauseAll(200)` gives false and opens the gate again, the other thread counts on |
| `aStoppedThread_isNotWaitedFor` | a thread stopped before the pause does not count |
| `aThreadOfTheSimulation_cannotPauseAll` | asked from a running `SocialWorldThread`, `pauseAll` gives false (it could never stand at the gate itself) |

- **Needs:** no database.
- **Not checked:** the real threads of the simulation at the gate (that comes with the run, V2d); `EventMaster` waits at most 100 ms for an event since V2a instead of without end.

### `StartLoadingTest`

`src/test/java/org/socialworld/core/StartLoadingTest.java`

Building and linking the loaded objects (save concept, steps 7c and 7d, 2026-11-30): `StartLoading.buildObjects` builds every object of a `LoadedWorld` with its saved ID and class (`ObjectMaster.loadSimulationObject`, the reduced `Load…` classes) and sets its values through its hidden object; `StartLoading.load` then links them on the rails of the start (`InventoryCalculator.startPutToInventory`, `startPutIntoContainer`, token core): the places first, then the contents of the containers, the outer ones first, and compares the offsets with the saved ones. The test creates objects as the start does (`ObjectMaster.createSimulationObject`) and equips them on the same rails (a human with a left shoe on the foot and a sack on the back, an apple in the sack), saves them into `InMemoryWorldStore`, reads them back (`WorldReading.read`), loads them anew and saves them again.

| Test | Checks |
|---|---|
| `createdObjects_savedReadBuiltAndLinkedAnew_saveTheSameRows` | a human (mass, active and passive velocity, chest, active move, attributes, matrix, types, inventory, images of the materials: linen 3 times, M11 N7), a left shoe, an apple and a sack: new instances of the same classes under the same IDs, 1 inventory, 2 items on places, 1 in a container, the console line in the form of the line of saving; saved again they give the same rows (object, position, attributes, the three type arrays, directions, inventory, item places with connection and offset, sides, material images; 3 rows, in the console line), except the active and passive velocity and the active move: not loaded (F11, V2b), counted in a note; `ObjectMaster.getAllSimulationObjects` holds the loaded objects, in the order of the IDs |
| `aClassThatIsNotOfTheType_isNotBuilt_andIsAProblem` | an item whose class is `Human`: not built, a problem (`WorldCheck` stops this before) |
| `aSavedOffsetThatIsNotTheOneOfThePlace_isAProblem` | the left shoe saved with the offset of the right foot: it is put on its place, but the offset is a problem (nothing is repaired) |
| `aHeldObjectThatIsNeitherOnAPlaceNorInAContainer_isAProblem` | the shoe carried in `sw_item_place` but on no place in `sw_inventory`: it is not linked, a problem (`WorldCheck` stops this before) |

- **Needs:** the database (the creation and the states read their tables); writes only into memory. The objects stay in the `ObjectMaster` of the test run.
- **Not checked:** the swstate_ values (composition and the others), which the states read themselves; loading the whole saved world of the database (that comes with the run, step 8, because the objects would stay in the `ObjectMaster` of the test run).

---

## Actions

### `ActionFurtherPropertiesTest`

`src/test/java/org/socialworld/actions/handle/ActionFurtherPropertiesTest.java`

Seen in a run (2026-12-25): no food reached the mouth, every take said "no item". The constructor of `AbstractAction` sets the further properties (`setFurtherProperties`), and a field initializer of the subclass ran after that and overwrote them with nothing. Since then `ActionEquip.item`/`inventoryPlace`, `ActionExamine.target`, `ActionHandle.target` and `ActionMove.end` have no initializer; their default comes in `setDefaults` after `super(...)`.

| Test | Checks |
|---|---|
| `takeItem_keepsTheItemAndTheHand_fromItsProperties` | an equip action from properties keeps the apple and the right hand |
| `takeItem_withoutItemOrHand_namesNothing_notNull` | without item and hand: NoSimulationObject and noWhere, not null |
| `look_keepsItsTarget_andACopyToo` | a look keeps its target, a copy too; without target: NoSimulationObject |

- **Not checked:** `ActionHandle` and `ActionMove` (same change, no own test); the run with takes.
- **Needs:** MariaDB: skipped without a database (2026-12-28).

### `InventoryMouthTest`

`src/test/java/org/socialworld/actions/handle/InventoryMouthTest.java`

- **Checks:** an inventory with an apple in the mouth answers `inventory_mouth` with a valid property of type `simulationObject`, not with `ValueProperty.getInvalid()` as before 2026-11-17. `ActionBodilyFunction` takes the item for eating and drinking from there, so nobody could eat or drink before.
- **Limit:** the apple itself is protected and only comes out of the property with a permitted token, as in `ActionBodilyFunction` through the `ObjectRequester`; that needs the running simulation. `StateInventory`, which passes the property on, is not tested.
- **Needs:** no database.

### `InventoryPlacesTest`

`src/test/java/org/socialworld/actions/handle/InventoryPlacesTest.java`

The inventory keeps one object per place since 2026-11-23 (inventory concept V1), on the places of `InventoryPlace`: hands, mouth, gloves, socks, shoes (the old indices 1..16 stay), head, upper body, legs, dress, three overgarment places (front, armour, cloak), neck, finger, three belt places, back and bag. `Inventory.fits` says what belongs on a place: clothes and jewellery by `IWearable` (the overgarment by its own place), the mouth by `IEatable` or `IDrinkable`, hands, belt and back by `ICarryable` and its `CarrySize`. `canPut` adds that the place is free and the dress rule; `put` and `remove` change the place.

| Test | Checks |
|---|---|
| `emptyPlaces_answerNoSimulationObject_notNull` | every empty place gives `NoSimulationObject` (F4; before, the hands were `null`), also as a valid property |
| `oldPlaceIndices_stayAsTheyWere` | left hand 1, right hand 2, mouth 3, glove 11, shoe 16; the highest index is 45 |
| `clothes_fitTheirPlaceOnly` | straw hat on the head, shirt on the upper body, trousers on the legs, dress on the dress place; nothing on a wrong place |
| `theSide_decidesLeftOrRight` | a shoe and a glove with a state fit the side set in it (`ItemSides.withSide`), not the other |
| `threeOvergarmentPlaces_apronMailAndCloakTogether` | apron, chain mail and cloak are worn at the same time; an apron is no cloak |
| `jewellery_ringAtTheFinger_amuletAndRosaryAtTheNeck` | ring at the finger, amulet and rosary at the neck, satchel as bag |
| `aDress_needsUpperBodyAndLegsFree_andBlocksThem` | no dress over a shirt; with a dress no shirt and no trousers |
| `aTakenPlace_takesNoSecondItem_untilRemoved` | a second item on a taken hand is refused; `remove` gives the item and then `NoSimulationObject` |
| `hands_takeEverythingCarryable_liquidsNeedAContainer` | knife, pitchfork, bread, stone and a shirt fit the hand; beer is not `ICarryable` and fits the mouth only; a knife does not fit the mouth |
| `belt_takesSmallThings_back_takesLargeOnes` | knife, purse and dagger at the belt, the (medium) hammer not; pitchfork, sack and shield on the back, the knife not |
| `exceptions_luteOnTheBack_swordAtTheBelt` | the medium lute on the back but not at the belt; the long sword at the belt and on the back |
| `theOldSetters_keepWorking` | straw hat, linen shirt, leather shoes and wool socks set with the old setters land on the new places (the test clothes are gone since 2026-11-24); `setLeftHand(null)` empties the hand |
| `holds_saysWhetherTheObjectLiesOnAPlace` | a knife is held after `put` and no longer after `remove`; `null` is never held |

- **Assumes:** the carry sizes of the item hierarchy (small by default: food, valuables, devotional and writing goods, parts of nature; medium: human crafted; large: weapons; exceptions in the classes).
- **Carrying (protection concept S2, 2026-11-24):** since then the state of the holder carries what lies on its places (`StateAnimal.putToInventory` and `removeFromInventory`, under the guard of the write access with the grant `inventory`); the Inventory only keeps the places. The old setters (`setCap` and so on) only set the place and carry nothing either.
- **Not checked:** `copyForProperty` (it needs a property protection from the running simulation); who puts items on the places (start equipment V3, InventoryCalculator V4); carrying by the state (it needs a holder with state and write access).
- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).

### `StartEquipmentTest`

`src/test/java/org/socialworld/actions/handle/StartEquipmentTest.java`

Where a piece of the start equipment goes (inventory concept V3, 2026-11-23): clothes, jewellery and the bag to their worn place (`chooseWornPlace`); items (`choosePlace`): the first food into the mouth, then by size: small to the belt and then the hands, medium to the hands, large to the hands and then the back.

| Test | Checks |
|---|---|
| `clothes_goToTheirPlace_theRightShoeToTheRightFoot` | the straw hat on the head, the shoe with the side right in its state on the right foot, the left one on the left |
| `chooseWornPlace_aPrototypeWithoutState_goesByTheGivenSide` | protection concept S3: a shoe, sock or glove without state goes to the place of the given side; without a side it finds none; a taken place gives noWhere |
| `moreClothesFirst_thenTheKitPieceForTheSamePlace_findsNoWornPlace` | after the fur cloak the cloak finds no worn place (with `choosePlace` it would go into a hand); after the hood the straw hat finds none |
| `theFirstFood_goesIntoTheMouth_theNextToTheBelt` | bread into the mouth, cheese to the belt |
| `smallToTheBelt_mediumToTheHands_largeToHandsAndBack` | smith: hammer and tongs in the hands, knife at the belt, a second hammer finds no place; knight: sword and shield in the hands, a second sword on the back |
| `jewelleryAndBag_toTheirPlace_purseAndCoinsToTheBelt` | ring at the finger, satchel as bag, purse and coins at the belt (with `choosePlace`, without containers) |
| `decide_liquidIntoItsContainer_coinsIntoThePurse_foodNotIntoThePurse` | `decide` (V5): beer into the jug, coins into the purse, a turnip into the basket (not into the jug or the purse) |
| `decide_withoutContainers_asBefore` | the first cake into the mouth; with only a purse the second cake goes to the belt; beer without a container finds nothing |

- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).

### `ContainerContentTest`

`src/test/java/org/socialworld/actions/handle/ContainerContentTest.java`

What fits into a container (inventory concept V5, 2026-11-23). The content lies inside its container (connection `inside`) and follows it, as carried objects follow their carrier. A liquid (drinkable, not carryable) fills an empty container for liquids; other things need `ICarryable` and take space by their carry size: small 300 ml, medium 2 l, large 15 l, together within the capacity, never together with a liquid.

| Test | Checks |
|---|---|
| `aLiquid_fillsAnEmptyContainerForLiquids_only` | beer into an empty jug, not into a jug with wine, water not into a sack |
| `noThingsTogetherWithALiquid` | no coins into a jug of beer |
| `space_bySize_withinTheCapacity` | space 300, 2000, 15000, 0 for a liquid; the purse holds one handful of coins, not two; the basket holds a hammer and bread, not a pitchfork on top of three hammers |
| `noContainer_notItself_notTwice` | a hammer holds nothing, the basket not itself, the same bread not twice |

- **Needs:** no database.

### `ActionAttackPercipientTest`

`src/test/java/org/socialworld/actions/attack/ActionAttackPercipientTest.java`

Since animal plan E2.1a (2026-12-22) `ActionAttack` sends an `EventToPercipient` like `ActionMove` (since E2.1b through `AbstractAction.addPercipientEvent`, the type from `EventType.percipientOf`), and the struck one goes into the event parameters as `event_target` (from `action_target` of the action, through the performer `Attack` and the blow lines of `Action2PerformerDescriptionPool`).

| Test | Checks |
|---|---|
| `everyBlow_hasThePercipientEventOfItsMode` | every mode of the types punch and useWeapon has its `percipient…` event of the same name |
| `otherModes_haveNoPercipientEventHere` | a move or a weapon mode under punch give `nothing` |
| `theEventParameters_ofABlow_nameTheStruckOne` | the parameter names of a punch and of a club blow contain `event_target` |
| `withoutATarget_theStruckOneIsTheNothingObject` | null gives the nothing object, a human stays itself |

- **Not checked:** `ActionAttack.perform` with a real actor (it needs the running simulation); which bystanders get the event (`EventMaster`).
- **Needs:** no database.

### `WeaponInHandTest`

`src/test/java/org/socialworld/actions/attack/WeaponInHandTest.java`

Since the start equipment (inventory V3) the hands hold tools and weapons, so `ActionAttack` (useWeapon) finds a real `IWeapon` in the hand and passes it as `event_weapon` (inventory concept V7, 2026-11-23). The blow itself (push, P3) is unchanged.

| Test | Checks |
|---|---|
| `f1_aRealWeapon_isNotNothing_NoIWeapon_is` | cudgel and knife are not nothing, `IWeapon.getObjectNothing()` is (F1: before the wrong way round) |
| `aClubBlow_takesTheRightHand_elseTheLeft` | the cudgel in the right hand before the knife in the left; the knife if the right hand holds bread; nothing if neither hand holds a weapon (before only the left hand was looked at) |

- **Not checked:** `ActionAttack.perform` with the hands of a real human (it needs the running simulation); the debug line `WEAPON` (`GlobalSwitches.OUTPUT_DEBUG_WEAPON`).
- **Needs:** no database.

### `ActionMoveVelocityTest`

`src/test/java/org/socialworld/actions/move/ActionMoveVelocityTest.java`

The move action keeps its velocity and gives every event a new `Move` with the current value (movement concept G2, step M5): v = v + a × Δt. The start velocity is the base speed of the mode (`ActionMode.getBaseSpeed`: sneak 500, walk 1400, run 4000, swim 700, fly 3000 mm/s) times the tempo factor intensity / 100, limited to 0.5..1.5 (numbers V1–V3, 2026-11-20).

| Test | Checks |
|---|---|
| `uniformMove_keepsItsVelocity` | without acceleration a walk at intensity 100 stays 1400 mm/s over 5 events |
| `acceleratedMove_growsByAccelerationTimesInterval` | 1400 with a = 1400 per second becomes 2800, then 4200 |
| `braking_isANegativeAcceleration` | 1000 with a = −250 over 2 s becomes 500 |
| `startVelocity_normalIntensity_isTheBaseSpeedOfTheMode` | at intensity 100 each move mode starts with its base speed |
| `startVelocity_scalesWithIntensity` | walk at 120 gives 1680, run at 80 gives 3200 |
| `startVelocity_tempoFactorIsLimited` | the factor stays in 0.5..1.5: walk at 23 gives 700, at 173 gives 2100, run at 0 gives 2000 |
| `startVelocity_noIntensity_isNormalTempo` | NaN as intensity counts as normal tempo (1400 for walk) |
| `startVelocity_nonMoveModes_isZero` | jump and non-move modes such as eat have speed 0 |

- **Not checked:** `ActionMove.perform` itself (start velocity at the first event, a new `Move` per event, the event carrying `move_velocity`), it needs a running simulation.

### `ActionMoveAbilityTest`

`src/test/java/org/socialworld/actions/move/ActionMoveAbilityTest.java`

A move action whose actor lacks the ability for the mode is aborted at its first performing (animal plan A2, 2026-12-21). `ActionMove.canMoveInMode` decides: walk, run, sneak and jump need `IRunning`, swim needs `ISwimming`, fly needs `IFlying`; other modes are not checked. `IRunning` is no longer part of every `Animal` (A1).

| Test | Checks |
|---|---|
| `human_walksRunsSneaksJumpsAndSwims_butDoesNotFly` | a human has legs and swims, but cannot fly |
| `husky_runs_butNeitherSwimsNorFlies` | the husky runs; swimming and flying are refused |
| `stork_runsAndFlies` | the stork walks and flies, but does not swim |
| `ostrich_runs_butDoesNotFly` | the ostrich runs, but cannot fly |
| `anItem_cannotMoveByItself` | an apple has no ability to move |
| `modesThatAreNoMoves_areNotChecked` | a mode that is no move (eat) is always allowed here |

- **Not checked:** the abort inside `ActionMove.perform` (it needs a running simulation).
- **Needs:** no database.

### `ActionMoveToEndTest`

`src/test/java/org/socialworld/actions/move/ActionMoveToEndTest.java`

Routines stage 2, S2.4 (2026-12-27), extension E4: a move with an end looks before every event where the next point is, goes there and is done at a distance of 1 m.

| Test | Checks |
|---|---|
| `everyModeOnTheGround_arrivesFromEveryDistance` | walk, run and sneak, three intensities, 0 to 20 m, end 1.5 m higher: calculated second by second |
| `theLastStep_goesNoFartherThanTheEnd` | `velocityUpTo` |
| `beforeTheGoal_aStepDoneTwice_doesNotGoPastIt` | `brakedVelocity`: at most half of the way left, full speed far away (2026-12-28) |
| `onTheGround_theDirectionHasNoHeight_inFlightItHas` | a z part would count as flying (finding N4) |
| `aWalkToAnEnd_goesTowardsIt_turnsAfterAPush_andIsDoneOnArrival` | the action with a human at three places; done, not aborted |
| `whoIsThereAlready_isDoneAtOnce` | no step needed |
| `aMoveWithADirectionOnly_keepsIt` | direction and velocity stay, the move does not end by itself |
| `aJourney_goesOverTheKnownPoints_oneAfterTheOther` | a path of three stages: each point in turn, done at the end, the path is told to the knowledge |
| `toSomethingInSight_itGoesStraight_withoutAskingForAPath` | the goal: no path is asked for |

- **Needs:** the database for the last five (state and `Simulation`); without it they skip themselves.
- **Not checked:** the delay between the event and the position step, water and steep ground on the way; that is the run (S2.7).

### `PathTest`

`src/test/java/org/socialworld/actions/move/PathTest.java`

| Test | Checks |
|---|---|
| `theEnd_isReachedFromOneMeterOn` | 1.1 m not, 1 m yes (before: the same search cell of 5 cm, finding 6) |
| `theHeight_countsOnlyInFlight` | `isReached` with and without height |
| `joinedPaths_haveTheMeetingPointOnce_andLeadToTheEndOfTheSecond` | `concat` (finding 5: it threw) |
| `knownPaths_takeNewPaths_alsoBesideGivenOnes` | `KnownPaths.addPath` (finding 4: it threw) |
| `thePool_takesACompletedPath` | `KnownPathsPool.addPath` runs through |

- **Needs:** no database.
- **Not checked:** finding a known way again (finding N2, stage 3).

### `ActionSayHumanOnlyTest`, `ActionHearHumanOnlyTest`, `ActionHandleHandsTest`

`src/test/java/org/socialworld/actions/say/ActionSayHumanOnlyTest.java`, `…/hear/ActionHearHumanOnlyTest.java`, `…/handle/ActionHandleHandsTest.java`

Animal plan B2 (2026-12-21): animals get the rules of the humans, so a rule may let an animal speak or use an item. `ActionSay`, `ActionHear` and `ActionHandle` cast to `Human`; they now abort instead. A talk (ask, answer) needs a human partner as well; saying something to the candidates does not.

| Test | Checks |
|---|---|
| `aHumanSpeaks_anAnimalNot` | `ActionSay.canSpeak`: human yes, husky and stork no |
| `aHumanHearsAHuman` | `ActionHear.canHearSentences`: a human hears a human |
| `anAnimalHearsNoSentences_andNobodyHearsSentencesOfAnAnimal` | no sentences for an animal listener, from an animal speaker or without a speaker |
| `theItemModes_needHands` | `ActionHandle.needsHands`: the five modes with items in the hands |
| `touchingPullingPushing_needNoHands` | hand, foot, pull and push need no human |

- **Not checked:** the abort inside the three `perform` methods (they need a running simulation).
- **Needs:** no database.

### `ActionModeTypeTest`

`src/test/java/org/socialworld/actions/ActionModeTypeTest.java`

Findings F1 to F3 of the action numbering concept (2026-12-16): every `ActionMode` names its `ActionType` in its constant, `maxIndex()` is computed, the value of `ActionType.ignore` holds the enum, and `ActionCreator.createAction` refuses a mode of another type.

| Test | Checks |
|---|---|
| `everyModeExceptIgnore_belongsToTheTypeOfItsDecade` | the named type is the type of index / 10 for every mode but ignore |
| `ignore_belongsToIgnore` | the mode ignore belongs to the type ignore (until 2026-12-16 its index 0 pointed to bodilyFunction) |
| `everyTypeExceptIgnore_hasAMode` | no action type without a mode |
| `maxIndex_isTheHighestIndexOfTheModes` | `maxIndex()` is the highest index of the constants |
| `valueOfAnUnknownType_holdsTheEnumIgnore` | `ActionType.getValue` with an unknown name or index gives a value whose object is `ActionType.ignore` (before: the string "ignore", a `ClassCastException` at the cast) |
| `modeOfAnotherType_givesNoAction` | type move with mode eat gives `ActionNothing` (with a line on the console) |

- **Needs:** the database for `modeOfAnotherType_givesNoAction` (an action gets the `Simulation` when it is created, and its creation reads the database); without it the test skips itself (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-12-19). The other tests run without database.
- **Not checked:** a fitting pair creating its action class; that needs the properties of a real action.

### `ActionChainTest`

`src/test/java/org/socialworld/actions/routine/ActionChainTest.java`

Routines stage 2, S2.1 (2026-12-27, `routinen_stufe2_bauplan.md`): `ActionChain` describes steps with roles instead of concrete objects; `ChainStep` is an action, a jump or the call of another chain. Building checks the chain and names all problems at once.

| Test | Checks |
|---|---|
| `aChain_keepsStepsMarksRolesAndBudget` | a chain in the shape of the meal B10: order, marks, END, role, budget, the parts of a step |
| `aBuiltChain_doesNotChangeWithItsBuilder` | later changes of the builders do not reach the built chain; the roles are unmodifiable |
| `theReentry_isTheNamedMark_elseTheStart` | re-entry at the named mark, else at step 0; an unknown mark is a problem |
| `aJumpBack_needsAMaximum` | a jump back (also to itself) without a maximum is a problem, with one it is not |
| `aJumpForward_orToTheEnd_needsNone` | jumps forward and to END need no maximum |
| `theWayAfterAFailure_goesForward` | after a failure only marks further on |
| `marks_areUniqueAndNameAStep` | a mark twice, without a step, named END, or unknown |
| `roles_haveToBeKnown` | thing, target and condition name only roles of the chain |
| `anAction_needsAModeAndFittingParts` | no mode or ignore, a place without an equip action, negative duration, no attempt, no repeat |
| `aCall_givesTheFixedRolesOfTheBlock` | the caller has the fixed roles of the called chain, of a fitting kind |
| `aBlockWithARoleOfItsOwn_canBeCalledWithoutIt` | roles bound at the step need not be given |
| `aChain_needsNameStepsAndBudget` | all three missing give three problems |
| `building_refusesWithAllProblems` | `IllegalArgumentException` with the name of the chain and every problem |
| `aCondition_takesARoleOnlyIfItsTestAsksForOne` | role and test fit together; turning a condition around |

- **Needs:** no database.
- **Not checked:** carrying out a chain; that is `RoutineRunnerTest`.

### `RoutineOrderTest`

`src/test/java/org/socialworld/actions/routine/RoutineOrderTest.java`

Routines stage 2, S2.2 (2026-12-27): `RoutineOrder` is immutable and fits its chain or is not made. The chains are made up, with strings and numbers as objects.

| Test | Checks |
|---|---|
| `anOrder_keepsItsParts` | chain, bound object, priority, intensity, duration, the end of the window |
| `theReentry_isThatOfTheOrder_elseThatOfTheChain` | a mark of its own goes before that of the chain; unknown marks and END are refused |
| `theFixedRoles_andOnlyThey_areBound_withTheRightKind` | missing, wrong kind, bound at the step, unknown |
| `aStepThatLastsAsLongAsTheOrder_needsADuration_alsoInACalledChain` | `DURATION_OF_ORDER` without a duration is refused, also one level down |
| `priorityIntensityAndWindow_areNeeded` | priority 0..`MAX_ACTION_PRIORITY`, intensity, window, a chain |

- **Needs:** no database.

---

## Objects

### `SimObjectsCompletelyImplemented`

`src/test/java/org/socialworld/objects/SimObjectsCompletelyImplemented.java`

| Test | Checks |
|---|---|
| `existsMappingToLexemIDHigherPart` | every `EnumBaseSimObj` has an entry in `Mapping_Base2LexemIDHigherPart` |
| `existsMappingToLexemIDLowerPart` | every element of `EnumMammal`, `EnumBird`, `EnumFood`, `EnumLiquid`, `EnumSolid`, `EnumAnimalPart`, `EnumPlantPart` (since 2026-11-23) and `EnumHumanCrafted` has an entry in its lower-part mapping |
| `everySimObjClass_HasEnumElem` | every subclass of `SimulationObject` has an enum entry (`GetEnumSimObjForClassName`); commented out until 2026-12-21, switched on again in animal plan C2 |
| `generatedLexemID_isUnique` | every subclass of `SimulationObject` has both lexeme parts (since C2 a missing one is a problem, before it was skipped), and no two get the same lexeme ID |
| `everyClassOfAFamily_hasAWord` | C2: every class named in `EnumBaseSimObj` and the eight family enums has a word, lower case and camel case; the four technical bird groups (`Columbaves`, `Coraciimorphae`, `Strisores`, `Suboscines`, bird concept 2.3) keep their placeholder in capitals |

- **Assumes:** the lexeme ID is `OFFSET_LEXEMID_NOUN_SIMOBJ + higher × RANGE_FOR_LOWER_VALUE + lower`. Classes where both parts are 0 are left out of the uniqueness check.
- **Left out:** the null objects (`NoSimulationObject` and its subclasses such as `IWeapon.NoIWeapon`); they stand for "no object", not for a kind.
- **Note:** the two class checks scan the classpath with ClassGraph; fewer than 100 classes found is a problem, so an empty scan cannot pass. The problems are listed in the assertion message.
- **`everyLevelWithoutAClass_hasAWordOrIsTechnical`** (C3e, 2026-12-21): every group and order (`LEXEMID_LOWERVALUE_…` with species 0) of the nine `Sogn…` classes is a class, has a word in `GroupingLevelWords.getAll()` or stands in `GroupingLevelWords.getTechnicalLevels()` (open containers, objects of worship, juggling). At least 50 levels must be found. When it was switched on it found the order of cats without a word; it got "cat".

### `GroupingNumberLayoutTest`

`src/test/java/org/socialworld/objects/GroupingNumberLayoutTest.java`

Since animal plan C6 (2026-12-21) a species may have its own number as "all ..." (all humans); `groupingNumbersAllSetAllOnesBelowTheirOwnLevel` allows it. Since animal plan C3 (2026-12-21) the constants are in the package `objects.grouping` (`GroupingNumber`, `GroupingPraefix`, `Sogn…`); the tests read them over `GroupingClasses.CLASSES`. The lower value of the lexeme ID (the suffix of a grouping number) since the renumbering of 2026-12: group in bits 12-15 (1..14), order in bits 8-11 (1..14), species in bits 0-7 (1..254), all three counted. In every field 0 means "any" and all ones mean "all". Until then the group had one bit each, the order bits 4-7, the species bits 0-3.

| Test | Checks |
|---|---|
| `lowerValueConstantsUseNoReservedAllValue` | no `LEXEMID_LOWERVALUE_…` constant uses an "all" value or has a level without the level above it |
| `concreteClassesSitOnTheSpeciesLevel` | every concrete class of the 8 enums has group, order and species; no lower value twice within an enum |
| `groupingNumbersAllSetAllOnesBelowTheirOwnLevel` | every `GROUPING_NUMBER_ALL_…` below the class sets its own levels and all ones below them |
| `membershipIsCheckedFieldByField` | the husky is in all dogs, not in all cats; accipitriformes are not in all falcons (bitwise they would be), falcons are in all raptors; several groups by an "or" of two checks |
| `groupingNumberAllLeadsToTheLexemOfItsLevel` | "all fruits" gives the lower value of fruit, "all caps" that of headwear, "all mammals" 0, a species stays itself |
| `makeLowerValueBuildsTheFields` | 1/1/1 is the apple, 5/1/2 the chihuahua, all "all" values give 0xFFFF |
| `enumsFindTheirConstantForAClassNameThatIsNotTheSameStringObject` | `getName` of the 8 enums compares with `equals`, not with `==` |
| `lexemsForLevelsWithoutClassDoNotCollide` | the entries of `GroupingLevelWords` are groups or orders, no lexeme ID twice (not shared with a class either), words in lower camel case; the same word for several lexemes is allowed |

- **Not checked:** the lexemes and words in the database (`sw_lexem`, `sw_word`) and the fallback of `getLexemForGroupingNumber` to the level above, both need loaded words.

### `BelongsToGroupTest`

`src/test/java/org/socialworld/objects/BelongsToGroupTest.java`

Membership of an object in the set of a grouping number (property `IsElem`), since 2026-12 one rule from the numbers alone: object kind, class, then group, order and species field by field. Until then only a few numbers were known, the rest always gave false or true.

| Test | Checks |
|---|---|
| `theLevelsAboveTheClass_kindAndUnionsOfKinds` | all objects, animals, items, animals and items, plants and items, gods |
| `theClassAndBelow_mammals` | human and husky in mammals, humanoids, peoples, humans, primates, dogs; neither in cats or bats; since C6 (2026-12-21) all humans is the species and differs from the order around it; since H1 (2026-12-22) the human is a humanoid (mammal group 1), no primate |
| `theClassAndBelow_items` | foods, fruits, liquids, clothes and headwear (`ALL_CAPS`) with members and non-members |
| `anOrderAndASpeciesWithoutConstant_areCheckedLikeAnyOtherNumber` | all berries and the single species apple, built with `makeLowerValue` |
| `severalClassBits_areAUnion` | one number for food and liquids together |
| `thePraefixOfAnObject_isTheReverseOfTheHigherLexemValue` | the praefix of food, mammal and human crafted; no simulation object is in no set, not even in all objects |

- **Assumes:** the objects are created without a state, so no database is needed.
- **Not checked:** the effect on the rules in `swpool_epd` (only the number of a set is checked, not a whole expression).

### `SimObjRegistryTest`

`src/test/java/org/socialworld/objects/statics/SimObjRegistryTest.java`

Animal plan C4 (2026-12-21): `SimObjRegistry` finds the family and the enum value of a class name once and keeps the answer; the four classes `GetEnumSimObjForClassName`, `GetLexemIDHigherPartFromMapping`, `GetLexemIDLowerPartFromMapping` and `GetWordStringFromMapping` ask it instead of going through nine enums each.

| Test | Checks |
|---|---|
| `everyEnumValue_isFoundInItsOwnFamily` | every value of the nine family enums (except `ignore`, more than 150) is found in its own family with itself as key |
| `unknownNames_giveTheOldAnswers` | `null`, `ignore` and an unknown name give no entry; the four `Get…` classes answer as before (`null`, no entry, no entry, `""`) |
| `theLexemParts_comeFromTheFamily` | the stork takes the higher value of the birds, its lower value and the word "stork"; `Mammal` from the base enum its own higher value and lower value 0 |
| `theAnswer_isKept` | the second question for the same name gives the same entry |

- **Note:** before the change a temporary probe compared all 188 class names (with empty, `null` and unknown ones) against the old chains from the last commit: no difference. The probe is not kept.

### `PredatorPreyTest`

`src/test/java/org/socialworld/objects/PredatorPreyTest.java`

Animal plan E2.2 (2026-12-22): `IPredator` and `IPrey` only say that a kind takes part in hunting; whom it hunts and how much stands in predation.csv (`PredationCatalogTest`). `preyShareOf` gives 0 for anything that is no `IPrey`, `fearShareOf` 0 for anything that is no `IPredator`, without asking the catalog.

| Test | Checks |
|---|---|
| `theDogHunts_theChickenIsHunted_theStorkNeither` | Husky and Dog `IPredator`, Chicken `IPrey`, Stork neither |
| `onlyAPreyIsWanted_andOnlyAPredatorFeared_withoutLookingIntoTheCatalog` | husky → stork and null 0; chicken fears stork and a string 0 |

- **Needs:** no database.
- **Not checked:** the shares from swcat_predation; that is the run.

### `AnimalAddOnStatesTest`

`src/test/java/org/socialworld/objects/AnimalAddOnStatesTest.java`

Animal plan B0 (2026-12-21): `Animal.getInitState` gives every animal and the human the six add-on states perceptible, appearance, composition, seer, body and inventory. Before, `Human` had its own list, the dogs only perceptible and seer, and the birds none (the stork could not even be created: `Animal` casts the result to `StateSeer`).

| Test | Checks |
|---|---|
| `everyAnimalAndTheHuman_getTheSixAddOnStates` | husky, chihuahua, stork, ostrich and human get an instance of each of the six states, none is the state nothing |
| `anUnknownState_isTheStateNothing` | a class name that is no add-on state gives `State.getObjectNothing()` |

- **Needs:** the database for the first test (every state reads its `CacheTableState…`); without it the test is skipped.

### `HumanoidTest`

`src/test/java/org/socialworld/objects/HumanoidTest.java`

Animal plan H1 (2026-12-22): the abstract class `Humanoid` (first called `Hominid`, renamed the same day) stands between `Mammal` and `Human` and holds what was the human's alone (talk, acquaintance, the colours of skin, hair, beard and eyes); its main state is `StateHumanoid` (renamed from `StateHuman`). The humanoids are the human-like beings that speak, not the apes: a mammal group of their own (group 1), not below `Primate`. Every humanoid is of the object type humanoid (the value `human` renamed, index 1 unchanged). Since H2 (2026-12-22) every humanoid is `ISpeaking` and attaches the add-on state `StateTalk`; the talks left `StateHumanoid`. Since H3 (2026-12-22) every humanoid is `ISocial` and attaches `StateAcquaintance`; the acquaintances left `StateHumanoid` too.

| Test | Checks |
|---|---|
| `humanoid_standsBetweenMammalAndHuman_notBelowPrimate_andIsAbstract` | `Humanoid` extends `Mammal`, `Human` extends `Humanoid` and is no `Primate`; `Humanoid` is abstract and marked `@ModifiedByDeveloper` |
| `talkAndAcquaintance_areThoseOfTheHumanoid_notOfTheHuman` | `getSentence` (partner `ISpeaking` since H2) and `getAcquaintance` (partner `ISocial` since H3) are declared in `Humanoid`, not in `Human`; `StateHumanoid` extends `StateAnimal` |
| `aHuman_isOfTheTypeHumanoid` | a new human is of the type `SimulationObject_Type.humanoid` (called `human` until H1, index 1 unchanged) |
| `everyHumanoid_speaks_andTheTalksAreNoLongerInStateHumanoid` | `Humanoid` is `ISpeaking`; `StateHumanoid` has no `talks`, `lastSaidSentence`, `findSentence`, `addSentence` any longer |
| `everyHumanoid_isSocial_andTheAcquaintancesAreNoLongerInStateHumanoid` | `Humanoid` is `ISocial`; `StateHumanoid` has no `acquaintance`, `getAcquaintance`, `addAcquaintance` any longer; `getInitState` gives a `StateAcquaintance` |
| `aHumanoid_attachesTheAddOnStateTalk` | `Humanoid` declares `createAddOnStates`; `getInitState` gives a `StateTalk` (not `createAddOnStates()` itself: the other add-ons read their tables, CI has no database) |

### `StateTalkTest`

`src/test/java/org/socialworld/objects/StateTalkTest.java`

Animal plan H2 (2026-12-22): the talks of a being that speaks are in the add-on state `StateTalk` (no table, talks are not saved). Only `StateAnimal` writes into it, after its guard check; the tests in the same package call the package-private methods.

| Test | Checks |
|---|---|
| `stateTalk_isAnAddOnState_withItsOwnPropertyName` | property name `stateTalk`, parent of `stateTalk_lastSaidSentence`; object nothing |
| `lastSaidSentence_isKept_andGivenAsACopy` | the sentence said last is given back; as property it is a string |
| `aSentenceOfThePartner_goesIntoTheTalkWithThatPartner` | with two talks, a question of partner B lands in B's talk and is found there |
| `aSentenceOfAnUnknownPartner_startsATalkOfItsOwn` | a sentence of a partner without talk starts a new talk with him (before 2026-12-22 it went into the first talk, another partner's) |
| `withoutTalks_orWithoutSentence_thereIsNull_noException` | nothing said yet, no talk, no sentence: null (before: exceptions from `new String(null)` and `talks.get(0)`); an answer without partner and talks goes nowhere |
| `aSentenceOfThePartner_isNoQuestion_andAPlannedSentenceGoesIntoItsListOnly` | `Talk.addSentence` puts each type into its own list only (before 2026-12-22 the switch had no break) |

### `StateAcquaintanceTest`

`src/test/java/org/socialworld/objects/StateAcquaintanceTest.java`

Animal plan H3 (2026-12-22): the acquaintances of a social being are in the add-on state `StateAcquaintance` (no table, acquaintances are not saved). Only `StateAnimal` writes into it, after its guard check.

| Test | Checks |
|---|---|
| `stateAcquaintance_isAnAddOnState_withItsOwnPropertyName` | property name `stateAcquaintance`; object nothing |
| `anAcquaintance_isFoundForItsPartner_asACopy` | of two acquaintances the one with partner B is found, as a copy (before 2026-12-22 the first add threw: `|` instead of `||` in `AcquaintancePool`) |
| `anUnknownPartner_givesNull_noException` | unknown partner: null from the state and from the pool (before: exceptions at the empty places and at the copy of null) |

### `ClothesCatalogTest`

`src/test/java/org/socialworld/objects/concrete/clothes/ClothesCatalogTest.java`

The concrete clothes of the item hierarchy (2026-11-23): 9 caps, 4 shirts, 2 trousers, 2 dresses, 5 overgarments, 4 shoes, 1 sock, 2 gloves, 1 neckerchief. Since 2026-11-25 (item class or composition, step 1) Cap, Shirt, Shoe, Sock, Glove and Dress are concrete themselves and stand for the ordinary piece; WoolCap, LinenShirt, LinenDress, LeatherShoe, WoolSock and LeatherGlove are gone, WoolTunic is called Tunic. In step 2 StrawHat and FeltHat became Hat, in step 3 SilkShirt, FineDress, LeatherApron and FurCloak became Shirt, Dress, Apron and Cloak of that material (their value and protection are gone until they come from the material). The material comes from the composition. In step 4 nine new clothes came: coif, crown and wreath (caps), doublet (shirt), gambeson and tabard (overgarments), gauntlet (glove), clogs (shoe) and the neckerchief, a kind of its own (the order neckwear) worn at the neck.

| Test | Checks |
|---|---|
| `all30_areCreatedWithoutDatabase` | every class has a constructor without arguments and is `IWearable` |
| `eachOne_saysExactlyOnePlace` | of cap, shirt, trousers, dress, overgarment, shoe, sock, glove, neck, finger and bag exactly one is true (neck and finger instead of "jewellery" since 2026-11-25: the neckerchief is at the neck but no jewellery) (each piece with a state and the side left) |
| `lexemLowerValue_isUniqueAndJustAboveItsKind` | `GetLexemIDLowerPartFromMapping` gives a species (1..254) in the order of the kind (headwear, upper body, ...); the six concrete kinds (cap, shirt, shoe, sock, glove, dress) are species 1 of their order (since the renumbering of 2026-12), no value twice |
| `side_isAPropertyOfTheState_noneUntilSet` | without state shoe, sock and glove are neither left nor right; with the side in the state (S3) they are on that side |
| `abilities_asInTheCatalogue` | helmet, chain mail and glove `IProtective`, beret and chain mail `IValuable`, since 2026-11-26 also cloak, dress and shirt (the value comes from the material), habit `ISacred`, shirt not `IProtective`; since 2026-11-26 cap, glove, crown and gauntlet are `IBurnable` (whether they burn comes from the material, see `ItemBurningFromMaterialTest`); crown `IValuable`, gauntlet without composition protecting 0 (since 2026-11-26 the protection comes from the material; gauntlet above glove is in `ItemProtectionFromMaterialTest`), gambeson `IProtective` and burnable, the neckerchief no jewellery |

- **Assumes:** the catalogue of the item hierarchy concept; the ability values are constants in the classes.
- **Not checked:** creating clothes in the running simulation (states, position), it needs the database.
- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).


### `ToolsAndWeaponsCatalogTest`

`src/test/java/org/socialworld/objects/concrete/tools/ToolsAndWeaponsCatalogTest.java`

The 29 tools and 7 weapons of the item hierarchy (2026-11-23). Since the renumbering of 2026-12 the purposes of the tools are orders (field, craft, textile, herding, household, light, travel), and the weapons have orders too (blunt, blades, polearms, ranged, shields); orders have no classes.

| Test | Checks |
|---|---|
| `all36_areCreatedWithoutDatabase` | every class has a constructor without arguments; tools are `Tool`, weapons are `Weapon` |
| `lexemLowerValue_isUniqueAndInItsLevel` | the lower lexeme value is a species (1..254) in its order, no value twice |
| `everyWeaponIsAnIWeapon_andToolsCanBeOneToo` | every `Weapon` is `IWeapon`; the knife is `IWeapon` without being a `Weapon`; the axe also cuts and can be thrown; the needle is no weapon |
| `weaponProperties_existForAllFourBlows_andCuttersHaveAnEdge` | every `IWeapon` gives stab, club, stroke and backhand properties with hardness and sharpness 0..100; cutting ones have a sharp edge for the stroke (since 2026-11-27 without mass > 0: the mass is that of the object itself, mass concept D9, see `SimulationObjectMassTest` and `MassCatalogTest`) |
| `otherAbilities_asInTheCatalogue` | shovel and pickaxe dig, lantern and candle give light (the candle less far), the horn can be played, the shield protects, both swords are worth 0 without a composition (the value comes from the material since 2026-11-26; the order of the swords is in `ItemValueFromMaterialTest`) |

- **Assumes:** the catalogue of the item hierarchy concept; the ability values are constants in the classes.
- **Not checked:** using a weapon in `ActionAttack` (needs the inventory and the running simulation).

### `CarriedConnectionTest`

`src/test/java/org/socialworld/objects/connections/CarriedConnectionTest.java`

The connections of `objects/connections` (from 2023, unused until 2026-11-23) carry the relation carrier → carried: a master/slave connection of the new type `carried` with the offset of the carried object. Each side keeps the connection in its `ConnectionList` (since 2026-11-23 a `CopyOnWriteArrayList`, read by the PositionCalculator while connections are made).

| Test | Checks |
|---|---|
| `aConnectionWithoutOffset_hasTheZeroVector` | a new connection has the 0 vector as offset |
| `theOffset_isACopy` | changing the vector afterwards does not change the offset |
| `theCarried_findsItsCarrier_theCarrierFindsWhatItCarries` | the carried finds the connection to its master, the carrier finds the carried as slave, other types give nothing; after release the carried has no carrier |

- **Assumes:** objects without a state; the connection is put into both lists by hand, as `connectAsMasterTo` does through `addConnection`.
- **Not checked:** `SimulationObject.carry`, `releaseCarried` and the connecting by the inventory (they need states and write access).

### `LiquidStatesTest`

`src/test/java/org/socialworld/objects/concrete/eatable/LiquidStatesTest.java`

| Test | Checks |
|---|---|
| `water_givesTheThreeStates` | `Liquid.getInitState` gives StatePerceptible, StateAppearance and StateComposition (2026-11-23; before NoState, which `SimulationObject.createAddOnStates` cannot cast, so creating water, beer or wine failed) |

- **Needs:** a reachable database, it only reads: the base constructor calls `init()`, and `StateAppearance.init` loads `CacheTableStateAppearance` from MariaDB. Without a database it is skipped (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24, after it failed on GitHub CI with a NullPointerException).


### `StateAppearanceSurfaceTest`

`src/test/java/org/socialworld/objects/concrete/StateAppearanceSurfaceTest.java`

The surface of `StateAppearance` (appearance and features concept A2, A7c, build plan B2.6, 2026-12-09). The state holds the surface set (saved in `swstate_appearance.surface_set_id`, read in `init`) and the features derived from it with the table of the appearance (since 2026-12-09 from `swcat_appearance`, catalogs in the DB C3) (`AppearanceFeatures.of(MaterialSet, …)`, not saved). The simulation sets the set of a new instance through `HiddenSimulationObject.setSomething` and the private `setSurfaceSet`, like `StateComposition.setMaterialSet`. New property names: `stateAppearance_surfaceSet` (1105051), per feature `stateAppearance_<feature>Set` (1105061 ..) and `stateAppearance_main<Feature>` (1105071 ..); the brightness (1105062, 1105072) follows with the colours (B3). The state is built by its private constructor, as the object nothing is.

| Test | Checks |
|---|---|
| `theStateAppearance_hasThePrivateSetter_thatTheSimulationCalls` | exactly one `setSurfaceSet(MaterialSet)`, private |
| `theSetter_leavesTheSharedObjectNothingAlone` | setting iron on the object nothing changes nothing; it has no main hardness |
| `theFeatures_followTheSurfaceSet_andAreReadByTheirNames` | linen 60 + wool 40: surface set, main gloss, main hardness soft, smell set; then iron: main hardness hard |
| `everyFeatureButTheBrightness_hasASetAndAMainValue` | the 14 names belong to `stateAppearance`; no name for the brightness yet |

- **Needs:** for `theFeatures_followTheSurfaceSet_andAreReadByTheirNames` a filled `swcat_appearance` (skips otherwise, `assumeTablesAreFilled`); the other tests no database.


### `StateAppearanceKnowledgeTest`

`src/test/java/org/socialworld/objects/concrete/StateAppearanceKnowledgeTest.java`

What `StateAppearance` tells the perception about itself (appearance build plan B4.2, F1, 2026-12-14): the criteria colour and the eight features, and in its meta information the main value of every feature with the class of its enum, so that a path of the PCT can end on it.

| Test | Checks |
|---|---|
| `theStateReportsTheColourAndTheEightFeatures` | `getResultingKFCs` holds colour and gloss .. smell, not material |
| `theMetaInformation_namesTheMainValueOfEveryFeature_withTheClassOfItsEnum` | `Gloss stateAppearance_mainGloss` … `Smell stateAppearance_mainSmell`; no entry ends on a set (F1) |
| `animalsItemsAndTheInventory_reportTheFeaturesToo_soThatThePathSearchEntersThem` | B4.3 (F2): `Animal`, `Item` and `StateInventory` report gloss .. smell besides their colour and material |
| `theMainColour_staysAMethodOfTheState` | the method `getMainColour` of class `Colour` stays in the method meta information |

- **Needs:** no database.
### `AllItemsInitStateTest`

`src/test/java/org/socialworld/objects/concrete/AllItemsInitStateTest.java`

Every concrete item gets its initial states (2026-11-24). Most classes do not override `getInitState`, they take it from their group (`HumanCrafted`, `Food`, `Liquid`, `Solid`, `PlantPart`, `AnimalPart`). `SimulationObject.createAddOnStates` casts what `getInitState` gives, so a class that gave NoState would throw a ClassCastException when it is created. The classes are found in the package `objects.concrete` (in every class directory of it, by the helper `ConcreteItemClasses` in the test sources), so a new class is checked without being listed.

| Test | Checks |
|---|---|
| `allConcreteItems_areFound_asManyAsCompositionCsvNames` | the search finds exactly as many classes as composition.csv names item classes (by hand, the animals left aside since 2026-12-21), more than 90; classes named Test… are not counted. guards against an empty search that would let the other two pass. Until 2026-11-25 a fixed "at least 104", which the merges of the clothes changed |
| `everyConcreteItem_givesTheThreeStates_andFoodTheEatableToo` | StatePerceptible, StateAppearance, StateComposition for every class, StateEatable for food |
| `everyConcreteItem_canBeCreatedWithItsState` | `new WriteAccessToItem(item, new StateItem())` as in `CreateItem`, without exception |

- **Found 2026-11-24:** `Banana` had its own `getInitState` (TODO stub from 2023) that gave NoState; the override was removed, Banana takes the states of `Food` now.
- **Needs:** the database for the last two (the states read their `CacheTableState…`); without it they skip themselves.
### `ContainersAndGoodsCatalogTest`

`src/test/java/org/socialworld/objects/concrete/containers/ContainersAndGoodsCatalogTest.java`

The 11 containers and the 13 other human crafted goods of the item hierarchy (2026-11-23; quiver and signet ring since 2026-11-25): 3 valuables, 3 devotional, 3 writing, 4 pastime. Each class is a species in an order of its group (container, valuable, devotional, writing, pastime; numbers since 2026-12).

| Test | Checks |
|---|---|
| `all24_areCreatedWithoutDatabase` | every class has a constructor without arguments |
| `lexemLowerValue_isUniqueAndInItsGroup` | the lower lexeme value is a species (1..254) in its group, no value twice |
| `everyContainer_holdsSomething` | every `Container` has a capacity > 0; jug and waterskin hold liquids, sack, purse and quiver do not; the quiver may go on the back like the lute |
| `jewelleryAndBag_areWornWithoutAClothesPlace` | ring, signet ring, rosary and amulet are jewellery and no clothes place, the satchel is a bag, the relic is not worn |
| `abilities_asInTheCatalogue` | coins valuable and countable, relic holier than the amulet, book readable and longer than the scroll, quill writes, lute and flute can be played, dice and jug can be thrown |

- **Assumes:** the catalogue of the item hierarchy concept; the ability values are constants in the classes.
- **Not checked:** what a container holds, it comes with the inventory.

### `FoodAndDrinksCatalogTest`

`src/test/java/org/socialworld/objects/concrete/eatable/FoodAndDrinksCatalogTest.java`

The 21 kinds of food and the 2 drinks of the item hierarchy (2026-11-23; five kinds of berries since 2026-12): berries, strawberry, raspberry, blackberry, bilberry, elderberry (fruit), turnip, onion, root (veggie), sausage, ham (meat), dried fish (fish), bread, cake (bakery), cheese (dairy), honey (sweets); grubs, earthworms, grain, grass tuft, carrion (forage, 2026-12-28); beer and wine (liquid, in `eatable/liquids/`). Each class is a species in an order of its group (numbers since 2026-12).

| Test | Checks |
|---|---|
| `all23_areCreatedWithoutDatabase_foodIsEatable_drinksAreDrinkable` | every class has a constructor without arguments; food is `Food` and `IEatable`, drinks are `IDrinkable` and no `Food` |
| `lexemLowerValue_isUniqueAndInItsGroup` | the lower lexeme value is a species (1..254) in its group or order; unique together with the higher part (food 45 and liquid 41 count independently) |
| `foodValues_areInRange` | consistence and firmness of every food lie in 0..100 |
| `perishable_allFoodButHoney` | every food except honey is `IPerishable` with a shelf life > 0; bread keeps shorter than dried fish |
| `otherAbilities_asInTheCatalogue` | berries countable, turnip throwable, honey healing and valuable, wine valuable, beer perishable |

- **Assumes:** the catalogue of the item hierarchy concept; the ability values are constants in the classes.
- **Not checked:** nutrient and taste set (they come from `StateEatable`, i.e. from the database; the drinks give `null` as water does).

### `ContainerAccessTest`

`src/test/java/org/socialworld/objects/ContainerAccessTest.java`

Only the rail inventory writes the contents of a container (protection concept S2, 2026-11-24): `SimulationObject.putInside(token, content)` and `takeOut(token, content)` need a valid token of the cluster `inventory`. Where the container lies (carried, on the ground, in reach) is decided by the InventoryCalculator, not by the protection. The objects in the test have no state; the check of the token comes first.

| Test | Checks |
|---|---|
| `putInside_withoutATokenOfTheClusterInventory_isRefused` | no token, attributeArray, position, core and an invalid inventory token: nothing goes into the sack |
| `takeOut_withoutATokenOfTheClusterInventory_isRefused` | no token, attributeArray and an invalid inventory token: nothing comes out |

- **Not checked:** putting in and taking out with the valid token (it needs objects with state and connections, see `ContainerContentTest` for what fits).
- **Needs:** no database.

### `ReadConnectionsTest`

`src/test/java/org/socialworld/objects/ReadConnectionsTest.java`

P5 (2026-11-24): what an object carries, holds or is carried by is read only with a token: `isCarried(token)`, `getCarrier(token)`, `isInside(token)`, `getContents(token)` on `SimulationObject`. The cluster `inventory` gets all four answers, the cluster `act` (Action Creation Tool) only `isCarried` and `getContents`; any other token, an invalid one or none gets false, NoSimulationObject or an empty list. The versions without token are package-private for `SimulationObject` itself. A sack and a bread get a state through their write access, the bread is put inside.

| Test | Checks |
|---|---|
| `theClusterInventory_getsAllFourAnswers` | the bread is carried, its carrier is the sack, it is inside, the sack contains it |
| `theClusterAct_seesWhetherItIsFree_andWhatIsInside_notMore` | act gets isCarried and getContents; getCarrier and isInside give the neutral answer |
| `theClusterVisualize_seesOnlyWhatIsInside` | since the inventory window (2026-11-24) visualize gets getContents; isCarried, getCarrier and isInside give the neutral answer |
| `anotherCluster_anInvalidToken_orNone_getTheNeutralAnswer` | position, an invalid inventory token and null: false, nothing, empty |
| `theListOfContents_isACopy` | clearing the returned list changes nothing in the sack |

- **Not checked:** the callers with their real tokens (InventoryCalculator, ACT); a wrong token would show as wrong behaviour in a run (e.g. `take` taking a carried item).
- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).

### `SaveDataTest`

`src/test/java/org/socialworld/objects/SaveDataTest.java`

Saving the world turned round (save concept D10, step 4, 2026-11-30): nobody reads the protected data of an object from outside; `SimulationObject.save(token, toTarget)` writes who the object is, and the state classes add their part (`StateSimulationObject`, then `StateAnimal` or `StateItem`). Only a valid token of the cluster `persistence` opens the way. The target in the tests (`RecordingSaveData`, test sources) keeps every call as a line.

| Test | Checks |
|---|---|
| `aHuman_writesItsObject_stateAndAnimalPart_andItsInventoryPlaces` | first the object line (ID, type, class), then position, mass and volume, state2act, the influence types, the active velocity, the chest direction, 9 attributes, the matrix by its func_id (0 for a test matrix, D14), the knife on the right hand; no holder, no side; the knife: held by the human (carried, offset −300 mm), side none, no attributes, no matrix, no inventory, no unset direction |
| `anItemInAContainer_isHeldInside_andAPairPieceWritesItsSide` | the bread is held by the sack (inside), the sack by nobody; a left shoe writes its side, without a position none is written |
| `anyOtherToken_anInvalidOne_noneOrNoTarget_writeNothing` | inventory, visualize, total, an invalid persistence token and null give false; no target gives false; nothing is written |
| `theArrays_areCopies_theTargetCannotWriteIntoTheState` | changing the received reaction types does not change what the next save writes |

- **Not checked:** the view direction (it lies in `StateSeer`, saved in `swstate_seer`); the real token from `datasource.world` (the tests use their own with the cluster persistence, as the other token tests do).
- **Needs:** the database for creating the states (`CacheTableState…`); without it the tests skip themselves (`DatabaseAssumptions`).

### `OwnActionHandlerTest`

`src/test/java/org/socialworld/objects/OwnActionHandlerTest.java`

P2 (2026-11-24): `Animal.eatUp(ActionHandler)` and `SimulationObject.stopActiveMove(ActionHandler)` work only with the own action handler of the object (`isMyActionHandler`, the check `doAction` makes since 2019). The ActionHandler hands in itself.

| Test | Checks |
|---|---|
| `noHandler_orAForeignOne_isNotTheOwn` | `null` and the handler of another human are not the own handler |
| `eatUp_withoutTheOwnHandler_leavesTheBreadInTheMouth` | `eatUp(null)` and `eatUp` with a foreign handler: the bread stays in the mouth |

- **Not checked:** `eatUp` and `stopActiveMove` with the own handler (it is private to the object; the ActionHandler calls them in the running simulation).
- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).

### `SetRoutineTest`

`src/test/java/org/socialworld/objects/SetRoutineTest.java`

| Test | Checks |
|---|---|
| `withTheGrantAction_theOrderArrives` | `HiddenSimulationObject.setRoutine` returns success and `hasRoutine` is true |
| `withoutTheGrant_orWithAForeignGuard_itDoesNot` | the grant position gives the code for no grant; no guard or that of another human changes nothing |
| `onlyTheClusterAction_getsAnAnswer` | another cluster, an invalid token and null get false, for `hasRoutine` and `acceptsRoutine` |

- **Needs:** the database (a state reads it when it is created); without it the tests skip themselves.

### `RememberFoodPlaceTest`

`src/test/java/org/socialworld/objects/RememberFoodPlaceTest.java`

| Test | Checks |
|---|---|
| `onlyWithTheGrant_onlyTheClusterActionReadsIt` | `rememberFoodPlace` and `searchFoodFrom` need the grant foodPlaces; other clusters, an invalid token and null see no place; four visits in vain and it is forgotten |

- **Needs:** the database (a state reads it when it is created); without it the test skips itself.

### `NoticeSmellTest`

`src/test/java/org/socialworld/objects/NoticeSmellTest.java`

| Test | Checks |
|---|---|
| `onlyWithTheGrant_theStrongerStays_onlyTheClusterActionReadsIt` | `HiddenAnimal.noticeSmell` with the grant knowledge gives the code for no grant and changes nothing; with smell the nearer of two sources stays; another cluster, an invalid token and null get `null` |

- **Needs:** the database (a state reads it when it is created); without it the test skips itself.

### `LeaveSimulationTest`

`src/test/java/org/socialworld/objects/LeaveSimulationTest.java`

O1 (2026-11-24): `SimulationObject.leaveSimulation(token)`, called by `ObjectMaster.removeSimulationObject` before the object leaves the lists. The carrier or container lets go of the object (`letGoOf`, with its own guard; an animal frees the inventory places it lies on), and the object releases all its own connections; what it carries or holds stays where it is. Only with the right to remove (for now a valid token of the cluster inventory). The objects get a state through their write access, without the database.

| Test | Checks |
|---|---|
| `theContentLeaves_theContainerForgetsIt` | bread inside a sack leaves: the sack has no contents, the bread is not inside |
| `theContainerLeaves_theContentStaysAndIsFree` | the sack leaves: the bread is no longer inside and has no carrier |
| `aCarriedItemLeaves_thePlaceOfTheCarrierIsFree` | a knife in the right hand of a human leaves: it is not carried, the right hand takes another knife |
| `withoutTheRightToRemove_nothingChanges` | no token, position, an invalid inventory token: refused, the bread stays in the sack |
| `whatHasLeft_doesNotLieFree_andNobodyGetsItAnyMore` | `isGone`: not free, a container does not take it |

- **Not checked:** the ObjectMaster part (lists, position search), it needs the running simulation; the carrier's list of carried objects directly (not readable from outside, the free place shows it).
- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).

### `ItemSideTest`

`src/test/java/org/socialworld/objects/ItemSideTest.java`

The side (none, left, right) of an item lies in `StateItem` (protection concept S3, 2026-11-24). It is written only through `HiddenItem.setSide`, `WriteAccessToItem.setSide` with the grant `side` (or `all`, as the creator gives it) and `StateItem.setSide` with the guard. Shoe, sock and glove read it; without state they are on neither side. The helper `ItemSides.withSide` (test sources) gives an item a state and sets the side on this route.

| Test | Checks |
|---|---|
| `withoutStateOrSide_aPairPieceIsNeitherLeftNorRight` | a shoe without state, and one with the side none, is neither left nor right |
| `theSide_fromTheState` | shoe right, sock left, glove right: as set in the state |
| `theGrantAll_mayWriteTheSide_asTheCreatorGivesIt` | with the grant all `setSide` succeeds |
| `withoutTheGrantSide_theSideStays` | with the grants position and inventory `setSide` gives NO_GRANT_FOR_PROPERTY, the shoe stays without side |

- **Not checked:** setting the side in `Simulation.createCarried` (it needs the database).
- **Needs:** the database for the tests that create objects with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24).

### `NatureCatalogTest`

`src/test/java/org/socialworld/objects/concrete/plantparts/NatureCatalogTest.java`

The 7 things of nature of the item hierarchy (2026-11-23): branch, herb, flower (`PlantPart`, higher lexeme value 44), hide (`AnimalPart`, 43), stone, charcoal, ore (`Solid`, 42). Each is a species in an order of the only group (1) of its class (numbers since 2026-12).

| Test | Checks |
|---|---|
| `all7_areCreatedWithoutDatabase_inTheirGroup` | every class has a constructor without arguments and belongs to its group |
| `lexemId_higherPartIsTheGroup_lowerPartUniqueInIt` | the higher part is the group's value, the lower part has group 1, an order and a species, unique together with the higher part |
| `branchAndStone_canBeWeaponsAndThrown_onlyTheBranchFloats` | branch and stone are `IWeapon` (blunt: sharpness 0) and `IThrowable`; the branch floats and burns, the stone does not float |
| `herb_isEatableWithoutBeingFood` | the herb is `IEatable` but no `Food`, it heals and wilts |
| `otherAbilities_asInTheCatalogue` | flower wilts, hide valuable and burns, charcoal burns and is countable, ore valuable and countable |

- **Assumes:** the catalogue of the item hierarchy concept; the ability values are constants in the classes.
- **Not checked:** nutrient and taste set of the herb (`null`, it has no eatable state).

### `SimulationObjectMaterialSharesTest`

`src/test/java/org/socialworld/objects/SimulationObjectMaterialSharesTest.java`

The protected getters of `SimulationObject` for the material shares (concept value and protection from the material, step 2, 2026-11-26): `getMaterialShares()` gives an unmodifiable map material → share of the mass in percent (only shares above 0), `getMaterialShare(Material)` one share, 0 if the material is not in it. They read the set over the existing route `StateComposition.getProperty(token, stateComposition_materialSet, …)` with the token of the simulation object; the composition state and the material set themselves are not handed out. The test lies in the package `org.socialworld.objects`, so it may call the protected methods.

| Test | Checks |
|---|---|
| `withoutAComposition_theSharesAreEmpty_andEveryShareIsZero` | a ring without states: no shares, gold 0, nothing 0 |
| `theSharesOfTheInstance_areGiven_andCannotBeChanged` | a ring gets the set steel 85, leather 8, wood 7 as `StartCreation` does it (`HiddenSimulationObject.setSomething` with `METHODNAME_SET_MATERIAL_SET`): exactly these three, the sum is 100, gold 0, `put` on the map throws `UnsupportedOperationException` |

- **Needs:** the database for the second test (a state reads its `CacheTableState…` when it is created); without it the test skips itself (`DatabaseAssumptions.assumeDatabaseIsAvailable`).

### `SimulationObjectMassTest`

`src/test/java/org/socialworld/objects/SimulationObjectMassTest.java`

Mass and volume of an instance (mass concept F2, 2026-11-27): they lie in `StateSimulationObject` as the properties `simobj_mass` and `simobj_volume` (floating point), written through `HiddenSimulationObject.setMass(mass, volume)` only with the grant `GrantedAccessToProperty.mass`; the protected getters `getMass()` and `getVolume()` are for the formulas of the subclasses. The test lies in the package `org.socialworld.objects`, so it may call the protected methods.

| Test | Checks |
|---|---|
| `massAndVolume_arePropertiesOfTheSimulationObject_withTheirOwnIndexes` | both are floating point, indexes 1001026 and 1001027, no index of the simulation object (1001000 .. 1001999) twice |
| `withTheGrantMass_massAndVolumeAreSet_andBeforeTheyAreZero` | a hammer with a state: 0 and 0 before; `setMass(800, 131.5)` with the grant `mass` succeeds; then property and getter give 800 and 131.5 |
| `aPrototypeWithoutState_hasNoMassAndNoVolume` | a hammer without state gives 0 for both getters |
| `withoutTheGrantMass_massAndVolumeStay` | with only the grants position and velocity `setMass` answers `WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY`, both stay 0 |

- **Needs:** the database for the two tests with a state (a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`).
- **Not checked:** the call in `StartCreation` that sets the mass at the start (mass concept step 4); the mass and the spread per instance are in `MassAssignmentTest`.

### `ItemMaterialFormulasTest`

`src/test/java/org/socialworld/objects/ItemMaterialFormulasTest.java`

The formulas of `Item` for value, protection and burning (concept value and protection from the material, step 3, 2026-11-26). The material gives the base values, the class its factors; every method is protected and may be overridden:
- value: `getMass()` / 1000 × `getMaterialValuePerKg()` (sum of share / 100 × value per kg) × `getCraftFactor()` (1) = `calculateValue()`, open to the top (the mass since mass concept step 5, 2026-11-29);
- protection: `getMaterialProtection(BlowKind)` × `getFormFactor(BlowKind)` (by default `getFormFactor()`, 1) = `calculateProtection(BlowKind)`, cut to 0 .. 100;
- burning: `getIgnitionProbabilityPerSecond(Material, T)` = 1 / (1 + e^(−(T − Tz) / B)) with B = `getIgnitionCurveWidth()` (10 °C), 0 below Tz − `getIgnitionCutoff()` (50 °C) and for what does not burn; `calculateIgnitionProbability(T, seconds)` = sum of share / 100 × (1 − (1 − p)^seconds), within 0 .. 1.

The test subclasses of `Ring` override one factor each: craft factor 3 (instead of the ring's 2), a form factor per kind of blow as chain mail (0.74 / 0.57 / 1.03 / 1.03), a form factor 2 for every blow, a curve width of 20.

| Test | Checks |
|---|---|
| `theSCurve_givesTheValuesOfTheConcept_andNothingBelowTheCutoff` | wood (Tz 300): 0.5 at Tz, 0.269 at Tz − 10, 0.047 at Tz − 30, 0.0067 at Tz − 50, 0 below, 0.881 at Tz + 20; iron 0 even at 5000 °C; width 20 gives 0.378 at Tz − 10 |
| `withoutAComposition_valueProtectionAndBurningAreZero` | a ring without states: value, the four protections and the ignition probability are 0 |
| `theValue_isMassTimesMaterialTimesCraft_andOpenToTheTop` | a ring of 5 g gold 100: material 10000 per kg, value 100 (craft factor 2 since step 4); silver 90 / copper 10: material 722; with craft factor 3: 150; 10 g: 200; 800 g with factor 3: 24000; with a composition but without mass: 0 |
| `theProtection_isMaterialTimesForm_perKindOfBlow_andCutAt100` | iron 95 / leather 5: 67.75 / 53.25 / 77.5 / 58; with the chain mail factors 50.1 / 30.4 / 79.8 / 59.7; with factor 2 club and stroke 100; wool below leather |
| `burning_isWeightedByTheShares_andGrowsWithTheTime` | straw 50 / iron 50 at 230 °C for 1 s: 0.25; 0 s: 0; wood at 270 °C: 0.047 in 1 s, above 0.9 in 60 s; straw hat before felt hat at 300 °C |

- **Needs:** the database for the three tests with a material set (a state reads its `CacheTableState…` when it is created); without it they skip themselves. The curve and the case without composition run without database.
- **Not checked:** the item classes themselves; they still give their constants until steps 4 to 6.

### `ItemValueFromMaterialTest`

`src/test/java/org/socialworld/objects/ItemValueFromMaterialTest.java`

The valuable items take their value from the material (concept value and protection from the material, step 4, 2026-11-26): `getValue()` gives `calculateValue()`, i.e. value per kg of the material × craft factor of the class, open to the top; since mass concept step 5 (2026-11-29) times the mass of the instance in kg (the test gives the typical masses of mass.csv). Shirt, dress, cloak and amulet are `IValuable` since then; the values of SilkShirt, FineDress and FurCloak come back through the silk and fur variants. Craft factors: ore, hide, honey, coins 1; beret, shirt, cloak, ring 2; dress, signet ring, amulet 3; crown 4; scales 5; book 10; short and long sword and relic 20 (short sword 15 until 2026-11-29: the size is in the mass now); chain mail 30; wine and lute 50. `getCraftFactor()` is protected in `Item`, so the test calls it through the type `Item`. The helpers `withMaterials` and `withMassAndMaterials` (since 2026-11-29: state, set and mass as `StartCreation` gives them, volume 0) come from `ItemMaterialFormulasTest`.

| Test | Checks |
|---|---|
| `everyValuableItem_hasTheCraftFactorOfTheTable_andIsWorth0WithoutMaterial` | the 20 classes are `IValuable`, have the craft factor of the table and are worth 0 without composition |
| `theValue_followsTheMassAndTheMaterialOfTheInstance` | shirts of 300 g: linen 23.4, silk 343.2; fur cloak above wool cloak (2 kg), silk dress above linen dress (1.2 kg); of 5 g: gold ring 100, gold signet ring above it, gold coins below it; 50 g gold coins above the ring; long sword (1.5 kg) above short sword (1 kg) of the same steel, with the same factor 20 exactly 1.5 times; relic of 150 g bone 60 / silver 25 / wood 15: 604.5; a gold ring without mass: 0 |

- **Needs:** the database for the second test (a state reads its `CacheTableState…` when it is created); without it the test skips itself.

### `ItemProtectionFromMaterialTest`

`src/test/java/org/socialworld/objects/ItemProtectionFromMaterialTest.java`

The protective items take their protection from the material (concept value and protection from the material, step 5, 2026-11-26): `getProtectionAgainst…()` gives `calculateProtection(BlowKind)`, i.e. protection of the material × form factor of the class, within 0 .. 100. Form factors: helmet 0.9, gauntlet 0.7, glove 0.6, boot 0.45, shield 1.5, apron 0.8 for every blow; gambeson 2.5 / 3.2 / 2.5 / 2.5 and chain mail 0.74 / 0.57 / 1.03 / 1.03 (stab / club / stroke / backhand) in an overridden `getFormFactor(BlowKind)`. The apron is `IProtective` since then; the gauntlet takes the getters of the glove and only its own form factor. `getFormFactor(BlowKind)` is protected in `Item`, so the test calls it through the type `Item`.

| Test | Checks |
|---|---|
| `everyProtectiveItem_hasTheFormFactorsOfTheTable_andProtects0WithoutMaterial` | the 8 classes are `IProtective`, have the form factors of the table per kind of blow and protect 0 without composition |
| `theProtection_followsTheMaterialAndTheForm` | chain mail iron 95 / leather 5: 50.1 / 30.4 / 79.8 / 59.7; gambeson best against the club; wool glove below leather glove below gauntlet; leather apron 23.3 against strokes, linen apron above 0 and below it; shield above helmet above boot against the club, all within 0 .. 100 |

- **Needs:** the database for the second test (a state reads its `CacheTableState…` when it is created); without it the test skips itself.

### `ItemBurningFromMaterialTest`

`src/test/java/org/socialworld/objects/ItemBurningFromMaterialTest.java`

`IBurnable` is no marker any more (concept value and protection from the material, step 6, 2026-11-26): it requires `getIgnitionProbability(temperature, seconds)` and `canBurn()`, and `Item` answers both from the materials of the instance (the S curve of `ItemMaterialFormulasTest`; `canBurn` is true if at least one material can burn). Every item class whose recipe in `composition.csv` contains a burnable material implements it: 39 classes were added (among them cap, glove, chain mail, the swords, bread, honey), so helmet, crown and gauntlet are burnable as cap and glove, and a crown of metal never ignites.

| Test | Checks |
|---|---|
| `everyItemClassWithABurnableMaterialInItsRecipe_isBurnable` | every concrete item class of `composition.csv` with a burnable material in one of its recipes is `IBurnable` |
| `withoutAComposition_nothingBurns` | a hat without states: `canBurn` false, probability 0 |
| `whetherAndHowEasilyItBurns_followsTheMaterialOfTheInstance` | gold crown: cannot burn, 0 at 1000 °C; straw hat before felt hat at 300 °C; long sword at 2000 °C for an hour: 0.15 (leather 8 + wood 7), chain mail 0.05; bread 0.66 (its grain) |

- **Needs:** the database for the third test (a state reads its `CacheTableState…` when it is created); without it the test skips itself.
- **Not checked:** who calls it; there is no fire in the simulation yet (concept E14).

---

## Not Covered

- Simulation run, events, actions, conversation: no tests so far.
