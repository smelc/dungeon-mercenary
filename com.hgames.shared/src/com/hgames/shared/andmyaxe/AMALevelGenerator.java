package com.hgames.shared.andmyaxe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.squidmath.RNG;

/**
 * The level generator for {@code and my axe}.
 * 
 * @author Clément Hurlin
 */
public class AMALevelGenerator implements LevelGenerator {

	protected final RNG stable;

	protected final MonstersFactory mf;

	public AMALevelGenerator(RNG stable, Global g) {
		this.stable = stable;
		this.mf = new MonstersFactory(g);
	}

	@Override
	public IGridConfiguration getGridConfig(int depth) {
		return IGridConfiguration.DEFAULT_CONFIG;
	}

	@Override
	public ILevelColors.Builder getGridColors(int depth) {
		return new GreyCastleGridColors();
	}

	@Override
	public double getTorchDistribution() {
		return 0.025;
	}

	@Override
	public double getTorchesRadius() {
		return 12;
	}

	@Override
	public int getWaterPercentage() {
		return 0;
	}

	@Override
	public int getGrassPercentage(int depth) {
		int result = 15;
		if (2 <= depth && depth <= 4)
			result += (depth - 1) * 5;
		return result;
	}

	@Override
	public int getDoorsPercentage(int depth) {
		int result = 50;
		if (2 <= depth && depth <= 4)
			result -= (depth - 1) * 10;
		return result;
	}

	@Override
	public long getDecorationWaitingTime(int depth) {
		return 1000L;
	}

	@Override
	public IMonsterGenerator getMonsterGenerator(int depth) {
		if (Level.STARTING_DEPTH == depth)
			return new IMonsterGenerator.Skeleton(mf) {
				@Override
				public Collection<IAnimateElement> getMonsters(RNG stable, int nb) {
					/* We don't want any surprise */
					final List<IAnimateElement> result = new ArrayList<IAnimateElement>(8);

					/* Three non sleeping rats and a sleeping rat */
					for (int i = 0; i < 4; i++)
						result.add(newRat(false, i == 3));
					/* A non-sleeping leader */
					result.add(newRat(true, true));

					/* Two kobolds */
					result.add(newKobold(false));
					result.add(newKobold(true));

					/* A non-leader sleeping non-clairvoyant goblin */
					result.add(newGoblin(false, true, false));

					return result;
				}
			};
		else if (depth <= Level.STARTING_DEPTH + 2 /* 3 */)
			return FirstDepthsMonsterGenerator.create(mf, depth);
		else if (depth <= Level.STARTING_DEPTH + 5 /* 6 */)
			return SecondMonsterGenerator.create(mf, depth);
		else
			throw new IllegalStateException("No monster generator for depth " + depth);
	}

	@Override
	public IItemGenerator getItemGenerator(int depth) {
		return new AMAItemGenerator(depth);
	}

	@Override
	public int getNumberOfMonsters(int depth) {
		if (depth == Level.STARTING_DEPTH)
			return 8;
		else if (depth == Level.STARTING_DEPTH + 1)
			return 10;
		else if (depth == Level.STARTING_DEPTH + 2)
			return 12;
		else
			return 16;
	}

	@Override
	public int getNumberOfCorpses(int depth) {
		return Math.min(32, depth * 4);
	}

	@Override
	public int getNumberOfChests(int depth) {
		return stable.between(1, 4);
	}

	@Override
	public boolean placeStartingRack(int depth) {
		return depth == Level.STARTING_DEPTH;
	}

}
