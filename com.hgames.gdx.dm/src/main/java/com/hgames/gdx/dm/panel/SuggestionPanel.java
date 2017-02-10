package com.hgames.gdx.dm.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.gdx.dm.GDXGame;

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
