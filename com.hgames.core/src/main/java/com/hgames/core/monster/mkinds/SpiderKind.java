package com.hgames.core.monster.mkinds;

import com.hgames.core.Utils;
import com.hgames.core.monster.MKind;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public enum SpiderKind {
	BLACK, EGG, GREEN, MOTHER, PINK, WHITE;

	public MKind toMKind() {
		switch (this) {
		case BLACK:
			return MKind.BLACK_SPIDER;
		case EGG:
			return MKind.SPIDER_EGG;
		case GREEN:
			return MKind.GREEN_SPIDER;
		case MOTHER:
			return MKind.MOTHER_OF_SPIDERS;
		case PINK:
			return MKind.PINK_SPIDER;
		case WHITE:
			return MKind.WHITE_SPIDER;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public static SpiderKind of(MKind mkind) {
		switch (mkind) {
		case BLACK_SPIDER:
			return SpiderKind.BLACK;
		case GREEN_SPIDER:
			return SpiderKind.GREEN;
		case SPIDER_EGG:
			return SpiderKind.EGG;
		case MOTHER_OF_SPIDERS:
			return SpiderKind.MOTHER;
		case PINK_SPIDER:
			return SpiderKind.PINK;
		case WHITE_SPIDER:
			return SpiderKind.WHITE;
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_DOG:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KNIGHT:
		case BLUE_KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case LICH:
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
		case DRAGON_RED:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case URUK_HAI:
		case WHITE_GHOST:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return null;
		}
		throw Exceptions.newUnmatchedISE(mkind);
	}
}