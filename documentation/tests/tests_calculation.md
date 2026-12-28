# Tests: Calculation

Part of the [test overview](TESTS.md): expressions, functions, knowledge, positions and vectors.

**38 test classes, 251 tests.**

## Overview

| Area | Test class | Tests | Checks | Skipped when |
|---|---|--:|---|---|
| Calculation | `KnowledgeElementLinesVsJsonTest` | 17 | line and JSON build the same knowledge | partly: no `swpool_epd.sql` |
| Calculation | `FunctionByTableTest` | 11 | table functions at 0..9999 | – |
| Calculation | `FunctionByMatrixSimpleTest` | 9 | SIMPLE mode of the real `FunctionByMatrix` | – |
| Calculation | `ConstantTest` | 1 | steepness of the sigmoid | – |
| Calculation | `BranchingProbabilityTest` | 3 | a single comparison is decided by the sigmoid | – |
| Calculation | `ValueListConditionTest` | 5 | a condition on a named list: `1 sight.threat >= 3000` from the list sight, without a point from the event parameters (E2.3); on sight soft like an attribute, on the event parameters hard | – |
| Calculation | `PredationViewTest` | 2 | threat and preyValue of a being in sight (E2.3): nothing without hunter or prey, both sides from the same line | – |
| Calculation | `MealGuardTest` | 3 | no eat or drink from State2Action without something fitting in the mouth (E3.1) | – |
| Calculation | `StepRoundsTest` | 3 | the actions of a second wait for its position steps, at most 250 ms | – |
| Calculation | `RoutineCreatorTest` | 12 | from the proposal of a rule to the order of a routine (routines S2.5): the occasions hunger and foodSeen, everything else stays a single action | – |
| Calculation | `AnimalAbilityTest` | 2 | an animal without ISpeaking cannot say or talk; its reaction becomes no action (E2.5 way A) | – |
| Calculation | `SightLockTest` | 6 | the lock per pair of seer and seen for 5 s after a sight reaction (E2.5), for the reach of that event and farther (E3.4), cleaning, the SIGHT line per minute | – |
| Calculation | `SightInterestTest` | 7 | why a being may react to one it sees (E2.4b): the sight events of the family, the interests predation and food (E3.4, foodValue), the filter, the list sight, the reason of the filter for the line SIGHT | no database (one test) |
| Calculation | `MXPlusNTest` | 1 | many MX+N expressions are all valid and share the func_id of the same function | – |
| Calculation | `DirectionRandomTest` | 2 | the rule tag RandomDir: a horizontal direction of the given length, drawn at every evaluation; no length above 0 stays invalid | – |
| Calculation | `DirectionSearchTest` | 3 | the rule tag SearchDir: towards what draws the being, with the length of the tag, else drawn as by RandomDir | – |
| Calculation | `FoodSmellTest` | 5 | the smell of food (T-6c): once a minute per thing, spread over the seconds; for whom it is something; food leaves only an impression; the line SMELL | – |
| Calculation | `SmellImpressionTest` | 4 | what an animal has in the nose (T-6a): a blurred direction, the stronger of two, over after 2 minutes; 7 of 10 searches follow it | – |
| Calculation | `FoodSearchTest` | 8 | a hungry animal without fitting food looks for some (T-3): who searches, the whole rule from the generator to the action, and the nearest food for the line HUNGRY | no database (five tests) |
| Calculation | `NowPlusNTest` | 2 | the rule tag Now+N evaluated gives now + N ms (through its function, with a func_id); no whole number stays invalid | – |
| Calculation | `FunctionNowPlusNTest` | 3 | now + N as longinteger, the clock is read at every calculation, one function per N | – |
| Calculation | `ChangeAttributeConditionTest` | 4 | condition term of an event influence rule: several comparisons are strict, one stays soft | – |
| Calculation | `SequenceTest` | 2 | every expression of a sequence runs exactly once and in order, for 1 to 15 expressions (the recorder logs through a function, `Expression.evaluate` is final) | – |
| Calculation | `State2ActionDescriptionTest` | 4 | state-to-action rules from JSON as one chain, no event parameter; the reaction entry keeps the common fields | – |
| Calculation | `InterpretExpressionTest` | 4 | the interpretation in a rule of perception: the farmer sees the cap and gets straw 33 as a pair under the name of the extraction; no senses for the features, no images or no thing give nothing; without parameters or path not valid; category interpretation in JSON becomes an InterpretExpression in the element (M11 N9) | no database (the first two tests) |
| Calculation | `InterpretationParametersTest` | 1 | a rule with an interpretation takes the tuned numbers of the catalog (M11 N9) | – |
| Calculation | `EventReactionDescriptionTest` | 4 | reaction rules as JSON for swpool_erd: readable tags, pair and one function, unknown event type | – |
| Calculation | `EventInfluenceRulesFromDatabaseTest` | 1 | real rules with real arrays | no database or empty table |
| Calculation | `PositionCalculatorSectorsTest` | 9 | whether a new position stays in the same search sectors | – |
| Calculation | `PositionMovementTest` | 47 | technical position movement: impulse, friction and rest at 50 mm/s, bystander push 0.2 × v, blows (share of the intensity, away from the hitter, only the candidates event), time step, technical event types in their own block 512..527, no self-push, z on the ground after the step and at the start (ground concept H2), friction μ of the material and sliding downhill (H3b), own speed by material and slope and blocked steps (H3c), the diagnosis line MOVEDIR 4 (H3d), swimmers into the water (animal plan A3b) | – |
| Calculation | `CarriedFollowTest` | 5 | carried objects take carrier + offset per place without drift, ignore every event but followCarrier, followCarrier is technical (530) | – |
| Calculation | `InventoryCalculatorTest` | 15 | taking (animals with the mouth, E3.2), `liesFree` (E3.4), dropping and switching: the hand (requested, else right, else left), the other hand, the reach of 1 m on the ground, the self inventory events; the own cluster inventory and what it may read; the start equipment only with the token core; taking, getting and eating teach the main material (M11 N10) | no database (the two learning tests) |
| Calculation | `FoodInInventoryTest` | 7 | where the next thing to eat is in the own inventory: hands (right first), places, containers on them; only eatable, not the mouth, one level of containers | – |
| Calculation | `InventoryQuestionsTest` | 8 | what a routine asks about the inventory (routines S2.6): conditions, finding a thing, the place to store or drop | MariaDB for one test |
| Calculation | `EatUpTest` | 3 | a meal that is over eats up what is eatable in the mouth: the technical event eatUp, what counts as eatable, removing from the search | partly: no database |
| Calculation | `CalculationVectorTest` | 11 | vector operations in `Calculation`: add, subtract, negate, scale, component product, normalize, length | – |
| Calculation | `DirectionToReferenceTest` | 10 | tag `ActionDir`: direction to or away from a reference position, height weight, offset, fallback | – |
| Calculation | `VectorTest` | 7 | `Vector`: normalizing (the zero vector has length 0) and the component product | – |

---

## Calculation

### `KnowledgeElementLinesVsJsonTest`

`src/test/java/org/socialworld/calculation/KnowledgeElementLinesVsJsonTest.java`

Compares the two constructors of `CreateKnowledgeElementExpression`, one from a line and one from a JSON entry. Only the structure of the expression trees is compared, nothing is evaluated: subject and source, the number of atoms, and per atom the fact type, criterion, value names and paths.

**Temporary:** the test goes away together with the String constructor, as part of the move from lines to JSON.

| Group | Tests | Checks |
|---|---|---|
| Property, existing data | `property_templates0To3_buildTheSameKnowledge`, `property_withoutLabel_buildsTheSameKnowledge` | templates 0–3 from `swpool_epd.sql` give the same knowledge as the lines from `initializeWithTestData_Lines` |
| Intended differences | `property_criterion_isRepeatedInLinesButSetOnceInJson`, `property_template2_criterionNameFollowsOrderNr`, `property_template4_isOneAtomWithBothValuesInJsonButTwoAtomsInLines`, `property_template4_lineWithListingBuildsTheSameKnowledge` | JSON sets the criterion once per atom; the criterion's name follows `orderNr`; template 4 is one atom in JSON and two in the line |
| Value | `value_withoutLabel…`, `value_withLabel…`, `value_withResultType…` | `KVal` lines and `"category":"value"` agree; `resultType` is read but not used |
| Relations | `relationUnary/Binary/Ternary_buildsTheSameKnowledge` | relations with 3, 4 and 5 parts agree |
| Self-check | 5 × `comparison_notices…` | the comparison notices a different path, value name, criterion, subject or relation slot |

- **Assumes:** where line and JSON differ, the JSON is right. `orderNr` is only a technical index without meaning.
- **Needs:** `swpool_epd.sql`, for the 5 tests based on the templates (`property_templates0To3`, `property_criterion…`, `property_template2…`, `property_template4_isOneAtom…`, `property_template4_lineWithListing…`). Without the file they are skipped; the other 12 always run.
- **Technique:** reads private fields through reflection (`Value.value`) and writes trees as text.

### `FunctionByTableTest`

`src/test/java/org/socialworld/calculation/functions/FunctionByTableTest.java`

| Group | Checks |
|---|---|
| `u` at 0..99 | the formula gives the former hand-written table within 1, symmetric, 0 from 18 to 81 |
| `u` at 0..9999 | keeps its shape: max at both ends, edge of 18 %, 0 in the middle, 0.287 of max halfway down the edge |
| `u_mirrored` | is max − `u` everywhere |
| `v`, `v_mirrored` | max (or 0) at both ends, 0 (or max) in the middle |
| `positive_raise`, `negative_raise` | correct at 0, in between and at 9999 |
| `hinge_high`, `hinge_low` | 0 up to 6000 and rising to 9999; 9999 at 0 and falling to 0 at 4000; both monotone |
| Input | values below 0 or above 9999 are limited; `horizontal_max` gives 9999 |

### `FunctionByMatrixSimpleTest`

`src/test/java/org/socialworld/calculation/functions/FunctionByMatrixSimpleTest.java`

The SIMPLE mode of the real `FunctionByMatrix` with floating-point shares. No database.

| Test | Checks |
|---|---|
| `identityMatrix_changesNothing` | a diagonal of 1.0 changes nothing |
| `anchor_makesTheTargetTheFixedPoint` | a constant from `horizontal_max`: target 6000, rate 0.02: 3000 → 3060, 6000 stays, 8000 → 7960 |
| `anchor_ignoresItsSource` | the source of the constant does not matter |
| `negativeShare_lowersTheTarget` | 6000 − 0.003 · 8000 = 5976 |
| `diagonalAboveOneWithConstant_letsHungerRise` | a diagonal slightly above 1 with a constant; from 0 only the constant acts |
| `aChangeBelowHalfAStep_isRoundedAway` | factor 1.00001 leaves 5000 unchanged |
| `result_isLimitedToTheRange` | results stay in 0..9999 |
| `tableFunction_isAppliedToTheSource` | `v` is applied to the source |
| `allCellsUseTheOldValues` | all cells use the values from before the step |

- **Assumes:** a full matrix is built with `new FunctionByMatrix_Matrix(9)` and the setters. The constructor with three arrays means one row.

### `ConstantTest`

`src/test/java/org/socialworld/calculation/expressions/ConstantTest.java`

- **Checks:** `SIGMOID_K_ATTRIBUTE` is 5 × the attribute scale (500). The value is a finished number, so this test notices a change of the scale.

### `BranchingProbabilityTest`

`src/test/java/org/socialworld/calculation/expressions/BranchingProbabilityTest.java`

A single comparison of an attribute with a constant is decided with a probability. Evaluates real expressions for 20,000 objects.

| Test | Checks |
|---|---|
| `greaterEqual_isLikelyWhenTheValueIsHigh` | THEN at 3000: 0.018, 4500: 0.269, 5500: 0.731, 7000: 0.982 |
| `less_isLikelyWhenTheValueIsLow` | the same, mirrored |
| `atTheThreshold_bothBranchesAreEquallyLikely` | 0.5 at the threshold |

### `ValueListConditionTest`

`src/test/java/org/socialworld/calculation/expressions/ValueListConditionTest.java`

Animal plan E2.3 (2026-12-22): `Branching.parseEventPropsCondition` reads `<list>.<name>` from the named value list of the arguments, without a point from `event_params` as before. A comparison on `sight` (threat, preyValue on the scale of the attributes) is decided softly by the sigmoid like one on an attribute (`Comparison.isSoftComparison`, user 2026-12-22); one on the event parameters stays hard.

| Test | Checks |
|---|---|
| `withAPoint_theValueComesFromTheNamedList` | `1 sight.threat >= 3000` holds with threat 6000 in sight, not with 6000 only in the event parameters |
| `withoutAPoint_theValueComesFromTheEventParameters_asBefore` | `1 threat >= 3000` reads the event parameters, not sight |
| `twoListConditions_canBeJoined` | `… & 1 threat < 100`: both lists in one conjunction |
| `aComparisonOnSight_isSoft_likeOneOnAnAttribute` | `threat >= 5000` on sight: THEN at 4500 0.269, at 5000 0.5, at 5500 0.731 (20,000 objects) |
| `aComparisonOnTheEventParameters_staysHard` | the same on `event_params`: 0 at 4500, 1 at 5500 |

- **Needs:** no database.

### `PredationViewTest`

`src/test/java/org/socialworld/calculation/application/PredationViewTest.java`

Animal plan E2.3 (2026-12-22): `PredationView.of(seer, seen)` is the one place for threat (`IPrey.fearShareOf` × 100) and preyValue (`IPredator.preyShareOf` × 100). Since E2.4b it is the interest `predation` of `SightInterest`.

| Test | Checks |
|---|---|
| `neitherHunterNorPrey_meansNothing` | husky/stork, stork/husky, husky/ostrich, an apple, oneself, null: nothing matters |
| `theHuntersWish_andThePreysFear_comeFromTheSameLine` | husky → chicken preyValue = chicken → husky threat, 0 or 6000; no threat for the hunter, no preyValue for the prey |

- **Needs:** no database; with swcat_predation filled the shares are 6000, otherwise 0.

### `SightInterestTest`

`src/test/java/org/socialworld/calculation/application/SightInterestTest.java`

Animal plan E2.4b (2026-12-22): the events of the family `creatureInSight` get into the reaction queue only if an interest of the seer holds for the one seen (`SightInterest.anyHolds`, in `ActionCreator.createReaction`); `createAnimalReaction` adds the list `sight` with the values of all interests (`sightOf`). Today one interest, `predation`; a new one is one more constant.

| Test | Checks |
|---|---|
| `theSightEvents_areThoseOfTheFamily` | `SIGHT_EVENTS` = the event types of `creatureInSight`; not exists 100000, not eat |
| `todayThereAreTwoInterests_predationAndFood` | the interests are exactly `predation` and `food` (E3.4) |
| `withoutAnInterest_theSeerDoesNotReact_neverToItselfOrToNothing` | husky/stork, an apple, oneself, null: no; husky/chicken as `PredationView.matters` |
| `theListSight_holdsTheValuesOfAllInterests_asIntegers` | `sight` with three integers threat, preyValue and foodValue, 0 for chicken/stork |
| `food_isTheShareOfItsKindInTheDiet_times100_forAThingLyingFree` | E3.4: an ostrich with the diet of diet.csv (overridden, no database): apple (fruit 10) 1000, herb (leaves 20) 2000; the filter lets the apple through; `sight.foodValue` 2000 for the herb |
| `food_notWhatTheSeerDoesNotEat_notWithoutADiet_notWhatIsNoFood` | sausage (meat) for the ostrich 0; husky without swcat_diet 0; a stork, a knife, null and no seer 0 |
| `theReasonOfTheFilter_followsTheChecksOfTheInterests` | `reasonOf`: ostrich and apple food; husky and stork being; knife notEatable; husky (empty diet without swcat_diet) and apple, ostrich and sausage notInDiet; no seer nothing |

- **Needs:** MariaDB: the test of the reason is skipped without a database (2026-12-28).
- **Not checked:** the filter and the list in `ActionCreator` itself (needs the running simulation); that is the run E2.5.

### `MealGuardTest`

`src/test/java/org/socialworld/calculation/application/MealGuardTest.java`

Animal plan E3.1 (2026-12-23, `animal_food_e3.md`): the State2Action rule fires on hunger alone; `ActionCreator.createAnimalActionByState` makes no action of an eat or drink when nothing fitting is in the mouth (`MealGuard.canStart`). Until the routine B10 (meal) brings food into the mouth; the abort in `ActionBodilyFunction` stays as a net.

| Test | Checks |
|---|---|
| `eat_needsSomethingEatableInTheMouth` | an apple yes; nothing, null and beer no |
| `drink_needsSomethingDrinkableInTheMouth` | beer yes; an apple and nothing no |
| `otherModes_areNotGuarded` | sleep, walk and null are always true |

- **Needs:** no database.
- **Not checked:** the guard in `ActionCreator` itself; that is the run.

### `StepRoundsTest`

`src/test/java/org/socialworld/calculation/application/StepRoundsTest.java`

Since 2026-12-28: a move that looked at its place before the position step was done took the same step twice and went past its goal.

| Test | Checks |
|---|---|
| `beforeTheFirstRound_nobodyWaits` | done without a round |
| `aRound_isDoneWithItsEnd_notWithThatOfAnEarlierOne` | the end of the first round does not end the second |
| `aRoundThatNeverEnds_doesNotStopTheActions` | after `MAX_WAIT_MILLIS` the actions go on |

- **Needs:** no database.
- **Not checked:** the two threads together; that is the run.

### `RoutineCreatorTest`

`src/test/java/org/socialworld/calculation/application/RoutineCreatorTest.java`

Routines stage 2, S2.5 (2026-12-27): `RoutineOccasion` recognizes a proposal that needs several steps, `RoutineCreator` makes the order with the chain of the occasion. The chains here are made up.

| Test | Checks |
|---|---|
| `hungerWithAnEmptyMouth_becomesAnOrder_withTheValuesOfTheRule` | priority, intensity and duration of the rule, the window of the occasion |
| `foodInTheMouth_andEveryOtherOwnProposal_stayASingleAction` | eat with an apple in the mouth, sleep, drink |
| `foodInSight_becomesAnOrder_thatBringsTheFoodAlong` | walk and takeItem, the food as fixed role |
| `otherReactionsToASight_stayASingleAction` | food outside the diet, a human, looking, no causer |
| `whoIsAtTheRoutineAlready_getsNoSecondOrder_andNoSingleActionEither` | not accepted: the proposal is dropped |
| `whileAMealIsUnderWay_noSingleEatingBesideIt_butAfterIt` | food in the mouth: dropped while the meal is under way, a single action while it pauses or without a chain |
| `anOccasionWithoutAChain_leavesTheProposalAsItIs` | the single action |
| `hungerWithoutFood_makesNoRoutine` | no chain without food in the inventory (S2.6) |
| `theChains_forHandsAndForTheMouth` | which chain a human and an ostrich get (S2.6) |
| `whoHoldsFood_fetchesNone_andDoesNotWalkThereEither` | neither an order nor the single action |
| `holdingFood_isFoodInMouthOrHand_notWhatTheBeingDoesNotEat` | food at the belt does not count, nor a sausage in the mouth of a fruit eater |
| `noIntensity_becomesTheSmallest_andAChainThatDoesNotFit_leavesTheProposal` | intensity 0 of a rule; an order that cannot be made does not throw |

- **Needs:** no database.
- **Not checked:** the places in `ActionCreator` that ask; that is the run (S2.7).

### `AnimalAbilityTest`

`src/test/java/org/socialworld/calculation/application/AnimalAbilityTest.java`

Animal plan E2.5 way A (user 2026-12-23): the rules of F1-F5 offer animals saying; `ActionSay` aborted it, the animal grid showed an abort mark. `ActionCreator` now drops an action the animal cannot perform (`AnimalAbility.canPerform`), as a reaction (`createAnimalReaction`) and from the own State2Action rules (`createAnimalActionByState`, where the says of the run came from).

| Test | Checks |
|---|---|
| `sayingAndTalking_needSpeaking` | say and talk false for a mute object, true for an `ISpeaking` |
| `everythingElse_isLeftToTheActionItself` | move, examine, useWeapon and null stay true |

- **Needs:** no database.
- **Not checked:** the dropping in `ActionCreator` itself; that is the run (no more say aborts of animals).

### `SightLockTest`

`src/test/java/org/socialworld/calculation/application/SightLockTest.java`

Animal plan E2.5 (user 2026-12-23): in the first run every chicken started some 35 flights a second, because a pair sees itself several times a second. `SightLock` locks the pair (seer, seen) for 5 s after a sight reaction; `ActionCreator.createReaction` checks it after the filter and books it when the reaction goes into the queue. `SightCounts` writes the diagnosis as one line per minute instead of one per sighting.

| Test | Checks |
|---|---|
| `afterAReaction_thePairIsLockedFor5Seconds` | locked from 1000 to 5999 ms, free at 6000 |
| `whatWasSeenNear_countsAsSeenFarther_aNearerEventIsNotLocked` | E3.4 (user 2026-12-25): the lock holds the reach of the event reacted to; after 5 m, 5 m and 20 m are locked, 1 m is not; after the reaction to 1 m, 1 m and 5 m are locked, 0.1 m is not; the 5 s run from the last reaction |
| `anotherPair_isNotLocked_bothDirectionsAreTwoPairs` | another dog, another chicken and the dog seeing the chicken stay free |
| `aClockThatGoesBack_doesNotLockForever` | a booking at 50 s does not lock at 0.1 s (loaded world) |
| `manyPairs_areCleanedOut_whenTheirLockIsOver` | above `CLEAN_ABOVE` pairs the old ones go |
| `theCounts_giveOneLinePerMinute` | no line within the minute; at 60 s the line "SIGHT 00:00" with the counts (asleep included) and actions; then all at 0; minute 29966817 is 06:57 UTC |

- **Needs:** no database.
- **Not checked:** the lock in `ActionCreator` itself; that is the run.

### `MXPlusNTest`

`src/test/java/org/socialworld/calculation/expressions/MXPlusNTest.java`

- **Checks:** 20,000 `MXPlusN` expressions with 10 different functions (`tiredness;1.00;-50.00` … `-41.00`) are all valid. Each gets a func_id from `FunctionPool.FIRST_RUNTIME_FUNCTION_ID` on; the same function always the same func_id, different functions different ones. Before 2026-11-16 every expression took its own slot in the class `Functions`, which was limited to 10000..99999.
- **Assumes:** like the new tests of `FunctionPoolTest`, it builds the singleton `FunctionPool`.

### `DirectionRandomTest`

`src/test/java/org/socialworld/calculation/expressions/DirectionRandomTest.java`

The tag `<RandomDir>5</RandomDir>` of a rule (2026-12-28), calculated by `FunctionDirectionRandom`.

| Test | Checks |
|---|---|
| `everyEvaluation_drawsAHorizontalDirection_ofTheLength_inAllQuarters` | 200 evaluations: z 0, length 5, all four quarters |
| `noLengthAboveZero_staysInvalid` | text, empty, 0, negative, NaN and `null` |

- **Needs:** no database.

### `DirectionSearchTest`

`src/test/java/org/socialworld/calculation/expressions/DirectionSearchTest.java`

The tag `<SearchDir>5</SearchDir>` of a rule (T-6a, 2026-12-28), calculated by `FunctionDirectionSearch` from the argument `searchDirection`.

| Test | Checks |
|---|---|
| `whatDrawsTheBeing_givesTheDirection_theTagTheLength` | (0.6, -0.8, 0) gives (3, -4, 0) |
| `withoutIt_theDirectionIsDrawn_inAllQuarters` | without the argument 200 evaluations: length 5, all four quarters; the zero vector counts as none |
| `noLengthAboveZero_staysInvalid` | text, empty, 0, negative, NaN and `null` |

- **Needs:** no database.

### `FoodSmellTest`

`src/test/java/org/socialworld/calculation/application/FoodSmellTest.java`

Concept food for the animals T-6c (2026-12-28): food that lies free sends a smell event once a minute (`SimulationObject.letBeSmelled`); an awake animal that searches and eats the thing keeps an impression.

| Test | Checks |
|---|---|
| `aThingSmellsOnceAMinute_theThingsAreSpreadOverIt` | 60 things with IDs in a row: each changes its minute once in 60 s, every second another one |
| `onlyFoodOfItsDiet_andOnlyWithoutFoodInTheMouth_isSomethingForAnAnimal` | a stork: earthworms yes, grain no, with earthworms in the mouth no, with grain in the mouth yes; a human never |
| `foodLeavesOnlyAnImpression_itAffectsNobody` | `SmellInterest`: the food interest holds for the stork, but `anyAffects` is false, so the smell reaches neither attributes, knowledge nor reaction |
| `whatIsNotEatable_hasNoReach` | knife, stork and null: 0 |
| `theLineOfTheMinute_startsAnew` | the counts of the line SMELL and their reset |

- **Needs:** no database.
- **Not checked:** the way of the event through the `EventMaster`, that sleepers notice nothing, and the reach of lying food (from swcat_food_smell); that is the run with the line SMELL.

### `SmellImpressionTest`

`src/test/java/org/socialworld/calculation/application/SmellImpressionTest.java`

What an animal has in the nose (food concept 3.3a, T-6a, 2026-12-28): direction and strength, never the place, the distance or the thing. Until the same day `SmellImpressionsTest`: the impression was in a shared table, now it lies in `StateAnimal` (`NoticeSmellTest`).

| Test | Checks |
|---|---|
| `theDirection_isHorizontalWithLength1_blurredByUpTo45Degrees` | a source at 90°: 90° with chance 0.5, 45° and 135° at the ends |
| `theStrongerCounts_untilItIsTooOld` | `strongerOf`: the stronger one, whichever comes first; the weaker one once the stronger is over 2 minutes old |
| `beyondTheReach_orRightAtTheSource_nothingIsNoticed` | at the reach and at distance 0: `null` |
| `sevenOfTenSearches_followIt_asLongAsItIsNotTooOld` | 7 of 10 chances give a direction after 2 minutes, 0 one ms later or without an impression |

- **Needs:** no database.
- **Not checked:** the smell events; see `FoodSmellTest`.

### `FoodSearchTest`

`src/test/java/org/socialworld/calculation/application/FoodSearchTest.java`

Concept food for the animals T-3 (2026-12-28): a hungry animal with nothing in the mouth that it eats goes a bit in a drawn direction until it sees food. `FoodSearch` gives the rule the list `own` (`searchesFood`, `chance`); the rule of the farmer (hungry from 6000) comes from `State2ActionGenerator`.

| Test | Checks |
|---|---|
| `anAnimalSearches_withoutFittingFoodInTheMouth_aHumanNever` | a stork with an empty mouth or with grain searches, with earthworms not; a human and a knife never |
| `hungryAndWithoutFood_theRuleGoesInADrawnDirection` | the rule gives walk with a direction of length 5 |
| `withASmellInTheNose_theRuleGoesThere` | with `searchDirection` (0, 1, 0) in the arguments the walk goes to (0, 5, 0) (T-6a) |
| `withFood_orWithoutTheChance_orAHuman_theRuleEatsAsBefore` | searchesFood 0 or chance 50: eat |
| `belowTheHungerOfTheCharacter_nobodySearches` | hunger 5999 no walk, 6000 walk |
| `theSmellComesFirst_theMemoryOnlyWithoutASmell` | T-7: with a smell 7 of 10 follow it and the rest nothing, without one the memory draws |
| `whoTakesFoodWithTheMouth_remembersThePlace_noThingItDoesNotEat_noHuman` | T-7: a stork remembers the place of earthworms, not of grain; a human never |
| `nearestFood_isTheNearestThatTheAnimalEats` | for the diagnosis line HUNGRY: earthworms at 7.4 m before those at 20 m, grain at 1 m does not count for a stork; only grain: null |

- **Needs:** MariaDB: the four tests of the whole rule and the one of remembering are skipped without a database (2026-12-28).
- **Not checked:** that animals find food that way; that is the run with the lines SEARCH, HUNGRY and ROUTINE.

### `NowPlusNTest`

`src/test/java/org/socialworld/calculation/expressions/NowPlusNTest.java`

The tag `<Now+N>…</Now+N>` of a rule is the start window of an action, N milliseconds from the moment the rule is evaluated (routines stage 1, 2026-12-25). Before, `CreateActionExpression` turned it into a `CreateValue` of `longinteger`, which gave Nothing; every action from a rule had a start window of 0 ms.

| Test | Checks |
|---|---|
| `evaluated_givesNowPlusN` | `NowPlusN("1000")` is valid, has a func_id from `FunctionPool.FIRST_RUNTIME_FUNCTION_ID` on, and evaluated lies between before + 1000 and after + 1000 |
| `noWholeNumber_staysInvalid` | "abc", "1.5" and "" give an invalid expression |

- **Needs:** no database.
- **Not checked:** the way through `CreateActionExpression` (needs conditions with attributes); that is the run.

### `FunctionNowPlusNTest`

`src/test/java/org/socialworld/calculation/functions/FunctionNowPlusNTest.java`

| Test | Checks |
|---|---|
| `theValueIsNowPlusN_asLonginteger` | the value is a longinteger between before + 1000 and after + 1000 |
| `theClockIsReadAtEveryCalculation` | two calculations 5 ms apart give a later second value |
| `theSameN_givesTheSameFunction` | `getInstance` gives one function per N |

- **Needs:** no database.

### `ChangeAttributeConditionTest`

`src/test/java/org/socialworld/calculation/expressions/ChangeAttributeConditionTest.java`

The condition term of an event influence rule (`ChangeAttribute.createConditionExpression`) holds comparisons of three arguments each: attribute, operator, value. One comparison stays a single attribute comparison and is decided by the sigmoid. Two or more are joined by AND and decided strictly. Builds real rules from JSON objects ("then mood + 100") and evaluates them for 200 objects.

| Test | Checks |
|---|---|
| `twoComparisons_areStrictAtBothBounds` | `mood >= 3800` and `mood < 5000`: 3799 and 5000 never change mood, 3800 and 4999 always do |
| `threeComparisons_allMustHold` | adds `courage < 6000`: the rule applies only if all three hold |
| `oneComparison_staysSoftAtTheThreshold` | `mood >= 5000` at 5000: 25 % to 75 % of the objects change mood |
| `argumentsThatAreNoMultipleOfThree_changeNothing` | four arguments make the condition invalid, mood stays unchanged |

- **Assumes:** the random tick is fixed (`TickRandomCache.setTick(5)`), so the soft case is the same in every run.
- **Needs:** no database.

### `SequenceTest`

`src/test/java/org/socialworld/calculation/expressions/SequenceTest.java`

`Sequence` has exactly three parts, so it splits a longer list into a tree of groups of three: over 6 expressions it takes [0..2] and [3..5] and passes the rest one level down, 4 to 6 become [0..2], [rest] and `Nothing`, 1 to 3 are the parts themselves. `ChangeAttributes` builds the entries of an event influence rule this way. Each test expression writes its number into a list when it is evaluated.

| Test | Checks |
|---|---|
| `everyExpressionRunsOnceInOrder_forCounts1To15` | for 1 to 15 expressions the list is exactly 0, 1, …, n−1. Before the fix of 2026-11-17, 4, 5, 10 and 11 expressions threw `ArrayIndexOutOfBoundsException`, and 6 and 12 lost three expressions and ran three others twice |
| `emptySequenceRunsNothing` | an empty sequence runs nothing |

- **Assumes:** `Sequence` skips a third part with the operation `nothing` (`Expression.evaluate`, `case sequence`). A new `Expression` has that operation, so the test expressions get the operation `value`, like real entries (`Branching`).
- **Needs:** no database.

### `State2ActionDescriptionTest`

`src/test/java/org/socialworld/calculation/descriptions/State2ActionDescriptionTest.java`

The state-to-action rules are JSON since 2026-11-18 (`swpool_s2a`, `JsonState2ActionDescription`). Their entries and those of the event reactions share the abstract class `ActionDescriptionEntry`. Without database.

| Test | Checks |
|---|---|
| `entries_areReadFromJson_andGiveOneFunction` | type 7 with the sleep entry: one entry, one function (the WENN/SONST chain of `CreateActionExpression`) |
| `withoutEntries_thereIsNoFunction` | a rule without `entrys` gives no function, so no action |
| `anEventParameter_isRejected` | an entry with `<GetEvParm>` throws `IllegalArgumentException` naming the type; there is no event behind a state-to-action rule |
| `theReactionEntry_getsTheFieldsOfTheCommonEntryClass` | Gson fills `conditions`, `actionType`, `target` of `ActionDescriptionEntry` and `relevanceThreshold` of `EventReactionDescriptionEntry` |

- **Not checked:** evaluating the chain into an action; that needs `ActionCreator` and a running simulation.

### `InterpretExpressionTest`

`src/test/java/org/socialworld/calculation/expressions/InterpretExpressionTest.java`

The interpretation in a rule of perception (concept appearance and features 7b.2, D1, build plan M11 N9, 2026-12-15): `InterpretExpression` follows the path to the thing, reads its main colour and main features (only those of `perceivable`, the senses of the event), the images of `myself` and compares them (`MaterialInterpretation`); the result is the pair material and certainty as a valueList under the value name of the extraction, or nothing. The thing names its main values itself.

| Test | Checks |
|---|---|
| `theFarmer_seesTheCap_andTheExpressionGivesStraw33_underTheNameOfTheExtraction` | straw hat and linen shirt, the cap palegoldenrod/matte/bright, sight: valueList named `kv_inventory_cap.material` with straw and 33 |
| `withoutTheSensesOfTheFeatures_withoutImages_orWithoutTheThing_nothingIsConcluded` | only touch, no senses, a human without images, a path to no thing: nothing |
| `withoutParametersOrPath_theExpressionIsNotValid` | parameters null, empty path |
| `anExtractionWithCategoryInterpretation_becomesAnInterpretExpressionInTheElement` | a JSON entry with a colour (orderNr 2) and an interpretation (orderNr 3): one valid InterpretExpression in the tree; with the constructor without parameters it is not valid |

- **Needs:** the database for the first two tests (the cap and the human get a state, and a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-12-15, after they failed on GitHub CI with a NullPointerException). The last two need no database.

### `InterpretationParametersTest`

`src/test/java/org/socialworld/calculation/descriptions/InterpretationParametersTest.java`

`EventPerceptionDescription.parametersOf` (build plan M11 N9): the tuned numbers of a rule with an interpretation come from swcat_interpretation; read here from interpretation.csv.

| Test | Checks |
|---|---|
| `theParameters_areTheValuesOfTheCatalog` | k 2, threshold 0.25, weight 0.5, colour distance 60 |

- **Needs:** the file in the resources; no database.

### `EventReactionDescriptionTest`

`src/test/java/org/socialworld/calculation/descriptions/EventReactionDescriptionTest.java`

The event reaction rules come from `swpool_erd` since 2026-11-18 (`TablePoolERD`, `EventReactionDescriptionPool`, `erd_regeln_konzept.md` E1 to E3); the test data in code are gone. Without database.

| Test | Checks |
|---|---|
| `theJson_keepsTheTagsReadable` | `JsonEventReactionDescription.toString()`: `<GetEvParm>event_causer</GetEvParm>` and `say_loudness > 50` unescaped, no `null` |
| `aRuleFromTheDatabase_namesItsPair_andGivesOneFunction` | the scream rule: `candidatesSayScream` (331 since the new numbering of 2026-12-16), reaction type 1, one function, relevance threshold 100 without a value |
| `anUnknownEventType_becomesNothing_soThePoolIgnoresTheRow` | an unknown name gives `EventType.nothing`; the pool then ignores the row because the pair does not match |
| `aNewJsonHolder_isAJson` | `JsonEventReactionDescription` extends `Json` |

- **Not checked:** loading `swpool_erd` in the pool (needs the database).

### `EventInfluenceRulesFromDatabaseTest`

`src/test/java/org/socialworld/calculation/descriptions/EventInfluenceRulesFromDatabaseTest.java`

Evaluates a sample of the real rules of `swpool_eid` (every 97th) with all real arrays of `swpool_attribute`.

- **Checks:** the share of objects that change the target attribute follows the sigmoid of the condition attribute (k = 500), per 1000 steps of distance to the threshold, tolerance 0.03. A rule that fires writes m × basis + n (within 1, limited to 0..9999). Other attributes stay unchanged.
- **Needs:** MariaDB with data, it only reads. Without a database or with an empty table it is skipped, as well as when the sample has no rule of the checked form. Errors caused by the data let it fail.
- **Note:** it checks the old form of rule (one comparison, MX+N with another attribute). The rules generated from `event_influences.csv` (since 2026-11-16) have two comparisons or none, so once they are in `swpool_eid` this test skips itself.
- **Prints:** the table of expected and observed shares as `RULECHECK` lines with `gradlew test -i`.

### `PositionCalculatorSectorsTest`

`src/test/java/org/socialworld/calculation/application/PositionCalculatorSectorsTest.java`

`isInSameSectors` decides whether a moved object has to be sorted anew into the object search (`Simulation.changePosition`). The tests use the search levels of a human: level 8 of the base 9 tree, level 5 of the base 25 tree.

| Test | Checks |
|---|---|
| `thePlaceItselfIsInTheSameSectors` | the same position |
| `aSmallStepStaysInTheSameSectors` | 0/0 → 100/100 |
| `aChangeOfTheHeightStaysInTheSameSectors` | only z changes (0 → 900) |
| `aStepAcrossABorderOfTheBase9TreeChangesTheSectors` | x 400 → 600 crosses the border at 500 (sectors of 1 m) |
| `aStepAlongTheYAxisChangesTheSectorsToo` | the same along y |
| `aLongWayChangesTheSectors` | −25000/−37000 → 76000/75000 |
| `comparesOnlyDownToTheLevels` | 400 and 600 are the same at level 7 of base 9, different at level 8 |
| `comparesTheBase25TreeAsWell` | 400 and 5000 differ in the base 25 tree at level 5, although base 9 at level 1 is the same |
| `levelZeroAlwaysMeansTheSameSectors` | ±3,000,000 at levels 0/0 |

- **Assumes:** positions are in millimetres, the height does not count.
- **Not checked:** the re-sorting in `Simulation.changePosition` itself, it needs a running simulation.

### `PositionMovementTest`

`src/test/java/org/socialworld/calculation/application/PositionMovementTest.java`

The technical position movement (movement concept 2026-11-19, steps M2 and M3): events change only the active and the passive velocity, the position changes only in the time step `positionStep`, once per second. Only the vector arithmetic and the event types, without simulation.

| Test | Checks |
|---|---|
| `unit_hasLengthOne_andTheZeroVectorStaysZero` | the unit direction of (3,4,0) is (0.6,0.8,0); the zero vector stays zero with length 0 |
| `impulse_isAddedOnce_toThePassiveVelocity` | passive (100,0,0) plus an impulse of 200 in direction (0,2,0) gives (100,200,0); the starting vector is not changed |
| `impulseWithoutDirection_changesNothing` | an impulse without direction leaves the passive velocity as it is |
| `friction_halvesThePassiveVelocityPerSecond_andEndsInRest` | without ground (since H3b): friction 0.5 per second: 400 becomes 200; after 20 more seconds it is rest (below `MIN_SPEED`) |
| `friction_restBelowFiftyMillimetersPerSecond` | `MIN_SPEED` is 50 mm/s (numbers N3, 2026-11-20): 120 halves to 60 and moves on, 60 halves to 30 and is rest |
| `bystanderPush_isAFifthOfTheVelocityOfTheMover` | the push on a bystander is 0.2 × the velocity of the mover (N1): sneak 500 → 100, walk 1400 → 280, run 4000 → 800, standing 0 → 0 |
| `stepMovesBySumTimesOneSecond` | the step is (active + passive) × 1 s |
| `technicalEventTypes_lieOutsideAllCategories` | `positionStep` (528) and `activeMoveStop` (529) are technical, belong to no category and do not pass the gate of the EventMaster route |
| `technicalEventTypes_haveTheirOwnBlockBehindAllCategories` | the technical block starts at `MAX_EVENT_TYPE` (528) and ends before 544; exactly the types in it are technical, every other type is below 512 and fits into the pools; 128, 256 and 384 are empty again (2026-11-20) |
| `eventKinds_selfMove_candidatesMove_andSleepThroughTheGate` | `isSelfMove` for selfMoveWalk…Fly, `isCandidatesMove` for candidatesMoveWalk…Fly; selfSleep passes the gate |
| `ownCandidatesMove_isIgnored_bystandersAreStillPushed` | `isOwnEventSeenAsCandidate`: a candidatesMove that reaches its own causer is ignored for the velocity (the mover counts only its selfMove; seen in a run 2026-11-19: every mover pushed itself by 200 mm/s); bystanders are still pushed; candidates punches of the causer are not covered by this rule |
| `ownCandidatesBlow_isIgnored_whoIsHitIsPushed` | a candidates blow (punch, weapon) that reaches its own hitter is ignored for the velocity (P3, B5, 2026-11-20); who is hit is pushed; other candidate events of the causer such as its scream are not affected |
| `blowEventKinds_candidatesBlowAndWeapon` | `isCandidatesBlow` for the 7 candidatesWeapon… and the 6 candidatesPunch…, `isCandidatesWeapon` only for the weapons (found by name since 2026-12-16); moves and target events are no candidates blows |
| `onlyTheCandidatesEventOfABlowPushes_notTheTargetEvent` | targetWeapon… and targetPunch… (by name) no longer change the position (B4), the candidates blows still do |
| `blowImpulse_isAShareOfTheEventIntensity_withAnUpperLimit` | event intensity 5000 gives 500 mm/s for a fist (0.1) and 750 for a weapon (0.15); at most 3000, never negative, 0 for NaN (B3) |
| `blowPushesAwayFromTheHitter_notAlongItsView` | the hitter looks east, the one hit stands north-east: pushed north-east (B2); standing on the hitter's place: along the blow |
| `onGround_takesTheHeightOfTheGroundAsZ_inMillimeters` | ground concept H2 (Z2, 2026-12-01): after the step z is the height of the ground in mm (`WorldGround.groundZ`), x and y unchanged; the position given is not changed |
| `onGround_followsTheSlope_fromStepToStep` | two places of different height in the cell give their own z |
| `placeOnGround_isATechnicalEvent_andACarriedObjectIgnoresIt` | ground concept H2b: `placeOnGround` is the technical event 532 with its shared `TechnicalEvent`; a carried object (or one in a container) ignores it and follows its carrier |
| `onGround_whoFlies_keepsZ` | an active velocity with a z part (E6) keeps z |
| `onGround_withoutGround_orOutsideTheCell_keepsZ` | no ground (Q6) or outside the cell (Q3): z stays |
| `onGround_aFlatCellWithoutRaster_keepsZ` | a cell without height raster has no height: z stays |
| `slidAndRubbed_onFlatGrass_aPushIsGoneAfterOneSecond` | ground concept H3b (2026-12-03): on flat grass (μ 0.6, about 5.9 m/s off per second) a blow of 3000 mm/s and a bystander push of 280 mm/s are rest after one second |
| `slidAndRubbed_onFlatIce_glidesOnAndEndsInRest` | on flat ice (μ 0.1) 3000 mm/s lose 981 per second in the same direction; 57 mm/s still move, then rest |
| `slidAndRubbed_iceOnA10DegreeSlope_startsToSlideDownhill` | resting on ice at 10°: g × sin θ − μ × g × cos θ = 737 mm/s downhill (against the gradient), the next second about twice that |
| `slidAndRubbed_grassOnA10DegreeSlope_holds` | grass holds at 10° and 30°, slides at 35° (atan 0.6 = 31°) |
| `slidAndRubbed_withoutGradient_isFlat` | no gradient counts as flat: only friction |
| `passiveAfterStep_onIce_usesItsFriction` | on a flat ice cell the step takes μ of ice |
| `passiveAfterStep_withoutGround_outsideTheCell_orFlying_isDampedAsBefore` | no ground (Q6), outside the cell, or flying (E6): halved as before |
| `effectiveActive_flatGrassIsFull_sandIsSlower` | ground concept H3c (2026-12-03): walking 1400 mm/s stays 1400 on flat grass and becomes 980 on sand (m 0.7) |
| `effectiveActive_withoutGround_outsideTheCell_orFlying_isTheActiveVelocity` | no ground, outside the cell, or flying (E6): the active velocity unchanged |
| `effectiveActive_uphillSlower_acrossTheSlopeFull_afterTobler` | at a place with more than 1 % rise (the test raster has at most 1.7 %): up along the gradient 1400 × s(rise), down 1400 × s(−rise), across 1400; up slower, down faster |
| `isStepBlocked_fromLandIntoTheWater` | on a shore (grass west of 4.5 m, water east): a step into the water is blocked, one along the land is not |
| `isStepBlocked_notOutOfTheWater_norThroughIt` | from the water to land and within the water nothing is blocked (E11) |
| `isStepBlocked_never_whenFlying_orWithoutGround` | flying or without ground nothing is blocked |
| `isStepBlocked_outOfTheWorld_onEverySide_alsoInFlight` | a step beyond the border of the world is blocked, `Position.isInWorld` |
| `atTheBorder_aPositionCanBeMade_beyondItCannot` | the corners have an address; beyond, the error of the run of 2026-12-27 |
| `whatIsCarried_doesNotLeaveTheWorldAlone` | an offset beyond the border: the thing is where its carrier is |
| `anErrorAtOneObject_isReported_andDoesNotGoOn` | an error does not end the thread |
| `isStepBlocked_onTheSlopedGrass_notBelow45Degrees` | a step on a slope below 45° is not blocked; steeper than 45° only in `GroundPhysicsTest` (no such raster) |
| `stepDiagnosis_namesMaterialFactorsSpeedsAndPosition` | ground concept H3d (2026-12-03): the diagnosis line of a step names object, material, m, rise, Tobler factor, wanted and effective speed, passive speed before and after and the position; on sand `m 0.70 … want 1400 eff 980` |
| `stepDiagnosis_blockedAtTheShore_staysAtTheStart` | a blocked step stays at the start, the passive speed goes to 0, the line ends with `BLOCKED water` |
| `stepDiagnosis_withoutGround_andFlying` | without ground `no-ground m 1.00`, the speed unchanged; flying ends the line with `flying` |
| `isStepBlocked_aSwimmerMayGoFromLandIntoTheWater` | animal plan A3b (2026-12-21): on the shore a swimmer may step into the water, the same step without swimming is blocked |
| `effectiveActive_aSwimmerInTheWater_keepsItsVelocity_aWaderIsSlowed` | in the water a swimmer keeps its 700 mm/s, without swimming the wading factor applies |
| `effectiveActive_aSwimmerOnLand_isSlowedLikeEverybody` | on sand a swimmer is slowed to 0.7 like everybody |
| `stepDiagnosis_namesTheSwimmer` | the diagnosis line of a swimmer in the water shows `want 700 eff 700` and ends with `swimming` |

- **Not checked:** the processing in `PositionCalculator` (it reads and writes the state of an object), the list of moving objects and the list of swimmers (set by `selfMoveSwim`), the time step from `Simulation.nextTimeStep` and the stop at the end of a move in `ActionHandler`; they need a running simulation.

### `CalculationVectorTest`

`src/test/java/org/socialworld/calculation/CalculationVectorTest.java`

Vector operations in `Calculation`, added for the reaction direction `ActionDir` (ERD X2, step X2.1a). The arithmetic itself is done by `Vector`.

| Group | Tests | Checks |
|---|---|---|
| Arithmetic | `addition_addsVectors`, `subtraction_subtractsVectors`, `negate_turnsVectorAround`, `multiplication_vectorTimesNumber_bothOrders` | vector + vector, vector − vector, −vector, vector × number and number × vector with integer and float |
| Component product | `multiplyComponents_isComponentWise_notCrossProduct` | (x1·x2, y1·y2, z1·z2), not the cross product |
| Normalize and length | `normalize_givesLengthOne`, `normalize_zeroVector_staysZero_withLengthZero`, `length_ofVector` | length 1 in the same direction; the zero vector stays (0,0,0) with length 0; lengths 5 and 7 |
| No side effects | `results_areUnchangeable_andOperandsStayUnchanged` | results are new unchangeable vectors; the operand keeps its values and is not marked normalized |
| Wrong operands | `mixedOrMissingOperands_giveNothing` | vector with number in addition, vector × vector in multiplication, Nothing and non-vectors give Nothing |
| Comparison | `compareEqual_worksForVectorsNow` | `compareEqual` and `compareNotEqual` work for vectors, since subtraction of vectors works now |

- **Assumes:** only values of type `vector` count as vectors; a `Direction` value (from position − position) is not accepted.

### `DirectionToReferenceTest`

`src/test/java/org/socialworld/calculation/expressions/DirectionToReferenceTest.java`

The expression of the tag `<ActionDir>L;kz;(ox,oy,oz);(fx,fy,fz)</ActionDir>` (ERD X2, step X2.1b), evaluated only through an argument list with `referencePosition` and `actorPosition`, without simulation.

| Group | Tests | Checks |
|---|---|---|
| To or away | `negativeLength_pointsAwayFromTheReference`, `positiveLength_pointsToTheReference` | reference (0,0,0), actor (3000,4000,0): L = −5 gives (3,4,0), L = +5 gives (−3,−4,0) |
| Height | `kzZero_ignoresTheHeight_andKeepsTheLength`, `kzOne_isSpatial_andTheOffsetIsAddedAfterwards` | kz = 0 drops the height difference and keeps length L; kz = 1 normalizes in space, the offset comes on top |
| Fallback | `samePlace_givesTheFallbackPlusOffset`, `belowMinimalDistance_givesTheFallback`, `missingPosition_givesTheFallback` | same place, distance below 100 mm = 0.1 m (also when only the height differs and kz = 0), or a missing position give the fallback, plus the offset |
| Optional parts | `missingParts_meanNoOffsetAndNoFallback` | without offset and fallback both are (0,0,0) |
| Formula | `wrongFormulas_giveAnInvalidExpression` | too few or too many parts, no number, no vector of three numbers: the expression is invalid |
| Sharing | `sameParameters_shareTheFuncID` | equal parameters (blanks do not matter) share one function and its func_id |

- **Assumes:** both positions are values of type `vector` in millimetres; what the reference is, is decided by the place that evaluates the rule (ERD: the event position, from X2.2 on).
- **Not checked:** the tag inside `CreateActionExpression` (building a whole action needs the simulation); that comes with X2.2 and the run.

### `VectorTest`

`src/test/java/org/socialworld/calculation/geometry/VectorTest.java`

| Test | Checks |
|---|---|
| `normalize_nonZero_isNormalizedWithLengthOne` | (3,4,0) becomes (0.6,0.8,0), is marked normalized, length 1 |
| `normalize_zeroVector_isNotNormalized_andHasLengthZero` | the zero vector stays (0,0,0), is not marked normalized, length 0 (before 2026-11-19 it was marked and `length()` gave 1) |
| `normalize_tinyVector_becomesZeroVector_withLengthZero` | a vector shorter than 0.00001 becomes the zero vector with length 0 |
| `mulComponents_multipliesInPlace_componentByComponent` | (2,3,4) · (−1,0.5,0) = (−2,1.5,0), in place |
| `mulComponents_resetsNormalizedFlag` | after the product the length is calculated again |
| `mulComponents_onUnchangeableVector_throws` | an unchangeable vector refuses the change |
| `mulComponents_onNothing_staysNothing` | the Nothing vector stays unchanged |

---

### `CarriedFollowTest`

`src/test/java/org/socialworld/calculation/application/CarriedFollowTest.java`

A carried object (connection `carried`, inventory concept V2, 2026-11-23) has its own absolute position: the position of its carrier plus a fixed offset per place (`Inventory.offsetOf`). After every position step and every relocation of the carrier, the carried objects get the technical event `followCarrier` (514); the PositionCalculator sets their position and lets the search by position follow. A carried object ignores every other event: no own step, no push, no blow.

| Test | Checks |
|---|---|
| `followPosition_isCarrierPlusOffset_andLeavesBothAlone` | carrier (1000, 2000, 0) + offset (0, 0, 800) gives (1000, 2000, 800); carrier and offset stay as they were |
| `followPosition_afterAStep_keepsThePlace_noDrift` | over 1000 steps the left shoe stays at x + 150, z − 800 of its carrier (within 0.01 mm: the offset is added anew each time) |
| `aCarriedObject_ignoresEverythingButFollowCarrier` | carried: position step, push and active move stop are ignored, followCarrier is not; free objects as before |
| `followCarrier_isATechnicalEvent` | followCarrier lies in the technical block (530) |
| `offsetsPerPlace_asAtTheStartOfTheSimulation` | head z + 800, upper body + 300, legs − 400, left sock x + 150, right shoe x − 150, right hand x − 300, back y − 200, mouth and belt 0 |

- **Since 2026-11-24 (protection concept S2):** `followCarrier` and `letCarriedFollow` are package-private in `SimulationObject`; the PositionCalculator lets the carried objects follow through the write access of the carrier (`HiddenSimulationObject.letCarriedFollow`, grant `position`).
- **Not checked:** `followCarrier` and `letCarriedFollow` in the running PositionCalculator (they need states and write access); the offset does not turn with the carrier.

### `InventoryCalculatorTest`

`src/test/java/org/socialworld/calculation/application/InventoryCalculatorTest.java`

The InventoryCalculator (inventory concept V4, 2026-11-23) changes the own inventory by `selfInventoryTake` and `selfInventoryDrop`, at once in the thread of the event, with the write access of the holder (grant `inventory`). Take: the item is free, at most 1 m away on the ground, and goes into a free hand; putting it on the place lets the holder carry it. Drop: a hand is emptied, the item stays where it is. ActionEquip passes the item and the place (`equip_item`, `equip_inventoryPlace`) as event parameters.

| Test | Checks |
|---|---|
| `take_theRequestedHand_ifItIsFree` | a requested hand is taken if it is free, else nothing |
| `take_withoutAHand_theRightOne_elseTheLeftOne` | without a hand the right one, else the left one, else none; another place counts as none given |
| `drop_theRequestedHand_ifItHoldsSomething_elseRightThenLeft` | the requested hand if it holds something; without one right, then left; empty hands give none |
| `reach_isOneMetreOnTheGround` | 1 m exactly is in reach, 1.001 m is not; the height does not count |
| `theInventoryEvents_areTheSelfInventoryEvents` | take, drop, get are self inventory events; the target event and a move are not |
| `switch_goesToTheOtherHand` | left ↔ right; no other hand for a belt place |
| `theToken_belongsToTheClusterInventory_notToPosition` | the token of the calculator is valid and belongs to the cluster `inventory` (81), no longer to `position` |
| `theClusterInventory_readsObjectAndPosition` | the cluster `inventory` may use exactly `object`, `pathToPosition` and `position` |
| `theStartEquipment_onlyWithAValidTokenOfTheClusterCore` | `isCoreToken`: a valid core token yes; an invalid one, inventory, attributeArray and none no |
| `theStartEquipment_withAnotherToken_changesNothing` | `startPutToInventory` and `startPutIntoContainer` with an attributeArray token give false |
| `takingGettingAndEating_teachTheMainMaterial_throughTheGrantMaterialImages` | `learnFrom` with the grants inventory and materialImages: a steel knife (steel 70, wood 30) twice gives 2 encounters with steel, none with wood (M11 N10) |
| `withoutGrant_withoutCap_orWithoutComposition_nothingIsLearned` | only the grant inventory, cap 0, a knife without composition, no thing: false, no image |
| `animalsTakeWithTheMouth_humansWithTheHands` | `takesWithTheMouth`: Husky and Chicken yes, Human and Knife no, null no; by class (an object would need the database) |
| `liesFree_aThingThatNobodyCarries_neverNothing` | E3.4: `liesFree` (open answer of the cluster inventory) for a knife nobody carries true, for nothing and null false; a carried thing is not checked here (needs a holder with state) |
| `dropping_emptiesTheMouth_ofAnAnimal_orIfItIsAskedFor` | `dropsFromTheMouth` (2026-12-28) |

- **Own rail (protection concept S1, 2026-11-24):** the calculator has its own cluster `inventory` (81) instead of `position`; it reads the item and the positions (reach) and writes only by the write access of the holder. `PropertyProtection.checkHasUseAsPermission` still answers true for every use (TEMP_SOLUTION), so the list of the cluster is not yet enforced.
- **Start equipment (protection concept S2, E7, 2026-11-24):** `Simulation.equip` puts the pieces on their places and into the containers through `startPutToInventory` (the HiddenHuman of the holder, grant `inventory`) and `startPutIntoContainer` (`putInside` with the token of the calculator); both only with the token `core`. Containers are filled by `putInside(token, item)` and emptied by `takeOut(token, item)`, only with the token of the cluster inventory.
- **V5 (2026-11-23):** switch (into the other, free hand), set (from a hand onto a place, else into the container there, `ContainerContent`), get (an item on a place or in a container of the holder, or the object on a place, into a free hand).
- **Learning (build plan M11 N10, 2026-12-15):** after a successful take and get, and at eatUp before the food leaves the simulation, `learnFrom` counts one encounter with the main material and all features of the thing; the cap comes once from swcat_interpretation (missing: nothing is learned). The rail of the inventory has the grants inventory and materialImages (StateAnimal). Drop, switch and set teach nothing.
- **Needs:** the database for the two learning tests (the knife and the human get a state, and a state reads its `CacheTableState…` when it is created); without it they skip themselves (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-12-15, after they failed on GitHub CI with a NullPointerException). The other ten need no database.
- **Taking with the mouth (animal plan E3.2, 2026-12-23):** an animal that is no humanoid takes into the free mouth instead of a hand; the next eat rule finds the food there.
- **Not checked:** the calculator with a real event, holder and item (it needs the running simulation).

### `EatUpTest`

`src/test/java/org/socialworld/calculation/application/EatUpTest.java`

When an eat action is done (not when it is only interrupted), the ActionHandler calls `Animal.eatUp`; the technical event `eatUp` (531) goes at once to the InventoryCalculator, which takes what is eatable out of the mouth and out of the simulation (`ObjectMaster.removeSimulationObject` with the token of the cluster inventory since 2026-11-24: out of the search by position and out of the object master; before, `Simulation.removeSimulationObject` for the cluster position). It is eaten up as a whole (inventory concept V6, D3, 2026-11-23).

| Test | Checks |
|---|---|
| `eatUp_isATechnicalEvent` | eatUp lies in the technical block (531) |
| `whatIsEatable_isEatenUp_nothingElse` | bread and herb are eaten up; beer (drinking), a knife, nothing and null are not |
| `anObjectThatWasNeverInTheSearch_canBeRemoved_withoutHarm` | `ObjectByPositionSearch.remove` leaves an object alone that was never added |

- **Needs:** for `anObjectThatWasNeverInTheSearch_canBeRemoved_withoutHarm` a reachable database, it only reads: the nodes of the search get `ObjectMaster.getInstance()`, whose loaders and creators reach MariaDB. Without a database it is skipped (`DatabaseAssumptions.assumeDatabaseIsAvailable`, 2026-11-24, after it failed on GitHub CI). The other two tests need no database.

- **Not checked:** the eat action ending in the ActionHandler and the removing from the object master (they need the running simulation).

### `InventoryQuestionsTest`

`src/test/java/org/socialworld/calculation/application/InventoryQuestionsTest.java`

Routines stage 2, S2.6 (2026-12-27).

| Test | Checks |
|---|---|
| `aCertainThing_orAnyOfTheKind` | inHand, inMouth, held |
| `aFreeHand_isTheMouthForAnAnimal` | handFree |
| `withoutAThing_nothingLiesFreeOrIsInReach` | liesFree and inReach need the thing |
| `aTool_isFoundAsFoodIs_inHandsPlacesAndContainers` | the search is not only for food |
| `thePlaceToStore_isBeltOrBack_thenAContainer_thePurseOnlyForValuables` | the place left open by a step |
| `whatIsInTheHands_isDescribed_withThePlaceItCouldGoTo` | the text for the line `ROUTINE_END` (2026-12-28): thing, place to store or "no place", empty; an animal has its mouth |
| `aThingIsDropped_fromTheHandItIsIn` | the hand for dropping |
| `theRealInventory_answersOnlyTheClusterCore` | with another cluster the inventory looks empty |

- **Needs:** the database for the last test.
- **Not checked:** `inReach` with real positions.

### `FoodInInventoryTest`

`src/test/java/org/socialworld/calculation/application/FoodInInventoryTest.java`

Eating, level 1, step 1 (2026-12-16): before a meal the food goes from the own inventory into the mouth with the existing equip actions (`getItemFromInventory` into a hand, `setItemToInventory` from the hand to the mouth). `FoodInInventory.find` says where the next thing to eat is: first the hands (right, then left), then the other places in the order of `InventoryPlace`, then the contents of the containers on them. Only `IEatable` (liquids are drinkable), one level of containers (as `getItemFromInventory` takes only from a container on a place), not the mouth. `InventoryCalculator.findFood(state)` calls it with the token of the cluster inventory, which may read the contents of containers.

| Test | Checks |
|---|---|
| `anEmptyInventory_hasNoFood` | nothing found: where `nowhere`, place `noWhere`, no object |
| `foodInAHand_comesFirst_theRightHandBeforeTheLeft` | bread in the left hand beats an apple on the belt; an apple in the right hand beats the bread |
| `foodOnAPlace_comesBeforeFoodInAContainer` | bread in the satchel is found (`container`, place `bag`); an apple on the belt comes first (`place`, `belt2`) |
| `onlyEatableThings_countNotDrinksAndNotOtherThings` | beer and caps in hand, on the head and in the satchel: nothing found |
| `foodTheBeingDoesNotEat_isPassedOver` | animal plan E4 (2026-12-21): with a filter that takes only apples, the bread in the hand is passed over and the apple on the belt found; a filter that takes nothing finds nothing (`InventoryCalculator.findFood` passes `IFeeding.eats`) |
| `theMouth_isNotSearched` | bread in the mouth: nothing found |
| `aContainerInAContainer_isNotSearched` | bread in a satchel in a satchel on the back: nothing found |

- **Needs:** no database; the places and the contents are given as maps.
- **Not checked:** `InventoryCalculator.findFood` with a real state (needs the state with its database tables).

## Not Covered

- `Expression` as a whole: only indirectly, through `KnowledgeElementLinesVsJsonTest`, the composer, `BranchingProbabilityTest`, the rule test and `SequenceTest`.
