package com.hgames.gdx;

import java.util.List;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;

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

		setMarginColor(game.getColorCenter().getGridColors().getInventoryMargin());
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
