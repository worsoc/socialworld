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
package org.socialworld.conversation;
import org.socialworld.knowledge.AnswerProperty;
import org.socialworld.knowledge.AnswerRelationUnaer;
import org.socialworld.knowledge.AnswerRelationBinaer;
import org.socialworld.knowledge.AnswerRelationTrinaer;
import org.socialworld.knowledge.IAnswer;
import org.socialworld.objects.concrete.animals.ISpeaking;
import java.util.ArrayList;

public class Talk {
	private ISpeaking partner;
	private SentenceMaker sentenceMaker;
	private ArrayList<String> myPlannedSentences;
	private ArrayList<String> myPlannedAnswers;
	private ArrayList<String> myPlannedQuestions;
	private ArrayList<String> partnersSentences;
	private ArrayList<String> partnersQuestions;
	
	public Talk(ISpeaking partner) {
		this.partner = partner;
		myPlannedSentences = new ArrayList<String>();
		myPlannedAnswers = new ArrayList<String>();
		myPlannedQuestions = new ArrayList<String>();
		partnersSentences = new ArrayList<String>();
		partnersQuestions = new ArrayList<String>();
	}
	
	public void addAnswer(IAnswer answer) {
		switch (answer.getType()) {
		case property: 
			addSentence(makeAnswerSentence((AnswerProperty)answer), Talk_SentenceType.myPlannedAnswer);
		case relationUnaer: 
			addSentence(makeAnswerSentence((AnswerRelationUnaer)answer), Talk_SentenceType.myPlannedAnswer);
		case relationBinaer: 
			addSentence(makeAnswerSentence((AnswerRelationBinaer)answer), Talk_SentenceType.myPlannedAnswer);
		case relationTrinaer: 
			addSentence(makeAnswerSentence((AnswerRelationTrinaer)answer), Talk_SentenceType.myPlannedAnswer);
		}
	}

	private  String makeAnswerSentence(AnswerRelationUnaer answer) {
		
		return sentenceMaker.getStatementSentenceForRelationUnaer(answer);
		
	}

	private  String makeAnswerSentence(AnswerRelationBinaer answer) {

		return sentenceMaker.getStatementSentenceForRelationBinaer(answer);
		
	}

	private  String makeAnswerSentence(AnswerRelationTrinaer answer) {
		
		return sentenceMaker.getStatementSentenceForRelationTrinaer(answer);
		
	}
	
	private String makeAnswerSentence(AnswerProperty answer) {
		
		return sentenceMaker.getStatementSentenceForFact(answer);
		
	}
	
	public void addSentence(String sentence, Talk_SentenceType type) {
		// each type into its own list only (2026-12-22: without break a sentence fell into all lists below)
		switch (type) {
		case myPlannedSentence:
			myPlannedSentences.add(sentence);
			break;
		case myPlannedAnswer:
			myPlannedAnswers.add(sentence);
			break;
		case myPlannedQuestion:
			myPlannedQuestions.add(sentence);
			break;
		case partnersSentence:
			partnersSentences.add(sentence);
			break;
		case partnersQuestion:
			partnersQuestions.add(sentence);
			break;
		default:
		}
		
	}
	

	public String getSentence(Talk_SentenceType type) {
		switch (type) {
		case myPlannedSentence:
			return getMyPlannedSentence();
		case myPlannedAnswer:
			return getMyPlannedAnswer();
		case myPlannedQuestion:
			return getMyPlannedQuestion();
		case partnersSentence:
			return getPartnersSentence();
		case partnersQuestion:
			return getPartnersQuestion();
		default:
			return null;
		}
	}
	
	private String getPartnersSentence() {
		if (partnersSentences.size() > 0)
			return  partnersSentences.remove(0);
		else
			return null;
	}

	private String getPartnersQuestion() {
		if (partnersQuestions.size() > 0)
			return  partnersQuestions.remove(0);
		else
			return null;
	}

	private String getMyPlannedSentence() {
		if (myPlannedSentences.size() > 0)
			return  myPlannedSentences.remove(0);
		else
			return null;
	}

	private String getMyPlannedAnswer() {
		if (myPlannedAnswers.size() > 0)
			return  myPlannedAnswers.remove(0);
		else
			return null;
	}

	private String getMyPlannedQuestion() {
		if (myPlannedQuestions.size() > 0)
			return  myPlannedQuestions.remove(0);
		else
			return null;
	}

	public ISpeaking getPartner() {
		return partner;
	}
}
