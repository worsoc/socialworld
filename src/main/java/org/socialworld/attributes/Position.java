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
package org.socialworld.attributes;

import java.util.List;

import org.socialworld.core.IAccessToken;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.ICalculatable;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.tools.StringTupel;

/**
 * The class holds information about the position of
 *   - simulation objects (via the object's state: StateSimulationObject)
 *   - events (Event)
 *
 * The position is given by
 *  a) a vector with the coordinates (x,y,z)
 *  b) a number describing the path through a search tree with base 9
 *  c) a string (sequence of letters) describing the path through a search tree with base 25
 *
 *  The search tree values are updated whenever the vector is set/changed.
 *
 *  So the vector is the actual position.
 *
 *  The two search tree variants are used to find objects quickly
 *    via a part of the sequence of digits or letters.
 *     (for more information on the search tree, please see the class ObjectByPositionSearch)
 *  So the search tree values are not set but derived from the vector.
 *
 *  Besides the set method for the vector and
 *    the get methods for the three variants of the position, the class provides the following methods:
 *  -   equals() to check for equality via the vector
 *  -   equals() to check for equality via the search tree path
 *           here the arguments say which base (9 or 25) and which precision (how many steps through the search tree) to use
 *  -   getDistance() to calculate the distance (i.e. the length of the way) to a second position
 *  -   getDirectionFrom() to get a direction vector from a second position to "this" one
 *  -   getDirectionTo() to get a direction vector from "this" position towards a second position
 *  -   getX(), getY() and getZ() to query the single coordinates of the vector
 *
 * @author Mathias Sikos (MatWorsoc)
 */
public class Position extends SimProperty implements ICalculatable {

	public final int LOCATIONBYBASEMAXLENGTH = 9;
	public static final int TRANSLATE = 3280500;
	public static final int LOCATIONBASE9 = 9;
	public static final int LOCATIONBASE25 = 25;
	
	private static AccessTokenPosition tokenPos = AccessTokenPosition.getValid();

	private SVVector vector;  // (x,y,z) millimeters
	
	private int locationByBase9;
	private String locationByBase25;

	
///////////////////////////////////////////////////////////////////////////////////////////
//////////////////	static instance for meta information    ///////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
				new StringTupel(new String[] {"SVVector", PropertyName.position_vector.name(), PropertyName.position_vector.toString()})
				};

	public static List<StringTupel> getPropertiesMetaInfos() {
		List<StringTupel> listOfPropertyMetaInfo = SimProperty.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
		return listOfPropertyMetaInfo;
	}

///////////////////////////////////////////////////////////////////////////////////////////
///////////// object nothing (abstract method from ISimProperty)    ///////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	private static Position objectNothing;
	
	public static Position getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new Position();
			objectNothing.setToObjectNothing();
		}
		return objectNothing;
	}
	
	public boolean checkIsObjectNothing() {
		return (this == objectNothing);
	}

	private Position() {
		this.vector = SVVector.getObjectNothing();
		locationByBase25 = "";
	}

///////////////////////////////////////////////////////////////////////////////////////////
////////////////// creating instance for simulation    ///////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	// TODO Herleitung  property name (position's vector)

	public Position(PropertyName prop, Vector position) {
		super();
		setPropertyName(prop);
		this.vector =  new SVVector(position, prop);
		
		setLocationByBases(position);
	}
	
	public Position(Type propertyType, Position position) {
		// TODO constructor Position switching sim property type
		setPropertyName(position.getPropertyName().toType(propertyType));
		this.vector =  position.getVector();
		
		locationByBase9 = position.getLocationByBase9();
		locationByBase25 = position.getLocationByBase25();
	}

	private Position(Position original, PropertyProtection protectionOriginal, IAccessToken token) {
		super(protectionOriginal, token);
		setPropertyName(original.getPropertyName());
		this.vector =  original.getVector();
		
		locationByBase9 = original.getLocationByBase9();
		locationByBase25 = original.getLocationByBase25();
	}

	public Position getCopy(PropertyName prop, int addToX, int addToY, int addToZ) {
		int x;
		int y;
		int z;
		
		x = vector.getX(tokenPos);
		y = vector.getY(tokenPos);
		z = vector.getZ(tokenPos);
		Vector v = new Vector(x + addToX, y + addToY, z + addToZ);
		Position position = new Position(prop, v);
		return position;
	}
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    ISavedValue  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public SimProperty copyForProperty(IAccessToken token) {
		return new Position(this, getPropertyProtection(), token);
	}

	public  ValueProperty getProperty(IAccessToken token, PropertyName prop, String valueName) {
		switch (prop) {
		case position_vector:
			return this.vector.getAsValue(token, valueName);
		default:
			return ValueProperty.getInvalid();
		}

	}

	
///////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////    Position  ///////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////


	public int getLocationByBase9() { return locationByBase9; }
	public String getLocationByBase25() { return locationByBase25 ; }

	public final Vector getVector(IAccessToken token) {
		SVVector copy = (SVVector) this.vector.copyForProperty(token);
		Vector released = copy.getReleased(token);
		return released;
	}
	
	private SVVector getVector() {
		return (SVVector) this.vector.copyForProperty(getPropertyProtection().getToken());
	}
			
	
	public float getDistance(Position position) {
		Vector direction;
		float distance;

		direction = getDirectionFrom(position);
		distance = direction.length();

		return distance;
	}

	/**
	 * The method calculates the direction between two positions. The result
	 * vector has the direction from parameter position to this position.
	 * 
	 * @param position
	 * @return the direction
	 */
	public Vector getDirectionFrom(Position position) {
		Vector direction = this.vector.getDirectionFrom(position.getVector());
		return direction;
	}

	/**
	 * The method calculates the direction between two positions. The result
	 * vector has the direction from this position to parameter position.
	 * 
	 * @param position
	 * @return the direction
	 */
	public Vector getDirectionTo(Position position) {
		Vector direction = position.getVector().getDirectionFrom(this.vector);
		return direction;
	}


	public int getX(IAccessToken token) { 
		return  this.vector.getX(tokenPos); 
	}
	public int getY(IAccessToken token) { 
		return  this.vector.getY(tokenPos); 
	}
	public int getZ(IAccessToken token) { 
		return  this.vector.getZ(tokenPos); 
	}
	
	public boolean equals(Position b, int locationBase, int accuracyLevel) {
		if (checkIsObjectNothing()) return false;
		if (locationBase == LOCATIONBASE25)  {
			if (b.checkIsObjectNothing()) return false;
			return (locationByBase25.substring(0, accuracyLevel - 1).
					compareTo(b.getLocationByBase25().substring(0, accuracyLevel - 1)) == 0 );
		}
		if (locationBase == LOCATIONBASE9)  {
			if (b.checkIsObjectNothing()) return false;
			return (Integer.toString(locationByBase9).substring(0, accuracyLevel - 1).
					compareTo(Integer.toString(b.getLocationByBase9()).substring(0, accuracyLevel - 1)) == 0 );
		}

		return equals(b);
	}
	
	public boolean equals(Position b) {
		return this.vector.equals(b.getVector());
	}
	
///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////    implementing  ICalculatable /////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

	public   Value getSubtraction(Value op2) {
		if (op2.getObject(Type.simPropName) instanceof Position) {
			return new Value(Type.simPropName, new Direction( PropertyName.direction, getDirectionFrom((Position) op2.getObject(Type.simPropName) )) );
		}
		else {
			return Value.getValueNothing();
		}
	}

	
///////////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////// Position private /////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////
	
	/**
	 * Whether the place lies in the world (2026-12-27): from -TRANSLATE up to, but not including, +TRANSLATE. Outside
	 * there is no address in the map, and a Position there cannot be made.
	 */
	public static boolean isInWorld(float x, float y) {
		float fromWest = x + TRANSLATE;		// calculated as in getLocationByBase
		float fromSouth = y + TRANSLATE;
		return fromWest >= 0 && fromWest < 2 * TRANSLATE && fromSouth >= 0 && fromSouth < 2 * TRANSLATE;
	}

	private void setLocationByBases(Vector position)
	{
		this.locationByBase25 = getLocationByBase(position, LOCATIONBASE25);
		
		String locationByBase9 = getLocationByBase(position, LOCATIONBASE9);
		this.locationByBase9 = Integer.parseInt( locationByBase9 ); 
	}

	private String getLocationByBase(Vector position, int base)
	{ 
		String locationString = "";
		int baseSquareRoot;
		
		int i;
		int sectorX;
		int sectorY;
		int sector;
		
		int max_xy = 2 * TRANSLATE;
		
		float rangeSector;
		
		float x = position.getX() + TRANSLATE;
		float y = position.getY() + TRANSLATE;
		
		rangeSector = max_xy;

		baseSquareRoot = (int) Math.sqrt(base);
		
		for (i = 0; i < LOCATIONBYBASEMAXLENGTH; i++) {
			
			rangeSector = rangeSector / baseSquareRoot;
			
			sectorX = (int) ( x / rangeSector ) + 1;
			x = x % rangeSector;
			
			sectorY = (int) ( y / rangeSector );
			y = y % rangeSector;
			
			sector = sectorY * baseSquareRoot + sectorX;
			
			locationString = locationString + getSectorCode(sector, base) ;
		}
		
		return locationString;
		
	}
	
	private String getSectorCode(int sector, int base ) {
		
		if (base == LOCATIONBASE9) return Integer.toString(sector);
		
		if (base == LOCATIONBASE25) 
			// 64 + 1 --> "A", ... , 64 + 25 --> "Y"
			return String.valueOf(Character.toChars(64 + sector  ));
		else
			return Integer.toString(0);
		
	}
	
	public boolean equals(Object position) {
		if (position instanceof Position) {
			if (locationByBase25.equals(((Position) position).locationByBase25)) {
				return true;
			}
		}
		return false;
	}
	
	public String toString() {
		return this.vector.toString() + " --> " + this.locationByBase25;
		//return this.locationByBase25;
		//return this.vector.toString();
	}
}
