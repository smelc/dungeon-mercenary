package com.hgames.core.monster.mkinds;

import com.hgames.core.Utils;
import com.hgames.core.monster.MKind;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public enum SpiderKind {
	BLACK, EGG, MOTHER, WHITE;

	public MKind toMKind() {
		switch (this) {
		case BLACK:
			return MKind.BLACK_SPIDER;
		case EGG:
			return MKind.SPIDER_EGG;
		case MOTHER:
			return MKind.MOTHER_OF_SPIDERS;
		case WHITE:
			return MKind.WHITE_SPIDER;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public static SpiderKind of(MKind mkind) {
		switch (mkind) {
		case BLACK_SPIDER:
			return SpiderKind.BLACK;
		case SPIDER_EGG:
			return SpiderKind.EGG;
		case MOTHER_OF_SPIDERS:
			return SpiderKind.MOTHER;
		case WHITE_SPIDER:
			return SpiderKind.WHITE;
		case BLACK_DRAGON:
		case BLUE_BABY_DRAGON:
		case BLUE_DRAGON:
		case CHAOS_DANCER:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_DOG:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case GOLD_DRAGON:
		case GREEN_BABY_DRAGON:
		case GREEN_DRAGON:
		case KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case MOUNTAIN_TROLL:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case RED_DRAGON:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case UNICORN:
		case URUK_HAI:
		case WHITE_GHOST:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
		case WOLF:
			return null;
		}
		throw Exceptions.newUnmatchedISE(mkind);
	}
}