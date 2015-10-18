package com.hgames.gdx.panel;

import java.util.List;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;

import com.hgames.gdx.GDXColor;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.TextPanel;
import com.hgames.shared.IColoredStringProvider;

/**
 * @author Clément Hurlin
 */
public class ConcreteTextPanel<U extends IColoredStringProvider<GDXColor>> extends TextPanel<GDXColor, U> {

	protected final GDXGame game;

	protected final boolean isInventory;

	public ConcreteTextPanel(GDXGame game, int maxWidth, int maxHeight, List<U> content, boolean isInventory) {
		super(maxWidth, maxHeight, content);
		this.game = game;
		this.isInventory = isInventory;

		setMarginColor(game.getColorCenter().getLevelColors().getInventoryMargin());
	}

	public boolean isInventory() {
		return isInventory;
	}

	@Override
	protected ISquidPanel<GDXColor> buildPanel(int width, int height) {
		final SquidPanel sp = game.buildSquidPanel(width, height);
		return new ForwardingGDXPanel(sp, game.getColorCenter());
	}

}
