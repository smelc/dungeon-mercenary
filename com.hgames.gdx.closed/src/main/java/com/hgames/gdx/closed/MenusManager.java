package com.hgames.gdx.closed;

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
import com.hgames.core.Global;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.SerifFontUser;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.achievements.AchievementsRecordingHandler;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryItemDisplay;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.level.Level;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame.UIElement;
import com.hgames.gdx.closed.panel.AddRunicPanel;
import com.hgames.gdx.closed.panel.AltarPanel;
import com.hgames.gdx.closed.panel.CTPAlphaAction;
import com.hgames.gdx.closed.panel.CastPanel;
import com.hgames.gdx.closed.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.closed.panel.ConcreteHTextMenu;
import com.hgames.gdx.closed.panel.ConcreteTextPanel;
import com.hgames.gdx.closed.panel.DescriptionSolver.ExplorePanel;
import com.hgames.gdx.closed.panel.DropPanel;
import com.hgames.gdx.closed.panel.ForgePanel;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.gdx.closed.panel.InGameMenu;
import com.hgames.gdx.closed.panel.InventoryPanel;
import com.hgames.gdx.closed.panel.QuaffPanel;
import com.hgames.gdx.closed.panel.ResumeSaveQuitPanel;
import com.hgames.gdx.closed.panel.SuggestionPanel;
import com.hgames.gdx.closed.panel.ThrowPanel;
import com.hgames.gdx.closed.panel.TightTextMenu;
import com.hgames.gdx.closed.panel.UnequipPanel;
import com.hgames.gdx.closed.panel.itempanel.ArmorItemPanel;
import com.hgames.gdx.closed.panel.itempanel.BombItemPanel;
import com.hgames.gdx.closed.panel.itempanel.IRunicItemPanel;
import com.hgames.gdx.closed.panel.itempanel.ItemPanel;
import com.hgames.gdx.closed.panel.itempanel.KeyItemPanel;
import com.hgames.gdx.closed.panel.itempanel.PotionItemPanel;
import com.hgames.gdx.closed.panel.itempanel.RingItemPanel;
import com.hgames.gdx.closed.panel.itempanel.ShieldItemPanel;
import com.hgames.gdx.closed.panel.itempanel.SpellItemPanel;
import com.hgames.gdx.closed.panel.itempanel.WeaponItemPanel;
import com.hgames.gdx.closed.panel.textandchoices.DiveIntoTheDepthsQuestionPanel;
import com.hgames.gdx.closed.panel.textandchoices.OKPanel;
import com.hgames.gdx.closed.panel.textandchoices.UnequipNeedPanel;
import com.hgames.gdx.closed.panel.textandchoices.YouCannotDiveIntoTheDepthsPanel;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class MenusManager<I extends ILevelIdentifier> implements IGameMenusManager, AchievementsRecordingHandler {

	protected final GDXGame<I> game;

	public Boolean rootPanelIsTemporaryInventory;

	/** The menu being displayed now, if any. */
	HPanel panel = null;

	MenusManager(GDXGame<I> game) {
		this.game = game;
	}

	@Override
	public void openAltarMenu(IAnimate player, Altar altar) {
		if (!altar.isActive()) {
			Global.errLog(Tags.GAME, "Trying to open the altar menu on an inactive altar: " + altar
					+ ". Not doing it. This is an harmless bug.");
			return;
		}

		clearPanel(true);
		layoutInGameMenuAtMapTopWhat(new AltarPanel<I>(game, player, altar), true, true);
	}

	@Override
	public void openForgeMenu(IAnimate player, Forge forge) {
		clearPanel(true);
		layoutInGameMenuAtMapTopWhat(new ForgePanel<I>(game, player, forge), true, true);
	}

	public void openHelpTextPanel() {
		clearPanel(true);
		final ConcreteTextPanel ctp = new ConcreteTextPanel(game, true, PanelKind.HELP);
		ctp.borderSize = 0;
		final HColorCenter<Color> hcc = game.getColorCenter();
		layoutFullScreenTextPanel(ctp,
				hcc.translate(game.getGlobal().messages.getHelp().getHelp(game.getKeysInterpretation(), hcc)), true);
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
		clearPanel(true);
		switch (tp) {
		case CAST:
			layoutInGameMenuAtMapTopWhat(new CastPanel<I>(game, player), true, true);
			return;
		case DROP:
			layoutInGameMenuAtMapTopWhat(new DropPanel<I>(game, player), true, true);
			return;
		case QUAFF:
			layoutInGameMenuAtMapTopWhat(new QuaffPanel<I>(game, player), true, true);
			return;
		case THROW:
			layoutInGameMenuAtMapTopWhat(new ThrowPanel<I>(game, player), true, true);
			return;
		case INVENTORY:
			final IInventory inventory = player.getInventory();
			if (inventory == null)
				/* Nothing to do */
				return;

			rootPanelIsTemporaryInventory = Boolean.TRUE;

			final HColorCenter<Color> colorCenter = game.getColorCenter();

			final List<InventoryItemDisplay<Color>> content = InventoryItemDisplay.transform(colorCenter,
					inventory.present(game.getItemPresenter()));

			int maxTextWidth = 0;
			for (InventoryItemDisplay<?> iid : content)
				maxTextWidth = Math.max(iid.display.length(), maxTextWidth);

			final InventoryPanel<I> inventoryPanel = new InventoryPanel<I>(game, player, content);

			/*
			 * We want the inventory to be aligned in the map's top left corner (margins
			 * included) We do not check the y coordinate, as we scroll if the inventory is
			 * too high.
			 */
			layoutInGameMenuAtMapTopWhat(inventoryPanel, true, true);
			return;
		}
		throw Utils.newUnmatchedISE(tp);
	}

	public void openItemActionPanel(IAnimate player, Item item, boolean inventoryPanelRoot) {
		clearPanel(true);
		final ItemPanel<?, ?, ?> itemPanel = createItemPanel(player, item, inventoryPanelRoot);
		openMenuAtMapTopWhat(itemPanel, /* take focus */ true, /* right */ false);
	}

	@Override
	public void openFirstRunicsMenu(IAnimate player, IRunic toPut, boolean inventoryPanelRoot) {
		clearPanel(true);

		layoutInGameMenuAtMapTopWhat(new AddRunicPanel<I>(game, player, toPut, inventoryPanelRoot), true, true);
	}

	@Override
	public void openSecondRunicsMenu(IAnimate player, ItemWithRunics item, IRunic toPut, boolean inventoryPanelRoot) {
		clearPanel(true);

		layoutInGameMenuAtMapTopWhat(
				new ChooseBoostRunicDestinationPanel<I>(game, player, item, toPut, inventoryPanelRoot), true, true);
	}

	@Override
	public void openResumeSaveQuitMenu(final Direction d) {
		if (panel != null) {
			/*
			 * Happens, because we receive many time the scrolled event and also because
			 * this event can be received from the help panel
			 */
			return;
		}

		final ResumeSaveQuitPanel resumePanel = new ResumeSaveQuitPanel(game);
		layoutFullScreenTextMenu(resumePanel, true);
	}

	@Override
	public void openUnequipMenu(IAnimate ae, Item i) {
		clearPanel(true);
		layoutInGameMenuAtMapTopWhat(new UnequipPanel<I>(game, ae, i), true, true);
	}

	@Override
	public void openUnequipStatement(IAnimate ae, List<ItemWithRunics> toUnequip, /* @Nullable */ ItemWithRunics item) {
		clearPanel(true);
		final HPanel hpanel = new UnequipNeedPanel<I>(game, game.getSerifFont(SerifFontUser.TEXT_PANEL), ae, toUnequip,
				item);
		layoutTextPanel(hpanel, true, Direction.NONE);
	}

	public void openMenuAtMapTopWhat(InGameMenu<?> bp, boolean takeFocus, boolean left) {
		clearPanel(true);
		layoutInGameMenuAtMapTopWhat(bp, takeFocus, left);
	}

	/**
	 * @param layoutDir
	 *            {@link Direction#NONE} for a centered menu.
	 */
	public void openMenuAtMapTopWhat(HPanel tp, boolean takeFocus, Direction layoutDir) {
		clearPanel(true);
		layoutTextPanel(tp, takeFocus, layoutDir);
	}

	@Override
	public void openOKPanel(List<IColoredString<IColor>> text) {
		clearPanel(true);
		final HPanel ok = new OKPanel<I>(game, text);
		layoutTextPanel(ok, true, Direction.NONE);
	}

	public void openTextPanel(ConcreteTextPanel tp, boolean takeFocus) {
		clearPanel(true);
		layoutTextPanel(tp, takeFocus, Direction.NONE);
	}

	@Override
	public void openDiveIntoDepthsQuestion(IAnimate animate, Direction jumpingDir) {
		clearPanel(true);
		final HPanel yesOrNo = new DiveIntoTheDepthsQuestionPanel<I>(game, game.getSerifFont(SerifFontUser.TEXT_PANEL),
				animate, jumpingDir);
		layoutTextPanel(yesOrNo, true, Direction.NONE);
	}

	@Override
	public void openYouCannotDiveIntoDepthsNotification() {
		clearPanel(true);
		final HPanel yesOrNo = new YouCannotDiveIntoTheDepthsPanel<I>(game,
				game.getSerifFont(SerifFontUser.TEXT_PANEL));
		layoutTextPanel(yesOrNo, true, Direction.NONE);
	}

	public void showSuggestion(ColoredStringList<Color> text) {
		if (game.getExtras().isLost()) {
			Global.log(Tags.MENUS,
					"Unexpected but harmless state in " + getClass().getSimpleName() + "::showSuggestion", true);
			/* Should not happen */
			return;
		}

		clearPanel(true);

		final ConcreteTextPanel ctp = new SuggestionPanel(game);
		ctp.setCapturesInput(false);
		ctp.init(game, text, false);

		showFadingPanel(ctp, getPanelYPosition().opposite());
	}

	@Override
	public void recorded(Achievement a) {
		if (game.getExtras().isLost()) {
			return;
		}

		clearPanel(true);

		final ConcreteTextPanel ctp = new ConcreteTextPanel(game, false, PanelKind.OTHER);
		ctp.setCapturesInput(false);
		final HColorCenter<Color> hcc = game.getColorCenter();
		ctp.backgroundColor = hcc.getInventoryBackgroundColor();

		final List<IColoredString<Color>> icss = new ArrayList<>(1);
		final IColoredString<Color> ics = game.getGlobal().messages.youAchieved(hcc, a);
		/* We should not leave 'null', it doesn't fade */
		ics.replaceColor(null, hcc.getWhite());
		icss.add(ics);

		ctp.init(game, icss, false);

		showFadingPanel(ctp, getPanelYPosition().opposite());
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

	@Override
	public boolean isSomeCapturingMenuOpen() {
		return isSomeMenuOpen() && panel.isInputCapturing();
	}

	/**
	 * @return Whether a menu could be acting now.
	 */
	public boolean isActing() {
		return panel != null && panel.isActing();
	}

	/**
	 * @return The coord shown by the actual explore panel, if any.
	 */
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
		clearPanel(false);
	}

	@Override
	public void closeAltarMenu() {
		clearPanel(false);
	}

	public void closeHelpTextPanel() {
		clearPanel(false);
	}

	@Override
	public void closeForgeMenu() {
		clearPanel(false);
	}

	@Override
	public void closeFirstRunicsMenu() {
		clearPanel(false);
	}

	@Override
	public void closeSecondRunicsMenu() {
		clearPanel(false);
	}

	public void closeResumeSaveQuitMenu() {
		clearPanel(false);
	}

	@Override
	public void closeUnequipMenu() {
		clearPanel(false);
	}

	@Override
	public boolean closeAnyMenu() {
		return clearPanel(false);
	}

	boolean clearPanel(boolean force) {
		if (panel == null)
			/* Nothing to do */
			return false;
		if (!force && !panel.isInputCapturing()) {
			/*
			 * The only way for these panels to disappears is that they dispose themselves,
			 * or are replaced. Hence:
			 */
			return false;
		}

		Global.infoLog(Tags.MENUS, "Closing " + panel);
		clearHPanel(panel);

		Global.logIfDebug(Tags.INPUT, "[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null",
				false);
		game.stage.setKeyboardFocus(null);
		game.stage.setScrollFocus(null);

		panel = null;

		return true;
	}

	private void clearHPanel(HPanel hpanel) {
		final Actor a = hpanel.getActor();
		final Array<Actor> actors = game.stage.getActors();
		actors.removeValue(a, true);
		hpanel.dispose();
	}

	protected void showFadingPanel(final ConcreteTextPanel ctp, Direction layout) {
		final AlphaAction aaction = new CTPAlphaAction(game.getColorCenter(), ctp);
		/* Code copied from Actions */
		aaction.setAlpha(0);
		aaction.setDuration(3);

		final Action fadeout = Actions.delay(3, Actions.sequence(aaction, Actions.run(new Runnable() {
			@Override
			public void run() {
				if (MenusManager.this.panel == ctp)
					/* It's still me */
					MenusManager.this.clearPanel(true);
				else
					/*
					 * I've been replaced in MenusManager, but I should be disposed nevertheless
					 */
					MenusManager.this.clearHPanel(ctp);
			}
		})));
		/* Code reading this Action is in ConcreteTextPanel */
		ctp.getScrollPane().addAction(fadeout);

		layoutTextPanel(ctp, false, layout);
	}

	protected void layoutFullScreenTextMenu(ConcreteHTextMenu menu, boolean takeFocus) {
		panel = menu;

		final ScrollPane scrollPane = menu.getScrollPane();
		Global.infoLog(Tags.LAYOUT, "Adding actor: " + panel);
		game.stage.addActor(scrollPane);

		final SizeManager szm = game.getSizeManager();
		menu.setMainFont(
				Math.min(HPanelBuilder.getLargestCellSize(game.isBackendAsciiOrPixels()), szm.cellPixelsWidth * 2));
		final VerticalGroup group = menu.getGroup();
		group.align(Align.center);
		// group.setSize(szm.screenPixelsWidth, szm.screenPixelsHeight);
		scrollPane.layout();
		menu.prepare();

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard/scroll focus to " + scrollPane, false);
			game.stage.setKeyboardFocus(scrollPane);
			game.stage.setScrollFocus(scrollPane);
		}

		scrollPane.setPosition(0, 0);

		game.requestRendering();
	}

	protected void layoutFullScreenTextPanel(ConcreteTextPanel menu, Collection<? extends IColoredString<Color>> text,
			boolean takeFocus) {
		panel = menu;
		final ScrollPane scrollPane = menu.getScrollPane();
		Global.infoLog(Tags.LAYOUT, "Adding actor: " + panel);
		game.stage.addActor(scrollPane);

		menu.init(game, text, true);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard/scroll focus to " + scrollPane, false);
			game.stage.setKeyboardFocus(scrollPane);
			game.stage.setScrollFocus(scrollPane);
		}

		scrollPane.setPosition(0, 0);

		game.requestRendering();
	}

	protected void layoutInGameMenuAtMapTopWhat(InGameMenu<?> bp, boolean takeFocus, boolean left) {
		panel = bp;
		final ScrollPane scrollPane = bp.getScrollPane();
		Global.infoLog(Tags.LAYOUT, "Adding actor: " + panel);
		game.stage.addActor(scrollPane);

		final SizeManager szm = game.getSizeManager();
		final float maxWidth = szm.cellPixelsWidth * (szm.mapMaximumVisibleHorizontalCells - 2);
		final float maxHeight = szm.cellPixelsHeight * (szm.mapMaximumVisibleVerticalCells - 2);

		bp.layout(maxWidth, maxHeight, false);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard/scroll focus to " + scrollPane, false);
			game.stage.setKeyboardFocus(scrollPane);
			game.stage.setScrollFocus(scrollPane);
		}

		layoutAtMapTopWhat(bp, left);

		game.requestRendering();
	}

	/**
	 * @param layout
	 *            Direction {@link Direction#NONE} to center.
	 */
	protected void layoutTextPanel(HPanel tp, boolean takeFocus, Direction layout) {
		final Actor a = tp.getActor();
		assert a == tp.getScrollPane();
		panel = tp;

		final float borderSize = tp.getBorderSize();
		final float xpos = getTextPanelX(layout, a.getWidth(), borderSize);
		assert 0 <= xpos;
		final float ypos = getTextPanelY(layout, a.getHeight(), borderSize);
		assert 0 <= ypos;

		if (Global.DEBUG)
			Global.infoLog(Tags.LAYOUT, "Adding actor for: " + tp + " at " + layout + " (" + xpos + "," + ypos + ")");
		game.stage.addActor(a);

		if (takeFocus) {
			Global.logIfDebug(Tags.INPUT,
					"[" + getClass().getSimpleName() + "] Giving stage keyboard/scroll focus to " + tp, false);
			game.stage.setKeyboardFocus(a);
			game.stage.setScrollFocus(tp.getScrollPane());
		}

		a.setPosition(xpos, ypos);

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
			 * We want the inventory to be aligned in the map's top left corner (margins
			 * included) We do not check the y coordinate, as we scroll if the inventory is
			 * too high.
			 */
			float ydiff = maxPixelHeight - pixelHeight;
			if (ydiff < 0)
				ydiff = 0;
			final float yup = ydiff;
			xpos = mapBottomLeft.x + szm.cellPixelsWidth;
			ypos = mapBottomLeft.y + yup;
		} else {
			final int x = mapBottomLeft.x + ((szm.mapMaximumVisibleHorizontalCells - 1) * szm.cellPixelsWidth);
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

	private float getTextPanelX(Direction panelLayoutDir, float panelWidth, float borderSize) {
		final SizeManager szm = game.getSizeManager();
		final float size = game.getSize(UIElement.MAP, true);
		final float mbl = game.getPosition(UIElement.MAP, true);
		final float center = mbl + (size / 2);

		switch (panelLayoutDir) {
		case DOWN:
		case NONE:
		case UP:
			return Math.max(0, center - (panelWidth / 2));
		case DOWN_LEFT:
		case LEFT:
		case UP_LEFT:
			return mbl + borderSize + szm.cellPixelsWidth;
		case DOWN_RIGHT:
		case RIGHT:
		case UP_RIGHT:
			return Math.max(0, (mbl + (szm.mapMaximumVisibleHorizontalCells * szm.cellPixelsWidth))
					- (borderSize + szm.cellPixelsWidth + panelWidth));
		}
		throw Utils.newUnmatchedISE(panelLayoutDir);
	}

	private float getTextPanelY(Direction panelLayoutDir, float panelHeight, float borderSize) {
		final SizeManager szm = game.getSizeManager();
		final float size = game.getSize(UIElement.MAP, false);
		final float mbl = game.getPosition(UIElement.MAP, false);
		final float center = mbl + (size / 2);

		switch (panelLayoutDir) {
		case LEFT:
		case NONE:
		case RIGHT:
			return Math.max(0, center - (panelHeight / 2));
		case DOWN_LEFT:
		case DOWN_RIGHT:
		case DOWN:
			return mbl + borderSize + szm.cellPixelsHeight;
		case UP_LEFT:
		case UP:
		case UP_RIGHT:
			return (mbl + (szm.mapMaximumVisibleVerticalCells * szm.cellPixelsHeight))
					- (borderSize + szm.cellPixelsHeight + panelHeight);
		}
		throw Utils.newUnmatchedISE(panelLayoutDir);
	}

	private ItemPanel<I, ? extends Item, ?> createItemPanel(IAnimate player, Item item,
			boolean openInventoryPanelOnCancel) {
		switch (item.getItemKind()) {
		case ARMOR:
			return new ArmorItemPanel<I>(game, player, (Armor) item, openInventoryPanelOnCancel);
		case BOMB:
			return new BombItemPanel<I>(game, player, (Bomb) item, openInventoryPanelOnCancel);
		case MISC:
			final MiscItem mi = (MiscItem) item;
			switch (mi.getMiscItemKind()) {
			case KEY:
				final Key<?> key = (Key<?>) mi;
				@SuppressWarnings("unchecked")
				final Key<I> ikey = (Key<I>) key;
				return new KeyItemPanel<I>(game, player, ikey, openInventoryPanelOnCancel);
			}
			throw Exceptions.newUnmatchedISE(mi.getMiscItemKind());
		case POTION:
			return new PotionItemPanel<I>(game, player, (Potion) item, openInventoryPanelOnCancel);
		case RING:
			return new RingItemPanel<I>(game, player, (Ring) item, openInventoryPanelOnCancel);
		case RUNIC:
			return new IRunicItemPanel<I>(game, player, (IRunic) item, openInventoryPanelOnCancel);
		case SHIELD:
			return new ShieldItemPanel<I>(game, player, (Shield) item, openInventoryPanelOnCancel);
		case SPELL:
			return new SpellItemPanel<I>(game, player, (Spell) item, openInventoryPanelOnCancel);
		case WEAPON:
			return new WeaponItemPanel<I>(game, player, (Weapon) item, openInventoryPanelOnCancel);
		}
		throw Exceptions.newUnmatchedISE(item.getItemKind());
	}

	private Direction getPanelYPosition() {
		final Direction d = getPlayersYPosition();
		return d == Direction.NONE ? Direction.UP : d.opposite();
	}

	/** @return One of UP, DOWN, or NONE */
	private Direction getPlayersYPosition() {
		int up = 0;
		int center = 0;
		int down = 0;

		final List<IAnimate> players = game.getPlayerService().getPlayers(false);
		final int nbp = players.size();
		for (int i = 0; i < nbp; i++) {
			final IAnimate player = players.get(i);
			final Level<?, ?> level = player.getLevel();
			if (level == null)
				continue;
			final int y = player.getY();
			final int height = level.getHeight();
			/* Because small y <==> high on the screen */
			if (y < height / 3)
				up++;
			else if ((height / 3) * 2 < y)
				down++;
			else
				center++;
		}

		int max = Math.max(up, Math.max(center, down));
		return max == up ? Direction.UP : (max == down ? Direction.DOWN : Direction.NONE);
	}

}