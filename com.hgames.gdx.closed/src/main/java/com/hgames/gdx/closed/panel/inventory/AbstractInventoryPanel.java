package com.hgames.gdx.closed.panel.inventory;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.item.Item;
import com.hgames.core.panel.InventoryPanel;
import com.hgames.gdx.closed.GDXGame;

/**
 * @author smelC
 */
public abstract class AbstractInventoryPanel extends Actor implements InventoryPanel {

	protected final GDXGame<?> game;

	/** An item thats books a cell, but isnt't displayed */
	/* We only support one phantom at a time. It would be too complex otherwise. */
	protected /* @Nullable */ Item phantom;

	protected AbstractInventoryPanel(GDXGame<?> game) {
		this.game = game;
	}

	@Override
	public final void removePhantom() {
		phantom = null;
	}

}
