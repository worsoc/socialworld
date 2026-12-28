/*
 * Social World
 * Copyright (C) 2015  Mathias Sikos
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
package org.socialworld.objects.access;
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

import org.socialworld.objects.SimulationObject;
import org.socialworld.actions.handle.InventoryPlace;
import org.socialworld.actions.handle.Inventory;
import org.socialworld.actions.move.Path;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.functions.FunctionByMatrix;
import org.socialworld.calculation.geometry.Vector;
import org.socialworld.knowledge.KnowledgeElement;
import org.socialworld.objects.WriteAccessToAnimal;

/**
 * @author Mathias Sikos
 *
 */
public class HiddenAnimal extends HiddenSimulationObject {
	
	private WriteAccessToAnimal wa;

	public HiddenAnimal(WriteAccessToAnimal wa, GrantedAccessToProperty properties[]) {
		super(wa, properties);
		this.wa = wa;
	}

	
	public int setAttributes(Value attributes) {
		return wa.setAttributes(attributes, this);
	}

	// talk (animal plan H2, 2026-12-22): from HiddenHumanoid; written into StateTalk, if the animal speaks

	public int addSentence(ISpeaking partner, Talk_SentenceType type,  String sentence) {
		return wa.addSentence(partner, type, sentence, this);
	}

	public int addFactsFromSentence(String sentence, KnowledgeSource source) {
		return wa.addFactsFromSentence(sentence, source, this);
	}
	
	public int addAnswer(IAnswer answer,  ISpeaking partner) {
		return wa.addAnswer(answer, partner, this);
	}
	
	public int setTalks(ArrayList<Talk> talks) {
		return wa.setTalks(talks, this);
	}

	public int setLastSaidSentence(String sentence) {
		return wa.setLastSaidSentence(sentence, this);
	}

	// acquaintance (animal plan H3, 2026-12-22): from HiddenHumanoid; written into StateAcquaintance, if the animal is social

	public int addAcquaintance(Acquaintance acquaintance) {
		return wa.addAcquaintance(acquaintance, this);
	}
	
	public int setInventory(Inventory inventory) {
		return wa.setInventory(inventory, this);
	}

	public boolean putToInventory(InventoryPlace place, SimulationObject item) {
		return wa.putToInventory(place, item, this);
	}

	public SimulationObject removeFromInventory(InventoryPlace place) {
		return wa.removeFromInventory(place, this);
	}

	/** One encounter with a material (build plan M11 N5): criterion -> index of the value, weight in encounters, cap of D6. */
	public int learnMaterial(Material material, Map<KnowledgeFact_Criterion, Integer> features, int weight, int cap) {
		return wa.learnMaterial(material, features, weight, cap, this);
	}

	/** The images of the materials as loaded (build plan M11 N7). */
	public int setMaterialImages(MaterialImages images) {
		return wa.setMaterialImages(images, this);
	}

	/** A smell has reached the nose (2026-12-28); the stronger impression stays. */
	public int noticeSmell(SmellImpression impression, long now) {
		return wa.noticeSmell(impression, now, this);
	}

	/** Food was found here (2026-12-28, T-7), in mm. */
	public int rememberFoodPlace(double x, double y, long now) {
		return wa.rememberFoodPlace(x, y, now, this);
	}

	/** A search for food begins here (2026-12-28, T-7), in mm: what is remembered near here was in vain. */
	public int searchFoodFrom(double x, double y, long now) {
		return wa.searchFoodFrom(x, y, now, this);
	}

	public int setMatrix(FunctionByMatrix matrix) {
		return wa.setMatrix(matrix, this);
	}

	public int addPath(Path path) {
		return wa.addPath(path, this);
	}

	public int addKnowledgeElement(KnowledgeElement knowledgeElement) {
		return wa.addKnowledgeElement(knowledgeElement, this);
	}
	
	public int setDirectionChest(Vector directionChest) {
		return wa.setDirectionChest(directionChest, this);
	}

	public int setDirectionView(Vector directionView) {
		return wa.setDirectionView(directionView, this);
	}

	public int setDirectionActiveMove(Vector directionMove) {
		return wa.setDirectionActiveMove(directionMove, this);
	}

}
