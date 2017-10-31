package com.hgames.gdx.closed;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.Layers;
import com.hgames.core.level.Level.LevelInput;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.messages.Language;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.pool.HPool;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TextMapsInAssetsLoader;
import com.hgames.gdx.closed.color.ColorCenter;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.rhogue.generation.map.Dungeon;

import squidpony.squidmath.LightRNG;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class LevelGeneratorTest {

	public static void main(String[] args) {
		main(true);
	}

	/**
	 * @param headless
	 */
	public static void main(boolean headless) {
		for (int i = 0; i < 32; i++) {
			try {
				main0(true);
			} catch (Exception e) {
				e.printStackTrace();
				System.exit(1);
			}
		}
	}

	private static void main0(boolean headless) throws UnbuildableLevel {
		final double sSeed = Math.random();
		System.out.println("Seed for stable generator: " + sSeed);
		final double dSeed = Math.random();
		System.out.println("Seed for detail generator: " + sSeed);
		final RNG stable = new RNG(new LightRNG((long) sSeed * Long.MAX_VALUE));
		final RNG detail = new RNG(new LightRNG((long) dSeed * Long.MAX_VALUE));

		final HAssetManager assetManager = new HAssetManager();
		final ITextMapsInAssetsLoader assetLoader = new TextMapsInAssetsLoader(assetManager);
		final LevelGenerator lg = new DMLevelGenerator(assetLoader, stable, headless);
		final HPool pool = new HPoolImpl();
		final Global global = new Global(pool, Language.ENGLISH, detail);
		final ArrayBuilder<Color> ab = ColorArrayBuilder.INSTANCE;
		final HColorCenter<Color> hcc = new ColorCenter(detail, null);

		nextDepth: for (int depth = Level.STARTING_DEPTH; depth <= Level.MAX_DEPTH; depth++) {
			int frustration = 0;
			while (frustration < 32) {
				try {
					buildLevel(global, stable, detail, ab, hcc, lg, depth);
					System.out.println("Built level " + depth);
					continue nextDepth;
				} catch (UnbuildableLevel e) {
					e.printStackTrace();
					System.out.println("Skipping unbuildable level");
				}
				frustration++;
			}
			throw new UnbuildableLevel("unknown");
		}
	}

	private static <T> void buildLevel(Global global, RNG stable, RNG detail, ArrayBuilder<T> ab, HColorCenter<T> hcc,
			LevelGenerator lg, int depth) throws UnbuildableLevel {
		final ILevelBuildingInstructions instructions = lg.getRawMap(global.pool, depth);
		hcc.setLevelColors(lg.getGridColors(depth));
		final Dungeon dungeon = instructions.getRawMap().getDungeon();
		final int width = dungeon.getWidth();
		final int height = dungeon.getHeight();
		final Layers<T> layers = new Layers<T>(ab, width, height);
		final LevelInput<T> levelInput = new LevelInput<T>(global, ab, hcc, layers, width, height, instructions);
		@SuppressWarnings("unused")
		final Level<T> level = new Level<>(levelInput, lg, stable, detail, depth);
	}

}
