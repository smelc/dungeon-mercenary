package com.hgames.gdx.closed.world;

import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import com.hgames.core.Utils;
import com.hgames.core.world.WorldMap;
import com.hgames.gdx.closed.assets.AbstractTileToTextureRegion;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @see WorldMap the core code
 */
public final class WorldMapActor extends Actor implements Disposable {

	private final MapActorStyle style;
	private final AbstractTileToTextureRegion<WorldTile> tileToTextureRegion;

	private final WorldMap core;

	public WorldMapActor(MapActorStyle sty, AbstractTileToTextureRegion<WorldTile> tileToTextureRegion, int povx,
			int povy, Set<Coord> allowedPath) {
		this.style = sty;
		this.tileToTextureRegion = tileToTextureRegion;
		this.core = new WorldMap(allowedPath, povx, povy);
	}

	@Override
	public void dispose() {
		tileToTextureRegion.dispose();
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final float width = getWidth();
		final float height = getHeight();

		final int maxHorizontalCellsDrawn = MathUtils.floor(width / style.drawnCellSize);
		final int maxVerticalCellsDrawn = MathUtils.floor(height / style.drawnCellSize);

		final int horizontalCellsDrawn = Math.min(maxHorizontalCellsDrawn, style.mapWidthInCells);
		final int verticalCellsDrawn = Math.min(maxVerticalCellsDrawn, style.mapHeightInCells);

		final int povx = core.getPovX();
		final int povy = core.getPovY();

		final int leftx = computeLeftXOrBotY(povx, horizontalCellsDrawn, true);
		final int boty = computeLeftXOrBotY(povy, verticalCellsDrawn, false);

		final TextureRegion mapRegion = tileToTextureRegion.getTextureRegion(WorldTile.MAP);
		mapRegion.setRegion(leftx * style.mapCellWidthSize, boty * style.mapCellHeightSize,
				horizontalCellsDrawn * style.mapCellWidthSize, verticalCellsDrawn * style.mapCellHeightSize);

		final float x = getX();
		final float y = getY();

		/* Draw map */
		batch.draw(mapRegion, x, y, width, height);

		/* Draw POV atop */
		{
			final int relx = povx - leftx;
			final int rely = povy - boty;
			if (0 <= relx && 0 <= rely) {
				final TextureRegion playerRegion = tileToTextureRegion.getTextureRegion(getPOVTile());
				final float povxDrawn = x + (relx * style.drawnCellSize);
				final float povyDrawn = y + (rely * style.drawnCellSize);
				batch.draw(playerRegion, povxDrawn, povyDrawn, style.drawnCellSize, style.drawnCellSize);
			}
		}
	}

	public void tryMove(Direction dir, boolean dry) {
		final boolean moved = core.tryMove(dir, dry);
		if (moved && !dry)
			Gdx.graphics.requestRendering();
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

	protected WorldTile getPOVTile() {
		return WorldTile.MONSTER_SWORDMAN_BLUE;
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
