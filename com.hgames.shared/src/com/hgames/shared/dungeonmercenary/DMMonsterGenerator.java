package com.hgames.shared.dungeonmercenary;

import com.hgames.shared.Global;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.SquidTags;

/**
 * The generator for depths starting at 2. The generator for depth 1 is
 * implemented in a different manner, to make sure it is deterministic.
 * 
 * @author smelC
 * 
 * @see DMLevelGenerator
 */
public class DMMonsterGenerator extends IMonsterGenerator.AbstractRuleThemAll {

	protected final int depth;

	public DMMonsterGenerator(MonstersFactory mf, int depth) {
		super(mf);
		if (depth == Level.STARTING_DEPTH)
			Global.errLog(SquidTags.GENERATION, "Unexpected depth for instance of "
					+ DMMonsterGenerator.class.getSimpleName() + ": " + depth);
		this.depth = depth == Level.STARTING_DEPTH ? 2 : depth;
	}

	@Override
	protected int likeliness(MKind mkind) {
		assert 2 <= depth;
		switch (depth) {
		case 2:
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
			else if (mkind == MKind.GOBLIN)
				return 4;
			else if (mkind == MKind.GOBLIN_NECROMANCER)
				return 1;
			else if (mkind == MKind.GOBLIN_NINJA)
				return 1;
			else if (mkind == MKind.ORC)
				return 2;
			else if (mkind.isDragon())
				/*
				 * Dragons are considered dangerous at this depth, hence on an
				 * optional path
				 */
				return 1;
			else
				return 0;
		case 5:
			if (mkind == MKind.KOBOLD)
				return 1;
			else if (mkind == MKind.CHAOS_DOG)
				return 2;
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
			else if (mkind.isDragon())
				/* It's still dangerous as this level, hence optional */
				return 1;
			else
				return 0;
		case 7:
			if (mkind == MKind.CHAOS_DOG)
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
			else if (mkind == MKind.BLACK_SPIDER)
				return 1;
			else if (mkind == MKind.WHITE_SPIDER)
				return 1;
			else if (mkind.isDragon())
				return 1;
			else
				return 0;
		default:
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
			else if (mkind.isDragon())
				return 2;
			else
				return 0;
		}
	}

}
