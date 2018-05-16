package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.core.Global;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.game.Game;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <T>
 */
public class PixelsMapBackend<T> implements FullMapBackend<T> {

	private final Game<?, T> game;
	private final TilesLayersDrawer<T> ldrawer;
	private Actor actor;
	private Group mapGroup;

	public PixelsMapBackend(Game<?, T> game) {
		this.game = game;
		this.ldrawer = new TilesLayersDrawer<T>();
	}

	@Override
	public void addInventoryPanelMoveAnimation(Stage toAddTo, Group orToAddTo, Item item, float srcx, float srcy,
			float dstx, float dsty, boolean destIsMapViewPortDependent, Level<?, ?> phantomHolder) {
		// TODO Auto-generated method stub
	}

	@Override
	public void addProjectileAnimation(float delay, Coord src, char sym, Coord dest, T color, float duration,
			boolean destIsMapViewPortDependent, Runnable post, IMapCellAffector affector, boolean light) {
		// TODO Auto-generated method stub
	}

	@Override
	public void dispose() {
		/* Nothing to do */
	}

	@Override
	public boolean hasActiveAnimations() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public int height() {
		return ldrawer == null ? -1 : ldrawer.height();
	}

	@Override
	public boolean isASCII() {
		return false;
	}

	@Override
	public void put(MapPanelKind pkind, int x, int y, T cl) {
		// TODO Auto-generated method stub

	}

	@Override
	public void putMaps(Level<?, T> level, DrawOptions opts, double perlinCounter, int horizontalVisibleCells,
			int verticalVisibleCells) {
		ldrawer.draw(game, opts, perlinCounter);
		if (actor == null) {
			actor = new Actor() {
				@Override
				public void draw(Batch batch, float parentAlpha) {
					final TileStack[][] layers = ldrawer.getLayers();
					if (layers == null)
						Global.errLog(Tags.RENDER,
								PixelsMapBackend.class.getSimpleName() + ": layers should not be null at this point");
					else
						PixelsMapBackend.this.draw(batch, parentAlpha, layers);
				}
			};
			if (mapGroup == null)
				Global.errLog(Tags.RENDER,
						getClass().getSimpleName() + ": mapGroup should not be null when putting maps");
			else
				mapGroup.addActor(actor);
		}
	}

	@Override
	public void tint(MapPanelKind pkind, float delay, int relativex, int relativey, T tinter, float duration,
			Runnable post) {
		// TODO Auto-generated method stub

	}

	@Override
	public void setMapGroup(Group g) {
		this.mapGroup = g;
	}

	@Override
	public void slide(MapPanelKind pkind, int xsrc, int ysrc, String s, T color, int xdst, int ydst, float duration,
			Runnable post) {
		// TODO Auto-generated method stub

	}

	@Override
	public int width() {
		return ldrawer == null ? -1 : ldrawer.width();
	}

	@Override
	public void addAction(MapPanelKind panel, Action a) {
		// TODO Auto-generated method stub

	}

	private void draw(Batch batch, float parentAlpha, TileStack[][] layers) {
		final int width = layers.length;
		final int height = width == 0 ? 0 : layers[0].length;
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				final TileStack stack = layers[x][y];
				if (stack == null) {
					assert false;
					continue;
				}
				final Coord c = Coord.get(x, y);
				final oryx_16bit_fantasy_world ultimately = interpret(c, sym);
				final TextureRegion region = getTextureRegion(ultimately);
				batch.draw(region, xpos + (x * 24), ypos + (y * 24));
			}
		}
	}

}
