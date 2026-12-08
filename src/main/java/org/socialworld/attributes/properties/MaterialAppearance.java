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
package org.socialworld.attributes.properties;

/**
 * The natural colour and the features of one material as it is by itself: dry unless it is a liquid, undyed, at a
 * moderate surrounding (appearance and features concept A4, build plan B1.7, 2026-12-08). The values come from
 * appearance.csv. A feature is nothing when it does not apply to the material (a liquid has no hardness).
 */
public final class MaterialAppearance {

	public final Colour colour;
	public final Gloss gloss;
	public final Wetness wetness;
	public final Smoothness smoothness;
	public final Hardness hardness;
	public final Temperature temperature;
	public final Sound sound;
	public final Smell smell;

	public MaterialAppearance(Colour colour, Gloss gloss, Wetness wetness, Smoothness smoothness, Hardness hardness,
			Temperature temperature, Sound sound, Smell smell) {
		this.colour = colour;
		this.gloss = gloss;
		this.wetness = wetness;
		this.smoothness = smoothness;
		this.hardness = hardness;
		this.temperature = temperature;
		this.sound = sound;
		this.smell = smell;
	}

	@Override
	public String toString() {
		return colour + ";" + gloss + ";" + wetness + ";" + smoothness + ";" + hardness + ";" + temperature + ";"
				+ sound + ";" + smell;
	}
}
