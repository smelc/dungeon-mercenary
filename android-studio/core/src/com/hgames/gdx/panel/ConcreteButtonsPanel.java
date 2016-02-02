package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.color.HColorCenter;

import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;

/**
 * The subtype of {@link ButtonsPanel} that I should always use.
 * 
 * @author smelC
 */
public abstract class ConcreteButtonsPanel extends ButtonsPanel<Color> {

	protected final GDXGame game;

	protected ConcreteButtonsPanel(GDXGame game, List<IColoredString<Color>> buttonTexts) {
		this(game, null, null, buttonTexts);
	}

	protected ConcreteButtonsPanel(GDXGame game, /* @Nullable */ ISquidPanel<Color> bg,
			/* @Nullable */ ISquidPanel<Color> fg, List<IColoredString<Color>> buttonTexts) {
		super(bg, fg, buttonTexts);
		this.game = game;

		final HColorCenter<Color> cc = game.getColorCenter();

		this.bgColor = cc.getActionPanelBackgroundColor();
		this.borderMargin = game.getSizeManager().cellWidth / 4;
		this.shortcutCharacterColor = (cc.getShortcutColor());
		this.borderColor = cc.getActionPanelBorderColor();
	}

	@Override
	protected ISquidPanel<Color> buildPanel(int width, int height) {
		return staticBuildPanel(game, width, height);
	}

	protected static ISquidPanel<Color> staticBuildPanel(GDXGame game, int width, int height) {
		return game.buildSquidPanel(width, height, null);
	}

	@Override
	protected void putHook() {
		game.getRenderingNeeds().stage |= true;
	}

	@Override
	protected boolean y_gdxToSquid() {
		return true;
	}
}
