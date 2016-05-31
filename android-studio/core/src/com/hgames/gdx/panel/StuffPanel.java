package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.color.IColor;

import squidpony.panel.IColoredString;

/**
 * A panel to perform some action on some stuff. This panel always has its first
 * button unbound.
 * 
 * @author smelC
 */
public abstract class StuffPanel extends InGameButtonsPanel {

	protected StuffPanel(GDXGame game, /* @Nullable */ List<IColoredString<Color>> buttonTexts) {
		super(game);

		if (buttonTexts != null)
			addButtons(buttonTexts);

		this.buttonMargin = 0;

		addDoNotBind(0);
	}

	protected StuffPanel(/* @Nullable */ List<? extends IColoredString<? extends IColor>> buttonTexts,
			GDXGame game) {
		this(game, buttonTexts == null ? null : game.getColorCenter().translate(buttonTexts));
	}

}
