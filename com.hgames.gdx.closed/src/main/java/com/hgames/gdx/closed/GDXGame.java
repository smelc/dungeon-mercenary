package com.hgames.gdx.closed;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.input.GestureDetector.GestureListener;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.SnapshotArray;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.core.CurrentlyMoving;
import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.MustRunnable;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Screen;
import com.hgames.core.SerifFontUser;
import com.hgames.core.SizeManager;
import com.hgames.core.TryMoveResult;
import com.hgames.core.Utils;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.backend.IMapBackend;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.game.InputService;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.input.KeysInterpretation;
import com.hgames.core.item.Item;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.move.MoveOption;
import com.hgames.core.panel.InventoryPanel;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.IEvent;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.actor.TextureRegionActor;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.backend.ascii.AsciiMapBackend;
import com.hgames.gdx.closed.backend.pixels.PixelsMapBackend;
import com.hgames.gdx.closed.input.GameGestureListener;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.gdx.closed.input.GdxKeysInterpretation;
import com.hgames.gdx.closed.input.MapInputListener;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.messages.AbstractMessageService;
import com.hgames.gdx.closed.panel.HPanel.PanelKind;
import com.hgames.gdx.closed.panel.InventoryBarWrapper;
import com.hgames.gdx.closed.panel.StatusPanel;
import com.hgames.gdx.closed.panel.inventory.AbstractInventoryPanel;
import com.hgames.gdx.closed.panel.inventory.InventoryBar;
import com.hgames.gdx.closed.panel.inventory.PermanentInventoryPanel;
import com.hgames.gdx.closed.pool.GamePool;
import com.hgames.gdx.closed.screen.GameScreen;
import com.hgames.gdx.closed.solvers.GdxBombSolver;
import com.hgames.gdx.closed.solvers.GdxPotionSolver;
import com.hgames.gdx.closed.widget.FadeOutLabel;
import com.hgames.gdx.closed.widget.TextPanel;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.game.IPlayerService;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.IFilter;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.GrayscaleFilter;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;
import squidpony.squidmath.Bresenham;
import squidpony.squidmath.Coord;

/**
 * The GDX implementation of {@link Game}.
 *
 * @author smelC
 * 
 * @param <I>
 */
public final class GDXGame<I extends ILevelIdentifier> extends Game<I, Color> {

	/** The containing screen */
	public final GameScreen<I> gameScreen;

	public InputProcessor inputProcessor;

	FullMapBackend<Color> gdxMapBackend;

	Group mapGroup;

	/* @Nullable */StatusPanel statusPanel;

	protected final AnimationsPerformer animationsPerformer = new AnimationsPerformer(this);

	protected /* @Nullable */ GdxThrowMode gdxThrowMode;
	/** The panel backing the info area */
	protected/* @Nullable */InfoPanel<Color> infoPanel;

	protected /* @Nullable */AbstractInventoryPanel inventoryPanel;
	protected GameMenusManager<I> menus;
	protected final AbstractMessageService messageService;
	protected double perlinCounter = 0d;

	public Stage stage = buildStage();
	private boolean disposed = false;
	private final GameInputProcessor<I> gameInputProcessor;
	/** Don't access me directly, use {@link #getGamePool()} instead */
	private GamePool<I, Color> gamePool;
	private final InputService inputService;

	private KeysInterpretation keysInterpretation;
	private boolean drawMarginsWithinStage = true;

	public GDXGame(GameScreen<I> gameScreen, GameInput<I, Color> gi, /* @Nullable */Save<I, Color> save)
			throws UnbuildableLevel {
		super(gi, save);

		this.gameScreen = gameScreen;

		this.gameInputProcessor = new GameInputProcessor<I>(this, getKeysInterpretation());
		this.inputService = new InputService(this);
		final GestureListener gl = new GameGestureListener(this);

		this.inputProcessor = new InputMultiplexer(new AnywhereInputProcessor(gameScreen), new GestureDetector(gl),
				gameInputProcessor);

		this.menus = new GameMenusManager<I>(this);
		this.messageService = AbstractMessageService.create(this);
	}

	public SquidPanel buildSquidPanel(int panelWidth, int panelHeight, /* @Nullable */TextCellFactory tcf) {
		return buildSquidPanel(panelWidth, panelHeight, -1, -1, tcf);
	}

	/**
	 * Should only be called from {@link GameScreen}. If you're tempted to call this
	 * method, you should call {@link GameScreen#goBackToStartupMenu()}.
	 */
	public void dispose() {
		if (disposed)
			/* Disposed already (should not happen) */
			return;

		if (statusPanel != null)
			statusPanel.dispose();
		if (inventoryPanel != null)
			inventoryPanel.dispose();

		if (gdxMapBackend != null) {
			gdxMapBackend.dispose();
			gdxMapBackend = null;
		}

		// To avoid disposing twice
		disposed |= true;
	}

	@Override
	public void fade(Color c, final MustRunnable whatToDoAfterFadeIn, final boolean fadeOut) {
		final Actor actor = new TextureRegionActor(sizeManager.screenPixelsWidth, sizeManager.screenPixelsHeight,
				gameScreen.getAssetManager().getTextureRegion(TextureKind.PIXMAP));
		actor.setColor(c);
		Global.infoLog(Tags.ANIMATIONS, "Adding fadeout/fadein actor");
		stage.addActor(actor);

		Global.infoLog(Tags.ANIMATIONS, "Locking input for screen-wide fading animation");
		getInputService().ignoreInput();

		final float duration = 1f;
		final AlphaAction fadein = Actions.fadeIn(duration);
		final AlphaAction fadeout = fadeOut ? Actions.fadeOut(duration) : null;
		animationsPerformer.addMustRun(whatToDoAfterFadeIn);
		final Action[] sequence;
		int nextIndex = 0;
		{
			/* +2 for after this block */
			sequence = new Action[(fadeOut ? 3 : 2) + 2];
			sequence[nextIndex++] = fadein;
			sequence[nextIndex++] = Actions.run(whatToDoAfterFadeIn);
			if (fadeOut)
				sequence[nextIndex++] = fadeout;
		}

		sequence[nextIndex++] = Actions.run(new Runnable() {
			@Override
			public void run() {
				if (stage != null) {
					Global.infoLog(Tags.ANIMATIONS, "Removed fadeout/fadein actor");
					stage.getActors().removeValue(actor, true);
				}
				Global.infoLog(Tags.ANIMATIONS, "Unlocking input for screen-wide fading animation");
				getInputService().considerInput();
			}
		});
		/* Action that will remove this action from the acting list */
		sequence[nextIndex++] = animationsPerformer.addGdxAnimatedActor(actor, null);

		actor.addAction(Actions.sequence(sequence));
	}

	@Override
	public void fadeChangeLevel(MustRunnable changeLevel) {
		fade(colorCenter.getTransparent().cpy(), changeLevel, true);
	}

	@Override
	public void flyFromInventory(Level<?, ?> current, Item item, Coord dst) {
		if (current == null || mapBackend == null)
			/* Should not happen */
			return;
		if (inventoryPanel == null)
			return;

		/* Clamping should be useless, but it doesn't harm */
		final Coord gdxDst = mapBackend.getLayersDrawer().absoluteToGdxViewPort(sizeManager, dst, true);
		if (gdxDst == null)
			/* Weird */
			return;

		/*
		 * Because we add the actor to mapFowPanel, we need to take into account its
		 * position; as the actor will be drawn w.r.t. its position. But mapBGPanel
		 * doesn't know its screen-position, its enclosing Group does:
		 */
		float dstx = gdxDst.x + getPosition(UIElement.MAP, true) + sizeManager.cellPixelsWidth / 4;
		float dsty = gdxDst.y + getPosition(UIElement.MAP, false) + sizeManager.cellPixelsHeight / 4;

		float gdxsrcx = inventoryPanel.getGdxPosition(item, true);
		float gdxsrcy = inventoryPanel.getGdxPosition(item, false);
		if (gdxsrcx == -1f || gdxsrcy == -1f) {
			Global.infoLog(Tags.INVENTORY, "Inventory cannot find position of " + item);
			/* Should not happen */
			return;
		}

		final float ipx = inventoryPanel.getX();
		final float ipy = inventoryPanel.getY();

		// inventoryPanel.setPhantom(item, null, false);
		current.phantom = item;

		final FullMapBackend<Color> fullMapBackend = getMapBackend();
		fullMapBackend.addInventoryPanelMoveAnimation(stage, null, item, gdxsrcx + ipx, gdxsrcy + ipy, dstx, dsty, true,
				current);
	}

	@Override
	public void flyToInventory(Level<I, ?> current, Coord src, Item item) {
		final FullMapBackend<Color> fullMapBackend = getMapBackend();
		if (current == null || stage == null || fullMapBackend == null)
			/* Should not happen */
			return;
		if (inventoryPanel == null)
			return;

		/* Clamping should be useless, but it doesn't harm */
		final Coord gdxSrc = fullMapBackend.getLayersDrawer().absoluteToGdxViewPort(sizeManager, src, true);
		if (gdxSrc == null)
			/* Weird */
			return;

		/*
		 * We want the screen-relative position (since we add the Actor to the Stage),
		 * so we need to add the position of the map group.
		 */
		final float srcx = gdxSrc.x + getPosition(UIElement.MAP, true) + sizeManager.cellPixelsWidth / 4;
		final float srcy = gdxSrc.y + getPosition(UIElement.MAP, false) + sizeManager.cellPixelsWidth / 4;

		final GamePool<I, Color> gpool = getGamePool();
		final Vector2 vec2 = gpool.obtainVector2();
		inventoryPanel.setPhantom(item, vec2, true);
		final float destx = inventoryPanel.getX() + vec2.x;
		final float desty = inventoryPanel.getY() + vec2.y;
		gpool.freeVector2(vec2);
		fullMapBackend.addInventoryPanelMoveAnimation(stage, null, item, srcx, srcy, destx, desty, false, null);
	}

	@Override
	public AchievementsAndHighScoresCenter getAchievementsCenter() {
		return gameScreen.getIPlatformDependent().getAchievementsAndHighScoresCenter();
	}

	@Override
	public AnimationsPerformer getAnimationsPerformer() {
		return animationsPerformer;
	}

	@Override
	public CurrentlyMoving getCurrentlyMoving() {
		return gameInputProcessor.getCurrentlyMoving();
	}

	@Override
	public GamePool<I, Color> getGamePool() {
		if (gamePool == null)
			gamePool = new GamePool<I, Color>();
		return gamePool;
	}

	/**
	 * @param description
	 *            The description for the high score, or {@code null} to let this
	 *            method compute it.
	 */
	public HighScore getHighScore(IWinOrLose winOrLose, /* @Nullable */ String description) {
		final IPlatformDependent<?> ipd = gameScreen.getIPlatformDependent();
		final int[] date = ipd.getDate();
		final Level<I, Color> level = getCurrentLevel();
		final String desc;
		if (description == null)
			desc = winOrLose.isWin() ? msgs.escapedTheDungeon()
					: msgs.killedBy(winOrLose.getKiller(), level == null ? null : level.getIdentifier());
		else
			desc = description;
		return new HighScore.Impl(extras.getScore(), date[0] + "-" + date[1] + "-" + date[2], -1, -1, null, desc);
	}

	/** No caller to this method should be added */
	public /* @Nullable */ InfoPanel<Color> getInfoPanel() {
		return infoPanel;
	}

	@Override
	public InputService getInputService() {
		return inputService;
	}

	@Override
	public /* @Nullable */ InventoryPanel getInventoryPanel() {
		return inventoryPanel;
	}

	@Override
	public KeysInterpretation getKeysInterpretation() {
		if (keysInterpretation == null)
			keysInterpretation = new GdxKeysInterpretation();
		return keysInterpretation;
	}

	@Override
	public FullMapBackend<Color> getMapBackend() {
		return gdxMapBackend;
	}

	public /* @Nullable */ Group getMapGroup() {
		return mapGroup;
	}

	@Override
	public GameMenusManager<I> getMenusManager() {
		return menus;
	}

	@Override
	public IMessages getMessages(Language language, boolean brief) {
		return gameScreen.buildMessages(language, brief);
	}

	@Override
	public IMessageService getMessageService() {
		if (messageService == null) {
			/*
			 * I'm being called while 'this' initializing (place player on red carpet when
			 * creating level for example). The message will be lost because there's no GUI
			 * yet, but there's nothing we can really do about it.
			 */
			return LoggingMessageService.INSTANCE;
		} else
			return messageService;
	}

	public HPanelBuilder getPanelBuilder() {
		if (gameScreen == null) {
			/*
			 * Should not happen, but harmless (it's just that we aren't using the
			 * AssetManager).
			 */
			Global.errLog(Tags.LAYOUT, "Unexpected state in GDXGame#getPanelBuilder, recovering...");
			return new HPanelBuilder(null, isBackendAsciiOrPixels(), null);
		} else
			return gameScreen.getPanelBuilder();
	}

	@Override public IPlatformHandler getPlatformHandler() { return gameScreen.getIPlatformDependent(); }

	public float getPosition(UIElement ui, boolean xOrY) {
		switch (ui) {
		case INFO_PANEL:
			return infoPanel == null ? -1 : (xOrY ? infoPanel.getX() : infoPanel.getY());
		case MAP:
			return mapGroup == null ? -1 : (xOrY ? mapGroup.getX() : mapGroup.getY());
		case STATUS_PANEL:
			return statusPanel == null ? -1 : (xOrY ? statusPanel.getX() : statusPanel.getY());
		}
		throw Utils.newUnmatchedISE(ui);
	}

	@Override public Screen<I, Color> getScreen() { return gameScreen; }

	public BitmapFont getSerifFont(SerifFontUser sfu) {
		final int cellHeight = sizeManager.cellPixelsHeight;
		final HAssetManager ham = gameScreen.getAssetManager();
		switch (sfu) {
		case INFO_PANEL:
		case TEXT_PANEL:
			return ham.getSerifFont(cellHeight, true);
		case IN_GAME_MENU:
			return ham.getSerifFont((cellHeight * 4) / 3, false);
		}
		throw Utils.newUnmatchedISE(sfu);
	}

	/**
	 * @param ui
	 * @param widthOrHeight
	 * @return {@code ui}'s width or height, or 0 if not yet built.
	 */
	public float getSize(UIElement ui, boolean widthOrHeight) {
		Actor a = null;
		switch (ui) {
		case INFO_PANEL:
			a = infoPanel;
			break;
		case MAP:
			final SnapshotArray<Actor> children = mapGroup.getChildren();
			if (children.size == 0)
				/* This is bad */
				a = mapGroup;
			else
				/* Because the Group doesn't have its size set */
				a = children.first();
			break;
		case STATUS_PANEL:
			a = statusPanel;
			break;
		}
		if (a == null)
			return 0;
		else
			return widthOrHeight ? a.getWidth() : a.getHeight();
	}

	@Override
	public /* @Nullable */ String getSpellCastingShortcut(Spell s) {
		final InventoryPanel pip = getInventoryPanel();
		return pip == null ? null : pip.getSpellBinding(s);
	}

	public Stage getStage() {
		return stage;
	}

	@Override
	public /* @Nullable */ Coord getStatusPanelHighlight() {
		if (statusPanel == null)
			return null;
		final InRightPartElement rpe = getStatusPanelHighlightRPE();
		if (rpe instanceof IAnimate)
			/*
			 * So that it works for players, who do not get recorded into 'rpeToCoord'
			 */
			return ((IAnimate) rpe).toCoord();
		else
			return rpe == null ? null : rpeToCoord.get(rpe);
	}

	public /* @Nullable */ InRightPartElement getStatusPanelHighlightRPE() {
		return statusPanel == null ? null : statusPanel.getHighlight();
	}

	public int getVisibleHorizontalCellsOfMap() {
		final Level<I, Color> current = getCurrentLevel();
		return current == null ? -1 : sizeManager.getVisibleHorizontalCellsOfMap(current.getWidth());
	}

	public int getVisibleVerticalCellsOfMap() {
		final Level<I, Color> current = getCurrentLevel();
		return current == null ? -1 : sizeManager.getVisibleVerticalCellsOfMap(current.getHeight());
	}

	/**
	 * @param pixels
	 *            Whether the pixels or ascii backend should be used.
	 * @param save
	 *            Whether the game was loaded.
	 * @param startup
	 *            If the game is starting (nouvelle partie)
	 */
	public void go(boolean pixels, boolean save, boolean startup, boolean buildNonMapPanels) {
		final Level<I, Color> current = getCurrentLevel();
		if (current == null) {
			Global.errLog(Tags.LAYOUT, "Cannot go, because current level isn't set. This is really really bad.");
			return;
		}

		this.mapBackend = buildMapBackend(pixels, current.getWidth(), current.getHeight());
		if (buildNonMapPanels) {
			buildInfoPanel();
			buildStatusPanel(sizeManager.statusPanelHorizontalCells, sizeManager.statusPanelVerticalCells);
			buildInventoryPanel();
		}

		buildGDXActors(buildNonMapPanels);

		putMapsForPlayersOnScreen();

		/* This call requires the players to be created */
		final List<IAnimate> players = getPlayerService().getPlayers(false);
		final int nbp = players.size();
		for (int i = 0; i < nbp; i++) {
			final IAnimate player = players.get(i);
			putStatusPanel(player, true, true);
			if (save) {
				final I levelID = current.getIdentifier();
				if (levelID instanceof IntegerLevelIdentifier) {
					final IntegerLevelIdentifier intLevelID = (IntegerLevelIdentifier) levelID;
					getMessageService().write(msgs.welcomeBackToDepth(intLevelID.getDepth().intValue()));
				}
			}
			if (startup) {
				getMessageService().write(msgs.depth(title, current.getIdentifier(), 0, false, false));
				final String extraWelcome = msgs.welcome(current.levelKind);
				if (extraWelcome != null)
					getMessageService().write(extraWelcome);
			}
		}
	}

	/**
	 * @param cellSize
	 *            A valid size.
	 */
	public void handleCellSize(int cellSize) {
		handleWindowOrCellResize(sizeManager.changeCellSize(cellSize));
	}

	public void handleCellSizeOffset(boolean offset) {
		assert sizeManager.acceptsCellSizeOffset(this, offset);
		/* Change size */
		final SizeManager novel = sizeManager.clone(this, offset);

		handleWindowOrCellResize(novel);

		/* Rewrite preferences */
		{
			final IPlatformDependent<?> ipd = gameScreen.getIPlatformDependent();
			final HProperties preferences = ipd.getProperties();
			preferences.setProperty(HPropertiesKeys.DESIRED_CELL_SIZE, String.valueOf(sizeManager.cellPixelsHeight));
			/* Write them */
			ipd.writePreferences(preferences);
		}
	}

	public void handleResize(int width, int height) {
		/* Required, otherwise margins get screwed up when resizing O_o */
		handleWindowOrCellResize(sizeManager.changeScreenSize(width, height));
	}

	@Override
	public void handleWinOrLose(final IWinOrLose winOrLose) {
		/* Flush */
		render(0L);

		switch (title.getKind()) {
		case DM: break;
		case RVE:
			/* Remove all temporary effects on players */
			for (IAnimate player : getPlayerService().getPlayers(false)) {
				final Attributes attrs = player.getAttributes();
				if (attrs != null) attrs.removeEffectsBeforeNextDungeon();
			}
			break;
		}

		final IPlatformDependent<I> ipd = gameScreen.getIPlatformDependent();

		ipd.getAchievementsAndHighScoresCenter().recordHighScore(null, getHighScore(winOrLose, null));
		ipd.destroyCurrentSave();

		final Color color = (winOrLose.isWin() ? colorCenter.getWhite() : colorCenter.getBlack()).cpy();
		/* Make transparent, fadeout will make it opaque */
		color.a = 0f;

		drawMarginsWithinStage = false; /* Because will be put atop fadeout */

		fade(color, new MustRunnable() {
			@Override
			protected void run0() {
				gameScreen.wol = winOrLose;
				gameScreen.next = winOrLose.isWin() ? GameScreen.AfterGameScreenKind.WIN
						: GameScreen.AfterGameScreenKind.LOSS;
				gameScreen.dispose();
			}
		}, false);
	}

	@Override
	public final boolean hasFontForCellOfSize(int cellSize) {
		return getPanelBuilder().acceptsCellOfSize(cellSize);
	}

	@Override
	public boolean isActing() {
		if (mapBackend.isActing())
			return true;
		if (messageService != null && messageService.isActing())
			return true;
		if (menus.isActing() || animationsPerformer.isGdxAnimating())
			return true;
		if (inventoryPanel != null && inventoryPanel.isActing())
			return true;
		if (statusPanel != null && statusPanel.isActing())
			return true;
		return false;
	}

	@Override
	public boolean isBackendAsciiOrPixels() {
		final boolean result = gdxMapBackend.isASCII();
		assert result == gameScreen.getIPlatformDependent().isBackendAsciiOrPixels();
		return result;
	}

	@Override
	public boolean isKeyboardAvailable() {
		return gameScreen.getIPlatformDependent().getPlatform().isKeyboardAvailable();
	}

	@Override
	public void notifyOfMapViewPortChange(int deltax, int deltay) {
		animationsPerformer.handleMapViewPortChange(deltax, deltay);
		if (messageService != null)
			messageService.handleMapViewPortChange(deltax, deltay);
	}

	@Override
	public boolean playUntilPlayerTurn() {
		final InputService is = getInputService();
		if (is.isIgnoringScheduling())
			return false;

		scheduler.playBeforePlayerTurn(is);
		boolean put = false;
		if (scheduler.isPlayerTurnNext()) {
			final IAnimate player = scheduler.getPlayerWhoseTurnIsNext();
			if (!player.isDead())
				put |= ppt.doIt(player);
		}
		/* else maybe the player died */

		if (!put) {
			/* To be safe, to avoid a "no update at move bug" */
			putAllOnScreen();
			put |= true;
		}

		assert put;
		return put;
	}

	@Override
	public void putMapsForPlayersOnScreen(boolean perlin) {
		putMapsForPlayers(true, perlin);
	}

	@Override
	public void putStatusPanel(IAnimate player, boolean playerPart, boolean monstersPart) {
		if (playerPart)
			statusPanel.putPlayerPart();
		if (monstersPart)
			statusPanel.putRightPart(getToPutInStatusPanelRightPart(player));
	}

	@Override
	public void rebuildLevel() {
		gameScreen.next = GameScreen.AfterGameScreenKind.GAME;
		gameScreen.dispose();
	}

	/**
	 * @param delta
	 *            The time in seconds since the last render.
	 */
	public void render(float delta) {
		if (!getInputService().isInputIgnored())
			gameInputProcessor.handleContinuousMove(delta);

		gameScreen.clearScreen();

		/* Do animations */
		animationsPerformer.perform();

		/*
		 * We need to check getStatusPanelHighlight, because StatusPanel listens to exit
		 * events, which are triggered from Stage::act().
		 */
		if (isActing() || getStatusPanelHighlightRPE() != null) {
			menus.act();
			stage.act();
			if (gameScreen.isDisposed())
				/*
				 * Because this can be disposed from the WinOrLose Fade action, this can happen.
				 */
				return;
		}

		if (enqueuedChangeLevelRunnable != null && !enqueuedChangeLevelRunnable.isEmpty()) {
			final Runnable fst = enqueuedChangeLevelRunnable.remove(0);
			fadeChangeLevel(new MustRunnable() {
				@Override
				protected void run0() {
					fst.run();
				}
			});
			return;
		}

		/* Now the usual business */
		final Batch batch = stage.getBatch();
		batch.begin();
		drawMargins(batch, /* true doesn't suffice, redrawing them below */ false);
		batch.end();

		final Level<I, Color> current = getCurrentLevel();
		if (current != null && isBackendAsciiOrPixels()) {
			/* Do stuff that needs to be done at each frame: render liquids */
			final List<IAnimate> players = getPlayerService().getPlayers(false);
			if (current.hasPerlinAffectedCells() && !players.isEmpty()) {
				increasePerlinCounter(delta);
				final boolean upd = current.updatePerlinSensitiveBGData(perlinCounter, players.get(0),
						mapBackend.width(), mapBackend.height());
				if (upd) {
					// No need to recompute fov
					putMapsForPlayers(false, /* in doubt */ true);
					/* Schedule update */
					requestRendering();
				}
			}
		}

		// stage.setDebugAll(true);
		stage.draw();

		if (!menus.isDisplayingPanel() || menus.getDisplayedPanel().getPanelKind().shouldDrawGameInnerMargins()) {
			batch.begin();
			/* Doesn't work if called within drawMargins */
			drawMarginsWithinStage(batch);
			batch.end();
		}

		if (!gameInputProcessor.getCurrentlyMoving().isEmpty())
			// So that this method is called again soon and we handle the move
			// at its beginning (see usage of 'gameInputProcessor' above)
			requestRendering();
	}

	@Override
	public void requestRendering() {
		if (Gdx.graphics == null)
			assert false;
		else
			Gdx.graphics.requestRendering();
	}

	public void resume() {
		render(0L);
	}

	@Override
	public void rightAfterPlayerTurn(IAnimate player) {
		if (player.isDead())
			return;
		scheduler.popAndReschedulePlayerTurn();
		playUntilPlayerTurn();
	}

	@Override
	public void setColorFilter(com.hgames.core.game.IGame.ColorFilterKind cfk) {
		final HColorCenter<Color> novel;
		if (colorCenter.hasFilter(cfk))
			/* Color center doesn't change */
			return;

		IFilter<Color> filter = null;
		if (cfk != null) {
			switch (cfk) {
			case MONOCHROMATIC:
				filter = new GrayscaleFilter();
				break;
			}
			if (filter == null)
				throw Utils.newUnmatchedISE(cfk);
		}
		novel = colorCenter.withFilter(filter);

		this.colorCenter = novel;
		for (Level<I, Color> lvl : toSchedule)
			lvl.setColorCenter(novel, stable);
		if (infoPanel != null)
			infoPanel.setColorCenter(novel);
		if (inventoryPanel != null)
			inventoryPanel.invalidateColoredText();
		if (itemPresenter != null)
			itemPresenter.setColorCenter(novel);
	}

	@Override
	public void showSuggestion(ColoredStringList<Color> text) {
		menus.showSuggestion(text);
	}

	@Override
	public boolean throwBomb(IAnimate monster, BombKind bk, IAnimate target) {
		if (!monsterThrowPossible(monster, target))
			return false;
		final GdxBombSolver<?, ?> solver = new GdxBombSolver<I, Color>(this, monster, Bombs.getReadOnly(bk),
				BombActionKind.THROW, monster.isPlayer());
		solver.doThrow(target.toCoord());
		/* Caller will consume the monster's turn */
		return true;
	}

	@Override
	public boolean throwPotion(IAnimate monster, Potion potion, IAnimate target) {
		if (!monsterThrowPossible(monster, target))
			return false;
		final GdxPotionSolver<?, ?> solver = new GdxPotionSolver<I, Color>(this, monster, potion,
				PotionActionKind.THROW, monster.isPlayer());
		solver.doThrow(target.toCoord());
		/* Caller will consume the monster's turn */
		return true;
	}

	@Override
	public void togglePathChoosingMode(/* @Nullable */ PathChoosingSolver solver) {
		final boolean goOrReturn = solver != null;
		if (goOrReturn) {
			if (gdxThrowMode != null) {
				Global.log(Tags.INPUT, "Requiring to " + (goOrReturn ? "go" : "leave")
						+ " the 'throw' mode, but the game is in this mode already", true);
				return;
			}
		} else {
			if ((gdxThrowMode == null) != (throwMode == null))
				Global.log(Tags.GAME, "gdxThrowMode <-> throwMode mismatch", true);
		}

		final IPlayerService<IAnimate> ps = getPlayerService();

		if (goOrReturn && !ps.isPlayerTurn()) {
			Global.log(Tags.GAME, "Requiring to go into 'throw' mode, but it isn't the turn of a player! Not doing it.",
					true);
			return;
		}

		/* Useful, because we receive useless toggleOFF events */
		final boolean update;

		if (goOrReturn) {
			assert throwMode == null;
			assert solver != null;
			this.throwMode = new PathChoosingMode(solver);

			/* Show throwing path */
			/* Checked above */
			assert ps.isPlayerTurn();
			final IAnimate player = ps.getPlayerWhoseTurnItIs();
			final Coord closestTarget = LevelUtils.findClosest(getGlobal().pool, player,
					(int) Math.round(player.getSightDistance()), solver, true, true);

			final Queue<Coord> line;
			if (closestTarget == null) {
				line = new LinkedList<Coord>();
				line.add(player.toCoord());
			} else {
				line = Bresenham.line2D(player.toCoord(), closestTarget);
			}
			assert line != null;
			if (line != null)
				throwMode.set(this, player, line);

			/* Replace the info panel by a Cancel button */
			if (infoPanel != null)
				stage.getActors().removeValue(infoPanel, true);
			/* Close item menu */
			menus.closeAnyMenu();

			final IColoredString<Color> text = IColoredString.Impl
					.<Color>create(solver.getCancelMessage(getMessages()));
			final List<IColoredString<Color>> textList = Lists.<IColoredString<Color>>newArrayListWithExpectedSize(1);
			textList.add(text);

			final Actor master;
			final BitmapFont font = getSerifFont(SerifFontUser.INFO_PANEL);
			if (title.showsInfoPanel()) {
				final TextPanel button = new TextPanel(font, textList, PanelKind.CANCEL_CAST_THROW, false);
				button.addListener(new ClickListener() {
					@Override
					public void clicked(InputEvent event, float x, float y) {
						GDXGame.this.extras.turnPathChoosingModeOFF();
					}
				});
				master = menus.createBorderer(button, PanelKind.CANCEL_CAST_THROW);
				final float x = infoPanel.getX() + ((infoPanel.getWidth() - master.getWidth()) / 2);
				final float y = infoPanel.getY() + ((infoPanel.getHeight() - master.getHeight()) / 2);
				master.setPosition(x, y);
				stage.addActor(master);
			} else {
				/* Show fading panel "right click to cancel" */
				final FadeOutLabel rclickToCancel = new FadeOutLabel(null, font, getColorCenter(),
						getMessages().rightClickToCancel());
				float x = mapGroup.getX();
				x += getSize(UIElement.MAP, true) / 2;
				float y = mapGroup.getY();
				y += getSize(UIElement.MAP, false) / 2;
				rclickToCancel.setPosition(x, y, Align.center);
				mapGroup.addActor(rclickToCancel);
				rclickToCancel.addEndAction(Actions.removeActor());
				master = null;
			}

			gdxThrowMode = new GdxThrowMode(master);

			update = true;
		} else {
			/* Replace the Cancel button by the info panel */
			update = gdxThrowMode != null || throwMode != null;
			if (update) {
				if (title.showsInfoPanel()) {
					assert gdxThrowMode.cancelMenu != null;
					stage.getActors().removeValue(gdxThrowMode.cancelMenu, true);
					if (infoPanel == null)
						assert false;
					else
						stage.getActors().add(infoPanel);
				} else
					assert gdxThrowMode.cancelMenu == null;
				throwMode = null;
				gdxThrowMode = null;
				extras.clearHighlights();
			}
		}

		if (update) {
			/* Show/hide throwing path */
			putMapsForPlayersOnScreen();
			/* Update accordingly */
			requestRendering();
		}
	}

	@Override
	public Save<I, Color> toSave() {
		final Save<I, Color> result = super.toSave();
		result.wsave = gameScreen.wsave;
		return result;
	}

	@Override
	public TryMoveResult tryMove(final IAnimate e, Direction d, MoveOption option, boolean dry) {
		final boolean player = e.isPlayer();

		if (player)
			menus.closeAnyMenu();
		/*
		 * else, it is the monster turns; but the player's last move triggered opening a
		 * menu that he'll have to dispatch in its next turn (for example the 'add
		 * runics' menu).
		 */

		TryMoveResult result;
		try {
			result = super.tryMove(e, d, option, dry);
		} catch (final PlayerChangeLevelException exc) {
			if (!player) {
				Global.errLog(Tags.GAME, "Seeing a player change level during a monster turn!");
				return TryMoveResult.NOT_CONSUMED;
			} else {
				fadeChangeLevel(new MustRunnable() {
					@Override
					public void run0() {
						exc.addPlayer.run();
						rightAfterPlayerTurn(e);
					}
				});
				return TryMoveResult.CONSUMED;
			}
		}

		switch (result) {
		case CONSUMED:
			if (player)
				/* This method checks if 'player' is dead */
				/* Change the runnable above if changed */
				rightAfterPlayerTurn(e);
			/*
			 * else if it's not a monster, the scheduler is affected differently by the
			 * caller
			 */
			break;
		case NOT_CONSUMED:
			break;
		case UNSCHEDULE_ME:
			if (player)
				Global.log(Tags.GAME, "Requesting to unschedule a player, weird, not doing it", true);
			break;
		}

		return result;
	}

	@Override
	public int xToSquidMapCell(float x) {
		assert canTranslateCoords();
		final float gdxx = MapInputListener.xToGdxMapCell(sizeManager, x);
		final Coord lbt = getMapBackend().getLayersDrawer().getLastBotLeftCellMapDrawn();
		assert lbt != null;
		return MathUtils.floor(lbt.x + gdxx);
	}

	@Override
	public int yToSquidMapCell(Level<?, ?> current, float y) {
		assert canTranslateCoords();
		final float gdxy = MapInputListener.yToGdxMapCell(sizeManager, y);
		final int vvcm = sizeManager.getVisibleVerticalCellsOfMap(current.getHeight());
		final int up = MathUtils.floor(gdxy);
		/*
		 * libgdx's position is bottom-left relative. But in SquidLib, cells coordinates
		 * are top-left relative. Hence:
		 */
		final int intermediate = vvcm - up;
		final Coord lbt = getMapBackend().getLayersDrawer().getLastTopLeftCellMapDrawn();
		return lbt.y + intermediate;
	}

	@Override
	protected void buildGDXActors(boolean nonMapPanels) {
		if (mapGroup != null && stage != null)
			stage.getActors().removeValue(mapGroup, true);

		final MapInputListener mip;
		{
			mapGroup = new Group();

			final Level<?, ?> currentLevel = getCurrentLevel();
			final Coord mpl = currentLevel == null ? null
					: sizeManager.getMapPixelsBottomLeft(currentLevel.getWidth(), currentLevel.getHeight());
			final int mx, my;
			if (mpl == null) {
				Global.errLog(Tags.LAYOUT, "Using a default position for the map as I cannot determine it correctly.");
				mx = sizeManager.leftMargin;
				my = sizeManager.statusPanelVerticalCells * sizeManager.cellPixelsHeight;
			} else {
				mx = mpl.x;
				my = mpl.y;
			}
			if (Global.DEBUG)
				Global.infoLog(Tags.LAYOUT, "Setting mapGroup at " + mx + "," + my);
			mapGroup.setPosition(mx, my);

			final FullMapBackend<Color> fullMapBackend = getMapBackend();
			assert fullMapBackend == mapBackend;
			assert mapBackend != null;
			fullMapBackend.setMapGroup(mapGroup);
			// mapBackend.addActors(mapGroup);

			mip = new MapInputListener(this);
			mapGroup.addListener(mip);

			stage.addActor(mapGroup);
		}

		if (nonMapPanels) {
			final Coord statusPanelBottomLeft = sizeManager.getStatusPanelBottomLeft();
			statusPanel.setPosition(statusPanelBottomLeft.x, statusPanelBottomLeft.y);

			stage.addActor(statusPanel);
		}
		statusPanel.setMapListener(mip);

		if (nonMapPanels) {
			if (inventoryPanel != null) {
				/* Must be added after the maps, as it is on top of it */
				final Actor topLevelActor = inventoryPanel.getTopLevelActor();
				if (!inventoryPanel.setsPositionItself())
					topLevelActor.setPosition(sizeManager.inventoryPanelBotLeftX, sizeManager.inventoryPanelBotLeftY);
				stage.addActor(topLevelActor);
			}
		}

		if (nonMapPanels) {
			/*
			 * Done last, to be consistent with toggleThrowMode; even if it should not
			 * matter
			 */
			if (infoPanel != null) {
				Coord infoPanelBottomLeft = sizeManager.getInfoPanelBottomLeft();
				infoPanel.setPosition(infoPanelBottomLeft.x, infoPanelBottomLeft.y);
				stage.addActor(infoPanel);
			}
		}
		if (infoPanel != null)
			infoPanel.setMapListener(mip);

		requestRendering();

		postProcessSquidPanels();
	}

	@Override
	protected void buildInfoPanel() {
		if (!title.showsInfoPanel())
			return;
		final int panelPixelHeight = sizeManager.infoPanelPixelsHeight;
		infoPanel = new InfoPanel<Color>(this, gameScreen.getMarkup(), colorCenter, getSerifFont(SerifFontUser.INFO_PANEL),
				panelPixelHeight);
		infoPanel.setHeight(panelPixelHeight);
		infoPanel.setWidth(sizeManager.infoPanelPixelsWidth);
		final Coord bl = sizeManager.getInfoPanelBottomLeft();
		infoPanel.setPosition(bl.x, bl.y);
	}

	@Override
	protected void buildInventoryPanel() {
		final IAnimate player = getPlayerService().getPlayers(false).get(0);
		if (title.showsPermanentInventoryPanel() || isBackendAsciiOrPixels()) {
			if (!title.showsPermanentInventoryPanel())
				Global.errLog(Tags.UI,
						InventoryBar.class.getSimpleName() + "doesn't support ASCII backend, hence using "
								+ PermanentInventoryPanel.class.getSimpleName());
			/* rhs: InventoryBar doesn't support ascii */
			inventoryPanel = new PermanentInventoryPanel(this, player);
		} else if (title.showsInventoryBar()) {
			assert getMapBackend() instanceof PixelsMapBackend;
			final InventoryBarWrapper actor = InventoryBar.create(this, player);
			inventoryPanel = actor.getInventoryBar();
		}
	}

	@Override
	protected IEvent buildPlayerTurnEvent(IAnimate player) {
		return new GDXPlayerTurnEvent<I>(this, player);
	}

	@Override
	protected void buildStatusPanel(int width, int height) {
		statusPanel = new StatusPanel(this, getPlayerService().getPlayers(false).get(0), extras.getHighlights());
	}

	@Override
	protected double getPerlinCounter() {
		return perlinCounter;
	}

	@Override
	protected void increasePerlinCounter(float delta) {
		float d = delta;
		if (d < 0)
			d = Gdx.graphics.getDeltaTime();
		perlinCounter += d * 15;
	}

	@SuppressWarnings("unused")
	private final IMapBackend<Color> buildMapBackend(boolean pixels, int levelWidth, int levelHeight) {
		final FullMapBackend<Color> result = pixels ? new PixelsMapBackend(this) : new AsciiMapBackend(this);
		this.mapBackend = result;
		this.gdxMapBackend = result;
		return result;
	}

	/**
	 * @param panelWidth
	 *            The panel width, in number of cells.
	 * @param panelHeight
	 *            The panel height, in number of cells.
	 * @param cellWidth
	 *            The cell width to use, or something negative to let this method
	 *            choose.
	 * @param cellHeight
	 *            The cell height to use, or something negative to let this method
	 *            choose.
	 * @param tcf
	 *            The {@link TextCellFactory} to use, or {@code null} if none.
	 * @return A freshly brewed panel.
	 */
	private SquidPanel buildSquidPanel(int panelWidth, int panelHeight, int cellWidth, int cellHeight,
			/* @Nullable */ TextCellFactory tcf) {
		final int cw = cellWidth < 0 ? sizeManager.cellPixelsWidth : cellWidth;
		final int ch = cellHeight < 0 ? sizeManager.cellPixelsHeight : cellHeight;
		return getPanelBuilder().buildByCells(panelWidth, panelHeight, cw, ch, tcf);
	}

	private void drawMargins(Batch batch, boolean drawMarginsWithinStage_) {
		final Color color = Global.DEBUG ? colorCenter.getStageMarginColor() : colorCenter.getBlack();
		final TextureRegion texture = gameScreen.getAssetManager().getTextureRegion(TextureKind.PIXMAP);
		if (0 < sizeManager.botMargin)
			GDXUtils.drawRectangle(batch, texture, color, 0, 0, sizeManager.screenPixelsWidth, sizeManager.botMargin);
		if (drawMarginsWithinStage_)
			drawMarginsWithinStage(batch);
		if (0 < sizeManager.topMargin)
			GDXUtils.drawRectangle(batch, texture, color, 0,
					sizeManager.getInfoPanelBottomLeft().y
							+ (sizeManager.infoPanelVerticalCells * sizeManager.cellPixelsHeight),
					sizeManager.screenPixelsWidth, sizeManager.topMargin);
		if (0 < sizeManager.leftMargin)
			GDXUtils.drawRectangle(batch, texture, color, 0, 0, sizeManager.leftMargin, sizeManager.screenPixelsHeight);
		if (0 < sizeManager.rightMargin)
			GDXUtils.drawRectangle(batch, texture, color, sizeManager.leftMargin + sizeManager.pixelsWidth, 0,
					sizeManager.rightMargin, sizeManager.screenPixelsHeight);
	}

	private void drawMarginsWithinStage(Batch batch) {
		if (!drawMarginsWithinStage) return;
		final TextureRegion texture = gameScreen.getAssetManager().getTextureRegion(TextureKind.PIXMAP);
		final Color color = colorCenter.getStageMarginColor();
		if (0 < sizeManager.statusPanelMapMarginHeight)
			GDXUtils.drawRectangle(
					batch, texture, color, 0, sizeManager.botMargin + sizeManager.statusPanelPixelsHeight
							+ sizeManager.statusPanelMapMarginHeight + 1,
					sizeManager.screenPixelsWidth, sizeManager.statusPanelMapMarginHeight);
		if (0 < sizeManager.mapInfoPanelMarginHeight) {
			final Coord bl = sizeManager.getInfoPanelBottomLeft();
			GDXUtils.drawRectangle(batch, texture, color, 0, (bl.y - sizeManager.mapInfoPanelMarginHeight) + 1,
					sizeManager.screenPixelsWidth, sizeManager.mapInfoPanelMarginHeight);
		}
	}

	private void handleWindowOrCellResize(SizeManager novel) {
		/* To repaint everything black */
		requestRendering();

		/* Remove 'throw' mode if any */
		extras.turnPathChoosingModeOFF();
		/* In case during a nasty animation */
		getInputService().considerInput();

		animationsPerformer.flushMustRunnable();

		/* Cleanup existing state */
		stage.dispose();

		final boolean pixels = !isBackendAsciiOrPixels();
		mapBackend.dispose();
		mapBackend = null;

		inventoryPanel = null;

		/* It got disposed by 'stage.dispose()' */
		menus.clearPanel(true);
		/*
		 * This makes sure that the menus manager is clean. Clearing the current panel
		 * doesn't suffice because some panels reopen another panel upon closing.
		 * Instead of closing the current panel until there isn't any; we prefer this
		 * KISS method.
		 */
		menus = new GameMenusManager<I>(this);
		stage.setKeyboardFocus(null);

		/* Change size */
		sizeManager = novel;

		gameScreen.setCellSize(sizeManager.cellPixelsHeight);

		/* Build new stage */
		stage = buildStage();

		/* Rebuilds an put all panels */
		// FIXME CH Redo me
		// for (Level<I, Color> scheduled : toSchedule)
		// scheduled.setLayers(buildFreshLayers(scheduled.getWidth(),
		// scheduled.getHeight()));

		go(pixels, false, false, true);

		Global.infoLog(Tags.LAYOUT, "New cell size: " + sizeManager.cellPixelsHeight);
	}

	private boolean monsterThrowPossible(/* @Nullable */ IAnimate from, /* @Nullable */ IAnimate to) {
		final Coord throwerc = from == null ? null : from.toCoord();
		if (throwerc == null) {
			assert false;
			return false;
		}
		if (from.isPlayer()) {
			Global.errLog(Tags.GAME, getClass().getSimpleName() + "::throwPotion is reserved to monsters");
			assert false;
			return false;
		}
		final Coord targetc = to == null ? null : to.toCoord();
		if (targetc == null) {
			assert false;
			return false;
		}
		return Boolean.FALSE.equals(PathChoosingMode.isBeamThrowBlocked(from, targetc, null, false));
	}

	private void postProcessSquidPanels() {
		final List<IAnimate> players = getPlayerService().getPlayers(true);
		final int nbp = players.size();
		for (int i = 0; i < nbp; i++) {
			final IAnimate player = players.get(i);
			if (player.getAttributes().hasEffect(EffectKind.MONOCHROMATISM)) {
				setColorFilter(ColorFilterKind.MONOCHROMATIC);
				return;
			}
		}
	}

	private void putMapsForPlayers(boolean fieldOfView, boolean perlin) {
		final List<IAnimate> players = getPlayerService().getPlayers(false);
		if (fieldOfView) {
			/*
			 * Include dead players, useful when player just got killed, and map is updated
			 * after monster turn.
			 */
			final HPool pool = global.getPool();
			final int nbp = players.size();
			for (int i = 0; i < nbp; i++) {
				final IAnimate player = players.get(i);
				final Level<?, ?> level = player.getLevel();
				if (level != null) {
					final ArrayList<IAnimate> list = pool.obtainALA();
					try {
						list.add(player);
						level.getFovService().computePlayersFOV(list);
					} finally {
						pool.freeALA(list);
					}
				}
			}
			final Level<I, Color> level = getCurrentLevel();
			if (level != null && !level.extras.colorLightingUpToDate)
				level.getFovService().updateLights(pool);
		}

		if (!players.isEmpty()) {
			final IAnimate fst = players.get(0);
			putMapsOnScreen(DrawOptions.create(fst.getLevel(), fst.toCoord(), fst, perlin, shouldShowBurieds(),
					getStatusPanelHighlight()));
		}
	}

	private static Stage buildStage() {
		return new Stage(new ScreenViewport());
	}

	public static enum UIElement {
		INFO_PANEL, MAP, STATUS_PANEL
	}
}
