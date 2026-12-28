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
package org.socialworld.knowledge;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

import org.socialworld.actions.move.Path;
import org.socialworld.attributes.Position;

/**
 * @author Mathias Sikos
 *
 */
public class KnownPaths  {
	
	private static KnownPaths objectNothing;
	
	public static KnownPaths getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new KnownPaths();
			objectNothing.isNothing = true;
		}
		return objectNothing;
	}

	private boolean isNothing = false;
	LinkedList<Path> knownPaths;
	
	ArrayList<Integer> countUses;
	
	long LastUsingTimeInMilliSeconds;
	
	public KnownPaths() {
		knownPaths = new LinkedList<Path>();
		countUses = new ArrayList<Integer>(10);
	}
	
	public KnownPaths(LinkedList<Path> paths) {
		knownPaths = paths;
		countUses = new ArrayList<Integer>(paths.size());
	}

	public void addPath(Path path) {
		if (isNothing) return;
		if (path.isObjectNothing() ) return;
		
		int index;
		knownPaths.add(path);
		index = knownPaths.size() - 1;
		// one count per path (routines concept, finding 4, 2026-12-27: ensureCapacity made no elements, set threw);
		// paths given to the constructor have none yet
		while (countUses.size() < index) countUses.add(0);
		countUses.add(1);
	}
	
	public LinkedList<Path> getPaths() {
		return knownPaths;
	}
	
	public LinkedList<Path> getPathsWithEnd(Position end) {
		
		if (isNothing) return knownPaths;
		
		LinkedList<Path> result;
		result = new LinkedList<Path>();
		if (end.isObjectNothing()) return result;
		
		Path path;
		ListIterator<Path> iterator = knownPaths.listIterator();
		
		while (iterator.hasNext()) {
			path = iterator.next();
			if (path.getEndPoint().equals(end, Position.LOCATIONBASE25, Path.LOCATION_BASE25_ACCURACY))
				result.add(path);
		}
		return result;
	}

	public LinkedList<Path> getPathsWithStart(Position start) {
		
		if (isNothing) return knownPaths;
		
		LinkedList<Path> result;
		result = new LinkedList<Path>();
		if (start.isObjectNothing()) return result;
		
		Path path;
		ListIterator<Path> iterator = knownPaths.listIterator();
		
		while (iterator.hasNext()) {
			path = iterator.next();
			if (path.getStartPoint().equals(start, Position.LOCATIONBASE25, Path.LOCATION_BASE25_ACCURACY))
				result.add(path);
		}
		return result;
	}

	public void incrementWalkCounter(Path path) {
		
		if (isNothing) return;
		if (path.isObjectNothing()) return;

		int index;
		int count;
		index = getIndex(path);
		if (index >= 0 & index < countUses.size()) {
			count = countUses.get(index);
			count++;
			countUses.set(index, count);
		}
	}


	private int getIndex(Path path) {
		
		if (path.isObjectNothing()) return -1;
		
		int index;
		ListIterator<Path> iterator = knownPaths.listIterator();
		
		while (iterator.hasNext()) {
			index = iterator.nextIndex();
			if (iterator.next().equals(path)) return index;
		}
		
		return -2;
	}
}
