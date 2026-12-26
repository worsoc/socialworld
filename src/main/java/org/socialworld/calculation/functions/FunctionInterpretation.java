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
package org.socialworld.calculation.functions;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Calculation;
import org.socialworld.calculation.FunctionBase;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.IAccessToken;
import org.socialworld.core.TickRandomCache;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.KnowledgeProperty;
import org.socialworld.knowledge.MaterialEncounter;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.knowledge.MaterialInterpretation;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;

/**
 * The calculation of InterpretExpression (2026-12-26, moved here from its own evaluate, so that Expression.evaluate
 * is final): the interpretation of the material of a thing in a rule of perception (concept appearance and features
 * 7b.2, D1, build plan M11 N9).
 * <ol>
 * <li>arguments 0: the thing (the path of the expression), 1: the percipient (myself)</li>
 * <li>its features: the main colour and the main features of its appearance, only those the senses of the event
 * give (perceivable, 7b.5)</li>
 * <li>the images of the percipient, read with the token of the knowledge expressions</li>
 * <li>MaterialInterpretation compares them (7b.4); r of the percipient in this tick decides a tie</li>
 * <li>the result: the pair material and certainty as a valueList under the value name of the extraction, which
 * KnowledgeProperty turns into an interpreted atom; nothing if nothing is concluded, then no atom comes about</li>
 * </ol>
 */
public class FunctionInterpretation extends FunctionBase {

	private final IAccessToken token;
	private final Set<KnowledgeFact_Criterion> perceivable;
	private final MaterialInterpretation.Parameters parameters;
	private final String valueName;

	/**
	 * @param token       the token of the expression (the knowledge expressions)
	 * @param valueName   the name of the result, with the prefix of the knowledge values
	 * @param perceivable the features the senses of the event give; empty: nothing is interpreted
	 * @param parameters  the tuned numbers
	 */
	public FunctionInterpretation(IAccessToken token, String valueName, Set<KnowledgeFact_Criterion> perceivable,
			MaterialInterpretation.Parameters parameters) {
		this.token = token;
		this.perceivable = (perceivable == null || perceivable.isEmpty()) ? EnumSet.noneOf(KnowledgeFact_Criterion.class)
				: EnumSet.copyOf(perceivable);
		this.parameters = parameters;
		this.valueName = valueName;
	}

	@Override
	public Value calculate(ValueArrayList arguments) {
		if (arguments == null || arguments.size() < 2 || this.parameters == null) return Calculation.getNothing();

		Value thingValue = arguments.get(0);
		Value myselfValue = arguments.get(1);
		if (thingValue == null || !thingValue.isValid() || myselfValue == null || !myselfValue.isValid())
			return Calculation.getNothing();
		SimulationObject thing = getObjectRequester().requestSimulationObject(this.token, thingValue, this);
		SimulationObject myself = getObjectRequester().requestSimulationObject(this.token, myselfValue, this);
		if (!isObject(thing) || !isObject(myself)) return Calculation.getNothing();

		Object images = myself.getProperty(this.token, PropertyName.simobj_materialImages, PropertyName.simobj_materialImages.name())
				.getObject(this.token, Type.simObjProp);
		if (!(images instanceof MaterialImages)) return Calculation.getNothing();

		Map<KnowledgeFact_Criterion, Integer> features = MaterialEncounter.featuresOf(thing, this.token);
		features.keySet().retainAll(this.perceivable);
		double r = TickRandomCache.getInstance().getRandom(myself.getObjectID());

		MaterialInterpretation.Result result = MaterialInterpretation.interpret(features, (MaterialImages) images,
				this.parameters, r);
		if (result.isNone()) return Calculation.getNothing();
		return KnowledgeProperty.interpretationResult(this.valueName, result.material, result.certainty);
	}

	private static boolean isObject(SimulationObject object) {
		return object != null && object != NoSimulationObject.getObjectNothing() && object.isSimulationObject();
	}
}
