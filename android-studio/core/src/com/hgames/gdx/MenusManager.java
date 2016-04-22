package com.hgames.gdx;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.utils.Array;
import com.hgames.gdx.panel.AddRunicPanel;
import com.hgames.gdx.panel.AltarPanel;
import com.hgames.gdx.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.panel.ConcreteButtonsPanel;
import com.hgames.gdx.panel.ConcreteTextPanel;
import com.hgames.gdx.panel.HPanel;
import com.hgames.gdx.panel.HPanel.PanelKind;
import com.hgames.gdx.panel.InventoryPanel;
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
			Global.log(Tags.GAME, "Trying to open the altar menu on an inactive altar: " + altar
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
	public void openFirstRunicsMenu(IAnimateElement player, IRunic toPut, Coord where) {
		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopWhat(new AddRunicPanel(game, player, toPut, where), true, true);
	}

	@Override
	public void openSecondRunicsMenu(IAnimateElement player, Item item, IRunic toPut, Coord where) {
		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopWhat(
				new ChooseBoostRunicDestinationPanel(game, player, item, toPut, where), true, true);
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

	public void openMenuAtMapTopWhat(ConcreteButtonsPanel bp, boolean takeFocus, boolean left) {
		if (extraPanel != null) {
			Global.log(SquidTags.LAYOUT,
					"Unexpected state: adding a menu while there is only already. Recovering by removing the menu already there");
			closeAnyMenu();
		}

		layoutExtraButtonsPanelAtMapTopWhat(bp, takeFocus, left);
	}

	public void openTextPanel(ConcreteTextPanel tp, boolean takeFocus) {
		if (extraPanel != null) {
			Global.log(SquidTags.LAYOUT,
					"Unexpected state: adding a textpanel while there is only already. Recovering by removing the menu already there");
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
		game.rNeeds.stage = true;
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
		Global.log(Tags.MENUS, "Closing " + extraPanel);

		Global.logIfDebug(Tags.INPUT,
				"[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null");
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
	protected void layoutExtraButtonsPanelAtMapTopWhat(ConcreteButtonsPanel bp, boolean takeFocus,
			boolean left) {
		extraPanel = bp;
		Global.log(SquidTags.LAYOUT, "Adding actor: " + extraPanel);
		game.stage.addActor(bp);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard focus to " + bp);
			game.stage.setKeyboardFocus(bp);
		}

		/*
		 * Do not put margins yet, because 'bp' position isn't set (see call to
		 * setPosition in 'layoutButtonsPanelAtMapTopLeft');
		 */
		bp.putAll(true, false);

		layoutAtMapTopWhat(bp, Coord.get(bp.getHCells(), bp.getVCells()), left);

		bp.putButtonsMarginsAndBorder();

		game.rNeeds.stage |= true;
	}

	protected void layoutTextPanel(ConcreteTextPanel tp, boolean takeFocus) {
		final ScrollPane sp = tp.getScrollPane();
		extraPanel = tp;
		Global.log(SquidTags.LAYOUT, "Adding actor for : " + tp);
		game.stage.addActor(sp);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard focus to " + tp);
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

		game.rNeeds.stage |= true;
	}

	protected void layoutAtMapTopWhat(ButtonsPanel<?> a, Coord size, boolean left) {
		final int xpos;
		final int ypos;

		final SizeManager szm = game.getSizeManager();
		final Coord mapBottomLeft = szm.getMapBottomLeft();

		Global.logIfDebug(Tags.MENUS, "Panel size: " + size.x + "x" + size.y);

		if (left) {
			final int maxHeight = szm.getVisibleVerticalCellsOfMap() - 1;

			/*
			 * We want the inventory to be aligned in the map's top left corner
			 * (margins included) We do not check the y coordinate, as we scroll
			 * if the inventory is too high.
			 */
			int ydiff = maxHeight - size.y;
			if (ydiff < 0)
				ydiff = 0;
			final int yup = ydiff * szm.cellHeight;
			xpos = mapBottomLeft.x + szm.cellWidth;
			ypos = mapBottomLeft.y + yup;
		} else {
			/* These calls MUST be done after #putAll */
			final int width = a.getHCells();
			final int height = a.getVCells();

			final int x = mapBottomLeft.x + ((szm.getVisibleHorizontalCellsOfMap() - 1) * szm.cellWidth);
			final int y = mapBottomLeft.y + ((szm.getVisibleVerticalCellsOfMap() - 1) * szm.cellHeight);
			// /* +1 for the margin w.r.t. to the screen's edge */
			xpos = x - (width * szm.cellWidth);
			/* the same */
			ypos = y - (height * szm.cellHeight);
		}

		/* (x,y) is the top right, let's shift it to the left */

		/* The position set does not account for margins */
		a.setPosition(xpos, ypos);
	}

}