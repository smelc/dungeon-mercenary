package com.hgames.gdx.closed;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.GDXGame.UIElement;
import com.hgames.gdx.closed.input.MapInputListener;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.LinesPanel;

/**
 * @author smelC
 */
@Deprecated
public class InfoPanel<T extends Color> extends LinesPanel<T> {

	protected final GDXGame<?> game;
	protected HColorCenter<T> hcc;

	protected IColoredString<T> lastMerge = null;
	protected int nextMergeIndex = 2;

	/**
	 * @param font
	 * @param height
	 *            The desired pixel height.
	 */
	public InfoPanel(GDXGame<?> game, IMarkup<T> markup, HColorCenter<T> hcc, BitmapFont font, float height) {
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
	public void setMapListener(final MapInputListener mil) {
		addListener(new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				touch(true, event, x, y, pointer, button);
				/* We wanna receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				touch(false, event, x, y, pointer, button);
			}

			private void touch(boolean downOrUp, InputEvent event, float gdxx, float gdxy, int pointer,
					int button) {
				if (!downOrUp && game.getMenusManager().closeAnyMenu())
					/* Like unrecognized stuff in GameInputProcessor */
					return;
				final float screenXPos = game.getPosition(UIElement.INFO_PANEL, true);
				final float screenYPos = game.getPosition(UIElement.INFO_PANEL, false);
				if (screenXPos < 0 || screenYPos < 0)
					return;
				mil.touchFromTheOutside(downOrUp, screenXPos, screenYPos, event, gdxx, gdxy, pointer, button);
			}
		});
	}

	public void setColorCenter(HColorCenter<T> hcc) {
		this.hcc = hcc;
	}

	@Override
	protected IColoredString<T> transform(IColoredString<T> ics, int ydx) {
		IColoredString<T> result = hcc.filter(ics);
		if (Boolean.FALSE.booleanValue())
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
