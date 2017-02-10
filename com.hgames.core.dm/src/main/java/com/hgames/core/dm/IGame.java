package com.hgames.core.dm;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.dm.Game.PlayerChangeLevelException;
import com.hgames.core.dm.achievements.AchievementsAndHighScoresCenter;
import com.hgames.core.dm.animations.IAnimationsPerformer;
import com.hgames.core.dm.attack.IAttackSolver;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.grid.DrawOptions;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.item.ThrowableItemSolver;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.move.MoveOption;
import com.hgames.core.dm.persistent.IPlatformHandler;
import com.hgames.core.dm.player.KillList;
import com.hgames.core.dm.scheduling.Scheduler;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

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
public interface IGame<T> {

	public HColorCenter<T> getColorCenter();

	public ItemPresenter<T> getItemPresenter();

	/**
	 * @return The level of the player, or {@code null} if none.
	 */
	public/* @Nullable */Level<?> getCurrentLevel();

	/**
	 * @return The RNG for things whose stability matter. It includes level and
	 *         item generation, but not resolving of attacks and spells.
	 */
	public RNG getStableRNG();

	public RNG getDetailRNG();

	/**
	 * This method is called at every gdx call to render(). It should be fast.
	 * 
	 * @param liveOnly
	 *            Whether to filter away dead players.
	 * @return The current players.
	 */
	public List<IAnimate> getPlayers(boolean liveOnly);

	/**
	 * @return The player whose turn it is.
	 */
	public IAnimate getPlayerWhoseTurnIsNext();

	public Scheduler getScheduler();

	public SizeManager getSizeManager();

	public Global getGlobal();

	public IMessages getMessages();

	public IPlatformHandler getPlatformHandler();

	public AchievementsAndHighScoresCenter getAchievementsCenter();

	/**
	 * @return {@code true} if it's the player's turn now.
	 */
	public boolean isPlayerTurn();

	public boolean isBeingScheduled(Level<?> level);

	/**
	 * Callback to do after a player's turn. This method takes care of checking
	 * if {@code player} is still alive.
	 * 
	 * @param player
	 */
	public void rightAfterPlayerTurn(IAnimate player);

	/**
	 * What to do after scheduling impromptu events, after the player's turn.
	 * 
	 * @param player
	 */
	public void playUntilPlayerTurn(IAnimate player);

	public IGameMenusManager getMenusManager();

	public void showSuggestion(ColoredStringList<T> text);

	public KeysInterpretation getKeysInterpretation();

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

	/**
	 * Do stuff that should be done after calling {@link IAttackSolver#solve()}
	 * (animations + info panel + blood spatter + kill list + score). This
	 * method is stand alone, it is always valid to call it.
	 * 
	 * @param ias
	 * @param putMaps
	 *            Whether {@link #putMapsForPlayers(boolean)} should be called
	 *            after {@link IAttackSolver#solve()}.
	 */
	public void resolve(IAttackSolver<T> ias, boolean putMaps);

	/**
	 * Sets a color filter or {@code null} to remove the existing one.
	 * 
	 * @param cfk
	 */
	public void setColorFilter(/* @Nullable */ ColorFilterKind cfk);

	public IAnimationsPerformer getAnimationsPerformer();

	public void requestRendering();

	public void highlight(Coord[] path, T color);

	public void writeInInfoPanel(final String s);

	/**
	 * @param s
	 * @param color
	 *            The color to use, or {@code null} to use the default.
	 */
	public void writeInInfoPanel(final String s, final/* @Nullable */T color);

	public void writeInInfoPanel(IColoredString<T> cs);

	/**
	 * @param fow
	 *            Whether to update the fog of war map.
	 * @param opts
	 */
	public void putMaps(boolean fow, DrawOptions opts);

	/**
	 * A convenience method that puts the maps from the players' POV.
	 * 
	 * @param fow
	 */
	public void putMapsForPlayers(boolean fow, boolean perlin);

	/**
	 * A convenience method that calls
	 * {@link #putMapsForPlayers(boolean, boolean)} with {@code perlin=false}.
	 * 
	 * @param fow
	 */
	public void putMapsForPlayers(boolean fow);

	/**
	 * @param sz
	 * @return {@code true} if this game has a font for cells of size {@code sz}
	 *         .
	 */
	public boolean hasFontForCellOfSize(int sz);

	public boolean acceptsCellSize(int cellSize);

	/**
	 * @param solver
	 *            The solver to call when the destination is chosen, if toggling
	 *            the throw mode ON. Otherwise {@code null}.
	 */
	public void toggleThrowMode(ThrowableItemSolver<?, ?> solver);

	public /* @Nullable */ ThrowMode getThrowMode();

	/* public boolean isInThrowMode(); is in GameExtras */

	public boolean shouldShowBurieds();

	public boolean isKeyboardAvailable();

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
	public static abstract class SkeletalGame<T> implements IGame<T> {

		protected final Scheduler scheduler;

		/** Values in this map can be dead */
		protected final Map<IAnimate, KillList> killLists = new HashMap<>();

		public boolean locked = false;

		/**
		 * The level to show, instead of the player's level when non-null. Used
		 * when fadeing out a level
		 */
		protected Level<?> overriding;

		public SkeletalGame(Scheduler scheduler, /* @Nullable */ Map<IAnimate, KillList> saved) {
			this.scheduler = scheduler;

			if (saved != null)
				killLists.putAll(saved);
		}

		@Override
		public final void writeInInfoPanel(String s) {
			writeInInfoPanel(s, null);
		}

		@Override
		public void putMapsForPlayers(boolean fow, boolean perlin) {
			final List<IAnimate> players = getPlayers(false);
			final IAnimate fst = players.get(0);
			putMaps(fow, DrawOptions.create(fst.getLevel(), fst.toCoord(), fst, perlin, shouldShowBurieds()));
		}

		@Override
		public final void putMapsForPlayers(boolean fow) {
			putMapsForPlayers(fow, false);
		}

		@Override
		public final Scheduler getScheduler() {
			return scheduler;
		}

		@Override
		public final boolean acceptsCellSize(int cellSize) {
			return Utils.isEven(cellSize) && hasFontForCellOfSize(cellSize);
		}

		@Override
		public final boolean shouldShowBurieds() {
			final ThrowMode throwMode = getThrowMode();
			if (throwMode == null)
				return false;
			else {
				switch (throwMode.solver.getTargetKind()) {
				case ALLY:
				case ALLY_OR_ITSELF:
				case ENEMY:
					return false;
				case BURIED:
					return true;
				}
				throw Utils.newUnmatchedISE(throwMode.solver.getTargetKind());
			}
		}

		@Override
		public final RNG getDetailRNG() {
			return getGlobal().detailRNG;
		}

		@Override
		public IMessages getMessages() {
			return getGlobal().messages;
		}

		public/* @Nullable */KillList getKillList() {
			return killLists.isEmpty() ? null : killLists.values().iterator().next();
		}
	}
}
