/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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
package org.socialworld.tools.dct;
import org.socialworld.datasource.mariaDB.Table;
import java.awt.EventQueue;

import javax.swing.JFrame;
import java.awt.TextArea;

import java.awt.List;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.ToolTipManager;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.socialworld.tools.animals.AnimalHierarchy;
import org.socialworld.tools.animals.AnimalHierarchyGenerator;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.Nutrient;
import org.socialworld.attributes.properties.Taste;
import org.socialworld.datasource.tablesSimulation.TableObject;
import org.socialworld.datasource.createObjects.AppearanceCatalog;
import org.socialworld.datasource.createObjects.BodyBuildCatalog;
import org.socialworld.datasource.createObjects.CatalogCheck;
import org.socialworld.datasource.createObjects.CompositionCatalog;
import org.socialworld.datasource.createObjects.DietCatalog;
import org.socialworld.datasource.createObjects.PredationCatalog;
import org.socialworld.datasource.createObjects.FoodGrowthCatalog;
import org.socialworld.datasource.createObjects.FoodSmellCatalog;
import org.socialworld.datasource.createObjects.EventSensesCatalog;
import org.socialworld.datasource.createObjects.InterpretationCatalog;
import org.socialworld.datasource.createObjects.MassCatalog;
import org.socialworld.datasource.createObjects.MaterialKnowledgeCatalog;
import org.socialworld.datasource.createObjects.NaturalColourSets;
import org.socialworld.datasource.createObjects.PaletteCatalog;
import org.socialworld.datasource.createObjects.PaletteSets;
import org.socialworld.datasource.createObjects.StartEquipmentCatalog;
import org.socialworld.datasource.createObjects.CompositionSets;
import org.socialworld.datasource.createObjects.SurfaceCatalog;
import org.socialworld.datasource.createObjects.SurfaceSets;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatAppearance;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatBodyBuild;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatDiet;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatPredation;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodGrowth;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatFoodSmell;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatEventSenses;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatInterpretation;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMass;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatMaterialKnowledge;
import org.socialworld.datasource.tablesSimulation.catalogs.TableCatStartEquipment;
import org.socialworld.datasource.tablesSimulation.propertySets.TableColourSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindColourSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindMaterialSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableKindSurfaceSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableMaterialSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableNutrientSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableSet;
import org.socialworld.datasource.tablesSimulation.propertySets.TableTasteSet;
import org.socialworld.datasource.tablesSimulation.states.TableStateComposition;
import org.socialworld.datasource.tablesSimulation.states.TableStateEatable;


public class PropertySetCreationTool {

	// the objects that get states with sets ("States mit Sets füllen"), along the ID bands of the ObjectMaster
	// (10.000 IDs per type since 2026-11-23): 100 humans today, about 1.060 items (start equipment of the
	// characters, loose apples) with room to spare
	static final int FIRST_HUMAN_ID = 1;
	static final int HUMAN_STATE_IDS = 200;
	static final int FIRST_ITEM_ID = 30001;
	static final int ITEM_STATE_IDS = 2000;

	
	
	private CreatePropertySet propertySets;
		
	private JFrame frame;
	
	
	TextArea textInput = new TextArea();
	JButton buttonGenerate = button("Generieren", "Erzeugt aus dem Text neue Sets der oben gewählten Art (Colour, Material, Nutrient, Taste)", "und hängt sie hinten an swset_colour / _material / _nutrient / _taste an.", "Material: neue Sets landen hinter den Oberflächen-Sets (ab 1000) und werden", "vom nächsten „Oberflächen aus Katalog“ wieder gelöscht.", "Colour: neue Sets landen hinter den Palettensätzen (ab 2000) und werden vom nächsten", "„Farbpaletten aus Katalog“ wieder gelöscht.");

	JButton buttonFillStatesWithSets = button("FillStates", "Vergibt pro Objekt-ID (Menschen ab 1, Items ab 30001) reihum Sets und leert die Tabellen vorher:", "swstate_eatable (Nährstoff, Geschmack) für alle; swstate_composition leert es nur (die füllt die Simulation beim Start).", "swstate_appearance fasst es nicht an: Farben und Oberflächen schreibt der Start einer neuen Welt. Vorher FillObject.");

	JButton buttonFillObjectWithDummy = button("FillObject", "Legt in sw_object die fehlenden Zeilen an (Menschen ab 1, Items ab 30001).", "Löscht nichts. Nötig vor FillStates.");

	JButton buttonClearComposition = button("Zusammensetzung leeren", "Leert swstate_composition (fragt vorher).", "Nicht mehr nötig vor einem Lauf: Seit 2026-11-26 leert der Start der Simulation die Tabelle selbst,", "denn das Laden der States ist noch nicht fertig. Danach leitet die Simulation", "die Zusammensetzung jeder Instanz aus swkind_materialset ab und speichert sie hier.");
	JButton buttonMaterialSetsFromCatalog = button("Material-Sets aus Katalog", "Liest composition.csv und schreibt 5 Varianten pro Klasse:", "die Sets ab 100 in swset_material und die Zuordnung Klasse + Variante → Set in swkind_materialset.", "Löscht vorher die Sets 100 .. 999 und alle Zuordnungen; die Sets unter 100 und die Oberflächen ab 1000 bleiben.");
	JButton buttonColourPalettesFromCatalog = button("Farbpaletten aus Katalog", "Liest palette.csv, appearance.csv und die Oberflächensätze 100 .. 1999 aus swset_material und schreibt in swset_colour:", "je Oberflächensatz den Naturfarbsatz mit derselben ID (Farben der Materialien nach Anteil),", "ab 2000 die Palettensätze, und die Zuordnung Klasse + Fläche + Variante → Satz in swkind_colourset (natural ohne Satz).", "Löscht vorher die Farbsätze 100 .. 3999 und alle Zeilen von swkind_colourset; die alten Sätze unter 100 bleiben.", "Vorher „Material-Sets aus Katalog“ und „Oberflächen aus Katalog“, wenn die Oberflächen nicht aktuell sind.");
	JButton buttonAnimalHierarchy = button("Tier-Hierarchie erzeugen", "Liest animal_hierarchy.json und schreibt daraus die Java-Dateien der Tiere:",
			"je Tierklasse Sogn..., Enum... und die Mappings auf unteren Wert und Wort, AnimalLevelWords und die Klassen der Tiere",
			"(Tierklassen, Gruppen, Ordnungen, Arten); Klassen mit @ModifiedByDeveloper bleiben unberührt.",
			"Schreibt nur Dateien, deren Text sich ändert, nach src/main/java (vom Arbeitsverzeichnis aus); schreibt nichts in die DB.",
			"Hat die Datei ein Problem, wird nichts geschrieben. Danach neu kompilieren und die Wörter neu erzeugen.");
	JButton buttonCatalogsIntoDatabase = button("Kataloge in DB", "Liest appearance.csv, mass.csv, characters.csv (Körperbau), equipment.csv, interpretation.csv, event_senses.csv,", "material_knowledge.csv, diet.csv, predation.csv und food_growth.csv und schreibt ihr Abbild in swcat_appearance, swcat_mass, swcat_bodybuild, swcat_startequipment,", "swcat_interpretation, swcat_eventsenses, swcat_materialknowledge, swcat_diet, swcat_predation und swcat_food_growth; die Simulation liest nur diese Tabellen.", "Alles oder nichts: Hat eine Datei ein Problem, fehlt zu einem Körperbau Human.<build> in mass.csv oder composition.csv", "oder nennt material_knowledge.csv einen Charakter, den es nicht gibt, wird nichts geschrieben. Leert vorher die zehn Tabellen.");
	JButton buttonSurfaceSetsFromCatalog = button("Oberflächen aus Katalog", "Liest surface.csv und schreibt 5 Varianten pro Schlüssel (Human, Klasse, Klasse/Material):", "die Sets ab 1000 in swset_material und die Zuordnung Schlüssel + Variante → Set in swkind_surfaceset.", "Löscht vorher die Sets 1000 .. 1999 und alle Zuordnungen von swkind_surfaceset.", "Ein Gegenstand ohne Zeile bekommt beim Start die Oberfläche seiner Zusammensetzung.");

	private String[] comboBoxSetsEntrys = {
			    "Colour", "Material", "Nutrient", "Taste"  };

	List sets = new List();
	
	TableSet tableSet;
	

	/**
	 * Launch the application.
	 */
	/**
	 * Counts in the table what is really there (not what the loop tried): the rows of the humans and of the items.
	 * A refused insert (e.g. no row in sw_object for the foreign key) shows as a missing row and a warning.
	 */
	private static void reportRows(String what, Table table) {
		int humans = countIds(table, FIRST_HUMAN_ID, HUMAN_STATE_IDS);
		int items = countIds(table, FIRST_ITEM_ID, ITEM_STATE_IDS);
		System.out.println(what + ": " + humans + " of " + HUMAN_STATE_IDS + " humans, " + items + " of " + ITEM_STATE_IDS + " items in the table");
		if (humans < HUMAN_STATE_IDS || items < ITEM_STATE_IDS) {
			System.out.println(what + ": WARNING, rows are missing (for the states: does sw_object have them? press FillObject first)");
		}
	}

	private static int countIds(Table table, int first, int count) {
		table.select(1, "WHERE id BETWEEN " + first + " AND " + (first + count - 1), "");
		return table.rowCount();
	}

	private static long secondsSince(long startMillis) {
		return (System.currentTimeMillis() - startMillis) / 1000;
	}

	/**
	 * A button with a tooltip that says what it does (2026-11-25). Swing instead of AWT, because an AWT button has no
	 * tooltip; the small margin keeps the texts readable at the old widths.
	 */
	private static JButton button(String text, String... tooltipLines) {
		JButton button = new JButton(text);
		button.setMargin(new Insets(1, 2, 1, 2));
		button.setToolTipText("<html>" + String.join("<br>", tooltipLines) + "</html>");
		return button;
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					PropertySetCreationTool window = new PropertySetCreationTool();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public PropertySetCreationTool() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		
		frame = new JFrame();
		frame.setBounds(50, 50, 1300, 750);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		ToolTipManager.sharedInstance().setDismissDelay(20000);	// long enough to read the tooltips of the buttons
		
		JLabel lblTexteingabe = new JLabel("Texteingabe:");
		lblTexteingabe.setBounds(10, 10, 177, 14);
		frame.getContentPane().add(lblTexteingabe);
		textInput.setBounds(10, 30, 900, 200);
		frame.getContentPane().add(textInput);

		JLabel lblChooseSet = new JLabel("Auswahl Sets:");
		lblChooseSet.setBounds(938, 10, 177, 14);
		frame.getContentPane().add(lblChooseSet);
		JComboBox comboBoxSets = new JComboBox();
		for(int i = 0; i < comboBoxSetsEntrys.length; i++)
			comboBoxSets.addItem(comboBoxSetsEntrys[i]);
		comboBoxSets.setBounds(938, 30, 177, 24);
		frame.getContentPane().add(comboBoxSets);
	
		buttonGenerate.addActionListener(new ActionListener() 
		{
			public void actionPerformed(ActionEvent e) 
			
			{
				
				String input;
				input=textInput.getText();
			
				
				generatePropertySets(input, comboBoxSets.getSelectedItem().toString());
						//"Colour");
	
				
			}
		});
		buttonGenerate.setBounds(938, 60, 77, 26);
		frame.getContentPane().add(buttonGenerate);
		
		buttonFillStatesWithSets.addActionListener(new ActionListener() 
		{
			public void actionPerformed(ActionEvent e) 
			{
			    // 1. Array für die nicht-fortlaufenden IDs dynamisch erstellen.
			    // Die IDs folgen den Bändern des ObjectMaster (10.000 je Typ seit 2026-11-23): Menschen ab 1,
			    // Items ab 30.001. Bis dahin standen hier 1..100 und 3001..3775 (Bänder von 1.000).
			    int totalIds = HUMAN_STATE_IDS + ITEM_STATE_IDS;
			    int[] activeIds = new int[totalIds];
			    int index = 0;
			    
			    // Menschen: 1 .. HUMAN_STATE_IDS
			    for (int id = FIRST_HUMAN_ID; id < FIRST_HUMAN_ID + HUMAN_STATE_IDS; id++) {
			        activeIds[index++] = id;
			    }
			    // Items: 30001 .. 30000 + ITEM_STATE_IDS
			    for (int id = FIRST_ITEM_ID; id < FIRST_ITEM_ID + ITEM_STATE_IDS; id++) {
			        activeIds[index++] = id;
			    }

			    int maxSetID_1;
			    int maxSetID_2;
			    int setID_1;
			    int setID_2;
			    
			    // feedback on the console (2026-11-23): the button works in the Swing thread, the window waits until the end
			    long start = System.currentTimeMillis();
			    System.out.println("FillStates: start, " + totalIds + " IDs (humans from " + FIRST_HUMAN_ID + ", items from " + FIRST_ITEM_ID + ")");

			    // no appearance any more (appearance build plan B3.6, F3, 2026-12-14): the start writes swstate_appearance
			    // for a new world itself, with the colours of palette.csv and the surfaces of surface.csv

			    // no composition any more (body build concept B4, 2026-11-25): swstate_composition belongs to the
			    // simulation, which derives it per instance from swkind_materialset at its start (humans too) and
			    // saves it; FillStates only empties it (user 2026-11-25), like the button "Zusammensetzung leeren"
			    TableStateComposition tableComposition = new TableStateComposition();
			    tableComposition.clear();
			    System.out.println("FillStates: swstate_composition emptied (" + secondsSince(start) + " s); the simulation fills it at its start");

			    TableStateEatable tableEatable = new TableStateEatable();
			    tableEatable.clear();
			    maxSetID_1 = tableEatable.getNewID("swset_nutrient", "nutrient_set_id") - 1;
			    maxSetID_2 = tableEatable.getNewID("swset_taste", "taste_set_id") - 1;
			    
			    // Für jede ID aus dem Array ausführen
			    for (int id : activeIds) {
			        setID_1 = (id % maxSetID_1);
			        setID_2 = (id % maxSetID_2);
			        tableEatable.insert(id, setID_1, setID_2);
			    }
			    reportRows("FillStates: swstate_eatable (" + secondsSince(start) + " s)", tableEatable);
			    System.out.println("FillStates: finished after " + secondsSince(start) + " s");
			}
		});
		buttonFillStatesWithSets.setBounds(938, 510, 77, 26);
		frame.getContentPane().add(buttonFillStatesWithSets);
		
		buttonFillObjectWithDummy.addActionListener(new ActionListener() 
		{
			public void actionPerformed(ActionEvent e) 
			{
			    // 2026-11-23: no clear any more (many tables refer to sw_object by foreign key, and the rows of the old
			    // bands stay); only the missing rows of the new bands are added: humans 1.., items 30001.. (type 1, 4)
			    TableObject table = new TableObject();
			    System.out.println("FillObject: start, humans " + FIRST_HUMAN_ID + ".." + (FIRST_HUMAN_ID + HUMAN_STATE_IDS - 1)
			    		+ ", items " + FIRST_ITEM_ID + ".." + (FIRST_ITEM_ID + ITEM_STATE_IDS - 1));
			    for (int id = FIRST_HUMAN_ID; id < FIRST_HUMAN_ID + HUMAN_STATE_IDS; id++) {
			        table.insertIfMissing(id, 1);
			    }
			    for (int id = FIRST_ITEM_ID; id < FIRST_ITEM_ID + ITEM_STATE_IDS; id++) {
			        table.insertIfMissing(id, 4);
			    }
			    reportRows("FillObject: sw_object", table);
			}
		});
		buttonFillObjectWithDummy.setBounds(938, 460, 77, 26);
		frame.getContentPane().add(buttonFillObjectWithDummy);

		buttonSurfaceSetsFromCatalog.addActionListener(event -> writeSurfaceSetsFromCatalog());
		buttonSurfaceSetsFromCatalog.setBounds(938, 330, 177, 26);
		frame.getContentPane().add(buttonSurfaceSetsFromCatalog);

		buttonMaterialSetsFromCatalog.addActionListener(event -> writeMaterialSetsFromCatalog());
		buttonMaterialSetsFromCatalog.setBounds(938, 280, 177, 26);
		frame.getContentPane().add(buttonMaterialSetsFromCatalog);

		buttonColourPalettesFromCatalog.addActionListener(event -> writeColourPalettesFromCatalog());
		buttonColourPalettesFromCatalog.setBounds(938, 380, 177, 26);
		frame.getContentPane().add(buttonColourPalettesFromCatalog);

		// animal plan C5 (2026-12-21): writes source files, not the database; comes before the catalogs
		buttonAnimalHierarchy.addActionListener(event -> writeAnimalHierarchy());
		buttonAnimalHierarchy.setBounds(938, 160, 177, 26);
		frame.getContentPane().add(buttonAnimalHierarchy);
		JLabel lblSourceFiles = new JLabel("Quelltext (danach kompilieren):");
		lblSourceFiles.setBounds(938, 140, 250, 14);
		frame.getContentPane().add(lblSourceFiles);

		buttonCatalogsIntoDatabase.addActionListener(event -> writeCatalogsIntoDatabase());
		buttonCatalogsIntoDatabase.setBounds(938, 230, 177, 26);
		frame.getContentPane().add(buttonCatalogsIntoDatabase);

		buttonClearComposition.addActionListener(event -> clearComposition());
		buttonClearComposition.setBounds(938, 560, 177, 26);
		frame.getContentPane().add(buttonClearComposition);
		
		// order of the buttons (2026-12-21): from top to bottom in the order they are usually pressed; the four catalog
		// buttons first (palettes need the material and surface sets), then FillObject before FillStates, last the
		// button that is no longer needed before a run
		JLabel lblCatalogOrder = new JLabel("Kataloge, von oben nach unten:");
		lblCatalogOrder.setBounds(938, 210, 250, 14);
		frame.getContentPane().add(lblCatalogOrder);
		JLabel lblStatesOrder = new JLabel("Objekte und States:");
		lblStatesOrder.setBounds(938, 440, 250, 14);
		frame.getContentPane().add(lblStatesOrder);

		JLabel lblPropertySets = new JLabel("PropertySets:");
		lblPropertySets.setBounds(10, 240, 77, 14);
		frame.getContentPane().add(lblPropertySets);
		sets.setBounds(10, 260, 800, 388);
		frame.getContentPane().add(sets);
		
		
		
		
		
		
		
	}
	
	
	
	
	///////////////////////////////
	// empty swstate_composition (body build concept B4, 2026-11-25)
	///////////////////////////////

	/**
	 * Empties swstate_composition after asking. Since 2026-11-26 the start of the simulation does it itself (loading
	 * the states is not ready yet), so the button is only for emptying by hand; then the simulation derives the
	 * composition of every instance and saves it.
	 */
	private void clearComposition() {
		TableStateComposition table = new TableStateComposition();
		table.select(1, "", "");
		int rows = table.rowCount();
		int answer = JOptionPane.showConfirmDialog(frame,
				"swstate_composition wird geleert (" + rows + " Zeilen).", "Zusammensetzung leeren", JOptionPane.OK_CANCEL_OPTION);
		if (answer != JOptionPane.OK_OPTION) return;
		table.clear();
		table.select(1, "", "");
		System.out.println("Zusammensetzung leeren: " + rows + " rows before, " + table.rowCount() + " now in swstate_composition");
	}

	///////////////////////////////
	// composition.csv -> material sets (composition concept Z3, 2026-11-24)
	///////////////////////////////

	/**
	 * Writes the variants of every class of composition.csv as material sets from CompositionSets.FIRST_SET_ID on and
	 * the coupling class + variant -> set into swkind_materialset. Deletes before only these sets and all couplings;
	 * the sets below FIRST_SET_ID stay. Nothing is written if the catalog has a problem.
	 */
	private void writeMaterialSetsFromCatalog() {
		long start = System.currentTimeMillis();
		CompositionCatalog catalog = CompositionCatalog.fromFile();
		if (!catalog.getProblems().isEmpty()) {
			for (String problem : catalog.getProblems()) System.out.println("Material-Sets: " + problem);
			System.out.println("Material-Sets: nothing written, composition.csv has " + catalog.getProblems().size() + " problems");
			return;
		}
		CompositionSets plan = CompositionSets.plan(catalog);
		if (!plan.fits()) {
			System.out.println("Material-Sets: nothing written, the last set " + plan.lastSetID + " does not fit below " + CompositionSets.MAX_SET_ID);
			return;
		}

		TableMaterialSet tableMaterialSet = TableMaterialSet.getInstance();
		TableKindMaterialSet tableKinds = new TableKindMaterialSet();
		// only its own range since 2026-12-09: the surfaces lie behind it from 1000 on (appearance build plan B2.4)
		tableMaterialSet.deleteSetIDs(CompositionSets.FIRST_SET_ID, CompositionSets.MAX_SET_ID - 1);
		tableKinds.clear();
		for (CompositionSets.SetRow row : plan.sets) {
			tableMaterialSet.insert(row.setID, row.lfdNr, row.material, row.share);
		}
		for (CompositionSets.KindRow row : plan.kinds) {
			tableKinds.insert(row.className, row.variant, row.setID);
		}

		sets.removeAll();
		java.util.Map<Integer, String> texts = new java.util.HashMap<>();
		for (CompositionSets.SetRow row : plan.sets) {
			String part = Material.getName(row.material).name() + " " + row.share;
			texts.merge(row.setID, part, (a, b) -> a + ", " + b);
		}
		for (CompositionSets.KindRow row : plan.kinds) {
			sets.add(row.className + " " + row.variant + " (" + row.setID + "): " + texts.get(row.setID));
		}
		System.out.println("Material-Sets: " + catalog.classNames().size() + " classes, " + plan.kinds.size() + " sets ("
				+ CompositionSets.FIRST_SET_ID + " .. " + plan.lastSetID + "), " + plan.sets.size() + " rows in swset_material ("
				+ secondsSince(start) + " s)");
	}

	///////////////////////////////
	// surface sets from the catalog (appearance build plan B2.4, 2026-12-09)
	///////////////////////////////

	/**
	 * Reads surface.csv and writes its variants as material sets from ID 1000 on and the coupling key + variant ->
	 * set into swkind_surfaceset; before, the sets 1000 .. 1999 and all couplings are deleted. The sets of the
	 * composition (100 .. 999) stay. Nothing is written if the catalog has problems or the sets do not fit.
	 */
	private void writeSurfaceSetsFromCatalog() {
		long start = System.currentTimeMillis();
		SurfaceCatalog catalog = SurfaceCatalog.fromFile();
		if (!catalog.getProblems().isEmpty()) {
			for (String problem : catalog.getProblems()) System.out.println("Oberflächen: " + problem);
			System.out.println("Oberflächen: nothing written, surface.csv has " + catalog.getProblems().size() + " problems");
			return;
		}
		SurfaceSets plan = SurfaceSets.plan(catalog);
		if (!plan.fits()) {
			System.out.println("Oberflächen: nothing written, the last set " + plan.lastSetID + " does not fit below " + SurfaceSets.MAX_SET_ID);
			return;
		}

		TableMaterialSet tableMaterialSet = TableMaterialSet.getInstance();
		TableKindSurfaceSet tableKinds = new TableKindSurfaceSet();
		tableMaterialSet.deleteSetIDs(SurfaceSets.FIRST_SET_ID, SurfaceSets.MAX_SET_ID - 1);
		tableKinds.clear();
		for (CompositionSets.SetRow row : plan.sets) {
			tableMaterialSet.insert(row.setID, row.lfdNr, row.material, row.share);
		}
		for (CompositionSets.KindRow row : plan.kinds) {
			tableKinds.insert(row.className, row.variant, row.setID);
		}

		sets.removeAll();
		java.util.Map<Integer, String> texts = new java.util.HashMap<>();
		for (CompositionSets.SetRow row : plan.sets) {
			String part = Material.getName(row.material).name() + " " + row.share;
			texts.merge(row.setID, part, (a, b) -> a + ", " + b);
		}
		for (CompositionSets.KindRow row : plan.kinds) {
			sets.add(row.className + " " + row.variant + " (" + row.setID + "): " + texts.get(row.setID));
		}
		System.out.println("Oberflächen: " + catalog.keys().size() + " keys, " + plan.kinds.size() + " sets ("
				+ SurfaceSets.FIRST_SET_ID + " .. " + plan.lastSetID + "), " + plan.sets.size() + " rows in swset_material ("
				+ secondsSince(start) + " s)");
	}

	/**
	 * Writes the colour sets of the catalogs (appearance build plan B3.4, 2026-12-14): for every surface set
	 * (swset_material 100 .. 1999, read fresh) the natural colour set with the same ID (F1), the palette sets of
	 * palette.csv from 2000 on, and swkind_colourset. All or nothing: nothing is written if palette.csv or
	 * appearance.csv has problems, a surface set has a material without natural colour, or the sets do not fit.
	 */
	private void writeColourPalettesFromCatalog() {
		long start = System.currentTimeMillis();
		PaletteCatalog palette = PaletteCatalog.fromFile();
		AppearanceCatalog appearance = AppearanceCatalog.fromFile();
		java.util.List<String> problems = new java.util.ArrayList<>();
		for (String problem : palette.getProblems()) problems.add("palette.csv: " + problem);
		for (String problem : appearance.getProblems()) problems.add("appearance.csv: " + problem);
		PaletteSets paletteSets = PaletteSets.plan(palette);
		if (!paletteSets.fits()) problems.add("the last palette set " + paletteSets.lastSetID + " does not fit below " + PaletteSets.MAX_SET_ID);

		java.util.List<NaturalColourSets.SurfaceRow> surfaceRows = new java.util.ArrayList<>();
		for (TableMaterialSet.Row row : TableMaterialSet.getInstance().readRows(NaturalColourSets.FIRST_SET_ID, NaturalColourSets.MAX_SET_ID - 1)) {
			surfaceRows.add(new NaturalColourSets.SurfaceRow(row.setID, Material.getName(row.material), row.share));
		}
		NaturalColourSets naturalSets = NaturalColourSets.plan(surfaceRows,
				material -> appearance.get(material) == null ? null : appearance.get(material).colour);
		problems.addAll(naturalSets.problems);
		if (!problems.isEmpty()) {
			for (String problem : problems) System.out.println("Farbpaletten: " + problem);
			System.out.println("Farbpaletten: nothing written, " + problems.size() + " problems");
			return;
		}

		TableColourSet tableColourSet = TableColourSet.getInstance();
		TableKindColourSet tableKinds = new TableKindColourSet();
		tableColourSet.deleteSetIDs(NaturalColourSets.FIRST_SET_ID, PaletteSets.MAX_SET_ID - 1);
		tableKinds.clear();
		for (PaletteSets.ColourRow row : naturalSets.sets) tableColourSet.insert(row.setID, row.lfdNr, row.colour, row.share);
		for (PaletteSets.ColourRow row : paletteSets.sets) tableColourSet.insert(row.setID, row.lfdNr, row.colour, row.share);
		java.util.List<TableKindColourSet.Row> kindRows = new java.util.ArrayList<>();
		for (PaletteSets.KindRow row : paletteSets.kinds) {
			kindRows.add(new TableKindColourSet.Row(row.classKey, row.surface, row.variant, row.setID));
		}
		int kindsWritten = tableKinds.write(kindRows);

		sets.removeAll();
		java.util.Map<Integer, String> texts = new java.util.HashMap<>();
		for (PaletteSets.ColourRow row : paletteSets.sets) {
			texts.merge(row.setID, Colour.getName(row.colour).name() + " " + row.share, (a, b) -> a + ", " + b);
		}
		for (PaletteSets.KindRow row : paletteSets.kinds) {
			sets.add(row.classKey + " " + row.surface + " " + row.variant + ": "
					+ (row.setID == null ? "natural" : "(" + row.setID + ") " + texts.get(row.setID)));
		}
		System.out.println("Farbpaletten: " + naturalSets.count + " natural colour sets (IDs of the surface sets "
				+ NaturalColourSets.FIRST_SET_ID + " .. " + (NaturalColourSets.MAX_SET_ID - 1) + ", " + naturalSets.sets.size()
				+ " rows), " + (paletteSets.lastSetID - PaletteSets.FIRST_SET_ID + 1) + " palette sets (" + PaletteSets.FIRST_SET_ID
				+ " .. " + paletteSets.lastSetID + ", " + paletteSets.sets.size() + " rows), "
				+ (kindsWritten < 0 ? "swkind_colourset FAILED" : kindsWritten + " of " + kindRows.size() + " rows in swkind_colourset")
				+ " (" + secondsSince(start) + " s)");
	}

	/**
	 * Writes the image of the catalogs into the swcat_ tables (catalogs in the DB, K5, build plan C4,
	 * 2026-12-09; the three of the interpretation since build plan M11 N3, 2026-12-15): reads the files, checks them
	 * together (CatalogCheck), and only if all is well empties and writes the seven tables; no transaction. Reports the
	 * rows per table.
	 */
	/**
	 * Writes the Java files of the animal hierarchy from animal_hierarchy.json (animal plan C5, 2026-12-21). Writes
	 * nothing if the data have a problem or src/main/java is not below the working directory.
	 */
	private void writeAnimalHierarchy() {
		AnimalHierarchy hierarchy = AnimalHierarchy.load();
		java.util.List<String> problems = hierarchy.check();
		if (!problems.isEmpty()) {
			for (String problem : problems) System.out.println("Tier-Hierarchie: " + problem);
			System.out.println("Tier-Hierarchie: nothing written, " + problems.size() + " problems");
			JOptionPane.showMessageDialog(frame, "Nichts geschrieben: " + problems.size() + " Probleme in animal_hierarchy.json (siehe Konsole).");
			return;
		}
		Path sourceRoot = Paths.get(System.getProperty("user.dir"), "src", "main", "java");
		if (!Files.isDirectory(sourceRoot.resolve("org/socialworld"))) {
			System.out.println("Tier-Hierarchie: nothing written, no source folder " + sourceRoot);
			JOptionPane.showMessageDialog(frame, "Nichts geschrieben: kein Quellordner " + sourceRoot);
			return;
		}
		try {
			java.util.List<String> written = AnimalHierarchyGenerator.writeInto(sourceRoot, hierarchy);
			for (String file : written) System.out.println("Tier-Hierarchie: written " + file);
			System.out.println("Tier-Hierarchie: " + written.size() + " files written, the others are up to date");
			JOptionPane.showMessageDialog(frame, written.isEmpty() ? "Alle Dateien sind aktuell."
					: written.size() + " Dateien geschrieben (siehe Konsole). Jetzt neu kompilieren.");
		} catch (IOException e) {
			System.out.println("Tier-Hierarchie: writing failed: " + e.getMessage());
			JOptionPane.showMessageDialog(frame, "Schreiben fehlgeschlagen: " + e.getMessage());
		}
	}

	private void writeCatalogsIntoDatabase() {
		long start = System.currentTimeMillis();
		AppearanceCatalog appearance = AppearanceCatalog.fromFile();
		MassCatalog mass = MassCatalog.fromFile();
		BodyBuildCatalog bodyBuild = BodyBuildCatalog.fromFile();
		StartEquipmentCatalog equipment = StartEquipmentCatalog.fromFile();
		CompositionCatalog composition = CompositionCatalog.fromFile();
		InterpretationCatalog interpretation = InterpretationCatalog.fromFile();
		EventSensesCatalog eventSenses = EventSensesCatalog.fromFile();
		MaterialKnowledgeCatalog materialKnowledge = MaterialKnowledgeCatalog.fromFile();
		DietCatalog diet = DietCatalog.fromFile();
		PredationCatalog predation = PredationCatalog.fromFile();
		FoodGrowthCatalog foodGrowth = FoodGrowthCatalog.fromFile();
		FoodSmellCatalog foodSmell = FoodSmellCatalog.fromFile();
		java.util.List<String> problems = CatalogCheck.problems(appearance, mass, bodyBuild, equipment, composition,
				interpretation, eventSenses, materialKnowledge, diet, predation, foodGrowth, foodSmell);
		if (!problems.isEmpty()) {
			for (String problem : problems) System.out.println("Kataloge: " + problem);
			System.out.println("Kataloge: nothing written, " + problems.size() + " problems");
			return;
		}

		TableCatAppearance tableAppearance = new TableCatAppearance();
		TableCatMass tableMass = new TableCatMass();
		TableCatBodyBuild tableBodyBuild = new TableCatBodyBuild();
		TableCatStartEquipment tableEquipment = new TableCatStartEquipment();
		TableCatInterpretation tableInterpretation = new TableCatInterpretation();
		TableCatEventSenses tableEventSenses = new TableCatEventSenses();
		TableCatMaterialKnowledge tableMaterialKnowledge = new TableCatMaterialKnowledge();
		TableCatDiet tableDiet = new TableCatDiet();
		TableCatPredation tablePredation = new TableCatPredation();
		TableCatFoodGrowth tableFoodGrowth = new TableCatFoodGrowth();
		TableCatFoodSmell tableFoodSmell = new TableCatFoodSmell();
		tableAppearance.clear();
		tableMass.clear();
		tableBodyBuild.clear();
		tableEquipment.clear();
		tableInterpretation.clear();
		tableEventSenses.clear();
		tableMaterialKnowledge.clear();
		tableDiet.clear();
		tablePredation.clear();
		tableFoodGrowth.clear();
		tableFoodSmell.clear();
		String written = reportCatalog(TableCatAppearance.TABLE_NAME, tableAppearance.write(appearance.toRows()), tableAppearance.count())
				+ ", " + reportCatalog(TableCatMass.TABLE_NAME, tableMass.write(mass.toRows()), tableMass.count())
				+ ", " + reportCatalog(TableCatBodyBuild.TABLE_NAME, tableBodyBuild.write(bodyBuild.toRows()), tableBodyBuild.count())
				+ ", " + reportCatalog(TableCatStartEquipment.TABLE_NAME, tableEquipment.write(equipment.toRows()), tableEquipment.count())
				+ ", " + reportCatalog(TableCatInterpretation.TABLE_NAME, tableInterpretation.write(interpretation.toRows()), tableInterpretation.count())
				+ ", " + reportCatalog(TableCatEventSenses.TABLE_NAME, tableEventSenses.write(eventSenses.toRows()), tableEventSenses.count())
				+ ", " + reportCatalog(TableCatMaterialKnowledge.TABLE_NAME, tableMaterialKnowledge.write(materialKnowledge.toRows()), tableMaterialKnowledge.count())
				+ ", " + reportCatalog(TableCatDiet.TABLE_NAME, tableDiet.write(diet.toRows()), tableDiet.count())
				+ ", " + reportCatalog(TableCatPredation.TABLE_NAME, tablePredation.write(predation.toRows()), tablePredation.count())
				+ ", " + reportCatalog(TableCatFoodGrowth.TABLE_NAME, tableFoodGrowth.write(foodGrowth.toRows()), tableFoodGrowth.count())
				+ ", " + reportCatalog(TableCatFoodSmell.TABLE_NAME, tableFoodSmell.write(foodSmell.toRows()), tableFoodSmell.count());
		System.out.println("Kataloge: " + written + " (" + secondsSince(start) + " s)");
	}

	/** @return "swcat_mass 118 rows", or the failure if a statement failed or the count differs */
	private static String reportCatalog(String table, int written, int counted) {
		if (written < 0) return table + " FAILED (" + counted + " rows in the table)";
		if (written != counted) return table + " " + counted + " rows, but " + written + " written";
		return table + " " + counted + " rows";
	}

	///////////////////////////////
	//Input -> generate property set  //
	///////////////////////////////

	private void generatePropertySets(String input, String propName) {

		int set_id = 0;
		int maxSetElementValue = 0;

		switch(propName) {
		case "Colour":
			tableSet = TableColourSet.getInstance();
			set_id = tableSet.getNewID("colour_set_id");
			maxSetElementValue = Colour.getMaxIndex();
			break;
		case "Material":
			tableSet =  TableMaterialSet.getInstance();
			set_id = tableSet.getNewID("material_set_id");
			maxSetElementValue = Material.getMaxIndex();
			break;
		case "Nutrient":
			tableSet =  TableNutrientSet.getInstance();
			set_id = tableSet.getNewID("nutrient_set_id");
			maxSetElementValue = Nutrient.getMaxIndex();
			break;
		case "Taste":
			tableSet =  TableTasteSet.getInstance();
			set_id = tableSet.getNewID("taste_set_id");
			maxSetElementValue = Taste.getMaxIndex();
			break;
		default:
			return;
		}

		
		int[][] resultPropertySets;
		int laengeTeil = 100;
		int zero = 0; 
		int iteratorTeile;                                   
		int startTeil = 0;                              
		int endeTeil = 100;   						  

		
		input = input.toLowerCase();	
		

		int anzahlTeileGesamnt = input.length() / laengeTeil;            

		String[] tab = new String [anzahlTeileGesamnt];

           
		for(iteratorTeile = zero; iteratorTeile < anzahlTeileGesamnt; ++iteratorTeile)
		{	            	
			tab[iteratorTeile] = input.substring(startTeil,endeTeil);
			startTeil += laengeTeil;
			endeTeil += laengeTeil;
		}

		

		
		for(iteratorTeile = zero; iteratorTeile < anzahlTeileGesamnt; iteratorTeile++)	
		{		
			String input1 = tab[iteratorTeile];

			propertySets = new CreatePropertySet();
			
			resultPropertySets = propertySets.calculatePropertySet(input1,  maxSetElementValue);

			String output = "";
			for (int i = 0; i < resultPropertySets.length; i++) {
				if (output.length() > 0) output = output + ";";
				output = output + "(" + resultPropertySets[i][0] + "," + resultPropertySets[i][1] + ")";
			}
			addToTableSet(set_id, output ) ;
			set_id++;
			sets.add("{" + output + "}");
		}		    

	}
	
	private void addToTableSet(int set_id, String set) {
		int lfd_nr;
		
		String[] elements;
		String[] pair;
		
		elements = set.split(";");
		lfd_nr = 0;
		for (String elem : elements) {
			pair = elem.split(",");
			lfd_nr++;
			tableSet.insert(set_id, lfd_nr, 
					Integer.parseInt(pair[0].substring(1, pair[0].length())), 
					Integer.parseInt(pair[1].substring(0, pair[1].length()-1)));
		}
	}
	
}
