package com.hgames.core.grid;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.gridelement.wall.Torch;

import squidpony.squidgrid.FOV;
import squidpony.squidmath.Coord;

/**
 * Class containing utilities for 2D arrays and {@link Grid}-related stuff.
 * 
 * @author smelC
 */
public class Grids {

    public static final IGridConfiguration DEFAULT_CONFIG = new IGridConfiguration.DefaultGridConfiguration();

    /**
	 * @return The closest variant of {@code c} that is within a map with the given
	 *         sizes.
	 */
	public static Coord clamp(Coord c, int width, int height) {
		final int x = c.x < 0 ? 0 : (width <= c.x ? width - 1 : c.x);
		final int y = c.y < 0 ? 0 : (height <= c.y ? height - 1 : c.y);
		if (x == c.x && y == c.y)
			/* Do not ask the cache */
			return c;
		else
			return Coord.get(x, y);
	}

	/**
	 * @param cc
	 * @return A fresh clone of {@code cc}.
	 */
	public static char[][] clone(char[][] cc) {
		final char[][] result = new char[cc.length][];
		for (int i = 0; i < cc.length; i++) {
			final char[] todo = cc[i];
			final char[] sub = new char[todo.length];
			result[i] = sub;
			for (int j = 0; j < todo.length; j++)
				sub[j] = todo[j];
		}
		return result;
	}

	/**
	 * Beware that this method is costly.
	 * 
	 * @param map
	 * @param torchesRadius
	 *            How far the light of torches go.
	 * @return For every cell, by how many static torches (i.e. in walls) this cell
	 *         is lit.
	 */
	public static int[][] computeStaticLighting(IGridConfiguration config, IMapCell[][] map, double torchesRadius) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final double[][] resistanceMap = resistanceMap(config, map);

		final int[][] result = new int[width][height];

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final IMapCell mc = map[x][y];
				switch (mc.getMapCellKind()) {
				case CHASM:
				case FLOOR:
					continue;
				case WALL:
					final IMapCell.Wall w = (IMapCell.Wall) mc;
					if (w.getWallKind() != Wall.WallKind.TORCH || !((Torch) w).isLit())
						continue;

					final double[][] fovMap = new FOV().calculateFOV(resistanceMap, x, y, torchesRadius);
					/* 'fovMap' indicates how much 'w' lits the level */

					/* Make 'fovMap' contribute to the result */

					for (int i = 0; i < width; i++) {
						for (int j = 0; j < height; j++) {
							if (0.0 < fovMap[i][j])
								/* Cell is lit by 'w' */
								result[i][j]++;
						}
					}
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
		}

		return result;
	}

	public static double distance(int x1, int y1, int x2, int y2) {
		return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2));
	}

	/**
	 * @param grid
	 * @return Whether {@code p} is in {@code grid}.
	 */
	public static boolean isInGrid(char[][] grid, int x, int y) {
		if (x < 0 || y < 0)
			return false;
		final int width = grid.length;
		if (width == 0)
			return false;
		if (width <= x)
			return false;
		final int height = grid[0].length;
		return y < height;
	}

	/**
	 * @param grid
	 * @return Whether {@code p} is in {@code grid}.
	 */
	public static <E> boolean isInGrid(E[][] grid, Coord p) {
		if (p.x < 0 || p.y < 0)
			return false;
		final int width = grid.length;
		if (width == 0)
			return false;
		if (width <= p.x)
			return false;
		final int height = grid[0].length;
		return p.y < height;
	}

	/**
	 * @return Whether {@code c} is in a grid of {@code width} and {@code height}.
	 */
	public static boolean isInGrid(Coord c, int width, int height) {
		if (c.x < 0 || c.y < 0)
			return false;
		if (width == 0)
			return false;
		if (width <= c.x)
			return false;
		return c.y < height;
	}

	/**
	 * @return Whether {@code x, y} is in a grid of {@code width} and
	 *         {@code height}.
	 */
	public static boolean isInGrid(int x, int y, int width, int height) {
		if (x < 0 || y < 0)
			return false;
		if (width == 0)
			return false;
		if (width <= x)
			return false;
		return y < height;
	}

	/**
	 * @return Whether {@code x, y} is on the edge of a grid of {@code width} and
	 *         {@code height}.
	 */
	public static boolean isOnEdge(int x, int y, int width, int height) {
		if (x == 0 || y == 0)
			return true;
		if (x == (width - 1))
			return true;
		if (y == (height - 1))
			return true;
		return false;
	}

	/**
	 * @param map
	 * @return {@code map} pretty printed.
	 */
	public static String printc(char[][] map) {
		final int width = map.length;
		if (width == 0)
			return "";
		final StringBuilder result = new StringBuilder();
		final int height = map[0].length;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++)
				result.append(map[x][y]);
			/* (EOL) */
			result.append("\n");
		}
		return result.toString();
	}

	/**
	 * @param map
	 * @return {@code map} pretty printed.
	 */
	public static String printi(int[][] map) {
		final int width = map.length;
		if (width == 0)
			return "";
		final StringBuilder result = new StringBuilder();
		final int height = map[0].length;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++)
				result.append(map[x][y]);
			/* (EOL) */
			result.append("\n");
		}
		return result.toString();
	}

	/**
	 * @param map
	 * @return {@code map} pretty printed.
	 */
	public static String printd(double[][] map) {
		final int width = map.length;
		if (width == 0)
			return "";
		final StringBuilder result = new StringBuilder();
		final int height = map[0].length;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				result.append(map[x][y]);
				/* (EOL) */
				result.append(x == width - 1 ? "\n" : " ");
			}
		}
		return result.toString();
	}

	/**
	 * @param map
	 *            A map.
	 * @return {@code map} pretty printed.
	 */
	public static <E> String printAny(E[][] map) {
		final int width = map.length;
		if (width == 0)
			return "";
		final StringBuilder result = new StringBuilder();
		final int height = map[0].length;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++)
				result.append(map[x][y]);
			/* (EOL) */
			result.append("\n");
		}
		return result.toString();
	}

	/**
	 * @param map
	 * @return The resistance of every member of {@code map}.
	 */
	public static double[][] resistanceMap(IGridConfiguration config, IMapCell[][] map) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final double[][] result = new double[width][height];

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				result[x][y] = Grid.computeLightResistance(config, map[x][y], 0);
			}
		}

		return result;
	}

}
