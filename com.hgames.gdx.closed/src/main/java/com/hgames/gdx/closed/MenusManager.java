package com.hgames.gdx.closed;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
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
import com.hgames.core.messages.IHelp;
import com.hgames.core.title.HTitle;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.closed.GDXGame.UIElement;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.panel.AddRunicPanel;
import com.hgames.gdx.closed.panel.AltarPanel;
import com.hgames.gdx.closed.panel.CastPanel;
import com.hgames.gdx.closed.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.closed.panel.ConcreteTextPanel;
import com.hgames.gdx.closed.panel.DescriptionPanel;
import com.hgames.gdx.closed.panel.DescriptionSolver.ExplorePanel;
import com.hgames.gdx.closed.panel.DropPanel;
import com.hgames.gdx.closed.panel.ForgePanel;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.gdx.closed.panel.InGameMenu;
import com.hgames.gdx.closed.panel.InventoryPanel;
import com.hgames.gdx.closed.panel.QuaffPanel;
import com.hgames.gdx.closed.panel.ResumeSaveQuitPanel;
import com.hgames.gdx.closed.panel.ThrowPanel;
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
import com.hgames.gdx.closed.widget.ScrollMeLabel;
import com.hgames.gdx.closed.widget.TextMenu;
import com.hgames.gdx.closed.widget.TextPanel;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class MenusManager<I extends ILevelIdentifier> implements IGameMenusManager, AchievementsRecordingHandler {

	protected final GDXGame<I> game;

	public Boolean rootPanelIsTemporaryInventory;

	/** The menu being displayed now, if any. */
	PanelWrapper<?> panel = null;

	private /* @Nullable */ Actor hint;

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
		layoutPanelAtMapWhat0(AltarPanel.create(game, player, altar), true, null, true);
	}

	@Override
	public void openForgeMenu(IAnimate player, Forge forge) {
		clearPanel(true);
		layoutPanelAtMapWhat0(ForgePanel.create(game, player, forge), true, null, true);
	}

	public void openHelpTextPanel() {
		final IHelp help = game.getMessages().getHelp();
		if (help == null) {
			Global.infoLog(Tags.MESSAGES, "Help isn't implemented 1/2");
			/* Help isn't implemented */
			return;
		}
		final HColorCenter<Color> hcc = game.getColorCenter();
		final List<IColoredString<IColor>> helpMessage = help.getHelp(game.getKeysInterpretation(), hcc);
		if (helpMessage == null) {
			Global.infoLog(Tags.MESSAGES, "Help isn't implemented 2/2");
			return;
		}
		clearPanel(true);
		final TextPanel tp = new TextPanel(game.getSerifFont(SerifFontUser.TEXT_PANEL), hcc.translate(helpMessage),
				PanelKind.HELP, true);
		// (MENU-LOSS)
		// ctp.borderSize = 0;
		// layoutFullScreenTextPanel(tp, hcc.translate(helpMessage), true);
		// (MENU-LOSS)
		// final Actor actor = ctp.getActor();
		// actor.addListener(new InputListener() {
		//
		// @Override
		// public boolean keyUp(InputEvent event, int keycode) {
		// // Condition on '?' needed to avoid closing the panel when
		// // opening it..
		// // FIXME CH, condition on 'h' is hack to avoid the panel
		// // to close when opened with the English shortcut
		// if (UIUtil.YMoveKind.of(event.getKeyCode(), true) == null) {
		// final char c = event.getCharacter();
		// if (!game.getKeysInterpretation().isHelp(c)) {
		// if (c != 'h') {
		// close();
		// return true;
		// }
		// }
		// }
		// return false;
		// }
		//
		// @Override
		// public boolean keyTyped(InputEvent event, char character) {
		// // FIXME CH, condition on 'h' is hack to avoid the panel
		// // to close when opened with the English shortcut
		// if (game.getKeysInterpretation().isHelp(character) && character != 'j' &&
		// character != 'k'
		// && character != 'h') {
		// close();
		// return true;
		// } else
		// return false;
		// }
		//
		// @Override
		// public boolean touchDown(InputEvent event, float x, float y, int pointer, int
		// button) {
		// return true;
		// }
		//
		// @Override
		// public void touchUp(InputEvent event, float x, float y, int pointer, int
		// button) {
		// close();
		// }
		//
		// protected void close() {
		// MenusManager.this.closeHelpTextPanel();
		// }
		//
		// });
	}

	@Override
	public void openToggableMenu(ToggableMenu tp, IAnimate player) {
		clearPanel(true);
		switch (tp) {
		case CAST:
			layoutPanelAtMapWhat0(CastPanel.create(game, player), true, null, true);
			return;
		case DROP:
			layoutPanelAtMapWhat0(DropPanel.create(game, player), true, null, true);
			return;
		case QUAFF:
			layoutPanelAtMapWhat0(QuaffPanel.create(game, player), true, null, true);
			return;
		case THROW:
			layoutPanelAtMapWhat0(ThrowPanel.create(game, player), true, null, true);
			return;
		case INVENTORY:
			final IInventory inventory = player.getInventory();
			if (inventory == null)
				/* Nothing to do */
				return;

			rootPanelIsTemporaryInventory = Boolean.TRUE;

			final HColorCenter<Color> colorCenter = game.getColorCenter();
			final boolean showItemCharacter = game.getTitle().showItemCharacter();

			final List<InventoryItemDisplay<Color>> content = InventoryItemDisplay.transform(colorCenter,
					inventory.present(game.getItemPresenter(), showItemCharacter));

			int maxTextWidth = 0;
			for (InventoryItemDisplay<?> iid : content)
				maxTextWidth = Math.max(iid.display.length(), maxTextWidth);

			final InventoryPanel<I> inventoryPanel = InventoryPanel.create(game, player, content);

			/*
			 * We want the inventory to be aligned in the map's top left corner (margins
			 * included) We do not check the y coordinate, as we scroll if the inventory is
			 * too high.
			 */
			layoutPanelAtMapWhat0(inventoryPanel, true, null, true);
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

		layoutPanelAtMapWhat0(AddRunicPanel.create(game, player, toPut, inventoryPanelRoot), true, null, true);
	}

	@Override
	public void openSecondRunicsMenu(IAnimate player, ItemWithRunics item, IRunic toPut, boolean inventoryPanelRoot) {
		clearPanel(true);

		layoutPanelAtMapWhat0(ChooseBoostRunicDestinationPanel.create(game, player, item, toPut, inventoryPanelRoot),
				true, null, true);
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

		final SizeManager szm = game.getSizeManager();
		final int targetSize = Math.min(HPanelBuilder.getLargestCellSize(game.isBackendAsciiOrPixels()),
				szm.cellPixelsWidth * 2);
		final BitmapFont font = game.gameScreen.getPanelBuilder().getFontSafely(false, targetSize);
		final ResumeSaveQuitPanel resumePanel = ResumeSaveQuitPanel.create(font, game);
		layoutFullScreenTextMenu(resumePanel, true);
	}

	@Override
	public void openUnequipMenu(IAnimate ae, Item i) {
		clearPanel(true);
		layoutPanelAtMapWhat0(UnequipPanel.create(game, ae, i), true, null, true);
	}

	@Override
	public void openUnequipStatement(IAnimate ae, List<ItemWithRunics> toUnequip, /* @Nullable */ ItemWithRunics item) {
		clearPanel(true);
		final HPanel hpanel = new UnequipNeedPanel<I>(game, game.getSerifFont(SerifFontUser.TEXT_PANEL), ae, toUnequip,
				item);
		layoutHPanel(hpanel, true, Direction.NONE);
	}

	public void openMenuAtMapTopWhat(InGameMenu<?> bp, boolean takeFocus, boolean left) {
		clearPanel(true);
		layoutPanelAtMapWhat0(bp, takeFocus, null, left);
	}

	/**
	 * @param layoutDir
	 *            {@link Direction#NONE} for a centered menu.
	 */
	public void openMenuAtMapTopWhat(HPanel tp, boolean takeFocus, Direction layoutDir) {
		clearPanel(true);
		layoutHPanel(tp, takeFocus, layoutDir);
	}

	@Override
	public void openOKPanel(List<IColoredString<IColor>> text) {
		clearPanel(true);
		final HPanel ok = new OKPanel<I>(game, text);
		layoutHPanel(ok, true, Direction.NONE);
	}

	public void openTextPanel(TextPanel tp, boolean takeFocus) {
		clearPanel(true);
		layoutPanelAtMapWhat(tp, takeFocus, Direction.NONE);
	}

	@Override
	public void openDiveIntoDepthsQuestion(IAnimate animate, Direction jumpingDir) {
		clearPanel(true);
		final HPanel yesOrNo = new DiveIntoTheDepthsQuestionPanel<I>(game, game.getSerifFont(SerifFontUser.TEXT_PANEL),
				animate, jumpingDir);
		layoutHPanel(yesOrNo, true, Direction.NONE);
	}

	@Override
	public void openYouCannotDiveIntoDepthsNotification() {
		clearPanel(true);
		final HPanel yesOrNo = new YouCannotDiveIntoTheDepthsPanel<I>(game,
				game.getSerifFont(SerifFontUser.TEXT_PANEL));
		layoutHPanel(yesOrNo, true, Direction.NONE);
	}

	public void showSuggestion(ColoredStringList<Color> text) {
		if (game.getExtras().isLost()) {
			Global.log(Tags.MENUS,
					"Unexpected but harmless state in " + getClass().getSimpleName() + "::showSuggestion", true);
			/* Should not happen */
			return;
		}

		clearPanel(true);

		final TextPanel ctp = new DescriptionPanel(game, text);
		final PanelWrapper<?> layout = showFadingPanel(ctp, getPanelYPosition().opposite());
		final Table borderer = layout.getBorderer();
		if (borderer == null)
			assert false;
		else
			borderer.setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.SUGGESTION));
		// (MENU-LOSS)
		// ctp.setCapturesInput(false);
	}

	@Override
	public void recorded(Achievement achievement) {
		if (game.getExtras().isLost())
			return;

		clearPanel(true);

		final List<IColoredString<Color>> lines = new ArrayList<>(1);
		{
			final HColorCenter<Color> hcc = game.getColorCenter();
			final IColoredString<Color> line = game.getMessages().youAchieved(hcc, achievement);
			/* We should not leave 'null', it doesn't fade */
			line.replaceColor(null, hcc.getWhite());
			lines.add(line);
		}

		final TextPanel tp = new TextPanel(game.getSerifFont(SerifFontUser.TEXT_PANEL), lines, PanelKind.OTHER, false);

		showFadingPanel(tp, getPanelYPosition().opposite());
	}

	public void act() {
		if (panel == null)
			return;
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
		return (panel != null && panel.isActing()) || hint != null;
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
		clearPanelWrapper(panel);

		Global.logIfDebug(Tags.INPUT, "[" + getClass().getSimpleName() + "] Setting stage keyboard focus to null",
				false);
		game.stage.setKeyboardFocus(null);
		game.stage.setScrollFocus(null);

		final HPanel delegate = panel.getDelegate();
		panel = null;

		final Runnable runnable = delegate.getAtClosing();
		if (runnable != null)
			runnable.run();

		return true;
	}

	private void clearPanelWrapper(PanelWrapper<?> hpanel) {
		final Actor a = hpanel.getStageActor();
		final Array<Actor> actors = game.stage.getActors();
		actors.removeValue(a, true);
		hpanel.dispose();
	}

	protected PanelWrapper<TextPanel> showFadingPanel(final TextPanel tp, Direction layout) {
		final AlphaAction alpha = new AlphaAction();
		/* Code copied from Actions */
		alpha.setAlpha(0); // fully transparent at the end
		alpha.setDuration(3);

		final Action fadeout = Actions.delay(3, Actions.sequence(alpha, Actions.run(new Runnable() {
			@Override
			public void run() {
				if (MenusManager.this.panel == tp)
					/* It's still me */
					MenusManager.this.clearPanel(true);
				else if (tp instanceof Disposable) {
					/*
					 * I've been replaced in MenusManager, but I should be disposed nevertheless
					 */
					Disposables.safeDispose((Disposable) tp);
				}
				if (game.stage != null)
					game.stage.getActors().removeValue(tp, true);
			}
		})));

		final PanelWrapper<TextPanel> result = layoutPanelAtMapWhat(tp, false, layout);
		result.getStageActor().addAction(fadeout);
		return result;
	}

	protected void layoutFullScreenTextMenu(TextMenu actor, boolean takeFocus) {
		final PanelWrapper.Impl<?> pw = new PanelWrapper.Impl<TextMenu>(actor, actor, null, null);
		panel = pw;
		pw.addActorToStage(game.stage, takeFocus);
		actor.setPosition(0, 0);
		game.requestRendering();
	}

	protected void layoutFullScreenTextPanel(ConcreteTextPanel menu, Collection<? extends IColoredString<Color>> text,
			boolean takeFocus) {
		// (MENU-LOSS)
		// final ScrollPane scrollPane = menu.getScrollPane();
		// final PanelWrapper.Impl<?> pw = new PanelWrapper.Impl(menu, scrollPane, null,
		// scrollPane);
		// panel = pw;
		// pw.addActorToStage(game.stage, takeFocus);
		// menu.init(game, text, true);
		// scrollPane.setPosition(0, 0);
		// game.requestRendering();
	}

	protected PanelWrapper<TextPanel> layoutPanelAtMapWhat(TextPanel tp, boolean takeFocus, Direction layout) {
		assert layout != null;
		return layoutPanelAtMapWhat0(tp, takeFocus, layout, /* whatever */ false);
	}

	/**
	 * @param bp
	 * @param takeFocus
	 * @param layout
	 *            Used if not null
	 * @param left
	 *            Used if layout is null
	 */
	protected <T extends Actor & HPanel> PanelWrapper<T> layoutPanelAtMapWhat0(T bp, boolean takeFocus,
			/* @Nullable */ Direction layout, boolean left) {
		final SizeManager szm = game.getSizeManager();

		/* Install border. */
		final Table borderer;
		if (bp.needsBorder()) {
			borderer = new Table();
			switch (bp.getPanelKind()) {
			case INVENTORY:
				borderer.setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.INVENTORY));
				break;
			case CAST:
			case DROP:
			case HELP:
			case OTHER:
			case OTHER_NO_INNER_MARGIN:
			case QUAFF:
			case THROW:
				borderer.setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.VANILLA));
				break;
			}
			borderer.add(bp);
			// final int offset = HAssetManager.NPD_OFFSET;
			final int borderSize = HAssetManager.NPD_BORDER_SIZE;
			final float diff = borderSize * 2;
			// For some reason, I need extra padding, hence using szm.cellPixelsWidth
			// Note that the padding is necessary for all fonts
			borderer.setWidth(bp.getWidth() + diff + szm.cellPixelsWidth);
			borderer.setHeight(bp.getHeight() + diff);
		} else
			borderer = null;

		/* Install scrollpane. It is the parent of the borderer (if any) */
		final ScrollPane scroller;
		{
			final Actor son = borderer == null ? bp : borderer;
			final HTitle<?> title = game.getTitle();
			final float maxHeight = Math.max(0,
					(szm.mapMaximumVisibleVerticalCells - 2 - (title.showsInventoryBar() ? 1 : 0))
							* szm.cellPixelsHeight);
			final float maxWidth = Math.max(0, (szm.mapMaximumVisibleHorizontalCells - 2) * szm.cellPixelsWidth);
			final float sonw = son.getWidth();
			final float sonh = son.getHeight();
			final boolean tooWide = maxWidth < sonw;
			final boolean tooHigh = maxHeight < sonh;
			if (tooWide || tooHigh) {
				/* Need to install a ScrollPane */
				scroller = new ScrollPane(son);
				scroller.setSize(tooWide ? maxWidth : sonw, tooHigh ? maxHeight : sonh);
				MenusManager.installScrollPaneStyle(game, scroller);
				// (MENU-LOSS) Install vim handlers
			} else
				scroller = null;
		}

		final Actor stageActor = scroller == null ? (borderer == null ? bp : borderer) : scroller;
		final PanelWrapper.Impl<T> pw = new PanelWrapper.Impl<T>(bp, stageActor, borderer, scroller);

		/* Register stuff to the Stage */

		panel = pw;
		game.stage.addActor(stageActor);
		if (takeFocus) {
			game.stage.setKeyboardFocus(bp);
			if (scroller != null)
				game.stage.setScrollFocus(scroller);
		}

		if (layout == null)
			setPositionAtTopWhat(stageActor, left);
		else
			setPosition(stageActor, layout);

		if (scroller != null) {
			/* Show a hint that the panel is scrollable */
			final ScrollMeLabel scrollMe = new ScrollMeLabel(stageActor, game.getSerifFont(SerifFontUser.IN_GAME_MENU),
					game.getColorCenter(), game.getMessages());
			hint = scrollMe;
			game.stage.addActor(hint);
			scrollMe.addEndAction(Actions.run(new Runnable() {
				@Override
				public void run() {
					Actor hinter = MenusManager.this.hint;
					if (hinter == scrollMe)
						/* Remove myself */
						MenusManager.this.hint = null;
					/* else I've been chainted */
					final Stage stage = game.stage;
					if (stage != null)
						stage.getActors().removeValue(scrollMe, true);
				}
			}));
		}

		game.requestRendering();

		return pw;
	}

	/**
	 * @param layout
	 *            Direction {@link Direction#NONE} to center.
	 */
	protected void layoutHPanel(HPanel tp, boolean takeFocus, Direction layout) {
		// (MENU-LOSS)
		// final ScrollPane actor = tp.getScrollPane();
		// assert actor != null;
		// final PanelWrapper.Impl<?> pw = new PanelWrapper.Impl(tp, actor, null, null);
		// panel = pw;
		//
		// final float borderSize = 0; // tp.getBorderSize();
		// final float xpos = getTextPanelX(layout, actor.getWidth(), borderSize);
		// assert 0 <= xpos;
		// final float ypos = getTextPanelY(layout, actor.getHeight(), borderSize);
		// assert 0 <= ypos;
		//
		// pw.addActorToStage(game.stage, takeFocus);
		//
		// actor.setPosition(xpos, ypos);
		//
		// game.requestRendering();
	}

	protected void setPosition(Actor a, Direction layout) {
		final float xpos = getTextPanelX(layout, a.getWidth(), 0);
		assert 0 <= xpos;
		final float ypos = getTextPanelY(layout, a.getHeight(), 0);
		assert 0 <= ypos;
		a.setPosition(xpos, ypos);
	}

	protected void setPositionAtTopWhat(Actor a, boolean left) {
		final float xpos;
		final float ypos;

		final SizeManager szm = game.getSizeManager();
		final Coord mapBottomLeft = szm.getMapPixelsBottomLeftIfTakingWholeSpace();
		if (mapBottomLeft == null)
			return;

		final float width = a.getWidth();
		final float height = a.getHeight();

		Global.logIfDebug(Tags.MENUS, "Panel size: " + width + "x" + height, false);

		final int vvcm = szm.mapMaximumVisibleVerticalCells;
		if (left) {
			final int maxPixelHeight = (vvcm - 1) * szm.cellPixelsHeight;

			/*
			 * We want the inventory to be aligned in the map's top left corner (margins
			 * included) We do not check the y coordinate, as we scroll if the inventory is
			 * too high.
			 */
			float ydiff = maxPixelHeight - height;
			if (ydiff < 0)
				ydiff = 0;
			final float yup = ydiff;
			xpos = mapBottomLeft.x + szm.cellPixelsWidth;
			ypos = mapBottomLeft.y + yup;
		} else {
			final int x = mapBottomLeft.x + ((szm.mapMaximumVisibleHorizontalCells - 1) * szm.cellPixelsWidth);
			final int y = mapBottomLeft.y + ((vvcm - 1) * szm.cellPixelsHeight);
			xpos = x - width;
			/* the same */
			ypos = y - height;
		}

		/* The position set does not account for margins */
		a.setPosition(xpos, ypos);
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
			return mbl + borderSize + szm.cellPixelsHeight
					+ (game.getTitle().showsInventoryBar() ? szm.cellPixelsHeight : 0);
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

	public static float getScrollbarSize(/* @Nullable */ ScrollPane scrollPane, boolean horizontal,
			boolean width) {
		if (scrollPane == null)
			return 0f;
		final ScrollPaneStyle style = scrollPane.getStyle();
		if (style == null)
			return 0f;
		final Drawable d = horizontal ? style.hScroll : style.vScroll;
		final Drawable knob = horizontal ? style.hScrollKnob : style.vScrollKnob;
	
		final float one;
		if (d == null)
			one = -1f;
		else
			one = width ? d.getMinWidth() : d.getMinHeight();
	
		final float two;
		if (knob == null)
			two = -1f;
		else
			two = width ? d.getMinWidth() : d.getMinHeight();
	
		return Math.max(one == -1f ? 0 : one, two == -1f ? 0 : two);
	}

	public static void installScrollPaneStyle(GDXGame<?> game, ScrollPane scrollPane) {
		final SizeManager szm = game.getSizeManager();
		installScrollPaneStyle(game.gameScreen.getAssetManager(), scrollPane, szm.cellPixelsWidth,
				szm.cellPixelsHeight);
	}

	public static void installScrollPaneStyle(HAssetManager ham, ScrollPane scrollPane, int cellWidth,
			int cellHeight) {
		final Drawable background = getDrawable(ham, cellWidth, cellHeight, TextureKind.PANELBG);
		final Drawable hScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLL);
		final Drawable hScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.HSCROLLKNOB);
		final Drawable vScroll = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLL);
		final Drawable vScrollKnob = getDrawable(ham, cellWidth, cellHeight, TextureKind.VSCROLLKNOB);
		scrollPane.setStyle(new ScrollPaneStyle(background, hScroll, hScrollKnob, vScroll, vScrollKnob));
	}

	private static Drawable getDrawable(HAssetManager ham, int cellWidth, int cellHeight, TextureKind tk) {
		final Drawable drawable = ham.getDrawable(tk, cellWidth, cellHeight);
		switch (tk) {
		case HSCROLL:
		case HSCROLLKNOB:
			drawable.setMinHeight(cellHeight / 2);
			drawable.setMinWidth(cellWidth / 4);
			break;
		case PANELBG:
			drawable.setRightWidth(0);
			break;
		case VSCROLL:
		case VSCROLLKNOB:
			drawable.setMinHeight(cellHeight / 4);
			drawable.setMinWidth(cellWidth / 2);
			break;
		}
		return drawable;
	}

	/**
	 * @author smelC
	 *
	 */
	static interface PanelWrapper<T extends Actor & HPanel> {

		public void act(HColorCenter<Color> hcc);

		public void dispose();

		public /* @Nullable */ Table getBorderer();

		public T getDelegate();

		public PanelKind getPanelKind();

		public /* @Nullable */ ScrollPane getScroller();

		/** @return The actor added to the stage */
		public Actor getStageActor();

		public boolean isActing();

		public boolean isInputCapturing();

		/**
		 * @author smelC
		 */
		static class Impl<T extends Actor & HPanel> implements PanelWrapper<T> {

			protected final T delegate;
			protected final Actor stageActor;
			protected final Table borderer;
			protected final ScrollPane scroller;

			protected Impl(T delegate, Actor stageActor, Table borderer, ScrollPane scroller) {
				assert delegate != null && stageActor != null;
				this.delegate = delegate;
				this.stageActor = stageActor;
				this.borderer = borderer;
				this.scroller = scroller;
			}

			@Override
			public void act(HColorCenter<Color> hcc) {
				// Do something here if an instance of HPanel needs it
			}

			@Override
			public void dispose() {
				delegate.dispose();
			}

			@Override
			public Table getBorderer() {
				return borderer;
			}

			@Override
			public T getDelegate() {
				return delegate;
			}

			@Override
			public PanelKind getPanelKind() {
				return delegate.getPanelKind();
			}

			@Override
			public ScrollPane getScroller() {
				return scroller;
			}

			@Override
			public Actor getStageActor() {
				return stageActor;
			}

			@Override
			public boolean isActing() {
				return delegate.isActing();
			}

			@Override
			public boolean isInputCapturing() {
				return delegate.isInputCapturing();
			}

			protected void addActorToStage(Stage stage, boolean takeFocus) {
				// Global.infoLog(Tags.LAYOUT, "Adding actor: " + stageActor);
				stage.addActor(stageActor);

				if (takeFocus) {
					// Global.logIfDebug(Tags.INPUT, "Giving stage keyboard/scroll focus to " +
					// stageActor, false);
					stage.setKeyboardFocus(stageActor);
					stage.setScrollFocus(stageActor);
				}
			}

		}

	}

}