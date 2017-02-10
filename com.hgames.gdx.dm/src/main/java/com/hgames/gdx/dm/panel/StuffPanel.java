package com.hgames.gdx.dm.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.color.IColor;
import com.hgames.gdx.dm.GDXGame;

import squidpony.panel.IColoredString;

/**
 * A panel to perform some action on some stuff. This panel always has its first
 * button unbound.
 * 
 * @author smelC
 */
public abstract class StuffPanel extends InGameMenu {

	protected StuffPanel(GDXGame game, /* @Nullable */ List<IColoredString<Color>> buttonTexts) {
		super(game);

		addDoNotBind(0);
		this.buttonBorder = 0;

		if (buttonTexts != null)
			setButtons(buttonTexts);
	}

	protected StuffPanel(/* @Nullable */ List<? extends IColoredString<? extends IColor>> buttonTexts,
			GDXGame game) {
		this(game, buttonTexts == null ? null : game.getColorCenter().translate(buttonTexts));
	}

}
