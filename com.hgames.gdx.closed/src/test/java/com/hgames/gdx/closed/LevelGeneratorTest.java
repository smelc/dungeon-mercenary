package com.hgames.gdx.closed;

import static java.lang.System.err;
import static java.lang.System.out;

import java.util.EnumMap;
import java.util.Random;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.Layers;
import com.hgames.core.level.Level.LevelInput;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.QuestKind;
import com.hgames.core.messages.Language;
import com.hgames.core.monster.MKind;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TextMapsInAssetsLoader;
import com.hgames.gdx.closed.color.ColorCenter;
import com.hgames.gdx.rng.GdxRNG;
import com.hgames.lib.Ints;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.squidmath.IRNG;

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
		final int[] percents = new int[2];
		final EnumMap<QuestKind, int[]> quests = new EnumMap<QuestKind, int[]>(QuestKind.class);
		for (QuestKind qk : QuestKind.values())
			quests.put(qk, new int[2]);

		for (int i = 0; i < nbGames; i++) {
			try {
				System.out.println("Doing game " + i);
				main0(percents, quests, true);
			} catch (Exception e) {
				e.printStackTrace();
				System.exit(1);
			}
		}

		final int nbUnbuildables = percents[0];
		final int nbTrials = percents[1];

		/* Log level buliding success rate */
		assert nbUnbuildables <= nbTrials;
		if (0 < nbUnbuildables)
			err.println(Ints.percent(nbUnbuildables, nbTrials)
					+ "% of levels are discarded, because they are wrong in some way (" + nbUnbuildables + "/"
					+ nbTrials + ")");
		/* Log quest placement success rate */
		for (QuestKind qk : QuestKind.values()) {
			final int[] qtracker = quests.get(qk);
			if (qtracker != null) {
				final int fraction = qtracker[0];
				final int total = qtracker[1];
				if (0 < total)
					(0 == fraction ? err : out).println(Ints.percent(fraction, total) + "% of requests for quest " + qk
							+ " have been honored (" + fraction + "/" + total + ")");
				else
					err.println(qk + " quest was never tried, the quest generator is likely wrong.");
			}
		}
	}

	private static void main0(int[] failuresTracker, EnumMap<QuestKind, int[]> questsTracker, boolean headless)
			throws UnbuildableLevel {
		final int sSeed = new Random().nextInt(); // -415719274;
		out.println("Seed for stable generator: " + sSeed);
		final int dSeed = new Random().nextInt();
		out.println("Seed for detail generator: " + sSeed);
		final IRNG stable = new GdxRNG(sSeed);
		final IRNG detail = new GdxRNG(dSeed);

		final EnumMultiset<com.hgames.core.player.Class> classes = EnumMultiset
				.noneOf(com.hgames.core.player.Class.class);
		classes.add(com.hgames.core.player.Class.ASSASSIN);
		classes.add(com.hgames.core.player.Class.BARBARIAN);
		final HAssetManager assetManager = new HAssetManager();
		final ITextMapsInAssetsLoader assetLoader = new TextMapsInAssetsLoader(assetManager);
		final HTitle<IntegerLevelIdentifier> title = DMTitle.INSTANCE;
		final LevelGenerator<IntegerLevelIdentifier, Color> lg = new DMLevelGenerator<IntegerLevelIdentifier, Color>(
				title, assetLoader, stable, classes, headless);
		final HPool pool = new HPoolImpl();
		final Global global = new Global(pool, Language.ENGLISH, detail);
		final ArrayBuilder<Color> ab = ColorArrayBuilder.INSTANCE;
		final HColorCenter<Color> hcc = new ColorCenter(detail, null);
		final Set<MKind> uniques = lg.getMonsterGenerator().getUniques();

		int nbTrials = 0;
		int nbUnbuildables = 0;
		final EnumMultiset<MKind> generatedMonsters = EnumMultiset.noneOf(MKind.class);

		nextDepth: for (IntegerLevelIdentifier depth : title.getAllLevelIDs()) {
			int frustration = 0;
			while (frustration < 32) {
				try {
					nbTrials++;
					final IQuestGenerator<IntegerLevelIdentifier> qgen = lg.getQuestGenerator();
					final EnumMultiset<QuestKind> qtodos = EnumMultiset.copyOf(qgen.getQuests(depth), QuestKind.class);
					final Level<IntegerLevelIdentifier, Color> level = buildLevel(title, global, stable, detail, ab,
							hcc, lg, depth, questsTracker);
					out.print("Built level " + depth);
					{
						/* Print quest summary */
						final EnumMultiset<QuestKind> qdones = qgen.getDones().get(depth);
						boolean first = true;
						for (QuestKind qtodo : qtodos) {
							out.print(" ");
							if (first) {
								first = false;
								out.print("(");
							}
							out.print(qtodo + ":" + qdones.count(qtodo) + "/" + qtodos.count(qtodo));
						}
						if (!first)
							out.print(")");
					}
					{
						/* Record and print monsters */
						final Set<IAnimate> monsters = level.getMonsters();
						final EnumMultiset<MKind> mmset = EnumMultiset.noneOf(MKind.class);
						for (IAnimate monster : monsters) {
							final MKind mkind = monster.getMonsterKind();
							generatedMonsters.add(mkind);
							assert !uniques.contains(mkind) || generatedMonsters.count(mkind) <= 1 : mkind
									+ " is not unique, it got generated " + generatedMonsters.count(mkind) + " times";
							mmset.add(mkind);
						}
						if (!monsters.isEmpty())
							out.print(" " + mmset.toString());
					}
					out.println("");
					continue nextDepth;
				} catch (UnbuildableLevel e) {
					// It's okay it happens
					out.println("Skipping unbuildable level");
					nbUnbuildables++;
				}
				frustration++;
			}
			throw new UnbuildableLevel("frustration reached " + frustration + " when building level at depth " + depth);
		}

		failuresTracker[0] += nbUnbuildables;
		failuresTracker[1] += nbTrials;
	}

	private static <I extends ILevelIdentifier, T> Level<I, T> buildLevel(HTitle<I> title, Global global, IRNG stable,
			IRNG detail, ArrayBuilder<T> ab, HColorCenter<T> hcc, LevelGenerator<I, T> lg, I depth,
			EnumMap<QuestKind, int[]> questsTracker) throws UnbuildableLevel {
		final IQuestGenerator<I> qgen = lg.getQuestGenerator();
		final EnumMultiset<QuestKind> qtodos = EnumMultiset.copyOf(qgen.getQuests(depth), QuestKind.class);
		final ILevelBuildingInstructions instructions = lg.getBuildingInstructions(global.pool, depth);
		hcc.setLevelColors(lg.getGridColors(depth));
		final Dungeon dungeon = instructions.getDungeonPrepper().getDungeon();
		final int width = dungeon.getWidth();
		final int height = dungeon.getHeight();
		final Layers<T> layers = new Layers<T>(ab, width, height);
		final LevelInput<I, T> levelInput = new LevelInput<I, T>(title, global, ab, hcc, layers, width, height,
				instructions);
		final Level<I, T> level = new Level<I, T>(levelInput, lg, stable, detail, depth);

		/* Update questsTracker */
		{
			final EnumMultiset<QuestKind> qdones = qgen.getDones().get(depth);
			for (QuestKind qk : qtodos.keySet()) {
				int[] qtracker = questsTracker.get(qk);
				if (qtracker == null) {
					qtracker = new int[2];
					questsTracker.put(qk, qtracker);
				}
				qtracker[0] += qdones == null ? 0 : qdones.count(qk);
				qtracker[1] += qtodos.count(qk);
			}
		}

		return level;
	}

}
