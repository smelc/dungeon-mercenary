package com.hgames.andmyaxe;

import com.google.common.collect.ImmutableList;
import com.hgames.shared.opensource.Game;
import com.hgames.shared.opensource.grid.GridColors;
import com.hgames.shared.opensource.grid.GridConfiguration;
import com.hgames.shared.opensource.level.LevelGenerator;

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
			public GridConfiguration getGridConfig(int depth) {
				return GridConfiguration.SquidLibConfiguration;
			}

			@Override
			public GridColors getGridColors(int depth) {
				return AMAColors.GridColors;
			}
		};

		new Game("And My Axe!", lg, ImmutableList.of("petit poisson")).go();
	}

}
