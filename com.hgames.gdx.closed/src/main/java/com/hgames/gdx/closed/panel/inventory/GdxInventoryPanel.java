package com.hgames.gdx.closed.panel.inventory;

import com.badlogic.gdx.math.Vector2;
import com.hgames.core.item.Item;
import com.hgames.core.panel.InventoryPanel;

/**
 * The part of {@link InventoryPanel} that depends on libgdx.
 * 
 * @author smelC
 */
public interface GdxInventoryPanel extends InventoryPanel {

	public Vector2 getGdxPosition(Item item);

}
