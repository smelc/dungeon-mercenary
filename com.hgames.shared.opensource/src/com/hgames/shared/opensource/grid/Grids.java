package com.hgames.shared.opensource.grid;

import java.util.function.Predicate;

import com.hgames.shared.opensource.Strings;

/**
 * Class containing utilities for instances of {@code char[][]}.
 * 
 * @author Clément Hurlin
 */
public class Grids {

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
	public static String print(char[][] map) {
		final StringBuilder result = new StringBuilder();
		for (char[] line : map) {
			result.append(line);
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

}
