package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class CannotLoadAchievementsScreen<I extends ILevelIdentifier> extends TimeoutedMenuScreen<I> {

	CannotLoadAchievementsScreen(ScreenInput<I, Color> si) {
		super(si);
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final IColoredString<Color> ics = IColoredString.Impl
				.<Color> create(msgs.achievementsCannotBeLoaded());
		return Lists.newSingletonArrayList(ics);
	}

	@Override
	protected AbstractScreen<I, Color> cloneScreen() {
		return new CannotLoadAchievementsScreen<I>(toScreenInput());
	}

}
