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
package org.socialworld.visualize;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.AttributeArray;

public class AnimalModelTest {

	private final AnimalModel model = new AnimalModel();

	private void startEating(int objID, Object action, long nowMillis) {
		model.startAction(objID, action, ActionType.bodilyFunction, ActionMode.eat, 40f, 5000, 5000, 90, nowMillis);
	}

	@Test
	void reportsOfIdsThatAreNoAnimalOfTheWindow_areIgnored() {
		model.addAnimal(10001, "Husky");

		startEating(5, new Object(), 0);
		startEating(30001, new Object(), 0);
		model.setAttributes(10002, new AttributeArray(new int[] { 1, 2, 3 }), true, 0);

		AnimalModel.Snapshot snapshot = model.snapshot(0);
		assertThat(snapshot.count()).isEqualTo(1);
		assertThat(snapshot.get(5)).isNull();
		assertThat(snapshot.get(10002)).isNull();
		assertThat(snapshot.get(10001).action.acting).isFalse();
	}

	@Test
	void startAction_keepsTheValuesOfTheAction_likeForAHuman() {
		model.addAnimal(10001, "Husky");
		startEating(10001, new Object(), 100);

		VisualModel.ObjectState state = model.snapshot(100).get(10001).action;
		assertThat(state.acting).isTrue();
		assertThat(state.actionType).isEqualTo(ActionType.bodilyFunction);
		assertThat(state.actionMode).isEqualTo(ActionMode.eat);
		assertThat(state.intensity).isEqualTo(40f);
		assertThat(state.duration).isEqualTo(5000);
		assertThat(state.priority).isEqualTo(90);
		assertThat(state.actionCount).isEqualTo(1);
	}

	@Test
	void anAbortedAction_isCountedPerMode_andMarked() {
		model.addAnimal(10016, "Ostrich");
		startEating(10016, new Object(), 0);
		model.stopAction(10016, true, true, 10);
		model.startAction(10016, new Object(), ActionType.say, ActionMode.sayNormal, 10f, 1000, 1000, 50, 20);
		model.stopAction(10016, true, true, 30);
		startEating(10016, new Object(), 40);
		model.stopAction(10016, true, true, 50);

		AnimalModel.AnimalState ostrich = model.snapshot(50).get(10016);
		assertThat(ostrich.aborted).isTrue();
		assertThat(ostrich.abortCount).isEqualTo(3);
		assertThat(ostrich.abortsOf(ActionMode.eat)).isEqualTo(2);
		assertThat(ostrich.abortsOf(ActionMode.sayNormal)).isEqualTo(1);
		assertThat(ostrich.abortsOf(ActionMode.sleep)).isZero();
		// an aborted action is done at once, it is not interrupted
		assertThat(ostrich.action.endedEarly).isFalse();
	}

	@Test
	void aFinishedOrInterruptedAction_isNoAbort_andANewActionClearsTheMark() {
		model.addAnimal(10001, "Husky");
		startEating(10001, new Object(), 0);
		model.stopAction(10001, true, true, 10);
		startEating(10001, new Object(), 20);

		assertThat(model.snapshot(20).get(10001).aborted).isFalse();

		model.stopAction(10001, false, false, 30);
		AnimalModel.AnimalState husky = model.snapshot(30).get(10001);
		assertThat(husky.aborted).isFalse();
		assertThat(husky.action.endedEarly).isTrue();
		assertThat(husky.abortCount).isEqualTo(1);
	}

	@Test
	void abortsInLastMinute_forgetsTheOlderOnes() {
		model.addAnimal(10001, "Husky");
		model.addAnimal(10011, "Stork");
		startEating(10001, new Object(), 0);
		model.stopAction(10001, true, true, 1000);
		startEating(10011, new Object(), 0);
		model.stopAction(10011, true, true, 40000);

		assertThat(model.snapshot(50000).abortsInLastMinute).isEqualTo(2);
		assertThat(model.snapshot(61000).abortsInLastMinute).isEqualTo(1);
		assertThat(model.snapshot(100000).abortsInLastMinute).isZero();
		// the count per animal stays
		assertThat(model.snapshot(100000).get(10001).abortCount).isEqualTo(1);
	}

	@Test
	void theKinds_comeInTheOrderOfTheirSmallestObjectId_theirAnimalsByObjectId() {
		model.addAnimal(10011, "Stork");
		model.addAnimal(10006, "Chihuahua");
		model.addAnimal(10002, "Husky");
		model.addAnimal(10001, "Husky");
		model.addAnimal(10012, "Stork");

		AnimalModel.Snapshot snapshot = model.snapshot(0);
		assertThat(snapshot.kinds()).containsExactly("Husky", "Chihuahua", "Stork");
		assertThat(snapshot.ofKind("Husky")).extracting(state -> state.objID).containsExactly(10001, 10002);
		assertThat(snapshot.ofKind("Stork")).extracting(state -> state.objID).containsExactly(10011, 10012);
		assertThat(snapshot.ofKind("Snark")).isEmpty();
	}

	@Test
	void countActing_countsTheRunningActions() {
		model.addAnimal(10001, "Husky");
		model.addAnimal(10002, "Husky");
		startEating(10001, new Object(), 0);

		assertThat(model.snapshot(0).countActing()).isEqualTo(1);
	}

	@Test
	void attributes_keepTheLastChange_andTheStartValuesDoNotOverwriteAReport() {
		model.addAnimal(10001, "Husky");
		model.setAttributes(10001, new AttributeArray(new int[] { 10, 20 }), false, 0);
		model.setAttributes(10001, new AttributeArray(new int[] { 15, 20 }), true, 500);
		model.setInitialAttributes(10001, new AttributeArray(new int[] { 1, 1 }));

		VisualModel.ObjectState state = model.snapshot(500).get(10001).action;
		assertThat(state.attributes[0]).isEqualTo(15);
		assertThat(state.lastChange[0]).isEqualTo(5);
		assertThat(state.lastChangeMillis[0]).isEqualTo(500);
		assertThat(state.changeCount).isEqualTo(1);
	}

	@Test
	void theSnapshot_isACopy() {
		model.addAnimal(10001, "Husky");
		AnimalModel.Snapshot before = model.snapshot(0);
		startEating(10001, new Object(), 0);

		assertThat(before.get(10001).action.acting).isFalse();
	}

	@Test
	void kindOf_isTheSimpleClassName() {
		assertThat(SimDashboard.kindOf(new AnimalModelTest())).isEqualTo("AnimalModelTest");
	}
}
