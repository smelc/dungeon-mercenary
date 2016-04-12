package com.hgames.gdx;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Array;
import com.hgames.gdx.panel.AddRunicPanel;
import com.hgames.gdx.panel.AltarPanel;
import com.hgames.gdx.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.panel.InventoryPanel;
import com.hgames.gdx.panel.UnequipPanel;
import com.hgames.gdx.screen.AbstractScreen;
import com.hgames.gdx.screen.GameScreen.ScreenKind;
import com.hgames.gdx.screen.ResumeSaveQuitScreen;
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
import squidpony.squidgrid.gui.gdx.TextPanel;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class MenusManager implements IGameMenusManager {

	protected final GDXGame game;

	/**
	 * The extra being displayed now, if any. For the moment, it can be an
	 * {@link InventoryPanel} or a {@link AddRunicPanel}. If a new type is
	 * added, then every place marked "(ExtraPanelExtend)" should be checked.
	 */
	Actor extraPanel = null;

	/** Can be the resume/save/quit screen, if being shown */
	AbstractScreen<?> extraScreen;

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
		if (isResumeSaveQuitMenuOpen())
			/* Nothing to do */
			return;

		final Direction dir = d;

		extraScreen = new ResumeSaveQuitScreen(game.gameScreen.toScreenInput(), game.stage, game, dir) {
			@Override
			protected Direction getSlidingDirection() {
				return dir;
			}

			@Override
			protected void selectedButton(int i) {
				if (i == 0) {
					/* Resume */
					/* Delete this panel */
					if (extraScreen != null) {
						/* I need that since the new menus. Update: should be fixed now. */
						Global.log(Tags.MENUS,
								"RSQS receiving an input while AbstractMenuScreen disposed it already. This is an harmless bug.");
						extraScreen.dispose();
					}
					MenusManager.this.extraScreen = null;
					/* Redraw screen */
					MenusManager.this.game.putAll(true);
				} else if (i == 1 && ipd.canSave()) {
					/* Save, then quit */
					assert ipd.canSave();
					ipd.save(game.toSave());
					/* Then quit game (but not application) */
					/* This disposes the GameScreen */
					MenusManager.this.game.quit(ScreenKind.STARTUP);
				} else if (i == 1 || i == 2) {
					/*
					 * If 'i == 1', then 'ipd.canSave()' does not hold, and
					 * panels had only two buttons.
					 */

					/* Quit without saving */
					/* Destroy current save, if any */
					ipd.destroyCurrentSave();
					/* Then quit game (but not application) */
					/* This disposes the GameScreen */
					MenusManager.this.game.quit(ScreenKind.LOSS);
				} else
					Gdx.app.log(SquidTags.SCREEN, "Unexpected button index in Resume/Save/Quit screen: " + i);
			}

			@Override
			protected void cancel() {
				/* 'resume' */
				selectedButton(0);
			}

			@Override
			protected AbstractScreen<Color> getNext0() {
				return game.gameScreen;
			}

			@Override
			protected AbstractScreen<Color> getNextAfterResize() {
				return getNext0();
			}
		};

		/* Required when Direction is NONE and it won't get drawn when acting */
		/* In essence, this does a put */
		extraScreen.render(Gdx.graphics.getDeltaTime());
		/* Not needed, as AbstractMenuScreen draw in its render method */
		// game.rNeeds.stage |= true;
	}

	@Override
	public void openUnequipMenu(IAnimateElement ae, Item i) {
		if (extraPanel != null)
			/* Weird */
			return;

		layoutExtraButtonsPanelAtMapTopWhat(new UnequipPanel(game, ae, i), true, true);
	}

	public void openMenuAtMapTopWhat(ButtonsPanel<?> bp, boolean takeFocus, boolean left) {
		if (extraPanel != null) {
			Global.log(SquidTags.LAYOUT,
					"Unexpected state: adding a menu while there is only already. Recovering by removing the menu already there");
			closeAnyMenu();
		}

		layoutExtraButtonsPanelAtMapTopWhat(bp, takeFocus, left);
	}

	public void openTextPanel(TextPanel<?> tp, boolean takeFocus) {
		if (extraPanel != null) {
			Global.log(SquidTags.LAYOUT,
					"Unexpected state: adding a textpanel while there is only already. Recovering by removing the menu already there");
			closeAnyMenu();
		}

		layoutTextPanel(tp, takeFocus);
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
		if (extraScreen == null)
			return false;
		else
			return extraScreen instanceof ResumeSaveQuitScreen;
	}

	@Override
	public boolean isSomeMenuOpen() {
		return extraScreen != null || extraPanel != null;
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
	public void closeResumeSaveQuitMenu() {
		if (isResumeSaveQuitMenuOpen()) {
			extraScreen.dispose();
			Global.log(Tags.MENUS, "Closed the resume/save/quit menu");
		}
	}

	@Override
	public void closeUnequipMenu() {
		clearExtraPanel();
	}

	@Override
	public void closeAnyMenu() {
		if (isResumeSaveQuitMenuOpen())
			closeResumeSaveQuitMenu();
		else
			clearExtraPanel();
	}

	void clearExtraPanel() {
		if (extraPanel == null)
			/* Nothing to do */
			return;

		final Array<Actor> actors = game.stage.getActors();

		/* Generic stuff */
		actors.removeValue(extraPanel, true);
		Global.log(Tags.MENUS, "Closing " + extraPanel);

		Global.logIfDebug(Tags.INPUT,
				"[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null");
		game.stage.setKeyboardFocus(null);

		extraPanel = null;
	}

	/**
	 * @param bp
	 *            A {@link ButtonsPanel} on which
	 *            {@link ButtonsPanel#putAll(boolean, boolean)} wasn't called
	 *            yet.
	 */
	protected void layoutExtraButtonsPanelAtMapTopWhat(ButtonsPanel<?> bp, boolean takeFocus, boolean left) {
		extraPanel = bp;
		Global.log(SquidTags.LAYOUT, "Adding actor: " + extraPanel);
		game.stage.addActor(extraPanel);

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

	protected void layoutTextPanel(TextPanel<?> tp, boolean takeFocus) {
		extraPanel = tp;
		Global.log(SquidTags.LAYOUT, "Adding actor: " + extraPanel);
		game.stage.addActor(extraPanel);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard focus to " + tp);
			game.stage.setKeyboardFocus(tp);
		}

		final int w = tp.getGridWidth();
		final int h = tp.getGridHeight();
		final int cw = tp.cellWidth();
		final int ch = tp.cellHeight();

		final SizeManager szm = game.getSizeManager();

		final Coord center = szm.getPixelsCenter();

		/* Math.max is just a defense */
		final int xpos = Math.max(0, center.x - ((w * cw) / 2));
		final int ypos = Math.max(0, center.y - ((h * ch) / 2));

		tp.setPosition(xpos, ypos);

		tp.put(true);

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