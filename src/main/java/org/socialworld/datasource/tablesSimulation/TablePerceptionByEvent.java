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
package org.socialworld.datasource.tablesSimulation;

/**
 * The perception type per object and event type, new for the save concept (step 2, 2026-11-29); reading, writing
 * and the event types in TableTypesByEvent.
 */
public class TablePerceptionByEvent extends TableTypesByEvent {

	public final  String 	ALL_COLUMNS 		=	"  id, eventType, perceptionType ";

	@Override
	protected String getTableName() {
		return "sw_perceptionbyevent";
	}

	@Override
	protected String getTypeColumn() {
		return "perceptionType";
	}
}
