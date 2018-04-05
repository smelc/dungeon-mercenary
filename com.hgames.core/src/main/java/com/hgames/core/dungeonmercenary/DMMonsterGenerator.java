package com.hgames.core.dungeonmercenary;

import static com.hgames.core.monster.MKind.BLACK_SPIDER;
import static com.hgames.core.monster.MKind.BLUE_BABY_DRAGON;
import static com.hgames.core.monster.MKind.CHAOS_DOG;
import static com.hgames.core.monster.MKind.CHAOS_FAIRY;
import static com.hgames.core.monster.MKind.GOBLIN;
import static com.hgames.core.monster.MKind.GOBLIN_MECHANIC;
import static com.hgames.core.monster.MKind.GOBLIN_NECROMANCER;
import static com.hgames.core.monster.MKind.GOBLIN_NINJA;
import static com.hgames.core.monster.MKind.GREEN_BABY_DRAGON;
import static com.hgames.core.monster.MKind.KOBOLD;
import static com.hgames.core.monster.MKind.KOBOLD_WIZARD;
import static com.hgames.core.monster.MKind.MOUNTAIN_TROLL;
import static com.hgames.core.monster.MKind.MUD_GOLEM;
import static com.hgames.core.monster.MKind.OGRE;
import static com.hgames.core.monster.MKind.OGRE_SHAMAN;
import static com.hgames.core.monster.MKind.ORC;
import static com.hgames.core.monster.MKind.ORC_SHAMAN;
import static com.hgames.core.monster.MKind.ORC_WITCH;
import static com.hgames.core.monster.MKind.RAT;
import static com.hgames.core.monster.MKind.TROLL;
import static com.hgames.core.monster.MKind.URUK_HAI;
import static com.hgames.core.monster.MKind.WHITE_SPIDER;

import java.util.Collection;

import com.hgames.core.Utils;
import com.hgames.core.monster.IMonsterGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonstersFactory;

/**
 * The generator for depths starting at 2. The generator for depth 1 is
 * implemented in a different manner, to make sure it is deterministic.
 * 
 * @author smelC
 * 
 * @see DMLevelGenerator
 */
@Deprecated
public class DMMonsterGenerator extends IMonsterGenerator.AbstractRuleThemAll {

	protected final int depth;

	public DMMonsterGenerator(@SuppressWarnings("unused") MonstersFactory mf, int depth) {
		super(mf);
		this.depth = depth;
	}

	@Override
	protected int likeliness(MKind mkind) {
		assert 2 <= depth;
		switch (depth) {
		case 2:
			/* See 'mustHave' also */
			if (mkind == KOBOLD)
				return 3;
			else if (mkind == GOBLIN)
				return 3;
			else if (mkind == GOBLIN_MECHANIC)
				return 1;
			else if (mkind == RAT)
				return 6;
			else if (mkind == CHAOS_DOG)
				return 1;
			else
				return 0;
		case 3:
			/* See 'mustHave' also */
			if (mkind == KOBOLD)
				return 3;
			else if (mkind == GOBLIN)
				return 3;
			else if (mkind == GOBLIN_MECHANIC)
				return 1;
			else if (mkind == RAT)
				return 4;
			else if (mkind == CHAOS_DOG)
				return 2;
			else
				return 0;
			// + random baby dragon added by caller (using Union generator)
		case 4:
			if (mkind == KOBOLD)
				return 2;
			else if (mkind == CHAOS_DOG)
				return 3;
			else if (mkind == CHAOS_FAIRY)
				return 1;
			else if (mkind == GOBLIN)
				return 4;
			else if (mkind == GOBLIN_NECROMANCER)
				return 1;
			else if (mkind == GOBLIN_NINJA)
				return 1;
			else if (mkind == ORC)
				return 2;
			else
				return 0;
		case 5:
			if (mkind == KOBOLD)
				return 1;
			else if (mkind == CHAOS_DOG)
				return 2;
			else if (mkind == CHAOS_FAIRY)
				return 1;
			else if (mkind == GOBLIN)
				return 3;
			else if (mkind == GOBLIN_NECROMANCER)
				return 2;
			else if (mkind == GOBLIN_NINJA)
				return 1;
			else if (mkind == ORC)
				return 4;
			else if (mkind == ORC_SHAMAN)
				return 1;
			else
				return 0;
		case 6:
			if (mkind == CHAOS_DOG)
				return 1;
			else if (mkind == CHAOS_FAIRY)
				return 1;
			else if (mkind == GOBLIN)
				return 1;
			else if (mkind == GOBLIN_NECROMANCER)
				return 1;
			else if (mkind == GOBLIN_NINJA)
				return 1;
			else if (mkind == ORC)
				return 4;
			else if (mkind == ORC_SHAMAN)
				return 1;
			else if (mkind == ORC_WITCH)
				return 1;
			else if (mkind == BLUE_BABY_DRAGON || mkind == GREEN_BABY_DRAGON)
				/* It's still dangerous as this level, hence optional */
				return 1;
			else
				return 0;
		case 7:
			if (mkind == CHAOS_DOG)
				return 1;
			else if (mkind == CHAOS_FAIRY)
				return 1;
			else if (mkind == GOBLIN)
				return 1;
			else if (mkind == GOBLIN_NECROMANCER)
				return 1;
			else if (mkind == ORC)
				return 4;
			else if (mkind == ORC_SHAMAN)
				return 1;
			else if (mkind == ORC_WITCH)
				return 1;
			else if (mkind == URUK_HAI)
				return 1;
			else if (mkind == WHITE_SPIDER)
				return 1;
			else
				return 0;
		case 8:
			if (mkind == CHAOS_DOG)
				return 1;
			else if (mkind == CHAOS_FAIRY)
				return 1;
			else if (mkind == GOBLIN)
				return 1;
			else if (mkind == GOBLIN_NINJA)
				return 1;
			else if (mkind == MUD_GOLEM)
				return 2;
			else if (mkind == ORC)
				return 4;
			else if (mkind == URUK_HAI)
				return 2;
			else if (mkind == BLACK_SPIDER || mkind == WHITE_SPIDER)
				return 1;
			else if (mkind == BLUE_BABY_DRAGON || mkind == GREEN_BABY_DRAGON)
				return 1;
			else
				return 0;
		case 9:
			if (mkind == GOBLIN)
				return 1;
			else if (mkind == GOBLIN_NINJA)
				return 1;
			else if (mkind == MUD_GOLEM)
				return 2;
			else if (mkind == ORC)
				return 4;
			else if (mkind == URUK_HAI)
				return 2;
			else if (mkind == BLACK_SPIDER)
				return 1;
			else if (mkind == BLUE_BABY_DRAGON || mkind == GREEN_BABY_DRAGON)
				return 1;
			else
				return 0;
		case 10:
			if (mkind == MUD_GOLEM)
				return 2;
			else if (mkind == ORC)
				return 2;
			else if (mkind == URUK_HAI)
				return 2;
			else if (mkind == BLACK_SPIDER)
				return 1;
			else if (mkind == OGRE)
				return 2;
			/* First depth with this monster, used in DMItemGenerator */
			else if (mkind == OGRE_SHAMAN)
				return 1;
			else if (mkind == BLUE_BABY_DRAGON || mkind == GREEN_BABY_DRAGON)
				return 1;
			else
				return 0;
		case 11:
			if (mkind == MUD_GOLEM)
				return 1;
			else if (mkind == ORC)
				return 2;
			else if (mkind == URUK_HAI)
				return 2;
			else if (mkind == BLACK_SPIDER)
				return 1;
			else if (mkind == OGRE)
				return 4;
			else if (mkind == OGRE_SHAMAN)
				return 1;
			else if (mkind == BLUE_BABY_DRAGON || mkind == GREEN_BABY_DRAGON)
				return 1;
			else if (mkind == TROLL)
				/* Dangerous at this level */
				return 1;
			else
				return 0;
		case 12:
			if (mkind == MUD_GOLEM)
				return 1;
			else if (mkind == KOBOLD_WIZARD)
				return 1;
			else if (mkind == ORC)
				return 1;
			else if (mkind == URUK_HAI)
				return 1;
			else if (mkind == BLACK_SPIDER)
				return 1;
			else if (mkind == OGRE)
				return 4;
			else if (mkind == OGRE_SHAMAN)
				return 1;
			/* See 'mustHave' also */
			else
				return 0;
		case 13:
			if (mkind == MUD_GOLEM)
				return 1;
			else if (mkind == KOBOLD_WIZARD)
				return 1;
			else if (mkind == URUK_HAI)
				return 1;
			else if (mkind == BLACK_SPIDER)
				return 1;
			else if (mkind == OGRE)
				return 2;
			else if (mkind == OGRE_SHAMAN)
				return 1;
			else if (mkind == TROLL)
				return 2;
			else if (mkind == MOUNTAIN_TROLL)
				return 2;
			else
				return 0;
		default:
			if (mkind == KOBOLD_WIZARD)
				return 1;
			else if (mkind == ORC)
				return 2;
			else if (mkind == URUK_HAI)
				return 2;
			else if (mkind == BLACK_SPIDER)
				return 1;
			else if (mkind == OGRE)
				return 4;
			else if (mkind == OGRE_SHAMAN)
				return 2;
			else if (mkind == TROLL)
				return 2;
			else if (mkind == MOUNTAIN_TROLL)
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
		case PINK_ARCHER:
		case CERBERUS:
		case BLUE_BABY_DRAGON:
		case GREEN_BABY_DRAGON:
		case BLACK_DRAGON:
		case BLACK_SPIDER:
		case BLUE_DRAGON:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case GOLD_DRAGON:
		case GREEN_DRAGON:
		case KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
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
		case RED_DRAGON:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case URUK_HAI:
		case YOUNG_VAMPIRE:
		case WHITE_GHOST:
		case WHITE_SPIDER:
		case DEATH_MAGE:
		case GOBLIN_ARCHER:
		case MASTER_OF_RATS:
		case MOTHER_OF_SPIDERS:
		case POISON_WORM:
		case SPIDER_EGG:
		case BLUE_KNIGHT:
		case GREEN_SPIDER:
		case BOUNTY_HUNTRESS:
		case PINK_SPIDER:
			return 0;
		}
		throw Utils.newUnmatchedISE(mkind);
	}

	@Override
	public boolean may(MKind u) {
		return 0 < likeliness(u) || 0 < mustHave(u);
	}

	@Override
	public void addMay(Collection<MKind> acc) {
		for (MKind mkind : MKind.values()) {
			if (may(mkind))
				acc.add(mkind);
		}
	}
}
