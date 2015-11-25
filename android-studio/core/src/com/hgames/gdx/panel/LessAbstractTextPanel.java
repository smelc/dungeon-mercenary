package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.TextPanel;
import com.hgames.shared.IColoredStringProvider;

import squidpony.panel.ISquidPanel;

/**
 * @author Clément Hurlin
 */
public abstract class LessAbstractTextPanel<U extends IColoredStringProvider<Color>>
		extends TextPanel<Color, U> {

	protected final GDXGame game;

	public LessAbstractTextPanel(GDXGame game, int maxWidth, int maxHeight, List<U> content) {
		super(maxWidth, maxHeight, content);
		this.game = game;
	}

	@Override
	protected ISquidPanel<Color> buildPanel(int width, int height) {
		return game.buildSquidPanel(width, height, game.getAlreadyAllocatedTCF());
	}

}
