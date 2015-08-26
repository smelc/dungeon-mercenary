package com.hgames.shared.opensource.grid;

import java.awt.Point;
import java.util.function.Predicate;

import squidpony.squidgrid.FOV;

import com.hgames.shared.opensource.Strings;
import com.hgames.shared.opensource.gridelement.IStackedGridElements;

/**
 * Class containing utilities for instances of {@code char[][]}.
 * 
 * @author Clément Hurlin
 */
public class Grids {

	/**
	 * @param grid
	 * @param x
	 * @return Whether {@code p} is in {@code grid}.
	 */
	public static <E> boolean isInGrid(char[][] grid, Point p) {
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
			result.append(Strings.EOL);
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
			result.append(Strings.EOL);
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
				result.append(x == width - 1 ? Strings.EOL : " ");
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
			result.append(Strings.EOL);
		}
		return result.toString();
	}

	/**
	 * @param map
	 * @param pred
	 * @return {@code true} if all members of {@code map} satisfy {@code pred}.
	 */
	public static <E> boolean all(E[][] map, Predicate<E> pred) {
		for (int i = 0; i < map.length; ++i) {
			final E[] sub = map[i];
			for (int j = 0; j < sub.length; j++)
				if (!pred.test(sub[j]))
					return false;
		}
		return true;
	}

	/**
	 * Beware that this method is costly.
	 * 
	 * @param map
	 * @param torchesRadius
	 *            How far the light of torches go.
	 * @return For every cell, by how many static torches (i.e. in walls) this
	 *         cell is lit.
	 */
	public static int[][] computeStaticLightning(IStackedGridElements[][] map, double torchesRadius) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final double[][] resistanceMap = resistanceMap(map);

		final int[][] result = new int[width][height];

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final IStackedGridElements sge = map[x][y];
				if (!sge.isWall())
					continue;

				final IStackedGridElements.Wall w = (IStackedGridElements.Wall) sge;
				if (!w.hasLitTorch())
					continue;

				final double[][] fovMap = new FOV().calculateFOV(resistanceMap, w.getX(), w.getY(),
						torchesRadius);
				/* 'fovMap' indicates how much 'w' lits the level */

				/* Make 'fovMap' contribute to the result */

				for (int i = 0; i < width; i++) {
					for (int j = 0; j < height; j++) {
						if (0.0 < fovMap[i][j])
							/* Cell is lit by 'w' */
							result[i][j]++;
					}
				}
			}
		}

		return result;
	}

	/**
	 * @param map
	 * @return {@link IStackedGridElements#getResistance()} called on every
	 *         member.
	 */
	public static double[][] resistanceMap(IStackedGridElements[][] map) {
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;
		final double[][] result = new double[width][height];

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++)
				result[x][y] = map[x][y].getResistance();
		}

		return result;
	}

}
