package com.hgames.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.shared.Game;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.level.Level;
import com.hgames.shared.panel.AbstractInfoPanel;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.LinesPanel;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class InfoPanel extends AbstractInfoPanel<Color> {

	protected final /* Game<?> */ GDXGame game;
	protected final LinesPanel<Color> backer;

	protected final int hcells;

	public InfoPanel(Game<Color> game, LinesPanel<Color> backer, int pixelWidth) {
		super(game.getColorCenter());
		this.game = (GDXGame) game;
		this.backer = backer;
		this.hcells = (int) Math.floor(pixelWidth / backer.font.getSpaceWidth());
	}

	/**
	 * Use this method to forward events from this panel to the map.
	 * 
	 * @param mil
	 *            The {@link MapInputListener} in use.
	 */
	public void setMapListener(final InputListener mil) {
		backer.addListener(new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				return mil.touchDown(event, x, y, pointer, button);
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
				final IGameMenusManager mm = game.getMenusManager();
				if (mm.isSomeMenuOpen()) {
					/* Like unrecognized stuff in GameInputProcessor */
					mm.closeAnyMenu();
					return;
				}
				final SizeManager szm = game.getSizeManager();
				/*
				 * We wanna forward to the map input listener, exactly as if it
				 * was higher and the player clicked in its top area.
				 */
				/* (gdxx,gdxy) is in libgdx coordinates, let's convert it */
				final int x = MathUtils.round(gdxx / szm.cellWidth);
				final int y = MathUtils.round(gdxy / szm.cellHeight);
				final int sentx = last.x + x;
				/* last.y - ...: in Squid coordinates, a higher y is smaller */
				final int senty = last.y - (szm.getVisibleVerticalCellsOfMap() + y);
				mil.touchUp(event, sentx, senty, pointer, button);
			}
		});
	}

	@Override
	protected int getWidth() {
		return hcells;
	}

	@Override
	protected int getHeight() {
		return backer.vlines;
	}

	@Override
	protected void put(int x, int y, Color black, IColoredString<Color> display) {
		backer.put(x, y, display);
	}

}
