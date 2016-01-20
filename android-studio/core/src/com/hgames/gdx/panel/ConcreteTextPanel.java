package com.hgames.gdx.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.TextPanel;

/**
 * The implementation of {@link TextPanel} you need to use.
 * 
 * @author smelC
 */
public class ConcreteTextPanel extends TextPanel<Color> {

	protected final GDXGame game;

	public ConcreteTextPanel(GDXGame game) {
		this.game = game;

		final HColorCenter<Color> hcc = game.getColorCenter();

		final SizeManager szm = game.getSizeManager();

		this.maxHeight = szm.getVisibleVerticalCellsOfMap(); // - 2;
		this.maxWidth = szm.getVisibleHorizontalCellsOfMap(); // - 2;

		this.backgroundColor = hcc.getActionPanelBackgroundColor();
		this.borderColor = hcc.getActionPanelBorderColor();
		this.borderSize = game.getSizeManager().cellWidth / 4;
	}

	@Override
	protected ISquidPanel<Color> buildPanel(int width, int height) {
		final SizeManager szm = game.getSizeManager();
		final int szw = (szm.cellWidth / 3) * 2;
		final int szh = (szm.cellHeight / 3) * 2;
		return game.buildSquidPanel(width, height, szw, szh, null);
		// To have the same cell size as the map
		// return game.buildSquidPanel(width, height,
		// game.getAlreadyAllocatedTCF());
	}

}
