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
package org.socialworld.actions.move;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.objects.Human;
import org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork;
import org.socialworld.objects.concrete.animals.birds.palaeognathae.Ostrich;
import org.socialworld.objects.concrete.animals.mammals.Husky;
import org.socialworld.objects.concrete.eatable.fruits.Apple;

/**
 * Which object may move in which mode (animal plan A2): walk, run, sneak and jump need legs (IRunning),
 * swim needs ISwimming, fly needs IFlying.
 */
public class ActionMoveAbilityTest {

  @Test
  void human_walksRunsSneaksJumpsAndSwims_butDoesNotFly() {
    Human human = new Human();
    assertThat(ActionMove.canMoveInMode(human, ActionMode.walk)).isTrue();
    assertThat(ActionMove.canMoveInMode(human, ActionMode.run)).isTrue();
    assertThat(ActionMove.canMoveInMode(human, ActionMode.sneak)).isTrue();
    assertThat(ActionMove.canMoveInMode(human, ActionMode.jump)).isTrue();
    assertThat(ActionMove.canMoveInMode(human, ActionMode.swim)).isTrue();
    assertThat(ActionMove.canMoveInMode(human, ActionMode.fly)).isFalse();
  }

  @Test
  void husky_runs_butNeitherSwimsNorFlies() {
    Husky husky = new Husky();
    assertThat(ActionMove.canMoveInMode(husky, ActionMode.run)).isTrue();
    assertThat(ActionMove.canMoveInMode(husky, ActionMode.swim)).isFalse();
    assertThat(ActionMove.canMoveInMode(husky, ActionMode.fly)).isFalse();
  }

  @Test
  void stork_runsAndFlies() {
    Stork stork = new Stork();
    assertThat(ActionMove.canMoveInMode(stork, ActionMode.walk)).isTrue();
    assertThat(ActionMove.canMoveInMode(stork, ActionMode.fly)).isTrue();
    assertThat(ActionMove.canMoveInMode(stork, ActionMode.swim)).isFalse();
  }

  @Test
  void ostrich_runs_butDoesNotFly() {
    Ostrich ostrich = new Ostrich();
    assertThat(ActionMove.canMoveInMode(ostrich, ActionMode.run)).isTrue();
    assertThat(ActionMove.canMoveInMode(ostrich, ActionMode.fly)).isFalse();
  }

  @Test
  void anItem_cannotMoveByItself() {
    Apple apple = new Apple();
    assertThat(ActionMove.canMoveInMode(apple, ActionMode.walk)).isFalse();
    assertThat(ActionMove.canMoveInMode(apple, ActionMode.swim)).isFalse();
    assertThat(ActionMove.canMoveInMode(apple, ActionMode.fly)).isFalse();
  }

  @Test
  void modesThatAreNoMoves_areNotChecked() {
    assertThat(ActionMove.canMoveInMode(new Husky(), ActionMode.eat)).isTrue();
  }
}
