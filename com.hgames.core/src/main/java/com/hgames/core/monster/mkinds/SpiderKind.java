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
			return MKind.SPIDER_BLACK;
		case EGG:
			return MKind.SPIDER_EGG;
		case GREEN:
			return MKind.SPIDER_GREEN;
		case MOTHER:
			return MKind.SPIDER_MOTHER;
		case PINK:
			return MKind.SPIDER_PINK;
		case WHITE:
			return MKind.SPIDER_WHITE;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public static SpiderKind of(MKind mkind) {
		switch (mkind) {
		case SPIDER_BLACK:
			return SpiderKind.BLACK;
		case SPIDER_GREEN:
			return SpiderKind.GREEN;
		case SPIDER_EGG:
			return SpiderKind.EGG;
		case SPIDER_MOTHER:
			return SpiderKind.MOTHER;
		case SPIDER_PINK:
			return SpiderKind.PINK;
		case SPIDER_WHITE:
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
		case KNIGHT_BLUE:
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
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return null;
		}
		throw Exceptions.newUnmatchedISE(mkind);
	}
}