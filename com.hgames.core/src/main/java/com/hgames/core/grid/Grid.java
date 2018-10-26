package com.hgames.core.grid;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.level.colors.ILevelColors.Layer;
import com.hgames.core.lighting.HLightSource;
import com.hgames.core.persistent.BloodSpatterLevel;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.grid.SkeletalGrid;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.FOV;
import squidpony.squidgrid.LOS;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * Holders of the various arrays needed to draw a map.
 * 
 * @author smelC
 * 
 * @param T
 *            The type of colors
 */
public final class Grid<T> extends SkeletalGrid {

	/** The main data structure */
	public final IMapCell[][] map;

	/** For every cell, by how many static torches (i.e. in walls), it is lit. */
	protected transient int[][] staticLighting;

	/**
	 * The map to give to {@link AStarSearch}. It only keeps track of walls,
	 * liquids, and traps.
	 */
	protected transient double[][] aStarSearchMap;

	/**
	 * A resistance map where walls and doors have 1.0 and every other cell has 0.0.
	 * Use for LOS of monsters, because monsters aren't affected by the dungeon's
	 * dimming light.
	 */
	/* FIXME CH WATERBORN */
	protected transient double[][] binaryResistanceMap;

	/**
	 * The resistance to light map, to compute the FOV. This map MUST be updated
	 * when {@link #map} is. It is very likely that you should update this map using
	 * {@link #computeLightResistance(IGridConfiguration, IMapCell, int)}.
	 * 
	 * <p>
	 * Blockers have 1.0, transparency is 0.0. CH: I wonder how other values are
	 * used (partial opacity) - are they ?
	 * </p>
	 */
	protected transient double[][] lightResistanceMap;

	public final IGridConfiguration config;

	/**
	 * The distance to which torches light in the corresponding level.
	 */
	protected final double torchesRadius;

	/* Should not be observed null */
	protected transient /* @Nullable */ com.hgames.core.lighting.FOV<T> colorFOV;

	private static final long serialVersionUID = -843833004208714234L;

	/**
	 * @param map
	 * @param config
	 * @param torchesRadius
	 *            The distance to which torches light in the corresponding level.
	 */
	public Grid(ArrayBuilder<T> ab, HColorCenter<T> hcc, IRNG detail, IMapCell[][] map, IGridConfiguration config,
			double torchesRadius) {
		this.map = map;
		this.config = config;

		this.torchesRadius = torchesRadius;

		init(ab, hcc, detail);
	}

	/**
	 * Method to call after creation, be it a normal creation or a deserialization.
	 */
	public void init(ArrayBuilder<T> ab, HColorCenter<?> hcc, IRNG detail) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final short szwc = (short) hcc.getLevelColors().getWalls(Layer.FG).size();

		/*
		 * We need to rebuild vanilla walls that were removed from the serialized form
		 * to reduce its size.
		 */
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				if (map[x][y] == null) {
					final short colorIdx = detail.nextShort(szwc);
					map[x][y] = new VanillaWall(colorIdx);
				}
			}
		}

		this.staticLighting = Grids.computeStaticLighting(config, map, torchesRadius);

		this.binaryResistanceMap = new double[width][height];
		this.lightResistanceMap = new double[width][height];
		this.aStarSearchMap = new double[width][height];

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final IMapCell mc = map[x][y];
				switch (mc.getMapCellKind()) {
				case CHASM:
					binaryResistanceMap[x][y] = 0.0;
					break;
				case WALL:
					binaryResistanceMap[x][y] = 1.0;
					break;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					binaryResistanceMap[x][y] = initBinaryResistance(floor);
					break;
				}
				lightResistanceMap[x][y] = computeLightResistance(config, mc, staticLighting[x][y]);
				aStarSearchMap[x][y] = initAStarSearchCell(mc);
			}
		}

		this.colorFOV = new com.hgames.core.lighting.FOV<>(ab, lightResistanceMap);
	}

	/**
	 * @return The map to give to {@link AStarSearch}.
	 */
	public double[][] getAStarSearchMap() {
		return aStarSearchMap;
	}

	/**
	 * @param c
	 * @param allowDiagonals
	 * @return A cell adjacent to {@code c}, that is a passable floor.
	 */
	public Coord findClosestWalkableToGoTo(boolean ensureSafety, Coord c, boolean allowDiagonals) {
		final Direction[] dirs = allowDiagonals ? Direction.OUTWARDS : Direction.CARDINALS;
		nextDir: for (Direction d : dirs) {
			final int x = c.x + d.deltaX;
			final int y = c.y + d.deltaY;
			if (!isInGrid(x, y))
				continue;
			final IMapCell mc = map[x][y];
			if (mc == null) {
				assert false;
				continue;
			}
			if (isValidDestinationForWalker(mc, ensureSafety))
				return Coord.get(x, y);
		}
		return null;
	}

	/**
	 * This method only check walls. It does not check presence of monsters.
	 * 
	 * @param x
	 *            The starting X-coordinate.
	 * @param y
	 *            The starting Y-coordinate.
	 * @param d
	 * @return Whether move {@code d} from {@code (x,y)} is possible. If {@code d}
	 *         is {@link Direction#UP_LEFT}, this checks whether x+Direction.UP and
	 *         x+Direction.RIGHT are walkables.
	 * 
	 *         If {@code null} is returned, this means the move is possible.
	 *         Otherwise the blocking direction is returned.
	 */
	public /* @Nullable */ Direction isDiagonalMoveStaticallyPossible(int x, int y, Direction d) {
		assert d.isDiagonal();
		final Direction must1 = d.hasDown() ? Direction.DOWN : Direction.UP;
		final Coord check1 = Coord.get(x + must1.deltaX, y + must1.deltaY);
		if (staticallyBlocksDiagonalMove(check1))
			return must1;
		final Direction must2 = d.hasLeft() ? Direction.LEFT : Direction.RIGHT;
		final Coord check2 = Coord.get(x + must2.deltaX, y + must2.deltaY);
		if (staticallyBlocksDiagonalMove(check2))
			return must2;
		return null;
	}

	/**
	 * Avoid calling this method. Prefer {@link Level#set(int, int, IMapCell)}
	 * that'll update the raw map too.
	 * 
	 * Sets {@code mc} as the new cell at {@code (x, y)}.
	 */
	public boolean set(int x, int y, IMapCell mc) {
		if (DungeonUtility.inLevel(map, x, y)) {
			map[x][y] = mc;
			update(x, y);
			return true;
		} else {
			Global.errLog(Tags.GAME, "Cannot set new map cell at " + x + "," + y);
			return false;
		}
	}

	/**
	 * Update data related to cell {@code (x, y)}.
	 */
	public void update(int x, int y) {
		final IMapCell mc = map[x][y];
		binaryResistanceMap[x][y] = initBinaryResistance(mc);
		lightResistanceMap[x][y] = computeLightResistance(config, mc, staticLighting[x][y]);
		aStarSearchMap[x][y] = initAStarSearchCell(mc);
	}

	/**
	 * Moves {@code ge} to {@code cdest}. The move must be valid already.
	 * 
	 * @param ge
	 * @param cdest
	 * @return Whether the move could be done. It should always be {@code true},
	 *         otherwise you're screwing up.
	 */
	public boolean move(IAnimate ge, Coord cdest) {
		final int xsrc = ge.getX();
		final int ysrc = ge.getY();
		final int xdest = cdest.x;
		final int ydest = cdest.y;

		final IMapCell.ChasmOrFloor src;
		{
			final IMapCell src_ = map[xsrc][ysrc];
			switch (src_.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				break;
			case WALL:
				Global.log(Tags.GAME, "Trying to move an animate element from a wall!", true);
				return false;
			}
			src = (IMapCell.ChasmOrFloor) src_;
		}

		final IMapCell.ChasmOrFloor dest;
		{
			final IMapCell dest_ = map[xdest][ydest];
			switch (dest_.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				break;
			case WALL:
				Global.log(Tags.GAME, "Trying to move an animate element into a wall!", true);
				return false;
			}
			dest = (IMapCell.ChasmOrFloor) dest_;
		}

		final IAnimate srcWalker = src.getWalker();
		if (srcWalker == null) {
			/*
			 * FIXME TRY TO RECOVER WHEN HAPPENS (MOVE DURING A TELEPORTATION)
			 */
			Global.log(Tags.GAME, ge + " is supposed to be at " + xsrc + "," + ysrc + ", but I cannot find it!", true);
			return false;
		}

		assert srcWalker != null : "Invalid move: " + ge + " isn't at " + ge.toCoord();

		assert srcWalker == ge;
		/* Remove walker */
		src.removeWalker();
		/* Add walker */
		dest.addWalker(srcWalker);

		/* Update data according to change */
		lightResistanceMap[xsrc][ysrc] = computeLightResistance(config, src, staticLighting[xsrc][ysrc]);

		ge.setXY(xdest, ydest);

		/* Update data according to change */
		lightResistanceMap[xdest][ydest] = computeLightResistance(config, dest, staticLighting[xdest][ydest]);

		return true;
	}

	/**
	 * You should not call this method directly, call
	 * {@link Level#remove(Game, IAnimate, boolean, Coord, boolean)} instead.
	 * 
	 * @param ae
	 * @param kill
	 * @param c
	 *            The location of {@code ae} to consider, or {@code null} to use
	 *            {@link IAnimate#toCoord()}.
	 */
	public void remove(IAnimate ae, boolean kill, /* @Nullable */Coord c) {
		final int x = c == null ? ae.getX() : c.x;
		final int y = c == null ? ae.getY() : c.y;

		final IMapCell mc = map[x][y];
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			((IMapCell.ChasmOrFloor) mc).remove(ae, kill);
			return;
		case WALL:
			assert false;
			Global.errLog(Tags.GAME, "Trying to remove an animate element from a wall. Not doing it.");
			return;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * Don't call this method directly, call
	 * {@link Level#destroy(IRNG, DestroyKind, int, int, FloorTerrain)} instead.
	 * This method doesn't destroy a wall that is on the map's edge. It replaces it
	 * with a vanilla wall.
	 * 
	 * @param novelTerrain
	 *            The terrain to put or null for none. Can always be null when
	 *            {@code dry} holds.
	 * @return Whether it was done.
	 */
	public boolean destroy(DestroyKind what, int x, int y, /* @Nullable */ FloorTerrain novelTerrain, boolean dry) {
		assert DungeonUtility.inLevel(map, x, y);
		final IMapCell now = map[x][y];
		switch (what) {
		case BENCH:
		case DOOR:
		case TOMB:
			switch (now.getMapCellKind()) {
			case FLOOR:
				final IMapCell.Floor now_ = (IMapCell.Floor) now;
				boolean result = false;
				boolean needUpdate = false;
				/*
				 * We don't make the assumption that bench, door, and tomb are exclusive; even
				 * if they are.
				 */
				if (now_.hasAttribute(FloorAttribute.DOOR)) {
					needUpdate |= true;
					result |= true;
					if (!dry)
						now_.removeDoor();
				}
				final boolean benchDo = what == DestroyKind.BENCH
						&& UnsafeMapCell.hasTerrain(now_, FloorTerrain.Kind.BENCH);
				final boolean tombDo = what == DestroyKind.TOMB
						&& UnsafeMapCell.hasTerrain(now_, FloorTerrain.Kind.TOMB);
				if (benchDo || tombDo) {
					result |= true;
					needUpdate |= true;
					if (!dry)
						/* Remove/replace bench or tomb */
						now_.setStackTerrain(novelTerrain == null ? null : novelTerrain);
				}
				if (needUpdate && !dry) {
					/* To recompute stuff */
					update(x, y);
				}
				return result;
			case CHASM:
			case WALL:
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(now);
		case WALL:
			switch (now.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				return false;
			case WALL:
				if (!dry)
					/* Create a fresh cell */
					set(x, y,
							isOnEdge(x, y) ? new VanillaWall((short) 0) : new IMapCell.Floor((short) 0, novelTerrain));
				return true;
			}
			throw Utils.newUnmatchedMapCellKind(now);
		}
		throw Utils.newUnmatchedISE(what);
	}

	private transient FOV fov;

	/**
	 * @param monster
	 *            {@code true} if the FOV is for a monster.
	 * @param x
	 * @param y
	 * @param sightDistance
	 *            The distance to which to see.
	 * @return The FOV from position {@code (x,y)}.
	 */
	public double[][] calculateFOV(boolean monster, int x, int y, double sightDistance, boolean forceReinit) {
		if (fov == null || forceReinit)
			fov = new FOV();
		return fov.calculateFOV(monster ? binaryResistanceMap : lightResistanceMap, x, y, sightDistance);
	}

	/**
	 * @return Whether {@code target} is visible from {@code start}.
	 */
	public boolean calculateLOS(IAnimate start, IAnimate target) {
		return calculateLOS(!start.isPlayer(), start.getX(), start.getY(), target.getX(), target.getY());
	}

	/**
	 * @return Whether {@code target} is visible from {@code start}.
	 */
	public boolean calculateLOS(IAnimate start, Coord target) {
		return calculateLOS(!start.isPlayer(), start.getX(), start.getY(), target.x, target.y);
	}

	/** The last {@link LOS} used, to be able to retrieve its path */
	private transient LOS lastLOS;

	/**
	 * @param monster
	 *            Whether {@code (startx, starty)} is a monster.
	 * @return Whether {@code (targetx, targety)} is visible from
	 *         {@code (startx, starty)}.
	 */
	public boolean calculateLOS(boolean monster, int startx, int starty, int targetx, int targety) {
		final double[][] resistanceMap = monster ? binaryResistanceMap : lightResistanceMap;
		if (resistanceMap == null) {
			Global.log(Tags.GAME, "Grid isn't initialized when requesting LOS for a " + (monster ? "monster" : "player")
					+ ". This is a serious bug, but I'll circumvent it. Please correct me though.", true);
			return monster ? false : true;
		}
		lastLOS = new LOS();
		return lastLOS.isReachable(resistanceMap, startx, starty, targetx, targety);
	}

	/**
	 * @return The last LOS calculated. Beware that this is a reference to
	 *         {@link LOS}'s internal state. Or null if unavailable.
	 */
	public /* @Nullable */ LinkedList<Coord> getLastLOS() {
		return lastLOS == null ? null : lastLOS.getLastPath();
	}

	/**
	 * {@code (x,y)} might not be valid.
	 * 
	 * @param x
	 * @param y
	 */
	public <I extends ILevelIdentifier> void increaseBloodSpatter(HTitle<I> title, I levelID, int x, int y) {
		if (0 <= x && x < map.length && 0 <= y && y < map[0].length) {
			switch (title.getKind()) {
			case DM:
				if (((IntegerLevelIdentifier) levelID).getDepth().intValue() == DMTitle.MAX_DEPTH
						&& map[x][y].getMapCellKind() == MapCellKind.WALL)
					/* No wall spattering in last level of DM */
					return;
				break;
			case RVE:
				break;
			}
			map[x][y].increaseBloodSpatter();
		}
	}

	/** Discard any color-lighting data. */
	public void clearColorLighting() {
		if (colorFOV != null)
			colorFOV.clear();
	}

	/**
	 * @param sources
	 *            The light sources.
	 */
	public void updateColorLighting(final HColorCenter<T> hcc, List<HLightSource> sources) {
		if (sources == null)
			/* Cannot do */
			return;
		if (colorFOV == null) {
			assert false;
			/* Cannot do */
			return;
		}
		colorFOV.computeFOV(hcc, sources);
		// System.out.println(colorFOV.toString());
	}

	/**
	 * @return For every cell, the current coloring at this cell. Can be null and is
	 *         shallow (i.e. inner arrays can be null).
	 */
	public /* @Nullable */ T[][] getColorLighting() {
		return colorFOV == null ? null : colorFOV.getColorLighting();
	}

	public /* @Nullable */ com.hgames.core.lighting.FOV<T> getColorFOV() {
		return colorFOV;
	}

	/**
	 * @return For every cell, by how many static torches (i.e. in walls) this cell
	 *         is lit.
	 */
	public int[][] getStaticLighting() {
		return staticLighting;
	}

	public IMapCell getCellAt(int x, int y) {
		if (isInGrid(x, y))
			return map[x][y];
		else
			return null;
	}

	public IMapCell getCellAt(Coord c) {
		if (isInGrid(c))
			return map[c.x][c.y];
		else
			return null;
	}

	@Override
	public int getWidth() {
		return map.length;
	}

	@Override
	public int getHeight() {
		return getWidth() == 0 ? 0 : map[0].length;
	}

	/**
	 * @param config
	 *            The configuration to use, or null for none.
	 * @param nbTorches
	 *            The number of torches that lit {@code nbTorches}. 0 if
	 *            unavailable.
	 */
	public static double computeLightResistance(/* @Nullable */ IGridConfiguration config, IMapCell mc, int nbTorches) {
		/* This calculation is a key part of the vision of players. */
		double base = (config == null ? 0 : config.getDefaultLightResistance()) - (nbTorches * 0.3);
		switch (mc.getMapCellKind()) {
		case CHASM:
			return Math.max(0, base);
		case FLOOR:
			final Floor f = (Floor) mc;
			double result = base;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (f.hasAttribute(fa)) {
					switch (fa) {
					case BARREL:
							   /* Use for beam-passness */
						       result += 0.5;
						       continue;
					case DOOR: return 1.0;
					case DECAL: case ITEM: case ON_FIRE: case PASSIVE_TRAP: case TRAP:
						/* Doesn't contribute resistance */
						continue;
					}
					throw Utils.newUnmatchedISE(fa);
				}
			}
			return Math.max(0, result);
		case WALL:
			return 1.0;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean isValidDestinationForWalker(IMapCell mc, boolean ensureSafety) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (floor.hasAttribute(fa)) {
					switch (fa) {
					case DECAL: case DOOR: case ITEM:
						/* Always acceptable */
						continue;
					case BARREL: case ON_FIRE:
						/* Never acceptable */
						continue;
					case PASSIVE_TRAP: case TRAP:
						if (ensureSafety)
							return false;
						/* Acceptable if safety isn't being checked */
						continue;
					}
				}
			}
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop != null) {
				switch (lop.kind) {
				case CHASM_NEIGHBOR:
				case DEEP_WATER:
				case LAVA:
					return false;
				case BENCH:
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					break;
				}
			}
			return true;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private char[][] project() {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final char[][] result = new char[width][height];
		final CellDrawingConfiguration cdc = new IPixelsDrawingConfiguration.Impl(config, false, null, true,
				BloodSpatterLevel.getDefault());
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++)
				result[x][y] = map[x][y].toDraw(cdc);
		}
		return result;
	}

	private boolean staticallyBlocksDiagonalMove(Coord c) {
		if (Grids.isInGrid(map, c)) {
			final IMapCell mc = map[c.x][c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				return false;
			case WALL:
				return true;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		} else
			return true;
	}

	@Override
	public String toString() {
		return Grids.printc(project());
	}

	@SuppressWarnings("unused")
	private static boolean allAtXY(int x, int y, Collection<IAnimate> allElements) {
		for (IAnimate ge : allElements) {
			if (ge.getX() != x || ge.getY() != y)
				return false;
		}
		return true;
	}

	private static double initBinaryResistance(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
			return 0.0;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.hasAttribute(FloorAttribute.DOOR) ? 1.0 : 0.0;
		case WALL:
			return 1.0;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	private static double initAStarSearchCell(IMapCell mc) {
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return 0.0;
		case WALL:
			return -1.0;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

}
