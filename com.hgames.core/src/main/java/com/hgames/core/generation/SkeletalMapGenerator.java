package com.hgames.core.generation;

import java.util.HashSet;
import java.util.Queue;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.level.AvailableZones;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.MapGenerator;
import com.hgames.core.level.Searchs;
import com.hgames.lib.log.ILogger;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.generation.map.lifetime.Eternity;
import com.hgames.rhogue.generation.map.lifetime.OneShot;
import com.hgames.rhogue.generation.map.rgenerator.CaveChasmRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.CircularRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.RectangleRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.ShallowRoomGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.AStarSearch.SearchType;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Class to share code in implementations of {@link MapGenerator}.
 * 
 * @author smelC
 *
 * @param <I>
 */
public abstract class SkeletalMapGenerator<I extends ILevelIdentifier> implements MapGenerator<I> {

	/** Constants used for identifiers of {@link DelegatingRoomGenerator}. Should be unique */
	public static final int CHAOS_FAIRY_ROOM = 0;
	public static final int LOCKED_TREASURE_CHOICE_ROOM = CHAOS_FAIRY_ROOM + 1;
	public static final int LOCKED_PRISONER_ROOM = LOCKED_TREASURE_CHOICE_ROOM + 1;
	public static final int DEFENDED_REWARD_ROOM = LOCKED_PRISONER_ROOM + 1;
	public static final int PACKED_MONSTERS_ROOM = DEFENDED_REWARD_ROOM + 1;

	@Override
	public final DungeonPrepper getDungeonPrepper(DungeonGenerator dg) throws UnbuildableLevel {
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

	protected DungeonGenerator buildDungeonGenerator(IRNG stable, I depth) {
		final int width = getLevelSize(stable, depth, true);
		final int height = getLevelSize(stable, depth, false);
		final DungeonGenerator dg = new DungeonGenerator(stable, width, height);
		return dg;
	}

	protected void configureDungeonGenerator(IRNG stable, I depth, DungeonGenerator dg) {
		dg.setLogger(buildDGLogger());
		if (installRectangleRoomGenerator(depth))
			dg.installRoomGenerator(new RectangleRoomGenerator(), 1, Eternity.INSTANCE);

		// Circular room
		if (stable.nextBoolean()) dg.installRoomGenerator(new CircularRoomGenerator(), 1, new OneShot());

		// Now go on with custom configuration

		final int wp = getWaterPercentage(stable, depth);
		dg.setWaterObjective(0 < wp, wp, 1, 0);

		dg.setGrassObjectives(getGrassPercentage(stable, depth), -1);
		dg.setDoorProbability(getDoorsPercentage(stable, depth));

		final int[] chasms = getChasms(stable, depth);
		if (chasms != null) {
			for (int i = 0; i < chasms.length; i++) {
				final IRoomGenerator generator = stable.nextBoolean() ?
					new ShallowRoomGenerator(new RectangleRoomGenerator(), true) :
					new CaveChasmRoomGenerator();
				dg.installRoomGenerator(generator, 1, new OneShot());
			}
		}
	}

	/**
	 * @param depth
	 * @return An array as long as the number of chasms requested, with the
	 *         percentage of the map they should fill.
	 */
	protected abstract /* @Nullable */ int[] getChasms(IRNG stable, I depth);

	protected abstract int getDoorsPercentage(IRNG stable, I depth);

	protected abstract int getGrassPercentage(IRNG stable, I depth);

	@SuppressWarnings("unused")
	protected final int getHighGrassPercentage(IRNG stable, I depth) {
		// Not coded for the moment
		return 0;
	}

	protected abstract int getLevelSize(IRNG stable, I depth, boolean widthOrHeight);

	protected abstract int getWaterPercentage(IRNG stable, I depth);

	protected boolean installRectangleRoomGenerator(@SuppressWarnings("unused") I depth) {
		return true;
	}

	private ILogger buildDGLogger() {
		return new ILogger() {
			@Override
			public void debugLog(String tag, String s) {
				if (Global.EXTRA_DEBUG)
					Global.log(tag, s, false);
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
			public void infoLog(String tag, String s) {
				Global.logIfDebug(tag, s, false);
			}
	
			@Override
			public boolean isDebugEnabled() {
				return Global.EXTRA_DEBUG;
			}
	
			@Override
			public boolean isErrEnabled() {
				return true;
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
			public void warnLog(String tag, String s) {
				Global.logIfDebug(tag, s, false);
			}
		};
	}

	private static Queue<Coord> findCardinalPath(double[][] map, Coord src, Coord dst) {
		return new AStarSearch(map, SearchType.MANHATTAN).path(src.x, src.y, dst.x, dst.y);
	}

}
