package com.hgames.gdx.dm;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.IGameMenusManager;
import com.hgames.core.dm.SerifFontUser;
import com.hgames.core.dm.SizeManager;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.achievements.Achievement;
import com.hgames.core.dm.achievements.AchievementsRecordingHandler;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.wall.Altar;
import com.hgames.core.dm.gridelement.wall.Forge;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.InventoryItemDisplay;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.armor.Armor;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.core.dm.ui.ToggableMenu;
import com.hgames.gdx.dm.panel.AddRunicPanel;
import com.hgames.gdx.dm.panel.AltarPanel;
import com.hgames.gdx.dm.panel.CTPAlphaAction;
import com.hgames.gdx.dm.panel.CastPanel;
import com.hgames.gdx.dm.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.dm.panel.ConcreteHTextMenu;
import com.hgames.gdx.dm.panel.ConcreteTextPanel;
import com.hgames.gdx.dm.panel.DescriptionSolver.ExplorePanel;
import com.hgames.gdx.dm.panel.DropPanel;
import com.hgames.gdx.dm.panel.ForgePanel;
import com.hgames.gdx.dm.panel.HPanel;
import com.hgames.gdx.dm.panel.HPanel.PanelKind;
import com.hgames.gdx.dm.panel.InGameMenu;
import com.hgames.gdx.dm.panel.InventoryPanel;
import com.hgames.gdx.dm.panel.QuaffPanel;
import com.hgames.gdx.dm.panel.ResumeSaveQuitPanel;
import com.hgames.gdx.dm.panel.SuggestionPanel;
import com.hgames.gdx.dm.panel.ThrowPanel;
import com.hgames.gdx.dm.panel.TightTextMenu;
import com.hgames.gdx.dm.panel.UnequipPanel;
import com.hgames.gdx.dm.panel.itempanel.ArmorItemPanel;
import com.hgames.gdx.dm.panel.itempanel.BombItemPanel;
import com.hgames.gdx.dm.panel.itempanel.IRunicItemPanel;
import com.hgames.gdx.dm.panel.itempanel.ItemPanel;
import com.hgames.gdx.dm.panel.itempanel.PotionItemPanel;
import com.hgames.gdx.dm.panel.itempanel.RingItemPanel;
import com.hgames.gdx.dm.panel.itempanel.ShieldItemPanel;
import com.hgames.gdx.dm.panel.itempanel.SpellItemPanel;
import com.hgames.gdx.dm.panel.itempanel.WeaponItemPanel;
import com.hgames.gdx.dm.panel.textandchoices.DiveIntoTheDepthsQuestionPanel;
import com.hgames.gdx.dm.panel.textandchoices.YouCannotDiveIntoTheDepthsPanel;

import squidpony.ColoredStringList;
import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class MenusManager implements IGameMenusManager, AchievementsRecordingHandler {

	protected final GDXGame game;

	public Boolean rootPanelIsTemporaryInventory;

	/** The menu being displayed now, if any. */
	HPanel panel = null;

	MenusManager(GDXGame game) {
		this.game = game;
	}

	@Override
	public void openAltarMenu(IAnimate player, Altar altar) {
		if (!altar.isActive()) {
			Global.errLog(Tags.GAME, "Trying to open the altar menu on an inactive altar: " + altar
					+ ". Not doing it. This is an harmless bug.");
			return;
		}

		if (panel != null)
			/* Weird */
			return;

		layoutInGameMenuAtMapTopWhat(new AltarPanel(game, player, altar), true, true);
	}

	@Override
	public void openForgeMenu(IAnimate player, Forge forge) {
		if (panel != null)
			/* Weird */
			return;

		layoutInGameMenuAtMapTopWhat(new ForgePanel(game, player, forge), true, true);
	}

	public void openHelpTextPanel() {
		closeAnyMenu();
		final ConcreteTextPanel ctp = new ConcreteTextPanel(game, true, PanelKind.HELP);
		ctp.borderSize = 0;
		final HColorCenter<Color> hcc = game.getColorCenter();
		layoutFullScreenTextPanel(ctp,
				hcc.translate(game.getGlobal().messages.getHelp().getHelp(game.getKeysInterpretation(), hcc)),
				true);
		final Actor actor = ctp.getActor();
		actor.addListener(new InputListener() {

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				// Condition on '?' needed to avoid closing the panel when
				// opening it..
				// FIXME CH, condition on 'h' is hack to avoid the panel
				// to close when opened with the English shortcut
				if (UIUtil.YMoveKind.of(event.getKeyCode(), true) == null) {
					final char c = event.getCharacter();
					if (!game.getKeysInterpretation().isHelp(c)) {
						if (c != 'h') {
							close();
							return true;
						}
					}
				}
				return false;
			}

			@Override
			public boolean keyTyped(InputEvent event, char character) {
				// FIXME CH, condition on 'h' is hack to avoid the panel
				// to close when opened with the English shortcut
				if (game.getKeysInterpretation().isHelp(character) && character != 'j' && character != 'k'
						&& character != 'h') {
					close();
					return true;
				} else
					return false;
			}

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				close();
			}

			protected void close() {
				MenusManager.this.closeHelpTextPanel();
			}

		});
	}

	@Override
	public void openToggableMenu(ToggableMenu tp, IAnimate player) {
		switch (tp) {
		case CAST:
			if (panel == null)
				layoutInGameMenuAtMapTopWhat(new CastPanel(game, player), true, true);
			/* else weird */
			return;
		case DROP:
			if (panel == null)
				layoutInGameMenuAtMapTopWhat(new DropPanel(game, player), true, true);
			/* else weird */
			return;
		case QUAFF:
			if (panel == null)
				layoutInGameMenuAtMapTopWhat(new QuaffPanel(game, player), true, true);
			/* else weird */
			return;
		case THROW:
			if (panel == null)
				layoutInGameMenuAtMapTopWhat(new ThrowPanel(game, player), true, true);
			/* else weird */
			return;
		case INVENTORY:
			final Inventory inventory = player.getInventory();
			if (inventory == null)
				/* Nothing to do */
				return;

			clearExtraPanel();

			rootPanelIsTemporaryInventory = true;

			final HColorCenter<Color> colorCenter = game.getColorCenter();

			final List<InventoryItemDisplay<Color>> content = InventoryItemDisplay.transform(colorCenter,
					inventory.present(game.getItemPresenter()));

			int maxTextWidth = 0;
			for (InventoryItemDisplay<?> iid : content)
				maxTextWidth = Math.max(iid.display.length(), maxTextWidth);

			final SizeManager szm = game.getSizeManager();
			/* -1 to always be able to put a margin */
			final int maxWidth = Math.min(szm.mapMaximumVisibleHorizontalCells - 1, maxTextWidth);
			final int maxHeight = Math.min(content.size(), szm.mapMaximumVisibleVerticalCells - 2);

			final InventoryPanel inventoryPanel = new InventoryPanel(game, player, maxWidth, maxHeight,
					content);

			/*
			 * We want the inventory to be aligned in the map's top left corner
			 * (margins included) We do not check the y coordinate, as we scroll
			 * if the inventory is too high.
			 */
			layoutInGameMenuAtMapTopWhat(inventoryPanel, true, true);
			return;
		}
		throw Utils.newUnmatchedISE(tp);
	}

	public void openItemActionPanel(IAnimate player, Item item, boolean inventoryPanelRoot) {
		closeAnyMenu();

		final ItemPanel<?, ?> panel = createItemPanel(player, item, inventoryPanelRoot);
		openMenuAtMapTopWhat(panel, /* take focus */ true, /* right */ false);
	}

	@Override
	public void openFirstRunicsMenu(IAnimate player, IRunic toPut, boolean inventoryPanelRoot) {
		closeAnyMenu();

		layoutInGameMenuAtMapTopWhat(new AddRunicPanel(game, player, toPut, inventoryPanelRoot), true, true);
	}

	@Override
	public void openSecondRunicsMenu(IAnimate player, ItemWithRunics item, IRunic toPut,
			boolean inventoryPanelRoot) {
		closeAnyMenu();

		layoutInGameMenuAtMapTopWhat(
				new ChooseBoostRunicDestinationPanel(game, player, item, toPut, inventoryPanelRoot), true,
				true);
	}

	@Override
	public void openResumeSaveQuitMenu(final Direction d) {
		if (panel != null) {
			/*
			 * Happens, because we receive many time the scrolled event and also
			 * because this event can be received from the help panel
			 */
			return;
		}

		final ResumeSaveQuitPanel panel = new ResumeSaveQuitPanel(game);
		layoutFullScreenTextMenu(panel, true);
	}

	@Override
	public void openUnequipMenu(IAnimate ae, Item i) {
		if (panel != null)
			/* Weird */
			return;

		layoutInGameMenuAtMapTopWhat(new UnequipPanel(game, ae, i), true, true);
	}

	public void openMenuAtMapTopWhat(InGameMenu bp, boolean takeFocus, boolean left) {
		if (panel != null) {
			Global.errLog(SquidTags.LAYOUT,
					"Unexpected state: adding a menu while there is only already. Recovering by removing the menu already there.");
			closeAnyMenu();
		}

		layoutInGameMenuAtMapTopWhat(bp, takeFocus, left);
	}

	/**
	 * @param centerOrLeftOrRight
	 *            {@code null} for center, {@code true} for {@code left},
	 *            {@code false} for {@code right}.
	 */
	public void openMenuAtMapTopWhat(HPanel tp, boolean takeFocus, Boolean centerOrLeftOrRight) {
		closeAnyMenu();

		layoutTextPanel(tp, takeFocus, centerOrLeftOrRight);
	}

	public void openTextPanel(ConcreteTextPanel tp, boolean takeFocus) {
		if (panel != null) {
			Global.errLog(SquidTags.LAYOUT,
					"Unexpected state: adding a textpanel while there is only already. Recovering by removing the menu already there.");
			closeAnyMenu();
		}

		layoutTextPanel(tp, takeFocus, null);
	}

	@Override
	public void openDiveIntoDepthsQuestion(IAnimate animate, Direction jumpingDir) {
		if (panel != null) {
			Global.errLog(SquidTags.LAYOUT,
					"Unexpected state: adding a textpanel while there is only already. Recovering by removing the menu already there.");
			closeAnyMenu();
		}

		final HPanel yesOrNo = new DiveIntoTheDepthsQuestionPanel(game,
				game.getSerifFont(SerifFontUser.TEXT_PANEL), animate, jumpingDir);
		layoutTextPanel(yesOrNo, true, null);
	}

	@Override
	public void openYouCannotDiveIntoDepthsNotification() {
		if (panel != null) {
			Global.errLog(SquidTags.LAYOUT,
					"Unexpected state: adding a textpanel while there is only already. Recovering by removing the menu already there.");
			closeAnyMenu();
		}

		final HPanel yesOrNo = new YouCannotDiveIntoTheDepthsPanel(game,
				game.getSerifFont(SerifFontUser.TEXT_PANEL));
		layoutTextPanel(yesOrNo, true, null);
	}

	public void showSuggestion(ColoredStringList<Color> text) {
		if (game.extras.isLost()) {
			Global.log(Tags.MENUS,
					"Unexpected but harmless state in " + getClass().getSimpleName() + "::showSuggestion",
					true);
			/* Should not happen */
			return;
		}

		if (panel != null)
			closeAnyMenu();

		final ConcreteTextPanel ctp = new SuggestionPanel(game);
		ctp.init(game, text, false);

		showFadingPanel(ctp);
	}

	@Override
	public void recorded(Achievement a) {
		if (game.extras.isLost()) {
			return;
		}

		if (panel != null)
			closeAnyMenu();

		final ConcreteTextPanel ctp = new ConcreteTextPanel(game, false, PanelKind.OTHER);
		final HColorCenter<Color> hcc = game.getColorCenter();
		ctp.backgroundColor = hcc.getInventoryBackgroundColor();

		final List<IColoredString<Color>> icss = new ArrayList<>(1);
		final IColoredString<Color> ics = game.getGlobal().messages.youAchieved(hcc, a);
		/* We should not leave 'null', it doesn't fade */
		ics.replaceColor(null, hcc.getWhite());
		icss.add(ics);

		ctp.init(game, icss, false);

		showFadingPanel(ctp);
	}

	public void act() {
		if (panel == null)
			return;
		if (panel instanceof ConcreteTextPanel) {
			((ConcreteTextPanel) panel).act(game.getColorCenter());
		}
	}

	public void toggleMenu(ToggableMenu tp) {
		if (isToggableMenuOpen(tp))
			closeToggableMenu(tp);
		else
			openToggableMenu(tp, game.getPlayerService().getPlayerWhoseTurnItIs());
	}

	@Override
	public boolean isToggableMenuOpen(ToggableMenu tp) {
		if (panel == null)
			return false;
		switch (tp) {
		case CAST:
			return panel.getPanelKind() == PanelKind.CAST;
		case DROP:
			return panel.getPanelKind() == PanelKind.DROP;
		case INVENTORY:
			return panel.getPanelKind() == PanelKind.INVENTORY;
		case QUAFF:
			return panel.getPanelKind() == PanelKind.QUAFF;
		case THROW:
			return panel.getPanelKind() == PanelKind.THROW;
		}
		throw Utils.newUnmatchedISE(tp);
	}

	public boolean isHelpMenuOpen() {
		return panel != null && panel.getPanelKind() == PanelKind.HELP;
	}

	@Override
	public boolean isSomeMenuOpen() {
		return panel != null;
	}

	/**
	 * @return Whether a menu could be acting now.
	 */
	public boolean isActing() {
		return panel != null && panel.isActing();
	}

	public /* @Nullable */ Coord getExploredCoordinate() {
		if (panel == null)
			return null;
		if (!(panel instanceof ExplorePanel))
			return null;
		final ExplorePanel ep = (ExplorePanel) panel;
		return ep.getWhere();
	}

	@Override
	public void closeToggableMenu(ToggableMenu tp) {
		clearExtraPanel();
	}

	@Override
	public void closeAltarMenu() {
		clearExtraPanel();
	}

	public void closeHelpTextPanel() {
		clearExtraPanel();
	}

	@Override
	public void closeForgeMenu() {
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

	public void closeResumeSaveQuitMenu() {
		clearExtraPanel();
	}

	@Override
	public void closeUnequipMenu() {
		clearExtraPanel();
	}

	@Override
	public boolean closeAnyMenu() {
		return clearExtraPanel();
	}

	boolean clearExtraPanel() {
		if (panel == null)
			/* Nothing to do */
			return false;

		final Array<Actor> actors = game.stage.getActors();

		/* Generic stuff */
		actors.removeValue(panel.getActor(), true);
		Global.infoLog(Tags.MENUS, "Closing " + panel);

		Global.logIfDebug(Tags.INPUT,
				"[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null", false);
		game.stage.setKeyboardFocus(null);
		game.stage.setScrollFocus(null);

		panel.dispose();

		panel = null;

		return true;
	}

	protected void showFadingPanel(final ConcreteTextPanel ctp) {
		final AlphaAction aaction = new CTPAlphaAction(game.getColorCenter(), ctp);
		/* Code copied from Actions */
		aaction.setAlpha(0);
		aaction.setDuration(3);

		final Action fadeout = Actions.delay(3, Actions.sequence(aaction, Actions.run(new Runnable() {
			@Override
			public void run() {
				if (MenusManager.this.panel == ctp)
					/* It's still me, remove me */
					MenusManager.this.clearExtraPanel();
			}
		})));
		/* Code reading this Action is in ConcreteTextPanel */
		ctp.getScrollPane().addAction(fadeout);

		/*
		 * 'null': Until I have all 9 directions implemented. Otherwise it looks
		 * weird.
		 */
		layoutTextPanel(ctp, false, null);
	}

	protected void layoutFullScreenTextMenu(ConcreteHTextMenu menu, boolean takeFocus) {
		panel = menu;

		final ScrollPane scrollPane = menu.getScrollPane();
		Global.infoLog(SquidTags.LAYOUT, "Adding actor: " + panel);
		game.stage.addActor(scrollPane);

		final SizeManager szm = game.getSizeManager();
		menu.setMainFont(Math.min(HPanelBuilder.LARGEST_FONT_SZ, szm.cellPixelsWidth * 2));
		final VerticalGroup group = menu.getGroup();
		group.align(Align.center);
		// group.setSize(szm.screenPixelsWidth, szm.screenPixelsHeight);
		scrollPane.layout();
		menu.prepare();

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT, "[" + getClass().getSimpleName()
					+ "] Giving stage keyboard/scroll focus to " + scrollPane, false);
			game.stage.setKeyboardFocus(scrollPane);
			game.stage.setScrollFocus(scrollPane);
		}

		scrollPane.setPosition(0, 0);

		game.requestRendering();
	}

	protected void layoutFullScreenTextPanel(ConcreteTextPanel menu,
			Collection<? extends IColoredString<Color>> text, boolean takeFocus) {
		panel = menu;
		final ScrollPane scrollPane = menu.getScrollPane();
		Global.infoLog(SquidTags.LAYOUT, "Adding actor: " + panel);
		game.stage.addActor(scrollPane);

		menu.init(game, text, true);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT, "[" + getClass().getSimpleName()
					+ "] Giving stage keyboard/scroll focus to " + scrollPane, false);
			game.stage.setKeyboardFocus(scrollPane);
			game.stage.setScrollFocus(scrollPane);
		}

		scrollPane.setPosition(0, 0);

		game.requestRendering();
	}

	protected void layoutInGameMenuAtMapTopWhat(InGameMenu bp, boolean takeFocus, boolean left) {
		panel = bp;
		final ScrollPane scrollPane = bp.getScrollPane();
		Global.infoLog(SquidTags.LAYOUT, "Adding actor: " + panel);
		game.stage.addActor(scrollPane);

		final SizeManager szm = game.getSizeManager();
		final float maxWidth = szm.cellPixelsWidth * (szm.mapMaximumVisibleHorizontalCells - 2);
		final float maxHeight = szm.cellPixelsHeight * (szm.mapMaximumVisibleVerticalCells - 2);

		bp.layout(maxWidth, maxHeight, false);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT, "[" + getClass().getSimpleName()
					+ "] Giving stage keyboard/scroll focus to " + scrollPane, false);
			game.stage.setKeyboardFocus(scrollPane);
			game.stage.setScrollFocus(scrollPane);
		}

		layoutAtMapTopWhat(bp, left);

		game.requestRendering();
	}

	/**
	 * @param centerOrLeftOrRight
	 *            {@code null} for center, {@code true} for {@code left},
	 *            {@code false} for {@code right}.
	 */
	protected void layoutTextPanel(HPanel tp, boolean takeFocus, Boolean centerOrLeftOrRight) {
		final ScrollPane sp = tp.getScrollPane();
		panel = tp;
		Global.logIfDebug(SquidTags.LAYOUT,
				"Adding actor for: " + tp + " at the "
						+ (centerOrLeftOrRight == null ? "center" : (centerOrLeftOrRight ? "left" : "right")),
				false);
		game.stage.addActor(sp);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard/scroll focus to " + tp,
					false);
			game.stage.setKeyboardFocus(sp);
			game.stage.setScrollFocus(sp);
		}

		final SizeManager szm = game.getSizeManager();
		final Coord mbl = szm.getMapPixelsBottomLeftIfTakingWholeSpace();

		final Coord center = szm.getPixelsCenter();

		final float xpos;
		{
			final float xpos_;
			final float borderSize = tp.getBorderSize();
			if (centerOrLeftOrRight == null)
				xpos_ = Math.max(0, center.x - (sp.getWidth() / 2));
			else if (centerOrLeftOrRight) {
				/* Left */
				xpos_ = mbl.x + (borderSize == 0 ? szm.cellPixelsWidth : borderSize);
			} else {
				/* Right */
				xpos_ = (mbl.x + (szm.mapMaximumVisibleHorizontalCells * szm.cellPixelsWidth))
						- ((borderSize == 0 ? szm.cellPixelsWidth : borderSize) + sp.getWidth());
			}
			/* Math.max is just a defense */
			xpos = Math.max(0, xpos_);
		}
		final float ypos = Math.max(0, center.y - (sp.getHeight() / 2));

		sp.setPosition(xpos, ypos);
		tp.getActor().setPosition(xpos, ypos);

		game.requestRendering();
	}

	protected void layoutAtMapTopWhat(TightTextMenu<?> a, boolean left) {
		final float xpos;
		final float ypos;

		final SizeManager szm = game.getSizeManager();
		final Coord mapBottomLeft = szm.getMapPixelsBottomLeftIfTakingWholeSpace();
		if (mapBottomLeft == null)
			return;

		final ScrollPane scrollPane = a.getScrollPane();
		final float pixelWidth = scrollPane.getWidth();
		final float pixelHeight = scrollPane.getHeight();

		Global.logIfDebug(Tags.MENUS, "Panel size: " + pixelWidth + "x" + pixelHeight, false);

		final int vvcm = szm.mapMaximumVisibleVerticalCells;
		if (left) {
			final int maxPixelHeight = (vvcm - 1) * szm.cellPixelsHeight;

			/*
			 * We want the inventory to be aligned in the map's top left corner
			 * (margins included) We do not check the y coordinate, as we scroll
			 * if the inventory is too high.
			 */
			float ydiff = maxPixelHeight - pixelHeight;
			if (ydiff < 0)
				ydiff = 0;
			final float yup = ydiff;
			xpos = mapBottomLeft.x + szm.cellPixelsWidth;
			ypos = mapBottomLeft.y + yup;
		} else {
			final int x = mapBottomLeft.x
					+ ((szm.mapMaximumVisibleHorizontalCells - 1) * szm.cellPixelsWidth);
			final int y = mapBottomLeft.y + ((vvcm - 1) * szm.cellPixelsHeight);
			xpos = x - pixelWidth;
			/* the same */
			ypos = y - pixelHeight;
		}

		/* (x,y) is the top right, let's shift it to the left */

		/* The position set does not account for margins */
		a.getScrollPane().setPosition(xpos, ypos);
		a.getTextActor().setPosition(xpos, ypos);
	}

	private ItemPanel<? extends Item, ?> createItemPanel(IAnimate player, Item item,
			boolean openInventoryPanelOnCancel) {
		switch (item.getItemKind()) {
		case ARMOR:
			return new ArmorItemPanel(game, player, (Armor) item, openInventoryPanelOnCancel);
		case BOMB:
			return new BombItemPanel(game, player, (Bomb) item, openInventoryPanelOnCancel);
		case POTION:
			return new PotionItemPanel(game, player, (Potion) item, openInventoryPanelOnCancel);
		case RING:
			return new RingItemPanel(game, player, (Ring) item, openInventoryPanelOnCancel);
		case RUNIC:
			return new IRunicItemPanel(game, player, (IRunic) item, openInventoryPanelOnCancel);
		case SHIELD:
			return new ShieldItemPanel(game, player, (Shield) item, openInventoryPanelOnCancel);
		case SPELL:
			return new SpellItemPanel(game, player, (Spell) item, openInventoryPanelOnCancel);
		case WEAPON:
			return new WeaponItemPanel(game, player, (Weapon) item, openInventoryPanelOnCancel);
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

}