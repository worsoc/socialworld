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
package org.socialworld.objects.statics;

import java.util.EnumMap;

import org.socialworld.Constants;
import org.socialworld.objects.enums.EnumHumanCrafted;
import org.socialworld.objects.grouping.GroupingNumber;
import org.socialworld.objects.grouping.SognHumanCrafted;

public class Mapping_HumanCrafted2LexemIDLowerPart {


	private static Mapping_HumanCrafted2LexemIDLowerPart instance;
	
	public static Mapping_HumanCrafted2LexemIDLowerPart getInstance() {
		if (instance == null) {
			instance = new Mapping_HumanCrafted2LexemIDLowerPart();
		}
		return instance;
	}

	private  EnumMap<EnumHumanCrafted,Integer> mapping  = new EnumMap<>(EnumHumanCrafted.class);
	
	public int get(EnumHumanCrafted key) {
		if (key == EnumHumanCrafted.ignore) return GroupingNumber.LEXEMID_LOWERVALUE_IGNORE;
		Integer value = (mapping.containsKey(key) ? mapping.get(key) : Constants.MAPPING_NO_ENTRY_FOR_KEY);
		return (int) value;
	}
	
	private Mapping_HumanCrafted2LexemIDLowerPart() {
		
		mapping.put(EnumHumanCrafted.Clothes, SognHumanCrafted.LEXEMID_LOWERVALUE_CLOTHES);
		mapping.put(EnumHumanCrafted.Tool, SognHumanCrafted.LEXEMID_LOWERVALUE_TOOL);
		mapping.put(EnumHumanCrafted.Weapon, SognHumanCrafted.LEXEMID_LOWERVALUE_WEAPON);
		mapping.put(EnumHumanCrafted.Container, SognHumanCrafted.LEXEMID_LOWERVALUE_CONTAINER);
		mapping.put(EnumHumanCrafted.Valuable, SognHumanCrafted.LEXEMID_LOWERVALUE_VALUABLE);
		mapping.put(EnumHumanCrafted.Devotional, SognHumanCrafted.LEXEMID_LOWERVALUE_DEVOTIONAL);
		mapping.put(EnumHumanCrafted.Writing, SognHumanCrafted.LEXEMID_LOWERVALUE_WRITING);
		mapping.put(EnumHumanCrafted.Pastime, SognHumanCrafted.LEXEMID_LOWERVALUE_PASTIME);
		mapping.put(EnumHumanCrafted.Cap, SognHumanCrafted.LEXEMID_LOWERVALUE_CAP);
		mapping.put(EnumHumanCrafted.Shirt, SognHumanCrafted.LEXEMID_LOWERVALUE_SHIRT);
		mapping.put(EnumHumanCrafted.Shoe, SognHumanCrafted.LEXEMID_LOWERVALUE_SHOE);
		mapping.put(EnumHumanCrafted.Sock, SognHumanCrafted.LEXEMID_LOWERVALUE_SOCK);
		mapping.put(EnumHumanCrafted.Trousers, SognHumanCrafted.LEXEMID_LOWERVALUE_TROUSERS);
		mapping.put(EnumHumanCrafted.Dress, SognHumanCrafted.LEXEMID_LOWERVALUE_DRESS);
		mapping.put(EnumHumanCrafted.Overgarment, SognHumanCrafted.LEXEMID_LOWERVALUE_OVERGARMENT);
		mapping.put(EnumHumanCrafted.Glove, SognHumanCrafted.LEXEMID_LOWERVALUE_GLOVE);
		mapping.put(EnumHumanCrafted.Hat, SognHumanCrafted.LEXEMID_LOWERVALUE_HAT);
		mapping.put(EnumHumanCrafted.Headscarf, SognHumanCrafted.LEXEMID_LOWERVALUE_HEADSCARF);
		mapping.put(EnumHumanCrafted.Beret, SognHumanCrafted.LEXEMID_LOWERVALUE_BERET);
		mapping.put(EnumHumanCrafted.Hood, SognHumanCrafted.LEXEMID_LOWERVALUE_HOOD);
		mapping.put(EnumHumanCrafted.Helmet, SognHumanCrafted.LEXEMID_LOWERVALUE_HELMET);
		mapping.put(EnumHumanCrafted.Tunic, SognHumanCrafted.LEXEMID_LOWERVALUE_TUNIC);
		mapping.put(EnumHumanCrafted.Rags, SognHumanCrafted.LEXEMID_LOWERVALUE_RAGS);
		mapping.put(EnumHumanCrafted.WorkTrousers, SognHumanCrafted.LEXEMID_LOWERVALUE_WORK_TROUSERS);
		mapping.put(EnumHumanCrafted.Hose, SognHumanCrafted.LEXEMID_LOWERVALUE_HOSE);
		mapping.put(EnumHumanCrafted.Habit, SognHumanCrafted.LEXEMID_LOWERVALUE_HABIT);
		mapping.put(EnumHumanCrafted.Apron, SognHumanCrafted.LEXEMID_LOWERVALUE_APRON);
		mapping.put(EnumHumanCrafted.Cloak, SognHumanCrafted.LEXEMID_LOWERVALUE_CLOAK);
		mapping.put(EnumHumanCrafted.ChainMail, SognHumanCrafted.LEXEMID_LOWERVALUE_CHAIN_MAIL);
		mapping.put(EnumHumanCrafted.Boot, SognHumanCrafted.LEXEMID_LOWERVALUE_BOOT);
		mapping.put(EnumHumanCrafted.Sandal, SognHumanCrafted.LEXEMID_LOWERVALUE_SANDAL);
		mapping.put(EnumHumanCrafted.Coif, SognHumanCrafted.LEXEMID_LOWERVALUE_COIF);
		mapping.put(EnumHumanCrafted.Crown, SognHumanCrafted.LEXEMID_LOWERVALUE_CROWN);
		mapping.put(EnumHumanCrafted.Wreath, SognHumanCrafted.LEXEMID_LOWERVALUE_WREATH);
		mapping.put(EnumHumanCrafted.Doublet, SognHumanCrafted.LEXEMID_LOWERVALUE_DOUBLET);
		mapping.put(EnumHumanCrafted.Gambeson, SognHumanCrafted.LEXEMID_LOWERVALUE_GAMBESON);
		mapping.put(EnumHumanCrafted.Tabard, SognHumanCrafted.LEXEMID_LOWERVALUE_TABARD);
		mapping.put(EnumHumanCrafted.Gauntlet, SognHumanCrafted.LEXEMID_LOWERVALUE_GAUNTLET);
		mapping.put(EnumHumanCrafted.Clogs, SognHumanCrafted.LEXEMID_LOWERVALUE_CLOGS);
		mapping.put(EnumHumanCrafted.Neckerchief, SognHumanCrafted.LEXEMID_LOWERVALUE_NECKERCHIEF);
		mapping.put(EnumHumanCrafted.Pitchfork, SognHumanCrafted.LEXEMID_LOWERVALUE_PITCHFORK);
		mapping.put(EnumHumanCrafted.Flail, SognHumanCrafted.LEXEMID_LOWERVALUE_FLAIL);
		mapping.put(EnumHumanCrafted.Sickle, SognHumanCrafted.LEXEMID_LOWERVALUE_SICKLE);
		mapping.put(EnumHumanCrafted.Hoe, SognHumanCrafted.LEXEMID_LOWERVALUE_HOE);
		mapping.put(EnumHumanCrafted.Shovel, SognHumanCrafted.LEXEMID_LOWERVALUE_SHOVEL);
		mapping.put(EnumHumanCrafted.Pickaxe, SognHumanCrafted.LEXEMID_LOWERVALUE_PICKAXE);
		mapping.put(EnumHumanCrafted.Axe, SognHumanCrafted.LEXEMID_LOWERVALUE_AXE);
		mapping.put(EnumHumanCrafted.Hammer, SognHumanCrafted.LEXEMID_LOWERVALUE_HAMMER);
		mapping.put(EnumHumanCrafted.Saw, SognHumanCrafted.LEXEMID_LOWERVALUE_SAW);
		mapping.put(EnumHumanCrafted.Tongs, SognHumanCrafted.LEXEMID_LOWERVALUE_TONGS);
		mapping.put(EnumHumanCrafted.Awl, SognHumanCrafted.LEXEMID_LOWERVALUE_AWL);
		mapping.put(EnumHumanCrafted.Knife, SognHumanCrafted.LEXEMID_LOWERVALUE_KNIFE);
		mapping.put(EnumHumanCrafted.Needle, SognHumanCrafted.LEXEMID_LOWERVALUE_NEEDLE);
		mapping.put(EnumHumanCrafted.Spindle, SognHumanCrafted.LEXEMID_LOWERVALUE_SPINDLE);
		mapping.put(EnumHumanCrafted.Shears, SognHumanCrafted.LEXEMID_LOWERVALUE_SHEARS);
		mapping.put(EnumHumanCrafted.Crook, SognHumanCrafted.LEXEMID_LOWERVALUE_CROOK);
		mapping.put(EnumHumanCrafted.FishingNet, SognHumanCrafted.LEXEMID_LOWERVALUE_FISHING_NET);
		mapping.put(EnumHumanCrafted.Oar, SognHumanCrafted.LEXEMID_LOWERVALUE_OAR);
		mapping.put(EnumHumanCrafted.Whip, SognHumanCrafted.LEXEMID_LOWERVALUE_WHIP);
		mapping.put(EnumHumanCrafted.Currycomb, SognHumanCrafted.LEXEMID_LOWERVALUE_CURRYCOMB);
		mapping.put(EnumHumanCrafted.Rope, SognHumanCrafted.LEXEMID_LOWERVALUE_ROPE);
		mapping.put(EnumHumanCrafted.Scales, SognHumanCrafted.LEXEMID_LOWERVALUE_SCALES);
		mapping.put(EnumHumanCrafted.Mortar, SognHumanCrafted.LEXEMID_LOWERVALUE_MORTAR);
		mapping.put(EnumHumanCrafted.Razor, SognHumanCrafted.LEXEMID_LOWERVALUE_RAZOR);
		mapping.put(EnumHumanCrafted.Key, SognHumanCrafted.LEXEMID_LOWERVALUE_KEY);
		mapping.put(EnumHumanCrafted.Lantern, SognHumanCrafted.LEXEMID_LOWERVALUE_LANTERN);
		mapping.put(EnumHumanCrafted.Candle, SognHumanCrafted.LEXEMID_LOWERVALUE_CANDLE);
		mapping.put(EnumHumanCrafted.SignalHorn, SognHumanCrafted.LEXEMID_LOWERVALUE_SIGNAL_HORN);
		mapping.put(EnumHumanCrafted.Staff, SognHumanCrafted.LEXEMID_LOWERVALUE_STAFF);
		mapping.put(EnumHumanCrafted.Cudgel, SognHumanCrafted.LEXEMID_LOWERVALUE_CUDGEL);
		mapping.put(EnumHumanCrafted.Dagger, SognHumanCrafted.LEXEMID_LOWERVALUE_DAGGER);
		mapping.put(EnumHumanCrafted.ShortSword, SognHumanCrafted.LEXEMID_LOWERVALUE_SHORT_SWORD);
		mapping.put(EnumHumanCrafted.LongSword, SognHumanCrafted.LEXEMID_LOWERVALUE_LONG_SWORD);
		mapping.put(EnumHumanCrafted.Spear, SognHumanCrafted.LEXEMID_LOWERVALUE_SPEAR);
		mapping.put(EnumHumanCrafted.Bow, SognHumanCrafted.LEXEMID_LOWERVALUE_BOW);
		mapping.put(EnumHumanCrafted.Shield, SognHumanCrafted.LEXEMID_LOWERVALUE_SHIELD);
		mapping.put(EnumHumanCrafted.Sack, SognHumanCrafted.LEXEMID_LOWERVALUE_SACK);
		mapping.put(EnumHumanCrafted.Basket, SognHumanCrafted.LEXEMID_LOWERVALUE_BASKET);
		mapping.put(EnumHumanCrafted.Jug, SognHumanCrafted.LEXEMID_LOWERVALUE_JUG);
		mapping.put(EnumHumanCrafted.Waterskin, SognHumanCrafted.LEXEMID_LOWERVALUE_WATERSKIN);
		mapping.put(EnumHumanCrafted.Bucket, SognHumanCrafted.LEXEMID_LOWERVALUE_BUCKET);
		mapping.put(EnumHumanCrafted.Purse, SognHumanCrafted.LEXEMID_LOWERVALUE_PURSE);
		mapping.put(EnumHumanCrafted.Satchel, SognHumanCrafted.LEXEMID_LOWERVALUE_SATCHEL);
		mapping.put(EnumHumanCrafted.Bowl, SognHumanCrafted.LEXEMID_LOWERVALUE_BOWL);
		mapping.put(EnumHumanCrafted.Pot, SognHumanCrafted.LEXEMID_LOWERVALUE_POT);
		mapping.put(EnumHumanCrafted.Flask, SognHumanCrafted.LEXEMID_LOWERVALUE_FLASK);
		mapping.put(EnumHumanCrafted.Quiver, SognHumanCrafted.LEXEMID_LOWERVALUE_QUIVER);
		mapping.put(EnumHumanCrafted.Coins, SognHumanCrafted.LEXEMID_LOWERVALUE_COINS);
		mapping.put(EnumHumanCrafted.Ring, SognHumanCrafted.LEXEMID_LOWERVALUE_RING);
		mapping.put(EnumHumanCrafted.SignetRing, SognHumanCrafted.LEXEMID_LOWERVALUE_SIGNET_RING);
		mapping.put(EnumHumanCrafted.Rosary, SognHumanCrafted.LEXEMID_LOWERVALUE_ROSARY);
		mapping.put(EnumHumanCrafted.Amulet, SognHumanCrafted.LEXEMID_LOWERVALUE_AMULET);
		mapping.put(EnumHumanCrafted.Relic, SognHumanCrafted.LEXEMID_LOWERVALUE_RELIC);
		mapping.put(EnumHumanCrafted.Book, SognHumanCrafted.LEXEMID_LOWERVALUE_BOOK);
		mapping.put(EnumHumanCrafted.Scroll, SognHumanCrafted.LEXEMID_LOWERVALUE_SCROLL);
		mapping.put(EnumHumanCrafted.Quill, SognHumanCrafted.LEXEMID_LOWERVALUE_QUILL);
		mapping.put(EnumHumanCrafted.Lute, SognHumanCrafted.LEXEMID_LOWERVALUE_LUTE);
		mapping.put(EnumHumanCrafted.Flute, SognHumanCrafted.LEXEMID_LOWERVALUE_FLUTE);
		mapping.put(EnumHumanCrafted.Dice, SognHumanCrafted.LEXEMID_LOWERVALUE_DICE);
		mapping.put(EnumHumanCrafted.JugglingBalls, SognHumanCrafted.LEXEMID_LOWERVALUE_JUGGLING_BALLS);
	}
}
