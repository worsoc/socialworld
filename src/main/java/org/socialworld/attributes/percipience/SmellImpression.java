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
package org.socialworld.attributes.percipience;

import org.socialworld.calculation.geometry.Vector;

/**
 * What an animal has in the nose (concept food for the animals 3.3a, 2026-12-28): a direction and a strength, held by
 * StateAnimal. It is no knowledge of the source: neither its place nor its distance nor the thing itself is kept, and
 * the direction is blurred already when it is noticed. The object never changes, so it may be handed out as it is.
 */
public final class SmellImpression {

	/** an impression older than this counts no more */
	public static final long LASTS_MS = 2 * 60 * 1000;
	/** the direction is wrong by up to this angle to both sides */
	static final double BLUR = Math.toRadians(45);

	private final double angle;
	private final double strength;
	private final long noticedAt;

	private SmellImpression(double angle, double strength, long noticedAt) {
		this.angle = angle;
		this.strength = strength;
		this.noticedAt = noticedAt;
	}

	/**
	 * The height plays no part.
	 *
	 * @param dx     from the animal to the source, in mm
	 * @param dy     from the animal to the source, in mm
	 * @param reach  how far the smell goes, in mm; the strength falls from 1 at the source to 0 there
	 * @param chance 0 (inclusive) to 1 (exclusive), gives the error of the direction
	 * @return null if nothing is noticed: beyond the reach, or right at the source, where it has no direction
	 */
	public static SmellImpression of(double dx, double dy, double reach, long now, double chance) {
		double distance = Math.hypot(dx, dy);
		if (distance == 0 || !(distance < reach)) return null;
		return new SmellImpression(Math.atan2(dy, dx) + (2 * chance - 1) * BLUR, 1 - distance / reach, now);
	}

	/** @return which one counts at that time: the stronger one, the latest if the old one is over or not stronger */
	public static SmellImpression strongerOf(SmellImpression old, SmellImpression latest, long now) {
		if (latest == null) return old;
		return old == null || old.isOver(now) || latest.strength >= old.strength ? latest : old;
	}

	public boolean isOver(long now) {
		return now - this.noticedAt > LASTS_MS;
	}

	/** @return the horizontal direction with the length 1 */
	public Vector getDirection() {
		return new Vector((float) Math.cos(this.angle), (float) Math.sin(this.angle), 0);
	}
}
