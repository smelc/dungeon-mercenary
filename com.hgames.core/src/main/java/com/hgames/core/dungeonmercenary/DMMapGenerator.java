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
import com.hgames.core.level.MapGenerator;
import com.hgames.core.level.Searchs;
import com.hgames.core.title.HTitle;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.log.ILogger;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator.Complexity;
import com.hgames.rhogue.generation.map.lifetime.Eternity;
import com.hgames.rhogue.generation.map.lifetime.OneShot;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.RectangleRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.ShallowRoomGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class DMMapGenerator<I extends ILevelIdentifier> implements MapGenerator<I> {

	protected final HTitle<I> title;
	protected final IRNG stable;
	protected static final PriorityCell<Pair<Coord, Coord>> PCELL2 = PriorityCell.createEmpty();

	public DMMapGenerator(HTitle<I> title, IRNG stable) {
		this.title = title;
		this.stable = stable;
	}

	/** Constants used for identifiers of {@link DelegatingRoomGenerator} */
	static final int CHAOS_FAIRY_ROOM = 0;
	public static final int LOCKED_TREASURE_CHOICE_ROOM = CHAOS_FAIRY_ROOM + 1;
	public static final int LOCKED_PRISONER_ROOM = LOCKED_TREASURE_CHOICE_ROOM + 1;
	public static final int DEFENDED_REWARD_ROOM = LOCKED_PRISONER_ROOM + 1;

	@Override
	public DungeonGenerator getDungeonGenerator(I depth) {
		switch (title.getKind()) {
		case DM:
			final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
			final int width = getLevelSize(depth_, true);
			final int height = getLevelSize(depth_, false);
			final DungeonGenerator dg = new DungeonGenerator(stable, width, height);
			@SuppressWarnings("unchecked")
			final LinearTitle<I> linear = (LinearTitle<I>) title;
			if (linear.isFirst(depth))
				dg.setComplexity(Complexity.BABY);
			else if (depth_ == 2)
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
		throw Utils.newUnmatchedTitle(title);
	}

	@Override
	public DungeonPrepper getDungeonPrepper(DungeonGenerator dg) throws UnbuildableLevel {
		final Dungeon dungeon = dg.generate();
		if (dungeon == null)
			throw new UnbuildableLevel(dg.getClass() + " returned null");

		final HashSet<Coord> betweenStairs;
		{
			final DungeonSymbol[][] map = dungeon.getMap();
			final double[][] stairsMap = Searchs.astarMapForStairsPath(map);
			final Queue<Coord> path = findCardinalPath(stairsMap, dungeon.getStair(true), dungeon.getStair(false));
			if (path == null) {
				if (Global.DEBUG)
					Global.errLog(Tags.GENERATION, "Discarding a level " + dungeon.dirtyPrint("\n"));
				throw new UnbuildableLevel("Cannot find path between stairs");
			}
			betweenStairs = Utils.toHashSet(path);
		}

		final AvailableZones availables = new AvailableZones(dg, dungeon);
		final DungeonPrepper gmap = new DungeonPrepper(dg, dungeon, availables, betweenStairs);

		return gmap;
	}

	@Override
	public int getWaterPercentage(I depth) {
		switch (title.getKind()) {
		case DM:
			@SuppressWarnings("unchecked")
			final LinearTitle<I> linear = (LinearTitle<I>) title;
			if (linear.isFirst(depth)) {
				/*
				 * There's always water at depth 1 to show how the rendering is so kewwwl
				 */
				return 10;
			} else if (MudColors.START_DEPTH == ((IntegerLevelIdentifier) depth).getDepth().intValue()) {
				/* Always water, because it looks kewwwwl */
				return 15;
			} else if (linear.isLast(depth))
				return 0;
			else {
				if (stable.nextInt(3) == 0)
					return 15 + stable.nextInt(10);
				else
					return 0;
			}
		}
		throw Utils.newUnmatchedTitle(title);
	}

	@Override
	public int getGrassPercentage(I depth) {
		int result = 15;
		switch (title.getKind()) {
		case DM:
			final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
			if (2 <= depth_ && depth_ <= 4)
				result += (depth_ - 1) * 5;
			break;
		}
		return result;
	}

	@Override
	public int getHighGrassPercentage(I depth) {
		// Not coded for the moment
		return 0;
	}

	@Override
	public int getDoorsPercentage(I depth) {
		int result = 50;
		switch (title.getKind()) {
		case DM:
			final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
			if (2 <= depth_ && depth_ <= 4)
				result -= (depth_ - 1) * 10;
			break;
		}
		return result;
	}

	@Override
	public /* @Nullable */ int[] getChasms(I depth) {
		switch (title.getKind()) {
		case DM:
			final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
			if (depth_ == 1) {
				final int[] result = { 40 };
				return result;
			} else if (depth_ == 2) {
				// For the chaos fairy
				final int[] result = { 30 };
				return result;
			} else if (ForestColors.STARTING_DEPTH <= depth_ && depth_ <= ForestColors.END_DEPTH) {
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
		throw Utils.newUnmatchedTitle(title);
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
