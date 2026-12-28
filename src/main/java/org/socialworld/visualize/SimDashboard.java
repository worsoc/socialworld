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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.move.ActionMove;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.AttributeArray;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.IObjectReceiver;
import org.socialworld.calculation.ObjectRequester;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.core.EventType;
import org.socialworld.core.Simulation;
import org.socialworld.objects.Animal;
import org.socialworld.objects.Humanoid;
import org.socialworld.propertyChange.ListenedMap;
import org.socialworld.tools.dct.AttributeCharacter;
import org.socialworld.tools.dct.AttributeCharacterCatalog;

/**
 * The display of the running simulation.
 * The threads of the simulation only write into the model.
 * Swing is touched only by the timer, on the event dispatch thread.
 */
public class SimDashboard implements ISimVisualization, IObjectReceiver {

	private static final int REFRESH_MILLIS = 250;
	private static final int MATRIX_WIDTH = 380;
	private static final int DETAIL_WIDTH = 320;
	private static final int POPULATION_HEIGHT = 165;
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

	private static AccessTokenVisualize token = AccessTokenVisualize.getValid();

	private final VisualModel model = new VisualModel();
	// the animals, by object ID (animal plan B4b)
	private final AnimalModel animalModel = new AnimalModel();

	// only touched by the thread of the action master, the only one that reports actions
	private final AbstractAction[] lastActions = new AbstractAction[VisualModel.OBJECT_COUNT];
	private final Map<Integer, AbstractAction> lastAnimalActions = new HashMap<>();

	// only touched on the event dispatch thread
	private final ActionGridPanel grid = new ActionGridPanel();
	private final AttributeMatrixPanel matrix = new AttributeMatrixPanel();
	private final ObjectDetailPanel detail = new ObjectDetailPanel();
	private final AttributeHistory history = new AttributeHistory();
	private final PopulationHistoryPanel populationPanel = new PopulationHistoryPanel();
	private final PopulationHistory population = new PopulationHistory();
	private final AutomaticSelection automatic = new AutomaticSelection();
	private final JToggleButton automaticButton = new JToggleButton("Automatik");
	private final JButton typesButton = new JButton("Typen");
	private final JButton inventoryButton = new JButton("Inventar");
	private final InventoryWindow inventoryWindow = new InventoryWindow();
	// a window of the main window, opened with it (animal plan B4d)
	private AnimalWindow animalWindow;
	// the owner of the animal and the inventory window
	private JFrame mainFrame;
	private final JButton needsButton = new JButton("Wecken & S\u00E4ttigen");
	// set from outside (SocialWorld), so that the display does not depend on the workbench; null: no button
	private Supplier<String> needsReset;
	private final JButton hungryButton = new JButton("Wecken & Hungrig");
	private Supplier<String> hungryMaking;
	private final JButton saveButton = new JButton("Welt speichern");
	// set from outside (SocialWorld), like needsReset; null: no button (save concept V2c, 2026-11-30)
	private Supplier<Answer> worldSaving;
	private int selectedObject = VisualModel.NO_OBJECT;
	// the human or animal selected last, the inventory window follows it (animal plan B4e)
	private final FigureSelection inventoryFigure = new FigureSelection();
	private boolean pictureMode;
	private int pictureTick;
	private final PerSecondRate newActionsRate = new PerSecondRate();
	private final PerSecondRate attributeChangesRate = new PerSecondRate();
	private JLabel labelHeader;

	@Override
	public void show() {
		SwingUtilities.invokeLater(this::createAndShowFrame);
	}

	@Override
	public void startAction(int objID, AbstractAction action) {
		if (!VisualModel.isShown(objID)) {
			startAnimalAction(objID, action);
			return;
		}

		lastActions[objID - 1] = action;
		model.startAction(objID, action, action.getType(), action.getMode(), action.getIntensity(),
				action.getDuration(), action.getRemainedDuration(), action.getPriority(), ActualTime.inMilliseconds());
	}

	@Override
	public void stopAction(int objID, boolean aborted) {
		if (!VisualModel.isShown(objID)) {
			stopAnimalAction(objID, aborted);
			return;
		}
		if (lastActions[objID - 1] == null) return;

		model.stopAction(objID, lastActions[objID - 1].isDone(), ActualTime.inMilliseconds());
	}

	private void startAnimalAction(int objID, AbstractAction action) {
		if (!animalModel.isAnimal(objID)) return;

		lastAnimalActions.put(objID, action);
		animalModel.startAction(objID, action, action.getType(), action.getMode(), action.getIntensity(),
				action.getDuration(), action.getRemainedDuration(), action.getPriority(), ActualTime.inMilliseconds());
	}

	private void stopAnimalAction(int objID, boolean aborted) {
		AbstractAction action = lastAnimalActions.get(objID);
		if (action == null) return;

		animalModel.stopAction(objID, action.isDone(), aborted, ActualTime.inMilliseconds());
	}

	@Override
	public void setAttributes(int objID, AttributeArray attributes, boolean withChange) {
		long nowMillis = ActualTime.inMilliseconds();
		if (VisualModel.isShown(objID)) {
			model.setAttributes(objID, attributes, withChange, nowMillis);
		}
		else {
			animalModel.setAttributes(objID, attributes, withChange, nowMillis);
		}
	}

	@Override
	public void simulationStarted() {
		ListenedMap<Humanoid> humanoids = Simulation.getInstance().getObjectMaster().getHumanoids();
		for (int objID = 1; objID <= VisualModel.OBJECT_COUNT; objID++) {
			Humanoid humanoid = humanoids.get(objID);
			if (humanoid != null) {
				Value property = humanoid.getProperty(token, PropertyName.simobj_attributeArray);
				model.setInitialAttributes(objID, ObjectRequester.getInstance().requestAttributeArray(token, property, this));
			}
		}

		ListenedMap<Animal> animals = Simulation.getInstance().getObjectMaster().getAnimals();
		animals.forEach((objID, animal) -> {
			animalModel.addAnimal(objID, kindOf(animal));
			Value property = animal.getProperty(token, PropertyName.simobj_attributeArray);
			animalModel.setInitialAttributes(objID, ObjectRequester.getInstance().requestAttributeArray(token, property, this));
		});
	}

	/** The label of the row of an animal in the animal window: the simple class name (animal plan B4, Q5). */
	static String kindOf(Object animal) {
		return animal.getClass().getSimpleName();
	}

	@Override
	public int receiveObject(int requestID, Object object) {
		ObjectRequester.getInstance().receive(requestID, object);
		return 0;
	}

	/**
	 * Simulation.showMessage finds this method by its name and calls it
	 * with the Simulation instance as receiver, so it has to be static.
	 */
	public static void myPrint(String line) {
		System.out.println(line);
	}

	/**
	 * Shows the picture sequence in the action grid, without a simulation and without a database.
	 */
	public static void main(String[] args) {
		SimDashboard dashboard = new SimDashboard();
		SwingUtilities.invokeLater(() -> {
			dashboard.createAndShowFrame();
			dashboard.startPictures();
		});
	}

	private void startPictures() {
		pictureMode = true;
		automaticButton.setEnabled(false);
		typesButton.setEnabled(false);
		inventoryButton.setEnabled(false);
		showNextPicture();
		new Timer(PictureSequence.TICK_MILLIS, event -> showNextPicture()).start();
	}

	private void showNextPicture() {
		grid.setFigure(PictureSequence.figureAt(pictureTick++));
	}

	private void createAndShowFrame() {
		JFrame frame = new JFrame();
		frame.setTitle("Social World Dashboard");
		frame.setBounds(50, 20, 1500, 975);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setContentPane(createContent());
		frame.setVisible(true);
		mainFrame = frame;
		animalWindow = new AnimalWindow(frame);
		animalWindow.setSelectionListener(this::selectAnimal);
		animalWindow.show();

		refresh();
		new Timer(REFRESH_MILLIS, event -> refresh()).start();
	}

	private JPanel createContent() {
		labelHeader = new JLabel(" ");
		labelHeader.setFont(labelHeader.getFont().deriveFont(Font.BOLD, 16f));
		labelHeader.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

		JPanel content = new JPanel(new BorderLayout());
		content.add(createHeader(), BorderLayout.NORTH);
		content.add(grid, BorderLayout.CENTER);
		content.add(createRightArea(), BorderLayout.EAST);
		content.add(createBottomArea(), BorderLayout.SOUTH);

		grid.setSelectionListener(this::selectByClick);
		matrix.setSelectionListener(this::selectByClick);
		return content;
	}

	private JPanel createHeader() {
		automaticButton.setToolTipText("Zeigt rechts den Menschen mit der gr\u00F6\u00DFten \u00C4nderung, jeden mindestens "
				+ AutomaticSelection.HOLD_MILLIS / 1000 + " s lang. Ein Klick in Raster oder Matrix schaltet sie aus.");
		automaticButton.addActionListener(event -> switchAutomatic());
		typesButton.setToolTipText("Zeigt in einem eigenen Fenster, welcher Mensch welchen Typ hat, oder die Anzahl pro Typ.");
		typesButton.addActionListener(event -> showTypes());
		inventoryButton.setToolTipText("Zeigt in einem eigenen Fenster das Inventar der zuletzt gew\u00E4hlten Figur,"
				+ " Mensch oder Tier. Das Fenster folgt der Auswahl.");
		inventoryButton.addActionListener(event -> showInventory());

		needsButton.setToolTipText("Beendet bei allen Schlafenden und Essenden die Aktion und setzt tiredness und hunger auf 20."
				+ " Ein g\u00F6ttlicher Eingriff, um Aktionen und Reaktionen zu sehen.");
		needsButton.addActionListener(event -> intervene(needsReset, needsButton.getText()));
		needsButton.setVisible(needsReset != null);

		hungryButton.setToolTipText("Weckt alle Schlafenden und setzt bei allen Menschen und Tieren tiredness auf 20 und hunger auf 80."
				+ " Ein g\u00F6ttlicher Eingriff, um Mahlzeiten und das Futterholen zu sehen. Danach nicht die Welt speichern.");
		hungryButton.addActionListener(event -> intervene(hungryMaking, hungryButton.getText()));
		hungryButton.setVisible(hungryMaking != null);

		saveButton.setToolTipText("Speichert den laufenden Stand als gespeicherte Welt; der n\u00E4chste Start l\u00E4dt sie."
				+ " Die Simulation steht daf\u00FCr einige Sekunden.");
		saveButton.addActionListener(event -> saveWorld());
		saveButton.setVisible(worldSaving != null);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		buttons.add(saveButton);
		buttons.add(needsButton);
		buttons.add(hungryButton);
		buttons.add(inventoryButton);
		buttons.add(typesButton);
		buttons.add(automaticButton);

		JPanel header = new JPanel(new BorderLayout());
		header.add(labelHeader, BorderLayout.CENTER);
		header.add(buttons, BorderLayout.EAST);
		return header;
	}

	/**
	 * Lets the button "Wecken & S\u00E4ttigen" call the intervention; it returns the text shown afterwards.
	 * Without it the button is not shown. To be called before show().
	 */
	public void setNeedsReset(Supplier<String> needsReset) {
		this.needsReset = needsReset;
	}

	/** Lets the button "Wecken & Hungrig" call the intervention (2026-12-27); as setNeedsReset. */
	public void setHungryMaking(Supplier<String> hungryMaking) {
		this.hungryMaking = hungryMaking;
	}

	private void intervene(Supplier<String> intervention, String title) {
		if (intervention == null) return;
		String result;
		try {
			result = intervention.get();
		}
		catch (RuntimeException e) {
			e.printStackTrace();
			result = "Fehler: " + e.getMessage();
		}
		JOptionPane.showMessageDialog(null, result, title, JOptionPane.INFORMATION_MESSAGE);
	}

	/** What a button that calls outside gets back: done or not, and the text shown afterwards. */
	public static final class Answer {
		public final boolean done;
		public final String text;

		public Answer(boolean done, String text) {
			this.done = done;
			this.text = text;
		}
	}

	/**
	 * Lets the button "Welt speichern" save the running world (save concept V2c, 2026-11-30); it answers whether it
	 * saved, with the line shown afterwards. Without it the button is not shown. To be called before show().
	 */
	public void setWorldSaving(Supplier<Answer> worldSaving) {
		this.worldSaving = worldSaving;
	}

	/**
	 * Asks first, because saving overwrites the saved world; saves outside the Swing thread, which goes on
	 * drawing, and shows the line afterwards. The button is off while saving, so it saves once at a time.
	 */
	private void saveWorld() {
		if (worldSaving == null) return;
		int answer = JOptionPane.showConfirmDialog(null, "Den laufenden Stand speichern?\n\n"
				+ "Das \u00FCberschreibt die gespeicherte Welt; der n\u00E4chste Start l\u00E4dt diesen Stand.\n"
				+ "Die Simulation steht daf\u00FCr etwa 10 s.\n"
				+ "Gespeichert werden Positionen, Attribute, Inventar und Beh\u00E4lter. Laufende Aktionen (Schlafen, Essen,\n"
				+ "Bewegen), Wissen, Gespr\u00E4che und Wahrnehmungen nicht: nach dem Laden w\u00E4hlen alle neu.\n\n"
				+ "Scheitert das Speichern mittendrin, gibt es keine gespeicherte Welt mehr.",
				"Welt speichern", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
		if (answer != JOptionPane.OK_OPTION) return;
		saveButton.setEnabled(false);
		saveButton.setText("Speichert \u2026");
		Thread saving = new Thread(() -> {
			Answer result;
			try {
				result = worldSaving.get();
			}
			catch (RuntimeException e) {
				e.printStackTrace();
				result = new Answer(false, "Fehler: " + e);
			}
			Answer shown = result;
			SwingUtilities.invokeLater(() -> {
				saveButton.setText("Welt speichern");
				saveButton.setEnabled(true);
				JOptionPane.showMessageDialog(null, shown.text, "Welt speichern",
						shown.done ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
			});
		}, "world saving");
		saving.start();
	}

	private JPanel createBottomArea() {
		populationPanel.setPreferredSize(new Dimension(0, POPULATION_HEIGHT));

		JPanel area = new JPanel(new BorderLayout());
		area.add(populationPanel, BorderLayout.CENTER);
		area.add(createLegend(), BorderLayout.SOUTH);
		return area;
	}

	private JPanel createRightArea() {
		detail.setPreferredSize(new Dimension(DETAIL_WIDTH, 0));

		JPanel area = new JPanel(new BorderLayout());
		area.add(createMatrixArea(), BorderLayout.CENTER);
		area.add(detail, BorderLayout.EAST);
		return area;
	}

	private JPanel createMatrixArea() {
		JPanel scale = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
		scale.add(createLegendEntry("niedrig", AttributeMatrixPanel.COLOR_LOW));
		scale.add(createLegendEntry("Mitte", AttributeMatrixPanel.COLOR_MIDDLE));
		scale.add(createLegendEntry("hoch", AttributeMatrixPanel.COLOR_HIGH));
		scale.add(new JLabel("Strich: k\u00FCrzlich ge\u00E4ndert"));

		JPanel area = new JPanel(new BorderLayout());
		area.setPreferredSize(new Dimension(MATRIX_WIDTH, 0));
		area.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 2));
		area.add(matrix, BorderLayout.CENTER);
		area.add(scale, BorderLayout.SOUTH);
		return area;
	}

	private JPanel createLegend() {
		JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
		for (ActionFamily family : ActionFamily.values()) {
			legend.add(createLegendEntry(family.getLabel(), family.getColor()));
		}
		legend.add(createLegendEntry("Unt\u00E4tig", ActionGridPanel.COLOR_IDLE));
		legend.add(new JLabel("Zahl oben rechts: Intensit\u00E4t.  Balken: Restdauer.  Roter Rahmen: unterbrochen."));
		return legend;
	}

	private JLabel createLegendEntry(String text, Color color) {
		JLabel entry = new JLabel(text);
		entry.setOpaque(true);
		entry.setBackground(color);
		entry.setForeground(ActionGridPanel.readableTextOn(color));
		entry.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
		return entry;
	}

	private void refresh() {
		long nowMillis = ActualTime.inMilliseconds();
		VisualModel.Snapshot snapshot = model.snapshot();

		labelHeader.setText(LocalTime.now().format(CLOCK)
				+ "     Aktiv " + snapshot.countActing() + "/" + VisualModel.OBJECT_COUNT
				+ "     Neue Aktionen/s " + newActionsRate.update(snapshot.newActions, nowMillis)
				+ "     Attribut-\u00C4nderungen/s " + attributeChangesRate.update(snapshot.sumAttributeChanges(), nowMillis));
		if (automatic.isActive()) {
			int objID = automatic.update(snapshot, nowMillis, selectedObject);
			if (objID != selectedObject) show(objID);
		}
		grid.setState(snapshot, nowMillis);
		matrix.setState(snapshot, nowMillis);
		history.record(snapshot, nowMillis);
		population.record(snapshot, nowMillis);
		populationPanel.setState(population.samples(), nowMillis);
		detail.setState(snapshot, history, nowMillis, selectedObject, readSelectedPosition(), readSelectedMove(snapshot), readSelectedType(),
				pictureMode ? "Bildfolge l\u00E4uft, Klicks sind abgeschaltet" : automatic.describe(nowMillis));
		if (inventoryWindow.isOpen()) inventoryWindow.show(readSelectedInventory());
		if (animalWindow != null) animalWindow.refresh(animalModel.snapshot(nowMillis), nowMillis);
	}

	private void showInventory() {
		inventoryWindow.open(mainFrame);
		inventoryWindow.show(readSelectedInventory());
	}

	/**
	 * The inventory of the human or animal selected last, read with the token of the display (cluster visualize).
	 */
	private InventoryView readSelectedInventory() {
		int objID = inventoryFigure.getObjectID();
		if (objID == VisualModel.NO_OBJECT) return InventoryView.none();

		Animal animal = inventoryFigure.isAnimal()
				? Simulation.getInstance().getObjectMaster().getAnimals().get(objID)
				: Simulation.getInstance().getObjectMaster().getHumanoids().get(objID);
		if (animal == null) return InventoryView.missing(objID, inventoryFigure.figure());

		return InventoryView.read(objID, animal, token);
	}

	/** A click in the animal window (animal plan B4e): the inventory window follows the animal. */
	private void selectAnimal(int objID) {
		inventoryFigure.selectAnimal(objID);
		refresh();
		inventoryWindow.toFront();
	}

	private void selectByClick(int objID) {
		// the detail column would ask for a simulation that does not run
		if (pictureMode) return;

		automatic.stop();
		automaticButton.setSelected(false);
		show(objID);
		refresh();
		inventoryWindow.toFront();
	}

	private void switchAutomatic() {
		if (automaticButton.isSelected()) {
			automatic.start(ActualTime.inMilliseconds());
		}
		else {
			automatic.stop();
		}
		refresh();
	}

	private void show(int objID) {
		selectedObject = objID;
		inventoryFigure.selectHuman(objID);
		grid.setSelectedObject(objID);
		matrix.setSelectedObject(objID);
	}

	private String readSelectedPosition() {
		if (selectedObject == VisualModel.NO_OBJECT) return "";

		Humanoid humanoid = Simulation.getInstance().getObjectMaster().getHumanoids().get(selectedObject);
		if (humanoid == null) return "Position unbekannt";

		Position position = humanoid.getPosition(token);
		if (position.checkIsObjectNothing()) return "Position unbekannt";

		return ObjectDetailPanel.positionText(position.getX(token), position.getY(token), position.getZ(token));
	}

	/**
	 * The direction of the running move action of the selected human. simobj_directionMove is not
	 * used: PositionCalculator has no grant to write it (2026-11-19), it always stays (0,0,0).
	 */
	private String readSelectedMove(VisualModel.Snapshot snapshot) {
		if (selectedObject == VisualModel.NO_OBJECT) return "";
		return moveTextOf(model.getLastAction(selectedObject), snapshot.get(selectedObject).acting);
	}

	static String moveTextOf(Object action, boolean acting) {
		if (!acting || !(action instanceof ActionMove)) return ObjectDetailPanel.moveText(0f, 0f, 0f);

		Vector direction = ((ActionMove) action).getDirection();
		if (direction == null || direction.checkIsObjectNothing()) return ObjectDetailPanel.moveText(0f, 0f, 0f);

		return ObjectDetailPanel.moveText(direction.getX(), direction.getY(), direction.getZ());
	}

	/**
	 * Reads the type of every human once; the types do not change while the simulation runs.
	 * The names of the types come from characters.csv.
	 */
	private void showTypes() {
		Map<Integer, Integer> influenceTypeByHumanoid = new HashMap<>();
		Simulation.getInstance().getObjectMaster().getHumanoids().forEach(
				(objID, humanoid) -> influenceTypeByHumanoid.put(objID, humanoid.getInfluenceType(EventType.selfSleep.getIndex())));

		Map<Integer, String> nameByType = new HashMap<>();
		for (AttributeCharacter character : AttributeCharacterCatalog.load().getCharacters()) {
			nameByType.put(character.getNumber(), character.getName());
		}

		new TypeOverviewWindow(new TypeOverview(influenceTypeByHumanoid, nameByType)).show();
	}

	/**
	 * Since A7 of the EID concept a human has the same influence type for every event type,
	 * the one of the character of its attribute array; one event type is enough to read it.
	 */
	private String readSelectedType() {
		if (selectedObject == VisualModel.NO_OBJECT) return "";

		Humanoid humanoid = Simulation.getInstance().getObjectMaster().getHumanoids().get(selectedObject);
		if (humanoid == null) return "";

		return ObjectDetailPanel.typeText(humanoid.getInfluenceType(EventType.selfSleep.getIndex()));
	}
}
