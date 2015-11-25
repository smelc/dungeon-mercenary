package com.hgames.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.shared.Game;
import com.hgames.shared.SizeManager;
import com.hgames.shared.level.Level;
import com.hgames.shared.panel.AbstractInfoPanel;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public class InfoPanel extends AbstractInfoPanel<Color> {

	protected final /* Game<?> */ GDXGame game;

	/**
	 * @param backer
	 */
	public InfoPanel(Game<Color> game, ISquidPanel<Color> backer) {
		super(game.getColorCenter(), backer);
		this.game = (GDXGame) game;
	}

	@Override
	public void clearAll() {
		/*
		 * Without that, the info panel isn't cleared. InfoPanel#squidClear()
		 * does not suffice.
		 */
		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(ShapeType.Filled);
		sRender.setColor(icf.get(0, 0, 0));
		final SizeManager szm = game.getSizeManager();
		final Coord bottomLeft = szm.getInfoPanelBottomLeft();
		sRender.rect(bottomLeft.x, bottomLeft.y, szm.getInfoPanelCellsWidth() * szm.cellWidth,
				szm.getInfoPanelCellsHeight() * szm.cellHeight);
		sRender.end();
		sRender.dispose();
	}

	/**
	 * Use this method to forward events from this panel to the map.
	 * 
	 * @param mil
	 *            The {@link MapInputListener} in use.
	 */
	public void setMapListener(final InputListener mil) {
		((SquidPanel) backer).addListener(new InputListener() {

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* Because we want to receive 'touchUp' */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float gdxx, float gdxy, int pointer, int button) {
				final Level<?> level = game.getCurrentLevel();
				if (level == null)
					/* Cannot do */
					return;
				final Coord last = level.getLastBotCellMapDrawn();
				if (last == null)
					/* Cannot do */
					return;
				final SizeManager szm = game.getSizeManager();
				/*
				 * We wanna forward to the map input listener, exactly as if it
				 * was higher and the player clicked in its top area.
				 */
				/* (gdxx,gdxy) is in libgdx coordinates, let's convert it */
				/* TODO CH margins ? */
				final int x = MathUtils.round(gdxx / szm.cellWidth);
				final int y = MathUtils.round(gdxy / szm.cellHeight);
				/*
				 * last.y - ...: in Squid coordinates, a higher y is smaller
				 */
				mil.touchUp(event, last.x + x, last.y - (szm.getVisibleVerticallCellsOfMap() + y), pointer,
						button);
			}
		});
	}

}
