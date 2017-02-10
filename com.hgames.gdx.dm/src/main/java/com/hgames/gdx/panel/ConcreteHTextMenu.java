package com.hgames.gdx.panel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.HPanelBuilder;

/**
 * @author smelC
 */
public abstract class ConcreteHTextMenu extends ConcreteTextMenu implements HPanel {

	public ConcreteHTextMenu(HPanelBuilder hpb, HColorCenter<? extends Color> hcc, float width,
			float height) {
		super(hpb, hcc, width, height);
	}

	public ConcreteHTextMenu(GDXGame game, float width, float height) {
		super(game.gameScreen.getPanelBuilder(), game.getColorCenter(), width, height);
	}

}
