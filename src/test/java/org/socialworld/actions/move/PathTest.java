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
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.knowledge.KnownPaths;
import org.socialworld.knowledge.KnownPathsPool;

/** Ways and their points (routines stage 2, S2.4, 2026-12-27; findings 4, 5 and 6 of the routines concept). */
public class PathTest {

	private static Position at(float x, float y, float z) {
		return new Position(PropertyName.simobj_position, new Vector(x, y, z));
	}

	private static Path path(Position start, Position end) {
		return new Path(PropertyName.pathFromPathFinder, start, end);
	}

	@Test
	void theEnd_isReachedFromOneMeterOn() {
		Path path = path(at(0, 0, 0), at(5000, 0, 0));

		path.completeSection(at(3900, 0, 0), false);
		assertThat(path.isCompleted()).isFalse();
		path.completeSection(at(4000, 0, 0), false);
		assertThat(path.isCompleted()).isTrue();
		assertThat(path.getNextPoint().isObjectNothing()).isTrue();
	}

	@Test
	void theHeight_countsOnlyInFlight() {
		assertThat(Path.isReached(new Vector(600, 0, 3000), false)).isTrue();
		assertThat(Path.isReached(new Vector(600, 0, 3000), true)).isFalse();
		assertThat(Path.isReached(new Vector(800, 700, 0), false)).isFalse();
	}

	@Test
	void joinedPaths_haveTheMeetingPointOnce_andLeadToTheEndOfTheSecond() {
		Path path = path(at(0, 0, 0), at(5000, 0, 0));
		path.concat(path(at(5000, 0, 0), at(5000, 9000, 0)));

		assertThat(path.getEndPoint().equals(at(5000, 9000, 0))).isTrue();
		assertThat(path.costs()).isEqualTo(3f);
		path.completeSection(at(5000, 0, 0), false);
		assertThat(path.isCompleted()).isFalse();
		assertThat(path.getNextPoint().equals(at(5000, 9000, 0))).isTrue();
		path.completeSection(at(5000, 9000, 0), false);
		assertThat(path.isCompleted()).isTrue();
	}

	@Test
	void knownPaths_takeNewPaths_alsoBesideGivenOnes() {
		Path first = path(at(0, 0, 0), at(5000, 0, 0));
		Path second = path(at(0, 0, 0), at(9000, 0, 0));
		KnownPaths empty = new KnownPaths();
		empty.addPath(first);
		empty.addPath(second);
		assertThat(empty.getPaths()).containsExactly(first, second);

		KnownPaths given = new KnownPaths(new LinkedList<>(List.of(first)));
		assertThatCode(() -> given.addPath(second)).doesNotThrowAnyException();
		assertThatCode(() -> given.incrementWalkCounter(second)).doesNotThrowAnyException();
	}

	@Test
	void thePool_takesACompletedPath() {
		Path path = path(at(0, 0, 0), at(5000, 0, 0));
		new KnownPathsPool().addPath(path);
		assertThat(path.hasRefToKnownPaths()).isTrue();
	}
}
