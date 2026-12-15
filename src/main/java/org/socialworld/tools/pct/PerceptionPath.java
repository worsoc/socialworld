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
package org.socialworld.tools.pct;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One way to read something from the subject of a perception:
 * a value, or a value that belongs to a knowledge fact criterion (a property).
 */
public final class PerceptionPath {

	public static final int NO_CRITERION = -1;
	public static final int NO_SUBJECT_GROUP = -1;

	private static final Pattern SUBJECT_GROUP = Pattern.compile("#IsElem\\((\\d+)\\)");

	private final int criterion;
	private final String valueName;
	private final String resultType;
	private final List<String> steps;
	// an interpretation of the criterion (concept appearance and features 7b.2, M12b): the path ends at the thing
	private final boolean interpretation;

	PerceptionPath(int criterion, String valueName, String resultType, List<String> steps) {
		this(criterion, valueName, resultType, steps, false);
	}

	private PerceptionPath(int criterion, String valueName, String resultType, List<String> steps, boolean interpretation) {
		this.criterion = criterion;
		this.valueName = valueName;
		this.resultType = resultType;
		this.steps = Collections.unmodifiableList(new ArrayList<String>(steps));
		this.interpretation = interpretation;
	}

	/** An interpretation of the criterion whose path ends at the thing (build plan M11 N11). */
	static PerceptionPath interpretation(int criterion, String valueName, List<String> steps) {
		return new PerceptionPath(criterion, valueName, "", steps, true);
	}

	/** @return true for a criterion read by the path, false for a value and for an interpretation */
	public boolean isProperty() {
		return criterion != NO_CRITERION && !interpretation;
	}

	/** @return true if the path gives knowledge of a criterion: read (property) or interpreted */
	public boolean hasCriterion() {
		return criterion != NO_CRITERION;
	}

	/** @return true if the criterion is concluded from the thing at the end of the path (category interpretation) */
	public boolean isInterpretation() {
		return interpretation;
	}

	public int getCriterion() {
		return criterion;
	}

	public String getValueName() {
		return valueName;
	}

	/**
	 * The grouping the subject has to belong to, or NO_SUBJECT_GROUP if the path does not check it.
	 */
	public int getSubjectGroup() {
		if (steps.size() < 2) return NO_SUBJECT_GROUP;

		Matcher matcher = SUBJECT_GROUP.matcher(steps.get(1));
		return matcher.find() ? Integer.parseInt(matcher.group(1)) : NO_SUBJECT_GROUP;
	}

	/**
	 * The class at the end of a value path, for example SWType_31 or StateAppearance.
	 * Empty for a property, whose type is implicit.
	 */
	public String getResultType() {
		return resultType;
	}

	public List<String> getSteps() {
		return steps;
	}

	@Override
	public boolean equals(Object object) {
		if (!(object instanceof PerceptionPath)) return false;
		PerceptionPath other = (PerceptionPath) object;
		return criterion == other.criterion && interpretation == other.interpretation && valueName.equals(other.valueName)
				&& resultType.equals(other.resultType) && steps.equals(other.steps);
	}

	@Override
	public int hashCode() {
		return Objects.hash(criterion, interpretation, valueName, resultType, steps);
	}

	@Override
	public String toString() {
		return (interpretation ? "interpretation " : "") + criterion + "," + resultType + "," + valueName + ":" + String.join(".", steps);
	}
}
