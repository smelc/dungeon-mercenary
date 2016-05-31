package com.hgames.gdx;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.utils.Array;
import com.hgames.gdx.panel.AddRunicPanel;
import com.hgames.gdx.panel.AltarPanel;
import com.hgames.gdx.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.panel.ConcreteTextPanel;
import com.hgames.gdx.panel.HPanel;
import com.hgames.gdx.panel.HPanel.PanelKind;
import com.hgames.gdx.panel.InGameButtonsPanel;
import com.hgames.gdx.panel.InventoryPanel;
import com.hgames.gdx.panel.ItemActionPanel;
import com.hgames.gdx.panel.TightTextMenu;
import com.hgames.gdx.panel.UnequipPanel;
import com.hgames.gdx.screen.GameScreen.ScreenKind;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;

import squidpony.SquidTags;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class MenusManager implements IGameMenusManager {

	protected final GDXGame game;

	/** The extra being displayed now, if any. */
	HPanel extraPanel = null;

	MenusManager(GDXGame game) {
		this.game = game;
	}

	@Override
	public void openAltarMenu(IAnimateElement player, Altar altar) {
		if (!altar.isActive()) {
			Global.errLog(Tags.GAME, "Trying to open the altar menu on an inactive altar: " + altar
					+ ". Not doing it. This is an harmless bug.");
			return;
		}

		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopWhat(new AltarPanel(game, player, altar), true, true);
	}

	@Override
	public void openInventory(IAnimateElement player) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			/* Nothing to do */
			return;

		clearExtraPanel();

		final HColorCenter<Color> colorCenter = game.getColorCenter();
		final Global global = game.getGlobal();
		final SizeManager sizeManager = game.getSizeManager();

		final List<InventoryItemDisplay<Color>> content = InventoryItemDisplay.transform(colorCenter,
				inventory.present(colorCenter, global.messages));

		int maxTextWidth = 0;
		for (InventoryItemDisplay<?> iid : content)
			maxTextWidth = Math.max(iid.display.length(), maxTextWidth);

		/* -1 to always be able to put a margin */
		final int maxWidth = Math.min(sizeManager.getVisibleHorizontalCellsOfMap() - 1, maxTextWidth);
		final int maxHeight = Math.min(content.size(), sizeManager.getVisibleVerticalCellsOfMap() - 2);

		final InventoryPanel inventoryPanel = new InventoryPanel(game, player, maxWidth, maxHeight, content);

		/*
		 * We want the inventory to be aligned in the map's top left corner
		 * (margins included) We do not check the y coordinate, as we scroll if
		 * the inventory is too high.
		 */
		layoutExtraButtonsPanelAtMapTopWhat(inventoryPanel, true, true);
	}

	@Override
	public void openItemActionPanel(IAnimateElement player, Item item) {
		closeAnyMenu();

		openMenuAtMapTopWhat(new ItemActionPanel(game, player, item), true, false);
	}

	@Override
	public void openFirstRunicsMenu(IAnimateElement player, IRunic toPut) {
		closeAnyMenu();

		layoutExtraButtonsPanelAtMapTopWhat(new AddRunicPanel(game, player, toPut), true, true);
	}

	@Override
	public void openSecondRunicsMenu(IAnimateElement player, Item item, IRunic toPut) {
		closeAnyMenu();

		layoutExtraButtonsPanelAtMapTopWhat(new ChooseBoostRunicDestinationPanel(game, player, item, toPut),
				true, true);
	}

	@Override
	public void openResumeSaveQuitMenu(final Direction d) {
		game.gameScreen.next = ScreenKind.RSQS;
		game.gameScreen.slidingDirection = d;
		game.gameScreen.dispose();
	}

	@Override
	public void openUnequipMenu(IAnimateElement ae, Item i) {
		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopWhat(new UnequipPanel(game, ae, i), true, true);
	}

	public void openMenuAtMapTopWhat(InGameButtonsPanel bp, boolean takeFocus, boolean left) {
		if (extraPanel != null) {
			Global.errLog(SquidTags.LAYOUT,
					"Unexpected state: adding a menu while there is only already. Recovering by removing the menu already there.");
			closeAnyMenu();
		}

		layoutExtraButtonsPanelAtMapTopWhat(bp, takeFocus, left);
	}

	public void openTextPanel(ConcreteTextPanel tp, boolean takeFocus) {
		if (extraPanel != null) {
			Global.errLog(SquidTags.LAYOUT,
					"Unexpected state: adding a textpanel while there is only already. Recovering by removing the menu already there.");
			closeAnyMenu();
		}

		layoutTextPanel(tp, takeFocus);
	}

	@Override
	public boolean isInventoryOpen() {
		return extraPanel != null && extraPanel.getPanelKind() == PanelKind.INVENTORY;
	}

	@Override
	public boolean isSomeMenuOpen() {
		return extraPanel != null;
	}

	/**
	 * @return Whether a menu could be acting now.
	 */
	public boolean isActing() {
		return extraPanel != null && extraPanel.isActing();
	}

	/**
	 * Method that should only be called when the next event is a player turn.
	 */
	public void openInventory() {
		if (isInventoryOpen())
			return;

		final IAnimateElement e = game.getPlayerWhoseTurnIsNext();
		openInventory(e);
		game.requestRendering();
	}

	@Override
	public void closeAltarMenu() {
		clearExtraPanel();
	}

	@Override
	public void closeInventory() {
		clearExtraPanel();
	}

	@Override
	public void closeFirstRunicsMenu() {
		clearExtraPanel();
	}

	@Override
	public void closeSecondRunicsMenu() {
		clearExtraPanel();
	}

	@Override
	public void closeUnequipMenu() {
		clearExtraPanel();
	}

	@Override
	public void closeAnyMenu() {
		clearExtraPanel();
	}

	void clearExtraPanel() {
		if (extraPanel == null)
			/* Nothing to do */
			return;

		final Array<Actor> actors = game.stage.getActors();

		/* Generic stuff */
		actors.removeValue(extraPanel.getActor(), true);
		Global.infoLog(Tags.MENUS, "Closing " + extraPanel);

		Global.logIfDebug(Tags.INPUT,
				"[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null", false);
		game.stage.setKeyboardFocus(null);
		game.stage.setScrollFocus(null);

		extraPanel = null;
	}

	/**
	 * @param bp
	 *            A {@link ButtonsPanel} on which
	 *            {@link ButtonsPanel#putAll(boolean, boolean)} wasn't called
	 *            yet.
	 */
	protected void layoutExtraButtonsPanelAtMapTopWhat(InGameButtonsPanel bp, boolean takeFocus,
			boolean left) {
		extraPanel = bp;
		final ScrollPane scrollPane = bp.getScrollPane();
		Global.infoLog(SquidTags.LAYOUT, "Adding actor: " + extraPanel);
		game.stage.addActor(scrollPane);

		final SizeManager szm = game.getSizeManager();
		final float maxWidth = szm.cellWidth * (szm.getVisibleHorizontalCellsOfMap() - 2);
		final float maxHeight = szm.cellHeight * (szm.getVisibleVerticalCellsOfMap() - 2);

		bp.layout(maxWidth, maxHeight, false, false);

		scrollPane.layout();

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT, "[" + getClass().getSimpleName()
					+ "] Giving stage keyboard/scroll focus to " + scrollPane, false);
			game.stage.setKeyboardFocus(scrollPane);
			game.stage.setScrollFocus(scrollPane);
		}

		layoutAtMapTopWhat(bp, left);

		game.requestRendering();
	}

	protected void layoutTextPanel(ConcreteTextPanel tp, boolean takeFocus) {
		final ScrollPane sp = tp.getScrollPane();
		extraPanel = tp;
		Global.logIfDebug(SquidTags.LAYOUT, "Adding actor for : " + tp, false);
		game.stage.addActor(sp);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard/scroll focus to " + tp,
					false);
			game.stage.setKeyboardFocus(sp);
			game.stage.setScrollFocus(sp);
		}

		final SizeManager szm = game.getSizeManager();

		final Coord center = szm.getPixelsCenter();

		/* Math.max is just a defense */
		final float xpos = Math.max(0, center.x - (sp.getWidth() / 2));
		final float ypos = Math.max(0, center.y - (sp.getHeight() / 2));

		sp.setPosition(xpos, ypos);
		tp.getActor().setPosition(xpos, ypos);

		game.requestRendering();
	}

	protected void layoutAtMapTopWhat(TightTextMenu<?> a, boolean left) {
		final float xpos;
		final float ypos;

		final SizeManager szm = game.getSizeManager();
		final Coord mapBottomLeft = szm.getMapBottomLeft();

		final ScrollPane scrollPane = a.getScrollPane();
		final float pixelWidth = scrollPane.getWidth();
		final float pixelHeight = scrollPane.getHeight();

		Global.logIfDebug(Tags.MENUS, "Panel size: " + pixelWidth + "x" + pixelHeight, false);

		if (left) {
			final int maxPixelHeight = (szm.getVisibleVerticalCellsOfMap() - 1) * szm.cellHeight;

			/*
			 * We want the inventory to be aligned in the map's top left corner
			 * (margins included) We do not check the y coordinate, as we scroll
			 * if the inventory is too high.
			 */
			float ydiff = maxPixelHeight - pixelHeight;
			if (ydiff < 0)
				ydiff = 0;
			final float yup = ydiff;
			xpos = mapBottomLeft.x + szm.cellWidth;
			ypos = mapBottomLeft.y + yup;
		} else {
			final int x = mapBottomLeft.x + ((szm.getVisibleHorizontalCellsOfMap() - 1) * szm.cellWidth);
			final int y = mapBottomLeft.y + ((szm.getVisibleVerticalCellsOfMap() - 1) * szm.cellHeight);
			xpos = x - pixelWidth;
			/* the same */
			ypos = y - pixelHeight;
		}

		/* (x,y) is the top right, let's shift it to the left */

		/* The position set does not account for margins */
		a.getScrollPane().setPosition(xpos, ypos);
		a.getTextActor().setPosition(xpos, ypos);
	}

}