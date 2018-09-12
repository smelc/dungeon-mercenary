package com.hgames.gdx.closed.map;

import java.util.Set;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.Utils;
import com.hgames.gdx.closed.assets.AbstractTileToTextureRegion;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TilesMapping;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class MapActor extends Actor {

	@SuppressWarnings("unused")
	private final HAssetManager assets;
	private final MapActorStyle style;
	private final TilesMapping mapping;

	private final AbstractTileToTextureRegion<MapTile> tileToTextureRegion;

	private final Set<Coord> allowedPath;

	private int povx;
	private int povy;

	public MapActor(HAssetManager assets, MapActorStyle sty, TilesMapping mapping,
			AbstractTileToTextureRegion<MapTile> tileToTextureRegion, int povx, int povy, Set<Coord> allowedPath) {
		this.assets = assets;
		this.style = sty;
		this.mapping = mapping;
		this.tileToTextureRegion = tileToTextureRegion;
		this.povx = povx;
		this.povy = povy;
		this.allowedPath = allowedPath;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final float width = getWidth();
		final float height = getHeight();

		final int maxHorizontalCellsDrawn = MathUtils.floor(width / style.drawnCellSize);
		final int maxVerticalCellsDrawn = MathUtils.floor(height / style.drawnCellSize);

		final int horizontalCellsDrawn = Math.min(maxHorizontalCellsDrawn, style.mapWidthInCells);
		final int verticalCellsDrawn = Math.min(maxVerticalCellsDrawn, style.mapHeightInCells);

		final int leftx = computeLeftXOrBotY(povx, horizontalCellsDrawn, true);
		final int boty = computeLeftXOrBotY(povy, verticalCellsDrawn, false);

		final TextureRegion mapRegion = tileToTextureRegion.getTextureRegion(MapTile.MAP);
		mapRegion.setRegion(leftx * style.mapCellWidthSize, boty * style.mapCellHeightSize,
				horizontalCellsDrawn * style.mapCellWidthSize, verticalCellsDrawn * style.mapCellHeightSize);

		batch.draw(mapRegion, getX(), getY(), width, height);
	}

	protected int computeLeftXOrBotY(int playerX, int visibleCells, boolean xOrY) {
		final int w = visibleCells;

		final int r;
		if (Utils.isEven(w)) {
			/* No rounding */
			final int halfWidth = w / 2;
			assert halfWidth * 2 == w;
			r = (playerX - halfWidth) + 1;
		} else {
			/*
			 * The player is exactly centered, i.e. it is in the middle column
			 */
			r = playerX - ((int) Math.ceil(w / 2f));
		}
		if (r < 0)
			return 0;
		else {
			final int width = xOrY ? style.mapWidthInCells : style.mapHeightInCells;
			if (width <= r + w)
				return width - w;
			else
				/* We're good to go */
				return r;
		}
	}

	/**
	 * @author smelC
	 */
	public static final class MapActorStyle {

		/** The size with which to draw cells (zoom dependent) */
		public final int drawnCellSize;

		/** The number of horizontal cells in the map */
		public final int mapWidthInCells;

		/** The number of vertical cells in the map */
		public final int mapHeightInCells;

		/** The width of cells in the map .png file (fixed for a given .png file) */
		public final int mapCellWidthSize;

		/** The height of cells in the map .png file (fixed for a given .png file) */
		public final int mapCellHeightSize;

		public MapActorStyle(int drawnCellSize, int mapWidthInCells, int mapHeightInCells, int mapCellWidthSize,
				int mapCellHeightSize) {
			this.drawnCellSize = drawnCellSize;
			assert 0 <= mapWidthInCells;
			this.mapWidthInCells = mapWidthInCells;
			assert 0 <= mapHeightInCells;
			this.mapHeightInCells = mapHeightInCells;
			this.mapCellWidthSize = mapCellWidthSize;
			this.mapCellHeightSize = mapCellHeightSize;
		}
	}

}
