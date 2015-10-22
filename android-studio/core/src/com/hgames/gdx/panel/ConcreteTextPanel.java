package com.hgames.gdx.panel;

import java.util.List;

import squidpony.panel.ISquidPanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.TextPanel;
import com.hgames.shared.IColoredStringProvider;
import com.hgames.shared.color.HColorCenter;

/**
 * @author Clément Hurlin
 */
public class ConcreteTextPanel<U extends IColoredStringProvider<Color>> extends TextPanel<Color, U> {

	protected final GDXGame game;

	protected final boolean isInventory;

	public ConcreteTextPanel(GDXGame game, int maxWidth, int maxHeight, List<U> content, boolean isInventory) {
		super(maxWidth, maxHeight, content);
		this.game = game;
		this.isInventory = isInventory;

		final HColorCenter<Color> cc = game.getColorCenter();
		final Color inventoryMargin = cc.getLevelColors().getInventoryMargin();
		setMarginColor(cc.toIColor(inventoryMargin));
	}

	public boolean isInventory() {
		return isInventory;
	}

	@Override
	protected ISquidPanel<Color> buildPanel(int width, int height) {
		return game.buildSquidPanel(width, height);
	}

}
