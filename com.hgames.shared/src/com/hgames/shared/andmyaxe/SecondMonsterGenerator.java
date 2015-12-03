package com.hgames.shared.andmyaxe;

import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.Monsters;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.squidmath.RNG;

/**
 * The generator for depths 4-6.
 * 
 * @author smelC
 * 
 * @see AMALevelGenerator
 * @see FirstDepthsMonsterGenerator The previous generator
 */
public class SecondMonsterGenerator extends IMonsterGenerator.Impl {

	private SecondMonsterGenerator(MonstersFactory mf, int chaosDog, int goblin, int goblinNecromancer) {
		super(mf, chaosDog, goblin, goblinNecromancer);
	}

	public static IMonsterGenerator create(MonstersFactory mf, int depth) {
		if (depth < 3 || 6 < depth) {
			Global.log(Tags.GENERATION, "Unexpected depth for instance of "
					+ SecondMonsterGenerator.class.getSimpleName() + ": " + depth);
			return create(mf, depth < 3 ? 3 : 6);
		} else {
			final int chaosDog;
			final int goblin;
			final int goblinNecromancer;
			if (depth == 4) {
				chaosDog = 3;
				goblin = 4;
				goblinNecromancer = 16 /* temporary to test 4 */;
			} else if (depth == 5) {
				chaosDog = 3;
				goblin = 4;
				goblinNecromancer = 4;
			} else {
				assert depth == 6;
				chaosDog = 3;
				goblin = 4;
				goblinNecromancer = 4;
			}
			return new SecondMonsterGenerator(mf, chaosDog, goblin, goblinNecromancer);
		}
	}

	@Override
	protected List<IAnimateElement> generate(RNG detail, int idx, int nb, boolean sleeping) {
		final List<IAnimateElement> result = Utils.newArrayListWithCapacity(nb);
		for (int i = 0; i < nb; i++) {
			switch (idx) {
			case 0:
				/* chaos dog */
				result.add(mf.newChaosDog(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			case 1:
				/* goblin */
				result.add(mf.newGoblin(Monsters.MONSTERS_TEAM, false, createMAS(sleeping), null));
				continue;
			case 2:
				result.add(mf.newGoblinNecromancer(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			default:
				Global.log(Tags.GENERATION,
						"Unexpected monster index: " + idx + " in " + getClass().getSimpleName());
				continue;
			}
		}
		return result;
	}

	@Override
	protected boolean getInitialSleepingState(RNG detail) {
		return false;
	}

}
