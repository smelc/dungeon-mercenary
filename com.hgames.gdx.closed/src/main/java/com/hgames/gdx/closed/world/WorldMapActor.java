package com.hgames.gdx.closed.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.hgames.core.Utils;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.core.world.RVEWorldMap;
import com.hgames.core.world.WorldMap;
import com.hgames.core.world.WorldMapUIService;
import com.hgames.core.world.WorldTile;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.assets.TileToTextureRegion;
import com.hgames.gdx.closed.screen.AbstractScreen;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @see WorldMap the core code
 */
public final class WorldMapActor<I extends ILevelIdentifier> extends Actor implements Disposable {

	private final AbstractScreen<I, Color> screen;
	private final WorldMapActorStyle style;
	private final TileToTextureRegion<WorldTile> tileToTextureRegion;

	private final WorldMap<I> core;

	private /* @Nullable */ Texture texture;

	public WorldMapActor(AbstractScreen<I, Color> screen, WorldMapActorStyle sty,
			TileToTextureRegion<WorldTile> tileToTextureRegion, WorldSave wsave, WorldMapUIService<I> ui) {
		this.screen = screen;
		this.style = sty;
		this.tileToTextureRegion = tileToTextureRegion;
		this.core = buildCore(screen, sty.mapWidthInCells, sty.mapHeightInCells, wsave, ui);
		setDebug(false);
	}

	@Override
	public void dispose() {
		tileToTextureRegion.dispose();
		if (texture != null) {
			Disposables.safeDispose(texture);
			texture = null;
		}
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		final float width = getWidth();
		final float height = getHeight();

		final int maxHorizontalCellsDrawn = MathUtils.floor(width / style.drawnCellSize);
		assert maxHorizontalCellsDrawn * style.drawnCellSize == width; // Coz the widget should be sized to a multiple
		final int maxVerticalCellsDrawn = MathUtils.floor(height / style.drawnCellSize);
		assert maxVerticalCellsDrawn * style.drawnCellSize == height; // Coz the widget should be sized to a multiple

		final int horizontalCellsDrawn = Math.min(maxHorizontalCellsDrawn, style.mapWidthInCells);
		final int verticalCellsDrawn = Math.min(maxVerticalCellsDrawn, style.mapHeightInCells);

		final int drawnCellWidth = MathUtils.floor(width / horizontalCellsDrawn);
		final int drawnCellHeight = MathUtils.floor(height / verticalCellsDrawn);

		final int povx = core.getPovX();
		final int povy = core.getPovY();

		final int leftx = computeLeftXOrBotY(povx, horizontalCellsDrawn, true);
		final int boty = computeLeftXOrBotY(povy, verticalCellsDrawn, false);

		final TextureRegion mapRegion = tileToTextureRegion.getTextureRegion(WorldTile.MAP);
		final int mapImgHeight = mapRegion.getTexture().getHeight(); // Size of the .png file on disk

		final int regw = horizontalCellsDrawn * style.mapCellWidthSize;
		final int regh = verticalCellsDrawn * style.mapCellHeightSize;
		{
			final int regx = leftx * style.mapCellWidthSize;
			final int regy = (mapImgHeight - regh) - (boty * style.mapCellHeightSize);
			mapRegion.setRegion(regx, regy, regw, regh);
		}

		final float x = getX();
		final float y = getY();

		for (int i = 0; i < horizontalCellsDrawn; i++) {
			for (int j = 0; j < verticalCellsDrawn; j++) {
				final int absx = i + leftx;
				final int absy = j + boty;
				final float drawnx = x + (i * drawnCellWidth);
				final float drawny = y + (j * drawnCellHeight);
				drawCell(batch, povx, povy, mapRegion, absx, absy, drawnx, drawny, drawnCellWidth, drawnCellHeight);
			}
		}

		/* Draw POV atop */
		{
			final int relx = povx - leftx; // A number of cells
			final int rely = povy - boty; // A number of cells
			if (0 <= relx && 0 <= rely) {
				final TextureRegion playerRegion = tileToTextureRegion.getTextureRegion(getPOVTile());
				final float povxDrawn = x + (relx * drawnCellWidth);
				final float povyDrawn = y + (rely * drawnCellHeight);
				batch.draw(playerRegion, povxDrawn, povyDrawn, drawnCellWidth, drawnCellHeight);
			}
		}

		if (getDebug()) {
			if (texture == null)
				texture = screen.getAssetManager().getTexture(TextureKind.PIXMAP);
			final Color color = screen.getColorCenter().get(255, 0, 0);
			final float xstretch = drawnCellWidth;
			final float ystretch = drawnCellHeight;
			/* Draw grid */
			for (int i = 0; i < horizontalCellsDrawn; i++) {
				/* Draw a vertical line */
				final float linex = x + (i * xstretch);
				GDXUtils.drawRectangle(batch, texture, color, linex, y, 1, height);
			}
			for (int i = 0; i < verticalCellsDrawn; i++) {
				/* Draw an horizontal line */
				final float liney = y + (i * ystretch);
				GDXUtils.drawRectangle(batch, texture, color, x, liney, width, 1);
			}
			/* Draw coordinates */
			final BitmapFont font = screen.getPanelBuilder().getFontSafely(false, style.drawnCellSize / 4);
			for (int i = 0; i < horizontalCellsDrawn; i++) {
				for (int j = 0; j < verticalCellsDrawn; j++) {
					final float textx = x + (i * xstretch) + (xstretch / 2);
					final float texty = y + (j * ystretch) + (ystretch / 2);
					final String text = String.valueOf(leftx + i) + "," + String.valueOf(boty + j);
					font.draw(batch, text, textx, texty, text.length(), Align.center, false);
				}
			}
			final Color orange = screen.getColorCenter().get(255, 106, 0);
			for (Coord allowed : core.getAllowedPath()) {
				if (allowed.x < leftx || (leftx + horizontalCellsDrawn) < allowed.x)
					/* Now in viewport */
					continue;
				if (allowed.y < boty || (boty + verticalCellsDrawn) < allowed.y)
					/* Now in viewport */
					continue;
				final int relx = allowed.x - leftx;
				final int rely = allowed.y - boty;
				final float drawnx = x + (relx * drawnCellWidth);
				final float drawny = y + (rely * drawnCellHeight);
				GDXUtils.drawRectangleFrame(batch, texture, orange, drawnx, drawny, drawnCellWidth, drawnCellHeight);
			}
		}
	}

	public WorldMap<I> getCore() {
		return core;
	}

	/** @return Whether the move was done */
	public boolean tryMove(Direction dir, boolean dry) {
		final boolean moved = core.tryMove(dir, dry);
		if (moved && !dry)
			Gdx.graphics.requestRendering();
		return moved;
	}

	/**
	 * Draw custom FG and blackify unknown areas and do fog of war.
	 * 
	 * @param batch
	 * @param leftx
	 * @param boty
	 * @param drawnCellWidth
	 * @param drawnCellHeight
	 * @param verticalCellsDrawn
	 * @param horizontalCellsDrawn
	 */
	protected void drawCustomFGAndUnknown(Batch batch, int leftx, int boty, float drawnCellWidth, float drawnCellHeight,
			int horizontalCellsDrawn, int verticalCellsDrawn, int povx, int povy) {
		final TextureRegion black = tileToTextureRegion.getTextureRegion(WorldTile.BLACK);
		final float x = getX();
		final float y = getY();
		for (int i = 0; i < horizontalCellsDrawn; i++) {
			for (int j = 0; j < verticalCellsDrawn; j++) {
				final int absx = leftx + i;
				final int absy = boty + j;
				final boolean known = core.isKnown(absx, absy);
				final float drawnx = x + (i * drawnCellWidth);
				final float drawny = y + (j * drawnCellHeight);
				if (known) {
					/* Is there a custom FG ? */
					final WorldTile fg = core.getAdditionalFG(absx, absy);
					if (fg != null) {
						final TextureRegion region = tileToTextureRegion.getTextureRegion(fg);
						batch.draw(region, drawnx, drawny, drawnCellWidth, drawnCellHeight);
					}
					/* Apply fog of war? */
					// final double light = core.getLight(j, j);
					/* The fow doesn't work well because I bet distances are too small, hence: */
					final double light = distance(povx, povy, absx, absy);
					final WorldTile tile = getFowTile(light / 30d);
					if (tile != null) {
						final TextureRegion region = tileToTextureRegion.getTextureRegion(tile);
						batch.draw(region, drawnx, drawny, drawnCellWidth, drawnCellHeight);
					}
				} else {
					batch.draw(black, drawnx, drawny, drawnCellWidth, drawnCellHeight);
				}
			}
		}
	}

	/** @return A number of cells */
	private int computeLeftXOrBotY(int playerX, int visibleCells, boolean xOrY) {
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

	private void drawCell(Batch batch, int povx, int povy, TextureRegion mapRegion, int absx, int absy, float drawnx,
			float drawny, int drawnCellWidth, int drawnCellHeight) {
		final boolean known = core.isKnown(absx, absy);
		if (!known)
			/* Don't draw anything */
			return;
	
		final int mapImgHeight = mapRegion.getTexture().getHeight(); // Size of the .png file on disk
		final int regx = absx * style.mapCellWidthSize;
		final int regy = mapImgHeight - ((absy + 1) * style.mapCellHeightSize);
		mapRegion.setRegion(regx, regy, style.mapCellWidthSize, style.mapCellHeightSize);
		batch.draw(mapRegion, drawnx, drawny, drawnCellWidth, drawnCellHeight);
	
		/* Is there a custom FG ? */
		final WorldTile fg = core.getAdditionalFG(absx, absy);
		if (fg != null) {
			final TextureRegion region = tileToTextureRegion.getTextureRegion(fg);
			batch.draw(region, drawnx, drawny, drawnCellWidth, drawnCellHeight);
		}
	
		/* Apply fog of war? */
		// final double light = core.getLight(j, j);
		/* The fow doesn't work well because I bet distances are too small, hence: */
		final double light = distance(povx, povy, absx, absy);
		final WorldTile tile = getFowTile(light / 30d);
		if (tile != null) {
			final TextureRegion region = tileToTextureRegion.getTextureRegion(tile);
			batch.draw(region, drawnx, drawny, drawnCellWidth, drawnCellHeight);
		}
	}

	private WorldTile getPOVTile() {
		return WorldTile.MONSTER_SWORDMAN_BLUE;
	}

	private double distance(int x, int y, int x2, int y2) {
		return Math.sqrt((x2 - x) * (x2 - x) + (y2 - y) * (y2 - y));
	}

	private static <I extends ILevelIdentifier> WorldMap<I> buildCore(AbstractScreen<I, Color> screen,
			int mapWidthInCells, int mapHeightInCells, WorldSave wsave, WorldMapUIService<I> ui) {
		final HTitle<?> title = screen.getTitle();
		switch (title.getKind()) {
		case DM:
			assert false;
			return null;
		case RVE:
			@SuppressWarnings("unchecked")
			final HTitle<RVELevelIdentifier> rve = (HTitle<RVELevelIdentifier>) title;
			@SuppressWarnings("unchecked")
			final WorldMapUIService<RVELevelIdentifier> rveUI = (WorldMapUIService<RVELevelIdentifier>) ui;
			final WorldMap<RVELevelIdentifier> rveMap = RVEWorldMap.create(rve, screen.getMessages(), mapWidthInCells,
					mapHeightInCells, wsave, rveUI);
			@SuppressWarnings("unchecked")
			final WorldMap<I> result = (WorldMap<I>) rveMap;
			return result;
		}
		throw Exceptions.newUnmatchedISE(title.getKind());
	}

	private static /* @Nullable */ WorldTile getFowTile(double light) {
		if (light <= 0.1)
			return null;
		else if (light <= 0.2)
			return WorldTile.FOW1;
		else if (light <= 0.3)
			return WorldTile.FOW2;
		else if (light <= 0.4)
			return WorldTile.FOW3;
		else if (light <= 0.5)
			return WorldTile.FOW4;
		else if (light <= 0.6)
			return WorldTile.FOW5;
		else if (light <= 0.7)
			return WorldTile.FOW6;
		else if (light <= 0.8)
			return WorldTile.FOW7;
		else if (light <= 0.9)
			return WorldTile.FOW8;
		else if (light < 1.0)
			return WorldTile.FOW9;
		else
			return WorldTile.BLACK;
	}

	/**
	 * @author smelC
	 */
	public static final class WorldMapActorStyle {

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

		public WorldMapActorStyle(int drawnCellSize, int mapWidthInCells, int mapHeightInCells, int mapCellWidthSize,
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
