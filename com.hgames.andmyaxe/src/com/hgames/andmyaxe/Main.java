package com.hgames.andmyaxe;

import com.google.common.collect.ImmutableList;
import com.hgames.shared.Game;
import com.hgames.shared.IRace;
import com.hgames.shared.grid.IGridColors;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.player.IPlayerInput;

/**
 * The entry point.
 * 
 * @author Clément Hurlin
 */
public class Main {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		final LevelGenerator lg = new LevelGenerator() {

			@Override
			public IGridConfiguration getGridConfig(int depth) {
				return IGridConfiguration.DEFAULT_CONFIG;
			}

			@Override
			public IGridColors getGridColors(int depth) {
				return AMAColors.GRAY_CASTLE_THEME;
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
			public long getDecorationWaitingTime(int depth) {
				return 1000L;
			}

			@Override
			public IMonsterGenerator getMonsterGenerator(int depth) {
				if (Level.STARTING_DEPTH <= depth && depth <= Level.STARTING_DEPTH + 3)
					return FirstDepthsMonsterGenerator.create(depth);
				else
					throw new IllegalStateException("No monster generator for depth " + depth);
			}

			@Override
			public int getNumberOfMonsters(int depth) {
				if (depth == Level.STARTING_DEPTH)
					return 8;
				else if (depth == Level.STARTING_DEPTH + 1)
					return 12;
				else
					return 16;
			}

		};

		new Game("And My Axe!", lg, ImmutableList.<IPlayerInput> of(new IPlayerInput.Impl(IRace.DWARF,
				"tchoubitchou"))).go();
	}

}
