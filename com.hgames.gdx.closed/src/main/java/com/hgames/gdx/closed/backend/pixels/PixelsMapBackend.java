package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.FullMapBackend;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <T>
 */
public class PixelsMapBackend<T> implements FullMapBackend<T> {

	private final TilesLayersDrawer<T> ldrawer;

	public PixelsMapBackend(GDXGame<?> game) {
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
		// TODO Auto-generated method stub

	}

	@Override
	public void tint(MapPanelKind pkind, float delay, int relativex, int relativey, T tinter, float duration,
			Runnable post) {
		// TODO Auto-generated method stub

	}

	@Override
	public void setMapGroup(Group g) {
		// TODO Auto-generated method stub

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

}
