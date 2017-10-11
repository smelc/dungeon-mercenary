package com.hgames.core.grid;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Positioned;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.grid.ILevelColors.Layer;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.wall.VanillaWall;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.grid.DoerInACenteredRectangle;
import com.hgames.rhogue.grid.SkeletalGrid;
import com.hgames.rhogue.lighting.ILightSource;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.FOV;
import squidpony.squidgrid.LOS;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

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
	 * Blockers have 1.0, transparency is 0.0.
	 * </p>
	 */
	protected transient double[][] lightResistanceMap;

	public final IGridConfiguration config;

	/**
	 * The distance to which torches light in the corresponding level.
	 */
	protected final double torchesRadius;

	protected transient T[][] colorLighting;

	/** Lazily allocated */
	private transient /* @Nullable */ DoerInACenteredRectangle lightClearer;
	/** Lazily allocated */
	private transient /* @Nullable */ LightingSetter lightSetter;

	private static final int LIGHT_DISTANCE = 5;

	private static final long serialVersionUID = -843833004208714234L;

	/**
	 * @param map
	 * @param config
	 * @param torchesRadius
	 *            The distance to which torches light in the corresponding level.
	 */
	public Grid(HColorCenter<?> hcc, RNG detail, IMapCell[][] map, IGridConfiguration config, double torchesRadius) {
		this.map = map;
		this.config = config;

		this.torchesRadius = torchesRadius;

		init(hcc, detail);
	}

	/**
	 * Method to call after creation, be it a normal creation or a deserialization.
	 */
	public void init(HColorCenter<?> hcc, RNG detail) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final int szwc = hcc.getLevelColors().getWalls(Layer.FG).size();

		/*
		 * We need to rebuild vanilla walls that were removed from the serialized form
		 * to reduce its size.
		 */
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				if (map[x][y] == null) {
					final int colorIdx = detail.nextInt(szwc);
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
	public Coord findClosestWalkableToGoTo(Coord c, boolean allowDiagonals) {
		final Direction[] dirs = allowDiagonals ? Direction.OUTWARDS : Direction.CARDINALS;
		nextDir: for (Direction d : dirs) {
			final int x = c.x + d.deltaX;
			final int y = c.y + d.deltaY;
			if (!isInGrid(x, y))
				continue;
			final IMapCell mc = map[x][y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case WALL:
				continue;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				for (FloorAttribute fa : FloorAttribute.values()) {
					if (floor.hasAttribute(fa)) {
						switch (fa) {
						case ITEM:
							continue;
						case BARREL:
						case DOOR:
						case ON_FIRE:
						case TRAP:
							continue nextDir;
						}
					}
				}
				final FloorTerrain lop = floor.getLiquidOrPlant();
				if (lop != null) {
					switch (lop.kind) {
					case BENCH:
					case CHASM_NEIGHBOR:
					case DEEP_WATER:
					case TOMB:
					case LAVA:
						continue nextDir;
					case GRASS:
					case GRAVAS:
					case HIGH_GRASS:
					case MUD:
					case SHALLOW_WATER:
						break;
					}
				}
				return Coord.get(x, y);
			}
			throw Utils.newUnmatchedMapCellKind(mc);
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
	 * {@link Level#destroy(RNG, DestroyKind, int, int, FloorTerrain)} instead. This
	 * method doesn't destroy a wall that is on the map's edge. It replaces it with
	 * a vanilla wall.
	 * 
	 * @param novelTerrain
	 *            The terrain to put.
	 * @return Whether it was done. It must be true, otherwise you're screwing up.
	 */
	public boolean destroy(DestroyKind what, int x, int y, /* @Nullable */ FloorTerrain novelTerrain) {
		assert DungeonUtility.inLevel(map, x, y);
		final IMapCell now = map[x][y];
		switch (what) {
		case DOOR:
			switch (now.getMapCellKind()) {
			case FLOOR:
				final IMapCell.Floor now_ = (IMapCell.Floor) now;
				if (now_.hasAttribute(FloorAttribute.DOOR)) {
					now_.removeDoor();
					/* To recompute stuff */
					update(x, y);
					return true;
				} else {
					Global.infoLog(Tags.GAME, "Supposed to destroy a door at " + x + "," + y
							+ ", but cell has none (concurrency issue ?).");
					return false;
				}
			case CHASM:
			case WALL:
				Global.errLog(Tags.GAME, "Supposed to destroy a door but found a non-floor cell: "
						+ now.getMapCellKind() + ". Not doing it.");
				return false;
			}
			throw Utils.newUnmatchedMapCellKind(now);
		case WALL:
			switch (now.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				Global.errLog(Tags.GAME, "Supposed to destroy a wall but found a non-wall cell: " + now.getMapCellKind()
						+ ". Not doing it.");
				return false;
			case WALL:
				/* Create a fresh cell */
				set(x, y, isOnEdge(x, y) ? new VanillaWall(0) : new IMapCell.Floor(novelTerrain));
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
	 * @param depth
	 *            The level's depth
	 * @param x
	 * @param y
	 */
	public void increaseBloodSpatter(int depth, int x, int y) {
		if (0 <= x && x < map.length && 0 <= y && y < map[0].length) {
			if (depth != Level.MAX_DEPTH || map[x][y].getMapCellKind() != MapCellKind.WALL)
				map[x][y].increaseBloodSpatter();
		}
	}

	/** Discard any color-lighting data. */
	public void clearColorLighting() {
		if (colorLighting == null)
			return;
		final int width = getWidth();
		final int height = getHeight();
		for (int x = 0; x < width; x++) {
			final T[] inner = colorLighting[x];
			if (inner == null)
				continue;
			assert inner.length == height;
			for (int y = 0; y < height; y++) {
				inner[y] = null;
			}
		}
	}

	/**
	 * Resets the lighting around {@code source}. Typically, do that for moving
	 * sources before updating the entire lighting with
	 * {@link #updateColorLighting(List)}.
	 * 
	 * @param source
	 */
	public <U extends ILightSource & Positioned> void clearColorLightingFrom(U source) {
		if (source == null || colorLighting == null)
			return;
		if (lightClearer == null) {
			lightClearer = new DoerInACenteredRectangle() {
				@Override
				protected boolean doOnACell(int x, int y) {
					if (isInGrid(x, y)) {
						final /* @Nullable */ T[] ys = colorLighting[x];
						if (ys != null)
							ys[y] = null;
					}
					return false;
				}
			};
		}
		lightClearer.init(source.toCoord(), LIGHT_DISTANCE, LIGHT_DISTANCE);
		lightClearer.doOnCells();
	}

	/**
	 * @param sources
	 *            The light sources.
	 */
	public <U extends ILightSource & Positioned> void updateColorLighting(final HColorCenter<T> hcc,
			final ArrayBuilder<T> ab, List<U> sources) {
		if (sources == null)
			/* Cannot do */
			return;
		if (colorLighting == null)
			colorLighting = ab.build(getWidth(), getHeight(), true);
		if (lightSetter == null) {
			/*
			 * Note that this allocation retains the references to 'hcc' and 'ab'. It's
			 * okay.
			 */
			lightSetter = new LightingSetter() {
				@Override
				protected boolean doOnACell(int x, int y) {
					if (isInGrid(x, y)) {
						/* @Nullable */ T[] ys = colorLighting[x];
						if (ys == null) {
							ys = ab.build(getHeight());
							colorLighting[x] = ys;
						}
						assert ys != null;
						ys[y] = hcc.get(source.getLightColor());
					}
					return false;
				}
			};
		}
		final int sz = sources.size();
		for (int i = 0; i < sz; i++) {
			final U source = sources.get(i);
			assert source != null;
			if (source == null)
				continue;
			lightSetter.init(source, LIGHT_DISTANCE, LIGHT_DISTANCE);
			lightSetter.doOnCells();
		}
	}

	/**
	 * @return For every cell, the current coloring at this cell. Can be null and is
	 *         shallow (i.e. inner arrays can be null).
	 */
	public /* @Nullable */ T[][] getColorLighting() {
		return colorLighting;
	}

	/**
	 * @return For every cell, by how many static torches (i.e. in walls) this cell
	 *         is lit.
	 */
	public int[][] getStaticLighting() {
		return staticLighting;
	}

	public boolean isOnEdge(int x, int y) {
		return x == 0 || x == getWidth() - 1 || y == 0 || y == getHeight() - 1;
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
					case DOOR:
						return 1.0;
					case ITEM:
					case ON_FIRE:
					case TRAP:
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

	private char[][] project() {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final char[][] result = new char[width][height];
		final CellDrawingConfiguration cdc = new CellDrawingConfiguration(config, false, null, true);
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
