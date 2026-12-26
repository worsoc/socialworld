# Tests: Map and MCT

Part of the [test overview](TESTS.md): ground and volume (cubes) and the Map Creation Tool.

**8 test classes, 91 tests.**

## Conventions

- **Directions on the map.** Corner bits are bit0 = SO, bit1 = SW, bit2 = NO, bit3 = NW. Inside a tile x points east and y points north. On the map, rows grow to the south.
- **Tile sizes.** Small = 1 m (`CUBE_SIZE_TILE_SMALL`), medium = 9 m, large = 81 m. One step of a tile is always 1 m high.

---

## Overview

| Area | Test class | Tests | Checks | Skipped when |
|---|---|--:|---|---|
| Map | `CubeSurfaceTest` | 15 | cube addresses against a surface computed independently | – |
| Map | `CubeTileAnalysisTest` | 11 | which tiles exist, their statistics and families | – |
| Map | `CubeCatalogTest` | 12 | catalog equals `createTile`, `isFilled` | – |
| MCT | `TileGridCubesTest` | 11 | map positions → cubes, against `LTileRaster` | – |
| Ground | `GroundCellTest` | 12 | one cell of a GTE map as the ground of the simulation: origin, material per meter, height, inclination, loading a `.map` file, the fingerprint for `sw_world` | – |
| Ground | `GroundConfigTest` | 8 | which ground `application.properties` names (`map.file`, `map.cell`), and no ground without it or when it cannot be loaded | – |
| Ground | `WorldGroundTest` | 9 | the ground service: no ground anywhere without a cell, the cell's answers inside it, no ground outside; the notice when a saved world is loaded on another ground | – |
| Ground | `GroundPhysicsTest` | 13 | how the ground acts on movement: speed factor and friction per material, Tobler's slope factor, the rise in the walking direction, which steps are blocked (steeper than 45°, from land into water unless swimming) | – |

---

## Map: Cubes

### `CubeSurfaceTest`

`src/test/java/org/socialworld/map/cubes/CubeSurfaceTest.java`

Checks the addresses that `createTile` produces against a surface that the test **computes itself, from the corner heights only**, independently of the planes in the cube classes. Per tile:

1. The mean height of the cubes lies between the exact value and the exact value plus a margin of about one cube edge.
2. No cube lies completely above the surface.
3. On a 24 × 24 grid, a point one margin below the surface is covered and a point one margin above it is not.
4. A point 10⁻⁶ m below the surface is covered: a cube that the surface runs through is filled.

| Test | Checks |
|---|---|
| `standardTiles_small / _medium / _large` | tiles 0–15 at several ground heights, depth 4 (S, M) or 5 (L) |
| `aSmallDepth_neverLeavesOutTheSurface` | tiles 0–15, M at the ground heights 0–8 and depths 1–3, L at 0, 1, 2, 4, 13, 30, 80 and depths 1–4: the ground is divided finer than these depths and must not leave out the surface |
| `aCubeCreatesTheSameTileAsANewOne_whenItIsUsedAgain` | `createTile` twice on one object (tile 7, then 1; S, M, L, small adapter 105, then 331) gives the same addresses as a new object |
| `flatTiles_areExact` | tiles 0 and 15 give exactly the ground height or ground height + 1, only whole layers |
| `tilesWithTwoLevels_mediumAndLarge` | tiles 16–19 (from base − 1 to base + 1) |
| `tilesWithTwoLevels_notPossibleOnSmallTile` | tiles 16–19 on a small tile (height 0) are refused because of the size |
| `standardTiles_unknownNumber` | standard numbers −1, 20, 31, 101 (S, M) are refused with a clear message |
| `cubes_refuseSizesAndHeightsThatDoNotExist` | sizes 0, 3, 27, heights −1 and the size itself, and large adapters are refused; height size − 1 is accepted |
| `tilesWithTwoLevels_needHeightOffset` | tiles 16–19 at height 0 are refused |
| `adapterTiles_unknownNumber` | unknown adapter numbers are refused |
| `adapterTiles_small / _medium` | all 16 adapter families, 9 steps of 1/9 m each |
| `cubesOfDifferentSizes_doNotAffectEachOther` | cubes of other sizes created in between change nothing (no shared static state) |

- **Assumes:** standard tile = corner bits of the tile number. The diagonal fold is SW–NO for tiles 1, 6, 7, 8, 14 and SO–NW for all others. Adapter families rise along one edge by 1/9 m per tile.
- **Note:** for medium adapters depth 5 is needed, because at depth 4 the cubes are as high as the 1/9 m steps.

### `CubeTileAnalysisTest`

`src/test/java/org/socialworld/map/cubes/CubeTileAnalysisTest.java`

| Test | Checks |
|---|---|
| `choices_matchTheRulesOfTheSizes` | S: 16 standard tiles (no 16–19); M, L: 20 each; adapters only for M (144); minimum and maximum heights (S 0, L 80) |
| `everyChoiceCanBeCreated_atItsLowestAndHighestHeight` | every tile at its height limits can be created without an error |
| `statistics_ofARidgeTile` | mean height, lowest and highest surface of tile 7 (L) |
| `surfaceHeight_followsTheCorners_andStopsAtTheGround` | `surfaceHeightAt` of tile 1 |
| `cubesAndAddresses_belongTogether` | `findCube` finds the cube from its centre; the edge fits the length of the address |
| `cubesInColumn_reachFromTheBottomToTheTop_withoutGaps` | a column of cubes reaches from 0 to the surface without gaps |
| `findingCubes_givesTheSameAsLookingAtEveryCube` | `findCube` and `findCubesInColumn` give the same cubes as looking at every cube, also for columns with gaps; outside the tile and for NaN there is none |
| `familyTiles_fitTogetherAtTheirEdges_andRiseByOneLevel` | within an adapter family the edges meet seamlessly; over 9 tiles one edge rises by 1 m |
| `groundAddresses_canBeLongerThanTheDepth` | addresses below the surface can be longer than the depth |
| `emptyTile_hasNoAddresses` | tile 0 at height 0 is empty |
| `edgeDescription` | edge lengths as text (`1 m`, `1/3 m`, `3 m`, `1/9 m`) |

### `CubeCatalogTest`

`src/test/java/org/socialworld/map/cubes/CubeCatalogTest.java`

The catalog holds one tree per tile type (1/9 m for S and M, 1/3 m for L). The map only keeps the tile number and its height.

| Test | Checks |
|---|---|
| `catalog_holdsTheSameCubesAsCreateTile_small / _medium / _large` | for every tile and height (L: samples 1, 2, 3, 13, 27, 80) the catalog gives the same addresses as `createTile` |
| `state_ofAFlatTile_followsTheHeight` | `FULL` / `PARTIAL` / `EMPTY` for addresses of a flat tile |
| `state_ofTheLowestFlatTile_isEmpty` | tile 0 at height 0 is empty |
| `isFilled_followsTheSurface` | `isFilled` below and above the surface, and outside the tile |
| `aTileThatReachesBelowItsHeight_hasItsGroundOneLevelLower` | tile 16 reaches 1 m below its height |
| `heightsOfTheMap_canLieOutsideTheCube` | negative heights and heights above the cube work; impossible combinations are refused |
| `allHeightsOfATileType_shareOneTree` | all heights share the same tree |
| `addresses_mustFitIntoTheDepth` | addresses that are too long or contain invalid letters are refused |
| `impossibleTiles_areRefused` | e.g. tile 16 on S, tile 101 on L, M at height 9, an unknown size |
| `pointsJustBeforeTheEdge_belongToTheTile_andNaNIsNoPosition` | on S, M and L, points 10⁻⁶ to 10⁻¹² m before the east and north edge are filled, the edge itself is outside; NaN as x, y or z is not filled |

- **Assumes:** only the merged form is comparable, because `createTile` does not merge cubes below the surface.

---

## MCT

### `TileGridCubesTest`

`src/test/java/org/socialworld/tools/mct/TileGridCubesTest.java`

`TileGridCubes` answers `isFilled(east, south, height)` for map positions through `CubeCatalog`. So far nothing calls it outside the tests.

| Test | Checks |
|---|---|
| `aRealRaster_followsTheSurfaceOfLTileRaster` | the first height raster of a generated world (in the code, 81 L tiles): at 243 × 243 points, just below the `LTileRaster` surface is filled and 0.34 m above it is not |
| `theCornersOfEveryTile_lieOnTheHeightsOfTileInfo` | for tiles 0–19, on L and on M inside L, the corners lie on `TileInfo.getOffset` |
| `twoOppositeRaisedCorners_formARidge` | tiles 6 and 9 form a ridge in the middle, as in `LTileRaster` |
| `theNextRow_isTheSouthernNeighbour` | row + 1 lies to the south |
| `aPointOnTheNorthEdgeOfATile_belongsToThatTile` | edge points belong to the tile |
| `aPointJustBeforeTheEastEdgeOfAnInnerTile_belongsToThatTile` | 10⁻⁷ and 10⁻⁹ m before the east edge of the first tile it is still filled, on the edge the lower neighbour counts |
| `heightsOfTheMap_canLieOutsideTheCubeOfTheTile` | heights −3 and 100 |
| `subGrids_leadDownToSmallTiles` | L → M → S, overall edge 729 m |
| `adapterTiles_areFound` | medium adapter 309 |
| `besideTheGrid_nothingIsFilled` | outside the map nothing is filled |
| `tilesWithoutCubes_areReported` | `todo`, `smallSpecial`, impossible height and `null` give `IllegalStateException` |

- **Assumes:** a map grid has 9 × 9 tiles. The map counts from the top left to the bottom right, and inside the tile y points north.
- **Not checked yet:** a real map with M and S tiles, because the generators only make L maps so far.

---

## Ground

The ground of the simulation (ground concept H1, 2026-12-01; until H1a the ground logic was in the ACT's `ActionTerrain`): one macro cell of a GTE map (`.map`), 729 × 729 m, the origin of the simulation in its middle. The simulation counts x to the east and y to the north in millimetres, the GTE y to the south in metres. Material per square metre (meter delta before the meso field, 99 inherits), height from the `LTileRaster` of the cell plus its offset. Without a cell, and outside it, there is no ground. The maps are built in memory; two tests write a temporary `.map` file, nothing else.

### `GroundCellTest`

| Test | Checks |
|---|---|
| `putsTheOriginIntoTheMiddleOfTheCell` | without a chosen cell the middle cell of the map ([1,1] of 2 × 2); position 0 is 364.5 m into the cell; y to the north is y to the south in the GTE |
| `showsOnlyTheChosenCell` | the material comes from the chosen cell only |
| `takesTheMeterDeltaBeforeTheMesoField` | a meter delta wins over its meso field, the neighbouring metres keep the meso material |
| `hasNoGroundOutsideTheCell` | beyond ±364.5 m there is no material (`NO_MATERIAL`) |
| `readsTheHeightFromTheRasterPlusOffset` | height = raster height at the tile position + offset; NaN outside the cell and for a cell without raster |
| `isFlatOnAFlatRaster` | a flat raster gives inclination 0, at the edge of the cell too (one-sided difference) |
| `measuresTheInclinationAlongTheAxesOfTheSimulation` | on the real raster of `TileGridCubesTest`: the rise to the east and to the north and the inclination match the raster at many points |
| `loadsACellFromAMapFileOfTheGte` | a map written by `GlobalTerrainExporter` and read again gives the same material and height; another cell without raster has no heights |
| `refusesACellOutsideTheMap` | a cell outside the map is refused with an `IOException` naming it |
| `fingerprint_isTheSameForTheSameCell_alsoReadFromAFile` | ground concept H1c (Q2): 64 hex digits (SHA-256 over material, raster and offset); the same cell gives the same fingerprint, also when read from a written `.map` |
| `fingerprint_differsForAnotherCellOrAChangedCell` | another cell, one square meter of another material, another offset, another raster: each gives another fingerprint |
| `fingerprint_ofACellWithoutRaster_differsFromOneWithRaster` | a cell without height raster has a fingerprint too, different from the same cell with a flat raster |

### `GroundConfigTest`

Decision Q1 (ground concept H1b, 2026-12-01): the map and its cell come from `application.properties`, the path holds only on one computer. Without the file (as in CI) or without `map.file` there is no ground and no error (Q6). The tests pass the properties directly and never read `application.properties`; maps are written to temporary files.

| Test | Checks |
|---|---|
| `withoutProperties_noGround_notFailed` | no `application.properties`: no ground, not counted as a failure, the line says why |
| `withoutMapFile_noGround_notFailed` | `map.file` missing or blank: no ground, not a failure |
| `missingFile_noGround_failed` | `map.file` names no file: no ground, a failure naming the path |
| `invalidCell_noGround_failed` | `map.cell` that is not `x,y`: no ground, a failure naming the text |
| `cellOutsideTheMap_noGround_failed` | a cell outside the map: no ground, a failure naming the cell |
| `fileAndCell_loadThatCell` | file and cell (blanks allowed) load that cell; the line names cell, map size and file name |
| `fileWithoutCell_loadsTheMiddleCell` | without `map.cell` the cell in the middle of the map |
| `parseCell_readsXY_emptyIsTheMiddle` | `"16,4"` is the cell, empty is the middle, anything else is refused |

### `WorldGroundTest`

| Test | Checks |
|---|---|
| `none_hasNoGroundAnywhere` | without a cell: no material, height NaN and no z (`groundZ`), no gradient, inclination NaN, "Boden: keiner", no fingerprint (NULL in `sw_world`) |
| `ofNull_isNone` | a ground of no cell is the same as no ground |
| `withACell_answersFromTheCell` | material, height (raster + offset), z in millimeters (`groundZ`, H2), gradient, inclination and the fingerprint come from the cell |
| `withACell_hasNoGroundOutsideIt` | outside the cell there is no ground |
| `describe_namesCellMapAndHeights` | the line for the console names the cell, the size of the map, the heights and the span |
| `noticeOnLoad_silentForTheSameGround_orNoGroundAtAll` | ground concept H1d: the same fingerprint (another String object), or no ground on both sides, gives no notice |
| `noticeOnLoad_namesBothGrounds_whenTheyDiffer` | two fingerprints: a notice with the first 12 digits of both, the world is loaded anyway |
| `noticeOnLoad_savedWithoutGround_nowWithGround` | saved without ground, loaded with one: a notice naming the ground of now |
| `noticeOnLoad_savedWithGround_nowWithout` | saved on a ground, loaded without one: a notice naming the saved ground |

### `GroundPhysicsTest`

Ground concept H3a (section 10.7, 2026-12-03): the numbers and pure functions of `GroundPhysics`, not yet used by the movement. The values per material are placeholders; the tests check their order and the Tobler values, not every number.

| Test | Checks |
|---|---|
| `everyMaterial_hasASpeedFactorAndAFriction` | every `GroundMaterial` has 0 < m ≤ 1 and 0 < μ < 1 |
| `speedFactor_grassIsNormal_sandAndMudAreSlower` | grass 1, sand 0.7, mud 0.5, water the wading factor |
| `withoutGround_speedFactorOne_frictionNaN` | `NO_MATERIAL` and unknown ids: m = 1, μ NaN (then the old damping applies) |
| `unknownId_isNoGround_notWater` | an unknown id is no ground, not water (unlike the fallback of `GroundMaterial.fromGteId`); water and salt water are water |
| `friction_iceSlidesFirst_grassHolds` | sliding angle atan μ: ice about 6°, grass about 31° |
| `slopeFactor_followsTobler_flatIsOne` | flat 1, −5 % 1.19, +10 % 0.70, +30 % 0.35, −50 % 0.25; NaN counts as flat |
| `slopeFactor_fastestSlightlyDownhill` | the maximum lies at −5 %, steeper uphill is slower |
| `riseAlong_takesTheRiseInTheWalkingDirection` | rise along the direction, independent of its length; across the slope 0 |
| `riseAlong_zeroWithoutGradientOrDirection` | no gradient or no direction gives 0 |
| `isPassable_notSteeperThan45Degrees` | a rise of exactly ±1 may be walked, more not |
| `isPassable_notFromLandIntoWater_butOutOfIt` | land → water blocked; water → land and water → water allowed (E11); no ground and leaving the cell allowed |
| `isPassable_aSwimmerMayGoFromLandIntoWater` | animal plan A3b (2026-12-21): a swimmer may go from land into water and salt water, through it and out of it; without swimming as before |
| `isPassable_aSwimmerToo_notSteeperThan45Degrees` | more than 45° stays blocked for a swimmer as well |

---

## Not Covered

- MCT generators and `MapPanel`: no tests; `TileGridCubes` has no caller yet.
