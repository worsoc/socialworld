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
package org.socialworld.calculation.expressions;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.socialworld.attributes.PropertyName;
import org.socialworld.calculation.Calculation;
import org.socialworld.calculation.Expression;
import org.socialworld.calculation.Expression_Function;
import org.socialworld.calculation.PropertyUsingAs;
import org.socialworld.calculation.Type;
import org.socialworld.calculation.Value;
import org.socialworld.collections.ValueArrayList;
import org.socialworld.core.TickRandomCache;
import org.socialworld.knowledge.KnowledgeFact_Criterion;
import org.socialworld.knowledge.KnowledgeProperty;
import org.socialworld.knowledge.MaterialEncounter;
import org.socialworld.knowledge.MaterialImages;
import org.socialworld.knowledge.MaterialInterpretation;
import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;

/**
 * The interpretation of the material of a thing in a rule of perception (concept appearance and features 7b.2, D1,
 * build plan M11 N9, 2026-12-15): an extraction with category "interpretation" whose path ends at the thing.
 * <ol>
 * <li>the path gives the thing</li>
 * <li>its features: the main colour and the main features of its appearance, only those the senses of the event
 * give (perceivable, 7b.5)</li>
 * <li>the images of the percipient (myself in the arguments), read with the token of the knowledge expressions</li>
 * <li>MaterialInterpretation compares them (7b.4); r of the percipient in this tick decides a tie</li>
 * <li>the result: the pair material and certainty as a valueList under the value name of the extraction, which
 * KnowledgeProperty turns into an interpreted atom; nothing if nothing is concluded, then no atom comes about</li>
 * </ol>
 */
public class InterpretExpression extends Expression {

	private static final AccessTokenExpressions4Knowledge token = AccessTokenExpressions4Knowledge.getValid();

	private final Expression pathToThing;
	private final Set<KnowledgeFact_Criterion> perceivable;
	private final MaterialInterpretation.Parameters parameters;
	private final String valueName;

	/**
	 * @param pathToThing the path to the thing in dot notation
	 * @param valueName   the name of the result, with the prefix of the knowledge values
	 * @param perceivable the features the senses of the event give; empty: nothing is interpreted
	 * @param parameters  the tuned numbers; null: the expression is not valid
	 */
	public InterpretExpression(String pathToThing, String valueName, Set<KnowledgeFact_Criterion> perceivable,
			MaterialInterpretation.Parameters parameters) {
		super();
		boolean hasPath = pathToThing != null && !pathToThing.isEmpty();
		this.pathToThing = hasPath ? new GetValue(token, PropertyUsingAs.knowledgeProperty, pathToThing, valueName)
				: Nothing.getInstance();
		this.perceivable = (perceivable == null || perceivable.isEmpty()) ? EnumSet.noneOf(KnowledgeFact_Criterion.class)
				: EnumSet.copyOf(perceivable);
		this.parameters = parameters;
		this.valueName = valueName;
		setOperation(Expression_Function.nothing);
		if (parameters != null && hasPath && this.pathToThing.isValid()) setValid();
	}

	@Override
	public Value evaluate(ValueArrayList arguments) {
		if (!isValid() || arguments == null) return Calculation.getNothing();

		Value thingValue = this.pathToThing.evaluate(arguments);
		if (thingValue == null || !thingValue.isValid()) return Calculation.getNothing();
		SimulationObject thing = getObjectRequester().requestSimulationObject(token, thingValue, this);
		SimulationObject myself = getObjectRequester().requestSimulationObject(token,
				arguments.getValue(Value.VALUE_NAME_KNOWLEDGE_SOURCE_MYSELF), this);
		if (!isObject(thing) || !isObject(myself)) return Calculation.getNothing();

		Object images = myself.getProperty(token, PropertyName.simobj_materialImages, PropertyName.simobj_materialImages.name())
				.getObject(token, Type.simObjProp);
		if (!(images instanceof MaterialImages)) return Calculation.getNothing();

		Map<KnowledgeFact_Criterion, Integer> features = MaterialEncounter.featuresOf(thing, token);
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
