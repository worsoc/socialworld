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
package org.socialworld.datasource.world;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

/** The classes of the saved objects: giving out, check, proposal (save concept 4.1, step 3, 2026-11-29); no database. */
class ClassRegistryTest {

	private static final String SHIRT = "org.socialworld.objects.concrete.clothes.Shirt";
	private static final String APPLE = "org.socialworld.objects.concrete.eatable.fruits.Apple";
	private static final String HUMAN = "org.socialworld.objects.Human";

	private static SortedMap<Integer, String> entries(Object... idAndName) {
		SortedMap<Integer, String> entries = new TreeMap<Integer, String>();
		for (int i = 0; i < idAndName.length; i += 2) entries.put((Integer) idAndName[i], (String) idAndName[i + 1]);
		return entries;
	}

	@Test
	void newClasses_getTheHighestIDPlusOne_theOldOnesKeepTheirs_eachNameOnce() {
		assertThat(ClassRegistry.newEntries(entries(), Arrays.asList(SHIRT, APPLE, SHIRT)))
				.isEqualTo(entries(1, SHIRT, 2, APPLE));
		assertThat(ClassRegistry.newEntries(entries(3, SHIRT, 7, HUMAN), Arrays.asList(APPLE, SHIRT, HUMAN)))
				.isEqualTo(entries(8, APPLE));
	}

	@Test
	void ensure_writesOnlyTheMissingClasses_andGivesTheIDOfEveryClassAskedFor() {
		InMemoryClassStore store = new InMemoryClassStore();
		store.insert(5, HUMAN);

		Map<String, Integer> ids = ClassRegistry.ensure(store, Arrays.asList(SHIRT, HUMAN, SHIRT));

		assertThat(ids).containsExactly(Map.entry(SHIRT, 6), Map.entry(HUMAN, 5));
		assertThat(store.readAll()).isEqualTo(entries(5, HUMAN, 6, SHIRT));
		assertThat(ClassRegistry.ensure(store, Arrays.asList(SHIRT))).containsExactly(Map.entry(SHIRT, 6));
		assertThat(store.readAll()).hasSize(2);
	}

	@Test
	void usableClasses_passTheCheck() {
		assertThat(ClassRegistry.check(entries(1, SHIRT, 2, APPLE, 3, HUMAN), Arrays.asList(SHIRT, APPLE, HUMAN))).isEmpty();
	}

	@Test
	void aMovedClass_getsTheClassWithTheSameSimpleNameAsProposal_andKeepsItsID() {
		InMemoryClassStore store = new InMemoryClassStore();
		store.insert(1, "org.socialworld.objects.concrete.clothes.shirts.Shirt");
		store.insert(2, APPLE);

		List<ClassRegistry.Problem> problems = ClassRegistry.check(store.readAll(), Arrays.asList(SHIRT, APPLE));

		assertThat(problems).hasSize(1);
		assertThat(problems.get(0).classID).isEqualTo(1);
		assertThat(problems.get(0).reason).isEqualTo("Klasse nicht gefunden");
		assertThat(problems.get(0).proposal).isEqualTo(SHIRT);
		assertThat(ClassRegistry.needsUser(problems)).isFalse();
		assertThat(ClassRegistry.report(problems)).isEqualTo(
				"class_id 1 org.socialworld.objects.concrete.clothes.shirts.Shirt: Klasse nicht gefunden -> Vorschlag " + SHIRT);

		assertThat(ClassRegistry.applyProposals(store, problems)).isEqualTo(1);
		assertThat(store.readAll()).isEqualTo(entries(1, SHIRT, 2, APPLE));
		assertThat(ClassRegistry.check(store.readAll(), Arrays.asList(SHIRT, APPLE))).isEmpty();
	}

	@Test
	void withoutOneFreeCandidate_thereIsNoProposal_andTheUserDecides() {
		String lost = "org.socialworld.objects.old.Shirt";
		String other = "org.socialworld.objects.other.Shirt";

		ClassRegistry.Problem none = ClassRegistry.check(entries(1, "org.socialworld.objects.Unicorn"), Arrays.asList(SHIRT)).get(0);
		assertThat(none.proposal).isNull();
		assertThat(none.hint).isEqualTo("keine Klasse mit dem Namen Unicorn");

		ClassRegistry.Problem several = ClassRegistry.check(entries(1, lost), Arrays.asList(SHIRT, other)).get(0);
		assertThat(several.proposal).isNull();
		assertThat(several.hint).isEqualTo("mehrere Klassen mit dem Namen Shirt: " + SHIRT + ", " + other);

		ClassRegistry.Problem taken = ClassRegistry.check(entries(1, lost, 2, SHIRT), Arrays.asList(SHIRT)).get(0);
		assertThat(taken.proposal).isNull();
		assertThat(taken.hint).isEqualTo(SHIRT + " steht schon unter einer anderen class_id");

		List<ClassRegistry.Problem> twice = ClassRegistry.check(entries(1, lost, 2, other), Arrays.asList(SHIRT));
		assertThat(twice).hasSize(2);
		assertThat(twice).allSatisfy(problem -> assertThat(problem.proposal).isNull());
		assertThat(twice.get(0).hint).isEqualTo(SHIRT + " wäre auch der Vorschlag für eine andere class_id");
		assertThat(ClassRegistry.needsUser(twice)).isTrue();

		InMemoryClassStore store = new InMemoryClassStore();
		store.insert(1, lost);
		assertThat(ClassRegistry.applyProposals(store, Arrays.asList(several))).isZero();
		assertThat(store.readAll()).isEqualTo(entries(1, lost));
	}

	@Test
	void classesThatLoadButAreNoSavedObject_areProblemsWithTheirReason() {
		List<ClassRegistry.Problem> problems = ClassRegistry.check(entries(
				1, "org.socialworld.objects.Item",
				2, "java.lang.String",
				3, "org.socialworld.objects.NoSimulationObject"), Arrays.asList(SHIRT));

		assertThat(problems).extracting(problem -> problem.reason)
				.containsExactly("abstrakt", "kein SimulationObject", "Platzhalter NoSimulationObject");
	}

	@Test
	void beforeLoading_aClassThatDoesNotLoad_stopsTheLoading_withTheReport() {
		InMemoryClassStore store = new InMemoryClassStore();
		store.insert(1, SHIRT);
		ClassRegistry.checkBeforeLoad(store);

		store.insert(2, "org.socialworld.objects.Unicorn");
		assertThatThrownBy(() -> ClassRegistry.checkBeforeLoad(store))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("1 Klassen lassen sich nicht laden")
				.hasMessageContaining("class_id 2 org.socialworld.objects.Unicorn: Klasse nicht gefunden, keine Klasse mit dem Namen Unicorn");
	}

	@Test
	void theStoreInMemory_behavesLikeTheTable_aNameAndAnIDOnlyOnce() {
		InMemoryClassStore store = new InMemoryClassStore();
		store.insert(1, SHIRT);
		store.insert(2, APPLE);
		assertThatThrownBy(() -> store.insert(1, HUMAN)).isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> store.insert(3, SHIRT)).isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> store.updateName(2, SHIRT)).isInstanceOf(IllegalStateException.class);
		assertThatThrownBy(() -> store.updateName(9, HUMAN)).isInstanceOf(IllegalStateException.class);
	}
}
