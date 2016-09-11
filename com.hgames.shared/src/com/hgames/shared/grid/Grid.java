package com.hgames.shared.grid;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.ILevelColors.Layer;
import com.hgames.shared.gridelement.GridElements;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IDoorStatus;
import com.hgames.shared.gridelement.IGridElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.gridelement.IStackedGridElements.AllTerrainKind;
import com.hgames.shared.gridelement.StackTerrain;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.Level.DestroyKind;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.FOV;
import squidpony.squidgrid.LOS;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * A map, and all information to draw it.
 * 
 * <p>
 * This class decides how to draw an element. At most two elements can be in the
 * same place, either an inanimate and an animate one (player/monster on a
 * trap), or two animate ones (that must be players)(dwarf on dragon).
 * </p>
 * 
 * @author smelC
 */
public class Grid implements Serializable {

	/** The main data structure */
	public final IStackedGridElements[][] map;

	/**
	 * For every cell, by how many static torches (i.e. in walls), it is lit.
	 */
	protected transient int[][] staticLighting;

	/**
	 * The map to give to {@link AStarSearch}. It only keeps track of walls,
	 * liquids, and traps.
	 */
	protected transient double[][] aStarSearchMap;

	/**
	 * A resistance map where walls and doors have 1.0 and every other cell has
	 * 0.0. Use for LOS of monsters, because monsters aren't affected by the
	 * dungeon's dimming light.
	 */
	/* FIXME CH WATERBORN */
	protected transient double[][] binaryResistanceMap;

	/**
	 * The resistance to light map, to compute the FOV. This map MUST be updated
	 * when {@link #map} is. It is very likely that you should update this map
	 * using {@link #computeLightResistance(int, int, IStackedGridElements)}.
	 */
	protected transient double[][] lightResistanceMap;

	/** Computed in {@link #init(HColorCenter, RNG)}. */
	protected transient Set<Coord> doors;

	public final IGridConfiguration config;

	/**
	 * The distance to which torches light in the corresponding level.
	 */
	protected final double torchesRadius;

	private static final long serialVersionUID = -843833004208714234L;

	/**
	 * @param map
	 * @param config
	 * @param torchesRadius
	 *            The distance to which torches light in the corresponding
	 *            level.
	 */
	public Grid(HColorCenter<?> hcc, RNG detail, IStackedGridElements[][] map, IGridConfiguration config,
			double torchesRadius) {
		assert map.length == SizeManager.MAP_WIDTH;
		assert map[0].length == SizeManager.MAP_HEIGHT;

		this.map = map;
		this.config = config;

		this.torchesRadius = torchesRadius;

		init(hcc, detail);
	}

	public static double computeLightResistance(IGridConfiguration config, AllTerrainKind tk) {
		switch (tk) {
		case ALTAR:
		case BARREL:
		case CHEST:
		case GRASS:
			return Math.min(1.0, config.getDefaultLightResistance() * 1.5);
		case DOOR:
		case FORGE:
		case WALL:
		case STAIR_DOWN:
		case STAIR_UP:
			return 1.0;
		case EMPTY:
		case SHALLOW_WATER:
		case WATER:
			return config.getDefaultLightResistance();
		}
		throw Utils.newUnmatchedISE(tk);
	}

	/**
	 * Method to call after creation, be it a normal creation or a
	 * deserialization.
	 */
	public void init(HColorCenter<?> hcc, RNG detail) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final int szwc = hcc.getLevelColors().getWalls(Layer.FG).size();
		final char wall = config.getWall();

		/*
		 * We need to rebuild vanilla walls that were remove from the serialized
		 * form to reduce its size.
		 */
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				if (map[x][y] == null) {
					final int colorIdx = detail.nextInt(szwc);
					map[x][y] = new IStackedGridElements.Wall(GridElements.createWall(wall, x, y, colorIdx),
							null);
				}
			}
		}

		this.staticLighting = Grids.computeStaticLighting(config, map, torchesRadius);

		this.binaryResistanceMap = new double[width][height];
		this.lightResistanceMap = new double[width][height];
		this.aStarSearchMap = new double[width][height];

		this.doors = new HashSet<>(8);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final IStackedGridElements sge = map[x][y];
				switch (sge.getTerrainKind()) {
				case ALTAR:
				case BARREL:
				case CHEST:
				case EMPTY:
				case GRASS:
				case SHALLOW_WATER:
				case WATER:
					binaryResistanceMap[x][y] = 0.0;
					break;
				case DOOR:
					doors.add(Coord.get(x, y));
					//$FALL-THROUGH$
				case FORGE:
				case STAIR_DOWN:
				case STAIR_UP:
				case WALL:
					binaryResistanceMap[x][y] = 1.0;
					break;
				}
				lightResistanceMap[x][y] = computeLightResistance(x, y, sge);
				if (sge.isWall())
					aStarSearchMap[x][y] = -1.0;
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
	 * @return An immutable view of the doors in this grid.
	 */
	public Set<Coord> getDoors() {
		return Collections.unmodifiableSet(doors);
	}

	/**
	 * This method only check walls. It does not check presence of monsters.
	 * 
	 * @param x
	 *            The starting X-coordinate.
	 * @param y
	 *            The starting Y-coordinate.
	 * @param d
	 * @return Whether move {@code d} from {@code (x,y)} is possible. If
	 *         {@code d} is {@link Direction#UP_LEFT}, this checks whether
	 *         x+Direction.UP and x+Direciton.RIGHT are walkables.
	 * 
	 *         If {@code null} is returned, this means the move is possible.
	 *         Otherwise the blocking direction is returned.
	 */
	public /* @Nullable */ Direction isDiagonalMoveStaticallyPossible(int x, int y, Direction d) {
		assert d.isDiagonal();
		final Direction must1 = d.hasDown() ? Direction.DOWN : Direction.UP;
		final Coord check1 = Coord.get(x + must1.deltaX, y + must1.deltaY);
		if (Grids.isInGrid(map, check1) && !map[check1.x][check1.y].isWall()) {
			final Direction must2 = d.hasLeft() ? Direction.LEFT : Direction.RIGHT;
			final Coord check2 = Coord.get(x + must2.deltaX, y + must2.deltaY);
			if (Grids.isInGrid(map, check2) && !map[check2.x][check2.y].isWall())
				return null;
			else
				return must2;
		} else
			return must1;
	}

	/**
	 * @param x
	 * @param y
	 * @param what
	 *            -1 for an upward stair, 0 for an arch, 1 for a downward stair,
	 *            2 for the escape (win).
	 */
	public void set(int x, int y, int what) {
		final IStackedGridElements.Wall w = ((IStackedGridElements.Wall) map[x][y]);
		switch (what) {
		case -1:
			w.setStair(true);
			break;
		case 0:
			w.setSpecialStair(false);
			break;
		case 1:
			w.setStair(false);
			break;
		case 2:
			w.setSpecialStair(true);
			break;
		default:
			System.err.println("Unexpected state in Grid::set(int, int, int)");
			break;
		}
	}

	/**
	 * Sets {@code sge} at (x,y) in {@link #map}.
	 * 
	 * @param x
	 * @param y
	 * @param sge
	 */
	public void set(int x, int y, IStackedGridElements sge) {
		assert allAtXY(x, y, sge.getAllGridElements()) : "Placing an element (within "
				+ sge.getAllGridElements() + ") at (" + x + "," + y
				+ "), but the element itself isn't at this position";
		map[x][y] = sge;
		binaryResistanceMap[x][y] = sge.isWall() ? 1.0 : 0.0;
		lightResistanceMap[x][y] = computeLightResistance(x, y, sge);
		aStarSearchMap[x][y] = sge.isWall() ? -1.0 : 0.0;
	}

	/**
	 * Moves {@code ge} to {@code cdest}. The move must be valid already.
	 * 
	 * @param ge
	 * @param cdest
	 * @return Whether the move could be done. It should always be {@code true},
	 *         otherwise you're screwing up.
	 */
	public boolean move(IAnimateElement ge, Coord cdest) {
		final int xsrc = ge.getX();
		final int ysrc = ge.getY();
		final int xdest = cdest.x;
		final int ydest = cdest.y;

		final IStackedGridElements.Stack src;
		{
			final IStackedGridElements src_ = map[xsrc][ysrc];
			switch (src_.getKind()) {
			case STACKABLE:
				break;
			case WALL:
				Global.log(Tags.GAME, "Trying to move an animate element from a wall!", true);
				return false;
			}
			src = (IStackedGridElements.Stack) src_;
		}

		final IStackedGridElements.Stack dest;
		{
			final IStackedGridElements dest_ = map[xdest][ydest];
			switch (dest_.getKind()) {
			case STACKABLE:
				break;
			case WALL:
				Global.log(Tags.GAME, "Trying to move an animate element into a wall!", true);
				return false;
			}
			dest = (IStackedGridElements.Stack) dest_;
		}
		final IAnimateElement destWalker = dest.getWalker();

		final IAnimateElement srcWalker = src.getWalker();
		if (srcWalker == null) {
			Global.log(Tags.GAME,
					ge + " is supposed to be at " + xsrc + "," + ysrc + ", but I cannot find it!", true);
			return false;
		}

		final IAnimateElement srcRider = src.getRider();

		assert srcWalker != null : "Invalid move: " + ge + " isn't at " + ge.toCoord();

		final IStackedGridElements newSrc;
		final IStackedGridElements.Stack newDest;

		if (srcRider == null) {
			assert srcWalker == ge;
			/* Remove walker */
			newSrc = src.remove(false, false, true, false, false);
			/* Add walker */
			newDest = dest.add(null, null, srcWalker, null, null);
		} else {
			if (ge == srcRider) {
				/* 'ge' is dismounting */
				newSrc = src.remove(false, true, false, false, false);
				if (dest.getRider() != null)
					throw new IllegalStateException(
							"Cannot move a player/monster to a location with a rider");
				final IAnimateElement destRider = destWalker == null ? null : ge;
				final IAnimateElement newDestWalker = destWalker == null ? ge : null;
				newDest = dest.add(null, newDestWalker, destRider, null, null);
			} else {
				assert ge == srcWalker;
				/*
				 * 'ge' is the walker, if there's something riding it, it moves
				 * too
				 */
				newSrc = src.remove(false, srcRider != null, true, false, false);
				newDest = dest.add(null, srcRider, ge, null, null);
			}
		}

		/* Do the changes */
		map[xsrc][ysrc] = newSrc;
		lightResistanceMap[xsrc][ysrc] = computeLightResistance(xsrc, ysrc, newSrc);

		ge.setXY(xdest, ydest);

		assert newDest.getWalker() == ge || newDest.getRider() == ge;

		map[xdest][ydest] = newDest;
		lightResistanceMap[xdest][ydest] = computeLightResistance(xdest, ydest, newDest);

		return true;
	}

	/**
	 * You should not call this method directly, call
	 * {@link Level#remove(IAnimateElement, boolean, Coord)} instead.
	 * 
	 * @param ae
	 * @param kill
	 * @param c
	 *            The location of {@code ae} to consider, or {@code null} to use
	 *            {@link IAnimateElement#toCoord()}.
	 */
	public void remove(IAnimateElement ae, boolean kill, /* @Nullable */Coord c) {
		final int x;
		final int y;
		if (c == null) {
			x = ae.getX();
			y = ae.getY();
		} else {
			x = c.x;
			y = c.y;
		}

		final IStackedGridElements sge = map[x][y];
		assert !sge.isWall();
		map[x][y] = ((IStackedGridElements.Stack) sge).remove(ae, kill);
	}

	public void destroy(DestroyKind what, int x, int y) {
		assert DungeonUtility.inLevel(map, x, y);
		final IStackedGridElements now = map[x][y];
		switch (what) {
		case DOOR:
			final IStackedGridElements.Stack now_ = (IStackedGridElements.Stack) now;
			final IDoorStatus ids = now_.getDoorStatus();
			assert ids.isDoor();
			now_.setDoorStatus(IDoorStatus.Impl.NO_DOOR);
			/* To recompute stuff */
			set(x, y, now_);
			if (doors != null)
				doors.remove(Coord.get(x, y));
			return;
		case WALL:
			assert now.isWall();
			/* This creates an empty stack */
			final IStackedGridElements.Stack novel = new IStackedGridElements.Stack(StackTerrain.GRAVAS);
			set(x, y, novel);
			return;
		}
		throw Utils.newUnmatchedISE(what);
	}

	/**
	 * @param x
	 * @param y
	 * @param sightDistance
	 *            The distance to which to see.
	 * @return The FOV from position {@code (x,y)}.
	 */
	public double[][] calculateFOV(int x, int y, double sightDistance) {
		return new FOV().calculateFOV(lightResistanceMap, x, y, sightDistance);
	}

	/**
	 * @return Whether {@code target} is visible from {@code start}.
	 */
	public boolean calculateLOS(IAnimateElement start, Coord target) {
		final Coord c = start.toCoord();
		return calculateLOS(!start.isPlayer(), c.x, c.y, target.x, target.y);
	}

	/**
	 * @param monster
	 *            Whether {@code (startx, starty)} is a monster.
	 * @return Whether {@code (targetx, targety)} is visible from
	 *         {@code (startx, starty)}.
	 */
	public boolean calculateLOS(boolean monster, int startx, int starty, int targetx, int targety) {
		final double[][] resistanceMap = monster ? binaryResistanceMap : lightResistanceMap;
		if (resistanceMap == null) {
			Global.log(Tags.GAME,
					"Grid isn't initialized when requesting LOS for a " + (monster ? "monster" : "player")
							+ ". This is a serious bug, but I'll circumvent it. Please correct me though.",
					true);
			return monster ? false : true;
		}
		return new LOS().isReachable(resistanceMap, startx, starty, targetx, targety);
	}

	/**
	 * {@code (x,y)} might not be valid.
	 * 
	 * @param x
	 * @param y
	 */
	public void increaseBloodSpatter(int x, int y) {
		if (0 <= x && x < map.length && 0 <= y && y < map[0].length)
			map[x][y].increaseBloodSpatter();
	}

	/**
	 * @return For every cell, by how many static torches (i.e. in walls) this
	 *         cell is lit.
	 */
	public int[][] getStaticLighting() {
		return staticLighting;
	}

	public boolean isInGrid(int x, int y) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		return 0 <= x && x < width && 0 <= y && y < height;
	}

	public boolean isInGrid(Coord c) {
		return isInGrid(c.x, c.y);
	}

	public int getWidth() {
		return map.length;
	}

	public int getHeight() {
		return getWidth() == 0 ? 0 : map[0].length;
	}

	protected double computeLightResistance(int x, int y, IStackedGridElements sge) {
		final double base = computeLightResistance(config, sge.getTerrainKind());

		switch (sge.getTerrainKind()) {
		case ALTAR:
		case DOOR:
		case CHEST:
		case FORGE:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			return base;
		case BARREL:
		case EMPTY:
		case GRASS:
		case SHALLOW_WATER:
		case WATER:
			/* This calculation is a key part of the vision of players! */
			final double bonus = staticLighting[x][y] * 0.3;
			return Math.max(0, base - bonus);
		}
		throw Utils.newUnmatchedISE(sge.getTerrainKind());
	}

	private char[][] project() {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final char[][] result = new char[width][height];
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++)
				result[x][y] = map[x][y].toDraw(config, null);
		}
		return result;
	}

	private boolean allAtXY(int x, int y, Collection<IGridElement> allElements) {
		for (IGridElement ge : allElements) {
			if (ge.getX() != x || ge.getY() != y)
				return false;
		}
		return true;
	}

	@Override
	public String toString() {
		return Grids.printc(project());
	}

}
