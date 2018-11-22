package com.hgames.gdx.closed.panel.textandchoices;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.widget.OKGamePanel;
import com.hgames.lib.collection.list.Lists;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class YouCannotDiveIntoTheDepthsPanel extends OKGamePanel {

	public YouCannotDiveIntoTheDepthsPanel(GDXGame<?> game, float width) {
		super(game, width, buildText(game.getMessages()));
	}

	private static List<? extends IColoredString<Color>> buildText(IMessages msgs) {
		final List<IColoredString<Color>> result = Lists.newArrayListWithExpectedSize(1);
		result.add(IColoredString.Impl.<Color>create(msgs.youCannotDiveIntoTheDepthsItWouldKillYou()));
		return result;
	}

}
