package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class CannotLoadHighScoresScreen<I extends ILevelIdentifier> extends TimeoutedMenuScreen<I> {

	CannotLoadHighScoresScreen(AbstractScreen.ScreenInput<I, Color> si) {
		super(si);
	}

	@Override
	protected AbstractScreen<I, Color> cloneScreen() {
		return new CannotLoadHighScoresScreen<I>(toScreenInput());
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText() {
		final IColoredString<Color> ics = IColoredString.Impl.<Color> create(msgs.highScoresCannotBeLoaded());
		return Lists.newSingletonArrayList(ics);
	}

}
