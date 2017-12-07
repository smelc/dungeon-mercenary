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
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.generation.map.Dungeon;

import squidpony.squidmath.LightRNG;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class LevelGeneratorTest {

	public static void main(String[] args) {
		main(32, true);
	}

	/**
	 * @param nbGames
	 *            The number of games to generate (generates level from
	 *            {@link Level#STARTING_DEPTH} to {@link Level#MAX_DEPTH}).
	 * @param headless
	 */
	public static void main(int nbGames, boolean headless) {
		for (int i = 0; i < nbGames; i++) {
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

		final EnumMultiset<com.hgames.core.player.Class> classes = EnumMultiset
				.noneOf(com.hgames.core.player.Class.class);
		classes.add(com.hgames.core.player.Class.ASSASSIN);
		classes.add(com.hgames.core.player.Class.BARBARIAN);
		final HAssetManager assetManager = new HAssetManager();
		final ITextMapsInAssetsLoader assetLoader = new TextMapsInAssetsLoader(assetManager);
		final LevelGenerator<Color> lg = new DMLevelGenerator<Color>(assetLoader, stable, classes, headless);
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
					// It's okay it happens
					System.out.println("Skipping unbuildable level");
				}
				frustration++;
			}
			throw new UnbuildableLevel("frustration reached " + frustration + " when building level at depth " + depth);
		}
	}

	private static <T> void buildLevel(Global global, RNG stable, RNG detail, ArrayBuilder<T> ab, HColorCenter<T> hcc,
			LevelGenerator<T> lg, int depth) throws UnbuildableLevel {
		final ILevelBuildingInstructions instructions = lg.getBuildingInstructions(global.pool, depth);
		hcc.setLevelColors(lg.getGridColors(depth));
		final Dungeon dungeon = instructions.getDungeonPrepper().getDungeon();
		final int width = dungeon.getWidth();
		final int height = dungeon.getHeight();
		final Layers<T> layers = new Layers<T>(ab, width, height);
		final LevelInput<T> levelInput = new LevelInput<T>(global, ab, hcc, layers, width, height, instructions);
		@SuppressWarnings("unused")
		final Level<T> level = new Level<T>(levelInput, lg, stable, detail, depth);
	}

}
