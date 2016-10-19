package com.hgames.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.level.Level;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.LinesPanel;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class InfoPanel<T extends Color> extends LinesPanel<T> {

	protected final GDXGame game;
	protected HColorCenter<T> hcc;

	protected IColoredString<T> lastMerge = null;
	protected int nextMergeIndex = 2;

	/**
	 * @param font
	 * @param height
	 *            The desired pixel height.
	 */
	public InfoPanel(GDXGame game, IMarkup<T> markup, HColorCenter<T> hcc, BitmapFont font, float height) {
		super(markup, font, LinesPanel.computeMaxLines(font, height));
		this.game = game;
		this.hcc = hcc;

		this.clearingColor = hcc.getBlack();
		this.drawBottomUp = true;
	}

	@Override
	public void addFirst(IColoredString<T> ics) {
		if (content.isEmpty()) {
			/* Boot */
			lastMerge = ics;
			super.addFirst(ics);
		} else {
			/* Check if text being added is the same as the previous one */
			final IColoredString<T> target = lastMerge == null ? content.getFirst() : lastMerge;
			if (IColoredString.Impl.equals(ics, target)) {
				final IColoredString<T> toDisplay = IColoredString.Impl.clone(target);
				toDisplay.append(" (x" + nextMergeIndex + ")", null);
				lastMerge = ics;
				nextMergeIndex++;
				content.remove(0);
				super.addFirst(toDisplay);
			} else {
				/* Reset */
				lastMerge = null;
				nextMergeIndex = 2;
				super.addFirst(ics);
			}
		}
	}

	@Override
	public void addLast(IColoredString<T> ics) {
		Global.log(Tags.INFOS, getClass().getSimpleName() + "::addLast(...) shouldn't be used", true);
		super.addLast(ics);
	}

	/**
	 * Use this method to forward events from this panel to the map.
	 * 
	 * @param mil
	 *            The {@link MapInputListener} in use.
	 */
	public void setMapListener(final InputListener mil) {
		addListener(new InputListener() {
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
				final Coord last = level.getLastBotLeftCellMapDrawn();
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
				// FIXME FIXME CH
				//final int senty = last.y - (szm.getVisibleVerticalCellsOfMap() + y);
				mil.touchUp(event, sentx, 0/*senty*/, pointer, button);
			}
		});
	}

	public void setColorCenter(HColorCenter<T> hcc) {
		this.hcc = hcc;
	}

	@Override
	protected IColoredString<T> transform(IColoredString<T> ics, int ydx) {
		IColoredString<T> result = hcc.filter(ics);
		if (Boolean.FALSE)
			/* Greify */
			result = greify(result);
		return result;
	}

	protected IColoredString<T> greify(IColoredString<T> input) {
		final IColoredString<T> result = IColoredString.Impl.create();
		for (IColoredString.Bucket<T> bucket : input)
			result.append(bucket.getText(), hcc.greify(bucket.getColor(), false));
		return result;
	}

}
