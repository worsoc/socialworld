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
package org.socialworld.objects.concrete;

import org.socialworld.GlobalSwitches;
import org.socialworld.attributes.ActualTime;
import org.socialworld.attributes.Dimension;
import org.socialworld.attributes.PropertyName;
import org.socialworld.attributes.PropertyProtection;
import org.socialworld.attributes.properties.AppearanceFeatures;
import org.socialworld.attributes.properties.Brightness;
import org.socialworld.attributes.properties.BrightnessSet;
import org.socialworld.attributes.properties.ColourSet;
import org.socialworld.attributes.properties.MaterialSet;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.ReturnCode;
import org.socialworld.datasource.createObjects.AppearanceCatalog;
import org.socialworld.datasource.tablesSimulation.states.CacheTableStateAppearance;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.SimulationObject;
import org.socialworld.objects.State;
import org.socialworld.tools.StringTupel;

import java.util.ArrayList;
import java.util.List;

public class StateAppearance extends State {

	public static final int COUNT_COLOUR_SETS = 15;
	
	public static final String VALUENAME_MAIN_COLOR = "mainColour";

	public static final String METHODNAME_GET_MAIN_COLOR = "getMainColour";

	/** The setter of the surface set, called by reflection through HiddenSimulationObject.setSomething (B2.6). */
	public static final String METHODNAME_SET_SURFACE_SET = "setSurfaceSet";
	/** The setter of the colour sets, called by reflection through HiddenSimulationObject.setSomething (B3.7). */
	public static final String METHODNAME_SET_COLOUR_SETS = "setColourSets";

	private Dimension dimension;
	private List<ColourSet> colourSets;

	// the surface (appearance and features concept A7c, build plan B2.6, 2026-12-09): the materials of the surface
	// with their shares of the area, saved in swstate_appearance.surface_set_id; the features are derived from it
	// with appearance.csv when it is set, and not saved (A2)
	private MaterialSet surfaceSet;
	private AppearanceFeatures features;
	// the brightness follows from the colours (build plan B3.7, F5, 2026-12-14), derived, not saved; no initializer:
	// init() runs in the constructor of State, before the fields of this class would be set
	private BrightnessSet brightnesses;
	private Brightness mainBrightness;

	private PropertyName[] colourSetPropNames;

	private static AccessTokenPackageConcrete token = AccessTokenPackageConcrete.getValid();

	///////////////////////////////////////////////////////////////////////////////////////////
	//////////////////  static instance for meta information    ///////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	// the main values of the eight features (build plan B4.2, F1, 2026-12-14): a perception path ends on the main
	// value, as the colour ends on the main colour; the sets with their shares have no word and are not offered
	private static StringTupel[] propertiesMetaInfos = new StringTupel[]{
		new StringTupel(new String[] {"Gloss", PropertyName.stateAppearance_mainGloss.name(), PropertyName.stateAppearance_mainGloss.toString()}),
		new StringTupel(new String[] {"Brightness", PropertyName.stateAppearance_mainBrightness.name(), PropertyName.stateAppearance_mainBrightness.toString()}),
		new StringTupel(new String[] {"Wetness", PropertyName.stateAppearance_mainWetness.name(), PropertyName.stateAppearance_mainWetness.toString()}),
		new StringTupel(new String[] {"Smoothness", PropertyName.stateAppearance_mainSmoothness.name(), PropertyName.stateAppearance_mainSmoothness.toString()}),
		new StringTupel(new String[] {"Hardness", PropertyName.stateAppearance_mainHardness.name(), PropertyName.stateAppearance_mainHardness.toString()}),
		new StringTupel(new String[] {"Temperature", PropertyName.stateAppearance_mainTemperature.name(), PropertyName.stateAppearance_mainTemperature.toString()}),
		new StringTupel(new String[] {"Sound", PropertyName.stateAppearance_mainSound.name(), PropertyName.stateAppearance_mainSound.toString()}),
		new StringTupel(new String[] {"Smell", PropertyName.stateAppearance_mainSmell.name(), PropertyName.stateAppearance_mainSmell.toString()})
	};
	private static StringTupel[] propMethodsMetaInfos = new StringTupel[] {
				new StringTupel(new String[] {"Colour", METHODNAME_GET_MAIN_COLOR, VALUENAME_MAIN_COLOR})
				};
	
	public static List<StringTupel> getPropertiesMetaInfos() {
		List<StringTupel> listOfPropertyMetaInfo = State.getPropertiesMetaInfos();
		for (int indexAdd = 0; indexAdd < propertiesMetaInfos.length; indexAdd++) {
			listOfPropertyMetaInfo.add(propertiesMetaInfos[indexAdd]);
		}
		return listOfPropertyMetaInfo;
	}

	public static List<StringTupel> getPropMethodsMetaInfos() {
		List<StringTupel> listOfPropMethodMetaInfo = State.getPropMethodsMetaInfos();
		for (int indexAdd = 0; indexAdd < propMethodsMetaInfos.length; indexAdd++) {
			listOfPropMethodMetaInfo.add(propMethodsMetaInfos[indexAdd]);
		}
		return listOfPropMethodMetaInfo;
	}
	
	// since B4.2 (2026-12-14) also the eight features, in the order of the criteria 4 .. 11
	private static KnowledgeFact_Criterion[] resultingKFCs = new KnowledgeFact_Criterion[] {
						KnowledgeFact_Criterion.colour,
						KnowledgeFact_Criterion.gloss, KnowledgeFact_Criterion.brightness, KnowledgeFact_Criterion.wetness,
						KnowledgeFact_Criterion.smoothness, KnowledgeFact_Criterion.hardness, KnowledgeFact_Criterion.temperature,
						KnowledgeFact_Criterion.sound, KnowledgeFact_Criterion.smell
					};
	
	public static List<KnowledgeFact_Criterion> getResultingKFCs() {
		List<KnowledgeFact_Criterion> listOfResultingKFCs = State.getResultingKFCs();
		for (int indexAdd = 0; indexAdd < resultingKFCs.length; indexAdd++) {
			listOfResultingKFCs.add(resultingKFCs[indexAdd]);
		}
		return listOfResultingKFCs;
	}


	///////////////////////////////////////////////////////////////////////////////////////////
	///////////// object nothing (abstract method from ISimProperty)    ///////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////

	private static StateAppearance objectNothing;
	
	public static StateAppearance getObjectNothing() {
		if (objectNothing == null) {
			objectNothing = new StateAppearance();
			objectNothing.setToObjectNothing();
		}
		return objectNothing;
	}
	
	public boolean checkIsObjectNothing() {
		return (this == objectNothing);
	}

	private StateAppearance() {
		
		if (this.colourSets == null) {
			this.colourSets = new ArrayList<ColourSet>();
			for (int i = 0; i < COUNT_COLOUR_SETS; i++) {
				this.colourSets.add(ColourSet.getObjectNothing());
			}
		}
		if (this.dimension == null) {
			this.dimension = Dimension.getObjectNothing();
		}
		initSurface();

	}
	
	///////////////////////////////////////////////////////////////////////////////////////////
	////////////////// creating instance for simulation    ///////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////
	
	
	public StateAppearance(SimulationObject object) 
	{
		super(object);
		
		// assumption: init() is called by base class constructor --> this.colourSets is already initialized
		if (this.colourSets == null) {
			this.colourSets = new ArrayList<ColourSet>();
			for (int i = 0; i < COUNT_COLOUR_SETS; i++) {
				this.colourSets.add(ColourSet.getObjectNothing());
			}
		}
		if (this.dimension == null) {
			this.dimension = Dimension.getObjectNothing();
		}
		initSurface();
		
	}

	protected  ReturnCode init() {
		int objectID = getObjectID();

		this.colourSetPropNames = getObject().getUsedStateAppearanceColourPropertyNames();

		if (this.colourSets == null) {
			this.colourSets = new ArrayList<ColourSet>();
			for (int i = 0; i < colourSetPropNames.length; i++) {
				this.colourSets.add(ColourSet.getObjectNothing());
			}
		}
		
		
		CacheTableStateAppearance tableState = null;
		tableState = CacheTableStateAppearance.getInstance();
		int rowTable = tableState.getRowForID(objectID);
		if (rowTable >= 0) {
			
			int colourSetNumber;
			
			for (PropertyName propName : colourSetPropNames) {
				
				if (GlobalSwitches.OUTPUT_CREATE_OBJECT_DETAILS) System.out.println("Erstellen SimObj > StateAppearance.init().mapCSPN2CSN " + propName.toString() +  " "+ ActualTime.asTime().toString());
				colourSetNumber = mapCSPN2CSN(propName);
				if (GlobalSwitches.OUTPUT_CREATE_OBJECT_DETAILS) System.out.println("Erstellen SimObj > StateAppearance.init().getColourSetFromRow() " + ActualTime.asTime().toString());
				this.colourSets.set(colourSetNumber,  tableState.getColourSetFromRow(rowTable, colourSetNumber + 1));
				
			}
			
			this.dimension = tableState.getDimensionFromRow(rowTable);
			this.surfaceSet = tableState.getSurfaceSetFromRow(rowTable);
			deriveFeatures();
			deriveBrightness();
			
		}
		if (GlobalSwitches.OUTPUT_CREATE_OBJECT_DETAILS) System.out.println("Erstellen SimObj > StateAppearance.init() vor returnFromInit() " + ActualTime.asTime().toString());
		return returnFromInit(tableState, rowTable);
	}
	
	private StateAppearance( StateAppearance original, PropertyProtection protectionOriginal, IAccessToken token) {
		super(protectionOriginal, token);
		if (this.colourSets == null) {
			this.colourSets = new ArrayList<ColourSet>();
		}
			
		for (int i = 0; i < original.colourSetPropNames.length; i++) {
			this.colourSets.add((ColourSet) original.colourSets.get(i).copyForProperty(token));
		}
		this.dimension = (Dimension) original.dimension.copyForProperty(token);
		this.surfaceSet = (MaterialSet) original.surfaceSet.copyForProperty(token);
		// the features and the brightness are only read: every access gives a copy of the set
		this.features = original.features;
		this.brightnesses = original.brightnesses;
		this.mainBrightness = original.mainBrightness;
	}

	// init() runs in the constructor of State, before the constructor of this class: only what is still empty
	private void initSurface() {
		if (this.surfaceSet == null) this.surfaceSet = MaterialSet.getObjectNothing();
		if (this.features == null) deriveFeatures();
		if (this.brightnesses == null) deriveBrightness();
	}

	/**
	 * The brightness follows from the colours of all surfaces (build plan B3.7, F5, 2026-12-14): the set over all
	 * colours with their shares, the main value from the main colour (that of the first surface, as getMainColour).
	 * Same formula for all, so in the code (AppearanceFeatures), not in a rule.
	 */
	private void deriveBrightness() {
		this.brightnesses = AppearanceFeatures.brightnessSetOf(this.colourSets);
		this.mainBrightness = this.colourSets.isEmpty() ? Brightness.nothing
				: AppearanceFeatures.mainBrightnessOf(this.colourSets.get(0));
	}

	/**
	 * Called by reflection through HiddenSimulationObject.setSomething (METHODNAME_SET_COLOUR_SETS), with the write
	 * guard of the object: StartCreation sets the colour sets of a new instance (appearance build plan B3.7,
	 * 2026-12-14), the k-th set for the k-th colour surface of the object, as in the columns of swstate_appearance.
	 * Private, so that no other class sets them directly. A set beyond the surfaces is left out, a missing one stays
	 * as it was. The brightness is derived anew. The object nothing is shared and is never changed.
	 */
	private void setColourSets(ColourSet[] sets) {
		if (checkIsObjectNothing() || sets == null) return;
		for (int i = 0; i < sets.length && i < this.colourSets.size(); i++) {
			this.colourSets.set(i, (sets[i] == null) ? ColourSet.getObjectNothing() : sets[i]);
		}
		deriveBrightness();
	}

	/**
	 * The features follow from the surface set through the table of the appearance, swcat_appearance (catalogs in the
	 * DB, principle 8, K9, 2026-12-09). It is a material table, not a start catalog: it holds what holds for every
	 * piece of a material, always (like the values in the enum Material), so it is read when creating, when loading
	 * and in the run. The state of the instance is its surface set, which is saved; the features are derived, not
	 * saved, so a correction of appearance.csv (after "Kataloge in DB") holds for saved worlds as well.
	 */
	private void deriveFeatures() {
		this.features = AppearanceFeatures.of(this.surfaceSet, AppearanceCatalog.getInstance()::get);
	}

	/**
	 * Called by reflection through HiddenSimulationObject.setSomething (METHODNAME_SET_SURFACE_SET), with the write
	 * guard of the object: StartCreation sets the surface set of a new instance (appearance build plan B2.6/B2.7,
	 * 2026-12-09), like StateComposition.setMaterialSet. Private, so that no other class sets it directly. The
	 * features are derived anew. The object nothing is shared and is never changed.
	 */
	private void setSurfaceSet(MaterialSet surfaceSet) {
		if (checkIsObjectNothing() || surfaceSet == null) return;
		this.surfaceSet = surfaceSet;
		deriveFeatures();
	}

	protected  void initPropertyName() {
		setPropertyName(PropertyName.stateAppearance);
	}

	// mapColourSetPropName2ColourSetNumber
	private int mapCSPN2CSN(PropertyName colourSetPropName) {
		for (int i = 0; i < colourSetPropNames.length; i++) {
			if (colourSetPropNames[i].equals(colourSetPropName)) return i;
		}
		return 0;

	}
	
	///////////////////////////////////////////////////////////////////////////////////////////
	/////////////////////////  implementing  ISavedValue  ////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////
	
	@Override
	public State copyForProperty(IAccessToken token) {
		return new StateAppearance(this, getPropertyProtection(), token);
	}

	@Override
	public ValueProperty getProperty(IAccessToken token, PropertyName propName, String valueName) {
		switch (propName) {
		case stateAppearance_colourFrontside:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourFrontside)).copyForProperty(token));
		case stateAppearance_colourBackside:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourBackside)).copyForProperty(token));
		case stateAppearance_colourLeftside:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourLeftside)).copyForProperty(token));
		case stateAppearance_colourRightside:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourRightside)).copyForProperty(token));
		case stateAppearance_colourUpperside:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourUpperside)).copyForProperty(token));
		case stateAppearance_colourLowerside:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourLowerside)).copyForProperty(token));
		case stateAppearance_colourInside:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourInside)).copyForProperty(token));
			
		case stateAppearance_colourHead:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourHead)).copyForProperty(token));
		case stateAppearance_colourBreast:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourBreast)).copyForProperty(token));
		case stateAppearance_colourBack:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourBack)).copyForProperty(token));
		case stateAppearance_colourTail:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourTail)).copyForProperty(token));
		case stateAppearance_colourLegs:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourLegs)).copyForProperty(token));
		case stateAppearance_colourArms:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourArms)).copyForProperty(token));

		case stateAppearance_colourSkin:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourSkin)).copyForProperty(token));
		case stateAppearance_colourHair:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourHair)).copyForProperty(token));
		case stateAppearance_colourBeard:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourBeard)).copyForProperty(token));
		case stateAppearance_colourEye:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourEye)).copyForProperty(token));
			
		case stateAppearance_colourLeave:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourLeave)).copyForProperty(token));
		case stateAppearance_colourFruit:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourFruit)).copyForProperty(token));
		case stateAppearance_colourBlossom:
			return new ValueProperty(Type.simObjProp, valueName, 
					this.colourSets.get(mapCSPN2CSN(PropertyName.stateAppearance_colourBlossom)).copyForProperty(token));
			
		case stateAppearance_mainColour:
			return getMainColour_(token, valueName);
			
		case stateAppearance_dimension:
			return new ValueProperty(Type.simObjProp, valueName, this.dimension.copyForProperty(token));

		// the surface and its features (appearance build plan B2.6, 2026-12-09)
		case stateAppearance_surfaceSet:
			return new ValueProperty(Type.simObjProp, valueName, this.surfaceSet.copyForProperty(token));
		case stateAppearance_brightnessSet:
			return new ValueProperty(Type.simObjProp, valueName, this.brightnesses.copyForProperty(token));
		case stateAppearance_mainBrightness:
			return new ValueProperty(Type.enumProp, valueName, this.mainBrightness);
		case stateAppearance_glossSet:
			return new ValueProperty(Type.simObjProp, valueName, this.features.getGlossSet().copyForProperty(token));
		case stateAppearance_mainGloss:
			return this.features.getGlossSet().getProperty(token, PropertyName.glossSet_mainGloss, valueName);
		case stateAppearance_wetnessSet:
			return new ValueProperty(Type.simObjProp, valueName, this.features.getWetnessSet().copyForProperty(token));
		case stateAppearance_mainWetness:
			return this.features.getWetnessSet().getProperty(token, PropertyName.wetnessSet_mainWetness, valueName);
		case stateAppearance_smoothnessSet:
			return new ValueProperty(Type.simObjProp, valueName, this.features.getSmoothnessSet().copyForProperty(token));
		case stateAppearance_mainSmoothness:
			return this.features.getSmoothnessSet().getProperty(token, PropertyName.smoothnessSet_mainSmoothness, valueName);
		case stateAppearance_hardnessSet:
			return new ValueProperty(Type.simObjProp, valueName, this.features.getHardnessSet().copyForProperty(token));
		case stateAppearance_mainHardness:
			return this.features.getHardnessSet().getProperty(token, PropertyName.hardnessSet_mainHardness, valueName);
		case stateAppearance_temperatureSet:
			return new ValueProperty(Type.simObjProp, valueName, this.features.getTemperatureSet().copyForProperty(token));
		case stateAppearance_mainTemperature:
			return this.features.getTemperatureSet().getProperty(token, PropertyName.temperatureSet_mainTemperature, valueName);
		case stateAppearance_soundSet:
			return new ValueProperty(Type.simObjProp, valueName, this.features.getSoundSet().copyForProperty(token));
		case stateAppearance_mainSound:
			return this.features.getSoundSet().getProperty(token, PropertyName.soundSet_mainSound, valueName);
		case stateAppearance_smellSet:
			return new ValueProperty(Type.simObjProp, valueName, this.features.getSmellSet().copyForProperty(token));
		case stateAppearance_mainSmell:
			return this.features.getSmellSet().getProperty(token, PropertyName.smellSet_mainSmell, valueName);

		default:
			return ValueProperty.getInvalid();
		}
	}

	@Override
	protected void setProperty(PropertyName propName, ValueProperty property) {
		switch (propName) {
		case stateAppearance_colourFrontside:
		case stateAppearance_colourBackside:
		case stateAppearance_colourLeftside:
		case stateAppearance_colourRightside:
		case stateAppearance_colourUpperside:
		case stateAppearance_colourLowerside:
		case stateAppearance_colourInside:
		case stateAppearance_colourHead:
		case stateAppearance_colourBreast:
		case stateAppearance_colourBack:
		case stateAppearance_colourTail:
		case stateAppearance_colourLegs:
		case stateAppearance_colourArms:
		case stateAppearance_colourSkin:
		case stateAppearance_colourHair:
		case stateAppearance_colourBeard:
		case stateAppearance_colourEye:
		case stateAppearance_colourLeave:
		case stateAppearance_colourFruit:
		case stateAppearance_colourBlossom:
			this.colourSets.set(mapCSPN2CSN(propName),getObjectRequester().requestColourSet(token, property, this) );
			deriveBrightness();	// the brightness follows the colours (B3.7, 2026-12-14)
			break;
		case stateAppearance_dimension:
			this.dimension = getObjectRequester().requestDimension(token, property, this);
			break;
		default:
			break;

		}

	}
	

	///////////////////////////////////////////////////////////////////////////////////////////
	/////////////////////////  implementing  StateAppearance methods  ////////////////////////////////////
	///////////////////////////////////////////////////////////////////////////////////////////
	
	protected ValueProperty getMainColour() {
		return getColourSetProperty(getPropertyProtection().getToken(), PropertyName.colourSet_mainColour, VALUENAME_MAIN_COLOR);
	//	return new ValueProperty(Type.object, VALUENAME_MAIN_COLOR, Colour.black);
	}

	private ValueProperty getMainColour_(IAccessToken token, String valueName) {
		return getColourSetProperty(token, PropertyName.colourSet_mainColour, valueName);
	}

	private ValueProperty getColourSetProperty(IAccessToken token, PropertyName propName, String valueName) {
		return this.colourSets.get(0).getProperty(token, propName, valueName);
	}

}
