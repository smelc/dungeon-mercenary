package com.hgames.gdx.closed.panel.inventory;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;
import com.hgames.gdx.closed.backend.pixels.IPixelsBackend;
import com.hgames.gdx.closed.screen.AbstractScreen;

/**
 * The abstraction over the encloser of {@link InventoryPanel}. Maybe based on a
 * game, maybe not.
 * 
 * @author smelC
 * @see InventoryBar
 * @see PermanentInventoryPanel
 */
public interface IInventoryPanelCaller {

	public IPixelsBackend getPixelsBackend();

	public int getCellPixelsHeight();

	public int getCellPixelsWidth();

	public AbstractScreen<?, Color> getScreen();

	public BitmapFont getSubscriptFont();

	public void handleSpellSelection(Spell spell);

	public boolean isBackendAsciiOrPixels();

	public void openPanel(Item item);

}
