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
package org.socialworld.actions.move;

import java.util.LinkedList;
import java.util.ListIterator;

import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.Position;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.knowledge.KnownPathsPool;
import org.socialworld.objects.Animal;
/**
 * The class PathFinder is used to find the path to take,
 *  i.e. to answer the question which way an animal takes to reach its target.
 *
 * Each PathFinder object has a reference to its animal.
 * Each PathFinder object has a reference to the animal's knowledge base,
 *  namely the set of all known ways.
 *
 * When finding a path, the animal's current position is taken as the start point.
 *  The target position is given.
 *
 * The new path is derived from the paths already known,
 *  taking into account the ratings of the known paths.
 * A new path is created
 *  - by joining two known paths
 *  - or by joining a known path
 *      with a newly created path for which only the start and target positions are given.
 *
 * @author Mathias Sikos
 *
 */
public class PathFinder {
	private Animal actor;
	private KnownPathsPool knownPathsPool;

	private static AccessTokenActionMove token = AccessTokenActionMove.getValid();
	
	public PathFinder(Animal actor, KnownPathsPool knownPathsPool) {
		this.actor = actor;
		this.knownPathsPool = knownPathsPool;
	}
	
	public Path findPath(Position end) {
		// TODO more complex and better pathfinding
		
		
		Path result = Path.getObjectNothing();
		Path pathStart = Path.getObjectNothing();
		Path pathEnd = Path.getObjectNothing();
		
		Position actorsPosition = actor.getPosition(token);
		
		result = findPathWithStartAndEnd(actorsPosition, end);
		
		if (result.isObjectNothing()) {
			pathStart = findPathWithStartAndNearestEnd(actorsPosition, end);
			pathEnd = findPathWithNearestStartAndEnd(actorsPosition, end);
			
			if (pathStart.isObjectNothing()) 
				if (!pathEnd.isObjectNothing()) {
					result = createPath(actorsPosition, pathEnd.getStartPoint());
					result.concat(pathEnd);
				}
				else 
					result = createPath(actorsPosition, end);
			else
				if (pathEnd.isObjectNothing()) {
					result = new Path(PropertyName.pathFromPathFinder_result, pathStart);
					result.concat(createPath(result.getEndPoint(), end));
				}
				else {
					Vector partStart = actorsPosition.getDirectionTo(pathStart.getEndPoint());
//					Vector partEnd = pathEnd.getStartPoint().getDirectionTo(end);
//					Vector partUnknown = pathStart.getEndPoint().getDirectionTo(pathEnd.getStartPoint());
					Vector beelineToStartOfPathEnd = actorsPosition.getDirectionTo(pathEnd.getStartPoint());
//					Vector beeline = actor.getPosition().getDirectionTo(end);
					
					if (partStart.length() > beelineToStartOfPathEnd.length()) {
						if (pathStart.costs() < pathEnd.costs() ) {
							result = new Path(PropertyName.pathFromPathFinder_result, pathStart);
							result.concat(createPath(result.getEndPoint(), end));
						}
						else {
							result = createPath(actorsPosition, pathEnd.getStartPoint());
							result.concat(pathEnd);
						}
					}
					else {
						result = new Path(PropertyName.pathFromPathFinder_result,pathStart);
						result.concat(createPath(pathStart.getEndPoint(), pathEnd.getStartPoint()));
						result.concat(pathEnd);
					}
				}
					
		}


		return result;
	}
	
	private Path findPathWithStartAndEnd(Position start, Position end) {
		
		LinkedList<Path> paths = knownPathsPool.findPaths(start, end);
		
		return choosePathFromList(paths);
	}
	
	private Path findPathWithStartAndNearestEnd(Position start, Position end) {
		Path path = Path.getObjectNothing();
		Path bestPath = Path.getObjectNothing();
		float distance;
		float smallestDistance;
		
		smallestDistance = start.getDistance(end);
		
		LinkedList<Path> paths = knownPathsPool.findPathsForStart(start);
		
		ListIterator<Path> iterator = paths.listIterator();
		while (iterator.hasNext()) {
			path = iterator.next();
			distance = path.getEndPoint().getDistance(end);
			if (distance < smallestDistance) {
				bestPath = path;
				smallestDistance = distance;
			}
		}
		
		return bestPath;
	}

	private Path findPathWithNearestStartAndEnd(Position start, Position end) {
		Path path = Path.getObjectNothing();
		Path bestPath = Path.getObjectNothing();
		float distance;
		float smallestDistance;
		
		smallestDistance = start.getDistance(end);
		
		LinkedList<Path> paths = knownPathsPool.findPathsForEnd(end);
		
		ListIterator<Path> iterator = paths.listIterator();
		while (iterator.hasNext()) {
			path = iterator.next();
			distance = path.getStartPoint().getDistance(start);
			if (distance < smallestDistance) {
				bestPath = path;
				smallestDistance = distance;
			}
		}
		
		return bestPath;
	}

	private Path choosePathFromList(LinkedList<Path> paths) {
		// the caller asks isObjectNothing (finding N1, 2026-12-27: null threw at the first walk to an end)
		if (paths.size() == 0) 
			return Path.getObjectNothing();
		if (paths.size() == 1) 
			return paths.get(0);
		// TODO implement how to decide which path is choosen
		return paths.get(0);
	}
	
	private Path createPath(Position start, Position end) {
		Path path = new Path(PropertyName.pathFromPathFinder, start, end);
		return path;
	}
	
	private void concat(Path a, Path b) {
		
		if (a.getEndPoint().equals(b.getStartPoint(), Position.LOCATIONBASE25, Path.LOCATION_BASE25_ACCURACY)) 
			a.concat(b);
		else
			a.add(b);
	}
}
