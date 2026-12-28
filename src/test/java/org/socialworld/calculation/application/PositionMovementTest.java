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
package org.socialworld.calculation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.Position;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.attributes.GroundMaterial;
import org.socialworld.core.EventType;
import org.socialworld.map.ground.GroundCell;
import org.socialworld.map.ground.GroundPhysics;
import org.socialworld.map.ground.WorldGround;
import org.socialworld.tools.glblTerrainEditor.MacroMap;
import org.socialworld.tools.mct.LTileRaster;

/**
 * The vector arithmetic of the technical position movement (movement concept 2026-11-19, M2 and M3)
 * and the technical event types, without simulation.
 */
public class PositionMovementTest {

  private static final float EPS = 0.001f;

  private static void assertVector(Vector v, float x, float y, float z) {
    assertThat(v.getX()).isCloseTo(x, within(EPS));
    assertThat(v.getY()).isCloseTo(y, within(EPS));
    assertThat(v.getZ()).isCloseTo(z, within(EPS));
  }

  @Test
  void unit_hasLengthOne_andTheZeroVectorStaysZero() {
    assertVector(PositionCalculator.unit(new Vector(3, 4, 0)), 0.6f, 0.8f, 0);
    assertVector(PositionCalculator.unit(new Vector(0, 0, 0)), 0, 0, 0);
    assertThat(PositionCalculator.length(PositionCalculator.unit(new Vector(0, 0, 0)))).isEqualTo(0f);
  }

  @Test
  void impulse_isAddedOnce_toThePassiveVelocity() {
    Vector passive = new Vector(100, 0, 0);

    // direction (0, 2, 0) is used as unit direction, strength 200 mm/s
    Vector afterPush = PositionCalculator.addImpulse(passive, new Vector(0, 2, 0), 200);

    assertVector(afterPush, 100, 200, 0);
    // the passive velocity is the starting value, it is not changed in place
    assertVector(passive, 100, 0, 0);
  }

  @Test
  void impulseWithoutDirection_changesNothing() {
    assertVector(PositionCalculator.addImpulse(new Vector(5, 5, 0), new Vector(0, 0, 0), 200), 5, 5, 0);
  }

  @Test
  void friction_halvesThePassiveVelocityPerSecond_andEndsInRest() {
    assertThat(PositionCalculator.FRICTION_PER_SECOND).isEqualTo(0.5f);

    Vector passive = new Vector(400, 0, 0);
    passive = PositionCalculator.damped(passive);
    assertVector(passive, 200, 0, 0);

    for (int second = 0; second < 20; second++) {
      passive = PositionCalculator.damped(passive);
    }
    // below MIN_SPEED it is rest, not an endless creep
    assertThat(passive.is000()).isTrue();
  }

  @Test
  void friction_restBelowFiftyMillimetersPerSecond() {
    assertThat(PositionCalculator.MIN_SPEED).isEqualTo(50f);
    // 120 halves to 60: still moving; 60 halves to 30: rest
    Vector passive = PositionCalculator.damped(new Vector(120, 0, 0));
    assertVector(passive, 60, 0, 0);
    assertThat(PositionCalculator.damped(passive).is000()).isTrue();
  }

  @Test
  void bystanderPush_isAFifthOfTheVelocityOfTheMover() {
    assertThat(PositionCalculator.bystanderPush(500f)).isEqualTo(100f);
    assertThat(PositionCalculator.bystanderPush(1400f)).isEqualTo(280f);
    assertThat(PositionCalculator.bystanderPush(4000f)).isEqualTo(800f);
    assertThat(PositionCalculator.bystanderPush(0f)).isEqualTo(0f);
  }

  @Test
  void stepMovesBySumTimesOneSecond() {
    Vector active = new Vector(100, 0, 0);
    Vector passive = new Vector(0, 50, 0);

    Vector step = PositionCalculator.scaled(PositionCalculator.sumOf(active, passive), PositionCalculator.STEP_SECONDS);

    assertVector(step, 100, 50, 0);
  }

  @Test
  void technicalEventTypes_lieOutsideAllCategories() {
    for (EventType type : new EventType[] { EventType.positionStep, EventType.activeMoveStop }) {
      assertThat(type.isTechnical()).as(type.name()).isTrue();
      assertThat(type.isEventToCauserItself()).as(type.name()).isFalse();
      assertThat(type.isEventToTarget()).as(type.name()).isFalse();
      assertThat(type.isEventToCandidates()).as(type.name()).isFalse();
      assertThat(type.isEventToPercipient()).as(type.name()).isFalse();
      // they never pass the gate of the EventMaster route, they use the bypass
      assertThat(type.isRelevantForChangingPosition()).as(type.name()).isFalse();
    }
    assertThat(EventType.positionStep.getIndex()).isEqualTo(528);
    assertThat(EventType.activeMoveStop.getIndex()).isEqualTo(529);
    assertThat(EventType.selfMoveWalk.isTechnical()).isFalse();
  }

  @Test
  void technicalEventTypes_haveTheirOwnBlockBehindAllCategories() {
    assertThat(EventType.TECHNICAL_FIRST).isEqualTo(EventType.MAX_EVENT_TYPE);
    assertThat(EventType.TECHNICAL_END).isEqualTo(544);
    for (EventType type : EventType.values()) {
      boolean inBlock = type.getIndex() >= EventType.TECHNICAL_FIRST && type.getIndex() < EventType.TECHNICAL_END;
      // technical exactly in the block, and every other type fits into the pools (index < MAX_EVENT_TYPE)
      assertThat(type.isTechnical()).as(type.name()).isEqualTo(inBlock);
      if (!type.isTechnical()) assertThat(type.getIndex()).as(type.name()).isLessThan(EventType.MAX_EVENT_TYPE);
    }
    // the first places of the blocks are empty again, as 0 (nothing) and 384
    for (int index : new int[] { 128, 256, 384 }) {
      assertThat(EventType.getEventType(index)).as("index " + index).isIn(EventType.nothing, null);
    }
    assertThat(EventType.getEventType(528)).isEqualTo(EventType.positionStep);
  }

  @Test
  void eventKinds_selfMove_candidatesMove_andSleepThroughTheGate() {
    assertThat(EventType.selfMoveWalk.isSelfMove()).isTrue();
    assertThat(EventType.selfMoveFly.isSelfMove()).isTrue();
    assertThat(EventType.selfSleep.isSelfMove()).isFalse();
    assertThat(EventType.candidatesMoveWalk.isCandidatesMove()).isTrue();
    assertThat(EventType.candidatesMoveFly.isCandidatesMove()).isTrue();
    assertThat(EventType.selfMoveWalk.isCandidatesMove()).isFalse();

    // sleeping sets both velocities to 0, so selfSleep must reach the PositionCalculator
    assertThat(EventType.selfSleep.isRelevantForChangingPosition()).isTrue();
  }

  @Test
  void ownCandidatesMove_isIgnored_bystandersAreStillPushed() {
    // the mover itself: only its selfMove counts
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesMoveWalk, true)).isTrue();
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesMoveFly, true)).isTrue();
    // a bystander is pushed
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesMoveWalk, false)).isFalse();
    // the own selfMove is not affected by this rule
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.selfMoveWalk, true)).isFalse();
  }

  @Test
  void ownCandidatesBlow_isIgnored_whoIsHitIsPushed() {
    // the hitter does not push itself (P3, B5)
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesPunchRightFistStraight, true)).isTrue();
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesWeaponClub, true)).isTrue();
    // who is hit is pushed
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesPunchLeftFistUpward, false)).isFalse();
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesWeaponLeftStab, false)).isFalse();
    // other candidate events of the causer, e.g. its scream, are not affected
    assertThat(PositionCalculator.isOwnEventSeenAsCandidate(EventType.candidatesSayScream, true)).isFalse();
  }

  /** @return the event types whose name starts with the prefix; checks their count */
  private static java.util.List<EventType> byPrefix(String prefix, int count) {
    java.util.List<EventType> found = new java.util.ArrayList<>();
    for (EventType type : EventType.values()) {
      if (type.name().startsWith(prefix)) found.add(type);
    }
    assertThat(found).as(prefix).hasSize(count);
    return found;
  }

  @Test
  void blowEventKinds_candidatesBlowAndWeapon() {
    // by name since the new numbering (2026-12-16)
    for (EventType type : byPrefix("candidatesWeapon", 7)) {
      assertThat(type.isCandidatesBlow()).as(type.name()).isTrue();
      assertThat(type.isCandidatesWeapon()).as(type.name()).isTrue();
    }
    for (EventType type : byPrefix("candidatesPunch", 6)) {
      assertThat(type.isCandidatesBlow()).as(type.name()).isTrue();
      assertThat(type.isCandidatesWeapon()).as(type.name()).isFalse();
    }
    assertThat(EventType.candidatesMoveRun.isCandidatesBlow()).isFalse();
    assertThat(EventType.targetPunchRightFistStraight.isCandidatesBlow()).isFalse();
  }

  @Test
  void onlyTheCandidatesEventOfABlowPushes_notTheTargetEvent() {
    // B4: else a target in the cone would be pushed twice
    java.util.List<EventType> targetBlows = new java.util.ArrayList<>(byPrefix("targetWeapon", 7));
    targetBlows.addAll(byPrefix("targetPunch", 6));
    for (EventType type : targetBlows) {
      assertThat(type.isRelevantForChangingPosition()).as(type.name()).isFalse();
    }
    assertThat(EventType.candidatesPunchRightFistStraight.isRelevantForChangingPosition()).isTrue();
    assertThat(EventType.candidatesWeaponClub.isRelevantForChangingPosition()).isTrue();
  }

  @Test
  void blowImpulse_isAShareOfTheEventIntensity_withAnUpperLimit() {
    // intensity 100, power 5000: event intensity 5000
    assertThat(PositionCalculator.blowImpulse(EventType.candidatesPunchRightFistStraight, 5000f)).isEqualTo(500f);
    assertThat(PositionCalculator.blowImpulse(EventType.candidatesWeaponClub, 5000f)).isEqualTo(750f);
    // at most 3000 mm/s, never negative, nothing for no intensity
    assertThat(PositionCalculator.blowImpulse(EventType.candidatesWeaponClub, 1000000f)).isEqualTo(3000f);
    assertThat(PositionCalculator.blowImpulse(EventType.candidatesPunchLeftFistUpward, -100f)).isEqualTo(0f);
    assertThat(PositionCalculator.blowImpulse(EventType.candidatesPunchLeftFistUpward, Float.NaN)).isEqualTo(0f);
  }

  @Test
  void blowPushesAwayFromTheHitter_notAlongItsView() {
    // the hitter looks east (1,0,0), the one hit stands north-east of it: pushed north-east
    Vector away = PositionCalculator.awayFromCauser(new Vector(300, 300, 0), new Vector(1, 0, 0));
    assertVector(away, 0.70710677f, 0.70710677f, 0);
    // standing where the hitter stood: along the blow
    assertVector(PositionCalculator.awayFromCauser(new Vector(0, 0, 0), new Vector(2, 0, 0)), 1, 0, 0);
  }

  // ---------------------------------------------------------------- ground concept H2 (Z2)

  private static final String SLOPED_RASTER = "L_2_0,L_0_0,L_10_-1,L_1_-1,L_17_-1,L_6_-2,L_8_-2,L_0_-2,L_14_-3,L_9_0,L_3_0,L_17_0,L_7_-1,L_11_-1,L_17_-1,L_2_-2,L_14_-3,L_9_-3,L_4_0,L_12_0,L_8_0,L_14_-1,L_12_-1,L_19_-1,L_19_-2,L_19_-3,L_16_-3,L_13_-1,L_14_-1,L_13_-1,L_10_-1,L_14_-2,L_8_-2,L_10_-3,L_11_-4,L_18_-3,L_7_-1,L_10_-1,L_4_-1,L_19_-1,L_19_-2,L_12_-3,L_19_-3,L_12_-4,L_16_-3,L_0_0,L_10_-1,L_14_-2,L_19_-2,L_19_-3,L_13_-4,L_10_-4,L_1_-4,L_6_-4,L_12_-1,L_19_-1,L_19_-2,L_19_-3,L_8_-4,L_5_-4,L_11_-4,L_6_-4,L_9_-4,L_13_-2,L_10_-2,L_10_-3,L_11_-4,L_2_-4,L_4_-4,L_13_-4,L_11_-4,L_18_-3,L_5_-2,L_10_-2,L_11_-3,L_2_-3,L_11_-4,L_3_-4,L_6_-4,L_12_-4,L_16_-3";

  /** the real raster of TileGridCubesTest, offset 100 m: a cell with slopes */
  private static WorldGround slopedGround() {
    String raster = SLOPED_RASTER;
    MacroMap map = new MacroMap(1, 1);
    map.getCell(0, 0).setHeightRaster(LTileRaster.fromTokens(Arrays.asList(raster.split(","))), "test", 100);
    return WorldGround.of(new GroundCell(map));
  }

  @Test
  void onGround_takesTheHeightOfTheGroundAsZ_inMillimeters() {
    WorldGround ground = slopedGround();
    Vector position = new Vector(120000, -45000, 0);

    Vector placed = PositionCalculator.onGround(position, new Vector(1400, 0, 0), ground);

    assertThat((double) placed.getZ()).isCloseTo(ground.groundZ(120000, -45000), within(0.5));
    assertThat((double) placed.getZ()).isCloseTo(ground.heightAt(120000, -45000) * 1000, within(0.5));
    assertVector(placed, 120000, -45000, placed.getZ());
    assertThat(position.getZ()).as("the position itself is not changed").isEqualTo(0);
  }

  @Test
  void onGround_followsTheSlope_fromStepToStep() {
    WorldGround ground = slopedGround();
    // two places of different height in the north west and the south east of the cell
    assertThat(ground.groundZ(-300000, 300000)).isNotEqualTo(ground.groundZ(300000, -300000));
    Vector here = PositionCalculator.onGround(new Vector(-300000, 300000, 999999), Vector.get0Vector(), ground);
    Vector there = PositionCalculator.onGround(new Vector(300000, -300000, 999999), Vector.get0Vector(), ground);

    assertThat((double) here.getZ()).isCloseTo(ground.groundZ(-300000, 300000), within(0.5));
    assertThat((double) there.getZ()).isCloseTo(ground.groundZ(300000, -300000), within(0.5));
    assertThat(here.getZ()).isNotEqualTo(there.getZ());
  }

  @Test
  void placeOnGround_isATechnicalEvent_andACarriedObjectIgnoresIt() {
    // ground concept H2b: the start sets every object on the ground through its own technical event
    assertThat(EventType.placeOnGround.getIndex()).isEqualTo(532);
    assertThat(EventType.getEventType(532)).isEqualTo(EventType.placeOnGround);
    assertThat(EventType.placeOnGround.isTechnical()).isTrue();
    assertThat(org.socialworld.core.TechnicalEvent.PLACE_ON_GROUND.getEventType()).isEqualTo(EventType.placeOnGround);
    // carried or inside a container: it follows its carrier instead (Q4)
    assertThat(PositionCalculator.isIgnoredWhileCarried(EventType.placeOnGround, true)).isTrue();
    assertThat(PositionCalculator.isIgnoredWhileCarried(EventType.placeOnGround, false)).isFalse();
  }

  @Test
  void onGround_whoFlies_keepsZ() {
    Vector placed = PositionCalculator.onGround(new Vector(0, 0, 5000), new Vector(0, 0, 3000), slopedGround());

    assertVector(placed, 0, 0, 5000);
  }

  @Test
  void onGround_withoutGround_orOutsideTheCell_keepsZ() {
    assertVector(PositionCalculator.onGround(new Vector(0, 0, 1234), Vector.get0Vector(), WorldGround.none()), 0, 0, 1234);
    assertVector(PositionCalculator.onGround(new Vector(400000, 0, 1234), Vector.get0Vector(), slopedGround()),
        400000, 0, 1234);
  }

  @Test
  void onGround_aFlatCellWithoutRaster_keepsZ() {
    WorldGround noHeights = WorldGround.of(new GroundCell(new MacroMap(1, 1)));

    assertVector(PositionCalculator.onGround(new Vector(0, 0, 1234), Vector.get0Vector(), noHeights), 0, 0, 1234);
    assertThat(Collections.singletonList(noHeights.hasGround())).containsExactly(true);
  }

  // ---------------------------------------------------------------- ground concept H3b (friction and sliding)

  private static final double ICE = GroundPhysics.friction(GroundMaterial.ice.getGteId());
  private static final double GRASS = GroundPhysics.friction(GroundMaterial.grass.getGteId());

  /** float arithmetic over several seconds: within a tenth of a millimeter per second */
  private static void assertNear(Vector v, float x, float y, float z) {
    assertThat(v.getX()).isCloseTo(x, within(0.1f));
    assertThat(v.getY()).isCloseTo(y, within(0.1f));
    assertThat(v.getZ()).isCloseTo(z, within(0.1f));
  }

  /** rise to the east of an inclination in degrees */
  private static double[] eastRising(double degrees) {
    return new double[] {Math.tan(Math.toRadians(degrees)), 0};
  }

  /** a flat cell, every meter of the given material */
  private static WorldGround flatGroundOf(GroundMaterial material) {
    MacroMap map = new MacroMap(1, 1);
    map.getCell(0, 0).setHeightRaster(LTileRaster.fromTokens(Collections.nCopies(LTileRaster.TILE_COUNT, "L_0_2")),
        "test", 3);
    for (int mx = 0; mx < 81; mx++) {
      for (int my = 0; my < 81; my++) map.getCell(0, 0).setMesoTerrainId(mx, my, material.getGteId());
    }
    return WorldGround.of(new GroundCell(map));
  }

  @Test
  void slidAndRubbed_onFlatGrass_aPushIsGoneAfterOneSecond() {
    // 0.6 × 9810 mm/s² takes off about 5.9 m/s per second
    assertThat(PositionCalculator.slidAndRubbed(new Vector(3000, 0, 0), eastRising(0), GRASS).is000()).isTrue();
    assertThat(PositionCalculator.slidAndRubbed(new Vector(280, 0, 0), eastRising(0), GRASS).is000()).isTrue();
  }

  @Test
  void slidAndRubbed_onFlatIce_glidesOnAndEndsInRest() {
    // μ 0.1: 981 mm/s less per second, the direction stays
    Vector passive = PositionCalculator.slidAndRubbed(new Vector(0, 3000, 0), eastRising(0), ICE);
    assertNear(passive, 0, 3000 - 981, 0);
    passive = PositionCalculator.slidAndRubbed(passive, eastRising(0), ICE);
    assertNear(passive, 0, 3000 - 2 * 981, 0);
    passive = PositionCalculator.slidAndRubbed(passive, eastRising(0), ICE);
    assertNear(passive, 0, 3000 - 3 * 981, 0); // 57 mm/s, still above MIN_SPEED
    assertThat(PositionCalculator.slidAndRubbed(passive, eastRising(0), ICE).is000()).isTrue();
  }

  @Test
  void slidAndRubbed_iceOnA10DegreeSlope_startsToSlideDownhill() {
    // pull 9810 × sin 10° = 1703, friction 0.1 × 9810 × cos 10° = 966: 737 mm/s to the west (downhill)
    Vector passive = PositionCalculator.slidAndRubbed(Vector.get0Vector(), eastRising(10), ICE);

    assertThat(passive.getX()).isCloseTo(-737.4f, within(1f));
    assertThat(passive.getY()).isCloseTo(0f, within(0.01f));
    // the next second it is faster
    assertThat(-PositionCalculator.slidAndRubbed(passive, eastRising(10), ICE).getX()).isCloseTo(2 * 737.4f, within(2f));
  }

  @Test
  void slidAndRubbed_grassOnA10DegreeSlope_holds() {
    // grass slides only from atan 0.6 = 31°
    assertThat(PositionCalculator.slidAndRubbed(Vector.get0Vector(), eastRising(10), GRASS).is000()).isTrue();
    assertThat(PositionCalculator.slidAndRubbed(Vector.get0Vector(), eastRising(30), GRASS).is000()).isTrue();
    assertThat(PositionCalculator.slidAndRubbed(Vector.get0Vector(), eastRising(35), GRASS).getX()).isNegative();
  }

  @Test
  void slidAndRubbed_withoutGradient_isFlat() {
    assertNear(PositionCalculator.slidAndRubbed(new Vector(3000, 0, 0), null, ICE), 3000 - 981, 0, 0);
  }

  @Test
  void passiveAfterStep_onIce_usesItsFriction() {
    Vector passive = PositionCalculator.passiveAfterStep(new Vector(3000, 0, 0), Vector.get0Vector(), new Vector(0, 0, 0),
        flatGroundOf(GroundMaterial.ice));

    assertNear(passive, 3000 - 981, 0, 0);
  }

  @Test
  void passiveAfterStep_withoutGround_outsideTheCell_orFlying_isDampedAsBefore() {
    Vector push = new Vector(3000, 0, 0);
    Vector halved = PositionCalculator.damped(push);
    WorldGround ice = flatGroundOf(GroundMaterial.ice);

    assertNear(PositionCalculator.passiveAfterStep(push, Vector.get0Vector(), new Vector(0, 0, 0), WorldGround.none()),
        halved.getX(), 0, 0);
    assertNear(PositionCalculator.passiveAfterStep(push, Vector.get0Vector(), new Vector(400000, 0, 0), ice),
        halved.getX(), 0, 0);
    assertNear(PositionCalculator.passiveAfterStep(push, new Vector(0, 0, 3000), new Vector(0, 0, 0), ice),
        halved.getX(), 0, 0);
    assertThat(halved.getX()).isEqualTo(1500f);
  }

  // ---------------------------------------------------------------- ground concept H3c (speed and blocked steps)

  /** the sloped raster of slopedGround(), every meter grass */
  private static WorldGround slopedGrassGround() {
    MacroMap map = new MacroMap(1, 1);
    map.getCell(0, 0).setHeightRaster(LTileRaster.fromTokens(Arrays.asList(SLOPED_RASTER.split(","))), "test", 100);
    for (int mx = 0; mx < 81; mx++) {
      for (int my = 0; my < 81; my++) map.getCell(0, 0).setMesoTerrainId(mx, my, GroundMaterial.grass.getGteId());
    }
    return WorldGround.of(new GroundCell(map));
  }

  /** flat; grass west of x = 4.5 m (meso columns 0..40), water east of it */
  private static WorldGround shoreGround() {
    MacroMap map = new MacroMap(1, 1);
    map.getCell(0, 0).setHeightRaster(LTileRaster.fromTokens(Collections.nCopies(LTileRaster.TILE_COUNT, "L_0_2")),
        "test", 3);
    for (int mx = 0; mx < 81; mx++) {
      GroundMaterial material = mx <= 40 ? GroundMaterial.grass : GroundMaterial.water;
      for (int my = 0; my < 81; my++) map.getCell(0, 0).setMesoTerrainId(mx, my, material.getGteId());
    }
    return WorldGround.of(new GroundCell(map));
  }

  @Test
  void effectiveActive_flatGrassIsFull_sandIsSlower() {
    Vector walk = new Vector(1400, 0, 0);

    assertNear(PositionCalculator.effectiveActive(walk, new Vector(0, 0, 0), flatGroundOf(GroundMaterial.grass)), 1400, 0, 0);
    assertNear(PositionCalculator.effectiveActive(walk, new Vector(0, 0, 0), flatGroundOf(GroundMaterial.sand)), 980, 0, 0);
  }

  @Test
  void effectiveActive_withoutGround_outsideTheCell_orFlying_isTheActiveVelocity() {
    Vector walk = new Vector(1400, 0, 0);
    Vector fly = new Vector(1400, 0, 500);
    WorldGround sand = flatGroundOf(GroundMaterial.sand);

    assertNear(PositionCalculator.effectiveActive(walk, new Vector(0, 0, 0), WorldGround.none()), 1400, 0, 0);
    assertNear(PositionCalculator.effectiveActive(walk, new Vector(400000, 0, 0), sand), 1400, 0, 0);
    assertNear(PositionCalculator.effectiveActive(fly, new Vector(0, 0, 0), sand), 1400, 0, 500);
  }

  @Test
  void effectiveActive_uphillSlower_acrossTheSlopeFull_afterTobler() {
    WorldGround ground = slopedGrassGround();
    Vector here = aPlaceOnASlope(ground);
    double[] gradient = ground.gradientAt(here.getX(), here.getY());
    double rise = Math.hypot(gradient[0], gradient[1]);
    assertThat(rise).as("the place lies on a slope").isGreaterThan(0.01);

    // up along the gradient, down against it, and across it
    Vector up = new Vector((float) (1400 * gradient[0] / rise), (float) (1400 * gradient[1] / rise), 0);
    Vector down = scaledBy(up, -1);
    Vector across = new Vector(-up.getY(), up.getX(), 0);

    assertThat(PositionCalculator.length(PositionCalculator.effectiveActive(up, here, ground)))
        .isCloseTo((float) (1400 * GroundPhysics.slopeFactor(rise)), within(0.5f));
    assertThat(PositionCalculator.length(PositionCalculator.effectiveActive(down, here, ground)))
        .isCloseTo((float) (1400 * GroundPhysics.slopeFactor(-rise)), within(0.5f));
    assertThat(PositionCalculator.length(PositionCalculator.effectiveActive(across, here, ground)))
        .isCloseTo(1400f, within(0.5f));
    assertThat(PositionCalculator.length(PositionCalculator.effectiveActive(up, here, ground))).isLessThan(1400f);
    assertThat(PositionCalculator.length(PositionCalculator.effectiveActive(down, here, ground))).isGreaterThan(1400f);
  }

  /** the first place on a 9 m grid inside the cell whose rise is more than 1 % (this raster has at most 1.7 %) */
  private static Vector aPlaceOnASlope(WorldGround ground) {
    for (int x = -300000; x <= 300000; x += 9000) {
      for (int y = -300000; y <= 300000; y += 9000) {
        double[] gradient = ground.gradientAt(x, y);
        if (gradient != null && Math.hypot(gradient[0], gradient[1]) > 0.01) return new Vector(x, y, 0);
      }
    }
    throw new AssertionError("the sloped raster has no slope");
  }

  private static Vector scaledBy(Vector v, float factor) {
    return new Vector(v.getX() * factor, v.getY() * factor, v.getZ() * factor);
  }

  @Test
  void isStepBlocked_fromLandIntoTheWater() {
    WorldGround shore = shoreGround();
    Vector walk = new Vector(1400, 0, 0);
    assertThat(shore.materialAt(0, 0)).isEqualTo(GroundMaterial.grass.getGteId());
    assertThat(shore.materialAt(10000, 0)).isEqualTo(GroundMaterial.water.getGteId());

    assertThat(PositionCalculator.isStepBlocked(new Vector(0, 0, 0), new Vector(10000, 0, 0), walk, shore)).isTrue();
    assertThat(PositionCalculator.isStepBlocked(new Vector(0, 0, 0), new Vector(-1400, 0, 0), walk, shore)).isFalse();
  }

  @Test
  void isStepBlocked_notOutOfTheWater_norThroughIt() {
    WorldGround shore = shoreGround();
    Vector walk = new Vector(-1400, 0, 0);

    assertThat(PositionCalculator.isStepBlocked(new Vector(10000, 0, 0), new Vector(0, 0, 0), walk, shore)).isFalse();
    assertThat(PositionCalculator.isStepBlocked(new Vector(20000, 0, 0), new Vector(10000, 0, 0), walk, shore)).isFalse();
  }

  @Test
  void isStepBlocked_never_whenFlying_orWithoutGround() {
    Vector start = new Vector(0, 0, 0);
    Vector intoTheWater = new Vector(10000, 0, 0);

    assertThat(PositionCalculator.isStepBlocked(start, intoTheWater, new Vector(1400, 0, 300), shoreGround())).isFalse();
    assertThat(PositionCalculator.isStepBlocked(start, intoTheWater, new Vector(1400, 0, 0), WorldGround.none())).isFalse();
  }

  @Test
  void isStepBlocked_onTheSlopedGrass_notBelow45Degrees() {
    WorldGround ground = slopedGrassGround();
    Vector here = aPlaceOnASlope(ground);
    assertThat(ground.inclinationAt(here.getX(), here.getY())).isLessThan(45);
    Vector target = new Vector(here.getX() + 1400, here.getY(), 0);

    assertThat(PositionCalculator.isStepBlocked(here, target, new Vector(1400, 0, 0), ground)).isFalse();
  }

  // ---------------------------------------------------------------- diagnosis line MOVEDIR 4 (H3, 2026-12-03)

  @Test
  void stepDiagnosis_namesMaterialFactorsSpeedsAndPosition() {
    String line = PositionCalculator.stepDiagnosis(17, new Vector(0, 0, 0), new Vector(980, 0, 0), new Vector(1400, 0, 0),
        Vector.get0Vector(), Vector.get0Vector(), false, flatGroundOf(GroundMaterial.sand), false);

    assertThat(line).startsWith("MOVEDIR 4 step obj 17 sand m 0.70 rise +0.0% s 1.00 want 1400 eff 980 passive 0 -> 0 at (0.98, 0.00, ");
    assertThat(line).doesNotContain("BLOCKED").doesNotContain("flying");
  }

  @Test
  void stepDiagnosis_blockedAtTheShore_staysAtTheStart() {
    String line = PositionCalculator.stepDiagnosis(5, new Vector(0, 0, 0), new Vector(10000, 0, 0), new Vector(1400, 0, 0),
        new Vector(300, 0, 0), Vector.get0Vector(), true, shoreGround(), false);

    assertThat(line).contains(" grass m 1.00 ").contains("passive 300 -> 0").contains("at (0.00, 0.00, ").endsWith(" BLOCKED water");
  }

  @Test
  void stepDiagnosis_withoutGround_andFlying() {
    String line = PositionCalculator.stepDiagnosis(3, new Vector(0, 0, 0), new Vector(1400, 0, 500), new Vector(1400, 0, 500),
        Vector.get0Vector(), Vector.get0Vector(), false, WorldGround.none(), false);

    assertThat(line).contains(" no-ground m 1.00 ").contains("want 1400 eff 1400").endsWith("at (1.40, 0.00, 0.50) m flying");
  }

  // ---------------------------------------------------------------- swimming (animal plan A3b, 2026-12-21)

  @Test
  void isStepBlocked_aSwimmerMayGoFromLandIntoTheWater() {
    WorldGround shore = shoreGround();
    Vector swim = new Vector(700, 0, 0);

    assertThat(PositionCalculator.isStepBlocked(new Vector(0, 0, 0), new Vector(10000, 0, 0), swim, shore, true)).isFalse();
    assertThat(PositionCalculator.isStepBlocked(new Vector(0, 0, 0), new Vector(10000, 0, 0), swim, shore, false)).isTrue();
  }

  @Test
  void effectiveActive_aSwimmerInTheWater_keepsItsVelocity_aWaderIsSlowed() {
    Vector swim = new Vector(700, 0, 0);
    WorldGround water = flatGroundOf(GroundMaterial.water);

    assertNear(PositionCalculator.effectiveActive(swim, new Vector(0, 0, 0), water, true), 700, 0, 0);
    assertNear(PositionCalculator.effectiveActive(swim, new Vector(0, 0, 0), water, false),
        (float) (700 * GroundPhysics.WADING_SPEED_FACTOR), 0, 0);
  }

  @Test
  void effectiveActive_aSwimmerOnLand_isSlowedLikeEverybody() {
    Vector swim = new Vector(700, 0, 0);
    WorldGround sand = flatGroundOf(GroundMaterial.sand);

    assertNear(PositionCalculator.effectiveActive(swim, new Vector(0, 0, 0), sand, true), 490, 0, 0);
  }

  @Test
  void stepDiagnosis_namesTheSwimmer() {
    String line = PositionCalculator.stepDiagnosis(9, new Vector(10000, 0, 0), new Vector(10700, 0, 0),
        new Vector(700, 0, 0), Vector.get0Vector(), Vector.get0Vector(), false, shoreGround(), true);

    assertThat(line).contains(" water ").contains("want 700 eff 700").endsWith(" swimming");
  }

  // ---------------------------------------------------------------- the border of the world (2026-12-27)

  @Test
  void isStepBlocked_outOfTheWorld_onEverySide_alsoInFlight() {
    float border = Position.TRANSLATE;
    Vector inside = new Vector(-border + 1000, 223000, 0);
    assertThat(PositionCalculator.isStepBlocked(inside, new Vector(-border - 8334, 223000, 0), new Vector(-9000, 0, 0), WorldGround.none())).isTrue();
    assertThat(PositionCalculator.isStepBlocked(inside, new Vector(-border - 1, 223000, 0), new Vector(-1400, 0, 300), WorldGround.none())).isTrue();
    assertThat(PositionCalculator.isStepBlocked(inside, new Vector(-border, 223000, 0), new Vector(-1000, 0, 0), WorldGround.none())).isFalse();
    assertThat(Position.isInWorld(border, 0)).isFalse();
    assertThat(Position.isInWorld(0, border)).isFalse();
    assertThat(Position.isInWorld(0, -border - 1)).isFalse();
    assertThat(Position.isInWorld(border - 1, border - 1)).isTrue();
  }

  @Test
  void atTheBorder_aPositionCanBeMade_beyondItCannot() {
    float border = Position.TRANSLATE;
    for (float x : new float[] {-border, border - 0.5f}) {
      for (float y : new float[] {-border, border - 0.5f}) {
        assertThat(Position.isInWorld(x, y)).isTrue();
        assertThat(new Position(PropertyName.simobj_position, new Vector(x, y, 0)).getLocationByBase25()).hasSize(9);
      }
    }
    assertThatThrownBy(() -> new Position(PropertyName.simobj_position, new Vector(-border - 8334, 223488, 0)))
        .isInstanceOf(NumberFormatException.class);	// the error of the run
  }

  @Test
  void whatIsCarried_doesNotLeaveTheWorldAlone() {
    float border = Position.TRANSLATE;
    Vector carried = PositionCalculator.followPosition(new Vector(-border + 100, 0, 0), new Vector(-300, 50, 800));
    assertThat(carried.getX()).isEqualTo(-border + 100);
    assertThat(carried.getY()).isZero();
    assertThat(carried.getZ()).isEqualTo(800f);
  }

  @Test
  void anErrorAtOneObject_isReported_andDoesNotGoOn() {
    assertThat(PositionCalculator.isDoneWithoutError(7, () -> { throw new IllegalStateException("made up by the test"); })).isFalse();
    assertThat(PositionCalculator.isDoneWithoutError(7, () -> { })).isTrue();
  }
}
