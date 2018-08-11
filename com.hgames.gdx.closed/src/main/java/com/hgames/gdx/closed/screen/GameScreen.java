package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.dungeonmercenary.DMLevelGenerator;
import com.hgames.core.game.Game.GameInput;
import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.MKind;
import com.hgames.core.onemanarmy.OMALevelGenerator;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.IWinOrLose;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.player.PlayerState;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.core.title.Tier;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.ColorArrayBuilder;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.panel.IColoredString;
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

	/**
	 * The state to show after this screen, if any. Must be set before disposing.
	 */
	public/* @Nullable */ScreenKind next;

	/**
	 * State set when setting {@link #next} to {@ŀink ScreenKind#WIN} or
	 * {@link ScreenKind#LOSS}.
	 */
	public IWinOrLose wol;

	/**
	 * @author smelC
	 */
	public static enum ScreenKind {
		LOSS, STARTUP, WIN;
	}

	/**
	 * @param si
	 * @param save
	 *            The save to use if any.
	 * @param clazz
	 *            The class to use. Only null when {@code save} is not null.
	 */
	public GameScreen(HTitle<I> title, ScreenInput<I, Color> si, /* @Nullable */Save<I, Color> save,
			/* @Nullable */ List<PlayerInput> players) {
		super(si);

		assert (save == null) != (players == null);

		final IPlatformDependent<?> ipd = getIPlatformDependent();
		final IRNG rng = save == null ? ipd.newRNG() : ipd.recreateRNG(save.stableRNG);
		final ITextMapsInAssetsLoader textMapInAssetsLoader = getAssetManager();
		final LevelGenerator<I, Color> lg;
		final boolean headless = false;
		if (save == null || save.lg == null) {
			/* Initial startup or LevelGenerator is not saved */
			assert players != null;
			lg = createLevelGenerator(title, rng, textMapInAssetsLoader, headless);
		} else {
			/* Resuming a game that saves its LevelGenerator */
			assert save.lg != null;
			lg = save.lg;
			lg.reinit(title, textMapInAssetsLoader);
		}
		final GameInput<I, Color> gi = new GameInput<I, Color>(title, msgs, rng, global, si.screenSize, getCellSize(),
				ColorArrayBuilder.INSTANCE, getColorCenter(), lg, getFirstLevelIdentifier(title), textMapInAssetsLoader,
				si.ipd.getAchievementsAndHighScoresCenter(), players, headless);
		this.game = generateGame(gi, save);

		Global.logIfDebug(Tags.INPUT, "Setting the game as input processor", false);
		Gdx.input.setInputProcessor(game.inputProcessor);

		game.go(save != null, save == null, true);
	}

	private GDXGame<I> generateGame(GameInput<I, Color> gi, /* @Nullable */ Save<I, Color> save) {
		int frustration = 0;
		final int bound = 32;
		while (frustration < bound) {
			try {
				final GDXGame<I> result = new GDXGame<I>(this, gi, save);
				final IPlatformDependent<?> ipd = getIPlatformDependent();
				ipd.getAchievementsAndHighScoresCenter().setHandler(result.getMenusManager());
				return result;
			} catch (UnbuildableLevel e) {
				Global.log(Tags.GENERATION, "Skipping an unbuildable level: " + e.getLocalizedMessage(), false);
				frustration++;
			}
		}
		/* Giving up */
		throw Utils.newLevelBuildingFailure(bound);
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
		next = ScreenKind.STARTUP;
		dispose();
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		if (next == null) {
			Global.errLog(Tags.GAME, "Unexpected but harmless state in " + getClass().getSimpleName() + ".getNext0()");
			next = ScreenKind.STARTUP;
		}
		switch (next) {
		case LOSS:
		case WIN:
			return newTextScreen(next == ScreenKind.LOSS, wol == null ? -1 : wol.getScore(), game.getCurrentLevel());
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
	protected TextScreen<I> newTextScreen(boolean lossOrWin, int score, /* @Nullable */Level<I, ?> current) {
		final List<IColoredString<Color>> text = new ArrayList<IColoredString<Color>>(16);

		final List<IAnimate> players = game.getPlayerService().getPlayers(false);
		final int psz = players.size();
		for (int i = 0; i < psz; i++) {
			contributeKillList(score, text, current, players.get(i), lossOrWin);
		}

		/* Trick to handle recursion in this class in getNextAfterResize */
		class ResultClass extends TextScreen<I> {

			public ResultClass(ScreenInput<I, Color> si) {
				super(si);

				this.setProcessor = false;

				Global.infoLog(Tags.INPUT, "Setting uniform input processor that disposes the result screen");
				final InputProcessor ip = new InputMultiplexer(new AnywhereInputProcessor(this), new InputProcessor() {
					@Override
					public boolean keyDown(int keycode) {
						return false;
					}

					@Override
					public boolean keyUp(int keycode) {
						if (keycode == Keys.BACKSLASH || keycode == Keys.SPACE || keycode == Keys.ENTER) {
							dispose();
							return true;
						}
						return false;
					}

					@Override
					public boolean keyTyped(char character) {
						return false;
					}

					@Override
					public boolean touchDown(int screenX, int screenY, int pointer, int button) {
						return false;
					}

					@Override
					public boolean touchUp(int screenX, int screenY, int pointer, int button) {
						dispose();
						return true;
					}

					@Override
					public boolean touchDragged(int screenX, int screenY, int pointer) {
						return false;
					}

					@Override
					public boolean mouseMoved(int screenX, int screenY) {
						return false;
					}

					@Override
					public boolean scrolled(int amount) {
						return false;
					}
				});
				Gdx.input.setInputProcessor(ip);
			}

			@Override
			protected/* @Nullable */AbstractScreen<I, Color> getNext0() {
				return new StartupScreen<I>(toScreenInput());
			}

			@Override
			protected AbstractScreen<I, Color> getNextAfterResize() {
				return new ResultClass(toScreenInput());
			}

			@Override
			protected List<IColoredString<Color>> getText() {
				return text;
			}

		}

		return new ResultClass(toScreenInput());
	}

	/**
	 * @param score
	 *            The score of {@code player}.
	 * @param text
	 * @param current
	 * @param player
	 * @param lossOrWin
	 */
	private void contributeKillList(int score, List<IColoredString<Color>> text, /* @Nullable */ Level<I, ?> current,
			IAnimate player, boolean lossOrWin) {
		final IMessages messages = game.getMessages();
		final PlayerState pstate = game.getPlayerService().getPlayerState(player);
		assert pstate != null;
		final /* @Nullable */ EnumMultiset<MKind> killList = pstate == null ? null : pstate.getKillList();

		{
			final IColoredString<IColor> start;
			if (lossOrWin) {
				int level = -1;
				if (current == null)
					assert false;
				else {
					final HTitle<I> title = getTitle();
					final Tier tier = title.getTier(current.getIdentifier());
					switch (tier) {
					case FIRST:
						level = -1;
						break;
					case SECOND:
						level = 0;
						break;
					case THIRD:
						/* Baby you got it going on */
						level = 1;
						break;
					}
				}
				start = messages.getLooseText(level, score);
			} else
				start = messages.getWinText(score);

			if (killList != null && !killList.isEmpty()) {
				start.append(" " + messages.heresYourKillList(1 < killList.size()) + ":", null);
			}

			text.add(getColorCenter().translate(start));
			/* Align left */
		}

		final Color numberColor = getColorCenter().getMostItemColor();
		if (killList != null && !killList.isEmpty()) {
			/* Empty line between header and kill list */
			text.add(IColoredString.Impl.<Color>create());

			for (MKind mk : MKind.values()) {
				final int value = killList == null ? 0 : killList.count(mk);
				if (value <= 0)
					continue;
				final IColoredString<Color> buf = IColoredString.Impl.create();
				/* Cannot indent, as IColoredString's wrapping eats spaces */
				final String number = String.valueOf(value);
				buf.append(number, numberColor);
				final int len = number.length();
				if (len < 3) {
					for (int i = len; i <= 3; i++)
						/*
						 * Cheap way to align the names of monsters. It'll look bad for > 999 kills.
						 */
						buf.append(' ', null);
				}
				/* Space between number and monster kind */
				buf.append(' ', null);
				buf.append(1 == value ? messages.presentMonsterKind(mk) : messages.plural(mk), null);
				text.add(buf);
			}
		}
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
			final I omaFirst = (I) OneManArmyLevelIdentifier.RATS_DUNGEON;
			return omaFirst;
		}
		throw Exceptions.newUnmatchedISE(title.getKind());
	}

}
