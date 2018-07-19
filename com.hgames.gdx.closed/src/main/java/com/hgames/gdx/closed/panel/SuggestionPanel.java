package com.hgames.gdx.closed.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;

/**
 * @author smelC
 */
public final class SuggestionPanel extends ConcreteTextPanel {

	public SuggestionPanel(GDXGame<?> game) {
		super(game, false, PanelKind.OTHER);

		final HColorCenter<Color> hcc = game.getColorCenter();

		this.backgroundColor = hcc.getWhite();
	}
}
