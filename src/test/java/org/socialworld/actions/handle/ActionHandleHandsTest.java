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
package org.socialworld.actions.handle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;

/**
 * The modes with items in the hands need a human (animal plan B2, 2026-12-21); touching with hand or foot, pulling
 * and pushing do not.
 */
public class ActionHandleHandsTest {

	@Test
	void theItemModes_needHands() {
		assertThat(ActionHandle.needsHands(ActionMode.useItemLeftHand)).isTrue();
		assertThat(ActionHandle.needsHands(ActionMode.useItemRightHand)).isTrue();
		assertThat(ActionHandle.needsHands(ActionMode.useTwoItems)).isTrue();
		assertThat(ActionHandle.needsHands(ActionMode.combineItems_AddLeftToRight)).isTrue();
		assertThat(ActionHandle.needsHands(ActionMode.combineItems_AddRightToLeft)).isTrue();
	}

	@Test
	void touchingPullingPushing_needNoHands() {
		assertThat(ActionHandle.needsHands(ActionMode.hand)).isFalse();
		assertThat(ActionHandle.needsHands(ActionMode.foot)).isFalse();
		assertThat(ActionHandle.needsHands(ActionMode.pull)).isFalse();
		assertThat(ActionHandle.needsHands(ActionMode.push)).isFalse();
	}
}
