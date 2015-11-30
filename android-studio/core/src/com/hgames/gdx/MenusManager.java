package com.hgames.gdx;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Array;
import com.hgames.gdx.panel.AddRunicPanel;
import com.hgames.gdx.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.panel.InventoryPanel;
import com.hgames.gdx.panel.UnequipPanel;
import com.hgames.gdx.screen.ResumeSaveQuitScreen;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public class MenusManager implements IGameMenusManager {

	protected final GDXGame game;

	/**
	 * The extra being displayed now, if any. For the moment, it can be an
	 * {@link InventoryPanel} or a {@link AddRunicPanel}. If a new type is
	 * added, then every place marked "(ExtraPanelExtend)" should be checked.
	 */
	Actor extraPanel = null;

	/** The resume/save/quit screen, if being shown */
	ResumeSaveQuitScreen rsqs;

	MenusManager(GDXGame game) {
		this.game = game;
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

		/* -1 to always be able to put a margin */
		final int maxWidth = sizeManager.getVisibleHorizontalCellsOfMap() - 1;
		final int maxHeight = sizeManager.getVisibleVerticallCellsOfMap() - 1;

		/* Push the new panels */
		final InventoryPanel inventoryPanel = new InventoryPanel(game, player, maxWidth, maxHeight, content);

		/*
		 * We want the inventory to be aligned in the map's top left corner
		 * (margins included) We do not check the y coordinate, as we scroll if
		 * the inventory is too high.
		 */
		layoutAtMapTopLeft(inventoryPanel, inventoryPanel.getMarginLessSizeInCells());

		inventoryPanel.setBorderSize(sizeManager.cellWidth / 2);

		inventoryPanel.draw(colorCenter, sizeManager);
		game.rNeeds.extraPanel = true;

		/* Color the background, must be done after draw() */
		inventoryPanel.fillBG(colorCenter.getInventoryBackgroundColor());

		game.stage.addActor(inventoryPanel);
		extraPanel = inventoryPanel;
		game.stage.setKeyboardFocus(extraPanel);
	}

	@Override
	public void openFirstRunicsMenu(IAnimateElement player, IRunic toPut, Coord where) {
		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopLeft(new AddRunicPanel(game, player, toPut, where), true);
	}

	@Override
	public void openSecondRunicsMenu(IAnimateElement player, Item item, IRunic toPut, Coord where) {
		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopLeft(
				new ChooseBoostRunicDestinationPanel(game, player, item, toPut, where), true);
	}

	@Override
	public void openResumeSaveQuitMenu(final Direction d) {
		if (rsqs != null)
			/* Nothing to do */
			return;

		/* Only slide on desktop, where it is smooth */
		final Direction dir = d; // null; // Gdx.app.getType() ==
									// ApplicationType.Desktop ? d : null;

		rsqs = new ResumeSaveQuitScreen(game.gameScreen.toScreenInput(), game.stage, game, dir) {
			@Override
			protected Direction getSlidingDirection() {
				return dir;
			}

			@Override
			protected void selectedButton(int i) {
				if (i == 0) {
					/* Resume */
					/* Delete this panel */
					rsqs.dispose();
					MenusManager.this.rsqs = null;
					/* Redraw screen */
					MenusManager.this.game.putAll(true);
				} else if (i == 1 && ipd.canSave()) {
					/* Save, then quit */
					ipd.save(game.toSave());
					/* Then quit game (but not application) */
					MenusManager.this.game.quit();
				} else if (i == 1 || i == 2) {
					/*
					 * If 'i == 1', then 'ipd.canSave()' does not hold, and
					 * panels had only two buttons.
					 */

					/* Quit without saving */
					/* Destroy current save, if any */
					ipd.destroyCurrentSave();
					/* Then quit game (but not application) */
					MenusManager.this.game.quit();
				} else
					Gdx.app.log(Tags.SCREEN, "Unexpected button index in Resume/Save/Quit screen: " + i);
			}
		};

		rsqs.render(0L);
	}

	@Override
	public void openUnequipMenu(IAnimateElement ae, Item i) {
		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopLeft(new UnequipPanel(game, ae, i), true);
	}

	@Override
	public boolean isInventoryOpen() {
		return extraPanel instanceof InventoryPanel;
	}

	@Override
	public boolean isRunicsMenuOpen() {
		return extraPanel instanceof AddRunicPanel;
	}

	@Override
	public boolean isResumeSaveQuitMenuOpen() {
		return rsqs != null;
	}

	/**
	 * Method that should only be called when the next event is a player turn.
	 */
	public void openInventory() {
		if (isInventoryOpen())
			return;

		final IAnimateElement e = game.getPlayerWhoseTurnIsNext();
		openInventory(e);
		game.rNeeds.extraPanel = true;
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
	public void closeResumeSaveQuitMenu() {
		if (rsqs != null)
			rsqs.dispose();
	}

	@Override
	public void closeUnequipMenu() {
		clearExtraPanel();
	}

	void clearExtraPanel() {
		if (extraPanel == null)
			/* Nothing to do */
			return;

		final Array<Actor> actors = game.stage.getActors();

		if (extraPanel instanceof InventoryPanel) {
			/* Specific stuff */
			final Actor subPanel = ((InventoryPanel) extraPanel).getSubPanel();
			if (subPanel != null)
				/* Yes, MUST be done like this. Don't change it you fool */
				actors.removeValue(subPanel, true);
		}

		/* Generic stuff */
		actors.removeValue(extraPanel, true);
		extraPanel = null;
		game.stage.setKeyboardFocus(null);
	}

	/**
	 * @param bp
	 *            A {@link ButtonsPanel} on which
	 *            {@link ButtonsPanel#putAll(boolean, boolean)} wasn't called
	 *            yet.
	 */
	protected void layoutExtraButtonsPanelAtMapTopLeft(ButtonsPanel<?> bp, boolean takeFocus) {
		extraPanel = bp;
		if (takeFocus)
			game.stage.setKeyboardFocus(bp);
		bp.borderMargin = game.getSizeManager().cellWidth / 4;

		/*
		 * Do not put margins yet, because 'bp' position isn't set (see call to
		 * setPosition in 'layoutButtonsPanelAtMapTopLeft');
		 */
		bp.putAll(true, false);
		game.rNeeds.extraPanel = true;

		layoutAtMapTopLeft(bp, Coord.get(bp.getHCells(), bp.getVCells()));

		bp.putButtonsMarginsAndBorder();

		game.stage.addActor(extraPanel);
	}

	protected void layoutAtMapTopLeft(Actor a, Coord size) {
		final int xpos;
		final int ypos;

		final SizeManager sizeManager = game.getSizeManager();
		final Coord mapBottomLeft = sizeManager.getMapBottomLeft();

		final int maxHeight = sizeManager.getVisibleVerticallCellsOfMap() - 1;

		/*
		 * We want the inventory to be aligned in the map's top left corner
		 * (margins included) We do not check the y coordinate, as we scroll if
		 * the inventory is too high.
		 */
		int ydiff = maxHeight - size.y;
		if (ydiff < 0)
			ydiff = 0;
		final int yup = ydiff * sizeManager.cellHeight;
		xpos = mapBottomLeft.x + sizeManager.cellWidth;
		ypos = mapBottomLeft.y + yup;

		/* The position set does not account for margins */
		a.setPosition(xpos, ypos);
	}

}