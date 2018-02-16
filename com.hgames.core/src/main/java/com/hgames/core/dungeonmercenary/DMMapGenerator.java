package com.hgames.core.dungeonmercenary;

import java.util.HashSet;
import java.util.Queue;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.ForestColors;
import com.hgames.core.color.MudColors;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.Level;
import com.hgames.core.level.MapGenerator;
import com.hgames.core.level.Searchs;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.log.ILogger;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.Dungeon;
import com.hgames.rhogue.generation.map.DungeonGenerator;
import com.hgames.rhogue.generation.map.DungeonGenerator.Complexity;
import com.hgames.rhogue.generation.map.DungeonSymbol;
import com.hgames.rhogue.generation.map.lifetime.Eternity;
import com.hgames.rhogue.generation.map.lifetime.OneShot;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.RectangleRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.ShallowRoomGenerator;

import squidpony.squidgrid.mapping.styled.TilesetType;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class DMMapGenerator implements MapGenerator {

	protected final IRNG stable;
	protected static final PriorityCell<Pair<Coord, Coord>> PCELL2 = PriorityCell.createEmpty();

	// private static int seed = 513;

	public DMMapGenerator(IRNG stable) {
		this.stable = stable; // new RNG(3100832419855263131l);
	}

	/** Constants used for identifiers of {@link DelegatingRoomGenerator} */
	static final int CHAOS_FAIRY_ROOM = 0;
	public static final int LOCKED_TREASURE_CHOICE_ROOM = CHAOS_FAIRY_ROOM + 1;
	public static final int LOCKED_PRISONER_ROOM = LOCKED_TREASURE_CHOICE_ROOM + 1;

	@Override
	public DungeonGenerator getDungeonGenerator(int depth) {
		final int width = getLevelSize(depth, true);
		final int height = getLevelSize(depth, false);
		final DungeonGenerator dg = new DungeonGenerator(stable, width, height);
		if (depth == 1)
			dg.setComplexity(Complexity.BABY);
		else if (depth == 2)
			dg.setComplexity(Complexity.KID);
		dg.setLogger(buildDGLogger());
		// Install a default room generator.
		dg.installRoomGenerator(new RectangleRoomGenerator(), 1, Eternity.INSTANCE);

		// Now go on with custom configuration

		final int wp = getWaterPercentage(depth);
		dg.setWaterObjective(0 < wp, wp, 1, 0);

		dg.setGrassObjectives(getGrassPercentage(depth), -1);
		dg.setDoorProbability(getDoorsPercentage(depth));

		final int[] chasms = getChasms(depth);
		if (chasms != null)
			dg.installRoomGenerator(new ShallowRoomGenerator(new RectangleRoomGenerator(), true), 1, new OneShot());

		return dg;
	}

	@Override
	public DungeonPrepper getDungeonPrepper(DungeonGenerator dg) throws UnbuildableLevel {
		final Dungeon dungeon = dg.generate();
		if (dungeon == null)
			throw new UnbuildableLevel(dg.getClass() + " returned null");
		// final char[][] baseMap;
		// if (4 <= depth && depth <= 7) {
		/* Undead desolation */
		// if (Global.DEBUG)
		// Global.infoLog(Tags.GENERATION, "Using map generator for 4 <= depth
		// <= 7");
		// final MixedGenerator mg = new MixedGenerator(width, height, stable);
		// mg.putBoxRoomCarvers(getBoxRoomCarvers(depth));
		// mg.putCaveCarvers(getCaveCarvers(depth));
		// mg.putRoundRoomCarvers(getRoundRoomCarvers(depth));
		// mg.putWalledBoxRoomCarvers(getWalledBoxRoomCarvers(depth));
		// mg.putWalledRoundRoomCarvers(getWalledRoundRoomCarvers(depth));
		// baseMap = mg.generate();
		// } else {
		// baseMap = null;
		// Global.infoLog(Tags.GENERATION, "Using map generator for depth < 4 &&
		// 8 <= depth");
		// }
		// final char[][] result = baseMap == null ?
		// dg.generate(getTilesetType(depth)) : dg.generate(baseMap);

		final HashSet<Coord> betweenStairs;
		{
			final DungeonSymbol[][] map = dungeon.getMap();
			final double[][] stairsMap = Searchs.astarMapForStairsPath(map);
			final Queue<Coord> path = findCardinalPath(stairsMap, dungeon.getStair(true), dungeon.getStair(false));
			if (path == null) {
				if (Global.DEBUG)
					Global.errLog(Tags.GENERATION, "Discarding a level " + dungeon.dirtyPrint());
				throw new UnbuildableLevel("Cannot find path between stairs");
			}
			betweenStairs = Utils.toHashSet(path);
		}

		final AvailableZones availables = new AvailableZones(dg, dungeon);
		final DungeonPrepper gmap = new DungeonPrepper(dg, dungeon, availables, betweenStairs);

		return gmap;
	}

	@Override
	public /* @Nullable */ TilesetType getTilesetType(int depth) {
		if (depth <= 4)
			return TilesetType.DEFAULT_DUNGEON;
		else if (depth <= 6) {
			Global.errLog(Tags.GENERATION, "Unexpected state in " + getClass().getSimpleName() + "::getTilesetType");
			return TilesetType.DEFAULT_DUNGEON;
		} else
			return TilesetType.DEFAULT_DUNGEON;
	}

	@Override
	public int getWaterPercentage(int depth) {
		if (Level.STARTING_DEPTH == depth) {
			/*
			 * There's always water at depth 1 to show how the rendering is so kewwwl
			 */
			return 10;
		} else if (MudColors.START_DEPTH == depth) {
			/* Always water, because it looks kewwwwl */
			return 15;
		} else if (Level.MAX_DEPTH == depth)
			return 0;
		else {
			if (stable.nextInt(3) == 0)
				return 15 + stable.nextInt(10);
			else
				return 0;
		}
	}

	@Override
	public int getGrassPercentage(int depth) {
		int result = 15;
		if (2 <= depth && depth <= 4)
			result += (depth - 1) * 5;
		return result;
	}

	@Override
	public int getHighGrassPercentage(int depth) {
		// Not coded for the moment
		return 0;
	}

	@Override
	public int getDoorsPercentage(int depth) {
		int result = 50;
		if (2 <= depth && depth <= 4)
			result -= (depth - 1) * 10;
		return result;
	}

	@Override
	public /* @Nullable */ int[] getChasms(int depth) {
		if (depth == 1) {
			final int[] result = { 40 };
			return result;
		} else if (depth == 2) {
			// For the chaos fairy
			final int[] result = { 30 };
			return result;
		} else if (ForestColors.STARTING_DEPTH <= depth && depth <= ForestColors.END_DEPTH) {
			/* No chasm in the forest */
			return null;
		} else {
			if (stable.nextBoolean()) {
				final int[] result = new int[stable.nextInt(3) + 1];
				for (int i = 0; i < result.length; i++)
					result[i] = 10 + stable.nextInt(15);
				return result;
			} else {
				return null;
			}
		}
	}

	/*
	 * We want the map to look more and more cave-like when depth grows from 4 to 7
	 */
	// XXX CH Reuse me
	@SuppressWarnings("unused")
	private int getBoxRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 4;
		case 5:
			return 3;
		case 6:
			return 2;
		case 7:
			return 1;
		default:
			Global.errLog(Tags.GENERATION, "Unexpected state in AMAMapGenerator#getBoxRoomCarvers");
			return 0;
		}
	}

	// XXX CH Reuse me
	@SuppressWarnings("unused")
	private int getCaveCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 2;
		case 6:
			return 3;
		case 7:
			return 4;
		default:
			Global.errLog(Tags.GENERATION, "Unexpected state in AMAMapGenerator#getCaveCarvers");
			return 0;
		}
	}

	// XXX CH Reuse me
	@SuppressWarnings("unused")
	private int getRoundRoomCarvers(int depth) {
		return 0;
	}

	// XXX CH Reuse me
	@SuppressWarnings("unused")
	private int getWalledBoxRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 4;
		case 5:
			return 3;
		case 6:
			return 2;
		case 7:
			return 1;
		default:
			Global.errLog(Tags.GENERATION, "Unexpected state in AMAMapGenerator#getWalledBoxRoomCarvers");
			return 0;
		}
	}

	// XXX CH Reuse me
	@SuppressWarnings("unused")
	private int getWalledRoundRoomCarvers(int depth) {
		switch (depth) {
		case 4:
			return 1;
		case 5:
			return 2;
		case 6:
			return 3;
		case 7:
			return 4;
		default:
			Global.errLog(Tags.GENERATION, "Unexpected state in AMAMapGenerator#getWalledRoundRoomCarvers");
			return 0;
		}
	}

	private ILogger buildDGLogger() {
		return new ILogger() {
			@Override
			public void debugLog(String tag, String s) {
				if (Global.EXTRA_DEBUG)
					Global.log(tag, s, false);
			}

			@Override
			public void infoLog(String tag, String s) {
				Global.logIfDebug(tag, s, false);
			}

			@Override
			public void warnLog(String tag, String s) {
				Global.logIfDebug(tag, s, false);
			}

			@Override
			public void errLog(String tag, String s) {
				Global.errLog(tag, s);
			}

			@Override
			public void errLog(String tag, String s, Throwable t) {
				Global.log(tag, s, t);
			}

			@Override
			public boolean isDebugEnabled() {
				return Global.EXTRA_DEBUG;
			}

			@Override
			public boolean isInfoEnabled() {
				return Global.DEBUG;
			}

			@Override
			public boolean isWarnEnabled() {
				return Global.DEBUG;
			}

			@Override
			public boolean isErrEnabled() {
				return true;
			}
		};
	}

	static int getLevelSize(int depth, boolean widthOrHeight) {
		if (ForestColors.STARTING_DEPTH + 1 <= depth && depth <= ForestColors.END_DEPTH)
			return 40;
		else if (depth == 1)
			return widthOrHeight ? 40 : 25;
		else if (depth == 2)
			return widthOrHeight ? 45 : 25;
		else
			return widthOrHeight ? 50 : 25;
	}

	private static Queue<Coord> findCardinalPath(double[][] map, Coord src, Coord dst) {
		return new AStarSearch(map, SearchType.MANHATTAN).path(src.x, src.y, dst.x, dst.y);
	}
}
