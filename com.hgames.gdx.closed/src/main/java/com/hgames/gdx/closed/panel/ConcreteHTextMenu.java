package com.hgames.gdx.closed.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.HPanelBuilder;

/**
 * @author smelC
 */
public abstract class ConcreteHTextMenu extends ConcreteTextMenu implements HPanel {

	public ConcreteHTextMenu(HPanelBuilder hpb, HColorCenter<? extends Color> hcc, float width,
			float height) {
		super(hpb, hcc, width, height);
	}

	public ConcreteHTextMenu(GDXGame<?> game, float width, float height) {
		super(game.gameScreen.getPanelBuilder(), game.getColorCenter(), width, height);
	}

}
