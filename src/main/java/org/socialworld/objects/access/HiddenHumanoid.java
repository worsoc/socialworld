/*
* Social World
* Copyright (C) 2015  Mathias Sikos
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
package org.socialworld.objects.access;

import java.util.ArrayList;

import org.socialworld.conversation.Talk;
import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.knowledge.Acquaintance;
import org.socialworld.knowledge.IAnswer;
import org.socialworld.knowledge.KnowledgeElement;
import org.socialworld.knowledge.KnowledgeSource;
import org.socialworld.objects.Humanoid;
import org.socialworld.objects.WriteAccessToHumanoid;

/**
 * @author Mathias Sikos
 *
 */
public class HiddenHumanoid extends HiddenAnimal {

	private WriteAccessToHumanoid wa;

	public HiddenHumanoid(WriteAccessToHumanoid wa, GrantedAccessToProperty properties[]) {
		super(wa, properties);
		this.wa = wa;
	}

	public int addSentence(Humanoid partner, Talk_SentenceType type,  String sentence) {
		return wa.addSentence(partner, type, sentence, this);
	}

	public int addFactsFromSentence(String sentence, KnowledgeSource source) {
		return wa.addFactsFromSentence(sentence, source, this);
	}
	
	public int addAnswer(IAnswer answer,  Humanoid partner) {
		return wa.addAnswer(answer, partner, this);
	}
	
	public int setTalks(ArrayList<Talk> talks) {
		return wa.setTalks(talks, this);
	}
	
	public int addKnowledgeElement(KnowledgeElement knowledgeElement) {
		return wa.addKnowledgeElement(knowledgeElement, this);
	}

	public int addAcquaintance(Acquaintance acquaintance) {
		return wa.addAcquaintance(acquaintance, this);
	}
	
	public int setLastSaidSentence(String sentence) {
		return wa.setLastSaidSentence(sentence, this);
	}
	

}
