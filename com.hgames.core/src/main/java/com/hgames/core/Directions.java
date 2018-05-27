package com.hgames.core;

import java.util.ArrayList;
import java.util.List;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * Utility methods regarding {@link Direction}.
 * 
 * @author smelC
 */
public class Directions {

	/** A copy of {@link Direction#CARDINALS}, that can be freely shuffled */
	public static final Direction[] CARDINALS;

	/** A copy of {@link Direction#OUTWARDS}, that can be freely shuffled */
	public static final Direction[] OUTWARDS;

	/** A copy of {@link Direction#values()}, that can be freely shuffled */
	public static final Direction[] VALUES;

	/**
	 * In the order of
	 * https://gamedevelopment.tutsplus.com/tutorials/how-to-use-tile-bitmasking-to-auto-tile-your-level-layouts--cms-25673
	 */
	public static final Direction[] OUTWARDS_FOR_BITMASKING;

	// public static final int OUTWARDS_UP_INDEX = 0;
	// public static final int OUTWARDS_DOWN_INDEX = 1;
	// public static final int OUTWARDS_LEFT_INDEX = 2;
	// public static final int OUTWARDS_RIGHT_INDEX = 3;
	// public static final int OUTWARDS_UP_LEFT_INDEX = 4;
	// public static final int OUTWARDS_UP_RIGHT_INDEX = 5;
	// public static final int OUTWARDS_DOWN_LEFT_INDEX = 6;
	// public static final int OUTWARDS_DOWN_RIGHT_INDEX = 7;

	static {
		int i = 0;
		CARDINALS = new Direction[Direction.CARDINALS.length];
		for (Direction dir : Direction.CARDINALS)
			CARDINALS[i++] = dir;
		i = 0;
		OUTWARDS = new Direction[Direction.OUTWARDS.length];
		for (Direction dir : Direction.OUTWARDS)
			OUTWARDS[i++] = dir;

		VALUES = new Direction[Direction.values().length];
		i = 0;
		for (Direction dir : Direction.values())
			VALUES[i++] = dir;

		OUTWARDS_FOR_BITMASKING = Directions.OUTWARDS; // new Direction[Direction.OUTWARDS.length];
		// i = 0;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.UP_LEFT;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.UP;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.UP_RIGHT;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.LEFT;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.RIGHT;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.DOWN_LEFT;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.DOWN;
		// OUTWARDS_FOR_BITMASKING[i++] = Direction.DOWN_RIGHT;
		// assert !Arrays.anyNull(OUTWARDS_FOR_BITMASKING);
		//
		// assert OUTWARDS[OUTWARDS_UP_INDEX] == Direction.UP;
		// assert OUTWARDS[OUTWARDS_DOWN_INDEX] == Direction.DOWN;
		// assert OUTWARDS[OUTWARDS_LEFT_INDEX] == Direction.LEFT;
		// assert OUTWARDS[OUTWARDS_RIGHT_INDEX] == Direction.RIGHT;
		// assert OUTWARDS[OUTWARDS_UP_LEFT_INDEX] == Direction.UP_LEFT;
		// assert OUTWARDS[OUTWARDS_UP_RIGHT_INDEX] == Direction.UP_RIGHT;
		// assert OUTWARDS[OUTWARDS_DOWN_LEFT_INDEX] == Direction.DOWN_LEFT;
		// assert OUTWARDS[OUTWARDS_DOWN_RIGHT_INDEX] == Direction.DOWN_RIGHT;
	}

	/**
	 * @param center
	 * @param translations
	 * @param result_
	 *            Where to store the result, or null for this method to allocate a
	 *            new list.
	 * @return The translations of {@code center}.
	 */
	public static List<Coord> neighbors(Coord center, Direction[] translations, /* @Nullable */ List<Coord> result_) {
		final List<Coord> result = result_ == null ? new ArrayList<Coord>(translations.length) : result_;
		for (int i = 0; i < translations.length; ++i) {
			final Direction dir = translations[i];
			if (dir != null)
				result.add(center.translate(dir));
		}
		return result;
	}

	/**
	 * @param startx
	 * @param starty
	 * @param targetx
	 * @param targety
	 * @return The directions to go from {@code (startx, starty)} to
	 *         {@code (targetx, targety)}. If non-{@code null}, it is of length 3;
	 *         the first element denoting the best direction, the two elements
	 *         following denoting alternatives.
	 */
	public static Direction[] toGoTo(int startx, int starty, int targetx, int targety, Direction[] buf) {
		if (startx == targetx) {
			if (starty == targety)
				return null;
			else if (starty < targety) {
				/*
				 * start is above target, but they are on the same vertical axis
				 */
				final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
				result[0] = Direction.DOWN;
				result[1] = Direction.DOWN_LEFT;
				result[2] = Direction.DOWN_RIGHT;
				return result;
			} else {
				assert targety < starty;
				/*
				 * start is below target, but they are on the same vertical axis
				 */
				final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
				result[0] = Direction.UP;
				result[1] = Direction.UP_LEFT;
				result[2] = Direction.UP_RIGHT;
				return result;
			}
		} else {
			if (starty == targety) {
				/* start and target are on the same horizontal axis */
				if (startx < targetx) {
					/*
					 * start and target are on the same horizontal axis, start is on the left
					 */
					final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
					result[0] = Direction.RIGHT;
					result[1] = Direction.UP_RIGHT;
					result[2] = Direction.DOWN_RIGHT;
					return result;
				} else {
					assert targetx < startx;
					/*
					 * start and target are on the same horizontal axis, start is on the right
					 */
					final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
					result[0] = Direction.LEFT;
					result[1] = Direction.UP_LEFT;
					result[2] = Direction.DOWN_LEFT;
					return result;
				}
			} else if (starty < targety) {
				if (startx < targetx) {
					/* start is on the top left of the target */
					final int xdiff = targetx - startx;
					final int ydiff = targety - starty;
					assert 0 < xdiff && 0 < ydiff;
					final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
					result[0] = Direction.DOWN_RIGHT;
					if (ydiff < xdiff) {
						/*
						 * X difference (i.e left/right) is the most important one
						 */
						result[1] = Direction.RIGHT;
						result[2] = Direction.DOWN;
					} else {
						/*
						 * Y difference (i.e up/down) is the most important one
						 */
						result[1] = Direction.DOWN;
						result[2] = Direction.RIGHT;
						return result;
					}
					return result;
				} else {
					assert targetx < startx;
					/* start is on the top right of the target */
					final int xdiff = startx - targetx;
					final int ydiff = targety - starty;
					assert 0 < xdiff && 0 < ydiff;
					final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
					result[0] = Direction.DOWN_LEFT;
					if (ydiff < xdiff) {
						/*
						 * X difference (i.e left/right) is the most important one
						 */
						result[1] = Direction.LEFT;
						result[2] = Direction.DOWN;
					} else {
						/*
						 * Y difference (i.e up/down) is the most important one
						 */
						result[1] = Direction.DOWN;
						result[2] = Direction.LEFT;
					}
					return result;
				}
			} else {
				assert targety < starty;
				/* start is above target */
				if (startx < targetx) {
					/* start is below and on the left of the target */
					final int xdiff = targetx - startx;
					final int ydiff = starty - targety;
					assert 0 < xdiff && 0 < ydiff;
					final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
					result[0] = Direction.UP_RIGHT;
					if (ydiff < xdiff) {
						/*
						 * X difference (i.e left/right) is the most important one
						 */
						result[1] = Direction.RIGHT;
						result[2] = Direction.UP;
					} else {
						/*
						 * Y difference (i.e up/down) is the most important one
						 */
						result[1] = Direction.UP;
						result[2] = Direction.RIGHT;
					}
					return result;
				} else {
					assert targetx < startx;
					/* start is below and on the right of the target */
					final int xdiff = startx - targetx;
					final int ydiff = starty - targety;
					assert 0 < xdiff && 0 < ydiff;
					final Direction[] result = buf == null || buf.length != 3 ? new Direction[3] : buf;
					result[0] = Direction.UP_LEFT;
					if (ydiff < xdiff) {
						/*
						 * X difference (i.e left/right) is the most important one
						 */
						result[1] = Direction.LEFT;
						result[2] = Direction.UP;
					} else {
						/*
						 * Y difference (i.e up/down) is the most important one
						 */
						result[1] = Direction.UP;
						result[2] = Direction.LEFT;
					}
					return result;
				}
			}
		}
	}

}
