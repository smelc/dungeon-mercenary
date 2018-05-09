package com.hgames.gdx.closed;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.input.GestureDetector.GestureListener;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.badlogic.gdx.utils.SnapshotArray;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.core.CurrentlyMoving;
import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.KeysInterpretation;
import com.hgames.core.MustRunnable;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.SerifFontUser;
import com.hgames.core.SizeManager;
import com.hgames.core.TryMoveResult;
import com.hgames.core.Utils;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.game.InputService;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.highscores.HighScore;
import com.hgames.core.item.Item;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.messages.IMessages;
import com.hgames.core.move.MoveOption;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.IEvent;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.closed.actor.ConcreteHButton;
import com.hgames.gdx.closed.actor.HButton;
import com.hgames.gdx.closed.actor.UniformActor;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.game.MessageService;
import com.hgames.gdx.closed.input.GameGestureListener;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.gdx.closed.input.MapInputListener;
import com.hgames.gdx.closed.panel.PermanentInventoryPanel;
import com.hgames.gdx.closed.panel.StatusPanel;
import com.hgames.gdx.closed.screen.GameScreen;
import com.hgames.gdx.closed.solvers.GdxBombSolver;
import com.hgames.gdx.closed.solvers.GdxPotionSolver;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.game.IPlayerService;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.IFilter;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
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

	protected Stage stage = buildStage();

	/* @Nullable */
	SquidPanel mapBGPanel;

	/* @Nullable */
	SquidPanel mapFGPanel;

	protected/* @Nullable */SquidPanel mapLightsPanelUnderFow;

	/* @Nullable */
	SquidPanel mapFowPanel;

	protected/* @Nullable */SquidPanel mapLightsPanel;

	Group mapGroup;

	/* @Nullable */StatusPanel statusPanel;

	protected /* @Nullable */PermanentInventoryPanel inventoryPanel;

	/** The panel backing the info area */
	protected/* @Nullable */InfoPanel<Color> infoPanel;
	protected final MessageService messageService;

	private KeysInterpretation keysInterpretation;
	private final GameInputProcessor<I> gameInputProcessor;
	private final InputService inputService;
	public InputProcessor inputProcessor;

	protected final MenusManager<I> menus;
	protected final AnimationsPerformer animationsPerformer = new AnimationsPerformer(this);

	protected /* @Nullable */ GdxThrowMode gdxThrowMode;

	protected double perlinCounter = 0d;

	/* Lazily created */
	private ShapeRenderer renderer = null;

	public GDXGame(GameScreen<I> gameScreen, GameInput<I, Color> gi, /* @Nullable */Save<I, Color> save)
			throws UnbuildableLevel {
		super(gi, save);

		this.gameScreen = gameScreen;

		this.gameInputProcessor = new GameInputProcessor<I>(this, getKeysInterpretation());
		this.inputService = new InputService(this);
		final GestureListener gl = new GameGestureListener(this);

		this.inputProcessor = new InputMultiplexer(new AnywhereInputProcessor(gameScreen), new GestureDetector(gl),
				gameInputProcessor);

		this.menus = new MenusManager<I>(this);
		this.messageService = new MessageService(this);
	}

	/**
	 * @param save
	 *            Whether the game was loaded.
	 * @param startup
	 *            If the game is starting (nouvelle partie)
	 */
	public void go(boolean save, boolean startup, boolean buildNonMapPanels) {
		final Level<I, Color> current = getCurrentLevel();
		if (current == null) {
			Global.errLog(Tags.LAYOUT, "Cannot go, because current level isn't set. This is really really bad.");
			return;
		}

		buildPanels(current.getWidth(), current.getHeight(), buildNonMapPanels);

		putMapsForPlayersOnScreen();

		buildGDXActors(buildNonMapPanels);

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
					getMessageService().write(global.messages.welcomeBackToDepth(intLevelID.getDepth().intValue()));
				}
			}
			if (startup) {
				final IMessages msgs = global.messages;
				getMessageService().write(msgs.depth(Level.STARTING_DEPTH, 0, false, false));
				final String extraWelcome = msgs.welcome(current.levelKind);
				if (extraWelcome != null)
					getMessageService().write(extraWelcome);
			}
		}
	}

	@Override
	public void putMapsForPlayersOnScreen(boolean perlin) {
		putMapsForPlayers(true, perlin);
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

	@Override
	public void notifyOfMapViewPortChange(int deltax, int deltay) {
		animationsPerformer.handleMapViewPortChange(deltax, deltay);
	}

	/**
	 * @param delta
	 *            The time in seconds since the last render.
	 */
	public void render(float delta) {
		if (!getInputService().isInputIgnored())
			gameInputProcessor.handleContinuousMove(delta);

		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		/* Do animations */
		animationsPerformer.perform();

		/*
		 * We need to check getStatusPanelHighlight, because StatusPanel listens to exit
		 * events, which are triggered from Stage::act().
		 */
		if (hasActiveAnimations() || getStatusPanelHighlightRPE() != null) {
			menus.act();
			stage.act();
			if (gameScreen.isDisposed())
				/*
				 * Because this can be disposed from the WinOrLose Fade action, this can happen.
				 * We should not continue, since the ShapeRenderer got disposed.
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
		putMargins();

		final Level<I, Color> current = getCurrentLevel();
		if (current != null) {
			/* Do stuff that needs to be done at each frame: render liquids */
			final List<IAnimate> players = getPlayerService().getPlayers(false);
			if (current.hasPerlinAffectedCells() && !players.isEmpty()) {
				increasePerlinCounter(delta);
				final boolean upd = current.updatePerlinSensitiveBGData(perlinCounter, players.get(0));
				if (upd) {
					// No need to recompute fov
					putMapsForPlayers(false, /* in doubt */ true);
					/* Schedule update */
					requestRendering();
				}
			}
		}

		stage.draw();

		if (menus.panel != null)
			menus.panel.drawBorder(stage.getBatch());

		if (menus.panel == null || menus.panel.getPanelKind().shouldDrawInnerMargins())
			putMarginsWithinStage();

		if (!gameInputProcessor.getCurrentlyMoving().isEmpty())
			// So that this method is called again soon and we handle the move
			// at its beginning (see usage of 'gameInputProcessor' above)
			requestRendering();
	}

	/**
	 * Should only be called from {@link GameScreen}. If you're tempted to call this
	 * method, you should call {@link GameScreen#goBackToStartupMenu()}.
	 */
	public void dispose() {
		if (renderer == null)
			/* Disposed already (should not happen) */
			return;

		Disposables.safeDisposeRenderer(renderer);
		if (statusPanel != null)
			statusPanel.dispose();
		if (inventoryPanel != null)
			inventoryPanel.dispose();

		// To avoid disposing twice
		renderer = null;
	}

	public void resume() {
		render(0L);
	}

	@Override
	protected void increasePerlinCounter(float delta) {
		float d = delta;
		if (d < 0)
			d = Gdx.graphics.getDeltaTime();
		perlinCounter += d * 15;
	}

	@Override
	public void handleWinOrLose(final IWinOrLose winOrLose) {
		/* Flush */
		render(0L);

		final IPlatformDependent<I> ipd = gameScreen.getIPlatformDependent();

		ipd.getAchievementsAndHighScoresCenter().recordHighScore(null, getHighScore(winOrLose, null));
		ipd.destroyCurrentSave();

		final Color color = (winOrLose.isWin() ? colorCenter.getWhite() : colorCenter.getBlack()).cpy();
		/* Make transparent, fadeout will make it opaque */
		color.a = 0f;

		fade(color, new MustRunnable() {
			@Override
			protected void run0() {
				gameScreen.wol = winOrLose;
				gameScreen.next = winOrLose.isWin() ? GameScreen.ScreenKind.WIN : GameScreen.ScreenKind.LOSS;
				gameScreen.dispose();
			}
		}, false);
	}

	public int getVisibleHorizontalCellsOfMap() {
		final Level<I, Color> current = getCurrentLevel();
		return current == null ? -1 : sizeManager.getVisibleHorizontalCellsOfMap(current.getWidth());
	}

	public int getVisibleVerticalCellsOfMap() {
		final Level<I, Color> current = getCurrentLevel();
		return current == null ? -1 : sizeManager.getVisibleVerticalCellsOfMap(current.getHeight());
	}

	public Stage getStage() {
		return stage;
	}

	@Override
	public IPlatformHandler getPlatformHandler() {
		return gameScreen.getIPlatformDependent();
	}

	@Override
	public AchievementsAndHighScoresCenter getAchievementsCenter() {
		return gameScreen.getIPlatformDependent().getAchievementsAndHighScoresCenter();
	}

	@Override
	public IAnimationsPerformer getAnimationsPerformer() {
		return animationsPerformer;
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
	public void rightAfterPlayerTurn(IAnimate player) {
		if (player.isDead())
			return;
		scheduler.popAndReschedulePlayerTurn();
		playUntilPlayerTurn();
	}

	@Override
	public boolean playUntilPlayerTurn() {
		if (getInputService().isIgnoringScheduling())
			return false;

		scheduler.playBeforePlayerTurn();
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
			stage.getActors().removeValue(infoPanel, true);
			/* Close item menu */
			menus.closeAnyMenu();

			final IColoredString<Color> text = IColoredString.Impl
					.<Color>create(solver.getCancelMessage(getMessages()));

			final int cellSize = sizeManager.cellPixelsHeight;
			final HButton<Color> master = new ConcreteHButton(colorCenter, text, null, cellSize) {
				@Override
				protected void selected() {
					GDXGame.this.extras.turnPathChoosingModeOFF();
				}
			};
			master.setFont(gameScreen.getAssetManager()
					.getSerifFont(MathUtils.round(infoPanel.getHeight()) - (master.marginSize * 4), false));
			master.prepare();
			final float width = master.getWidth();
			final float height = master.getHeight();
			final float ipy = infoPanel.getY();
			master.setPosition((sizeManager.screenPixelsWidth - width) / 2,
					ipy + (Math.max(0, infoPanel.getHeight() - height)));
			stage.addActor(master);

			gdxThrowMode = new GdxThrowMode(master);

			update = true;
		} else {
			/* Replace the Cancel button by the info panel */
			update = gdxThrowMode != null || throwMode != null;
			if (update) {
				stage.getActors().removeValue(gdxThrowMode.cancelMenu, true);
				stage.getActors().add(infoPanel);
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
	public void fadeChangeLevel(MustRunnable changeLevel) {
		fade(colorCenter.getTransparent().cpy(), changeLevel, true);
	}

	@Override
	public void fade(Color c, final MustRunnable whatToDoAfterFadeIn, final boolean fadeOut) {
		final UniformActor<Color> actor = new UniformActor<Color>(c, sizeManager.screenPixelsWidth,
				sizeManager.screenPixelsHeight);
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
		fadein.setColor(c);
		if (fadeout != null)
			fadeout.setColor(c);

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
	public boolean isKeyboardAvailable() {
		return gameScreen.getIPlatformDependent().getPlatform().isKeyboardAvailable();
	}

	@Override
	public final boolean hasFontForCellOfSize(int cellSize) {
		return getPanelBuilder().hasFontForCellOfSize(cellSize);
	}

	@Override
	public MenusManager<I> getMenusManager() {
		return menus;
	}

	@Override
	public KeysInterpretation getKeysInterpretation() {
		if (keysInterpretation == null)
			keysInterpretation = new KeysInterpretation();
		return keysInterpretation;
	}

	@Override
	public /* @Nullable */ String getSpellCastingShortcut(Spell s) {
		final PermanentInventoryPanel pip = getPermanentInventoryPanel();
		if (pip == null)
			return null;
		return pip.getSpellBinding(s);
	}

	@Override
	public void showSuggestion(ColoredStringList<Color> text) {
		menus.showSuggestion(text);
	}

	public void handleCellSizeOffset(boolean offset) {
		/* Change size */
		final SizeManager novel = sizeManager.clone(offset);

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

	/**
	 * @param cellSize
	 *            A valid size.
	 */
	public void handleCellSize(int cellSize) {
		handleWindowOrCellResize(sizeManager.changeCellSize(cellSize));
	}

	public void handleResize(int width, int height) {
		/* Required, otherwise margins get screwed up when resizing O_o */
		renderer.dispose();
		renderer = null;
		handleWindowOrCellResize(sizeManager.changeScreenSize(width, height));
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

		mapBGPanel = null;
		mapFGPanel = null;
		mapLightsPanelUnderFow = null;
		mapFowPanel = null;
		mapLightsPanel = null;

		inventoryPanel = null;

		/* It got disposed by 'stage.dispose()' */
		menus.panel = null;
		stage.setKeyboardFocus(null);

		/* Change size */
		sizeManager = novel;

		gameScreen.setCellSize(sizeManager.cellPixelsHeight);

		/* Build new stage */
		stage = buildStage();

		/* Rebuilds an put all panels */
		for (Level<I, Color> scheduled : toSchedule)
			scheduled.setLayers(buildFreshLayers(scheduled.getWidth(), scheduled.getHeight()));

		go(false, false, true);

		Global.infoLog(Tags.LAYOUT, "New cell size: " + sizeManager.cellPixelsHeight);
	}

	/**
	 * @return A {@link TextCellFactory} with a font used by the map, if any.
	 */
	public TextCellFactory getAlreadyAllocatedTCF() {
		if (mapBGPanel != null)
			return mapBGPanel.getTextCellFactory();
		else if (mapFGPanel != null)
			return mapFGPanel.getTextCellFactory();
		else if (mapLightsPanelUnderFow != null)
			return mapLightsPanelUnderFow.getTextCellFactory();
		else if (mapFowPanel != null)
			return mapFowPanel.getTextCellFactory();
		else if (mapLightsPanel != null)
			return mapLightsPanel.getTextCellFactory();
		else
			return null;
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

	public HPanelBuilder getPanelBuilder() {
		if (gameScreen == null) {
			/*
			 * Should not happen, but harmless (it's just that we aren't using the
			 * AssetManager).
			 */
			Global.errLog(Tags.LAYOUT, "Unexpected state in GDXGame#getPanelBuilder, recovering...");
			return new HPanelBuilder(null);
		} else
			return gameScreen.getPanelBuilder();
	}

	@Override
	public void requestRendering() {
		Gdx.graphics.requestRendering();
	}

	@Override
	public void flyToInventory(Level<I, ?> current, Coord src, Item item) {
		if (current == null || stage == null || inventoryPanel == null)
			/* Should not happen */
			return;

		/* Clamping should be useless, but it doesn't harm */
		final Coord gdxSrc = current.absoluteToGdxViewPort(sizeManager, src, true);
		if (gdxSrc == null)
			/* Weird */
			return;

		/*
		 * We want the screen-relative position (since we add the Actor to the Stage),
		 * so we need to add the position of the map group.
		 */
		final float srcx = gdxSrc.x + getPosition(UIElement.MAP, true) + sizeManager.cellPixelsWidth / 4;
		final float srcy = gdxSrc.y + getPosition(UIElement.MAP, false) + sizeManager.cellPixelsWidth / 4;

		float destx = -1f;
		float desty = -1f;
		{
			final float ix = inventoryPanel.getX();
			final float iy = inventoryPanel.getY();

			if (inventoryPanel != null) {
				final Coord pcoord = inventoryPanel.setPhantom(item);
				if (pcoord != null) {
					destx = ix + (pcoord.x * sizeManager.cellPixelsWidth);
					desty = iy + inventoryPanel.getHeight()
							- ((pcoord.y + 1 + (inventoryPanel.showsTitle() ? 1 : 0)) * sizeManager.cellPixelsHeight);
				}
			}
			/* else should not happen */
			if (destx == -1)
				destx = ix;
			if (desty == -1)
				desty = iy + (inventoryPanel.getHeight() / 2);
		}

		addInventoryPanelMoveAnimation(stage, null, item, srcx, srcy, destx,
				desty + (inventoryPanel.font.getDescent() / 2), false, null);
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
			desc = winOrLose.isWin() ? global.messages.escapedTheDungeon()
					: global.messages.killedBy(winOrLose.getKiller(), level == null ? null : level.getIdentifier());
		else
			desc = description;
		return new HighScore.Impl(extras.getScore(), date[0] + "-" + date[1] + "-" + date[2], -1, -1, null, desc);
	}

	@Override
	public InputService getInputService() {
		return inputService;
	}

	@Override
	public CurrentlyMoving getCurrentlyMoving() {
		return gameInputProcessor.getCurrentlyMoving();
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

	/** No caller to this method should be added */
	public /* @Nullable */ InfoPanel<Color> getInfoPanel() {
		return infoPanel;
	}

	@Override
	public /* @Nullable */ PermanentInventoryPanel getPermanentInventoryPanel() {
		return inventoryPanel;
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
				PotionActionKind.THROW,
				monster.isPlayer());
		solver.doThrow(target.toCoord());
		/* Caller will consume the monster's turn */
		return true;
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

			mapGroup.addActorAt(0, mapBGPanel);
			mapGroup.addActorAt(1, mapFGPanel);
			mapGroup.addActorAt(2, mapLightsPanelUnderFow);
			mapGroup.addActorAt(3, mapFowPanel);
			mapGroup.addActorAt(4, mapLightsPanel);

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
			inventoryPanel.setPosition(sizeManager.inventoryPanelBotLeftX, sizeManager.inventoryPanelBotLeftY);
			stage.addActor(inventoryPanel);
		}

		if (nonMapPanels) {
			/*
			 * Done last, to be consistent with toggleThrowMode; even if it should not
			 * matter
			 */
			Coord infoPanelBottomLeft = sizeManager.getInfoPanelBottomLeft();
			infoPanel.setPosition(infoPanelBottomLeft.x, infoPanelBottomLeft.y);

			stage.addActor(infoPanel);
		}
		infoPanel.setMapListener(mip);

		requestRendering();

		postProcessSquidPanels();
	}

	@Override
	protected ISquidPanel<Color> buildMapPanel(MapPanels.Kind kind, int width, int height) {
		final SquidPanel sp = buildSquidPanel(width, height, getAlreadyAllocatedTCF());
		switch (kind) {
		case BG:
			mapBGPanel = sp;
			break;
		case FG:
			mapFGPanel = sp;
			break;
		case LIGHTS_UNDER_FOW:
			mapLightsPanelUnderFow = sp;
			break;
		case FOW:
			mapFowPanel = sp;
			break;
		case LIGHTS:
			mapLightsPanel = sp;
			break;
		}
		return sp;
	}

	@Override
	protected void buildInfoPanel() {
		final int panelPixelHeight = sizeManager.infoPanelPixelsHeight;
		infoPanel = new InfoPanel<Color>(this, new GDXMarkup(), colorCenter, getSerifFont(SerifFontUser.INFO_PANEL),
				panelPixelHeight);
		infoPanel.setHeight(panelPixelHeight);
		infoPanel.setWidth(sizeManager.infoPanelPixelsWidth);
		final Coord bl = sizeManager.getInfoPanelBottomLeft();
		infoPanel.setPosition(bl.x, bl.y);
	}

	@Override
	protected void buildPermanentInventoryPanel() {
		inventoryPanel = new PermanentInventoryPanel(this, getPlayerService().getPlayers(false).get(0));
	}

	@Override
	protected void buildStatusPanel(int width, int height) {
		statusPanel = new StatusPanel(this, getPlayerService().getPlayers(false).get(0), extras.getHighlights());
	}

	@Override
	protected IEvent buildPlayerTurnEvent(IAnimate player) {
		return new GDXPlayerTurnEvent<I>(this, player);
	}

	@Override
	protected void putMargins() {
		// FIXME Do that with SpriteBatch
		if (renderer == null)
			renderer = new ShapeRenderer();
		final Color c = Global.DEBUG ? colorCenter.get(30, 30, 30) : colorCenter.getBlack();
		renderer.setColor(c);
		renderer.begin(ShapeType.Filled);
		if (0 < sizeManager.botMargin)
			renderer.rect(0, 0, sizeManager.screenPixelsWidth, sizeManager.botMargin);
		putMarginsWithinStage();
		renderer.setColor(c);
		if (0 < sizeManager.topMargin)
			renderer.rect(0,
					sizeManager.getInfoPanelBottomLeft().y
							+ (sizeManager.infoPanelVerticalCells * sizeManager.cellPixelsHeight),
					sizeManager.screenPixelsWidth, sizeManager.topMargin);
		if (0 < sizeManager.leftMargin)
			renderer.rect(0, 0, sizeManager.leftMargin, sizeManager.screenPixelsHeight);
		if (0 < sizeManager.rightMargin)
			renderer.rect(sizeManager.leftMargin + sizeManager.pixelsWidth, 0, sizeManager.rightMargin,
					sizeManager.screenPixelsHeight);
		renderer.end();
	}

	@Override
	protected double getPerlinCounter() {
		return perlinCounter;
	}

	@Override
	public void flyFromInventory(Level<?, ?> current, Item item, Coord dst) {
		if (current == null || mapBGPanel == null)
			/* Should not happen */
			return;

		/* Clamping should be useless, but it doesn't harm */
		final Coord gdxDst = current.absoluteToGdxViewPort(sizeManager, dst, true);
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

		final Vector2 gdxSrc = inventoryPanel.getGdxPosition(item);
		if (gdxSrc == null) {
			Global.infoLog(Tags.INVENTORY, "Inventory cannot find position of " + item);
			/* Should not happen */
			return;
		}

		gdxSrc.x += inventoryPanel.getX();
		gdxSrc.y += inventoryPanel.getY();

		inventoryPanel.setPhantom(item);
		current.phantom = item;

		addInventoryPanelMoveAnimation(stage, null, item, gdxSrc.x, gdxSrc.y, dstx, dsty, true, current);
	}

	@Override
	public void addProjectileAnimation(float delay, Coord src, char sym, Coord dest, final Color color, float duration,
			boolean destIsMapViewPortDependent, Runnable post, final /* @Nullable */
			/* @Nullable */ IMapCellAffector affector, final boolean light) {
		final Level<?, ?> current = getCurrentLevel();
		if (current == null || mapBGPanel == null)
			/* Should not happen */
			return;

		final TextCellFactory tcf = getAlreadyAllocatedTCF();
		if (tcf == null)
			return;

		final Coord gdxSrc = current.absoluteToGdxViewPort(sizeManager, src, true);
		if (gdxSrc == null)
			/* Weird */
			return;
		final Coord gdxDst = current.absoluteToGdxViewPort(sizeManager, dest, true);
		if (gdxDst == null)
			/* Weird */
			return;

		float srcx = gdxSrc.x;
		float srcy = gdxSrc.y;

		float dstx = gdxDst.x;
		float dsty = gdxDst.y;

		if (Global.DEBUG)
			Global.infoLog(Tags.GAME, "Projectile will fly from " + srcx + "," + srcy + " to " + dstx + "," + dsty);

		final String str = String.valueOf(sym);
		final Actor actor = tcf.makeActor(str, color);

		actor.setPosition(srcx, srcy);
		final SquidPanel spTarget = mapBGPanel;
		spTarget.addActor(actor);
		final IColor ic = colorCenter.toIColor(color);
		final IColor tint = new ImmutableIColor(ic.getRed(), ic.getGreen(), ic.getBlue(), 50);
		final MoveToAction moveTo = new MoveToAction() {

			private final Set<Coord> lit = new HashSet<Coord>();
			private final Set<Coord> affected = new HashSet<Coord>();

			@Override
			protected void update(float percent) {
				super.update(percent);

				/* Those are pixels */
				final Coord gdxCenter = Coord.get(MathUtils.round(target.getX()), MathUtils.round(target.getY()));
				if (!MapInputListener.canTranslateXorY(current))
					return;

				/* Translate to squid cells */
				final Coord cellCenter = Coord.get(MapInputListener.xToSquidMapCell(sizeManager, current, gdxCenter.x),
						MapInputListener.yToSquidMapCell(sizeManager, current, gdxCenter.y));

				final ILevelFovService fovService = current.getFovService();
				// Do not draw if not in FOV of players
				final boolean visible = fovService.visibleByPlayersFOV(cellCenter);
				actor.setVisible(visible);

				if (affector != null) {
					final boolean added = affected.add(cellCenter);
					if (added && current.grid.isInGrid(cellCenter))
						affector.affect(cellCenter, current.grid.getCellAt(cellCenter), false);
				}

				if (!light)
					return;

				final IAnimationsPerformer aperformer = getAnimationsPerformer();
				for (Direction dir : Direction.OUTWARDS) {
					final Coord around = cellCenter.translate(dir);
					if (lit.add(around) && fovService.visibleByPlayersFOV(around)) {
						/* Cell wasn't lit yet */
						aperformer.enqueueAnimation(new IAnimation.Tint(current, 0.2f, around, tint, null));
					}
				}
			}
		};
		moveTo.setPosition(dstx, dsty);
		moveTo.setDuration(duration);
		final Action recall = animationsPerformer.addGdxAnimatedActor(actor,
				destIsMapViewPortDependent ? moveTo : null);
		final Action[] sequence = new Action[3 + (0 < delay ? 1 : 0) + (post == null ? 0 : 1)];
		int i = 0;
		if (0 < delay)
			sequence[i++] = Actions.delay(delay);
		sequence[i++] = moveTo;
		if (post != null)
			sequence[i++] = Actions.run(post);
		final MustRunnable mr = new MustRunnable() {
			@Override
			protected void run0() {
				spTarget.removeActor(actor);
				/* So that the actor disappears */
				requestRendering();
			}
		};
		animationsPerformer.addMustRun(mr);
		sequence[i++] = Actions.run(mr);
		sequence[i++] = recall;
		actor.addAction(Actions.sequence(sequence));
	}

	private void addInventoryPanelMoveAnimation(final /* @Nullable */ Stage toAddTo,
			final /* @Nullable */ Group orToAddTo, Item item, float srcx, float srcy, final float dstx,
			final float dsty, boolean destIsMapViewPortDependent, /* @Nullable */ final Level<?, ?> phantomHolder) {
		final TextCellFactory tcf = getAlreadyAllocatedTCF();
		if (tcf == null)
			return;

		assert toAddTo == null != (orToAddTo == null);

		final String str = String.valueOf(item.toDraw());
		final Actor a = tcf.makeActor(str, colorCenter.getFGColor(item));
		a.setPosition(srcx, srcy);
		final float duration = IAnimation.AtomicAnimation.DEFAULT_DURATION;
		if (toAddTo == null)
			orToAddTo.addActor(a);
		else
			toAddTo.addActor(a);
		final MoveToAction moveTo = new MoveToAction() {
			@Override
			protected void end() {
				if (toAddTo == null)
					orToAddTo.removeActor(a);
				else
					toAddTo.getActors().removeValue(a, true);
				inventoryPanel.removePhantom();
				if (phantomHolder != null) {
					phantomHolder.phantom = null;
					/* So that the phantom reappears */
					putMapsForPlayersOnScreen();
				}
				super.end();
				/* So that the actor disappears */
				Gdx.graphics.requestRendering();
			}
		};
		moveTo.setPosition(dstx, dsty);
		moveTo.setDuration(duration);
		final Action recall = animationsPerformer.addGdxAnimatedActor(a, destIsMapViewPortDependent ? moveTo : null);
		a.addAction(Actions.sequence(moveTo, recall));
	}

	private void putMarginsWithinStage() {
		if (renderer == null)
			renderer = new ShapeRenderer();
		final boolean drawing = renderer.isDrawing();
		if (!drawing)
			renderer.begin(ShapeType.Filled);
		renderer.setColor(colorCenter.get(30, 30, 30));
		if (0 < sizeManager.statusPanelMapMarginHeight)
			renderer.rect(
					0, sizeManager.botMargin + sizeManager.statusPanelPixelsHeight
							+ sizeManager.statusPanelMapMarginHeight + 1,
					sizeManager.screenPixelsWidth, sizeManager.statusPanelMapMarginHeight);
		if (0 < sizeManager.mapInfoPanelMarginHeight) {
			final Coord bl = sizeManager.getInfoPanelBottomLeft();
			renderer.rect(0, (bl.y - sizeManager.mapInfoPanelMarginHeight) + 1, sizeManager.screenPixelsWidth,
					sizeManager.mapInfoPanelMarginHeight);
		}
		if (!drawing)
			/* I started it, I end it */
			renderer.end();
	}

	@Override
	public void putStatusPanel(IAnimate player, boolean playerPart, boolean monstersPart) {
		if (playerPart)
			statusPanel.putPlayerPart();
		if (monstersPart)
			statusPanel.putRightPart(getToPutInStatusPanelRightPart(player));
	}

	@Override
	public boolean hasActiveAnimations() {
		if (mapBGPanel.hasActiveAnimations() || mapFGPanel.hasActiveAnimations()
				|| mapLightsPanelUnderFow.hasActiveAnimations() || mapFowPanel.hasActiveAnimations()
				|| mapLightsPanel.hasActiveAnimations())
			return true;
		if (menus.isActing() || animationsPerformer.isGdxAnimating())
			return true;
		if (inventoryPanel != null && inventoryPanel.isActing())
			return true;
		if (statusPanel != null && statusPanel.isActing())
			return true;
		return false;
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

	public /* @Nullable */ InRightPartElement getStatusPanelHighlightRPE() {
		return statusPanel == null ? null : statusPanel.getHighlight();
	}

	private static Stage buildStage() {
		return new Stage(new ScreenViewport());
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

	public SquidPanel buildSquidPanel(int panelWidth, int panelHeight, /* @Nullable */TextCellFactory tcf) {
		return buildSquidPanel(panelWidth, panelHeight, -1, -1, tcf);
	}

	public static enum UIElement {
		INFO_PANEL, MAP, STATUS_PANEL
	}
}
