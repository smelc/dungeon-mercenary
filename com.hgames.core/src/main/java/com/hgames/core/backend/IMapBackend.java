package com.hgames.core.backend;

import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;

import squidpony.squidmath.Coord;

/**
 * Interface abstracting drawing.
 * 
 * @author smelC
 */
public interface IMapBackend<T> {

	public void addInventoryPanelMoveAnimation(final /* @Nullable */ Stage toAddTo,
			final /* @Nullable */ Group orToAddTo, Item item, float srcx, float srcy, final float dstx,
			final float dsty, boolean destIsMapViewPortDependent, /* @Nullable */ final Level<?, ?> phantomHolder);

	/**
	 * @param src
	 *            A level-wise coordinate
	 * @param sym
	 * @param dest
	 *            A level-wise coordinate
	 * @param color
	 * @param duration
	 * @param light
	 *            Whether to light nearby cells.
	 */
	public void addProjectileAnimation(float delay, Coord src, /* @Nullable */ StandaloneTileMachine tiles, char sym,
			Coord dest, final T color, float duration, boolean destIsMapViewPortDependent, Runnable post,
			final /* @Nullable */ IMapCellAffector affector, final boolean light);

	public void dispose();

	public AbstractLayersDrawer<?> getLayersDrawer();

	/**
	 * @return The number of vertical cells that this backend shows, or anything
	 *         negative if unavailable
	 */
	public int height();

	public void highlight(MapPanelKind pkind, int x, int y, T cl);

	public boolean isActing();

	public boolean isASCII();

	public void putMaps(Level<?, T> level, DrawOptions opts, double perlinCounter, int horizontalVisibleCells,
			int verticalVisibleCells);

	public void setMapGroup(Group g);

	public void slide(MapPanelKind pkind, Coord absoluteSrc, int xsrc, int ysrc,
			/* @Nullable */ StandaloneTileMachine tiles, String s, T color, Coord absoluteDst, int xdst, int ydst,
			float duration, /* @Nullable */ Runnable post);

	/**
	 * @param absolute
	 *            The absolute squid coordinate
	 * @param relativex
	 *            The x coordinate, relative to the viewport
	 * @param relativey
	 *            The x coordinate, relative to the viewport
	 * @param tile
	 *            The tile to display or null. The tile is not affected by
	 *            {@code tinter} instead its alpha changes.
	 * @param post
	 *            What to execute after the tinting
	 */
	public void tint(MapPanelKind pkind, float delay, Coord absolute, int relativex, int relativey, T tinter,
			/* @Nullable */ Tile tile, float duration, /* @Nullable */ Runnable post);

	/**
	 * @return The number of horizontal cells that this backend shows, or anything
	 *         negative if unavailable
	 */
	public int width();

	/**
	 * @author smelC
	 */
	public static enum MapPanelKind {
		/** The background, it is opaque */
		BG,
		/** The foreground */
		FG,
		/** The fog of war */
		FOW,
		/**
		 * The global lighting, typically affects the whole map (such as fury)
		 */
		LIGHTS,
		/** The lighting, under the fog of war */
		LIGHTS_UNDER_FOW
	}

}
