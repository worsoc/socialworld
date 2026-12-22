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

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;

/**
 * The animal window (animal plan B4d) without a screen: the panels are built but never shown, the dialog itself
 * is not built.
 */
public class AnimalWindowTest {

	private static final int ROW = AnimalGridPanel.FIELD_HEIGHT + AnimalGridPanel.GAP;
	private static final int COLUMN = AnimalGridPanel.FIELD_WIDTH + AnimalGridPanel.GAP;

	private final AnimalModel model = new AnimalModel();

	/** The 20 start animals: 5 each of Husky, Chihuahua, Stork, Ostrich. */
	private void addStartAnimals() {
		String[] kinds = { "Husky", "Chihuahua", "Stork", "Ostrich" };
		for (int i = 0; i < 20; i++) {
			model.addAnimal(10001 + i, kinds[i / 5]);
		}
	}

	private void eat(int objID, long start) {
		model.startAction(objID, new Object(), ActionType.bodilyFunction, ActionMode.eat, 40f, 5000, 5000, 90, start);
	}

	@Test
	void theGrid_isAsLargeAsItsRowsNeed() {
		addStartAnimals();
		model.addAnimal(10021, "Ostrich");

		Dimension size = AnimalGridPanel.sizeFor(model.snapshot(0));
		assertThat(size.width).isEqualTo(AnimalGridPanel.LABEL_WIDTH + 6 * COLUMN);
		assertThat(size.height).isEqualTo(4 * ROW);
	}

	@Test
	void objIdAt_findsTheAnimal_notOnTheLabelAGapOrAnEmptyPlace() {
		addStartAnimals();
		model.addAnimal(10021, "Ostrich");
		AnimalModel.Snapshot snapshot = model.snapshot(0);
		int left = AnimalGridPanel.LABEL_WIDTH;

		assertThat(AnimalGridPanel.objIdAt(snapshot, left + 1, 1)).isEqualTo(10001);
		assertThat(AnimalGridPanel.objIdAt(snapshot, left + 4 * COLUMN + 1, ROW + 1)).isEqualTo(10010);
		assertThat(AnimalGridPanel.objIdAt(snapshot, left + 5 * COLUMN + 1, 3 * ROW + 1)).isEqualTo(10021);
		// label, gap, empty place in a shorter row, below the last row
		assertThat(AnimalGridPanel.objIdAt(snapshot, 10, 1)).isEqualTo(VisualModel.NO_OBJECT);
		assertThat(AnimalGridPanel.objIdAt(snapshot, left + AnimalGridPanel.FIELD_WIDTH, 1)).isEqualTo(VisualModel.NO_OBJECT);
		assertThat(AnimalGridPanel.objIdAt(snapshot, left + 5 * COLUMN + 1, 1)).isEqualTo(VisualModel.NO_OBJECT);
		assertThat(AnimalGridPanel.objIdAt(snapshot, left + 1, 4 * ROW + 1)).isEqualTo(VisualModel.NO_OBJECT);
	}

	@Test
	void theAbortMark_showsAnAbortedEndedAction_untilTheFieldHasFaded() {
		model.addAnimal(10016, "Ostrich");
		model.addAnimal(10017, "Ostrich");
		eat(10016, 0);
		model.stopAction(10016, true, true, 1000);
		eat(10017, 0);

		AnimalModel.Snapshot snapshot = model.snapshot(1000);
		assertThat(AnimalGridPanel.showsAbortMark(snapshot.get(10016), 1000)).isTrue();
		assertThat(AnimalGridPanel.showsAbortMark(snapshot.get(10016), 1000 + ActionGridPanel.FADE_MILLIS)).isFalse();
		assertThat(AnimalGridPanel.showsAbortMark(snapshot.get(10017), 1000)).isFalse();
	}

	@Test
	void theAbortMark_isPaintedInTheLowerRightCorner_inTheTextColourOfTheField() {
		model.addAnimal(10016, "Ostrich");
		model.addAnimal(10017, "Ostrich");
		eat(10016, 0);
		model.stopAction(10016, true, true, 1000);
		eat(10017, 0);
		model.stopAction(10017, true, false, 1000);
		AnimalModel.Snapshot snapshot = model.snapshot(1000);

		AnimalGridPanel grid = new AnimalGridPanel();
		grid.setState(snapshot, 1000);
		Dimension size = grid.getPreferredSize();
		grid.setSize(size);
		BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		grid.paint(g);
		g.dispose();

		int cornerX = AnimalGridPanel.LABEL_WIDTH + AnimalGridPanel.FIELD_WIDTH - 2;
		int cornerY = AnimalGridPanel.FIELD_HEIGHT - 2;
		assertThat(image.getRGB(cornerX, cornerY)).isEqualTo(AnimalGridPanel.abortMarkColor(snapshot.get(10016), 1000).getRGB());
		assertThat(image.getRGB(cornerX + COLUMN, cornerY)).isEqualTo(ActionFamily.BODY.getColor().getRGB());
		assertThat(AnimalGridPanel.abortMarkColor(snapshot.get(10016), 1000))
				.isEqualTo(ActionGridPanel.readableTextOn(ActionFamily.BODY.getColor()));
	}

	@Test
	void theToolTip_namesTheKind_andTellsAnAbortFromAnInterruption() {
		model.addAnimal(10016, "Ostrich");
		model.addAnimal(10001, "Husky");
		eat(10016, 0);
		model.stopAction(10016, true, true, 1000);
		eat(10001, 0);
		model.stopAction(10001, false, false, 1000);
		AnimalModel.Snapshot snapshot = model.snapshot(1000);

		assertThat(AnimalGridPanel.describe(snapshot.get(10016), 1000)).startsWith("Ostrich Objekt 10016: eat").endsWith(", abgebrochen");
		assertThat(AnimalGridPanel.describe(snapshot.get(10001), 1000)).startsWith("Husky Objekt 10001").endsWith(", unterbrochen");
	}

	@Test
	void theDetail_tellsTheActionAndHowItEnded() {
		model.addAnimal(10016, "Ostrich");
		AnimalModel.AnimalState none = model.snapshot(0).get(10016);
		assertThat(AnimalDetailPanel.titleText(none)).isEqualTo("Tier 10016 \u00B7 Ostrich");
		assertThat(AnimalDetailPanel.actionText(none, 0)).isEqualTo("Aktion: noch keine");

		eat(10016, 0);
		assertThat(AnimalDetailPanel.actionText(model.snapshot(2000).get(10016), 2000)).isEqualTo("Aktion: eat (l\u00E4uft, Rest 3 s)");

		model.stopAction(10016, true, true, 2000);
		assertThat(AnimalDetailPanel.actionText(model.snapshot(5000).get(10016), 5000)).isEqualTo("Aktion: eat (abgebrochen, vor 3 s)");

		eat(10016, 6000);
		model.stopAction(10016, false, false, 7000);
		assertThat(AnimalDetailPanel.actionText(model.snapshot(7000).get(10016), 7000)).isEqualTo("Aktion: eat (unterbrochen, vor 0 s)");

		eat(10016, 8000);
		model.stopAction(10016, true, false, 9000);
		assertThat(AnimalDetailPanel.actionText(model.snapshot(9000).get(10016), 9000)).isEqualTo("Aktion: eat (beendet, vor 0 s)");
	}

	@Test
	void theAborts_comeTheMostFrequentFirst() {
		model.addAnimal(10017, "Ostrich");
		assertThat(AnimalDetailPanel.abortsText(model.snapshot(0).get(10017))).isEqualTo("Abbr\u00FCche: keine");

		eat(10017, 0);
		model.stopAction(10017, true, true, 1);
		for (int i = 0; i < 2; i++) {
			model.startAction(10017, new Object(), ActionType.say, ActionMode.sayScream, 10f, 1000, 1000, 50, 2 + i);
			model.stopAction(10017, true, true, 3 + i);
		}
		model.startAction(10017, new Object(), ActionType.say, ActionMode.sayNormal, 10f, 1000, 1000, 50, 10);
		model.stopAction(10017, true, true, 11);

		assertThat(AnimalDetailPanel.abortsText(model.snapshot(20).get(10017)))
				.isEqualTo("Abbr\u00FCche: sayScream 2 \u00B7 eat 1 \u00B7 sayNormal 1");
	}

	@Test
	void theHeader_countsAnimalsKindsActingAndTheAbortsOfTheLastMinute() {
		addStartAnimals();
		eat(10001, 0);
		eat(10016, 0);
		model.stopAction(10016, true, true, 1000);

		assertThat(AnimalWindow.headerText(model.snapshot(1000)))
				.isEqualTo("20 Tiere \u00B7 4 Arten \u00B7 aktiv 1 \u00B7 Abbr\u00FCche letzte Minute: 1");
	}

	@Test
	void theWindow_liesBesideTheMainWindow_orAtTheRightEdgeOfANarrowScreen() {
		Rectangle main = new Rectangle(50, 20, 1500, 975);

		assertThat(AnimalWindow.boundsBeside(main, new Rectangle(0, 0, 2560, 1440)))
				.isEqualTo(new Rectangle(1550, 20, AnimalWindow.WIDTH, AnimalWindow.HEIGHT));
		assertThat(AnimalWindow.boundsBeside(main, new Rectangle(0, 0, 1920, 1080)))
				.isEqualTo(new Rectangle(1920 - AnimalWindow.WIDTH, 20, AnimalWindow.WIDTH, AnimalWindow.HEIGHT));
		assertThat(AnimalWindow.boundsBeside(main, new Rectangle(0, 0, 1366, 400)))
				.isEqualTo(new Rectangle(1366 - AnimalWindow.WIDTH, 20, AnimalWindow.WIDTH, 380));
	}
}
