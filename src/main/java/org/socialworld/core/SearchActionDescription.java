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
package org.socialworld.core;


import org.socialworld.actions.AbstractAction;
import org.socialworld.actions.ActionMode;
import org.socialworld.actions.ActionNothing;
import org.socialworld.actions.ActionType;

/**
 * It's a description of an action template that is used for searching action
 * elements in action lists. Every object that meets the described search
 * criteria may be found. Every action property has an flag whether the property
 * is a search criteria.
 * 
 * @author Mathias Sikos (MatWorsoc)
 * 
 */
public class SearchActionDescription extends ActionNothing {

	private boolean searchByType = false;
	private boolean searchByMode = false;
	private boolean searchByMinTime = false;
	private boolean searchByMaxTime = false;
	private boolean searchByPriority = false;
	private boolean searchByIntensity = false;
	private boolean searchByDuration = false;
	private boolean searchByRemainedDuration = false;

	/**
	 * A description that finds an action of the same type and mode (routines stage 1, S1.4, finding 1, F1,
	 * 2026-12-25). Before, no search flag was set, so every action matched and setAction put a new action only into
	 * an empty list. Further properties (target, item) are not compared: a second take waits until the first is done.
	 */
	public SearchActionDescription(AbstractAction original) {
		super(original);
		this.searchByType = true;
		this.searchByMode = true;
	}

	/**
	 * @param type
	 *            the type to set
	 */
	@Override
	public void setType(final ActionType type) {
		this.type = type;
		this.searchByType = true;
	}

	/**
	 * @param mode
	 *            the mode to set
	 */
	@Override
	public void setMode(final ActionMode mode) {
		this.mode = mode;
		this.searchByMode = true;
	}

	/**
	 * @param ms
	 *            the minStartMillis to set
	 */
	@Override
	public void setMinStartMillis(final long ms) {
		this.minStartMillis = ms;
		this.searchByMinTime = true;
	}

	/**
	 * @param ms
	 *            the time to set
	 */
	@Override
	public void setMaxStartMillis(final long ms) {
		this.maxStartMillis = ms;
		this.searchByMaxTime = true;
	}

	/**
	 * @param priority
	 *            the priority to set
	 */
	@Override
	public void setPriority(final int priority) {
		this.priority = priority;
		this.searchByPriority = true;
	}



	/**
	 * @param intensity
	 *            the intensity to set
	 */
	@Override
	public void setIntensity(final float intensity) {
		this.intensity = intensity;
		this.searchByIntensity = true;
	}

	/**
	 * @param duration
	 *            the duration to set
	 */
	@Override
	public void setDuration(final int duration) {
		this.duration = duration;
		this.searchByDuration = true;
	}

	/**
	 * @param remainedDuration
	 *            the remainedDuration to set
	 */
	@Override
	public void setRemainedDuration(final int remainedDuration) {
		this.remainedDuration = remainedDuration;
		this.searchByRemainedDuration = true;
	}

	/**
	 * The methods sets the flag, whether an action attribute is used by search
	 * 
	 * @param flag
	 */
	public void setSearchFlag(final ActionDescriptionFlag flag) {
		switch (flag) {
		case searchByType:
			this.searchByType = true;
			break;
		case searchByMode:
			this.searchByMode = true;
			break;
		case searchByMinTime:
			this.searchByMinTime = true;
			break;
		case searchByMaxTime:
			this.searchByMaxTime = true;
			break;
		case searchByPriority:
			this.searchByPriority = true;
			break;
		case searchByIntensity:
			this.searchByIntensity = true;
			break;
		case searchByDuration:
			this.searchByDuration = true;
			break;
		case searchByRemainedDuration:
			this.searchByRemainedDuration = true;
			break;

		case dontSearchByType:
			this.searchByType = false;
			break;
		case dontSearchByMode:
			this.searchByMode = false;
			break;
		case dontSearchByMinTime:
			this.searchByMinTime = false;
			break;
		case dontSearchByMaxTime:
			this.searchByMaxTime = false;
			break;
		case dontSearchByPriority:
			this.searchByPriority = false;
			break;
		case dontSearchByIntensity:
			this.searchByIntensity = false;
			break;
		case dontSearchByDuration:
			this.searchByDuration = false;
			break;
		case dontSearchByRemainedDuration:
			this.searchByRemainedDuration = false;
			break;
		default:
		}
	}

	/**
	 * @return the searchByType
	 */
	public boolean isSearchByType() {
		return this.searchByType;
	}

	/**
	 * @return the searchByMode
	 */
	public boolean isSearchByMode() {
		return this.searchByMode;
	}

	/**
	 * @return the searchByMinTime
	 */
	public boolean isSearchByMinTime() {
		return this.searchByMinTime;
	}

	/**
	 * @return the searchByMaxTime
	 */
	public boolean isSearchByMaxTime() {
		return this.searchByMaxTime;
	}

	/**
	 * @return the searchByPriority
	 */
	public boolean isSearchByPriority() {
		return this.searchByPriority;
	}


	/**
	 * @return the searchByIntensity
	 */
	public boolean isSearchByIntensity() {
		return this.searchByIntensity;
	}

	/**
	 * @return the searchByDuration
	 */
	public boolean isSearchByDuration() {
		return this.searchByDuration;
	}

	/**
	 * @return the searchByRemainedDuration
	 */
	public boolean isSearchByRemainedDuration() {
		return this.searchByRemainedDuration;
	}
}
