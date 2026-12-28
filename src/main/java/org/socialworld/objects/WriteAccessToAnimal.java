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
package org.socialworld.objects;
import java.util.ArrayList;
import java.util.Map;
import org.socialworld.conversation.Talk;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.knowledge.Acquaintance;
import org.socialworld.knowledge.IAnswer;
import org.socialworld.knowledge.KnowledgeSource;
import org.socialworld.objects.concrete.animals.ISpeaking;
import org.socialworld.attributes.properties.Material;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.attributes.percipience.SmellImpression;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.move.Path;
import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.ValueProperty;
import org.socialworld.calculation.functions.FunctionByMatrix;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.knowledge.KnowledgeElement;
import org.socialworld.objects.access.GrantedAccessToProperty;
import org.socialworld.objects.access.HiddenAnimal;
import org.socialworld.objects.access.HiddenSimulationObject;

public class WriteAccessToAnimal extends WriteAccessToSimulationObject {
	
	private  Animal animal;
	private StateAnimal animalState;
	
	public WriteAccessToAnimal(Animal animal, StateAnimal state) {
		super(animal, state);
		this.animal = animal;
		this.animalState = state;
	
	}
	
	
	public HiddenAnimal getMeHidden(GrantedAccessToProperty properties[]) {
		return new HiddenAnimal(this, properties);
	}

	// talk (animal plan H2, 2026-12-22): from WriteAccessToHumanoid; written into StateTalk, if the animal speaks

	public int setTalks(ArrayList<Talk> talks, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.talks)) {
				animalState.setTalks(talks, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int addSentence(ISpeaking partner, Talk_SentenceType type,  String sentence, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.sentence)) {
				animalState.addSentence(partner, type, sentence, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}
	
	public int addAnswer(IAnswer answer,  ISpeaking partner, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.answer)) {
				animalState.addAnswer(answer, partner, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int addFactsFromSentence(String sentence, KnowledgeSource source, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.factsFromSentence)) {
				animalState.addFactsFromSentence(sentence, source, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	// acquaintance (animal plan H3, 2026-12-22): from WriteAccessToHumanoid; written into StateAcquaintance, if the animal is social

	public int addAcquaintance(Acquaintance acquaintance, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.acquaintance)) {
				animalState.addAcquaintance(acquaintance, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setLastSaidSentence(String sentence, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.lastSaidSentence)) {
				animalState.setLastSaidSentence(sentence, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	
	public int setAttributes(Value attributes, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.attributes)) {
				animalState.setAttributes(attributes, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setInventory(Inventory inventory, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.inventory)) {
				// set inventory to the animal's (human's) state
				animalState.setInventory(inventory, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public boolean putToInventory(InventoryPlace place, SimulationObject item, HiddenSimulationObject caller) {
		if (checkCaller(caller) && checkAccessToPropertyGranted(caller, GrantedAccessToProperty.inventory)) {
			return animalState.putToInventory(place, item, this);
		}
		return false;
	}

	public SimulationObject removeFromInventory(InventoryPlace place, HiddenSimulationObject caller) {
		if (checkCaller(caller) && checkAccessToPropertyGranted(caller, GrantedAccessToProperty.inventory)) {
			return animalState.removeFromInventory(place, this);
		}
		return NoSimulationObject.getObjectNothing();
	}

	/** One encounter with a material (build plan M11 N5); needs the grant materialImages. */
	public int learnMaterial(Material material, Map<KnowledgeFact_Criterion, Integer> features, int weight, int cap, HiddenSimulationObject caller) {
		if (checkCaller(caller))
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.materialImages)) {
				animalState.learnMaterial(material, features, weight, cap, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	/** The images of the materials as loaded (build plan M11 N7); needs the grant materialImages. */
	public int setMaterialImages(MaterialImages images, HiddenSimulationObject caller) {
		if (checkCaller(caller))
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.materialImages)) {
				animalState.setMaterialImages(images, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	/** A smell has reached the nose (2026-12-28); needs the grant smell. */
	public int noticeSmell(SmellImpression impression, long now, HiddenSimulationObject caller) {
		if (checkCaller(caller))
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.smell)) {
				animalState.noticeSmell(impression, now, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	/** Food was found here (2026-12-28, T-7); needs the grant foodPlaces. */
	public int rememberFoodPlace(double x, double y, long now, HiddenSimulationObject caller) {
		if (checkCaller(caller))
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.foodPlaces)) {
				animalState.rememberFoodPlace(x, y, now, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	/** A search for food begins here (2026-12-28, T-7); needs the grant foodPlaces. */
	public int searchFoodFrom(double x, double y, long now, HiddenSimulationObject caller) {
		if (checkCaller(caller))
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.foodPlaces)) {
				animalState.searchFoodFrom(x, y, now, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setMatrix(FunctionByMatrix matrix, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.matrix)) {
				animalState.setMatrix(matrix, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int addPath(Path path, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.path)) {
				animalState.addPath(path, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int addKnowledgeElement(KnowledgeElement knowledgeElement, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.knowledge)) {
				animalState.addKnowledgeElement(knowledgeElement, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setDirectionChest(Vector directionChest, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.directionChest)) {
				animalState.setDirectionChest(directionChest, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setDirectionView(Vector directionView, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.directionView)) {
				animalState.setStateProperty(PropertyName.stateSeer, PropertyName.stateSeer_directionView, new ValueProperty(Type.vector, PropertyName.stateSeer_directionView.name(), directionView), this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}

	public int setDirectionActiveMove(Vector directionMove, HiddenSimulationObject caller) {
		if (checkCaller(caller)) 
			if	(checkAccessToPropertyGranted(caller, GrantedAccessToProperty.directionMove)) {
				animalState.setDirectionActiveMove(directionMove, this);
				return WRITE_ACCESS_RETURNS_SUCCESS;
			}
			else
				return WRITE_ACCESS_RETURNS_NO_GRANT_FOR_PROPERTY;
		else
			return WRITE_ACCESS_RETURNS_INVALID_CALLER;
	}
	

}
