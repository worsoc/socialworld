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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.objects.grouping.GroupingClasses;

/**
 * All paths a perception can use, per subject. The paths come from the meta information
 * of the simulation classes and are generated once, when a subject is asked for the first time.
 */
public final class PerceptionPathCatalog {

	private static final String PRAEFIX_GROUPING_CONSTANT = "GROUPING_NUMBER_";

	private final PerceptionGeneration generation = new PerceptionGeneration();
	private final Map<String, List<PerceptionPath>> pathsPerSubject = new HashMap<String, List<PerceptionPath>>();
	private final Map<Integer, String> groupNames = readGroupNames();

	/**
	 * @param subjectValueName for example Value.VALUE_BY_NAME_EVENT_CAUSER
	 */
	public List<PerceptionPath> find(String subjectValueName, PerceptionPathFilter filter) {

		List<PerceptionPath> result = new ArrayList<PerceptionPath>();
		for (PerceptionPath path : getPaths(subjectValueName)) {
			if (filter.matches(path)) {
				result.add(path);
			}
		}
		return result;
	}

	public boolean contains(String subjectValueName, PerceptionPath path) {
		return getPaths(subjectValueName).contains(path);
	}

	/**
	 * Only the groupings that really have paths: choosing another one would show an empty list.
	 *
	 * @return the grouping numbers in the order of the catalog
	 */
	public List<Integer> getSubjectGroups(String subjectValueName) {

		Set<Integer> groups = new LinkedHashSet<Integer>();
		for (PerceptionPath path : getPaths(subjectValueName)) {
			groups.add(path.getSubjectGroup());
		}
		return new ArrayList<Integer>(groups);
	}

	/**
	 * @return for example ALL_ANIMALS, or the number if the grouping has no name
	 */
	public String getGroupName(int groupingNumber) {
		String name = groupNames.get(groupingNumber);
		return name != null ? name : Integer.toString(groupingNumber);
	}

	private List<PerceptionPath> getPaths(String subjectValueName) {
		return pathsPerSubject.computeIfAbsent(subjectValueName, this::generate);
	}

	private List<PerceptionPath> generate(String subjectValueName) {
		List<PerceptionPath> paths = new ArrayList<PerceptionPath>();
		paths.addAll(generation.generateAllValuePaths(subjectValueName));
		List<PerceptionPath> properties = generation.generateAllPropertyPaths(subjectValueName);
		for (PerceptionPath path : properties) {
			if (path.getCriterion() != MATERIAL) paths.add(path);
		}
		paths.addAll(interpretationsOf(properties));
		return Collections.unmodifiableList(paths);
	}

	/** the criterion material: not read by the perception, but interpreted (M12b) */
	static final int MATERIAL = KnowledgeFact_Criterion.material.getIndex();
	private static final String APPEARANCE_STEP = "GETProp(stateAppearance)";
	private static final String INTERPRETED_LABEL = "material";

	/**
	 * The interpretations of the material (concept appearance and features 7c.3, M12b, build plan M11 N11): every
	 * thing that shows a feature can be interpreted; its path is the path of the feature cut before
	 * GETProp(stateAppearance), without doubles. The value name ends on "material" instead of the feature.
	 */
	static List<PerceptionPath> interpretationsOf(List<PerceptionPath> properties) {
		Map<List<String>, PerceptionPath> byThing = new LinkedHashMap<List<String>, PerceptionPath>();
		for (PerceptionPath path : properties) {
			int cut = path.getSteps().indexOf(APPEARANCE_STEP);
			if (cut < 2) continue;	// the thing needs a subject before it
			List<String> toThing = path.getSteps().subList(0, cut);
			if (byThing.containsKey(toThing)) continue;
			byThing.put(new ArrayList<String>(toThing),
					PerceptionPath.interpretation(MATERIAL, labelOf(path.getValueName()), toThing));
		}
		return new ArrayList<PerceptionPath>(byThing.values());
	}

	/** "inventory_cap.SOGN_184549375.mainGloss" gives "inventory_cap.SOGN_184549375.material" */
	static String labelOf(String featureLabel) {
		if (featureLabel == null || featureLabel.isEmpty()) return INTERPRETED_LABEL;
		int dot = featureLabel.lastIndexOf('.');
		return (dot < 0) ? INTERPRETED_LABEL : featureLabel.substring(0, dot + 1) + INTERPRETED_LABEL;
	}

	private static Map<Integer, String> readGroupNames() {

		Map<Integer, String> names = new HashMap<Integer, String>();
		// since animal plan C3 (2026-12-21) the constants are spread over the classes of objects.grouping
		for (Class<?> groupingClass : GroupingClasses.CLASSES) {
			for (Field field : groupingClass.getFields()) {
				if (Modifier.isStatic(field.getModifiers()) && field.getType() == int.class
						&& field.getName().startsWith(PRAEFIX_GROUPING_CONSTANT)) {
					try {
						names.putIfAbsent(field.getInt(null), field.getName().substring(PRAEFIX_GROUPING_CONSTANT.length()));
					} catch (IllegalAccessException e) {
						throw new IllegalStateException(e);
					}
				}
			}
		}
		return names;
	}
}
