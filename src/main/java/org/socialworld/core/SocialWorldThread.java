/*
* Social World
* Copyright (C) 2019  Mathias Sikos
* Written with the assistance of Claude (Anthropic), 2026
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.  
*
* or see http://www.gnu.org/licenses/gpl-2.0.html
*
*/
package org.socialworld.core;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.socialworld.calculation.IObjectReceiver;
import org.socialworld.calculation.ObjectRequester;

public class SocialWorldThread extends Thread implements IObjectReceiver{

	// save concept V2a (2026-11-30): one gate for all threads of the simulation, so the running world can be saved
	// while nothing changes. Every loop asks waitWhilePaused() at the start of each round; pauseAll() waits until
	// every started thread stands there.
	private static final Object gate = new Object();
	private static boolean paused = false;
	private static final Set<SocialWorldThread> started = new HashSet<SocialWorldThread>();	// started, not stopped
	private static int parked = 0;		// threads standing at the gate

	public static final int SLEEPTIME_ACTION_CREATOR = 2;
	public static final int SLEEPTIME_ATTRIBUTE_CALCULATOR = 5;
	public static final int SLEEPTIME_POSITION_CALCULATOR = 5;
	public static final int SLEEPTIME_KNOWLEDGE_CALCULATOR = 10;
	public static final int SLEEPTIME_TALK_CALCULATOR = 10;
	
	/**
	 * says whether the thread is running or not
	 */
	private boolean isRunning;
	private int sleepTime;
	
	

	protected boolean isRunning() {return this.isRunning;}
	
	/**
	 * the method stops the event processing
	 */
	public void stopThread() {
		isRunning = false;
		synchronized (gate) {
			if (started.remove(this)) gate.notifyAll();
		}
	}

	/**
	 * the method starts the event processing
	 */
	public void startThread() {
		isRunning = true;
		this.start();
		synchronized (gate) {
			started.add(this);	// after start: only living threads are counted
		}
	}

	/**
	 * The gate (save concept V2a): while the simulation is paused, the thread waits here; a thread that is stopped
	 * meanwhile goes on (and ends its loop). To be called at the start of every round of the loop in run().
	 */
	protected final void waitWhilePaused() {
		synchronized (gate) {
			if (!paused || !isRunning) return;
			parked++;
			gate.notifyAll();
			try {
				while (paused && isRunning) gate.wait(100);
			}
			catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			finally {
				parked--;
			}
		}
	}

	/**
	 * Pauses every started thread of the simulation at its gate (save concept V2a, F10).
	 *
	 * @param timeoutMillis how long to wait for all of them
	 * @return true if all stand at the gate; false (and all go on) if they do not within the time, or if a thread of
	 *         the simulation itself asks, which could never stand at the gate while it waits
	 */
	static boolean pauseAll(long timeoutMillis) {
		Thread caller = Thread.currentThread();
		synchronized (gate) {
			if (caller instanceof SocialWorldThread && ((SocialWorldThread) caller).isRunning) return false;
			paused = true;
			long end = System.currentTimeMillis() + timeoutMillis;
			try {
				while (parked < countAlive()) {
					long rest = end - System.currentTimeMillis();
					if (rest <= 0) break;
					gate.wait(Math.min(rest, 50));	// a thread that ends does not notify: look again
				}
			}
			catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			if (parked < countAlive()) {
				paused = false;
				gate.notifyAll();
				return false;
			}
			return true;
		}
	}

	/** Lets every thread at the gate go on. */
	static void resumeAll() {
		synchronized (gate) {
			paused = false;
			gate.notifyAll();
		}
	}

	/** @return how many threads of the simulation are started, not stopped and alive (for the message of a pause) */
	static int countStarted() {
		synchronized (gate) {
			return countAlive();
		}
	}

	/** Forgets the threads that ended without being stopped (e.g. by an exception); only under the gate. */
	private static int countAlive() {
		for (Iterator<SocialWorldThread> it = started.iterator(); it.hasNext(); ) {
			if (!it.next().isAlive()) it.remove();
		}
		return started.size();
	}
	
	// TODO what shall happen if the queues in concrete sub class simulations are filled

///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////implementing IObjectReceiver ///////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	protected final ObjectRequester getObjectRequester() {
	    return ObjectRequester.getInstance();
	}

	@Override
	public int receiveObject(int requestID, Object object) {
		getObjectRequester().receive(requestID, object);
		return 0;
	}

}
