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
package org.socialworld.core;

import org.socialworld.GlobalSwitches;
import org.socialworld.objects.*;
import org.socialworld.propertyChange.ChangedProperty;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import org.socialworld.SocialWorld;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Position;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.Time;
import org.socialworld.calculation.Calculation;
import org.socialworld.calculation.application.AttributeCalculator;
import org.socialworld.calculation.application.KnowledgeCalculator;
import org.socialworld.calculation.application.Scheduler;
import org.socialworld.collections.ObjectByPositionSearch;

import org.socialworld.datasource.pool.EventInfluenceDescriptionPool;
import org.socialworld.datasource.pool.EventReactionDescriptionPool;
import org.socialworld.datasource.pool.State2ActionDescriptionPool;
import org.socialworld.datasource.world.LoadedWorld;
import org.socialworld.map.ground.GroundConfig;
import org.socialworld.map.ground.WorldGround;
import org.socialworld.datasource.world.WorldCheck;
import org.socialworld.datasource.world.WorldMark;
import org.socialworld.datasource.world.WorldReading;
import org.socialworld.datasource.world.WorldSaving;
import org.socialworld.datasource.world.WorldStart;

/**
 * The class Simulation holds all simulation objects and runs the simulation
 * 
 * @author Mathias Sikos (MatWorsoc)
 * 
 */
public class Simulation extends SocialWorldThread {
	
	
	public static  int WITH_LOGGING = 1;
	public static  int WITH_ERROR_LOGGING = 1;

	private static Simulation instance;
	
	private final ObjectMaster objectMaster;

	// threads
	private final EventMaster eventMaster;
	private final ActionMaster actionMaster;
	private final RefreshMaster refreshMaster;
	private final PercipienceMaster percipienceMaster;

	private final ObjectByPositionSearch searchByPosition;
	
	private boolean run = false;
	private int sleepTime = 500;
	
    private TickObjectCooldown objectCooldown = new TickObjectCooldown(ObjectMaster.LIVING_SIM_OBJECTS_MAX_NUMBER);


	private static AccessTokenCore tokenCore = AccessTokenCore.getValid();

	// the creation of the objects at the start (2026-11-25): only until it is over, then null
	private StartCreation startCreation;

	// save concept V2b (2026-11-30): saving the running world only once the world is created or loaded
	private volatile boolean worldReady = false;
	// the wall clock at the first second of the run, 0 before it; sim_time of a running save counts from here (F12)
	private volatile long firstSecondAt = 0;
	// the notice that second 0 came before the world was ready is printed once
	private boolean startPostponedAnnounced = false;

	// ground concept H1b (2026-12-01): the ground from application.properties, loaded first in startSimulation;
	// none before that and without a map (Q6). Never changed afterwards, so every thread may read it.
	private volatile WorldGround ground = WorldGround.none();
	// ground concept H1d: the notice when a saved world is loaded on another ground than it was saved on, else null
	private volatile String groundNotice = null;

	private Simulation() {
		
		
		this.objectMaster = ObjectMaster.getInstance();

		this.eventMaster = EventMaster.getInstance();
		this.actionMaster = ActionMaster.getInstance();
		this.refreshMaster = RefreshMaster.getInstance(this.objectMaster);
		this.percipienceMaster = PercipienceMaster.getInstance(this.objectMaster);
		
		this.searchByPosition = new ObjectByPositionSearch(1);

		AllWords.init();
	}
	
	/**
	 * The method gets back the only instance of the Simulation.
	 * 
	 * @return singleton object of Simulation
	 */
	public static Simulation getInstance() {
		if (instance == null) {
			instance = new Simulation();
		}
		return instance;
		
	}
	
	
	public void run() {
		while (isRunning()) {
			waitWhilePaused();	// save concept V2a: the gate of the pause
			
			
			if (run) 
				nextTimeStep();
			else
				waitForStartTime();
			
			try {
				sleep(sleepTime);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			
		}
	}	
	
	/**
	 * Loads the saved world or creates a new one, asked by the mark in sw_world (save concept steps 6 and 7e,
	 * 2026-11-30). Loading happens before the threads start, so a world that cannot be loaded starts nothing.
	 *
	 * @return false if the simulation did not start: a needed catalog table is empty, the saved world cannot be
	 *         loaded, or the cache of swstate_composition was read before the table was emptied
	 */
	public boolean startSimulation() {

		java.time.LocalTime startedAt = java.time.LocalTime.now();
		// the ground first (ground concept H1b, Q1): from the config, for a new and a saved world alike
		GroundConfig.Loaded loadedGround = GroundConfig.load();
		this.ground = loadedGround.ground;
		if (loadedGround.failed) System.err.println(loadedGround.line);
		else System.out.println(loadedGround.line);

		WorldStart.Decision world = WorldStart.decide();
		System.out.println(world.reason);
		// the catalogs come from the swcat_ tables (catalogs in the DB, K6, build plan C5, 2026-12-09)
		String catalogRefusal = StartCatalogs.refusalInDatabase(world.creates());
		if (catalogRefusal != null) {
			System.out.println(catalogRefusal);
			return false;
		}
		// the catalogs read while the world runs: loaded once here, before the threads (2026-12-26)
		String runCatalogRefusal = StartCatalogs.loadRunCatalogs();
		if (runCatalogRefusal != null) {
			System.out.println(runCatalogRefusal);
			return false;
		}
		// before the first object comes into being: the things that grow are counted free or bound (E3.4b)
		this.objectMaster.watchFreeThings(FoodGrowth.watchedClasses());
		if (world.creates()) {
			if (!prepareCreation()) return false;
		}
		else if (!loadWorld(world.mark)) return false;

		Scheduler myCalcScheduler;
		myCalcScheduler = Scheduler.getInstance();
		myCalcScheduler.startThreads();

		this.startThread();

		if (world.creates()) {
			// the humans, their start equipment, the apples and their composition (StartCreation, 2026-11-25);
			// then the world is saved (save concept step 5)
			this.startCreation.createObjects();
			this.startCreation = null;
			placeAllOnGround();
		}

		EventInfluenceDescriptionPool.getInstance();
		// load the state-to-action rules (swpool_s2a) here as well, not only when the first human acts
		State2ActionDescriptionPool.getInstance();
		// and the reaction rules (swpool_erd), not only at the first event that asks for a reaction
		EventReactionDescriptionPool.getInstance();
		this.worldReady = true;
		System.out.println(readyLine(startedAt, java.time.LocalTime.now()));
		return true;
	}

	/**
	 * The line when the world is ready (2026-12-16): when, how long creating or loading took, and at which full
	 * minute the run starts (startsNow: at second 0, so a world ready at second 0 starts in that very minute).
	 * Local time, as the console shows it.
	 */
	static String readyLine(java.time.LocalTime startedAt, java.time.LocalTime readyAt) {
		java.time.LocalTime ready = readyAt.withNano(0);
		java.time.LocalTime runAt = ready.getSecond() == 0 ? ready : ready.withSecond(0).plusMinutes(1);
		long seconds = java.time.Duration.between(startedAt, readyAt).getSeconds();
		if (seconds < 0) seconds += 24 * 3600;	// over midnight
		java.time.format.DateTimeFormatter hms = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");
		return "World ready at " + ready.format(hms) + " (start took " + seconds + " s), the run starts at " + runAt.format(hms) + ".";
	}

	/**
	 * Saves the running world (save concept V2b, 2026-11-30): the threads stop at the gate, every object saves
	 * itself into the sw_ tables, the threads go on. The simulation stands for the time of saving (F14). Positions,
	 * attributes, inventories and containers are kept; running actions, knowledge, talks, perceptions and queued
	 * events are not (8b). Not from a thread of the simulation: it would never come to the gate itself.
	 *
	 * @return saved or not, with the line that is also printed
	 */
	public RunningSaving.Outcome saveRunningWorld() {
		RunningSaving.Outcome outcome;
		if (!this.worldReady) outcome = new RunningSaving.Outcome(false,
				"World: NOT saved, the world is not created or loaded yet; the saved world is unchanged.");
		else outcome = RunningSaving.save(this.objectMaster::getAllSimulationObjects,
				objects -> WorldSaving.saveRunningWorld(objects, simTime(), this.ground.fingerprint()), RunningSaving.PAUSE_TIMEOUT_MS);
		if (outcome.saved) System.out.println(outcome.line);
		else System.err.println(outcome.line);
		return outcome;
	}

	/** @return the milliseconds since the first second of the run, 0 before it (F12: only for information) */
	private long simTime() {
		long first = this.firstSecondAt;
		return first == 0 ? 0 : System.currentTimeMillis() - first;
	}

	/**
	 * Loading the saved world (save concept step 7e): read (WorldReading), check (WorldCheck), build and link
	 * (StartLoading). swstate_composition stays as it is: the states read their rows by their objectID. Nothing is
	 * saved after loading. Every problem refuses the start; nothing is repaired.
	 *
	 * @return true if the world is loaded
	 */
	private boolean loadWorld(WorldMark mark) {
		LoadedWorld loaded = WorldReading.readSavedWorld(mark);
		WorldCheck.Result check = WorldCheck.checkSavedWorld(loaded);
		System.out.println(check.report());
		if (!check.isLoadable()) {
			System.out.println("Start refused: the saved world does not fit together. To create a new one, discard it "
					+ "(DCT, button \"Welt verwerfen\").");
			return false;
		}
		StartLoading.Result result = new StartLoading(this.objectMaster, this.searchByPosition).load(loaded);
		System.out.println(result);
		if (!result.succeeded()) {
			System.out.println("Start refused: the saved world could not be loaded. To create a new one, discard it "
					+ "(DCT, button \"Welt verwerfen\").");
			return false;
		}
		placeAllOnGround();
		// the ground it was saved on against the ground of now (ground concept H1d): only a notice, never a refusal
		this.groundNotice = WorldGround.noticeOnLoad(mark.groundFingerprint, this.ground.fingerprint());
		if (this.groundNotice != null) System.err.println(this.groundNotice);
		return true;
	}

	/**
	 * Ground concept H2b (Q5, E7, 2026-12-01): after creating or loading, every object is set on the ground through
	 * the technical event placeOnGround; the PositionCalculator does it, carried objects follow their carrier. The
	 * start positions in the database stay as they are. Without ground nothing is sent (Q6).
	 */
	private void placeAllOnGround() {
		if (!this.ground.hasGround()) return;
		List<SimulationObject> objects = this.objectMaster.getAllSimulationObjects();
		for (SimulationObject object : objects) object.placeOnGround();
		System.out.println("Boden: " + objects.size() + " Objekte werden auf den Boden gesetzt (Getragene folgen ihrem Träger)");
	}

	/**
	 * Before creating: swstate_composition is emptied, so every instance derives its composition anew.
	 *
	 * @return false if the cache of swstate_composition had been read before the table was emptied
	 */
	private boolean prepareCreation() {
		this.startCreation = new StartCreation(this.objectMaster, this.searchByPosition, this.ground.fingerprint());
		// body build concept 9.1 (2026-11-25): the composition is the first state the simulation saves itself.
		// Filled means loading, which is not promising yet. Since 2026-11-26 the start empties the table itself
		// instead of refusing, so every run derives the composition anew.
		int clearedRows = this.startCreation.clearCompositionTable();
		if (clearedRows > 0) System.out.println("swstate_composition emptied at the start (" + clearedRows
				+ " rows of the last run); the composition is derived anew.");
		// still refused if the cache of the states had been read before the table was emptied
		int compositionRows = this.startCreation.rowsInCompositionTable();
		if (compositionRows > 0) {
			System.out.println("Start refused: the cache of swstate_composition still holds " + compositionRows
					+ " rows (read before the table was emptied). Start again.");
			this.startCreation = null;
			return false;
		}
		// appearance build plan B3.6 (F3, 2026-12-14): a new world replaces the appearance of the old one as well;
		// the start writes whole rows (colours and surface), "FillStates" no longer does
		int clearedAppearance = this.startCreation.clearAppearanceTable();
		if (clearedAppearance > 0) System.out.println("swstate_appearance emptied at the start (" + clearedAppearance
				+ " rows of the last world); colours and surfaces are chosen anew.");
		int appearanceRows = this.startCreation.rowsInAppearanceTable();
		if (appearanceRows > 0) {
			System.out.println("Start refused: the cache of swstate_appearance still holds " + appearanceRows
					+ " rows (read before the table was emptied). Start again.");
			this.startCreation = null;
			return false;
		}
		return true;
	}
	
	public void stopSimulation() {
		this.eventMaster.stopThread();
		this.actionMaster.stopThread();
		this.refreshMaster.stopThread();
		this.percipienceMaster.stopThread();
	}

	public EventMaster getEventMaster() {
		return this.eventMaster;
	}

	// the minute of the last telemetry block (2026-12-23: once a minute instead of every second)
	private long telemetryMinute = -1;

	private final FoodGrowth foodGrowth = new FoodGrowth();

	private void nextTimeStep() {
		Time actualTime = ActualTime.asTime();
		System.out.println("Zeit: " + actualTime.toString());
		TickRandomCache.getInstance().nextTick();
		objectCooldown.nextTick();
		printTelemetryOncePerMinute(actualTime.getTotalMilliseconds());
		// food grows once a minute (animal plan E3.3c, 2026-12-23), more often in test runs (DEV_FOOD_GROWTHS_PER_MINUTE)
		foodGrowth.growIfDue(actualTime.getTotalMilliseconds());
		//KnowledgeCalculator.getInstance().printKnowledgeQueueCounts();
		//EventMaster.getInstance().printAndResetTickStatistics();
		if (GlobalSwitches.OUTPUT_MEMORY_TELEMETRY)		printMemoryTelemetry();
		//if (GlobalSwitches.OUTPUT_MEMORY_TELEMETRY)  Calculation.getInstance().printStatistics();
		// at the end, so that the processes changing velocities have run (movement concept G5), but before the actions
		// of the new second: they wait until the steps are done and so see where their object really is (2026-12-28)
		Scheduler.getInstance().sendPositionSteps();
		actionMaster.nextSecond(actualTime);
	}

	/**
	 * The telemetry of the AttributeCalculator once a minute (user 2026-12-23, it was 13 lines a second): at the first
	 * second of a new minute, the counters summed over the minute before; the queue counts and the slice maximum run
	 * from the start on.
	 */
	private void printTelemetryOncePerMinute(long nowMillis) {
		long minute = nowMillis / 60000;
		if (minute == telemetryMinute) return;
		if (telemetryMinute >= 0) {
			long ofDay = Math.floorMod(telemetryMinute, 24 * 60);
			System.out.println(String.format(java.util.Locale.ROOT, "=== Telemetrie %02d:%02d (Zähler der Minute, Queues seit Start) ===",
					ofDay / 60, ofDay % 60));
			AttributeCalculator.getInstance().printInfluencedQueueCounts();
		}
		telemetryMinute = minute;
	}

	private static void printMemoryTelemetry() {
	    Runtime runtime = Runtime.getRuntime();
	    // Berechnet den aktuell belegten Speicher
	    long memoryUsed = runtime.totalMemory() - runtime.freeMemory();
	    
	    System.out.println("--- Telemetrie ---");
	    System.out.println("Genutzter Heap-Speicher: " + (memoryUsed / 1024 / 1024) + " MB");
	}

	/**
	 * The run starts at second 0 of a minute, but only when the world is ready (2026-12-14): created or loaded and
	 * the rule pools read (worldReady, set at the end of startSimulation). The threads of the simulation are started
	 * before the world is created, so a second 0 that came during creating would otherwise let the masters and the
	 * ticks work on a half built world. If the world is not ready at second 0, the run waits for the next full minute;
	 * if it is ready, nothing changes.
	 */
	static boolean startsNow(byte secondOfTheActualMinute, boolean worldReady) {
		return secondOfTheActualMinute == 0 && worldReady;
	}

	private void waitForStartTime() {
		Time time = ActualTime.asTime();
		byte secondOfTheActualMinute = time.getSecond();
		
		if (secondOfTheActualMinute == 0 && !this.worldReady && !this.startPostponedAnnounced) {
			System.out.println("Second 0, but the world is not ready yet (creating or loading, rule pools): the run starts at the next full minute.");
			this.startPostponedAnnounced = true;
		}
		if (startsNow(secondOfTheActualMinute, this.worldReady)) {
			sleepTime = 1000;
			run = true;
			this.firstSecondAt = System.currentTimeMillis();
			this.eventMaster.startThread();
			this.actionMaster.startThread();
			this.refreshMaster.startThread();
			this.percipienceMaster.startThread();
		}
		else if (secondOfTheActualMinute < 50)
			sleepTime = 500;
		else if (secondOfTheActualMinute < 55)
			sleepTime = 100;
		else if (secondOfTheActualMinute < 59)
			sleepTime = 1;
		
		//System.out.println("Sekunde: " + secondOfTheActualMinute);
	}
	
	// for test visualizes there is a public access to the object master
	public ObjectMaster getObjectMaster() {
		return this.objectMaster;
	}
	
	/** @return the ground of the simulation (ground concept H1b), never null; without a map it has no ground */
	public WorldGround getGround() {
		return this.ground;
	}

	/** @return the notice that a saved world was loaded on another ground (ground concept H1d), null if none */
	public String getGroundNotice() {
		return this.groundNotice;
	}

	public ObjectByPositionSearch getObjectSearch() {
		return this.searchByPosition;
	}

	public SimulationObject getFirstByPosition(Position position) {
		this.searchByPosition.findNearestObject(position.getX(tokenCore), position.getY(tokenCore));
		return getNextByPosition();
	}
	
	public SimulationObject getNextByPosition() {
		int objectID;
		objectID = this.searchByPosition.getNextObjectID();
		return this.objectMaster.getSimulationObject(objectID);
	}
	
	public boolean checkAndApplyCooldown(int objectId, int cooldownType, int cooldownInSeconds) {
        if (this.objectCooldown != null) {
            return this.objectCooldown.checkAndApplyCooldown(objectId, cooldownType, cooldownInSeconds);
        }
        return true; // Fail-safe: Im Zweifel durchlassen
    }

    public boolean checkAndApplyPeriod(int objectId, int cooldownType, int periodInSeconds) {
        if (this.objectCooldown != null) {
            return this.objectCooldown.checkAndApplyPeriod(objectId, cooldownType, periodInSeconds);
        }
        return true; // Fail-safe: Im Zweifel durchlassen
    }

    public boolean checkAndApplyCooldown(int objectId, int cooldownType, int cooldownInSeconds, int currentThreshold) {
        if (this.objectCooldown != null) {
            return this.objectCooldown.checkAndApplyCooldown(objectId, cooldownType, cooldownInSeconds, currentThreshold);
        }
        return true; // Fail-safe: Im Zweifel durchlassen
    }
    
 
	/**
	 * Takes an object out of the search by position. Only the ObjectMaster calls this, when it takes the object out of
	 * the simulation (protection concept S1, 2026-11-24: removing belongs to the ObjectMaster).
	 */
	void removeFromPositionSearch(SimulationObject object) {
		this.searchByPosition.remove(object);
	}

	public void changePosition(SimulationObject objectWithNewPosition) {
		this.searchByPosition.changePosition(objectWithNewPosition);
	}
	
	public void propertyChanged(SimulationObject changedObject, ChangedProperty property) {
		switch (property){
			case position: positionChanged(changedObject);
		}
	}
	
	private void positionChanged(SimulationObject changedObject) {
		this.searchByPosition.changePosition(changedObject);
	}
	
	public static void showMessage(String methodName, Object something) {
		Method[] methods = SocialWorld.getSimVisual().getClass().getDeclaredMethods();
		
		for (Method m : methods) {
			String mname = m.getName();
			if (mname.equals(methodName)) {

					try {
						m.setAccessible(true);
					    m.invoke(Simulation.getInstance(), something);
		
					// Handle any exceptions thrown by method to be invoked.
					}
					catch (InvocationTargetException ite) {
					    Throwable cause = ite.getCause();
					    System.out.println( cause.getMessage());
					}
					catch (IllegalAccessException iae) {
						iae.printStackTrace();
					} 
					
					break;
			}
		}

	}
	
}
