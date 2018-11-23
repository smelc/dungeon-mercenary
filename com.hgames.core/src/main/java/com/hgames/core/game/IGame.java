package com.hgames.core.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.hgames.core.CurrentlyMoving;
import com.hgames.core.Global;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Screen;
import com.hgames.core.SizeManager;
import com.hgames.core.TryMoveResult;
import com.hgames.core.Utils;
import com.hgames.core.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game.PlayerChangeLevelException;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.input.KeysInterpretation;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.move.MoveOption;
import com.hgames.core.panel.InventoryPanel;
import com.hgames.core.persistent.IPlatformHandler;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.player.PlayerState;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * The combination of {@link Game} and UIGame that UI-independent code can use.
 * 
 * <p>
 * Some methods are provided by {@link Game}, other by UIGame.
 * </p>
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of color.
 */
public interface IGame<I extends ILevelIdentifier, T> extends com.hgames.rhogue.game.IGame<Level<I, T>, IAnimate> {

	public boolean acceptsCellSize(int cellSize);

	public void enqueueChangeLevelRunnable(Runnable r);

	public AchievementsAndHighScoresCenter getAchievementsCenter();

	public IAnimationsPerformer getAnimationsPerformer();

	public HColorCenter<T> getColorCenter();

	/** @return The level of the player, or {@code null} if none. */
	// FIXME CH Use ILevelService's method instead
	public/* @Nullable */Level<I, ?> getCurrentLevel();

	public CurrentlyMoving getCurrentlyMoving();

	public IRNG getDetailRNG();

	public GameExtras<T> getExtras();

	public IGamePool<I, T> getGamePool();

	public Global getGlobal();

	@Override
	public InputService getInputService();

	public /* @Nullable */ InventoryPanel getInventoryPanel();

	public ItemPresenter<T> getItemPresenter();

	public KeysInterpretation getKeysInterpretation();

	public IGameMenusManager getMenusManager();

	public IMessages getMessages();

	public IMessages getMessages(Language language, boolean brief);

	public IGameMoveService<I, T> getMoveService();

	public IPlatformHandler getPlatformHandler();

	public HPool getPool();

	public Scheduler getScheduler();

	public Screen<I, T> getScreen();

	public SizeManager getSizeManager();

	/**
	 * @return The RNG for things whose stability matter. It includes level and item
	 *         generation, but not resolving of attacks and spells.
	 */
	public IRNG getStableRNG();

	public /* @Nullable */ PathChoosingMode getThrowMode();

	public HTitle<I> getTitle();

	public boolean isActing();

	/**
	 * @param sz
	 * @return {@code true} if this game has a font for cells of size {@code sz} .
	 */
	public boolean hasFontForCellOfSize(int sz);

	public boolean hasInventoryPanel();

	public boolean isBackendAsciiOrPixels();

	public boolean isBeingScheduled(Level<I, ?> level);

	public boolean isKeyboardAvailable();

	/**
	 * @return Whether the screen got prepared and redrawing was requested.
	 */
	public boolean playUntilPlayerTurn();

	/**
	 * A convenience method that calls {@link #putMapsForPlayersOnScreen(boolean)}
	 * with {@code perlin=false}.
	 */
	public void putMapsForPlayersOnScreen();

	/**
	 * A convenience method that puts the maps from the players' POV.
	 * 
	 * @param perlin
	 */
	public void putMapsForPlayersOnScreen(boolean perlin);

	/**
	 * @param opts
	 */
	public void putMapsOnScreen(DrawOptions opts);

	public void requestRendering();

	/**
	 * Do stuff that should be done after calling {@link IAttackSolver#solve()}
	 * (animations + info panel + blood spatter + kill list + score). This method is
	 * stand alone, it is always valid to call it.
	 * 
	 * @param ias
	 * @param putMaps
	 *            Whether {@link #putMapsForPlayersOnScreen()} should be called
	 *            after {@link IAttackSolver#solve()}.
	 */
	public void resolve(IAttackSolver<I, T> ias, boolean putMaps);

	/**
	 * Callback to do after a player's turn. This method takes care of checking if
	 * {@code player} is still alive.
	 * 
	 * @param player
	 */
	public void rightAfterPlayerTurn(IAnimate player);

	/**
	 * Sets a color filter or {@code null} to remove the existing one.
	 * 
	 * @param cfk
	 */
	public void setColorFilter(/* @Nullable */ ColorFilterKind cfk);

	public boolean shouldShowBurieds();

	// XXX It'd be better to have this method in IGameMenuManager but it would
	// require adding T to it or passing IColors instead
	public void showSuggestion(ColoredStringList<T> text);

	/**
	 * @param solver
	 *            The solver to call when the destination is chosen, if toggling the
	 *            throw mode ON. Otherwise {@code null}.
	 */
	public void togglePathChoosingMode(/* @Nullable */ PathChoosingSolver solver);

	/* public boolean isInThrowMode(); is in GameExtras */

	/**
	 * Try to move {@code element} to {@code d}.
	 * 
	 * <p>
	 * This method should NOT be called from the EDT.
	 * </p>
	 * 
	 * @param element
	 *            The player/monster that wanna move.
	 * @param d
	 * @param moption
	 *            The move's option. {@code null} to denote none.
	 * @throws PlayerChangeLevelException
	 */
	public TryMoveResult tryMove(IAnimate element, Direction d, MoveOption moption, boolean dry)
			throws PlayerChangeLevelException;

	public boolean useBriefs();

	public int xToSquidMapCell(float x);

	public int yToSquidMapCell(Level<?, ?> current, float y);

	/**
	 * @author smelC
	 */
	public static enum ColorFilterKind {
		MONOCHROMATIC,
	}

	/**
	 * @author smelC
	 * 
	 * @param <T>
	 *            The type of colors.
	 */
	public static abstract class SkeletalGame<I extends com.hgames.rhogue.level.ILevelIdentifier, T> implements IGame<I, T> {

		protected List<Runnable> enqueuedChangeLevelRunnable;
		protected IMessages msgs;
		protected final Scheduler scheduler;
		protected final HTitle<I> title;

		private final transient PlayerService playerService;

		/**
		 * @param scheduler
		 * @param stable
		 * @param players
		 *            Null when restoring a saved game.
		 * @param save
		 *            Null when creating a fresh game.
		 */
		protected SkeletalGame(HTitle<I> title, Scheduler scheduler, IMessages msgs, IRNG stable,
				/* @Nullable */ List<PlayerInput> players, /* @Nullable */ Map<IAnimate, PlayerState> save) {
			this.title = title;
			this.msgs = msgs;
			assert (players == null) != (save == null);
			this.scheduler = scheduler;
			this.playerService = players == null ? new PlayerService(this, save) : new PlayerService(this, players);
			if (playerService.getPlayers(false).isEmpty())
				Global.errLog(Tags.GAME, "There are no players!");
		}

		@Override
		public final boolean acceptsCellSize(int cellSize) {
			return Utils.isEven(cellSize) && hasFontForCellOfSize(cellSize);
		}

		@Override
		public final void enqueueChangeLevelRunnable(Runnable r) {
			if (enqueuedChangeLevelRunnable == null)
				enqueuedChangeLevelRunnable = new ArrayList<Runnable>();
			enqueuedChangeLevelRunnable.add(r);
		}

		@Override
		public final IRNG getDetailRNG() {
			return getGlobal().detailRNG;
		}

		@Override
		public final IMessages getMessages() {
			return msgs;
		}

		@Override
		public final PlayerService getPlayerService() {
			return playerService;
		}

		@Override
		public final HPool getPool() {
			return getGlobal().getPool();
		}

		@Override
		public final Scheduler getScheduler() {
			return scheduler;
		}

		public abstract /* @Nullable */ Coord getStatusPanelHighlight();

		@Override
		public final HTitle<I> getTitle() {
			return title;
		}

		@Override
		public boolean hasInventoryPanel() {
			return getInventoryPanel() != null;
		}

		@Override
		public final void putMapsForPlayersOnScreen() {
			putMapsForPlayersOnScreen(false);
		}

		@Override
		public final boolean shouldShowBurieds() {
			final PathChoosingMode throwMode = getThrowMode();
			final PathChoosingSolver solver = throwMode == null ? null : throwMode.getSolver();
			if (solver == null)
				return false;
			else {
				switch (solver.getTargetKind()) {
				case ALLY:
				case ALLY_OR_ITSELF:
				case DESCRIPTIBLE:
				case ENEMY:
				case NONE:
				case WALL:
					return false;
				case BURIED:
					return true;
				}
				throw Utils.newUnmatchedISE(solver.getTargetKind());
			}
		}

		@Override
		public final boolean useBriefs() {
			return getTitle().useBriefMessages();
		}
	}
}
