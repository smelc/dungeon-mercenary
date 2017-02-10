package com.hgames.gdx.dm;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.hgames.core.dm.IShapeDrawer;
import com.hgames.core.dm.SizeManager;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.color.IColor;
import com.hgames.core.dm.level.Level;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class GDXShapeDrawer implements IShapeDrawer {

	protected final GDXGame game;

	protected ShapeRenderer renderer;

	public GDXShapeDrawer(GDXGame game) {
		this.game = game;
	}

	@Override
	public void drawPoint(float x_, float y_, int size, IColor color, boolean mapRelative) {
		final ShapeRenderer sr = getRenderer();
		final HColorCenter<Color> hcc = game.getColorCenter();
		final float x;
		final float y;
		if (mapRelative) {
			final Level<Color> level = game.getCurrentLevel();
			if (level == null)
				/* Cannot do */
				return;
			final SizeManager szm = game.getSizeManager();
			final Coord bt = level.getLastBotLeftCellMapDrawn();
			x = x_ + (bt.x * szm.cellPixelsWidth);
			y = y_ + (bt.y * szm.cellPixelsHeight);
		} else {
			x = x_;
			y = y_;
		}
		sr.setColor(hcc.get(color));
		sr.begin(ShapeType.Filled);
		sr.circle(x, y, size);
		sr.end();
	}

	public void drawPoint(Vector2 p, int size, IColor color, boolean mapRelative) {
		drawPoint(p.x, p.y, size, color, mapRelative);
	}

	@Override
	public void dispose() {
		if (renderer != null)
			renderer.dispose();
	}

	protected ShapeRenderer getRenderer() {
		if (renderer == null)
			renderer = new ShapeRenderer();
		return renderer;
	}
}
