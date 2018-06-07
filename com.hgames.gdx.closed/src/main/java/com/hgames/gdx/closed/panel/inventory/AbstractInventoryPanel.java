package com.hgames.gdx.closed.panel.inventory;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.item.Item;
import com.hgames.gdx.closed.GDXGame;

/**
 * @author smelC
 */
public class AbstractInventoryPanel extends Actor {

	protected final GDXGame<?> game;

	/** An item thats books a cell, but isnt't displayed */
	/* We only support one phantom at a time. It would be too complex otherwise. */
	protected /* @Nullable */ Item phantom;

	protected AbstractInventoryPanel(GDXGame<?> game) {
		this.game = game;
	}

	public void removePhantom() {
		phantom = null;
	}

}
