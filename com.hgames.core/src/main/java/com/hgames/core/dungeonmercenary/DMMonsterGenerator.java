package com.hgames.core.dungeonmercenary;

import com.hgames.core.Utils;
import com.hgames.core.monster.IMonsterGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.Monsters.MonstersFactory;

/**
 * The generator for depths starting at 2. The generator for depth 1 is
 * implemented in a different manner, to make sure it is deterministic.
 * 
 * @author smelC
 * 
 * @see DMLevelGenerator
 * @see DMNewMonsterGenerator The new implementation
 */
public class DMMonsterGenerator extends IMonsterGenerator.AbstractRuleThemAll {

	protected final int depth;

	public DMMonsterGenerator(MonstersFactory mf, int depth) {
		super(mf);
		this.depth = depth;
	}

	@Override
	protected int likeliness(MKind mkind) {
		assert 2 <= depth;
		switch (depth) {
		case 2:
			/* See 'mustHave' also */
			if (mkind == MKind.KOBOLD)
				return 3;
			else if (mkind == MKind.GOBLIN)
				return 3;
			else if (mkind == MKind.GOBLIN_LEADER)
				return 1;
			else if (mkind == MKind.RAT)
				return 6;
			else if (mkind == MKind.CHAOS_DOG)
				return 1;
			else
				return 0;
		case 3:
			/* See 'mustHave' also */
			if (mkind == MKind.KOBOLD)
				return 3;
			else if (mkind == MKind.GOBLIN)
				return 3;
			else if (mkind == MKind.GOBLIN_LEADER)
				return 1;
			else if (mkind == MKind.RAT)
				return 4;
			else if (mkind == MKind.CHAOS_DOG)
				return 2;
			else
				return 0;
		case 4:
			if (mkind == MKind.KOBOLD)
				return 2;
			else if (mkind == MKind.CHAOS_DOG)
				return 3;
			else if (mkind == MKind.CHAOS_FAIRY)
				return 1;
			else if (mkind == MKind.GOBLIN)
				return 4;
			else if (mkind == MKind.GOBLIN_NECROMANCER)
				return 1;
			else if (mkind == MKind.GOBLIN_NINJA)
				return 1;
			else if (mkind == MKind.ORC)
				return 2;
			else
				return 0;
		case 5:
			if (mkind == MKind.KOBOLD)
				return 1;
			else if (mkind == MKind.CHAOS_DOG)
				return 2;
			else if (mkind == MKind.CHAOS_FAIRY)
				return 1;
			else if (mkind == MKind.GOBLIN)
				return 3;
			else if (mkind == MKind.GOBLIN_NECROMANCER)
				return 2;
			else if (mkind == MKind.GOBLIN_NINJA)
				return 1;
			else if (mkind == MKind.ORC)
				return 4;
			else if (mkind == MKind.ORC_SHAMAN)
				return 1;
			else
				return 0;
		case 6:
			if (mkind == MKind.CHAOS_DOG)
				return 1;
			else if (mkind == MKind.CHAOS_FAIRY)
				return 1;
			else if (mkind == MKind.GOBLIN)
				return 1;
			else if (mkind == MKind.GOBLIN_NECROMANCER)
				return 1;
			else if (mkind == MKind.GOBLIN_NINJA)
				return 1;
			else if (mkind == MKind.ORC)
				return 4;
			else if (mkind == MKind.ORC_SHAMAN)
				return 1;
			else if (mkind == MKind.ORC_WITCH)
				return 1;
			else if (mkind == MKind.BLUE_BABY_DRAGON || mkind == MKind.GREEN_BABY_DRAGON)
				/* It's still dangerous as this level, hence optional */
				return 1;
			else
				return 0;
		case 7:
			if (mkind == MKind.CHAOS_DOG)
				return 1;
			else if (mkind == MKind.CHAOS_FAIRY)
				return 1;
			else if (mkind == MKind.GOBLIN)
				return 1;
			else if (mkind == MKind.GOBLIN_NECROMANCER)
				return 1;
			else if (mkind == MKind.ORC)
				return 4;
			else if (mkind == MKind.ORC_SHAMAN)
				return 1;
			else if (mkind == MKind.ORC_WITCH)
				return 1;
			else if (mkind == MKind.URUK_HAI)
				return 1;
			else if (mkind == MKind.WHITE_SPIDER)
				return 1;
			else
				return 0;
		case 8:
			if (mkind == MKind.CHAOS_DOG)
				return 1;
			else if (mkind == MKind.CHAOS_FAIRY)
				return 1;
			else if (mkind == MKind.GOBLIN)
				return 1;
			else if (mkind == MKind.GOBLIN_NINJA)
				return 1;
			else if (mkind == MKind.MUD_GOLEM)
				return 2;
			else if (mkind == MKind.ORC)
				return 4;
			else if (mkind == MKind.URUK_HAI)
				return 2;
			else if (mkind == MKind.BLACK_SPIDER || mkind == MKind.WHITE_SPIDER)
				return 1;
			else if (mkind == MKind.BLUE_BABY_DRAGON || mkind == MKind.GREEN_BABY_DRAGON)
				return 1;
			else
				return 0;
		case 9:
			if (mkind == MKind.GOBLIN)
				return 1;
			else if (mkind == MKind.GOBLIN_NINJA)
				return 1;
			else if (mkind == MKind.MUD_GOLEM)
				return 2;
			else if (mkind == MKind.ORC)
				return 4;
			else if (mkind == MKind.URUK_HAI)
				return 2;
			else if (mkind == MKind.BLACK_SPIDER)
				return 1;
			else if (mkind == MKind.BLUE_BABY_DRAGON || mkind == MKind.GREEN_BABY_DRAGON)
				return 1;
			else
				return 0;
		case 10:
			if (mkind == MKind.MUD_GOLEM)
				return 2;
			else if (mkind == MKind.ORC)
				return 2;
			else if (mkind == MKind.URUK_HAI)
				return 2;
			else if (mkind == MKind.BLACK_SPIDER)
				return 1;
			else if (mkind == MKind.OGRE)
				return 2;
			/* First depth with this monster, used in DMItemGenerator */
			else if (mkind == MKind.OGRE_SHAMAN)
				return 1;
			else if (mkind == MKind.BLUE_BABY_DRAGON || mkind == MKind.GREEN_BABY_DRAGON)
				return 1;
			else
				return 0;
		case 11:
			if (mkind == MKind.MUD_GOLEM)
				return 1;
			else if (mkind == MKind.ORC)
				return 2;
			else if (mkind == MKind.URUK_HAI)
				return 2;
			else if (mkind == MKind.BLACK_SPIDER)
				return 1;
			else if (mkind == MKind.OGRE)
				return 4;
			else if (mkind == MKind.OGRE_SHAMAN)
				return 1;
			else if (mkind == MKind.BLUE_BABY_DRAGON || mkind == MKind.GREEN_BABY_DRAGON)
				return 1;
			else if (mkind == MKind.TROLL)
				/* Dangerous at this level */
				return 1;
			else
				return 0;
		case 12:
			if (mkind == MKind.MUD_GOLEM)
				return 1;
			else if (mkind == MKind.KOBOLD_WIZARD)
				return 1;
			else if (mkind == MKind.ORC)
				return 1;
			else if (mkind == MKind.URUK_HAI)
				return 1;
			else if (mkind == MKind.BLACK_SPIDER)
				return 1;
			else if (mkind == MKind.OGRE)
				return 4;
			else if (mkind == MKind.OGRE_SHAMAN)
				return 1;
			/* See 'mustHave' also */
			else
				return 0;
		case 13:
			if (mkind == MKind.MUD_GOLEM)
				return 1;
			else if (mkind == MKind.KOBOLD_WIZARD)
				return 1;
			else if (mkind == MKind.URUK_HAI)
				return 1;
			else if (mkind == MKind.BLACK_SPIDER)
				return 1;
			else if (mkind == MKind.OGRE)
				return 2;
			else if (mkind == MKind.OGRE_SHAMAN)
				return 1;
			else if (mkind == MKind.TROLL)
				return 2;
			else if (mkind == MKind.MOUNTAIN_TROLL)
				return 2;
			else
				return 0;
		default:
			if (mkind == MKind.KOBOLD_WIZARD)
				return 1;
			else if (mkind == MKind.ORC)
				return 2;
			else if (mkind == MKind.URUK_HAI)
				return 2;
			else if (mkind == MKind.BLACK_SPIDER)
				return 1;
			else if (mkind == MKind.OGRE)
				return 4;
			else if (mkind == MKind.OGRE_SHAMAN)
				return 2;
			else if (mkind == MKind.TROLL)
				return 2;
			else if (mkind == MKind.MOUNTAIN_TROLL)
				return 3;
			else
				return 0;
		}
	}

	@Override
	protected int mustHave(MKind mkind) {
		switch (mkind) {
		case TROLL:
			return depth == 12 ? 1 : 0;
		case CHAOS_FAIRY:
			return depth == 2 ? 1 : 0; // Will be sleeping in the center of a pit
		case BLUE_BABY_DRAGON:
		case GREEN_BABY_DRAGON:
		case BLACK_DRAGON:
		case BLACK_SPIDER:
		case BLUE_DRAGON:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case GOBLIN:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_LEADER:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case GOLD_DRAGON:
		case GREEN_DRAGON:
		case KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_SPIDER:
		case PLAYER:
		case RAT:
		case RAT_LEADER:
		case RED_DRAGON:
		case SKELETON:
		case TOTEM_FURY: // FIXME CH When a disjunction becomes possible, add those 5
			// at depth 3
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case MOUNTAIN_TROLL:
		case URUK_HAI:
		case YOUNG_VAMPIRE:
		case WHITE_GHOST:
		case WHITE_SPIDER:
			return 0;
		}
		throw Utils.newUnmatchedISE(mkind);
	}

}
