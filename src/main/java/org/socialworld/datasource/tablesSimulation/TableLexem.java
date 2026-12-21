/*
 * Social World
 * Copyright (C) 2023  Mathias Sikos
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
package org.socialworld.datasource.tablesSimulation;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import io.github.classgraph.ScanResult;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;

import org.socialworld.datasource.mariaDB.Table;
import org.socialworld.objects.statics.GetLexemIDHigherPartFromMapping;
import org.socialworld.objects.statics.GetLexemIDLowerPartFromMapping;
import org.socialworld.Constants;
import org.socialworld.attributes.properties.Colour;
import org.socialworld.attributes.properties.Brightness;
import org.socialworld.attributes.properties.Gloss;
import org.socialworld.attributes.properties.Hardness;
import org.socialworld.attributes.properties.IEnumProperty;
import org.socialworld.attributes.properties.Smell;
import org.socialworld.attributes.properties.Smoothness;
import org.socialworld.attributes.properties.Sound;
import org.socialworld.attributes.properties.Temperature;
import org.socialworld.attributes.properties.Wetness;
import org.socialworld.attributes.properties.Material;
import org.socialworld.attributes.properties.Nutrient;
import org.socialworld.attributes.properties.Taste;
import org.socialworld.conversation.Lexem;
import org.socialworld.conversation.Relation;
import org.socialworld.conversation.Word_Type;
import org.socialworld.objects.statics.GroupingLevelWords;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.GroupingPraefix;

public class TableLexem extends Table {

	public final  String 	ALL_COLUMNS 		=	" lexem_id, subjectable, type ";
	public final  int 		SELECT_ALL_COLUMNS 	= 1;
	
	int lexem_id[];
	int type[];
	int subjectable[];
	
	@Override
	protected String getTableName() {
		return "sw_lexem";
	}

	@Override
	protected String getSelectList(int selectList) {
		switch (selectList) {
		case SELECT_ALL_COLUMNS:
			return  ALL_COLUMNS;
		default:
			return ALL_COLUMNS;
		}
	}

	@Override
	public void select(String statement) {
		ResultSet rs;
		
		rs = connection.executeQuery(statement);
		
		
		switch (selectList) {
		
		case SELECT_ALL_COLUMNS:
			selectAllColumns(rs);

			break;
		default:
			selectAllColumns(rs);
		}
		setPK1(lexem_id);

	}

	public void insert(int lexem_id,  int subjectable,  int type) {
		String statement;
			
		if (lexem_id > 0) {
	

			statement 	= "INSERT INTO sw_lexem (lexem_id, subjectable, type) VALUES (" + 
					lexem_id +  ", " + subjectable + ", " + type  + ")";
			
			insert(statement);
		}
	}

	public void delete(int lexem_id) {
		String statement;
			
		if (lexem_id > 0) {
	
			statement 	= "DELETE FROM sw_lexem WHERE lexem_id = " + lexem_id  ;
			
			delete(statement);
		}
	}	
	
	private void selectAllColumns(ResultSet rs) {
		int row = 0;
		lexem_id = new int[rowCount];
		subjectable = new int[rowCount];
		type = new int[rowCount];

		try {
			while (rs.next()) {
				
				lexem_id[row] = rs.getInt(1);
				subjectable[row] = rs.getInt(2);
				type[row] = rs.getInt(3);
				
				row++;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
			return;
		}

	}	
	
	public int getLexemID(int index) {
		return lexem_id[index];
	}


	public int getSubjectable(int index) {
		return subjectable[index];
	}
	
	public int getType(int index) {
		return type[index];
	}	
	
	public void fillTableForRelations() {

		String statement;
		int wordTypeVerb = Word_Type.infinitive.getIndex();
		
		statement 	= "DELETE FROM sw_relation";
		delete(statement);
		statement 	= "DELETE FROM sw_word WHERE " +
				" lexem_id >= " + 	Relation.nothing.getLexemID() +  
				" and lexem_id < " + (Relation.nothing.getLexemID() + Lexem.LEXEMID_RANGE_RELATION);
		delete(statement);
		statement 	= "DELETE FROM sw_lexem WHERE " +
				" lexem_id >= " + 	Relation.nothing.getLexemID() +  
				" and lexem_id < " + (Relation.nothing.getLexemID() + Lexem.LEXEMID_RANGE_RELATION);
		delete(statement);
		for(Relation relation : Relation.values()) {
			insert(relation.getLexemID(),  0,  wordTypeVerb);
		}
	}
	
	public void fillTableForEnumProperties() {

		String statement;
		int wordTypeAdjective = Word_Type.adjective.getIndex();
		
		// Colour
		statement 	= "DELETE FROM sw_word WHERE " +
				" lexem_id >= " + 	Colour.nothing.getLexemID() +  
				" and lexem_id < " + (Colour.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		statement 	= "DELETE FROM sw_lexem WHERE " +
				" lexem_id >= " + 	Colour.nothing.getLexemID() +  
				" and lexem_id < " + (Colour.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		for(Colour prop : Colour.values()) {
			insert(prop.getLexemID(),  0,  wordTypeAdjective);
		}

		// Material
		statement 	= "DELETE FROM sw_word WHERE " +
				" lexem_id >= " + 	Material.nothing.getLexemID() +  
				" and lexem_id < " + (Material.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		statement 	= "DELETE FROM sw_lexem WHERE " +
				" lexem_id >= " + 	Material.nothing.getLexemID() +  
				" and lexem_id < " + (Material.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		for(Material prop : Material.values()) {
			insert(prop.getLexemID(),  0,  wordTypeAdjective);
		}

		// Nutrient
		statement 	= "DELETE FROM sw_word WHERE " +
				" lexem_id >= " + 	Nutrient.nothing.getLexemID() +  
				" and lexem_id < " + (Nutrient.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		statement 	= "DELETE FROM sw_lexem WHERE " +
				" lexem_id >= " + 	Nutrient.nothing.getLexemID() +  
				" and lexem_id < " + (Nutrient.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		for(Nutrient prop : Nutrient.values()) {
			insert(prop.getLexemID(),  0,  wordTypeAdjective);
		}

		// Taste
		statement 	= "DELETE FROM sw_word WHERE " +
				" lexem_id >= " + 	Taste.nothing.getLexemID() +  
				" and lexem_id < " + (Taste.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		statement 	= "DELETE FROM sw_lexem WHERE " +
				" lexem_id >= " + 	Taste.nothing.getLexemID() +  
				" and lexem_id < " + (Taste.nothing.getLexemID() + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete(statement);
		for(Taste prop : Taste.values()) {
			insert(prop.getLexemID(),  0,  wordTypeAdjective);
		}

		// the features of the appearance (appearance and features concept A6, build plan B1.5, 2026-12-08),
		// each in its own range like the properties above
		for (IEnumProperty[] values : new IEnumProperty[][] {
				Gloss.values(),
				Brightness.values(),
				Wetness.values(),
				Smoothness.values(),
				Hardness.values(),
				Temperature.values(),
				Sound.values(),
				Smell.values()}) {
			fillTableForFeature(values, wordTypeAdjective);
		}

	}

	private void fillTableForFeature(IEnumProperty[] values, int wordTypeAdjective) {
		int first = values[0].getLexemID();
		String range = " lexem_id >= " + first + " and lexem_id < " + (first + Lexem.LEXEMID_RANGE_PROPERTIES_1);
		delete("DELETE FROM sw_word WHERE " + range);
		delete("DELETE FROM sw_lexem WHERE " + range);
		for (IEnumProperty prop : values) {
			insert(prop.getLexemID(),  0,  wordTypeAdjective);
		}
	}
	
	public void fillTableForSimObjects() {
		
		String statement;
		int wordTypeNoun = Word_Type.noun.getIndex();
		
		statement 	= "DELETE FROM sw_word WHERE " +
				" lexem_id >= " + Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ +  
				" and lexem_id < " + (2 *  Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ );
		delete(statement);
		statement 	= "DELETE FROM sw_lexem WHERE " +
				" lexem_id >= " + Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ +  
				" and lexem_id < " + (2 *  Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ );
		delete(statement);

		
 		System.out.println("-------------------------------");
	
		try (ScanResult result = new ClassGraph().enableClassInfo().enableAnnotationInfo().scan()) {
//			  .whitelistPackages(getClass().getPackage().getName()).scan()) {
				    
					String className;
					
				    ClassInfoList classInfos = result.getSubclasses("org.socialworld.objects.SimulationObject");
				     	classInfos = classInfos.getStandardClasses();
				     	List<Class<?>> list = classInfos.loadClasses();
				     	for (Class<?> simObjClass : list) {
				     		
				     		className = simObjClass.getName();
				     		System.out.print(className);
				     		
				     		int lexemIdLowerValue = GetLexemIDLowerPartFromMapping.getForClassName(className);
				     		if (lexemIdLowerValue == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
					     		System.out.println(" --> ignore");
				     			continue;
				     		}
				     				
				      		int lexemIdHigherValue = GetLexemIDHigherPartFromMapping.getForClassName(className);
				     		if (lexemIdHigherValue == Constants.MAPPING_NO_ENTRY_FOR_KEY) {
					     		System.out.println(" --> ignore");
				     			continue;
				     		}
		
						    int lexemID = Lexem.OFFSET_LEXEMID_NOUN_SIMOBJ + lexemIdHigherValue * GroupingPraefix.RANGE_FOR_LOWER_VALUE + lexemIdLowerValue;
				     		System.out.println(" : " + lexemID);

				     		// ignore if both id parts are 0
				      		if (lexemIdHigherValue  == GroupingNumber.LEXEMID_LOWERVALUE_IGNORE &&
				      				lexemIdLowerValue == GroupingNumber.LEXEMID_LOWERVALUE_IGNORE) continue;

							insert(lexemID,  1,  wordTypeNoun);

				     	}
				}		
		
		

		// lexems for the levels of the grouping (groups, orders) that have no class of their own
		for (GroupingLevelWords.Entry level : GroupingLevelWords.getAll()) {
			System.out.println("grouping level " + level.getWord() + " : " + level.getLexemID());
			insert(level.getLexemID(),  1,  wordTypeNoun);
		}
	}

}