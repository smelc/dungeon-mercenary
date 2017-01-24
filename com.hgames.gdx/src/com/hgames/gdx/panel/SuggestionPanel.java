package com.hgames.gdx.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.color.HColorCenter;

/**
 * @author smelC
 */
public final class SuggestionPanel extends ConcreteTextPanel {

	public SuggestionPanel(GDXGame game) {
		super(game, false, PanelKind.OTHER);

		final HColorCenter<Color> hcc = game.getColorCenter();

		this.backgroundColor = hcc.getWhite();
	}
}
