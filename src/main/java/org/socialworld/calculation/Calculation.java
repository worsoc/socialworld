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
package org.socialworld.calculation;


import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.attributes.Time;
import org.socialworld.attributes.properties.IEnumProperty;
import org.socialworld.calculation.geometry.Vector;

/**
 * The class Calculation is the arithmetic of the calculation core.
 * All expressions and functions calculate with values (Value) only through this class.
 *
 * It provides
 *  - creating and copying values (createValue(), copy()); cached values are reused,
 *    and a copy is made only where a value is shared and cannot be changed,
 *  - logical operations (and, or) and comparisons (equal, not equal, greater, less, ...),
 *  - arithmetic (addition, subtraction, multiplication, division, negate) for numbers and vectors,
 *  - vector operations (multiplyComponents, normalize, length),
 *  - the zero value per type and the "nothing" value.
 *
 * Invalid or unsuitable operands give the "nothing" value instead of an exception.
 * The class is a singleton (getInstance()). printStatistics() prints how often copies were saved.
 */
public class Calculation implements IObjectReceiver{

	private static Calculation instance;
	
	static Value nothing;
	
	static Value zeroInteger;
	static Value zeroFloatingPoint;
	static Value zeroVector;
	
	
	private static long countIgnores = 0;
	private static long countCopies = 0;
	private static long countChangeNames = 0;
	private static long countMutableNameChanges = 0;

/*	
	// Ein permanenter, thread-spezifischer Puffer mit einer Startkapazität von 4 Elementen
	private final ThreadLocal<ValueArrayList> sharedValueListBuffer = 
	    ThreadLocal.withInitial(() -> new ValueArrayList());
*/
	

	private static AccessTokenExpression token = AccessTokenExpression.getValid();
	
	public static Calculation getInstance() {
		if (instance == null) {
			instance = new Calculation();
		}
		return instance;
		
	}
	
	private Calculation() {
		
		nothing = Value.getValueNothing();
		
		// TODO implement methods for further types
		zeroInteger = new Value(Type.integer, 0);
		zeroFloatingPoint = new Value(Type.floatingpoint, 0F);
		zeroVector = new Value(Type.vector, new Vector(0F, 0F, 0F));
		
	}
	
	public  Value createValue(Type type, String name, Object value) {
		
		Value result;
		
		if (value == null) {
			result = nothing;
		}
		else {
			// createValue may return a shared cached Value, which must not get a name
			result = createValue(type, value);
			if (result != nothing) {
				result = result.withName(name);
			}
		}
		
		return result;
		
	}

	
	public  Value createValue(Type type, Object value) {
		
		Value created;
		
		switch (type) {
		case bool:
			created = Value.getBoolean((boolean) value);
			break;
		case integer: 
			if (value instanceof Float)			created = Value.getInteger(((Float)value).intValue());//new Value(type, ((Float)value).intValue());
			else if (value instanceof Double)	created = Value.getInteger(((Double)value).intValue());//new Value(type, ((Double)value).intValue());
			else if (value instanceof Integer)	created = Value.getInteger((Integer)value);//new Value(type, (Integer) value);
			else created = new Value(type, value);
			break;
		case longinteger: 
			if (value instanceof Double)		created = new Value(type, ((Double)value).longValue());
			else if (value instanceof Float)	created = new Value(type, ((Float)value).longValue());
			else if (value instanceof Integer)	created = new Value(type, (Integer) value);
			else created = new Value(type, value);
			break;
		case floatingpoint: 
			if (value instanceof Double)		created = new Value(type, ((Double)value).floatValue());
			else if (value instanceof Float)	created = new Value(type, (Float)value);
			else if (value instanceof Integer)	created = new Value(type, ((Integer)value).floatValue());
			else created = new Value(type, value);
			break;
		case actionType:
			if (value instanceof Double)		created = ActionType.getValue(((Double)value).intValue());
			else if (value instanceof Float)	created = ActionType.getValue(((Float)value).intValue());
			else if (value instanceof Integer)	created = ActionType.getValue((Integer) value);
			else if (value instanceof String)	created = ActionType.getValue((String) value);
			else if (value instanceof ActionType) created = ActionType.getValue(((ActionType) value).getIndex());
			else created = new Value(type, value);
			break;
		case actionMode:
			if (value instanceof Double)		created = ActionMode.getValue(((Double)value).intValue());
			else if (value instanceof Float)	created = ActionMode.getValue(((Float)value).intValue());
			else if (value instanceof Integer)	created = ActionMode.getValue((Integer) value);
			else if (value instanceof String)	created = ActionMode.getValue((String) value);
			else if (value instanceof ActionMode) created = ActionMode.getValue(((ActionMode) value).getIndex());
			else created = new Value(type, value);
			break;		
		case time:
			if (value instanceof Double)		created = new Value(type, new Time(false, ((Double)value).longValue()));
			else if (value instanceof Float)	created = new Value(type, new Time(false, ((Float)value).longValue()));
			else if (value instanceof Integer)	created = new Value(type, new Time(false,(Integer) value));
			else if (value instanceof Long)		created = new Value(type, new Time(false,(Long) value));
			else created = new Value(type, value);
			break;
		case vector:
			created = new Value(type, value);
			break;
		case enumProp:
			if (value instanceof IEnumProperty) created = new Value(type, value);
			else created = Value.getValueNothing();
			break;
		default: 
			created = new Value(type, value);
		}
		return created;
	}
	
	public final Value copy(Value original, String newName) {
	    if (original == null) {
	        return null;
	    }

		if (!original.isValid()) {
			return nothing;
		}

	    // Wenn die Hülle bereits beschreibbar ist, handelt es sich um eine Arbeitskopie. 
		// Wenn dann noch kein neuer Name, bzw. alter undn euer Name  sind gleich
		// Wir reichen die Referenz allokationsfrei zurück, es braucht nicht kopiert werden!
	    if (original.isMutableBySet() && (newName == null || newName.length() == 0 || newName.equals(original.getName()))) {
//	    	System.out.println("Calculation.copy: Verzicht auf Kopie");
	    	countIgnores++;
	        return original;
	    }

	    // Wenn das Objekt bereits mutable ist, aber die obige Bedingung fehlschlug,
	    // liegt es zwingend daran, dass ein NEUER, abweichender Name gefordert wird!
	    if (original.isMutableBySet() && newName != null && newName.length() > 0 && !newName.equals(original.getName())) {
	        countMutableNameChanges++;
	    }
	    
	    Value copy;
	    copy = new Value(original);
	    if (newName != null && newName.length() > 0) {
//	    	System.out.println("Calculation.copy: old name = " + original.getName() + " --> new name = " + newName);
	    	copy.changeName(newName);
	    	countChangeNames++;
	    }
	    // Nur im Ausnahmefall (unveränderbare/globale Hülle) wird real kopiert
	    countCopies++;
	    return copy; 
	}
	
	
	
	public static Value getNothing() {
		return nothing;
	}


	public Value or(Value op1, Value op2) {
		if (op1.isValid() & op2.isValid())
			return createValue(Type.bool, op1.isTrue() | op2.isTrue());
		else
			return nothing;
	}

	public Value and(Value op1, Value op2) {
		
		if (op1.isValid() & op2.isValid())
			return createValue(Type.bool, op1.isTrue() & op2.isTrue());
		else
			return nothing;
	}

	public Value compareEqual(Value op1, Value op2) {
		
		if (op1.isValid() & op2.isValid())
		{
			
			if (op1.getType() == Type.bool & op2.getType() == Type.bool) {
				return createValue(Type.bool, op1.getObject(Type.bool).equals(op2.getObject(Type.bool)));
			}
			else {
				Value tmp;
				tmp = subtraction(op1, op2);
				
				if ( tmp.isValid() ) {
					return createValue(Type.bool, equalsZero(tmp));
				}
			}
		}

		return nothing;
	}

	public Value compareNotEqual(Value op1, Value op2) {

		if (op1.isValid() & op2.isValid())
		{
			Value tmp;
			tmp = subtraction(op1, op2);
			
			if ( tmp.isValid() ) {
					return createValue(Type.bool, !equalsZero(tmp));
			}
		}
		return nothing;
	}

	public Value compareGreater(Value op1, Value op2) {

		if (op1.isValid() & op2.isValid())
		{
			Value tmp;
			tmp = subtraction(op1, op2);
			
			if ( tmp.isValid() ) {
					return createValue(Type.bool, greaterToZero(tmp));
			}
		}
		return nothing;
	}

	public Value compareGreaterEqual(Value op1, Value op2) {

		if (op1.isValid() & op2.isValid())
		{
			Value tmp;
			tmp = subtraction(op2, op1);
			
			if ( tmp.isValid() ) {
					return createValue(Type.bool, !greaterToZero(tmp));
			}
		}
		return nothing;
	}

	public Value compareLessEqual(Value op1, Value op2) {
		return compareGreaterEqual(op2, op1);
	}

	public Value compareLess(Value op1, Value op2) {
		return compareGreater(op2, op1);
	}

	private boolean equalsZero(Value op1) {
		// assumption: op1 is valid !
		Type type;
		type = op1.getType();
		
		switch (type) {
		case integer:
			return ( (int) op1.getObject(Type.integer) == 0 /*(int) getZero(Type.integer).getObject(Type.integer)*/ );
		case floatingpoint:
			return ( (float) op1.getObject(Type.floatingpoint) == 0F /*(float) getZero(Type.floatingpoint).getObject(Type.floatingpoint) */ );
		case vector:
			Vector tmp;
			tmp = getObjectRequester().requestVector(token, op1, this);
			return (tmp.getX() == 0F & tmp.getY() == 0F & tmp.getZ() == 0F);
		default:
			return false;
		}

	}
	
	private boolean greaterToZero(Value op1) {
		// assumption: op1 is valid !
		
		Type type;
		type = op1.getType();
		
		switch (type) {
		case integer:
			return ( (int) op1.getObject(Type.integer) > 0 /* (int) getZero(Type.integer).getObject(Type.integer)*/ );
		case floatingpoint:
			return ( (float) op1.getObject(Type.floatingpoint) > 0F/* (float) getZero(Type.floatingpoint).getObject(Type.floatingpoint) */ );
		case vector:
			Vector tmp;
			tmp = getObjectRequester().requestVector(token, op1, this);
			return tmp.length() > 0F /* ((Vector) getZero(Type.vector).getObject()).length() */;
		default:
			return false;
		}
	}
	
	public Value addition(Value op1, Value op2){
	
		
		if (op1.isValid() & op2.isValid())
		{

			switch (op1.getType() ) {
			case integer:
				switch (op2.getType() ) {
				case integer:
					return createValue(Type.integer, (int) op1.getObject(Type.integer) + (int) op2.getObject(Type.integer) );
				case floatingpoint:
					return createValue(Type.floatingpoint, (int) op1.getObject(Type.integer) + (float) op2.getObject(Type.floatingpoint) );
				default:
					return nothing;
				}
			case floatingpoint:
				switch (op2.getType() ) {
				case integer:
					return createValue(Type.floatingpoint, (float) op1.getObject(Type.floatingpoint) + (int) op2.getObject(Type.integer) );
				case floatingpoint:
					return createValue(Type.floatingpoint, (float) op1.getObject(Type.floatingpoint) + (float) op2.getObject(Type.floatingpoint) );
				default:
					return nothing;
				}
			case vector:
				if (op2.getType() == Type.vector) return addVectors(op1, op2);
				return nothing;
			default:
				return nothing;
			}
		}
		return nothing;
	}

	public Value subtraction(Value op1, Value op2) {
		
		Object o1;
		if (op1.isValid() & op2.isValid())
		{
			switch (op1.getType() ) {
				case simPropName:
				case simObjProp:
				case eventProp:
				case actionProp:
					o1 = op1.getObject(Type.simPropName);
					if (o1 instanceof ICalculatable) {
						return ((ICalculatable) o1).getSubtraction(op2);
					}
					break;
				default:
					return addition(op1, negate(op2));
			}
		}
		
		return nothing;
	}

	public Value multiplication(Value op1, Value op2) {
	
		if (op1.isValid() & op2.isValid())
		{
			switch (op1.getType() ) {
			case integer:
				switch (op2.getType() ) {
				case integer:
					return createValue(Type.integer, (int) op1.getObject(Type.integer) * (int) op2.getObject(Type.integer) );
				case floatingpoint:
					return createValue(Type.floatingpoint, (int) op1.getObject(Type.integer) * (float) op2.getObject(Type.floatingpoint) );
				case vector:
					return scaleVector(op2, numberAsFloat(op1));
				default:
					return nothing;
				}
			case floatingpoint:
				switch (op2.getType() ) {
				case integer:
					return createValue(Type.floatingpoint, (float) op1.getObject(Type.floatingpoint) * (int) op2.getObject(Type.integer) );
				case floatingpoint:
					return createValue(Type.floatingpoint, (float) op1.getObject(Type.floatingpoint) * (float) op2.getObject(Type.floatingpoint) );
				case vector:
					return scaleVector(op2, numberAsFloat(op1));
				default:
					return nothing;
				}
			case vector:
				switch (op2.getType() ) {
				case integer:
				case floatingpoint:
					return scaleVector(op1, numberAsFloat(op2));
				default:
					return nothing;
				}
			default:
				return nothing;
			}
		}
		return nothing;
	}

	public Value division(Value op1, Value op2) {

		if (op1.isValid() & op2.isValid())
		{
			switch (op1.getType() ) {
			case integer:
				switch (op2.getType() ) {
				case integer:
					return createValue(Type.floatingpoint, (int) op1.getObject(Type.integer) / (int) op2.getObject(Type.integer) );
				case floatingpoint:
					return createValue(Type.floatingpoint, (int) op1.getObject(Type.integer) / (float) op2.getObject(Type.floatingpoint) );
				default:
					return nothing;
				}
			case floatingpoint:
				switch (op2.getType() ) {
				case integer:
					return createValue(Type.floatingpoint, (float) op1.getObject(Type.floatingpoint) / (int) op2.getObject(Type.integer) );
				case floatingpoint:
					return createValue(Type.floatingpoint, (float) op1.getObject(Type.floatingpoint) / (float) op2.getObject(Type.floatingpoint) );
				default:
					return nothing;
				}
			default:
				return nothing;
			}
		}
		return nothing;
	}
	
	
	public Value negate(Value op1) {
		
		if (op1.isValid())
		{
			switch (op1.getType() ) {
			case integer:
					return createValue(Type.integer, (int) op1.getObject(Type.integer) * (-1) );
			case floatingpoint:
				return createValue(Type.floatingpoint, (float) op1.getObject(Type.floatingpoint) * (-1F) );
			case vector:
				return scaleVector(op1, -1F);
			default:
				return nothing;
			}
		}
		return nothing;
	}

	/**
	 * Multiplies two vectors component by component: (x1*x2, y1*y2, z1*z2).
	 * This is not the cross product (see Vector.crossProduct).
	 *
	 * @return a vector value, or nothing if an operand is no valid vector
	 */
	public Value multiplyComponents(Value op1, Value op2) {
		Vector v1 = validVector(op1);
		Vector v2 = validVector(op2);
		if (v1 == null || v2 == null) return nothing;

		Vector work = new Vector(v1);
		work.mulComponents(v2);
		return vectorValue(work.getX(), work.getY(), work.getZ());
	}

	/**
	 * @return the vector with length 1 and the same direction, (0,0,0) for the zero vector,
	 *         or nothing if the operand is no valid vector
	 */
	public Value normalize(Value op1) {
		Vector v1 = validVector(op1);
		if (v1 == null) return nothing;

		Vector work = new Vector(v1);
		work.normalize();
		return vectorValue(work.getX(), work.getY(), work.getZ());
	}

	/**
	 * @return the length of a vector as floating point value, or nothing if the operand is no valid vector
	 */
	public Value length(Value op1) {
		Vector v1 = validVector(op1);
		if (v1 == null) return nothing;

		return createValue(Type.floatingpoint, v1.length());
	}

	private Value addVectors(Value op1, Value op2) {
		Vector v1 = validVector(op1);
		Vector v2 = validVector(op2);
		if (v1 == null || v2 == null) return nothing;

		Vector work = new Vector(v1);
		work.add(v2);
		return vectorValue(work.getX(), work.getY(), work.getZ());
	}

	private Value scaleVector(Value vector, float scalar) {
		Vector v1 = validVector(vector);
		if (v1 == null) return nothing;

		Vector work = new Vector(v1);
		work.mul(scalar);
		return vectorValue(work.getX(), work.getY(), work.getZ());
	}

	/** @return the vector of a value of type vector, or null if there is none */
	private Vector validVector(Value value) {
		if (value == null || !value.isValid() || value.getType() != Type.vector) return null;

		Vector vector = getObjectRequester().requestVector(token, value, this);
		if (vector == null || vector.checkIsObjectNothing()) return null;
		return vector;
	}

	/** The result is a new unchangeable vector, so no caller can change it in place. */
	private Value vectorValue(float x, float y, float z) {
		return createValue(Type.vector, new Vector(x, y, z));
	}

	private float numberAsFloat(Value number) {
		if (number.getType() == Type.integer) return (int) number.getObject(Type.integer);
		return (float) number.getObject(Type.floatingpoint);
	}
	
	
	
	
	public Value getZero(Type type) {
		switch (type) {
		case integer:
			return zeroInteger;
		case floatingpoint:
			return zeroFloatingPoint;
		case vector:
			return zeroVector;
			
		default:
			return nothing;
		}
	}
	
	public void printStatistics() {
        System.out.printf(
                "[Value-Copy-Stats] Ignored: %,d | Real Copies: %,d | Name-Changes: %,d | MUTABLE-NAME-CHANGES: %,d%n",
                countIgnores, countCopies, countChangeNames, countMutableNameChanges
            );
	}
	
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
