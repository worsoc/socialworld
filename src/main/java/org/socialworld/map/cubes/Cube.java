/*
 * Social World
 * Copyright (C) 2021  Philipp Haack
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
package org.socialworld.map.cubes;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

class Vector3 {
    double x, y, z = 0;

    Vector3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    Vector3(Vector3 other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
    }

    public static Vector3 crossProduct(Vector3 vect_A, Vector3 vect_B) {
        Vector3 cross_P = new Vector3(0, 0, 0);
        cross_P.x = vect_A.y * vect_B.z - vect_A.z * vect_B.y;
        cross_P.y = vect_A.z * vect_B.x - vect_A.x * vect_B.z;
        cross_P.z = vect_A.x * vect_B.y - vect_A.y * vect_B.x;
        return cross_P;
    }

    protected void addToZ(double valueToAdd) {
    	this.z = this.z + valueToAdd;
    }
    
 }

/**
 * The abstract class Cube describes the ground of a map tile as a tree of cubes.
 *
 * A cube is divided into 3 x 3 x 3 inner cubes, these again, down to a given detail depth.
 * The surface of the tile (TileSurface) is given by planes through the corners of the tile.
 * Splitting (splitCube()) keeps only the inner cubes that lie below or on the surface,
 * so that the cubes fill the ground; cubes that are completely below are marked as fully filled.
 *
 * The tile number describes the shape of the tile: bits 0-3 tell which corners (SO, SW, NO, NW)
 * are one level higher; numbers 15-19 stand for flat tiles one level higher and for slopes over two levels.
 * Tiles come in three sizes (CUBE_SIZE_TILE_SMALL, _MEDIUM, _LARGE).
 *
 * Each inner cube has an address of letters (one letter per level of the tree);
 * getEndAddresses() lists the addresses of the cubes of a tile.
 * Subclasses (CubeStandard) define the planes for each tile number.
 */
public abstract class Cube {
	
	/*
	 * A sub cube only holds its part of the tree. The planes belong to the outermost
	 * cube, which hands the surface down when splitting.
	 */
	private static final class InnerCube extends Cube {
		
		InnerCube(byte size, byte heightOffset) {
			this.size = size;
			this.heightOffset = heightOffset;
		}
		
		@Override
		protected void initPlanes() {
		}
		
		@Override
		protected List<Vector3[]> getPlanesForTile(int bitsNumber) {
			throw new UnsupportedOperationException("A sub cube has no planes of its own.");
		}
	}
	
	public final static byte CUBE_SIZE_TILE_SMALL = 1;
	public final static byte CUBE_SIZE_TILE_MEDIUM = 9;
	public final static byte CUBE_SIZE_TILE_LARGE = 81;

	
	protected static final Vector3[] coordinatesForBit_small = {
			new Vector3(CUBE_SIZE_TILE_SMALL, 0, 0),
			new Vector3(0, 0, 0),
			new Vector3(CUBE_SIZE_TILE_SMALL, CUBE_SIZE_TILE_SMALL, 0),
			new Vector3(0, CUBE_SIZE_TILE_SMALL, 0),
	};
			
	protected static final Vector3[] coordinatesForBit_medium = {
			new Vector3(CUBE_SIZE_TILE_MEDIUM, 0, 0),
			new Vector3(0, 0, 0),
			new Vector3(CUBE_SIZE_TILE_MEDIUM, CUBE_SIZE_TILE_MEDIUM, 0),
			new Vector3(0, CUBE_SIZE_TILE_MEDIUM, 0),
	};

	protected static final Vector3[] coordinatesForBit_large = {
			new Vector3(CUBE_SIZE_TILE_LARGE, 0, 0),
			new Vector3(0, 0, 0),
			new Vector3(CUBE_SIZE_TILE_LARGE, CUBE_SIZE_TILE_LARGE, 0),
			new Vector3(0, CUBE_SIZE_TILE_LARGE, 0),
	};


	
	protected final static byte setFullyFilledMinDepth_small = 1;
	protected final static byte setFullyFilledMinDepth_medium = 2;
	protected final static byte setFullyFilledMinDepth_large = 2;
	
	protected byte size;
	protected byte heightOffset;
	
	private static byte DIMENSION = 3;
    // the distance below which a point lies on a plane; CubeCatalogTile has a tolerance of its own (2026-12-26)
    private static final double EPSILON = 0.000001;
    private byte depth = 0;
    private Cube innerCubes[][][];
    private boolean hasChildren = false;
    private byte countValidChildren = 0;
    private boolean isFullyFilled = false;
    private boolean isValid = true;
    private String address = "";

    protected abstract void initPlanes();
    
    protected abstract List<Vector3[]> getPlanesForTile(int bitsNumber);

    protected Vector3 coordinatesOfBitsIndex(byte index) {
        // only the first and second values (the x value and the y value) are important 
       
    	switch(this.size) {
    	case CUBE_SIZE_TILE_SMALL:
    		return coordinatesForBit_small[index];
    	case CUBE_SIZE_TILE_MEDIUM:
    		return coordinatesForBit_medium[index];
    	case CUBE_SIZE_TILE_LARGE:
    		return coordinatesForBit_large[index];
    	}
    	
    	return coordinatesForBit_small[1];
        
    }
  
    private void fillInnerCubes() {
        this.innerCubes = new Cube[DIMENSION][DIMENSION][DIMENSION];
        this.hasChildren = true;
        this.isValid = true;  
         for (byte x = 0; x < 3; x++) {
            for (byte y = 0; y < 3; y++) {
                for (byte z = 0; z < 3; z++) {
                    this.innerCubes[x][y][z] = new InnerCube(size, heightOffset);
                    this.innerCubes[x][y][z].depth = (byte) (this.depth + 1);
                    this.innerCubes[x][y][z].address = this.address + getLetter(x, y, z);
                }
            }
        }
    }

    protected static double getDelta(Vector3 pointA, Vector3 pointB, Vector3 pointC, Vector3 pointInCubeToCheck) {

        /*
         * Get two different vectors which are in the plane, such as B−A=(3,0,−3) and
         * C−A=(3,3,3) . Compute the cross product of the two obtained vectors:
         * (B−A)×(C−A)=(9,−18,9) . This is the normal vector of the plane, so we can
         * divide it by 9 and get (1,−2,1) . The equation of the plane is thus
         * x−2y+z=k . To get k, substitute any point and solve; we get k=−6. The final
         * equation of the plane is x−2y+z−6=0.
         */

        /* calculate VectorAB & AC */
        Vector3 vecAB = new Vector3(pointB.x - pointA.x, pointB.y - pointA.y, pointB.z - pointA.z);
        Vector3 vecAC = new Vector3(pointC.x - pointA.x, pointC.y - pointA.y, pointC.z - pointA.z);
        /* take cross product of VectorAB & VectorAC */
        Vector3 cross_P = Vector3.crossProduct(vecAB, vecAC);
        /* deconstruct x,y,z -> for x+y+z=k */
        double x = cross_P.x;
        double y = cross_P.y;
        double z = cross_P.z;
        
        if (z < 0) {
        	x = x * -1;
        	y = y * -1;
        	z = z * -1;
        }
        
        /* solve for k (use any point) */
        double k = (pointA.x * x) + (pointA.y * y) + (pointA.z * z);

        double delta;
        
        /* solve with x,y,z of PointToCheck */
        delta = (pointInCubeToCheck.x * x) + (pointInCubeToCheck.y * y) + (pointInCubeToCheck.z * z) - k;
        if (Math.abs(delta) < EPSILON)
            return 0;

        return delta;
    }

    private String getLetter(byte xIndex, byte yIndex, byte zIndex) {
        if (zIndex == 0) {
            if (yIndex == 0) {
                switch (xIndex) {
                    case 0:
                        return "A";
                    case 1:
                        return "B";
                    case 2:
                        return "C";
                }
            } else if (yIndex == 1) {
                switch (xIndex) {
                    case 0:
                        return "D";
                    case 1:
                        return "E";
                    case 2:
                        return "F";
                }
            } else if (yIndex == 2) {
                switch (xIndex) {
                    case 0:
                        return "G";
                    case 1:
                        return "H";
                    case 2:
                        return "I";
                }
            }
        } else if (zIndex == 1) {
            if (yIndex == 0) {
                switch (xIndex) {
                    case 0:
                        return "J";
                    case 1:
                        return "K";
                    case 2:
                        return "L";
                }
            } else if (yIndex == 1) {
                switch (xIndex) {
                    case 0:
                        return "M";
                    case 1:
                        return "#";
                    case 2:
                        return "N";
                }
            } else if (yIndex == 2) {
                switch (xIndex) {
                    case 0:
                        return "O";
                    case 1:
                        return "P";
                    case 2:
                        return "Q";
                }
            }
        } else if (zIndex == 2) {
            if (yIndex == 0) {
                switch (xIndex) {
                    case 0:
                        return "R";
                    case 1:
                        return "S";
                    case 2:
                        return "T";
                }
            } else if (yIndex == 1) {
                switch (xIndex) {
                    case 0:
                        return "U";
                    case 1:
                        return "V";
                    case 2:
                        return "W";
                }
            } else if (yIndex == 2) {
                switch (xIndex) {
                    case 0:
                        return "X";
                    case 1:
                        return "Y";
                    case 2:
                        return "Z";
                }
            }
        }
        return ".";
    }

    protected  Vector3[] getCornerOffsets(byte depth) {
        Vector3[] corners = new Vector3[8];
        double stepSize = getMinimalStepForDepth(depth); 
        byte[] minAndMax = {0, 1};
        byte x;
        byte y;
        byte z;
        int i = 0;
        for (byte a = 0; a <= 1; a++) {
            for (byte b = 0; b <= 1; b++) {
                for (byte c = 0; c <= 1; c++) {
                	x = minAndMax[a];
                	y = minAndMax[b];
                	z = minAndMax[c];
                     corners[i] = new Vector3(x * stepSize, y * stepSize, z * stepSize  );
                    i++;
                }
            }
        }

        return corners;
    }
   
    private boolean isBeingSplit(TileSurface surface, double absoluteX,
            double absoluteY, double absoluteZ, byte depth) {

    	if (depth == 0)
            return true;

    	return surface.isSplitting(absoluteX, absoluteY, absoluteZ, getMinimalStepForDepth(depth));
    }

    private boolean isBeingSplit(Vector3 pointA, Vector3 pointB, Vector3 pointC, double absoluteX,
            double absoluteY, double absoluteZ, byte depth) {
        
	
    	
    	if (depth == 0)
            return true;

        Vector3 cornerOffsets[] = getCornerOffsets(depth);
        byte originDeltaSignum = (byte) Math
                .signum(getDelta(pointA, pointB, pointC, new Vector3(absoluteX, absoluteY, absoluteZ)));

        for (int i = 1; i < cornerOffsets.length; i++) {
            if (Math.signum(getDelta(pointA, pointB, pointC, new Vector3(absoluteX + cornerOffsets[i].x,
                    absoluteY + cornerOffsets[i].y, absoluteZ + cornerOffsets[i].z))) != originDeltaSignum) {
                return true;
            }
        }

        return false;
    }

   
    protected double getMinimalStepForDepth(byte depth) {
        return (this.size / (Math.pow(3, depth)));
    }

    
    protected byte findIndexBits(boolean valueToFind, boolean bits[]) {
        for (byte i = 0; i < bits.length; i++)
            if (bits[i] == valueToFind)
                return i;

        return -1;
    }

    protected byte[] findAllIndicesBits(boolean valueToFind, boolean bits[]) {
        byte result[] = { 0, 0, 0, 0 };
        byte pointer = 0;
        for (byte i = 0; i < bits.length; i++)
            if (bits[i] == valueToFind) {
                result[pointer] = i;
                pointer++;
            }

        return result;
    }


    public void printCases(Vector3[] points, double x, double y, double z) {
        System.out.println("Delta of Point(" + x + ", " + y + ", " + z + ") is: "
                + getDelta(points[0], points[1], points[2], new Vector3(x, y, z)) + " and the cube is"
                + (isBeingSplit(points[0], points[1], points[2], x, y, z, (byte) 2) ? "" : " NOT ")
                + "being split! (at depth 2)");

    }

    public String toString() {
        if (this.isFullyFilled)
            return this.address;
        else
            return "-";
    }

    protected byte countBits(boolean bits[]) {
        byte count = 0;
        for (boolean bit : bits) {
            if (bit)
                count++;
        }
        return count;
    }

    /* The highest corner of a tile is one level above its height, and it has to fit into the cube (2026-12-26). */
    protected static void checkSizeAndHeight(byte size, byte heightOffset) {
    	if (size != CUBE_SIZE_TILE_SMALL && size != CUBE_SIZE_TILE_MEDIUM && size != CUBE_SIZE_TILE_LARGE) {
    		throw new IllegalArgumentException("There are no tiles of the size " + size + ".");
    	}
    	if (heightOffset < 0 || heightOffset >= size) {
    		throw new IllegalArgumentException("A tile of the size " + size + " cannot have the height " + heightOffset + ".");
    	}
    }

    /*
     * The ground reaches up to the lowest corner of the tile. That is the height
     * offset, unless a tile reaches below it.
     */
    protected byte getGroundHeightForTile(int tileNumber) {
    	return this.heightOffset;
    }

    public void createTile(int tileNumber, byte detailDepth, boolean keepPositiveDelta) {
    	reset();
    	fillTheGround(getGroundHeightForTile(tileNumber));
    	splitCube(tileNumber, detailDepth, keepPositiveDelta);
    }

    /* Forgets the cubes of the tile created before, the small tiles have no ground that would replace them (2026-12-26). */
    private void reset() {
    	this.innerCubes = null;
    	this.hasChildren = false;
    	this.countValidChildren = 0;
    	this.isFullyFilled = false;
    	this.isValid = true;
    }

    // protected, because alone it does not forget the tile created before, createTile does (2026-12-26)
    protected void splitCube(int tileNumber, byte detailDepth, boolean keepPositiveDelta) {
        TileSurface surface = new TileSurface(getPlanesForTile(tileNumber));
        this.recursiveSplitting(surface, detailDepth, (double) 0, (double) 0, (double) 0, keepPositiveDelta);
    }

    private void recursiveSplitting(TileSurface surface, byte detailDepth, double absX, double absY, double absZ,
            boolean keepPositiveDelta) {

    	// Matze: the sub cube has already been visited and marked as fully filled
    	if (this.isFullyFilled ) return;

         if (isBeingSplit(surface, absX, absY, absZ, this.depth)) {
            // the ground can already be divided finer than the chosen depth, then its parts decide (2026-12-26)
            if (this.depth < detailDepth || this.hasChildren) {
                double minStep = getMinimalStepForDepth((byte)(this.depth + 1));
                if (!this.hasChildren) { 
                    this.fillInnerCubes();
                }
                else {
                	this.isValid = true;
                }
                for (byte x = 0; x < 3; x++) {
                    for (byte y = 0; y < 3; y++) {
                        for (byte z = 0; z < 3; z++) {
                            this.innerCubes[x][y][z].recursiveSplitting(surface, detailDepth, absX + (minStep * x),
                                    absY + (minStep * y), absZ + (minStep * z), keepPositiveDelta);
                        }
                    }
                }
            }
            else {
                // the surface runs through this cube, so it is filled, even if the ground has marked it as empty
                this.isValid = true;
            }

        } else if (countValidChildren == 0){
            // the center, because a corner of a cube can be on the surface
            double halfEdge = getMinimalStepForDepth(this.depth) / 2;
            int side = surface.sideOf(absX + halfEdge, absY + halfEdge, absZ + halfEdge);
            if ((side > 0 && !keepPositiveDelta) || (side < 0 && keepPositiveDelta)) {
	            this.hasChildren = false;
	            this.isFullyFilled = false;
	            this.isValid = false;
            }
            else {
	            // the ground may have marked this cube or parts of it as empty
	            this.hasChildren = false;
	            this.isValid = true;
            }

        }
        if (this.hasChildren) {

        	byte countValid = 0;
        	
            boolean temp = true;
            for (byte iterX = 0; iterX < 3; iterX++) {
                for (byte iterY = 0; iterY < 3; iterY++) {
                    for (byte iterZ = 0; iterZ < 3; iterZ++) {
                     	
                        if (!this.innerCubes[iterX][iterY][iterZ].isFullyFilled) {
                            temp = false;
                        }
                        
                        if (this.innerCubes[iterX][iterY][iterZ].isValid) {
                        	countValid++;
                        }

                    }
                }
            }
            this.countValidChildren = countValid;
            this.isFullyFilled = temp;
            
            
         }

    }

    private void setFullyFilled(byte depth, byte threasholdChildren) {
        
    	if (this.depth < depth) {
	    	if (this.innerCubes == null) return;
	    	for (byte iterX = 0; iterX < 3; iterX++) {
	            for (byte iterY = 0; iterY < 3; iterY++) {
	                for (byte iterZ = 0; iterZ < 3; iterZ++) {
	                	if (this.innerCubes[iterX][iterY][iterZ] != null) {
	                		this.innerCubes[iterX][iterY][iterZ].setFullyFilled( depth, threasholdChildren);
	                	}
	                }
	            }
	        }
    	}
    	else {
    		if (this.countValidChildren >= threasholdChildren) {
    			this.isFullyFilled = true;
    			this.isValid = true;
    			this.hasChildren = true;
    			
     		}
    	}

    }
    
    public ArrayList<String> getEndAddresses() {
        ArrayList<String> addresses = new ArrayList<String>();

        recursiveAddressStep(addresses);

        return addresses;
    }

    private ArrayList<String> recursiveAddressStep(ArrayList<String> addresses) {
 
        if (this.isFullyFilled) {
            addresses.add(this.address);
            return addresses;
        }

    	for (byte iterX = 0; iterX < 3; iterX++) {
            for (byte iterY = 0; iterY < 3; iterY++) {
                for (byte iterZ = 0; iterZ < 3; iterZ++) {
                    if (this.hasChildren) {
                        if (!this.innerCubes[iterX][iterY][iterZ].hasChildren
                                && this.innerCubes[iterX][iterY][iterZ].isValid) {
                            addresses.add(this.innerCubes[iterX][iterY][iterZ].address);
                        } else if (this.innerCubes[iterX][iterY][iterZ].hasChildren && this.isValid) {
                        	this.innerCubes[iterX][iterY][iterZ].recursiveAddressStep( addresses);
                        }
                    }
                }
            }
        }
        return addresses;
    }
    
    private void fillTheGround(byte heightGround) {
    	byte max;
    	if (this.size == CUBE_SIZE_TILE_LARGE) {
    		max = 27;
    	}
    	else if (this.size == CUBE_SIZE_TILE_MEDIUM) {
    		max = 3;
    	}
    	else
    		return;
    	
    	fillTheGround( heightGround, max);
    }
    
    private void fillTheGround(byte heightGround, byte divideBy) {
    	
    	if (heightGround == 0 || divideBy == 0) {
    		this.hasChildren = false;
    		this.isValid = false;
    		return;
    	}
    	
    	byte rest = heightGround;
    	byte levelsToFill = (byte) (rest / divideBy);
    	rest = (byte) (rest % divideBy);
    	
 
	       this.hasChildren = true;
           this.innerCubes = new Cube[DIMENSION][DIMENSION][DIMENSION];
           for (byte x = 0; x < 3; x++) {
                for (byte y = 0; y < 3; y++) {
                    for (byte z = 0; z < 3; z++) {
                        this.innerCubes[x][y][z] = new InnerCube(size, this.heightOffset);
                        this.innerCubes[x][y][z].depth = (byte) (this.depth + 1);
                        this.innerCubes[x][y][z].address = this.address + getLetter(x, y, z);
                        this.innerCubes[x][y][z].isFullyFilled = true;
                        this.innerCubes[x][y][z].hasChildren = false;
                    }
                }
           }
           if (levelsToFill == 2) {
	              for (byte x = 0; x < 3; x++) {
	                  for (byte y = 0; y < 3; y++) {
                          this.innerCubes[x][y][2].isFullyFilled = false;
                          this.innerCubes[x][y][2].hasChildren = true;
                          this.innerCubes[x][y][2].fillTheGround(rest, (byte) (divideBy / 3));
	                  }
	              }
    		}
    		else if (levelsToFill == 1) {    
 	              for (byte x = 0; x < 3; x++) {
	                  for (byte y = 0; y < 3; y++) {
                          this.innerCubes[x][y][2].isFullyFilled = false;
                          this.innerCubes[x][y][2].hasChildren = false;
                          this.innerCubes[x][y][2].isValid = false;
                          this.innerCubes[x][y][1].isFullyFilled = false;
                          this.innerCubes[x][y][1].hasChildren = true;
                          this.innerCubes[x][y][1].fillTheGround(rest, (byte) (divideBy / 3));
	                  }
	              }
    		}
    		else if (levelsToFill == 0) {    
 	              for (byte x = 0; x < 3; x++) {
	                  for (byte y = 0; y < 3; y++) {
	                      for (byte z = 1; z < 3; z++) {
	                          this.innerCubes[x][y][z].isFullyFilled = false;
	                          this.innerCubes[x][y][z].hasChildren = false;
	                          this.innerCubes[x][y][z].isValid = false;
	                      }
                          this.innerCubes[x][y][0].isFullyFilled = false;
                          this.innerCubes[x][y][0].hasChildren = true;
                          this.innerCubes[x][y][0].fillTheGround(rest, (byte) (divideBy / 3));
	                  }
	              }
    		}
    }

    
  
    public static void main(String args[]) {
    	byte detailDepth = 3;
    	byte heightOffset = 0;
        Cube cube = new CubeStandard(CUBE_SIZE_TILE_SMALL, heightOffset);
       // Cube cube = new CubeAdapter(CUBE_SIZE_TILE_SMALL, heightOffset);

        byte setFullyFilledMinDepth = 1;
        switch (cube.size) {
		case CUBE_SIZE_TILE_SMALL:
			setFullyFilledMinDepth = setFullyFilledMinDepth_small; break;
		case CUBE_SIZE_TILE_MEDIUM:
			setFullyFilledMinDepth = setFullyFilledMinDepth_medium; break;
		case CUBE_SIZE_TILE_LARGE:
			setFullyFilledMinDepth = setFullyFilledMinDepth_large; break;
		}

        cube.createTile( 14, detailDepth, false);

 /*     
        cube.setFullyFilled( (byte) (detailDepth - 1), (byte) 14); 
        cube.setFullyFilled( (byte) (detailDepth - 2), (byte) 26); 
        if (cube.size < CUBE_SIZE_TILE_LARGE) {
 	        for (byte depth = (byte) (detailDepth - 3); depth >= setFullyFilledMinDepth; depth--) {
	           cube.setFullyFilled( depth, (byte) 27);
	        }
        }
*/
        ArrayList<String> addr = cube.getEndAddresses();
        Object[] sortedAddr =  addr.toArray();
        Arrays.sort(sortedAddr);
        
        int countAdr = 0;
        String addresseString;
        for (Object addresseObject : sortedAddr) {
        	addresseString = (String) addresseObject;
        	countAdr++;
	        System.out.println(countAdr + ": " + addresseString);
	        		
        }
        System.out.println(countAdr);
    }

}

// small, with setFullyFilled, detailDepth 4 :
// 1 with false
// 2 with false
// 4 with false
// 6 with false
// 7 with false
// 8 with false
// 9 with false
// 11 with false
// 13 with false
// 14 with false
 

// medium, with setFullyFilled  , detailDepth 4:

// large, with setFullyFilled  , detailDepth 6:



/*        	
if (addresseString.equals("X")) {
	int mybreak;
	mybreak = 0;
}
*/        	

