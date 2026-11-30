/*
* Social World
* Copyright (C) 2014  Mathias Sikos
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
package org.socialworld.datasource.loadObjects;


import java.lang.reflect.InvocationTargetException;

import org.socialworld.core.IncompleteSimulationObject;
import org.socialworld.objects.NoSimulationObject;

/**
 * Its the basic class for loading simulation objects.
 * for inherited classes of class SimulationObject
 *  there exists an inherited class of LoadSimulationObjects.
 * <p>
 * Since the save concept (step 7c, 2026-11-30) a loader only builds: the object of the saved class with its objectID,
 * an empty state and the hidden write access with the grant all, as the Create... classes do, but without drawing
 * anything. The values come from the tables of the saved world (WorldReading) and are set by StartLoading. Before,
 * every loader read its tables itself, one query per object; that code is in git up to commit 4268d513 (save
 * concept 8a, 7c), e.g. the reading of knowledge in LoadHuman as a pattern for V2.
 *  
 * @author Mathias Sikos (MatWorsoc) 
 */
public abstract class LoadSimulationObjects {
	
	/**
	 * @return the object with its hidden write access; an invalid one if the class does not load or is not of the
	 *         kind of the loader
	 */
	public abstract IncompleteSimulationObject getObject(int objectID, String fullClassName);
	
	protected final Object createObjectForName(String fullClassName) {
		
		Object noObject = NoSimulationObject.getObjectNothing();
		try {
			return Class.forName(fullClassName).getDeclaredConstructor().newInstance();
		}
		catch (ClassNotFoundException cnfe ) {
			System.out.println(cnfe.getMessage());
			return noObject;
		}
		catch (InvocationTargetException ite ) {
			System.out.println(ite.getMessage());
			return noObject;
		}
		catch (NoSuchMethodException nsme ) {
			System.out.println(nsme.getMessage());
			return noObject;
		}
		catch (IllegalAccessException iae ) {
			System.out.println(iae.getMessage());
			return noObject;
		}
		catch (InstantiationException ie) {
			ie.printStackTrace();
			return noObject;
		}
	}
}
