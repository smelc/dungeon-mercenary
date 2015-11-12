package com.hgames.shared.grid;

import java.util.Collection;

import com.hgames.shared.SizeManager;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IGridElement;
import com.hgames.shared.gridelement.IStackedGridElements;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.FOV;
import squidpony.squidgrid.LOS;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;

/**
 * A map, and all information to draw it.
 * 
 * <p>
 * This class decides how to draw an element. At most two elements can be in the
 * same place, either an inanimate and an animate one (player/monster on a
 * trap), or two animate ones (that must be players)(dwarf on dragon).
 * </p>
 * 
 * @author Clément Hurlin
 */
public class Grid {

	/** The main data structure */
	protected final IStackedGridElements[][] map;

	/**
	 * The projection of {@link #map}'s
	 * {@link IStackedGridElements#toDraw(IGridConfiguration)}. It MUST be
	 * updated when {@link #map} changes.
	 */
	protected final char[][] charMap;

	/**
	 * For every cell, by how many static torches (i.e. in walls), it is lit.
	 */
	protected final int[][] staticLighting;

	/**
	 * The map to give to {@link AStarSearch}. It only keeps track of walls,
	 * liquids, and traps.
	 */
	protected final double[][] aStarSearchMap;

	/**
	 * A resistance map where walls have 1.0 and every other cell has 1.0. Use
	 * for LOS of monsters, because monsters aren't affected by the dungeon's
	 * dimming light.
	 */
	protected final double[][] binaryResistanceMap;

	/**
	 * The resistance to light map, to compute the FOV. This map MUST be updated
	 * when {@link #map} is. It is very likely that you should update this map
	 * using {@link #computeLightResistance(int, int, IStackedGridElements)}.
	 */
	protected final double[][] lightResistanceMap;

	protected final IGridConfiguration config;

	/**
	 * @param map
	 * @param config
	 * @param torchesRadius
	 *            The distance to which torches light in the corresponding
	 *            level.
	 */
	public Grid(IStackedGridElements[][] map, IGridConfiguration config, double torchesRadius) {
		assert map.length == SizeManager.MAP_WIDTH;
		assert map[0].length == SizeManager.MAP_HEIGHT;

		this.map = map;
		this.config = config;

		this.staticLighting = Grids.computeStaticLighting(map, torchesRadius);

		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		this.charMap = new char[width][height];
		this.binaryResistanceMap = new double[width][height];
		this.lightResistanceMap = new double[width][height];
		this.aStarSearchMap = new double[width][height];

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final IStackedGridElements sge = map[x][y];
				charMap[x][y] = sge.toDraw(config);
				binaryResistanceMap[x][y] = sge.isWall() ? 1.0 : 0.0;
				lightResistanceMap[x][y] = computeLightResistance(x, y, sge);
				if (sge.isWall())
					aStarSearchMap[x][y] = -1.0;
			}
		}
	}

	/**
	 * @return The map of characters, but the FOV must be applied before drawing
	 *         it. Correct w.r.t. to {@link #getMap()}. It disambiguates w.r.t
	 *         {@link #getMap()} when there are multiple elements on a location.
	 *         For example, a player (@) on a trap (^) is drawn @.
	 */
	public char[][] getCharMap() {
		return charMap;
	}

	/**
	 * @return The map of elements. The dimensions are the width and the height,
	 *         as in {@link #getCharMap()}. This map cannot contain a
	 *         {@code null} element.
	 */
	public IStackedGridElements[][] getMap() {
		return map;
	}

	/**
	 * @return The map to give to {@link AStarSearch}.
	 */
	public double[][] getAStarSearchMap() {
		return aStarSearchMap;
	}

	/**
	 * @return The configuration.
	 */
	public IGridConfiguration getConfiguration() {
		return config;
	}

	/**
	 * This method only check walls. It does not check presence of monsters.
	 * 
	 * @param x
	 * @param y
	 * @param d
	 * @return Whether move {@code d} from {@code (x,y)} is possible. If
	 *         {@code d} is {@link Direction#UP_LEFT}, this checks whether
	 *         x+Direction.UP and x+Direciton.RIGHT are walkables.
	 */
	public boolean isDiagonalMoveStaticallyPossible(int x, int y, Direction d) {
		assert d.isDiagonal();
		final Direction must1 = d.hasDown() ? Direction.DOWN : Direction.UP;
		final Coord check1 = Coord.get(x + must1.deltaX, y + must1.deltaY);
		if (Grids.isInGrid(charMap, check1) && !map[check1.x][check1.y].isWall()) {
			final Direction must2 = d.hasLeft() ? Direction.LEFT : Direction.RIGHT;
			final Coord check2 = Coord.get(x + must2.deltaX, y + must2.deltaY);
			return Grids.isInGrid(charMap, check2) && !map[check2.x][check2.y].isWall();
		} else
			return false;
	}

	/**
	 * @param x
	 * @param y
	 * @param what
	 *            -1 for an upward stair, 0 for an arch, 1 for a downward stair
	 */
	public void set(int x, int y, int what) {
		final IStackedGridElements.Wall w = ((IStackedGridElements.Wall) map[x][y]);
		switch (what) {
		case -1:
			w.setStair(true);
			break;
		case 0:
			w.setArch();
			break;
		case 1:
			w.setStair(false);
			break;
		default:
			System.err.println("Unexpected state in Grid::set(int, int, int)");
			break;
		}
		/* Update the cache */
		charMap[x][y] = w.toDraw(config);
	}

	/**
	 * Sets {@code sge} at (x,y) in the reference returned by {@link #getMap()}.
	 * 
	 * @param x
	 * @param y
	 * @param sge
	 */
	public void set(int x, int y, IStackedGridElements sge) {
		assert allAtXY(x, y, sge.getAllGridElements()) : String.format(
				"Placing an element (within %s) at (%d,%d), but the element itself isn't at this position",
				sge.getAllGridElements(), x, y);
		map[x][y] = sge;
		charMap[x][y] = sge.toDraw(config);
		lightResistanceMap[x][y] = computeLightResistance(x, y, sge);
	}

	/**
	 * Sets {@code ge} as walking in this grid. It must be compatible with the
	 * stuff at its location.
	 * 
	 * @param ge
	 * @throws IllegalStateException
	 *             If {@code ge} isn't compatible with the grid.
	 */
	public void setWalking(IAnimateElement ge) {
		final int x = ge.getX();
		final int y = ge.getY();

		final IStackedGridElements.Stackable there;
		{
			final IStackedGridElements there_ = map[x][y];
			if (there_ == null)
				there = null;
			else {
				if (there_.getKind() == IStackedGridElements.Kind.WALL)
					throw new IllegalStateException(
							String.format("Cannot set walking element (%s) on a wall (%s)", ge, there_));
				there = (IStackedGridElements.Stackable) there_;
			}
		}

		final IStackedGridElements novel;

		if (there == null) {
			novel = new IStackedGridElements.Stackable(config, null, null, ge, null, null, null);
		} else if (there.getWalker() == null) {
			novel = there.addWalkerOrRider(ge);
		} else
			throw new IllegalStateException(String.format("Cannot set %s walking on %s", ge, there));

		map[x][y] = novel;
		charMap[x][y] = novel.toDraw(config);
		lightResistanceMap[x][y] = computeLightResistance(x, y, novel);
	}

	/**
	 * Updates the map to draw at {@code (x,y)}.
	 * 
	 * <p>
	 * Avoid calling this method if possible (i.e. prefer {@code set*} methods).
	 * </p>
	 * 
	 * @param x
	 * @param y
	 */
	public void updateCharMap(int x, int y) {
		charMap[x][y] = map[x][y].toDraw(config);
	}

	/**
	 * Moves {@code ge} to {@code cdest}. The move must be valid already.
	 * 
	 * @param ge
	 * @param cdest
	 */
	public void move(IAnimateElement ge, Coord cdest) {
		final int xsrc = ge.getX();
		final int ysrc = ge.getY();
		final int xdest = cdest.x;
		final int ydest = cdest.y;

		final IStackedGridElements.Stackable src;
		{
			final IStackedGridElements src_ = map[xsrc][ysrc];
			assert src_ != null;
			assert src_.getKind() != IStackedGridElements.Kind.WALL;
			src = (IStackedGridElements.Stackable) src_;
		}

		final IStackedGridElements.Stackable dest;
		{
			final IStackedGridElements dest_ = map[xdest][ydest];
			assert dest_ != null;
			assert dest_.getKind() != IStackedGridElements.Kind.WALL;
			dest = (IStackedGridElements.Stackable) dest_;
		}
		final IAnimateElement destWalker = dest.getWalker();

		final IAnimateElement srcWalker = src.getWalker();
		final IAnimateElement srcRider = src.getRider();

		assert srcWalker != null : String.format("Invalid move: %s isn't at %s", ge, ge.toCoord());

		final IStackedGridElements newSrc;
		final IStackedGridElements.Stackable newDest;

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
		charMap[xsrc][ysrc] = newSrc.toDraw(config);
		lightResistanceMap[xsrc][ysrc] = computeLightResistance(xsrc, ysrc, newSrc);

		ge.setXY(xdest, ydest);

		assert newDest.getWalker() == ge || newDest.getRider() == ge;

		map[xdest][ydest] = newDest;
		charMap[xdest][ydest] = newDest.toDraw(config);
		lightResistanceMap[xdest][ydest] = computeLightResistance(xdest, ydest, newDest);
	}

	public void killedJustNow(IAnimateElement ae) {
		final int x = ae.getX();
		final int y = ae.getY();

		final IStackedGridElements sge = map[x][y];
		assert !sge.isWall();
		map[x][y] = ((IStackedGridElements.Stackable) sge).killedJustNow(ae);
		charMap[x][y] = map[x][y].toDraw(config);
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
		return new LOS().isReachable(monster ? binaryResistanceMap : lightResistanceMap, startx, starty,
				targetx, targety);
	}

	/**
	 * {@code (x,y)} might not be valid.
	 * 
	 * @param x
	 * @param y
	 */
	public void increaseBloodSpatter(int x, int y) {
		if (x < map.length && y < map[0].length)
			map[x][y].increaseBloodSpatter();
	}

	/**
	 * @return For every cell, by how many static torches (i.e. in walls) this
	 *         cell is lit.
	 */
	public int[][] getStaticLighting() {
		return staticLighting;
	}

	@Override
	public String toString() {
		return Grids.printc(charMap);
	}

	protected double computeLightResistance(int x, int y, IStackedGridElements sge) {
		double result = sge.getResistance();

		if (!sge.isWall()) {
			/* This calculation is a key part of the vision of players! */
			final double bonus = staticLighting[x][y] * 0.3;
			result = Math.max(0, result - bonus);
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

}
