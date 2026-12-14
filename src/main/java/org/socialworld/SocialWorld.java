/*
 * Social World
 * Copyright (C) 2014  Mathias Sikos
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
package org.socialworld;


import org.socialworld.actions.AbstractAction;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.AttributeArray;
import org.socialworld.core.RunningSaving;
import org.socialworld.core.Simulation;
import org.socialworld.workbench.act.ActionCreationTool;
import org.socialworld.workbench.act.NeedsReset;
import org.socialworld.visualize.ISimVisualization;
import org.socialworld.visualize.SimDashboard;



/**
 * @author Mathias Sikos (MatWorsoc)
 * 
 */
public class SocialWorld  {
	
	public static final String PLUGIN_ID = "org.socialworld";


	private static SocialWorld currentObject;

	private static volatile Simulation simulation;	// volatile: the button "Welt speichern" reads it from its own thread
	
	private static boolean  visualize = false;
	private static ISimVisualization visualizeSimulation;

/*	private SocialWorld() {
		super();
		simulation = Simulation.getInstance();
		
	}
*/	
	
	/**
	 * TEMPORARY test aid (2026-12-14), to be removed again: the start waits until this second of the minute, so
	 * second 0 comes a few seconds later, while the world is still being created or loaded. It shows that the run
	 * then waits for the next full minute (Simulation.startsNow, worldReady). -1 switches it off.
	 */
	private static final int TEST_START_AT_SECOND = 45;

	private static void waitForTestStartSecond() {
		if (TEST_START_AT_SECOND < 0) return;
		System.out.println("TEST: the start waits for second " + TEST_START_AT_SECOND + " (SocialWorld.TEST_START_AT_SECOND)");
		while (ActualTime.asTime().getSecond() != TEST_START_AT_SECOND) {
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
		System.out.println("TEST: waited, the start begins at " + java.time.LocalTime.now().withNano(0));
	}

	public static void main(String[] args)
	{
		//System.out.println("Headless: " + java.awt.GraphicsEnvironment.isHeadless());
	
		SimDashboard dashboard = new SimDashboard();
		// the divine intervention lives in the workbench, the dashboard only offers the button
		dashboard.setNeedsReset(() -> NeedsReset.endSleepingAndEating().toString());
		// saving the running world (save concept V2c, 2026-11-30); the simulation says itself whether the world is ready
		dashboard.setWorldSaving(() -> {
			if (simulation == null) return new SimDashboard.Answer(false, "World: NOT saved, the simulation is not there yet.");
			RunningSaving.Outcome outcome = simulation.saveRunningWorld();
			return new SimDashboard.Answer(outcome.saved, outcome.line);
		});
		visualizeSimulation = dashboard;
		visualizeSimulation.show();

		
//		int a = (int) Float.parseFloat("1" );
//		int b = (int) Float.parseFloat("3.87" );
		
		currentObject = getCurrent();
			
		simulation = Simulation.getInstance();
		
		Simulation.showMessage("myPrint", "Bitte Geduld. Wir starten bei Sekunde 0.");
		
	

		
//		test();
		
		waitForTestStartSecond();
		if (!simulation.startSimulation()) {
			// refused at the start (e.g. the cache of swstate_composition was read before the start emptied the table,
			// body build concept 9.1); the reason is in the console
			System.exit(1);
		}
		visualize = true;
		visualizeSimulation.simulationStarted();
		if (GlobalSwitches.SHOW_ACTION_CREATION_TOOL) {
			new ActionCreationTool().show();
		}
		simulation.stopSimulation();
		
	}
	
	
	public static void startAction(int objID, AbstractAction action) {
		visualizeSimulation.startAction(objID, action);
	}

	public static void stopAction(int objID) {
		visualizeSimulation.stopAction(objID);
	}
	
	public static void showAttributeChanges(int objID, AttributeArray attributes) {
		if (visualize) {
			visualizeSimulation.setAttributes(objID, attributes, true /* with changes */);
		}
	}

	public static void showNoAttributeChanges(int objID, AttributeArray attributes) {
		if (visualize) {
			visualizeSimulation.setAttributes(objID, attributes, false /* without changes */);
		}
	}

	public static SocialWorld getCurrent() {
		if (currentObject == null) {
			currentObject = new SocialWorld();
		}
		return currentObject;
	}

	public static ISimVisualization getSimVisual() {
		return visualizeSimulation;
	}
	
	/**
	 * @return the simulation
	 */
	public Simulation getSimulation() {
		return simulation;
	}

	private static void test()	{
		 
		 TryItOut.tryItOut();
	}
}

/* labels for comments
 * TODO
 * DEBUG
 * QUESTION
 * TEMP_SOLUTION
 * DEFAULT_INTERFACE_METHOD
 * -->
 * SUB_CLASS_IMPLEMENTATION
 * SUB_THREAD_IMPLEMENTATION
 * KNOWLEDGE
 */
