package com.hgames.gdx.closed.world;

import java.util.Set;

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
import com.hgames.core.world.WorldMap;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.assets.AbstractTileToTextureRegion;
import com.hgames.gdx.closed.screen.AbstractScreen;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @see WorldMap the core code
 */
public final class WorldMapActor extends Actor implements Disposable {

	private final AbstractScreen<?, Color> screen;
	private final WorldMapActorStyle style;
	private final AbstractTileToTextureRegion<WorldTile> tileToTextureRegion;

	private final WorldMap core;

	private /* @Nullable */ Texture texture;

	public WorldMapActor(AbstractScreen<?, Color> screen, WorldMapActorStyle sty,
			AbstractTileToTextureRegion<WorldTile> tileToTextureRegion, int povx, int povy, Set<Coord> allowedPath) {
		this.screen = screen;
		this.style = sty;
		this.tileToTextureRegion = tileToTextureRegion;
		this.core = new WorldMap(allowedPath, povx, povy);
		setDebug(true);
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
		final int maxVerticalCellsDrawn = MathUtils.floor(height / style.drawnCellSize);

		final int horizontalCellsDrawn = Math.min(maxHorizontalCellsDrawn, style.mapWidthInCells);
		final int verticalCellsDrawn = Math.min(maxVerticalCellsDrawn, style.mapHeightInCells);

		final int povx = core.getPovX();
		final int povy = core.getPovY();

		final int leftx = computeLeftXOrBotY(povx, horizontalCellsDrawn, true);
		final int boty = computeLeftXOrBotY(povy, verticalCellsDrawn, false);
		System.out.println("leftx: " + leftx + ", boty:" + boty);

		final TextureRegion mapRegion = tileToTextureRegion.getTextureRegion(WorldTile.MAP);
		final int mapImgWidth, mapImgHeight; // Size of the .png file on disk
		{
			final Texture mapTexture = mapRegion.getTexture();
			mapImgWidth = mapTexture.getWidth();
			mapImgHeight = mapTexture.getHeight();
		}

		System.out.println("mapImgWidth: " + mapImgWidth);
		System.out.println("mapImgHeight: " + mapImgHeight);

		final int regw = horizontalCellsDrawn * style.mapCellWidthSize;
		final int regh = verticalCellsDrawn * style.mapCellHeightSize;
		{
			final int regx = leftx * style.mapCellWidthSize;
			final int regy = mapImgHeight - regh;
			System.out.println("regx:" + regx + " regy:" + regy + " regw:" + regw + " regh:" + regh);
			mapRegion.setRegion(regx, regy, regw, regh);
		}

		final float x = getX();
		final float y = getY();

		System.out.println("x: " + x + ", y:" + y);

		/* Draw map. If width > regw or height > regh it is stretched */
		batch.draw(mapRegion, x, y, width, height);

		/*
		 * We don't have to handle a scale < 1 coz it is handled by only displaying a
		 * part of the map.
		 */
		final float scalex = width > regw ? width / regw : 1;
		final float scaley = height / mapImgHeight;

		System.out.println("width: " + width);
		System.out.println("scalex: " + scalex + " scaley:" + scaley);

		final float drawnCellWidth = style.drawnCellSize * scalex;
		final float drawnCellHeight = style.drawnCellSize * scaley;

		System.out.println("drawnCellWidth: " + drawnCellWidth);

		/* Draw POV atop */
		{
			final int relx = povx - leftx; // A number of cells
			final int rely = povy - boty; // A number of cells
			System.out.println("relx: " + relx + ", rely:" + rely);
			if (0 <= relx && 0 <= rely) {
				final TextureRegion playerRegion = tileToTextureRegion.getTextureRegion(getPOVTile());
				final float povxDrawn = x + (relx * drawnCellWidth);
				final float povyDrawn = y + (rely * style.drawnCellSize);
				System.out.println("povxDrawn: " + povxDrawn);
				System.out.println("povyDrawn: " + povyDrawn);
				// batch.draw(playerRegion, povxDrawn, povyDrawn, style.drawnCellSize,
				// style.drawnCellSize);
			}
		}

		if (getDebug()) {
			if (texture == null)
				texture = GDXUtils.createTexture(new Color(1, 0, 0, 1));
			final float xstretch = style.drawnCellSize;
			final float ystretch = style.drawnCellSize;
			/* Draw grid */
			for (int i = 0; i < horizontalCellsDrawn; i++) {
				/* Draw a vertical line */
				final float linex = x + (i * xstretch);
				batch.draw(texture, linex, y, 1, height);
			}
			for (int i = 0; i < verticalCellsDrawn; i++) {
				/* Draw an horizontal line */
				final float liney = y + (i * ystretch);
				batch.draw(texture, x, liney, width, 1);
			}
			/* Draw coordinates */
			final BitmapFont font = screen.getPanelBuilder().getFontSafely(false, style.drawnCellSize / 4);
			for (int i = 0; i < horizontalCellsDrawn; i++) {
				for (int j = 0; j < verticalCellsDrawn; j++) {
					final float textx = x + (i * xstretch) + (xstretch / 2);
					final float texty = y + (j * xstretch) + (ystretch / 2);
					final int cellx = leftx + i;
					final int celly = boty + j;
					final String text = String.valueOf(cellx) + "," + String.valueOf(celly);
					font.draw(batch, text, textx, texty, text.length(), Align.center, false);
				}
			}
		}
	}

	public WorldMap getCore() {
		return core;
	}

	/** @return Whether the move was done */
	public boolean tryMove(Direction dir, boolean dry) {
		final boolean moved = core.tryMove(dir, dry);
		if (moved && !dry)
			Gdx.graphics.requestRendering();
		return moved;
	}

	/** @return A number of cells */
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
