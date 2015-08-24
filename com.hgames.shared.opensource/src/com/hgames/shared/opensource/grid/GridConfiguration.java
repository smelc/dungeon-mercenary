package com.hgames.shared.opensource.grid;

import static java.lang.String.format;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.SColor;
import squidpony.squidmath.RNG;

import com.hgames.shared.opensource.grid.IGridColors.Layer;
import com.hgames.shared.opensource.gridelement.GridElements;
import com.hgames.shared.opensource.gridelement.IGridElement;
import com.hgames.shared.opensource.gridelement.IInanimateElement;
import com.hgames.shared.opensource.gridelement.IStackedGridElements;

/**
 * The configuration of a grid. It describes what the symbols mean in grids,
 * i.e. {@code char[][]} arrays.
 * 
 * @author Clément Hurlin
 */
/* TODO Rename to GridSymbolsMeaning */
public interface GridConfiguration {

	/**
	 * @param c
	 * @return If 'c' is an empty location, i.e. a plain one where players and
	 *         monsters can go.
	 */
	public boolean isEmpty(char c);

	public boolean isWall(char c);

	public boolean isWater(char c);

	public boolean isTrap(char c);

	/**
	 * @param c
	 * @return {code true} if {@code c} is neither a monster nor a player.
	 */
	public default boolean isInanimate(char c) {
		return isWall(c) || isWater(c) || isTrap(c);
	}

	/**
	 * @param c
	 * @return Whether a player or monster can be on {@code c}.
	 */
	public boolean isTraversable(char c);

	/**
	 * @param ges
	 * @return What to draw when there are all {@code ges} elements on a
	 *         location. Or {@code null} to draw nothing.
	 */
	public @Nullable default Character draw(IGridElement[] ges) {
		switch (ges.length) {
		case 0:
			return '.';
		case 1:
			return ges[0].getSymbol();
		default:
			Character c = null;
			int nbInanimate = 0;
			for (IGridElement ge : ges) {
				final char sym = ge.getSymbol();
				if (isInanimate(sym)) {
					nbInanimate++;
					if (nbInanimate == 2)
						throw new IllegalStateException(
								"Two inanimate objects should not be at the same location");
					if (c == null)
						c = sym;
				} else
					c = sym;
			}
			return c;
		}
	}

	/**
	 * @param detail
	 *            An rng for things that do not need to be constant seed-wise
	 * @param gcs
	 * @param charMap
	 *            A <b>monster-less</b> map. i.e. a map whose all symbols are
	 *            precisely recognized by methods in this class.
	 * @return A grid corresponding to {@code charMap}. The first two dimensions
	 *         are the width and height, the third one stacks the
	 *         {@link IGridElement} (for example a player on a trap, or a player
	 *         riding a monster). There can be nulls in the third dimension,
	 *         denoting {@link #isEmpty(char)} cells.
	 */
	public IStackedGridElements[][] build(RNG detail, IGridColors gcs, char[][] charMap);

	public static final GridConfiguration DEFAULT_CONFIG = new GridConfiguration() {

		@Override
		public boolean isEmpty(char c) {
			/* Squidlib's convention */
			return Constants.DOT == c;
		}

		@Override
		public boolean isWall(char c) {
			/* Squidlib's convention */
			return Constants.WALL == c;
		}

		@Override
		public boolean isWater(char c) {
			/* Squidlib's convention */
			return Constants.WATER == c;
		}

		@Override
		public boolean isTrap(char c) {
			/* Squidlib's convention */
			return Constants.TRAP == c;
		}

		@Override
		public boolean isTraversable(char c) {
			return !isWall(c);
		}

		@Override
		public IStackedGridElements[][] build(RNG detail, IGridColors gcs, char[][] charMap) {
			final int width = charMap.length;
			/*
			 * Case 'width==0' is likely useless, but let's not crash if we can
			 * avoid it.
			 */
			final int height = width == 0 ? 0 : charMap[0].length;
			final IStackedGridElements[][] result = new IStackedGridElements[width][height];
			final List<SColor> wallsColors = gcs.getWalls(Layer.FG);
			final List<SColor> waterColors = gcs.getWalls(Layer.FG);
			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					final char c = charMap[x][y];
					final IInanimateElement e;
					if (isWall(c))
						e = GridElements.createInanimate("wall", c, x, y,
								detail.getRandomElement(wallsColors));
					else if (isWater(c))
						e = GridElements.createInanimate("water", c, x, y,
								detail.getRandomElement(waterColors));
					else if (isEmpty(c))
						e = null;
					else
						throw new IllegalStateException(format(
								"Unrecognized character in (should be monsterless) map: %c", c));
					/* FIXME CH HANDLE WATER */
					result[x][y] = e == null ? new IStackedGridElements.Stackable(null, null, null, null,
							null) : new IStackedGridElements.Wall(e);
				}
			}
			return result;
		}

	};

}
