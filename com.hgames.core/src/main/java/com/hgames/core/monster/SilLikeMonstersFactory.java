package com.hgames.core.monster;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public class SilLikeMonstersFactory extends SkeletalMonstersFactory {

	@Override
	protected IAnimate create1(Team team, MKind mkind, AI mas) {
		switch (mkind) {
		case BLACK_DRAGON:
			break;
		case BLACK_SPIDER:
			break;
		case BLUE_BABY_DRAGON:
			break;
		case BLUE_DRAGON:
			break;
		case BLUE_KNIGHT:
			break;
		case BOUNTY_HUNTRESS:
			break;
		case CERBERUS:
			break;
		case CHAOS_DANCER:
			break;
		case CHAOS_DOG:
			break;
		case CHAOS_DWARF_HANDGUNNER:
			break;
		case CHAOS_FAIRY:
			break;
		case DEATH_MAGE:
			break;
		case FAIRY:
			break;
		case GARGOYLE:
			break;
		case GHOUL:
			break;
		case GOBLIN:
			break;
		case GOBLIN_ARCHER:
			break;
		case GOBLIN_ASSASSIN:
			break;
		case GOBLIN_KING:
			break;
		case GOBLIN_MECHANIC:
			break;
		case GOBLIN_NECROMANCER:
			break;
		case GOBLIN_NINJA:
			break;
		case GOBLIN_QUEEN:
			break;
		case GOLD_DRAGON:
			break;
		case GREEN_BABY_DRAGON:
			break;
		case GREEN_DRAGON:
			break;
		case GREEN_SPIDER:
			break;
		case KNIGHT:
			break;
		case KOBOLD:
			break;
		case KOBOLD_WIZARD:
			break;
		case LICH:
			break;
		case MASTER_OF_RATS:
			break;
		case MOTHER_OF_SPIDERS:
			break;
		case MOUNTAIN_TROLL:
			break;
		case MUD_GOLEM:
			break;
		case OGRE:
			break;
		case OGRE_ARTILLERYMAN:
			break;
		case OGRE_SHAMAN:
			break;
		case ORC:
			break;
		case ORC_CROSSBOWMAN:
			break;
		case ORC_SHAMAN:
			break;
		case ORC_WITCH:
			break;
		case PINK_ARCHER:
			break;
		case PINK_SPIDER:
			break;
		case PLAYER:
			break;
		case POISON_WORM:
			break;
		case RAT:
			break;
		case RED_DRAGON:
			break;
		case SKELETON:
			break;
		case SPIDER_EGG:
			break;
		case TOTEM_FURY:
			break;
		case TOTEM_HASTE:
			break;
		case TOTEM_REGENERATION:
			break;
		case TOTEM_SLOWNESS:
			break;
		case TOTEM_TOUGHNESS:
			break;
		case TROLL:
			break;
		case UNICORN:
			break;
		case URUK_HAI:
			break;
		case WHITE_GHOST:
			break;
		case WHITE_SPIDER:
			break;
		case YOUNG_VAMPIRE:
			break;
		}
		throw Exceptions.newUnmatchedISE(mkind);
	}

}
