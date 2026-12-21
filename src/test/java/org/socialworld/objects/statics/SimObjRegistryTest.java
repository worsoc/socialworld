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
package org.socialworld.objects.statics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.socialworld.Constants;
import org.socialworld.objects.enums.EnumBaseSimObj;
import org.socialworld.objects.enums.EnumBird;
import org.socialworld.objects.enums.EnumMammal;
import org.socialworld.objects.grouping.GroupingNumber;

/**
 * The register of the classes of simulation objects (animal plan C4, 2026-12-21): one search over the families
 * instead of four chains in the classes Get... . Before it went in, a probe compared all 188 class names (with
 * empty, null and unknown ones) against the old chains: no difference.
 */
class SimObjRegistryTest {

	/** every value of every family enum (except ignore) is found in its own family with itself as key */
	@Test
	void everyEnumValue_isFoundInItsOwnFamily() throws Exception {
		List<String> problems = new ArrayList<String>();
		int count = 0;
		for (SimObjRegistry.Family family : SimObjRegistry.Family.values()) {
			for (Enum<?> value : family.getEnumClass().getEnumConstants()) {
				if (value.name().equals("ignore")) continue;
				java.lang.reflect.Field field = value.getClass().getDeclaredField("className");
				field.setAccessible(true);
				String className = (String) field.get(value);
				count++;
				SimObjRegistry.Entry entry = SimObjRegistry.find(className);
				if (entry == null || entry.getFamily() != family || entry.getKey() != value)
					problems.add(family + "." + value.name() + " (" + className + ")");
			}
		}
		assertThat(count).isGreaterThan(150);
		assertThat(problems).isEmpty();
	}

	@Test
	void unknownNames_giveTheOldAnswers() {
		assertThat(SimObjRegistry.find(null)).isNull();
		assertThat(SimObjRegistry.find("ignore")).isNull();
		assertThat(SimObjRegistry.find("org.socialworld.Nothing")).isNull();
		assertThat(GetEnumSimObjForClassName.getForClassName("org.socialworld.Nothing")).isNull();
		assertThat(GetLexemIDHigherPartFromMapping.getForClassName("org.socialworld.Nothing")).isEqualTo(Constants.MAPPING_NO_ENTRY_FOR_KEY);
		assertThat(GetLexemIDLowerPartFromMapping.getForClassName("org.socialworld.Nothing")).isEqualTo(Constants.MAPPING_NO_ENTRY_FOR_KEY);
		assertThat(GetWordStringFromMapping.getForClassName("org.socialworld.Nothing")).isEqualTo("");
	}

	/** a species takes the higher value of its family, a class of the base enum its own and lower value 0 */
	@Test
	void theLexemParts_comeFromTheFamily() {
		String stork = "org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork";
		SimObjRegistry.Entry entry = SimObjRegistry.find(stork);
		assertThat(entry.getFamily()).isEqualTo(SimObjRegistry.Family.BIRD);
		assertThat(entry.getKey()).isEqualTo(EnumBird.getName(stork));
		assertThat(entry.getLexemIdHigherPart()).isEqualTo((int) Mapping_Base2LexemIDHigherPart.getInstance().get(EnumBaseSimObj.Bird));
		assertThat(entry.getLexemIdLowerPart()).isEqualTo((int) Mapping_Bird2LexemIDLowerPart.getInstance().get(EnumBird.getName(stork)));
		assertThat(entry.getWord()).isEqualTo("stork");

		String mammal = "org.socialworld.objects.concrete.animals.Mammal";
		SimObjRegistry.Entry base = SimObjRegistry.find(mammal);
		assertThat(base.getFamily()).isEqualTo(SimObjRegistry.Family.BASE);
		assertThat(base.getKey()).isEqualTo(EnumBaseSimObj.Mammal);
		assertThat(base.getLexemIdHigherPart()).isEqualTo((int) Mapping_Base2LexemIDHigherPart.getInstance().get(EnumBaseSimObj.Mammal));
		assertThat(base.getLexemIdLowerPart()).isEqualTo(GroupingNumber.LEXEMID_LOWERVALUE_IGNORE);
		assertThat(EnumMammal.getName(mammal)).isEqualTo(EnumMammal.ignore);
	}

	/** the second question for the same name gives the same entry (it is kept) */
	@Test
	void theAnswer_isKept() {
		String stork = "org.socialworld.objects.concrete.animals.birds.aequorlithornithes.Stork";
		assertThat(SimObjRegistry.find(stork)).isSameAs(SimObjRegistry.find(stork));
	}
}
