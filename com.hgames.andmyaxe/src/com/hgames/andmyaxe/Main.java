package com.hgames.andmyaxe;

import com.google.common.collect.ImmutableList;
import com.hgames.shared.opensource.Game;
import com.hgames.shared.opensource.grid.IGridColors;
import com.hgames.shared.opensource.grid.IGridConfiguration;
import com.hgames.shared.opensource.level.LevelGenerator;
import com.hgames.shared.opensource.player.IPlayerInput;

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
				return AMAColors.COPPER_THEME;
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

		};

		new Game("And My Axe!", lg, ImmutableList.of(new IPlayerInput.Impl("tchoubitchou", 8))).go();
	}

}
