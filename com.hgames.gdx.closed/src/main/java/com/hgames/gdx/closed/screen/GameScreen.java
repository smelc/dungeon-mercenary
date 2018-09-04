package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.dungeonmercenary.DMTitleSpecific;
import com.hgames.core.game.Game;
import com.hgames.core.game.Game.GameInput;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.onemanarmy.OMALevelGenerator;
import com.hgames.core.onemanarmy.OMATitleSpecific;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.ITitleSpecific;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.gdx.closed.ColorArrayBuilder;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.panel.IColoredString;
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

	protected final GDXGame<I> game;

	protected final ITitleSpecific<I, Color> titleSpecific;

	/**
	 * The state to show after this screen, if any. Must be set before disposing.
	 */
	public/* @Nullable */AfterGameScreenKind next;

	/**
	 * State set when setting {@link #next} to {@ŀink ScreenKind#WIN} or
	 * {@link AfterGameScreenKind#LOSS}.
	 */
	public IWinOrLose wol;

	/**
	 * @author smelC
	 */
	public static enum AfterGameScreenKind {
		LOSS, OPTIONS, STARTUP, WIN;
	}

	/**
	 * @param si
	 * @param save
	 *            The save to use if any.
	 */
	public GameScreen(HTitle<I> title, ScreenInput<I, Color> si, /* @Nullable */Save<I, Color> save,
			/* @Nullable */ List<PlayerInput> players) {
		super(si);

		assert (save == null) != (players == null);

		final IPlatformDependent<?> ipd = getIPlatformDependent();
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
				getStatusPanelDirection(ipd, title), getArrayBuilder(), getColorCenter(), lg,
				getFirstLevelIdentifier(title), si.ipd.getAchievementsAndHighScoresCenter(), players, headless);
		this.game = generateGame(gi, save);
		this.titleSpecific = createTitleSpecific(game);
		setInputProcessor();
		game.go(!ipd.isBackendAsciiOrPixels(), save != null, save == null, true);
	}

	private void setInputProcessor() {
		Global.logIfDebug(Tags.INPUT, "Setting the game as input processor", false);
		Gdx.input.setInputProcessor(game.inputProcessor);
	}

	public GameScreen(ScreenInput<I, Color> si, GDXGame<I> game) {
		super(si, game.getMessages(), game.getGlobal());
		final boolean headless = getHeadless();
		final HTitle<I> title = game.getTitle();
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		final GameInput<I, Color> gi = new GameInput<I, Color>(game, msgs, si.screenSize, getCellSize(),
				getStatusPanelDirection(ipd, title), getArrayBuilder(), getColorCenter(),
				getFirstLevelIdentifier(title), si.ipd.getAchievementsAndHighScoresCenter(), headless);
		GDXGame<I> gset = null;
		final Save<I, Color> save = game.toSave();
		try {
			gset = new GDXGame<I>(this, gi, save);
		} catch (UnbuildableLevel e) {
			Global.errLog(Tags.GENERATION,
					"Game cannot be rebuilt when resuming, this is weird. Using the old game (this is VERY bad).");
			gset = game;
		}
		this.game = gset;
		prepareGame(this.game);
		this.titleSpecific = createTitleSpecific(game);
		setInputProcessor();
		this.game.go(!ipd.isBackendAsciiOrPixels(), true, false, true);
	}

	private GDXGame<I> generateGame(GameInput<I, Color> gi, /* @Nullable */ Save<I, Color> save) {
		int frustration = 0;
		final int bound = 32;
		while (frustration < bound) {
			try {
				final GDXGame<I> result = new GDXGame<I>(this, gi, save);
				prepareGame(result);
				return result;
			} catch (UnbuildableLevel e) {
				Global.log(Tags.GENERATION, "Skipping an unbuildable level: " + e.getLocalizedMessage(), false);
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

	@Override
	public void render(float delta) {
		game.render(delta);
	}

	@Override
	public void resize(int width, int height) {
		super.resize(width, height);
		game.handleResize(width, height);
	}

	@Override
	public void pause() {
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		if (ipd.canSave()) {
			/* Let's make a defensive save */
			ipd.save(game.toSave());
		}
	}

	@Override
	public void resume() {
		game.resume();
	}

	public void goBackToStartupMenu() {
		next = AfterGameScreenKind.STARTUP;
		dispose();
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		if (next == null) {
			Global.errLog(Tags.GAME, "Unexpected but harmless state in " + getClass().getSimpleName() + ".getNext0()");
			next = AfterGameScreenKind.STARTUP;
		}
		switch (next) {
		case LOSS:
		case WIN:
			return newTextScreen(next == AfterGameScreenKind.LOSS, wol == null ? -1 : wol.getScore(),
					game.getCurrentLevel());
		case OPTIONS:
			return new OptionsScreen<I>(toScreenInput(), game);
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

	@Override
	protected boolean disposeAtResize() {
		return false;
	}

	/*
	 * Ideally I'd like to use a white background when winning, and writing in black
	 * on it. But it looks bad.
	 */
	protected AbstractActorScreen<I, Color> newTextScreen(boolean lossOrWin, int score,
			/* @Nullable */Level<I, ?> current) {
		final IColoredString<Color> text = IColoredString.Impl.<Color>create();

		final List<IAnimate> players = game.getPlayerService().getPlayers(false);
		final int psz = players.size();
		for (int i = 0; i < psz; i++) {
			// FIXME CH (MENU-LOSS) REPLUG ME ASAP
			// titleSpecific.contributeKillList(score, text, current, players.get(i),
			// lossOrWin);
		}

		/* Trick to handle recursion in this class in getNextAfterResize */
		class ResultClass extends AbstractActorScreen<I, Color> {

			public ResultClass(ScreenInput<I, Color> si) {
				super(si);
			}

			@Override
			protected Actor buildMaster() {
				// FIXME CH (MENU-LOSS) REPLUG ME ASAP
				// final Label label = new Label(text.presentWithMarkup(new GDXMarkup()),
				// new LabelStyle()
				return null;
			}

			@Override
			protected/* @Nullable */AbstractScreen<I, Color> getNext0() {
				return new StartupScreen<I>(toScreenInput());
			}

			@Override
			protected AbstractScreen<I, Color> getNextAfterResize() {
				return new ResultClass(toScreenInput());
			}

		}

		return new ResultClass(toScreenInput());
	}

	private LevelGenerator<I, Color> createLevelGenerator(HTitle<I> title, final IRNG rng,
			final ITextMapsInAssetsLoader textMapInAssetsLoader, final boolean headless) {
		switch (title.getKind()) {
		case DM:
			return new DMLevelGenerator<I, Color>(title, textMapInAssetsLoader, rng, headless);
		case OMA:
			@SuppressWarnings("unchecked")
			final LevelGenerator<OneManArmyLevelIdentifier, Color> omaLG = new OMALevelGenerator<Color>(
					(HTitle<OneManArmyLevelIdentifier>) title);
			@SuppressWarnings("unchecked")
			final LevelGenerator<I, Color> omaLG_ = (LevelGenerator<I, Color>) omaLG;
			return omaLG_;
		}
		throw Utils.newUnmatchedTitle(title);
	}

	// This method is intentionally NOT in HTitle because it is bad practice
	// to depend on it. Here it is REALLY needed.
	private I getFirstLevelIdentifier(HTitle<I> title) {
		switch (title.getKind()) {
		case DM:
			@SuppressWarnings("unchecked")
			final LinearTitle<I> linear = (LinearTitle<I>) title;
			return linear.getFirst();
		case OMA:
			@SuppressWarnings("unchecked")
			final I omaFirst = (I) OneManArmyLevelIdentifier.KOBOLDS1;
			return omaFirst;
		}
		throw Exceptions.newUnmatchedISE(title.getKind());
	}

	@SuppressWarnings("unchecked")
	private static <I extends ILevelIdentifier> ITitleSpecific<I, Color> createTitleSpecific(Game<I, Color> game) {
		final HTitle<I> title = game.getTitle();
		switch (title.getKind()) {
		case DM: {
			@SuppressWarnings("rawtypes")
			final ITitleSpecific result = new DMTitleSpecific<Color>((Game<IntegerLevelIdentifier, Color>) game);
			return result;
		}
		case OMA:
			@SuppressWarnings("rawtypes")
			final ITitleSpecific result = new OMATitleSpecific<Color>((Game<OneManArmyLevelIdentifier, Color>) game);
			return result;
		}
		throw Utils.newUnmatchedTitle(title);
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

}
