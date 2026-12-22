/*
 * Social World
 * Copyright (C) 2026  Mathias Sikos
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
package org.socialworld.objects.concrete.animals;

import java.util.List;

import org.socialworld.conversation.Talk_SentenceType;
import org.socialworld.knowledge.IAnswer;

/**
 * A being that speaks (animal plan H2, 2026-12-22): it carries the add-on state StateTalk with its talks. Today the
 * humanoids (human, elf, dwarf ...); later also speaking mythical creatures (dragon, sphinx, centaur ...).
 */
public interface ISpeaking {

	public static final String NAME = "ISpeaking";

	/** @return the next sentence of the given type in the talk with the partner (null: the first talk) */
	public String getSentence(ISpeaking partner, Talk_SentenceType type);

	/** @return the sentence the being said last */
	public String getLastSaidSentence();

	/** @return the answers the knowledge of the being gives to the question */
	public List<IAnswer> getAnswersForQuestion(String question);
}
