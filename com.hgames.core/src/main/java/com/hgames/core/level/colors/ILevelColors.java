package com.hgames.core.level.colors;

import java.util.List;

import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.IColor;

/**
 * The colors within a level. I tried distinguishing the ascii and pixels
 * backend in this interface, by removing all methods except {@link #getTheme()}
 * in the pixels one, but the colors are also used for text and such; and so it
 * is inconvenient/not doable.
 * 
 * @author smelC
 * @param <C>
 *            The type of colors. You could use {@link IColor} for example.
 * @see LevelColors An implementation
 * @see LevelColorsBuilder The implementation's builder
 */
public interface ILevelColors<C> {

	public ILevelColors<C> applyFilter(EndoFilter<C> f);

	public C getChasm(Layer layer);

	public C getChasmNeighborBG();

	/** @return The colors for closed doors. */
	public List<C> getClosedDoorsBG();

	public C getDoorFG();

	/**
	 * @return The possible background colors of empty (walkable) cells.
	 */
	public List<C> getFloorBG();

	public C getGrass(int i);

	/** @return Lighter color first */
	public Pair<C, C> getHealths(boolean ally);

	public C getOpenDoorsBG();

	public C getPedestalBG();

	public IPixelsTheme getPixelsTheme();

	/** @return The foreground of a poisoned cell */
	@Deprecated
	public C getPoisonFG();

	/**
	 * @return The possible background colors of red carpet cells
	 *         (treasure/dangerous rooms).
	 */
	public List<C> getRedCarpetBG();

	public ColorTheme getTheme();

	public C getTombs();

	public C getTorches();

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of the walls.
	 */
	public List<C> getWalls(Layer l);

	public C getWater(boolean shallow, Layer layer, int i);

	public List<C> getWaters(boolean shallow, Layer layer);

	/**
	 * @author smelC
	 * @param <T>
	 */
	public interface EndoFilter<T> {

		public T alter(T t);

	}

	/**
	 * The layer of the color, either the background or the foreground.
	 * 
	 * @author smelC
	 */
	public enum Layer {
		/** The background color */
		BG,
		/** The foreground color */
		FG,
	}

}
