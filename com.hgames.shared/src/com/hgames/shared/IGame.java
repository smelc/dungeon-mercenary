package com.hgames.shared;

import java.util.ArrayList;
import java.util.List;

import com.hgames.shared.attack.IAttackSolver;
import com.hgames.shared.attack.IPhysicsEngine;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.DrawOptions;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.scheduling.Scheduler;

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

	/**
	 * @return The level of the player, or {@code null} if none.
	 */
	public/* @Nullable */Level<?> getCurrentLevel();

	/**
	 * @return The RNG for things whose stability matter. It includes level and
	 *         item generation, but not resolving of attacks and spells.
	 */
	public RNG getStableRNG();

	/**
	 * This method is called at every gdx call to render(). It should be fast.
	 * 
	 * @param liveOnly
	 *            Whether to filter away dead players.
	 * @return The current players.
	 */
	public List<IAnimateElement> getPlayers(boolean liveOnly);

	/**
	 * @return The player whose turn it is.
	 */
	public IAnimateElement getPlayerWhoseTurnIsNext();

	public Scheduler getScheduler();

	public SizeManager getSizeManager();

	public Global getGlobal();

	public IPhysicsEngine getPhysicsEngine();

	public IShapeDrawer getShapeDrawer();

	/**
	 * @return {@code true} if it's the player's turn now.
	 */
	public boolean isPlayerTurn();

	/**
	 * Callback to do after a player's turn. This method takes care of checking
	 * if {@code player} is still alive.
	 * 
	 * @param player
	 */
	public void rightAfterPlayerTurn(IAnimateElement player);

	public IGameMenusManager getMenusManager();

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
	 * @return Whether the move could be resolved. If {@code false} it means
	 *         {@code element} did not consume its turn.
	 */
	public boolean tryMove(IAnimateElement element, Direction d);

	/**
	 * Calls {@link IAttackSolver#solve()} (if asked) on {@code ias} and do
	 * stuff that should be done afterwards (info panel + blood spatter + kill
	 * list). This method is stand alone, it is always valid to call it.
	 * 
	 * @param ias
	 * @param solve
	 *            Whether {@link IAttackSolver#solve()} must be called.
	 * @param putMaps
	 *            Whether {@link #putMapsForPlayers(boolean)} should be called
	 *            after {@link IAttackSolver#solve()}.
	 */
	public void resolve(IAttackSolver<T> ias, boolean solve, boolean putMaps);

	/**
	 * Sets a color filter or {@code null} to remove the existing one.
	 * 
	 * @param cfk
	 */
	public void setColorFilter(/* @Nullable */ ColorFilterKind cfk);

	/**
	 * Enqueues an animation for processing.
	 * 
	 * @param animation
	 */
	public void addAnimation(/* @Nullable */ IAnimation animation);

	/**
	 * Take {@code rn} into account for the next call to libgdx's
	 * {@code #render(float)}.
	 * 
	 * @param rn
	 */
	public void apply(/* @Nullable */ RenderingNeeds rn);

	public void highlight(Coord[] path, T color);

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

		protected final List<IAnimation> pendingAnimations = new ArrayList<IAnimation>();

		public SkeletalGame(Scheduler scheduler) {
			this.scheduler = scheduler;
		}

		@Override
		public void putMapsForPlayers(boolean fow, boolean perlin) {
			final List<IAnimateElement> players = getPlayers(false);
			final IAnimateElement fst = players.get(0);
			putMaps(fow, DrawOptions.create(fst, perlin));
		}

		@Override
		public final void putMapsForPlayers(boolean fow) {
			putMapsForPlayers(fow, false);
		}

		@Override
		public void addAnimation(/* @Nullable */ IAnimation animation) {
			if (animation != null)
				this.pendingAnimations.add(animation);
		}

		@Override
		public final Scheduler getScheduler() {
			return scheduler;
		}
	}

	/**
	 * @author smelC
	 */
	public static final class RenderingNeeds {

		public boolean pendingResize;
		public boolean margin;
		public boolean stage;
		public boolean infoPanel;

		public RenderingNeeds(boolean resize, boolean margin, boolean stage, boolean infoPanel) {
			this.pendingResize = resize;
			this.margin = margin;
			this.stage = stage;
			this.infoPanel = infoPanel;
		}

		public void setAll(boolean b) {
			pendingResize = b;
			margin = b;
			stage = b;
			infoPanel = b;
		}

		public void setAllExceptResize(boolean b) {
			margin = b;
			stage = b;
			infoPanel = b;
		}

		public boolean hasSomething() {
			return pendingResize || margin || stage || infoPanel;
		}

		public void or(/* @Nullable */RenderingNeeds other) {
			if (other == null)
				return;
			this.pendingResize |= other.pendingResize;
			this.margin |= other.margin;
			this.stage |= other.stage;
			this.infoPanel |= other.infoPanel;
		}
	}
}
