package com.hgames.gdx.closed.panel.inventory;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.pixels.IPixelsBackend;
import com.hgames.gdx.closed.backend.pixels.PixelsMapBackend;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.screen.AbstractScreen;

final class GameInventoryPanelCaller extends AbstratInventoryPanelCaller {

	protected final GDXGame<?> game;

	public GameInventoryPanelCaller(GDXGame<?> game) {
		this.game = game;
	}

	@Override
	public IPixelsBackend getPixelsBackend() {
		// Valid cast this method is only called by InventoryBar and GDXGame::buildInventoryPanel
		// takes care of checking that backend is pixels before creating an InventoryBar
		return ((PixelsMapBackend) game.getMapBackend()).getCore();
	}

	@Override
	public int getCellPixelsHeight() {
		return game.getSizeManager().cellPixelsHeight;
	}

	@Override
	public int getCellPixelsWidth() {
		return game.getSizeManager().cellPixelsWidth;
	}

	@Override
	public AbstractScreen<?, Color> getScreen() {
		return game.gameScreen;
	}

	@Override
	public void handleSpellSelection(Spell spell) {
		GameInputProcessor.handleSpellSelection(game, spell);
	}

	@Override
	public void openPanel(Item item) {
		final GameMenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openItemActionPanel(game.getPlayerService().getFirstPlayer(true), item, false);
	}

}
