package com.hgames.gdx.closed.panel.inventory;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;
import com.hgames.gdx.closed.screen.AbstractScreen;

public interface IInventoryPanelCaller {

	public void handleSpellSelection(Spell spell);

	public int getCellPixelsHeight();

	public int getCellPixelsWidth();

	public AbstractScreen<?, Color> getScreen();

		public BitmapFont getSubscriptFont();
		// For Game:

	public boolean isBackendAsciiOrPixels();

	public void openPanel(Item item);
	// For Game:
			// final GameMenusManager<?> mm = game.getMenusManager();
			// mm.closeAnyMenu();
			// mm.openItemActionPanel(animate, item, false);

}
