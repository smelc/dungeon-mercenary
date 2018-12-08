package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game.GameInput;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.persistent.RVEWorldSave;
import com.hgames.core.persistent.Save;
import com.hgames.core.persistent.WorldSave;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.rogueversusevil.RVELevelGenerator;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.ColorArrayBuilder;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.IRNG;

/**
 * The screen encompassing an instance of {@link GDXGame}.
 * 
 * @author smelC
 * 
 * @see ClassChoosingScreen
 */
public class GameScreen<I extends ILevelIdentifier> extends AbstractScreen<I, Color> {

	/**
	 * The state to show after this screen, if any. Must be set before disposing.
	 */
	public/* @Nullable */AfterGameScreenKind next;

	/**
	 * State set when setting {@link #next} to {@ŀink ScreenKind#WIN} or
	 * {@link AfterGameScreenKind#LOSS}.
	 */
	public IWinOrLose wol;

	protected final GDXGame<I> game;

	public final /* @Nullable */ WorldSave wsave;

	/**
	 * Constructor used when there's a save or not (from {@link StartupScreen} and
	 * {@link ClassChoosingScreen}) but there's no game yet, it must be created.
	 * 
	 * @param si
	 * @param save
	 *            The save to use if any.
	 * @param players
	 *            The players to use. Nullity should be opposite from save.
	 */
	public GameScreen(ScreenInput<I, Color> si, /*@Nullable*/ I startingLevel, /* @Nullable */Save<I, Color> save,
			/* @Nullable */ WorldSave wsave, /* @Nullable */ List<PlayerInput> players) {
		super(si);

		assert save == null || !save.isWorldOnly();

		this.wsave = wsave == null ? (save == null ? null : save.wsave) : wsave;
		assert wsave == null || getTitle().useWorldMap();

		assert (save == null) != (players == null);

		final IPlatformDependent<?> ipd = getIPlatformDependent();
		final HTitle<I> title = getTitle();
		final IRNG rng = save == null ? ipd.newRNG(ipd.getCommandLineSeed()) : ipd.recreateRNG(save.stableRNG);
		final ITextMapsInAssetsLoader textMapInAssetsLoader = getAssetManager();
		final LevelGenerator<I, Color> lg;
		final boolean headless = getHeadless();
		assert (save == null) != (players == null);
		if (save == null || save.lg == null) {
			/* Initial startup or LevelGenerator is not saved */
			lg = createLevelGenerator(title, rng, textMapInAssetsLoader, headless);
		} else {
			/* Resuming a game that saves its LevelGenerator */
			assert save.lg != null;
			lg = save.lg;
			lg.reinit(title, textMapInAssetsLoader);
		}
		final GameInput<I, Color> gi = new GameInput<I, Color>(title, msgs, rng, global, si.screenSize, getCellSize(),
				getStatusPanelDirection(ipd, title), getArrayBuilder(), getColorCenter(), lg, startingLevel,
				si.ipd.getAchievementsAndHighScoresCenter(), players, headless);
		this.game = generateGame(gi, save);
		setInputProcessor();
		game.go(!ipd.isBackendAsciiOrPixels(), save != null, save == null, true);
	}

	/**
	 * Construtor called from the {@link OptionsScreen} when a game is running
	 * already.
	 * 
	 * @param si
	 * @param game
	 */
	public GameScreen(ScreenInput<I, Color> si, GDXGame<I> game, /* @Nullable */ WorldSave wsave) {
		super(si, game.getMessages(), game.getGlobal());
		this.wsave = wsave;
		assert getTitle().useWorldMap() == (wsave != null);
		final boolean headless = getHeadless();
		final HTitle<I> title = game.getTitle();
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		final GameInput<I, Color> gi = new GameInput<I, Color>(game, msgs, si.screenSize, getCellSize(),
				getStatusPanelDirection(ipd, title), getArrayBuilder(), getColorCenter(),
				game.getCurrentLevel().getIdentifier(), si.ipd.getAchievementsAndHighScoresCenter(), headless);
		GDXGame<I> gset = null;
		final Save<I, Color> save = game.toSave();
		/* Restoring a Game, no need to set the world save; it's unused by GDXGame */
		try {
			gset = new GDXGame<I>(this, gi, save);
		} catch (UnbuildableLevel e) {
			Global.errLog(Tags.GENERATION,
					"Game cannot be rebuilt when resuming, this is weird. Using the old game (this is VERY bad).");
			gset = game;
		}
		this.game = gset;
		prepareGame(this.game);
		setInputProcessor();
		this.game.go(!ipd.isBackendAsciiOrPixels(), true, false, true);
	}

	@Override
	public void dispose() {
		if (!disposed) {
			game.dispose();
			final IPlatformDependent<?> ipd = getIPlatformDependent();
			/* Remove handler */
			ipd.getAchievementsAndHighScoresCenter().setHandler(null);
		}

		super.dispose();
	}

	public void goBackToStartupMenu() {
		next = AfterGameScreenKind.STARTUP;
		dispose();
	}

	@Override
	public void pause() {
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		if (ipd.canSave()) {
			/* Let's make a defensive save */
			final Save<I, Color> save = game.toSave();
			assert save.wsave == null != getTitle().useWorldMap();
			ipd.save(save);
		}
	}

	@Override
	public void render0(float delta) {
		game.render(delta);
	}

	@Override
	public void resize(int width, int height) {
		super.resize(width, height);
		game.handleResize(width, height);
	}

	@Override
	public void resume() {
		game.resume();
	}

	@Override
	protected boolean disposeAtResize() {
		return false;
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		if (next == null) {
			Global.errLog(Tags.GAME, "Unexpected but harmless state in " + getClass().getSimpleName() + ".getNext0()");
			next = AfterGameScreenKind.STARTUP;
		}
		switch (next) {
		case GAME:
			final Scheduler scheduler = game.getScheduler();
			final Level<I, Color> level = game.getCurrentLevel();
			final Save<I, Color> save = game.toSave();
			for (IAnimate player : game.getPlayerService().getPlayers(true)) {
				player.setLevel(null); // So that Game's constructor sees it's a reboot
			}
			scheduler.clear();
			return new GameScreen<I>(toScreenInput(), level.getIdentifier(), save, save.wsave, null);
		case LOSS:
		case WIN:
			final boolean loss = next == AfterGameScreenKind.LOSS;
			final HTitle<I> title = getTitle();
			switch (title.getKind()) {
			case DM:
				/* Nothing done */
				break;
			case RVE:
				if (loss) {
					/* Erase level, so that EndGameScreen will go back to world map */
					recordRVELoss();
				} else {
					/* Record that dungeon has been vanquished */
					recordRVEWin(title);
					/*
					 * We leave the levels in the players, so that EndGameScreen can find if the
					 * whole game has been won, or solely a dungeon.
					 */
				}
				break;
			}
			return new EndGameScreen<I>(toScreenInput(), game, loss, wol == null ? -1 : wol.getScore());
		case OPTIONS:
			return new OptionsScreen<I>(toScreenInput(), game, wsave);
		case STARTUP:
			return new StartupScreen<I>(toScreenInput());
		}
		throw Utils.newUnmatchedISE(next);
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		/*
		 * Because it got handled. Without doing that, the resized flag stays forever,
		 * possibly overriding dispose (see getNext())
		 * 
		 * March 18th: I believe this is unnecessary now.
		 */
		resized = false;
		return this;
	}

	private LevelGenerator<I, Color> createLevelGenerator(HTitle<I> title, final IRNG rng,
			final ITextMapsInAssetsLoader textMapInAssetsLoader, final boolean headless) {
		switch (title.getKind()) {
		case DM:
			return new DMLevelGenerator<I, Color>(title, textMapInAssetsLoader, rng, headless);
		case RVE:
			@SuppressWarnings("unchecked")
			final LevelGenerator<RVELevelIdentifier, Color> omaLG = new RVELevelGenerator<Color>(
					(HTitle<RVELevelIdentifier>) title, rng);
			@SuppressWarnings("unchecked")
			final LevelGenerator<I, Color> omaLG_ = (LevelGenerator<I, Color>) omaLG;
			return omaLG_;
		}
		throw Utils.newUnmatchedTitle(title);
	}

	private GDXGame<I> generateGame(GameInput<I, Color> gi, /* @Nullable */ Save<I, Color> save) {
		int frustration = 0;
		final int bound = 32;
		// This code corresponds to code in Game's constructor
		final boolean booting = save == null || save.depthToLevel == null || save.depthToLevel.isEmpty();
		if (booting && save != null && save.scheduler != null) assert save.scheduler.isEmpty();
		while (frustration < bound) {
			try {
				final GDXGame<I> result = new GDXGame<I>(this, gi, save);
				prepareGame(result);
				return result;
			} catch (UnbuildableLevel e) {
				Global.log(Tags.GENERATION, "Skipping an unbuildable level: " + e.getLocalizedMessage(), false);
				if (booting && save != null && save.scheduler != null)
					/* To keep invariant that scheduler is empty upon booting */
					save.scheduler.clear();
				frustration++;
			}
		}
		/* Giving up */
		throw Utils.newLevelBuildingFailure(bound);
	}

	private void prepareGame(final GDXGame<I> g) {
		final IPlatformDependent<?> ipd = getIPlatformDependent();
		ipd.getAchievementsAndHighScoresCenter().setHandler(g.getMenusManager());
	}

	private void recordRVELoss() {
		final List<IAnimate> players = game.getPlayerService().getPlayers(false);
		final int nbp = players.size();
		for (int i = 0; i < nbp; i++)
			players.get(i).setLevel(null);

		if (wsave == null) {
			Global.errLog(Tags.STORAGE, "world save should not be null for RVE");
			return;
		}

		assert nbp == 1;
		for (int i = 0; i < nbp; i++) {
			final IAnimate player = players.get(i);
			if (wsave.playerInvRestore != null) player.setInventory(wsave.playerInvRestore);
			if (!wsave.playerStoneHeartPotRestore) {
				final Attributes attrs = player.getAttributes();
				if (attrs != null) attrs.removeEffect(EffectKind.STONE_HEART);
			}
			if(0 < wsave.playerFullHealthRestore) player.setFullHealth(wsave.playerFullHealthRestore);
		}
	}

	private void recordRVEWin(HTitle<?> title) {
		final IAnimate player = game.getPlayerService().getFirstPlayer(true);
		if (player == null) {
			assert false;
			return;
		}
		final Level<?, ?> level = player.getLevel();
		if (level == null)
			return;
		final ILevelIdentifier levelID = level.getIdentifier();
		final RVELevelIdentifier rveID = (RVELevelIdentifier) levelID;
		if (wsave == null) {
			Global.errLog(Tags.STORAGE, "world save should not be null for " + title);
			return;
		}
		final RVEWorldSave rvews = (RVEWorldSave) wsave.gameSpecific;
		if (rvews == null) {
			assert false;
			return;
		}
		final RVEDungeonKind dk = rveID.toDungeonKind();
		rvews.addVanquished(dk);
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		if (ipd.canSave()) {
			Global.infoLog(Tags.STORAGE, "Storing that " + dk + " has been vanquished");
			ipd.save(game.toSave());
		}
	}

	private void setInputProcessor() {
		Global.logIfDebug(Tags.INPUT, "Setting the game as input processor", false);
		Gdx.input.setInputProcessor(game.inputProcessor);
	}

	private static ArrayBuilder<Color> getArrayBuilder() {
		return ColorArrayBuilder.INSTANCE;
	}

	private static boolean getHeadless() {
		return false;
	}

	private static Direction getStatusPanelDirection(IPlatformHandler platform, HTitle<?> title) {
		if (title.useVerticalStatusPanel()) {
			final HProperties props = platform.getProperties();
			return PlatformDependent.getPreferStatusPanelRight(props) ? Direction.RIGHT : Direction.LEFT;
		} else
			return Direction.DOWN;
	}

	/**
	 * @author smelC
	 */
	public static enum AfterGameScreenKind {
		/** To regenerate the current level (debug) */ GAME,
		LOSS, OPTIONS, STARTUP, WIN;
	}

}
