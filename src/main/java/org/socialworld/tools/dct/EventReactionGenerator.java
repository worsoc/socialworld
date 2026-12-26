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
package org.socialworld.tools.dct;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionType;
import org.socialworld.calculation.Value;
import org.socialworld.calculation.descriptions.EventReactionDescriptionEntry;
import org.socialworld.core.EventType;
import org.socialworld.datasource.parsing.JsonEventReactionDescription;
import org.socialworld.datasource.pool.EventReactionFamily;
import org.socialworld.datasource.pool.GaussPoolReactionType;

/**
 * Generates the event reaction rules for every event family and every reaction type (erd_regeln_konzept.md, section 4).
 *
 * Type t = 0..111: style t / 16, variant t mod 16 = c + 4 e + 8 k with
 * c the condition (mood high, mood low, courage high, curiosity high),
 * e the fallback (nothing, or the action of the fallback style when the condition does not hold),
 * k the length (short, long = duration × 3).
 * Type 112..115: the former behaviour (look, else hand).
 *
 * The reaction type does not follow the character; it is drawn per family (EventReactionFamily).
 *
 * The family creatureInSight (animal plan E2.4, 2026-12-22) has rules of its own (sightEntries): what a style does
 * when it sees a hunter (sight.threat) or a prey (sight.preyValue); c chooses the threshold, e adds a look at the one
 * seen when nothing else is done, k stretches the duration.
 */
public class EventReactionGenerator {

	public static final int COUNT_REACTION_TYPES = GaussPoolReactionType.CAPACITY_GPRT_ARRAY;
	public static final int COUNT_VARIANTS = 16;
	/** The first type with the former behaviour. */
	public static final int FIRST_FORMER_TYPE = Style.values().length * COUNT_VARIANTS;

	static final String CAUSER = "<GetEvParm>" + Value.VALUE_BY_NAME_EVENT_CAUSER + "</GetEvParm>";
	static final String LOUDNESS = "3 " + Value.VALUE_BY_NAME_EVENT_SAY_LOUDNESS;
	static final int LONG_FACTOR = 3;
	/** the earliest start of a reaction in ms from the moment the rule is evaluated: after a moment */
	static final int MIN_TIME_REACTION = 1000;
	/** the earliest start of a reaction that must come at once: a hunter or a prey in sight, food in reach (2026-12-26) */
	static final int MIN_TIME_IMMEDIATE = 0;
	/** the latest start of a reaction in ms from the moment the rule is evaluated */
	static final int MAX_TIME_REACTION = 10000;
	/** the latest start of a reaction that must come at once: later it makes no sense any more, it expires (2026-12-26) */
	static final int MAX_TIME_IMMEDIATE = 3000;
	static final double DIRECTION_LENGTH = 5.0;

	/** The seven styles, in the order of the types. */
	enum Style {
		observer, toucher, fearful, turningAway, echo, indifferent, brawler;

		/** The style whose action follows when the condition does not hold (e = 1). */
		Style fallback() {
			switch (this) {
			case observer: return toucher;
			case toucher: return fearful;
			case fearful: return turningAway;
			case turningAway: return echo;
			case echo: return brawler;
			case brawler: return observer;
			default: return observer; // indifferent
			}
		}
	}

	/** The four conditions of a variant (c) and their opposites. */
	static final String[] CONDITIONS = {"mood >= 5000", "mood < 5000", "courage >= 5000", "curiosity >= 5000"};
	static final String[] OPPOSITE_CONDITIONS = {"mood < 5000", "mood >= 5000", "courage < 5000", "curiosity < 5000"};

	/**
	 * A being in sight (E2.4): the condition for a hunter per variant c. One comparison alone is soft (sigmoid,
	 * k = 500); joined with & every part is hard, so c2 and c3 let courage or mood decide sharply.
	 */
	static final String[] THREAT_CONDITIONS = {"1 sight.threat >= 2000", "1 sight.threat >= 4000",
			"1 sight.threat >= 3000 & courage < 5000", "1 sight.threat >= 3000 & mood < 5000"};
	/** A being in sight (E2.4): the condition for a prey per variant c, with hunger (c0..c2) or courage (c3). */
	static final String[] PREY_CONDITIONS = {"1 sight.preyValue >= 3000 & hunger >= 3000",
			"1 sight.preyValue >= 3000 & hunger >= 5000", "1 sight.preyValue >= 3000 & hunger >= 7000",
			"1 sight.preyValue >= 3000 & courage >= 5000"};
	/** A being in sight (E2.4): the observer looks at a prey without hunger, soft. */
	static final String PREY_LOOK_CONDITION = "1 sight.preyValue >= 3000";
	/**
	 * Free food in sight (animal plan E3.4, 2026-12-25): the condition per variant c, with hunger (c0..c2) or, for c3,
	 * only food the being likes (a larger share of its diet) at little hunger. 500 = a share of 5 % in the diet.
	 */
	static final String[] FOOD_CONDITIONS = {"1 sight.foodValue >= 500 & hunger >= 3000",
			"1 sight.foodValue >= 500 & hunger >= 5000", "1 sight.foodValue >= 500 & hunger >= 7000",
			"1 sight.foodValue >= 1500 & hunger >= 3000"};
	/** A being in sight (E2.4): always true for what gets through the filter (hunter or prey, 100 and more). */
	static final String SEEN_CONDITION = "1 sight.threat >= 100 | 1 sight.preyValue >= 100";

	/** What was written. */
	public static final class Result {
		private final int countRules;
		private final int countEntries;
		private final int countEmpty;

		Result(int countRules, int countEntries, int countEmpty) {
			this.countRules = countRules;
			this.countEntries = countEntries;
			this.countEmpty = countEmpty;
		}

		public int getCountRules() {
			return countRules;
		}

		public int getCountEntries() {
			return countEntries;
		}

		/** @return the pairs without a rule (indifferent without fallback) */
		public int getCountEmpty() {
			return countEmpty;
		}

		@Override
		public String toString() {
			return countRules + " rules with " + countEntries + " entries (" + countEmpty + " pairs without a reaction)";
		}
	}

	/** @return the number of rules that generate() writes: per event type of a family all types but 8 indifferent ones */
	public static int countRules() {
		int eventTypes = 0;
		for (EventReactionFamily family : EventReactionFamily.values()) eventTypes += family.getEventTypes().size();
		// the indifferent ones without fallback have no rule, but at the 2 events of existing they fetch food (E3.4)
		return eventTypes * (COUNT_REACTION_TYPES - COUNT_VARIANTS / 2) + 2 * (COUNT_VARIANTS / 2);
	}

	static Style styleOf(int reactionType) {
		return Style.values()[reactionType / COUNT_VARIANTS];
	}

	static int conditionOf(int reactionType) {
		return reactionType % COUNT_VARIANTS % 4;
	}

	static boolean hasFallback(int reactionType) {
		return reactionType % COUNT_VARIANTS / 4 % 2 == 1;
	}

	static boolean isLong(int reactionType) {
		return reactionType % COUNT_VARIANTS / 8 == 1;
	}

	/** Upward part of the test flight: away from the event and clearly up. */
	static final String FLY_OFFSET = "(0,0,3)";

	private final boolean testFly;

	public EventReactionGenerator() {
		this(false);
	}

	/**
	 * @param testFly true for the test rules: the fearful style flies away from the event and up
	 *                instead of sneaking (concept ERD X2, test T1); to undo, generate again without it
	 */
	public EventReactionGenerator(boolean testFly) {
		this.testFly = testFly;
	}

	public boolean isTestFly() {
		return testFly;
	}

	/** Removes all rules of the store and writes one rule for every family and reaction type that reacts. */
	public Result generate(EventReactionStore store) {
		int countRules = 0;
		int countEntries = 0;
		int countEmpty = 0;

		store.clear();
		for (EventReactionFamily family : EventReactionFamily.values()) {
			for (EventType eventType : family.getEventTypes()) {
				for (int reactionType = 0; reactionType < COUNT_REACTION_TYPES; reactionType++) {
					JsonEventReactionDescription rule = buildRule(family, eventType, reactionType);
					if (rule == null) {
						countEmpty++;
						continue;
					}
					store.insert(eventType.getIndex(), reactionType, rule.toString());
					countRules++;
					countEntries += rule.entrys.size();
				}
			}
		}
		return new Result(countRules, countEntries, countEmpty);
	}

	/** @return the rule of the pair, null if this reaction type does not react to the family */
	public JsonEventReactionDescription buildRule(EventReactionFamily family, EventType eventType, int reactionType) {
		List<EventReactionDescriptionEntry> entries = (family == EventReactionFamily.creatureInSight)
				? sightEntries(reactionType, eventType) : entries(family, reactionType, testFly);
		if (entries.isEmpty()) return null;

		JsonEventReactionDescription rule = new JsonEventReactionDescription();
		rule.eventType = eventType.name();
		rule.reactionType = reactionType;
		rule.entrys = entries;
		return rule;
	}

	static List<EventReactionDescriptionEntry> entries(EventReactionFamily family, int reactionType) {
		return entries(family, reactionType, false);
	}

	static List<EventReactionDescriptionEntry> entries(EventReactionFamily family, int reactionType, boolean testFly) {
		if (family == EventReactionFamily.creatureInSight) return sightEntries(reactionType);

		List<EventReactionDescriptionEntry> entries = new ArrayList<EventReactionDescriptionEntry>();

		if (reactionType >= FIRST_FORMER_TYPE) {
			entries.add(formerLook(family));
			entries.add(formerHand(family));
			return entries;
		}

		Style style = styleOf(reactionType);
		int c = conditionOf(reactionType);
		boolean longer = isLong(reactionType);

		if (style == Style.indifferent) {
			// no own action; with fallback it reacts as an observer when its condition does not hold
			if (hasFallback(reactionType)) {
				entries.add(action(Style.observer, family, reactionType, longer, OPPOSITE_CONDITIONS[c], testFly));
			}
			return entries;
		}

		entries.add(action(style, family, reactionType, longer, CONDITIONS[c], testFly));
		if (hasFallback(reactionType)) {
			entries.add(action(style.fallback(), family, reactionType, longer, OPPOSITE_CONDITIONS[c], testFly));
		}
		return entries;
	}

	/** The action of a style for a family (table 4.1), with the values of table 4.3. */
	static EventReactionDescriptionEntry action(Style style, EventReactionFamily family, int reactionType, boolean longer,
			String condition) {
		return action(style, family, reactionType, longer, condition, false);
	}

	static EventReactionDescriptionEntry action(Style style, EventReactionFamily family, int reactionType, boolean longer,
			String condition, boolean testFly) {
		switch (style) {
		case observer:
			return entry(condition, ActionType.examine, ActionMode.look, 60, "<MX+N>8;0.015;0</MX+N>", 5000, longer, CAUSER, null);
		case toucher:
			return entry(condition, ActionType.touch, ActionMode.hand, 58, "<MX+N>8;0.013;23</MX+N>", 2000, longer, CAUSER, null);
		case fearful:
			if (testFly) {
				return entry(condition, ActionType.move, ActionMode.fly, 50, "<MX+N>8;0.015;23</MX+N>", 2000, longer, null,
						flyAwayFromEvent(reactionType));
			}
			return entry(condition, ActionType.move, ActionMode.sneak, 50, "<MX+N>8;0.015;23</MX+N>", 2000, longer, null,
					awayFromEvent(reactionType));
		case turningAway:
			return entry(condition, ActionType.move, ActionMode.walk, 50, "<MX+N>8;0.015;23</MX+N>", 5000, longer, null,
					awayFromEvent(reactionType));
		case echo:
			return entry(condition, ActionType.say, echoMode(family), 70, "<MX+N>8;0.03;0</MX+N>", 1000, longer, null, null);
		case brawler:
			if (longer) {
				// the club: one blow, not stretched (mehrere Schläge sind mehrere Aktionen)
				return entry(condition, ActionType.useWeapon, ActionMode.weaponClub, 62, "<MX+N>8;0.015;0</MX+N>", 1000, false,
						CAUSER, null);
			}
			return entry(condition, ActionType.punch, ActionMode.punchRightFistStraight, 62, "<MX+N>8;0.001;0</MX+N>", 2000, false,
					CAUSER, null);
		default:
			throw new IllegalArgumentException(style + " has no action");
		}
	}

	/**
	 * A being in sight (animal plan E2.4, 2026-12-22), one chain: first the hunter, then the prey, then (e = 1) a look
	 * at the one seen. The former types only look.
	 * <table>
	 * <tr><th>style</th><th>hunter (threat)</th><th>prey (preyValue)</th></tr>
	 * <tr><td>observer</td><td>look</td><td>look</td></tr>
	 * <tr><td>toucher, brawler</td><td>flee (run away)</td><td>chase (run towards)</td></tr>
	 * <tr><td>fearful</td><td>flee</td><td>–</td></tr>
	 * <tr><td>turningAway</td><td>walk away</td><td>–</td></tr>
	 * <tr><td>echo</td><td>warning call (scream)</td><td>–</td></tr>
	 * <tr><td>indifferent</td><td>freeze (nothing)</td><td>–</td></tr>
	 * </table>
	 */
	static List<EventReactionDescriptionEntry> sightEntries(int reactionType) {
		List<EventReactionDescriptionEntry> entries = new ArrayList<EventReactionDescriptionEntry>();
		if (reactionType >= FIRST_FORMER_TYPE) {
			entries.add(look(SEEN_CONDITION, false));
			return entries;
		}
		Style style = styleOf(reactionType);
		int c = conditionOf(reactionType);
		boolean longer = isLong(reactionType);

		switch (style) {
		case observer:
			entries.add(look(THREAT_CONDITIONS[c], longer));
			entries.add(look(PREY_LOOK_CONDITION, longer));
			break;
		case toucher:
		case brawler:
			entries.add(flee(THREAT_CONDITIONS[c], reactionType, longer));
			entries.add(chase(PREY_CONDITIONS[c], reactionType, longer));
			break;
		case fearful:
			entries.add(flee(THREAT_CONDITIONS[c], reactionType, longer));
			break;
		case turningAway:
			entries.add(immediate(entry(THREAT_CONDITIONS[c], ActionType.move, ActionMode.walk, 70, "<MX+N>8;0.015;23</MX+N>",
					5000, longer, null, awayFromEvent(reactionType))));
			break;
		case echo:
			entries.add(immediate(entry(THREAT_CONDITIONS[c], ActionType.say, ActionMode.sayScream, 75, "<MX+N>8;0.03;0</MX+N>",
					1000, longer, null, null)));
			break;
		default:
			// indifferent: freezes, no action of its own
			break;
		}
		if (hasFallback(reactionType)) entries.add(look(SEEN_CONDITION, longer));
		return entries;
	}

	/**
	 * A being in sight with free food (animal plan E3.4, 2026-12-25): the entries of sightEntries, and for the two
	 * events of existing the food: seen within 5 m it walks there, within 1 m it takes it (an animal into the mouth,
	 * a human into the hand). The food comes after the hunter (fleeing goes first) and before the rest. A thing does
	 * not move, so the events of moving have no food.
	 */
	static List<EventReactionDescriptionEntry> sightEntries(int reactionType, EventType eventType) {
		List<EventReactionDescriptionEntry> entries = sightEntries(reactionType);
		EventReactionDescriptionEntry food = foodEntry(reactionType, eventType);
		if (food == null) return entries;
		entries.add(hasThreatEntry(reactionType) ? 1 : 0, food);
		return entries;
	}

	/** @return whether sightEntries begins with the entry for a hunter (every style but indifferent, not the former) */
	private static boolean hasThreatEntry(int reactionType) {
		return reactionType < FIRST_FORMER_TYPE && styleOf(reactionType) != Style.indifferent;
	}

	/** @return the entry for free food at that event, null for the events of moving */
	static EventReactionDescriptionEntry foodEntry(int reactionType, EventType eventType) {
		String condition = FOOD_CONDITIONS[reactionType < FIRST_FORMER_TYPE ? conditionOf(reactionType) : 1];
		boolean longer = reactionType < FIRST_FORMER_TYPE && isLong(reactionType);
		if (eventType == EventType.percipientExistsDistance5000) {
			return entry(condition, ActionType.move, ActionMode.walk, 55, "<MX+N>8;0.015;23</MX+N>", 5000, longer, null,
					towardsEvent(reactionType));
		}
		if (eventType == EventType.percipientExistsDistance1000) {
			EventReactionDescriptionEntry take = entry(condition, ActionType.equip, ActionMode.takeItem, 57,
					"<MX+N>8;0.015;0</MX+N>", 1000, false, null, null);
			take.item = CAUSER;
			return immediate(take);
		}
		return null;
	}

	private static EventReactionDescriptionEntry look(String condition, boolean longer) {
		return entry(condition, ActionType.examine, ActionMode.look, 60, "<MX+N>8;0.015;0</MX+N>", 5000, longer, CAUSER, null);
	}

	/** Flee from a hunter: run away from the event (the place of the one seen), at once. */
	private static EventReactionDescriptionEntry flee(String condition, int reactionType, boolean longer) {
		return immediate(entry(condition, ActionType.move, ActionMode.run, 80, "<MX+N>8;0.015;23</MX+N>", 2000, longer, null,
				awayFromEvent(reactionType)));
	}

	/** Chase a prey: run towards the event (the place of the one seen), at once. */
	private static EventReactionDescriptionEntry chase(String condition, int reactionType, boolean longer) {
		return immediate(entry(condition, ActionType.move, ActionMode.run, 65, "<MX+N>8;0.015;23</MX+N>", 2000, longer, null,
				towardsEvent(reactionType)));
	}

	/** The echo answers in the manner of the family: scream to a scream, whisper to a whisper. */
	static ActionMode echoMode(EventReactionFamily family) {
		switch (family) {
		case screamHeard: return ActionMode.sayScream;
		case whisperHeard: return ActionMode.sayWhisper;
		case touched: return ActionMode.sayScream;
		default: return ActionMode.sayNormal; // sayHeard, lookedAt
		}
	}

	/** Look as before (mood 2000..5500); for the scream with the loudness as before. */
	static EventReactionDescriptionEntry formerLook(EventReactionFamily family) {
		String condition = (family == EventReactionFamily.screamHeard ? LOUDNESS + " > 50 & " : "") + "mood >= 2000 & mood < 5500";
		return entry(condition, ActionType.examine, ActionMode.look, 60, "<Const>1</Const>", 5000, false, CAUSER, null);
	}

	/** Else hand as before (mood 1000..6500), now with the causer as target. */
	static EventReactionDescriptionEntry formerHand(EventReactionFamily family) {
		String condition = (family == EventReactionFamily.screamHeard ? LOUDNESS + " > 30 & " : "") + "mood >= 1000 & mood < 6500";
		return entry(condition, ActionType.touch, ActionMode.hand, 58, "<MX+N>8;0.013;23</MX+N>", 2000, false, CAUSER, null);
	}

	/**
	 * Away from the event, horizontally, length 5 (concept ERD X2): the tag ActionDir with the fixed direction
	 * of the type as fallback, for when the event gives no direction (same place, no position).
	 */
	static String awayFromEvent(int reactionType) {
		return String.format(Locale.ROOT, "<ActionDir>%.0f;0;(0,0,0);%s</ActionDir>", -DIRECTION_LENGTH, direction(reactionType));
	}

	/** Towards the event, horizontally, length 5 (E2.4, chasing), with the fixed direction of the type as fallback. */
	static String towardsEvent(int reactionType) {
		return String.format(Locale.ROOT, "<ActionDir>%.0f;0;(0,0,0);%s</ActionDir>", DIRECTION_LENGTH, direction(reactionType));
	}

	/**
	 * Test flight (T1): away from the event in space (kz = 1) and up by FLY_OFFSET; the fallback
	 * is the fixed direction of the type, the offset comes on top of it as well.
	 */
	static String flyAwayFromEvent(int reactionType) {
		return String.format(Locale.ROOT, "<ActionDir>%.0f;1;%s;%s</ActionDir>", -DIRECTION_LENGTH, FLY_OFFSET,
				direction(reactionType));
	}

	/** @return the fixed direction of a reaction type: angle t × 360° / 116, length 5, two decimals */
	static String direction(int reactionType) {
		double angle = Math.toRadians(reactionType * 360.0 / COUNT_REACTION_TYPES);
		// + 0.0 turns -0.0 into 0.0
		double x = Math.round(DIRECTION_LENGTH * Math.cos(angle) * 100) / 100.0 + 0.0;
		double y = Math.round(DIRECTION_LENGTH * Math.sin(angle) * 100) / 100.0 + 0.0;
		return String.format(Locale.ROOT, "(%.2f,%.2f,0)", x, y);
	}

	private static EventReactionDescriptionEntry entry(String conditions, ActionType actionType, ActionMode actionMode,
			int priority, String intensity, int duration, boolean longer, String target, String direction) {
		EventReactionDescriptionEntry entry = new EventReactionDescriptionEntry();
		entry.conditions = conditions;
		entry.actionType = constant(Integer.toString(actionType.getIndex()));
		entry.actionMode = constant(Integer.toString(actionMode.getIndex()));
		entry.minTime = nowPlus(MIN_TIME_REACTION);
		entry.maxTime = nowPlus(MAX_TIME_REACTION);
		entry.priority = constant(Integer.toString(priority));
		entry.intensity = intensity;
		entry.duration = constant(Integer.toString(longer ? duration * LONG_FACTOR : duration));
		if (target != null) entry.target = target;
		if (direction != null) entry.direction = direction;
		return entry;
	}

	/** A reaction that may start at once (minTime 0) and must start within 3 s. */
	static EventReactionDescriptionEntry immediate(EventReactionDescriptionEntry entry) {
		entry.minTime = nowPlus(MIN_TIME_IMMEDIATE);
		entry.maxTime = nowPlus(MAX_TIME_IMMEDIATE);
		return entry;
	}

	private static String nowPlus(int milliseconds) {
		return "<Now+N>" + milliseconds + "</Now+N>";
	}

	private static String constant(String value) {
		return "<Const>" + value + "</Const>";
	}
}
