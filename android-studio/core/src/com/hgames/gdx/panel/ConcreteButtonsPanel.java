package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;

/**
 * The subtype of {@link ButtonsPanel} that I should always use.
 * 
 * @author Clément Hurlin
 */
public abstract class ConcreteButtonsPanel extends ButtonsPanel<Color> {

	protected final GDXGame game;

	protected ConcreteButtonsPanel(GDXGame game, List<IColoredString<Color>> buttonTexts) {
		super(buttonTexts);
		this.game = game;
	}

	@Override
	protected ISquidPanel<Color> buildPanel(int width, int height) {
		return game.buildSquidPanel(width, height);
	}

}
