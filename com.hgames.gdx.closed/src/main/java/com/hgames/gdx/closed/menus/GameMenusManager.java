package com.hgames.gdx.closed.menus;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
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
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IHelp;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.actor.TextureRegionActor;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.GDXGame.UIElement;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.panel.AddRunicPanel;
import com.hgames.gdx.closed.panel.AltarPanel;
import com.hgames.gdx.closed.panel.ChooseBoostRunicDestinationPanel;
import com.hgames.gdx.closed.panel.DescriptionPanel;
import com.hgames.gdx.closed.panel.ForgePanel;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.gdx.closed.panel.ResumeSaveQuitPanel;
import com.hgames.gdx.closed.panel.UnequipPanel;
import com.hgames.gdx.closed.panel.descriptions.IExplorePanel;
import com.hgames.gdx.closed.panel.item.ArmorItemPanel;
import com.hgames.gdx.closed.panel.item.BombItemPanel;
import com.hgames.gdx.closed.panel.item.IRunicItemPanel;
import com.hgames.gdx.closed.panel.item.ItemPanel;
import com.hgames.gdx.closed.panel.item.KeyItemPanel;
import com.hgames.gdx.closed.panel.item.PotionItemPanel;
import com.hgames.gdx.closed.panel.item.RingItemPanel;
import com.hgames.gdx.closed.panel.item.ShieldItemPanel;
import com.hgames.gdx.closed.panel.item.SpellItemPanel;
import com.hgames.gdx.closed.panel.item.WeaponItemPanel;
import com.hgames.gdx.closed.panel.items.CastPanel;
import com.hgames.gdx.closed.panel.items.DropPanel;
import com.hgames.gdx.closed.panel.items.InventoryPanel;
import com.hgames.gdx.closed.panel.items.QuaffPanel;
import com.hgames.gdx.closed.panel.items.ThrowPanel;
import com.hgames.gdx.closed.panel.textandchoices.DiveIntoTheDepthsQuestionPanel;
import com.hgames.gdx.closed.panel.textandchoices.UnequipNeedPanel;
import com.hgames.gdx.closed.panel.textandchoices.YouCannotDiveIntoTheDepthsPanel;
import com.hgames.gdx.closed.widget.OKGamePanel;
import com.hgames.gdx.closed.widget.TextAndChoicesPanel;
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
public final class GameMenusManager<I extends ILevelIdentifier> extends MenusManager
		implements IGameMenusManager, AchievementsRecordingHandler {

	public Boolean rootPanelIsTemporaryInventory;
	protected /*@Nullable*/ Actor cross;

	protected final GDXGame<I> game;

	public GameMenusManager(GDXGame<I> game) {
		super(game.gameScreen, true);
		this.game = game;
	}

	public void clean() {
		if (!isSomeMenuOpen()) clearCross();
	}

	@Override
	public void closeAltarMenu() {
		clearPanel(false);
	}

	@Override
	public boolean closeAnyMenu() {
		return clearPanel(false);
	}

	@Override
	public void closeFirstRunicsMenu() {
		clearPanel(false);
	}

	@Override
	public void closeForgeMenu() {
		clearPanel(false);
	}

	public void closeHelpTextPanel() {
		clearPanel(false);
	}

	public void closeResumeSaveQuitMenu() {
		clearPanel(false);
	}

	@Override
	public void closeSecondRunicsMenu() {
		clearPanel(false);
	}

	@Override
	public void closeToggableMenu(ToggableMenu tp) {
		clearPanel(false);
	}

	@Override
	public void closeUnequipMenu() {
		clearPanel(false);
	}

	/**
	 * @return The coord shown by the actual explore panel, if any and if this panel
	 *         should be closed when the current coordinate doesn't match anymore.
	 */
	/*
	 * Note that this method cannot be genericized because Class.isAssignableFrom is
	 * not GWT compatible
	 */
	public /* @Nullable */ IExplorePanel getExploredPanel() {
		if (panel == null)
			return null;
		IExplorePanel xpanel = null;
		if (panel instanceof IExplorePanel)
			xpanel = (IExplorePanel) panel;
		else if (panel.getDelegate() instanceof IExplorePanel)
			xpanel = (IExplorePanel) panel.getDelegate();
		return xpanel;
	}

	public float getInGamePanelWidth() {
		final float full = game.getSizeManager().mapMaximumVisibleHorizontalPixels;
		final float result = full * MENU_WIDTH_RATIO;
		// System.out.println("getInGamePanelWidth: " + result);
		return result;
	}

	public boolean isHelpMenuOpen() {
		return panel != null && panel.getPanelKind() == PanelKind.HELP;
	}

	@Override
	public boolean isSomeCapturingMenuOpen() {
		return isSomeMenuOpen() && panel.isInputCapturing();
	}

	@Override
	public boolean isSomeMenuOpen() {
		return panel != null;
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

	@Override
	public void openAltarMenu(IAnimate player, Altar altar) {
		if (!altar.isActive()) {
			Global.errLog(Tags.GAME, "Trying to open the altar menu on an inactive altar: " + altar
					+ ". Not doing it. This is an harmless bug.");
			return;
		}

		clearPanel(true);
		openPanelAtMapWhat0(AltarPanel.create(game, player, altar), true, Direction.UP_LEFT);
	}

	@Override
	public void openDiveIntoDepthsQuestion(IAnimate animate, Direction jumpingDir) {
		clearPanel(true);
		final TextAndChoicesPanel yesOrNo = new DiveIntoTheDepthsQuestionPanel(game, getInGamePanelWidth(), animate,
				jumpingDir);
		openPanelAtMapWhat0(yesOrNo, true, Direction.NONE);
	}

	@Override
	public void openFirstRunicsMenu(IAnimate player, IRunic toPut, boolean inventoryPanelRoot) {
		clearPanel(true);

		openPanelAtMapWhat0(AddRunicPanel.create(game, player, toPut, inventoryPanelRoot), true, Direction.UP_LEFT);
	}

	@Override
	public void openForgeMenu(IAnimate player, Forge forge) {
		clearPanel(true);
		openPanelAtMapWhat0(ForgePanel.create(game, player, forge), true, Direction.UP_LEFT);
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
		// (MENU-LOSS)
		// final TextPanel tp = new
		// TextPanel(game.getSerifFont(SerifFontUser.TEXT_PANEL),
		// hcc.translate(helpMessage),
		// PanelKind.HELP, true);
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

	public void openItemActionPanel(IAnimate player, Item item, boolean inventoryPanelRoot) {
		clearPanel(true);
		final ItemPanel<?, ?, ?> itemPanel = createItemPanel(player, item, inventoryPanelRoot);
		openPanelAtMapWhat(itemPanel, /* take focus */ true, Direction.UP_RIGHT);
	}

	@Override
	public void openOKPanel(List<IColoredString<IColor>> text) {
		clearPanel(true);
		final TextAndChoicesPanel ok = new OKGamePanel(game, getInGamePanelWidth(), game.getColorCenter().translate(text));
		openPanelAtMapWhat0(ok, true, Direction.NONE);
	}

	public <T extends Actor & HPanel> void openPanelAtMapWhat(T bp, boolean takeFocus, Direction layout) {
		clearPanel(true);
		openPanelAtMapWhat0(bp, takeFocus, layout);
	}

	@Override
	public void openResumeSaveQuitMenu() {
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
	public void openSecondRunicsMenu(IAnimate player, ItemWithRunics item, IRunic toPut, boolean inventoryPanelRoot) {
		clearPanel(true);

		openPanelAtMapWhat0(ChooseBoostRunicDestinationPanel.create(game, player, item, toPut, inventoryPanelRoot),
				true, Direction.UP_LEFT);
	}

	public void openTextPanel(TextPanel tp, boolean takeFocus) {
		clearPanel(true);
		Direction layout = Direction.NONE;
		assert layout != null;
		openPanelAtMapWhat0(tp, takeFocus, layout);
	}

	@Override
	public void openToggableMenu(ToggableMenu tp, IAnimate player) {
		clearPanel(true);
		switch (tp) {
		case CAST:
			openPanelAtMapWhat0(CastPanel.create(game, player), true, Direction.UP_LEFT);
			return;
		case DROP:
			openPanelAtMapWhat0(DropPanel.create(game, player), true, Direction.UP_LEFT);
			return;
		case QUAFF:
			openPanelAtMapWhat0(QuaffPanel.create(game, player), true, Direction.UP_LEFT);
			return;
		case THROW:
			openPanelAtMapWhat0(ThrowPanel.create(game, player), true, Direction.UP_LEFT);
			return;
		case INVENTORY:
			final IInventory inventory = player.getInventory();
			if (inventory == null)
				/* Nothing to do */
				return;

			rootPanelIsTemporaryInventory = Boolean.TRUE;

			final InventoryPanel<I> inventoryPanel = InventoryPanel.create(game, player);

			/*
			 * We want the inventory to be aligned in the map's top left corner (margins
			 * included) We do not check the y coordinate, as we scroll if the inventory is
			 * too high.
			 */
			openPanelAtMapWhat0(inventoryPanel, true, Direction.UP_LEFT);
			return;
		}
		throw Utils.newUnmatchedISE(tp);
	}

	@Override
	public void openUnequipMenu(IAnimate ae, Item i) {
		clearPanel(true);
		openPanelAtMapWhat0(UnequipPanel.create(game, ae, i), true, Direction.UP_LEFT);
	}

	@Override
	public void openUnequipStatement(IAnimate ae, List<ItemWithRunics> toUnequip, /* @Nullable */ ItemWithRunics item) {
		clearPanel(true);
		final TextAndChoicesPanel bp = new UnequipNeedPanel(game, getInGamePanelWidth(), ae, toUnequip, item);
		openPanelAtMapWhat0(bp, true, Direction.NONE);
	}

	@Override
	public void openYouCannotDiveIntoDepthsNotification() {
		clearPanel(true);
		final TextAndChoicesPanel yesOrNo = new YouCannotDiveIntoTheDepthsPanel(game, getInGamePanelWidth());
		openPanelAtMapWhat0(yesOrNo, true, Direction.NONE);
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

		final TextPanel tp = new TextPanel(game.getSerifFont(SerifFontUser.TEXT_PANEL), lines, PanelKind.INGAME, false);

		showFadingPanel(tp, getPanelYPosition().opposite());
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
		final MenusManager.PanelWrapper<?> layout = showFadingPanel(ctp, getPanelYPosition().opposite());
		final Table borderer = layout.getBorderer();
		if (borderer == null)
			assert false;
		else
			borderer.setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.SUGGESTION));
		// (MENU-LOSS)
		// ctp.setCapturesInput(false);
	}

	public void toggleMenu(ToggableMenu tp) {
		if (isToggableMenuOpen(tp))
			closeToggableMenu(tp);
		else
			openToggableMenu(tp, game.getPlayerService().getPlayerWhoseTurnItIs());
	}

	@Override
	public boolean clearPanel(boolean force) {
		clearCross();
		return super.clearPanel(force);
	}

	@Override
	protected float getBordererPadding() {
		// For some reason, I need extra padding, hence using szm.cellPixelsWidth
		// Note that the padding is necessary for all fonts
		return game.getSizeManager().cellPixelsWidth;
	}

	@Override
	protected HColorCenter<? extends Color> getColorCenter() {
		return game.getColorCenter();
	}

	@Override
	protected IMessages getMessages() {
		return game.getMessages();
	}

	@Override
	protected float getPanelMaxSize(boolean widthOrHeight) {
		final SizeManager szm = game.getSizeManager();
		final float result = widthOrHeight ? szm.mapMaximumVisibleHorizontalPixels : szm.mapMaximumVisibleVerticalPixels;
		// System.out.println(("panelMax" + (widthOrHeight ? "Width" : "Height")
		// + " " + result));
		return result;
	}

	@Override
	protected BitmapFont getScrollMeFont() {
		return game.getSerifFont(SerifFontUser.IN_GAME_MENU);
	}

	@Override
	protected Stage getStage() {
		return game.stage;
	}

	protected void layoutFullScreenTextMenu(TextMenu actor, boolean takeFocus) {
		final MenusManager.PanelWrapper.Impl<?> pw = new MenusManager.PanelWrapper.Impl<TextMenu>(actor, actor, null,
				null);
		panel = pw;
		pw.addActorToStage(game.stage, takeFocus);
		actor.setPosition(0, 0);
		game.requestRendering();
	}

	@Override
	protected <T extends Actor & HPanel> PanelWrapper<T> openPanelAtMapWhat0(T bp, boolean takeFocus,
			Direction layout_) {
		final PanelWrapper<T> wrapper = super.openPanelAtMapWhat0(bp, takeFocus, layout_);
		if (wrapper != null && takeFocus) {
			final HAssetManager ham = game.gameScreen.getAssetManager();
			final float sz = game.getSizeManager().cellPixelsWidth / 2;
			cross = new TextureRegionActor(sz, sz, ham.getTextureRegion(TextureKind.CROSS));
			final Container<Actor> container = new Container<Actor>(cross);
			container.setBackground(ham.getButtonNinePatch(bp.getPanelKind().getNinePatchFlavor()));
			container.setSize(sz + (sz / 4), sz + (sz / 4));
			cross = container;
			final Actor stageActor = wrapper.getStageActor();
			if (stageActor == null)
				assert false;
			else {
				final Stage stage = getStage();
				final float x = stageActor.getX(Align.right);
				final float y = stageActor.getY(Align.top);
				cross.setPosition(x, y, Align.center);
				stage.addActor(cross);
				cross.addListener(new ClickListener() {
					@Override
					public void clicked(InputEvent event, float x, float y) {
						closeAnyMenu();
						stage.getActors().removeValue(cross, true);
					}
				});
			}
		}
		return wrapper;
	}

	@Override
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

	protected MenusManager.PanelWrapper<TextPanel> showFadingPanel(final TextPanel tp, Direction layout) {
		final AlphaAction alpha = new AlphaAction();
		/* Code copied from Actions */
		alpha.setAlpha(0); // fully transparent at the end
		alpha.setDuration(3);

		final Action fadeout = Actions.delay(3, Actions.sequence(alpha, Actions.run(new Runnable() {
			@Override
			public void run() {
				if (panel != null && panel.getDelegate() == tp)
					/* It's still me */
					GameMenusManager.this.clearPanel(true);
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
		assert layout != null;

		final MenusManager.PanelWrapper<TextPanel> result = openPanelAtMapWhat0(tp, false, layout);
		result.getStageActor().addAction(fadeout);
		return result;
	}

	private void clearCross() {
		if (cross == null) return;
		final Stage stage = getStage();
		if (stage == null) return;
	
		stage.getActors().removeValue(cross, true);
		cross = null;
		Gdx.graphics.requestRendering();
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
			return Math.max(0, mbl + size - (borderSize + szm.cellPixelsHeight + panelHeight));
		}
		throw Utils.newUnmatchedISE(panelLayoutDir);
	}

}