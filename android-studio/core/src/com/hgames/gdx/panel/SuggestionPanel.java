package com.hgames.gdx.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.color.HColorCenter;

/**
 * @author smelC
 */
public class SuggestionPanel extends ConcreteTextPanel {

	public SuggestionPanel(GDXGame game) {
		super(game, false);

		final HColorCenter<Color> hcc = game.getColorCenter();

		this.backgroundColor = hcc.getWhite();
	}

}
