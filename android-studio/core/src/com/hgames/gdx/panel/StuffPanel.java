package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;

/**
 * A panel to perform some action on some stuff. This panel always has its first
 * button unbound.
 * 
 * @author smelC
 */
public abstract class StuffPanel extends ConcreteButtonsPanel {

	protected StuffPanel(GDXGame game, /* @Nullable */ List<IColoredString<Color>> buttonTexts) {
		super(game, buttonTexts);

		this.buttonMargin = 0;
	}

	protected StuffPanel(/* @Nullable */ List<? extends IColoredString<? extends IColor>> buttonTexts,
			GDXGame game) {
		super(buttonTexts, game);

		this.buttonMargin = 0;
	}

	@Override
	public ButtonsPanel<Color> init(List<IColoredString<Color>> text) {
		final ButtonsPanel<Color> result = super.init(text);

		addDoNotBind(0);

		final int nbb = text.size();
		buttonsAlignment = new int[nbb];
		for (int k = 0; k < nbb; k++)
			/* Align to the right, except the header to the left */
			buttonsAlignment[k] = k == 0 ? -1 : 1;

		return result;
	}

}
