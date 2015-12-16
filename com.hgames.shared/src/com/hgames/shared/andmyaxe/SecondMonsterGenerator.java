package com.hgames.shared.andmyaxe;

import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.Monsters;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.SquidTags;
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

	private SecondMonsterGenerator(MonstersFactory mf, int kobold, int chaosDog, int goblin,
			int goblinNecromancer, int orc, int orcShaman, int orcWitch) {
		super(mf, kobold, chaosDog, goblin, goblinNecromancer, orc, orcShaman, orcWitch);
	}

	public static IMonsterGenerator create(MonstersFactory mf, int depth) {
		if (depth < 3 || 6 < depth) {
			Global.log(SquidTags.GENERATION, "Unexpected depth for instance of "
					+ SecondMonsterGenerator.class.getSimpleName() + ": " + depth);
			return create(mf, depth < 3 ? 3 : 6);
		} else {
			final int kobold;
			final int chaosDog;
			final int goblin;
			final int goblinNecromancer;
			final int orc;
			final int orcShaman;
			final int orcWitch;
			if (depth == 4) {
				kobold = 2;
				chaosDog = 3;
				goblin = 4;
				goblinNecromancer = 1;
				orc = 2;
				orcShaman = 0;
				orcWitch = 0;
			} else if (depth == 5) {
				kobold = 1;
				chaosDog = 2;
				goblin = 3;
				goblinNecromancer = 2;
				orc = 4;
				orcShaman = 1;
				orcWitch = 0;
			} else {
				assert depth == 6;
				kobold = 0;
				chaosDog = 1;
				goblin = 1;
				goblinNecromancer = 1;
				orc = 4;
				orcShaman = 12;
				orcWitch = 11;
			}
			return new SecondMonsterGenerator(mf, kobold, chaosDog, goblin, goblinNecromancer, orc, orcShaman,
					orcWitch);
		}
	}

	@Override
	protected List<IAnimateElement> generate(RNG detail, int idx, int nb, boolean sleeping) {
		final List<IAnimateElement> result = Utils.newArrayListWithCapacity(nb);
		for (int i = 0; i < nb; i++) {
			switch (idx) {
			case 0:
				/* kobold */
				result.add(mf.newKobold(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			case 1:
				/* chaos dog */
				result.add(mf.newChaosDog(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			case 2:
				/* goblin */
				result.add(mf.newGoblin(Monsters.MONSTERS_TEAM, false, createMAS(sleeping), null));
				continue;
			case 3:
				/* goblin necromancer */
				result.add(mf.newGoblinNecromancer(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			case 4:
				/* orc */
				result.add(mf.newOrc(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			case 5:
				/* orc shaman */
				result.add(mf.newOrcShaman(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			case 6:
				/* orc witch */
				result.add(mf.newOrcWitch(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
				continue;
			default:
				Global.log(SquidTags.GENERATION,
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
