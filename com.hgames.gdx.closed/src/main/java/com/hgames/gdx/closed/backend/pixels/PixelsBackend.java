package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.level.colors.IPixelsTheme;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.TileToTextureRegion;

/**
 * @author smelC
 */
public abstract class PixelsBackend<T extends Color> implements IPixelsBackend {

	protected final HTitle<?> title;
	protected final Vector2 offset;
	private final TileToTextureRegion<Tile> tile2TextureRegion;

	public PixelsBackend(HAssetManager ham, HTitle<?> title) {
		this.title = title;
		this.offset = new Vector2();
		this.tile2TextureRegion = ham.getTileToTextureRegion(title);
	}

	@Override
	public Actor createActor(StandaloneTileMachine tiles) {
		return new StandaloneTileActor(this, tiles);
	}

	@Override
	public Actor createStandaloneActor(IAnimate animate) {
		final StandaloneTileMachine tileMachine = new StandaloneTileMachine(title);
		tileMachine.pushAnimate(animate, false);
		final Actor acteur = new StandaloneTileActor(this, tileMachine);
		return acteur;
	}

	@Override
	public Actor createStandaloneActor(Item item) {
		final StandaloneTileMachine tileMachine = new StandaloneTileMachine(title);
		tileMachine.pushItem(item, false);
		final Actor acteur = new StandaloneTileActor(this, tileMachine);
		return acteur;
	}

	@Override
	public void drawStack(Batch batch, TileStack stack, float xdrawn, float ydrawn, float rotation) {
		final int sz = stack.size();
		final IPixelsTheme theme = getPixelsTheme();
		for (int i = 0; i < sz; i++) {
			final Tile tile = stack.get(i);
			final boolean awareVisible = stack.aware(i);
			float x = xdrawn;
			float y = ydrawn;
			boolean btint = false;
			{
				if (awareVisible) batch.setColor(1, 0, 0, 1);
			}
			{
				final IAnimate animate = stack.animate(i);
				if (animate != null) {
					final T tint = tint(animate);
					if (tint != null) { batch.setColor(tint); btint |= true; }
					if (offset(animate, offset)) {
						/* Apply offset */
						x += offset.x;
						y += offset.y;
						/* Reset */
						offset.x = 0;
						offset.y = 0;
					}
				}
			}
			drawTile(batch, tile, theme, x, y, rotation);
			if (awareVisible || btint) batch.setColor(1, 1, 1, 1); // Restore
		}
	}

	@Override
	public void drawTextureRegion(Batch batch, TextureRegion region, float xdrawn, float ydrawn, float rotation) {
		final int width = getCellPixelsWidth();
		final int height = getCellPixelsHeight();
		final float originx = width / 2;
		final float originy = height / 2;
		final float scaleX = 1f;
		final float scaleY = 1f;
		// public void draw (TextureRegion region, float x, float y, float originX,
		// float originY, float width, float height,
		// float scaleX, float scaleY, float rotation);
		batch.draw(region, xdrawn, ydrawn, originx, originy, width, height, scaleX, scaleY, rotation);
	}

	@Override
	public void drawTile(Batch batch, Tile tile_, /* @Nullable */ IPixelsTheme theme_, float xdrawn, float ydrawn) {
		drawTile(batch, tile_, theme_, xdrawn, ydrawn, /* no rotation */ 0f);
	}

	@Override
	public void drawTile(Batch batch, Tile tile_, /* @Nullable */ IPixelsTheme theme_, float xdrawn, float ydrawn,
			float rotation) {
		if (tile_ == null) {
			assert false;
			return;
		}
		final Tile tile;
		{
			final IPixelsTheme theme = theme_ == null ? getPixelsTheme() : theme_;
			assert theme != null;
			tile = theme == null ? tile_ : theme.interpret(tile_);
		}
		/* Set tile alpha */
		final Color bcolor = batch.getColor();
		batch.setColor(bcolor.r, bcolor.g, bcolor.b, bcolor.a * tile.alpha());
		final TextureRegion region = tile2TextureRegion.getTextureRegion(tile);
		drawTextureRegion(batch, region, xdrawn, ydrawn, rotation);
		/* Restore */
		batch.setColor(1, 1, 1, 1);
	}

	public abstract int getCellPixelsHeight();

	public abstract int getCellPixelsWidth();

	public abstract IPixelsTheme getPixelsTheme();

	protected abstract boolean offset(IAnimate animate, Vector2 buf);

	protected abstract /*@Nullable*/ T tint(IAnimate animate);
}
